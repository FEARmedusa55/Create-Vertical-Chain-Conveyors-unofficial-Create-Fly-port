package com.osyris.verticalchainconveyors.mixin;

import java.util.List;

import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.osyris.verticalchainconveyors.client.VCCRenderStateData;
import com.zurrtum.create.client.content.kinetics.chainConveyor.ChainConveyorRenderer;

import net.minecraft.core.Direction;

@Mixin(ChainConveyorRenderer.ChainConveyorRenderState.class)
public abstract class ChainConveyorRenderStateMixin implements VCCRenderStateData {
    @Unique private Direction vcc_facing;
    @Unique private List<Quaternionf> vcc_guards;

    @Override
    public void vccSet(Direction facing, @Nullable List<Quaternionf> guards) {
        vcc_facing = facing;
        vcc_guards = guards;
    }

    @Override
    public Direction vccFacing() {
        return vcc_facing;
    }

    @Override
    public List<Quaternionf> vccGuards() {
        return vcc_guards;
    }
}
