package org.kill.wpr.client.entities.models;

import net.minecraft.util.Identifier;
import org.kill.wpr.entities.UndyingEntity;
import software.bernie.geckolib.model.GeoModel;

public class UndyingEntityModel extends GeoModel<UndyingEntity> {

    @Override
    public Identifier getModelResource(UndyingEntity animatable) {
        return Identifier.of("wpr", "geo/undying.geo.json");
    }

    @Override
    public Identifier getTextureResource(UndyingEntity animatable) {
        return Identifier.of("wpr", "textures/entity/undying_0.png");
    }

    @Override
    public Identifier getAnimationResource(UndyingEntity animatable) {
        return Identifier.of("wpr", "animations/undying.animation.json");
    }
}