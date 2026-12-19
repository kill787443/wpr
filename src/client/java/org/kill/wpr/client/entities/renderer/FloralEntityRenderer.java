package org.kill.wpr.client.entities.renderer;

import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.util.Identifier;
import org.kill.wpr.entities.FloralEntity;
import org.kill.wpr.entities.OpticJumpEntity;

public class FloralEntityRenderer extends BipedEntityRenderer<FloralEntity, PlayerEntityModel<FloralEntity>> {
    private static final Identifier TEXTURE = Identifier.of("wpr", "textures/entity/floral.png");

    public FloralEntityRenderer(EntityRendererFactory.Context context) {
        super(context, new PlayerEntityModel<>(context.getPart(EntityModelLayers.PLAYER), false), 0.5F);
    }

    @Override
    public Identifier getTexture(FloralEntity entity) {
        return TEXTURE;
    }
}

