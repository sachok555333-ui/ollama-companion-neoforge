package ru.ollamacomp.companion;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.EntityType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import ru.ollamacomp.config.CompanionConfig;
public final class CompanionManager {
 private CompanionManager(){}
 public static Wolf find(ServerPlayer p){
  return p.serverLevel().getEntitiesOfClass(Wolf.class,p.getBoundingBox().inflate(32),w->w.getTags().contains("ollama_companion:"+p.getUUID())).stream().findFirst().orElse(null);
 }
 public static void summon(ServerPlayer p){
  Wolf old=find(p); if(old!=null){p.sendSystemMessage(Component.literal("§b[Компаньон] §f"+CompanionConfig.COMPANION_NAME.get()+" уже рядом."));return;}
  ServerLevel level=p.serverLevel(); Wolf w=EntityType.WOLF.create(level); if(w==null)return;
  w.moveTo(p.getX()+1,p.getY(),p.getZ()+1,p.getYRot(),0);w.addTag("ollama_companion:"+p.getUUID());
  w.setCustomName(Component.literal(CompanionConfig.COMPANION_NAME.get()));w.setCustomNameVisible(true);w.setTame(true,false);w.setOwnerUUID(p.getUUID());
  w.setInvulnerable(CompanionConfig.COMPANION_INVULNERABLE.get());level.addFreshEntity(w);
  p.sendSystemMessage(Component.literal("§a[Компаньон] §f"+CompanionConfig.COMPANION_NAME.get()+" появился рядом!"));
 }
 public static boolean dismiss(ServerPlayer p){Wolf w=find(p);if(w==null)return false;w.discard();return true;}
}
