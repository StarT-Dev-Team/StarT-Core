package com.startechnology.start_core.mixin.memory;

import com.startechnology.start_core.integration.emi.EmiRemainderInterner;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.recipe.EmiShapedRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** EMI creates a new remainder stack for every tool in every crafting recipe, although few of them differ. */
@Mixin(value = EmiShapedRecipe.class, remap = false)
public class EmiShapedRecipeMixin {

    @ModifyArg(
               method = "setRemainders",
               at = @At(
                        value = "INVOKE",
                        target = "Ldev/emi/emi/api/stack/EmiStack;setRemainder(Ldev/emi/emi/api/stack/EmiStack;)Ldev/emi/emi/api/stack/EmiStack;"))
    private static EmiStack start_core$shareRemainder(EmiStack remainder) {
        return EmiRemainderInterner.intern(remainder);
    }
}
