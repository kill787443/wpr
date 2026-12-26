package org.kill.wpr.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Identifier;

public record Room(Identifier structure, int chance, boolean rotate) {
    public static final Codec<Room> CODEC = RecordCodecBuilder.create(instance ->
                    instance.group(
                            Identifier.CODEC.fieldOf("structure").forGetter(Room::structure),
                            Codec.intRange(0, 10000).fieldOf("chance").forGetter(Room::chance),
                            Codec.BOOL.optionalFieldOf("rotate", false).forGetter(Room::rotate)
    ).apply(instance, Room::new));
}
