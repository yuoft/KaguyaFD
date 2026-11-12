package com.yuo.kaguya.Entity.Mob;

import com.github.tartaricacid.touhoulittlemaid.api.entity.IMaid;
import com.yuo.kaguya.Entity.Danmaku.DanmakuColor;
import com.yuo.kaguya.Entity.Danmaku.DanmakuElementType;
import com.yuo.kaguya.Entity.Danmaku.DanmakuShootHelper;
import com.yuo.kaguya.Entity.Danmaku.DanmakuType;
import com.yuo.kaguya.Entity.IceStatueEntity;
import com.yuo.kaguya.Entity.ModEntityTypes;
import com.yuo.kaguya.Item.ModItems;
import com.yuo.kaguya.Item.Weapon.DanmakuDamageTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** 琪露诺 (Cirno) - 冰之妖精 / ⑨*/
public class Cirno extends KFDBaseMob {
    // 记录是否已经触发过濒死冰冻技能，确保只触发一次
    private boolean hasTriggeredLowHealthFreeze = false;

    public Cirno(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();

        this.targetSelector.addGoal(0, new NearestAttackableTargetGoal<>(this, Frog.class, false));
    }

    @Override
    public void tick() {
        super.tick();

        if (getEffect(MobEffects.MOVEMENT_SLOWDOWN) != null){
            removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        }
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean b) {
        super.dropCustomDeathLoot(source, looting, b);
        if (random.nextDouble() < 0.2 + looting * 0.05)
            this.spawnAtLocation(ModItems.icicleSword.get(), 1);
    }


    @Override
    public boolean doHurtTarget(Entity target) {
        // 执行原攻击逻辑
        boolean attacked = super.doHurtTarget(target);

        if (attacked && !this.level().isClientSide) {
            // 1. 若攻击成功，且目标为青蛙，且目标已死亡（刚被本次攻击杀死）
            if (target instanceof Frog frog && frog.isDeadOrDying()) {
                this.spawnAtLocation(ModItems.frozenFrog.get());
            }

            // 2. 新技能：生命值低于 5% 时，攻击怪物触发冰剑冰冻
            // 条件：没触发过、血量 <= 5%、目标是活着的生物、目标不是冰雕
            if (!hasTriggeredLowHealthFreeze && this.getHealth() <= this.getMaxHealth() * 0.05f
                    && target instanceof LivingEntity livingTarget && !(target instanceof IceStatueEntity)) {

                hasTriggeredLowHealthFreeze = true; // 标记已触发

                // 借用冰剑的冰冻逻辑
                int freezeDuration = 200; // 冰冻 10 秒
                String modelId = "";
                if (target instanceof IMaid maid) {
                    modelId = maid.getModelId();
                }

                IceStatueEntity iceStatue = IceStatueEntity.buildFrozenStatue(livingTarget, freezeDuration, modelId);

                // 移除被攻击的怪物
                if (target instanceof Player player){
                    target.hurt(DanmakuDamageTypes.danmaku(this), Float.MAX_VALUE);
                }else target.remove(RemovalReason.KILLED);

                // 播放碎冰音效并在原地生成冰雕
                this.playSound(SoundEvents.GLASS_BREAK, 1.0F, 1.0F);
                this.level().addFreshEntity(iceStatue);
            }
        }

        return attacked;
    }

    @Override
    public boolean hurt(DamageSource source, float value) {
        boolean hurt = super.hurt(source, value);
        if (hurt && !this.level().isClientSide) {
            Entity attacker = source.getEntity();
            // 1. 被动：反伤减速
            if (tickCount % 60 == 0 && random.nextDouble() < 0.5f && attacker instanceof LivingEntity living ) {
                living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
            }

            if (tickCount % 5 == 0 && this.random.nextFloat() < 0.3f) {
                DanmakuShootHelper.shootCirnoXZCircleDanmaku(this.level(), this);
            }
        }
        return hurt;
    }
}
