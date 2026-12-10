package org.kill.wpr.worldgen;

import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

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
}
