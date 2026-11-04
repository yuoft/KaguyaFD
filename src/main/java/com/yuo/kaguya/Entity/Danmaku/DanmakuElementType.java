package com.yuo.kaguya.Entity.Danmaku;

import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * 元素弹幕，击中后产生对应元素效果
 */
public enum DanmakuElementType {
    NULL("null"),
    FIRE("fire"),
    ICE("ice"),
    ;

    private final String name;
    DanmakuElementType(String name){
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public static DanmakuElementType random(RandomSource random) {
        return getType(random.nextInt(getLength()));
    }

    public static int getLength() {
        return values().length;
    }

    public static DanmakuElementType getType(int index) {
        if (index < 0 || index >= values().length) {
            return NULL;
        }
        return values()[index];
    }

    public static DanmakuElementType getType(String name) {
        for (DanmakuElementType type : values()) {
            if (type.getName().equals(name)) {
                return type;
            }
        }
        return NULL;
    }

    public static DanmakuElementType getTypeForItem(Item item) {
        if (item == Items.BLAZE_ROD) return FIRE;
        if (item == Items.ICE) return ICE;
        return NULL;
    }
}
