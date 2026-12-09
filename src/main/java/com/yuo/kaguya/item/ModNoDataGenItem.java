package com.yuo.kaguya.item;

import com.yuo.kaguya.Kaguya;

/**
 * 不会进行数据生成模型的物品
 */
public interface ModNoDataGenItem {
    default String getModDataName() {
        return Kaguya.MOD_ID;
    }
}
