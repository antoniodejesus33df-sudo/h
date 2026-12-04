package com.omnimod.net;

import com.omnimod.OmniMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record TransformC2S(int id) implements CustomPayload {
    public static final Id<TransformC2S> ID = new Id<>(Identifier.of(OmniMod.MOD_ID, "transform_c2s"));
    public static final PacketCodec<ByteBuf, TransformC2S> CODEC =
            PacketCodecs.VAR_INT.xmap(TransformC2S::new, TransformC2S::id);
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
