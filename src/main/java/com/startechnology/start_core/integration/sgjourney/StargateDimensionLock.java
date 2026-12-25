package com.startechnology.start_core.integration.sgjourney;

import net.povstalec.sgjourney.api.stargate.Stargate;
import net.povstalec.sgjourney.common.events.custom.StargateEvent;
import net.povstalec.sgjourney.common.sgjourney.StargateInfo;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class StargateDimensionLock {

    private StargateDimensionLock() {}

    private static boolean canReach(Stargate stargate, ResourceKey<Level> destination) {
        if (destination == null || destination.equals(stargate.getDimension()) ||
                StargateTier.isUnrestricted(destination))
            return true;

        StargateTier tier = StargateTier.of(stargate);
        StargateTier required = StargateTier.requiredFor(destination);
        return tier != null && required != null && tier.compareTo(required) >= 0;
    }

    @SubscribeEvent
    public static void onStargateConnect(StargateEvent.Connect event) {
        Stargate stargate = event.getStargate();
        ResourceKey<Level> destination = event.getConnectedStargate().getDimension();
        if (canReach(stargate, destination)) return;

        event.setCanceled(true);
        if (event.action().simulate()) return;

        StargateTier required = StargateTier.requiredFor(destination);
        if (required == null) {
            stargate.resetStargate(StargateInfo.Feedback.INVALID_ADDRESS);
        } else {
            stargate.resetStargate(StargateInfo.Feedback.INVALID_ADDRESS, requirement(required));
        }
    }

    @SubscribeEvent
    public static void onWormholeTravel(StargateEvent.WormholeTravel event) {
        ResourceKey<Level> destination = event.getDestinationStargate().getDimension();
        if (canReach(event.getStargate(), destination)) return;

        event.setCanceled(true);
        StargateTier required = StargateTier.requiredFor(destination);
        if (required != null && event.getTraveler() instanceof Player player) {
            player.displayClientMessage(requirement(required), true);
        }
    }

    private static Component requirement(StargateTier required) {
        return Component.translatable("start_core.dimension_lock.requires", required.displayName());
    }
}
