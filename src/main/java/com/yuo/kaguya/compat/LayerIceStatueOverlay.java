package com.yuo.kaguya.compat;

import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.EntityMaidRenderer;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class LayerIceStatueOverlay extends RenderLayer<EntityMaid, EntityMaidModel<?>> {

    private static final ResourceLocation ICE_TEXTURE = 
            new ResourceLocation("kaguya", "textures/block/ice.png");

    public LayerIceStatueOverlay(RenderLayerParent<EntityMaid, EntityMaidModel<?>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                       EntityMaid maid, float limbSwing, float limbSwingAmount,
                       float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {

        // 1. 状态检查：只有被冰封的女仆才渲染
        if (!isFrozen(maid)) return;

        // 2. 获取父渲染器已经配置好的模型（Bedrock 或 GeckoLib 的统一包装）
        EntityMaidModel<?> model = this.getParentModel();

        // 3. 渲染半透明冰层
        VertexConsumer iceConsumer = buffer.getBuffer(RenderType.entityTranslucent(ICE_TEXTURE));
        model.renderToBuffer(poseStack, iceConsumer, packedLight, OverlayTexture.NO_OVERLAY,
                1.0F, 1.0F, 1.0F, 0.75F); // 半透明

        // 4. 如果存在裂纹，再叠加一层裂纹纹理
        int crackAmount = getCrackAmount(maid);
        if (crackAmount > 0) {
            // 复用你已有的裂纹纹理和 RenderType 逻辑
            // ResourceLocation crackTex = CRACK_STAGES[Mth.clamp(crackAmount - 1, 0, 9)];
            // VertexConsumer crackConsumer = buffer.getBuffer(ModRenderType.getIceCrackRenderType(crackTex));
            // model.renderToBuffer(poseStack, crackConsumer, packedLight, OverlayTexture.NO_OVERLAY,
            //         1.0F, 1.0F, 1.0F, 0.5F);
        }
    }

    private boolean isFrozen(EntityMaid maid) {
        // 见下方“状态同步”一节
        return false;
    }

    private int getCrackAmount(EntityMaid maid) {
        return 0;
    }
}