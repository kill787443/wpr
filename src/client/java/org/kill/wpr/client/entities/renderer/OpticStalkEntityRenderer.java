package org.kill.wpr.client.entities.renderer;

import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.util.Identifier;
import org.kill.wpr.entities.OpticJumpEntity;
import org.kill.wpr.entities.OpticStalkEntity;

public class OpticStalkEntityRenderer extends BipedEntityRenderer<OpticStalkEntity, PlayerEntityModel<OpticStalkEntity>> {
    private static final Identifier TEXTURE = Identifier.of("wpr", "textures/entity/opticnew.png");

    public OpticStalkEntityRenderer(EntityRendererFactory.Context context) {
        super(context, new PlayerEntityModel<>(context.getPart(EntityModelLayers.PLAYER), false), 0.5F);
    }

    @Override
    public Identifier getTexture(OpticStalkEntity entity) {
        return TEXTURE;
    }
}

