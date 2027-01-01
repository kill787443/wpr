package org.kill.wpr.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;
import org.kill.wpr.blocks.ModBlocks;
import org.kill.wpr.client.blocks.PlainsGlassRenderer;
import org.kill.wpr.client.entities.renderer.*;
import org.kill.wpr.client.glfwtools.GlfwToolsCommand;
import org.kill.wpr.client.glfwtools.WindowEffects;
import org.kill.wpr.client.loaders.Distance;
import org.kill.wpr.client.loaders.DistanceLoader;
import org.kill.wpr.client.shaders.ShaderSwitcher;
import org.kill.wpr.client.xaero.XaeroCompat;
import org.kill.wpr.entities.ModEntities;
import org.kill.wpr.loaders.Destination;
import org.kill.wpr.loaders.DestinationLoader;
import org.kill.wpr.network.payloads.WindowEffectsPayload;

import java.util.List;
import java.util.Optional;


public class WprClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.UNDYING, UndyingEntityRenderer::new);
        EntityRendererRegistry.register(ModEntities.OPTICJUMP, OpticJumpEntityRenderer::new);
        EntityRendererRegistry.register(ModEntities.FLORAL, FloralEntityRenderer::new);
        EntityRendererRegistry.register(ModEntities.OPTICSTALK, OpticStalkEntityRenderer::new);
        EntityRendererRegistry.register(ModEntities.UNTELLINGCHASE, UntellingChaseEntityRenderer::new);
        EntityRendererRegistry.register(ModEntities.UNRAVELED, UnraveledEntityRenderer::new);

        ShaderSwitcher.register();
        PlainsGlassRenderer.registerShader();
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.PLAINSGLASS, RenderLayer.getCutout());
        BlockEntityRendererFactories.register(ModBlocks.PLAINS_GLASS_BE, ctx -> new PlainsGlassRenderer());

        ClientTickEvents.END_CLIENT_TICK.register(client -> WindowEffects.tick());

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(GlfwToolsCommand.branch()));

        ClientPlayNetworking.registerGlobalReceiver(WindowEffectsPayload.ID, (payload, context) -> {
            switch (payload.type()) {
                case "shake" -> WindowEffects.shake(payload.a(), payload.intensity(), payload.flag(), payload.b());
                case "resize" -> WindowEffects.resize(payload.a(), payload.b());
                case "moveby" -> WindowEffects.moveBy(payload.a(), payload.b());
                case "move" -> WindowEffects.move(payload.a(), payload.b());
                case "setfs" -> WindowEffects.setFullscreen(payload.flag());
                case "setmx" -> WindowEffects.setMaximized(payload.flag());
                case "restore" -> WindowEffects.restore();
                case "lag" -> {
                    try {
                        Thread.sleep(payload.a());
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        });

        ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES).registerReloadListener(new DistanceLoader());

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (MinecraftClient.getInstance().player == null) {
                return;
            }

            XaeroCompat.tick(MinecraftClient.getInstance().player);

            Optional<Distance> render = DistanceLoader.DISTANCES.stream()
                    .filter(d -> d.dimension().equals(MinecraftClient.getInstance().player.clientWorld.getRegistryKey().getValue()))
                    .findFirst();


            if (render.isEmpty()) return;

            if (render.get().distance() != MinecraftClient.getInstance().options.getViewDistance().getValue()) {MinecraftClient.getInstance().options.getViewDistance().setValue(render.get().distance());}
        });

    }
}
