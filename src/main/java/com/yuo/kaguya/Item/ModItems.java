package com.yuo.kaguya.Item;

import com.yuo.kaguya.Block.ModBlocks;
import com.yuo.kaguya.Entity.Danmaku.DanmakuType;
import com.yuo.kaguya.Entity.ModEntityTypes;
import com.yuo.kaguya.Item.Armor.FireRatRobe;
import com.yuo.kaguya.Item.Armor.KappaHelmet;
import com.yuo.kaguya.Item.Armor.MarisaHelmet;
import com.yuo.kaguya.Item.Armor.SuwakoHelmet;
import com.yuo.kaguya.Item.Food.KaguyaFood;
import com.yuo.kaguya.Item.Food.LbukiGourd;
import com.yuo.kaguya.Item.Food.SwallowCowrieShell;
import com.yuo.kaguya.Item.Prpo.*;
import com.yuo.kaguya.Item.Weapon.*;
import com.yuo.kaguya.Kaguya;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

//物品注册管理器
public class ModItems {
	public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Kaguya.MOD_ID);

	public static RegistryObject<Item> bigPotion = ITEMS.register("big_potion", KaguyaMaterialItem::new);
	public static RegistryObject<Item> bomb = ITEMS.register("bomb", KaguyaMaterialItem::new);
	public static RegistryObject<Item> danmakuMaterial = ITEMS.register("danmaku_material", KaguyaMaterialItem::new);
	/**
	 * 生命道具
	 */
	public static RegistryObject<Item> extend = ITEMS.register("extend", KaguyaMaterialItem::new);
	public static RegistryObject<Item> houraiPearlAqua = ITEMS.register("hourai_pearl_aqua", KaguyaMaterialItem::new);
	public static RegistryObject<Item> houraiPearlBlue = ITEMS.register("hourai_pearl_blue", KaguyaMaterialItem::new);
	public static RegistryObject<Item> houraiPearlGreen = ITEMS.register("hourai_pearl_green", KaguyaMaterialItem::new);
	public static RegistryObject<Item> houraiPearlOrange = ITEMS.register("hourai_pearl_orange", KaguyaMaterialItem::new);
	public static RegistryObject<Item> houraiPearlPurple = ITEMS.register("hourai_pearl_purple", KaguyaMaterialItem::new);
	public static RegistryObject<Item> houraiPearlRed = ITEMS.register("hourai_pearl_red", KaguyaMaterialItem::new);
	public static RegistryObject<Item> houraiPearlWhite = ITEMS.register("hourai_pearl_white", KaguyaMaterialItem::new);
	public static RegistryObject<Item> houraiPearlYellow = ITEMS.register("hourai_pearl_yellow", KaguyaMaterialItem::new);
	public static RegistryObject<Item> onmyoudama = ITEMS.register("onmyoudama", KaguyaMaterialItem::new);
	public static RegistryObject<Item> smallPotion = ITEMS.register("small_potion", KaguyaMaterialItem::new);
	public static RegistryObject<Item> thPotion = ITEMS.register("th_potion", KaguyaMaterialItem::new);
	public static RegistryObject<Item> frozenFrog = ITEMS.register("frozen_frog", KaguyaMaterialItem::new);
	public static RegistryObject<Item> brokenIce = ITEMS.register("broken_ice", KaguyaMaterialItem::new);
	public static RegistryObject<Item> iceStick = ITEMS.register("ice_stick",  () -> new KaguyaFood(KaguyaFood.iceStick));

	//道具
	public static RegistryObject<Item> aja_red_stone = ITEMS.register("aja_red_stone", AjaRedStone::new);
	public static RegistryObject<Item> byoukiheiyuMamori = ITEMS.register("byoukiheiyu_mamori", RecoveryCharm::new);
	public static RegistryObject<Item> diffusionAmulet = ITEMS.register("diffusion_amulet", DiffusionAmulet::new);
	public static RegistryObject<Item> homingAmulet = ITEMS.register("homing_amulet", HomingAmulet::new);
	public static RegistryObject<Item> houraiEda = ITEMS.register("hourai_eda", PenglaiBranch::new);
	public static RegistryObject<Item> kinkakuzi = ITEMS.register("kinkakuzi", KinkakujiCeiling::new);
	public static RegistryObject<Item> mazinKyoukan = ITEMS.register("mazin_kyoukan", DemonScripture::new);
	public static RegistryObject<Item> ryuuTama = ITEMS.register("ryuu_tama", DragonNeck::new);
	public static RegistryObject<Item> sakuyaStopWatch = ITEMS.register("sakuya_stop_watch", KaguyaPrpo::new);
	public static RegistryObject<Item> sakuyaWatch = ITEMS.register("sakuya_watch", KaguyaPrpo::new);
	public static RegistryObject<Item> soulTorch = ITEMS.register("soul_torch", KaguyaPrpo::new);
	public static RegistryObject<Item> spiritualStrikeTalisman = ITEMS.register("spiritual_strike_talisman", SpiritStrikeCard::new);
	public static RegistryObject<Item> closedThirdEye = ITEMS.register("closed_third_eye", CloseEye3rd::new);
	public static RegistryObject<Item> cursedDecoyDoll = ITEMS.register("cursed_decoy_doll", CursedDecoyDoll::new);
	public static RegistryObject<Item> hotokeHachi = ITEMS.register("hotoke_hachi", StoneBowl::new);
	public static RegistryObject<Item> sukimaGap = ITEMS.register("sukima_gap", SukimaGap::new);
	public static RegistryObject<Item> thirdEye = ITEMS.register("third_eye", Eye3rd::new);
	public static RegistryObject<Item> pendulum = ITEMS.register("pendulum", NazrinPendulum::new);
	public static RegistryObject<Item> miniHakkero = ITEMS.register("mini_hakkero", MiniHakkero::new);
	public static RegistryObject<Item> bloodOnmyoudama = ITEMS.register("blood_onmyoudama", YinYangOrb::new);
	public static RegistryObject<Item> magicBroom = ITEMS.register("magic_broom", MagicBroom::new);
	public static RegistryObject<Item> uchidenoKoduchi = ITEMS.register("uchideno_koduchi", WanbaoHammer::new);

	// 灵梦：红白巫女 —— 主体红、点缀白
	public static RegistryObject<Item> hakureiReimu = ITEMS.register("hakurei_reimu", () ->
			new ModSpawnEgg(ModEntityTypes.HAKUREI_REIMU, 0xE32F2F, 0xFFFFFF));
	// 魔理沙：黑白魔女 —— 主体黑、点缀金（金发）
	public static RegistryObject<Item> kirisameMarisa = ITEMS.register("kirisame_marisa", () ->
			new ModSpawnEgg(ModEntityTypes.KIRISAME_MARISA, 0x1C1C1C, 0xFFD700));
	// 露米娅：黑暗妖怪 —— 主体黑、点缀红（缎带）
	public static RegistryObject<Item> rumia = ITEMS.register("rumia", () ->
			new ModSpawnEgg(ModEntityTypes.RUMIA, 0x1C1C1C, 0xCC0000));
	// 琪露诺：冰之妖精 —— 主体冰蓝、点缀浅白蓝
	public static RegistryObject<Item> cirno = ITEMS.register("cirno", () ->
			new ModSpawnEgg(ModEntityTypes.CIRNO, 0x00BFFF, 0xE0F7FF));
	// 早苗：风祝巫女 —— 主体绿、点缀白
	public static RegistryObject<Item> kochiyaSanae = ITEMS.register("kochiya_sanae", () ->
			new ModSpawnEgg(ModEntityTypes.KOCHIYA_SANAE, 0x00CC44, 0xFFFFFF));
	// 森近霖之助：半妖商人 —— 主体棕、点缀米灰
	public static RegistryObject<Item> morichikaRinnosuke = ITEMS.register("morichika_rinnosuke", () ->
			new ModSpawnEgg(ModEntityTypes.MORICHIKA_RINNOSUKE, 0x8B4513, 0xD3D3D3));

	//盔甲
	public static RegistryObject<Item> fireRatBobe = ITEMS.register("fire_rat_bobe", FireRatRobe::new);
	public static RegistryObject<Item> kappaHead = ITEMS.register("kappa_head", KappaHelmet::new);
	public static RegistryObject<Item> suwakoHead = ITEMS.register("suwako_head", SuwakoHelmet::new);
	public static RegistryObject<Item> marisaHead = ITEMS.register("marisa_head", MarisaHelmet::new);

	//武器
	public static RegistryObject<Item> silverKnife = ITEMS.register("silver_knife", SilverKnife::new);
	public static RegistryObject<Item> deathScythe = ITEMS.register("death_scythe", DeathScythe::new);
	public static RegistryObject<Item> gungnir = ITEMS.register("gungnir", Gungnir::new);
	public static RegistryObject<Item> hakureiOharaibou = ITEMS.register("hakurei_oharaibou", HakureiReimuStick::new);
	public static RegistryObject<Item> hakurouken = ITEMS.register("hakurouken", HakuroukenSword::new);
	public static RegistryObject<Item> hisouSword = ITEMS.register("hisou_sword", HisouSword::new);
	public static RegistryObject<Item> icicleSword = ITEMS.register("icicle_sword", IceSword::new);
	public static RegistryObject<Item> remorseRod = ITEMS.register("remorse_rod", RemorseRod::new);
	public static RegistryObject<Item> laevateinn = ITEMS.register("laevateinn", LaevateinnSword::new);
	public static RegistryObject<Item> onbashira = ITEMS.register("onbashira", Onbashira::new);
	public static RegistryObject<Item> roukanSword = ITEMS.register("roukan_sword", RoukankenSword::new);
	public static RegistryObject<Item> toyosatomimiSword = ITEMS.register("toyosatomimi_sword", SacredSword::new);
	public static RegistryObject<Item> yuukaParasol = ITEMS.register("yuuka_parasol", YuukaParasol::new);
	public static RegistryObject<Item> yuyukoOugi = ITEMS.register("yuyuko_ougi", YuyukoFan::new);
	public static RegistryObject<Item> kabenuke = ITEMS.register("kabenuke", WallPassingChisel::new);
	public static RegistryObject<Item> gapFoldingUmbrella = ITEMS.register("gap_folding_umbrella", GapFoldingUmbrella::new);
	public static RegistryObject<Item> hisyaku = ITEMS.register("hisyaku", Hisyaku::new);
	public static RegistryObject<Item> kappaWaterPistol = ITEMS.register("kappa_water_pistol", KappaWaterPistol::new);
	public static RegistryObject<Item> nuclearControlRod = ITEMS.register("nuclear_control_rod", NuclearControlRod::new);
	public static RegistryObject<Item> tenguFan = ITEMS.register("tengu_fan", TenguFan::new);
	public static RegistryObject<Item> mikoStick = ITEMS.register("miko_stick", WindStick::new);

	//食物
	public static RegistryObject<Item> heavenlyPeach = ITEMS.register("heavenly_peach", () -> new KaguyaFood(KaguyaFood.heavenlyPeach));
	public static RegistryObject<Item> ibukihyou = ITEMS.register("ibukihyou", LbukiGourd::new);
	public static RegistryObject<Item> koyasugai = ITEMS.register("koyasugai", SwallowCowrieShell::new);

	//弹幕发射物品
	public static RegistryObject<Item> bigLightShot = ITEMS.register("big_light_shot", () -> new DanmakuShotItem(DanmakuType.LIGHT_BIG_BALL));
	public static RegistryObject<Item> bigShot = ITEMS.register("big_shot", () -> new DanmakuShotItem(DanmakuType.BIG_BALL));
	public static RegistryObject<Item> circleShot = ITEMS.register("circle_shot", () -> new DanmakuShotItem(DanmakuType.RING_BALL));
	public static RegistryObject<Item> crystalShot = ITEMS.register("crystal_shot",() -> new DanmakuShotItem(DanmakuType.CRYSTAL));
	public static RegistryObject<Item> heartShot = ITEMS.register("heart_shot",() -> new DanmakuShotItem(DanmakuType.HEART));
	public static RegistryObject<Item> kunaiShot = ITEMS.register("kunai_shot", () -> new DanmakuShotItem(DanmakuType.KUMAI));
	public static RegistryObject<Item> lightShot = ITEMS.register("light_shot", () -> new DanmakuShotItem(DanmakuType.LIGHT_MEDIUM_BALL));
	public static RegistryObject<Item> mediumShot = ITEMS.register("medium_shot", () -> new DanmakuShotItem(DanmakuType.MEDIUM_BALL));
	public static RegistryObject<Item> ovalShot = ITEMS.register("oval_shot", () -> new DanmakuShotItem(DanmakuType.OVAL));
	public static RegistryObject<Item> riceShot = ITEMS.register("rice_shot", () -> new DanmakuShotItem(DanmakuType.RICE));
	public static RegistryObject<Item> scaleShot = ITEMS.register("scale_shot", () -> new DanmakuShotItem(DanmakuType.SCALE));
	public static RegistryObject<Item> smallShot = ITEMS.register("small_shot", () -> new DanmakuShotItem(DanmakuType.SMALL_BALL));
	public static RegistryObject<Item> smallStarShot = ITEMS.register("small_star_shot", () -> new DanmakuShotItem(DanmakuType.SMALL_STAR));
	public static RegistryObject<Item> starShot = ITEMS.register("star_shot", () -> new DanmakuShotItem(DanmakuType.STAR));
	public static RegistryObject<Item> talismanShot = ITEMS.register("talisman_shot", () -> new DanmakuShotItem(DanmakuType.TALISMAN));
	public static RegistryObject<Item> tinyShot = ITEMS.register("tiny_shot",() -> new DanmakuShotItem(DanmakuType.TINY_BALL));

	public static RegistryObject<Item> arrowShot = ITEMS.register("arrow_shot", () -> new DanmakuShotItem(DanmakuType.ARROW_SHOT));
	public static RegistryObject<Item> butterflyShot = ITEMS.register("butterfly_shot", () -> new DanmakuShotItem(DanmakuType.BUTTER_FLY));
	public static RegistryObject<Item> longLaser = ITEMS.register("long_laser",() -> new DanmakuShotItem(DanmakuType.LONG_LASER));
	public static RegistryObject<Item> middleLaser = ITEMS.register("middle_laser",() -> new DanmakuShotItem(DanmakuType.MIDDLE_LASER));
	public static RegistryObject<Item> shortLaser = ITEMS.register("short_laser",() -> new DanmakuShotItem(DanmakuType.SHORT_LASER));

	public static RegistryObject<BlockItem> danmakuCraft = ITEMS.register("danmaku_craft",
			() -> new BlockItem(ModBlocks.danmakuCraft.get(), new Properties()));

}
