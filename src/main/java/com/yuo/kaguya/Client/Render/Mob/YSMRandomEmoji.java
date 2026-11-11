package com.yuo.kaguya.Client.Render.Mob;

import com.github.tartaricacid.touhoulittlemaid.config.subconfig.MaidConfig;
import com.yuo.kaguya.Client.Render.Mob.Bubble.YSMKaomojiData;
import com.yuo.kaguya.Client.Render.Mob.Bubble.YsmEmojiChatBubbleData;
import com.yuo.kaguya.Entity.Mob.KFDBaseMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber
public final class YSMRandomEmoji {
    // 记录实体当前锁定的目标 ID，无目标时删除记录
    private static final Map<UUID, Integer> LAST_TARGET_ID = new HashMap<>();

    /**
     *  随机内容气泡
     * @param maid 实体
     */
    public static void tick(KFDBaseMob maid) {
        if (!(Boolean)MaidConfig.ENABLE_EMOJI.get()) return;

        LivingEntity target = maid.getTarget();
        UUID maidUUID = maid.getUUID();

        if (target != null && target.isAlive()) {
            // ================= 1. 处理“刚发现目标”逻辑 =================
            int lastTargetId = LAST_TARGET_ID.getOrDefault(maidUUID, -1);
            
            // 如果当前目标 ID 与记录的不同，说明是新锁定的目标
            if (target.getId() != lastTargetId) {
                // 30% 概率弹警戒
                if (maid.getRandom().nextFloat() < 0.3f) {
                    YSMKaomojiData.showAlertKaomoji(maid, maid.getChatBubbleManager());
                }
                // 记录当前目标 ID
                LAST_TARGET_ID.put(maidUUID, target.getId());
            }
        } else {
            // ================= 2. 无目标逻辑 =================
            // 没目标了，直接把记录删掉，下次发现目标就是全新的判断
            if (LAST_TARGET_ID.containsKey(maidUUID)) {
                LAST_TARGET_ID.remove(maidUUID);
            }

            // 日常空闲随机逻辑
            int checkRate = (Integer)MaidConfig.EMOJI_CHECK_RATE.get();
            long offset = maidUUID.getLeastSignificantBits() % (long)checkRate;
            if (((long)maid.tickCount + offset) % (long)checkRate == 0L) {
                YSMChatBubbleManager bubbleManager = maid.getChatBubbleManager();
                if (bubbleManager.getChatBubbleDataCollection().isEmpty()) {
                    int imageWeight = MaidConfig.IMAGE_EMOJI_WEIGHT.get();
                    int kaomojiWeight = MaidConfig.KAOMOJI_EMOJI_WEIGHT.get();
                    int totalWeight = imageWeight + kaomojiWeight;
                    int randomWeight = maid.getRandom().nextInt(totalWeight);
                    if (randomWeight < imageWeight) {
                        bubbleManager.addChatBubble(YsmEmojiChatBubbleData.create());
                    } else {
                        YSMKaomojiData.showRoutineKaomoji(maid, bubbleManager);
                    }
                }
            }
        }
    }

    /**
     * 清理记录（在实体被移除时调用，防止内存泄漏）
     */
    public static void removeState(UUID uuid) {
        LAST_TARGET_ID.remove(uuid);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void addHurtChatText(LivingDamageEvent event) {
        if (MaidConfig.ENABLE_EMOJI.get()) {
            LivingEntity maid = event.getEntity();
            if (maid instanceof KFDBaseMob mob) {
                YSMChatBubbleManager bubbleManager = mob.getChatBubbleManager();
                boolean empty = bubbleManager.getChatBubbleDataCollection().isEmpty();
                if (empty) {
                    YSMKaomojiData.showHurtKaomoji(mob, bubbleManager);
                }
            }
        }
    }
}