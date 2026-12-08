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

public class GeneratorLoader implements SimpleSynchronousResourceReloadListener {
    public static final Codec<List<Room>> ROOM_LIST_CODEC = Room.CODEC.listOf();
    public static volatile Map<Identifier, List<Room>> ROOM_MAP = Map.of();

    @Override
    public Identifier getFabricId() {
        return Identifier.of("wpr", "generator_loader");
    }

    @Override
    public void reload(ResourceManager manager) {
        // evil json shit IS here yay !!!
        Map<Identifier, Resource> found = manager.findResources("generator", id -> id.getPath().endsWith(".json"));
        ArrayList roomsarray = new ArrayList<>();

        System.out.println("!!!!!!!!!!!!!! wpr junk incoming !!!!!!!!!!!!!!");

        Map<Identifier, List<Room>> newMap = new HashMap<>();

        for (Map.Entry<Identifier, Resource> e : found.entrySet()) {
            Identifier id = e.getKey();
            Resource res = e.getValue();

            try (BufferedReader reader = res.getReader()) {
                JsonElement json = JsonParser.parseReader(reader);

                DataResult<List<Room>> result = ROOM_LIST_CODEC.parse(JsonOps.INSTANCE, json);
                List<Room> rooms = result.getOrThrow(err -> new RuntimeException("die die die die die die die die die die die die die die die die"));
                System.out.println(id + " -> " + rooms);

                System.out.println(id + " -> " + json);

                List<Room> sorted = new ArrayList<>(rooms);
                sorted.sort(Comparator.comparingInt(Room::chance));
                newMap.put(Identifier.of(id.getNamespace(), id.getPath().substring(10).replace(".json", "")), sorted);
            } catch (Exception ex) {
                throw new RuntimeException("bad file: " + id, ex);
            }
        }

        ROOM_MAP = newMap;

        System.out.println("!!!!!!!!!!!!!! wpr junk end !!!!!!!!!!!!!!");
    }
}



// hello