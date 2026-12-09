package com.yuo.kaguya.compat;

import com.github.tartaricacid.touhoulittlemaid.api.ILittleMaid;
import com.github.tartaricacid.touhoulittlemaid.api.LittleMaidExtension;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.EntityMaidRenderer;

@LittleMaidExtension
public class KaguyaMaidCompat implements ILittleMaid {

    // 必须提供无参构造方法，否则 TLM 在初始化扩展时会报错[reference:3]
    public KaguyaMaidCompat() {}

    @Override
    public void addAdditionMaidLayer(EntityMaidRenderer renderer) {
        // 将冰雕渲染层添加到女仆渲染器上
        renderer.addLayer(new LayerIceStatueOverlay(renderer));
    }
}