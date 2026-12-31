package com.startechnology.start_core.machine.gcrop;

import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;

public class GCropHarvesterRecipeLogic extends RecipeLogic {

    public GCropHarvesterRecipeLogic(IRecipeLogicMachine machine) {
        super(machine);
    }

    @Override
    public void serverTick() {
        if (isIdle() && lastFailedMatches != null && getMachine().getOffsetTimer() % 20 != 0) return;
        super.serverTick();
    }
}
