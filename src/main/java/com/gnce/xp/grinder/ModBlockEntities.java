package com.gnce.xp.grinder;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class ModBlockEntities {
    public static final BlockEntityType<TrashCanBlockEntity> TRASH_CAN_BLOCK_ENTITY = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            Identifier.fromNamespaceAndPath("xpgrinder", "xp_trash_can_entity"),
            FabricBlockEntityTypeBuilder.create(TrashCanBlockEntity::new, ModBlocks.XP_TRASH_CAN).build()
    );

    public static void registerBlockEntities() {
    }
}