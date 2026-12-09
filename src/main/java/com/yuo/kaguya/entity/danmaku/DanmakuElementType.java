package com.yuo.kaguya.entity.danmaku;

import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.HashMap;
import java.util.Map;

/**
 * 元素弹幕，击中后产生对应元素效果
 */
public enum DanmakuElementType {
    NULL("null", 0),
    FIRE("fire", 60), //火：点燃方块，TNT，生物
    ICE("ice", 60), //冰：冻结水源，击中加雪层，生物缓慢
    EARTH("earth", 0), //土：破坏<5硬度方块
    WOOD("wood", 0), //木：催熟作物，草方块骨粉效果
    GOLD("gold", 0), //金：破甲伤害，加速铜氧化；破坏金属矿石
    WATER("water", 0), //水：熄灭火焰，营火,湿润耕地，加速氧化，熄灭点燃生物
    POISON("poison", 100), //毒：枯萎植物，草方块变泥土，生物中毒
    LIGHTNING("lightning", 120), //光：生物发光，回复，放火把
    DARKNESS("darkness", 120), //暗：生物黑暗buff,禁疗，熄灭光源
    ;

    /**
     * 合成台元素槽的物品 → 元素类型映射
     * 玩家放入以下任一物品，输出弹幕会附带对应元素效果。
     * 未列出的物品一律视为 NULL（无元素）。
     */
    private static final Map<Item, DanmakuElementType> ITEM_MAP = new HashMap<>();

    static {
        ITEM_MAP.put(Items.BLAZE_ROD, FIRE); // 烈焰棒
        ITEM_MAP.put(Items.LAVA_BUCKET, FIRE); // 岩浆桶

        ITEM_MAP.put(Items.BLUE_ICE, ICE); // 蓝冰
        ITEM_MAP.put(Items.POWDER_SNOW_BUCKET, ICE); // 细雪桶

        ITEM_MAP.put(Items.GRASS_BLOCK, EARTH); // 草方块

        ITEM_MAP.put(Items.SUSPICIOUS_STEW, WOOD); // 迷之炖菜

        ITEM_MAP.put(Items.GOLD_INGOT, GOLD); // 金锭
        ITEM_MAP.put(Items.IRON_INGOT, GOLD); // 铁锭

        ITEM_MAP.put(Items.WATER_BUCKET, WATER); // 水桶
        ITEM_MAP.put(Items.HEART_OF_THE_SEA, WATER); // 海洋之心

        ITEM_MAP.put(Items.FERMENTED_SPIDER_EYE, POISON); // 发酵蛛眼
        ITEM_MAP.put(Items.PUFFERFISH, POISON); // 河豚

        ITEM_MAP.put(Items.GLOW_INK_SAC, LIGHTNING); // 荧光墨囊
        ITEM_MAP.put(Items.AMETHYST_BLOCK, LIGHTNING); // 紫水晶块

        ITEM_MAP.put(Items.ECHO_SHARD, DARKNESS); // 回响碎片
        ITEM_MAP.put(Items.DRAGON_BREATH, DARKNESS); // 龙息
    }
    private final String name;
    private final int effectTime; //效果时间 tick
    DanmakuElementType(String name, int effectTime){
        this.name = name;
        this.effectTime = effectTime;
    }

    public String getName() {
        return name;
    }

    public int getEffectTime(){ return effectTime; }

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

    /**
     * 物品 → 元素类型映射
     * 每个元素对应一种直观的原版物品，玩家不用查表就能猜出来
     */
    public static DanmakuElementType getTypeForItem(Item item) {
        return ITEM_MAP.getOrDefault(item, NULL);
    }

    public Component getDisplayName() {
        return Component.translatable("info.kaguya.element." + this.name);
    }
}
