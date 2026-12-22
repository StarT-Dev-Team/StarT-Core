package com.startechnology.start_core.integration.emi;

import com.startechnology.start_core.mixin.memory.EmiStackAccessor;
import com.startechnology.start_core.mixin.memory.TagEmiIngredientAccessor;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.TagEmiIngredient;

import net.minecraft.tags.TagKey;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * EMI gives every recipe slot that takes a tag its own copy of all stacks in that tag. This makes slots with equal
 * stacks share one list.
 * It must run after all recipes are registered: until then, recipes still write remainders into their own stacks.
 * Later changes are only made to copies, and copying a tag ingredient creates a new list.
 */
public final class EmiTagListSharer {

    private EmiTagListSharer() {}

    public static void share(List<EmiRecipe> recipes) {
        Map<TagKey<?>, List<List<EmiStack>>> listsByTag = new HashMap<>();
        for (EmiRecipe recipe : recipes) {
            share(recipe.getInputs(), listsByTag);
            share(recipe.getCatalysts(), listsByTag);
        }
    }

    private static void share(List<? extends EmiIngredient> ingredients,
                              Map<TagKey<?>, List<List<EmiStack>>> listsByTag) {
        for (EmiIngredient ingredient : ingredients) {
            if (!(ingredient instanceof TagEmiIngredient tag)) continue;

            List<EmiStack> stacks = tag.getEmiStacks();
            List<EmiStack> known = findOrAdd(listsByTag.computeIfAbsent(tag.key, key -> new ArrayList<>(1)), stacks);
            if (known != stacks) {
                ((TagEmiIngredientAccessor) tag).start_core$setStacks(known);
            }
        }
    }

    private static List<EmiStack> findOrAdd(List<List<EmiStack>> lists, List<EmiStack> stacks) {
        for (List<EmiStack> known : lists) {
            if (sameStacks(known, stacks)) return known;
        }
        lists.add(stacks);
        return stacks;
    }

    private static boolean sameStacks(List<EmiStack> a, List<EmiStack> b) {
        if (a == b) return true;
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) {
            if (!sameStack(a.get(i), b.get(i))) return false;
        }
        return true;
    }

    /** Compares everything a stack stores, unlike EmiStack's own equals, which ignores amounts and remainders. */
    private static boolean sameStack(EmiStack a, EmiStack b) {
        return a == b || a.getClass() == b.getClass() &&
                a.getKey() == b.getKey() &&
                a.getAmount() == b.getAmount() &&
                a.getChance() == b.getChance() &&
                a.getRemainder() == b.getRemainder() &&
                ((EmiStackAccessor) a).start_core$getComparison() ==
                        ((EmiStackAccessor) b).start_core$getComparison() &&
                Objects.equals(a.getNbt(), b.getNbt());
    }
}
