package ru.ollamacomp.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class CompanionConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.ConfigValue<String> OLLAMA_URL, MODEL, KEEP_ALIVE,
            EXTRA_SYSTEM_PROMPT, CHAT_PREFIX, COMPANION_NAME;
    public static final ModConfigSpec.IntValue REQUEST_TIMEOUT_SECONDS, CONTEXT_SIZE,
            MAX_OUTPUT_TOKENS, HISTORY_TURNS, MAX_GATHER_BLOCKS, MINING_RADIUS,
            MINING_VERTICAL_RADIUS, MAX_TASK_SECONDS;
    public static final ModConfigSpec.DoubleValue TEMPERATURE, TOP_P, COMPANION_MOVE_SPEED;
    public static final ModConfigSpec.BooleanValue ENABLE_CHAT_PREFIX, AUTO_SUMMON,
            COMPANION_INVULNERABLE, CAN_MINE_LOGS, SHOW_DEBUG_MESSAGES;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();

        b.push("ollama");
        OLLAMA_URL = b.comment("Адрес локального сервера Ollama, обычно http://localhost:11434.")
                .translation("ollama_companion.configuration.ollama.baseUrl")
                .define("baseUrl", "http://localhost:11434");
        MODEL = b.comment("Точное имя модели, установленной в Ollama. Например: qwen2.5:7b.")
                .translation("ollama_companion.configuration.ollama.model")
                .define("model", "qwen2.5:7b");
        KEEP_ALIVE = b.comment("Как долго Ollama хранит модель в оперативной памяти после ответа. Например: 5m.")
                .translation("ollama_companion.configuration.ollama.keepAlive")
                .define("keepAlive", "5m");
        REQUEST_TIMEOUT_SECONDS = b.comment("Сколько секунд ждать ответ модели, прежде чем считать запрос неудачным.")
                .translation("ollama_companion.configuration.ollama.requestTimeoutSeconds")
                .defineInRange("requestTimeoutSeconds", 120, 10, 600);
        TEMPERATURE = b.comment("Креативность ответов. Меньше — точнее и стабильнее, больше — свободнее.")
                .translation("ollama_companion.configuration.ollama.temperature")
                .defineInRange("temperature", 0.25, 0.0, 2.0);
        TOP_P = b.comment("Дополнительная настройка разнообразия ответов модели. Обычно можно оставить 0.9.")
                .translation("ollama_companion.configuration.ollama.topP")
                .defineInRange("topP", 0.9, 0.05, 1.0);
        CONTEXT_SIZE = b.comment("Сколько текста модель может учитывать в одном разговоре. Большое значение требует больше памяти.")
                .translation("ollama_companion.configuration.ollama.contextSize")
                .defineInRange("contextSize", 8192, 1024, 131072);
        MAX_OUTPUT_TOKENS = b.comment("Максимальная длина одного ответа ИИ. Увеличьте, если ответы обрываются.")
                .translation("ollama_companion.configuration.ollama.maxOutputTokens")
                .defineInRange("maxOutputTokens", 1024, 128, 8192);
        HISTORY_TURNS = b.comment("Количество последних пар сообщений, которые сохраняются в контексте беседы.")
                .translation("ollama_companion.configuration.ollama.historyTurns")
                .defineInRange("historyTurns", 8, 0, 40);
        EXTRA_SYSTEM_PROMPT = b.comment("Дополнительное описание характера и правил общения компаньона.")
                .translation("ollama_companion.configuration.ollama.extraSystemPrompt")
                .define("extraSystemPrompt", "Будь дружелюбным, кратким и полезным.");
        b.pop();

        b.push("chat_and_companion");
        COMPANION_NAME = b.comment("Имя персонажа. Можно обращаться к нему в чате: «Саша, добудь дерево».")
                .translation("ollama_companion.configuration.chat_and_companion.companionName")
                .define("companionName", "Саша");
        CHAT_PREFIX = b.comment("Дополнительный способ обратиться к ИИ в чате. По умолчанию: @ai.")
                .translation("ollama_companion.configuration.chat_and_companion.chatPrefix")
                .define("chatPrefix", "@ai");
        ENABLE_CHAT_PREFIX = b.comment("Включает обращения к компаньону из обычного чата по имени или через @ai.")
                .translation("ollama_companion.configuration.chat_and_companion.enableChatPrefix")
                .define("enableChatPrefix", true);
        AUTO_SUMMON = b.comment("Если включено, компаньон появится сам, когда вы впервые поручите ему работу.")
                .translation("ollama_companion.configuration.chat_and_companion.autoSummonCompanion")
                .define("autoSummonCompanion", true);
        COMPANION_INVULNERABLE = b.comment("Если включено, монстры и случайный урон не смогут убить компаньона.")
                .translation("ollama_companion.configuration.chat_and_companion.companionInvulnerable")
                .define("companionInvulnerable", true);
        b.pop();

        b.push("wood_gathering");
        CAN_MINE_LOGS = b.comment("Разрешает компаньону искать деревья, подходить к ним и срубать брёвна.")
                .translation("ollama_companion.configuration.wood_gathering.allowGatherLogs")
                .define("allowGatherLogs", true);
        MAX_GATHER_BLOCKS = b.comment("Максимальное количество брёвен, которое компаньон срубит за одно поручение.")
                .translation("ollama_companion.configuration.wood_gathering.maxGatherBlocksPerTask")
                .defineInRange("maxGatherBlocksPerTask", 24, 1, 128);
        MINING_RADIUS = b.comment("На каком расстоянии от игрока компаньон ищет деревья по горизонтали.")
                .translation("ollama_companion.configuration.wood_gathering.miningRadius")
                .defineInRange("miningRadius", 12, 3, 32);
        MINING_VERTICAL_RADIUS = b.comment("Насколько выше и ниже игрока разрешено искать брёвна.")
                .translation("ollama_companion.configuration.wood_gathering.miningVerticalRadius")
                .defineInRange("miningVerticalRadius", 8, 1, 24);
        MAX_TASK_SECONDS = b.comment("Ограничение времени одного поручения. По истечении времени работа остановится.")
                .translation("ollama_companion.configuration.wood_gathering.maxTaskSeconds")
                .defineInRange("maxTaskSeconds", 180, 15, 900);
        COMPANION_MOVE_SPEED = b.comment("Скорость передвижения компаньона во время следования и работы.")
                .translation("ollama_companion.configuration.wood_gathering.companionMoveSpeed")
                .defineInRange("companionMoveSpeed", 1.15, 0.2, 2.5);
        b.pop();

        b.push("debug");
        SHOW_DEBUG_MESSAGES = b.comment("Показывать дополнительные технические сообщения для поиска ошибок.")
                .translation("ollama_companion.configuration.debug.showDebugMessages")
                .define("showDebugMessages", false);
        b.pop();

        SPEC = b.build();
    }

    private CompanionConfig() {
    }
}
