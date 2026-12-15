package com.github.nyuppo.networking;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ServerRespondVariantPayload(int entityId, String variant, boolean sittingOrMuddy, int muddyTimeout, String sheepHornColour) implements CustomPacketPayload {
    public static final Type<ServerRespondVariantPayload> ID = new Type<>(MMVNetworkingConstants.SERVER_RESPOND_VARIANT_ID);
    public static final StreamCodec<FriendlyByteBuf, ServerRespondVariantPayload> PACKET_CODEC = StreamCodec.ofMember(ServerRespondVariantPayload::write, ServerRespondVariantPayload::read);

    private static ServerRespondVariantPayload read(FriendlyByteBuf buf) {
        return new ServerRespondVariantPayload(
                buf.readInt(),
                buf.readUtf(),
                buf.readBoolean(),
                buf.readVarInt(),
                buf.readUtf()
        );
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeUtf(variant);
        buf.writeBoolean(sittingOrMuddy);
        buf.writeVarInt(muddyTimeout);
        buf.writeUtf(sheepHornColour);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}