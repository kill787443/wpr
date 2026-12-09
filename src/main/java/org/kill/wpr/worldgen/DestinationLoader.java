package org.kill.wpr.worldgen;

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
import java.util.*;

public class DestinationLoader implements SimpleSynchronousResourceReloadListener {
    public static final Codec<List<Destination>> DESTINATION_LIST_CODEC = Destination.CODEC.listOf();
    public static volatile List<Destination> DESTINATIONS = List.of();

    @Override
    public Identifier getFabricId() {
        return Identifier.of("wpr", "destination_loader");
    }

    @Override
    public void reload(ResourceManager manager) {
        // evil json shit IS here again yay !!!
        Identifier id = Identifier.of("wpr", "tptoy.json");
        Resource res = manager.getResource(id).orElseThrow(() -> new RuntimeException("missing teleport list: " + id));

        System.out.println("!!!!!!!!!!!!!! wpr junk incoming !!!!!!!!!!!!!!");

        try (BufferedReader reader = res.getReader()) {
            JsonElement json = JsonParser.parseReader(reader);

            DataResult<List<Destination>> result = DESTINATION_LIST_CODEC.parse(JsonOps.INSTANCE, json);
            List<Destination> destinations = result.getOrThrow(err -> new RuntimeException("die die die die die die die die die die die die die die die die"));
            System.out.println(id + " -> " + destinations);

            System.out.println(id + " -> " + json);

            DESTINATIONS = destinations;
        } catch (Exception ex) {
            throw new RuntimeException("bad file: " + id, ex);
        }

        System.out.println("!!!!!!!!!!!!!! wpr junk end !!!!!!!!!!!!!!");
    }
}



// hello