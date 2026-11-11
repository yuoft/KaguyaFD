package com.yuo.kaguya.Client.Render.Mob.Bubble;

import com.mojang.math.Axis;
import com.yuo.kaguya.Client.Render.Mob.YSMModelRender;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.Objects;

public class YsmWaitingChatBubbleRenderer  implements IYsmChatBubbleRenderer {
    private final Font font;
    private final int width;
    private final ResourceLocation bg;
    private final Component text;
    private final ResourceLocation icon;

    public YsmWaitingChatBubbleRenderer(ResourceLocation bg, Component text, ResourceLocation icon) {
        this.font = Minecraft.getInstance().font;
        this.width = this.font.width(text);
        this.bg = bg;
        this.text = text;
        this.icon = icon;
    }

    public int getHeight() {
        return 16;
    }

    public int getWidth() {
        return this.width + 18;
    }

    public void render(YSMModelRender renderer, YSMEntityGraphics graphics) {
        graphics.getPoseStack().pushPose();
        float time = (float)(Util.getMillis() % 3600L);
        graphics.getPoseStack().translate(8.0F, 8.0F, 0.0F);
        graphics.getPoseStack().mulPose(Axis.ZP.rotationDegrees(time));
        graphics.blit(this.icon, -8, -8, 0.0F, 0.0F, 16, 16, 16, 16);
        graphics.getPoseStack().popPose();
        Font var10001 = this.font;
        Component var10002 = this.text;
        Objects.requireNonNull(this.font);
        graphics.drawString(var10001, var10002, 18, (16 - 9) / 2 + 1, 0, false);
    }

    public ResourceLocation getBackgroundTexture() {
        return this.bg;
    }
}
