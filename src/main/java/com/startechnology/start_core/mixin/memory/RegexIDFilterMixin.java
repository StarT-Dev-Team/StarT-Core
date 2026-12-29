package com.startechnology.start_core.mixin.memory;

import dev.latvian.mods.kubejs.recipe.filter.RegexIDFilter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * Each regex filter remembers its result for every recipe id and is itself never released. Matching an id is cheap and
 * rarely repeated, so the result is computed each time instead.
 */
@Mixin(value = RegexIDFilter.class, remap = false)
public class RegexIDFilterMixin {

    @Redirect(
              method = "test(Ldev/latvian/mods/kubejs/core/RecipeKJS;)Z",
              at = @At(
                       value = "INVOKE",
                       target = "Ljava/util/concurrent/ConcurrentHashMap;computeIfAbsent(Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;"))
    private Object start_core$matchWithoutCache(ConcurrentHashMap<Object, Object> cache, Object id,
                                                Function<Object, Object> matcher) {
        return matcher.apply(id);
    }
}
