package org.kill.wpr.client.shaders;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;
import org.ladysnake.satin.api.event.ShaderEffectRenderCallback;
import org.ladysnake.satin.api.managed.ManagedShaderEffect;
import org.ladysnake.satin.api.managed.ShaderEffectManager;

public class ShaderSwitcher {
    private static final ManagedShaderEffect GRAYSCALE =
            ShaderEffectManager.getInstance().manage(Identifier.of("wpr", "shaders/post/grayscale.json"));

    private static final ManagedShaderEffect BW =
            ShaderEffectManager.getInstance().manage(Identifier.of("wpr", "shaders/post/sbw.json"));

    private static final ManagedShaderEffect SAN =
            ShaderEffectManager.getInstance().manage(Identifier.of("wpr", "shaders/post/san.json"));

    private static final ManagedShaderEffect JPEG =
            ShaderEffectManager.getInstance().manage(Identifier.of("wpr", "shaders/post/jpeg.json"));

    private static final ManagedShaderEffect CAMCORDER =
            ShaderEffectManager.getInstance().manage(Identifier.of("wpr", "shaders/post/camcorder.json"));

    public static void register() {
        ShaderEffectRenderCallback.EVENT.register(tickDelta -> {
            Identifier world = MinecraftClient.getInstance().world.getRegistryKey().getValue();

            if (world.equals(Identifier.of("wpr", "nostalgia"))) {
                GRAYSCALE.render(tickDelta);
            }
            if (world.equals(Identifier.of("wpr", "infested"))) {
                BW.render(tickDelta);
            }
            if (world.equals(Identifier.of("wpr", "forest"))) {
                SAN.render(tickDelta);
            }
            if (world.equals(Identifier.of("wpr", "jump")) || world.equals(Identifier.of("wpr", "sleep"))) {
                JPEG.render(tickDelta);
            }
            if (world.equals(Identifier.of("wpr", "operations"))) {
                CAMCORDER.render(tickDelta);
            }
        });
    }

}
