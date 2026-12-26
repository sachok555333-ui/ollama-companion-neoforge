package ru.ollamacomp.event;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import ru.ollamacomp.ai.AiPlanExecutor;
import ru.ollamacomp.ai.AiService;
import ru.ollamacomp.companion.CompanionTaskManager;
import ru.ollamacomp.config.CompanionConfig;

import java.util.Locale;

public final class ModEvents {
    private ModEvents() {
    }

    public static void onRegisterCommands(RegisterCommandsEvent event) {
        AiCommands.register(event);
    }

    public static void onServerChat(ServerChatEvent event) {
        if (!CompanionConfig.ENABLE_CHAT_PREFIX.get()) {
            return;
        }

        String raw = event.getRawText();
        String message = extractAddressedMessage(raw);
        if (message == null) {
            return; // Normal player chat remains visible to everyone.
        }

        event.setCanceled(true);
        if (message.isBlank()) {
            event.getPlayer().sendSystemMessage(AiPlanExecutor.info(
                    "Я слушаю. Напиши после имени, что мне сделать."
            ));
            return;
        }

        AiService.ask(event.getPlayer(), message);
    }

    private static String extractAddressedMessage(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        String prefix = CompanionConfig.CHAT_PREFIX.get();
        if (prefix != null && !prefix.isBlank()) {
            String result = removeAddress(trimmed, prefix);
            if (result != null) {
                return result;
            }
        }

        String name = CompanionConfig.COMPANION_NAME.get();
        if (name != null && !name.isBlank()) {
            String result = removeAddress(trimmed, "@" + name);
            if (result != null) {
                return result;
            }
            result = removeAddress(trimmed, name);
            if (result != null) {
                return result;
            }
        }

        return null;
    }

    private static String removeAddress(String message, String address) {
        if (message.length() < address.length()
                || !message.regionMatches(true, 0, address, 0, address.length())) {
            return null;
        }
        if (message.length() == address.length()) {
            return "";
        }

        char next = message.charAt(address.length());
        if (!Character.isWhitespace(next) && next != ',' && next != ':' && next != '!') {
            return null;
        }

        return message.substring(address.length()).replaceFirst("^[\\s,:!—-]+", "").trim();
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && player.tickCount % 5 == 0) {
            CompanionTaskManager.tick(player);
        }
    }
}
