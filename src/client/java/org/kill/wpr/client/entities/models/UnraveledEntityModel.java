package org.kill.wpr.client.entities.models;

import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.kill.wpr.entities.UnraveledEntity;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;

public class UnraveledEntityModel extends GeoModel<UnraveledEntity> {

    @Override
    public Identifier getModelResource(UnraveledEntity animatable) {
        return Identifier.of("wpr", "geo/unraveled.geo.json");
    }

    @Override
    public Identifier getTextureResource(UnraveledEntity animatable) {
        return Identifier.of("wpr", "textures/entity/deadeye_25.png");
    }

    @Override
    public Identifier getAnimationResource(UnraveledEntity animatable) {
        return Identifier.of("wpr", "animations/unraveled.animation.json");
    }

    @Override
    public void setCustomAnimations(UnraveledEntity animatable, long instanceId,
                                    AnimationState<UnraveledEntity> animationState) {
        GeoBone head = getAnimationProcessor().getBone("Head");
        GeoBone waist = getAnimationProcessor().getBone("Waist");
        if (head == null || waist == null) return;
        float pitch = -animatable.getPitch() * MathHelper.RADIANS_PER_DEGREE;
        float yaw = -MathHelper.wrapDegrees(animatable.getHeadYaw() - animatable.getBodyYaw())
                * MathHelper.RADIANS_PER_DEGREE;
        head.setRotX(pitch - waist.getRotX());
        head.setRotY(yaw);
    }
}