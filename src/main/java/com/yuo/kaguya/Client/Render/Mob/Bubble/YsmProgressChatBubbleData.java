package com.yuo.kaguya.Client.Render.Mob.Bubble;

import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.chatbubble.IChatBubbleRenderer;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.chatbubble.implement.ProgressChatBubbleRenderer;
import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.IChatBubbleData;
import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.implement.ProgressChatBubbleData;
import com.yuo.kaguya.KaguyaUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class YsmProgressChatBubbleData  implements IYsmChatBubbleData {
    public static final ResourceLocation ID = KaguyaUtils.fa("touhou_little_maid", "progress");
    private final int existTick;
    private final ResourceLocation bg;
    private final int priority;
    private final Component text;
    private final int barBackgroundColor;
    private final int barForegroundColor;
    private final double progress;
    private final boolean alignCenter;
    @OnlyIn(Dist.CLIENT)
    private IYsmChatBubbleRenderer renderer;

    private YsmProgressChatBubbleData(int existTick, ResourceLocation bg, int priority, Component text, int barBackgroundColor, int barForegroundColor, double progress, boolean alignCenter) {
        this.existTick = existTick;
        this.bg = bg;
        this.priority = priority;
        this.text = text;
        this.barBackgroundColor = barBackgroundColor;
        this.barForegroundColor = barForegroundColor;
        this.progress = progress;
        this.alignCenter = alignCenter;
    }

    public static YsmProgressChatBubbleData create(int existTick, ResourceLocation bg, int priority, Component text, int barBackgroundColor, int barForegroundColor, double progress, boolean alignCenter) {
        return new YsmProgressChatBubbleData(existTick, bg, priority, text, barBackgroundColor, barForegroundColor, progress, alignCenter);
    }

    public static YsmProgressChatBubbleData create(Component text, int barBackgroundColor, int barForegroundColor, double progress, boolean alignCenter) {
        return new YsmProgressChatBubbleData(120, TYPE_2, 0, text, barBackgroundColor, barForegroundColor, progress, alignCenter);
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
            this.renderer = new YsmProgressChatBubbleRenderer(this.bg, this.text, this.barBackgroundColor, this.barForegroundColor, this.progress, this.alignCenter);
        }

        return this.renderer;
    }

    public static class ProgressChatSerializer implements IYsmChatBubbleData.ChatSerializer {
        public ProgressChatSerializer() {
        }

        public IYsmChatBubbleData readFromBuff(FriendlyByteBuf buf) {
            return new YsmProgressChatBubbleData(120, buf.readResourceLocation(), 0, buf.readComponent(), buf.readInt(), buf.readInt(), buf.readDouble(), buf.readBoolean());
        }

        public void writeToBuff(FriendlyByteBuf buf, IYsmChatBubbleData data) {
            YsmProgressChatBubbleData textChat = (YsmProgressChatBubbleData)data;
            buf.writeResourceLocation(textChat.bg);
            buf.writeComponent(textChat.text);
            buf.writeInt(textChat.barBackgroundColor);
            buf.writeInt(textChat.barForegroundColor);
            buf.writeDouble(textChat.progress);
            buf.writeBoolean(textChat.alignCenter);
        }
    }
}