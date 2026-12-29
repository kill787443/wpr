package org.kill.wpr.client.loaders;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

import java.io.BufferedReader;
import java.util.List;

public class DistanceLoader implements SimpleSynchronousResourceReloadListener {
    public static final Codec<List<Distance>> DISTANCE_LIST_CODEC = Distance.CODEC.listOf();
    public static volatile List<Distance> DISTANCES = List.of();

    @Override
    public Identifier getFabricId() {
        return Identifier.of("wpr", "render_distance_loader");
    }

    @Override
    public void reload(ResourceManager manager) {
        // evil json shit IS here again yay !!!
        Identifier id = Identifier.of("wpr", "render_distance.json");
        Resource res = manager.getResource(id).orElseThrow(() -> new RuntimeException("missing distance list: " + id));

        System.out.println("!!!!!!!!!!!!!! wpr junk incoming !!!!!!!!!!!!!!");

        try (BufferedReader reader = res.getReader()) {
            JsonElement json = JsonParser.parseReader(reader);

            DataResult<List<Distance>> result = DISTANCE_LIST_CODEC.parse(JsonOps.INSTANCE, json);
            List<Distance> distances = result.getOrThrow(err -> new RuntimeException("die die die die die die die die die die die die die die die die"));
            System.out.println(id + " -> " + distances);

            System.out.println(id + " -> " + json);

            DISTANCES = distances;
        } catch (Exception ex) {
            throw new RuntimeException("bad file: " + id, ex);
        }

        System.out.println("!!!!!!!!!!!!!! wpr junk end !!!!!!!!!!!!!!");
    }
}



// hello