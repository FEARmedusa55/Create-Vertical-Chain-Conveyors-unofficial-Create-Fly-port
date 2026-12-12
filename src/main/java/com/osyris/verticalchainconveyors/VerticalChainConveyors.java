package com.osyris.verticalchainconveyors;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.Identifier;

public class VerticalChainConveyors implements ModInitializer {

    public static final String MOD_ID = "verticalchainconveyors";
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final boolean DEBUG_ROUTING =
            Boolean.getBoolean(MOD_ID + ".debugRouting");

    @Override
    public void onInitialize() {
        VCCConfig.load();

        PayloadTypeRegistry.clientboundPlay().register(VCCConfigPayload.TYPE, VCCConfigPayload.CODEC);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (ServerPlayNetworking.canSend(handler, VCCConfigPayload.TYPE))
                sender.sendPacket(new VCCConfigPayload(VCCConfig.allowSteepMixedAxisConnectionsOnServer()));
        });
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static void debugRouting(String message, Object... args) {
        if (DEBUG_ROUTING)
            LOGGER.info("[VCC routing] " + message, args);
    }
}
