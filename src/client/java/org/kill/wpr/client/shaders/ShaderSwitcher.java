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

    public static void register() {
        ShaderEffectRenderCallback.EVENT.register(tickDelta -> {
            if (MinecraftClient.getInstance().world.getRegistryKey().getValue().equals(Identifier.of("wpr", "nostalgia"))) {
                GRAYSCALE.render(tickDelta);
            }
            if (MinecraftClient.getInstance().world.getRegistryKey().getValue().equals(Identifier.of("wpr", "infested"))) {
                BW.render(tickDelta);
            }
            if (MinecraftClient.getInstance().world.getRegistryKey().getValue().equals(Identifier.of("wpr", "forest"))) {
                SAN.render(tickDelta);
            }
            if (MinecraftClient.getInstance().world.getRegistryKey().getValue().equals(Identifier.of("wpr", "jump"))) {
                JPEG.render(tickDelta);
            }
        });
    }

}
