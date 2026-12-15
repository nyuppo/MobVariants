package com.github.nyuppo.networking;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ServerRespondBasicVariantPayload(int entityId, String variantId) implements CustomPacketPayload {
    public static final Type<ServerRespondBasicVariantPayload> ID = new Type<>(MMVNetworkingConstants.SERVER_RESPOND_BASIC_VARIANT_ID);
    public static final StreamCodec<FriendlyByteBuf, ServerRespondBasicVariantPayload> PACKET_CODEC = StreamCodec.ofMember(ServerRespondBasicVariantPayload::write, ServerRespondBasicVariantPayload::read);

    private static ServerRespondBasicVariantPayload read(FriendlyByteBuf buf) {
        return new ServerRespondBasicVariantPayload(
                buf.readInt(),
                buf.readUtf()
        );
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeUtf(variantId);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}