package com.startechnology.start_core.mixin.compat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.startechnology.start_core.integration.newage.WireConnector;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import tschipp.carryon.common.carry.CarryOnData;

/**
 * Fixes a wire duplication glitch between Carry On and Create New Age electrical connectors.
 * Fixes Create kinetic machines keeping their speed after being moved.
 */
@Pseudo
@Mixin(value = CarryOnData.class, remap = false)
public abstract class CarryOnDataMixin {

    @Shadow
    private CompoundTag nbt;

    @Inject(method = "setBlock", at = @At("TAIL"), remap = false)
    private void start_core$stripStaleBlockEntityState(BlockState state, BlockEntity blockEntity, CallbackInfo ci) {
        if (blockEntity == null || this.nbt == null || !this.nbt.contains("tile", 10)) {
            return;
        }

        CompoundTag tile = this.nbt.getCompound("tile");

        if (blockEntity instanceof WireConnector connector && blockEntity.getLevel() != null) {
            connector.start_core$breakWires(blockEntity.getLevel());
            tile.remove("connections");
        }

        if (blockEntity instanceof KineticBlockEntity) {
            tile.remove("Speed");
            tile.remove("Source");
            tile.remove("Network");
            tile.remove("NeedsSpeedUpdate");
        }
    }
}
