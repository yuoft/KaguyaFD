package com.yuo.kaguya.item.weapon;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.yuo.kaguya.config.KFDConfig;
import com.yuo.kaguya.entity.IceStatueEntity;
import com.yuo.kaguya.item.KaguyaWeapon;
import com.yuo.kaguya.network.MaidFrozenSyncPacket;
import com.yuo.kaguya.network.NetWorkHandler;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.network.PacketDistributor;

public class IceSword extends KaguyaWeapon {
    public static final String KEY_FROZEN = "KaguyaFrozen";
    public static final String KEY_FROZEN_TIME = "KaguyaFrozenTime";
    public static final String KEY_CRACK_AMOUNT = "KaguyaCrackAmount";
    public static final String KEY_POS_X = "KaguyaFrozenX";
    public static final String KEY_POS_Y = "KaguyaFrozenY";
    public static final String KEY_POS_Z = "KaguyaFrozenZ";

    public IceSword() {
        super(Tiers.DIAMOND, -3, new Properties().durability(30));
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity owner) {
        if (!(owner instanceof Player)) return super.hurtEnemy(stack, target, owner);
        if (target instanceof IceStatueEntity) return super.hurtEnemy(stack, target, owner);
//        if (Float.isNaN(target.getHealth())){
//            target.setHealth(target.getMaxHealth());
//        }
        if (target.getHealth() <= 0 || !target.isAlive()) return super.hurtEnemy(stack, target, owner);

        // === 女仆：原地冻结，不杀死 ===
        if (target instanceof EntityMaid maid) {
            if (owner.level().isClientSide) {
                // 客户端只播放音效
                owner.playSound(SoundEvents.GLASS_BREAK);
                return true;
            }
            setMaidFrozen(maid);
            owner.playSound(SoundEvents.GLASS_BREAK);
            return true;
        }

        // === 其他实体：保留原有 IceStatueEntity 逻辑 ===
        IceStatueEntity iceStatue = IceStatueEntity.buildFrozenStatue(target, KFDConfig.SERVER.frozenTime.get() * 20);
        if (iceStatue == null) return super.hurtEnemy(stack, target, owner);

        if (target instanceof Player player) {
            target.hurt(DanmakuDamageTypes.danmaku(owner), Float.MAX_VALUE);
        } else {
            target.remove(RemovalReason.KILLED);
        }

        if (!owner.level().isClientSide) {
            owner.playSound(SoundEvents.GLASS_BREAK);
            owner.level().addFreshEntity(iceStatue);
            return true;
        }

        return super.hurtEnemy(stack, target, owner);
    }

    /** 设置女仆冻结后数据*/
    public static void setMaidFrozen(EntityMaid maid) {
        CompoundTag data = maid.getPersistentData();
        // 若已处于冻结状态，重复命中视为"加深裂纹"（可选，这里默认刷新时间）
        data.putBoolean(KEY_FROZEN, true);
        data.putInt(KEY_FROZEN_TIME, KFDConfig.SERVER.frozenTime.get() * 20);
        data.putInt(KEY_CRACK_AMOUNT, 0);
        // 记录冻结位置，tick 处理器会持续锁定
        data.putDouble(KEY_POS_X, maid.getX());
        data.putDouble(KEY_POS_Y, maid.getY());
        data.putDouble(KEY_POS_Z, maid.getZ());

        // 冻结物理/AI
        maid.setNoAi(true);
        maid.setNoGravity(true);
        maid.noPhysics = true;
        maid.setDeltaMovement(0, 0, 0);
        // 掉到地上再锁定时不会被重力拉回地面
        maid.setPos(maid.getX(), maid.getY(), maid.getZ());
        syncToTracking(maid);
    }

    /** 女仆冻结数据同步*/
    public static void syncToTracking(EntityMaid maid) {
        if (maid.level().isClientSide) return;
        if (!(maid.level() instanceof ServerLevel serverLevel)) return;

        boolean frozen = maid.getPersistentData().getBoolean(KEY_FROZEN);
        int crack = maid.getPersistentData().getInt(KEY_CRACK_AMOUNT);

        MaidFrozenSyncPacket packet = new MaidFrozenSyncPacket(maid.getId(), frozen, crack);
        // 主路径：发送给当前追踪者
        for (ServerPlayer player : serverLevel.getChunkSource().chunkMap.getPlayers(new ChunkPos(maid.blockPosition()), false)) {
            NetWorkHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), packet);
        }
    }
}