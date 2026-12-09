package com.yuo.kaguya.effect;

import com.yuo.kaguya.Kaguya;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, Kaguya.MOD_ID);

    public static final Supplier<MobEffect> diffusion = EFFECTS.register("diffusion", DiffusionEffect::new);
    public static final Supplier<MobEffect> homing = EFFECTS.register("homing", HomingEffect::new);
    public static final Supplier<MobEffect> expand = EFFECTS.register("expand", ExpandEffect::new);
    public static final RegistryObject<MobEffect> NO_HEAL = EFFECTS.register("no_heal", NoHealEffect::new);
}
