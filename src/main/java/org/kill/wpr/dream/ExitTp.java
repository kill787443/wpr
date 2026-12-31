package org.kill.wpr.dream;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import org.kill.wpr.hallucination.Hallucination;
import org.kill.wpr.worldgen.ModDimensions;

public class ExitTp implements ServerLivingEntityEvents.AllowDamage{
    @Override
    public boolean allowDamage(LivingEntity entity, DamageSource source, float amount) {
        if (entity instanceof ServerPlayerEntity player) {} else {return true;}
        if (Hallucination.REPAYING.contains(player.getUuid())) {return true;}
        if (source.isOf(DamageTypes.BAD_RESPAWN_POINT) && player.getWorld().getRegistryKey().equals(ModDimensions.SLEEP)) {Hallucination.exit(player); return true;}
        if (source.isOf(DamageTypes.FALL) && player.getWorld().getRegistryKey().equals(ModDimensions.JUMP)) {Hallucination.exit(player); return true;}
        return true;
    }
}
