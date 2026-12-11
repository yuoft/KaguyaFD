package com.yuo.kaguya.network;

import com.yuo.kaguya.compat.maid.ClientMaidFrozenCache;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent.Context;

import java.util.function.Supplier;

public class MaidFrozenSyncPacket {
    private final int maidId;
    private final boolean frozen;
    private final int crackAmount;

    public MaidFrozenSyncPacket(int maidId, boolean frozen, int crackAmount) {
        this.maidId = maidId;
        this.frozen = frozen;
        this.crackAmount = crackAmount;
    }

    public MaidFrozenSyncPacket(FriendlyByteBuf buf) {
        this.maidId = buf.readInt();
        this.frozen = buf.readBoolean();
        this.crackAmount = buf.readInt();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeInt(maidId);
        buf.writeBoolean(frozen);
        buf.writeInt(crackAmount);
    }

    public static void handle(MaidFrozenSyncPacket msg, Supplier<Context> ctx) {
        ctx.get().enqueueWork(() -> {
            // 在客户端主线程执行
            ClientMaidFrozenCache.put(msg.maidId, msg.frozen, msg.crackAmount);
        });
        ctx.get().setPacketHandled(true);
    }
}