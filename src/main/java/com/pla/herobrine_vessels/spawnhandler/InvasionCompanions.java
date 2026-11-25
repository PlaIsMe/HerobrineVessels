package com.pla.herobrine_vessels.spawnhandler;

import com.pla.herobrine_vessels.HerobrineVessels;

import java.util.ArrayList;
import java.util.List;

public record InvasionCompanions(List<String> companions, boolean fillClones) {
    public static final int MAX_COMPANIONS = 3;
    public static final List<String> SUPPORTED = List.of("aegis_herobrine", "sledgehammer_herobrine",
            "swordsman_herobrine", "glaive_herobrine", "reaper_herobrine", "null", "shadow_herobrine");
    public static final InvasionCompanions RANDOM = new InvasionCompanions(List.of(), false);

    public InvasionCompanions {
        companions = List.copyOf(companions);
        if (companions.size() > MAX_COMPANIONS || !SUPPORTED.containsAll(companions)) {
            throw new IllegalArgumentException("Invalid invasion companions: " + companions);
        }
    }

    public List<String> spawnIds() {
        List<String> ids = new ArrayList<>(MAX_COMPANIONS);
        for (String companion : companions) ids.add(HerobrineVessels.MOD_ID + ":" + companion);
        if (fillClones && !ids.isEmpty()) {
            while (ids.size() < MAX_COMPANIONS) ids.add(HerobrineVessels.MOD_ID + ":low_shadow_herobrine_clone");
        }
        return ids;
    }
}
