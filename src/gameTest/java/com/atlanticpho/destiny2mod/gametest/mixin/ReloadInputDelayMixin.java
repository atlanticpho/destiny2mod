package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.gametest.SourceReloadInputClientSmoke;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.message.ServerMessageGunReload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Test-only delay of actual production replies before their first delivery. */
@Mixin(NetworkHandler.class)
public abstract class ReloadInputDelayMixin {
    @Inject(method="sendToClientPlayer",at=@At("HEAD"),cancellable=true)
    private static void delay(CustomPacketPayload packet,ServerPlayer player,CallbackInfo ci){
        if(packet instanceof ServerMessageGunReload reload&&SourceReloadInputClientSmoke.holdActualReply(reload,player))ci.cancel();
        if(packet instanceof com.atlanticpho.destiny2mod.network.message.ServerMessageGunReloadStage phase&&SourceReloadInputClientSmoke.holdActualStage(phase,player))ci.cancel();
    }
    @Inject(method="sendToTrackingEntityAndSelf",at=@At("HEAD"),cancellable=true)
    private static void delayState(CustomPacketPayload packet,net.minecraft.world.entity.Entity player,CallbackInfo ci){
        if(packet instanceof com.atlanticpho.destiny2mod.network.message.ServerMessageUpdateEntityData state&&SourceReloadInputClientSmoke.holdActualSync(state,player))ci.cancel();
    }
}
