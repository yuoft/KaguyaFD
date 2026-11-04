package com.yuo.kaguya.Entity.Danmaku;

import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;

public class DanmakuButterfly extends DanmakuBase {
    public static final EntityType<DanmakuButterfly> TYPE = EntityType.Builder.<DanmakuButterfly>of(DanmakuButterfly::new, MobCategory.MISC)
            .sized(0.5F, 0.25F).clientTrackingRange(6).updateInterval(10).noSave().build("danmaku_fly");
    private static final int MAX_TICKS_EXISTED = 2000;

    public DanmakuButterfly(EntityType<? extends ThrowableProjectile> entityType, Level level) {
        super(entityType, level);
        this.danmakuType = DanmakuType.BUTTER_FLY;
    }

    public DanmakuButterfly(Level level, LivingEntity living, DanmakuColor danmakuColor, DanmakuElementType elementType) {
        super(TYPE, level, living);
        this.danmakuType = DanmakuType.BUTTER_FLY;
        this.danmakuColor = danmakuColor;
        this.elementType = elementType;
        this.setDanmakuType(this.danmakuType);
        this.setColor(this.danmakuColor);
        this.setElementType(this.elementType);
        this.setGravityVelocity(0);
        this.setMaxTicksExisted(MAX_TICKS_EXISTED);
    }

    @Override
    public void tick() {
        super.tick();
    }

}
