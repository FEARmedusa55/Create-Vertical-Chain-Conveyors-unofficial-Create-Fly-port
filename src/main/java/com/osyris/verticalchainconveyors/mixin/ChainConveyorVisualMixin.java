package com.osyris.verticalchainconveyors.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.osyris.verticalchainconveyors.VCCFacing;
import com.osyris.verticalchainconveyors.client.VCCOrientation;
import com.zurrtum.create.client.content.kinetics.base.SingleAxisRotatingVisual;
import com.zurrtum.create.client.content.kinetics.chainConveyor.ChainConveyorVisual;
import com.zurrtum.create.client.flywheel.api.model.Model;
import com.zurrtum.create.client.flywheel.api.visualization.VisualizationContext;
import com.zurrtum.create.client.flywheel.lib.instance.TransformedInstance;
import com.zurrtum.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

@Mixin(ChainConveyorVisual.class)
public abstract class ChainConveyorVisualMixin extends SingleAxisRotatingVisual<ChainConveyorBlockEntity> {

    @Shadow @Final private List<TransformedInstance> guards;

    private ChainConveyorVisualMixin(VisualizationContext context, ChainConveyorBlockEntity be, float partialTick,
            Model model) {
        super(context, be, partialTick, model);
    }

    /** Create reads the stats without preparing them, which fails on a freshly loaded conveyor. */
    @Inject(method = "setupGuards", at = @At("HEAD"))
    private void vccPrepareStats(CallbackInfo ci) {
        blockEntity.prepareStats();
    }

    @Inject(method = "setupGuards", at = @At("TAIL"))
    private void vccOrient(CallbackInfo ci) {
        Direction facing = VCCFacing.of(blockState);
        if (facing == Direction.DOWN)
            return;

        rotatingModel.rotation.set(VCCOrientation.shaft(facing));
        rotatingModel.setChanged();

        int index = 0;
        BlockPos visualPos = getVisualPosition();
        for (BlockPos connection : blockEntity.connections) {
            if (blockEntity.connectionStats.get(connection) == null)
                continue;
            if (index >= guards.size())
                break;
            TransformedInstance guard = guards.get(index++);
            guard.setIdentityTransform()
                    .translate(visualPos)
                    .center()
                    .rotate(VCCOrientation.guard(facing, connection))
                    .uncenter();
            guard.setChanged();
        }
    }
}
