package org.kill.wpr.hallucination;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class HallucinationState extends PersistentState {

    private final Map<UUID, NbtCompound> snapshots = new ConcurrentHashMap<>();
    private static final Type<HallucinationState> TYPE = new Type<>(HallucinationState::createNew, HallucinationState::createFromNbt, null);

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {

        NbtCompound snapshotsNbt = new NbtCompound();

        for (Map.Entry<UUID, NbtCompound> entry : snapshots.entrySet()) {
            snapshotsNbt.put(entry.getKey().toString(), entry.getValue().copy());
        }

        nbt.put("snapshots", snapshotsNbt);

        return nbt;
    }

    public static HallucinationState createFromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        NbtCompound snapshotsNbt = nbt.getCompound("snapshots");
        HallucinationState state = new HallucinationState();

        for (String key : snapshotsNbt.getKeys()) {
            state.snapshots.put(UUID.fromString(key), snapshotsNbt.getCompound(key).copy());
        }

        return state;
    }

    public static HallucinationState createNew() {
        return new HallucinationState();
    }

    public static HallucinationState get(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE, "wpr_hallucinations");
    }

    public void put(UUID uuid, NbtCompound snapshot) {
        snapshots.put(uuid, snapshot.copy());
        markDirty();
    }

    public void remove(UUID uuid) {
        snapshots.remove(uuid);
        markDirty();
    }

    public boolean has(UUID uuid) {
        return snapshots.containsKey(uuid);
    }

    public Optional<NbtCompound> getSnapshot(UUID uuid) {
        NbtCompound snap = snapshots.get(uuid);
        return snap == null ? Optional.empty() : Optional.of(snap.copy());
    }

}
