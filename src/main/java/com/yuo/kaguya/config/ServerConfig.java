package com.yuo.kaguya.config;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.Collections;
import java.util.List;

public class ServerConfig {
    public final ForgeConfigSpec.BooleanValue isIce;
    public final ForgeConfigSpec.IntValue frozenTime; //冰剑冻结时间
    public final ForgeConfigSpec.IntValue livingMarkDistance; //丰聪耳的宝剑生物标记范围
    public final ForgeConfigSpec.IntValue oreLightDistance; //娜兹玲灵摆矿物标记范围
    public final ForgeConfigSpec.IntValue oreLightTime; //娜兹玲灵摆矿物标记时间
    public final ForgeConfigSpec.IntValue pierceWallDistance; //穿墙之凿的最大穿墙距离
    public final ForgeConfigSpec.IntValue touchDistance; //魔理沙的帽子额外拾取距离
    public final ForgeConfigSpec.IntValue fireLivingTime; //火鼠的皮衣点燃生物时间
    public final ForgeConfigSpec.IntValue breakBlockDistance; //魔法扫帚右击破坏范围(2x+1)
    public final ForgeConfigSpec.IntValue eye3ApplyTime; //第三只眼模式切换生效时间
    public final ForgeConfigSpec.IntValue dollWolfRate; //人偶召唤物属性倍率
    public final ForgeConfigSpec.IntValue aumletBuffTime; //灵符BUFF持续时间
    public final ForgeConfigSpec.DoubleValue danmakuBaseDamageRate; //弹幕基础伤害倍率
    public final ForgeConfigSpec.ConfigValue<List<? extends String>> customOreColors; //自定义矿石颜色

    public ServerConfig(ForgeConfigSpec.Builder builder){

        builder.comment("Kaguya Base Config").push("general");
        this.isIce = buildBoolean(builder, "test", false, "test boolean");
        this.frozenTime = buildInt(builder, "Frozen Time", 10, 1, 300, "Ice sword freeze time");
        this.livingMarkDistance = buildInt(builder, "Living Mark Distance", 10, 5, 32, "The range of the biological marker for Feng Cong'er's sword");
        this.oreLightDistance = buildInt(builder, "Ore Light Distance", 16, 8, 64, "Nazling Ling's pendulum mineral marking range");
        this.oreLightTime = buildInt(builder, "Ore Light Time", 20, 5, 300, "Nazling Ling's pendulum mineral marking time");
        this.pierceWallDistance = buildInt(builder, "Pierce Wall Distance", 15, 1, 32, "The maximum distance that a chisel can penetrate through a wall");
        this.touchDistance = buildInt(builder, "Touch Distance", 5, 2, 16, "Extra pickup distance of Marisa's hat");
        this.fireLivingTime = buildInt(builder, "Fire Living Time", 10, 2, 60, "The fur coat of the Fire Mouse ignites the biological clock");
        this.breakBlockDistance = buildInt(builder, "Break Block Distance", 2, 1, 7, "The damage range of a right-click with a magic broom is (2x+1)");
        this.eye3ApplyTime = buildInt(builder, "Eye3 Apply Time", 20, 3, 180, "Effective time of switching to the third eye mode");
        this.dollWolfRate = buildInt(builder, "Doll Wolf Rate", 5, 1, 50, "Attribute multiplier for puppet summoned creature");
        this.aumletBuffTime = buildInt(builder, "Aumlet Buff Time", 60, 10, 300, "Spirit talisman BUFF duration");
        this.danmakuBaseDamageRate = buildDouble(builder, "Danmaku Base Damage Rate", 1, 0.1d, 100, "Bullet basic damage multiplier");
        builder.pop();


        builder.comment("Custom ore color mapping.For matching with ore perspective" +
                " eg:[{\"name:modid:silver_ore\",\"color:0x112233\"},{...}]").push("oreColors");
        this.customOreColors = buildConfig(builder, "Custom Ore Color List", "Custom ore outline color list");
        builder.pop();
    }

    private static ForgeConfigSpec.BooleanValue buildBoolean(ForgeConfigSpec.Builder builder, String name, boolean defaultValue, String comment){
        return builder.comment(comment).translation(name).define(name, defaultValue);
    }

    private static ForgeConfigSpec.IntValue buildInt(ForgeConfigSpec.Builder builder, String name, int defaultValue, int min, int max, String comment){
        return builder.comment(comment).translation(name).defineInRange(name, defaultValue, min, max);
    }

    private static ForgeConfigSpec.DoubleValue buildDouble(ForgeConfigSpec.Builder builder, String name, double defaultValue, double min, double max, String comment){
        return builder.comment(comment).translation(name).defineInRange(name, defaultValue, min, max);
    }

    private static ForgeConfigSpec.ConfigValue<List<? extends String>> buildConfig(ForgeConfigSpec.Builder builder, String name, String comment) {
        return builder.comment(comment).translation(name).defineList(name, Collections.emptyList(), o -> o instanceof String);
    }
}
