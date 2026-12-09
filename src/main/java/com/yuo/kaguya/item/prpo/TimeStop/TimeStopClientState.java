package com.yuo.kaguya.item.prpo.TimeStop;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public class TimeStopClientState {

    private static int remainingTicks = 0;
    private static double centerX, centerY, centerZ;
    private static double range = 32.0;
    private static UUID casterUUID = null;

    public static void start(int durationTicks, double cx, double cy, double cz, double r, UUID caster) {
        remainingTicks = durationTicks;
        centerX = cx;
        centerY = cy;
        centerZ = cz;
        range = r;
        casterUUID = caster;
    }

    public static void stop() {
        remainingTicks = 0;
        casterUUID = null;
    }

    public static void tick() {
        if (remainingTicks > 0) {
            remainingTicks--;
            if (remainingTicks <= 0) stop();
        }
    }

    public static boolean isActive() {
        return remainingTicks > 0;
    }

    public static boolean isInRange(Vec3 pos) {
        if (!isActive()) return false;
        double dx = pos.x - centerX;
        double dy = pos.y - centerY;
        double dz = pos.z - centerZ;
        return dx * dx + dy * dy + dz * dz <= range * range;
    }

    public static boolean isInRange(Entity entity) {
        return isInRange(entity.position());
    }

    /**
     * 客户端冻结判断：范围内、非发起者玩家
     */
    public static boolean shouldFreeze(Entity entity) {
        if (!isActive()) return false;
        if (!isInRange(entity)) return false;
        if (entity instanceof Player player) {
            return !player.getUUID().equals(casterUUID);
        }
        return true;
    }
}