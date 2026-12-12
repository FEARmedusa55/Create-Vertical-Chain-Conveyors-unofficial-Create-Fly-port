package com.osyris.verticalchainconveyors.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.osyris.verticalchainconveyors.VCCChainConveyorMath;
import com.osyris.verticalchainconveyors.VCCConfig;
import com.zurrtum.create.AllHandle;
import com.zurrtum.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;
import com.zurrtum.create.infrastructure.packet.c2s.ChainConveyorConnectionPacket;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

@Mixin(AllHandle.class)
public abstract class AllHandleMixin {

    /**
     * Create performs placement validation on the client before sending this
     * packet. Repeat the geometry policy here so the server's config remains
     * authoritative for mismatched or modified clients. Injected after the
     * hand-over to the server thread.
     */
    @Inject(method = "onChainConveyorConnection", cancellable = true, at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/network/PacketProcessor;)V"))
    private static void vccEnforceConnectionPolicy(ServerGamePacketListenerImpl listener,
            ChainConveyorConnectionPacket packet, CallbackInfo ci) {
        if (!packet.connect())
            return;

        ServerLevel level = listener.player.level();
        BlockPos sourcePos = packet.pos();
        BlockPos targetPos = packet.targetPos();
        if (!level.isLoaded(sourcePos) || !level.isLoaded(targetPos))
            return;
        if (!(level.getBlockEntity(sourcePos) instanceof ChainConveyorBlockEntity source)
                || !(level.getBlockEntity(targetPos) instanceof ChainConveyorBlockEntity target))
            return;

        BlockState sourceState = source.getBlockState();
        BlockState targetState = target.getBlockState();
        if (!sourceState.hasProperty(BlockStateProperties.FACING)
                || !targetState.hasProperty(BlockStateProperties.FACING))
            return;

        Direction sourceFacing = sourceState.getValue(BlockStateProperties.FACING);
        Direction targetFacing = targetState.getValue(BlockStateProperties.FACING);
        VCCChainConveyorMath.ConnectionValidation validation =
                VCCChainConveyorMath.connectionValidation(
                        targetPos.subtract(sourcePos), sourceFacing, targetFacing);

        if (validation.axiallyInvalid()
                || VCCChainConveyorMath.tooSteepUnderPolicy(validation,
                        sourceFacing, targetFacing,
                        VCCConfig.allowSteepMixedAxisConnectionsOnServer()))
            ci.cancel();
    }
}
