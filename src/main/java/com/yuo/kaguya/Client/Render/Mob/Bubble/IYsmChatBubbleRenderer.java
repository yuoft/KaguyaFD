package com.yuo.kaguya.Client.Render.Mob.Bubble;

import com.yuo.kaguya.Client.Render.Mob.YSMModelRender;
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
