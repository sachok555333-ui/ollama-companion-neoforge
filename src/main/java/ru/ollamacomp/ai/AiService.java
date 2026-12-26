package ru.ollamacomp.ai;
import net.minecraft.server.level.ServerPlayer;
import ru.ollamacomp.config.CompanionConfig;
import java.util.concurrent.*;
public final class AiService {
 private static final ExecutorService WORKERS=Executors.newCachedThreadPool(r->{Thread t=new Thread(r,"Ollama-HTTP");t.setDaemon(true);return t;});
 private AiService(){}
 public static void ask(ServerPlayer player,String prompt){
  if(prompt==null||prompt.isBlank()){player.sendSystemMessage(AiPlanExecutor.info("Напиши запрос."));return;}
  player.sendSystemMessage(AiPlanExecutor.info("Думаю…"));
  String history=ChatHistory.get(player.getUUID()); String question=prompt;
  WORKERS.submit(()->{
   try{
    String answer=OllamaClient.chat(question,history);
    ChatHistory.add(player.getUUID(),"user",question);ChatHistory.add(player.getUUID(),"assistant",answer);
    player.getServer().execute(()->{if(player.isAlive())player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§b[Ollama] §f"+answer));});
   }catch(Exception ex){
    player.getServer().execute(()->player.sendSystemMessage(AiPlanExecutor.error("Не удалось связаться с Ollama: "+ex.getMessage())));
   }
  });
 }
 public static void testConnection(ServerPlayer p){
  WORKERS.submit(()->{try{String s=OllamaClient.ping();p.getServer().execute(()->p.sendSystemMessage(AiPlanExecutor.success("Соединение: "+s)));}catch(Exception e){p.getServer().execute(()->p.sendSystemMessage(AiPlanExecutor.error(e.getMessage())));}});
 }
 public static void forget(ServerPlayer p){ChatHistory.clear(p.getUUID());p.sendSystemMessage(AiPlanExecutor.success("История диалога очищена."));}
}
