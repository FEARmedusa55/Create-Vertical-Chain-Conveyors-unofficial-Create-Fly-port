package com.osyris.verticalchainconveyors.mixin;

import java.util.ArrayList;
import java.util.List;

import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.blaze3d.vertex.PoseStack;
import com.osyris.verticalchainconveyors.VCCFacing;
import com.osyris.verticalchainconveyors.client.VCCOrientation;
import com.osyris.verticalchainconveyors.client.VCCRenderStateData;
import com.zurrtum.create.client.content.kinetics.chainConveyor.ChainConveyorRenderer;
import com.zurrtum.create.client.content.kinetics.chainConveyor.ChainConveyorRenderer.BoxRenderState;
import com.zurrtum.create.client.content.kinetics.chainConveyor.ChainConveyorRenderer.ChainConveyorRenderState;
import com.zurrtum.create.client.content.kinetics.chainConveyor.ChainConveyorRenderer.ChainRenderState;
import com.zurrtum.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * Turns the shaft and chain guides of ceiling and wall conveyors. The chains and
 * packages follow the connection stats and need no change.
 */
@Mixin(ChainConveyorRenderer.class)
public abstract class ChainConveyorRendererMixin {

    @Inject(method = "extractRenderState(Lcom/zurrtum/create/content/kinetics/chainConveyor/ChainConveyorBlockEntity;"
            + "Lcom/zurrtum/create/client/content/kinetics/chainConveyor/ChainConveyorRenderer$ChainConveyorRenderState;"
            + "FLnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V",
            at = @At("TAIL"))
    private void vccExtract(ChainConveyorBlockEntity be, ChainConveyorRenderState state, float tickProgress,
            Vec3 cameraPos, CrumblingOverlay crumblingOverlay, CallbackInfo ci) {
        VCCRenderStateData data = (VCCRenderStateData) state;
        Direction facing = VCCFacing.of(be.getBlockState());
        List<Quaternionf> guards = null;
        if (facing != Direction.DOWN && state.guard != null) {
            guards = new ArrayList<>();
            // same order and filter as the chains list
            for (BlockPos connection : be.connections)
                if (be.connectionStats.get(connection) != null)
                    guards.add(VCCOrientation.guard(facing, connection));
        }
        data.vccSet(facing, guards);
    }

    @Inject(method = "submit(Lcom/zurrtum/create/client/content/kinetics/chainConveyor/ChainConveyorRenderer$ChainConveyorRenderState;"
            + "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;"
            + "Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At("HEAD"), cancellable = true)
    private void vccSubmit(ChainConveyorRenderState state, PoseStack matrices, SubmitNodeCollector queue,
            CameraRenderState camera, CallbackInfo ci) {
        VCCRenderStateData data = (VCCRenderStateData) state;
        Direction facing = data.vccFacing();
        if (facing == null || facing == Direction.DOWN)
            return;

        if (state.model != null) {
            matrices.pushPose();
            if (state.angle != 0)
                matrices.rotateCentered(state.axis, Mth.DEG_TO_RAD * state.angle);
            vccRotateCentered(matrices, VCCOrientation.shaft(facing));
            state.model.submit(matrices, queue);
            matrices.popPose();
        }
        if (state.chains != null) {
            List<Quaternionf> guards = data.vccGuards();
            for (int i = 0; i < state.chains.size(); i++) {
                ChainRenderState chain = state.chains.get(i);
                chain.submit(matrices, state.chain, queue);
                if (state.guard != null && guards != null && i < guards.size()) {
                    matrices.pushPose();
                    vccRotateCentered(matrices, guards.get(i));
                    state.guard.submit(matrices, queue);
                    matrices.popPose();
                }
            }
        }
        if (state.boxes != null)
            for (BoxRenderState box : state.boxes)
                box.submit(matrices, queue);
        ci.cancel();
    }

    @Unique
    private static void vccRotateCentered(PoseStack matrices, Quaternionf rotation) {
        matrices.translate(0.5f, 0.5f, 0.5f);
        matrices.rotate(rotation);
        matrices.translate(-0.5f, -0.5f, -0.5f);
    }
}
