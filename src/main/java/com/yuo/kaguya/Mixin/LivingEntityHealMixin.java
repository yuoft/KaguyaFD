package com.yuo.kaguya.Mixin;

import com.yuo.kaguya.Effect.ModEffects;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityHealMixin {

    @Inject(method = "heal", at = @At("HEAD"), cancellable = true)
    private void kaguya$blockHeal(float amount, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.hasEffect(ModEffects.NO_HEAL.get())) {
            if (self instanceof Player player && !self.level().isClientSide) {
                player.displayClientMessage(Component.translatable("info.kaguya.no_heal.blocked").withStyle(ChatFormatting.RED), true);
            }
            ci.cancel();
        }
    }
}