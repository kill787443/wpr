package org.kill.wpr.worldgen;

import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

import java.util.Set;

public class ModDimensions {

    public static final RegistryKey<World> MINESHAFT = RegistryKey.of(
            RegistryKeys.WORLD,
            Identifier.of("wpr", "mineshaft")
    );

    public static final RegistryKey<World> NOSTALGIA = RegistryKey.of(
            RegistryKeys.WORLD,
            Identifier.of("wpr", "nostalgia")
    );

    public static final RegistryKey<World> RAISED = RegistryKey.of(
            RegistryKeys.WORLD,
            Identifier.of("wpr", "raised")
    );

    public static final RegistryKey<World> INFESTED = RegistryKey.of(
            RegistryKeys.WORLD,
            Identifier.of("wpr", "infested")
    );

    public static final RegistryKey<World> GARDEN = RegistryKey.of(
            RegistryKeys.WORLD,
            Identifier.of("wpr", "garden")
    );

    public static final RegistryKey<World> FOREST = RegistryKey.of(
            RegistryKeys.WORLD,
            Identifier.of("wpr", "forest")
    );

    public static final RegistryKey<World> TIME = RegistryKey.of(
            RegistryKeys.WORLD,
            Identifier.of("wpr", "time")
    );

    public static final RegistryKey<World> THREAD = RegistryKey.of(
            RegistryKeys.WORLD,
            Identifier.of("wpr", "thread")
    );

    public static final RegistryKey<World> REALIZATION = RegistryKey.of(
            RegistryKeys.WORLD,
            Identifier.of("wpr", "realization")
    );

    public static final RegistryKey<World> BEAUTIFUL = RegistryKey.of(
            RegistryKeys.WORLD,
            Identifier.of("wpr", "beautiful")
    );

    public static final RegistryKey<World> SHATTERED = RegistryKey.of(
            RegistryKeys.WORLD,
            Identifier.of("wpr", "shattered")
    );

    public static final RegistryKey<World> JUMP = RegistryKey.of(
            RegistryKeys.WORLD,
            Identifier.of("wpr", "jump")
    );

    public static final RegistryKey<World> ODDITY = RegistryKey.of(
            RegistryKeys.WORLD,
            Identifier.of("wpr", "oddity")
    );

    public static final Set<RegistryKey<World>> HALLUCINATIONS = Set.of(JUMP);

    public static boolean isHallucination(Identifier id) {
        for (RegistryKey<World> key : HALLUCINATIONS) {
            if (key.getValue().equals(id)) return true;
        }
        return false;
    }
}
