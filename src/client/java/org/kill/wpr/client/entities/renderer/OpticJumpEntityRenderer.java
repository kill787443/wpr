package org.kill.wpr.client.entities.renderer;

import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.util.Identifier;
import org.kill.wpr.entities.OpticJumpEntity;

public class OpticJumpEntityRenderer extends BipedEntityRenderer<OpticJumpEntity, PlayerEntityModel<OpticJumpEntity>> {
    private static final Identifier TEXTURE = Identifier.of("wpr", "textures/entity/opticnew.png");

    public OpticJumpEntityRenderer(EntityRendererFactory.Context context) {
        super(context, new PlayerEntityModel<>(context.getPart(EntityModelLayers.PLAYER), false), 0.5F);
    }

    @Override
    public Identifier getTexture(OpticJumpEntity entity) {
        return TEXTURE;
    }
}

