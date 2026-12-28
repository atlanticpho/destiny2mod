package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** All source Work18/19 MC counterparts. Known weapon_down creates a real,
 * scoped held/shoot/interaction suppression lease; source action names whose
 * native registry remains unresolved reach the existing actual paid Fists
 * action/equipment host, without substituting an invented source clip. */
final class NativeFistsEquipmentRequests {
    interface Host {
        LivingEntity actualEquipmentOwner();Entity actualSelectedActor();
        long actualPaidCast();long actualSequenceAllocation();int sourceSequence();
        String actualSourceContext();long sourceNow();
        float applyBodyRequest(int sourceAction,boolean holdLast,float elapsedSeconds);
    }
    private static final Set<Unit> LEASES=new LinkedHashSet<>();private static Object level;
    private static void sync(){var actual=Minecraft.getInstance().level;if(level!=actual){level=actual;for(var unit:List.copyOf(LEASES))unit.close("actual_world_changed");LEASES.clear();}}
    static boolean suppressesEquipment(LivingEntity actual){sync();for(var unit:List.copyOf(LEASES)){if(!unit.live()){unit.close("actual_equipment_owner_retired");continue;}if(unit.host.actualEquipmentOwner()==actual&&!unit.weaponDownWorks.isEmpty())return true;}return false;}
    static void clear(String reason){for(var unit:List.copyOf(LEASES))unit.close(reason);LEASES.clear();level=null;}
    static final class Unit implements NativeFistsWholeStartupEvents.OwnedConsumer {
        interface Sources {
            com.google.gson.JsonObject definition(int sequence,int work,int kind);
            NativeFistsHudOwnership.Unit hud(Host host,int work);
        }
        private static final Sources FISTS=new Sources(){
            public com.google.gson.JsonObject definition(int sequence,int work,int kind){return NativeFistsHudEquipmentSources.require(sequence,work,kind);}
            public NativeFistsHudOwnership.Unit hud(Host host,int work){return new NativeFistsHudOwnership.Unit(host.actualEquipmentOwner(),host.actualPaidCast(),host.actualSequenceAllocation(),host.sourceSequence(),work,host.actualSourceContext(),host::sourceNow);}
        };
        private final Sources sources;
        private final Host host;private final Set<Integer> weaponDownWorks=new LinkedHashSet<>();private final Map<Integer,NativeFistsHudOwnership.Unit> HUD=new LinkedHashMap<>();private long requests;private boolean closed;
        Unit(Host actual){this(actual,FISTS);}
        Unit(Host actual,Sources prepared){sources=Objects.requireNonNull(prepared);host=Objects.requireNonNull(actual);Objects.requireNonNull(host.actualEquipmentOwner());Objects.requireNonNull(host.actualSourceContext());}
        private boolean live(){var mc=Minecraft.getInstance();var owner=host.actualEquipmentOwner();return !closed&&mc.level!=null&&owner.level()==mc.level&&mc.level.getEntity(owner.getId())==owner&&owner.isAlive()&&!owner.isRemoved();}
        NativeSolarSequenceOwner.Callbacks create(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){
            var source=sources.definition(host.sourceSequence(),work.index(),work.kind());if(source.get("offset").getAsInt()!=work.source().get("offset").getAsInt()||!source.get("flags").getAsString().equals(work.source().get("flags").getAsString()))throw new IllegalArgumentException("Different original equipment callback declaration");
            if(work.kind()==14){var unit=sources.hud(host,work.index());HUD.put(work.index(),unit);return unit.callbacks(work,clock);}
            if(work.kind()==19){if(source.get("runtime_initial_selector18").getAsInt()!=255||source.get("runtime_selector_live_publisher_recovered").getAsBoolean())throw new IllegalArgumentException("Original serialized kind19 runtime/live boundary changed");return new NativeSolarSequenceOwner.Callbacks(null,(i,c,t)->requests++,null,null,null,null);}
            if(work.kind()!=18||source.get("actor_selector").getAsInt()!=255)throw new IllegalArgumentException("Only actual actor255 action requests declared");
            int action=Integer.parseUnsignedInt(source.get("action").getAsString(),16);
            boolean holdLast=source.get("source_hold_last").getAsBoolean();
            return new NativeSolarSequenceOwner.Callbacks(null,(i,c,t)->{
                sync();if(!live())return;
                if(action==0x13D833A4){weaponDownWorks.add(work.index());LEASES.add(this);}
                else bodyStarted(c,host.applyBodyRequest(action,holdLast,t),t,holdLast);
                requests++;
            },(i,c)->endAction(work.index()),(i,c)->endAction(work.index()),null,null);
        }
        private void endAction(int work){weaponDownWorks.remove(work);if(weaponDownWorks.isEmpty())LEASES.remove(this);requests++;}
        private Map<String,Object> actualHost(){var owner=host.actualEquipmentOwner();var selected=host.actualSelectedActor();int kind=GuardianActionClient.actionKind(owner);long instance=GuardianActionClient.actionInstance(owner);var r=new LinkedHashMap<String,Object>();r.put("actual_MC_equipment_owner",owner.getId());r.put("actual_selected_actor",selected==null?-1:selected.getId());r.put("actual_action_kind",kind);r.put("actual_action_instance",instance);r.put("actual_action_same_paid_Fists",Set.of(10,11,12,13,16).contains(kind)&&GuardianActionIdentity.cast(instance)==GuardianActionIdentity.cast(host.actualPaidCast()));r.put("actual_action_same_paid_owner",instance!=0&&GuardianActionIdentity.cast(instance)==GuardianActionIdentity.cast(host.actualPaidCast()));r.put("actual_MC_camera_type",Minecraft.getInstance().options.getCameraType().name());r.put("actual_frame",GuardianPoseSockets.frame());r.put("actual_source_tick",host.sourceNow());r.put("actual_weapon_down_work_set",List.copyOf(weaponDownWorks));r.put("MC_action_and_equipment_host",true);r.put("native_action_registry_executed",false);return Map.copyOf(r);}
        public void frame(long actualSourceNow){}
        public void endPaidOwner(String reason){close(reason);}
        public void hardStop(String reason){close(reason);}
        void close(String reason){if(closed)return;closed=true;weaponDownWorks.clear();LEASES.remove(this);for(var unit:HUD.values())unit.close(reason);}
        public boolean released(){return closed&&weaponDownWorks.isEmpty()&&HUD.values().stream().noneMatch(NativeFistsHudOwnership.Unit::active);}
        public Map<String,Object> snapshot(){var rows=new ArrayList<Map<String,Object>>();for(var unit:HUD.values())rows.add(unit.snapshot());return Map.of("request_count",requests,"actual_host",actualHost(),"actual_HUD",rows,"weapon_down_works",List.copyOf(weaponDownWorks),"closed",closed,"native_equipment_action_registry_recovered",false,"MC_adapter",true);}
    }
    /** 339B50 publishes the action completion timer after Work flags10's
     * initial indefinite clock. Source+2A sets runtime bit2:713343..713398
     * clamps playback at its end and retains the request until its owner ends.
     * The MC recipient supplies the prepared source clip's actual time range. */
    static void bodyStarted(NativeSolarWorkClock.State clock,float sourceSeconds,float elapsed,boolean holdLast){
        clock.selectedDuration=sourceSeconds;
        clock.remainingTicks=holdLast?NativeSolarWorkClock.INDEFINITE:
                com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(Math.max(0,sourceSeconds-elapsed));
    }
    private NativeFistsEquipmentRequests(){}
}
