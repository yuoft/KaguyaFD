package com.yuo.kaguya;

import com.yuo.kaguya.item.*;
import com.yuo.kaguya.item.food.KaguyaFood;
import com.yuo.kaguya.item.prpo.Hisyaku;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

//创造模式物品栏 实例化
public class ModTabs {
	public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Kaguya.MOD_ID);
	public static final RegistryObject<CreativeModeTab> Kaguya_TAB = TABS.register(Kaguya.MOD_ID + "_tab_item", () -> CreativeModeTab.builder()
			.title(Component.translatable("itemGroup.tab.kaguya.material_or_danmaku"))
			.icon(() -> ModItems.extend.get().getDefaultInstance())
			.displayItems((parameters, output) -> {
				for (RegistryObject<Item> entry : ModItems.ITEMS.getEntries()) {
					Item item = entry.get();
					if (item instanceof KaguyaMaterialItem || item instanceof KaguyaFood || item instanceof BlockItem || item instanceof DanmakuShotItem || item instanceof ModSpawnEgg){
						output.accept(new ItemStack(item));
					}
				}

			}).build());
	public static final RegistryObject<CreativeModeTab> Kaguya_TAB0 = TABS.register(Kaguya.MOD_ID + "_tab_weapon", () -> CreativeModeTab.builder()
			.title(Component.translatable("itemGroup.tab.kaguya.weapon_or_prpo"))
			.icon(() -> ModItems.hisouSword.get().getDefaultInstance())
			.displayItems((parameters, output) -> {
				for (RegistryObject<Item> entry : ModItems.ITEMS.getEntries()) {
					Item item = entry.get();
					if (!(item instanceof KaguyaMaterialItem || item instanceof KaguyaFood || item instanceof BlockItem || item instanceof DanmakuShotItem || item instanceof ModSpawnEgg)){
						if (item == ModItems.fireRatBobe.get()){
							ItemStack stack = new ItemStack(item);
							stack.enchant(Enchantments.FIRE_PROTECTION, 10);
							output.accept(stack);
						}else if (item == ModItems.marisaHead.get()){
							ItemStack stack = new ItemStack(item);
							stack.enchant(Enchantments.ALL_DAMAGE_PROTECTION, 5);
							output.accept(stack);
						}else if (item == ModItems.suwakoHead.get()){
							ItemStack stack = new ItemStack(item);
							stack.enchant(Enchantments.THORNS, 10);
							output.accept(stack);
						}else if (item == ModItems.yuukaParasol.get()){
							ItemStack stack = new ItemStack(item);
							stack.enchant(Enchantments.KNOCKBACK, 3);
							output.accept(stack);
						}else if (item == ModItems.hisyaku.get()){
							ItemStack stack = new ItemStack(item);
							stack.getOrCreateTag().putBoolean(Hisyaku.NBT_WATER, true);
							output.accept(stack);
						}
						else output.accept(new ItemStack(item));
					}
				}

			}).build());
}
