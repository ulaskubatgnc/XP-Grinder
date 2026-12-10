package com.gnce.xp.grinder;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class XPGrinder implements ModInitializer {
    public static final String MOD_ID = "xpgrinder";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModBlocks.registerModBlocks();
        ModBlockEntities.registerBlockEntities();
        ModScreenHandlers.registerScreenHandlers();

        PayloadTypeRegistry.serverboundPlay().register(ConvertTrashPayload.TYPE, ConvertTrashPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(ConvertTrashPayload.TYPE, (payload, context) -> {
            context.server().execute(() -> {
                ServerPlayer player = context.player();
                ServerLevel level = player.level();
                BlockPos pos = payload.pos();

                if (level.mayInteract(player, pos) && player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0) {
                    if (level.getBlockEntity(pos) instanceof TrashCanBlockEntity trashCan) {
                        trashCan.convertItemsToXp(player);
                    }
                }
            });
        });

        LOGGER.info("XP Grinder modu basariyla yuklendi!");
    }
}