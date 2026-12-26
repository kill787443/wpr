package org.kill.wpr.client.entities.models;

import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.kill.wpr.entities.UndyingEntity;
import org.kill.wpr.entities.UnraveledEntity;
import org.kill.wpr.entities.UntellingChaseEntity;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;

public class UntellingChaseEntityModel extends GeoModel<UntellingChaseEntity> {

    @Override
    public Identifier getModelResource(UntellingChaseEntity animatable) {
        return Identifier.of("wpr", "geo/untelling.geo.json");
    }

    @Override
    public Identifier getTextureResource(UntellingChaseEntity animatable) {
        return Identifier.of("wpr", "textures/entity/deadknight_2.png");
    }

    @Override
    public Identifier getAnimationResource(UntellingChaseEntity animatable) {
        return Identifier.of("wpr", "animations/untelling.animation.json");
    }

    @Override
    public void setCustomAnimations(UntellingChaseEntity animatable, long instanceId,
                                    AnimationState<UntellingChaseEntity> animationState) {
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