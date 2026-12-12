package com.osyris.verticalchainconveyors.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.osyris.verticalchainconveyors.VCCFacing;
import com.osyris.verticalchainconveyors.client.VCCChainConveyorBBFacing;
import com.zurrtum.create.client.content.kinetics.chainConveyor.ChainConveyorClientBehaviour;
import com.zurrtum.create.client.content.kinetics.chainConveyor.ChainConveyorInteractionHandler;
import com.zurrtum.create.client.content.kinetics.chainConveyor.ChainConveyorShape;
import com.zurrtum.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;
import com.zurrtum.create.content.kinetics.chainConveyor.ChainConveyorBehaviour;

import net.minecraft.core.Direction;

/** Tells each wheel's selection shape which way the conveyor is mounted. */
@Mixin(ChainConveyorClientBehaviour.class)
public abstract class ChainConveyorClientBehaviourMixin extends ChainConveyorBehaviour {

    private ChainConveyorClientBehaviourMixin(ChainConveyorBlockEntity be) {
        super(be);
    }

    @Inject(method = "updateChainShapes", at = @At("TAIL"))
    private void vccSetShapeFacing(CallbackInfo ci) {
        List<ChainConveyorShape> shapes = ChainConveyorInteractionHandler.loadedChains
                .get(blockEntity.getLevel()).getIfPresent(blockEntity.getBlockPos());
        if (shapes == null)
            return;

        Direction facing = VCCFacing.of(blockEntity.getBlockState());
        for (ChainConveyorShape shape : shapes)
            if (shape instanceof ChainConveyorShape.ChainConveyorBB)
                ((VCCChainConveyorBBFacing) shape).vccSetFacing(facing);
    }
}
