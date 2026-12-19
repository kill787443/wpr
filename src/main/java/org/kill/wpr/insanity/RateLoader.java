package org.kill.wpr.insanity;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import org.kill.wpr.worldgen.Destination;

import java.io.BufferedReader;
import java.util.*;

public class RateLoader implements SimpleSynchronousResourceReloadListener {
    public static final Codec<List<Rate>> RATE_LIST_CODEC = Rate.CODEC.listOf();
    public static volatile List<Rate> RATES = List.of();

    @Override
    public Identifier getFabricId() {
        return Identifier.of("wpr", "rate_loader");
    }

    @Override
    public void reload(ResourceManager manager) {
        // evil json shit IS here again yay !!!
        Identifier id = Identifier.of("wpr", "insanityrate.json");
        Resource res = manager.getResource(id).orElseThrow(() -> new RuntimeException("missing rate list: " + id));

        System.out.println("!!!!!!!!!!!!!! wpr junk incoming !!!!!!!!!!!!!!");

        try (BufferedReader reader = res.getReader()) {
            JsonElement json = JsonParser.parseReader(reader);

            DataResult<List<Rate>> result = RATE_LIST_CODEC.parse(JsonOps.INSTANCE, json);
            List<Rate> rates = result.getOrThrow(err -> new RuntimeException("die die die die die die die die die die die die die die die die"));
            System.out.println(id + " -> " + rates);

            System.out.println(id + " -> " + json);

            RATES = rates;
        } catch (Exception ex) {
            throw new RuntimeException("bad file: " + id, ex);
        }

        System.out.println("!!!!!!!!!!!!!! wpr junk end !!!!!!!!!!!!!!");
    }
}



// hello