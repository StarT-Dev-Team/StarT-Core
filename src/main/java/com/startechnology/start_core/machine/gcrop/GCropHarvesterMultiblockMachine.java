package com.startechnology.start_core.machine.gcrop;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.startechnology.start_core.machine.random_custom_logic.DirtyWorkableElectricMultiblockMachine;
import org.jetbrains.annotations.NotNull;

public class GCropHarvesterMultiblockMachine extends DirtyWorkableElectricMultiblockMachine {

    public GCropHarvesterMultiblockMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    protected @NotNull RecipeLogic createRecipeLogic(Object... args) {
        return new GCropHarvesterRecipeLogic(this);
    }
}
