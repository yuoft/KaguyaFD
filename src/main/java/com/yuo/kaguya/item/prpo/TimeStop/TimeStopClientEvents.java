package com.yuo.kaguya.item.prpo.TimeStop;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.yuo.kaguya.Kaguya;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Kaguya.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class TimeStopClientEvents {

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        TimeStopClientState.tick();
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) return;
        if (!TimeStopClientState.isActive()) return;

        // 半透明灰色遮罩（简单方案）
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(0.2F, 0.2F, 0.2F, 0.5F);

        // 绘制全屏矩形
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        buffer.vertex(0, 0, 0).endVertex();
        buffer.vertex(0, 1, 0).endVertex();
        buffer.vertex(1, 1, 0).endVertex();
        buffer.vertex(1, 0, 0).endVertex();
        tesselator.end();

        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        RenderSystem.disableBlend();
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        if (!TimeStopClientState.isActive()) return;
        System.out.println("[TimeStop] GUI fill, w=" + event.getGuiGraphics().guiWidth()
                + ", h=" + event.getGuiGraphics().guiHeight());
        event.getGuiGraphics().fill(0, 0,
                event.getGuiGraphics().guiWidth(),
                event.getGuiGraphics().guiHeight(),
                0xAA000000); // ARGB 半透明黑
    }
}