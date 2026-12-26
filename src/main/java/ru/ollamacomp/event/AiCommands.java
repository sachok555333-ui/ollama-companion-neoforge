package ru.ollamacomp.event;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import ru.ollamacomp.ai.AiPlanExecutor;
import ru.ollamacomp.ai.AiService;
import ru.ollamacomp.companion.CompanionManager;
import ru.ollamacomp.companion.CompanionTaskManager;
import ru.ollamacomp.config.CompanionConfig;
public final class AiCommands {
 private AiCommands(){}
 public static void register(RegisterCommandsEvent e){
  e.getDispatcher().register(Commands.literal("ai").then(Commands.argument("text",StringArgumentType.greedyString()).executes(c->{AiService.ask(c.getSource().getPlayerOrException(),StringArgumentType.getString(c,"text"));return 1;})));
  e.getDispatcher().register(Commands.literal("ollama")
   .then(Commands.literal("ask").then(Commands.argument("text",StringArgumentType.greedyString()).executes(c->{AiService.ask(c.getSource().getPlayerOrException(),StringArgumentType.getString(c,"text"));return 1;})))
   .then(Commands.literal("summon").executes(c->{CompanionManager.summon(c.getSource().getPlayerOrException());return 1;}))
   .then(Commands.literal("dismiss").executes(c->{ServerPlayer p=c.getSource().getPlayerOrException();CompanionTaskManager.clear(p);CompanionManager.dismiss(p);p.sendSystemMessage(AiPlanExecutor.info("Компаньон отпущен."));return 1;}))
   .then(Commands.literal("stop").executes(c->{ServerPlayer p=c.getSource().getPlayerOrException();CompanionTaskManager.clear(p);p.sendSystemMessage(AiPlanExecutor.success("Задачи остановлены."));return 1;}))
   .then(Commands.literal("status").executes(c->{ServerPlayer p=c.getSource().getPlayerOrException();p.sendSystemMessage(AiPlanExecutor.info("Ollama: "+CompanionConfig.OLLAMA_URL.get()+" / "+CompanionConfig.MODEL.get()));return 1;}))
   .then(Commands.literal("test").executes(c->{AiService.testConnection(c.getSource().getPlayerOrException());return 1;}))
   .then(Commands.literal("forget").executes(c->{AiService.forget(c.getSource().getPlayerOrException());return 1;}))
   .then(Commands.literal("help").executes(c->{c.getSource().sendSuccess(()->net.minecraft.network.chat.Component.literal("@ai запрос | /ai запрос | /ollama summon|dismiss|stop|status|test|forget"),false);return 1;})));
 }
}
