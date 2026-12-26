package com.startechnology.start_core.mixin.memory;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Map;

@Mixin(ModelBakery.class)
public interface ModelBakeryAccessor {

    @Accessor("unbakedCache")
    Map<ResourceLocation, UnbakedModel> start_core$getUnbakedCache();

    @Accessor("bakedCache")
    Map<?, ?> start_core$getBakedCache();

    @Accessor("topLevelModels")
    Map<ResourceLocation, UnbakedModel> start_core$getTopLevelModels();

    @Mutable
    @Accessor("blockStateResources")
    void start_core$setBlockStateResources(Map<ResourceLocation, List<ModelBakery.LoadedJson>> resources);
}
