package com.yuo.kaguya.Tile;

import com.yuo.kaguya.Entity.Danmaku.DanmakuColor;
import com.yuo.kaguya.Entity.Danmaku.DanmakuElementType;
import com.yuo.kaguya.Item.*;
import com.yuo.kaguya.Menu.DanmakuCraftMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class DanmakuCraftTile extends BaseContainerBlockEntity {
    //0-无 1-染料格 2-p点 3-基础弹幕 4-输出
    private final NonNullList<ItemStack> stacks = NonNullList.withSize(6, ItemStack.EMPTY);

    public DanmakuCraftTile(BlockPos pos, BlockState state) {
        super(ModTileTypes.DANMAKU_CRAFT.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, DanmakuCraftTile danmakuCraftTile) {
        ItemStack base = danmakuCraftTile.getItem(4); //基础弹幕
        if (base.isEmpty()) {
            danmakuCraftTile.setItem(5, ItemStack.EMPTY);
            return;
        }
        ItemStack thP = danmakuCraftTile.getItem(0); //得分道具
        ItemStack dye = danmakuCraftTile.getItem(1); //染色物品
        ItemStack bigP = danmakuCraftTile.getItem(2); //灵力道具·大
        ItemStack element = danmakuCraftTile.getItem(3); //元素物品
        if (danmakuCraftTile.isInputEmpty()) {
            setOutput(danmakuCraftTile, ItemStack.EMPTY);
            return;
        }

        ItemStack copy = base.copy();
        if (!dye.isEmpty()){
            DanmakuColor color = DanmakuColor.getColorFromDye(dye);
            if (base.getItem() instanceof ModColorCraftItem){ //模组物品染色
                ModColorItemUtils.setColor(copy, color);
                setOutput(danmakuCraftTile, copy);
                return;
            }else {
                DanmakuShotItem.setDanmakuColor(copy, color);
            }
        }
        if (!bigP.isEmpty()){
            float damage = getPPtionDamage(bigP);
            DanmakuShotItem.setDanmakuDamage(copy, damage);
        }
        if (!thP.isEmpty()) copy.setCount(copy.getCount() + thP.getCount());
        if (!element.isEmpty()) DanmakuShotItem.setDanmakuElement(copy, DanmakuElementType.getTypeForItem(element.getItem()));

        setOutput(danmakuCraftTile, copy);
    }

    /** 只有输出内容变化时才写入，避免每 tick 无意义的 setItem 和数据同步 */
    private static void setOutput(DanmakuCraftTile tile, ItemStack output) {
        if (!ItemStack.matches(tile.getItem(5), output)) {
            tile.setItem(5, output);
        }
    }

    /**
     * 获取p点伤害
     */
    private static float getPPtionDamage(ItemStack bigP){
        if (bigP.getItem() == ModItems.bigPotion.get()){ //p点
            return 0.5f * bigP.getCount();
        }
        return 0;
    }

    /**
     * 判断材料格是否有物品
     */
    public boolean isInputEmpty(){
        for (int i = 0; i < 4; i++) {
            if (!stacks.get(i).isEmpty()) return false;
        }
        return true;
    }

    /**
     * 清除输入和基材
     */
    public void clearInputContent() {
        for (int i = 0; i < 5; i++) {
            switch (i) {
                case 0, 2, 4 -> stacks.set(i, ItemStack.EMPTY);   // 得分道具、灵力道具, 基材：全消耗
                case 1 -> stacks.get(i).shrink(1);             // 染料：消耗 1 个
                case 3 -> {                                     // 元素物品
                    ItemStack elementItem = stacks.get(i);
                    if (elementItem.is(Items.WATER_BUCKET) || elementItem.is(Items.LAVA_BUCKET) || elementItem.is(Items.POWDER_SNOW_BUCKET)) {
                        stacks.set(i, new ItemStack(Items.BUCKET));   //返还空桶
                    }else {
                        elementItem.shrink(1);               // 其他元素材料消耗 1 个
                    }
                }
            }
        }
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.kaguya.danmaku_craft");
    }

    @Override
    protected AbstractContainerMenu createMenu(int i, Inventory inventory) {
        return new DanmakuCraftMenu(i, inventory, this);
    }

    @Override
    public int getContainerSize() {
        return 6;
    }

    @Override
    public boolean isEmpty() {
        return stacks.isEmpty();
    }

    @Override
    public ItemStack getItem(int i) {
        return stacks.get(i);
    }

    @Override
    public ItemStack removeItem(int i, int i1) {
        return ContainerHelper.removeItem(stacks, i, i1);
    }

    @Override
    public ItemStack removeItemNoUpdate(int i) {
        return ContainerHelper.takeItem(stacks, i);
    }

    @Override
    public void setItem(int i, ItemStack itemStack) {
        stacks.set(i, itemStack);
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        stacks.clear();
    }
}
