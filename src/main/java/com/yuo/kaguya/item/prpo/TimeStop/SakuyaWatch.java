package com.yuo.kaguya.item.prpo.TimeStop;

import com.yuo.kaguya.item.KaguyaPrpo;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class SakuyaWatch extends KaguyaPrpo {
    public static final String NBT_IS_STOP = "is_stop";

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            if (TimeStopManager.isActive()) {
                // ✅ 发起者再次右键：提前结束时停
                if (player.getUUID().equals(TimeStopManager.getCasterUUID())) {
                    TimeStopManager.stop();
                    level.playSound(null, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.0F, 1F);
                    return InteractionResultHolder.sidedSuccess(stack, false);
                }

                // 其他玩家：提示已激活
                player.displayClientMessage(Component.translatable("info.kaguya.sakuya_watch.start"), false);
                return InteractionResultHolder.fail(stack);
            }

            // 正常开启
            TimeStopManager.start(player);
            stack.getOrCreateTag().putBoolean(NBT_IS_STOP, true);

            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0F, 1F);

            player.getCooldowns().addCooldown(this, 10);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    /** 清除玩家所有 SakuyaWatch 上的时停 NBT 标记 */
    public static void clearStopTag(Player player) {
        for (ItemStack stack : player.getInventory().items) {
            clearSingle(stack);
        }
        for (ItemStack stack : player.getInventory().offhand) {
            clearSingle(stack);
        }
    }

    private static void clearSingle(ItemStack stack) {
        if (stack.getItem() instanceof SakuyaWatch) {
            CompoundTag tag = stack.getTag();
            if (tag != null && tag.contains(NBT_IS_STOP)) {
                tag.putBoolean(NBT_IS_STOP, false);
            }
        }
    }
}