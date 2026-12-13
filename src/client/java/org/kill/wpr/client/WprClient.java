package org.kill.wpr.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.kill.wpr.client.entities.renderer.UndyingEntityRenderer;
import org.kill.wpr.entities.ModEntities;
import org.ladysnake.satin.api.event.ShaderEffectRenderCallback;
import org.ladysnake.satin.api.managed.ManagedShaderEffect;
import org.ladysnake.satin.api.managed.ShaderEffectManager;

import java.util.Objects;

public class WprClient implements ClientModInitializer {
    private static final ManagedShaderEffect GRAYSCALE =
            ShaderEffectManager.getInstance().manage(Identifier.of("wpr", "shaders/post/grayscale.json"));

    private static final ManagedShaderEffect BW =
            ShaderEffectManager.getInstance().manage(Identifier.of("wpr", "shaders/post/sbw.json"));

    private static final ManagedShaderEffect SAN =
            ShaderEffectManager.getInstance().manage(Identifier.of("wpr", "shaders/post/san.json"));

    @Override
    public void onInitializeClient() {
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
        });

        EntityRendererRegistry.register(ModEntities.UNDYING, UndyingEntityRenderer::new);
    }
}
