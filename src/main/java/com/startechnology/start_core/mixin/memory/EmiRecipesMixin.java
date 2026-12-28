package com.startechnology.start_core.mixin.memory;

import com.startechnology.start_core.integration.emi.EmiRemainderInterner;
import com.startechnology.start_core.integration.emi.EmiTagListSharer;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.registry.EmiRecipes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = EmiRecipes.class, remap = false)
public class EmiRecipesMixin {

    @Shadow
    private static List<EmiRecipe> recipes;

    @Inject(method = "clear", at = @At("HEAD"))
    private static void start_core$clearRemainders(CallbackInfo ci) {
        EmiRemainderInterner.clear();
    }

    @Inject(method = "bake", at = @At("HEAD"))
    private static void start_core$shareTagLists(CallbackInfo ci) {
        EmiTagListSharer.share(recipes);
    }
}
