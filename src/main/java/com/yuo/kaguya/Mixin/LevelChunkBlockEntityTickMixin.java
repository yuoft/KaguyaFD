package com.yuo.kaguya.Mixin;

import com.yuo.kaguya.Item.Prpo.TimeStop.TimeStopManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 冻结：范围内方块实体的 tick（BlockEntityTicker）
 * - 熔炉/高炉/烟熏炉的冶炼进度
 * - 酿造台的酿造进度
 * - 刷怪笼的生成计时
 * - 信标的光束更新
 * - 漏斗的冷却计数（与 HopperFreezeMixin 互补）
 * 原理：isTicking 返回 false，该区块内所有方块实体停止 tick。
 * ⚠️ 影响面较大，某些模组用 isTicking 判断方块实体是否活跃，
 *    返回 false 可能影响它们的逻辑。如遇异常可改为注入
 *    LevelChunk.tickBlockEntities 的 HEAD 并 ci.cancel()。
 */
@Mixin(LevelChunk.class)
public class LevelChunkBlockEntityTickMixin {

    @Inject(method = "isTicking", at = @At("HEAD"), cancellable = true)
    private void kaguya$freezeBlockEntities(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (TimeStopManager.isInRange(pos)) {
            cir.setReturnValue(false);
        }
    }
}