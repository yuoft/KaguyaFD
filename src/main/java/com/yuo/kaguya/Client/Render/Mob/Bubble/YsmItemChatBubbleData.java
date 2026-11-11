package com.yuo.kaguya.Client.Render.Mob.Bubble;

import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.chatbubble.IChatBubbleRenderer;
import com.yuo.kaguya.Client.Render.Mob.Bubble.IYsmChatBubbleData;
import com.yuo.kaguya.KaguyaUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class YsmItemChatBubbleData implements IYsmChatBubbleData {
    public static final ResourceLocation ID = KaguyaUtils.fa( "item");
    
    private final ItemStack stack;
    private final Component text;
    private final ResourceLocation bg;
    private final int existTick;
    private final int priority;
    
    @OnlyIn(Dist.CLIENT)
    private IYsmChatBubbleRenderer renderer;

    public YsmItemChatBubbleData(ItemStack stack, Component text, ResourceLocation bg) {
        this(60, stack, text, bg, 0);
    }

    public YsmItemChatBubbleData(int existTick, ItemStack stack, Component text, ResourceLocation bg, int priority) {
        this.existTick = existTick;
        this.stack = stack;
        this.text = text;
        this.bg = bg;
        this.priority = priority;
    }

    public static YsmItemChatBubbleData type2(ItemStack stack, Component text) {
        return new YsmItemChatBubbleData(stack, text, TYPE_2);
    }

    @Override
    public int existTick() {
        return this.existTick;
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    @Override
    public int priority() {
        return this.priority;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public IYsmChatBubbleRenderer getRenderer(IChatBubbleRenderer.Position position) {
        if (this.renderer == null) {
            this.renderer = new YsmItemChatBubbleRenderer(this.stack, this.text, this.bg);
        }
        return this.renderer;
    }

    public static class ItemChatSerializer implements IYsmChatBubbleData.ChatSerializer {
        @Override
        public IYsmChatBubbleData readFromBuff(FriendlyByteBuf buf) {
            int existTick = buf.readVarInt();
            ItemStack stack = buf.readItem();
            Component text = buf.readComponent();
            ResourceLocation bg = buf.readResourceLocation();
            int priority = buf.readVarInt();
            return new YsmItemChatBubbleData(existTick, stack, text, bg, priority);
        }

        @Override
        public void writeToBuff(FriendlyByteBuf buf, IYsmChatBubbleData data) {
            YsmItemChatBubbleData itemChat = (YsmItemChatBubbleData) data;
            buf.writeVarInt(itemChat.existTick);
            buf.writeItem(itemChat.stack);
            buf.writeComponent(itemChat.text);
            buf.writeResourceLocation(itemChat.bg);
            buf.writeVarInt(itemChat.priority);
        }
    }
}