package org.kill.wpr.insanity;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Identifier;

public record Rate(Identifier dimension, int rate) {
    public static final Codec<Rate> CODEC = RecordCodecBuilder.create(instance ->
                    instance.group(
                            Identifier.CODEC.fieldOf("dimension").forGetter(Rate::dimension),
            Codec.intRange(-1000, 1000).fieldOf("rate").forGetter(Rate::rate)
    ).apply(instance, Rate::new));
}
