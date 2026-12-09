package com.yuo.kaguya.entity.danmaku;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class DanmakuEffectUtil {
    protected static final int HOMING_COOLDOWN = 4; // 每4 tick更新一次方向
    /**
     * 根据弹幕颜色在草地上生成对应的花
     */
    protected static BlockState getFlowerByColor(DanmakuColor color, RandomSource random) {
        BlockState state;
        switch (color) {
            case WHITE:
                state = Blocks.LILY_OF_THE_VALLEY.defaultBlockState();
                break; // 白色 -> 铃兰
            case ORANGE:
                state = Blocks.ORANGE_TULIP.defaultBlockState();
                break; // 橙色 -> 橙色郁金香
            case MAGENTA:
                state = Blocks.ALLIUM.defaultBlockState();
                break; //绒球葱
            case LIGHT_BLUE:
                state = Blocks.BLUE_ORCHID.defaultBlockState();
                break;  // 淡蓝色 -> 兰花
            case YELLOW:
                state = Blocks.DANDELION.defaultBlockState();
                break; // 黄色 -> 蒲公英
            case PINK:
                state = Blocks.PINK_TULIP.defaultBlockState();
                break; // 粉红色郁金香

            // 淡灰色 -> 滨菊 或 蓝花美耳草 或 白色郁金香
            case LIGHT_GRAY: {
                int r = random.nextInt(3);
                if (r == 0) state = Blocks.OXEYE_DAISY.defaultBlockState();    // 滨菊
                else if (r == 1) state = Blocks.AZURE_BLUET.defaultBlockState(); // 蓝花美耳草
                else state = Blocks.WHITE_TULIP.defaultBlockState();          // 白色郁金香
            }
            break;
            case BLUE:
                state = Blocks.CORNFLOWER.defaultBlockState();
                break;  // 蓝色 -> 矢车菊
            case GREEN:
                state = Blocks.FERN.defaultBlockState();
                break;    // 蕨

            // 红色 -> 红色郁金香 或 虞美人
            case RED: {
                int r = random.nextInt(2);
                if (r == 0) state = Blocks.RED_TULIP.defaultBlockState();    // 红色郁金香
                else state = Blocks.POPPY.defaultBlockState();    // 虞美人
            }
            break;
            case BLACK:
                state = Blocks.WITHER_ROSE.defaultBlockState();
                break; // 黑色 -> 凋零玫瑰

            default:
                state = Blocks.DEAD_BUSH.defaultBlockState();
                break; // 默认 -> 枯萎灌木
        }
        return state;
    }

    /**
     * 向四周随机方向发射扩散弹幕
     * @param owner 弹幕所有者（用于设置新弹幕的所有者）
     * @param count 要生成的弹幕数量
     */
    protected static void spawnDiffusionDanmaku(LivingEntity owner, Level level, int count, DanmakuBase danmaku) {
        Vec3 pos = danmaku.position();
        RandomSource random = level.getRandom();

        for (int i = 0; i < count; i++) {
            // 创建与当前弹幕相同类型和颜色的新弹幕
            DanmakuBase newDanmaku = new DanmakuBase(level, owner, danmaku.danmakuType, danmaku.danmakuColor, danmaku.elementType);
            newDanmaku.setPos(pos);
            newDanmaku.setDamage(danmaku.getDamage());
            newDanmaku.setGravityVelocity(danmaku.getGravity());
            newDanmaku.setDanmakuPierce(danmaku.isDanmakuPierce());
            newDanmaku.setSpawnFlower(danmaku.isSpawnFlower());
            newDanmaku.setMaxTicksExisted(danmaku.getMAX_TICKS_EXISTED());
            newDanmaku.setOwner(danmaku.getOwner());
            // 标记为由扩散生成，防止二次扩散
            newDanmaku.setDiffusionSpawned(true);

            // 生成随机方向（球面均匀分布）
            double theta = random.nextDouble() * 2 * Math.PI;      // 水平角
            double phi = Math.acos(2 * random.nextDouble() - 1);   // 垂直角（保证球面均匀）

            double dx = Math.sin(phi) * Math.cos(theta);
            double dy = Math.sin(phi) * Math.sin(theta);
            double dz = Math.cos(phi);

            // 设置速度（速度大小与原弹幕当前速度一致或使用固定值）
            float speed = (float) danmaku.getDeltaMovement().length() / 2;
            if (speed < 0.1f) speed = DanmakuShootHelper.VAL_DEF / 4; // 若原弹幕速度过小，使用默认速度

            newDanmaku.setDeltaMovement(dx * speed, dy * speed, dz * speed);

            DanmakuShootHelper.addEntityAndSound(level, owner, newDanmaku);
        }

        // 播放一个音效提示（可选）
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.EVOKER_CAST_SPELL, owner.getSoundSource(), 0.5f, 1.2f);
    }

    /**
     * 寻找适合追踪的敌对目标
     * @param danmaku 弹幕
     * @return 最近的符合条件的生物，若无则返回 null
     */
    protected static LivingEntity findHomingTarget(DanmakuBase danmaku) {
        int tickCount = danmaku.tickCount;
        double maxDistance = tickCount < HOMING_COOLDOWN ? 16 : 8;
        Level level = danmaku.level();
        Entity owner = danmaku.getOwner();
        LivingEntity closestTarget = null;
        if (owner instanceof LivingEntity living) {
            AABB searchBox = danmaku.getBoundingBox().inflate(maxDistance);
            List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, searchBox, e -> e != living && e.isAlive() && e instanceof Enemy);

            double closestDistanceSqr = Double.MAX_VALUE;

            for (LivingEntity entity : entities) {
                // 1. 刚发射时的目标必须直接可见（无方块遮挡）
                if (tickCount <= HOMING_COOLDOWN && !living.hasLineOfSight(entity)) continue;

                // 2. 计算距离（使用平方距离，避免 sqrt）
                double distSqr = entity.distanceToSqr(danmaku);
                if (distSqr > maxDistance * maxDistance) continue;

                if (distSqr < closestDistanceSqr) {
                    closestDistanceSqr = distSqr;
                    closestTarget = entity;
                }
            }
        }

        return closestTarget;
    }

    /**
     * 击中方块后应用元素效果
     * @param result 方块信息
     * @param elementType 元素类型
     * @param danmaku 弹幕
     */
    protected static void applyElementEffects(BlockHitResult result, DanmakuElementType elementType, DanmakuBase danmaku) {
        Direction direction = result.getDirection();
        BlockPos pos = result.getBlockPos();
        Level level = danmaku.level();
        BlockState state = level.getBlockState(pos);
        RandomSource random = level.getRandom();

        switch (elementType) {
            case FIRE -> {
                // 火：点燃 TNT，或在击中面偏移处放火
                if (state.getBlock() instanceof TntBlock tntBlock) {
                    LivingEntity owner = danmaku.getOwner() instanceof LivingEntity le ? le : null;
                    tntBlock.onCaughtFire(state, level, pos, direction, owner);
                    level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                } else if (isExtinguishCampfire(state)) { // 营火
                    changeCampfireLit(level, pos, state, true);
                } else if (isExtinguishCandle(state)) { // 蜡烛
                    changeCandleLit(level, pos, state, true);
                } else {
                    BlockPos firePos = pos.relative(direction);
                    if (level.getBlockState(firePos).canBeReplaced()) {
                        BlockState fire = Blocks.FIRE.defaultBlockState();
                        if (direction.getAxis().isHorizontal()) {
                            fire = fire.setValue(FireBlock.PROPERTY_BY_DIRECTION.get(direction.getOpposite()), true);
                        }
                        level.setBlockAndUpdate(firePos, fire);
                    }
                }
            }

            case ICE -> {
                if (state.getBlock() instanceof FireBlock) {
                    level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                } else {
                    // 在击中面偏移处覆一层雪（类似雪傀儡脚印）
                    BlockPos snowPos = pos.relative(direction);
                    if (level.getBlockState(snowPos).canBeReplaced() && Blocks.SNOW.defaultBlockState().canSurvive(level, snowPos)) {
                        level.setBlockAndUpdate(snowPos, Blocks.SNOW.defaultBlockState());
                    }
                }
            }

            case EARTH -> {
                // 土：破坏硬度在 (0, 5) 之间的方块，带掉落物
                float hardness = state.getDestroySpeed(level, pos);
                if (hardness > 0 && hardness < 5.0F && !state.is(BlockTags.WITHER_IMMUNE) && !(state.getBlock() instanceof LiquidBlock)) {
                    level.destroyBlock(pos, true, danmaku.getOwner());
                }
            }

            case WOOD -> {
                // 木：催熟作物/树苗；草方块/泥土周围生成花草
                BlockPos cropPos = pos.above();
                BlockState corpState = level.getBlockState(cropPos);
                if (state.getBlock() instanceof FarmBlock){ // 击中的是耕地 → 催熟上方作物
                    performBonemeal(corpState, level, cropPos);
                }else if (state.is(BlockTags.DIRT)) {
                    // 上方有可催熟植物就催熟，否则在附近生花草
                    if (!performBonemeal(corpState, level, cropPos)) {
                        spawnRandomPlants(level, pos);
                    }
                }
            }

            case GOLD -> {
                // 金：还原已氧化的铜质方块（逐级褪色），破坏金属矿石
                if (state.getBlock() instanceof WeatheringCopper copper) {
                    // 当前不是未氧化状态时，还原到上一阶段
                    if (copper.getAge() != WeatheringCopper.WeatherState.UNAFFECTED) {
                        WeatheringCopper.getPrevious(state).ifPresent(prev -> {
                            level.setBlockAndUpdate(pos, prev);
                            level.levelEvent(LevelEvent.PARTICLES_SCRAPE, pos, 0);
                            level.playSound(null, pos, SoundEvents.AXE_SCRAPE, SoundSource.BLOCKS, 1.0F, 1.0F);
                        });
                    }
                } else if (isIronOre(state)) {
                    level.destroyBlock(pos, true, danmaku.getOwner());
                }
            }

            case WATER -> {
                // 水：加速铜质方块氧化（与金元素的还原效果对称）
                if (state.getBlock() instanceof WeatheringCopper copper) {
                    // 已是 OXIDIZED 时 getNext 返回 empty，ifPresent 不会执行，安全
                    copper.getNext(state).ifPresent(next -> level.setBlockAndUpdate(pos, next));
                } else if (state.getBlock() instanceof FireBlock) { // 水：灭火、熄灭营火、熄灭蜡烛、湿润耕地
                    level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                    level.levelEvent(LevelEvent.SOUND_EXTINGUISH_FIRE, pos, 0);
                } else if (isLitCampfire(state)) {
                    changeCampfireLit(level, pos, state, false);
                    level.levelEvent(LevelEvent.SOUND_EXTINGUISH_FIRE, pos, 0);
                } else if (isLitCandle(state)) {
                    changeCandleLit(level, pos, state, false);
                    level.levelEvent(LevelEvent.SOUND_EXTINGUISH_FIRE, pos, 0);
                } else if (state.is(Blocks.FARMLAND) && state.getValue(BlockStateProperties.MOISTURE) < 7) {
                    level.setBlockAndUpdate(pos, state.setValue(BlockStateProperties.MOISTURE, 7));
                }
            }

            case POISON -> {
                // 草方块/菌丝变泥土
                if (state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.MYCELIUM)) {
                    level.setBlockAndUpdate(pos, Blocks.DIRT.defaultBlockState());
                }

                // ① 击中处本身就是植物（植物碰撞箱为空时不会触发，但高草/藤蔓等有部分碰撞的方块可能命中）
                if (isPlant(state)) {
                    witherPlant(level, pos);
                }

                // ② 击中位置上方是植物（草方块上的花、耕地上的作物、泥土上的树苗）
                BlockPos abovePos = pos.above();
                BlockState aboveState = level.getBlockState(abovePos);
                if (isPlant(aboveState)) {
                    witherPlant(level, abovePos);
                    // 高草/大型蕨的上半部分
                    if (aboveState.is(Blocks.TALL_GRASS) || aboveState.is(Blocks.LARGE_FERN)) {
                        BlockPos above2 = abovePos.above();
                        BlockState above2State = level.getBlockState(above2);
                        if (above2State.is(aboveState.getBlock())) {
                            level.setBlockAndUpdate(above2, Blocks.AIR.defaultBlockState());
                        }
                    }
                }

                // ③ 周围一格内（3×1×3）的植物随机枯萎
                for (BlockPos target : BlockPos.betweenClosed(pos.offset(-1, 0, -1), pos.offset(1, 0, 1))) {
                    if (target.equals(pos) || target.equals(abovePos)) continue;   // 已单独处理
                    BlockState targetState = level.getBlockState(target);
                    if (isPlant(targetState) && random.nextFloat() < 0.5F) {
                        witherPlant(level, target.immutable());
                    }
                }
            }

            case LIGHTNING -> {
                // 光：在击中面偏移处放置火把（提供光源） 亮度<5
                BlockPos lightPos = pos.relative(direction);
                if (level.getBlockState(lightPos).canBeReplaced() && level.getBrightness(LightLayer.BLOCK, pos) < 5) {
                    // 优先尝试立在方块上的火把
                    BlockState torch = Blocks.TORCH.defaultBlockState();
                    if (torch.canSurvive(level, lightPos)) {
                        level.setBlockAndUpdate(lightPos, torch);
                    } else { // 贴墙火把
                        BlockState wallTorch = Blocks.WALL_TORCH.defaultBlockState();
                        for (Direction d : Direction.Plane.HORIZONTAL) {
                            BlockState candidate = wallTorch.setValue(WallTorchBlock.FACING, d);
                            if (candidate.canSurvive(level, lightPos)) {
                                level.setBlockAndUpdate(lightPos, candidate);
                                break;
                            }
                        }
                    }
                }
                // 发光粒子反馈
                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
                            8, 0.3, 0.3, 0.3, 0.02);
                }
            }

            case DARKNESS -> {
                // 暗：熄灭周围一格内（3×3×3）的所有光源
                for (BlockPos target : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
                    BlockState targetState = level.getBlockState(target);

                    // 火把（含墙火把，WallTorchBlock 继承 TorchBlock）
                    // 灯笼（含灵魂灯笼）
                    // 萤石、海晶灯、菌光体：直接移除
                    if (isLightingBlock(state)) {
                        level.setBlockAndUpdate(target, Blocks.AIR.defaultBlockState());
                    } else if (isLitCampfire(state)) { // 营火：只熄灭，保留方块
                        changeCampfireLit(level, target, targetState, false);
                    } else if (isLitCandle(targetState)) { // 蜡烛
                        changeCandleLit(level, target, targetState, false);
                    }
                }

                // 粒子反馈
                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.SQUID_INK, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
                            10, 0.3, 0.3, 0.3, 0.02);
                }
            }

            default -> { }
        }

        danmaku.discard();
    }

    /**
     * 金元素破甲：无视目标 50% 的护甲减伤
     * 只调整传入 hurt() 的伤害值，不改变伤害源，
     * 因此抗性提升、附魔保护等仍按原版结算。
     */
    protected static float applyGoldArmorPiercing(LivingEntity target, float baseDamage) {
        float armor = target.getArmorValue();
        if (armor <= 0) return baseDamage;

        float toughness = (float) target.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
        // 原版护甲减伤公式（LivingEntity.getDamageAfterArmorAbsorb 的等效计算）
        float effectiveArmor = Math.min(20.0F,
                Math.max(armor / 5.0F, armor - baseDamage / (2.0F + toughness / 4.0F)));
        float reduction = effectiveArmor / 25.0F;   // 0 ~ 0.8
        if (reduction <= 0 || reduction >= 1) return baseDamage;

        // 无视 50% 护甲减伤；改成 1.0 就是完全无视护甲
        final float pierceRatio = 0.5F;

        // 目标最终伤害 = baseDamage * (1 - reduction * (1 - pierceRatio))
        // hurt() 内部还会再乘一次 (1 - reduction)，所以反推输入值
        float targetDamage = baseDamage * (1.0F - reduction * (1.0F - pierceRatio));
        return targetDamage / (1.0F - reduction);
    }

    /**
     * 圣光命中恢复：每次命中恢复 2 点生命（1 颗心），
     * 满血时不溢出不消耗，但仍显示粒子提示。
     */
    protected static void healOwnerOnLightHit(LivingEntity owner, Level level) {
        float maxHealth = owner.getMaxHealth();
        if (owner.getHealth() < maxHealth) {
            owner.heal(2.0F);
        }
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.HEART, owner.getX(), owner.getY() + owner.getBbHeight() * 0.8, owner.getZ(),
                    3, 0.3, 0.3, 0.3, 0.02);
        }
    }

    /** 发光方块 */
    private static boolean isLightingBlock(BlockState state){
        return state.getBlock() instanceof TorchBlock || state.getBlock() instanceof LanternBlock
                || state.is(Blocks.GLOWSTONE) || state.is(Blocks.SEA_LANTERN) || state.is(Blocks.SHROOMLIGHT);
    }

    /** 金属矿物 */
    private static boolean isIronOre(BlockState state) {
        return state.is(BlockTags.COPPER_ORES) || state.is(BlockTags.IRON_ORES) || state.is(BlockTags.GOLD_ORES)
                || state.is(BlockTags.DIAMOND_ORES) || state.is(Blocks.ANCIENT_DEBRIS);
    }

    /** 熄灭或点燃蜡烛 */
    private static void changeCandleLit(Level level, BlockPos pos, BlockState state, boolean flag) {
        level.setBlockAndUpdate(pos, state.setValue(CampfireBlock.LIT, flag));
    }

    /** 熄灭或点燃营火 */
    private static void changeCampfireLit(Level level, BlockPos pos, BlockState state, boolean flag) {
        level.setBlockAndUpdate(pos, state.setValue(CampfireBlock.LIT, flag));
    }

    /**
     * 是点燃的蜡烛？
     */
    private static boolean isLitCandle(BlockState state) {
        return state.getBlock() instanceof CandleBlock && state.getValue(CandleBlock.LIT);
    }

    /**
     * 是点燃的营火？
     */
    private static boolean isLitCampfire(BlockState state) {
        return state.getBlock() instanceof CampfireBlock && state.getValue(CampfireBlock.LIT);
    }

    /**是熄灭的蜡烛？*/
    private static boolean isExtinguishCandle(BlockState state) {
        return state.getBlock() instanceof CandleBlock && !state.getValue(CandleBlock.LIT);
    }

    /** 是熄灭的蜡烛？*/
    private static boolean isExtinguishCampfire(BlockState state) {
        return state.getBlock() instanceof CampfireBlock && !state.getValue(CampfireBlock.LIT);
    }

    /**
     * 催熟指定位置的方块（作物、树苗等）
     * @return 是否成功催熟
     */
    private static boolean performBonemeal(BlockState cropState, Level level, BlockPos cropPos) {
        if (!(cropState.getBlock() instanceof BonemealableBlock bonemealable)) return false;
        // 先检查是否可催熟（已成熟、光照不足等会返回 false）
        if (!bonemealable.isValidBonemealTarget(level, cropPos, cropState, false)) return false;
        if (!(level instanceof ServerLevel serverLevel)) return false;

        RandomSource random = level.getRandom();
        if (!bonemealable.isBonemealSuccess(level, random, cropPos, cropState)) return false;

        bonemealable.performBonemeal(serverLevel, random, cropPos, cropState);
        spawnGrowParticles(serverLevel, cropPos);
        return true;
    }

    /**
     * 在草方块/泥土附近随机生成花草
     */
    private static void spawnRandomPlants(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof BonemealableBlock) {
            BoneMealItem.growCrop(new ItemStack(Items.BONE_MEAL), level, pos);
            if (level instanceof ServerLevel serverLevel) {
                spawnGrowParticles(serverLevel, pos.above());
            }
        }
    }

    /** 是否是会被毒枯萎的植物方块 */
    private static boolean isPlant(BlockState state) {
        return state.is(BlockTags.FLOWERS) || state.is(BlockTags.CROPS) || state.is(Blocks.GRASS) || state.is(Blocks.TALL_GRASS)
                || state.is(Blocks.LARGE_FERN) || state.is(Blocks.FERN) || state.is(Blocks.SWEET_BERRY_BUSH);
    }

    /** 枯萎植物，枯灌木放不下时直接移除 */
    private static void witherPlant(Level level, BlockPos pos) {
        BlockState deadBush = Blocks.DEAD_BUSH.defaultBlockState();
        boolean placed = deadBush.canSurvive(level, pos);
        level.setBlockAndUpdate(pos, placed ? deadBush : Blocks.AIR.defaultBlockState());

        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.ITEM_SLIME, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                    5, 0.2, 0.2, 0.2, 0.01);
        }
    }

    /**
     * 催熟成功时的绿色粒子 + 音效（模仿原版骨粉）
     */
    private static void spawnGrowParticles(ServerLevel level, BlockPos pos) {
        level.sendParticles(
                ParticleTypes.HAPPY_VILLAGER,
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                8, 0.3, 0.3, 0.3, 0.02);
        level.playSound(null, pos, SoundEvents.BONE_MEAL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
    }
}
