package org.kill.wpr.dream;

import net.minecraft.registry.RegistryKey;
import net.minecraft.world.World;
import org.kill.wpr.worldgen.ModDimensions;

public enum Dream {
    FOREST(ModDimensions.FOREST, 300),
    SLEEP(ModDimensions.SLEEP, -1),
    TRUTH(ModDimensions.SLEEP, 12000),
    JUMP(ModDimensions.JUMP,  -1);

    public final RegistryKey<World> dimension;
    public final int durationTicks;

    Dream(RegistryKey<World> dimension, int durationTicks) {
        this.dimension = dimension;
        this.durationTicks = durationTicks;
    }
}
