package com.startechnology.start_core.integration.sgjourney;

import com.startechnology.start_core.StarTConfig;
import net.povstalec.sgjourney.api.stargate.Stargate;
import net.povstalec.sgjourney.common.init.StargateInit;
import net.povstalec.sgjourney.common.sgjourney.stargate.StargateType;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.Arrays;
import java.util.function.Function;
import java.util.function.Supplier;

import javax.annotation.Nullable;

public enum StargateTier {

    CLASSIC(StargateInit.CLASSIC, "block.sgjourney.classic_stargate", config -> config.classicStargate),
    ANCIENT(StargateInit.MILKY_WAY, "block.sgjourney.milky_way_stargate", config -> config.ancientStargate),
    DRACONIC(StargateInit.PEGASUS, "block.sgjourney.pegasus_stargate", config -> config.draconicStargate);

    private final Supplier<? extends StargateType<?>> type;
    private final String nameKey;
    private final Function<StarTConfig.DimensionLockConfigs, String[]> dimensions;

    StargateTier(Supplier<? extends StargateType<?>> type, String nameKey,
                 Function<StarTConfig.DimensionLockConfigs, String[]> dimensions) {
        this.type = type;
        this.nameKey = nameKey;
        this.dimensions = dimensions;
    }

    @Nullable
    public static StargateTier of(Stargate stargate) {
        for (StargateTier tier : values()) {
            if (tier.type.get() == stargate.getStargateType()) return tier;
        }
        return null;
    }

    @Nullable
    public static StargateTier requiredFor(ResourceKey<Level> dimension) {
        for (StargateTier tier : values()) {
            if (contains(tier.dimensions.apply(StarTConfig.INSTANCE.dimensionLock), dimension)) return tier;
        }
        return null;
    }

    public static boolean isUnrestricted(ResourceKey<Level> dimension) {
        return contains(StarTConfig.INSTANCE.dimensionLock.unrestrictedDimensions, dimension);
    }

    private static boolean contains(String[] dimensions, ResourceKey<Level> dimension) {
        return Arrays.asList(dimensions).contains(dimension.location().toString());
    }

    public Component displayName() {
        return Component.translatable(nameKey);
    }
}
