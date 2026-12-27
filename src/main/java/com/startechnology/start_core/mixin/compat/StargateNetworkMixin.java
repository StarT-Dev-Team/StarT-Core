package com.startechnology.start_core.mixin.compat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.startechnology.start_core.integration.sgjourney.StargateOpening;
import net.povstalec.sgjourney.api.stargate.Stargate;
import net.povstalec.sgjourney.common.data.StargateNetwork;

@Pseudo
@Mixin(value = StargateNetwork.class, remap = false)
public abstract class StargateNetworkMixin {

    @ModifyConstant(method = "findStargatesInLevel(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/tags/TagKey;)V",
                    constant = @Constant(intValue = 2),
                    remap = false)
    private static int start_core$searchFurther(int radius) {
        return radius + 1;
    }

    @WrapOperation(method = "createConnection",
                   at = @At(value = "INVOKE",
                            target = "Lnet/povstalec/sgjourney/api/stargate/Stargate;isObstructed()Z"),
                   remap = false)
    private boolean start_core$clearTerrain(Stargate dialedStargate, Operation<Boolean> original) {
        if (!original.call(dialedStargate)) return false;

        StargateOpening.clearTerrain(dialedStargate);
        return original.call(dialedStargate);
    }
}
