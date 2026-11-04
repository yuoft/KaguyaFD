package com.yuo.kaguya.Item.Prpo.TimeStop;

import com.yuo.kaguya.Item.ModItems;
import com.yuo.kaguya.NetWork.NetWorkHandler;
import com.yuo.kaguya.NetWork.TimeStopPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.FluidState;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TimeStopManager {

    public static final int DURATION_TICKS = 20 * 60; // 1 分钟
    /** 时停领域半径（格） */
    public static final double RANGE = 32.0;

    private static UUID casterUUID = null;
    private static int remainingTicks = 0;

    // 领域中心（固定在发起时的位置）
    private static double centerX, centerY, centerZ;

    private static final List<Runnable> delayedTasks = new ArrayList<>();

    public static boolean isActive() {
        return casterUUID != null && remainingTicks > 0;
    }

    public static UUID getCasterUUID() {
        return casterUUID;
    }

    public static double getCenterX() { return centerX; }
    public static double getCenterY() { return centerY; }
    public static double getCenterZ() { return centerZ; }
    public static double getRange() { return RANGE; }

    /** 实体是否在时停领域内 */
    public static boolean isInRange(Entity entity) {
        if (!isActive()) return false;
        double dx = entity.getX() - centerX;
        double dy = entity.getY() - centerY;
        double dz = entity.getZ() - centerZ;
        return dx * dx + dy * dy + dz * dz <= RANGE * RANGE;
    }

    /** 方块坐标是否在时停领域内（用方块中心点判断） */
    public static boolean isInRange(BlockPos pos) {
        if (!isActive()) return false;
        double dx = (pos.getX() + 0.5) - centerX;
        double dy = (pos.getY() + 0.5) - centerY;
        double dz = (pos.getZ() + 0.5) - centerZ;
        return dx * dx + dy * dy + dz * dz <= RANGE * RANGE;
    }

    public static void start(Player caster) {
        casterUUID = caster.getUUID();
        remainingTicks = DURATION_TICKS;
        // 记录领域中心（固定在发起位置，不跟随玩家移动）
        centerX = caster.getX();
        centerY = caster.getY();
        centerZ = caster.getZ();
        delayedTasks.clear();
        broadcast(true, DURATION_TICKS);
    }

    public static void stop() {
        // 先执行延迟任务，再重置状态
        for (Runnable task : delayedTasks) {
            task.run();
        }
        delayedTasks.clear();

        broadcast(false, 0);

        // ✅ 清除发起者背包中所有 SakuyaWatch 的时停 NBT
        UUID uuid = casterUUID;
        if (uuid != null) {
            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            if (server != null) {
                ServerPlayer caster = server.getPlayerList().getPlayer(uuid);
                if (caster != null) {
                    SakuyaWatch.clearStopTag(caster);
                    caster.level().playSound(null, caster.getX(), caster.getY(), caster.getZ(),
                            SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.0F, 1f);

                    caster.getCooldowns().addCooldown(ModItems.sakuyaWatch.get(), DURATION_TICKS * 2);
                    // ✅ 主动唤醒领域内的流体
                    wakeFluids(caster.serverLevel());
                }
            }
        }

        casterUUID = null;
        remainingTicks = 0;
    }

    public static void tick(ServerLevel level) {
        if (!isActive()) return;
        remainingTicks--;
        if (remainingTicks <= 0) {
            stop();
        }
    }

    /**
     * 添加延迟任务
     */
    public static void addDelayedTask(Runnable task) {
        delayedTasks.add(task);
    }

    /**
     * 该实体是否应被冻结：
     * 1. 时停激活中；
     * 2. 实体在领域范围内；
     * 3. 不是发起者玩家。
     */
    public static boolean shouldFreeze(Entity entity) {
        if (!isActive()) return false;
        if (!isInRange(entity)) return false;
        if (entity instanceof Player player) {
            return !player.getUUID().equals(casterUUID);
        }
        return true;
    }

    /**
     * 只给领域内的玩家发时停包，范围外玩家看不到滤镜
     * */
    private static void broadcast(boolean start, int duration) {
        if (NetWorkHandler.INSTANCE == null) return;
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        UUID caster = start ? casterUUID : null;
        TimeStopPacket packet = new TimeStopPacket(start, duration, centerX, centerY, centerZ, RANGE, caster);

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            boolean send;
            if (start) {
                double dx = player.getX() - centerX;
                double dy = player.getY() - centerY;
                double dz = player.getZ() - centerZ;
                send = dx * dx + dy * dy + dz * dz <= RANGE * RANGE;
            } else {
                send = true; // 结束包发给所有人，无害
            }
            if (send) {
                NetWorkHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), packet);
            }
        }
    }

    /** 遍历领域内的方块，对流体主动排 1 tick 的计划刻 */
    private static void wakeFluids(ServerLevel level) {
        int r = (int) Math.ceil(RANGE);
        BlockPos center = BlockPos.containing(centerX, centerY, centerZ);
        BlockPos min = center.offset(-r, -r, -r);
        BlockPos max = center.offset(r, r, r);

        // 注意：此时 isActive() 已经可能为 false（casterUUID 还没清，但 remainingTicks 为 0）
        // isInRange(pos) 内部调用 isActive()，remainingTicks=0 时返回 false，
        // 所以这里用几何距离直接判断，不走 isInRange
        double rangeSq = RANGE * RANGE;

        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            double dx = (pos.getX() + 0.5) - centerX;
            double dy = (pos.getY() + 0.5) - centerY;
            double dz = (pos.getZ() + 0.5) - centerZ;
            if (dx * dx + dy * dy + dz * dz > rangeSq) continue;

            FluidState fluid = level.getFluidState(pos);
            if (!fluid.isEmpty()) {
                level.scheduleTick(pos, fluid.getType(), 1);
            }
        }
    }
}