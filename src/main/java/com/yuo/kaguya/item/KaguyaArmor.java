package com.yuo.kaguya.item;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;

public class KaguyaArmor extends ArmorItem {
    public KaguyaArmor(ArmorMaterial material, Type type) {
        super(material, type, new Properties().stacksTo(1));
    }
}
