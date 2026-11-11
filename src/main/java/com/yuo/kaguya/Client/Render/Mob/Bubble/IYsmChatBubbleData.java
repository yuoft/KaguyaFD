package com.yuo.kaguya.Client.Render.Mob.Bubble;

import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.chatbubble.IChatBubbleRenderer;
import com.yuo.kaguya.KaguyaUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public interface IYsmChatBubbleData {
    ResourceLocation TYPE_1 = KaguyaUtils.fa("touhou_little_maid", "textures/entity/chat_bubble/type1.png");
    ResourceLocation TYPE_2 = KaguyaUtils.fa("touhou_little_maid", "textures/entity/chat_bubble/type2.png");
    int DEFAULT_EXIST_TICK = 300;
    int DEFAULT_PRIORITY = 0;

    int existTick();

    ResourceLocation id();

    default int priority() {
        return 0;
    }

    @OnlyIn(Dist.CLIENT)
    IYsmChatBubbleRenderer getRenderer(IChatBubbleRenderer.Position var1);

    public interface ChatSerializer {
        IYsmChatBubbleData readFromBuff(FriendlyByteBuf var1);

        void writeToBuff(FriendlyByteBuf var1, IYsmChatBubbleData var2);
    }
}
