package com.yuo.kaguya.item.armor;

import com.yuo.kaguya.config.KFDConfig;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 火鼠的皮衣
 */
public class FireRatRobe extends ArmorItem {
    public FireRatRobe() {
        super(ModArmorMaterials.FIRE_RAT, Type.CHESTPLATE, new Properties().stacksTo(1).durability(232).fireResistant());
    }

    @SuppressWarnings("removal")
    @Override
    public void onArmorTick(ItemStack stack, Level level, Player player) {
        if (!player.isCreative() && player.getRemainingFireTicks() > 0) {
            player.extinguishFire();
            stack.hurtAndBreak(1, player, e -> e.broadcastBreakEvent(EquipmentSlot.HEAD));
        }
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity living, LivingEntity player) {
        living.setSecondsOnFire(KFDConfig.SERVER.fireLivingTime.get());
        return super.hurtEnemy(stack, living, player);
    }
}
