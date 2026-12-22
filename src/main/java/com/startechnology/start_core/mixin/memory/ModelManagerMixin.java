package com.startechnology.start_core.mixin.memory;

import com.startechnology.start_core.client.memory.ModelMemoryCleaner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelManager;

/** Frees data that is only needed while models are baked. High priority so that it runs after other mods' hooks. */
@Mixin(value = ModelManager.class, priority = 2000)
public abstract class ModelManagerMixin {

    @Shadow(remap = false)
    private ModelBakery modelBakery;

    @Inject(method = "apply", at = @At("TAIL"))
    private void start_core$freeBakingData(CallbackInfo ci) {
        ModelMemoryCleaner.afterModelsApplied(modelBakery);
    }
}
