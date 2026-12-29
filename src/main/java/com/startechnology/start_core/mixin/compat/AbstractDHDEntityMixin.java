package com.startechnology.start_core.mixin.compat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.startechnology.start_core.integration.sgjourney.StargateDHDPairing;
import net.povstalec.sgjourney.api.dhd.DHD;
import net.povstalec.sgjourney.api.stargate.DHDControlledStargate;
import net.povstalec.sgjourney.common.block_entities.dhd.AbstractDHDEntity;
import net.povstalec.sgjourney.common.misc.AutoCache;
import net.povstalec.sgjourney.common.misc.LocatorHelper;
import net.povstalec.sgjourney.common.sgjourney.Address;
import net.povstalec.sgjourney.common.sgjourney.StargateInfo;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

@Pseudo
@Mixin(value = AbstractDHDEntity.class, remap = false)
public abstract class AbstractDHDEntityMixin {

    @Shadow
    protected int maxConnectionDistance;

    @Shadow
    public abstract void setSymbolsFromStargate();

    @Shadow
    public abstract Address.Mutable getAddress();

    @Shadow
    public abstract boolean isCenterButtonEngaged();

    @Shadow
    public abstract StargateInfo.FeedbackMessage encodeSymbol(int symbol);

    @Inject(method = "engageStargate", at = @At("HEAD"), remap = false)
    private void start_core$addPointOfOrigin(CallbackInfoReturnable<StargateInfo.FeedbackMessage> cir) {
        if (isCenterButtonEngaged()) return;

        Address address = getAddress();
        if (!address.hasPointOfOriginOrMaxLength() &&
                address.getLength() >= Address.MIN_DIALED_ADDRESS_LENGTH - 1) {
            encodeSymbol(0);
        }
    }

    @WrapOperation(method = "setupAutoCache",
                   at = @At(value = "INVOKE",
                            target = "Lnet/povstalec/sgjourney/common/misc/AutoCache$Receiver;setRevalidate(Ljava/util/function/BooleanSupplier;)V"),
                   remap = false)
    private void start_core$keepMatchingStargate(AutoCache.Receiver<DHD, DHDControlledStargate> cache,
                                                 BooleanSupplier revalidate, Operation<Void> original) {
        original.call(cache, (BooleanSupplier) () -> StargateDHDPairing.matches(cache.controller, cache.getCached()) &&
                revalidate.getAsBoolean());
    }

    @WrapOperation(method = "setupAutoCache",
                   at = @At(value = "INVOKE",
                            target = "Lnet/povstalec/sgjourney/common/misc/AutoCache$Receiver;setFetch(Ljava/util/function/Supplier;)V"),
                   remap = false)
    private void start_core$findMatchingStargate(AutoCache.Receiver<DHD, DHDControlledStargate> cache,
                                                 Supplier<DHDControlledStargate> fetch, Operation<Void> original) {
        BlockEntity dhd = (BlockEntity) (Object) this;
        Level level = dhd.getLevel();

        if (level == null || level.isClientSide()) {
            original.call(cache, fetch);
            return;
        }

        original.call(cache, (Supplier<DHDControlledStargate>) () -> LocatorHelper.getNearestCapability(
                DHDControlledStargate.DHD_CONTROLLED_STARGATE_CAPABILITY, level, dhd.getBlockPos(),
                maxConnectionDistance, stargate -> !stargate.controllerCache().isCached() &&
                        StargateDHDPairing.matches(cache.controller, stargate)));
    }

    @WrapOperation(method = "setupAutoCache",
                   at = @At(value = "INVOKE",
                            target = "Lnet/povstalec/sgjourney/common/misc/AutoCache$Receiver;setOnChanged(Lnet/povstalec/sgjourney/common/misc/AutoCache$OldNewConsumer;)V"),
                   remap = false)
    private void start_core$copyMissingSymbols(AutoCache.Receiver<DHD, DHDControlledStargate> cache,
                                               AutoCache.OldNewConsumer<DHDControlledStargate> onChanged,
                                               Operation<Void> original) {
        original.call(cache, (AutoCache.OldNewConsumer<DHDControlledStargate>) (oldStargate, newStargate) -> {
            if (newStargate != null) {
                setSymbolsFromStargate();
                ((BlockEntity) (Object) this).setChanged();
            }
            onChanged.accept(oldStargate, newStargate);
        });
    }
}
