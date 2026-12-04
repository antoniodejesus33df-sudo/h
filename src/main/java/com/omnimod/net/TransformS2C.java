package com.omnimod.net;

import com.omnimod.OmniMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;
import java.util.UUID;

public record TransformS2C(UUID uuid, int id) implements CustomPayload {
    public static final Id<TransformS2C> ID = new Id<>(Identifier.of(OmniMod.MOD_ID, "transform_s2c"));
    public static final PacketCodec<ByteBuf, TransformS2C> CODEC = PacketCodec.tuple(
            Uuids.PACKET_CODEC, TransformS2C::uuid,
            PacketCodecs.VAR_INT, TransformS2C::id,
            TransformS2C::new);
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
