package org.kill.wpr.worldgen;

import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

public class GeneratorLoader implements SimpleSynchronousResourceReloadListener {

    // idk what this does i was told to do so cuz fabric will crash if i dont
    @Override
    public Identifier getFabricId() {
        return Identifier.of("wpr", "generator_loader");
    }

    @Override
    public void reload(ResourceManager manager) {
        // evil json shit goes here
    }
}



// hello