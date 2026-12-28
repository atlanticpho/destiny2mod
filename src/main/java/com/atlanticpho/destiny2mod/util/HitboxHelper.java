package com.atlanticpho.destiny2mod.util;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Use the player's actual last tick position, including server-side movement packets. */
public final class HitboxHelper {
    public static Vec3 getPlayerVelocity(Player entity) {
        return new Vec3(entity.getX()-entity.xo,entity.getY()-entity.yo,entity.getZ()-entity.zo);
    }
}
