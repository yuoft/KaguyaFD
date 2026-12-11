package com.yuo.kaguya.compat.maid;

import com.github.tartaricacid.touhoulittlemaid.api.event.InteractMaidEvent;
import com.github.tartaricacid.touhoulittlemaid.api.event.MaidHurtEvent;
import com.github.tartaricacid.touhoulittlemaid.api.event.MaidTickEvent;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.init.InitItems;
import com.yuo.kaguya.item.weapon.IceSword;
import com.yuo.kaguya.network.MaidFrozenSyncPacket;
import com.yuo.kaguya.network.NetWorkHandler;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

@Mod.EventBusSubscriber
public class IceMaidFrozenHandler {

    @SubscribeEvent
    public static void onUseKai(InteractMaidEvent event) {
        EntityMaid maid = event.getMaid();
        if (maid.level().isClientSide) return;

        Item item = event.getStack().getItem();
        if (item == InitItems.SMART_SLAB_EMPTY.get()){ //魂符使用时取消冻结
            unfreeze(maid, maid.getPersistentData());
        }
    }

    @SubscribeEvent
    public static void onLivingTick(MaidTickEvent event) {
        EntityMaid maid = event.getMaid();
        if (maid.level().isClientSide) return;

        CompoundTag data = maid.getPersistentData();
        if (!data.getBoolean(IceSword.KEY_FROZEN)) return;

        // 锁定位置，防止被活塞、爆炸等外力推走
        double x = data.getDouble(IceSword.KEY_POS_X);
        double y = data.getDouble(IceSword.KEY_POS_Y);
        double z = data.getDouble(IceSword.KEY_POS_Z);
        if (maid.distanceToSqr(x, y, z) > 1.0E-4) {
            maid.setPos(x, y, z);
            maid.setDeltaMovement(0, 0, 0);
        }

        // 倒计时
        int remaining = data.getInt(IceSword.KEY_FROZEN_TIME);
        if (remaining > 0) {
            data.putInt(IceSword.KEY_FROZEN_TIME, remaining - 1);
        } else {
            unfreeze(maid, data);
        }
    }

    /**
     * 冻结期间女仆受到的伤害被转换为裂纹等级；不造成真实伤害。
     * 若希望女仆被打碎后直接死亡，可在此分支里调用 maid.hurt(...)。
     */
    @SubscribeEvent
    public static void onLivingHurt(MaidHurtEvent event) {
        EntityMaid maid = event.getMaid();
        if (maid.level().isClientSide) return;

        CompoundTag data = maid.getPersistentData();
        if (!data.getBoolean(IceSword.KEY_FROZEN)) return;

        // 吸收本次伤害
        event.setCanceled(true);

        int crack = data.getInt(IceSword.KEY_CRACK_AMOUNT);
        // 每次受击提升一级裂纹；也可按伤害比例计算
        crack = Math.min(10, crack + 1);
        data.putInt(IceSword.KEY_CRACK_AMOUNT, crack);
        IceSword.syncToTracking(maid);

        // 裂纹满了 → 冰块破碎，解冻且允许死亡（可选逻辑）
        if (crack == 10) {
            unfreeze(maid, data);
            maid.die(event.getSource());
        }
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof EntityMaid maid && maid.getPersistentData().getBoolean(IceSword.KEY_FROZEN)) {
            IceSword.syncToTracking(maid);
        }
    }

    /** 解冻*/
    private static void unfreeze(EntityMaid maid, CompoundTag data) {
        int crackAmount = data.getInt(IceSword.KEY_CRACK_AMOUNT);
        data.putBoolean(IceSword.KEY_FROZEN, false);
        data.putInt(IceSword.KEY_FROZEN_TIME, 0);
        data.putInt(IceSword.KEY_CRACK_AMOUNT, 0);
        maid.setNoAi(false);
        maid.setNoGravity(false);
        maid.noPhysics = false;
        if (crackAmount < 10){ //解冻时按裂纹数造成伤害
            float damage = (float) (maid.getMaxHealth() * (crackAmount / 10.0));
            maid.hurt(maid.damageSources().generic(), damage);
        }

        IceSword.syncToTracking(maid);
        //通知全部玩家
        NetWorkHandler.INSTANCE.send(PacketDistributor.ALL.with(() -> null), new MaidFrozenSyncPacket(maid.getId(), false, 0));
    }
}