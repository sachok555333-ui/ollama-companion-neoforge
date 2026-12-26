package ru.ollamacomp.companion;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.Wolf;
import ru.ollamacomp.config.CompanionConfig;
import ru.ollamacomp.entity.CompanionEntity;
import ru.ollamacomp.entity.ModEntities;

public final class CompanionManager {
    private CompanionManager() {
    }

    public static CompanionEntity find(ServerPlayer player) {
        String ownerTag = CompanionEntity.ownerTag(player.getUUID());
        return player.serverLevel()
                .getEntitiesOfClass(CompanionEntity.class, player.getBoundingBox().inflate(128.0D),
                        entity -> entity.getTags().contains(ownerTag))
                .stream()
                .findFirst()
                .orElse(null);
    }

    public static void summon(ServerPlayer player) {
        CompanionEntity existing = find(player);
        if (existing != null) {
            player.sendSystemMessage(Component.literal("§b[Компаньон] §f" + CompanionConfig.COMPANION_NAME.get() + " уже рядом."));
            return;
        }

        ServerLevel level = player.serverLevel();
        removeOldWolfCompanions(player);

        CompanionEntity companion = ModEntities.COMPANION.get().create(level);
        if (companion == null) {
            player.sendSystemMessage(Component.literal("§c[Компаньон] §fНе удалось создать персонажа."));
            return;
        }

        companion.moveTo(player.getX() + 1.0D, player.getY(), player.getZ() + 1.0D, player.getYRot(), 0.0F);
        companion.setOwner(player);
        companion.setCustomName(Component.literal(CompanionConfig.COMPANION_NAME.get()));
        companion.setCustomNameVisible(true);
        companion.setInvulnerable(CompanionConfig.COMPANION_INVULNERABLE.get());
        companion.setPersistenceRequired();
        level.addFreshEntity(companion);

        player.sendSystemMessage(Component.literal("§a[Компаньон] §f" + CompanionConfig.COMPANION_NAME.get() + " появился рядом."));
    }

    public static boolean dismiss(ServerPlayer player) {
        CompanionEntity companion = find(player);
        boolean removed = companion != null;
        if (companion != null) {
            companion.discard();
        }
        removed |= removeOldWolfCompanions(player);
        return removed;
    }

    private static boolean removeOldWolfCompanions(ServerPlayer player) {
        String legacyTag = "ollama_companion:" + player.getUUID();
        var oldWolves = player.serverLevel().getEntitiesOfClass(
                Wolf.class,
                player.getBoundingBox().inflate(128.0D),
                wolf -> wolf.getTags().contains(legacyTag)
        );
        oldWolves.forEach(Wolf::discard);
        return !oldWolves.isEmpty();
    }
}
