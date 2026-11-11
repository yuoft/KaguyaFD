package com.yuo.kaguya.Client.Render.Mob.Bubble;

import com.mojang.blaze3d.systems.RenderSystem;
import com.yuo.kaguya.Client.Render.Mob.YSMModelRender;
import net.minecraft.resources.ResourceLocation;

public class YsmImageChatBubbleRenderer implements IYsmChatBubbleRenderer {
    private final int width;
    private final int height;
    private final int uOffset;
    private final int vOffset;
    private final int textureWidth;
    private final int textureHeight;
    private final ResourceLocation bg;
    private final ResourceLocation image;

    public YsmImageChatBubbleRenderer(int width, int height, int uOffset, int vOffset, int textureWidth, int textureHeight, ResourceLocation bg, ResourceLocation image) {
        this.width = width;
        this.height = height;
        this.uOffset = uOffset;
        this.vOffset = vOffset;
        this.textureWidth = textureWidth;
        this.textureHeight = textureHeight;
        this.bg = bg;
        this.image = image;
    }

    public int getHeight() {
        return this.height;
    }

    public int getWidth() {
        return this.width;
    }

    public void render(YSMModelRender renderer, YSMEntityGraphics graphics) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.blit(this.image, 0, 0, (float)this.uOffset, (float)this.vOffset, this.width, this.height, this.textureWidth, this.textureHeight);
    }

    public ResourceLocation getBackgroundTexture() {
        return this.bg;
    }
}
