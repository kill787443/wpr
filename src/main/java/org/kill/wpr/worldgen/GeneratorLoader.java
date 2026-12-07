package org.kill.wpr.worldgen;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

import java.util.List;
import java.util.Map;

public class GeneratorLoader implements SimpleSynchronousResourceReloadListener {
    public static final Codec<List<Room>> ROOM_LIST_CODEC = Room.CODEC.listOf();

    @Override
    public Identifier getFabricId() {
        return Identifier.of("wpr", "generator_loader");
    }

    @Override
    public void reload(ResourceManager manager) {
        // evil json shit IS here yay !!!
        Map<Identifier, Resource> found = manager.findResources("generator", id -> id.getPath().endsWith(".json"));

        for (Identifier id : found.keySet()) {
            System.out.println(Identifier.of(id.getNamespace(), id.getPath().substring(10).replace(".json", "")));
        }
    }
}



// hello