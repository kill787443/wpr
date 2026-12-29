package org.kill.wpr.client.loaders;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Identifier;

public record Distance(Identifier dimension, int distance) {
    public static final Codec<Distance> CODEC = RecordCodecBuilder.create(instance ->
                    instance.group(
                            Identifier.CODEC.fieldOf("dimension").forGetter(Distance::dimension),
                            Codec.intRange(0, 12).fieldOf("distance").forGetter(Distance::distance)
    ).apply(instance, Distance::new));
}
