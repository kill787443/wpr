package org.kill.wpr.hallucination;

import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageSources;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;
import org.kill.wpr.hallucination.HallucinationState;
import org.kill.wpr.util.SpawnUtil;
import org.kill.wpr.worldgen.Destination;
import org.kill.wpr.worldgen.DestinationLoader;
import org.kill.wpr.worldgen.ModDimensions;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class Hallucination {
    public static final Set<UUID> REPAYING = ConcurrentHashMap.newKeySet();

    public static boolean enter(ServerPlayerEntity player, float pendingDamage, RegistryKey<World> dimension) {
        MinecraftServer server = player.getServer();
        HallucinationState state = HallucinationState.get(server);
        if (state.has(player.getUuid())) return false;

        ServerWorld targetWorld = server.getWorld(dimension);
        if (targetWorld == null) {
            System.out.println("wpr: target dimension missing");
            return false;
        }

        Optional<Destination> dest = DestinationLoader.DESTINATIONS.stream()
                .filter(d -> d.dimension().equals(targetWorld.getRegistryKey().getValue()))
                .findFirst();

        if (dest.isEmpty()) {return false;}

        BlockPos safespot = SpawnUtil.findSafeSpot(targetWorld, player.getBlockX(), dest.get().y(), player.getBlockZ(), 10);

        if (safespot == null) {return false;}

        player.closeHandledScreen();
        NbtCompound snap = createSnap(player, pendingDamage);
        state.put(player.getUuid(), snap);

        player.getInventory().clear();

        player.teleport(targetWorld, safespot.getX(), safespot.getY(), safespot.getZ(), player.getYaw(), player.getPitch());

        return true;
    }

    private static @NotNull NbtCompound createSnap(ServerPlayerEntity player, float pendingDamage) {
        NbtCompound snap = new NbtCompound();
        snap.putString("dimension", player.getServerWorld().getRegistryKey().getValue().toString());
        snap.putDouble("x", player.getX());
        snap.putDouble("y", player.getY());
        snap.putDouble("z", player.getZ());
        snap.putFloat("yaw", player.getYaw());
        snap.putFloat("pitch", player.getPitch());
        snap.putFloat("health", player.getHealth());
        snap.putInt("food", player.getHungerManager().getFoodLevel());
        snap.putFloat("saturation", player.getHungerManager().getSaturationLevel());
        snap.putInt("slot", player.getInventory().selectedSlot);
        snap.putFloat("pendingDamage", pendingDamage);
        snap.put("inventory", player.getInventory().writeNbt(new NbtList()));
        return snap;
    }

    public static void exit(ServerPlayerEntity player) {
        MinecraftServer server = player.getServer();
        HallucinationState state = HallucinationState.get(server);
        if (!state.has(player.getUuid())) return;

        NbtCompound snap = state.getSnapshot(player.getUuid()).get();

        float damage = snap.getFloat("pendingDamage");

        Identifier dim = Identifier.of(snap.getString("dimension"));
        RegistryKey<World> key = RegistryKey.of(RegistryKeys.WORLD, dim);
        ServerWorld dest = server.getWorld(key);

        double x = snap.getDouble("x");
        double y = snap.getDouble("y");
        double z = snap.getDouble("z");
        float yw = snap.getFloat("yaw");
        float pt = snap.getFloat("pitch");
        float hp = snap.getFloat("health");
        int food = snap.getInt("food");
        float sat = snap.getFloat("saturation");
        int slot = snap.getInt("slot");
        NbtList inventory = snap.getList("inventory", NbtCompound.COMPOUND_TYPE);

        player.closeHandledScreen();

        player.teleport(dest, x, y, z, yw, pt);

        player.getInventory().clear();
        player.getInventory().readNbt(inventory);
        player.setHealth(hp);
        player.getInventory().selectedSlot = slot;
        player.getHungerManager().setFoodLevel(food);
        player.getHungerManager().setSaturationLevel(sat);

        player.fallDistance=0;
        player.timeUntilRegen=0;
        player.setVelocity(0, 0, 0);
        player.velocityModified = true;

        REPAYING.add(player.getUuid());

        try {
            if (damage > 0) {player.damage(player.getDamageSources().fall(), damage);}
            state.remove(player.getUuid());
        }
        finally {REPAYING.remove(player.getUuid());}
    }
}