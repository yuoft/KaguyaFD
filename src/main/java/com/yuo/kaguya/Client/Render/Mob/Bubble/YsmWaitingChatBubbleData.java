package com.yuo.kaguya.Client.Render.Mob.Bubble;

import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.chatbubble.IChatBubbleRenderer;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.chatbubble.implement.WaitingChatBubbleRenderer;
import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.IChatBubbleData;
import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.implement.WaitingChatBubbleData;
import com.yuo.kaguya.KaguyaUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class YsmWaitingChatBubbleData implements IYsmChatBubbleData {
    public static final ResourceLocation ID = KaguyaUtils.fa("touhou_little_maid", "waiting");
    private final int existTick;
    private final ResourceLocation bg;
    private final int priority;
    private final Component text;
    private final ResourceLocation icon;
    @OnlyIn(Dist.CLIENT)
    private IYsmChatBubbleRenderer renderer;

    private YsmWaitingChatBubbleData(int existTick, ResourceLocation bg, int priority, Component text, ResourceLocation icon) {
        this.existTick = existTick;
        this.bg = bg;
        this.priority = priority;
        this.text = text;
        this.icon = icon;
    }

    public static YsmWaitingChatBubbleData create(int existTick, ResourceLocation bg, int priority, Component text, ResourceLocation icon) {
        return new YsmWaitingChatBubbleData(existTick, bg, priority, text, icon);
    }

    public static YsmWaitingChatBubbleData create(Component text, ResourceLocation icon) {
        return new YsmWaitingChatBubbleData(120, TYPE_2, 0, text, icon);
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
            this.renderer = new YsmWaitingChatBubbleRenderer(this.bg, this.text, this.icon);
        }

        return this.renderer;
    }

    public static class WaitingChatSerializer implements IYsmChatBubbleData.ChatSerializer {
        public WaitingChatSerializer() {
        }

        public IYsmChatBubbleData readFromBuff(FriendlyByteBuf buf) {
            return new YsmWaitingChatBubbleData(120, buf.readResourceLocation(), 0, buf.readComponent(), buf.readResourceLocation());
        }

        public void writeToBuff(FriendlyByteBuf buf, IYsmChatBubbleData data) {
            YsmWaitingChatBubbleData textChat = (YsmWaitingChatBubbleData)data;
            buf.writeResourceLocation(textChat.bg);
            buf.writeComponent(textChat.text);
            buf.writeResourceLocation(textChat.icon);
        }
    }
}