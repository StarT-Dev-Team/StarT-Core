package com.startechnology.start_core.mixin.memory;

import codechicken.lib.render.CCModel;
import codechicken.lib.render.CCRenderState;
import codechicken.lib.vec.Transformation;
import mrtjp.projectred.integration.client.GateComponentModels;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * ProjectRed keeps the wires of each gate in all 48 orientations, although most are never drawn. This bakes an
 * orientation when it is first drawn.
 */
@Mixin(value = GateComponentModels.WireModel3D.class, remap = false)
public abstract class WireModel3DMixin {

    @Unique
    private static final int start_core$ORIENTATIONS = 48;

    @Shadow
    protected abstract CCModel[] models();

    /** Leaves the orientations empty and puts the model they are baked from behind them. */
    @Redirect(
              method = "generateModels",
              at = @At(
                       value = "INVOKE",
                       target = "Lmrtjp/projectred/integration/client/GateComponentModels;bakeOrients(Lcodechicken/lib/render/CCModel;)[Lcodechicken/lib/render/CCModel;"))
    private static CCModel[] start_core$bakeLater(CCModel base) {
        CCModel[] models = new CCModel[start_core$ORIENTATIONS + 1];
        models[start_core$ORIENTATIONS] = base;
        return models;
    }

    @Inject(method = "renderModel", at = @At("HEAD"))
    private void start_core$bakeOrientation(Transformation t, int orient, CCRenderState ccrs, CallbackInfo ci) {
        CCModel[] models = models();
        synchronized (models) {
            if (models[orient] == null) {
                models[orient] = GateComponentModels.bakeCopy(models[start_core$ORIENTATIONS], orient);
            }
        }
    }
}
