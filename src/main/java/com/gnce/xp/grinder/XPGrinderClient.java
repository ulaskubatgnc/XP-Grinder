package com.gnce.xp.grinder;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screens.MenuScreens;

public class XPGrinderClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        MenuScreens.register(ModScreenHandlers.TRASH_CAN_MENU, TrashCanScreen::new);
    }
}