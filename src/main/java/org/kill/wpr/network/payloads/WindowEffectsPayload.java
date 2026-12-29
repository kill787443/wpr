package org.kill.wpr.network.payloads;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record WindowEffectsPayload(String type, int a, int b, float intensity, boolean flag) implements CustomPayload {
    public static Id<WindowEffectsPayload> ID = new Id<>(Identifier.of("wpr","window_effects"));

    public static final PacketCodec<RegistryByteBuf, WindowEffectsPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.STRING, WindowEffectsPayload::type,
            PacketCodecs.INTEGER, WindowEffectsPayload::a,
            PacketCodecs.INTEGER, WindowEffectsPayload::b,
            PacketCodecs.FLOAT, WindowEffectsPayload::intensity,
            PacketCodecs.BOOL, WindowEffectsPayload::flag,
    WindowEffectsPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
