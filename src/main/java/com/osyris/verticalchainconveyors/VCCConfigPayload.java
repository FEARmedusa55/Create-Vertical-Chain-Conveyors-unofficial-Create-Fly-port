package com.osyris.verticalchainconveyors;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** The server's connection settings, sent to each player on join. */
public record VCCConfigPayload(boolean allowSteepMixedAxisConnections) implements CustomPacketPayload {
    public static final Type<VCCConfigPayload> TYPE = new Type<>(VerticalChainConveyors.id("config"));
    public static final StreamCodec<RegistryFriendlyByteBuf, VCCConfigPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, VCCConfigPayload::allowSteepMixedAxisConnections,
            VCCConfigPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
