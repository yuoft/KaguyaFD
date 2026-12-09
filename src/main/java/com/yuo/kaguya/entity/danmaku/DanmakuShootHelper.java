package com.yuo.kaguya.entity.danmaku;

import com.yuo.kaguya.effect.ModEffects;
import com.yuo.kaguya.entity.BigOrbEntity;
import com.yuo.kaguya.entity.ReboundEntity;
import com.yuo.kaguya.entity.YinYangOrbEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Random;

/**
 * 弹幕发射工具类
 * 各种类型弹幕的不同发射方式
 */
public class DanmakuShootHelper {
    public static final float VAL_DEF = 1.0f; //默认发射初速度
    public static final float INA_DEF = .1f; //默认发射偏移量
    public static final float ZERO = .0f;
    public static final DanmakuColor COLOR_DEF = DanmakuColor.GREEN;
    public static final DanmakuType TYPE_DEF = DanmakuType.TINY_BALL;
    public static final DanmakuType FLY_DEF = DanmakuType.BUTTER_FLY;
    public static final int MAX_SIZE = 100; //单次发射的最大弹幕数量

    /**
     * 发射弹幕--圆形
     * @param living 发射实体
     * @param vel 速度
     * @param ina 误差
     * @param color 颜色
     * @param type 类型
     * @param damage 弹幕真实伤害
     */
    public static void shootDanmaku(Level level, LivingEntity living, float vel, float ina, DanmakuColor color, DanmakuType type, DanmakuElementType elementType, float damage){
        DanmakuBase shot = new DanmakuBase(level, living, type, color, elementType);
        shot.setDamage(damage);
        shot.shootFromRotation(living, living.getXRot(), living.getYRot(), ZERO, vel, ina);
        addEntityAndSound(level, living, shot);
    }

    public static void shootDanmaku(Level level, LivingEntity living, float vel, float ina, DanmakuColor color, DanmakuType type, DanmakuElementType elementType){
        DanmakuBase shot = new DanmakuBase(level, living, type, color, elementType);
        shot.shootFromRotation(living, living.getXRot(), living.getYRot(), ZERO, vel, ina);
        addEntityAndSound(level, living, shot);
    }

    /**
     * 怪物弹幕
     */
    public static void shootDanmakuMobBase(Level level, LivingEntity living, LivingEntity target, float base, DanmakuColor color, DanmakuType type, DanmakuElementType elementType){
        DanmakuBase shot = new DanmakuBase(level, living, type, color, elementType);
        shot.setDamage(shot.getDamage() * base);
        mobToPlayer(level, target, living, shot, VAL_DEF / 4);
    }

    /**
     * 灵梦发射阴阳玉
     */
    public static void shootDanmakuMobReimu(Level level, LivingEntity living, LivingEntity target, float base){
        float size = Mth.randomBetweenInclusive(level.random, 3, 7) * 0.1f;
        YinYangOrbEntity shot = new YinYangOrbEntity(level, living, size, 3);
        shot.setSize(size);
        shot.setDamage(shot.getDamage() * base);
        mobToPlayer(level, target, living, shot, VAL_DEF / 2);
    }

    /**
     * 向目标发射弹幕
     * @param target 目标
     * @param living 发射实体
     * @param shot 弹幕
     */
    private static void mobToPlayer(Level level, LivingEntity target, LivingEntity living, DanmakuBase shot, float val){
        // 计算向目标发射的方向
        if (target != null) {
            double dx = target.getX() - living.getX();
            double dy = target.getEyeY() - living.getEyeY(); // 瞄准目标的眼睛位置
            double dz = target.getZ() - living.getZ();
            double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);

            // 归一化方向向量
            double vx = dx / distance;
            double vy = dy / distance;
            double vz = dz / distance;

            // 添加一点随机偏移
            float inaccuracy = INA_DEF;
            vx += (level.random.nextGaussian() * 0.0075 * inaccuracy);
            vy += (level.random.nextGaussian() * 0.0075 * inaccuracy);
            vz += (level.random.nextGaussian() * 0.0075 * inaccuracy);

            // 重新归一化
            double newDistance = Math.sqrt(vx * vx + vy * vy + vz * vz);
            vx = vx / newDistance * val;
            vy = vy / newDistance * val;
            vz = vz / newDistance * val;

            shot.setDeltaMovement(vx, vy, vz);
        } else {
            shot.shootFromRotation(living, living.getXRot(), living.getYRot(), ZERO, val, INA_DEF);
        }
        addEntityAndSound(level, living, shot);
    }

    /**
     * 发射落地生成花的弹幕--圆形
     */
    public static void shootDanmakuFlower(Level level, LivingEntity living, float vel, float ina, DanmakuColor color, DanmakuType type, DanmakuElementType elementType){
        DanmakuBase shot = new DanmakuBase(level, living, type, color, elementType);
        shot.setSpawnFlower(true);
        shot.setGravityVelocity(0.01f);
        shot.setColor(color);
        shot.shootFromRotation(living, living.getXRot(), living.getYRot(), ZERO, vel, ina);
        addEntityAndSound(level, living, shot);
    }

    /**
     * 发射重力弹幕--圆形（垂直三连发）
     */
    public static void shootDanmakuGravity(Level level, LivingEntity living, float vel, float ina, DanmakuType type, DanmakuElementType elementType) {
        float yaw = living.getYRot();
        float basePitch = living.getXRot();
        float angleOffset = 10.0f; // 垂直间隔角度

        for (int i = -1; i <= 1; i++) {
            DanmakuBase shot = new DanmakuBase(level, living, type, DanmakuColor.BLUE, elementType);
            shot.setGravityVelocity(0.01f);
            shot.setColor(DanmakuColor.BLUE);
            float pitch = basePitch + i * angleOffset;
            shot.shootFromRotation(living, pitch, yaw, 0.0f, vel, ina);
            addEntityAndSound(level, living, shot);
        }
    }

    /**
     * 发射弹幕--蝶形
     * @param living 发射实体
     * @param vel 速度
     * @param ina 误差
     * @param color 颜色
     */
    public static void shootDanmakuFly(Level level, LivingEntity living, float vel, float ina, DanmakuColor color, DanmakuElementType elementType, float damage){
        DanmakuButterfly shot = new DanmakuButterfly(level, living, color, elementType);
        shot.setDamage(damage);
        shot.shootFromRotation(living, living.getXRot(), living.getYRot(), ZERO, vel, ina);
        addEntityAndSound(level, living, shot);
    }

    public static void shootDanmakuFly(Level level, LivingEntity living, float vel, float ina, DanmakuColor color, DanmakuElementType elementType){
        DanmakuButterfly shot = new DanmakuButterfly(level, living, color, elementType);
        shot.shootFromRotation(living, living.getXRot(), living.getYRot(), ZERO, vel, ina);
        addEntityAndSound(level, living, shot);
    }

    /**
     * 发射弹幕--箭形
     * @param living 发射实体
     * @param vel 速度
     * @param ina 误差
     * @param color 颜色
     */
    public static void shootDanmakuArrow(Level level, LivingEntity living, float vel, float ina, DanmakuColor color, DanmakuElementType elementType, float damage){
        DanmakuArrow shot = new DanmakuArrow(level, living, color, elementType);
        shot.setDamage(damage);
        shot.setDeltaMovement(living.getViewVector(1.0F));
        shot.shootFromRotation(living, living.getXRot(), living.getYRot(), ZERO, vel, ina);
        addEntityAndSound(level, living, shot);
    }

    public static void shootDanmakuArrow(Level level, LivingEntity living, float vel, float ina, DanmakuColor color, DanmakuElementType elementType){
        DanmakuArrow shot = new DanmakuArrow(level, living, color, elementType);
        shot.setDeltaMovement(living.getViewVector(1.0F));
        shot.shootFromRotation(living, living.getXRot(), living.getYRot(), ZERO, vel, ina);
        addEntityAndSound(level, living, shot);
    }

    /**
     * 发射弹幕--旋风
     * @param living 发射实体
     * @param vel 速度
     * @param ina 误差
     * @param color 颜色
     */
    public static void shootDanmakuWind(Level level, LivingEntity living, float vel, float ina, DanmakuColor color, DanmakuElementType elementType){
        DanmakuWind shot = new DanmakuWind(level, living, color, elementType);
        shot.shootFromRotation(living, living.getXRot(), living.getYRot(), ZERO, vel, ina);
        addEntityAndSound(level, living, shot);
    }

    /**
     * 发射弹幕--旋风
     * @param living 发射实体
     * @param vel 速度
     * @param ina 误差
     * @param color 颜色
     * @param damage 攻击伤害
     */
    public static void shootDanmakuWind(Level level, LivingEntity living, float vel, float ina, DanmakuColor color, DanmakuElementType elementType, float damage){
        DanmakuWind shot = new DanmakuWind(level, living, color, elementType);
        shot.shootFromRotation(living, living.getXRot(), living.getYRot(), ZERO, vel, ina);
        shot.setDamage(damage);
        addEntityAndSound(level, living, shot);
    }

    /**
     * 发射大击退弹幕--旋风
     */
    public static void shootDanmakuWindPush(Level level, LivingEntity living, float vel, float ina, DanmakuColor color, DanmakuElementType elementType, float damage){
        DanmakuWind shot = new DanmakuWind(level, living, color, elementType);
        shot.shootFromRotation(living, living.getXRot(), living.getYRot(), ZERO, vel, ina);
        shot.setDamage(damage);
        shot.setPull(true);
        addEntityAndSound(level, living, shot);
    }

    /**
     * 发射弹幕--激光
     * @param living 发射实体
     * @param vel 速度
     * @param ina 误差
     * @param color 颜色
     */
    public static void shootDanmakuLaser(Level level, LivingEntity living, float vel, float ina, DanmakuType type, DanmakuColor color, float damage){
        DanmakuLaser shot = new DanmakuLaser(level, living, type, color);
        shot.setDamage(damage);
        shot.shootFromRotation(living, living.getXRot(), living.getYRot(), ZERO, vel * 2, ina);
        addEntityAndSound(level, living, shot);
    }

    public static void shootDanmakuLaser(Level level, LivingEntity living, float vel, float ina, DanmakuType type, DanmakuColor color){
        DanmakuLaser shot = new DanmakuLaser(level, living, type, color);
        shot.shootFromRotation(living, living.getXRot(), living.getYRot(), ZERO, vel * 2, ina);
        addEntityAndSound(level, living, shot);
    }

    /**
     * 发射弹幕盾
     * @param living 发射实体
     * @param vel 速度
     * @param ina 误差
     */
    public static void shootDanmakuRebound(Level level, LivingEntity living, float vel, float ina){
        ReboundEntity shot = new ReboundEntity(level, living);
        Vec3 vec3 = living.position().add(living.getLookAngle().scale(2)).add(0,1.5,0);
        shot.setPos(vec3);
        // 计算从反弹盾指向玩家的水平方向角度
        double dx = living.getX() - vec3.x;
        double dz = living.getZ() - vec3.z;
        float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90f;
        shot.setYRot(yaw);
        shot.setXRot(0); // 水平旋转，不倾斜
        level.addFreshEntity(shot);
        level.playSound(null, living.getX(), living.getY(), living.getZ(), SoundEvents.SHIELD_BLOCK, living.getSoundSource(), 1.0f, 0.8f);
    }

    /**
     * 发射阴阳玉
     * @param maxRebound 最大反弹次数
     */
    public static void shootDanmakuYYOrb(Level level, LivingEntity living, float vel, float ina, float size, int maxRebound){
        YinYangOrbEntity shot = new YinYangOrbEntity(level, living, size, maxRebound);
        shot.setSize(size);
        shot.shootFromRotation(living, living.getXRot(), living.getYRot(), ZERO, vel * 2, ina);
        addEntityAndSound(level, living, shot);
    }

    /**
     * 发射神枪「冈格尼尔之枪」
     */
    public static void shootDanmakuGungnir(Level level, LivingEntity living, float vel, float ina, int num){
        DanmakuLaser laser = new DanmakuLaser(level, living, DanmakuType.LONG_LASER, DanmakuColor.RED);
        laser.setMainLaser(true);
        laser.setTotalLasers(num);
        laser.shootFromRotation(living, living.getXRot(), living.getYRot(), ZERO, vel * 2, ina);
        addEntityAndSound(level, living, laser);
    }

    /**
     * 发射爆炸大玉
     */
    public static void shootDanmakuBigOrb(Level level, LivingEntity living, float vel, float ina, float size){
        BigOrbEntity shot = new BigOrbEntity(level, living, size);
        shot.setSize(size);
        shot.shootFromRotation(living, living.getXRot(), living.getYRot(), ZERO, vel * 2, ina);
        addEntityAndSound(level, living, shot);

        // 后坐力
        if (!level.isClientSide){
            // 计算击退方向（玩家面朝方向的相反方向）
            Vec3 lookVec = living.getLookAngle();
            double knockbackX = -lookVec.x * size * 1.5;
            double knockbackZ = -lookVec.z * size * 1.5;
            double knockbackY = -lookVec.y * size * 1.5;

            // 使用原版击退方法
            living.knockback(size * 1.5, -lookVec.x, -lookVec.z);
            living.setDeltaMovement(living.getDeltaMovement().add(knockbackX, knockbackY, knockbackZ));
            living.hurtMarked = true;
        }
    }

    /**
     * 随机发射单独渲染弹幕
     * @param level 世界
     * @param living 发射实体
     */
    public static void shootRandomDanmaku(Level level, LivingEntity living){
        RandomSource random = level.getRandom();
        int i = Mth.randomBetweenInclusive(random, 0, 3);
        DanmakuColor danmakuColor = DanmakuColor.random(random);
        DanmakuElementType elementType = DanmakuElementType.random(random);
        if (i == 0) {
            shootDanmakuFly(level, living, VAL_DEF / 4, INA_DEF, danmakuColor, elementType);
        }else if (i == 1) {
            shootDanmakuArrow(level, living, VAL_DEF, INA_DEF, danmakuColor, elementType);
        }else if (i == 2) {
            shootDanmakuWind(level, living, VAL_DEF / 2, INA_DEF, danmakuColor, elementType);
        }else {
            shootDanmakuLaser(level,living, VAL_DEF, INA_DEF, getRandomLaserType(random), danmakuColor);
        }
    }

    /**
     * 随机发射扇形单独渲染弹幕
     */
    public static void shootRandomFanShapeDanmaku(Level level, LivingEntity living, int size){
        RandomSource random = level.getRandom();
        int i = Mth.randomBetweenInclusive(random, 0, 3);
        DanmakuColor danmakuColor = DanmakuColor.random(random);
        DanmakuElementType elementType = DanmakuElementType.random(random);
        for(int n = 0; n < size; n++){
            if (i == 0) {
                DanmakuButterfly butterfly = new DanmakuButterfly(level, living, danmakuColor, elementType);
                shootFanShapedDanmakuOne(level, living, butterfly, VAL_DEF / 4, getFanShapedAngle(n, size));
            }else if (i == 1) {
                DanmakuArrow arrow = new DanmakuArrow(level, living, danmakuColor, elementType);
                shootFanShapedDanmakuOne(level, living, arrow, VAL_DEF, getFanShapedAngle(n, size));
            }else if (i == 2) {
                DanmakuWind wind = new DanmakuWind(level, living, danmakuColor, elementType);
                shootFanShapedDanmakuOne(level, living, wind, VAL_DEF / 2, getFanShapedAngle(n, size));
            }else {
                DanmakuLaser laser = new DanmakuLaser(level, living, getRandomLaserType(random), danmakuColor);
                shootFanShapedDanmakuOne(level, living, laser, VAL_DEF * 2, getFanShapedAngle(n, size));
            }
        }
    }

    /**
     * 获取随机激光类型
     */
    private static DanmakuType getRandomLaserType(RandomSource random) {
        int typeId = Mth.randomBetweenInclusive(random, 0, 2);
        DanmakuType type;
        if (typeId == 0) {
            type = DanmakuType.SHORT_LASER;
        }else if (typeId == 1) {
            type = DanmakuType.MIDDLE_LASER;
        }else {
            type = DanmakuType.LONG_LASER;
        }
        return type;
    }

    /**
     * 水平扇形发射弹幕-- 圆形
     * @param size 数量
     */
    public static void shootFanShapedDanmaku(Level level, LivingEntity living, int size, DanmakuType type, DanmakuColor color, DanmakuElementType elementType){
        size = getTrueCount(size);
        for(int i = 0; i < size; i++){
            DanmakuBase shot = new DanmakuBase(level, living, type, color, elementType);
            shootFanShapedDanmakuOne(level, living, shot, VAL_DEF, getFanShapedAngle(i, size));
        }
    }

    /**
     * 水平扇形发射弹幕-- 蝶形
     * @param size 数量
     */
    public static void shootFanShapedDanmakuFly(Level level, LivingEntity living, int size, DanmakuColor color, DanmakuElementType elementType){
        size = getTrueCount(size);
        for(int i = 0; i < size; i++){
            DanmakuButterfly shot = new DanmakuButterfly(level, living, color, elementType);
            shootFanShapedDanmakuOne(level, living, shot, VAL_DEF / 4, getFanShapedAngle(i, size));
        }
    }

    /**
     * 水平扇形单次发射弹幕-- 圆形
     * @param angle 角度
     */
    public static void shootFanShapedDanmakuOne(Level level, LivingEntity living, DanmakuBase danmaku,float val, float angle){
        Vec3 upVector = living.getUpVector(1.0F);
        Quaternionf quaternion = (new Quaternionf()).setAngleAxis(angle * 0.017453292F, upVector.x, upVector.y, upVector.z);
        Vec3 vector3d = living.getViewVector(1.0F);
        Vector3f vec = vector3d.toVector3f().rotate(quaternion);
        danmaku.shoot(vec.x(), vec.y(), vec.z(), val, INA_DEF);
        addEntityAndSound(level, living, danmaku);
    }

    /**
     * 随机发射圆环形单独渲染弹幕
     */
    public static void shootRandomXZCircleDanmaku(Level level, LivingEntity living, int count){
        RandomSource random = level.getRandom();
        int i = Mth.randomBetweenInclusive(random, 0, 3);
        DanmakuElementType elementType = DanmakuElementType.random(random);

        if (i == 0) {
            shootXZCircleDanmakuFly(level, living, elementType, count,VAL_DEF / 4, INA_DEF);
        }else if (i == 1) {
            shootXZCircleDanmakuArrow(level, living, elementType, count, VAL_DEF, INA_DEF);
        }else if (i == 2) {
            shootXZCircleDanmakuWind(level, living, elementType, count, VAL_DEF / 2, INA_DEF);
        }else {
            shootXZCircleDanmakuLaser(level, living, count,VAL_DEF * 2, INA_DEF, getRandomLaserType(random));
        }
    }

    /**
     * 水平圆环形冰弹幕（琪露诺）
     */
    public static void shootCirnoXZCircleDanmaku(Level level, LivingEntity living) {
        int count = 16;
        count = getTrueCount(count);
        Vec3 origin = living.getEyePosition();
        for (int i = 0; i < count; i++) {
            Vec3 direction = getAngleVec3(i, count);
            DanmakuBase danmaku = new DanmakuBase(level, living, DanmakuType.random(level.random), DanmakuColor.random(level.random), DanmakuElementType.ICE);
            danmaku.setPos(origin);
            danmaku.shoot(direction.x, direction.y, direction.z, VAL_DEF, INA_DEF);
            addEntityAndSound(level, living, danmaku);
        }
    }

    /**
     * 水平圆环形弹幕（以玩家为中心向外发射）
     */
    public static void shootXZCircleDanmaku(Level level, LivingEntity living, int count, float vel, float ina, DanmakuType type, DanmakuElementType elementType) {
        count = getTrueCount(count);
        Vec3 origin = living.getEyePosition();
        for (int i = 0; i < count; i++) {
            Vec3 direction = getAngleVec3(i, count);
            DanmakuBase danmaku = new DanmakuBase(level, living, type, DanmakuColor.random(level.random), elementType);
            danmaku.setPos(origin);
            danmaku.shoot(direction.x, direction.y, direction.z, vel, ina);
            addEntityAndSound(level, living, danmaku);
        }
    }

    /**
     * 水平圆环形弹幕--蝶形
     */
    public static void shootXZCircleDanmakuFly(Level level, LivingEntity living, DanmakuElementType elementType, int count, float vel, float ina) {
        count = getTrueCount(count);
        Vec3 origin = living.getEyePosition();
        for (int i = 0; i < count; i++) {
            Vec3 direction = getAngleVec3(i, count);
            DanmakuButterfly butterfly = new DanmakuButterfly(level, living, DanmakuColor.random(level.random), elementType);
            butterfly.setPos(origin);
            butterfly.shoot(direction.x, direction.y, direction.z, vel, ina);
            addEntityAndSound(level, living, butterfly);
        }
    }

    /**
     * 水平圆环形弹幕--箭形
     */
    public static void shootXZCircleDanmakuArrow(Level level, LivingEntity living, DanmakuElementType elementType, int count, float vel, float ina) {
        count = getTrueCount(count);
        Vec3 origin = living.getEyePosition();
        for (int i = 0; i < count; i++) {
            Vec3 direction = getAngleVec3(i, count);
            DanmakuArrow arrow = new DanmakuArrow(level, living, DanmakuColor.random(level.random), elementType);
            arrow.setPos(origin);
            arrow.shoot(direction.x, direction.y, direction.z, vel, ina);
            addEntityAndSound(level, living, arrow);
        }
    }

    /**
     * 水平圆环形弹幕--风弹
     */
    public static void shootXZCircleDanmakuWind(Level level, LivingEntity living, DanmakuElementType elementType, int count, float vel, float ina) {
        count = getTrueCount(count);
        Vec3 origin = living.getEyePosition();
        for (int i = 0; i < count; i++) {
            Vec3 direction = getAngleVec3(i, count);
            DanmakuWind wind = new DanmakuWind(level, living, DanmakuColor.random(level.random), elementType);
            wind.setPos(origin);
            wind.shoot(direction.x, direction.y, direction.z, vel, ina);
            addEntityAndSound(level, living, wind);
        }
    }

    /**
     * 水平圆环形弹幕--激光
     */
    public static void shootXZCircleDanmakuLaser(Level level, LivingEntity living, int count, float vel, float ina, DanmakuType type) {
        count = getTrueCount(count);
        Vec3 origin = living.getEyePosition();
        for (int i = 0; i < count; i++) {
            Vec3 direction = getAngleVec3(i, count);
            DanmakuLaser laser = new DanmakuLaser(level, living, type, DanmakuColor.random(level.random));
            laser.setPos(origin);
            laser.shoot(direction.x, direction.y, direction.z, vel, ina);
            addEntityAndSound(level, living, laser);
        }
    }

    /**
     * 获取水平角度
     */
    private static Vec3 getAngleVec3(int i, int count){
        double angle = 2.0 * Math.PI * i / count;
        double dx = Math.cos(angle);
        double dz = Math.sin(angle);
        return new Vec3(dx, 0.0, dz);
    }

    /**
     * 随机发射锥形单独渲染弹幕
     */
    public static void shootRandomConeDanmaku(Level level, LivingEntity living, int count, float halfAngle){
        RandomSource random = level.getRandom();
        int i = Mth.randomBetweenInclusive(random, 0, 3);
        DanmakuElementType elementType = DanmakuElementType.random(random);

        if (i == 0) {
            shootConeDanmakuFly(level, living, elementType, count, halfAngle, VAL_DEF / 4, INA_DEF);
        }else if (i == 1) {
            shootConeDanmakuArrow(level, living, elementType, count, halfAngle, VAL_DEF, INA_DEF);
        }else if (i == 2) {
            shootConeDanmakuWind(level, living, elementType, count, halfAngle, VAL_DEF / 2, INA_DEF);
        }else {
            shootConeDanmakuLaser(level, living, count, halfAngle, VAL_DEF * 2, INA_DEF, getRandomLaserType(random));
        }
    }


    /**
     * 发射锥形弹幕 （以玩家视线为轴线）
     * @param count     弹幕数量
     * @param halfAngle 半锥角（度），如 30 表示最大偏离视线 30°
     */
    public static void shootConeDanmaku(Level level, LivingEntity living, int count, float halfAngle, float vel, float ina, DanmakuType type, DanmakuElementType elementType) {
        count = getTrueCount(count);
        RandomSource random = level.random;
        for (int i = 0; i < count; i++) {
            Vec3 dir = rotateDirection(level, living, halfAngle);
            DanmakuBase danmakuBase = new DanmakuBase(level, living, type, DanmakuColor.random(random), elementType);
            danmakuBase.shoot(dir.x, dir.y, dir.z, vel, ina);
            addEntityAndSound(level, living, danmakuBase);
        }
    }
    
    /**
     * 发射锥形弹幕--蝶形
     */
    public static void shootConeDanmakuFly(Level level, LivingEntity living, DanmakuElementType elementType, int count, float halfAngle, float vel, float ina) {
        count = getTrueCount(count);
        RandomSource random = level.random;
        for (int i = 0; i < count; i++) {
            Vec3 dir = rotateDirection(level, living, halfAngle);
            DanmakuButterfly butterfly = new DanmakuButterfly(level, living, DanmakuColor.random(random), elementType);
            butterfly.shoot(dir.x, dir.y, dir.z, vel, ina);
            addEntityAndSound(level, living, butterfly);
        }
    }

    /**
     * 发射锥形弹幕--箭形
     */
    public static void shootConeDanmakuArrow(Level level, LivingEntity living, DanmakuElementType elementType, int count, float halfAngle, float vel, float ina) {
        count = getTrueCount(count);
        RandomSource random = level.random;
        for (int i = 0; i < count; i++) {
            Vec3 dir = rotateDirection(level, living, halfAngle);
            DanmakuArrow arrow = new DanmakuArrow(level, living, DanmakuColor.random(random), elementType);
            arrow.shoot(dir.x, dir.y, dir.z, vel, ina);
            addEntityAndSound(level, living, arrow);
        }
    }

    /**
     * 发射锥形弹幕--风弹
     */
    public static void shootConeDanmakuWind(Level level, LivingEntity living, DanmakuElementType elementType, int count, float halfAngle, float vel, float ina) {
        count = getTrueCount(count);
        RandomSource random = level.random;
        for (int i = 0; i < count; i++) {
            Vec3 dir = rotateDirection(level, living, halfAngle);
            DanmakuWind wind = new DanmakuWind(level, living, DanmakuColor.random(random), elementType);
            wind.shoot(dir.x, dir.y, dir.z, vel, ina);
            addEntityAndSound(level, living, wind);
        }
    }

    /**
     * 发射锥形弹幕--激光
     */
    public static void shootConeDanmakuLaser(Level level, LivingEntity living, int count, float halfAngle, float vel, float ina, DanmakuType type) {
        count = getTrueCount(count);
        RandomSource random = level.random;
        for (int i = 0; i < count; i++) {
            Vec3 dir = rotateDirection(level, living, halfAngle);
            DanmakuLaser butterfly = new DanmakuLaser(level, living, type, DanmakuColor.random(random));
            butterfly.shoot(dir.x, dir.y, dir.z, vel, ina);
            addEntityAndSound(level, living, butterfly);
        }
    }

    /**
     * 工具方法：在局部坐标系中旋转
     * @return 圆锥内的随机方向
     */
    private static Vec3 rotateDirection(Level level, LivingEntity living, float halfAngle) {
        Vec3 aimDir = living.getViewVector(1.0f).normalize();
        // 构造局部坐标系的两个垂直轴
        Vec3 right;
        Vec3 up;
        if (Math.abs(aimDir.x) < 0.9) {
            right = aimDir.cross(new Vec3(1, 0, 0)).normalize();
        } else {
            right = aimDir.cross(new Vec3(0, 1, 0)).normalize();
        }
        up = aimDir.cross(right).normalize();

        RandomSource random = level.random;
        // 在圆锥内均匀随机方向
        float azimuth = random.nextFloat() * 360.0f;          // 绕视线方向的角度
        float polar = random.nextFloat() * halfAngle;         // 偏离视线方向的角度
        double polarRad = Math.toRadians(polar);
        double azimuthRad = Math.toRadians(azimuth);
        double sinP = Math.sin(polarRad);
        double cosP = Math.cos(polarRad);
        double sinA = Math.sin(azimuthRad);
        double cosA = Math.cos(azimuthRad);
        return aimDir.scale(cosP).add(right.scale(sinP * cosA)).add(up.scale(sinP * sinA));
    }

    /**
     * 添加实体和音效
     * @param shot 要发射的实体
     */
    public static void addEntityAndSound(Level level, LivingEntity living, DanmakuBase shot) {
        if (!level.isClientSide && living.isAlive()) {
            MobEffectInstance homingEffect = living.getEffect(ModEffects.homing.get());
            if (homingEffect != null) {
                shot.setHomingTarget(true);
            }
        }

        level.addFreshEntity(shot);
        level.playSound(null, living.getX(), living.getY(), living.getZ(), SoundEvents.ARROW_SHOOT, living.getSoundSource(), 1.0f, 1.0f);
    }

    /**
     * 获取扇形角度 120°角
     * @param i 序数 0:0 1:-1 2:1 3:-2 4:2 偶数则去0项
     * @param size 总数
     * @return 角度
     */
    private static float getFanShapedAngle(int i, int size){
        int m = i % 2 == 0 ? i / 2  + (size % 2 == 0 ? 1 : 0) : -(i / 2 + 1);
        return (60f / size) * m;
    }

    // 添加半球发射常量
    private static final float HEMISPHERE_MAX_VERTICAL_ANGLE = 90.0f; // 垂直最大角度（90度，半球）
    private static final float HEMISPHERE_MAX_HORIZONTAL_ANGLE = 180.0f; // 水平最大角度（180度）

    /**
     * 半球状发射弹幕--圆形
     * @param level 世界
     * @param living 发射实体
     * @param count 弹幕数量
     * @param vel 速度
     * @param ina 误差
     * @param color 颜色
     * @param type 弹幕类型
     * @param pos 圆心坐标
     * @param upward 是否向下发射
     */
    public static void shootDanmakuHemisphere(Level level, LivingEntity living, int count, float vel, float ina, DanmakuColor color, DanmakuType type, DanmakuElementType elementType, BlockPos pos, boolean upward) {
        count = getTrueCount(count);

        for (int i = 0; i < count; i++) {
            DanmakuBase danmaku = new DanmakuBase(level, living, type, color, elementType);
            shootDanmakuHemisphereOne(level, living, danmaku, vel, ina, pos, upward);
        }
    }

    /**
     * 半球状均匀发射弹幕--圆形（均匀分布）
     * @param level 世界
     * @param living 发射实体
     * @param count 弹幕数量
     * @param vel 速度
     * @param ina 误差
     * @param color 颜色
     * @param type 弹幕类型
     * @param pos 圆心坐标
     * @param upward 是否向下发射
     */
    public static void shootDanmakuHemisphereUniform(Level level, LivingEntity living, int count, float vel, float ina, DanmakuColor color, DanmakuType type, DanmakuElementType elementType, BlockPos pos, boolean upward) {
        count = getTrueCount(count);
        Vec3 centerPos = new Vec3(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);

        // 使用斐波那契球面采样实现均匀分布
        for (int i = 0; i < count; i++) {
            float[] angles = getHemisphereUniformAngle(i, count, upward);
            float pitch = angles[0];
            float yaw = angles[1];

            DanmakuBase danmaku = new DanmakuBase(level, living, type, color, elementType);
            Vec3 direction = calculateDirectionFromAngles(pitch, yaw);
            danmaku.setPos(centerPos);
            danmaku.shoot(direction.x, direction.y, direction.z, vel, ina);
            addEntityAndSound(level, living, danmaku);
        }
    }

    /**
     * 半球状发射单发弹幕
     * @param level 世界
     * @param living 发射实体
     * @param danmaku 弹幕实体
     * @param vel 速度
     * @param ina 误差
     * @param upward 是否向下发射
     */
    public static void shootDanmakuHemisphereOne(Level level, LivingEntity living, DanmakuBase danmaku, float vel, float ina, BlockPos pos, boolean upward) {
        // 生成半球随机角度
        float[] angles = getHemisphereRandomAngle(upward);
        float pitch = angles[0];  // 俯仰角
        float yaw = angles[1];    // 偏航角

        // 创建方向向量
        Vec3 direction = calculateDirectionFromAngles(pitch, yaw);
        danmaku.setPos(pos.getX(), pos.getY(), pos.getZ());

        // 发射弹幕
        danmaku.shoot(direction.x, direction.y, direction.z, vel, ina);
        addEntityAndSound(level, living, danmaku);
    }

    /**
     * 获取半球均匀分布角度（使用斐波那契球面采样）
     * @param index 当前索引
     * @param total 总数
     * @param upward 是否向上
     * @return [pitch, yaw] 角度数组
     */
    private static float[] getHemisphereUniformAngle(int index, int total, boolean upward) {
        // 黄金角度
        float goldenAngle = (float) (Math.PI * (3.0 - Math.sqrt(5.0)));

        // 斐波那契球面采样（适用于半球）
        float y = 1.0f - ((float) index / (total - 1)) * (upward ? 0.5f : 1.0f); // 限制在半球
        float radius = (float) Math.sqrt(1.0f - y * y);

        float theta = goldenAngle * index;

        float x = (float) (radius * Math.cos(theta));
        float z = (float) (radius * Math.sin(theta));

        // 转换为角度
        float pitch = (float) Math.toDegrees(Math.asin(y));
        float yaw = (float) Math.toDegrees(Math.atan2(z, x));

        // 调整方向
        if (!upward) {
            pitch = -pitch;
        }

        return new float[]{pitch, yaw};
    }

    /**
     * 获取半球随机角度
     * @param upward 是否向上
     * @return [pitch, yaw] 角度数组
     */
    private static float[] getHemisphereRandomAngle(boolean upward) {
        Random random = new Random();

        // 随机水平角度（0-360度）
        float yaw = random.nextFloat() * 360.0f;

        // 随机垂直角度（0-90度）
        float verticalAngle = random.nextFloat() * HEMISPHERE_MAX_VERTICAL_ANGLE;

        // 如果是向下发射，垂直角度取负
        float pitch = upward ? -verticalAngle : verticalAngle;

        return new float[]{pitch, yaw};
    }

    /**
     * 根据角度计算方向向量
     * @param pitch 俯仰角（度）
     * @param yaw 偏航角（度）
     * @return 方向向量
     */
    private static Vec3 calculateDirectionFromAngles(float pitch, float yaw) {
        // 将角度转换为弧度
        float pitchRad = (float) Math.toRadians(pitch);
        float yawRad = (float) Math.toRadians(yaw);

        // 计算方向向量
        float x = (float) (-Math.sin(yawRad) * Math.cos(pitchRad));
        float y = (float) -Math.sin(pitchRad);
        float z = (float) (Math.cos(yawRad) * Math.cos(pitchRad));

        return new Vec3(x, y, z);
    }

    /**
     * 限制单次最大弹幕发射数量
     */
    private static int getTrueCount(int count){
        if (count <= 0 || count > MAX_SIZE) {
            count = Math.min(MAX_SIZE, Math.max(1, count));
        }
        return count;
    }
}
