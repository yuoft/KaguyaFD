package com.yuo.kaguya.mixin;

import com.yuo.kaguya.item.prpo.TimeStop.TimeStopManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 冻结：所有继承 ThrowableProjectile 的投射物
 * - 雪球
 * - 鸡蛋
 * - 末影珍珠
 * - 投掷药水（喷溅/滞留）
 * - 经验瓶
 * 原理：取消 tick()，飞行、命中检测、破碎效果全部暂停。
 */
@Mixin(ThrowableProjectile.class)
public abstract class ThrowableProjectileFreezeMixin extends Entity {

    protected ThrowableProjectileFreezeMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void kaguya$freezeThrowable(CallbackInfo ci) {
        if (TimeStopManager.shouldFreeze(this)) {
            ci.cancel();
        }
    }
}