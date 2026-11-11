package com.yuo.kaguya.Client.Render.Mob.Bubble;

import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraft.network.syncher.EntityDataSerializer;

public class ModEntityDataSerializers {
    // 创建 DeferredRegister
    public static final DeferredRegister<EntityDataSerializer<?>> SERIALIZERS = DeferredRegister.create(ForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS, "kaguya");

    // 注册你的聊天气泡序列化器
    public static final RegistryObject<EntityDataSerializer<YsmChatBubbleDataCollection>> CHAT_BUBBLE = SERIALIZERS.register("chat_bubble", () -> YsmChatBubbleRegister.INSTANCE);
}