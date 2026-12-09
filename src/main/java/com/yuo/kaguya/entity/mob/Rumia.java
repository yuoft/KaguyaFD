package com.yuo.kaguya.entity.mob;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;

import java.util.List;

/** 露米娅 (Rumia) - 宵暗的妖怪*/
public class Rumia extends KFDBaseMob{
    public Rumia(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();
        Level level = this.level();
        if (tickCount % 200 == 0 && level.getBrightness(LightLayer.BLOCK, blockPosition()) < 5 && random.nextDouble() < 0.2) {
            // 黑暗环境下给周围玩家施加失明
            List<Player> players = level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(5.0));
            for (Player p : players) {
                p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0, false, false));
            }
        }
    }
}
