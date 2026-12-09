package com.yuo.kaguya.client;

import com.yuo.kaguya.Kaguya;
import com.yuo.kaguya.KaguyaUtils;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, Kaguya.MOD_ID);

    public static final RegistryObject<SoundEvent> ATTACK = register("attack");
    public static final RegistryObject<SoundEvent> DEATH = register("death");
    public static final RegistryObject<SoundEvent> HURT = register("hurt");
    public static final RegistryObject<SoundEvent> HURT_PLAYER = register("hurt_player");
    public static final RegistryObject<SoundEvent> ITEM_GET = register("item_get");

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(KaguyaUtils.fa(name)));
    }
}