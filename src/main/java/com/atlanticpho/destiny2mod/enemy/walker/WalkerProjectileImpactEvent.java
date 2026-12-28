package com.atlanticpho.destiny2mod.enemy.walker;

import java.util.Objects;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.Event;

/** Client-local notification of an S2C impact; common type contains no client classes.
 * kind uses WalkerProjectileEntity.Kind ordinals: CANNON=0, MACHINE_GUN=1.
 */
public final class WalkerProjectileImpactEvent extends Event {
    private final Vec3 position;
    private final int kind;

    public WalkerProjectileImpactEvent(Vec3 position, int kind) {
        this.position = Objects.requireNonNull(position);
        this.kind = kind;
    }

    public Vec3 position() { return position; }
    public int kind() { return kind; }
}
