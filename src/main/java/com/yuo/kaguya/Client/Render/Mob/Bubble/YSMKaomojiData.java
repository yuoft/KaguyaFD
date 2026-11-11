package com.yuo.kaguya.Client.Render.Mob.Bubble;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.yuo.kaguya.Client.Render.Mob.YSMChatBubbleManager;
import com.yuo.kaguya.Entity.Mob.KFDBaseMob;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.List;
import java.util.Map;
import java.util.Random;

public class YSMKaomojiData {
    private static final Map<String, List<String>> KAOMOJI_MAP = Maps.newHashMap();
    private static final Random RANDOM = new Random();

    static {
        // 平时/空闲
        List<String> idle = Lists.newArrayList(
                "(๑>◡<๑)", "(｡•̀ᴗ-)✧", "(⁄ ⁄•⁄ω⁄•⁄ ⁄)⁄", "(๑˃̵ᴗ˂̵)ﻭ✧", "(≧∇≦)/",
                "(๑´0`๑)", "( • ω • )✧", "(ง •_•)ง", "(づ￣ ³￣)づ", "(｡･∀･)ﾉﾞ",
                "(⁎⁍̴̛ᴗ⁍̴̛⁎)", "(๑˘︶˘๑)", "(●ↀωↀ●)✧", "(￣▽￣)ノ", "(｡•ㅅ•｡)♡",
                "(≧ω≦)", "(๑•ㅂ•)و✧", "(ฅ´ω`ฅ)", "(°▽°)/", "(๑´ڡ`๑)☆",
                "(๑•̀ㅁ•́๑)✧", "(๑•́ ₃ •̀๑)", "(๑ơ ₃ ơ)♥", "(*/ω＼*)", "( •̀ ω •́ )✧",
                "^_^", "(╬ Ò ‸ Ó)", "(≧▽≦)", "(⁎˃ᆺ˂)"
        );

        // 发现目标时的表情
        List<String> alert = Lists.newArrayList(
                "( •̀ ω •́ )y", "(╬ Ò ‸ Ó)", "(☉_☉)", "(๑•̀ㅂ•́)و✧", "(ง •_•)ง", 
                "(°▽°)/", "(•̀ᴗ•́)و ̑̑", "(｡･Д･)ゞ"
        );

        // 受伤
        List<String> hurt = Lists.newArrayList(
                "˃ʍ˂", "✖‿✖", "(╥﹏╥)", "(>_<)", "(つ﹏<)･ﾟ｡",
                "(T_T)", "(ノдヽ)", "(｡>﹏<｡)"
        );

        // 睡觉/待机（备用）
        List<String> sleep = Lists.newArrayList(
                "(¦3[▓▓]", "(￣o￣) . z Z", "(-_-)zzz", "(＝＿＝)～Zzz", "(。-ω-)zzz"
        );

        KAOMOJI_MAP.put("idle", idle);
        KAOMOJI_MAP.put("alert", alert);
        KAOMOJI_MAP.put("hurt", hurt);
        KAOMOJI_MAP.put("sleep", sleep);
    }

    public static void clear() {
        KAOMOJI_MAP.clear();
    }

    public static void merge(Map<String, List<String>> data) {
        List<String> core = data.get("core");
        if (core != null) {
            data.computeIfAbsent("idle", k -> Lists.newArrayList()).addAll(core);
            data.remove("core");
        }
        data.forEach((key, value) -> KAOMOJI_MAP.computeIfAbsent(key, k -> Lists.newArrayList()).addAll(value));
    }

    /** 平时空闲触发 */
    public static void showRoutineKaomoji(KFDBaseMob maid, YSMChatBubbleManager bubbleManager) {
        addBubble(maid, bubbleManager, "idle");
    }

    /** 发现目标触发 */
    public static void showAlertKaomoji(KFDBaseMob maid, YSMChatBubbleManager bubbleManager) {
        addBubble(maid, bubbleManager, "alert");
    }

    /** 受伤触发 */
    public static void showHurtKaomoji(KFDBaseMob maid, YSMChatBubbleManager bubbleManager) {
        addBubble(maid, bubbleManager, "hurt");
    }

    /** 睡觉触发 */
    public static void showSleepKaomoji(KFDBaseMob maid, YSMChatBubbleManager bubbleManager) {
        addBubble(maid, bubbleManager, "sleep");
    }

    private static void addBubble(KFDBaseMob maid, YSMChatBubbleManager bubbleManager, String type) {
        // 如果当前已经有气泡，就不再叠加了
        if (!bubbleManager.getChatBubbleDataCollection().isEmpty()) return;

        String randomEmoji = getRandomEmoji(KAOMOJI_MAP.get(type));
        if (!randomEmoji.isEmpty()) {
            MutableComponent literal = Component.literal(randomEmoji);
            bubbleManager.addChatBubble(YsmTextChatBubbleData.type2(literal));
        }
    }

    private static String getRandomEmoji(List<String> emojis) {
        if (emojis != null && !emojis.isEmpty()) {
            return emojis.get(RANDOM.nextInt(emojis.size()));
        }
        return "";
    }
}