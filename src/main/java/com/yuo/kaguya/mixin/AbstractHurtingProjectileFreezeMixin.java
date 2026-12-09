package com.yuo.kaguya.mixin;

import com.yuo.kaguya.item.prpo.TimeStop.TimeStopManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 冻结：所有继承 AbstractHurtingProjectile 的投射物
 * - 小火球（烈焰人）
 * - 大火球（恶魂）
 * - 凋灵之首
 * - 龙息弹（末影龙）
 * 原理：取消 tick()，飞行、命中检测、爆炸全部暂停。
 */
@Mixin(AbstractHurtingProjectile.class)
public abstract class AbstractHurtingProjectileFreezeMixin extends Entity {

    protected AbstractHurtingProjectileFreezeMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void kaguya$freezeHurtingProjectile(CallbackInfo ci) {
        if (TimeStopManager.shouldFreeze(this)) {
            ci.cancel();
        }
    }
}