package org.kill.wpr.insanity;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SanityState extends PersistentState {

    private final Map<UUID, Integer> counters = new ConcurrentHashMap<>();
    private static final Type<SanityState> TYPE = new Type<>(SanityState::createNew, SanityState::createFromNbt, null);

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {

        NbtCompound countersNbt = new NbtCompound();

        for (Map.Entry<UUID, Integer> entry : counters.entrySet()) {
            countersNbt.putInt(entry.getKey().toString(), entry.getValue());
        }

        nbt.put("counters", countersNbt);

        return nbt;
    }

    public static SanityState createFromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        NbtCompound countersNbt = nbt.getCompound("counters");
        SanityState state = new SanityState();

        for (String key : countersNbt.getKeys()) {
            state.counters.put(UUID.fromString(key), countersNbt.getInt(key));
        }

        return state;
    }

    public static SanityState createNew() {
        return new SanityState();
    }

    public static SanityState get(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE, "wpr_insanity");
    }

    public void set(UUID uuid, int counter) {
        counters.put(uuid, Math.clamp(counter, 0, 10000));
        markDirty();
    }

    public boolean has(UUID uuid) {
        return counters.containsKey(uuid);
    }

    public int getInt(UUID uuid) {
        return counters.getOrDefault(uuid, 0);
    }

    public void add(UUID uuid, int adder) {
        set(uuid, getInt(uuid) + adder);
    }
}
