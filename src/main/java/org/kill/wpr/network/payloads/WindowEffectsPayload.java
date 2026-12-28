package org.kill.wpr.network.payloads;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import org.kill.wpr.worldgen.Destination;

public record WindowEffectsPayload(String type, int a, int b, int c, float intensity, boolean flag) implements CustomPayload {
    public static final Codec<WindowEffectsPayload> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.string(0, 100).fieldOf("type").forGetter(WindowEffectsPayload::type),
                    Codec.INT.fieldOf("a").forGetter(WindowEffectsPayload::a),
                    Codec.INT.fieldOf("b").forGetter(WindowEffectsPayload::b),
                    Codec.INT.fieldOf("c").forGetter(WindowEffectsPayload::c),
                    Codec.FLOAT.fieldOf("intensity").forGetter(WindowEffectsPayload::intensity),
                    Codec.BOOL.fieldOf("flag").forGetter(WindowEffectsPayload::flag)
            ).apply(instance, WindowEffectsPayload::new));

    @Override
    public Id<? extends CustomPayload> getId() {
        return null;
    }
}
