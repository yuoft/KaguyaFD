package com.yuo.kaguya.client.render.mob.Bubble;

import com.yuo.kaguya.client.render.mob.YSMModelRender;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public interface IYsmChatBubbleRenderer {
    int getHeight();

    int getWidth();

    void render(YSMModelRender var1, YSMEntityGraphics var2);

    ResourceLocation getBackgroundTexture();
}
