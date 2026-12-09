package org.kill.wpr.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Identifier;

public record Destination(Identifier dimension, int y) {
    public static final Codec<Destination> CODEC = RecordCodecBuilder.create(instance ->
                    instance.group(
                            Identifier.CODEC.fieldOf("dimension").forGetter(Destination::dimension),
            Codec.intRange(40, 60).fieldOf("y").forGetter(Destination::y)
    ).apply(instance, Destination::new));
}
