package org.kill.wpr.entities;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModEntities {
    public static final EntityType<UndyingEntity> UNDYING = Registry.register(Registries.ENTITY_TYPE, Identifier.of("wpr", "undying"), EntityType.Builder.create(UndyingEntity::new, SpawnGroup.MISC).build());

    static {
        FabricDefaultAttributeRegistry.register(UNDYING, UndyingEntity.createAttributes());
    }

    public static void init() {}
}
