package ru.ollamacomp.event;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import ru.ollamacomp.ai.AiPlanExecutor;
import ru.ollamacomp.ai.AiService;
import ru.ollamacomp.companion.CompanionTaskManager;
import ru.ollamacomp.config.CompanionConfig;
public final class ModEvents {
 private ModEvents(){}
 public static void onRegisterCommands(RegisterCommandsEvent e){AiCommands.register(e);}
 public static void onServerChat(ServerChatEvent e){
  if(!CompanionConfig.ENABLE_CHAT_PREFIX.get())return;
  String p=CompanionConfig.CHAT_PREFIX.get(),raw=e.getRawText();
  if(p==null||p.isBlank())return;
  if(raw.equalsIgnoreCase(p)){e.setCanceled(true);e.getPlayer().sendSystemMessage(AiPlanExecutor.info("Напиши просьбу после "+p));return;}
  if(raw.regionMatches(true,0,p,0,p.length())&&raw.length()>p.length()&&Character.isWhitespace(raw.charAt(p.length()))){
   e.setCanceled(true); AiService.ask(e.getPlayer(),raw.substring(p.length()).trim());
  }
 }
 public static void onPlayerTick(PlayerTickEvent.Post e){
  if(e.getEntity() instanceof ServerPlayer p && p.tickCount%5==0) CompanionTaskManager.tick(p);
 }
}
