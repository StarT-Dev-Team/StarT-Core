package com.startechnology.start_core.mixin.compat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.startechnology.start_core.integration.sgjourney.StargateDHDPairing;
import net.povstalec.sgjourney.api.dhd.DHD;
import net.povstalec.sgjourney.api.stargate.DHDControlledStargate;
import net.povstalec.sgjourney.common.block_entities.stargate.AbstractStargateEntity;
import net.povstalec.sgjourney.common.misc.AutoCache;
import net.povstalec.sgjourney.common.misc.LocatorHelper;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

@Pseudo
@Mixin(value = AbstractStargateEntity.class, remap = false)
public abstract class AbstractStargateEntityMixin {

    @Shadow
    protected long dhdSearchDistance;

    @WrapOperation(method = "setupAutoCache",
                   at = @At(value = "INVOKE",
                            target = "Lnet/povstalec/sgjourney/common/misc/AutoCache$Controller;setRevalidate(Ljava/util/function/BooleanSupplier;)V"),
                   remap = false)
    private void start_core$keepMatchingDHD(AutoCache.Controller<DHD, DHDControlledStargate> cache,
                                            BooleanSupplier revalidate, Operation<Void> original) {
        original.call(cache, (BooleanSupplier) () -> cache.getCached() != null &&
                StargateDHDPairing.matches(cache.getCached(), cache.receiver) && revalidate.getAsBoolean());
    }

    @WrapOperation(method = "setupAutoCache",
                   at = @At(value = "INVOKE",
                            target = "Lnet/povstalec/sgjourney/common/misc/AutoCache$Controller;setFetch(Ljava/util/function/Supplier;)V"),
                   remap = false)
    private void start_core$findMatchingDHD(AutoCache.Controller<DHD, DHDControlledStargate> cache,
                                            Supplier<DHD> fetch, Operation<Void> original) {
        BlockEntity stargate = (BlockEntity) (Object) this;
        Level level = stargate.getLevel();

        if (level == null || level.isClientSide()) {
            original.call(cache, fetch);
            return;
        }

        original.call(cache, (Supplier<DHD>) () -> LocatorHelper.getNearestCapability(DHD.DHD_CAPABILITY, level,
                stargate.getBlockPos(), dhdSearchDistance, dhd -> !dhd.receiverCache().isCached() &&
                        StargateDHDPairing.matches(dhd, cache.receiver)));
    }
}
