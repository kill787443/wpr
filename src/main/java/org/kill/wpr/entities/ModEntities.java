package org.kill.wpr.entities;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModEntities {
    public static final EntityType<UndyingEntity> UNDYING = Registry.register(Registries.ENTITY_TYPE, Identifier.of("wpr", "undying"), EntityType.Builder.create(UndyingEntity::new, SpawnGroup.MISC).dimensions(0.6F, 0.6F).build());
    public static final EntityType<OpticJumpEntity> OPTICJUMP = Registry.register(Registries.ENTITY_TYPE, Identifier.of("wpr", "opticjump"), EntityType.Builder.create(OpticJumpEntity::new, SpawnGroup.MISC).build());
    public static final EntityType<FloralEntity> FLORAL = Registry.register(Registries.ENTITY_TYPE, Identifier.of("wpr", "floral"), EntityType.Builder.create(FloralEntity::new, SpawnGroup.MISC).build());
    public static final EntityType<OpticStalkEntity> OPTICSTALK = Registry.register(Registries.ENTITY_TYPE, Identifier.of("wpr", "opticstalk"), EntityType.Builder.create(OpticStalkEntity::new, SpawnGroup.MISC).build());
    public static final EntityType<UntellingChaseEntity> UNTELLINGCHASE = Registry.register(Registries.ENTITY_TYPE, Identifier.of("wpr", "untellingchase"), EntityType.Builder.create(UntellingChaseEntity::new, SpawnGroup.MISC).build());
    public static final EntityType<UnraveledEntity> UNRAVELED = Registry.register(Registries.ENTITY_TYPE, Identifier.of("wpr", "unraveled"), EntityType.Builder.create(UnraveledEntity::new, SpawnGroup.MISC).build());

    static {
        FabricDefaultAttributeRegistry.register(UNDYING, UndyingEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(OPTICJUMP, OpticJumpEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(FLORAL, FloralEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(OPTICSTALK, OpticStalkEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(UNTELLINGCHASE, UntellingChaseEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(UNRAVELED, UnraveledEntity.createAttributes());
    }

    public static void init() {}
}
