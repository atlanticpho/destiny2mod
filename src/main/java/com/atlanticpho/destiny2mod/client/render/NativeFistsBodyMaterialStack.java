package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarOwnedWorkCallbacks;
import com.google.gson.JsonObject;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;

/** Original four-slot arbitration on a resolved MC captured surface provider.
 * A source allocation identifies its request; it does not create a different
 * geometry provider on the same actual entity. Native9436 capture is separate. */
final class NativeFistsBodyMaterialStack {
    enum SourceOrigin { ROOT_CONTROLLED_ACTOR, WORK29_CREATED_WRAPPER, MC_MODEL_LINKED_CONTROLLED_ACTOR, SELECTED_RECIPIENT }
    record Target(Entity actualSequenceActor,LivingEntity actualTarget,NativeSolarMcSpace actualSourceSpace,String sourceTargetAllocation,String sourceContext,
                  SourceOrigin sourceOrigin,boolean nativeSelectedActorCaptured){
        Target{Objects.requireNonNull(actualSequenceActor);Objects.requireNonNull(actualTarget);Objects.requireNonNull(actualSourceSpace);Objects.requireNonNull(sourceOrigin);if(sourceTargetAllocation==null||sourceTargetAllocation.isBlank()||sourceContext==null||sourceContext.isBlank())throw new IllegalArgumentException("Actual selected target allocation/context required");}
        Key key(){return new Key(actualTarget,actualTarget.level());}
    }
    /** The existing MC capture aggregates this entity's posed body/armor and
     * hands. Share its adapter arbitration across real source requests, while
     * retaining each request's source context/space independently below. */
    record Key(LivingEntity actualTarget,Object actualLevel){
        @Override public boolean equals(Object other){return other instanceof Key key&&actualTarget==key.actualTarget&&actualLevel==key.actualLevel;}
        @Override public int hashCode(){return 31*System.identityHashCode(actualTarget)+System.identityHashCode(actualLevel);}
    }
    record Overlay(Target target,long paidCast,int sequence,int work,int sourceResource,int sourceStage,int actualPoolHandle,
                   String material,Map<String,float[]> inputs) {}
    private static final Map<Key,NativeFistsBodyMaterialStack> STACKS=new LinkedHashMap<>();
    private final Target target;
    private final NativeSolarModelOverrides.State provider=new NativeSolarModelOverrides.State(new int[4],new int[]{-1,-1,-1,-1});
    private final Map<Integer,Unit> entries=new LinkedHashMap<>();
    private record SelectedLayer(Unit unit, int handle, int stage) {
        Overlay sample(Map<String,float[]> inputs) {
            return new Overlay(unit.target, unit.paidCast, unit.sequence, unit.work, unit.resource,
                stage, handle, unit.posedMaterials.get(stage), inputs);
        }
    }
    private List<SelectedLayer> layers=List.of();
    private int nextHandle=1;
    private NativeFistsBodyMaterialStack(Target target){this.target=target;}
    /** Independent of the short startup Cast. The whole-skill renderer captures
     * each actual target once, then uses each Overlay.target.actualSourceSpace. */
    static List<Target> actualTargets(){return STACKS.values().stream().filter(s->s.provider.hasOccupiedSlot()).map(s->s.target).toList();}
    static boolean hasActiveMcSurface(){return STACKS.values().stream().anyMatch(s->s.provider.hasOccupiedSlot());}
    static boolean hasActiveMcSurface(LivingEntity actual){var stack=STACKS.get(new Key(actual,actual.level()));return stack!=null&&stack.provider.hasOccupiedSlot();}
    static void clear(String actualReason){for(var stack:new ArrayList<>(STACKS.values()))for(var unit:new ArrayList<>(stack.entries.values()))unit.end(actualReason);}
    /** A material override owns an actual MC surface. Its request ends when
     * that entity leaves the level; the independent source FX allocation may
     * still own particles, sound tails and its serialized parameter cells. */
    static void removed(Entity actualEntity,net.minecraft.world.level.Level actualLevel){
        if(!(actualEntity instanceof LivingEntity living))return;
        var key=new Key(living,actualLevel);var stack=STACKS.get(key);if(stack==null)return;
        for(var unit:new ArrayList<>(stack.entries.values()))unit.end("actual_MC_surface_owner_left_level");
        STACKS.remove(key,stack);
    }
    static List<Overlay> overlaysForActualTarget(Target target){var s=STACKS.get(target.key());return s==null?List.of():s.overlays();}
    static List<Map<String,Object>> snapshot(){var r=new ArrayList<Map<String,Object>>();for(var s:STACKS.values())for(var u:s.entries.values())r.add(u.snapshot());return List.copyOf(r);}
    private List<Overlay> overlays(){
        var overlays=new ArrayList<Overlay>(layers.size());
        for(var layer:layers){
            Map<String,float[]> inputs=null;
            for(var prior:overlays)if(prior.actualPoolHandle()==layer.handle()){inputs=prior.inputs();break;}
            overlays.add(layer.sample(inputs==null?layer.unit().inputs():inputs));
        }
        return overlays;
    }
    static boolean isSelected(Overlay overlay) {
        var stack=STACKS.get(overlay.target().key());
        if(stack==null)return false;
        return stack.layers.stream().anyMatch(layer->layer.handle()==overlay.actualPoolHandle()
                && layer.stage()==overlay.sourceStage() && layer.unit().target==overlay.target()
                && layer.unit().paidCast==overlay.paidCast && layer.unit().sequence==overlay.sequence()
                && layer.unit().work==overlay.work());
    }
    private static final int[] STAGES={0,7,8};
    private void selectLayers(){
        NativeSolarModelOverrides.Pool pool=this::entry;
        var slots=provider.originalDCBB0();
        var result=new ArrayList<SelectedLayer>();
        for(int stage:STAGES){
            // MC consumes the source primary replacement and additional
            // emission/distortion. +0C is not a per-stage replacement mask.
            // A source index of -1 is an absent entry, even when +08 has the
            // stage bit set. Other native views are not colour-view passes.
            int mask=1;
            for(int slot=0;slot<4;slot++){
                var handle=slots.get(slot).exactHandle();if(handle==-1)continue;
                var u=Objects.requireNonNull(entries.get(handle));
                if(!u.posedMaterials.containsKey(stage))continue;
                mask|=1<<(slot+(stage==0?1:5));
            }
            if(stage==0){
                var selected=provider.selectOriginal(stage,0,mask,pool);
                if(selected!=null)result.add(new SelectedLayer(Objects.requireNonNull(entries.get(selected.entry().exactHandle())),selected.entry().exactHandle(),stage));
                continue;
            }
            int additionalCount=Integer.bitCount((mask>>>5)&15);
            for(int pass=1;pass<=additionalCount;pass++){
                var selected=provider.selectOriginal(stage,pass,mask,pool);if(selected==null)continue;
                var u=Objects.requireNonNull(entries.get(selected.entry().exactHandle()));
                result.add(new SelectedLayer(u,selected.entry().exactHandle(),stage));
            }
        }
        layers=List.copyOf(result);
    }
    private NativeSolarModelOverrides.Entry entry(int handle){var u=Objects.requireNonNull(entries.get(handle),"Absent actual source material handle");return new NativeSolarModelOverrides.Entry(handle,u.definition,u.target.actualSequenceActor().getId(),u.work);}
    static NativeSolarModelOverrides.Definition originalDefinition(JsonObject source){
        int resource=Integer.parseUnsignedInt(source.get("source_resource").getAsString(),16);
        byte[] bytes=HexFormat.of().parseHex(source.get("original_definition").getAsString());var b=ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        if(b.getLong(0)!=bytes.length)throw new IllegalArgumentException("Incomplete original6CEF");
        short[] additional=new short[24],replacement=new short[24];
        for(int i=0;i<24;i++){additional[i]=b.getShort(0x10+i*2);replacement[i]=b.getShort(0x40+i*2);}
        int count=b.getInt(0x70),base=Math.toIntExact(0x88+b.getLong(0x78));int[] materials=new int[count];for(int i=0;i<count;i++)materials[i]=b.getInt(base+i*4);
        var definition=new NativeSolarModelOverrides.Definition(resource,b.getInt(8),b.getInt(12),additional,replacement,materials,b.getFloat(0x84),b.getInt(0x80));
        return definition;
    }
    record SourceDefinition(int sequence,int work,int resource,SourceOrigin origin,String sha,boolean includeAttachments,List<String> requiredKeys,
                            NativeSolarModelOverrides.Definition material,Map<Integer,String> posedMaterials) {}
    static SourceDefinition prepare(JsonObject source,NativeSolarSourceAssets assets) throws java.io.IOException {
        int sequence=Integer.parseUnsignedInt(source.get("sequence").getAsString(),16),work=source.get("work").getAsInt();
        int resource=Integer.parseUnsignedInt(source.get("source_resource").getAsString(),16);
        var origin=source.has("selected_recipient")&&source.get("selected_recipient").getAsBoolean()?SourceOrigin.SELECTED_RECIPIENT
            :sequence==0x80A5B63E?SourceOrigin.WORK29_CREATED_WRAPPER
            :source.has("native_target_is_actual_created_wrapper_actor_not_inferred_paid_player")
                &&source.get("native_target_is_actual_created_wrapper_actor_not_inferred_paid_player").getAsBoolean()
                ?SourceOrigin.MC_MODEL_LINKED_CONTROLLED_ACTOR:SourceOrigin.ROOT_CONTROLLED_ACTOR;
        var sha=source.getAsJsonObject("work_source").get("sha256").getAsString();
        var keys=new ArrayList<String>();for(var k:source.getAsJsonArray("required_object_channel_keys"))keys.add(k.getAsString());
        String raw=source.get("original_work").getAsString();
        boolean includeAttachments=HexFormat.fromHexDigits(raw,0x49*2,0x49*2+2)!=0;
        var definition=originalDefinition(source);
        var posedMaterials=new LinkedHashMap<Integer,String>();
        var additional=definition.additional10();var replacement=definition.replacement40();
        for(int stage:STAGES){
            if((definition.mask8()&(1<<stage))==0)continue;
            int index=stage==0?replacement[stage]:additional[stage];
            if(index==-1)continue;
            var bundle=definition.originalMaterialBundle5(index);
            posedMaterials.put(stage,NativeSolarMcMeshRenderer.selectMcPosedMaterial(assets,bundle,stage));
        }
        assets.registerPosedSurfaceMaterials(posedMaterials);
        return new SourceDefinition(sequence,work,resource,origin,sha,includeAttachments,List.copyOf(keys),definition,Map.copyOf(posedMaterials));
    }
    static final class Unit implements NativeSolarOwnedWorkCallbacks.Bridge5 {
        private final long paidCast;private final int sequence,work,resource;private final String sourceWorkSha;
        private final List<String> requiredObjectKeys;private java.util.function.Supplier<Map<String,float[]>> actualMaterialInputs;
        private final NativeSolarModelOverrides.Definition definition;
        private final SourceOrigin expectedOrigin;
        private final boolean includeAttachments;
        private final Map<Integer,String> posedMaterials;
        private final NativeSolarOwnedWorkCallbacks.State5 state=new NativeSolarOwnedWorkCallbacks.State5(-1,0);
        private NativeFistsBodyMaterialStack stack;private Target target;private NativeSolarWorkClock.State clock;
        private boolean started;private int starts,ends;private long startFrame=-1,endFrame=-1;private String reason="not_started";
        Unit(long actualPaidCast,SourceDefinition source){
            paidCast=actualPaidCast;sequence=source.sequence();work=source.work();resource=source.resource();
            expectedOrigin=source.origin();includeAttachments=source.includeAttachments();sourceWorkSha=source.sha();requiredObjectKeys=source.requiredKeys();definition=source.material();posedMaterials=source.posedMaterials();
        }
        void start(Target actualSelectedTarget,NativeSolarWorkClock.State actualClock){
            if(!requiredObjectKeys.isEmpty())throw new IllegalStateException("Actual source object-channel inputs required for this material Work: "+requiredObjectKeys);
            start(actualSelectedTarget,actualClock,Map::of);
        }
        void start(Target actualSelectedTarget,NativeSolarWorkClock.State actualClock,java.util.function.Supplier<Map<String,float[]>> actualSourceInputs){
            actualMaterialInputs=Objects.requireNonNull(actualSourceInputs);
            if(started)throw new IllegalStateException("A source Work instance starts once");target=Objects.requireNonNull(actualSelectedTarget);clock=Objects.requireNonNull(actualClock);
            if(target.sourceOrigin()!=expectedOrigin)throw new IllegalArgumentException("Different controlled-actor adapter domain");
            if(target.actualTarget().isRemoved()){
                started=true;reason="actual_MC_surface_owner_absent_at_start";
                return;
            }
            stack=STACKS.computeIfAbsent(target.key(),k->new NativeFistsBodyMaterialStack(target));started=true;starts++;startFrame=GuardianPoseSockets.frame();reason="active_original_Work5";
            NativeSolarOwnedWorkCallbacks.start5(state,new NativeSolarOwnedWorkCallbacks.Owner(paidCast,sequence,work),resource,target.actualSequenceActor().getId(),target.actualTarget().getId(),includeAttachments,new NativeSolarOwnedWorkCallbacks.Clock(clock.selectedDuration,clock.remainingTicks==-1,clock.remainingTicks==-1?-1:NativeSolarWorkClock.ticksToSeconds(clock.remainingTicks)),this);
        }
        void end(String actualReason){if(!active())return;reason=Objects.requireNonNull(actualReason);NativeSolarOwnedWorkCallbacks.end5(state,target.actualTarget().getId(),includeAttachments,this);ends++;endFrame=GuardianPoseSockets.frame();if(stack.entries.isEmpty())STACKS.remove(target.key(),stack);}
        boolean active(){return state.sourcePoolHandle18()!=-1&&stack!=null&&stack.entries.get(state.sourcePoolHandle18())==this;}
        List<Overlay> overlays(){return active()?stack.overlays():List.of();}
        Key actualTargetKey(){return target==null?null:target.key();}
        private Map<String,float[]> inputs(){
            float remaining=NativeSolarWorkClock.ticksToSeconds(clock.remainingTicks),age=clock.selectedDuration>0?Math.clamp(1-remaining/clock.selectedDuration,0,1):0;
            var r=new LinkedHashMap<String,float[]>();var actual=Objects.requireNonNull(actualMaterialInputs.get());for(var pair:actual.entrySet())r.put(pair.getKey(),pair.getValue().clone());for(var key:requiredObjectKeys){var v=r.get(key);if(v==null||v.length!=4)throw new IllegalStateException("Unbound actual Fists material input "+key);for(float f:v)if(!Float.isFinite(f))throw new IllegalStateException("Nonfinite actual Fists material input "+key);}
            NativeSolarMcFrameBindings.scalar(r,"44:0:float",age);NativeSolarMcFrameBindings.scalar(r,"44:1:float",Float.intBitsToFloat(0x3f800000));return Map.copyOf(r);
        }
        Map<String,Object> snapshot(){var r=new LinkedHashMap<String,Object>();r.put("paid_cast",paidCast);r.put("sequence",String.format("%08X",sequence));r.put("work",work);r.put("source_resource",String.format("%08X",resource));r.put("source_work_sha256",sourceWorkSha);r.put("source_actor_selector",255);r.put("required_object_channel_keys",requiredObjectKeys);r.put("actual_material_inputs_supplied",actualMaterialInputs!=null);r.put("active",active());r.put("starts",starts);r.put("ends",ends);r.put("reason",reason);r.put("start_frame",startFrame);r.put("end_frame",endFrame);r.put("MC_pool_handle",state.sourcePoolHandle18());r.put("source_priority",definition.priority84());if(target!=null){r.put("actual_sequence_actor",target.actualSequenceActor().getId());r.put("actual_sequence_actor_uuid",target.actualSequenceActor().getUUID().toString());r.put("actual_target",target.actualTarget().getId());r.put("actual_target_uuid",target.actualTarget().getUUID().toString());r.put("actual_target_allocation",target.sourceTargetAllocation());r.put("actual_target_context",target.sourceContext());r.put("source_target_origin",target.sourceOrigin().name());r.put("geometry_provider","actual resolved MC LivingEntity posed surface");r.put("native_selected_actor_captured",target.nativeSelectedActorCaptured());}if(stack!=null)r.put("shared_actual_target_slots",stack.provider.originalDCBB0());if(clock!=null){r.put("source_selected_duration",clock.selectedDuration);r.put("source_remaining_ticks",clock.remainingTicks);}r.put("native9436_or_registration_gate_recovered",false);r.put("material_entry_is_pixel_evidence",false);r.put("whole_skill_complete",false);return r;}
        public int allocateOriginalPoolEntry(){return stack.nextHandle++;}
        public void storeOriginalPoolEntry(int handle,int source,int actor,int originalWork){if(source!=resource||actor!=target.actualSequenceActor().getId()||originalWork!=work||stack.entries.putIfAbsent(handle,this)!=null)throw new IllegalArgumentException("Changed actual material target/handle");}
        public void original344010(int handle,int actor,boolean attachments){if(actor!=target.actualTarget().getId()||attachments!=includeAttachments)throw new IllegalArgumentException("Different original target provider");if(stack.provider.appendOriginal(handle,0,0,stack::entry)>=0)stack.selectLayers();}
        public void original3442D0(int handle,int actor,boolean attachments){if(actor!=target.actualTarget().getId()||attachments!=includeAttachments)throw new IllegalArgumentException("Different original target provider");stack.provider.removeOriginal(handle);stack.selectLayers();}
        public void original294000(int handle){if(stack.entries.remove(handle)!=this)throw new IllegalStateException("Missing actual source material handle");}
    }
}
