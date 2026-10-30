package com.yuo.kaguya.Item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.util.Lazy;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class ModSpawnEgg extends Item {
    private final RegistryObject<? extends EntityType<?>> entityTypeSupplier;
    private final int backgroundColor;
    private final int highlightColor;

    public ModSpawnEgg(final RegistryObject<? extends EntityType<?>> entityTypeSupplier, int backgroundColorIn, int highlightColorIn) {
        super(new Properties());
        this.entityTypeSupplier = entityTypeSupplier;
        backgroundColor = backgroundColorIn;
        highlightColor = highlightColorIn;
    }

    public EntityType<?> getType() {
        return this.entityTypeSupplier.get();
    }

    /** 实例方法，读取当前刷怪蛋自己的颜色 */
    public int getColor(ItemStack stack, int i) {
        return i == 0 ? this.backgroundColor : this.highlightColor;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        ItemStack stack = context.getItemInHand();
        Player player = context.getPlayer();
        Level world = context.getLevel();
        BlockPos blockPos = context.getClickedPos();
        if (!world.isClientSide) {
            Direction face = context.getClickedFace();
            BlockState state = world.getBlockState(blockPos);
            BlockPos blockpos1;
            if (state.getCollisionShape(world, blockPos).isEmpty()) {
                blockpos1 = blockPos;
            } else {
                blockpos1 = blockPos.relative(face);
            }

            EntityType<?> entitytype = this.getType();
            if (entitytype.spawn((ServerLevel) world, stack, player, blockpos1, MobSpawnType.SPAWN_EGG, true,
                    !Objects.equals(blockPos, blockpos1) && face == Direction.UP) != null) {
                stack.shrink(1);
            }

            return InteractionResult.CONSUME;
        }
        return super.useOn(context);
    }
}
