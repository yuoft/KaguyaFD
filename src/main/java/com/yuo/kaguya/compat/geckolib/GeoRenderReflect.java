package com.yuo.kaguya.compat.geckolib;

import net.minecraft.world.entity.Entity;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.GeoReplacedEntityRenderer;

/**
 * GeckoLib 渲染器反射工具。
 * <p>
 * 用于读取 / 设置 GeckoLib 渲染器中的 protected 字段（scaleWidth、scaleHeight、animatable、currentEntity），
 * 使冰雕渲染可以复用原版渲染器的缩放和上下文，而不依赖公开 API。
 * <p>
 * 所有字段都做了懒初始化 + 失败静默处理，字段不存在时退化为 1.0F / 不设置，不会抛异常。
 */
public class GeoRenderReflect {

    // ===== GeoEntityRenderer 的缩放字段 =====
    private static java.lang.reflect.Field SCALE_WIDTH_FIELD;
    private static java.lang.reflect.Field SCALE_HEIGHT_FIELD;
    private static boolean SCALE_FIELDS_TRIED;

    // ===== GeoReplacedEntityRenderer 的缩放字段 =====
    private static java.lang.reflect.Field SCALE_WIDTH_RELPACE_FIELD;
    private static java.lang.reflect.Field SCALE_HEIGHT_RELPACE_FIELD;
    private static boolean SCALE_FIELDS_TRIED1;

    // ===== 两种渲染器的 animatable 字段 =====
    private static java.lang.reflect.Field ANIMATABLE_FIELD;
    private static java.lang.reflect.Field ANIMATABLE_REPLACE_FIELD;
    private static boolean ANIMATABLE_FIELDS_TRIED;

    // ===== GeoReplacedEntityRenderer 的 currentEntity 字段 =====
    private static java.lang.reflect.Field CURRENT_ENTITY_FIELD;
    private static boolean CURRENT_ENTITY_FIELD_TRIED;

    // ==================== currentEntity ====================

    /** 懒初始化：反射获取 GeoReplacedEntityRenderer.currentEntity 字段 */
    private static void tryInitCurrentEntityField() {
        if (CURRENT_ENTITY_FIELD_TRIED) return;
        CURRENT_ENTITY_FIELD_TRIED = true;
        try {
            CURRENT_ENTITY_FIELD = GeoReplacedEntityRenderer.class.getDeclaredField("currentEntity");
            CURRENT_ENTITY_FIELD.setAccessible(true);
        } catch (Exception ignored) {
        }
    }

    /** 设置 currentEntity，否则 GeoReplacedEntityRenderer.actuallyRender 内部会 NPE */
    protected static void setReplaceCurrentEntity(GeoReplacedEntityRenderer<?, ?> renderer, Entity entity) {
        tryInitCurrentEntityField();
        if (CURRENT_ENTITY_FIELD != null) {
            try {
                CURRENT_ENTITY_FIELD.set(renderer, entity);
            } catch (Exception ignored) {
            }
        }
    }

    // ==================== scaleWidth / scaleHeight ====================

    /** 懒初始化：反射获取 GeoEntityRenderer 的 scaleWidth / scaleHeight 字段 */
    private static void tryInitScaleFields() {
        if (SCALE_FIELDS_TRIED) return;
        SCALE_FIELDS_TRIED = true;
        try {
            SCALE_WIDTH_FIELD = GeoEntityRenderer.class.getDeclaredField("scaleWidth");
            SCALE_WIDTH_FIELD.setAccessible(true);
            SCALE_HEIGHT_FIELD = GeoEntityRenderer.class.getDeclaredField("scaleHeight");
            SCALE_HEIGHT_FIELD.setAccessible(true);
        } catch (Exception ignored) {
        }
    }

    /** 懒初始化：反射获取 GeoReplacedEntityRenderer 的 scaleWidth / scaleHeight 字段 */
    private static void tryInitScaleReplaceFields() {
        if (SCALE_FIELDS_TRIED1) return;
        SCALE_FIELDS_TRIED1 = true;
        try {
            SCALE_WIDTH_RELPACE_FIELD = GeoReplacedEntityRenderer.class.getDeclaredField("scaleWidth");
            SCALE_WIDTH_RELPACE_FIELD.setAccessible(true);
            SCALE_HEIGHT_RELPACE_FIELD = GeoReplacedEntityRenderer.class.getDeclaredField("scaleHeight");
            SCALE_HEIGHT_RELPACE_FIELD.setAccessible(true);
        } catch (Exception ignored) {
        }
    }

    /** 读取 GeoEntityRenderer 的 scaleWidth，失败返回 1.0F */
    protected static float getRendererScaleWidth(GeoEntityRenderer<?> renderer) {
        tryInitScaleFields();
        if (SCALE_WIDTH_FIELD != null) {
            try {
                return SCALE_WIDTH_FIELD.getFloat(renderer);
            } catch (Exception ignored) {
            }
        }
        return 1.0F;
    }

    /** 读取 GeoReplacedEntityRenderer 的 scaleWidth，失败返回 1.0F */
    protected static float getRendererScaleReplaceWidth(GeoReplacedEntityRenderer<?, ?> renderer) {
        tryInitScaleReplaceFields();
        if (SCALE_WIDTH_RELPACE_FIELD != null) {
            try {
                return SCALE_WIDTH_RELPACE_FIELD.getFloat(renderer);
            } catch (Exception ignored) {
            }
        }
        return 1.0F;
    }

    /** 读取 GeoEntityRenderer 的 scaleHeight，失败返回 1.0F */
    protected static float getRendererScaleHeight(GeoEntityRenderer<?> renderer) {
        tryInitScaleFields();
        if (SCALE_HEIGHT_FIELD != null) {
            try {
                return SCALE_HEIGHT_FIELD.getFloat(renderer);
            } catch (Exception ignored) {
            }
        }
        return 1.0F;
    }

    /** 读取 GeoReplacedEntityRenderer 的 scaleHeight，失败返回 1.0F */
    protected static float getRendererScaleReplaceHeight(GeoReplacedEntityRenderer<?, ?> renderer) {
        tryInitScaleReplaceFields();
        if (SCALE_HEIGHT_RELPACE_FIELD != null) {
            try {
                return SCALE_HEIGHT_RELPACE_FIELD.getFloat(renderer);
            } catch (Exception ignored) {
            }
        }
        return 1.0F;
    }

    // ==================== animatable ====================

    /** 懒初始化：反射获取两种渲染器的 animatable 字段 */
    private static void tryInitAnimatableFields() {
        if (ANIMATABLE_FIELDS_TRIED) return;
        ANIMATABLE_FIELDS_TRIED = true;
        try {
            ANIMATABLE_FIELD = GeoEntityRenderer.class.getDeclaredField("animatable");
            ANIMATABLE_FIELD.setAccessible(true);
        } catch (Exception ignored) {
        }
        try {
            ANIMATABLE_REPLACE_FIELD = GeoReplacedEntityRenderer.class.getDeclaredField("animatable");
            ANIMATABLE_REPLACE_FIELD.setAccessible(true);
        } catch (Exception ignored) {
        }
    }

    /** 设置 GeoEntityRenderer 的 animatable，否则 renderRecursively 中骨骼矩阵会 NPE */
    protected static void setAnimatable(GeoEntityRenderer<?> renderer,
                                        software.bernie.geckolib.core.animatable.GeoAnimatable animatable) {
        tryInitAnimatableFields();
        if (ANIMATABLE_FIELD != null) {
            try {
                ANIMATABLE_FIELD.set(renderer, animatable);
            } catch (Exception ignored) {
            }
        }
    }

    /** 设置 GeoReplacedEntityRenderer 的 animatable，否则 renderRecursively 中骨骼矩阵会 NPE */
    protected static void setReplaceAnimatable(GeoReplacedEntityRenderer<?, ?> renderer,
                                               software.bernie.geckolib.core.animatable.GeoAnimatable animatable) {
        tryInitAnimatableFields();
        if (ANIMATABLE_REPLACE_FIELD != null) {
            try {
                ANIMATABLE_REPLACE_FIELD.set(renderer, animatable);
            } catch (Exception ignored) {
            }
        }
    }
}