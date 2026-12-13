package org.kill.wpr.client.mixin.input;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import org.kill.wpr.util.ZoneChecker;
import org.kill.wpr.worldgen.ModDimensions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public class FreezeInputs extends Input {

    @Inject(method = "tick", at = @At("TAIL"))
    private void freeze(boolean slowDown, float slowDownFactor, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.world == null) {return;}

        if (client.world.getRegistryKey().equals(ModDimensions.JUMP) && ZoneChecker.isInJumpMarker(client.world, client.player)) {
            this.pressingForward = false;
            this.pressingBack = false;
            this.pressingLeft = false;
            this.pressingRight = false;
            this.jumping = false;
            this.sneaking = false;
            this.movementForward = 0;
            this.movementSideways = 0;

            System.out.println("frozen");
        }
    }

}
