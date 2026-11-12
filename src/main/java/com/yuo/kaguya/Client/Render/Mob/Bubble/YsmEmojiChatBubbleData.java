package com.yuo.kaguya.Client.Render.Mob.Bubble;

import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.chatbubble.IChatBubbleRenderer;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.chatbubble.implement.EmojiChatBubbleRenderer;
import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.IChatBubbleData;
import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.implement.EmojiChatBubbleData;
import com.yuo.kaguya.KaguyaUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class YsmEmojiChatBubbleData implements IYsmChatBubbleData {
    public static final ResourceLocation ID = KaguyaUtils.fa("touhou_little_maid", "emoji");
    private final ResourceLocation bg;
    @OnlyIn(Dist.CLIENT)
    private IYsmChatBubbleRenderer renderer;

    public YsmEmojiChatBubbleData(ResourceLocation bg) {
        this.bg = bg;
    }

    public static YsmEmojiChatBubbleData create() {
        return new YsmEmojiChatBubbleData(TYPE_2);
    }

    public int existTick() {
        return 120;
    }

    public ResourceLocation id() {
        return ID;
    }

    @OnlyIn(Dist.CLIENT)
    public IYsmChatBubbleRenderer getRenderer(IChatBubbleRenderer.Position position) {
        if (this.renderer == null) {
            this.renderer = new YsmEmojiChatBubbleRenderer(this.bg);
        }

        return this.renderer;
    }

    public static class EmojiChatSerializer implements IYsmChatBubbleData.ChatSerializer {
        public EmojiChatSerializer() {
        }

        public IYsmChatBubbleData readFromBuff(FriendlyByteBuf buf) {
            ResourceLocation bg = buf.readResourceLocation();
            return new YsmEmojiChatBubbleData(bg);
        }

        public void writeToBuff(FriendlyByteBuf buf, IYsmChatBubbleData data) {
            YsmEmojiChatBubbleData emojiChat = (YsmEmojiChatBubbleData)data;
            buf.writeResourceLocation(emojiChat.bg);
        }
    }
}
