package com.atlanticpho.destiny2mod.gametest.clock;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/** Observation occurs after vanilla's main-thread admission, before its setter. */
@Mixin(ClientPacketListener.class)
public abstract class NativeSkillTimePacketMixin {
    @Inject(method="handleSetTime",at=@At(value="INVOKE",target="Lnet/minecraft/client/multiplayer/ClientLevel;setGameTime(J)V"))
    private void destiny2$skillTimePacket(ClientboundSetTimePacket packet,CallbackInfo ci){NativeSkillClientClock.worldTimePacket(packet.getGameTime());}
}
