package com.startechnology.start_core.integration.sgjourney;

import net.povstalec.sgjourney.api.dhd.DHD;
import net.povstalec.sgjourney.api.stargate.Stargate;
import net.povstalec.sgjourney.common.init.StargateInit;
import net.povstalec.sgjourney.common.sgjourney.dhd.andromeda.AndromedaDHD;
import net.povstalec.sgjourney.common.sgjourney.dhd.classic.ClassicDHD;
import net.povstalec.sgjourney.common.sgjourney.dhd.milky_way.MilkyWayDHD;
import net.povstalec.sgjourney.common.sgjourney.dhd.pegasus.PegasusDHD;
import net.povstalec.sgjourney.common.sgjourney.dhd.universe.UniverseDHD;
import net.povstalec.sgjourney.common.sgjourney.stargate.StargateType;

import javax.annotation.Nullable;

public final class StargateDHDPairing {

    private StargateDHDPairing() {}

    public static boolean matches(DHD dhd, @Nullable Stargate stargate) {
        if (stargate == null) return false;

        StargateType<?> type = stargateTypeOf(dhd);

        return type == null || type == stargate.getStargateType();
    }

    @Nullable
    private static StargateType<?> stargateTypeOf(DHD dhd) {
        if (dhd instanceof ClassicDHD) return StargateInit.CLASSIC.get();
        if (dhd instanceof MilkyWayDHD) return StargateInit.MILKY_WAY.get();
        if (dhd instanceof PegasusDHD) return StargateInit.PEGASUS.get();
        if (dhd instanceof UniverseDHD) return StargateInit.UNIVERSE.get();
        if (dhd instanceof AndromedaDHD) return StargateInit.ANDROMEDA.get();
        return null;
    }
}
