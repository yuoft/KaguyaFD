package com.yuo.kaguya.compat.maid;

import com.github.tartaricacid.touhoulittlemaid.api.entity.IMaid;
import com.github.tartaricacid.touhoulittlemaid.client.entity.GeckoMaidEntity;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.GeckoEntityMaidRenderer;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.geckolib3.geo.GeoLayerRenderer;
import com.github.tartaricacid.touhoulittlemaid.geckolib3.geo.IGeoEntity;
import com.github.tartaricacid.touhoulittlemaid.geckolib3.geo.IGeoEntityRenderer;
import com.github.tartaricacid.touhoulittlemaid.geckolib3.geo.animated.AnimatedGeoModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.yuo.kaguya.client.render.ModRenderType;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

public class IceGeoMaidLayer<T extends Mob, R extends IGeoEntityRenderer<T>> extends GeoLayerRenderer<T, R> {

    private final R geoEntityRenderer;

    public IceGeoMaidLayer(R renderer) {
        super(renderer);
        this.geoEntityRenderer = renderer;
    }

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public GeoLayerRenderer<T, R> copy(IGeoEntityRenderer iGeoEntityRenderer) {
        return new IceGeoMaidLayer(iGeoEntityRenderer);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        IMaid maid = IMaid.convert(entity);
        if (maid == null) return;
        EntityMaid maidEntity = maid.asStrictMaid();
        if (maidEntity == null) return;
        if (!ClientMaidFrozenCache.isFrozen(maidEntity)) return;

        // 与 MaidGeoLayer 一致的取模型路径
        IGeoEntity geoEntity = this.getGeoEntity(entity);
        if (!(geoEntity instanceof GeckoMaidEntity<?>)) return;
        if (!(this.geoEntityRenderer instanceof GeckoEntityMaidRenderer)) return;

        GeckoEntityMaidRenderer<T> renderer = (GeckoEntityMaidRenderer<T>) this.geoEntityRenderer;
        AnimatedGeoModel currentModel = renderer.getAnimatableEntity(entity).getCurrentModel();
        if (currentModel == null) return;

        poseStack.pushPose();

        // 冰层
        RenderType iceType = RenderType.entityTranslucent(IceMaidLayer.ICE_TEXTURE);
        VertexConsumer iceConsumer = buffer.getBuffer(iceType);
        renderer.render(currentModel, entity, partialTick, iceType, poseStack, buffer, iceConsumer, packedLight,
                OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 0.75F);

        // 裂纹
        int crackAmount = ClientMaidFrozenCache.getCrackAmount(maidEntity);
        if (crackAmount > 0) {
            ResourceLocation crackTex = IceMaidLayer.CRACK_STAGES[Mth.clamp(crackAmount - 1, 0, IceMaidLayer.CRACK_STAGES.length - 1)];
            RenderType crackType = ModRenderType.getIceCrackRenderType(crackTex);
            VertexConsumer crackConsumer = buffer.getBuffer(crackType);
            renderer.render(currentModel, entity, partialTick, crackType, poseStack, buffer, crackConsumer, packedLight,
                    OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 0.8F);
        }

        poseStack.popPose();
    }
}