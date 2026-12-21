package com.startechnology.start_core.client.memory;

import com.startechnology.start_core.mixin.memory.ModelBakeryAccessor;

import net.minecraft.client.resources.model.ModelBakery;
import net.minecraftforge.fml.ModList;

import earth.terrarium.athena.impl.loading.AthenaDataLoader;

import java.util.HashMap;
import java.util.Map;

/**
 * Drops data that the game and some mods keep after model baking, although only baking reads it.
 * All of it is built again from scratch on the next resource reload.
 */
public final class ModelMemoryCleaner {

    private ModelMemoryCleaner() {}

    public static void afterModelsApplied(ModelBakery bakery) {
        ModelBakeryAccessor accessor = (ModelBakeryAccessor) bakery;

        if (accessor.start_core$getUnbakedCache().getClass() != HashMap.class) {
            return;
        }

        accessor.start_core$setBlockStateResources(Map.of());
        accessor.start_core$getBakedCache().clear();
        accessor.start_core$getTopLevelModels().clear();

        if (ModList.get().isLoaded("athena")) releaseAthenaGetter();
        if (ModList.get().isLoaded("ldlib")) clearLDLibMaps();
        if (ModList.get().isLoaded("ldlib2")) clearLDLib2Maps();
    }

    /** Athena (Chipped's connected textures) holds on to the block state json map through a static method reference. */
    private static void releaseAthenaGetter() {
        AthenaDataLoader.setGetter(null);
    }

    /** LDLib fills these maps while models load and only reads them while they bake. */
    private static void clearLDLibMaps() {
        com.lowdragmc.lowdraglib.client.ClientProxy.SCRAPED_TEXTURES.clear();
        com.lowdragmc.lowdraglib.client.ClientProxy.WRAPPED_MODELS.clear();
    }

    private static void clearLDLib2Maps() {
        com.lowdragmc.lowdraglib2.client.ClientProxy.SCRAPED_TEXTURES.clear();
        com.lowdragmc.lowdraglib2.client.ClientProxy.WRAPPED_MODELS.clear();
    }
}
