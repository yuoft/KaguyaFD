package com.yuo.kaguya.proxy;

import com.yuo.kaguya.client.render.mob.Bubble.YsmChatBubbleRegister;
import com.yuo.kaguya.config.KFDConfig;
import com.yuo.kaguya.item.DanmakuDispenseBehavior;
import com.yuo.kaguya.item.DanmakuShotItem;
import com.yuo.kaguya.item.ModItems;
import com.yuo.kaguya.network.NetWorkHandler;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.RegistryObject;

public class CommonProxy implements IProxy {
    @Override
    public void registerHandlers(IEventBus modBus) {
        modBus.addListener(this::commonSetup);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        KFDConfig.loadConfig();
        event.enqueueWork(NetWorkHandler::registerMessage);
        event.enqueueWork(this::registerDispenserBehaviors);
        YsmChatBubbleRegister.init();
    }

    /**
     * 发射器物品注册
     */
    private void registerDispenserBehaviors() {
        for (RegistryObject<Item> reg : ModItems.ITEMS.getEntries()) {
            if (reg.get() instanceof DanmakuShotItem) {
                DispenserBlock.registerBehavior(reg.get(), new DanmakuDispenseBehavior());
            }
        }
    }
}
