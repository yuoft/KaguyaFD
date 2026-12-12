package com.yuo.kaguya.entity.mob;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.yuo.kaguya.config.KFDConfig;
import com.yuo.kaguya.entity.danmaku.DanmakuShootHelper;
import com.yuo.kaguya.entity.IceStatueEntity;
import com.yuo.kaguya.item.ModItems;
import com.yuo.kaguya.item.weapon.DanmakuDamageTypes;
import com.yuo.kaguya.item.weapon.IceSword;
import net.minecraft.sounds.SoundEvents;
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
                int freezeDuration = KFDConfig.SERVER.frozenTime.get() * 20; // 冰冻 10 秒
                // === 女仆：原地冻结，不杀死 ===
                if (target instanceof EntityMaid maid) {
                    if (this.level().isClientSide) {
                        // 客户端只播放音效
                        this.playSound(SoundEvents.GLASS_BREAK);
                        return true;
                    }
                    IceSword.setMaidFrozen(maid);
                    this.playSound(SoundEvents.GLASS_BREAK);
                    return true;
                }

                IceStatueEntity iceStatue = IceStatueEntity.buildFrozenStatue(livingTarget, freezeDuration);

                // 移除被攻击的怪物
                if (target instanceof Player player){
                    player.hurt(DanmakuDamageTypes.danmaku(this), Float.MAX_VALUE);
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
