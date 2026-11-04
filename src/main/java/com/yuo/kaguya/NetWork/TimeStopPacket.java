package com.yuo.kaguya.NetWork;

import com.yuo.kaguya.Item.Prpo.TimeStop.TimeStopClientState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.network.NetworkEvent.Context;

import java.util.UUID;
import java.util.function.Supplier;

public class TimeStopPacket {
    private final boolean start;
    private final int durationTicks;
    private final double centerX, centerY, centerZ;
    private final double range;
    private final UUID casterUUID;

    public TimeStopPacket(boolean start, int durationTicks, double centerX, double centerY, double centerZ, double range, UUID casterUUID) {
        this.start = start;
        this.durationTicks = durationTicks;
        this.centerX = centerX;
        this.centerY = centerY;
        this.centerZ = centerZ;
        this.range = range;
        this.casterUUID = casterUUID;
    }

    public TimeStopPacket(FriendlyByteBuf buf) {
        this.start = buf.readBoolean();
        this.durationTicks = buf.readVarInt();
        this.centerX = buf.readDouble();
        this.centerY = buf.readDouble();
        this.centerZ = buf.readDouble();
        this.range = buf.readDouble();
        this.casterUUID = buf.readBoolean() ? buf.readUUID() : null;
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeBoolean(start);
        buf.writeVarInt(durationTicks);
        buf.writeDouble(centerX);
        buf.writeDouble(centerY);
        buf.writeDouble(centerZ);
        buf.writeDouble(range);
        buf.writeBoolean(casterUUID != null);
        if (casterUUID != null) buf.writeUUID(casterUUID);
    }

    public static void handler(TimeStopPacket msg, Supplier<Context> ctx) {
        ctx.get().enqueueWork(() -> {
            if (ctx.get().getDirection().getReceptionSide() == LogicalSide.CLIENT) {
                if (msg.start) {
                    TimeStopClientState.start(msg.durationTicks, msg.centerX, msg.centerY, msg.centerZ, msg.range, msg.casterUUID);
                } else {
                    TimeStopClientState.stop();
                }
            }
        });
        ctx.get().setPacketHandled(true);
    }
}