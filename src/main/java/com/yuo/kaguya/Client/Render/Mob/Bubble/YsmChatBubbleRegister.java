package com.yuo.kaguya.Client.Render.Mob.Bubble;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.api.ILittleMaid;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.yuo.kaguya.Client.Render.Mob.Bubble.IYsmChatBubbleData.ChatSerializer;
import com.yuo.kaguya.Client.Render.Mob.Bubble.YsmEmojiChatBubbleData.EmojiChatSerializer;
import com.yuo.kaguya.Client.Render.Mob.Bubble.YsmImageChatBubbleData.ImageChatSerializer;
import com.yuo.kaguya.Client.Render.Mob.Bubble.YsmProgressChatBubbleData.ProgressChatSerializer;
import com.yuo.kaguya.Client.Render.Mob.Bubble.YsmTextChatBubbleData.TextChatSerializer;
import com.yuo.kaguya.Client.Render.Mob.Bubble.YsmWaitingChatBubbleData.WaitingChatSerializer;
import io.netty.buffer.Unpooled;
import it.unimi.dsi.fastutil.longs.Long2ObjectAVLTreeMap;
import it.unimi.dsi.fastutil.longs.LongBidirectionalIterator;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.resources.ResourceLocation;

import java.util.Iterator;
import java.util.Map;

public class YsmChatBubbleRegister {
    public static Map<ResourceLocation, ChatSerializer> CODEC_MAP = Maps.newHashMap();
    public static final EntityDataSerializer<YsmChatBubbleDataCollection> INSTANCE = new EntityDataSerializer<YsmChatBubbleDataCollection>() {
        public void write(FriendlyByteBuf buf, YsmChatBubbleDataCollection data) {
            buf.writeVarInt(Math.min(5, data.size()));
            int i = 0;

            for(LongBidirectionalIterator var4 = data.keySet().iterator(); var4.hasNext(); ++i) {
                long key = (Long)var4.next();
                if (i < 5) {
                    IYsmChatBubbleData bubbleData = data.get(key);
                    buf.writeLong(key);
                    ResourceLocation id = bubbleData.id();
                    buf.writeResourceLocation(id);
                    ((IYsmChatBubbleData.ChatSerializer) YsmChatBubbleRegister.CODEC_MAP.get(id)).writeToBuff(buf, bubbleData);
                }
            }

        }

        public YsmChatBubbleDataCollection read(FriendlyByteBuf buf) {
            YsmChatBubbleDataCollection map = new YsmChatBubbleDataCollection(new Long2ObjectAVLTreeMap());
            int size = buf.readVarInt();

            for(int i = 0; i < size; ++i) {
                long key = buf.readLong();
                ResourceLocation id = buf.readResourceLocation();
                IYsmChatBubbleData bubbleData = ((IYsmChatBubbleData.ChatSerializer)YsmChatBubbleRegister.CODEC_MAP.get(id)).readFromBuff(buf);
                map.put(key, bubbleData);
            }

            return map;
        }

        public YsmChatBubbleDataCollection copy(YsmChatBubbleDataCollection value) {
            FriendlyByteBuf byteBuf = new FriendlyByteBuf(Unpooled.buffer());
            this.write(byteBuf, value);
            return this.read(byteBuf);
        }
    };

    public YsmChatBubbleRegister() {
    }

    public static void init() {
        YsmChatBubbleRegister register = new YsmChatBubbleRegister();
        register.register(YsmTextChatBubbleData.ID, new TextChatSerializer());
        register.register(YsmImageChatBubbleData.ID, new ImageChatSerializer());
        register.register(YsmWaitingChatBubbleData.ID, new WaitingChatSerializer());
        register.register(YsmProgressChatBubbleData.ID, new ProgressChatSerializer());
        register.register(YsmEmojiChatBubbleData.ID, new EmojiChatSerializer());
        register.register(YsmItemChatBubbleData.ID, new YsmItemChatBubbleData.ItemChatSerializer());
//        Iterator var1 = TouhouLittleMaid.EXTENSIONS.iterator();
//
//        while(var1.hasNext()) {
//            ILittleMaid littleMaid = (ILittleMaid)var1.next();
//            littleMaid.registerChatBubble(register);
//        }

        CODEC_MAP = ImmutableMap.copyOf(CODEC_MAP);
    }

    public void register(ResourceLocation id, IYsmChatBubbleData.ChatSerializer serializer) {
        if (CODEC_MAP.containsKey(id)) {
            throw new IllegalArgumentException("Duplicate codec id: " + id);
        } else {
            CODEC_MAP.put(id, serializer);
        }
    }
}
