package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.*;
import com.google.gson.*;
import java.lang.reflect.Proxy;
import java.nio.*;
import java.util.*;
import net.minecraft.world.phys.Vec3;

/** Finite actual auxiliary constructors/callbacks. MC caller fixtures own the
 * pose, camera, allocation IDs and clock; no unrecovered named port is filled. */
public final class SolarSuperAuxiliaryCheck {
    private static final List<String> PARAMETERS=List.of("solar_warlock_melee_auxiliary","daybreak_fx_auxiliary","song_actor_auxiliary","hunter_golden_fx_auxiliary","hunter_blade_fx_auxiliary");
    private static final NativeSolarWork33.Pose POSE=new NativeSolarWork33.Pose(new float[]{0,0,.1305262f,.9914449f},new float[]{2,3,4,1});
    static void check(NativeSolarSourceAssets assets,NativeSolarOriginalMath math,NativeSolarFloatMath floats)throws Exception{
        int gated=sourceGatedSongAuxiliary(assets);
        NativeSolarWarlockMeleeAuxiliary.installAdditional(assets,"daybreak_fx_auxiliary");NativeSolarWarlockMeleeAuxiliary.installAdditional(assets,"song_actor_auxiliary");
        int screens=0,lights=0,flares=0,cycles=0,frames=0,parameters=0;var failures=new ArrayList<String>();
        for(String parameter:PARAMETERS)for(var value:assets.parameter(parameter).getAsJsonArray("works")){
            var row=value.getAsJsonObject();int kind=row.get("kind").getAsInt();String id=parameter+":"+row.get("sequence").getAsString()+":"+row.get("work").getAsInt();
            try{
                if(kind==23)screens++;else if(kind==33)lights++;else if(kind==39)flares++;else throw new IllegalArgumentException("Unexpected actual auxiliary kind");
                byte[] resource=HexFormat.of().parseHex(row.get("original_resource").getAsString());var raw=ByteBuffer.wrap(resource).order(ByteOrder.LITTLE_ENDIAN);
                if(kind==23){assets.parameter(hex(raw.getInt(0x40)));assets.parameter(hex(raw.getInt(0x44)));parameters+=2;}
                if(kind==33){assets.parameter(hex(raw.getInt(0xE8)));assets.parameter(hex(raw.getInt(0xEC)));parameters+=2;}
                if(kind==39){var tags=new ArrayList<String>();tags.add(row.get("main_parameters").getAsString());
                    var materials=new LinkedHashSet<Integer>();for(var element:row.getAsJsonArray("elements")){var e=element.getAsJsonObject();tags.add(e.get("parameters").getAsString());materials.add(Integer.parseUnsignedInt(e.get("material").getAsString(),16));}
                    new NativeSolarWork39Parameters(assets,tags);parameters+=tags.size();
                    NativeSolarMcFlareRenderer.addPassMaterials(materials);
                    for(int material:materials){
                        var vertex=assets.stage(hex(material),"Vertex");var pixel=assets.stage(hex(material),"Pixel");
                        NativeSolarMcSourcePass.materialBuffer(vertex);NativeSolarMcSourcePass.materialBuffer(pixel);
                        NativeSolarWork39Pass.drawInputs(vertex.source(),pixel.source());
                    }
                }
                for(boolean cancel:new boolean[]{false,true}){
                    if(parameter.startsWith("hunter_"))core(row,math,floats,cancel);
                    else frames+=shared(assets,row,math,floats,cancel);
                    cycles++;
                }
                System.out.println("SOURCE_AUXILIARY_LIFECYCLE source="+id+" kind="+kind+" constructor=true start_tick_end_stop=true released=true named_ports_supplied=false GL=false");
            }catch(Throwable error){failures.add(id+": "+error);}
        }
        for(String failure:failures)System.out.println("SOURCE_AUXILIARY_FAILURE "+failure);
        System.out.println("SOLAR_SUPER_AUXILIARY_INVENTORY screens="+screens+" lights="+lights+" flares="+flares+" lifecycle_cycles="+cycles+" actual_flare_frame_samples="+frames+" source_parameter_loads="+parameters+" failures="+failures.size()+" source_gated_not_restored="+gated+" controlled_caller=true GL=false client=false visual=false");
        if(!failures.isEmpty())throw new IllegalStateException("Actual auxiliary lifecycle check failed: "+failures.size());
    }
    private static int sourceGatedSongAuxiliary(NativeSolarSourceAssets assets)throws Exception{
        var registered=new HashSet<String>();for(var value:assets.parameter("song_actor_auxiliary").getAsJsonArray("works")){var row=value.getAsJsonObject();registered.add(row.get("sequence").getAsString()+":"+row.get("work").getAsInt());}
        var admitted=new HashSet<Integer>();for(var child:assets.parameter("song_actor_admission").getAsJsonArray("selected_root_children"))admitted.add(child.getAsInt());int count=0;
        for(var value:assets.parameter("song_actor_timeline").getAsJsonArray("sequences")){var sequence=value.getAsJsonObject();if(!sequence.get("sequence").getAsString().equals("80C34BA4"))continue;
            var groups=sequence.getAsJsonArray("groups");for(var item:sequence.getAsJsonArray("works")){var work=item.getAsJsonObject();int kind=work.get("kind").getAsInt(),index=work.get("index").getAsInt();
                if(kind!=23&&kind!=33&&kind!=39||registered.contains("80C34BA4:"+index))continue;
                int parent=work.get("parent").getAsInt(),top=-1;JsonObject gate=null;var path=new ArrayList<Integer>();
                for(int limit=groups.size()+1;parent>=0&&limit-->0;){var group=groups.get(parent).getAsJsonObject();path.add(parent);
                    if(group.has("channel_gate")&&!group.get("channel_gate").isJsonNull())gate=group.getAsJsonObject("channel_gate");
                    int next=group.get("parent").getAsInt();if(next==0)top=parent;parent=next;}
                if(gate==null||!gate.get("key").getAsString().equals("48887139")||top<0||admitted.contains(top<<16))
                    throw new IllegalStateException("Song auxiliary has no registered consumer or proven unselected parent gate: Work"+index);
                count++;System.out.println("SOURCE_AUXILIARY_BOUNDARY sequence=80C34BA4 work="+index+" kind="+kind+" ancestor_groups="+path+" source_gate="+gate+" actual_MC_selected=false restored=false");
            }
        }return count;
    }
    private static NativeSolarWorkClock.State clock(JsonObject row){var bytes=ByteBuffer.wrap(HexFormat.of().parseHex(row.get("original_work").getAsString())).order(ByteOrder.LITTLE_ENDIAN);
        float duration=new NativeSolarWorkClock.SharedRandom(73).range(bytes.getFloat(0x14),bytes.getFloat(0x18));var clock=new NativeSolarWorkClock.State(duration);
        clock.remainingTicks=duration<0?-1:NativeSolarGrenadePhaseClock.toSourceTicks(duration);return clock;}
    private static void callbacks(NativeSolarSequenceOwner.Callbacks callbacks,int index,NativeSolarWorkClock.State clock,boolean cancel){
        callbacks.start08(index,clock,0);if(clock.remainingTicks!=-1)clock.remainingTicks=Math.max(0,clock.remainingTicks-NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));
        if(callbacks.hasTick30())callbacks.tick30(index,clock,1f/60);
        if(cancel)callbacks.stop18(index,clock);else callbacks.end10(index,clock);
    }
    private static int shared(NativeSolarSourceAssets assets,JsonObject row,NativeSolarOriginalMath math,NativeSolarFloatMath floats,boolean cancel)throws Exception{
        int sequence=Integer.parseUnsignedInt(row.get("sequence").getAsString(),16),index=row.get("work").getAsInt(),kind=row.get("kind").getAsInt();
        long[] sourceTicks={0};
        var host=new NativeSolarWarlockMeleeAuxiliary.Host(){
            @Override public long sourceNow(){return sourceTicks[0];}
            @Override public NativeSolarGrenadeFactory.Resources resource(){throw new IllegalStateException("Offline source callback requested a GL factory");}
            @Override public NativeSolarOriginalMath originalMath(){return math;}
            @Override public NativeSolarFloatMath math(){return floats;}
            @Override public float[] cameraPoint(){return POSE.positionScale();}
            @Override public int sequence(){return sequence;}
            @Override public int actorId(){return 1;}
            @Override public List<NativeSolarWork33.Pose> poses(int selector){return List.of(POSE);}
            @Override public NativeSolarObjectChannels.Snapshot channels(){return NativeSolarObjectChannels.writeOriginal(List.of());}
            @Override public NativeSolarMcSpace space(){return new NativeSolarMcSpace(Vec3.ZERO,NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);}
            @Override public int ownerViewClass(){return 0;}
            @Override public int ownerViewMask(){return 255;}
            @Override public int sourceWrapper(){throw new IllegalStateException("An actor wrapper is not the selected flare resource");}
        };
        var auxiliary=new NativeSolarWarlockMeleeAuxiliary(host);var clock=clock(row);
        var callback=auxiliary.create(new NativeThermiteSourceTimeline.Work(index,kind,List.of(),row),clock);
        callback.start08(index,clock,0);int frames=auxiliary.flares().size();
        if(kind==39&&frames!=1)throw new IllegalStateException("Actual admitted source flare was not sampled");
        if(clock.remainingTicks!=-1)clock.remainingTicks=Math.max(0,clock.remainingTicks-NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));
        sourceTicks[0]+=NativeSolarGrenadePhaseClock.toSourceTicks(1f/60);
        if(callback.hasTick30())callback.tick30(index,clock,1f/60);frames+=auxiliary.flares().size();
        if(cancel)callback.stop18(index,clock);else callback.end10(index,clock);
        if(!auxiliary.released()||!auxiliary.lights().isEmpty()||!auxiliary.screens().isEmpty()||!auxiliary.flares().isEmpty())throw new IllegalStateException("Ended/cancelled auxiliary allocation remained live");
        var refs=NativeSolarWarlockMeleeAuxiliary.class.getDeclaredField("references");refs.setAccessible(true);
        if(((NativeSolarWork23.OwnerReferences)refs.get(auxiliary)).originalCount()!=0)throw new IllegalStateException("Actual source owner references leaked");
        return frames;
    }
    private static void core(JsonObject row,NativeSolarOriginalMath math,NativeSolarFloatMath floats,boolean cancel){
        int sequence=Integer.parseUnsignedInt(row.get("sequence").getAsString(),16),index=row.get("work").getAsInt(),offset=row.get("offset").getAsInt(),tag=Integer.parseUnsignedInt(row.get("tag").getAsString(),16);
        boolean[] allocated={false},visible={false};NativeSolarSequenceOwner.Callbacks callback;var refs=new NativeSolarWork23.OwnerReferences(0,()->false,()->{},()->{});
        if(row.get("kind").getAsInt()==33){
            byte[] work=HexFormat.of().parseHex(row.get("original_work").getAsString()),resource=HexFormat.of().parseHex(row.get("original_resource").getAsString());
            var source=new NativeSolarWork33.Definition(sequence,index,offset,tag,work,resource);
            var scene=(NativeSolarWork33.Scene)Proxy.newProxyInstance(SolarSuperAuxiliaryCheck.class.getClassLoader(),new Class[]{NativeSolarWork33.Scene.class},(p,m,args)->switch(m.getName()){
                case "route"->POSE;case "resourceReload","actor644930"->false;case "selectedActorPresent"->true;
                case "createLightResource"->{allocated[0]=true;yield 1;}case "createVisibility"->{visible[0]=true;yield 2;}
                case "release"->{allocated[0]=false;visible[0]=false;yield null;}case "removeVisibility"->{visible[0]=false;yield null;}
                case "bindToSequence","setOwnerViewFlags"->null;default->throw new IllegalStateException("Unexpected source light callback "+m.getName());});
            callback=new NativeSolarWork33(source,scene,floats).callbacks();
        }else{var source=NativeSolarWork23.Definition.read(sequence,index,offset,tag,row);
            var scene=(NativeSolarWork23.Scene)Proxy.newProxyInstance(SolarSuperAuxiliaryCheck.class.getClassLoader(),new Class[]{NativeSolarWork23.Scene.class},(p,m,args)->switch(m.getName()){
                case "originalScreenType"->(int)args[0]==tag;case "cameraPoint","routePoint"->POSE.positionScale();case "sequenceOwner"->1;
                case "allocate"->{allocated[0]=true;yield 1;}case "release"->{allocated[0]=false;yield null;}default->throw new IllegalStateException("Unexpected source screen callback "+m.getName());});
            callback=new NativeSolarWork23(source,scene,refs,math).callbacks();
        }
        callbacks(callback,index,clock(row),cancel);if(allocated[0]||visible[0]||refs.originalCount()!=0)throw new IllegalStateException("Original auxiliary core allocation/reference leaked");
    }
    private static String hex(int value){return String.format("%08X",value);}
    private SolarSuperAuxiliaryCheck(){}
}
