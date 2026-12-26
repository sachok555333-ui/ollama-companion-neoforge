package ru.ollamacomp.ai;
import net.minecraft.network.chat.Component;
public final class AiPlanExecutor {
 private AiPlanExecutor(){}
 public static Component info(String s){return Component.literal("§b[Ollama] §f"+s);}
 public static Component success(String s){return Component.literal("§a[Ollama] §f"+s);}
 public static Component error(String s){return Component.literal("§c[Ollama] §f"+s);}
}
