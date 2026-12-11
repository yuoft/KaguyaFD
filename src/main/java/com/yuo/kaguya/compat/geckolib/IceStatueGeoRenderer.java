package com.yuo.kaguya.compat.geckolib;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.yuo.kaguya.KaguyaUtils;
import com.yuo.kaguya.client.render.ModRenderType;
import com.yuo.kaguya.entity.IceStatueEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.GeoReplacedEntityRenderer;

/**
 * GeckoLib 渲染隔离类。
 */
public final class IceStatueGeoRenderer {
    // 冰裂纹纹理 (0-9)
    private static final ResourceLocation[] CRACK_STAGES = new ResourceLocation[]{
            KaguyaUtils.def("textures/block/destroy_stage_0.png"),
            KaguyaUtils.def("textures/block/destroy_stage_1.png"),
            KaguyaUtils.def("textures/block/destroy_stage_2.png"),
            KaguyaUtils.def("textures/block/destroy_stage_3.png"),
            KaguyaUtils.def("textures/block/destroy_stage_4.png"),
            KaguyaUtils.def("textures/block/destroy_stage_5.png"),
            KaguyaUtils.def("textures/block/destroy_stage_6.png"),
            KaguyaUtils.def("textures/block/destroy_stage_7.png"),
            KaguyaUtils.def("textures/block/destroy_stage_8.png"),
            KaguyaUtils.def("textures/block/destroy_stage_9.png")};

    // 冰材质
    private static final ResourceLocation ICE_TEXTURE = KaguyaUtils.def("textures/block/ice.png");

    private IceStatueGeoRenderer() {
    }

    /**
     * 尝试用 GeckoLib 渲染冰雕。
     *
     * @return true 表示已处理（含裂纹），调用方应直接返回；
     * false 表示不是 Gecko 实体或无法取得 model，调用方应走通用分支。
     */
    public static boolean tryRender(IceStatueEntity statue, LivingEntity fakeEntity, PoseStack poseStack, MultiBufferSource buffer, int packedLight, float partialTicks) {

        EntityRenderer<?> rawRenderer = Minecraft.getInstance().getEntityRenderDispatcher().renderers.get(statue.getTrappedEntityType());

        // 情况 A：实体本身是 GeoAnimatable，使用其对应的 GeoEntityRenderer
        if (fakeEntity instanceof GeoAnimatable animatable) {
            if (rawRenderer instanceof GeoEntityRenderer<?> rawGeoRenderer) {
                GeoModel<?> model = rawGeoRenderer.getGeoModel();
                if (model != null) {
                    renderGeoStatue(statue, fakeEntity, rawGeoRenderer, model, animatable, false, poseStack, buffer, packedLight, partialTicks);
                    if (statue.getCrackAmount() > 0) {
                        renderGeoStatue(statue, fakeEntity, rawGeoRenderer, model, animatable, true, poseStack, buffer, packedLight, partialTicks);
                    }
                    return true;
                }
            }
        }
        // 情况 B：实体不是 GeoAnimatable，但渲染器是 GeoReplacedEntityRenderer（替换原版模型）
        else if (rawRenderer instanceof GeoReplacedEntityRenderer<?, ?> rawReplacedRenderer) {
            GeoModel<?> model = rawReplacedRenderer.getGeoModel();
            GeoAnimatable animatable = rawReplacedRenderer.getAnimatable();
            if (model != null && animatable != null) {
                renderGeoReplaceStatue(statue, fakeEntity, rawReplacedRenderer, model, animatable, false, poseStack, buffer, packedLight, partialTicks);
                if (statue.getCrackAmount() > 0) {
                    renderGeoReplaceStatue(statue, fakeEntity, rawReplacedRenderer, model, animatable, true, poseStack, buffer, packedLight, partialTicks);
                }
                return true;
            }
        }
        return false;
    }

    /**
     * gecko模型渲染
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void renderGeoStatue(IceStatueEntity statue, LivingEntity fakeEntity, GeoEntityRenderer<?> rawRenderer, GeoModel<?> rawModel, GeoAnimatable animatable, boolean isCrack, PoseStack poseStack, MultiBufferSource buffer, int packedLight, float partialTicks) {

        syncRotation(statue, fakeEntity);
        GeoRenderReflect.setAnimatable(rawRenderer, animatable);

        poseStack.pushPose();
        float trapped = statue.getTrappedScale();
        float sw = GeoRenderReflect.getRendererScaleWidth(rawRenderer);
        float sh = GeoRenderReflect.getRendererScaleHeight(rawRenderer);
        poseStack.scale(trapped * sw, trapped * sh, trapped * sw);

        int crackIdx = Mth.clamp(statue.getCrackAmount() - 1, 0, CRACK_STAGES.length - 1);
        ResourceLocation crackTex = CRACK_STAGES[crackIdx];

        BakedGeoModel baked = rawModel.getBakedModel(((GeoModel) rawModel).getModelResource(animatable, rawRenderer));
        RenderType renderType = isCrack ? ModRenderType.getIceCrackRenderType(crackTex) : RenderType.entityTranslucent(ICE_TEXTURE);
        VertexConsumer consumer = buffer.getBuffer(renderType);

        // isReRender = true：跳过 handleAnimations，冰雕静止
        ((GeoEntityRenderer) rawRenderer).actuallyRender(poseStack, (Entity) animatable, baked, renderType, buffer, consumer,
                true, partialTicks, packedLight, OverlayTexture.NO_OVERLAY, 1, 1, 1, isCrack ? 0.75f : 0.9f);

        poseStack.popPose();
    }

    /**
     * gecko替换原版模型渲染
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void renderGeoReplaceStatue(IceStatueEntity statue, LivingEntity fakeEntity, GeoReplacedEntityRenderer<?, ?> rawRenderer, GeoModel<?> rawModel, GeoAnimatable animatable, boolean isCrack, PoseStack poseStack, MultiBufferSource buffer, int packedLight, float partialTicks) {

        // 用原始 LivingEntity 同步朝向，animatable 通常不是 LivingEntity
        syncRotation(statue, fakeEntity);
        GeoRenderReflect.setReplaceAnimatable(rawRenderer, animatable);
        GeoRenderReflect.setReplaceCurrentEntity(rawRenderer, fakeEntity);

        poseStack.pushPose();
        float trapped = statue.getTrappedScale();
        float sw = GeoRenderReflect.getRendererScaleReplaceWidth(rawRenderer);
        float sh = GeoRenderReflect.getRendererScaleReplaceHeight(rawRenderer);
        poseStack.scale(trapped * sw, trapped * sh, trapped * sw);

        int crackIdx = Mth.clamp(statue.getCrackAmount() - 1, 0, CRACK_STAGES.length - 1);
        ResourceLocation crackTex = CRACK_STAGES[crackIdx];

        BakedGeoModel baked = rawModel.getBakedModel(((GeoModel) rawModel).getModelResource(animatable, rawRenderer));
        RenderType renderType = isCrack ? ModRenderType.getIceCrackRenderType(crackTex) : RenderType.entityTranslucent(ICE_TEXTURE);
        VertexConsumer consumer = buffer.getBuffer(renderType);

        ((GeoReplacedEntityRenderer) rawRenderer).actuallyRender(poseStack, animatable, baked, renderType, buffer, consumer,
                true, partialTicks, packedLight, OverlayTexture.NO_OVERLAY, 1, 1, 1, isCrack ? 0.75f : 0.9f);

        poseStack.popPose();
    }

    /**
     * 把冻结时的姿态同步到 fakeEntity，让 GeckoLib 内部的 applyRotations 能正确应用朝向。
     * 外层不再手动做 XP/YP 旋转，否则会与 applyRotations 内的 180-yaw 叠加，导致朝向错误。
     */
    private static void syncRotation(IceStatueEntity statue, LivingEntity fake) {
        fake.yBodyRot = statue.yBodyRot;
        fake.yBodyRotO = statue.yBodyRot;
        fake.yHeadRot = statue.yHeadRot;
        fake.yHeadRotO = statue.yHeadRot;
        fake.setYRot(statue.getYRot());
        fake.yRotO = statue.getYRot();
        fake.setXRot(statue.getXRot());
        fake.xRotO = statue.getXRot();
    }
}