package org.kill.wpr.blocks;

import net.minecraft.block.*;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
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

    public static void init() {}

    private static Block register(String name, Block block) {
        Registry.register(Registries.BLOCK, Identifier.of("wpr", name), block);
        return block;
    }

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
    }

}
