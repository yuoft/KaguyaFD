package com.yuo.kaguya.config;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import me.shedaniel.clothconfig2.impl.builders.*;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.ModLoadingContext;

public class MenuCompat {

    public MenuCompat() {
    }

    public static ConfigBuilder getConfigBuilder() {
        ConfigBuilder root = ConfigBuilder.create().setTitle(Component.literal("Kaguya"));
        root.setGlobalized(true);
        root.setGlobalizedExpanded(false);
        ConfigEntryBuilder entryBuilder = root.entryBuilder();

        allConfig(root, entryBuilder);

        return root;
    }

    /** 所有配置项放在同一个分类下 */
    private static void allConfig(ConfigBuilder root, ConfigEntryBuilder entryBuilder) {
        ConfigCategory general = root.getOrCreateCategory(Component.translatable("config.kaguya.comment.general"));
        ConfigCategory oreColors = root.getOrCreateCategory(Component.translatable("config.kaguya.comment.ore_colors"));

        // ===== 冰剑 =====
        BooleanToggleBuilder isIce = entryBuilder
                .startBooleanToggle(Component.translatable("config.kaguya.isIce"), KFDConfig.SERVER.isIce.get())
                .setDefaultValue(false)
                .setTooltip(Component.translatable("config.kaguya.isIce.desc"));
        general.addEntry(isIce.setSaveConsumer(KFDConfig.SERVER.isIce::set).build());

        IntFieldBuilder frozenTime = entryBuilder
                .startIntField(Component.translatable("config.kaguya.frozenTime"), KFDConfig.SERVER.frozenTime.get())
                .setMin(1).setMax(2000).setDefaultValue(10)
                .setTooltip(Component.translatable("config.kaguya.frozenTime.desc"));
        general.addEntry(frozenTime.setSaveConsumer(KFDConfig.SERVER.frozenTime::set).build());

        // ===== 道具范围 / 时间 =====
        IntFieldBuilder livingMarkDistance = entryBuilder
                .startIntField(Component.translatable("config.kaguya.livingMarkDistance"), KFDConfig.SERVER.livingMarkDistance.get())
                .setMin(5).setMax(32).setDefaultValue(10)
                .setTooltip(Component.translatable("config.kaguya.livingMarkDistance.desc"));
        general.addEntry(livingMarkDistance.setSaveConsumer(KFDConfig.SERVER.livingMarkDistance::set).build());

        IntFieldBuilder oreLightDistance = entryBuilder
                .startIntField(Component.translatable("config.kaguya.oreLightDistance"), KFDConfig.SERVER.oreLightDistance.get())
                .setMin(8).setMax(64).setDefaultValue(16)
                .setTooltip(Component.translatable("config.kaguya.oreLightDistance.desc"));
        general.addEntry(oreLightDistance.setSaveConsumer(KFDConfig.SERVER.oreLightDistance::set).build());

        IntFieldBuilder oreLightTime = entryBuilder
                .startIntField(Component.translatable("config.kaguya.oreLightTime"), KFDConfig.SERVER.oreLightTime.get())
                .setMin(5).setMax(300).setDefaultValue(20)
                .setTooltip(Component.translatable("config.kaguya.oreLightTime.desc"));
        general.addEntry(oreLightTime.setSaveConsumer(KFDConfig.SERVER.oreLightTime::set).build());

        IntFieldBuilder pierceWallDistance = entryBuilder
                .startIntField(Component.translatable("config.kaguya.pierceWallDistance"), KFDConfig.SERVER.pierceWallDistance.get())
                .setMin(1).setMax(32).setDefaultValue(15)
                .setTooltip(Component.translatable("config.kaguya.pierceWallDistance.desc"));
        general.addEntry(pierceWallDistance.setSaveConsumer(KFDConfig.SERVER.pierceWallDistance::set).build());

        IntFieldBuilder touchDistance = entryBuilder
                .startIntField(Component.translatable("config.kaguya.touchDistance"), KFDConfig.SERVER.touchDistance.get())
                .setMin(2).setMax(16).setDefaultValue(5)
                .setTooltip(Component.translatable("config.kaguya.touchDistance.desc"));
        general.addEntry(touchDistance.setSaveConsumer(KFDConfig.SERVER.touchDistance::set).build());

        // ===== 新增：火鼠的皮衣 =====
        IntFieldBuilder fireLivingTime = entryBuilder
                .startIntField(Component.translatable("config.kaguya.fireLivingTime"), KFDConfig.SERVER.fireLivingTime.get())
                .setMin(2).setMax(60).setDefaultValue(10)
                .setTooltip(Component.translatable("config.kaguya.fireLivingTime.desc"));
        general.addEntry(fireLivingTime.setSaveConsumer(KFDConfig.SERVER.fireLivingTime::set).build());

        // ===== 新增：魔法扫帚 =====
        IntFieldBuilder breakBlockDistance = entryBuilder
                .startIntField(Component.translatable("config.kaguya.breakBlockDistance"), KFDConfig.SERVER.breakBlockDistance.get())
                .setMin(1).setMax(7).setDefaultValue(2)
                .setTooltip(Component.translatable("config.kaguya.breakBlockDistance.desc"));
        general.addEntry(breakBlockDistance.setSaveConsumer(KFDConfig.SERVER.breakBlockDistance::set).build());

        // ===== 新增：第三只眼 =====
        IntFieldBuilder eye3ApplyTime = entryBuilder
                .startIntField(Component.translatable("config.kaguya.eye3ApplyTime"), KFDConfig.SERVER.eye3ApplyTime.get())
                .setMin(1).setMax(60).setDefaultValue(10)
                .setTooltip(Component.translatable("config.kaguya.eye3ApplyTime.desc"));
        general.addEntry(eye3ApplyTime.setSaveConsumer(KFDConfig.SERVER.eye3ApplyTime::set).build());

        // ===== 新增：人偶召唤物 =====
        IntFieldBuilder dollWolfRate = entryBuilder
                .startIntField(Component.translatable("config.kaguya.dollWolfRate"), KFDConfig.SERVER.dollWolfRate.get())
                .setMin(1).setMax(50).setDefaultValue(5)
                .setTooltip(Component.translatable("config.kaguya.dollWolfRate.desc"));
        general.addEntry(dollWolfRate.setSaveConsumer(KFDConfig.SERVER.dollWolfRate::set).build());

        // ===== 新增：灵符 =====
        IntFieldBuilder aumletBuffTime = entryBuilder
                .startIntField(Component.translatable("config.kaguya.aumletBuffTime"), KFDConfig.SERVER.aumletBuffTime.get())
                .setMin(10).setMax(300).setDefaultValue(60)
                .setTooltip(Component.translatable("config.kaguya.aumletBuffTime.desc"));
        general.addEntry(aumletBuffTime.setSaveConsumer(KFDConfig.SERVER.aumletBuffTime::set).build());

        DoubleFieldBuilder danmakuBaseDamageRate = entryBuilder
                .startDoubleField(Component.translatable("config.kaguya.danmakuBaseDamageRate"), KFDConfig.SERVER.danmakuBaseDamageRate.get())
                .setMin(1).setMax(100).setDefaultValue(0.1d)
                .setTooltip(Component.translatable("config.kaguya.danmakuBaseDamageRate.desc"));
        general.addEntry(danmakuBaseDamageRate.setSaveConsumer(KFDConfig.SERVER.danmakuBaseDamageRate::set).build());

        // ===== 矿石颜色 =====
        StringListBuilder customOreColors = entryBuilder
                .startStrList(Component.translatable("config.kaguya.customOreColors"), KFDConfig.SERVER.customOreColors.get())
                .setDefaultValue(KFDConfig.SERVER.customOreColors.getDefault())
                .setTooltip(Component.translatable("config.kaguya.customOreColors.desc"));
        oreColors.addEntry(customOreColors.setSaveConsumer((s) -> {
            KFDConfig.SERVER.customOreColors.set(s);
            KFDConfig.loadConfig();
        }).build());
    }

    @SuppressWarnings("removal")
    public static void registerModsPage() {
        ModLoadingContext.get().registerExtensionPoint(
                ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory(
                        (client, parent) -> getConfigBuilder().setParentScreen(parent).build()));
    }
}