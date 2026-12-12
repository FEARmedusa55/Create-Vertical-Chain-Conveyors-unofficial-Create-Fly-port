package com.osyris.verticalchainconveyors.client;

import java.util.List;

import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.Direction;

/** Added to the chain conveyor's render state. */
public interface VCCRenderStateData {
    void vccSet(Direction facing, @Nullable List<Quaternionf> guards);

    @Nullable Direction vccFacing();

    @Nullable List<Quaternionf> vccGuards();
}
