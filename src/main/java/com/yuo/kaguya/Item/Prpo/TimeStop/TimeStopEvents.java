package com.yuo.kaguya.Item.Prpo.TimeStop;

import com.yuo.kaguya.Kaguya;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;

@Mod.EventBusSubscriber(modid = Kaguya.MOD_ID)
public class TimeStopEvents {

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        Player player = event.getEntity();
        if (!TimeStopManager.isActive()) {
            SakuyaWatch.clearStopTag(player);
        }
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();

        boolean freeze = entity.level().isClientSide ? TimeStopClientState.shouldFreeze(entity) : TimeStopManager.shouldFreeze(entity);

        if (freeze) {
            if (entity.invulnerableTime > 0) {
                entity.invulnerableTime = 0;
            }
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.level instanceof ServerLevel serverLevel)) return;

        UUID caster = TimeStopManager.getCasterUUID();
        if (caster == null) return;
        ServerPlayer casterPlayer = serverLevel.getServer().getPlayerList().getPlayer(caster);
        if (casterPlayer == null || casterPlayer.serverLevel() != serverLevel) return;

        TimeStopManager.tick(serverLevel);
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (!TimeStopManager.isActive()) return;
        if (!(event.getSource().getEntity() instanceof Player attacker)) return;
        if (!attacker.getUUID().equals(TimeStopManager.getCasterUUID())) return;
        if (event.getEntity() == attacker) return;

        // 目标在领域外 → 正常结算，不延迟
        if (!TimeStopManager.isInRange(event.getEntity())) return;

        LivingEntity target = event.getEntity();
        float amount = event.getAmount();
        DamageSource source = event.getSource();

        event.setCanceled(true);

        TimeStopManager.addDelayedTask(() -> {
            if (target.isAlive()) {
                target.invulnerableTime = 0;
                target.hurt(source, amount);
            }
        });
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!TimeStopManager.isActive()) return;

        BlockPos pos = event.getPos();
        // 方块在领域外 → 正常破坏
        if (!TimeStopManager.isInRange(pos)) return;

        Player player = event.getPlayer();
        if (player.getUUID().equals(TimeStopManager.getCasterUUID())) {
            event.setCanceled(true);
            Level level = (Level) event.getLevel();
            TimeStopManager.addDelayedTask(() -> level.destroyBlock(pos, true, player));
        } else {
            event.setCanceled(true);
        }
    }
}