package com.yuo.kaguya.config;

import com.yuo.kaguya.Kaguya;
import com.yuo.kaguya.item.prpo.NazrinPendulum;
import net.minecraftforge.common.ForgeConfigSpec;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class KFDConfig {
    public static ForgeConfigSpec SERVER_CONFIG;
    public static ServerConfig SERVER;
    private static final Logger LOGGER = LogManager.getLogger(Kaguya.MOD_ID);

    static {
        {
            final Pair<ServerConfig, ForgeConfigSpec> specPair = new ForgeConfigSpec.Builder().configure(ServerConfig::new);
            SERVER_CONFIG = specPair.getRight();
            SERVER = specPair.getLeft();
        }
    }

    public static Set<String> customOreColors = new HashSet<>();

    public static void loadConfig(){
        getCustomOreColors(SERVER.customOreColors.get(), customOreColors);
    }


    /**
     * 通过配置文件获取自定义矿石颜色映射
     * @param list 字符串列表
     * @param set 颜色集合
     */
    private static void getCustomOreColors(List<? extends String> list, Set<String> set){
        int size = list.size();
        if (size == 0) return;
        if (size % 2 != 0){
            LOGGER.error("Error OreColor definition for [String size]");
        }else {
            for (int i = 0; i < list.size(); i += 2){
                String s = list.get(i);
                if (!isTypeFlag(s)) {
                    LOGGER.error("Error ore name definition [a-z_0-9] for [{}]", list.get(i));
                    continue;
                }
                String s1 = list.get(i + 1);
                if (!s1.matches("^color:0x[a-z0-9]{6}$")) {
                    LOGGER.error("Error color code definition >>16 for [{}]", s1);
                    continue;
                }
                String[] split = s.split(":");
                String[] split1 = s1.split(":");
                NazrinPendulum.addOre(split[0], Integer.parseInt(split1[1]));
                set.add(split[1]);
            }
        }
    }

    /**
     * 判断字符串是否符合要求
     * @param s 字符串
     * @return 符合
     */
    private static boolean isTypeFlag(String s){
        //字符串结构是否正确
        if (s.matches("^name:[a-z_]+$") && !s.matches(":_")){
            String[] split = s.split(":");
            return !NazrinPendulum.ORE_COLORS.containsKey(split[1]); //名称是否冲突
        }
        return false;
    }
}
