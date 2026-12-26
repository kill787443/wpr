package org.kill.wpr.worldevents;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import org.kill.wpr.hallucination.Hallucination;
import org.kill.wpr.insanity.SanityState;
import org.kill.wpr.worldgen.ModDimensions;

public class SleepTp implements ServerLivingEntityEvents.AllowDamage{
    @Override
    public boolean allowDamage(LivingEntity entity, DamageSource source, float amount) {
        if (entity instanceof ServerPlayerEntity player) {} else {return true;}
        if (Hallucination.REPAYING.contains(player.getUuid())) {return true;}
        if (!source.isOf(DamageTypes.BAD_RESPAWN_POINT)) {return true;}
        if (player.getWorld().getRegistryKey().equals(ModDimensions.SLEEP)) {Hallucination.exit(player); return true;}
        return true;
    }
}
