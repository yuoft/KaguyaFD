package com.yuo.kaguya.Client.Render.Mob.Bubble;

import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.chatbubble.IChatBubbleRenderer;
import com.yuo.kaguya.KaguyaUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class YsmTextChatBubbleData implements IYsmChatBubbleData {
    public static final ResourceLocation ID = KaguyaUtils.fa("touhou_little_maid", "text");
    private final int existTick;
    private final ResourceLocation bg;
    private final int priority;
    private Component text;
    @OnlyIn(Dist.CLIENT)
    private IYsmChatBubbleRenderer renderer;

    private YsmTextChatBubbleData(int existTick, Component text, ResourceLocation bg, int priority) {
        this.existTick = existTick;
        this.text = text;
        this.bg = bg;
        this.priority = priority;
    }

    private YsmTextChatBubbleData(int existTick, Component text, ResourceLocation bg) {
        this(existTick, text, bg, 0);
    }

    public static YsmTextChatBubbleData type1(Component text) {
        return new YsmTextChatBubbleData(120, text, TYPE_1);
    }

    public static YsmTextChatBubbleData type2(Component text) {
        return new YsmTextChatBubbleData(120, text, TYPE_2);
    }

    public static YsmTextChatBubbleData create(int existTick, Component text, ResourceLocation bg, int priority) {
        return new YsmTextChatBubbleData(existTick, text, bg, priority);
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

    public void setText(Component text) {
        this.text = text;
    }

    @OnlyIn(Dist.CLIENT)
    public IYsmChatBubbleRenderer getRenderer(IChatBubbleRenderer.Position position) {
        if (this.renderer == null) {
            this.renderer = new YsmTextChatBubbleRenderer(this.text, this.bg, position);
        }

        return this.renderer;
    }

    public static class TextChatSerializer implements IYsmChatBubbleData.ChatSerializer {
        public TextChatSerializer() {
        }

        public IYsmChatBubbleData readFromBuff(FriendlyByteBuf buf) {
            return new YsmTextChatBubbleData(120, buf.readComponent(), buf.readResourceLocation());
        }

        public void writeToBuff(FriendlyByteBuf buf, IYsmChatBubbleData data) {
            YsmTextChatBubbleData textChat = (YsmTextChatBubbleData)data;
            buf.writeComponent(textChat.text);
            buf.writeResourceLocation(textChat.bg);
        }
    }
}