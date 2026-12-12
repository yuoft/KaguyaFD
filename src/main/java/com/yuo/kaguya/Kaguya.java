package com.yuo.kaguya;

import com.yuo.kaguya.block.ModBlocks;
import com.yuo.kaguya.client.ModSounds;
import com.yuo.kaguya.client.render.mob.Bubble.ModEntityDataSerializers;
import com.yuo.kaguya.config.KFDConfig;
import com.yuo.kaguya.effect.ModEffects;
import com.yuo.kaguya.entity.ModEntityTypes;
import com.yuo.kaguya.item.ModItems;
import com.yuo.kaguya.menu.ModMenuTypes;
import com.yuo.kaguya.proxy.ClientProxy;
import com.yuo.kaguya.proxy.CommonProxy;
import com.yuo.kaguya.proxy.IProxy;
import com.yuo.kaguya.tile.ModTileTypes;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod("kaguya")
public class Kaguya {
	public static final String MOD_ID = "kaguya";
    public static final String ID_GECKO_LIB = "geckolib";
    public static final String ID_CC_API = "cloth_config";
    public static final IProxy proxy = DistExecutor.safeRunForDist(() -> ClientProxy::new, () -> CommonProxy::new);
    @SuppressWarnings("removal")
    public Kaguya() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, KFDConfig.SERVER_CONFIG); //配置文件
        final IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModItems.ITEMS.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        ModTabs.TABS.register(modEventBus);
        ModEntityTypes.ENTITY_TYPES.register(modEventBus);
        ModMenuTypes.MENU_TYPES.register(modEventBus);
        ModTileTypes.BLOCK_ENTITY_TYPES.register(modEventBus);
        ModEffects.EFFECTS.register(modEventBus);
        ModEntityDataSerializers.SERIALIZERS.register(modEventBus);
        ModSounds.SOUNDS.register(modEventBus);
        proxy.registerHandlers(modEventBus);
    }

    /*
    配置项？可视化配置？冰剑等级时间，生物标记，矿物标记范围，穿墙距离，魔理沙帽子额外拾取距离
    掉落女仆卡片？
    boss战。
    特定结构生成？
     */


    /**
     * 检查mod
     * @param modId 模组id
     * @return 存在 true
     */
    public static boolean checkMod(String modId){
        return ModList.get().isLoaded(modId);
    }
}
