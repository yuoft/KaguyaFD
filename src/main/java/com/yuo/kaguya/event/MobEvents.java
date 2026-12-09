package com.yuo.kaguya.event;

import com.yuo.kaguya.entity.IceStatueEntity;
import com.yuo.kaguya.entity.mob.Cirno;
import com.yuo.kaguya.entity.mob.HakureiReimu;
import com.yuo.kaguya.entity.mob.KFDBaseMob;
import com.yuo.kaguya.entity.mob.ModNeutralMob;
import com.yuo.kaguya.entity.ModEntityTypes;
import com.yuo.kaguya.Kaguya;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

@Mod.EventBusSubscriber(modid = Kaguya.MOD_ID, bus = Bus.MOD)
public class MobEvents {

    //实体属性
    @SubscribeEvent
    public static void onRegisterEntitiesAttr(EntityAttributeCreationEvent event) {
        event.put(ModEntityTypes.FROZEN_STATUE.get(), IceStatueEntity.bakeAttributes().build());
        event.put(ModEntityTypes.HAKUREI_REIMU.get(), HakureiReimu.createAttributes().build());
        event.put(ModEntityTypes.KIRISAME_MARISA.get(), KFDBaseMob.createAttributes().build());
        event.put(ModEntityTypes.RUMIA.get(), KFDBaseMob.createAttributes().build());
        event.put(ModEntityTypes.CIRNO.get(), Cirno.createAttributes().build());
        event.put(ModEntityTypes.KOCHIYA_SANAE.get(), ModNeutralMob.createAttributes().build());
        event.put(ModEntityTypes.MORICHIKA_RINNOSUKE.get(), ModNeutralMob.createAttributes().build());
    }

}
