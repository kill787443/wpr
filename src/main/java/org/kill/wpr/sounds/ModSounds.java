package org.kill.wpr.sounds;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public class ModSounds {
    public static final SoundEvent UNDYING_STEP = register("entity.undying.step");
    public static final SoundEvent INFESTED_AMBIENCE = register("infested_ambience_new");
    public static final SoundEvent CLOCK = register("clock");
    public static final SoundEvent PRETTY = register("pretty");
    public static final SoundEvent JUMP = register("jump");
    public static final SoundEvent THREEHUNDREDTWENTYEIGHT = register("threehundredtwentyeight");

    private static SoundEvent register(String id) {
        Identifier identifier = Identifier.of("wpr", id);
        return Registry.register(Registries.SOUND_EVENT, identifier, SoundEvent.of(identifier));
    }

    public static void init() {}
}