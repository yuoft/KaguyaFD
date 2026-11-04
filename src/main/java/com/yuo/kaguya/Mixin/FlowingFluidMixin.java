package com.yuo.kaguya.Mixin;

import com.yuo.kaguya.Item.Prpo.TimeStop.TimeStopManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 冻结：范围内的流体（水、岩浆）流动
 * 原理：取消 FlowingFluid.tick()，流体不再扩散、不再下落。
 * 额外：在取消前重新 scheduleTick(pos, fluid, 5)，
 *      保证时停结束后流体能从冻结位置继续流动，不会「掉队」永久静止。
 * 范围外流体不受影响。
 */
@Mixin(FlowingFluid.class)
public abstract class FlowingFluidMixin {

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void kaguya$freezeFluidTick(Level level, BlockPos pos, FluidState state, CallbackInfo ci) {
        if (level.isClientSide) return;
        if (!TimeStopManager.isInRange(pos)) return;

        // 用 Fluid 重载，内部会正确转换为 Block key
        level.scheduleTick(pos, state.getType(), 5);
        ci.cancel();
    }
}