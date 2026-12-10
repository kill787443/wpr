package org.kill.wpr.client.entities.renderer;

import net.minecraft.client.render.entity.EntityRendererFactory;
import org.kill.wpr.client.entities.models.UndyingEntityModel;
import org.kill.wpr.entities.UndyingEntity;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class UndyingEntityRenderer extends GeoEntityRenderer<UndyingEntity> {
    public UndyingEntityRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new UndyingEntityModel());
    }
}