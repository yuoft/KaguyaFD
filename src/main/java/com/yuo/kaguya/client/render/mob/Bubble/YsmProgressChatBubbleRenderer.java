package com.yuo.kaguya.client.render.mob.Bubble;

import com.yuo.kaguya.client.render.mob.YSMModelRender;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

import java.util.Iterator;
import java.util.List;
import java.util.Objects;

public class YsmProgressChatBubbleRenderer  implements IYsmChatBubbleRenderer {
    private static final int MAX_WIDTH = 240;
    private final Font font;
    private final ResourceLocation bg;
    private final List<FormattedCharSequence> split;
    private final int barBackgroundColor;
    private final int barForegroundColor;
    private final double progress;
    private final boolean alignCenter;
    private final int width;
    private final int height;

    public YsmProgressChatBubbleRenderer(ResourceLocation bg, Component text, int barBackgroundColor, int barForegroundColor, double progress, boolean alignCenter) {
        this.font = Minecraft.getInstance().font;
        this.bg = bg;
        this.split = this.font.split(text, 240);
        this.barBackgroundColor = barBackgroundColor;
        this.barForegroundColor = barForegroundColor;
        this.progress = Mth.clamp(progress, 0.0, 1.0);
        this.alignCenter = alignCenter;
        this.width = Mth.clamp(this.font.width(text), 100, 240);
        int var10001 = this.split.size();
        Objects.requireNonNull(this.font);
        this.height = var10001 * 9 + 12;
    }

    public int getHeight() {
        return this.height;
    }

    public int getWidth() {
        return this.width;
    }

    public void render(YSMModelRender renderer, YSMEntityGraphics graphics) {
        int y = 0;

        int barWidth;
        for(Iterator var4 = this.split.iterator(); var4.hasNext(); y += 9) {
            FormattedCharSequence sequence = (FormattedCharSequence)var4.next();
            if (this.alignCenter) {
                barWidth = this.width - this.font.width(sequence);
                graphics.drawString(this.font, sequence, (float)(barWidth / 2), (float)y, 0, false);
            } else {
                graphics.drawString(this.font, sequence, 0.0F, (float)y, 0, false);
            }

            Objects.requireNonNull(this.font);
        }

        y += 2;
        int margin = 1;
        int barHeight = 10;
        graphics.fill(0, y, this.width, y + barHeight, this.barBackgroundColor);
        if (this.progress > 0.0) {
            barWidth = (int)((double)(this.width - 2 * margin) * this.progress);
            graphics.getPoseStack().translate(0.0, 0.0, -0.01);
            graphics.fill(margin, y + margin, barWidth, y + barHeight - margin, this.barForegroundColor);
        }

    }

    public ResourceLocation getBackgroundTexture() {
        return this.bg;
    }
}

