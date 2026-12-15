package com.github.nyuppo.networking;

import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ClientRequestVariantPayload(UUID uuid) implements CustomPacketPayload {
    public static final Type<ClientRequestVariantPayload> ID = new Type<>(MMVNetworkingConstants.CLIENT_REQUEST_VARIANT_ID);
    public static final StreamCodec<FriendlyByteBuf, ClientRequestVariantPayload> PACKET_CODEC = StreamCodec.ofMember(ClientRequestVariantPayload::write, ClientRequestVariantPayload::read);

    private static ClientRequestVariantPayload read(FriendlyByteBuf buf) {
        UUID uuid = buf.readUUID();
        return new ClientRequestVariantPayload(uuid);
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeUUID(uuid);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
