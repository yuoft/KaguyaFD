package com.yuo.kaguya.Menu;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class DanmakuElementSlot extends Slot {
    public DanmakuElementSlot(Container container, int i, int x, int y) {
        super(container, i, x, y);
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        Item item = stack.getItem();
        return item == Items.ICE || item == Items.BLAZE_ROD;
    }
}
