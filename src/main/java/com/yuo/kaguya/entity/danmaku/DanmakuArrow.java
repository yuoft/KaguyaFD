package com.yuo.kaguya.entity.danmaku;

import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;

public class DanmakuArrow extends DanmakuBase {
    public static final EntityType<DanmakuArrow> TYPE = EntityType.Builder.<DanmakuArrow>of(DanmakuArrow::new, MobCategory.MISC)
            .sized(0.25F, 0.25F).clientTrackingRange(6).updateInterval(10).noSave().build("danmaku_arrow");


    public DanmakuArrow(EntityType<? extends ThrowableProjectile> entityType, Level level) {
        super(entityType, level);
        this.danmakuType = DanmakuType.ARROW_SHOT;
    }

    public DanmakuArrow(Level level, LivingEntity living, DanmakuColor danmakuColor, DanmakuElementType elementType) {
        super(TYPE, level, living);
        this.danmakuType = DanmakuType.ARROW_SHOT;
        this.danmakuColor = danmakuColor;
        this.elementType = elementType;
        this.setDanmakuType(this.danmakuType);
        this.setColor(this.danmakuColor);
        this.setElementType(this.elementType);
        this.setGravityVelocity(0);
    }

    @Override
    public void tick() {
        super.tick();
    }
}
