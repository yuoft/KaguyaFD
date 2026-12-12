package com.yuo.kaguya.item.prpo;

import com.yuo.kaguya.config.KFDConfig;
import com.yuo.kaguya.item.KaguyaPrpo;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 第三只眼
 */
@Mod.EventBusSubscriber
public class Eye3rd extends KaguyaPrpo {
    /** 待恢复任务：UUID -> (原模式, 剩余 tick) */
    private static final Map<UUID, PendingRestore> PENDING = new ConcurrentHashMap<>();
    /** 剩余多少 tick 时提示（3 秒 = 60 tick） */
    private static final int WARN_THRESHOLD_TICKS = 3 * 20;
    private record PendingRestore(GameType originalMode, int remainingTicks) {}

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            GameType original = sp.gameMode.getGameModeForPlayer();
            Integer time = KFDConfig.SERVER.eye3ApplyTime.get();

            // 已经是旁观者或已在倒计时中，不重复触发
            if (original == GameType.SPECTATOR || PENDING.containsKey(sp.getUUID())) {
                return InteractionResultHolder.pass(stack);
            }

            sp.setGameMode(GameType.SPECTATOR);
            sp.onUpdateAbilities();

            sp.playNotifySound(SoundEvents.ENDER_PEARL_THROW, SoundSource.PLAYERS, 1.0F, 1.2F);
            int delayTicks = time * 20;
            PENDING.put(sp.getUUID(), new PendingRestore(original, delayTicks));

            player.getCooldowns().addCooldown(this, 10);
            player.displayClientMessage(Component.translatable("info.kaguya.third_eye.mode_change", time), true);
        }

        return InteractionResultHolder.success(stack);
    }

    /** 每 tick 递减；到期时恢复原模式 */
    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || PENDING.isEmpty()) return;

        Iterator<Map.Entry<UUID, PendingRestore>> it = PENDING.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, PendingRestore> entry = it.next();
            PendingRestore task = entry.getValue();

            if (task.remainingTicks() == WARN_THRESHOLD_TICKS) {
                ServerPlayer p = event.getServer().getPlayerList().getPlayer(entry.getKey());
                if (p != null && !p.hasDisconnected()
                        && p.gameMode.getGameModeForPlayer() == GameType.SPECTATOR) {
                    p.displayClientMessage(Component.translatable("info.kaguya.third_eye.mode_change_soon", 3), true);
                    p.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.5F);
                }
            }

            int remaining = task.remainingTicks() - 1;
            if (remaining > 0) {
                // 写回新剩余时间
                entry.setValue(new PendingRestore(task.originalMode(), remaining));
                continue;
            }

            // 到期
            it.remove();
            ServerPlayer player = event.getServer().getPlayerList().getPlayer(entry.getKey());
            if (player == null || player.hasDisconnected()) continue;

            // 玩家在倒计时期间可能手动改了模式，只在仍是旁观者时恢复
            if (player.gameMode.getGameModeForPlayer() == GameType.SPECTATOR) {
                player.setGameMode(task.originalMode());
                player.onUpdateAbilities();
                player.playNotifySound(SoundEvents.ENDER_EYE_DEATH, SoundSource.PLAYERS, 1.0F, 0.9F);
            }
            player.displayClientMessage(Component.translatable("info.kaguya.third_eye.mode_change_end"), true);
        }
    }

    /** 玩家下线时移除任务，避免残留；上线后不会被强制恢复 */
    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        PENDING.remove(event.getEntity().getUUID());
    }
}