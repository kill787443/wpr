package org.kill.wpr.client.mixin.input;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import org.kill.wpr.util.ZoneChecker;
import org.kill.wpr.worldgen.ModDimensions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public class FreezeInputs extends Input {

    @Unique
    private int wprFreezeTicksLeft = 0;

    @Inject(method = "tick", at = @At("TAIL"))
    private void freeze(boolean slowDown, float slowDownFactor, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) {return;}

        if (!client.world.getRegistryKey().equals(ModDimensions.JUMP)) {
            wprFreezeTicksLeft = 0;
            return;
        }

        if (ZoneChecker.isInJumpMarker(client.world, client.player)) {
            wprFreezeTicksLeft = 30;
        } else if (wprFreezeTicksLeft > 0) {
            wprFreezeTicksLeft--;
        } else {
            return;
        }

        this.pressingForward = false;
        this.pressingBack = false;
        this.pressingLeft = false;
        this.pressingRight = false;
        this.jumping = false;
        this.sneaking = false;
        this.movementForward = 0;
        this.movementSideways = 0;
    }
}