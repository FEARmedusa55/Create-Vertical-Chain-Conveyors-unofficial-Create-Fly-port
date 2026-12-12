package com.osyris.verticalchainconveyors.client;

import com.zurrtum.create.client.flywheel.api.visualization.VisualizationManager;
import com.zurrtum.create.client.flywheel.lib.visualization.VisualizationHelper;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Client-only work called from the shared block entity mixin. */
public final class VCCClientHooks {
    private VCCClientHooks() {}

    public static void refreshVisuals(BlockEntity blockEntity, Level level) {
        if (VisualizationManager.supportsVisualization(level)) {
            VisualizationHelper.tryAddBlockEntity(blockEntity);
            VisualizationHelper.queueUpdate(blockEntity);
        }

        BlockState state = blockEntity.getBlockState();
        level.sendBlockUpdated(blockEntity.getBlockPos(), state, state, Block.UPDATE_CLIENTS);
    }
}
