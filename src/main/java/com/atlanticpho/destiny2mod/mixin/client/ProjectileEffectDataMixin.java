package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.render.ProjectileEffectRequests;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Spawn packets precede the synchronized gun/hash data. Request only after
 * vanilla has admitted that packet on the client thread and assigned values. */
@Mixin(ClientPacketListener.class)
public abstract class ProjectileEffectDataMixin {
    @Shadow private ClientLevel level;
    @Inject(method="handleSetEntityData",at=@At("TAIL"))
    private void destiny2mod$projectileEffectInputs(ClientboundSetEntityDataPacket packet,CallbackInfo ci){
        ProjectileEffectRequests.received(level.getEntity(packet.id()));
    }
}
