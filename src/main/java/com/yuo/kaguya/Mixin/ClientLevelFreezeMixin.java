package com.yuo.kaguya.Mixin;

import com.yuo.kaguya.Item.Prpo.TimeStop.TimeStopClientState;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 冻结：范围内方块的环境粒子「生成」
 * - 火把烟、灵魂火烟
 * - 水流/岩浆的气泡与飞溅
 * - 雨天/雷暴的环境粒子
 * - 熔炉、营火、信标等方块的粒子
 * 原理：取消 ClientLevel.animateTick，从源头阻止新粒子生成。
 * 注意：只阻止「生成」，已存在的粒子由 ParticleFreezeMixin 冻结。
 */
@Mixin(ClientLevel.class)
public abstract class ClientLevelFreezeMixin {

    // 拦截环境粒子生成
    @Inject(method = "animateTick", at = @At("HEAD"), cancellable = true)
    private void kaguya$freezeAnimateTick(int x, int y, int z, CallbackInfo ci) {
        // 将方块坐标转换为实际位置进行范围判断
        if (TimeStopClientState.isInRange(new Vec3(x, y, z))) {
            ci.cancel();
        }
    }
}