package com.yuo.kaguya.client.render.mob.Bubble;

import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.chatbubble.IChatBubbleRenderer;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.chatbubble.IChatBubbleRenderer.Position;
import com.mojang.blaze3d.systems.RenderSystem;
import com.yuo.kaguya.client.render.mob.YSMModelRender;
import com.yuo.kaguya.entity.mob.KFDBaseMob;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.ForgeHooksClient;

public class YSMChatBubbleRenderer {
    private final YSMModelRender renderer;

    public YSMChatBubbleRenderer(YSMModelRender renderer) {
        this.renderer = renderer;
    }

    public void render(YSMEntityGraphics graphics) {
        KFDBaseMob maid = graphics.getMaid();
        double distance = this.renderer.getDispatcher().distanceToSqr(maid);
        if (ForgeHooksClient.isNameplateInRenderDistance(maid, distance)) {
            YsmChatBubbleDataCollection chatBubble = maid.getChatBubbleManager().getChatBubbleDataCollection();
            if (chatBubble != null && !chatBubble.isEmpty()) {
                int size = chatBubble.size();
                boolean isOdd = this.isOdd(size);
                int sideNum = isOdd ? size - 1 : size;
                int marginY = 16;
                int leftY = 0;
                int rightY = 0;
                ObjectIterator<IYsmChatBubbleData> iterator = chatBubble.iterator();

                int middleY;
                for(middleY = 0; middleY < sideNum && iterator.hasNext(); ++middleY) {
                    IYsmChatBubbleRenderer bubble;
                    if (this.isOdd(middleY)) {
                        bubble = ((IYsmChatBubbleData)iterator.next()).getRenderer(Position.LEFT);
                        this.renderChatBubble(graphics, bubble, Position.LEFT, leftY);
                        leftY += bubble.getHeight() + marginY;
                    } else {
                        bubble = ((IYsmChatBubbleData)iterator.next()).getRenderer(Position.RIGHT);
                        this.renderChatBubble(graphics, bubble, Position.RIGHT, rightY);
                        rightY += bubble.getHeight() + marginY;
                    }
                }

                if (isOdd) {
                    middleY = Math.max(leftY, rightY);
                    IYsmChatBubbleData last = chatBubble.getLast();
                    IYsmChatBubbleRenderer bubble = last.getRenderer(Position.CENTER);
                    this.renderChatBubble(graphics, bubble, Position.CENTER, middleY);
                }

            }
        }
    }

    private void renderChatBubble(YSMEntityGraphics graphics, IYsmChatBubbleRenderer chatBubble, IChatBubbleRenderer.Position position, int y) {
        int offset = 5;
        int marginX = 1;
        int width = chatBubble.getWidth();
        int height = chatBubble.getHeight();
        ResourceLocation texture = chatBubble.getBackgroundTexture();
        int bgWidth = width + 2 * offset;
        int bgHeight = height + 2 * offset;
        graphics.getPoseStack().pushPose();
        graphics.getPoseStack().translate(0.0F, (float)(-y), 0.0F);
        RenderSystem.enableDepthTest();
        if (position == Position.LEFT) {
            graphics.blitNineSliced(texture, -marginX - bgWidth, -bgHeight, bgWidth, bgHeight, 8, 8, 48, 24, 0, 0);
            graphics.getPoseStack().translate(0.0, 0.0, -0.01);
            graphics.blit(texture, -marginX - 8, -8, 32, 24, 16, 16);
            graphics.getPoseStack().translate((double)(-marginX - bgWidth + offset), (double)(-bgHeight + offset), -0.01);
            chatBubble.render(this.renderer, graphics);
        } else if (position == Position.RIGHT) {
            graphics.blitNineSliced(texture, marginX, -bgHeight, bgWidth, bgHeight, 8, 8, 48, 24, 0, 0);
            graphics.getPoseStack().translate(0.0, 0.0, -0.01);
            graphics.blit(texture, marginX - 8, -8, 0, 24, 16, 16);
            graphics.getPoseStack().translate((double)(offset + marginX), (double)(-bgHeight + offset), -0.01);
            chatBubble.render(this.renderer, graphics);
        } else if (position == Position.CENTER) {
            graphics.blitNineSliced(texture, -bgWidth / 2, -bgHeight, bgWidth, bgHeight, 8, 8, 48, 24, 0, 0);
            graphics.getPoseStack().translate(0.0, 0.0, -0.01);
            graphics.blit(texture, -8, -8, 16, 24, 16, 16);
            graphics.getPoseStack().translate((double)(-bgWidth) / 2.0 + (double)offset, (double)(-bgHeight + offset), -0.01);
            chatBubble.render(this.renderer, graphics);
        }

        graphics.getPoseStack().popPose();
    }

    private boolean isOdd(int number) {
        return number % 2 != 0;
    }
}
