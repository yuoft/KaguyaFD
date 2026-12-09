package com.yuo.kaguya.item;

import com.yuo.kaguya.entity.danmaku.DanmakuBase;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockSource;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LevelEvent;
import org.jetbrains.annotations.NotNull;

public class DanmakuDispenseBehavior extends DefaultDispenseItemBehavior {

    @Override
    protected @NotNull ItemStack execute(BlockSource source, ItemStack stack) {
        ServerLevel level = source.getLevel();
        if (!(stack.getItem() instanceof DanmakuShotItem shotItem)) {
            return super.execute(source, stack);
        }

        Direction direction = source.getBlockState().getValue(DispenserBlock.FACING);
        Position pos = DispenserBlock.getDispensePosition(source);

        // 无 owner 创建弹幕（走 (EntityType, Level) 构造器，不会 NPE）
        DanmakuBase danmaku = new DanmakuBase(DanmakuBase.TYPE, level);
        danmaku.moveTo(pos.x(), pos.y(), pos.z(), 0, 0);

        // 速度方向 = 发射器朝向
        double speed = 1.0D;
        danmaku.setDeltaMovement(direction.getStepX() * speed, direction.getStepY() * speed, direction.getStepZ() * speed);

        // 从物品读取弹幕属性
        danmaku.setDanmakuType(shotItem.getDanmakuType());
        danmaku.setColor(DanmakuShotItem.getDanmakuColor(stack));
        danmaku.setElementType(DanmakuShotItem.getDanmakuElement(stack));
        danmaku.setGravityVelocity(0);
        danmaku.setMaxTicksExisted(DanmakuBase.DEF_MAX_TICKS_EXISTED);

        level.addFreshEntity(danmaku);
        stack.shrink(1);
        level.levelEvent(LevelEvent.PARTICLES_SHOOT, BlockPos.containing(pos), 0);
        return stack;
    }
}