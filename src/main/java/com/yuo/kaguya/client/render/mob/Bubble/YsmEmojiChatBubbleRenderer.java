package com.yuo.kaguya.client.render.mob.Bubble;

import com.github.tartaricacid.touhoulittlemaid.client.renderer.texture.GifTexture;
import com.github.tartaricacid.touhoulittlemaid.client.resource.listener.EmojiReloadListener;
import com.github.tartaricacid.touhoulittlemaid.client.resource.listener.EmojiReloadListener.EmojiResource;
import com.mojang.blaze3d.systems.RenderSystem;
import com.yuo.kaguya.client.render.mob.YSMModelRender;
import com.yuo.kaguya.KaguyaUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;

import java.util.Optional;

public class YsmEmojiChatBubbleRenderer  implements IYsmChatBubbleRenderer {
    private final int width;
    private final int height;
    private final ResourceLocation bg;
    private final ResourceLocation emoji;

    public YsmEmojiChatBubbleRenderer(ResourceLocation bg) {
        this.bg = bg;
        Optional<EmojiResource> randomEmojis = EmojiReloadListener.getRandomEmojis();
        if (randomEmojis.isPresent()) {
            EmojiReloadListener.EmojiResource emojiRes = (EmojiReloadListener.EmojiResource)randomEmojis.get();
            this.emoji = emojiRes.location();
            this.width = emojiRes.width();
            this.height = emojiRes.height();
            if (emojiRes.isGif()) {
                this.registerGifImage();
            }
        } else {
            this.emoji = KaguyaUtils.fa( "touhou_little_maid", "textures/chat_bubble/maid_emoji/emoji_0.png");
            this.width = 24;
            this.height = 24;
        }

    }

    private void registerGifImage() {
        TextureManager manager = Minecraft.getInstance().getTextureManager();
        if (!manager.byPath.containsKey(this.emoji)) {
            if (!RenderSystem.isOnRenderThread()) {
                RenderSystem.recordRenderCall(() -> {
                    manager.register(this.emoji, new GifTexture(this.emoji));
                });
            } else {
                manager.register(this.emoji, new GifTexture(this.emoji));
            }

        }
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
        graphics.blit(this.emoji, 0, 0, 0.0F, 0.0F, this.width, this.height, this.width, this.height);
    }

    public ResourceLocation getBackgroundTexture() {
        return this.bg;
    }
}
