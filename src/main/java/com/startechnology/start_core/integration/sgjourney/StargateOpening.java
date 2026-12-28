package com.startechnology.start_core.integration.sgjourney;

import net.povstalec.sgjourney.api.stargate.Stargate;
import net.povstalec.sgjourney.common.block_entities.stargate.AbstractStargateEntity;
import net.povstalec.sgjourney.common.blocks.stargate.AbstractStargateBlock;
import net.povstalec.sgjourney.common.blockstates.Orientation;
import net.povstalec.sgjourney.common.sgjourney.stargate.SGJourneyBlockEntityStargate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class StargateOpening {

    private static final int RADIUS = 2;
    private static final int DEPTH = 3;

    private StargateOpening() {}

    public static void clearTerrain(Stargate stargate) {
        if (!(stargate instanceof SGJourneyBlockEntityStargate<?> blockEntityStargate)) return;

        AbstractStargateEntity<?> gate = blockEntityStargate.getStargateBlockEntity();

        if (gate == null || !gate.isPrimary() || !gate.isProtected() || gate.getTimesOpened() > 0) return;

        Level level = gate.getLevel();
        if (level == null || StargateTier.requiredFor(level.dimension()) == null) return;

        Direction facing = gate.getDirection();
        Direction up = Orientation.getCenterDirection(facing, gate.getOrientation());
        Direction forward = Orientation.getForwardDirection(facing, gate.getOrientation());
        Direction side = facing.getClockWise();

        for (int depth = 0; depth <= DEPTH; depth++) {
            for (int width = -RADIUS; width <= RADIUS; width++) {
                for (int height = -RADIUS; height <= RADIUS; height++) {
                    BlockPos pos = gate.getCenterPos().relative(forward, depth).relative(side, width)
                            .relative(up, height);
                    BlockState state = level.getBlockState(pos);
                    if (!state.isAir() && !(state.getBlock() instanceof AbstractStargateBlock)) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
    }
}
