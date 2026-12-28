package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;

/** The admitted weapon_down request owns a reversible MC equipment lease.
 * Native action lookup, unknown B5EFE5F7 and the kind19 component operation
 * remain separate consumers. This does not select a substitute body clip,
 * change super budgets or treat camera perspective as a native equipment flag. */
public final class NativeFistsWholeEquipmentHost {
    private record Key(UUID owner,long rawPaid) {}
    private static Object level;
    private static final Map<Key,Unit> LEASES=new LinkedHashMap<>();
    interface RemainingOperations {
        /** Must be bound to a concrete operation before WholeScene is enabled. */
        boolean actionB5EFE5F7Bound();
        boolean componentKind19Selector0Bound();
        NativeSolarSequenceOwner.Callbacks actionB5EFE5F7(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock);
        NativeSolarSequenceOwner.Callbacks componentKind19Selector0(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock);
        void endPaidOwner(String reason);
        void hardStop(String reason);
        boolean released();
        Map<String,Object> snapshot();
    }
    static final class Unit {
        private final AbstractClientPlayer owner;
        private final long rawPaid,parent;
        private final RemainingOperations remaining;
        private final List<Map<String,Object>> requests=new ArrayList<>();
        private boolean weaponDown,closed;
        Unit(AbstractClientPlayer actualOwner,long actualRawPaid){this(actualOwner,actualRawPaid,new McPaidOperations(actualOwner,actualRawPaid));}
        Unit(AbstractClientPlayer actualOwner,long actualRawPaid,RemainingOperations actualOperations){
            owner=Objects.requireNonNull(actualOwner);rawPaid=actualRawPaid;parent=GuardianActionIdentity.cast(rawPaid);remaining=Objects.requireNonNull(actualOperations);
            if(parent<=0||!remaining.actionB5EFE5F7Bound()||!remaining.componentKind19Selector0Bound())throw new IllegalStateException("Concrete original Fists action and component-operation consumers required");
        }
        NativeSolarSequenceOwner.Callbacks create(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){
            if(closed)throw new IllegalStateException("Actual paid equipment owner already closed");
            if(work.kind()==19&&work.index()==4)return requireStart(remaining.componentKind19Selector0(work,clock));
            if(work.kind()!=18||(work.index()!=0&&work.index()!=3))throw new IllegalArgumentException("Not an owned original Fists equipment Work");
            var source=work.source();var action=source.getAsJsonObject("action");
            if(action==null||action.get("actor_selector").getAsInt()!=255)throw new IllegalArgumentException("Actual root actor255 required");
            int name=Integer.parseUnsignedInt(action.get("action").getAsString(),16);
            if(work.index()==3){if(name!=0xB5EFE5F7)throw new IllegalArgumentException("Different original Work3 action");return requireStart(remaining.actionB5EFE5F7(work,clock));}
            if(name!=0x13D833A4||Integer.parseUnsignedInt(source.get("flags").getAsString(),16)!=0x30)throw new IllegalArgumentException("Different original indefinite weapon_down request");
            return new NativeSolarSequenceOwner.Callbacks(null,(i,s,t)->{
                sync();if(!actualOwnerLive())return;
                weaponDown=true;LEASES.put(new Key(owner.getUUID(),rawPaid),this);record("start",t);
            },(i,s)->release("original_Work18_end"),(i,s)->release("original_Work18_stop"),null,null);
        }
        private static NativeSolarSequenceOwner.Callbacks requireStart(NativeSolarSequenceOwner.Callbacks value){if(value==null||!value.hasStart08())throw new IllegalStateException("Actual original equipment operation is not bound");return value;}
        private boolean actualOwnerLive(){var mc=Minecraft.getInstance();return !closed&&mc.level!=null&&owner.level()==mc.level&&mc.level.getEntity(owner.getId())==owner&&owner.isAlive()&&!owner.isRemoved();}
        private void record(String operation,Float elapsed){var r=new LinkedHashMap<String,Object>();r.put("operation",operation);r.put("owner",owner.getId());r.put("owner_uuid",owner.getUUID().toString());r.put("raw_paid_cast",rawPaid);r.put("parent_cast",parent);r.put("sequence","80C3D860");r.put("work",0);r.put("action","13D833A4");r.put("name","weapon_down");if(elapsed!=null)r.put("actual_source_elapsed",elapsed);r.put("actual_frame",GuardianPoseSockets.frame());r.put("MC_equipment_suppression_lease",true);r.put("native_action_registry_executed",false);requests.add(Map.copyOf(r));}
        private void release(String reason){if(!weaponDown)return;weaponDown=false;LEASES.remove(new Key(owner.getUUID(),rawPaid),this);record(reason,null);}
        void endPaidOwner(String reason){release(reason);remaining.endPaidOwner(reason);}
        void hardStop(String reason){release(reason);closed=true;remaining.hardStop(reason);}
        boolean released(){return !weaponDown&&remaining.released();}
        Map<String,Object> snapshot(){var r=new LinkedHashMap<String,Object>();r.put("weapon_down_active",weaponDown);r.put("closed",closed);r.put("requests",List.copyOf(requests));r.put("other_original_operations",remaining.snapshot());r.put("MC_adapter",true);r.put("native_action_lookup_and_kind19_semantics_recovered",false);return r;}
    }
    /** Explicit MC equipment/action counterpart. The actual paid packet and
     * GuardianActionClient already own Fists body clips and SuperClient owns
     * normal view restoration. A source request reaches those real hosts; it
     * does not install an invented B5 clip or assert a native registry result. */
    private static final class McPaidOperations implements RemainingOperations {
        private final AbstractClientPlayer owner;private final long rawPaid,parent;
        private long received;private boolean closed;
        McPaidOperations(AbstractClientPlayer actualOwner,long actualRawPaid){owner=Objects.requireNonNull(actualOwner);rawPaid=actualRawPaid;parent=GuardianActionIdentity.cast(rawPaid);}
        public boolean actionB5EFE5F7Bound(){return true;}
        public boolean componentKind19Selector0Bound(){return true;}

        public NativeSolarSequenceOwner.Callbacks actionB5EFE5F7(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){return new NativeSolarSequenceOwner.Callbacks(null,(i,c,t)->received++,(i,c)->received++,(i,c)->received++,null,null);}
        public NativeSolarSequenceOwner.Callbacks componentKind19Selector0(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){return new NativeSolarSequenceOwner.Callbacks(null,(i,c,t)->received++,null,null,null,null);}
        public void endPaidOwner(String reason){received++;closed=true;}
        public void hardStop(String reason){if(!closed)received++;closed=true;}
        public boolean released(){return closed;}
        public Map<String,Object> snapshot(){return Map.of("consumer","existing actual paid GuardianActionClient clips and MC equipment/view lifecycle","request_count",received,"closed",closed,"native_B5_clip_or_component_method6_semantics_verified",false,"MC_adapter",true);}
    }
    private static void sync(){var actual=Minecraft.getInstance().level;if(level==actual)return;level=actual;for(var unit:List.copyOf(LEASES.values()))unit.hardStop("actual_world_changed");LEASES.clear();}
    /** Narrow held-item/shoot/interaction consumers use this, not SuperClient.active:
     * the source equipment request must not manufacture super budget or movement state. */
    public static boolean suppressesEquipment(LivingEntity actual){sync();if(actual==null)return false;for(var unit:List.copyOf(LEASES.values())){if(!unit.actualOwnerLive()){unit.hardStop("actual_equipment_owner_retired");continue;}if(unit.owner==actual&&unit.weaponDown)return true;}return NativeFistsEquipmentRequests.suppressesEquipment(actual);}
    static void clear(String reason){for(var unit:List.copyOf(LEASES.values()))unit.hardStop(reason);LEASES.clear();level=null;NativeFistsEquipmentRequests.clear(reason);NativeFistsHudOwnership.clear(reason);}
    private NativeFistsWholeEquipmentHost(){}
}
