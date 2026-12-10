package com.gnce.xp.grinder;

import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.MenuType;

public class ModScreenHandlers {
    public static final MenuType<TrashCanScreenHandler> TRASH_CAN_MENU = Registry.register(
            BuiltInRegistries.MENU,
            Identifier.fromNamespaceAndPath("xpgrinder", "xp_trash_can_menu"),
            new ExtendedMenuType<>(TrashCanScreenHandler::new, BlockPos.STREAM_CODEC)
    );

    public static void registerScreenHandlers() {
    }
}