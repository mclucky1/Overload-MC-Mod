package org.mc131.overload.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.mc131.overload.Overload;
import org.mc131.overload.event.ServerOverloadGlitchManager;

import java.util.UUID;

public record OverloadGlitchSyncPayload(UUID playerId, int remainingTicks, long seed) implements CustomPacketPayload {
    public static final Type<OverloadGlitchSyncPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Overload.MODID, "overload_glitch_sync"));

    private static final StreamCodec<FriendlyByteBuf, UUID> UUID_CODEC = new StreamCodec<>() {
        @Override
        public UUID decode(FriendlyByteBuf buf) {
            return buf.readUUID();
        }

        @Override
        public void encode(FriendlyByteBuf buf, UUID value) {
            buf.writeUUID(value);
        }
    };

    public static final StreamCodec<FriendlyByteBuf, OverloadGlitchSyncPayload> STREAM_CODEC = StreamCodec.composite(
            UUID_CODEC,
            OverloadGlitchSyncPayload::playerId,
            ByteBufCodecs.VAR_INT,
            OverloadGlitchSyncPayload::remainingTicks,
            ByteBufCodecs.VAR_LONG,
            OverloadGlitchSyncPayload::seed,
            OverloadGlitchSyncPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(OverloadGlitchSyncPayload payload, IPayloadContext context) {
        if (!context.flow().isClientbound()) return;
        context.enqueueWork(() -> ServerOverloadGlitchManager.applySync(
                payload.playerId(),
                payload.remainingTicks(),
                payload.seed()
        ));
    }
}