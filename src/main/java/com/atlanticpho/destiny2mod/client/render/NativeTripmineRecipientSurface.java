package com.atlanticpho.destiny2mod.client.render;

import java.io.*;
import java.nio.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;

/** Original C3106B Work5 /C3A6F6 actual stage7 on the accepted Guardian's real posed MC body. */
final class NativeTripmineRecipientSurface {
    private static final java.util.HexFormat CHANNEL_HEX=java.util.HexFormat.of().withUpperCase();
    record Overlay(NativeTripmineGrenadePresentation.Cast cast,AbstractClientPlayer target,
                   NativeTripmineGrenadePresentation.Phase phase,String material,Map<String,float[]> inputs) {}
    static boolean wanted(LivingEntity actor){
        if(actor==null||!(actor instanceof AbstractClientPlayer)||!NativeTripmineGrenadePresentation.enabled())return false;
        if(NativeTripmineGrenadePresentation.wantsPendingRecipient((AbstractClientPlayer)actor))return true;
        for(var cast:NativeBladeBarrageFxPresentation.withDamageRecipients(NativeTripmineGrenadePresentation.activeCasts()))for(var phase:cast.phases)
            if(phase.recipient!=null&&phase.materialActive&&phase.recipient.packet().targetId()==actor.getId()
                &&phase.recipient.packet().targetUuid().equals(actor.getUUID())&&cast.owner.level()==actor.level()&&!actor.isRemoved()&&actor.isAlive())return true;
        return false;
    }
    static String prepare(NativeSolarSourceAssets assets){
        try{var row=assets.parameter("tripmine_recipient_work5");
            if(!row.get("sequence").getAsString().equals("80C3106B")||row.get("work").getAsInt()!=3||row.get("offset").getAsInt()!=5896
                ||!row.get("override").getAsString().equals("80C3A6F6"))throw new IOException("Actual recipient Work5 identity differs");
            byte[] work=HexFormat.of().parseHex(row.get("original_work").getAsString()),raw=HexFormat.of().parseHex(row.get("original_override").getAsString());
            var w=ByteBuffer.wrap(work).order(ByteOrder.LITTLE_ENDIAN);var b=ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN);
            if(work.length!=528||raw.length!=196||work[28]!=5||w.getInt(0x24)!=0x80C3A6F6||w.getLong(0x90)!=0||w.getLong(0xD8)!=0
                ||b.getInt(8)!=128||b.getInt(12)!=0||b.getShort(0x10+7*2)!=0)throw new IOException("Actual recipient stage7 selection differs");
            var actual=NativeSolarModelOverrideSources.source(0x80C3A6F6);
            if(actual.additional10()[7]!=0||actual.originalMaterials()[0]!=0x80C3A6F1)throw new IOException("Original source stage7 material not available");
            var strength=new NativeHudCurve(row.getAsJsonObject("strength").getAsJsonObject("expression"));if(strength.evaluate(.5f)[0]!=1f)throw new IOException("Actual source strength changed");
            return "80C3A6F1";
        }catch(IOException error){throw new UncheckedIOException("Selected Tripmine recipient Work5 contract required",error);}
    }
    static List<Overlay> overlays(NativeTripmineGrenadePresentation.Cast cast,boolean firstPerson){var out=new ArrayList<Overlay>();var mc=Minecraft.getInstance();if(mc.level==null)return List.of();
        for(var phase:cast.phases){if(phase.recipient==null||!phase.materialActive||phase.materialClock==null)continue;
            var e=mc.level.getEntity(phase.recipient.packet().targetId());if(!(e instanceof AbstractClientPlayer target)||target.isRemoved()||!target.isAlive()
                ||!target.getUUID().equals(phase.recipient.packet().targetUuid()))continue;
            if(firstPerson&&target!=mc.getCameraEntity())continue;
            if(NativeTripmineRequiredInputs.rejectMaterial(phase))continue;
            var clock=phase.materialClock;float age=clock.selectedDuration>0?Math.clamp(1-NativeSolarWorkClock.ticksToSeconds(clock.remainingTicks)/clock.selectedDuration,0,1):0;
            var inputs=new LinkedHashMap<String,float[]>();for(var ch:phase.channels().rows()){var v=ch.value();inputs.put(CHANNEL_HEX.toHexDigits(ch.name()),new float[]{Float.intBitsToFloat(v.xBits()),Float.intBitsToFloat(v.yBits()),Float.intBitsToFloat(v.zBits()),Float.intBitsToFloat(v.wBits())});}
            for(String required:List.of("414428AF","23F78DB7","9EAFCBCF","D3583E54"))if(!inputs.containsKey(required))throw new IllegalStateException("Unprovided selected target input: "+required);
            NativeSolarMcFrameBindings.scalar(inputs,"44:0:float",age);NativeSolarMcFrameBindings.scalar(inputs,"44:1:float",1);
            out.add(new Overlay(cast,target,phase,cast.resource().assets().tripmineMaterial,Map.copyOf(inputs)));
        }return List.copyOf(out);
    }
    record Draw(long frame,long cast,int target,String material,int submittedPasses,float normalizedMCWindow,float source414,double sourceAgeSeconds,int sourceRandomSeedEntityId,int sourceRandomValueBits,List<Integer> materialD358LaneBits){}
    static void frame(NativeTripmineGrenadePresentation.Cast cast,NativeSolarMcMeshRenderer meshes,NativeSolarMcSharedBindings.Frame shared,
            NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,boolean firstPerson)throws IOException{
        if(firstPerson&&!Minecraft.getInstance().options.getCameraType().isFirstPerson())return;
        for(var overlay:overlays(cast,firstPerson)){
            int actual=meshes.posedSurfaceSource(overlay.target(),cast.space(),overlay.material(),overlay.inputs(),shared,targets,scene,firstPerson);

        }
    }
    private NativeTripmineRecipientSurface(){}
}
