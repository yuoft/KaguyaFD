package com.yuo.kaguya.mixin;

import com.yuo.kaguya.item.prpo.TimeStop.TimeStopManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.BooleanSupplier;

/**
 * 冻结：漏斗（Hopper）的物品传输
 * - 从上方容器吸取物品
 * - 向下方/侧方容器推送物品
 * 原理：取消 tryMoveItems，返回「未移动」。
 * ⚠️ 当前用的是 TimeStopManager.isActive()，是全局判断，
 *    会导致范围外的漏斗也被冻结。建议改为 TimeStopManager.isInRange(pos)，
 *    与其它 Mixin 保持一致，只冻结领域内的漏斗。
 */
@Mixin(HopperBlockEntity.class)
public class HopperFreezeMixin {

    @Inject(method = "tryMoveItems", at = @At("HEAD"), cancellable = true)
    private static void kaguya$freezeHopper(Level level, BlockPos pos, BlockState state, HopperBlockEntity hopperBlockEntity, BooleanSupplier booleanSupplier, CallbackInfoReturnable<Boolean> cir) {
        if (TimeStopManager.isInRange(pos)) {
            cir.setReturnValue(false); // 本次尝试移动物品直接返回“未移动”
        }
    }
}