package com.yuo.kaguya.mixin;

import com.yuo.kaguya.item.prpo.TimeStop.TimeStopClientState;
import net.minecraft.client.particle.Particle;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 冻结：范围内已存在的粒子
 * - 位置、速度、寿命、颜色/大小变化全部停止
 * - 与 ClientLevelFreezeMixin 配合：一个阻止新粒子生成，一个冻结旧粒子
 * 原理：取消 Particle.tick()，粒子位置不再更新，渲染插值结果不变。
 * 范围外粒子正常运动。
 */
@Mixin(Particle.class)
public abstract class ParticleFreezeMixin {

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void kaguya$freezeParticle(CallbackInfo ci) {
        Particle self = (Particle) (Object) this;
        Vec3 pos = self.getPos();
        if (TimeStopClientState.isInRange(pos)) {
            ci.cancel();
        }
    }
}