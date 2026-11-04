package com.yuo.kaguya.Proxy;

import com.yuo.kaguya.Client.Screen.DanmakuCraftScreen;
import com.yuo.kaguya.Item.ModColorItemUtils;
import com.yuo.kaguya.Item.ModItems;
import com.yuo.kaguya.Item.Prpo.Hisyaku;
import com.yuo.kaguya.Item.Prpo.SukimaGap;
import com.yuo.kaguya.Item.Prpo.TimeStop.SakuyaWatch;
import com.yuo.kaguya.Item.Weapon.YuukaParasol;
import com.yuo.kaguya.Menu.ModMenuTypes;
import com.yuo.kaguya.KaguyaUtils;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * 客户端属性注册
 */
public class ClientProxy extends CommonProxy {

    @Override
    public void registerHandlers(IEventBus modBus) {
        super.registerHandlers(modBus);
        modBus.addListener(this::clientSetup);
    }

    @SubscribeEvent
    public void clientSetup(final FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            setRemorseRodProperty(ModItems.remorseRod.get());
            setHisyakuProperty(ModItems.hisyaku.get());
            setParasolProperty(ModItems.yuukaParasol.get());
            setSakuyaWatchProperty(ModItems.sakuyaWatch.get());
            MenuScreens.register(ModMenuTypes.DANMAKU_CRAFT.get(), DanmakuCraftScreen::new);
        });
    }

    private void setRemorseRodProperty(Item item){
        ItemProperties.register(item, KaguyaUtils.fa("fix"), (stack, clientWorld, living, i)
                -> living != null && stack.getDamageValue() > 0 ? 1.0F : 0.0F);
    }

    private void setHisyakuProperty(Item item){
        ItemProperties.register(item, KaguyaUtils.fa("water"), (stack, clientWorld, living, i)
                -> living != null && stack.getOrCreateTag().getInt(Hisyaku.NBT_WATER_NUM) > 0 ? 1.0F : 0.0F);
    }

    private void setSakuyaWatchProperty(Item item){
        ItemProperties.register(item, KaguyaUtils.fa("is_stop"), (stack, clientWorld, living, i)
                -> living != null && stack.getOrCreateTag().getBoolean(SakuyaWatch.NBT_IS_STOP) ? 1.0F : 0.0F);
    }

    private void setParasolProperty(Item item){
        ItemProperties.register(item, KaguyaUtils.fa("open"), (stack, clientWorld, living, i)
                -> living != null && YuukaParasol.isOpen(stack) ? 1.0F : 0.0F);
    }
}
