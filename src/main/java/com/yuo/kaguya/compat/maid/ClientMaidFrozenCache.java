package com.yuo.kaguya.compat.maid;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** 缓存女仆冻结状态*/
public class ClientMaidFrozenCache {
    private static final Map<Integer, FrozenState> CACHE = new ConcurrentHashMap<>();
    private static final Map<Integer, Long> LAST_UPDATE = new ConcurrentHashMap<>();
    private static final long EXPIRE_MS = 30_000L;

    public record FrozenState(boolean frozen, int crackAmount) {}

    public static void put(int maidId, boolean frozen, int crackAmount) {
        if (!frozen && crackAmount <= 0) {
            CACHE.remove(maidId);
            LAST_UPDATE.remove(maidId);
        } else {
            CACHE.put(maidId, new FrozenState(frozen, crackAmount));
            LAST_UPDATE.put(maidId, System.currentTimeMillis());
        }
    }

    /** 是否冻结*/
    public static boolean isFrozen(EntityMaid maid) {
        cleanupIfExpired(maid.getId());
        FrozenState s = CACHE.get(maid.getId());
        return s != null && s.frozen();
    }

    /** 获取裂纹次数*/
    public static int getCrackAmount(EntityMaid maid) {
        cleanupIfExpired(maid.getId());
        FrozenState s = CACHE.get(maid.getId());
        return s != null ? s.crackAmount() : 0;
    }

    /** 清理缓存*/
    private static void cleanupIfExpired(int maidId) {
        Long last = LAST_UPDATE.get(maidId);
        if (last != null && System.currentTimeMillis() - last > EXPIRE_MS) {
            CACHE.remove(maidId);
            LAST_UPDATE.remove(maidId);
        }
    }
}