package com.yuo.kaguya.Client.Render.Mob.Bubble;

import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.EntityMaidRenderer;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.chatbubble.EntityGraphics;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.chatbubble.IChatBubbleRenderer;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.chatbubble.IChatBubbleRenderer.Position;
import com.yuo.kaguya.Client.Render.Mob.YSMModelRender;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

import java.util.Iterator;
import java.util.List;
import java.util.Objects;

public class YsmTextChatBubbleRenderer  implements IYsmChatBubbleRenderer {
    private static final int MAX_WIDTH = 240;
    private static final int MAX_CENTER_WIDTH = 480;
    private final List<FormattedCharSequence> split;
    private final Font font;
    private final int width;
    private final int height;
    private final ResourceLocation bg;

    public YsmTextChatBubbleRenderer(Component text, ResourceLocation bg, IChatBubbleRenderer.Position position) {
        this.font = Minecraft.getInstance().font;
        if (position == Position.CENTER) {
            this.split = this.font.split(text, 480);
            this.width = this.getMaxWidth(this.split);
        } else {
            this.split = this.font.split(text, 240);
            this.width = this.getMaxWidth(this.split);
        }

        int var10001 = this.split.size();
        Objects.requireNonNull(this.font);
        this.height = var10001 * 9;
        this.bg = bg;
    }

    private int getMaxWidth(List<FormattedCharSequence> split) {
        int width = 0;
        Iterator var3 = split.iterator();

        while(var3.hasNext()) {
            FormattedCharSequence sequence = (FormattedCharSequence)var3.next();
            int lineWidth = this.font.width(sequence);
            if (lineWidth > width) {
                width = lineWidth;
            }
        }

        return width;
    }

    public int getHeight() {
        return this.height;
    }

    public int getWidth() {
        return this.width;
    }

    public void render(YSMModelRender renderer, YSMEntityGraphics graphics) {
        int y = 0;

        for(Iterator var4 = this.split.iterator(); var4.hasNext(); y += 9) {
            FormattedCharSequence sequence = (FormattedCharSequence)var4.next();
            graphics.drawString(this.font, sequence, 0.0F, (float)y, 0, false);
            Objects.requireNonNull(this.font);
        }

    }

    public ResourceLocation getBackgroundTexture() {
        return this.bg;
    }
}

