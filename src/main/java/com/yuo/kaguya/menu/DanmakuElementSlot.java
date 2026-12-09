package com.yuo.kaguya.menu;

import com.yuo.kaguya.entity.danmaku.DanmakuElementType;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class DanmakuElementSlot extends Slot {
    public DanmakuElementSlot(Container container, int i, int x, int y) {
        super(container, i, x, y);
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return DanmakuElementType.getTypeForItem(stack.getItem()) != DanmakuElementType.NULL;
    }
}
