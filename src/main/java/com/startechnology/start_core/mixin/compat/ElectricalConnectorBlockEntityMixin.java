package com.startechnology.start_core.mixin.compat;

import org.antarcticgardens.newage.content.electricity.connector.ElectricalConnectorBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

import com.startechnology.start_core.integration.newage.WireConnector;

import net.minecraft.world.level.Level;

/**
 * Exposes the connector's own wire teardown, which is protected and normally only reached from the block's onRemove.
 */
@Pseudo
@Mixin(value = ElectricalConnectorBlockEntity.class, remap = false)
public abstract class ElectricalConnectorBlockEntityMixin implements WireConnector {

    @Shadow
    protected abstract void remove(Level level);

    @Override
    public void start_core$breakWires(Level level) {
        this.remove(level);
    }
}
