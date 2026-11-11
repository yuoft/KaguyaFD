package com.yuo.kaguya.Client.Render.Mob;

import com.github.tartaricacid.touhoulittlemaid.client.model.bedrock.BedrockModel;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.EntityMaidRenderer;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.chatbubble.ChatBubbleRenderer;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.chatbubble.EntityGraphics;
import com.github.tartaricacid.touhoulittlemaid.config.subconfig.MaidConfig;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.mojang.blaze3d.vertex.PoseStack;
import com.yuo.kaguya.Client.Render.Mob.Bubble.YSMChatBubbleRenderer;
import com.yuo.kaguya.Client.Render.Mob.Bubble.YSMEntityGraphics;
import com.yuo.kaguya.Entity.Mob.KFDBaseMob;
import com.yuo.kaguya.KaguyaUtils;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class YSMModelRender extends MobRenderer<KFDBaseMob, BedrockModel<KFDBaseMob>> {
    private static final ResourceLocation DEFAULT_TEXTURE = KaguyaUtils.fa("touhou_little_maid", "textures/entity/empty.png");

    private final EntityMaidRenderer maidRenderer;
    private YSMChatBubbleRenderer chatBubbleRenderer;

    public YSMModelRender(Context context) {
        super(context, new BedrockModel<>(), 0.5F);
        this.maidRenderer = new EntityMaidRenderer(context);
        this.addLayer(new YSMHeldItemLayer(this, context.getItemInHandRenderer()));
        this.chatBubbleRenderer = new YSMChatBubbleRenderer(this);
    }


    @Override
    public void render(KFDBaseMob mob, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        maidRenderer.render(mob, entityYaw, partialTicks, poseStack, bufferSource, packedLight);

        if (MaidConfig.GLOBAL_MAID_SHOW_CHAT_BUBBLE.get()) {
            poseStack.pushPose();
            float offsetY = mob.getNameTagOffsetY();
            if (mob.isMaidInSittingPose()) {
                offsetY -= 0.25F;
            }

            poseStack.translate(0.0F, offsetY, 0.0F);
            poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
            poseStack.scale(-0.025F, -0.025F, 0.025F);
            YSMEntityGraphics graphics = new YSMEntityGraphics(bufferSource, poseStack, mob, packedLight, partialTicks);
            this.chatBubbleRenderer.render(graphics);
            poseStack.popPose();
        }
    }

    @Override
    public ResourceLocation getTextureLocation(KFDBaseMob maid) {
        return DEFAULT_TEXTURE;
    }

    public EntityRenderDispatcher getDispatcher() {
        return this.entityRenderDispatcher;
    }
}