package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.client.render.NativeArcSkillAudio;
import com.atlanticpho.destiny2mod.client.render.NativeArcStaffAudio;
import com.atlanticpho.destiny2mod.client.render.NativeArcSuperAudio;
import com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket;
import net.minecraft.client.Minecraft;

/** Presentation follows the server's paid lifetime, not action previews. */
public final class NativeArcAbilityAudioClient {
    /** Resolve the dispatch target while preparing the matching bank. No game access. */
    private static final java.util.function.Consumer<NativeArcAbilityAudioPacket> HANDLER=NativeArcAbilityAudioClient::dispatch;
    public static java.util.function.Consumer<NativeArcAbilityAudioPacket> handler(){return HANDLER;}
    public static void receive(NativeArcAbilityAudioPacket message){HANDLER.accept(message);}
    private static void dispatch(NativeArcAbilityAudioPacket packet){

        var mc=Minecraft.getInstance();if(mc.level==null)return;
        // The paid server lifetime is the producer. This precedes all sound
        // scheduling and works even when no voice/PCM can be started.
        var owner=mc.level.getEntity(packet.ownerId());if(owner==null)return;
        if(packet.inventoryHash()==NativeArcAbilityAudioPacket.STORMTRANCE){
            if(owner instanceof net.minecraft.client.player.AbstractClientPlayer player)
                com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.stormPhase(player,packet);
            if(packet.phase()>=NativeArcAbilityAudioPacket.SUSTAIN)return;
        }
        if(packet.phase()==NativeArcAbilityAudioPacket.COMMIT){
            com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.committed(owner,packet);
            return;
        }
        if(packet.phase()==NativeArcAbilityAudioPacket.RELEASE_ATTACK){
            NativeArcSkillAudio.commit(owner,packet.castId(),packet.inventoryHash(),packet.release().chargeTicks());
            return;
        }
        com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.paidBody(owner,packet);
        if (NativeArcStaffAudio.supports(packet.inventoryHash())) {
            if (owner instanceof net.minecraft.client.player.AbstractClientPlayer player)
                com.atlanticpho.destiny2mod.client.render.NativeArcStaffEnergyPresentation.receive(player,packet);
        }
        if(packet.phase()==NativeArcAbilityAudioPacket.TRACKING||packet.phase()==NativeArcAbilityAudioPacket.LIFT_INPUT)return;
        if(packet.phase()==NativeArcAbilityAudioPacket.START){
            if(!owner.isAlive()||owner.isRemoved())return;
            if(NativeArcSkillAudio.supports(packet.inventoryHash()))NativeArcSkillAudio.startPaid(owner,packet.castId(),packet.inventoryHash());
            else if(packet.inventoryHash()==3769507633L)NativeArcStaffAudio.startPaid(owner,packet.castId(),packet.inventoryHash());
            else if(NativeArcSuperAudio.supports(packet.inventoryHash()))NativeArcSuperAudio.startPaid(owner,packet.castId(),packet.inventoryHash(),packet.stormAir());
        }else if(NativeArcSkillAudio.supports(packet.inventoryHash())){
            if(packet.phase()==NativeArcAbilityAudioPacket.STOP)NativeArcSkillAudio.stop(owner,packet.castId());
            else NativeArcSkillAudio.end(owner,packet.castId());
        }
        else if(packet.inventoryHash()==3769507633L){
            if(packet.phase()==NativeArcAbilityAudioPacket.STOP)NativeArcStaffAudio.stop(owner,packet.castId());
            else NativeArcStaffAudio.end(owner,packet.castId());
        }
        else if(NativeArcSuperAudio.supports(packet.inventoryHash())){
            if(packet.phase()==NativeArcAbilityAudioPacket.STOP)NativeArcSuperAudio.stop(owner,packet.castId());
            else NativeArcSuperAudio.end(owner,packet.castId());
        }
    }
    private NativeArcAbilityAudioClient(){}
}
