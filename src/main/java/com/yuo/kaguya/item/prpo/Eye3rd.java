package com.yuo.kaguya.item.prpo;

import com.yuo.kaguya.config.KFDConfig;
import com.yuo.kaguya.item.KaguyaPrpo;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;

/**
 * 第三只眼
 */
public class Eye3rd extends KaguyaPrpo {
    //短暂切换为旁观者模式
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.gameMode.changeGameModeForPlayer(GameType.SPECTATOR);
            if (level instanceof ServerLevel serverLevel) {
                MinecraftServer server = serverLevel.getServer();
                server.tell(new TickTask(server.getTickCount() + KFDConfig.SERVER.eye3ApplyTime.get() * 20, () -> {
                    serverPlayer.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
                }));
            }

            player.getCooldowns().addCooldown(this, 10);
            player.displayClientMessage(Component.translatable("info.kaguya.third_eye.mode_change", KFDConfig.SERVER.eye3ApplyTime.get()), true);
        }
        return InteractionResultHolder.pass(stack);
    }

}
