package com.yuo.kaguya.client.render.mob.Bubble;

import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.chatbubble.IChatBubbleRenderer;
import com.yuo.kaguya.KaguyaUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class YsmImageChatBubbleData implements IYsmChatBubbleData {
    public static final ResourceLocation ID = KaguyaUtils.fa("touhou_little_maid", "image");
    private final int existTick;
    private final ResourceLocation bg;
    private final ResourceLocation image;
    private final int width;
    private final int height;
    private final int uOffset;
    private final int vOffset;
    private final int textureWidth;
    private final int textureHeight;
    private final int priority;
    @OnlyIn(Dist.CLIENT)
    private IYsmChatBubbleRenderer renderer;

    private YsmImageChatBubbleData(int existTick, ResourceLocation bg, ResourceLocation image, int width, int height, int uOffset, int vOffset, int textureWidth, int textureHeight, int priority) {
        this.existTick = existTick;
        this.bg = bg;
        this.image = image;
        this.width = width;
        this.height = height;
        this.uOffset = uOffset;
        this.vOffset = vOffset;
        this.textureWidth = textureWidth;
        this.textureHeight = textureHeight;
        this.priority = priority;
    }

    public static YsmImageChatBubbleData create(ResourceLocation image, int width, int height) {
        return new YsmImageChatBubbleData(120, TYPE_2, image, width, height, 0, 0, 256, 256, 0);
    }

    public static YsmImageChatBubbleData create(ResourceLocation image, int width, int height, int uOffset, int vOffset) {
        return new YsmImageChatBubbleData(120, TYPE_2, image, width, height, uOffset, vOffset, 256, 256, 0);
    }

    public static YsmImageChatBubbleData singleImage(ResourceLocation image, int width, int height) {
        return new YsmImageChatBubbleData(120, TYPE_2, image, width, height, 0, 0, width, height, 0);
    }

    public static YsmImageChatBubbleData create(int existTick, ResourceLocation bg, ResourceLocation image, int width, int height, int uOffset, int vOffset, int textureWidth, int textureHeight, int priority) {
        return new YsmImageChatBubbleData(existTick, bg, image, width, height, uOffset, vOffset, textureWidth, textureHeight, priority);
    }

    public int existTick() {
        return this.existTick;
    }

    public ResourceLocation id() {
        return ID;
    }

    public int priority() {
        return this.priority;
    }

    @OnlyIn(Dist.CLIENT)
    public IYsmChatBubbleRenderer getRenderer(IChatBubbleRenderer.Position position) {
        if (this.renderer == null) {
            this.renderer = new YsmImageChatBubbleRenderer(this.width, this.height, this.uOffset, this.vOffset, this.textureWidth, this.textureHeight, this.bg, this.image);
        }

        return this.renderer;
    }

    public static class ImageChatSerializer implements IYsmChatBubbleData.ChatSerializer {
        public ImageChatSerializer() {
        }

        public IYsmChatBubbleData readFromBuff(FriendlyByteBuf buf) {
            int width = buf.readVarInt();
            int height = buf.readVarInt();
            int uOffset = buf.readVarInt();
            int vOffset = buf.readVarInt();
            int textureWidth = buf.readVarInt();
            int textureHeight = buf.readVarInt();
            ResourceLocation bg = buf.readResourceLocation();
            ResourceLocation image = buf.readResourceLocation();
            return new YsmImageChatBubbleData(120, bg, image, width, height, uOffset, vOffset, textureWidth, textureHeight, 0);
        }

        public void writeToBuff(FriendlyByteBuf buf, IYsmChatBubbleData data) {
            YsmImageChatBubbleData imageChat = (YsmImageChatBubbleData)data;
            buf.writeVarInt(imageChat.width);
            buf.writeVarInt(imageChat.height);
            buf.writeVarInt(imageChat.uOffset);
            buf.writeVarInt(imageChat.vOffset);
            buf.writeVarInt(imageChat.textureWidth);
            buf.writeVarInt(imageChat.textureHeight);
            buf.writeResourceLocation(imageChat.bg);
            buf.writeResourceLocation(imageChat.image);
        }
    }
}
