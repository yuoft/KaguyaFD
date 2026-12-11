package com.yuo.kaguya.compat.maid;

import com.github.tartaricacid.touhoulittlemaid.api.entity.IMaid;
import com.github.tartaricacid.touhoulittlemaid.client.model.bedrock.BedrockModel;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.yuo.kaguya.KaguyaUtils;
import com.yuo.kaguya.client.render.ModRenderType;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

public class IceMaidLayer extends RenderLayer<Mob, BedrockModel<Mob>> {

    protected static final ResourceLocation ICE_TEXTURE = KaguyaUtils.def("textures/block/ice.png");
    protected static final ResourceLocation[] CRACK_STAGES = new ResourceLocation[]{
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

    public IceMaidLayer(LivingEntityRenderer<Mob, BedrockModel<Mob>> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Mob entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        IMaid maid = IMaid.convert(entity);
        if (maid == null) return;
        EntityMaid maidEntity = maid.asStrictMaid();
        if (maidEntity == null) return;
        if (!ClientMaidFrozenCache.isFrozen(maidEntity)) return;

        poseStack.pushPose();
        poseStack.translate(0,0.50f,-0.25f);
        // 冰层
        VertexConsumer iceConsumer = buffer.getBuffer(RenderType.entityTranslucent(ICE_TEXTURE));
        this.getParentModel().renderToBuffer(poseStack, iceConsumer, packedLight,
                OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 0.75F);

        // 裂纹
        int crackAmount = ClientMaidFrozenCache.getCrackAmount(maidEntity);
        if (crackAmount > 0) {
            ResourceLocation crackTex = CRACK_STAGES[Mth.clamp(crackAmount - 1, 0, CRACK_STAGES.length - 1)];
            VertexConsumer crackConsumer = buffer.getBuffer(ModRenderType.getIceCrackRenderType(crackTex));
            this.getParentModel().renderToBuffer(poseStack, crackConsumer, packedLight,
                    OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 0.8F);
        }
        poseStack.popPose();
    }
}