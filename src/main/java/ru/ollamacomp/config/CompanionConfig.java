package ru.ollamacomp.config;
import net.neoforged.neoforge.common.ModConfigSpec;
public final class CompanionConfig {
 public static final ModConfigSpec SPEC;
 public static final ModConfigSpec.ConfigValue<String> OLLAMA_URL,MODEL,KEEP_ALIVE,EXTRA_SYSTEM_PROMPT,CHAT_PREFIX,ALLOWED_BUILD_BLOCKS,COMPANION_NAME;
 public static final ModConfigSpec.IntValue REQUEST_TIMEOUT_SECONDS,CONTEXT_SIZE,MAX_OUTPUT_TOKENS,HISTORY_TURNS,MAX_ACTIONS_PER_REPLY,MAX_GATHER_BLOCKS,MINING_RADIUS,MINING_VERTICAL_RADIUS,MAX_TASK_SECONDS,BUILD_BLOCKS_PER_STEP;
 public static final ModConfigSpec.DoubleValue TEMPERATURE,TOP_P,COMPANION_MOVE_SPEED;
 public static final ModConfigSpec.BooleanValue ENABLE_CHAT_PREFIX,AUTO_SUMMON,COMPANION_INVULNERABLE,CAN_MINE_LOGS,CAN_MINE_STONE,CAN_BUILD,BUILD_REQUIRES_MATERIALS,SHOW_DEBUG_MESSAGES;
 static {
  ModConfigSpec.Builder b=new ModConfigSpec.Builder();
  b.push("ollama");
  OLLAMA_URL=b.comment("Адрес локального сервера Ollama").define("baseUrl","http://localhost:11434");
  MODEL=b.comment("Название установленной модели Ollama").define("model","qwen2.5:7b");
  KEEP_ALIVE=b.comment("Как долго держать модель загруженной, например 5m").define("keepAlive","5m");
  REQUEST_TIMEOUT_SECONDS=b.comment("Тайм-аут запроса в секундах").defineInRange("requestTimeoutSeconds",120,10,600);
  TEMPERATURE=b.comment("Креативность ответов").defineInRange("temperature",0.25,0.0,2.0);
  TOP_P=b.defineInRange("topP",0.9,0.05,1.0);
  CONTEXT_SIZE=b.comment("Размер контекста модели").defineInRange("contextSize",8192,1024,131072);
  MAX_OUTPUT_TOKENS=b.defineInRange("maxOutputTokens",1024,128,8192);
  HISTORY_TURNS=b.defineInRange("historyTurns",8,0,40);
  EXTRA_SYSTEM_PROMPT=b.comment("Дополнительные инструкции для характера компаньона").define("extraSystemPrompt","Будь дружелюбным, кратким и полезным.");
  b.pop(); b.push("chat_and_companion");
  COMPANION_NAME=b.comment("Имя отображаемого компаньона").define("companionName","Саша");
  CHAT_PREFIX=b.comment("Префикс для обращения к ИИ в обычном игровом чате").define("chatPrefix","@ai");
  ENABLE_CHAT_PREFIX=b.comment("Разрешить общение через обычный чат с префиксом").define("enableChatPrefix",true);
  AUTO_SUMMON=b.define("autoSummonCompanion",true); COMPANION_INVULNERABLE=b.comment("Защищать компаньона от урона").define("companionInvulnerable",true);
  b.pop(); b.push("permissions_and_actions");
  CAN_MINE_LOGS=b.comment("Разрешить сбор древесины (резерв настройки; автономное действие ещё не подключено)").define("allowGatherLogs",true);
  CAN_MINE_STONE=b.define("allowGatherStone",true); CAN_BUILD=b.define("allowBuildSmallHouse",true);
  BUILD_REQUIRES_MATERIALS=b.define("buildRequiresMaterials",true);
  ALLOWED_BUILD_BLOCKS=b.define("allowedBuildBlocks","minecraft:oak_planks,minecraft:spruce_planks,minecraft:cobblestone,minecraft:stone_bricks");
  MAX_ACTIONS_PER_REPLY=b.defineInRange("maxActionsPerReply",3,1,8);
  MAX_GATHER_BLOCKS=b.defineInRange("maxGatherBlocksPerTask",24,1,128);
  MINING_RADIUS=b.defineInRange("miningRadius",12,3,32); MINING_VERTICAL_RADIUS=b.defineInRange("miningVerticalRadius",8,1,24);
  MAX_TASK_SECONDS=b.defineInRange("maxTaskSeconds",180,15,900); BUILD_BLOCKS_PER_STEP=b.defineInRange("buildBlocksPerStep",2,1,8);
  COMPANION_MOVE_SPEED=b.defineInRange("companionMoveSpeed",1.15,0.2,2.5);
  b.pop(); b.push("debug"); SHOW_DEBUG_MESSAGES=b.define("showDebugMessages",false); b.pop(); SPEC=b.build();
 }
 private CompanionConfig(){}
}
