package ru.ollamacomp.entity;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import ru.ollamacomp.config.CompanionConfig;

import java.util.EnumSet;
import java.util.UUID;

public class CompanionEntity extends PathfinderMob {
    private static final String OWNER_TAG_PREFIX = "ollama_companion_owner:";
    private boolean working;

    public CompanionEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.FOLLOW_RANGE, 40.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new FollowOwnerGoal(this));
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
    }

    public void setWorking(boolean working) {
        this.working = working;
        if (working) {
            this.getNavigation().stop();
        }
    }

    public boolean isWorking() {
        return this.working;
    }

    public void setOwner(ServerPlayer player) {
        this.getTags().stream()
                .filter(tag -> tag.startsWith(OWNER_TAG_PREFIX))
                .toList()
                .forEach(this::removeTag);
        this.addTag(ownerTag(player.getUUID()));
    }

    public static String ownerTag(UUID playerId) {
        return OWNER_TAG_PREFIX + playerId;
    }

    private Player findOwner() {
        for (String tag : this.getTags()) {
            if (tag.startsWith(OWNER_TAG_PREFIX)) {
                try {
                    UUID ownerId = UUID.fromString(tag.substring(OWNER_TAG_PREFIX.length()));
                    return this.level().getPlayerByUUID(ownerId);
                } catch (IllegalArgumentException ignored) {
                    return null;
                }
            }
        }
        return null;
    }

    private static final class FollowOwnerGoal extends Goal {
        private final CompanionEntity companion;
        private Player owner;
        private int recalculatePath;

        private FollowOwnerGoal(CompanionEntity companion) {
            this.companion = companion;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.companion.level().isClientSide || this.companion.isWorking()) {
                return false;
            }
            this.owner = this.companion.findOwner();
            return this.owner != null
                    && this.owner.isAlive()
                    && this.companion.distanceToSqr(this.owner) > 9.0D;
        }

        @Override
        public boolean canContinueToUse() {
            return !this.companion.isWorking()
                    && this.owner != null
                    && this.owner.isAlive()
                    && this.companion.distanceToSqr(this.owner) > 6.25D
                    && this.companion.distanceToSqr(this.owner) < 1600.0D;
        }

        @Override
        public void start() {
            this.recalculatePath = 0;
        }

        @Override
        public void stop() {
            this.owner = null;
            this.companion.getNavigation().stop();
        }

        @Override
        public void tick() {
            if (this.owner == null) {
                return;
            }
            this.companion.getLookControl().setLookAt(this.owner, 10.0F, this.companion.getMaxHeadXRot());
            if (--this.recalculatePath <= 0) {
                this.recalculatePath = 10;
                this.companion.getNavigation().moveTo(
                        this.owner,
                        CompanionConfig.COMPANION_MOVE_SPEED.get()
                );
            }
        }
    }
}
