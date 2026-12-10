package com.gnce.xp.grinder;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public class ModBlocks {
    public static final Identifier TRASH_CAN_ID = Identifier.fromNamespaceAndPath("xpgrinder", "xp_trash_can");
    public static final ResourceKey<Block> TRASH_CAN_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, TRASH_CAN_ID);
    public static final ResourceKey<Item> TRASH_CAN_ITEM_KEY = ResourceKey.create(Registries.ITEM, TRASH_CAN_ID);

    public static final Block XP_TRASH_CAN = Registry.register(
            BuiltInRegistries.BLOCK,
            TRASH_CAN_BLOCK_KEY,
            new TrashCanBlock(BlockBehaviour.Properties.of()
                    .setId(TRASH_CAN_BLOCK_KEY)
                    .mapColor(MapColor.METAL)
                    .strength(2.5f)
                    .sound(SoundType.METAL)
                    .noOcclusion())
    );

    public static final Item XP_TRASH_CAN_ITEM = Registry.register(
            BuiltInRegistries.ITEM,
            TRASH_CAN_ITEM_KEY,
            new BlockItem(XP_TRASH_CAN, new Item.Properties().setId(TRASH_CAN_ITEM_KEY).useBlockDescriptionPrefix())
    );

    public static void registerModBlocks() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(entries -> {
            entries.accept(XP_TRASH_CAN_ITEM);
        });
    }
}