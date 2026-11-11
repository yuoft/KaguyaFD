package com.yuo.kaguya.Client.Render.Mob.Bubble;

import com.yuo.kaguya.Client.Render.Mob.YSMModelRender;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.resources.model.BakedModel;

public class YsmItemChatBubbleRenderer implements IYsmChatBubbleRenderer {
    private final ItemStack stack;
    private final Component text;
    private final ResourceLocation bg;
    private final Font font;
    private final int width;
    private final int height;

    public YsmItemChatBubbleRenderer(ItemStack stack, Component text, ResourceLocation bg) {
        this.stack = stack;
        this.text = text;
        this.bg = bg;
        this.font = Minecraft.getInstance().font;
        
        // 宽度 = 图标(16) + 间距(4) + 文字宽度
        this.width = 16 + 4 + this.font.width(text);
        // 高度取图标高度和文字高度的最大值
        this.height = Math.max(16, 9); 
    }

    @Override
    public int getHeight() {
        return this.height;
    }

    @Override
    public int getWidth() {
        return this.width;
    }

    @Override
    public ResourceLocation getBackgroundTexture() {
        return this.bg;
    }

    @Override
    public void render(YSMModelRender renderer, YSMEntityGraphics graphics) {
        // 1. 渲染物品 2D 图标
        BakedModel model = Minecraft.getInstance().getItemRenderer().getModel(this.stack, null, null, 0);
        TextureAtlasSprite sprite = model.getParticleIcon();
        
        int iconY = (this.height - 16) / 2; // 垂直居中
        
        // 使用 innerBlit 直接绘制贴图 UV 坐标（实现 2D 图标）
        graphics.innerBlit(
                InventoryMenu.BLOCK_ATLAS, 
                0, 16,                   // x1, x2 (宽度 16)
                iconY, iconY + 16,       // y1, y2
                0,                       // z轴偏移
                sprite.getU0(), sprite.getU1(), // minU, maxU
                sprite.getV0(), sprite.getV1()  // minV, maxV
        );

        // 2. 渲染文字
        int textY = (this.height - 8) / 2; // 垂直居中
        graphics.drawString(this.font, this.text, 16 + 4, textY, 0xFFFFFF, false);
    }
}