package ru.ollamacomp.ai;
import com.google.gson.*;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import ru.ollamacomp.config.CompanionConfig;
public final class OllamaClient {
 private static final HttpClient HTTP=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
 private OllamaClient(){}
 public static String chat(String prompt,String history) throws Exception {
  JsonObject root=new JsonObject(); root.addProperty("model",CompanionConfig.MODEL.get());
  root.addProperty("stream",false); root.addProperty("keep_alive",CompanionConfig.KEEP_ALIVE.get());
  JsonObject options=new JsonObject(); options.addProperty("temperature",CompanionConfig.TEMPERATURE.get());
  options.addProperty("top_p",CompanionConfig.TOP_P.get()); options.addProperty("num_ctx",CompanionConfig.CONTEXT_SIZE.get());
  options.add("num_predict",new JsonPrimitive(CompanionConfig.MAX_OUTPUT_TOKENS.get())); root.add("options",options);
  JsonArray messages=new JsonArray();
  JsonObject sys=new JsonObject();sys.addProperty("role","system");sys.addProperty("content","Ты — игровой ИИ-компаньон по имени "+CompanionConfig.COMPANION_NAME.get()+". Всегда отвечай по-русски. Будь дружелюбным и кратким. Ты находишься в Minecraft. В этой версии ты можешь общаться, но не можешь сам менять игровой мир или выполнять добычу и строительство. Не утверждай, что выполнил действие, если игра его фактически не выполнила. "+CompanionConfig.EXTRA_SYSTEM_PROMPT.get());messages.add(sys);
  if(!history.isBlank()){JsonObject h=new JsonObject();h.addProperty("role","system");h.addProperty("content","История диалога:\n"+history);messages.add(h);}
  JsonObject user=new JsonObject();user.addProperty("role","user");user.addProperty("content",prompt);messages.add(user);root.add("messages",messages);
  String url=CompanionConfig.OLLAMA_URL.get().replaceAll("/+$","")+"/api/chat";
  HttpRequest req=HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(CompanionConfig.REQUEST_TIMEOUT_SECONDS.get())).header("Content-Type","application/json").POST(HttpRequest.BodyPublishers.ofString(root.toString())).build();
  HttpResponse<String> res=HTTP.send(req,HttpResponse.BodyHandlers.ofString());
  if(res.statusCode()<200||res.statusCode()>=300)throw new IllegalStateException("HTTP "+res.statusCode()+": "+res.body());
  JsonObject json=JsonParser.parseString(res.body()).getAsJsonObject();
  return json.getAsJsonObject("message").get("content").getAsString();
 }
 public static String ping() throws Exception {
  String url=CompanionConfig.OLLAMA_URL.get().replaceAll("/+$","")+"/api/tags";
  HttpRequest req=HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(10)).GET().build();
  HttpResponse<String> res=HTTP.send(req,HttpResponse.BodyHandlers.ofString());
  return "HTTP "+res.statusCode()+": "+res.body();
 }
}
