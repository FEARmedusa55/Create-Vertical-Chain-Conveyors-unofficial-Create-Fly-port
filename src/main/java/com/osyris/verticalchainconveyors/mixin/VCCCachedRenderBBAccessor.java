package com.osyris.verticalchainconveyors.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import com.zurrtum.create.foundation.blockEntity.CachedRenderBBBlockEntity;

@Mixin(CachedRenderBBBlockEntity.class)
public interface VCCCachedRenderBBAccessor {
    @Invoker("invalidateRenderBoundingBox")
    void vcc_invalidateRenderBoundingBox();
}
