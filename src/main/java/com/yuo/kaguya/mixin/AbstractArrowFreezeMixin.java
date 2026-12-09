package com.yuo.kaguya.mixin;

import com.yuo.kaguya.item.prpo.TimeStop.TimeStopManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 冻结：所有继承 AbstractArrow 的投射物
 * - 普通箭（Arrow）
 * - 药箭（含药水效果）
 * - 光灵箭（SpectralArrow）
 * - 三叉戟（ThrownTrident）
 * 原理：取消 tick()，位置/重力/寿命/碰撞全部暂停；不清零速度，时停结束后沿原轨迹继续飞。
 */
@Mixin(AbstractArrow.class)
public abstract class AbstractArrowFreezeMixin extends Entity {

    protected AbstractArrowFreezeMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void kaguya$freezeArrow(CallbackInfo ci) {
        if (TimeStopManager.shouldFreeze(this)) {
            ci.cancel();   // 只冻结 tick，不清零速度
        }
    }
}