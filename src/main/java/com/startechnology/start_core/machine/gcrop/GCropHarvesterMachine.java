package com.startechnology.start_core.machine.gcrop;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.startechnology.start_core.machine.random_custom_logic.DirtySimpleTieredMachine;
import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import org.jetbrains.annotations.NotNull;

public class GCropHarvesterMachine extends DirtySimpleTieredMachine {

    public GCropHarvesterMachine(IMachineBlockEntity holder, int tier, Int2IntFunction tankScalingFunction,
                                 Object... args) {
        super(holder, tier, tankScalingFunction, args);
    }

    @Override
    protected @NotNull RecipeLogic createRecipeLogic(Object... args) {
        return new GCropHarvesterRecipeLogic(this);
    }
}
