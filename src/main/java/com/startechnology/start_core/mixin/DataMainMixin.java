package com.startechnology.start_core.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.data.Main;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Ends the JVM once datagen returns.
 */
@Mixin(value = Main.class, remap = false)
public class DataMainMixin {

    @WrapMethod(method = "main")
    private static void start_core$exitAfterDatagen(String[] args, Operation<Void> original) {
        try {
            original.call((Object) args);
        } catch (Throwable t) {
            t.printStackTrace();
            System.exit(1);
        }
        System.exit(0);
    }
}
