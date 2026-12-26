package ru.ollamacomp.ai;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import ru.ollamacomp.companion.CompanionTaskManager;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class AiService {
    private static final ExecutorService WORKERS = Executors.newCachedThreadPool(runnable -> {
        Thread thread = new Thread(runnable, "Ollama-HTTP");
        thread.setDaemon(true);
        return thread;
    });

    private AiService() {
    }

    public static void ask(ServerPlayer player, String prompt) {
        if (prompt == null || prompt.isBlank()) {
            player.sendSystemMessage(AiPlanExecutor.info("Напиши, что мне сделать."));
            return;
        }

        // Game-world actions are validated and executed on the server thread, never by the language model.
        if (CompanionTaskManager.tryStartRequestedTask(player, prompt)) {
            return;
        }

        player.sendSystemMessage(AiPlanExecutor.info("Думаю…"));
        String history = ChatHistory.get(player.getUUID());
        String question = prompt;

        WORKERS.submit(() -> {
            try {
                String answer = OllamaClient.chat(question, history);
                ChatHistory.add(player.getUUID(), "user", question);
                ChatHistory.add(player.getUUID(), "assistant", answer);
                player.getServer().execute(() -> {
                    if (player.isAlive()) {
                        player.sendSystemMessage(Component.literal("§b[" + "Компаньон" + "] §f" + answer));
                    }
                });
            } catch (Exception exception) {
                player.getServer().execute(() -> {
                    if (player.isAlive()) {
                        player.sendSystemMessage(AiPlanExecutor.error(
                                "Не удалось связаться с Ollama: " + exception.getMessage()
                        ));
                    }
                });
            }
        });
    }

    public static void testConnection(ServerPlayer player) {
        WORKERS.submit(() -> {
            try {
                String status = OllamaClient.ping();
                player.getServer().execute(() ->
                        player.sendSystemMessage(AiPlanExecutor.success("Соединение: " + status)));
            } catch (Exception exception) {
                player.getServer().execute(() ->
                        player.sendSystemMessage(AiPlanExecutor.error(exception.getMessage())));
            }
        });
    }

    public static void forget(ServerPlayer player) {
        ChatHistory.clear(player.getUUID());
        player.sendSystemMessage(AiPlanExecutor.success("История диалога очищена."));
    }
}
