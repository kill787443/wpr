package org.kill.wpr.blocks;

import net.minecraft.block.*;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public class ModBlocks {
    public static final Block OVERWORLDTP;

    public static void init() {}

    private static Block register(String name, Block block) {
        Registry.register(Registries.BLOCK, Identifier.of("wpr", name), block);
        return block;
    }

    static {
        OVERWORLDTP = register("overworldtp", TPBlock.create().onEnter(World.OVERWORLD).build());
        Registry.register(Registries.ITEM, Identifier.of("wpr", "overworldtp"), new BlockItem(OVERWORLDTP, new Item.Settings()));
    }

}
