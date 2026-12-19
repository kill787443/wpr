package org.kill.wpr.worldevents;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import org.kill.wpr.hallucination.Hallucination;
import org.kill.wpr.insanity.SanityState;
import org.kill.wpr.worldgen.ModDimensions;

public class FallTp implements ServerLivingEntityEvents.AllowDamage{
    @Override
    public boolean allowDamage(LivingEntity entity, DamageSource source, float amount) {
        if (entity instanceof ServerPlayerEntity player) {} else {return true;}
        if (Hallucination.REPAYING.contains(player.getUuid())) {return true;}
        if (!source.isOf(DamageTypes.FALL)) {return true;}
        if (player.getWorld().getRegistryKey().equals(ModDimensions.JUMP)) {Hallucination.exit(player); return true;}

        SanityState state = SanityState.get(entity.getServer());

        if (player.getRandom().nextInt(15) == 0 && state.getInt(entity.getUuid()) >= 1500) {return !Hallucination.enter(player, amount, ModDimensions.JUMP);}

        return true;
    }
}
