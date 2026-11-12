package com.yuo.kaguya.Entity.Mob;

import com.yuo.kaguya.Client.ModSounds;
import com.yuo.kaguya.Item.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**  雾雨魔理沙 (Marisa) - 普通的魔法使*/
public class KirisameMarisa extends KFDBaseMob{
    public KirisameMarisa(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        // 特性：掉落物加成
        if (source.getEntity() instanceof Player) {
            if (this.random.nextFloat() < 0.5f) {
                this.spawnAtLocation(ModItems.danmakuMaterial.get(), Mth.randomBetweenInclusive(random, 4, 16));
            }
        }
    }

    @Override
    public boolean doHurtTarget(Entity entity) {
        boolean attacked = super.doHurtTarget(entity);

        Level level = this.level();

        // 特性：顺手牵羊（攻击玩家时有概率偷走物品并丢在地上）
        if (attacked && entity instanceof Player player && !level.isClientSide) {
            // 10% 概率触发
            if (this.random.nextFloat() < 0.1f) {
                Inventory inventory = player.getInventory();
                int size = inventory.getContainerSize(); // 41 (0-35主背包, 36-39护甲, 40副手)

                // 1. 创建一个包含所有槽位索引的列表并打乱
                List<Integer> slots = new ArrayList<>();
                for (int i = 0; i < size; i++) {
                    slots.add(i);
                }
                Collections.shuffle(slots, new Random(this.random.nextLong()));

                // 2. 遍历打乱后的槽位，找到第一个非空槽位进行偷窃
                for (int slot : slots) {
                    ItemStack stolen = inventory.getItem(slot);
                    if (!stolen.isEmpty()) {
                        ItemStack copy = stolen.copy();
                        // 从玩家背包中扣除该物品
                        inventory.setItem(slot, ItemStack.EMPTY);
                        ItemEntity drop = player.drop(copy, true);
                        if (drop != null) level.addFreshEntity(drop);

                        this.playSound(ModSounds.ITEM_GET.get(), 1.0F, 1.0F);
                        break;
                    }
                }
            }
        }

        return attacked;
    }
}
