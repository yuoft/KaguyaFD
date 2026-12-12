package com.yuo.kaguya.menu;

import com.yuo.kaguya.item.DanmakuShotItem;
import com.yuo.kaguya.item.ModItems;
import com.yuo.kaguya.tile.DanmakuCraftTile;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class DanmakuCraftMenu extends AbstractContainerMenu {
    private final DanmakuCraftTile tile;
    private final Player player;
    private final Level level;

    public DanmakuCraftMenu(int id, Inventory inventory, FriendlyByteBuf buf) {
        this(id, inventory, (Container)inventory.player.level().getBlockEntity(buf.readBlockPos()));
    }

    public DanmakuCraftMenu(int id, Inventory inventory, Container tile){
        super(ModMenuTypes.DANMAKU_CRAFT.get(), id);
        this.tile = (DanmakuCraftTile) tile;
        this.player = inventory.player;
        this.level = inventory.player.level();

        //升级材料
        this.addSlot(new DanmakuTHSlot(tile, 0, 88, 17));
        this.addSlot(new DanmakuColorSlot(tile, 1, 88, 35));
        this.addSlot(new DanmakuPPotionSlot(tile, 2, 88, 53));

        this.addSlot(new DanmakuElementSlot(tile, 3, 110, 53)); //元素升级材料
        this.addSlot(new DanmakuSlot(tile, 4, 110, 17)); //待升级弹幕
        this.addSlot(new ResultSlot(player, tile, 5, 146, 35)); //输出

        int k;
        for(k = 0; k < 3; ++k) {
            for(int j = 0; j < 9; ++j) {
                this.addSlot(new Slot(inventory, j + k * 9 + 9, 48 + j * 18, 84 + k * 18));
            }
        }

        for(k = 0; k < 9; ++k) {
            this.addSlot(new Slot(inventory, k, 48 + k * 18, 142));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotId) {
        ItemStack stack = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotId);
        if (slot.hasItem()) {
            ItemStack slotItem = slot.getItem();
            stack = slotItem.copy();
            if (slotId >= 6 && slotId < 42) {
                if (slotItem.getItem() instanceof DanmakuShotItem){
                    if (!this.moveItemStackTo(slotItem, 4, 5, false)) {
                        return ItemStack.EMPTY;
                    }
                }else if (slotItem.getItem() instanceof DyeItem){
                    if (!this.moveItemStackTo(slotItem, 1, 2, false)) {
                        return ItemStack.EMPTY;
                    }
                }else if (slotItem.getItem() == ModItems.bigPotion.get()){
                    if (!this.moveItemStackTo(slotItem, 2, 3, false)) {
                        return ItemStack.EMPTY;
                    }
                }else if (slotItem.getItem() == ModItems.thPotion.get()){
                    if (!this.moveItemStackTo(slotItem, 0, 1, false)) {
                        return ItemStack.EMPTY;
                    }
                }
            } else if (!this.moveItemStackTo(slotItem, 6, 41, false)) {
                return ItemStack.EMPTY;
            }

            if (slotItem.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (slotItem.getCount() == stack.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, slotItem);
        }

        return stack;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }
}
