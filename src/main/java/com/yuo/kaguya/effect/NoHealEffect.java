package com.yuo.kaguya.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * 禁疗：拥有此效果的生物无法通过 heal() 恢复生命值。
 * 效果本身不产生任何 tick 行为，仅作为 Mixin 的判定标记。
 */
public class NoHealEffect extends MobEffect {
    public NoHealEffect() {
        // HARMFUL：HUD 显示为红色负面效果
        super(MobEffectCategory.HARMFUL, 0x1A1A2E);
    }
}