package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.NativeSkillReleaseClient;
import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.atlanticpho.destiny2mod.client.gui.GuardianClassScreen;
import com.atlanticpho.destiny2mod.client.render.NativeSkillMeshAssets;
import com.atlanticpho.destiny2mod.client.render.NativeArcSuperAudio;
import com.atlanticpho.destiny2mod.client.render.MeshShaders;
import com.atlanticpho.destiny2mod.client.SuperClient;
import com.atlanticpho.destiny2mod.client.animation.NativeChaosReachMotion;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HexFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.LinkedHashSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;
import java.util.LinkedHashMap;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL31;
import org.lwjgl.opengl.GL41;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.CameraType;
import net.minecraft.world.phys.Vec3;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/** Real key-request path and source pose/prop with the current production client. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class ArcSuperPresentationSmoke {
    private static final boolean ENABLED=Boolean.getBoolean("destiny2mod.arcSuperPresentationSmoke");
    private static final boolean CHEST_DISTANCE=Boolean.getBoolean("destiny2mod.chaosChestDistance");
    private static final boolean EXPECT_BODY_ARCS=Boolean.getBoolean("destiny2mod.expectChaosBodyArcs");
    private static final String[] distanceNames={"near","middle","far"};
    private static final double[] distanceUnits={8,19,28};
    private static final List<Map<String,Object>> distanceRows=new ArrayList<>();
    private static net.minecraft.world.entity.decoration.ArmorStand distanceCamera;
    private static CameraType priorCamera,stormPriorCamera;
    private static net.minecraft.world.entity.Entity stormPriorView;
    private static int stormMidStart=-1,stormMidQueries,stormMidQualified;
    private static Map<String,Object> stormMidMeasured,stormMidCaptured;
    private static int samples(Map<String,Object> row){return (int)row.get("submitted_draw_samples_passed");}
    private static boolean stormMidCamera(){
        return !CHEST_DISTANCE&&phase==10&&stormMidStart>=0&&ticks-stormMidStart<37
                &&(stormMidCaptured==null||samples(stormMidCaptured)==0);
    }
    private static void restoreStormCamera(Minecraft mc){
        if(stormPriorCamera==null)return;
        mc.setCameraEntity(stormPriorView!=null?stormPriorView:mc.player);
        mc.options.setCameraType(stormPriorCamera);
        stormPriorCamera=null;stormPriorView=null;distanceCamera=null;
    }
    private static int distanceIndex,distanceQuery;
    private static Object queriedDraw;
    private static long distanceFrame=-1,distanceCast;
    private static Map<String,Object> distanceRow;
    private static final long GATHERING=NativeHunterSuperAuthority.GATHERING_STORM;
    private static final int FLOOR=273;
    private static final Path OUTPUT=Path.of(System.getProperty("destiny2mod.guardianFeedbackOutput","."));
    private static final LinkedHashMap<String,Object> evidence=new LinkedHashMap<>();
    private static volatile boolean ready;
    private static boolean done;
    private static int phase,ticks;
    private static long cast;
    private static int lodgedEntity;
    private static String screenshot;
    private static int primaryId,branchId;
    // Only the integrated server accesses this fixture. Move it after actual
    // beam damage, between the initial ray and the endpoint child's birth.
    private static net.minecraft.world.entity.animal.IronGolem beamSampleTarget;
    private static float beamSampleHealth;

    @SubscribeEvent public static void moveBeamTarget(net.neoforged.neoforge.event.tick.ServerTickEvent.Pre event){
        var target=beamSampleTarget;
        if(target==null||target.getHealth()>=beamSampleHealth||!ChaosBeamEndpointObservation.justHit(target))return;
        var before=target.position();
        target.setPos(target.getX(),target.getY(),target.getZ()+1);
        ChaosBeamEndpointObservation.fixtureMoved(target,before);
        beamSampleTarget=null;
    }
    private static long stormCast,idlePublication;
    private static int idleFrames;
    private static final List<Map<String,Object>> stormPackets=new ArrayList<>();
    private static final Map<String,String> failedCases=new LinkedHashMap<>();
    private static float chaosInitialHealth;
    private static Object paidVoice;
    private static Object stormVoice;
    private static long stormVoiceIdentity;
    private static java.util.function.Consumer<NativeArcSuperAudio.SourceEvent> priorAudioProbe;
    private static long paidVoiceIdentity;
    private static long expiryCast,fastChaosIdentity;
    private static int heldFrames,activeTailTicks;
    private static boolean chaosTailEnded,chaosMixerFinished;
    private static volatile String observationError;
    private static final Map<Object,LongAdder> audioSamples=new ConcurrentHashMap<>();
    private static final Map<Object,Map<String,LongAdder>> dischargeSamples=new ConcurrentHashMap<>();
    private static Object dischargeThresholdPlayback;
    private static Object submittedThresholdPlayback;
    private static int dischargeThresholdEntries;
    private static final Map<Object,List<Map<String,Object>>> stormSoundActions=new LinkedHashMap<>();
    private static final Map<Object,Map<String,LongAdder>> stormSoundLeaves=new ConcurrentHashMap<>();
    private record DrawOrigin(int sequence,int work,String particle,String material,int pass,long cast,int owner,Object effect,Object scene,Object updated){}
    private static final Map<Object,DrawOrigin> effectGeometry=new java.util.IdentityHashMap<>();
    private static final Map<String,Map<String,Object>> warlockLayerDraws=new LinkedHashMap<>();
    private static final java.util.Set<Integer> warlockLayerPictures=new java.util.HashSet<>();
    private static final List<Map<String,Object>> warlockWorkEvents=new ArrayList<>();
    private static final Map<Long,Object> surfaceRequests=new LinkedHashMap<>();
    private record Terrain(net.minecraft.world.level.block.Block block,String sequence) {}
    private static final List<Terrain> terrains=List.of(new Terrain(Blocks.OAK_PLANKS,"80d8ea53"),
            new Terrain(Blocks.DIRT,"80d8ecd7"),new Terrain(Blocks.IRON_BLOCK,"80d8ed13"),
            new Terrain(Blocks.SNOW_BLOCK,"80d8ed33"),new Terrain(Blocks.PACKED_MUD,"80d8ed34"),
            new Terrain(Blocks.POWDER_SNOW,"80d8ed3c"));
    private static int terrainIndex;
    private static net.minecraft.world.item.ItemStack priorBoots;
    private static final java.util.Set<Integer> surfaceSequences=new java.util.LinkedHashSet<>();
    private static final Map<String,Map<String,Object>> surfaceDraws=new LinkedHashMap<>();
    private static final Map<Long,Map<String,Integer>> surfaceModelObservations=new LinkedHashMap<>();
    private static void surfaceModelPeak(long paid,String field,int value){
        surfaceModelObservations.computeIfAbsent(paid,ignored->new LinkedHashMap<>()).merge(field,value,Math::max);
    }
    public static void warlockSurface(Object host){
        if(!ENABLED||done)return;
        try{
            Object surface=read(host,"surface");if(surface==null)return;
            Object response=read(surface,"response");
            var snapshot=response.getClass().getDeclaredMethod("snapshot");snapshot.setAccessible(true);
            surfaceRequests.put((long)read(host,"paid"),snapshot.invoke(response));
            observeSurfaceChildren((List<?>)read(host,"surfaceChildren"));
        }catch(ReflectiveOperationException e){observationError=e.toString();}
    }
    private static void observeSurfaceChildren(List<?> children)throws ReflectiveOperationException{
        for(Object child:children){
            int sequence=(int)read(read(child,"definition"),"sequence");
            surfaceSequences.add(sequence);
            if(sequence==0x80D8E759){
                long paid=(long)read(child,"paid");
                surfaceModelPeak(paid,"child_present",1);
                surfaceModelPeak(paid,"particle_starts",(int)read(child,"particleStarts"));
                Object particles=read(child,"particles");
                if(particles!=null)surfaceModelPeak(paid,"batch_entries",((Map<?,?>)read(read(particles,"batch"),"entries")).size());
            }
            observeSurfaceChildren((List<?>)read(child,"children"));
        }
    }
    private static final Map<String,String> warlockMaterials=Map.ofEntries(
            Map.entry("80D82D41","80D82563"),Map.entry("80D82D43","80D82566"),Map.entry("80D82D46","80D82D45"),
            Map.entry("80C3AF96","80C3AF94"),Map.entry("80C3AF9D","80C3AF99"),Map.entry("80C3AFA1","80C3AFA0"),Map.entry("80C3AFF5","80C3AFF4"),
            Map.entry("80C34DB6","80C34DB5"),Map.entry("80C3AFA5","80C3AFA4"),Map.entry("80C3AFAA","80C34D78"),Map.entry("80C3AFAF","80C3AFAD"),
            Map.entry("80C3AFB2","80C3AFB1"),Map.entry("80C3AFB5","80C3AFB4"),Map.entry("80C3AFB8","80C3AFB7"),Map.entry("80C3AFBF","80C3AFBC"),
            Map.entry("80C3AFCE","80C3AFCA"),Map.entry("80C3AFE4","80C3AFDF"),Map.entry("80C3AFF2","80C3AFEF"),Map.entry("80C34D7C","80C34D7A"),
            Map.entry("80C34D90","80C34D8B"),Map.entry("80C34D97","80C34D92"),Map.entry("80C34DA1","80C34DA0"),Map.entry("80C34DA7","80C34DA4"),Map.entry("80C34DAB","80C346CB"));
    public static void warlockWork(Object host,Object work,Object clock,String event){
        if(!ENABLED||done)return;
        try{
            int sequence=(int)read(read(host,"definition"),"sequence"),index=(int)read(work,"index");
            if(!(sequence==0x80D82D47&&java.util.Set.of(6,7,8,9).contains(index)
                    ||sequence==0x80C3AFF7
                    ||sequence==0x80C3AF8C&&java.util.Set.of(13,37,38).contains(index)))return;
            warlockWorkEvents.add(Map.of("sequence",Integer.toHexString(sequence),"work",index,"event",event,
                    "cast",read(host,"paid"),"source_time",read(host,"sourceTime"),"duration",read(clock,"selectedDuration"),
                    "recovering",read(host,"recovering")));
            if(sequence==0x80C3AF8C&&index==13&&event.equals("start"))
                chestCycleStarts.put((long)read(host,"paid"),(long)read(host,"sourceTime"));
        }catch(ReflectiveOperationException e){observationError=e.toString();}
    }
    private static Map<String,Object> stormChest;
    private static final Map<Integer,Object> stormLights=new LinkedHashMap<>();
    private static Object stormSustainClock;
    private static long stormSustainStart;
    private static volatile NativeArcAbilityAudioPacket stormTrackingSnapshot;
    private static final Map<Integer,Map<String,Object>> stormStartDraws=new LinkedHashMap<>();
    private static final Map<Integer,Map<String,Object>> chaosStartDraws=new LinkedHashMap<>();
    // The solid-block fixture keeps the carrier for 200 ticks. W2 creates a child
    // immediately; W7 and W6 follow the parent's 1.5-second delay, W6 at socket 2.
    private static final Map<Integer,Integer> gatheringParentWorks=Map.of(
            0x80C3CD6D,-1,0x80D83225,2,0x80D8322A,7,0x80D8D340,6);
    private static final Map<Integer,List<Map<String,Object>>> gatheringStarts=new LinkedHashMap<>();
    private static final Map<Integer,Map<Integer,Map<String,Object>>> gatheringGroundDraws=new LinkedHashMap<>();
    private static final Set<Object> gatheringScenes=java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
    private static final Map<Integer,Map<String,Object>> chaosBodyArcs=new LinkedHashMap<>();
    private static final java.util.Set<Object> chestAllocations=java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
    private static final Map<Long,Long> chestCycleStarts=new LinkedHashMap<>();
    private static final Map<Long,Map<String,Object>> chestDrawnCycles=new LinkedHashMap<>();
    private static long geometryFrame=-1;
    private static int chestCollected,chestDraws;
    private static boolean chaosInitialBodyShown;
    private static int chaosInitialHiddenTicks;
    private static boolean chaosLateChestDraw;
    private static int hideAt=-1,drawsBeforeHiding,firstPersonFrames;
    private static boolean restoredCamera,sameChestOwner=true;
    private static long frontChestFrame=-1;
    private static boolean frontChestSaved;
    private static int frontViewAt=-1;
    private static final Map<Long,Map<String,Object>> beamW6Frames=new LinkedHashMap<>();
    private static final Map<String,Map<String,Object>> chestPlacements=new LinkedHashMap<>();
    private static Object chestBeforeHiding,gpuBeforeHiding;
    private static Object staticRenderField(String type,String name)throws ReflectiveOperationException{
        var f=Class.forName("com.atlanticpho.destiny2mod.client.render."+type).getDeclaredField(name);
        f.setAccessible(true);return f.get(null);
    }
    private static Object chestScene(int entity)throws ReflectiveOperationException{
        var values=((Map<?,?>)staticRenderField("NativeArcWarlockBodyEffect","casts")).values();
        for(var host:values)if(((net.minecraft.world.entity.Entity)read(host,"owner")).getId()==entity){
            int seq=(int)read(read(host,"definition"),"sequence");
            if(seq==0x80C36154||seq==0x80C3AF8C)return host;
        }
        return null;
    }
    private static Object chestGpu(Object scene)throws ReflectiveOperationException{
        if(scene==null)return null;
        Object session=staticRenderField("NativeSolarMcRenderer","session");
        Object collector=session==null?null:read(session,"particles");
        return collector==null?null:((Map<?,?>)read(collector,"casts")).get(read(scene,"particles"));
    }
    private static void chestState()throws ReflectiveOperationException{
        Object host=chestScene(Minecraft.getInstance().player.getId());
        if(host==null){evidence.put("chest_state","absent");return;}
        Object scene=read(host,"particles");var rows=new ArrayList<Map<String,Object>>();
        for(var e:((Map<?,?>)read(read(scene,"batch"),"entries")).values()){
            var row=new LinkedHashMap<String,Object>();
            row.put("work",read(read(e,"request"),"workIndex"));row.put("published",read(e,"published"));
            row.put("visible",read(e,"visible"));row.put("initial_birth",read(e,"initialBirthPending"));
            row.put("flags",read(read(e,"effect"),"flagsAC"));rows.add(row);
        }
        evidence.put("chest_state",Map.of("source_time",read(host,"sourceTime"),"body_drawn",read(host,"bodyDrawn"),
                "works",new ArrayList<>(((Map<?,?>)read(host,"bodyWorks")).keySet()),"entries",rows));
        var detail=new LinkedHashMap<String,Object>();
        detail.put("pending",new ArrayList<>(((Map<?,?>)read(scene,"pendingPoses")).keySet()));
        Object route=read(scene,"routes");detail.put("route_flags",read(route,"flags"));
        var sockets=new ArrayList<Map<String,Object>>();
        for(Object socket:(Object[])read(route,"sockets"))if(socket!=null){
            var row=new LinkedHashMap<String,Object>();
            for(var field:socket.getClass().getDeclaredFields()){
                field.setAccessible(true);Object value=field.get(socket);
                if(value instanceof Number||value instanceof Boolean)row.put(field.getName(),value);
            }
            sockets.add(row);
        }
        detail.put("sockets",sockets);
        for(var item:((Map<?,?>)read(scene,"works")).entrySet()){
            var row=new LinkedHashMap<String,Object>();Object work=item.getValue();
            row.put("head",read(work,"head").toString());
            row.put("remaining",read(read(work,"clock"),"remainingTicks"));
            row.put("particles",read(read(work,"definition"),"particles").toString());
            detail.put(item.getKey().toString(),row);
        }
        evidence.put("chest_allocation_detail",detail);
    }
    private static final Map<String,Map<String,Object>> startScreenPasses=new LinkedHashMap<>();
    private static final Map<String,Double> lastScreenAge=new LinkedHashMap<>();
    private static final Map<Integer,Map<String,Object>> dischargeScreenRequests=new LinkedHashMap<>(),dischargeScreenPasses=new LinkedHashMap<>();
    private static int selectedDischargeScreen;
    private static Map<String,Object> selectedScreen;
    private static final Map<String,Object> paidEntryOptics=new LinkedHashMap<>();
    private static boolean screenColour,screenRadial;


    public static void screenBegin(Object frame){
        selectedScreen=null;
        selectedDischargeScreen=0;
        boolean storm=phase>=6&&phase<=10;
        if(!ENABLED||done||CHEST_DISTANCE||(!storm&&phase!=12))return;
        try{
            if(storm&&phase==8)observeDischargeScreens(frame);
            for(Object effect:(List<?>)read(frame,"effects")){
                int tag=(int)read(effect,"sourceTag");
                if(tag!=(storm?0x80D86E90:0x80D86C34))continue;
                recordEntryAux(storm,12,"screens",(int)read(effect,"instance"),Map.of(
                        "source",Integer.toHexString(tag),"age",read(effect,"age"),"weight",read(effect,"weight")));
            }
            for(Object effect:(List<?>)read(frame,"effects")){
                int tag=(int)read(effect,"sourceTag");
                if(tag!=(storm?0x80D86E8F:0x80D86C32))continue;
                int instance=(int)read(effect,"instance");
                Object colour=read(frame,"colour"),radial=read(frame,"radial");
                screenColour=colour!=null&&(int)read(colour,"instance")==instance;
                screenRadial=radial!=null&&(int)read(radial,"instance")==instance;
                if(!screenColour&&!screenRadial)continue;
                var type=Class.forName("com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases");
                var contacts=type.getDeclaredField("contacts");contacts.setAccessible(true);
                for(Object active:(List<?>)contacts.get(null)){
                    long paid=(long)read(active,"paid");
                    if(paid!=(storm?stormVoiceIdentity:paidVoiceIdentity)||read(active,"owner")!=Minecraft.getInstance().player)continue;
                    int sequence=(int)read(read(active,"definition"),"sequence");
                    if(sequence!=(storm?0x80D82D34:0x80D8300D))continue;
                    Object scene=read(active,"particles");
                    if(scene==null)continue;
                    Object auxiliary=read(scene,"auxiliary");
                    if(auxiliary==null)continue;
                    Object screen=((Map<?,?>)read(auxiliary,"screens")).get(11);
                    if(screen==null||(int)read(screen,"handle")!=instance)continue;
                    var scope=(Map<?,?>)read(effect,"scope77");
                    selectedScreen=Map.of("owner",Minecraft.getInstance().player.getId(),"cast",paid,
                            "sequence",Integer.toHexString(sequence),"work",11,"source",Integer.toHexString(tag),
                            "instance",instance,"age",read(effect,"age"),"weight",read(effect,"weight"),
                            "facing",((float[])scope.get("77:1:float"))[0],
                            "first_lut",Integer.toHexString((int)read(effect,"firstLut")));
                    return;
                }
            }
        }catch(ReflectiveOperationException e){observationError=e.toString();}
    }
    private static void observeDischargeScreens(Object frame)throws ReflectiveOperationException{
        var casts=(Map<?,?>)staticRenderField("NativeArcWarlockBodyEffect","casts");
        int owner=Minecraft.getInstance().player.getId(),sequence=0x80C36154;
        Object cast=casts.get((long)owner<<32|Integer.toUnsignedLong(sequence));
        if(cast==null||!read(cast,"paid").equals(stormVoiceIdentity))return;
        var screens=(Map<?,?>)read(read(read(cast,"particles"),"auxiliary"),"screens");
        Object colour=read(frame,"colour");
        for(Object effect:(List<?>)read(frame,"effects")){
            int tag=(int)read(effect,"sourceTag");
            int work=tag==0x80A5B52E?47:tag==0x80A5B52F?48:0;
            Object callback=screens.get(work);
            if(work==0||callback==null||!read(callback,"handle").equals(read(effect,"instance")))continue;
            dischargeScreenRequests.putIfAbsent(work,Map.of("owner",owner,"cast",stormVoiceIdentity,
                    "source",Integer.toHexString(tag),"first_lut",Integer.toHexString((int)read(effect,"firstLut")),
                    "age",read(effect,"age"),"frame",geometryFrame));
            if(colour!=null&&read(colour,"instance").equals(read(effect,"instance")))selectedDischargeScreen=work;
        }
    }
    private static void recordEntryAux(boolean storm,int work,String type,int handle,Map<String,Object> facts)throws ReflectiveOperationException{
        int sequence=storm?0x80D82D34:0x80D8300D;
        String key=Integer.toHexString(sequence)+"/"+work;
        if(paidEntryOptics.containsKey(key))return;
        var player=Minecraft.getInstance().player;
        for(Object host:(List<?>)staticRenderField("NativeArcGrenadePhases","contacts")){
            if(read(host,"owner")!=player||(int)read(read(host,"definition"),"sequence")!=sequence)continue;
            long paid=(long)read(host,"paid");
            if(paid!=(storm?stormVoiceIdentity:paidVoiceIdentity))continue;
            Object aux=read(read(host,"particles"),"auxiliary");
            Object entry=((Map<?,?>)read(aux,type)).get(work);
            if(entry==null||(int)read(entry,"handle")!=handle)continue;
            var row=new LinkedHashMap<>(facts);row.put("owner",player.getId());row.put("cast",paid);
            row.put("work",work);row.put("handle",handle);row.put("frame",GuardianPoseSockets.frame());paidEntryOptics.put(key,row);
        }
    }
    public static void completedScreenPass(String material){
        if(selectedDischargeScreen!=0&&material.equals("80C0D44B"))
            dischargeScreenPasses.putIfAbsent(selectedDischargeScreen,Map.of("material",material,"frame",geometryFrame,"cast",stormVoiceIdentity));
        if(selectedScreen==null)return;
        boolean colour=screenColour&&(material.equals("80C0D44B")||material.equals("80C0D3F5"));
        if(!colour&&!(screenRadial&&material.equals("80C0D497")))return;
        String key=selectedScreen.get("source")+"/"+material;
        if(!colour)lastScreenAge.merge(key,((Number)selectedScreen.get("age")).doubleValue(),Math::max);
        if(startScreenPasses.putIfAbsent(key,selectedScreen)==null&&!colour)
            screenshot=phase==12?"chaos-reach-start-screen":"stormtrance-start-screen";
    }
    public static void screenEnd(){selectedScreen=null;selectedDischargeScreen=0;}

    private static final Map<String,Map<String,Object>> remainingDraws=new LinkedHashMap<>();
    private static final Set<String> parentInputStates=new LinkedHashSet<>();
    private static boolean stormRetargetRequested,stormMissStarted,stormMissReleased;
    private static final Set<Long> terminalCasts=new LinkedHashSet<>();
    private static long stormEndPublication;
    public static void stormPhaseReceived(NativeArcAbilityAudioPacket packet){
        if(!ENABLED||done||packet.phase()!=NativeArcAbilityAudioPacket.END)return;
        var player=Minecraft.getInstance().player;
        if(player!=null&&packet.ownerId()==player.getId()&&packet.castId()==stormVoiceIdentity)
            stormEndPublication=packet.castId();
    }
    private static final Map<String,Object> terminalLights=new LinkedHashMap<>();
    private static final Map<String,Object> beamOpticalDraws=new LinkedHashMap<>();
    private static final Map<String,Map<String,Object>> beamOpticalQueries=new LinkedHashMap<>();
    private static Map<String,Object> flareContext;
    public static void flareBegin(Object renderer,Object camera,List<?> records){
        flareContext=null;
        if(!ENABLED||done||records.isEmpty()||phase<7||phase>22)return;
        try{
            Object session=staticRenderField("NativeSolarMcRenderer","session");
            var live=(Map<?,?>)read(read(session,"fireboltFlares"),"live");
            for(var entry:live.entrySet())for(var group:((Map<?,?>)entry.getValue()).entrySet())if(group.getValue()==renderer){
                Object host=read(entry.getKey(),"phase");
                int sequence=(int)read(host,"sequence"),resource=(int)group.getKey();
                boolean entryFlare=sequence==0x80D82D34&&resource==0x80D86E8E||sequence==0x80D8300D&&resource==0x80D86C20;
                boolean storm=sequence==0x80C36154||sequence==0x80D82D34;
                if(!entryFlare&&sequence!=0x80C36154&&sequence!=0x80C3AFF7||read(host,"owner")!=Minecraft.getInstance().player)return;
                long paid=(long)read(read(host,"id"),"cast");if(paid!=(storm?stormVoiceIdentity:paidVoiceIdentity))return;
                int work=entryFlare?6:storm?switch(resource){case 0x80A5B4DC->27;case 0x80A5B4DD->28;default->-1;}
                        :resource==0x80C2F0B8?5:11;
                if(work<0)return;
                flareContext=Map.of("cast",paid,"sequence",Integer.toHexString(sequence),"source",Integer.toHexString(resource),
                        "work",work,"opacity",read(read(records.getFirst(),"frame"),"opacity4C"));
                String key=paid+"/"+Integer.toHexString(resource)+"/"+Minecraft.getInstance().options.getCameraType();
                var observed=beamOpticalQueries.computeIfAbsent(key,k->new LinkedHashMap<>());
                observed.put("frames",((Number)observed.getOrDefault("frames",0)).intValue()+1);
                observed.put("source_matrix",((float[])read(read(records.getFirst(),"frame"),"sourceMatrix")).clone());
                observed.put("camera_source",((float[])read(camera,"cameraSource")).clone());
                observed.put("source_visibility_flag",read(read(records.getFirst(),"frame"),"visibility54"));
            }
        }catch(ReflectiveOperationException e){observationError=e.toString();}
    }
    public static void flareDraw(Object mesh,Object draw){
        if(flareContext==null||!mesh.toString().equals("NORMAL")&&!mesh.toString().equals("ALTERNATE"))return;
        try{
            String material=(String)read(read(read(read(draw,"pipeline"),"vertex"),"source"),"material");
            var fact=new LinkedHashMap<>(flareContext);fact.put("material",material);fact.put("frame",GuardianPoseSockets.frame());
            beamOpticalDraws.put(flareContext.get("source")+"/"+material,fact);
        }catch(ReflectiveOperationException e){observationError=e.toString();}
    }
    public static void flareEnd(Object renderer){
        if(flareContext!=null)try{
            String key=flareContext.get("cast")+"/"+flareContext.get("source")+"/"+Minecraft.getInstance().options.getCameraType();
            var observed=beamOpticalQueries.get(key);Object visibility=read(renderer,"visibility");
            float value=((float[])read(visibility,"visibility"))[0];int samples=((int[])read(visibility,"lastSamples"))[0];
            observed.put("max_visibility",Math.max(((Number)observed.getOrDefault("max_visibility",0f)).floatValue(),value));
            observed.put("max_samples",Math.max(((Number)observed.getOrDefault("max_samples",0)).intValue(),samples));
        }catch(ReflectiveOperationException e){observationError=e.toString();}
        flareContext=null;
    }
    private static long disposedCast;
    private static int finalEndAt=-1;
    private static final Map<String,String> remainingMaterials=Map.ofEntries(
            Map.entry("80C3610D","80C327F5"),Map.entry("80C36113","80C36111"),Map.entry("80C3611D","80C36117"),Map.entry("80C36121","80C36117"),
            Map.entry("80C36162","80C36158"),Map.entry("80C3616C","80C30524"),Map.entry("80C3616E","80A5B001"),Map.entry("80C36173","80C36172"),
            Map.entry("80C36143","80C36142"),Map.entry("80C36146","80C36145"),Map.entry("80C36152","80C3614F"),Map.entry("80C36153","80C3614F"));
    private static final java.util.Set<Integer> ribbonPictures=new java.util.HashSet<>();
    private static final Map<String,Map<String,Object>> stormRibbonDraws=new LinkedHashMap<>();
    private static Vec3 ribbonPoint(Object scene,Object external)throws ReflectiveOperationException{
        float[] point=(float[])read(external,"positionScale");Object space=read(scene,"space");
        var method=space.getClass().getDeclaredMethod("positionToMc",Vec3.class);method.setAccessible(true);
        return (Vec3)method.invoke(space,new Vec3(point[0],point[1],point[2]));
    }
    private static void recordRibbon(DrawOrigin origin,int vertices,int instances)throws ReflectiveOperationException{
        var mc=Minecraft.getInstance();
        Object[] external=(Object[])read(read(origin.scene,"routes"),"external");
        Vec3 from=ribbonPoint(origin.scene,external[1]),to=ribbonPoint(origin.scene,external[2]);
        float partial=mc.getTimer().getGameTimeDeltaPartialTick(false);
        for(int targetId:new int[]{primaryId,branchId}){
            var entity=mc.level.getEntity(targetId);
            if(entity==null)continue;
            var center=entity.getPosition(partial).add(entity.getBoundingBox().getCenter().subtract(entity.position()));
            if(to.distanceTo(center)>.03)continue;
            String start=null;
            if(origin.sequence==0x80C44E5B){
                var view=mc.getCameraEntity()==mc.player&&mc.options.getCameraType().isFirstPerson()?GuardianPoseSockets.View.FIRST_PERSON:GuardianPoseSockets.View.THIRD_PERSON;
                for(var side:List.of("LEFT","RIGHT")){
                    var socket=GuardianPoseSockets.Socket.valueOf(side+(view==GuardianPoseSockets.View.FIRST_PERSON?"_HAND":"_PALM"));
                    var sample=GuardianPoseSockets.current(mc.player,view,socket);
                    if(sample.isPresent()&&from.distanceTo(sample.get().worldPosition())<.03)start=side;
                }
            }else{
                var primary=mc.level.getEntity(targetId==primaryId?branchId:primaryId);
                if(primary!=null&&from.distanceTo(primary.getPosition(partial).add(primary.getBoundingBox().getCenter().subtract(primary.position())))<.03)start="chain";
            }
            if(start==null)continue;
            String key=start+"/"+targetId+"/"+origin.work;
            if(!stormRibbonDraws.containsKey(key)){
                stormRibbonDraws.put(key,Map.of("cast",origin.cast,"sequence",Integer.toHexString(origin.sequence),"particle",origin.particle,
                        "material",origin.material,"from",coordinates(from),"to",coordinates(to),"vertices",vertices,"instances",instances));
                screenshot="storm-arc-"+start+"-"+targetId;
            }
        }
    }
    public static void effectRasters(Object work,List<?> rasters){
        boolean storm=phase>=6&&phase<=10||phase==19;
        boolean chaos=phase>=12&&phase<=16||phase>=20&&phase<=25;
        boolean gathering=phase>=3&&phase<=5;
        if(!ENABLED||done||(!storm&&!chaos&&!gathering))return;
        long frame=com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.frame();
        if(frame!=geometryFrame){effectGeometry.clear();geometryFrame=frame;}
        try{
            Object scene=read(read(work,"view"),"cast");
            if(!scene.getClass().getSimpleName().equals("NativeArcGrenadeParticles"))return;
            int sequence=(int)read(scene,"sequence");
            boolean ground=gatheringParentWorks.containsKey(sequence);
            if(gathering!=ground)return;
            if(ground&&!gatheringScenes.contains(scene))return;
            boolean paidEntry=sequence==0x80D82D34||sequence==0x80D8300D;
            if(sequence==0x80D8E759){
                long paid=(long)read(read(scene,"id"),"cast");
                Object updated=read(work,"frame");
                int records=0,births=0;
                for(Object group:(List<?>)read(updated,"groups")){
                    records+=((List<?>)read(group,"records")).size();
                    births+=(int)read(group,"newBirths");
                }
                surfaceModelPeak(paid,"rasters_called",1);
                surfaceModelPeak(paid,"births",births);
                surfaceModelPeak(paid,"records",records);
                surfaceModelPeak(paid,"raster_count",rasters.size());
            }
            boolean chest=sequence==0x80C3AF8C;
            boolean stormBody=sequence==0x80C36154;
            boolean beamChild=sequence==ChaosBeamEndpointObservation.CHILD;
            boolean ribbon=sequence==0x80C44E5B||sequence==0x80A5BA7C;
            boolean seven=sequence==0x80D82D47||sequence==0x80C3AFF7;
            boolean surface=surfaceSequences.contains(sequence);
            if(phase>=23&&!surface)return;
            boolean terminal=sequence==0x80C36176||sequence==0x80C3AF8E;
            if(!ground&&!ribbon&&!surface&&!terminal&&!seven&&(storm?!stormBody&&sequence!=0x80D82D34:!chest&&!beamChild&&sequence!=0x80D8300D))return;
            Object identity=read(scene,"id");
            int owner=(int)read(identity,"owner");long cast=(long)read(identity,"cast");
            long selectedCast=ground?ArcSuperPresentationSmoke.cast:storm?stormVoiceIdentity:paidVoiceIdentity;
            if(owner!=Minecraft.getInstance().player.getId()||cast!=selectedCast)return;
            Object collected=read(read(work,"frame"),"collected");
            String particle=(String)read(read(collected,"source"),"tag");
            if(sequence==0x80C3AFF7&&particle.equals("80C3AFA5")){
                var sample=beamW6Frames.computeIfAbsent(cast,k->new LinkedHashMap<>());
                Object updated=read(work,"frame"),runtime=read(read(collected,"effect"),"CPU");
                float dt=(float)read(work,"deltaSeconds");
                boolean active=(boolean)read(updated,"active");
                int records=0,births=0;
                for(Object group:(List<?>)read(updated,"groups")){
                    records+=((List<?>)read(group,"records")).size();births+=(int)read(group,"newBirths");
                }
                sample.putIfAbsent("first_source_age",read(runtime,"normalizedAge"));
                sample.put("frames",(int)sample.getOrDefault("frames",0)+1);
                sample.put("active_seconds",(double)sample.getOrDefault("active_seconds",0d)+(active?dt:0));
                sample.put("births",(int)sample.getOrDefault("births",0)+births);
                sample.put("peak_records",Math.max((int)sample.getOrDefault("peak_records",0),records));
                sample.put("raster_frames",(int)sample.getOrDefault("raster_frames",0)+(rasters.isEmpty()?0:1));
                sample.put("last_source_age",read(runtime,"normalizedAge"));
                sample.put("rate_fraction",read(read(runtime,"emitter"),"rateFraction"));
            }
            int expectedWork;
            String material;
            if(paidEntry||ground){
                material=null;expectedWork=-1;
            }else if(ribbon||surface){
                material=(String)((Map<?,?>)read(read(collected,"source"),"slots")).get(24);expectedWork=-1;
            }else if((stormBody||chest)&&!particle.equals("80C360AF")&&!remainingMaterials.containsKey(particle)){
                if(CHEST_DISTANCE)return;
                material=(String)((Map<?,?>)read(read(collected,"source"),"slots")).get(24);
                expectedWork=-1;
            }else if(terminal||remainingMaterials.containsKey(particle)&&(stormBody||chest)){
                material=remainingMaterials.get(particle);if(material==null)return;expectedWork=-1;
            }else if(seven){
                material=warlockMaterials.get(particle);if(material==null)return;expectedWork=-1;
            }else if(beamChild){
                var layer=ChaosBeamEndpointObservation.layers.get(particle);
                if(layer==null)return;
                expectedWork=layer.work();material=layer.material();
            }else if(stormBody){
                if(!particle.equals("80C360AF"))return;
                expectedWork=17;material="80C360AC";
            }else if(chest){
                expectedWork=switch(particle){
                    case "80C360AF" -> 13;
                    case "80C3611D" -> 33;
                    case "80C36121" -> 34;
                    default -> -1;
                };
                if(expectedWork<0||CHEST_DISTANCE&&expectedWork!=13)return;
                material=expectedWork==13?"80C360AC":"80C36117";
            }else return;
            Object effect=read(collected,"effect");
            for(Object entry:((Map<?,?>)read(read(scene,"batch"),"entries")).values()){
                if(read(entry,"effect")!=effect)continue;
                int actualWork=(int)read(read(entry,"request"),"workIndex");
                if(seven||expectedWork==-1)expectedWork=actualWork;
                else if(actualWork!=expectedWork)return;
                if(chest&&expectedWork==13)chestCollected++;
                for(Object raster:rasters){
                    String submitted=(String)read(raster,"material");
                    if(paidEntry||ground||submitted.equals(material))
                        effectGeometry.put(read(raster,"geometry"),new DrawOrigin(sequence,expectedWork,particle,submitted,(int)read(raster,"sourcePass"),cast,owner,effect,scene,read(work,"frame")));
                }
                break;
            }
        }catch(ReflectiveOperationException e){observationError=e.toString();}
    }
    public static void effectDraw(Object draw){
        int samples=endDistanceQuery(draw);
        if(!ENABLED||done||effectGeometry.isEmpty()||
                geometryFrame!=com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.frame())return;
        try{
            Object geometry=read(draw,"geometry");var origin=effectGeometry.remove(geometry);
            if(origin==null||!origin.material.equals(read(draw,"material")))return;
            int vertices=(int)read(geometry,"count"),instances=(int)read(geometry,"instances");
            if(vertices<=0||instances<=0)return;
            if(origin.sequence==0x80C44E5B||origin.sequence==0x80A5BA7C){recordRibbon(origin,vertices,instances);return;}
            if(surfaceSequences.contains(origin.sequence)){
                String key=Long.toString(origin.cast)+"/"+Integer.toHexString(origin.sequence)+"/"+origin.work+"/"+origin.particle;
                var row=surfaceDraws.computeIfAbsent(key,k->{var r=new LinkedHashMap<String,Object>();r.put("cast",origin.cast);r.put("owner",origin.owner);r.put("sequence",Integer.toHexString(origin.sequence));r.put("work",origin.work);r.put("particle",origin.particle);r.put("material",origin.material);r.put("draws",0);return r;});
                row.put("draws",(int)row.get("draws")+1);row.put("vertices",vertices);row.put("instances",instances);
                if((int)row.get("draws")==1)screenshot="chaos-surface-"+Integer.toHexString(origin.sequence)+"-"+origin.work;
                return;
            }
            if(origin.sequence==0x80C3AF8C){
                var release=NativeRoamingSuperClient.state(Minecraft.getInstance().player);
                if(release==null||release.castId()!=origin.cast||!release.consumesWeapons()
                        ||!"chaos_reach".equals(release.behaviour())){
                    failedCases.put("chaos_chest_release","Chest draw outside the matching live beam publication");
                    return;
                }
                if(phase==15&&origin.work==13&&chaosInitialBodyShown){
                    chaosLateChestDraw=true;
                    evidence.put("chaos_chest_after_hidden_entry",Map.of("cast",origin.cast,"frame",geometryFrame,"work",13));
                    screenshot="chaos-reach-after-hidden-entry";
                }
            }
            var fact=Map.<String,Object>of("owner",origin.owner,"cast",origin.cast,"sequence",Integer.toHexString(origin.sequence),
                    "work",origin.work,"particle",origin.particle,"material",origin.material,"pass",origin.pass,
                    "frame",geometryFrame,"vertices",vertices,"instances",instances);
            if(gatheringParentWorks.containsKey(origin.sequence)){
                gatheringGroundDraws.computeIfAbsent(origin.sequence,key->new LinkedHashMap<>()).putIfAbsent(origin.work,fact);
                return;
            }
            if(origin.sequence==0x80D82D34){stormStartDraws.putIfAbsent(origin.work,fact);return;}
            if(origin.sequence==0x80D8300D){chaosStartDraws.putIfAbsent(origin.work,fact);return;}
            if((origin.sequence==0x80C36154||origin.sequence==0x80C3AF8C)&&!origin.particle.equals("80C360AF")
                    &&!remainingMaterials.containsKey(origin.particle)){
                var row=remainingDraws.computeIfAbsent(Integer.toHexString(origin.sequence)+"/"+origin.work,k->new LinkedHashMap<>(fact));
                row.put("draws",(int)row.getOrDefault("draws",0)+1);row.put("last_frame",geometryFrame);
                return;
            }
            if(remainingMaterials.containsKey(origin.particle)){
                String key=Integer.toHexString(origin.sequence)+"/"+origin.work;
                var row=remainingDraws.computeIfAbsent(key,k->new LinkedHashMap<>(fact));
                row.put("last_frame",geometryFrame);row.put("draws",(int)row.getOrDefault("draws",0)+1);
                var values=(Map<?,?>)read(origin.scene,"named");
                row.put("inputs",new LinkedHashMap<>(values));
                if(origin.sequence==0x80C36154)parentInputStates.add(values.get("AA44923D")+"/"+values.get("4CB26149"));
                int drawCount=(int)row.get("draws");
                if(drawCount==1||(origin.sequence==0x80C36176||origin.sequence==0x80C3AF8E)&&(drawCount==4||drawCount==12))screenshot="warlock-remaining-"+Integer.toHexString(origin.sequence)+"-"+origin.work+"-draw"+drawCount;
                if(origin.sequence==0x80C36176||origin.sequence==0x80C3AF8E){terminalCasts.add(origin.cast);return;}
                if(origin.sequence==0x80C36154||origin.work==31||origin.work==32)return;
            }
            if(origin.sequence==0x80D82D47||origin.sequence==0x80C3AFF7){
                if(warlockLayerPictures.add(origin.sequence))screenshot=origin.sequence==0x80D82D47?"stormtrance-palm-layers":"chaos-reach-main-layers";
                String key=Integer.toHexString(origin.sequence)+"/"+origin.work;
                var row=warlockLayerDraws.get(key);
                boolean firstDraw=row==null;
                if(firstDraw){row=new LinkedHashMap<>(fact);row.put("draws",0);warlockLayerDraws.put(key,row);}
                row.put("draws",(int)row.get("draws")+1);row.put("last_frame",geometryFrame);
                row.put("inputs",new LinkedHashMap<>((Map<?,?>)read(origin.scene,"named")));
                var values=(Map<?,?>)read(origin.scene,"named");
                for(String input:List.of("38A800CB","3F0AA68D","5033FF29","A6FAFA1A","78401F5E")){
                    if(!(values.get(input) instanceof Float value))continue;
                    float[] range=(float[])row.computeIfAbsent("range_"+input,k->new float[]{value,value});
                    range[0]=Math.min(range[0],value);range[1]=Math.max(range[1],value);
                }
                Object locations=read(read(origin.updated,"collected"),"locations");
                row.put("locations",read(locations,"inputLocations"));
                if(firstDraw)try{
                    Files.createDirectories(OUTPUT);
                    Files.writeString(OUTPUT.resolve("seven-layer-first-draws.json"),new GsonBuilder().setPrettyPrinting().create().toJson(
                            Map.of("draws",warlockLayerDraws,"works",warlockWorkEvents,"complete",false)));
                }catch(java.io.IOException e){observationError=e.toString();}
                return;
            }
            if(origin.sequence==ChaosBeamEndpointObservation.CHILD){
                ChaosBeamEndpointObservation.drawn(origin.cast,origin.work,origin.scene,fact);
                return;
            }
            if(origin.sequence==0x80C36154){
                if(stormMidCamera()&&samples>=0){
                    stormMidQueries++;
                    measureChestDistance(draw,origin,fact,samples);
                }
                if(stormChest==null){
                    var player=Minecraft.getInstance().player;
                    Object host=chestScene(origin.owner);
                    if(host==null||read(host,"particles")!=origin.scene||!read(host,"paid").equals(origin.cast))
                        throw new IllegalStateException("Storm body draw lost its own sustain phase");
                    var socket=GuardianPoseSockets.current(player,GuardianPoseSockets.View.THIRD_PERSON,GuardianPoseSockets.Socket.CHEST);
                    if(socket.isEmpty())return;
                    var row=new LinkedHashMap<String,Object>(fact);
                    row.put("captured_chest_frame",GuardianPoseSockets.frame());stormChest=row;
                }
            }else if(origin.work==33||origin.work==34){
                if(!chaosBodyArcs.containsKey(origin.work)){
                    Object locations=read(read(origin.updated,"collected"),"locations");
                    var points=(List<?>)read(locations,"inputLocations");
                    Object layout=read(locations,"source");
                    var start=observedEndpoint(points,(int)read(layout,"endpointA"));
                    var end=observedEndpoint(points,(int)read(layout,"endpointB"));
                    var player=Minecraft.getInstance().player;
                    var view=GuardianPoseSockets.View.THIRD_PERSON;
                    boolean right=origin.work==33;
                    var hand=GuardianPoseSockets.current(player,view,right?GuardianPoseSockets.Socket.RIGHT_HAND:GuardianPoseSockets.Socket.LEFT_HAND);
                    var foot=GuardianPoseSockets.current(player,view,right?GuardianPoseSockets.Socket.RIGHT_FOOT:GuardianPoseSockets.Socket.LEFT_FOOT);
                    if(start.distanceToSqr(end)>0&&hand.isPresent()&&foot.isPresent()
                            &&hand.get().frame()==geometryFrame&&foot.get().frame()==geometryFrame){
                        Object space=read(origin.scene,"space");
                        var convert=space.getClass().getDeclaredMethod("positionToMc",Vec3.class);
                        convert.setAccessible(true);
                        double handError=((Vec3)convert.invoke(space,start)).distanceTo(hand.get().worldPosition());
                        double footError=((Vec3)convert.invoke(space,end)).distanceTo(foot.get().worldPosition());
                        if(handError>.001||footError>.001)return;
                        var row=new LinkedHashMap<String,Object>(fact);
                        row.put("hand_source",coordinates(start));
                        row.put("foot_source",coordinates(end));
                        row.put("side",right?"right":"left");
                        row.put("hand_error_blocks",handError);
                        row.put("foot_error_blocks",footError);
                        row.put("length_source_units",start.distanceTo(end));
                        chaosBodyArcs.put(origin.work,row);
                    }
                }
            }else if(phase==12){
                if(CHEST_DISTANCE){
                    measureChestDistance(draw,origin,fact,samples);
                    return;
                }
                if(chestDraws++==0)screenshot="chaos-reach-chest";
                chestAllocations.add(origin.effect);
                Long cycleStart=chestCycleStarts.get(origin.cast);
                if(cycleStart!=null)chestDrawnCycles.putIfAbsent(cycleStart,Map.of("cast",origin.cast,
                        "source_start",cycleStart,"draw_frame",geometryFrame,"work",origin.work));
                evidence.putIfAbsent("chaos_chest_first_draw",fact);
                captureChestPlacement(origin,fact);
            }
        }catch(ReflectiveOperationException|RuntimeException e){observationError=e.toString();}
    }

    private static Vec3 observedEndpoint(List<?> slots,int index)throws ReflectiveOperationException{
        Object pose=((List<?>)slots.get(index)).getFirst();
        float[] xyz=(float[])read(pose,"positionScale");
        return new Vec3(xyz[0],xyz[1],xyz[2]);
    }

    @SubscribeEvent public static void distanceCamera(RenderFrameEvent.Pre event){
        if(!ENABLED||done)return;
        var mc=Minecraft.getInstance();
        boolean storm=stormMidCamera();
        if(distanceRow!=null&&distanceFrame!=GuardianPoseSockets.frame())distanceRow=null;
        boolean dischargeSide=!CHEST_DISTANCE&&phase==8;
        if(!storm&&!dischargeSide)restoreStormCamera(mc);
        if(!storm&&!dischargeSide&&(!CHEST_DISTANCE||phase!=12||distanceIndex>=distanceUnits.length))return;
        var player=mc.player;
        if(player==null||mc.level==null)return;
        float partial=mc.getTimer().getGameTimeDeltaPartialTick(false);
        var aim=player.getPosition(partial).add(0,player.getEyeHeight()*.86,0);
        var forward=Vec3.directionFromRotation(0,player.yBodyRot);
        if((storm||dischargeSide)&&stormPriorCamera==null){stormPriorCamera=mc.options.getCameraType();stormPriorView=mc.getCameraEntity();}
        var eye=aim.add(forward.scale(NativeSkillMetric.blocks(distanceUnits[storm?1:distanceIndex])));
        if(dischargeSide){
            aim=player.getPosition(partial).add(0,1.25,2.7);
            eye=aim.add(-5.5,1.4,1.2);
            if((ticks==25||ticks==35||ticks==43||ticks==51)&&ribbonPictures.add(ticks))screenshot="storm-ribbons-side-"+ticks;
        }
        if(distanceCamera==null)distanceCamera=new net.minecraft.world.entity.decoration.ArmorStand(mc.level,eye.x,eye.y,eye.z);
        var delta=aim.subtract(eye);
        float yaw=(float)Math.toDegrees(Math.atan2(-delta.x,delta.z));
        float pitch=(float)Math.toDegrees(Math.atan2(-delta.y,delta.horizontalDistance()));
        distanceCamera.setPos(eye.x,eye.y-distanceCamera.getEyeHeight(),eye.z);
        distanceCamera.setYRot(yaw);distanceCamera.yRotO=yaw;
        distanceCamera.setYHeadRot(yaw);distanceCamera.yHeadRotO=yaw;
        distanceCamera.setXRot(pitch);distanceCamera.xRotO=pitch;distanceCamera.setOldPosAndRot();
        if(mc.getCameraEntity()!=distanceCamera)mc.setCameraEntity(distanceCamera);
        mc.options.setCameraType(CameraType.FIRST_PERSON);
    }

    public static void beginDistanceQuery(Object draw){
        boolean storm=stormMidCamera();
        if(!ENABLED||done||(!storm&&(!CHEST_DISTANCE||phase!=12||distanceIndex>=distanceUnits.length))||distanceRow!=null
                ||distanceQuery!=0||geometryFrame!=GuardianPoseSockets.frame())return;
        try{
            var source=effectGeometry.get(read(draw,"geometry"));
            if(source==null||source.sequence!=(storm?0x80C36154:0x80C3AF8C)||source.work!=(storm?17:13))return;
            if(GL15.glGetQueryi(GL15.GL_SAMPLES_PASSED,GL15.GL_CURRENT_QUERY)!=0)return;
            distanceQuery=GL15.glGenQueries();queriedDraw=draw;
            GL15.glBeginQuery(GL15.GL_SAMPLES_PASSED,distanceQuery);
        }catch(ReflectiveOperationException e){observationError=e.toString();}
    }

    private static int endDistanceQuery(Object draw){
        if(queriedDraw!=draw||distanceQuery==0)return -1;
        GL15.glEndQuery(GL15.GL_SAMPLES_PASSED);
        try{
            return GL15.glGetQueryObjecti(distanceQuery,GL15.GL_QUERY_RESULT);
        }finally{
            GL15.glDeleteQueries(distanceQuery);queriedDraw=null;distanceQuery=0;
        }
    }

    private static float[] uniformRow(int vertex,String name){
        int location=GL20.glGetUniformLocation(vertex,name);
        if(location<0)throw new IllegalStateException("Missing active W13 vertex uniform "+name);
        float[] data=new float[4];GL20.glGetUniformfv(vertex,location,data);return data;
    }

    private static float[][] firstInstance(Object geometry)throws ReflectiveOperationException{
        float[][] rows=new float[3][];
        int previous=GL11.glGetInteger(GL31.GL_COPY_READ_BUFFER);
        try{
            for(Object vertex:(List<?>)read(geometry,"vertices")){
                String semantic=(String)read(vertex,"semantic");
                int index=switch(semantic){case "TEXCOORD0"->0;case "TEXCOORD1"->1;case "TEXCOORD2"->2;default->-1;};
                if(index<0)continue;
                if((int)read(vertex,"components")!=4||(int)read(vertex,"glType")!=GL11.GL_FLOAT||(int)read(vertex,"divisor")!=1)
                    throw new IllegalStateException("Unexpected W13 stream layout "+semantic);
                GL15.glBindBuffer(GL31.GL_COPY_READ_BUFFER,(int)read(vertex,"sourceBuffer"));
                rows[index]=new float[4];GL15.glGetBufferSubData(GL31.GL_COPY_READ_BUFFER,(long)read(vertex,"offset"),rows[index]);
            }
        }finally{GL15.glBindBuffer(GL31.GL_COPY_READ_BUFFER,previous);}
        for(var data:rows)if(data==null)throw new IllegalStateException("Incomplete W13 GPU vertex stream");
        return rows;
    }

    private static void measureChestDistance(Object draw,DrawOrigin origin,Map<String,Object> fact,int samples)throws ReflectiveOperationException{
        var mc=Minecraft.getInstance();var player=mc.player;
        boolean storm=origin.sequence==0x80C36154;
        int band=storm?1:distanceIndex;
        if(distanceCamera==null||band>=distanceUnits.length||distanceRow!=null||mc.getCameraEntity()!=distanceCamera)return;
        var captured=GuardianPoseSockets.current(player,GuardianPoseSockets.View.THIRD_PERSON,GuardianPoseSockets.Socket.CHEST);
        if(captured.isEmpty()||captured.get().frame()!=geometryFrame)return;
        var camera=mc.gameRenderer.getMainCamera().getPosition();
        var chest=captured.get().worldPosition();
        if(camera.subtract(chest).dot(Vec3.directionFromRotation(0,player.yBodyRot))<=0)return;
        if(storm){
            if(origin.cast!=stormVoiceIdentity||samples<0)return;
        }else{
            if(distanceCast!=0&&distanceCast!=origin.cast)throw new IllegalStateException("W13 distance observations crossed casts");
            distanceCast=origin.cast;
        }

        int pipeline=GL11.glGetInteger(GL41.GL_PROGRAM_PIPELINE_BINDING);
        if(pipeline==0)throw new IllegalStateException("W13 returned without its bound pipeline");
        int vertex=GL41.glGetProgramPipelinei(pipeline,GL20.GL_VERTEX_SHADER);
        var x=uniformRow(vertex,"C_cb1[0]");var y=uniformRow(vertex,"C_cb1[1]");var z=uniformRow(vertex,"C_cb1[2]");
        var emitter=uniformRow(vertex,"C_cb1[3]");var eye=uniformRow(vertex,"C_cb12[7]");
        float scalar=uniformRow(vertex,"C_cb0[115]")[0];
        float[][] inputs=firstInstance(read(draw,"geometry"));var local=inputs[1];
        float[] centre=new float[3];
        for(int i=0;i<3;i++)centre[i]=Math.fma(z[i],local[2],Math.fma(x[i],local[0],y[i]*local[1]))+emitter[i];
        var particle=new Vec3(centre[0],centre[1],centre[2]);var shaderEye=new Vec3(eye[0],eye[1],eye[2]);
        double distance=particle.distanceTo(shaderEye);
        double fade=Math.clamp(Math.min(.125*distance-1.875,10000-distance),0,1);
        boolean correctBand=switch(band){case 0->fade==0;case 1->fade>0&&fade<1;default->fade==1;};
        if(!correctBand)return;
        var groups=(List<?>)read(origin.updated,"groups");
        if(groups.size()!=1)throw new IllegalStateException("W13 chest group count "+groups.size());
        var source=(float[])read(read(groups.getFirst(),"current"),"positionScale");
        Object space=read(origin.scene,"space");
        var toMc=space.getClass().getDeclaredMethod("positionToMc",Vec3.class);toMc.setAccessible(true);
        var emitterWorld=(Vec3)toMc.invoke(space,new Vec3(source[0],source[1],source[2]));
        if(chest.distanceTo(emitterWorld)>.001)throw new IllegalStateException("W13 did not draw on the same-frame chest");
        double alpha=inputs[0][3]>Float.intBitsToFloat(0x3f7fbe77)?0:fade*scalar;
        float epsilon=Float.intBitsToFloat(0x358637bd);
        var row=new LinkedHashMap<String,Object>(fact);
        row.put("band",distanceNames[band]);row.put("observer_entity",distanceCamera.getId());
        row.put("camera_world",coordinates(camera));row.put("joint11_chest_world",coordinates(chest));row.put("emitter_world",coordinates(emitterWorld));
        row.put("emitter_camera_blocks",emitterWorld.distanceTo(camera));row.put("socket_error_blocks",emitterWorld.distanceTo(chest));
        row.put("vertex_program",vertex);row.put("shader_eye",eye);row.put("rigid_translation",emitter);row.put("particle_local_row",local);
        row.put("shader_centre_source",centre);row.put("particle_camera_source_units",distance);row.put("material_cb0_115_x_readback",scalar);
        row.put("computed_distance_factor",fade);row.put("age_v0w",inputs[0][3]);row.put("v2w",inputs[2][3]);
        row.put("v2z_size",inputs[2][2]);row.put("computed_vertex_alpha",alpha);
        row.put("computed_first_instance_clipped",alpha<epsilon||inputs[2][3]<epsilon);
        if(samples>=0)row.put("submitted_draw_samples_passed",samples);
        if(storm){
            stormMidQualified++;
            if(stormMidMeasured==null||samples>samples(stormMidMeasured))stormMidMeasured=row;
            if(stormMidCaptured!=null&&samples<=samples(stormMidCaptured))return;
        }
        distanceRow=row;distanceFrame=geometryFrame;
    }

    private static List<Double> coordinates(Vec3 point){return List.of(point.x,point.y,point.z);}

    private static void captureChestPlacement(DrawOrigin origin,Map<String,Object> draw)throws ReflectiveOperationException{
        var mc=Minecraft.getInstance();var player=mc.player;
        var cameraType=mc.options.getCameraType();
        if(cameraType.isFirstPerson()||chestPlacements.containsKey(cameraType.name()))return;
        var captured=GuardianPoseSockets.current(player,GuardianPoseSockets.View.THIRD_PERSON,GuardianPoseSockets.Socket.CHEST);
        if(captured.isEmpty()||captured.get().frame()!=geometryFrame)return;
        // CPU80C360A9 explicitly selects transform 0 for both birth and render.
        // Work13 selected one locator. The source socket has zero local translation.
        var groups=(List<?>)read(origin.updated,"groups");
        if(groups.size()!=1)return;
        Object group=groups.getFirst();
        if(((List<?>)read(group,"records")).isEmpty())return;
        float[] source=(float[])read(read(group,"current"),"positionScale");
        Object space=read(origin.scene,"space");
        var toMc=space.getClass().getDeclaredMethod("positionToMc",Vec3.class);toMc.setAccessible(true);
        var emitter=(Vec3)toMc.invoke(space,new Vec3(source[0],source[1],source[2]));
        var chest=captured.get().worldPosition();float partial=mc.getTimer().getGameTimeDeltaPartialTick(false);
        var feet=player.getPosition(partial);var camera=mc.gameRenderer.getMainCamera().getPosition();
        var forward=Vec3.directionFromRotation(0,player.yBodyRot);
        double facing=camera.subtract(feet).dot(forward);
        if(cameraType==CameraType.THIRD_PERSON_FRONT&&facing<=0)return;
        var row=new LinkedHashMap<String,Object>(draw);
        row.put("camera_type",cameraType.name());row.put("camera_world",coordinates(camera));row.put("camera_forward_distance",facing);
        row.put("chest_capture_frame",captured.get().frame());row.put("socket","6DFE676D");row.put("source_joint",11);
        row.put("emitter_source",List.of(source[0],source[1],source[2]));row.put("emitter_world",coordinates(emitter));
        row.put("captured_chest_world",coordinates(chest));row.put("feet_world",coordinates(feet));
        row.put("chest_distance_blocks",emitter.distanceTo(chest));row.put("feet_distance_blocks",emitter.distanceTo(feet));
        if(phase==12){
            var view=GuardianPoseSockets.View.THIRD_PERSON;
            var shoulder=GuardianPoseSockets.current(player,view,GuardianPoseSockets.Socket.RIGHT_SHOULDER);
            var hand=GuardianPoseSockets.current(player,view,GuardianPoseSockets.Socket.RIGHT_HAND);
            var left=GuardianPoseSockets.current(player,view,GuardianPoseSockets.Socket.LEFT_SHOULDER);
            if(shoulder.isPresent()&&hand.isPresent()&&left.isPresent()&&shoulder.get().frame()==geometryFrame
                    &&hand.get().frame()==geometryFrame&&left.get().frame()==geometryFrame){
                var arm=hand.get().worldPosition().subtract(shoulder.get().worldPosition());
                var across=left.get().worldPosition().subtract(shoulder.get().worldPosition());
                var aim=com.atlanticpho.destiny2mod.client.animation.NativeGuardianViewInput.view(player,partial);
                row.put("world_aim",coordinates(aim));row.put("right_shoulder_to_hand",coordinates(arm));
                row.put("shoulders_right_to_left",coordinates(across));
                row.put("arm_to_aim_degrees",Math.toDegrees(Math.acos(Math.clamp(arm.normalize().dot(aim),-1,1))));
            }
        }
        chestPlacements.put(cameraType.name(),row);
        if(emitter.distanceTo(chest)>0.001||emitter.distanceTo(feet)<=emitter.distanceTo(chest))
            failedCases.put("chaos_chest_placement","W13 emitter differs from the current captured third-person chest locator");
        if(phase==12&&cameraType==CameraType.THIRD_PERSON_FRONT)frontChestFrame=geometryFrame;
    }

    private static Object read(Object instance,String field)throws ReflectiveOperationException{
        var declared=instance.getClass().getDeclaredField(field);
        declared.setAccessible(true);
        return declared.get(instance);
    }
    private static List<?> lightSnapshot=List.of();
    private static int lightOrdinal;
    private static final Map<Integer,Object> chaosLightDraws=new LinkedHashMap<>();
    public static void chaosLightFrame(Object prepared){
        lightSnapshot=List.of();lightOrdinal=0;
        if(!ENABLED||done||CHEST_DISTANCE)return;
        if(phase<7||phase>22)return;
        try{lightSnapshot=(List<?>)read(read(prepared,"lights"),"lights");}
        catch(ReflectiveOperationException e){observationError=e.toString();}
    }
    public static void chaosLightDraw(String material){
        if(lightOrdinal>=lightSnapshot.size())return;
        Object light=lightSnapshot.get(lightOrdinal++);
        if(material.equals("80D86BFF")||material.equals("80D86C70")){
            try{
                int tag=(int)read(light,"sourceTag");
                int work=switch(tag){case 0x80D86E8D->1;case 0x80D86C02->0;case 0x80D86C74->22;default->-1;};
                if(work>=0&&material.equals(read(light,"rasterMaterial")))recordEntryAux(tag==0x80D86E8D,work,"lights",(int)read(light,"instance"),
                        Map.of("source",Integer.toHexString(tag),"material",material,"compute",read(light,"computeMaterial")));
            }catch(ReflectiveOperationException e){observationError=e.toString();}
            return;
        }
        if(material.equals("80C2F0C7")){
            try{
                for(var host:((Map<?,?>)staticRenderField("NativeArcWarlockBodyEffect","casts")).values()){
                    if((int)read(read(host,"definition"),"sequence")!=0x80C3AFF7||!read(host,"paid").equals(paidVoiceIdentity))continue;
                    Object aux=read(read(host,"particles"),"auxiliary"),entry=((Map<?,?>)read(aux,"lights")).get(10);
                    if(entry!=null&&read(entry,"handle").equals(read(light,"instance")))beamOpticalDraws.put("light/10",Map.of(
                        "cast",paidVoiceIdentity,"sequence","80c3aff7","work",10,"material",material,"frame",GuardianPoseSockets.frame()));
                }
            }catch(ReflectiveOperationException e){observationError=e.toString();}
            return;
        }
        if(material.equals("80A5B537")){
            try{
                int handle=(int)read(light,"instance");
                for(var host:(List<?>)staticRenderField("NativeArcGrenadePhases","contacts")){
                    int sequence=(int)read(read(host,"definition"),"sequence");
                    if(sequence!=0x80C36176&&sequence!=0x80C3AF8E||read(host,"owner")!=Minecraft.getInstance().player)continue;
                    var aux=read(read(host,"particles"),"auxiliary");
                    var entry=((Map<?,?>)read(aux,"lights")).get(25);
                    if(entry!=null&&(int)read(entry,"handle")==handle)terminalLights.put(Integer.toHexString(sequence),Map.of(
                            "cast",read(host,"paid"),"work",25,"handle",handle,"material",material,"frame",GuardianPoseSockets.frame()));
                }
            }catch(ReflectiveOperationException e){observationError=e.toString();}
            return;
        }
        boolean storm=phase>=7&&phase<=10;
        int first=storm?41:37;
        int work=material.equals("80A5B506")?first:material.equals("80A5B50B")?first+1:0;
        var recorded=storm?stormLights:chaosLightDraws;
        try{
            var p=Minecraft.getInstance().player;
            int tag=(int)read(light,"sourceTag"),handle=(int)read(light,"instance");
            boolean hand=storm&&material.equals("80A5B4B3");
            if(hand)work=switch(tag){case 0x80A5B4B9->21;case 0x80A5B4DE->29;default->0;};
            if(work==0||recorded.containsKey(work)||!material.equals(read(light,"rasterMaterial")))return;
            if(!hand&&tag!=(work==first?0x80A5B50A:0x80A5B50F))return;
            var compute=read(light,"computeMaterial");
            if(!(hand?"80A5B4B6":work==first?"80A5B507":"80A5B50C").equals(compute))return;
            var field=Class.forName("com.atlanticpho.destiny2mod.client.render.NativeArcWarlockBodyEffect").getDeclaredField("casts");
            field.setAccessible(true);
            Object host=null;
            for(var candidate:((Map<?,?>)field.get(null)).values())
                if(read(candidate,"owner")==p&&(int)read(read(candidate,"definition"),"sequence")== (storm?0x80C36154:0x80C3AF8C)){host=candidate;break;}
            if(host==null||read(host,"owner")!=p||!read(host,"paid").equals(storm?stormVoiceIdentity:paidVoiceIdentity))return;
            int sequence=(int)read(read(host,"particles"),"sequence");
            if(sequence!=(storm?0x80C36154:0x80C3AF8C))return;
            var aux=read(read(host,"particles"),"auxiliary");
            var entry=((Map<?,?>)read(aux,"lights")).get(work);
            if(entry==null||(int)read(entry,"handle")!=handle)return;
            var row=new LinkedHashMap<String,Object>();row.put("owner",p.getId());row.put("paid_cast",read(host,"paid"));
            row.put("sequence",Integer.toHexString(sequence));row.put("work",work);row.put("source_light",Integer.toHexString(tag));
            row.put("handle",handle);row.put("source_route",hand?(work==21?7:6):14);row.put("raster",material);row.put("compute",compute);
            row.put("render_frame",com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.frame());
            row.put("source_pose",read(read(read(light,"sourceView"),"pose"),"positionScale"));recorded.put(work,row);
        }catch(ReflectiveOperationException e){observationError=e.toString();}
    }
    private static boolean sharedStormWork(Object source)throws ReflectiveOperationException{
        int sequence=(int)read(source,"sequence");
        return (sequence==0x80C36154||sequence==0x80C36177)&&Integer.valueOf(1).equals(read(source,"workIndex"));
    }
    public static void soundSubmitted(Object playback,Object source){
        if(!ENABLED||done)return;
        try{
            if((int)read(source,"sequence")==0x80C36180&&(int)read(source,"workIndex")==1
                    &&read(playback,"owner")==Minecraft.getInstance().player)
                submittedThresholdPlayback=playback;
        }catch(ReflectiveOperationException e){observationError=e.toString();}
    }
    public static void soundAction(Object playback,Object session,JsonObject action,Object timing){
        if(!ENABLED||done)return;
        try{
            if(!sharedStormWork(read(session,"source")))return;
            var row=Map.<String,Object>of("target",action.get("target").getAsString(),
                "source_delay_seconds",read(timing,"delaySeconds"),"executed_at_seconds",read(playback,"now"));
            stormSoundActions.computeIfAbsent(playback,k->new ArrayList<>()).add(row);
        }catch(ReflectiveOperationException e){observationError=e.toString();}
    }
    /** Match PCM to the actual paid playback object; a sound event alone cannot satisfy the check. */
    public static void pcmReturned(Object stream,ByteBuffer returned){
        if(!ENABLED||done||returned==null)return;
        try{
            var voice=read(stream,"voice");
            var session=read(voice,"session");
            var source=read(session,"source");
            boolean storm=sharedStormWork(source);
            int sequence=(int)read(source,"sequence"),work=(int)read(source,"workIndex");
            boolean threshold=sequence==0x80C36180&&work==1;
            if(!storm&&!threshold&&(sequence!=0x80C3AF8F||work!=0))return;
            var playback=read(session,"this$0");
            var data=returned.duplicate().order(ByteOrder.LITTLE_ENDIAN);
            int nonzero=0;
            while(data.remaining()>=2)if(data.getShort()!=0)nonzero++;
            if(threshold){
                String leaf=(String)read(voice,"currentLeaf");
                dischargeSamples.computeIfAbsent(playback,k->new ConcurrentHashMap<>())
                        .computeIfAbsent(leaf,k->new LongAdder()).add(nonzero);
            }else if(storm){
                String leaf=(String)read(voice,"currentLeaf");
                JsonObject nodes=(JsonObject)read(session,"nodes");
                String branch=leaf;
                while(nodes.has(branch)&&!branch.equals("00C101B4")&&!branch.equals("1806F0BC")){
                    String parent=nodes.getAsJsonObject(branch).get("parent").getAsString();
                    if(parent.equals(branch))break;
                    branch=parent;
                }
                stormSoundLeaves.computeIfAbsent(playback,k->new ConcurrentHashMap<>())
                    .computeIfAbsent(branch+"/"+leaf,k->new LongAdder()).add(nonzero);
            }else audioSamples.computeIfAbsent(playback,key->new LongAdder()).add(nonzero);
        }catch(ReflectiveOperationException e){observationError=e.toString();}
    }
    private static void sourceEvent(NativeArcSuperAudio.SourceEvent event){
        if(priorAudioProbe!=null)priorAudioProbe.accept(event);
        if((event.inventory()!=NativeChaosReachMotion.INVENTORY&&event.inventory()!=1081893460L)
                ||event.owner()!=Minecraft.getInstance().player)return;
        if(!event.phase().equals("start")){
            if(event.sequence()==0x80C36180&&event.work()==1&&event.phase().equals("entry")&&event.identity()==stormVoiceIdentity){
                dischargeThresholdPlayback=submittedThresholdPlayback;
                submittedThresholdPlayback=null;
                dischargeThresholdEntries++;
            }
            if(event.inventory()==NativeChaosReachMotion.INVENTORY&&event.identity()==fastChaosIdentity){
                if(event.phase().equals("cast_end_source_tail"))chaosTailEnded=true;
                if(event.phase().equals("source_finished"))chaosMixerFinished=true;
            }
            return;
        }
        try{
            WarlockBodyMaterialObservation.paid(event.owner().getId(),event.identity());
            var field=NativeArcSuperAudio.class.getDeclaredField("VOICES");field.setAccessible(true);
            var voices=(Map<?,?>)field.get(null);
            var playback=read(voices.get(GuardianActionIdentity.cast(event.identity())),"audio");
            var fact=Map.of("owner",event.owner().getId(),"identity",event.identity(),"sequence",Integer.toHexString(event.sequence()),"work",event.work());
            if(event.inventory()==1081893460L){
                stormVoice=playback;stormVoiceIdentity=event.identity();evidence.putIfAbsent("stormtrance_audio_source",fact);
            }else{
                paidVoice=playback;paidVoiceIdentity=event.identity();evidence.putIfAbsent("chaos_audio_source",fact);
                if(phase==15)fastChaosIdentity=event.identity();
            }
        }catch(ReflectiveOperationException e){observationError=e.toString();}
    }
    private static net.minecraft.world.entity.animal.IronGolem target(net.minecraft.server.level.ServerLevel level,double x,double z){
        var entity=EntityType.IRON_GOLEM.create(level);
        entity.setNoAi(true);entity.setNoGravity(true);entity.setPos(x,FLOOR+1,z);
        entity.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);entity.setHealth(1000);
        entity.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
        level.addFreshEntity(entity);return entity;
    }
    private static float health(Minecraft mc,int entityId){
        return ((net.minecraft.world.entity.LivingEntity)mc.level.getEntity(entityId)).getHealth();
    }

    public static void actionPacket(GuardianActionPacket packet,boolean after){
        if(!ENABLED||done||phase<6||phase>10)return;
        var mc=Minecraft.getInstance();var player=mc.player;
        if(player==null||packet.entityId()!=player.getId())return;
        var row=new LinkedHashMap<String,Object>();
        row.put("boundary",after?"return":"entry");row.put("action",packet.action());
        row.put("identity",packet.instance());row.put("duration",packet.duration());
        row.put("wire_age",packet.serverPublishedTick()-packet.start());
        row.put("world_age",player.level().getGameTime()-packet.start());
        row.put("active_action",GuardianActionClient.actionKind(player));
        row.put("active_identity",GuardianActionClient.actionInstance(player));
        stormPackets.add(row);
    }

    @SubscribeEvent public static void drawn(net.neoforged.neoforge.client.event.RenderPlayerEvent.Post event){
        if(!ENABLED||done||event.getEntity()!=Minecraft.getInstance().player)return;
        boolean expiry=phase==19;
        if(!expiry&&(phase<7||phase>10))return;
        var owner=event.getEntity();
        if(GuardianActionClient.actionKind(owner)!=37||GuardianActionIdentity.cast(GuardianActionClient.actionInstance(owner))!=(expiry?expiryCast:stormCast))return;
        var frame=GuardianActionClient.motionFrame(owner,event.getPartialTick());
        if(frame!=null&&frame.definition().action()==37&&frame.sample().weight()>0){
            String key=expiry?"stormtrance_held_expiry":"stormtrance_recovery";
            evidence.put(key+"_clip",frame.definition().clip());
            evidence.put(key+"_draw",Map.of("identity",GuardianActionClient.actionInstance(owner),"time",frame.sourceTime(),"weight",frame.sample().weight()));
        }
    }

    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!ENABLED||done)return;
        var mc=Minecraft.getInstance();
        mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof AccessibilityOnboardingScreen||mc.screen instanceof GuardianClassScreen)mc.setScreen(null);
        if(mc.level==null||mc.player==null||mc.getOverlay()!=null||screenshot!=null)return;
        try{
            if(observationError!=null)throw new IllegalStateException(observationError);
            if(++ticks>480)throw new IllegalStateException("Timed out at phase "+phase);
            switch(phase){
                case 0->{
                    var client=mc.player;
                    var server=mc.getSingleplayerServer();if(server==null)return;
                    Files.createDirectories(OUTPUT);
                    var candidate=System.getProperty("destiny2mod.guardianFeedbackCandidate","");
                    var plan=Path.of(System.getProperty("destiny2mod.guardianFeedbackPlan"));
                    var digest=HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(plan)));
                    evidence.put("frozen_candidate_sha256",candidate);evidence.put("frozen_plan_sha256",digest);
                    if(!candidate.matches("[a-fA-F0-9]{64}")||!digest.equalsIgnoreCase(System.getProperty("destiny2mod.guardianFeedbackPlanSha256","")))
                        throw new IllegalStateException("Frozen candidate/plan identity missing or changed");
                    var pack=String.valueOf(Class.forName("net.irisshaders.iris.Iris").getMethod("getCurrentPackName").invoke(null));
                    if(!MeshShaders.isIrisShaderPackInUse()||!pack.toLowerCase(java.util.Locale.ROOT).contains("photon"))
                        throw new IllegalStateException("Expected Photon, found "+pack);
                    evidence.put("shader_pack",pack);
                    priorAudioProbe=NativeArcSuperAudio.sourceEventProbe;
                    NativeArcSuperAudio.sourceEventProbe=ArcSuperPresentationSmoke::sourceEvent;
                    priorCamera=mc.options.getCameraType();
                    mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);
                    server.execute(()->{
                        var p=server.getPlayerList().getPlayer(client.getUUID());
                        GuardianAbilities.cancel(p);p.setGameMode(GameType.SURVIVAL);p.setInvulnerable(true);
                        var guardian=CHEST_DISTANCE?GuardianClass.WARLOCK:GuardianClass.HUNTER;
                        p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),guardian);
                        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(guardian,GuardianElement.ARC));
                        NativeSuperAnimations.select(p,1);
                        p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);
                        var level=p.serverLevel();level.setDayTime(6000);
                        for(int x=-5;x<=8;x++)for(int z=-8;z<=20;z++)level.setBlock(new BlockPos(x,FLOOR,z),Blocks.SMOOTH_STONE.defaultBlockState(),3);
                        p.teleportTo(level,.5,FLOOR+1,.5,0,CHEST_DISTANCE?0:6);
                        for(var old:level.getEntitiesOfClass(net.minecraft.world.entity.animal.IronGolem.class,
                            new net.minecraft.world.phys.AABB(-5,FLOOR,0,8,FLOOR+5,20),e->e.getTags().contains("d2_arc_super_fixture")))old.discard();
                        if(!CHEST_DISTANCE){
                            var primary=target(level,5.5,9);primary.addTag("d2_arc_super_fixture");primaryId=primary.getId();
                        }
                        GuardianMovementEvents.sync(p,"");GuardianAbilities.sync(p);ready=true;
                    });
                    if(CHEST_DISTANCE){phase=11;ticks=0;}else next();
                }
                case 1->{
                    if(!ready||ticks<40||mc.player.getY()<FLOOR)return;
                    if(NativeSkillMeshAssets.worldMesh(GATHERING).isEmpty())throw new IllegalStateException("Original world staff missing");
                    NetworkHandler.sendToServer(new AbilityRequestPacket(3));next();
                }
                case 2->{
                    var action=GuardianActionClient.motionFrame(mc.player,0);
                    if(action==null||action.definition().action()!=GuardianActionPacket.NATIVE_GATHERING_STORM||action.sourceTime()<6)return;
                    cast=GuardianActionClient.actionInstance(mc.player);
                    evidence.put("paid_action",cast);evidence.put("body_clip",action.definition().clip());
                    screenshot="gathering-windup";next();
                }
                case 3->{
                    if(NativeSkillReleaseClient.releaseReceived(mc.player,GATHERING))evidence.put("release_received",true);
                    for(var entity:mc.level.entitiesForRendering()){
                        if(!(entity instanceof GuardianSkillProjectileEntity p)||p.inventoryHash()!=GATHERING||p.castIdentity()!=cast)continue;
                        if(!p.isResting()){
                            evidence.put("flight_entity",p.getId());
                            var draws=com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.flightDraws(p);
                            if(!draws.isEmpty()&&java.util.Objects.equals(draws.get("owner"),mc.player.getId())&&java.util.Objects.equals(draws.get("cast"),cast)
                                    &&"80c3cd38".equals(draws.get("sequence"))&&"80C3CCD1".equals(draws.get("model"))
                                    &&(int)draws.get("opaque_draws")>0&&(int)draws.get("transparent_draws")>0&&(int)draws.get("particle_starts")>0)
                                evidence.put("gathering_flight_source_draws",draws);
                            continue;
                        }
                        if(!p.restingOnBlock())throw new IllegalStateException("World staff lodged without the fixture's block contact");
                        evidence.put("lodged_entity",p.getId());evidence.put("lodged_at",p.position().toString());
                        evidence.put("lodged_block_contact",true);
                        lodgedEntity=p.getId();
                        var contact=p.position();
                        var server=mc.getSingleplayerServer();
                        var uuid=mc.player.getUUID();
                        server.execute(()->{
                            var owner=server.getPlayerList().getPlayer(uuid);
                            double dx=contact.x-4,dz=contact.z-6;
                            double dy=contact.y-(FLOOR+1+owner.getEyeHeight());
                            float yaw=(float)-Math.toDegrees(Math.atan2(dx,dz));
                            float pitch=(float)-Math.toDegrees(Math.atan2(dy,Math.hypot(dx,dz)));
                            owner.teleportTo(owner.serverLevel(),4,FLOOR+1,6,yaw,pitch);
                        });
                        next();break;
                    }
                }
                case 4->{
                    if(ticks<12||mc.player.getX()<3||!(mc.level.getEntity(lodgedEntity) instanceof GuardianSkillProjectileEntity p))return;
                    if(!evidence.containsKey("gathering_flight_source_draws")
                            ||!com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.flightDraws(p).isEmpty())
                        throw new IllegalStateException("Gathering Storm flight stage0/stage7, particles or stop at lodgment missing");
                    evidence.put("flight_owner_released_at_lodgment",true);
                    evidence.put("lodged_facing",p.getLookAngle().toString());
                    var mesh=NativeSkillMeshAssets.worldMesh(GATHERING).orElseThrow();
                    evidence.put("collision_model_tip",mesh.modelOrigin().toString());
                    screenshot="gathering-lodged";next();
                }
                case 5->{
                    for(var entity:mc.level.entitiesForRendering())
                        if(entity instanceof GuardianSkillProjectileEntity p&&p.inventoryHash()==GATHERING&&p.castIdentity()==cast){
                            var snapshot=com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.groundedDraws(p);
                            if(!snapshot.isEmpty()&&java.util.Objects.equals(snapshot.get("entity"),lodgedEntity)
                                    &&java.util.Objects.equals(snapshot.get("owner"),mc.player.getId())
                                    &&java.util.Objects.equals(snapshot.get("cast"),cast)&&"80c3cd6d".equals(snapshot.get("sequence")))
                                evidence.put("gathering_ground_owner",snapshot);
                            return;
                        }
                    Object groundOwner=evidence.get("gathering_ground_owner");
                    if(!(groundOwner instanceof Map<?,?> ground)||(int)ground.get("work_starts")==0||(int)ground.get("particle_starts")==0)
                        failedCases.put("gathering_ground_owner","Missing paid block-contact timeline or particle start");
                    recordGroundSequences(true);
                    evidence.put("retired",true);
                    var server=mc.getSingleplayerServer();var uuid=mc.player.getUUID();ready=false;
                    server.execute(()->{
                        var owner=server.getPlayerList().getPlayer(uuid);
                        GuardianAbilities.cancel(owner);
                        owner.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.WARLOCK);
                        owner.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.WARLOCK,GuardianElement.ARC));
                        NativeSuperAnimations.select(owner,0);
                        owner.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);
                        owner.teleportTo(owner.serverLevel(),.5,FLOOR+1,.5,0,0);
                        var primary=(net.minecraft.world.entity.LivingEntity)owner.serverLevel().getEntity(primaryId);
                        primary.setPos(.5,FLOOR+1,6);primary.setHealth(1000);
                        var branch=target(owner.serverLevel(),2.5,6);branch.addTag("d2_arc_super_fixture");branchId=branch.getId();
                        GuardianMovementEvents.sync(owner,"");GuardianAbilities.sync(owner);ready=true;
                    });
                    next();
                }
                case 6->{
                    if(!ready||ticks<20)return;
                    NetworkHandler.sendToServer(new AbilityRequestPacket(3));next();
                }
                case 7->{
                    var action=GuardianActionClient.motionFrame(mc.player,0);
                    if(action==null||action.definition().action()!=31)return;
                    evidence.put("stormtrance_entry_clip",action.definition().clip());
                    int duration=GuardianActionClient.motion(mc.player).duration();
                    if(duration!=action.clip().length()||!action.definition().clip().equals(ArcSuperSelection.stormtranceEntry().clip()))
                        throw new IllegalStateException("Source entry clipped or replaced");
                    if(((Map<?,?>)staticRenderField("NativeArcWarlockBodyEffect","sustained")).containsKey(mc.player.getId()))
                        throw new IllegalStateException("Storm sustain opened during the initial action");
                    evidence.put("stormtrance_entry_ticks",duration);
                    stormCast=GuardianActionIdentity.cast(GuardianActionClient.actionInstance(mc.player));
                    mc.options.keyAttack.setDown(true);next();
                }
                case 8->{
                    var action=GuardianActionClient.motionFrame(mc.player,0);
                    if(action==null||action.definition().action()!=36||ticks<28||health(mc,primaryId)>=1000||health(mc,branchId)>=1000)return;
                    if(stormCast!=GuardianActionIdentity.cast(GuardianActionClient.actionInstance(mc.player)))throw new IllegalStateException("Storm hold lost the paid cast");
                    evidence.put("stormtrance_damage",Map.of("primary",1000-health(mc,primaryId),"chain",1000-health(mc,branchId)));
                    var active=((Map<?,?>)staticRenderField("NativeArcWarlockBodyEffect","sustained")).get(mc.player.getId());
                    if(active==null||!read(active,"cast").equals(stormVoiceIdentity))throw new IllegalStateException("Held Storm has no matching sustain");
                    int targetId=(int)read(active,"targetId");
                    if(!stormRetargetRequested){
                        if(ticks<65&&(!stormRibbonDraws.containsKey("LEFT/"+primaryId+"/0")||
                            !stormRibbonDraws.containsKey("RIGHT/"+primaryId+"/0")||!stormRibbonDraws.containsKey("chain/"+branchId+"/1")))return;
                        if(targetId!=primaryId)throw new IllegalStateException("Storm discharge target differs from the primary victim");
                        stormRetargetRequested=true;
                        var server=mc.getSingleplayerServer();var uuid=mc.player.getUUID();
                        server.execute(()->server.getPlayerList().getPlayer(uuid).serverLevel().getEntity(branchId).setPos(.5,FLOOR+1,4));
                        return;
                    }
                    if(targetId!=branchId||ticks<96&&(!stormRibbonDraws.containsKey("LEFT/"+branchId+"/0")||!stormRibbonDraws.containsKey("RIGHT/"+branchId+"/0")))return;
                    if(ticks<130&&(dischargeScreenRequests.size()!=2||dischargeScreenPasses.isEmpty()
                            ||!remainingDraws.keySet().containsAll(List.of("80c36154/43","80c36154/44","80c36154/45","80c36154/46"))))return;
                    var server=mc.getSingleplayerServer();var uuid=mc.player.getUUID();
                    server.execute(()->server.getPlayerList().getPlayer(uuid).serverLevel().getEntity(branchId).setPos(2.5,FLOOR+1,6));
                    evidence.put("storm_discharge_same_cast_retarget",Map.of("first",primaryId,"second",targetId,"cast",stormVoiceIdentity));
                    var clock=(com.atlanticpho.destiny2mod.client.animation.NativeSkillCastClock)read(active,"clock");
                    stormSustainClock=clock;stormSustainStart=clock.serverStart();
                    observeStormTracking(mc,stormCast);
                    evidence.put("stormtrance_hold_clip",action.definition().clip());screenshot="stormtrance-hold";next();
                }
                case 9->{
                    if(!stormMissStarted){
                        stormMissStarted=true;mc.player.setYRot(180);mc.player.yRotO=180;
                        var server=mc.getSingleplayerServer();var uuid=mc.player.getUUID();
                        server.execute(()->server.getPlayerList().getPlayer(uuid).setYRot(180));
                    }
                    if(!stormMissReleased){
                        if(ticks<5||!parentInputStates.contains("1.0/0.0")&&ticks<60)return;
                        evidence.put("storm_no_target_observed_tick",ticks);
                        if(!parentInputStates.contains("1.0/0.0"))failedCases.put("storm_discharge_without_target","Missing actual no-target discharge publication");
                        stormMissReleased=true;mc.options.keyAttack.setDown(false);
                        mc.player.setYRot(0);mc.player.yRotO=0;ticks=0;return;
                    }
                    mc.options.keyAttack.setDown(false);
                    if(!evidence.containsKey("stormtrance_recovery_draw")){
                        if(ticks<25)return;
                        failedCases.put("stormtrance_recovery","No nonzero recovery pose on a rendered local-player frame after releasing attack.");
                    }
                    next();
                }
                case 10->{
                    var action=GuardianActionClient.motionFrame(mc.player,0);
                    if(action!=null&&action.definition().action()==32){
                        var publication=GuardianActionClient.actionInstance(mc.player);
                        if(idlePublication!=0&&idlePublication!=publication)throw new IllegalStateException("Storm idle restarted within a single paid cast");
                        var active=((Map<?,?>)staticRenderField("NativeArcWarlockBodyEffect","sustained")).get(mc.player.getId());
                        if(SuperClient.remaining(mc.player)>0&&(active==null||read(active,"clock")!=stormSustainClock))throw new IllegalStateException("Returning to idle restarted Storm sustain");
                        idlePublication=publication;idleFrames++;
                        if(idleFrames==3)stormMidStart=ticks;
                    }
                    if(SuperClient.remaining(mc.player)>0||ticks<45)return;
                    if(GuardianActionClient.actionKind(mc.player)==32||stormEndPublication!=stormVoiceIdentity)return;
                    if(idleFrames<=40||GuardianActionIdentity.cast(idlePublication)!=stormCast)throw new IllegalStateException("Storm idle lifetime or identity lost");
                    if(((Map<?,?>)staticRenderField("NativeArcWarlockBodyEffect","sustained")).containsKey(mc.player.getId()))
                        throw new IllegalStateException("Storm sustain survived its paid end");
                    var replay=stormTrackingSnapshot;
                    if(replay==null||replay.castId()!=stormVoiceIdentity||replay.phase()!=NativeArcAbilityAudioPacket.SUSTAIN||
                        replay.serverTick()!=stormSustainStart||replay.publishedTick()<=stormSustainStart)
                        throw new IllegalStateException("A new observer would lose the start of the live Storm phase");
                    var observedClock=new com.atlanticpho.destiny2mod.client.animation.NativeSkillCastClock(replay.serverTick(),replay.publishedTick(),0);
                    evidence.put("stormtrance_sustain_clock",Map.of("start",stormSustainStart,"observer_publication",replay.publishedTick(),
                            "actual_tracking_packet_age",observedClock.elapsedTicks(0),"same_clock_in_idle",true,"retired",true));
                    evidence.put("stormtrance_idle",Map.of("client_ticks",idleFrames,"identity",idlePublication,"retired",true));
                    prepareChaos(mc);
                }
                case 11->{
                    if(!ready||ticks<20)return;
                    if(!CHEST_DISTANCE)chaosInitialHealth=health(mc,primaryId);
                    NetworkHandler.sendToServer(new AbilityRequestPacket(3));next();
                }
                case 12->{
                    if(CHEST_DISTANCE){
                        if(distanceIndex==distanceNames.length){finish(mc,null);return;}
                        var state=NativeRoamingSuperClient.state(mc.player);
                        if(distanceCast!=0&&(state==null||state.castId()!=distanceCast||!state.consumesWeapons()))
                            throw new IllegalStateException("Paid beam ended before distance band "+distanceNames[distanceIndex]);
                        return;
                    }
                    var pose=NativeChaosReachMotion.snapshot(mc.player);
                    if(ticks==60)chestState();
                    if("entry".equals(pose.get("stage")))evidence.put("chaos_entry",true);
                    long nonzero=paidVoice==null?0:audioSamples.getOrDefault(paidVoice,new LongAdder()).sum();
                    if(!"sustain".equals(pose.get("stage"))||health(mc,primaryId)>=chaosInitialHealth||nonzero==0)return;
                    if(hideAt<0&&chestDraws>0){
                        chestBeforeHiding=chestScene(mc.player.getId());gpuBeforeHiding=chestGpu(chestBeforeHiding);
                        drawsBeforeHiding=chestDraws;hideAt=ticks;
                        mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);return;
                    }
                    if(hideAt>=0&&!restoredCamera){
                        if(firstPersonFrames<5)return;
                        mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);restoredCamera=true;return;
                    }
                    if(restoredCamera&&chestDraws==drawsBeforeHiding&&ticks<90)return;
                    if(restoredCamera&&chestDraws>drawsBeforeHiding&&!frontChestSaved&&ticks<120){
                        if(frontViewAt<0)frontViewAt=ticks;
                        if(mc.options.getCameraType()!=CameraType.THIRD_PERSON_FRONT)
                            mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                        return;
                    }
                    evidence.put("chaos_chest_world_placement",chestPlacements);
                    if((chestDrawnCycles.size()<2||EXPECT_BODY_ARCS&&chaosBodyArcs.size()<2)&&ticks<90)return;
                    // This phase also validates AFF7's authored 3.91s W5.
                    // A reused chest emitter can complete two cycles earlier;
                    // it must not shorten the beam/optical observation window.
                    boolean opticalCycleEnded=warlockWorkEvents.stream().anyMatch(row->
                            row.get("sequence").equals("80c3aff7")&&row.get("work").equals(5)
                            &&row.get("cast").equals(paidVoiceIdentity)&&row.get("event").equals("end"));
                    if(!opticalCycleEnded&&ticks<120)return;
                    if(!frontChestSaved)failedCases.put("chaos_chest_front","No front-view image from the same frame as a submitted W13 with a current chest locator");
                    if(!opticalCycleEnded)failedCases.put("chaos_optical_cycle","Paid beam ended before its authored W5 END");
                    evidence.put("chaos_first_optical_cycle_ended",opticalCycleEnded);
                    ChaosBeamEndpointObservation.report(paidVoiceIdentity,mc.player.getId(),evidence,failedCases);
                    evidence.put("chaos_body_arc_draws",chaosBodyArcs);
                    evidence.put("chaos_body_arcs_expected",EXPECT_BODY_ARCS);
                    if(EXPECT_BODY_ARCS&&chaosBodyArcs.size()!=2)
                        failedCases.put("chaos_body_arcs","Expected both same-cast W33/W34 ribbons with distinct hand and foot endpoints");
                    if(chaosLightDraws.size()<2)failedCases.put("chaos_release_lights","Missing completed W37 or W38 light draw for the paid release");
                    evidence.put("chaos_release_light_draws",chaosLightDraws);
                    if(chestDrawnCycles.size()<2)failedCases.put("chaos_chest","Expected completed chest draws from two source Work cycles during the same paid cast");
                    recordWarlockStartDraws(false,chaosStartDraws);
                    evidence.put("chaos_chest_distinct_effects_drawn",chestAllocations.size());
                    evidence.put("chaos_chest_drawn_work_cycles",chestDrawnCycles.values());
                    evidence.put("chaos_chest_collected",chestCollected);evidence.put("chaos_chest_draws_before_cancel",chestDraws);
                    if(firstPersonFrames>0){
                        sameChestOwner&=chestScene(mc.player.getId())==chestBeforeHiding&&chestGpu(chestBeforeHiding)==gpuBeforeHiding;
                        if(!sameChestOwner||gpuBeforeHiding==null||chestDraws==drawsBeforeHiding)
                            failedCases.put("chaos_camera_transition","Paid chest scene/GPU state lost or no draw after third person returned");
                    }
                    evidence.put("chaos_camera_transition",Map.of("first_person_frames",firstPersonFrames,
                            "same_scene_and_gpu",firstPersonFrames>0&&sameChestOwner&&gpuBeforeHiding!=null,
                            "resumed_draw",restoredCamera&&chestDraws>drawsBeforeHiding));
                    if(!Boolean.TRUE.equals(evidence.get("chaos_entry"))||!Long.valueOf(paidVoiceIdentity).equals(pose.get("cast")))throw new IllegalStateException("Chaos pose/audio cast differs");
                    evidence.put("chaos_paid_voice_nonzero_pcm",nonzero);
                    evidence.put("chaos_damage_without_attack_key",chaosInitialHealth-health(mc,primaryId));
                    evidence.put("chaos_reach_pose",pose.get("stage"));
                    evidence.put("chaos_local_rig_aim",pose.get("MC_rig_direction_B"));
                    screenshot="chaos-reach-body";next();
                }
                case 13->{
                    if(ticks==1)NetworkHandler.sendToServer(new AbilityRequestPacket(3));
                    if(NativeRoamingSuperClient.active(mc.player))return;
                    evidence.put("chaos_reach_cancelled",true);
                    readyPaidCast(mc,1,-1);next();
                }
                case 14->{
                    if(!ready||ticks<20)return;
                    NetworkHandler.sendToServer(new AbilityRequestPacket(3));next();
                }
                case 15->{
                    if(ticks==60)chestState();
                    if(!chaosInitialBodyShown){
                        mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
                        chaosInitialHiddenTicks++;
                        if(!NativeRoamingSuperClient.active(mc.player)||GuardianActionClient.actionKind(mc.player)!=0)return;
                        mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);
                        chaosInitialBodyShown=true;
                        evidence.put("chaos_initial_hidden_transition",Map.of("ticks",chaosInitialHiddenTicks,
                                "action",GuardianActionClient.actionKind(mc.player),"instance",GuardianActionClient.actionInstance(mc.player)));
                    }
                    if(fastChaosIdentity==0||paidVoiceIdentity!=fastChaosIdentity||!NativeRoamingSuperClient.active(mc.player)||!hasLiveSound(mc,paidVoice))return;
                    if(!chaosLateChestDraw)return;
                    NetworkHandler.sendToServer(new AbilityRequestPacket(3));next();
                }
                case 16->{
                    if(!NativeRoamingSuperClient.active(mc.player)&&chaosTailEnded&&hasLiveSound(mc,paidVoice))activeTailTicks++;
                    if(!chaosMixerFinished)return;
                    long nonzero=audioSamples.getOrDefault(paidVoice,new LongAdder()).sum();
                    evidence.put("chaos_early_cancel_tail",Map.of("identity",fastChaosIdentity,"end_received",chaosTailEnded,
                            "active_sound_ticks_after_cancel",activeTailTicks,"nonzero_pcm",nonzero,"finished_by_mixer",true));
                    if(!chaosTailEnded||activeTailTicks==0||nonzero==0)failedCases.put("chaos_early_cancel_tail","No live source voice after paid cancellation.");
                    readyPaidCast(mc,0,-1);next();
                }
                case 17->{
                    if(!ready||ticks<20)return;
                    NetworkHandler.sendToServer(new AbilityRequestPacket(3));next();
                }
                case 18->{
                    if(GuardianActionClient.actionKind(mc.player)!=31)return;
                    expiryCast=GuardianActionIdentity.cast(GuardianActionClient.actionInstance(mc.player));
                    mc.options.keyAttack.setDown(true);next();
                }
                case 19->{
                    if(GuardianActionClient.actionKind(mc.player)==36&&GuardianActionIdentity.cast(GuardianActionClient.actionInstance(mc.player))==expiryCast)heldFrames++;
                    if(!evidence.containsKey("stormtrance_held_expiry_draw")||SuperClient.remaining(mc.player)>0)return;
                    if(expiryCast==stormCast||heldFrames==0||!mc.options.keyAttack.isDown())throw new IllegalStateException("Natural exhaustion requires an uninterrupted second paid channel");
                    evidence.put("stormtrance_held_expiry",Map.of("cast",expiryCast,"held_ticks_in_action_36",heldFrames,"remaining",SuperClient.remaining(mc.player),"key_still_down",true));
                    if(finalEndAt<0)finalEndAt=ticks;
                    if(ticks-finalEndAt<20)return;
                    readyPaidCast(mc,1,-1);next();
                }
                case 20->{
                    if(!ready||ticks<20)return;
                    NetworkHandler.sendToServer(new AbilityRequestPacket(3));next();
                }
                case 21->{
                    var live=NativeRoamingSuperClient.state(mc.player);
                    if(live==null||!live.consumesWeapons()||ticks<15)return;
                    // Allow the real asynchronous visibility queries to return
                    // before testing owner disposal; retain original view gates.
                    if((!beamOpticalDraws.containsKey("80c2f0cf/80C2F0CC")
                            ||!beamOpticalDraws.containsKey("80c2f0cf/80C2F0CD"))&&ticks<120)return;
                    disposedCast=live.castId();
                    var server=mc.getSingleplayerServer();var uuid=mc.player.getUUID();
                    server.execute(()->GuardianAbilities.cancel(server.getPlayerList().getPlayer(uuid)));next();
                }
                case 22->{
                    if(NativeRoamingSuperClient.active(mc.player)||ticks<30)return;
                    if(terminalCasts.contains(disposedCast))failedCases.put("owner_disposal_terminal","Owner teardown spawned a normal end effect");
                    evidence.put("owner_disposal",Map.of("cast",disposedCast,"terminal_spawned",terminalCasts.contains(disposedCast),"elapsed_ticks",ticks));
                    if(Boolean.getBoolean("destiny2mod.arcTerrainMatrix"))next();else finish(mc,null);
                }
                case 23->{
                    readyPaidCast(mc,1,-1);
                    next();
                }
                case 24->{
                    if(!ready||ticks<20)return;
                    NetworkHandler.sendToServer(new AbilityRequestPacket(3));next();
                }
                case 25->{
                    if(ticks<100)return;
                    var terrain=terrains.get(terrainIndex);
                    String block=net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(terrain.block()).toString();
                    var request=(Map<?,?>)surfaceRequests.get(paidVoiceIdentity);
                    boolean hit=request!=null&&((List<?>)request.get("actual_source_events")).stream()
                            .anyMatch(e->((Map<?,?>)e).get("collision") instanceof Map<?,?> c
                                    &&Boolean.TRUE.equals(c.get("actual_MC_hit"))&&block.equals(c.get("actual_block")));
                    boolean drawn=surfaceDraws.values().stream().anyMatch(row->Long.valueOf(paidVoiceIdentity).equals(row.get("cast"))
                            &&terrain.sequence().equals(row.get("sequence")));
                    evidence.put("terrain_"+block,Map.of("cast",paidVoiceIdentity,"actual_hit",hit,"sequence",terrain.sequence(),"drawn",drawn));
                    if(!hit||!drawn)failedCases.put("terrain_"+block,"Missing same-cast collision or expected child material draw");
                    if(++terrainIndex<terrains.size()){phase=23;ticks=0;return;}
                    var server=mc.getSingleplayerServer();var uuid=mc.player.getUUID();
                    server.execute(()->{
                        var owner=server.getPlayerList().getPlayer(uuid);
                        GuardianAbilities.cancel(owner);
                        terrainFloor(owner.serverLevel(),Blocks.SMOOTH_STONE);
                        if(priorBoots!=null)owner.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET,priorBoots);
                        ready=true;
                    });
                    next();
                }
                case 26->{if(ready&&ticks>=20)finish(mc,null);}
            }
        }catch(Throwable failure){
            if(phase>=6&&phase<=10){
                failedCases.put("stormtrance_phase_"+phase,failure.toString());
                prepareChaos(mc);
            }else if(phase>=14&&phase<=16){
                failedCases.put("chaos_early_cancel_phase_"+phase,failure.toString());
                readyPaidCast(mc,0,-1);phase=17;ticks=0;
            }else finish(mc,failure);
        }
    }
    private static boolean hasLiveSound(Minecraft mc,Object playback)throws ReflectiveOperationException{
        if(playback==null)return false;
        for(var session:(List<?>)read(playback,"sessions"))
            for(var voice:(List<?>)read(session,"voices"))
                if(mc.getSoundManager().isActive((net.minecraft.client.resources.sounds.SoundInstance)voice))return true;
        return false;
    }
    @SuppressWarnings("unchecked")
    private static void observeStormTracking(Minecraft mc,long cast){
        var server=mc.getSingleplayerServer();var uuid=mc.player.getUUID();
        server.execute(()->{
            try{
                var owner=server.getPlayerList().getPlayer(uuid);
                var field=NativeArcAbilityEvents.class.getDeclaredField("ACTIVE");field.setAccessible(true);
                var registry=(WeakIdentityMap<net.minecraft.server.level.ServerPlayer,Map<Long,?>>)field.get(null);
                var paid=registry.get(owner).get(cast);
                var snapshot=NativeArcAbilityEvents.class.getDeclaredMethod("sustainPacket",net.minecraft.server.level.ServerPlayer.class,paid.getClass());
                snapshot.setAccessible(true);
                var packet=(NativeArcAbilityAudioPacket)snapshot.invoke(null,owner,paid);
                var bytes=io.netty.buffer.Unpooled.buffer();
                try{
                    NativeArcAbilityAudioPacket.STREAM_CODEC.encode(bytes,packet);
                    stormTrackingSnapshot=NativeArcAbilityAudioPacket.STREAM_CODEC.decode(bytes);
                }finally{bytes.release();}
            }catch(ReflectiveOperationException|RuntimeException e){observationError=e.toString();}
        });
    }
    public static void gatheringPhaseStarted(Object runtime){
        if(!ENABLED||done||phase<3||phase>5)return;
        try{
            int sequence=(int)read(read(runtime,"definition"),"sequence");
            if(!gatheringParentWorks.containsKey(sequence)||read(runtime,"owner")!=Minecraft.getInstance().player
                    ||(long)read(runtime,"paid")!=cast||(long)read(runtime,"inventory")!=GATHERING)return;
            Object carrier=read(runtime,"carrier");
            if(carrier instanceof GuardianSkillProjectileEntity staff&&(!staff.restingOnBlock()||staff.castIdentity()!=cast))return;
            Object scene=read(runtime,"particles");
            if(scene!=null)gatheringScenes.add(scene);
            gatheringStarts.computeIfAbsent(sequence,key->new ArrayList<>()).add(Map.of(
                    "owner",Minecraft.getInstance().player.getId(),"cast",cast,"sequence",Integer.toHexString(sequence),
                    "carrier",carrier instanceof net.minecraft.world.entity.Entity e?e.getId():-1,
                    "point",coordinates((Vec3)read(runtime,"point")),"game_tick",Minecraft.getInstance().level.getGameTime()));
        }catch(ReflectiveOperationException e){observationError=e.toString();}
    }
    private static void recordGroundSequences(boolean fieldFinished){
        var result=new LinkedHashMap<String,Object>();
        for(var entry:gatheringParentWorks.entrySet()){
            int sequence=entry.getKey();
            var starts=gatheringStarts.getOrDefault(sequence,List.of());
            var draws=gatheringGroundDraws.getOrDefault(sequence,Map.of());
            String status=starts.isEmpty()?(fieldFinished?"not_started":"not_observed_before_abort")
                    :draws.isEmpty()?"started_without_particle_draw":"particle_draw_observed";
            String name=Integer.toHexString(sequence);
            result.put(name,Map.of("parent_work",entry.getValue(),"status",status,"starts",starts,"completed_particle_draws_by_work",draws));
            if(fieldFinished&&(starts.isEmpty()||draws.isEmpty()))failedCases.put("gathering_ground_"+name,status);
        }
        evidence.put("gathering_ground_sequences",result);
        gatheringScenes.clear();
    }
    private static void recordWarlockStartDraws(boolean storm,Map<Integer,Map<String,Object>> draws){
        String name=storm?"stormtrance":"chaos";
        var expected=storm?Set.of(2,3,4,5,7,8,9,10,13,16,17,18,19,20,21,22,23,24,25,27,28,29)
                :Set.of(1,2,3,4,7,8,9,10,13,16,17,18,19,20,21,23,24,25,26,27,28,30,31,32);
        var missing=new java.util.TreeSet<>(expected);
        missing.removeAll(draws.keySet());
        var unexpected=new java.util.TreeSet<>(draws.keySet());
        unexpected.removeAll(expected);
        evidence.put(name+"_paid_start_particle_draws",new LinkedHashMap<>(draws));
        evidence.put(name+"_paid_start_unobserved",missing);
        String sequence=storm?"80d82d34":"80d8300d";
        String flare=storm?"80d86e8e":"80d86c20";
        var optics=new LinkedHashMap<String,Object>();
        for(int work:storm?new int[]{1,12}:new int[]{0,12,22}){
            String key=sequence+"/"+work;
            if(paidEntryOptics.containsKey(key))optics.put(key,paidEntryOptics.get(key));
            else failedCases.put(name+"_paid_start_optic_"+work,"No same-cast light draw or screen request observed");
        }
        for(String material:List.of("80D86C1E","80D86C1F")){
            String key=flare+"/"+material;
            if(beamOpticalDraws.containsKey(key))optics.put(key,beamOpticalDraws.get(key));
            else failedCases.put(name+"_paid_start_flare_"+material,"No completed same-cast flare layer draw");
        }
        evidence.put(name+"_paid_start_optics",optics);
        if(!missing.isEmpty())failedCases.put(name+"_paid_start_particles","No completed particle draw observed for Works "+missing);
        if(!unexpected.isEmpty())failedCases.put(name+"_paid_start_unbound","Unexpected paid cast particle Works "+unexpected);
    }
    private static void recordStormDistance(){
        if(stormMidMeasured!=null)evidence.put("stormtrance_sustain_middle_measurement",stormMidMeasured);
        if(stormMidCaptured!=null)evidence.put("stormtrance_sustain_middle_distance",stormMidCaptured);
        String result;
        if(stormMidMeasured==null)result=stormMidQueries==0?"not_measured":"no_qualified_middle_measurement";
        else if(samples(stormMidMeasured)==0)result="zero_samples";
        else if(stormMidCaptured==null||samples(stormMidCaptured)==0)result="positive_samples_without_same_frame_image";
        else result="positive_samples_with_same_frame_image";
        evidence.put("stormtrance_middle_query",Map.of("result",result,"queries_completed",stormMidQueries,
                "middle_band_measurements",stormMidQualified,"max_middle_samples",stormMidMeasured==null?-1:samples(stormMidMeasured),
                "captured_frame",stormMidCaptured==null?-1:stormMidCaptured.get("frame")));
        if(!result.equals("positive_samples_with_same_frame_image"))failedCases.put("stormtrance_middle_samples",result);
    }
    private static void prepareChaos(Minecraft mc){
        restoreStormCamera(mc);
        if(stormCast!=0){
            recordStormDistance();
            evidence.put("stormtrance_sustain_chest_draw",stormChest);
            evidence.put("stormtrance_sustain_light_draws",stormLights);
            if(stormChest==null||!stormLights.keySet().containsAll(List.of(21,29,41,42)))
                failedCases.put("stormtrance_sustain_drawing","Expected paid W17 mesh and W21/W29/W41/W42 light draws");
        }
        if(stormCast!=0){
            recordWarlockStartDraws(true,stormStartDraws);
            var threshold=new LinkedHashMap<String,Long>();
            if(dischargeThresholdPlayback!=null)dischargeSamples.getOrDefault(dischargeThresholdPlayback,Map.of())
                    .forEach((leaf,total)->threshold.put(leaf,total.sum()));
            evidence.put("storm_discharge_threshold",Map.of("owner",mc.player.getId(),"cast",stormVoiceIdentity,
                    "sequence","80C36180","work",1,"entry_count",dischargeThresholdEntries,"pcm_by_leaf",threshold));
            if(dischargeThresholdEntries!=1||threshold.size()!=1||
                    !Set.of("32B2E8E1","1ED0564F","01BBD0E7").containsAll(threshold.keySet())||
                    threshold.values().stream().noneMatch(n->n>0))
                failedCases.put("storm_discharge_threshold","Expected one same-cast W1 event and nonzero PCM from its selected original bank leaf");
            var actions=stormVoice==null?List.<Map<String,Object>>of():stormSoundActions.getOrDefault(stormVoice,List.of());
            var counts=new LinkedHashMap<String,Long>();
            if(stormVoice!=null)stormSoundLeaves.getOrDefault(stormVoice,Map.of()).forEach((leaf,total)->counts.put(leaf,total.sum()));
            evidence.put("stormtrance_root_actions",actions);evidence.put("stormtrance_root_pcm",counts);
            var expected=Map.of("2AD95A07",0f,"2E8E1D65",.15f,"00C101B4",0f);
            var seen=new java.util.HashSet<String>();boolean correctTiming=true;
            for(var row:actions){
                String key=(String)row.get("target");float delay=(Float)row.get("source_delay_seconds"),executed=(Float)row.get("executed_at_seconds");
                correctTiming&=expected.containsKey(key)&&Math.abs(delay-expected.getOrDefault(key,-1f))<1e-5f&&executed+1e-5f>=delay;
                seen.add(key);
            }
            boolean heard=counts.entrySet().stream().anyMatch(e->e.getKey().startsWith("00C101B4/")&&e.getValue()>0);
            boolean excluded=counts.keySet().stream().noneMatch(k->k.contains("1806F0BC"));
            if(stormVoice==null||GuardianActionIdentity.cast(stormVoiceIdentity)!=stormCast||actions.size()!=3||
                    !seen.equals(expected.keySet())||!correctTiming||!heard||!excluded)
                failedCases.put("stormtrance_shared_start_audio","Paid Work 1 requires all three shared actions at their source delays, positive PCM from 00C101B4 and no variant-specific 1806F0BC.");
        }
        readyPaidCast(mc,1,CHEST_DISTANCE?-1:primaryId);
        phase=11;ticks=0;
    }
    private static void readyPaidCast(Minecraft mc,int selection,int movingTarget){
        mc.options.keyAttack.setDown(false);
        mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);
        float pitch=movingTarget>=0?-20:0;
        mc.player.setXRot(pitch);
        mc.player.xRotO=pitch;
        var server=mc.getSingleplayerServer();var uuid=mc.player.getUUID();ready=false;
        Terrain terrain=phase==23?terrains.get(terrainIndex):null;
        server.execute(()->{
            var owner=server.getPlayerList().getPlayer(uuid);
            if(terrain!=null){
                terrainFloor(owner.serverLevel(),terrain.block());
                if(terrain.block()==Blocks.POWDER_SNOW){
                    var feet=net.minecraft.world.entity.EquipmentSlot.FEET;
                    priorBoots=owner.getItemBySlot(feet).copy();
                    owner.setItemSlot(feet,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.LEATHER_BOOTS));
                }
            }
            GuardianAbilities.cancel(owner);
            NativeSuperAnimations.select(owner,selection);
            owner.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);
            owner.teleportTo(owner.serverLevel(),.5,FLOOR+1,.5,0,pitch);
            if(movingTarget>=0&&owner.serverLevel().getEntity(movingTarget) instanceof net.minecraft.world.entity.animal.IronGolem target
                    &&target.getTags().contains("d2_arc_super_fixture")){
                target.setPos(.5,FLOOR+3,6);
                beamSampleTarget=target;
                beamSampleHealth=target.getHealth();
            }
            GuardianMovementEvents.sync(owner,"");GuardianAbilities.sync(owner);ready=true;
        });
    }
    private static void next(){phase++;ticks=0;}
    private static void terrainFloor(net.minecraft.server.level.ServerLevel level,net.minecraft.world.level.block.Block block){
        for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++)
            level.setBlock(new BlockPos(x,FLOOR,z),block.defaultBlockState(),3);
    }
    @SubscribeEvent public static void observationView(RenderFrameEvent.Pre event){
        if(ENABLED&&!done&&phase==12&&hideAt>=0&&!restoredCamera)
            Minecraft.getInstance().options.setCameraType(CameraType.FIRST_PERSON);
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post event){
        WarlockBodyMaterialObservation.frame();
        if(ENABLED&&(CHEST_DISTANCE||stormPriorCamera!=null)&&!done){
            if(distanceRow!=null&&distanceFrame==GuardianPoseSockets.frame()){
                var mc=Minecraft.getInstance();
                var measured=distanceRow;distanceRow=null;
                if(mc.getCameraEntity()==distanceCamera){
                    boolean storm=stormPriorCamera!=null;
                    String file=storm?"stormtrance-chest-middle.png":"chaos-reach-chest-distance-"+distanceNames[distanceIndex]+".png";
                    try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){
                        image.writeToFile(OUTPUT.resolve(file));
                        var saved=new LinkedHashMap<String,Object>(measured);
                        saved.put("photon_frame",file);
                        if(storm){
                            stormMidCaptured=saved;
                            if(samples(saved)>0)restoreStormCamera(mc);
                        }else{distanceRows.add(saved);distanceIndex++;}
                    }catch(java.io.IOException e){finish(mc,e);return;}
                }
            }
            if(CHEST_DISTANCE)return;
        }
        if(ENABLED&&!done&&phase==12&&hideAt>=0&&!restoredCamera){
            var current=Minecraft.getInstance();
            if(current.player!=null&&current.options.getCameraType().isFirstPerson())try{
                firstPersonFrames++;
                Object scene=chestScene(current.player.getId());
                sameChestOwner&=scene==chestBeforeHiding&&chestGpu(scene)==gpuBeforeHiding&&chestDraws==drawsBeforeHiding;
            }catch(ReflectiveOperationException e){observationError=e.toString();}
        }
        if(!frontChestSaved&&frontChestFrame>=0&&GuardianPoseSockets.frame()==frontChestFrame){
            try(var image=Screenshot.takeScreenshot(Minecraft.getInstance().getMainRenderTarget())){
                image.writeToFile(OUTPUT.resolve("chaos-reach-chest-front.png"));frontChestSaved=true;
            }catch(java.io.IOException e){finish(Minecraft.getInstance(),e);return;}
        }
        if(screenshot==null)return;
        var mc=Minecraft.getInstance();
        String file=screenshot+".png";screenshot=null;
        try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(OUTPUT.resolve(file));}
        catch(java.io.IOException e){finish(mc,e);}
    }
    private static void finish(Minecraft mc,Throwable failure){
        if(!CHEST_DISTANCE&&failure!=null&&phase>=3&&phase<=5&&!evidence.containsKey("gathering_ground_sequences"))
            recordGroundSequences(false);
        if(!CHEST_DISTANCE&&phase==10)recordStormDistance();
        restoreStormCamera(mc);
        if(CHEST_DISTANCE){
            evidence.put("case","paid_chaos_reach_w13_front_distance");
            evidence.put("distance_rows",distanceRows);
            if(distanceCamera!=null){mc.setCameraEntity(mc.player);if(priorCamera!=null)mc.options.setCameraType(priorCamera);}
        }
        if(failure==null&&!CHEST_DISTANCE)for(String tag:List.of("80d86e8f","80d86c32")){
            if(!startScreenPasses.containsKey(tag+"/80C0D497"))
                failedCases.put("start_radial_"+tag,"No matching paid Work11 radial pass completed in the camera window");
            if(startScreenPasses.containsKey(tag+"/80C0D3F5"))
                failedCases.put("start_colour_"+tag,"Unexpected colour composition for the radial-only Work");
            if(lastScreenAge.getOrDefault(tag+"/80C0D497",0d)>0.3+1d/60)
                failedCases.put("start_duration_"+tag,"Radial pass was submitted after the 0.3s source Work ended");
        }
        if(!CHEST_DISTANCE){
            evidence.put("body_particle_draws_by_work",remainingDraws);
            if(!remainingDraws.containsKey("80c3af8c/14"))
                failedCases.put("chaos_body_W14","No paid W14 body material draw during the active beam");
            for(String source:List.of("80a5b4dc","80a5b4dd"))for(String material:List.of("80A5B4DA","80A5B4DB"))
                if(!beamOpticalDraws.containsKey(source+"/"+material))
                    failedCases.put("storm_hand_flare_"+source+"_"+material,"Missing paid hand flare material draw");
            for(int work=43;work<=46;work++)if(!remainingDraws.containsKey("80c36154/"+work))
                failedCases.put("storm_overcharge_"+work,"Missing completed raster draw from sustained discharge");
            if(dischargeScreenRequests.size()!=2||dischargeScreenPasses.isEmpty())
                failedCases.put("storm_overcharge_lut","Missing owned screen requests or a completed colour LUT pass");
            evidence.put("storm_overcharge_screen_requests",dischargeScreenRequests);
            evidence.put("storm_overcharge_completed_lut_passes",dischargeScreenPasses);
            if(EXPECT_BODY_ARCS){
                for(String seq:List.of("80c36154","80c3af8c")){
                    int[] works=seq.equals("80c36154")?new int[]{35,36,37,38}:new int[]{31,32,33,34};
                    for(int work:works)if(!remainingDraws.containsKey(seq+"/"+work))failedCases.put("remaining_"+seq+"/"+work,"No completed source material draw");
                }
                if(!parentInputStates.contains("1.0/1.0")||!parentInputStates.contains("0.0/0.0")||!parentInputStates.contains("1.0/0.0"))failedCases.put("storm_parent_state","No actual discharge-target and released-idle states on submitted body material");
                evidence.put("remaining_world_draws",remainingDraws);evidence.put("storm_parent_input_states",parentInputStates);
            }
            evidence.put("terminal_light_draws",terminalLights);
            evidence.put("terminal_reason_mapping","awaiting_current_native_writer");
            if(!terminalCasts.isEmpty()||!terminalLights.isEmpty())
                failedCases.put("unqualified_terminal","Warlock ending effects ran without a verified end reason");
            for(var key:List.of("80d82d47/6","80d82d47/7","80d82d47/8","80d82d47/9","80c3aff7/0","80c3aff7/1","80c3aff7/2","80c3aff7/27"))
                if(!warlockLayerDraws.containsKey(key))failedCases.put("seven_layer_"+key,"No completed draw for the selected source Work");
            evidence.put("seven_layer_draws",warlockLayerDraws);evidence.put("seven_layer_work_events",warlockWorkEvents);
        }
        for(int target:new int[]{primaryId,branchId})for(String side:List.of("LEFT","RIGHT")){
            if(!stormRibbonDraws.containsKey(side+"/"+target+"/0"))failedCases.put("storm_ribbon_"+side+"_"+target,"Missing palm-to-victim material draw");
        }
        for(int work:new int[]{0,1})if(!stormRibbonDraws.containsKey("chain/"+branchId+"/"+work))failedCases.put("storm_chain_W"+work,"Missing primary-to-secondary ribbon draw");
        evidence.put("storm_target_ribbon_draws",stormRibbonDraws);
        done=true;evidence.put("phase",phase);
        evidence.put("paid_start_screen_passes",startScreenPasses);
        evidence.put("paid_start_radial_last_source_age_seconds",lastScreenAge);
        evidence.put("failed_cases",failedCases);evidence.put("stormtrance_client_packets",stormPackets);
        NativeArcSuperAudio.sourceEventProbe=priorAudioProbe;
        if(!CHEST_DISTANCE)for(int work:new int[]{4,6,8,9,12,13,14,15,16,17,18,20,21,22,23,24,26})
            if(!warlockLayerDraws.containsKey("80c3aff7/"+work))failedCases.put("beam_remainder_"+work,"No actual source particle draw");
        if(!CHEST_DISTANCE)for(String key:List.of("80c2f0b8/80A5ADCA","80c2f0b8/80A5ADCC","80c2f0b8/80A5ADCE","80c2f0cf/80C2F0CC","80c2f0cf/80C2F0CD","light/10"))
            if(!beamOpticalDraws.containsKey(key))failedCases.put("beam_optical_"+key,"No completed optical material draw");
        evidence.put("beam_optical_draws",beamOpticalDraws);
        evidence.put("beam_optical_queries",beamOpticalQueries);
        evidence.put("beam_w6_emission",beamW6Frames);
        WarlockBodyMaterialObservation.finish(evidence,failedCases);
        evidence.put("chaos_surface_requests",surfaceRequests);evidence.put("chaos_surface_draws",surfaceDraws);
        evidence.put("chaos_surface_nested_model",surfaceModelObservations);
        if(!CHEST_DISTANCE){
            if(surfaceRequests.isEmpty()||surfaceDraws.isEmpty())failedCases.put("chaos_surface","No original Work25 request and completed child material draw");
            boolean actualHit=surfaceRequests.values().stream().map(v->(Map<?,?>)v)
                    .flatMap(v->((List<?>)v.get("actual_source_events")).stream()).map(v->(Map<?,?>)v)
                    .anyMatch(v->v.get("collision") instanceof Map<?,?> collision&&Boolean.TRUE.equals(collision.get("actual_MC_hit")));
            evidence.put("chaos_surface_actual_collision",actualHit);
            if(!actualHit)failedCases.put("chaos_surface_collision","No actual MC collision in the grounded paid-cast fixture");
            try{
                var facts=Class.forName("com.atlanticpho.destiny2mod.client.render.NativeFistsHostFacts");
                var get=facts.getDeclaredMethod("surfacePool");get.setAccessible(true);Object pool=get.invoke(null);
                var snapshot=pool.getClass().getDeclaredMethod("snapshot");snapshot.setAccessible(true);
                var captured=(Map<?,?>)snapshot.invoke(pool);
                evidence.put("chaos_surface_projection_pool",captured);
                boolean expired=((List<?>)captured.get("terminal")).stream().map(v->(Map<?,?>)v)
                        .anyMatch(v->surfaceSequences.contains(Integer.parseUnsignedInt((String)v.get("sequence"),16))
                                &&Boolean.TRUE.equals(v.get("renderer_published"))&&((Number)v.get("actual_GL_returns")).longValue()>0
                                &&"original_resource_duration_expired".equals(v.get("reason")));
                evidence.put("chaos_surface_projection_draw_and_expiry",expired);
                if(!expired)failedCases.put("chaos_surface_projection_expiry","No completed surface projection draw followed by its source expiry");
            }catch(ReflectiveOperationException e){failedCases.put("chaos_surface_projection",e.toString());}
        }
        evidence.put("passed",failure==null&&failedCases.isEmpty());
        evidence.put("visual_acceptance",false);evidence.put("audible_acceptance",false);
        evidence.put("unverified",List.of("User visual and audible acceptance","Original live Chaos parent association beyond the verified unbound source graph","Current executable behavioral parity with the hash-frozen 245114 reader"));
        evidence.put("chaos_beam_hit_admission","MC adapter: accepted damage owned by the same paid cast, with source modifier lifetime and interpolation");
        mc.options.keyAttack.setDown(false);
        if(failure!=null){evidence.put("failure",failure.toString());evidence.put("camera",mc.options.getCameraType().name());}
        try{Files.createDirectories(OUTPUT);Files.writeString(OUTPUT.resolve("arc-super-presentation.json"),new GsonBuilder().setPrettyPrinting().create().toJson(evidence));}
        catch(java.io.IOException e){throw new java.io.UncheckedIOException(e);}
        var server=mc.getSingleplayerServer();
        if(server!=null&&mc.player!=null){
            var uuid=mc.player.getUUID();
            server.execute(()->{
                var player=server.getPlayerList().getPlayer(uuid);
                beamSampleTarget=null;
                if(player!=null)for(int id:new int[]{primaryId,branchId}){
                    var entity=player.serverLevel().getEntity(id);
                    if(entity!=null&&entity.getTags().contains("d2_arc_super_fixture"))entity.discard();
                }
                mc.execute(mc::stop);
            });
        }else mc.stop();
    }
    private ArcSuperPresentationSmoke(){}
}
