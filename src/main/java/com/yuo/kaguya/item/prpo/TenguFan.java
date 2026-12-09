package com.yuo.kaguya.item.prpo;

import com.yuo.kaguya.entity.danmaku.DanmakuColor;
import com.yuo.kaguya.entity.danmaku.DanmakuElementType;
import com.yuo.kaguya.entity.danmaku.DanmakuShootHelper;
import com.yuo.kaguya.item.KaguyaPrpo;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 天狗的团扇
 */
public class TenguFan extends KaguyaPrpo {

    public TenguFan() {
        super(new Properties().durability(40));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide()) {
            DanmakuShootHelper.shootDanmakuWindPush(level, player, 0.35f, 0.1f, DanmakuColor.ORANGE, DanmakuElementType.random(level.random), 1.0f);
            player.getCooldowns().addCooldown(this, 20);
            player.playSound(SoundEvents.ENCHANTMENT_TABLE_USE);

            if (!player.getAbilities().instabuild) {
                player.getItemInHand(hand).hurtAndBreak(1, player, (p) -> p.broadcastBreakEvent(hand));
            }
        }
        return super.use(level, player, hand);
    }

}
