package com.atlanticpho.destiny2mod.client.ghost;

import com.atlanticpho.destiny2mod.ghost.GhostEntity;

/** One clock for native poses and their source event markers. */
public record GhostPlayback(String role, double seconds, boolean loop, long epoch) {
    public String key() { return role + ":" + epoch; }
    public static GhostPlayback sample(GhostEntity ghost, GhostNativeAssets.Model model, float partial) {
        double age = (ghost.level().getGameTime() - ghost.transitionStarted() + (double) partial) / 20;
        double phaseAge = (ghost.level().getGameTime() - ghost.phaseStarted() + (double) partial) / 20;
        phaseAge = GhostHands.worldPhaseAge(ghost, partial, phaseAge);
        phaseAge = GhostTravel.phaseAge(ghost,partial,phaseAge);
        if (ghost.phase() == GhostEntity.RECALLING) return new GhostPlayback("recall", age, false, ghost.transitionStarted());
        double entry = model.clips().get("scan_start").duration;
        if (ghost.phase() == GhostEntity.SCANNING) return phaseAge < entry
            ? new GhostPlayback("scan_start", phaseAge, false, ghost.phaseStarted())
            : new GhostPlayback("scan_loop", phaseAge - entry, true, ghost.phaseStarted());
        if (ghost.previousPhase() == GhostEntity.SCANNING && phaseAge < model.clips().get("scan_end").duration)
            return new GhostPlayback("scan_end", phaseAge, false, ghost.phaseStarted());
        double summon = model.clips().get("summon").duration;
        return age < summon ? new GhostPlayback("summon", age, false, ghost.transitionStarted())
            : new GhostPlayback("idle", age - summon, true, ghost.transitionStarted());
    }
}
