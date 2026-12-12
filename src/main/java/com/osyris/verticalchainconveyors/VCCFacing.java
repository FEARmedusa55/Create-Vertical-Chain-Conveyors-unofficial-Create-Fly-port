package com.osyris.verticalchainconveyors;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public final class VCCFacing {
    private VCCFacing() {}

    /** The mounting direction; DOWN (floor) for anything without one. */
    public static Direction of(BlockState state) {
        return state.hasProperty(BlockStateProperties.FACING)
                ? state.getValue(BlockStateProperties.FACING)
                : Direction.DOWN;
    }
}
