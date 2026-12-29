package org.kill.wpr.blocks;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.kill.wpr.worldgen.ModDimensions;

public class ModBlocks {
    public static final Block OVERWORLDTP;
    public static final Block NOSTALGIATP;
    public static final Block MINESHAFTTP;
    public static final Block RAISEDTP;
    public static final Block INFESTEDTP;
    public static final Block GARDENTP;
    public static final Block FORESTTP;
    public static final Block TIMETP;
    public static final Block THREADTP;
    public static final Block REALIZATIONTP;
    public static final Block SHATTEREDTP;
    public static final Block BEAUTIFULTP;
    public static final Block FAKEPORTALSOLID;
    public static final Block FAKEPORTAL;
    public static final Block JUMPMARKER;
    public static final Block PREJUMPMARKER;
    public static final Block ODDITYTP;
    public static final Block OPERATIONSTP;
    public static final Block PLAINSGLASS;
    public static final Block FAKECOBBLE;
    public static final Block MONUMENTTP;
    public static final BlockEntityType<PlainsGlassBlockEntity> PLAINS_GLASS_BE;

    static {
        OVERWORLDTP = register("overworldtp", TPBlock.create().onEnter(World.OVERWORLD).build());
        Registry.register(Registries.ITEM, Identifier.of("wpr", "overworldtp"), new BlockItem(OVERWORLDTP, new Item.Settings()));

        NOSTALGIATP = register("nostalgiatp", TPBlock.create().onEnter(ModDimensions.NOSTALGIA).build());
        Registry.register(Registries.ITEM, Identifier.of("wpr", "nostalgiatp"), new BlockItem(NOSTALGIATP, new Item.Settings()));

        MINESHAFTTP = register("mineshafttp", TPBlock.create().onEnter(ModDimensions.MINESHAFT).build());
        Registry.register(Registries.ITEM, Identifier.of("wpr", "mineshafttp"), new BlockItem(MINESHAFTTP, new Item.Settings()));

        RAISEDTP = register("raisedtp", TPBlock.create().onEnter(ModDimensions.RAISED).build());
        Registry.register(Registries.ITEM, Identifier.of("wpr", "raisedtp"), new BlockItem(RAISEDTP, new Item.Settings()));

        INFESTEDTP = register("infestedtp", TPBlock.create().onEnter(ModDimensions.INFESTED).build());
        Registry.register(Registries.ITEM, Identifier.of("wpr", "infestedtp"), new BlockItem(INFESTEDTP, new Item.Settings()));

        GARDENTP = register("gardentp", TPBlock.create().onEnter(ModDimensions.GARDEN).build());
        Registry.register(Registries.ITEM, Identifier.of("wpr", "gardentp"), new BlockItem(GARDENTP, new Item.Settings()));

        FORESTTP = register("foresttp", TPBlock.create().onEnter(ModDimensions.FOREST).build());
        Registry.register(Registries.ITEM, Identifier.of("wpr", "foresttp"), new BlockItem(FORESTTP, new Item.Settings()));

        THREADTP = register("threadtp", TPBlock.create().onEnter(ModDimensions.THREAD).build());
        Registry.register(Registries.ITEM, Identifier.of("wpr", "threadtp"), new BlockItem(THREADTP, new Item.Settings()));

        TIMETP = register("timetp", TPBlock.create().onEnter(ModDimensions.TIME).build());
        Registry.register(Registries.ITEM, Identifier.of("wpr", "timetp"), new BlockItem(TIMETP, new Item.Settings()));

        REALIZATIONTP = register("realizationtp", TPBlock.create().onEnter(ModDimensions.REALIZATION).build());
        Registry.register(Registries.ITEM, Identifier.of("wpr", "realizationtp"), new BlockItem(REALIZATIONTP, new Item.Settings()));

        SHATTEREDTP = register("shatteredtp", TPBlock.create().onEnter(ModDimensions.SHATTERED).build());
        Registry.register(Registries.ITEM, Identifier.of("wpr", "shatteredtp"), new BlockItem(SHATTEREDTP, new Item.Settings()));

        FAKEPORTALSOLID = register("fakeportalsolid", new Block(AbstractBlock.Settings.create()
                .mapColor(MapColor.WHITE)
                .strength(-1.0F, 3600000.0F)
                .dropsNothing()
                .allowsSpawning(Blocks::never)
                .luminance(state -> 15)));
        Registry.register(Registries.ITEM, Identifier.of("wpr", "fakeportalsolid"), new BlockItem(FAKEPORTALSOLID, new Item.Settings()));

        FAKEPORTAL = register("fakeportal", new Block(AbstractBlock.Settings.create()
                .mapColor(MapColor.WHITE)
                .strength(-1.0F, 3600000.0F)
                .dropsNothing()
                .noCollision()
                .allowsSpawning(Blocks::never)
                .luminance(state -> 15)));
        Registry.register(Registries.ITEM, Identifier.of("wpr", "fakeportal"), new BlockItem(FAKEPORTAL, new Item.Settings()));

        FAKECOBBLE = register("fakecobble", FakeBlock.create().build());
        Registry.register(Registries.ITEM, Identifier.of("wpr", "fakecobble"), new BlockItem(FAKECOBBLE, new Item.Settings()));

        JUMPMARKER = register("jumpmarker", MarkerBlock.create().build());
        Registry.register(Registries.ITEM, Identifier.of("wpr", "jumpmarker"), new BlockItem(JUMPMARKER, new Item.Settings()));

        PREJUMPMARKER = register("prejumpmarker", MarkerBlock.create().build());
        Registry.register(Registries.ITEM, Identifier.of("wpr", "prejumpmarker"), new BlockItem(PREJUMPMARKER, new Item.Settings()));

        BEAUTIFULTP = register("beautifultp", TPBlock.create().onEnter(ModDimensions.BEAUTIFUL).build());
        Registry.register(Registries.ITEM, Identifier.of("wpr", "beautifultp"), new BlockItem(BEAUTIFULTP, new Item.Settings()));

        ODDITYTP = register("odditytp", TPBlock.create().onEnter(ModDimensions.ODDITY).build());
        Registry.register(Registries.ITEM, Identifier.of("wpr", "odditytp"), new BlockItem(ODDITYTP, new Item.Settings()));

        OPERATIONSTP = register("operationstp", TPBlock.create().onEnter(ModDimensions.OPERATIONS).build());
        Registry.register(Registries.ITEM, Identifier.of("wpr", "operationstp"), new BlockItem(OPERATIONSTP, new Item.Settings()));

        MONUMENTTP = register("monumenttp", TPBlock.create().onEnter(ModDimensions.MONUMENT).build());
        Registry.register(Registries.ITEM, Identifier.of("wpr", "monumenttp"), new BlockItem(MONUMENTTP, new Item.Settings()));

        PLAINSGLASS = register("plainsglass", new PlainsGlassBlock(AbstractBlock.Settings.create().nonOpaque().strength(-1, 3600000).luminance(state -> 15)));
        Registry.register(Registries.ITEM, Identifier.of("wpr", "plainsglass"), new BlockItem(PLAINSGLASS, new Item.Settings()));
        PLAINS_GLASS_BE = Registry.register(Registries.BLOCK_ENTITY_TYPE, Identifier.of("wpr", "plainsglass"), FabricBlockEntityTypeBuilder.create(PlainsGlassBlockEntity::new, PLAINSGLASS).build());

    }

    public static void init() {
    }

    private static Block register(String name, Block block) {
        Registry.register(Registries.BLOCK, Identifier.of("wpr", name), block);
        return block;
    }
}