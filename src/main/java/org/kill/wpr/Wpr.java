package org.kill.wpr;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;
import org.kill.wpr.blocks.ModBlocks;
import org.kill.wpr.worldgen.GeneratorLoader;
import org.kill.wpr.worldgen.WorldGenerator;

public class Wpr implements ModInitializer {

    @Override
    public void onInitialize() {
        ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(new GeneratorLoader());
        Registry.register(Registries.CHUNK_GENERATOR, Identifier.of("wpr", "never"), WorldGenerator.CODEC);
        ModBlocks.init();
    }
}
