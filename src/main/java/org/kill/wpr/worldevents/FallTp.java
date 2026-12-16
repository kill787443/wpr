package org.kill.wpr.worldevents;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.kill.wpr.hallucination.Hallucination;
import org.kill.wpr.worldgen.ModDimensions;

import java.util.Objects;
import java.util.Random;

public class FallTp implements ServerLivingEntityEvents.AllowDamage{
    @Override
    public boolean allowDamage(LivingEntity entity, DamageSource source, float amount) {
        if (entity instanceof ServerPlayerEntity player) {} else {return true;}
        if (Hallucination.REPAYING.contains(player.getUuid())) {return true;}
        if (!source.isOf(DamageTypes.FALL)) {return true;}
        if (player.getWorld().getRegistryKey().equals(ModDimensions.JUMP)) {Hallucination.exit(player); return false;}

        if (player.getRandom().nextInt(10) == 0) {return true;}

        return !Hallucination.enter(player, amount, ModDimensions.JUMP);
    }
}
