package ru.ollamacomp.ai;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import ru.ollamacomp.config.CompanionConfig;

public final class OllamaClient {
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private OllamaClient() {
    }

    public static String chat(String prompt, String history) throws Exception {
        JsonObject root = new JsonObject();
        root.addProperty("model", CompanionConfig.MODEL.get());
        root.addProperty("stream", false);
        root.addProperty("keep_alive", CompanionConfig.KEEP_ALIVE.get());

        JsonObject options = new JsonObject();
        options.addProperty("temperature", CompanionConfig.TEMPERATURE.get());
        options.addProperty("top_p", CompanionConfig.TOP_P.get());
        options.addProperty("num_ctx", CompanionConfig.CONTEXT_SIZE.get());
        options.addProperty("num_predict", CompanionConfig.MAX_OUTPUT_TOKENS.get());
        root.add("options", options);

        JsonArray messages = new JsonArray();
        JsonObject system = new JsonObject();
        system.addProperty("role", "system");
        system.addProperty("content",
                "Ты — игровой ИИ-компаньон по имени " + CompanionConfig.COMPANION_NAME.get() + ". "
                + "Всегда отвечай по-русски, дружелюбно и по делу. "
                + "Ты можешь общаться с игроком. В этой версии игры ты реально умеешь выполнять одно поручение: "
                + "по просьбе добыть дерево ты подходишь к ближайшим деревьям, срубаешь ограниченное число брёвен "
                + "и подбираешь выпавшие предметы в инвентарь игрока. Остальные действия (добыча камня, бой и строительство) "
                + "пока не реализованы. Не говори, что выполнил действие, если игра его фактически не выполнила. "
                + CompanionConfig.EXTRA_SYSTEM_PROMPT.get());
        messages.add(system);

        if (!history.isBlank()) {
            JsonObject historyMessage = new JsonObject();
            historyMessage.addProperty("role", "system");
            historyMessage.addProperty("content", "История диалога:\n" + history);
            messages.add(historyMessage);
        }

        JsonObject user = new JsonObject();
        user.addProperty("role", "user");
        user.addProperty("content", prompt);
        messages.add(user);
        root.add("messages", messages);

        String url = CompanionConfig.OLLAMA_URL.get().replaceAll("/+$", "") + "/api/chat";
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(CompanionConfig.REQUEST_TIMEOUT_SECONDS.get()))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(root.toString()))
                .build();
        HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IllegalStateException("HTTP " + response.statusCode() + ": " + response.body());
        }

        JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
        return json.getAsJsonObject("message").get("content").getAsString();
    }

    public static String ping() throws Exception {
        String url = CompanionConfig.OLLAMA_URL.get().replaceAll("/+$", "") + "/api/tags";
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();
        HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
        return "HTTP " + response.statusCode() + ": " + response.body();
    }
}
