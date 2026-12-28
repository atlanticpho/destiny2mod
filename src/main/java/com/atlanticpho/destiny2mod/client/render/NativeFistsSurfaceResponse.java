package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.google.gson.*;
import java.io.IOException;
import java.nio.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Current1726D10 ->1723C70 ->721790/14392E0 ->71FA60/14383F0.
 * Actual MC collision/material quantities replace Havok objects. The original
 * source ranges, material keys, declaration order, selectors and child set are
 * retained. No source row is selected merely to make a test draw something. */
final class NativeFistsSurfaceResponse {
    private static final java.util.HexFormat HEX=java.util.HexFormat.of().withUpperCase();
    record Definition(int sequence,int work,int offset,int resource,int selector,int route,
            Vec3 localRayOffset,float rayStart,float rayLength,JsonObject tree,boolean includeWater) {
        float[] start(NativeSolarWork33.Pose pose,float[] direction){
            var start=pose.positionScale();
            if(localRayOffset.lengthSqr()!=0){
                float scale=start[3];
                float[] local={(float)localRayOffset.x*scale,(float)localRayOffset.y*scale,(float)localRayOffset.z*scale,0};
                var offset=NativeSolarSpawnTransform.rotate(pose.rotation(),local);
                for(int i=0;i<3;i++)start[i]+=offset[i];
            }
            for(int i=0;i<3;i++)start[i]+=direction[i]*rayStart;
            return start;
        }
    }
    private static Definition installed;
    static Definition prepare(int sequence,int work,int offset,byte[] raw,JsonObject tree,boolean includeWater)throws IOException {
        var source=ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN);
        return new Definition(sequence,work,offset,source.getInt(0x30),Byte.toUnsignedInt(source.get(0x24)),
                source.getInt(0x68),new Vec3(source.getFloat(0x50),source.getFloat(0x54),source.getFloat(0x58)),source.getFloat(0x60),source.getFloat(0x64),tree.deepCopy(),includeWater);
    }
    static void install(NativeSolarSourceAssets assets)throws IOException {
        var actual=assets.parameter("arc_fists_surface_impact_source_selection");
        byte[] sourceWork128=null;for(var value:assets.parameter("arc_fists_all_action_Work_contracts").getAsJsonArray("works")){var row=value.getAsJsonObject();if(row.get("sequence").getAsString().equals("80C3B94E")&&row.get("work").getAsInt()==0){sourceWork128=HexFormat.of().parseHex(row.get("original_work_bytes").getAsString());}}
        installed=prepare(0x80C3B94E,0,5856,sourceWork128,actual,true);
    }
    static void clearSources(){installed=null;}
    interface Host {
        int sequence();long actualSourceOwner();long actualPaidCast();long actualCauseEvent();
        LivingEntity actualControlledSourceActor();NativeSolarMcSpace space();NativeSolarFloatMath math();
        List<NativeSolarWork33.Pose> actualSourceFrames(int selector);
        NativeSolarWork33.Pose actualSelectedActorFrame();
        NativeFistsWholeAudio.Unit audio();
        void enqueueActualSurfaceCreator(Runnable actualOperation);
        boolean actualAllocationRetired();
        void allocateActualSurfaceChild(int originalWrapper,NativeSolarWork16.Frame actualFrame,
            Map<Integer,NativeSolarWork33.Pose> actualExternalFrames,Map<String,float[]> actualCreationNamespace,
            Map<String,Object> actualSourceReceipt);
    }
    private record Pending(NativeThermiteSourceTimeline.Work work,int offset,int selector,
            NativeSolarWork16.Frame rawFrame,Map<Integer,NativeSolarWork33.Pose> external,
            List<Integer> materialChain,Map<String,Object> collision) {}
    private final Host host;private final List<Map<String,Object>> facts=new ArrayList<>();
    private final Map<Integer,Definition> definitions;
    private final Set<Integer> leased=new LinkedHashSet<>();private final Map<Integer,Pending> pending=new LinkedHashMap<>();
    private boolean stopped;
    NativeFistsSurfaceResponse(Host actualHost){this(actualHost,Map.of(0,Objects.requireNonNull(installed)));}
    NativeFistsSurfaceResponse(Host actualHost,Map<Integer,Definition> prepared){host=Objects.requireNonNull(actualHost);definitions=Map.copyOf(prepared);}
    NativeSolarSequenceOwner.Callbacks create(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){
        var source=definitions.get(work.index());
        if(work.kind()!=30||source==null||host.sequence()!=source.sequence())throw new IllegalArgumentException("Actual selected Work30 required");
        return new NativeSolarSequenceOwner.Callbacks(null,(index,state,elapsed)->start(work),null,null,null,null);
    }
    private void start(NativeThermiteSourceTimeline.Work work){
        if(stopped||host.actualAllocationRetired())return;
        var original=definitions.get(work.index());int offset=original.offset();
        var poses=host.actualSourceFrames(original.route());if(poses.size()!=1)throw new IllegalStateException("Actual Work30 source pose count differs");
        var pose=poses.getFirst();float[] direction=NativeSolarSpawnTransform.rotate(pose.rotation(),new float[]{1,0,0,0});
        // Current 172B435..172B4C9 applies the scaled local offset before the axial ray start.
        var start=original.start(pose,direction);
        var end=start.clone();for(int i=0;i<3;i++)end[i]+=direction[i]*original.rayLength();
        var level=Minecraft.getInstance().level;if(level==null||host.actualControlledSourceActor().level()!=level)throw new IllegalStateException("Actual same-world surface source required");
        var mcStart=host.space().positionToMc(vec(start));var mcEnd=host.space().positionToMc(vec(end));
        var fluid=original.includeWater()?ClipContext.Fluid.ANY:ClipContext.Fluid.NONE;
        var hit=level.clip(new ClipContext(mcStart,mcEnd,ClipContext.Block.COLLIDER,fluid,host.actualControlledSourceActor()){
            @Override public net.minecraft.world.phys.shapes.VoxelShape getBlockShape(
                    net.minecraft.world.level.block.state.BlockState state,net.minecraft.world.level.BlockGetter world,
                    net.minecraft.core.BlockPos pos){
                // Loose powder supports a surface response even when the actor sinks through it.
                if(state.is(Blocks.POWDER_SNOW))return state.getShape(world,pos);
                return super.getBlockShape(state,world,pos);
            }
        });
        boolean didHit=hit.getType()==HitResult.Type.BLOCK;float[] position=start.clone();float[] normal={0,0,1,0};List<Integer> chain;
        var collision=new LinkedHashMap<String,Object>();collision.put("actual_MC_hit",didHit);collision.put("source_start",start.clone());collision.put("source_end",end.clone());
        if(didHit){var point=host.space().positionFromMc(hit.getLocation());position=new float[]{(float)point.x,(float)point.y,(float)point.z,pose.positionScale()[3]};var face=hit.getDirection().getNormal();var nativeNormal=host.space().directionFromMc(new Vec3(face.getX(),face.getY(),face.getZ()));normal=new float[]{(float)nativeNormal.x,(float)nativeNormal.y,(float)nativeNormal.z,0};chain=materialChain(hit.getBlockPos(),original.includeWater());collision.put("actual_block",net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(level.getBlockState(hit.getBlockPos()).getBlock()).toString());collision.put("actual_block_position",List.of(hit.getBlockPos().getX(),hit.getBlockPos().getY(),hit.getBlockPos().getZ()));}
        else {
            // Current1438435..8502 uses the source default-material domain on
            // missing material. This explicit MC material domain has no hit.
            chain=List.of(0x54FC684B);collision.put("MC_missing_material_uses_default_domain",true);
        }
        collision.put("source_normal",normal.clone());collision.put("source_hit_position",position.clone());collision.put("material_chain",chain.stream().map(NativeFistsSurfaceResponse::key).toList());collision.put("MC_physical_material_adapter",true);collision.put("native_Havok_filter_and_material_object_identity",false);
        //1723EC7..F22 retains XYZ and writes the source homogeneous W=1.
        var actualActor=host.actualSelectedActorFrame();
        collision.put("source_ray_quaternion",pose.rotation());collision.put("actual_source_actor_quaternion",actualActor.rotation());
        position[3]=1f;var raw=new NativeSolarWork16.Frame(actualActor.rotation(),position);
        var external=NativeFistsSurfaceFrames.create(raw,normal,host.math());
        var request=new Pending(work,offset,original.selector(),raw,external,chain,Map.copyOf(collision));
        if(pending.putIfAbsent(work.index(),request)!=null)throw new IllegalStateException("Original Work30 was queued twice");
        host.audio().retainSurfaceCreator(work);leased.add(work.index());
        facts.add(Map.of("work",work.index(),"state","actual_START_enqueued","actual_allocation",host.actualSourceOwner(),"actual_paid",host.actualPaidCast(),"actual_cause_event",host.actualCauseEvent(),"collision",request.collision()));
        // A real instant Work END does not discard a queued source request.
        host.enqueueActualSurfaceCreator(()->consume(work.index()));
    }
    private void consume(int index){
        var request=pending.remove(index);if(request==null)return;
        try {
            if(stopped||host.actualAllocationRetired()){facts.add(Map.of("work",index,"state","actual_creator_cancelled"));return;}
            int ordinal=0;var original=definitions.get(index);
            for(var listValue:original.tree().getAsJsonArray("rows")){
                var list=listValue.getAsJsonObject();if(list.get("source_selector").getAsInt()!=request.selector())continue;
                JsonObject selected=null;
                for(int actualMaterial:request.materialChain()){
                    for(var rowValue:list.getAsJsonArray("surface_rows")){var row=rowValue.getAsJsonObject();if(hex(row.get("key").getAsString())==actualMaterial){selected=row;break;}}
                    if(selected!=null)break;
                }
                if(selected==null)continue;
                for(var value:selected.getAsJsonArray("effectrefs")){
                    var effect=value.getAsJsonObject();var resolved=effect.getAsJsonObject("resolved");int tag=hex(resolved.get("target").getAsString());
                    var receipt=new LinkedHashMap<String,Object>();receipt.put("source_873F",key(original.resource()));receipt.put("source_work",index);receipt.put("source_offset",request.offset());receipt.put("source_list_head",list.get("original_list_head").getAsInt());receipt.put("source_material_row",selected.get("offset").getAsInt());receipt.put("source_material_key",selected.get("key").getAsString());receipt.put("source_BC7B",effect.get("offset").getAsInt());receipt.put("source_hash64",effect.get("hash64").getAsString());receipt.put("source_target",key(tag));receipt.put("actual_collision",request.collision());receipt.put("actual_branch",ordinal);receipt.put("actual_creation_namespace_empty",true);receipt.put("native_queue_scheduler_recreated",false);
                    var published=Map.copyOf(receipt);
                    if(resolved.get("schema").getAsString().equals("80809738"))host.audio().postSurfaceSound(new NativeFistsWholeAudio.SurfaceSourceRequest(host.sequence(),index,request.offset(),original.resource(),list.get("original_list_head").getAsInt(),selected.get("offset").getAsInt(),effect.get("offset").getAsInt(),tag,host.actualSourceOwner(),host.actualPaidCast(),host.actualCauseEvent(),ordinal,host.actualControlledSourceActor().getId(),new NativeSolarWork33.Pose(request.rawFrame().quaternion(),request.rawFrame().positionAndScale()),Map.of()));
                    else {host.allocateActualSurfaceChild(tag,request.rawFrame(),request.external(),Map.of(),published);}
                    facts.add(published);ordinal++;
                }
            }
            facts.add(Map.of("work",index,"state","actual_queued_source_consumed","actual_selected_branches",ordinal));
        } finally {release(index);}
    }
    void hardStop(String reason){if(stopped)return;stopped=true;for(int index:List.copyOf(pending.keySet())){pending.remove(index);facts.add(Map.of("work",index,"state","actual_pending_creator_stopped","reason",reason));release(index);}}
    boolean released(){return pending.isEmpty()&&leased.isEmpty();}
    Map<String,Object> snapshot(){return Map.of("actual_pending_requests",pending.size(),"actual_creator_leases",List.copyOf(leased),"actual_source_events",List.copyOf(facts),"MC_collision_material_quantity_bridge",true,"native_scheduler_timing_recreated",false);}
    private void release(int index){if(leased.remove(index))host.audio().releaseSurfaceCreator(index);}
    private static List<Integer> materialChain(BlockPos pos,boolean water){
        var level=Objects.requireNonNull(Minecraft.getInstance().level);var state=level.getBlockState(pos);int kind;
        if(water&&state.getFluidState().is(net.minecraft.tags.FluidTags.WATER)&&state.getCollisionShape(level,pos).isEmpty())kind=0x37F8F0D2;
        else if(state.is(Blocks.POWDER_SNOW))kind=0xB552B131;
        else if(state.is(Blocks.SNOW)||state.is(Blocks.SNOW_BLOCK))kind=0x135455BC;
        else if(state.is(Blocks.MUD)||state.is(Blocks.MUDDY_MANGROVE_ROOTS)||state.is(Blocks.PACKED_MUD))kind=0x49E437B9;
        else if(state.getSoundType()==SoundType.METAL||state.getSoundType()==SoundType.ANVIL||state.getSoundType()==SoundType.NETHERITE_BLOCK)kind=0xA6F6D836;
        else if(state.is(BlockTags.MINEABLE_WITH_PICKAXE))kind=0x7F72E8D4;
        else if(state.is(BlockTags.MINEABLE_WITH_SHOVEL)||state.is(BlockTags.MINEABLE_WITH_HOE))kind=0x23A85690;
        else kind=0x54FC684B;
        return switch(kind){case 0xB552B131,0x135455BC,0x49E437B9->List.of(kind,0x23A85690,0x54FC684B);case 0x54FC684B->List.of(kind);default->List.of(kind,0x54FC684B);};
    }
    private static Vec3 vec(float[] p){return new Vec3(p[0],p[1],p[2]);}
    private static String key(int v){return HEX.toHexDigits(v);}private static int hex(String v){return Integer.parseUnsignedInt(v,16);}
}
