package com.atlanticpho.destiny2mod.enemy.walker;

import java.util.Objects;
import net.neoforged.bus.api.Event;

/** Local client notification of a received touchdown packet; never synthesized from saved phase. */
public final class WalkerLandingImpactEvent extends Event {
    private final FallenWalkerEntity walker;

    public WalkerLandingImpactEvent(FallenWalkerEntity walker) {
        this.walker = Objects.requireNonNull(walker);
    }

    public FallenWalkerEntity walker() { return walker; }
}
