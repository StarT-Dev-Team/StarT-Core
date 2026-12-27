package com.startechnology.start_core.integration.sgjourney;

import net.povstalec.sgjourney.common.blocks.stargate.AbstractStargateBaseBlock;
import net.povstalec.sgjourney.common.blockstates.Orientation;
import net.povstalec.sgjourney.common.blockstates.StargatePart;
import net.povstalec.sgjourney.common.init.BlockInit;
import net.povstalec.sgjourney.common.items.blocks.StargateBlockItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

public final class StargateForming {

    private static final List<Blueprint> BLUEPRINTS = List.of(
            new Blueprint("ancient", BlockInit.MILKY_WAY_STARGATE),
            new Blueprint("draconic", BlockInit.PEGASUS_STARGATE));

    private StargateForming() {}

    private record Blueprint(String name, Supplier<? extends AbstractStargateBaseBlock> stargate) {

        private boolean isBlock(BlockState state, String type) {
            return new ResourceLocation("kubejs", name + "_stargate_" + type + "_block")
                    .equals(ForgeRegistries.BLOCKS.getKey(state.getBlock()));
        }

        private boolean isBuilt(Level level, BlockPos pos, Direction facing, Orientation orientation) {
            return stargate.get().getParts().stream()
                    .filter(part -> part != StargatePart.BASE)
                    .allMatch(part -> isBlock(level.getBlockState(part.getRingPos(pos, facing, orientation)),
                            blockType(part)));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        if (player.isSecondaryUseActive()) return;

        BlockState state = event.getLevel().getBlockState(event.getPos());
        for (Blueprint blueprint : BLUEPRINTS) {
            if (!blueprint.isBlock(state, "base")) continue;

            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            if (!event.getLevel().isClientSide() && !form(blueprint, event.getLevel(), event.getPos(), state, player)) {
                player.displayClientMessage(
                        Component.translatable("block.sgjourney.stargate.classic.incorrect_setup"), true);
            }

            return;
        }
    }

    private static boolean form(Blueprint blueprint, Level level, BlockPos pos, BlockState base, Player player) {
        for (Direction facing : possibleFacings(base, player)) {
            for (Orientation orientation : Orientation.values()) {
                if (!blueprint.isBuilt(level, pos, facing, orientation)) continue;

                Block stargate = blueprint.stargate.get();
                BlockState formed = stargate.defaultBlockState()
                        .setValue(AbstractStargateBaseBlock.FACING, facing)
                        .setValue(AbstractStargateBaseBlock.ORIENTATION, orientation);
                ItemStack stack = new ItemStack(stargate);
                level.setBlockAndUpdate(pos, formed);
                StargateBlockItem.updateCustomBlockEntityTag(level, player, pos, stack);
                stargate.setPlacedBy(level, pos, formed, player, stack);

                return true;
            }
        }

        return false;
    }

    private static List<Direction> possibleFacings(BlockState base, Player player) {
        if (base.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            return List.of(base.getValue(BlockStateProperties.HORIZONTAL_FACING));
        }

        return Arrays.stream(Direction.orderedByNearest(player))
                .filter(direction -> direction.getAxis().isHorizontal())
                .map(Direction::getOpposite)
                .toList();
    }

    private static String blockType(StargatePart part) {
        return switch (part) {
            case LEFT, LEFT3_ABOVE, LEFT3_ABOVE4, LEFT2_ABOVE6, ABOVE6, RIGHT2_ABOVE6, RIGHT3_ABOVE4, RIGHT3_ABOVE, RIGHT -> "chevron";
            default -> "ring";
        };
    }
}
