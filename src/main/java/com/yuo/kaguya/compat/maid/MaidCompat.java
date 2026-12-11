package com.yuo.kaguya.compat.maid;

import com.github.tartaricacid.touhoulittlemaid.api.ILittleMaid;
import com.github.tartaricacid.touhoulittlemaid.api.LittleMaidExtension;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.EntityMaidRenderer;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.GeckoEntityMaidRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.world.entity.Mob;

@LittleMaidExtension
public class MaidCompat implements ILittleMaid {

    // 必须提供无参构造方法，否则 TLM 在初始化扩展时会报错[reference:3]
    public MaidCompat() {}

    @Override
    public void addAdditionMaidLayer(EntityMaidRenderer renderer, Context context) {
        ILittleMaid.super.addAdditionMaidLayer(renderer, context);
        // 将冰雕渲染层添加到女仆渲染器上
        renderer.addLayer(new IceMaidLayer(renderer));
    }

    @Override
    public void addAdditionGeckoMaidLayer(GeckoEntityMaidRenderer<? extends Mob> renderer, Context context) {
        ILittleMaid.super.addAdditionGeckoMaidLayer(renderer, context);
        renderer.addGeoLayerRenderer(new IceGeoMaidLayer<>(renderer));
    }

}