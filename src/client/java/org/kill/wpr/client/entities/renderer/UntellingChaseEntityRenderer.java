package org.kill.wpr.client.entities.renderer;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.kill.wpr.client.entities.models.UntellingChaseEntityModel;
import org.kill.wpr.entities.UntellingChaseEntity;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.BlockAndItemGeoLayer;

public class UntellingChaseEntityRenderer extends GeoEntityRenderer<UntellingChaseEntity> {
    public UntellingChaseEntityRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new UntellingChaseEntityModel());
        addRenderLayer(new BlockAndItemGeoLayer<UntellingChaseEntity>(this,
                (bone, entity) -> bone.getName().equals("sword")
                        ? new ItemStack(Items.DIAMOND_SWORD) : null,
                (bone, entity) -> null) {
            @Override
            protected ModelTransformationMode getTransformTypeForStack(GeoBone bone, ItemStack stack, UntellingChaseEntity entity) {
                return ModelTransformationMode.THIRD_PERSON_RIGHT_HAND;
            }
        });
    }
}