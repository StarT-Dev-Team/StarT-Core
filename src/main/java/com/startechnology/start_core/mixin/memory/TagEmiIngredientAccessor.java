package com.startechnology.start_core.mixin.memory;

import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.TagEmiIngredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(value = TagEmiIngredient.class, remap = false)
public interface TagEmiIngredientAccessor {

    @Accessor("stacks")
    void start_core$setStacks(List<EmiStack> stacks);
}
