package com.gnce.xp.grinder;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record ConvertTrashPayload(BlockPos pos) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ConvertTrashPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("xpgrinder", "convert_trash"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ConvertTrashPayload> CODEC =
            StreamCodec.composite(BlockPos.STREAM_CODEC, ConvertTrashPayload::pos, ConvertTrashPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}