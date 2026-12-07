package org.kill.wpr.client.mixin.fuckthiswarning;

import com.mojang.serialization.Lifecycle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Lifecycle.class, remap = false)
public class LifecycleMixin {

    @Inject(method = "experimental", at = @At("HEAD"), cancellable = true)
    private static void forceStableLifecycle(CallbackInfoReturnable<Lifecycle> cir) {
        cir.setReturnValue(Lifecycle.stable());
    }
}
