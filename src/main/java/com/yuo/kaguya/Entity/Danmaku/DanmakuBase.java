package com.yuo.kaguya.Entity.Danmaku;

import com.yuo.kaguya.Effect.ModEffects;
import com.yuo.kaguya.Entity.ModEntityTypes;
import com.yuo.kaguya.Item.Prpo.TimeStop.TimeStopManager;
import com.yuo.kaguya.Item.Weapon.DanmakuDamageTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class DanmakuBase extends ThrowableProjectile {
    public static final EntityType<DanmakuBase> TYPE = EntityType.Builder.<DanmakuBase>of(DanmakuBase::new, MobCategory.MISC)
            .sized(0.25F, 0.25F).clientTrackingRange(6).updateInterval(10).noSave().build("danmaku");

    protected int MAX_TICKS_EXISTED; //生命周期
    public static final int DEF_MAX_TICKS_EXISTED = 200; //生命周期
    protected DanmakuType danmakuType;
    protected DanmakuColor danmakuColor;
    protected DanmakuElementType elementType;
    protected boolean isDanmakuPierce; //是否在击中实体后销毁
    protected boolean isSpawnFlower; //是否在落在草地后生成花
    private boolean isDiffusionSpawned; //是否由扩散效果生成
    private boolean isHomingTarget; //是否可以追踪目标
    private LivingEntity homingTarget; // 追踪目标
    protected static final EntityDataAccessor<Integer> DANMAKU_TYPE = SynchedEntityData.defineId(DanmakuBase.class, EntityDataSerializers.INT); //弹幕类型--圆，方，星。。。
    protected static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(DanmakuBase.class, EntityDataSerializers.INT); //弹幕颜色
    protected static final EntityDataAccessor<Integer> EXPAND = SynchedEntityData.defineId(DanmakuBase.class, EntityDataSerializers.INT); //弹幕大小
    protected static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData.defineId(DanmakuBase.class, EntityDataSerializers.FLOAT); //弹幕攻击伤害
    protected static final EntityDataAccessor<Float> GRAVITY = SynchedEntityData.defineId(DanmakuBase.class, EntityDataSerializers.FLOAT); //重力
    protected static final EntityDataAccessor<Integer> ELEMENT_TYPE = SynchedEntityData.defineId(DanmakuBase.class, EntityDataSerializers.INT); //弹幕元素

    public DanmakuBase(EntityType<? extends ThrowableProjectile> entityType, Level level) {
        super(entityType, level);
        if (danmakuType == null)
            this.danmakuType = DanmakuType.TINY_BALL;
        if (elementType == null)
            this.elementType = DanmakuElementType.NULL;
    }

    public DanmakuBase(EntityType<? extends ThrowableProjectile> entityType, Level level, LivingEntity living) {
        super(entityType, living, level);
        if (danmakuType == null)
            this.danmakuType = DanmakuType.TINY_BALL;
        if (elementType == null)
            this.elementType = DanmakuElementType.NULL;
    }

    public DanmakuBase(Level level, LivingEntity living, DanmakuType danmakuType, DanmakuColor danmakuColor, DanmakuElementType elementType) {
        this(TYPE, level, living);
        this.danmakuType = danmakuType;
        this.danmakuColor = danmakuColor;
        this.elementType = elementType;
        this.setDanmakuType(this.danmakuType);
        this.setElementType(this.elementType);
        MobEffectInstance effect = living.getEffect(ModEffects.expand.get());
        if (effect != null)
            this.setExpand(effect.getAmplifier() + 2);
        this.setColor(this.danmakuColor);
        this.setGravityVelocity(0);
        this.setMaxTicksExisted(DEF_MAX_TICKS_EXISTED);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result); // 调用父类方法

        Entity entity = result.getEntity();
        if (entity == this || entity == this.getOwner()) {
            return;
        }
        Level level = this.level();

        if (!(entity instanceof LivingEntity target)) return;
        LivingEntity owner = this.getOwner() instanceof LivingEntity le ? le : null;
        // 有 owner 用弹幕伤害源，无 owner（发射器）用 generic
        DamageSource damageSource = owner != null ? DanmakuDamageTypes.danmaku(target, owner) : this.damageSources().generic();

        // 设置最后攻击者
        if (owner != null) target.setLastHurtByMob(owner);
        // 应用伤害
        float damage = getDamage();
        DanmakuElementType element = getElementType();
        // 金：破甲（无视 50% 护甲减伤）
        if (element == DanmakuElementType.GOLD) {
            damage = DanmakuEffectUtil.applyGoldArmorPiercing(target, damage);
        }

        // 圣光：对不死生物双倍伤害
        if (element == DanmakuElementType.LIGHTNING && target.getMobType() == MobType.UNDEAD) {
            damage *= 2.0F;
        }
        if (target.hurt(damageSource, damage)) {
            // 触发玩家攻击成功事件（如果攻击者是玩家）
            if (target != owner && target instanceof Player && owner instanceof ServerPlayer && !this.isSilent()) {
                ((ServerPlayer) owner).connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.ARROW_HIT_PLAYER, 0.0F));
            }

            if (!level.isClientSide) {
                this.knockbackTarget(target);
                this.doDamageEffects(owner, target);

                if (owner != null){
                    if (element == DanmakuElementType.LIGHTNING && owner.isAlive()) {
                        DanmakuEffectUtil.healOwnerOnLightHit(owner, level);
                    }
                    if (!isDiffusionSpawned() && owner.isAlive()) {
                        MobEffectInstance effect = owner.getEffect(ModEffects.diffusion.get());
                        if (effect != null) {
                            int extraCount = Math.min((effect.getAmplifier() + 1) * 2, 20); //限制buff X级
                            DanmakuEffectUtil.spawnDiffusionDanmaku(owner, level, extraCount, this);
                        }
                    }
                }
                if (!isDanmakuPierce()) {
                    this.discard();
                }
            }
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);

        BlockPos pos = result.getBlockPos();
        Level level = level();
        if (level.isClientSide) return;

        BlockState state = level.getBlockState(pos);

        // 生成花朵
        if (state.getBlock() == Blocks.GRASS_BLOCK && this.isSpawnFlower) {
            BlockPos above = pos.above();
            DanmakuColor color = this.getColor();
            BlockState flowerByColor = DanmakuEffectUtil.getFlowerByColor(color, random);
            level.setBlockAndUpdate(above, flowerByColor);
            this.discard();
            return;
        }

        // 元素效果
        DanmakuElementType elementType = getElementType();
        DanmakuEffectUtil.applyElementEffects(result, elementType, this);
    }

    @Override
    public void tick() {
        if (TimeStopManager.shouldFreeze(this)) {
            return;
        }
        super.tick();
        Level level = this.level();

        // ✅ 手动检测流体命中（onHitBlock 对流体不触发）
        if (!this.level().isClientSide && this.isAlive()) {
            BlockPos pos = this.blockPosition();
            FluidState fluid = this.level().getFluidState(pos);
            if (!fluid.isEmpty() && this.getElementType() == DanmakuElementType.ICE) {
                if (fluid.is(FluidTags.WATER)) {
                    this.level().setBlockAndUpdate(pos, Blocks.ICE.defaultBlockState());
                    this.discard();
                    return;
                } else if (fluid.is(FluidTags.LAVA)) {
                    this.level().setBlockAndUpdate(pos, Blocks.OBSIDIAN.defaultBlockState());
                    this.discard();
                    return;
                }
            }
        }

        // 追踪逻辑
        if (!level.isClientSide) {
            if (this.tickCount % DanmakuEffectUtil.HOMING_COOLDOWN == 0 && isHomingTarget()){
                if (!this.hasHomingTarget()){ //没目标
                    //重新追踪一个目标
                    LivingEntity target = DanmakuEffectUtil.findHomingTarget(this);
                    if (target != null) {
                        this.setHomingTarget(target);
                    }
                }else applyHomingBehavior(level);
            }
        }

        Vec3 vec3 = this.getDeltaMovement();
        if (this.xRotO == 0.0F && this.yRotO == 0.0F) {
            double d0 = vec3.horizontalDistance();
            this.setYRot((float)(Mth.atan2(vec3.x, vec3.z) * 57.2957763671875));
            this.setXRot((float)(Mth.atan2(vec3.y, d0) * 57.2957763671875));
            this.yRotO = this.getYRot();
            this.xRotO = this.getXRot();
        }
        if (this.tickCount >= getMAX_TICKS_EXISTED()) {
            this.discard();
        }
    }

    @Override
    protected @NotNull AABB makeBoundingBox() {
        double inflate = (this.getDanmakuType().getSize() - 0.2d) / 2;
        if (this.getDanmakuType().getName().contains("laser")){ //激光模型box
            inflate = -0.05d;
        }
        return new AABB(-0.125, -0.125, -0.125, 0.125, 0.125, 0.125).inflate(inflate).move(this.position());
    }

    @Override
    public boolean shouldRender(double x, double y, double z) {
        return true;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return super.getBoundingBoxForCulling();
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(DANMAKU_TYPE, DanmakuType.TINY_BALL.ordinal());
        this.entityData.define(COLOR, DanmakuColor.GREEN.ordinal());
        this.entityData.define(EXPAND, 1);
        this.entityData.define(DAMAGE, DanmakuType.TINY_BALL.getDamage());
        this.entityData.define(GRAVITY, 0f); //默认无重力
        this.entityData.define(ELEMENT_TYPE, 0); //默认无重力
    }

    //重力
    @Override
    protected float getGravity() {
        return this.entityData.get(GRAVITY);
    }

    public DanmakuBase setGravityVelocity(float gravity) {
        this.entityData.set(GRAVITY, gravity);
        return this;
    }

    public void setMaxTicksExisted(int ticksExisted) {
        MAX_TICKS_EXISTED = ticksExisted;
    }

    public int getMAX_TICKS_EXISTED() {
        return MAX_TICKS_EXISTED == 0 ? DEF_MAX_TICKS_EXISTED : MAX_TICKS_EXISTED;
    }

    public DanmakuElementType getElementType() {
        return DanmakuElementType.getType(this.entityData.get(ELEMENT_TYPE));
    }

    public void setElementType(DanmakuElementType elementType) {
        this.entityData.set(ELEMENT_TYPE, elementType.ordinal());
    }

    public DanmakuType getDanmakuType() {
        return DanmakuType.getType(this.entityData.get(DANMAKU_TYPE));
    }

    public DanmakuBase setDanmakuType(DanmakuType type) {
        this.entityData.set(DANMAKU_TYPE, type.ordinal());
        this.setDamage(type.getDamage());
        return this;
    }

    public DanmakuColor getColor() {
        return DanmakuColor.getColor(this.entityData.get(COLOR));
    }

    public DanmakuBase setColor(DanmakuColor color) {
        this.entityData.set(COLOR, color.ordinal());
        return this;
    }

    public int getExpand() {
        return this.entityData.get(EXPAND);
    }

    public void setExpand(int expand) { //最小为1
        this.entityData.set(EXPAND, Math.max(1, expand));
    }

    public float getDamage() {
        return this.entityData.get(DAMAGE) * getExpand();
    }

    public DanmakuBase setDamage(float damage) {
        this.entityData.set(DAMAGE, damage);
        return this;
    }

    public boolean isDanmakuPierce() {
        return isDanmakuPierce;
    }

    public void setDanmakuPierce(boolean danmakuPierce) {
        isDanmakuPierce = danmakuPierce;
    }

    public boolean isSpawnFlower() {
        return isSpawnFlower;
    }

    public void setSpawnFlower(boolean spawnFlower) {
        isSpawnFlower = spawnFlower;
    }

    public boolean isDiffusionSpawned() {
        return isDiffusionSpawned;
    }

    public void setDiffusionSpawned(boolean diffusionSpawned) {
        isDiffusionSpawned = diffusionSpawned;
    }

    public boolean isHomingTarget() {
        return isHomingTarget;
    }

    public void setHomingTarget(boolean homingTarget) {
        isHomingTarget = homingTarget;
    }

    public void setHomingTarget(LivingEntity target) {
        this.homingTarget = target;
    }

    public boolean hasHomingTarget() {
        return homingTarget != null && homingTarget.isAlive();
    }

    /**
     * 弹幕击退
     */
    protected void knockbackTarget(LivingEntity target) {
        double d0 = Math.max(0.0, 1.0 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
        Vec3 vec3 = this.getDeltaMovement().multiply(1.0, 0.0, 1.0).normalize().scale(0.2 * d0);
        if (vec3.lengthSqr() > 0.0) {
            target.push(vec3.x, 0.1, vec3.z);
        }
    }

    /**
     * 触发效果（如火焰、附加buff等）
     */
    protected void doDamageEffects(LivingEntity owner, LivingEntity target) {
        //元素弹幕效果
        DanmakuElementType elementType = getElementType();
        switch (elementType) {
            case FIRE -> target.setSecondsOnFire(elementType.getEffectTime() / 20);
            case ICE -> target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, elementType.getEffectTime(), 0));
            case LIGHTNING -> target.addEffect(new MobEffectInstance(MobEffects.GLOWING, elementType.getEffectTime(), 0));
            case DARKNESS -> {
                target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, elementType.getEffectTime(), 0));
                target.addEffect(new MobEffectInstance(ModEffects.NO_HEAL.get(), elementType.getEffectTime() * 2, 0));
            }
            case POISON -> target.addEffect(new MobEffectInstance(MobEffects.POISON, elementType.getEffectTime(), 0));
            case WATER -> {
                if (target.isOnFire() || target.getRemainingFireTicks() > 0) {
                    target.clearFire();
                }
            }
            default -> { }
        }

        // 移除目标一个正面效果并给露米娅回血
        if (owner != null && owner.getType() == ModEntityTypes.RUMIA.get()) {
            // 使用 Optional 暂存效果，避免在 stream 遍历中直接修改集合导致并发修改异常
            Optional<MobEffectInstance> beneficialEffect = target.getActiveEffects().stream()
                    .filter(e -> e.getEffect().isBeneficial())
                    .findFirst();

            if (beneficialEffect.isPresent()) {
                target.removeEffect(beneficialEffect.get().getEffect());
                owner.heal(4.0f); // 吸血
            }
        }
    }

    /**
     * 执行追踪行为：调整弹幕速度方向指向目标
     */
    private void applyHomingBehavior(Level level) {
        if (homingTarget == null || !homingTarget.isAlive()) {
            homingTarget = null;
            return;
        }

        // 目标位置（瞄准身体中心偏上）
        Vec3 targetPos = homingTarget.position().add(0, homingTarget.getBbHeight() * 0.5, 0);
        Vec3 myPos = this.position();
        Vec3 direction = targetPos.subtract(myPos).normalize();
        double randomFactor = 0.05; // 5% 随机偏移
        direction = direction.add((
                level.random.nextDouble() - 0.5) * randomFactor,
                (level.random.nextDouble() - 0.5) * randomFactor,
                (level.random.nextDouble() - 0.5) * randomFactor).normalize();

        // 当前速度大小
        double currentSpeed = this.getDeltaMovement().length();
        // 设置新的速度方向，速度大小保持不变（或可稍微增加追踪力度）
        this.setDeltaMovement(direction.scale(currentSpeed));

        // 可选：增加一点视觉反馈（追踪尾迹粒子）
        level.addParticle(ParticleTypes.END_ROD, myPos.x, myPos.y, myPos.z, 0, 0, 0);
    }
}
