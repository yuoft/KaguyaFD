package com.yuo.kaguya.Proxy;

import com.yuo.kaguya.Config;
import com.yuo.kaguya.NetWork.NetWorkHandler;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

public class CommonProxy implements IProxy {
    @Override
    public void registerHandlers(IEventBus modBus) {
        modBus.addListener(this::commonSetup);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        Config.loadConfig();
        event.enqueueWork(NetWorkHandler::registerMessage);
    }
}
