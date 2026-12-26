package ru.ollamacomp.ai;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
public final class ChatHistory {
 private static final Map<UUID,Deque<String>> DATA=new ConcurrentHashMap<>();
 private ChatHistory(){}
 public static void add(UUID id,String role,String text){
  Deque<String> q=DATA.computeIfAbsent(id,k->new ArrayDeque<>());
  synchronized(q){q.addLast(role+": "+text);while(q.size()>40)q.removeFirst();}
 }
 public static String get(UUID id){
  Deque<String> q=DATA.get(id); if(q==null)return "";
  synchronized(q){return String.join("\n",q);}
 }
 public static void clear(UUID id){DATA.remove(id);}
}
