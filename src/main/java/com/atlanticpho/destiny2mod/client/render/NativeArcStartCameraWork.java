package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.combat.NativeArcStartCameraProfile;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;

/** MC paid-root dispatch into two original Work21 time windows. Native creator,
 * camera priority, world anchor, FOV and blends remain outside this admission.
 * The read-only selector never advances the source timeline or samples a pose. */
public final class NativeArcStartCameraWork {
    private record Key(UUID owner,long cast,int sequence,int work) {}
    private static final class Entry {
        final Key key;final AbstractClientPlayer owner;final NativeArcStartCameraProfile.Definition definition;
        final long started;final String selection;boolean active=true;long sourceTick,ended=-1;String reason="original_Work21_start";
        long appliedFrame=-1,appliedSourceTick=-1;float appliedPitch;
        Entry(Key key,AbstractClientPlayer owner,long sourceTick){this.key=key;this.owner=owner;definition=NativeArcStartCameraProfile.definition(key.sequence(),key.work());selection="MC_paid_F_original_Work21_"+java.util.HexFormat.of().withUpperCase().toHexDigits(key.sequence())+"_W"+key.work();started=sourceTick;this.sourceTick=sourceTick;}
    }
    public record Selection(String track,String selection,long cast,int sequence,int work,
                            com.atlanticpho.destiny2mod.combat.NativeThirdPersonCameraProfile.Sample sample,
                            Object requestIdentity,float transitionSeconds,long inventory) {}
    private static final Map<Key,Entry> ENTRIES=new LinkedHashMap<>();
    private static Object world;
    private static void sync(){var actual=Minecraft.getInstance().level;if(world!=actual){ENTRIES.clear();world=actual;}
        // Lifetime follows actual owner membership. A departed entity cannot
        // leave a persistent terminal entry behind in this client world.
        if(actual!=null)ENTRIES.entrySet().removeIf(x->x.getValue().owner.isRemoved()||x.getValue().owner.level()!=actual
            ||actual.getEntity(x.getValue().owner.getId())!=x.getValue().owner);
    }
    private static Key key(AbstractClientPlayer owner,long cast,int sequence,int work){return new Key(owner.getUUID(),cast,sequence,work);}
    static void begin(AbstractClientPlayer owner,long cast,int sequence,int work,long tick){
        sync();if(world==null||owner.level()!=world||cast<=0)throw new IllegalStateException("Actual paid Arc camera owner required");
        var key=key(owner,cast,sequence,work);if(ENTRIES.containsKey(key))throw new IllegalStateException("Repeated source camera Work start");
        // The next actual paid cast replaces this owner's old terminal
        // receipt. Keep currently active Works, including ambiguity, intact.
        ENTRIES.entrySet().removeIf(x->x.getValue().owner==owner&&!x.getValue().active);
        ENTRIES.put(key,new Entry(key,owner,tick));
        if(sequence==0x80C3D860&&work==1)NativeFistsActionCamera.startupBegin(owner,cast,tick);
    }
    static void progress(AbstractClientPlayer owner,long cast,int sequence,int work,long tick){var e=ENTRIES.get(key(owner,cast,sequence,work));if(e!=null&&e.active&&e.owner==owner)e.sourceTick=tick;if(sequence==0x80C3D860&&work==1)NativeFistsActionCamera.startupProgress(owner,cast,tick);}
    static void end(AbstractClientPlayer owner,long cast,int sequence,int work,long tick,String reason){sync();var e=ENTRIES.get(key(owner,cast,sequence,work));if(e!=null&&e.active){e.active=false;e.sourceTick=tick;e.ended=tick;e.reason=reason;}if(sequence==0x80C3D860&&work==1)NativeFistsActionCamera.startupEnd(owner,cast,tick,reason);}
    static void retire(AbstractClientPlayer owner, long cast, int sequence, int work, long tick) {
        end(owner, cast, sequence, work, tick, "source_presentation_released");
        ENTRIES.remove(key(owner, cast, sequence, work));
    }
    public static Selection select(AbstractClientPlayer owner,float pitch){
        sync();if(world==null||owner.level()!=world||owner.isRemoved()||!owner.isAlive())return null;
        long thunderPaid=NativeThundercrashStartPresentation.activePaid(owner);
        if(thunderPaid!=0){var thunder=NativeFistsActionCamera.select(owner,thunderPaid,pitch);if(thunder.hasOriginalRequest())return thunder.selection();}
        var daybreak=NativeFistsActionCamera.activeForInventory(owner,com.atlanticpho.destiny2mod.network.DaybreakFxPacket.INVENTORY,pitch);
        if(daybreak!=null)return daybreak;
        var actualFists=NativeFistsActionCamera.select(owner,pitch);
        if(actualFists.hasOriginalRequest()){
            var actual=actualFists.selection();
            if(actual!=null){var original=ENTRIES.get(key(owner,actual.cast(),actual.sequence(),actual.work()));if(original!=null){original.appliedFrame=GuardianPoseSockets.frame();original.appliedPitch=pitch;original.appliedSourceTick=original.sourceTick;}}
            return actual;
        }
        var surge=NativeArcGrenadePhases.surgeCamera(owner,pitch);
        if(surge!=null)return surge;
        long parent=GuardianActionIdentity.cast(GuardianActionClient.actionInstance(owner));int kind=GuardianActionClient.actionKind(owner);Entry selected=null;
        for(var e:ENTRIES.values())if(e.active&&e.owner==owner&&GuardianActionIdentity.cast(e.key.cast())==parent){
            // Fists is selected above by its paid Work owner, including its
            // ending sequence. Do not admit it a second time by body action.
            boolean action=e.definition.inventory()==119041298L&&kind>=17&&kind<=19;
            if(!action)continue;
            // Native inter-camera priority is unresolved. Do not arbitrarily
            // choose one when more than one real source Work is eligible.
            if(selected!=null)return null;selected=e;
        }
        if(selected==null)return null;selected.appliedFrame=GuardianPoseSockets.frame();selected.appliedPitch=pitch;selected.appliedSourceTick=selected.sourceTick;
        return new Selection(selected.definition.track(),selected.selection,
            selected.key.cast(),selected.key.sequence(),selected.key.work(),NativeArcStartCameraProfile.sample(selected.definition,pitch),null,0,selected.definition.inventory());
    }
    public static List<Map<String,Object>> snapshot(){
        sync();var out=new ArrayList<Map<String,Object>>();for(var e:ENTRIES.values()){
            var r=new LinkedHashMap<String,Object>();r.put("owner",e.owner.getId());r.put("owner_uuid",e.key.owner().toString());r.put("cast",e.key.cast());r.put("parent_cast",GuardianActionIdentity.cast(e.key.cast()));
            r.put("inventory_hash",e.definition.inventory());r.put("source_sequence",java.util.HexFormat.of().withUpperCase().toHexDigits(e.key.sequence()));r.put("source_work",e.key.work());r.put("source_track",e.definition.track());
            r.put("active",e.active);r.put("started_source_tick",e.started);r.put("source_tick",e.sourceTick);r.put("ended_source_tick",e.ended);r.put("reason",e.reason);
            r.put("selected_camera_frame",e.appliedFrame);r.put("selected_source_tick",e.appliedSourceTick);r.put("selected_actual_pitch",e.appliedPitch);r.put("MC_paid_root_phase",true);r.put("MC_eye_anchor_collision",true);r.put("native_creator_or_priority_recovered",false);out.add(r);
        }return List.copyOf(out);
    }
    private NativeArcStartCameraWork(){}
}
