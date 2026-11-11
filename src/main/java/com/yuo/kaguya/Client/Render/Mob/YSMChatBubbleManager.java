package com.yuo.kaguya.Client.Render.Mob;

import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.IChatBubbleData;
import com.yuo.kaguya.Client.Render.Mob.Bubble.IYsmChatBubbleData;
import com.yuo.kaguya.Client.Render.Mob.Bubble.YsmChatBubbleDataCollection;
import com.yuo.kaguya.Client.Render.Mob.Bubble.YsmTextChatBubbleData;
import com.yuo.kaguya.Client.Render.Mob.Bubble.YsmWaitingChatBubbleData;
import com.yuo.kaguya.Entity.Mob.KFDBaseMob;
import com.yuo.kaguya.KaguyaUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;

public class YSMChatBubbleManager {
    private final KFDBaseMob maid;

    public YSMChatBubbleManager(KFDBaseMob maid) {
        this.maid = maid;
    }

    public void tick() {
        YSMRandomEmoji.tick(this.maid);
        if (this.maid.tickCount % 5 == 0) {
            boolean update = this.getChatBubbleDataCollection().update();
            if (update) {
                this.forceUpdateChatBubble();
            }

        }
    }

    public YsmChatBubbleDataCollection getChatBubbleDataCollection() {
        return this.maid.getEntityData().get(KFDBaseMob.getChatBubbleKey());
    }

    @Nullable
    public IYsmChatBubbleData getChatBubble(long key) {
        return this.getChatBubbleDataCollection().get(key);
    }

    public void removeChatBubble(long key) {
        this.getChatBubbleDataCollection().remove(key);
        this.forceUpdateChatBubble();
    }

    public void forceUpdateChatBubble() {
        this.maid.getEntityData().set(KFDBaseMob.getChatBubbleKey(), this.getChatBubbleDataCollection(), true);
    }

    public long addChatBubble(IYsmChatBubbleData bubble) {
        long key = this.getChatBubbleDataCollection().add(bubble);
        this.forceUpdateChatBubble();
        return key;
    }

    public long addTextChatBubble(String langKey) {
        MutableComponent component = Component.translatable(langKey);
        return this.addChatBubble(YsmTextChatBubbleData.type2(component));
    }

    public long addTextChatBubbleIfTimeout(String langKey, long previousChatBubbleId) {
        YsmChatBubbleDataCollection collection = this.getChatBubbleDataCollection();
        return previousChatBubbleId >= 0L && collection.containsKey(previousChatBubbleId) ? previousChatBubbleId : this.addTextChatBubble(langKey);
    }

    public long addThinkingText(String langKey) {
        MutableComponent component = Component.translatable(langKey).withStyle(ChatFormatting.GRAY).withStyle(ChatFormatting.ITALIC);
        ResourceLocation icon = KaguyaUtils.fa("touhou_little_maid", "textures/entity/chat_bubble/yinyang_orb.png");
        return this.addChatBubble(YsmWaitingChatBubbleData.create(600, IChatBubbleData.TYPE_2, 0, component, icon));
    }

    public void addLLMChatText(String message, long waitingChatBubbleId) {
        Component component = Component.literal(message);
        YsmTextChatBubbleData textChatBubble = YsmTextChatBubbleData.type2(component);
        this.getChatBubbleDataCollection().remove(waitingChatBubbleId);
        this.getChatBubbleDataCollection().add(textChatBubble);
        this.forceUpdateChatBubble();
//        LivingEntity var7 = this.maid.getOwner(); //给女仆主人发射消息
//        if (var7 instanceof ServerPlayer player) {
//            Component name = this.maid.getName();
//            MutableComponent msg = Component.literal("<").append(name).append(">").append(CommonComponents.SPACE).append(message);
//            player.sendSystemMessage(msg.withStyle(ChatFormatting.GRAY));
//        }

    }
}
