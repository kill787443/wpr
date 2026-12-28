package org.kill.wpr.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import org.kill.wpr.client.entities.renderer.*;
import org.kill.wpr.client.glfwtools.GlfwToolsCommand;
import org.kill.wpr.client.glfwtools.WindowEffects;
import org.kill.wpr.client.shaders.ShaderSwitcher;
import org.kill.wpr.client.xaero.XaeroCompat;
import org.kill.wpr.commands.SanityCommand;
import org.kill.wpr.entities.ModEntities;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.render.RenderLayer;
import org.kill.wpr.blocks.ModBlocks;
import org.kill.wpr.client.blocks.PlainsGlassRenderer;

import static net.minecraft.server.command.CommandManager.literal;

public class WprClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (MinecraftClient.getInstance().player == null) {return;}
            XaeroCompat.tick(MinecraftClient.getInstance().player);
        });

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
    }
}
