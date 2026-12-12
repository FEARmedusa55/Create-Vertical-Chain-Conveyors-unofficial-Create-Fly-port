package com.osyris.verticalchainconveyors.client;

import com.osyris.verticalchainconveyors.VCCConfig;
import com.osyris.verticalchainconveyors.VCCConfigPayload;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class VerticalChainConveyorsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(VCCConfigPayload.TYPE,
                (payload, context) -> VCCConfig.setServerValue(payload.allowSteepMixedAxisConnections()));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> VCCConfig.setServerValue(null));
    }
}
