package com.yuo.kaguya.mixin;

import com.github.tartaricacid.touhoulittlemaid.client.entity.GeckoMaidEntity;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.geckolib3.core.event.predicate.AnimationEvent;
import com.github.tartaricacid.touhoulittlemaid.geckolib3.core.molang.context.AnimationContext;
import com.yuo.kaguya.compat.maid.ClientMaidFrozenCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GeckoMaidEntity.class)
public class GeckoMaidEntityAnimationMixin {

    @Inject(method = "setCustomAnimations", at = @At("HEAD"), cancellable = true, remap = false)
    private void kaguya$freezeAllAnimations(AnimationContext context, AnimationEvent event, CallbackInfoReturnable<Boolean> cir) {
        GeckoMaidEntity<?> geckoEntity = (GeckoMaidEntity<?>) (Object) this;
        if (geckoEntity.getMaid().asEntity() instanceof EntityMaid maid) {
            // 从客户端缓存读取冻结状态（与服务端同步包对接）
            if (ClientMaidFrozenCache.isFrozen(maid)) {
                // 直接返回，跳过所有动画更新（控制器评估、头部旋转、硬编码动画等）
                cir.setReturnValue(false); // 返回 false 表示模型无需更新
            }
        }
    }
}