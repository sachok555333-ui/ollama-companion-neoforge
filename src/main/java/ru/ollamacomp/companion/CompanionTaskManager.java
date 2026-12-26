package ru.ollamacomp.companion;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import ru.ollamacomp.ai.AiPlanExecutor;
import ru.ollamacomp.config.CompanionConfig;
import ru.ollamacomp.entity.CompanionEntity;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class CompanionTaskManager {
    private static final Map<UUID, WoodTask> TASKS = new HashMap<>();
    private static final Direction[] HORIZONTAL = {
            Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST
    };

    private CompanionTaskManager() {
    }

    public static boolean tryStartRequestedTask(ServerPlayer player, String prompt) {
        String text = prompt.toLowerCase(Locale.ROOT);
        boolean mentionsWood = containsAny(text, "дерев", "бревн", "древес", "wood", "log");
        boolean asksToGather = containsAny(text,
                "добуд", "добыв", "сруб", "наруб", "собер", "принес", "найди", "достань",
                "chop", "gather", "collect", "get me");
        if (!mentionsWood || !asksToGather) {
            return false;
        }

        if (!CompanionConfig.CAN_MINE_LOGS.get()) {
            player.sendSystemMessage(AiPlanExecutor.error("В настройках отключена добыча брёвен."));
            return true;
        }

        CompanionEntity companion = CompanionManager.find(player);
        if (companion == null && CompanionConfig.AUTO_SUMMON.get()) {
            CompanionManager.summon(player);
            companion = CompanionManager.find(player);
        }
        if (companion == null) {
            player.sendSystemMessage(AiPlanExecutor.error(
                    "Сначала призови меня командой /ollama summon или включи автопризыв в настройках."
            ));
            return true;
        }

        clear(player);
        WoodTask task = new WoodTask(
                player.serverLevel().getGameTime() + CompanionConfig.MAX_TASK_SECONDS.get() * 20L
        );
        TASKS.put(player.getUUID(), task);
        companion.setWorking(true);
        player.sendSystemMessage(AiPlanExecutor.success(
                "Понял. Иду к ближайшим деревьям и добуду до "
                        + CompanionConfig.MAX_GATHER_BLOCKS.get() + " брёвен. Предметы подберу тебе."
        ));
        return true;
    }

    public static void tick(ServerPlayer player) {
        WoodTask task = TASKS.get(player.getUUID());
        if (task == null) {
            return;
        }
        if (!player.isAlive() || player.isRemoved()) {
            clear(player);
            return;
        }

        CompanionEntity companion = CompanionManager.find(player);
        if (companion == null || companion.isRemoved()) {
            TASKS.remove(player.getUUID());
            player.sendSystemMessage(AiPlanExecutor.error("Не могу найти компаньона. Поручение остановлено."));
            return;
        }

        ServerLevel level = player.serverLevel();
        long now = level.getGameTime();
        collectNearbyDrops(player, companion);

        if (now >= task.deadline) {
            finish(player, companion, task, true);
            return;
        }

        if (task.broken >= CompanionConfig.MAX_GATHER_BLOCKS.get()) {
            finish(player, companion, task, false);
            return;
        }

        if (task.currentTree.isEmpty()) {
            List<BlockPos> tree = findNearestConnectedTree(
                    level, player.blockPosition(), companion.blockPosition(),
                    CompanionConfig.MINING_RADIUS.get(),
                    CompanionConfig.MINING_VERTICAL_RADIUS.get(),
                    CompanionConfig.MAX_GATHER_BLOCKS.get() - task.broken
            );
            if (tree.isEmpty()) {
                finish(player, companion, task, false);
                return;
            }

            tree.sort(Comparator.comparingInt(BlockPos::getY));
            task.currentTree.addAll(tree);
            task.anchor = tree.get(0);
            task.standPosition = findStandPosition(level, task.anchor, companion);
            if (task.standPosition == null) {
                task.currentTree.clear();
                finish(player, companion, task, true);
                return;
            }
            task.lastPathUpdate = 0L;
        }

        Vec3 stand = Vec3.atCenterOf(task.standPosition);
        if (companion.position().distanceToSqr(stand) > 3.2D) {
            if (now - task.lastPathUpdate >= 10L || companion.getNavigation().isDone()) {
                companion.getNavigation().moveTo(
                        stand.x, stand.y, stand.z, CompanionConfig.COMPANION_MOVE_SPEED.get()
                );
                task.lastPathUpdate = now;
            }
            return;
        }

        companion.getNavigation().stop();
        if (now < task.nextChopTick) {
            return;
        }

        BlockPos target = task.currentTree.remove(0);
        if (level.getBlockState(target).is(BlockTags.LOGS)) {
            companion.getLookControl().setLookAt(
                    target.getX() + 0.5D, target.getY() + 0.5D, target.getZ() + 0.5D
            );
            companion.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true);
            if (level.destroyBlock(target, true, companion)) {
                task.broken++;
            }
        }
        task.nextChopTick = now + 4L;
    }

    public static void clear(ServerPlayer player) {
        TASKS.remove(player.getUUID());
        CompanionEntity companion = CompanionManager.find(player);
        if (companion != null) {
            companion.setWorking(false);
            companion.getNavigation().stop();
        }
    }

    public static boolean hasTasks(ServerPlayer player) {
        return TASKS.containsKey(player.getUUID());
    }

    private static void finish(ServerPlayer player, CompanionEntity companion, WoodTask task, boolean timedOut) {
        collectNearbyDrops(player, companion);
        TASKS.remove(player.getUUID());
        companion.setWorking(false);
        companion.getNavigation().stop();

        String message;
        if (timedOut) {
            message = "Время поручения вышло. Успел срубить " + task.broken + " брёвен.";
        } else if (task.broken == 0) {
            message = "Поблизости не нашёл подходящих деревьев в заданном радиусе.";
        } else {
            message = "Готово! Срубил " + task.broken + " брёвен и подобрал выпавшие предметы.";
        }
        player.sendSystemMessage(AiPlanExecutor.success(message));
    }

    private static void collectNearbyDrops(ServerPlayer player, CompanionEntity companion) {
        var area = companion.getBoundingBox().inflate(4.0D, 3.0D, 4.0D);
        for (ItemEntity itemEntity : player.serverLevel().getEntitiesOfClass(ItemEntity.class, area)) {
            ItemStack stack = itemEntity.getItem();
            if (stack.isEmpty()) {
                itemEntity.discard();
                continue;
            }
            player.getInventory().add(stack);
            if (stack.isEmpty()) {
                itemEntity.discard();
            }
        }
    }

    private static List<BlockPos> findNearestConnectedTree(
            ServerLevel level, BlockPos playerPos, BlockPos companionPos,
            int horizontalRadius, int verticalRadius, int limit
    ) {
        BlockPos nearest = null;
        double nearestDistance = Double.MAX_VALUE;

        for (int dx = -horizontalRadius; dx <= horizontalRadius; dx++) {
            for (int dz = -horizontalRadius; dz <= horizontalRadius; dz++) {
                if (dx * dx + dz * dz > horizontalRadius * horizontalRadius) {
                    continue;
                }
                for (int dy = -verticalRadius; dy <= verticalRadius; dy++) {
                    BlockPos candidate = playerPos.offset(dx, dy, dz);
                    if (level.getBlockState(candidate).is(BlockTags.LOGS)) {
                        double distance = candidate.distToCenterSqr(
                                companionPos.getX() + 0.5D,
                                companionPos.getY() + 0.5D,
                                companionPos.getZ() + 0.5D
                        );
                        if (distance < nearestDistance) {
                            nearestDistance = distance;
                            nearest = candidate.immutable();
                        }
                    }
                }
            }
        }

        if (nearest == null) {
            return List.of();
        }

        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        List<BlockPos> result = new ArrayList<>();
        queue.add(nearest);
        visited.add(nearest);

        while (!queue.isEmpty() && result.size() < limit) {
            BlockPos current = queue.removeFirst();
            if (!level.getBlockState(current).is(BlockTags.LOGS)) {
                continue;
            }
            result.add(current);

            for (Direction direction : Direction.values()) {
                BlockPos next = current.relative(direction);
                if (visited.contains(next) || !withinTaskBounds(next, playerPos, horizontalRadius, verticalRadius)) {
                    continue;
                }
                visited.add(next);
                if (level.getBlockState(next).is(BlockTags.LOGS)) {
                    queue.addLast(next);
                }
            }
        }
        return result;
    }

    private static boolean withinTaskBounds(BlockPos pos, BlockPos center, int horizontalRadius, int verticalRadius) {
        int dx = pos.getX() - center.getX();
        int dz = pos.getZ() - center.getZ();
        int dy = pos.getY() - center.getY();
        return dx * dx + dz * dz <= horizontalRadius * horizontalRadius
                && Math.abs(dy) <= verticalRadius;
    }

    private static BlockPos findStandPosition(ServerLevel level, BlockPos log, CompanionEntity companion) {
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (Direction direction : HORIZONTAL) {
            BlockPos candidate = log.relative(direction);
            if (!level.getBlockState(candidate).isAir()
                    || !level.getBlockState(candidate.below()).isSolid()) {
                continue;
            }
            double distance = candidate.distToCenterSqr(
                    companion.getX(), companion.getY(), companion.getZ()
            );
            if (distance < bestDistance) {
                best = candidate.immutable();
                bestDistance = distance;
            }
        }
        return best;
    }

    private static boolean containsAny(String text, String... tokens) {
        for (String token : tokens) {
            if (text.contains(token)) {
                return true;
            }
        }
        return false;
    }

    private static final class WoodTask {
        private final long deadline;
        private final List<BlockPos> currentTree = new ArrayList<>();
        private int broken;
        private long nextChopTick;
        private long lastPathUpdate;
        private BlockPos anchor;
        private BlockPos standPosition;

        private WoodTask(long deadline) {
            this.deadline = deadline;
        }
    }
}
