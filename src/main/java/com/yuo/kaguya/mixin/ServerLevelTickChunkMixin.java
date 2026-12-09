package com.yuo.kaguya.mixin;

import com.yuo.kaguya.item.prpo.TimeStop.TimeStopManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 冻结：范围内区块的随机刻（random tick）
 * - 作物/树苗生长
 * - 冰/雪融化
 * - 火焰蔓延/熄灭
 * - 草方块/菌丝蔓延
 * - 铜氧化
 * - 树叶腐烂
 * - 流体随机刻（与 FlowingFluidMixin 互补）
 * 原理：取消 ServerLevel.tickChunk，该区块的随机刻和方块实体 tick 全部跳过。
 * 范围判断：用区块中心到领域中心的水平距离，阈值 RANGE + 16（保守覆盖区块半对角线）。
 * 范围外区块正常 tick。
 */
@Mixin(ServerLevel.class)
public class ServerLevelTickChunkMixin {

    @Inject(method = "tickChunk", at = @At("HEAD"), cancellable = true)
    private void kaguya$freezeChunkTick(LevelChunk chunk, int randomTickSpeed, CallbackInfo ci) {
        if (!TimeStopManager.isActive()) return;

        // 区块中心坐标
        double chunkCenterX = chunk.getPos().getMinBlockX() + 8;
        double chunkCenterZ = chunk.getPos().getMinBlockZ() + 8;
        double dx = chunkCenterX - TimeStopManager.getCenterX();
        double dz = chunkCenterZ - TimeStopManager.getCenterZ();

        // 半径 + 16（区块半对角线约 11.3，16 足够保守）之外的区块不冻结
        double threshold = TimeStopManager.getRange() + 16.0;
        if (dx * dx + dz * dz > threshold * threshold) return;

        ci.cancel();
    }
}