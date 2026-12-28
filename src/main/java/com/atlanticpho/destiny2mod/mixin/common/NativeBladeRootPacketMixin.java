package com.atlanticpho.destiny2mod.mixin.common;

import com.atlanticpho.destiny2mod.ability.NativeBladeRootMotionServer;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Keep the real collision-consumed root Y while vanilla receives horizontal
 * input/rotation. The first getY used for invalid-value validation is untouched. */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class NativeBladeRootPacketMixin {
    @Shadow public ServerPlayer player;
    @Redirect(method="handleMovePlayer",at=@At(value="INVOKE",target="Lnet/minecraft/network/protocol/game/ServerboundMovePlayerPacket;getY(D)D",ordinal=1))
    private double destiny2$bladeRootPacketY(ServerboundMovePlayerPacket packet,double fallback){
        return NativeBladeRootMotionServer.ownsPacketY(player)?player.getY():packet.getY(fallback);
    }
    @Redirect(method="handleMovePlayer",at=@At(value="INVOKE",target="Lnet/minecraft/network/protocol/game/ServerboundMovePlayerPacket;isOnGround()Z"))
    private boolean destiny2$bladeRootGround(ServerboundMovePlayerPacket packet){
        return NativeBladeRootMotionServer.ownsPacketY(player)?NativeBladeRootMotionServer.packetGrounded(player):packet.isOnGround();
    }
}
