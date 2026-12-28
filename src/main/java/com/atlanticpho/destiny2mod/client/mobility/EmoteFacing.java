package com.atlanticpho.destiny2mod.client.mobility;

import net.minecraft.world.entity.player.Player;

/** Render-scoped facing for the entire player and all layers, never for camera/input ticks. */
public final class EmoteFacing {
    public static void render(Player player, float yaw, Runnable draw) {
        float viewYaw=player.getYRot(), oldViewYaw=player.yRotO;
        float pitch=player.getXRot(), oldPitch=player.xRotO;
        float body=player.yBodyRot, oldBody=player.yBodyRotO;
        float head=player.yHeadRot, oldHead=player.yHeadRotO;
        var viewInput=com.atlanticpho.destiny2mod.client.animation.NativeGuardianViewInput.begin(player,yaw);
        try {
            player.setYRot(yaw); player.yRotO=yaw;
            player.yBodyRot=player.yBodyRotO=yaw;
            player.yHeadRot=player.yHeadRotO=yaw;
            player.setXRot(0); player.xRotO=0;
            draw.run();
        } finally {
            player.setYRot(viewYaw); player.yRotO=oldViewYaw;
            player.setXRot(pitch); player.xRotO=oldPitch;
            player.yBodyRot=body; player.yBodyRotO=oldBody;
            player.yHeadRot=head; player.yHeadRotO=oldHead;
            viewInput.close();
        }
    }
    private EmoteFacing() {}
}
