package com.atlanticpho.destiny2mod.gametest.feedback;

import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.NativeHunterAirActionClient;
import com.atlanticpho.destiny2mod.ability.HunterActionRules;
import com.atlanticpho.destiny2mod.ability.NativeMeleeGameplay;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.client.render.NativeSkillMeshAssets;
import com.atlanticpho.destiny2mod.client.render.NativeSolarMcRenderer;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.entity.AmmoPickupEntity;
import com.atlanticpho.destiny2mod.gametest.GuardianFeedbackBatchFixture;
import com.atlanticpho.destiny2mod.gametest.GuardianMotionFeedbackFixture;
import com.atlanticpho.destiny2mod.gametest.GuardianProjectileFeedbackFixture;
import com.atlanticpho.destiny2mod.gametest.GuardianThermalHudFeedbackFixture;
import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.*;
import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Field;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import org.joml.Matrix4f;
import org.joml.Vector4f;

/** One owner of all batch inputs, one client launch and one frozen candidate.
 * JSON proves accepted inputs, trajectories and ownership only. The bounded
 * framebuffer pairs still require visual review; draw counts are not pixels. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeGuardianFeedbackBatchClientHarness {
    private static final boolean ENABLED=Boolean.getBoolean("destiny2mod.guardianFeedbackBatch");
    private static final boolean RECIPIENT="recipient".equals(System.getProperty("destiny2mod.guardianFeedbackRole","controller"));
    private static final String PVP_CASE="paid_tripmine_pvp";
    private static final int PVP_CASE_TIMEOUT_TICKS=500,PVP_LOBBY_WALL_SECONDS=120;
    private static boolean isPvp(String id){return PVP_CASE.equals(id);}
    private static final Gson GSON=new GsonBuilder().setPrettyPrinting().create();
    private static List<GuardianFeedbackBatchFixture.Case> CURRENT_CASES=List.of();
    private static final int CASE_TIMEOUT_TICKS=280;
    private static boolean hunterCase(String id){return id.equals("hunter_jump_during_cast")||id.equals("hunter_blink_repeated_input");}
    private static boolean wellCase(String id){return id.startsWith("well_high_air_");}
    private static int caseTimeout(String id){return isPvp(id)?PVP_CASE_TIMEOUT_TICKS:wellCase(id)?(solarSixPlan()?400:240):id.equals("hunter_jump_during_cast")?160:id.equals("hunter_blink_repeated_input")?220:CASE_TIMEOUT_TICKS;}
    private static boolean solarSixPlan(){return frozenPlan!=null&&frozenPlan.has("solar_six_vfx")&&frozenPlan.get("solar_six_vfx").getAsBoolean();}
    private static long BATCH_TICK_BUDGET;
    private static JsonObject priorEvidence,frozenPlan;
    private static String frozenPlanSha;
    private static final Map<String,JsonObject> REFERENCE_DOCS=new LinkedHashMap<>();
    private static final Map<String,List<Integer>> SELECTED=new LinkedHashMap<>();
    private static final JsonArray RESULTS=new JsonArray(),EVENTS=new JsonArray();
    private static final List<String> SPECIALIZED=List.of("solarGrenadeFullHarness","thermiteGrenadeFullHarness","fusionGrenadeFullHarness",
        "incendiaryGrenadeFullHarness","fireboltGrenadeFullHarness","healingGrenadeFullHarness","tripmineGrenadeFullHarness","swarmGrenadeFullHarness",
        "throwingHammerFullHarness","barricadeFullHarness","solarMeleeFullHarness","hammerStrikeFullHarness","proximityKnifeFullHarness",
        "hunterSolarKnifeFullHarness","hammerOfSolFullHarness","burningMaulFullHarness");
    private static final class Run {
        final GuardianFeedbackBatchFixture.Case spec;
        final JsonArray server=new JsonArray(),client=new JsonArray(),held=new JsonArray(),ammo=new JsonArray(),screenshots=new JsonArray(),sourceFrames=new JsonArray(),tripmine=new JsonArray();
        long begin,ready=-1,fixtureAck=-1,request=-1,jump=-1,firstAttack=-1,lastServer=-1,lastView=-1,lastFrame=-1,checkRequest=-1;
        boolean airRequested,secondAttack,supportRequested,ammoBaseline,ammoPair,cleanupSent;
        int finiteHeldFrames,renderedFrames;long lastSourceFrame=-1;String failure;
        boolean tripmineViewRequested,tripmineViewReady,tripmineCrossRequested,tripmineArmedImage,tripmineBurstImage,tripmineTracked,tripmineReleased,tripmineDetonated;
        boolean tripmineBurstTimingObserved,tripmineBurstTimingInvalid;
        int tripmineDamageSourceFrames;
        long tripmineViewTick=-1,tripmineCrossTick=-1,tripmineQuiet=-1,tripmineSourceSerial=-1;Object tripmineIdentity;String tripmineRetirement;
        final Set<String> tripmineLive=new LinkedHashSet<>(),tripmineRasters=new LinkedHashSet<>();
        final PvpWitness pvp=new PvpWitness();
        final JsonArray hunter=new JsonArray();final Set<Long> hunterClientInstances=new LinkedHashSet<>();
        final Set<Long> hunterRecoveryInstances=new LinkedHashSet<>();
        final Set<Long> hunterNaturalStopInstances=new LinkedHashSet<>();
        long hunterRepeat=-1,hunterCooldown=-1,hunterSecondRequest=-1,hunterLastGroundTick=-1;
        long hunterPreviousClientInstance;float hunterPreviousClientTime=-1;
        int hunterGroundStable,hunterClientOverlap,hunterHeldOverlap,hunterClientAirSamples;
        double hunterMaximumClientVy=Double.NEGATIVE_INFINITY,hunterFirstAirY=Double.NaN,hunterMaximumAirY=Double.NEGATIVE_INFINITY;
        boolean hunterClientReplacedCast,hunterClientRestarted,hunterClientAuthorityMismatch;
        long wellLastGroundTick=-1,wellInterruptRequest=-1,sixWellStop=-1;int wellGroundStable;
        Run(GuardianFeedbackBatchFixture.Case spec,long tick){this.spec=spec;begin=tick;}
    }
    private static Path output;private static Run current;private static int index,captureCount;
    private static long lastTick=-1,cleanupTick=-1;private static boolean initialized,done;
    private static String candidate;private static long globalStart;
    private static boolean warmupComplete,motionStarted,motionComplete,thermalStarted,thermalComplete,projectileStarted,projectileComplete;private static long warmupNanos,warmupLastFrame=-1;private static int warmupFrames;
    private static long startupBeginNanos,lastStartupWriteNanos;private static boolean worldOpenRequested,startupWorldReady;
    private static String startupScreen="",startupOverlay="",startupFailure;
    private static final JsonArray STARTUP_EVENTS=new JsonArray();
    private static final Map<Class<?>,Map<String,Method>> OBSERVERS=new HashMap<>();
    private static final Map<Class<?>,Map<String,Field>> OBSERVER_FIELDS=new HashMap<>();
    private static final Map<String,Class<?>> OBSERVER_TYPES=new HashMap<>();
    /** Read-only debug observations across the separate automatic test module.
     * No production package is duplicated and no private state is mutated. */
    private static Object observe(Object receiver,String getter){
        Class<?> type=receiver instanceof Class<?> c?c:receiver.getClass();
        try{
            var methods=OBSERVERS.computeIfAbsent(type,k->new HashMap<>());var method=methods.get(getter);
            if(method==null){method=type.getDeclaredMethod(getter);method.setAccessible(true);methods.put(getter,method);}
            return method.invoke(receiver instanceof Class<?>?null:receiver);
        }catch(ReflectiveOperationException error){throw new IllegalStateException("Read-only batch observation failed: "+type.getName()+"."+getter,error);}
    }
    private static Object observeStatic(String type,String getter){
        try{
            var actual=OBSERVER_TYPES.get(type);
            if(actual==null){actual=Class.forName("com.atlanticpho.destiny2mod.client.render."+type,false,NativeSolarMcRenderer.class.getClassLoader());OBSERVER_TYPES.put(type,actual);}
            return observe(actual,getter);
        }catch(ClassNotFoundException error){throw new IllegalStateException("Production observer type missing: "+type,error);}
    }
    private static Object field(Object receiver,String name){
        Class<?> type=receiver instanceof Class<?> c?c:receiver.getClass();
        try{var fields=OBSERVER_FIELDS.computeIfAbsent(type,k->new HashMap<>());var field=fields.get(name);
            if(field==null){field=type.getDeclaredField(name);field.setAccessible(true);fields.put(name,field);}return field.get(receiver instanceof Class<?>?null:receiver);
        }catch(ReflectiveOperationException error){throw new IllegalStateException("Read-only batch field observation failed: "+type.getName()+"."+name,error);}
    }
    private static float scalar(Object phase,int key){
        try{var method=phase.getClass().getDeclaredMethod("scalar",int.class);method.setAccessible(true);return ((Number)method.invoke(phase,key)).floatValue();}
        catch(ReflectiveOperationException error){throw new IllegalStateException("Read-only actual Tripmine channel observation failed",error);}
    }
    private static Matrix4f actualWorldView,actualWorldProjection;private static Vec3 actualCameraOrigin;private static long actualWorldFrame=-1;
    /** The dev launcher may ignore QuickPlay. Open the existing isolated world
     * through Minecraft's ordinary loading flow once the real title is ready. */
    @SubscribeEvent public static void preworld(RenderFrameEvent.Pre event){
        if(!ENABLED||done||initialized)return;
        if(RECIPIENT){peerPreworld(Minecraft.getInstance());return;}
        var mc=Minecraft.getInstance();long now=System.nanoTime();
        try{
            if(startupBeginNanos==0){startupBeginNanos=now;prepareOutput(mc);startupEvent(mc,"preworld_observation_started");}
            if(mc.level!=null&&mc.player!=null){
                if(!startupWorldReady){startupWorldReady=true;startupEvent(mc,"real_integrated_world_ready");writeStartup(mc);}
                return;
            }
            String screen=mc.screen==null?"":mc.screen.getClass().getName(),overlay=mc.getOverlay()==null?"":mc.getOverlay().getClass().getName();
            if(!screen.equals(startupScreen)||!overlay.equals(startupOverlay)){
                startupScreen=screen;startupOverlay=overlay;startupEvent(mc,"preworld_surface_changed");writeStartup(mc);
            }else if(now-lastStartupWriteNanos>=1_000_000_000L)writeStartup(mc);
            if(now-startupBeginNanos>120_000_000_000L)throw new IllegalStateException("Real world startup watchdog: screen="+screen+", overlay="+overlay+", open_requested="+worldOpenRequested);
            if(!worldOpenRequested&&mc.getOverlay()==null&&mc.screen instanceof TitleScreen){
                Path world=mc.gameDirectory.toPath().toAbsolutePath().normalize().resolve("saves/heat-preview/level.dat");
                if(!Files.isRegularFile(world))throw new IllegalStateException("Prepared isolated heat-preview level.dat is absent");
                worldOpenRequested=true;startupEvent(mc,"vanilla_world_open_requested");writeStartup(mc);
                // Verified against the installed 1.21.1 WorldOpenFlows class:
                // public void openWorld(String, Runnable). The callback is the
                // ordinary return/abort path; it must not silently retry.
                var title=mc.screen;
                mc.createWorldOpenFlows().openWorld("heat-preview",()->{
                    startupFailure="Minecraft world loading returned without entering the prepared world";
                    startupEvent(mc,"vanilla_world_open_aborted");writeStartup(mc);done=true;mc.setScreen(title);mc.stop();
                });
            }
        }catch(Throwable error){
            startupFailure=error.toString();startupEvent(mc,"preworld_fatal");
            try{writeStartup(mc);}catch(RuntimeException ignored){}done=true;mc.stop();
            throw new IllegalStateException("Integrated feedback batch could not enter its real world",error);
        }
    }
    private static void prepareOutput(Minecraft mc)throws IOException{
        Path game=mc.gameDirectory.toPath().toAbsolutePath().normalize();Path validation=Path.of("E:/destiny2mod-workspace/validation/runs").toAbsolutePath().normalize();
        if(!game.startsWith(validation))throw new IllegalStateException("Batch cannot mutate the user's normal game directory");
        Path selected=Path.of(System.getProperty("destiny2mod.guardianFeedbackOutput",game.resolve("guardian-feedback-batch").toString())).toAbsolutePath().normalize();
        if(!selected.startsWith(Path.of("E:/destiny2mod-workspace").toAbsolutePath().normalize()))throw new IllegalStateException("Evidence must stay in the external workspace");
        candidate=System.getProperty("destiny2mod.guardianFeedbackCandidate","");
        if(!candidate.matches("[0-9a-f]{64}"))throw new IllegalStateException("Frozen candidate SHA256 must be supplied before this batch");
        output=selected;Files.createDirectories(output);
        if(frozenPlan==null){loadPlan();NativeSolarSixFxClientObserver.configure(frozenPlan,output,candidate);}
    }
    private static String sha(byte[] bytes){
        try{return HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(bytes));}
        catch(java.security.NoSuchAlgorithmException error){throw new IllegalStateException(error);}
    }
    private static void loadPlan()throws IOException{
        String location=System.getProperty("destiny2mod.guardianFeedbackPlan","");
        frozenPlanSha=System.getProperty("destiny2mod.guardianFeedbackPlanSha256","");
        if(location.isBlank()||!frozenPlanSha.matches("[0-9a-f]{64}"))
            throw new IllegalStateException("Explicit frozen combined plan and SHA256 required; no default full rerun");
        Path path=Path.of(location).toAbsolutePath().normalize();
        if(!path.startsWith(Path.of("E:/destiny2mod-workspace").toAbsolutePath().normalize()))
            throw new IllegalStateException("Combined plan must be in external workspace");
        byte[] bytes=Files.readAllBytes(path);if(!sha(bytes).equals(frozenPlanSha))throw new IllegalStateException("Combined plan fingerprint differs");
        var plan=GSON.fromJson(new String(bytes,java.nio.charset.StandardCharsets.UTF_8),JsonObject.class);
        if(plan.get("schema").getAsInt()!=1||!plan.get("candidate_sha256").getAsString().equals(candidate)
            ||plan.getAsJsonArray("goals").size()<2)throw new IllegalStateException("Plan must bind this candidate and multiple complete goals");
        var catalogs=new LinkedHashMap<String,List<String>>();
        catalogs.put("base",GuardianFeedbackBatchFixture.CASES.stream().map(GuardianFeedbackBatchFixture.Case::id).toList());
        catalogs.put("motion",GuardianMotionFeedbackFixture.CASES.stream().map(GuardianMotionFeedbackFixture.Spec::id).toList());
        catalogs.put("thermal",GuardianThermalHudFeedbackFixture.CASES.stream().map(GuardianThermalHudFeedbackFixture.Spec::id).toList());
        catalogs.put("projectile",GuardianProjectileFeedbackFixture.CASES.stream().map(GuardianProjectileFeedbackFixture.Spec::id).toList());
        int total=0;var requested=plan.getAsJsonObject("selected");
        if(!requested.keySet().equals(catalogs.keySet()))throw new IllegalStateException("Plan segment inventory differs");
        for(var entry:catalogs.entrySet()){
            var indices=new ArrayList<Integer>();var unique=new HashSet<String>();
            for(var value:requested.getAsJsonArray(entry.getKey())){
                String id=value.getAsString();int index=entry.getValue().indexOf(id);
                if(index<0||!unique.add(id))throw new IllegalStateException("Unknown/duplicate selected case: "+entry.getKey()+"/"+id);
                indices.add(index);
            }
            SELECTED.put(entry.getKey(),List.copyOf(indices));total+=indices.size();
        }
        if(total<2||total!=plan.get("selected_current_cases").getAsInt())throw new IllegalStateException("Explicit combined case total differs");
        priorEvidence=new JsonObject();var refs=new JsonArray();
        for(var value:plan.getAsJsonArray("references")){
            var pin=value.getAsJsonObject();Path source=Path.of(pin.get("path").getAsString()).toAbsolutePath().normalize();
            if(!source.startsWith(Path.of("E:/destiny2mod-workspace").toAbsolutePath().normalize()))throw new IllegalStateException("External prior evidence required");
            byte[] raw=Files.readAllBytes(source);if(!sha(raw).equals(pin.get("sha256").getAsString()))throw new IllegalStateException("Prior evidence fingerprint differs: "+source);
            var doc=GSON.fromJson(new String(raw,java.nio.charset.StandardCharsets.UTF_8),JsonObject.class);
            String actual=doc.has("frozen_candidate_sha256")?doc.get("frozen_candidate_sha256").getAsString():doc.get("candidate_sha256").getAsString();
            boolean complete=doc.has("complete")?doc.get("complete").getAsBoolean():doc.has("done")&&doc.get("done").getAsBoolean();
            if(!actual.equals(pin.get("candidate_sha256").getAsString())||!complete)throw new IllegalStateException("Prior evidence candidate/completion differs: "+source);
            String key=pin.get("batch").getAsString()+"/"+pin.get("segment").getAsString();
            if(REFERENCE_DOCS.putIfAbsent(key,doc)!=null)throw new IllegalStateException("Duplicate prior evidence owner: "+key);
            var receiptPin=pin.deepCopy();receiptPin.addProperty("rerun_in_current_batch",false);receiptPin.addProperty("current_candidate_pass_claim",false);refs.add(receiptPin);
        }
        priorEvidence.add("references",refs);priorEvidence.addProperty("visual_acceptance",false);
        CURRENT_CASES=SELECTED.get("base").stream().map(GuardianFeedbackBatchFixture.CASES::get).toList();
        frozenPlan=plan;
        BATCH_TICK_BUDGET=(CURRENT_CASES.stream().anyMatch(c->isPvp(c.id()))?2800L:400L)+CURRENT_CASES.stream().mapToLong(c->caseTimeout(c.id())+20L).sum()
            +SELECTED.get("motion").stream().map(GuardianMotionFeedbackFixture.CASES::get).mapToLong(c->c.ticks()+60L).sum()
            +SELECTED.get("thermal").stream().map(GuardianThermalHudFeedbackFixture.CASES::get).mapToLong(c->c.ticks()+30L).sum()
            +SELECTED.get("projectile").stream().map(GuardianProjectileFeedbackFixture.CASES::get).mapToLong(c->c.totalTicks()+100L).sum();
        if(solarSixPlan())BATCH_TICK_BUDGET+=630; // Song attack lifecycle and source-tail observation, one batch only.
        if(CURRENT_CASES.stream().anyMatch(c->isPvp(c.id()))){
            var pv=plan.getAsJsonObject("pvp");
            if(pv==null||!Path.of(pv.get("session_directory").getAsString()).toAbsolutePath().normalize().equals(pvpSession())
                ||!pv.get("session_id").getAsString().equals(sessionId())||pv.get("loopback_port").getAsInt()!=Integer.getInteger("destiny2mod.guardianFeedbackPvpPort",0)
                ||!pv.get("peer_name").getAsString().equals(System.getProperty("destiny2mod.guardianFeedbackPeerName","D2TripRecipient"))
                ||pv.get("external_network").getAsBoolean())throw new IllegalStateException("Frozen PVP role/listener/session differs");
        }
        frozenPlan=plan;
    }
    public static List<Integer> selectedCaseIndices(String segment,List<String> catalogIds){
        if(frozenPlan==null||!SELECTED.containsKey(segment))throw new IllegalStateException("Combined plan not loaded: "+segment);
        var result=SELECTED.get(segment);var names=frozenPlan.getAsJsonObject("selected").getAsJsonArray(segment);
        for(int i=0;i<result.size();i++)if(result.get(i)>=catalogIds.size()||!catalogIds.get(result.get(i)).equals(names.get(i).getAsString()))
            throw new IllegalStateException("Actual segment catalog changed after plan validation: "+segment);
        return result;
    }
    private static JsonObject referenceRow(String batch,String segment,String id){
        var doc=REFERENCE_DOCS.get(batch+"/"+segment);if(doc==null)return null;
        for(var value:doc.getAsJsonArray("cases")){var row=value.getAsJsonObject();
            String key=row.has("id")?"id":row.has("case")?"case":"";
            if(!key.isEmpty()&&row.get(key).getAsString().equals(id))return row;
        }
        return null;
    }
    public static JsonObject referencedCase(String batch,String segment,String id){
        var row=referenceRow(batch,segment,id);return row==null?null:row.deepCopy();
    }
    public static JsonArray selectionLedger(String segment,List<String> catalogIds){
        var selected=new HashSet<>(selectedCaseIndices(segment,catalogIds));var rows=new JsonArray();
        for(int i=0;i<catalogIds.size();i++){
            var row=new JsonObject();row.addProperty("id",catalogIds.get(i));row.addProperty("fixture_index",i);row.addProperty("selected",selected.contains(i));
            row.addProperty("status",selected.contains(i)?"selected_see_current_case_receipt":"not_executed");
            var prior=new JsonArray();for(var value:priorEvidence.getAsJsonArray("references")){
                var pin=value.getAsJsonObject();if(pin.get("segment").getAsString().equals(segment)
                    &&referenceRow(pin.get("batch").getAsString(),segment,catalogIds.get(i))!=null)prior.add(pin.deepCopy());
            }
            row.add("prior_references_not_current_pass",prior);rows.add(row);
        }
        return rows;
    }
    private static int selectedCount(String segment){return SELECTED.containsKey(segment)?SELECTED.get(segment).size():0;}
    private static JsonArray selectedNames(String segment){return frozenPlan==null?new JsonArray():frozenPlan.getAsJsonObject("selected").getAsJsonArray(segment).deepCopy();}
    private static void startupEvent(Minecraft mc,String event){
        var row=new JsonObject();row.addProperty("event",event);row.addProperty("elapsed_ms",startupBeginNanos==0?0:(System.nanoTime()-startupBeginNanos)/1_000_000);
        row.addProperty("screen",mc.screen==null?"":mc.screen.getClass().getName());row.addProperty("overlay",mc.getOverlay()==null?"":mc.getOverlay().getClass().getName());
        if(STARTUP_EVENTS.size()<100)STARTUP_EVENTS.add(row);
    }
    private static void writeStartup(Minecraft mc){
        if(output==null)return;
        var root=new JsonObject();root.addProperty("schema",1);root.addProperty("frozen_candidate_sha256",candidate);
        root.addProperty("elapsed_ms",startupBeginNanos==0?0:(System.nanoTime()-startupBeginNanos)/1_000_000);root.addProperty("startup_watchdog_ms",120000);
        root.addProperty("screen",mc.screen==null?"":mc.screen.getClass().getName());root.addProperty("overlay",mc.getOverlay()==null?"":mc.getOverlay().getClass().getName());
        root.addProperty("world_open_requested",worldOpenRequested);root.addProperty("real_world_ready",mc.level!=null&&mc.player!=null);
        root.addProperty("integrated_server_present",mc.getSingleplayerServer()!=null);root.addProperty("completed_cases",RESULTS.size());root.addProperty("error",startupFailure);root.add("events",STARTUP_EVENTS);
        try{Path pending=output.resolve("startup.pending.json");Files.writeString(pending,GSON.toJson(root));Files.move(pending,output.resolve("startup.json"),StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);lastStartupWriteNanos=System.nanoTime();}
        catch(IOException error){throw new IllegalStateException("Cannot persist preworld startup evidence",error);}
    }
    @SubscribeEvent public static void world(RenderLevelStageEvent event){
        if(!ENABLED||event.getStage()!=RenderLevelStageEvent.Stage.AFTER_SKY)return;
        actualWorldFrame=GuardianPoseSockets.frame();actualWorldView=new Matrix4f(event.getModelViewMatrix());
        actualWorldProjection=new Matrix4f(event.getProjectionMatrix());actualCameraOrigin=event.getCamera().getPosition();
    }
    @SubscribeEvent public static void chat(ClientChatReceivedEvent.System event){if(!ENABLED||done||current==null)return;
        String text=event.getMessage().getString();var mc=Minecraft.getInstance();
        if(text.equals("[GuardianFeedbackBatch] READY "+current.spec.id())){current.fixtureAck=mc.level.getGameTime();journal("fixture_server_ready_ack",text);}
        if((current.spec.id().equals("paid_tripmine")||isPvp(current.spec.id()))&&text.equals("[GuardianFeedbackBatch] TRIPMINE_VIEW_READY")){current.tripmineViewReady=true;current.tripmineViewTick=mc.level.getGameTime();journal("tripmine_actual_inspection_view_ready","");}
        if(text.startsWith("[GuardianFeedbackBatch] CHECK "+current.spec.id()+" FAIL "))current.failure=text;
    }
    @SubscribeEvent public static void beforeWeaponInput(ClientTickEvent.Pre event){
        if(!ENABLED||done||RECIPIENT||!motionStarted)return;
        GuardianMotionFeedbackSegment.beforeWeaponInput(Minecraft.getInstance());
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){if(!ENABLED||done)return;
        if(RECIPIENT){peerTick(Minecraft.getInstance());return;}
        var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null||mc.isPaused()||mc.getOverlay()!=null)return;
        long now=mc.level.getGameTime();if(now==lastTick)return;lastTick=now;
        try{
            if(!initialized){initialize(mc,now);return;}
            if(pvpLobbyStarted)publishPvpControl(mc,now);
            if(now-globalStart>BATCH_TICK_BUDGET)throw new IllegalStateException("Integrated feedback batch watchdog: declared subset/motion budget="+BATCH_TICK_BUDGET);
            if(!warmupComplete){
                keys(mc,false,false);mc.setScreen(null);mc.options.hideGui=false;
                if(System.nanoTime()-warmupNanos>60_000_000_000L)throw new IllegalStateException("Bounded shared shader warmup did not complete");
                if(now-globalStart<200||warmupFrames<360||!Boolean.TRUE.equals(observe(NativeSolarMcRenderer.class,"acceptsHeldSource")))return;
                warmupComplete=true;journal("shared_warmup_complete","at least200 actual world ticks and360 world frames; once for the entire batch");
            }
            if(projectileStarted){
                if(GuardianProjectileFeedbackSegment.tick(mc,now)){projectileComplete=true;GuardianProjectileFeedbackSegment.cleanup(mc);done=true;writeProgress(true);mc.stop();}
                return;
            }
            if(thermalStarted){
                if(GuardianThermalHudFeedbackSegment.tick(mc,now)){
                    thermalComplete=true;GuardianThermalHudFeedbackSegment.cleanup(mc);projectileStarted=true;
                    GuardianProjectileFeedbackSegment.begin(mc,now,output,candidate);journal("projectile_performance_segment_started","same controller, shaders, player, and shared warmup; real firing and asynchronous GPU timestamps");writeProgress(false);
                }
                return;
            }
            if(motionStarted){
                if(GuardianMotionFeedbackSegment.tick(mc,now)){
                    motionComplete=true;GuardianMotionFeedbackSegment.cleanup(mc);thermalStarted=true;
                    GuardianThermalHudFeedbackSegment.begin(mc,now,output,candidate);journal("thermal_hud_reload_segment_started","same controller and candidate; real heat/vent/reload plus actual native HUD blits");writeProgress(false);
                }
                return;
            }
            if(cleanupTick>=0){
                keys(mc,false,false);IClientPlayerGunOperator.fromLocalPlayer(mc.player).aim(false);
                if(now-cleanupTick<8)return;
                if(GuardianActionClient.airMovementMotion(mc.player)!=null||GuardianActionClient.actionKind(mc.player)!=0){
                    if(now-cleanupTick>50)throw new IllegalStateException("Cross-state cleanup retained a skill/air owner");return;
                }
                cleanupTick=-1;startNext(mc,now);return;
            }
            if(current==null){startNext(mc,now);return;}
            var run=current;var state=GuardianFeedbackBatchFixture.snapshot();
            NativeSolarSixFxClientObserver.sample(run.spec.id(),run.spec.hash(),state);
            if(state!=null&&state.scenario().equals(run.spec.id())&&state.tick()!=run.lastServer){run.lastServer=state.tick();if(run.server.size()<500)run.server.add(GSON.toJsonTree(state));}
            if(now-run.begin>caseTimeout(run.spec.id())){finishCase(mc,"case_timeout",state);return;}
            if(run.ready<0){
                if(run.fixtureAck>=0&&state!=null&&state.scenario().equals(run.spec.id())&&state.selected()==0&&mc.player.getInventory().selected==0
                    &&state.item().equals(BuiltInRegistries.ITEM.getKey(mc.player.getMainHandItem().getItem()).toString())
                    &&!state.weaponInstance().isEmpty()&&state.weaponInstance().equals(ShotContext.weaponId(mc.player.getMainHandItem()))){
                    run.ready=now;journal("fixture_exact_equipment_ready","both hotbars0; actual item and stack UUID agree");
                }else if(now-run.begin>40){finishCase(mc,"fixture_client_server_hotbar_or_exact_stack_uuid_not_ready",state);return;}
                else return;
            }
            if(now-run.ready<16)return;
            if(state==null||!state.scenario().equals(run.spec.id()))return;
            if(state.failure()!=null){finishCase(mc,state.failure(),state);return;}
            if(!Boolean.TRUE.equals(observe(NativeSolarMcRenderer.class,"acceptsHeldSource")))return;
            mc.setScreen(null);
            if(WarlockSmallAbilityFeedback.handles(run.spec.id())){WarlockSmallAbilityFeedback.tick(mc,state,now);if(WarlockSmallAbilityFeedback.ready())requestCheck(mc,run,state,now);return;}
            if(HunterBlinkBodyFeedback.handles(run.spec.id())){HunterBlinkBodyFeedback.tick(mc,state,now);if(HunterBlinkBodyFeedback.ready())requestCheck(mc,run,state,now);return;}
            if(hunterCase(run.spec.id())){hunterCase(mc,run,state,now);return;}
            if(wellCase(run.spec.id())){wellCase(mc,run,state,now);return;}
            if(run.spec.id().equals("ammo_world")){ammoCase(mc,run,state,now);return;}
            if(isPvp(run.spec.id())){pvpCase(mc,run,state,now);return;}
            if(run.spec.id().equals("paid_tripmine")){tripmineCase(mc,run,state,now);return;}
            if(run.spec.id().equals("hos_lift_attack")){superCase(mc,run,state,now);return;}
            if(run.request<0){
                if(run.spec.airborne()&&!airReady(mc,run,state,now))return;
                keys(mc,false,false);NetworkHandler.sendToServer(new AbilityRequestPacket(run.spec.slot()));run.request=now;
                journal("real_ability_request","slot="+run.spec.slot()+" actualGrounded="+mc.player.onGround());return;
            }
            // Verify natural settling before moving the owner into pickup
            // range. Chasing the original fast airborne trajectory could run
            // off the fixture floor, without ever exercising ground pickup.
            if(run.spec.id().equals("hammer_pickup")&&state.settled()&&!state.recovered())walkToCarrier(mc,state);
            else keys(mc,false,false);
            if(run.spec.id().equals("hammer_support")&&state.settled()&&!run.supportRequested){
                run.supportRequested=true;mc.player.connection.sendCommand("d2feedback remove_support");journal("real_support_removal_requested","");
            }
            boolean ready;
            if(run.spec.id().equals("airborne_barricade_negative"))ready=now-run.request>=8;
            else if(state.cast()<=0)ready=false;
            else if(run.spec.id().equals("hammer_wall"))ready=state.bounced()&&now-run.request>=24;
            else if(run.spec.id().equals("hammer_floor"))ready=state.settled();
            else if(run.spec.id().equals("hammer_pickup"))ready=state.recovered();
            else if(run.spec.id().equals("hammer_support"))ready=state.fellAfterSupport();
            else ready=now-state.castStart()>=state.castDuration()+10&&state.uniqueCarriers()>0;
            if(ready)requestCheck(mc,run,state,now);
        }catch(Throwable error){fatal(mc,error);}
    }
    private static void initialize(Minecraft mc,long now)throws IOException{
        if(mc.getSingleplayerServer()==null)throw new IllegalStateException("Batch requires a real integrated server");
        for(String name:SPECIALIZED)if(Boolean.getBoolean("destiny2mod."+name))throw new IllegalStateException("Competing full-flow controller enabled: "+name);
        for(String name:List.of("tripmineSharedDiagnostic","tripmineSharedObserver","tripmineRasterProbe"))
            if(Boolean.getBoolean("destiny2mod."+name))throw new IllegalStateException("Tripmine shared controller or substitute pixel probe must be disabled: "+name);
        for(var entry:System.getProperties().entrySet()){
            String key=entry.getKey().toString(),value=entry.getValue().toString();
            if(key.startsWith("destiny2mod.")&&(key.endsWith("ClientSmoke")||key.equals("destiny2mod.renegadesThermalIrisValidation"))
                &&!value.isBlank()&&!value.equalsIgnoreCase("false"))throw new IllegalStateException("Competing automated input controller enabled: "+key);
        }
        if(!net.neoforged.fml.ModList.get().isLoaded("iris"))throw new IllegalStateException("This frozen batch is the single Iris environment");
        prepareOutput(mc);mc.setScreen(null);mc.options.setCameraType(CameraType.FIRST_PERSON);mc.options.hideGui=false;mc.options.pauseOnLostFocus=false;
        if(CURRENT_CASES.stream().anyMatch(c->isPvp(c.id())))beginPvpLobby(mc);
        initialized=true;globalStart=now;warmupNanos=System.nanoTime();journal("batch_started","one frozen candidate, one Iris environment; no specialized controller; bounded shared warmup before any evidence capture");writeProgress(false);
    }
    private static void startNext(Minecraft mc,long now)throws IOException{
        mc.options.hideGui=false;
        if(index>=CURRENT_CASES.size()){
            current=null;keys(mc,false,false);motionStarted=true;GuardianMotionFeedbackSegment.begin(mc,now,output,candidate);journal("motion_weapon_segment_started","same controller and already warmed Iris client");writeProgress(false);return;
        }
        if(isPvp(CURRENT_CASES.get(index).id())&&!pvpPeerReady())return;
        // Start with the normal local view. The paid action then owns any temporary camera change.
        mc.setCameraEntity(mc.player);mc.options.setCameraType(CameraType.FIRST_PERSON);
        current=new Run(CURRENT_CASES.get(index),now);WarlockSmallAbilityFeedback.begin(current.spec.id());keys(mc,false,false);
        HunterBlinkBodyFeedback.begin(current.spec.id());
        mc.options.keyUse.setDown(false);IClientPlayerGunOperator.fromLocalPlayer(mc.player).aim(false);
        var previous=mc.player.getMainHandItem();boolean changed=mc.player.getInventory().selected!=0;
        mc.player.getInventory().selected=0;mc.player.connection.send(new ServerboundSetCarriedItemPacket(0));
        if(changed)IClientPlayerGunOperator.fromLocalPlayer(mc.player).draw(previous);
        journal("fixture_hotbar0_selection_sent","normal carried-item packet before server preparation");
        mc.player.connection.sendCommand("d2feedback prepare "+current.spec.id());journal("fixture_preparation_requested",current.spec.id());writeProgress(false);
    }
    private static boolean airReady(Minecraft mc,Run run,GuardianFeedbackBatchFixture.Snapshot state,long now){
        if(run.jump<0){run.jump=now;keys(mc,true,false);journal("real_ground_jump_key_down","");return false;}
        keys(mc,false,false);
        if(mc.player.onGround()||state.grounded()||now-run.jump<2)return false;
        if(!run.spec.mobility())return true;
        if(!run.airRequested){NetworkHandler.sendToServer(new GuardianJumpPacket());run.airRequested=true;journal("real_air_jump_request","");return false;}
        return GuardianActionClient.airMovementMotion(mc.player)!=null&&state.airCast()>0;
    }
    private static boolean hunterGroundReady(Minecraft mc,Run r,GuardianFeedbackBatchFixture.Snapshot s,long now){
        if(s.tick()!=r.hunterLastGroundTick){
            r.hunterLastGroundTick=s.tick();
            r.hunterGroundStable=now-s.tick()<=2&&s.grounded()&&s.hunter().verticalCollisionBelow()
                &&mc.player.onGround()&&mc.player.verticalCollisionBelow?r.hunterGroundStable+1:0;
        }
        return r.hunterGroundStable>=2;
    }
    /** Normal local keys and C2S requests only. Authority samples decide every transition. */
    private static void wellCase(Minecraft mc,Run r,GuardianFeedbackBatchFixture.Snapshot s,long now){
        keys(mc,false,false);var well=s.well();
        if(well==null){finishCase(mc,"well_actual_server_witness_missing",s);return;}
        if(!well.alive()||!mc.player.isAlive()){finishCase(mc,"well_owner_died_before_live_post_landing_observation",s);return;}
        if(r.request<0){
            if(!well.guardianClass().equals("WARLOCK")||!well.element().equals("SOLAR")
                ||well.selectedHash()==null||well.selectedHash()!=com.atlanticpho.destiny2mod.ability.NativeWellOfRadianceLanding.WELL){
                finishCase(mc,"well_actual_warlock_solar_selection_missing_not_executed",s);return;
            }
            if(r.jump<0){
                if(s.tick()!=r.wellLastGroundTick){r.wellLastGroundTick=s.tick();
                    r.wellGroundStable=now-s.tick()<=2&&s.grounded()&&well.feetContact()&&mc.player.onGround()
                        &&Math.abs(s.y()-112)<.1?r.wellGroundStable+1:0;}
                if(r.wellGroundStable<2)return;
                r.jump=now;keys(mc,false,true);journal("well_real_walk_off_high_platform","one prepared platform; no injected airborne position, velocity or grounded state");return;
            }
            if(s.grounded()||mc.player.onGround()||now-s.tick()>2){keys(mc,false,true);return;}
            if(well.feetGap()==null||well.feetGap()<=6){finishCase(mc,"well_high_air_paid_input_window_not_executed",s);return;}
            NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.request=now;
            journal("well_real_paid_airborne_slot3","actual_server_floor_gap="+well.feetGap()+" server_y="+s.y());return;
        }
        if(well.paidTick()<0){
            if(now-r.request>30)finishCase(mc,"well_paid_reservation_not_accepted",s);return;
        }
        if(r.spec.id().equals("well_high_air_landing")){
            var field=well.actualField();
            if(NativeSolarSixFxClientObserver.enabled()){
                if(field!=null)mc.player.setXRot(20);
                if(s.checked()){
                    // The original landing timeline must finish while the real
                    // field remains alive; server checks happen before cancel.
                    if(r.sixWellStop<0){
                        if(field==null){finishCase(mc,"well_live_field_disappeared_before_sustained_observation",s);return;}
                        if(s.tick()-field.start()<60||!NativeSolarSixFxClientObserver.wellLandingCompleted(r.spec.id()))return;
                        NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.sixWellStop=now;
                        journal("well_normal_slot3_after_live_source_landing_and_sustain","");return;
                    }
                    if(field==null&&NativeSolarSixFxClientObserver.clean(r.spec.id()))finishCase(mc,null,s);
                    else if(now-r.sixWellStop>100)finishCase(mc,"well_source_cleanup_after_real_cancel_missing",s);
                    return;
                }
            }
            // The real server clock completes the window even if a required
            // pulse is missing. The server check then reports that failure;
            // never gate the check on already having a passing heal count.
            if(field!=null&&s.tick()-field.start()>=25)requestCheck(mc,r,s,now);
            return;
        }
        if(r.wellInterruptRequest<0){
            if(well.firstField()!=null||well.contactTick()>=0){finishCase(mc,"well_airborne_pending_interruption_branch_not_executed",s);return;}
            if(!well.landingPending()||well.paidReservation()==null||now-s.tick()>2)return;
            if(well.feetGap()==null||well.feetGap()<=6||mc.player.onGround()){
                finishCase(mc,"well_interruption_missed_real_high_air_pending_window_not_executed",s);return;
            }
            if(r.spec.id().equals("well_high_air_cancel")){
                NetworkHandler.sendToServer(new AbilityRequestPacket(3));
                journal("well_real_pending_slot3_cancel","same actual paid reservation="+well.paidReservation().castIdentity());
            }else{
                NetworkHandler.sendToServer(new GuardianLoadoutRequest(GuardianLoadoutRequest.ELEMENT,0,
                    com.atlanticpho.destiny2mod.ability.GuardianElement.ARC.ordinal()));
                journal("well_real_pending_loadout_change","normal loadout ELEMENT transaction to Warlock ARC; no direct clear/defer/release call");
            }
            r.wellInterruptRequest=now;return;
        }
        if(well.interruptedTick()>=0&&well.contactTick()>=0&&well.liveGroundedTicks()>=40)requestCheck(mc,r,s,now);
    }
    private static void hunterCase(Minecraft mc,Run r,GuardianFeedbackBatchFixture.Snapshot s,long now){
        if(s.hunter()==null){finishCase(mc,"hunter_actual_server_witness_missing",s);return;}
        observeHunterClient(mc,r,s,now);
        if(r.hunterClientReplacedCast||r.hunterClientRestarted||r.hunterClientAuthorityMismatch){
            finishCase(mc,"hunter_client_original_cast_or_air_clock_replaced",s);return;
        }
        boolean blink=r.spec.id().equals("hunter_blink_repeated_input");
        if(r.jump<0){
            keys(mc,false,false);if(!hunterGroundReady(mc,r,s,now))return;
            r.jump=now;keys(mc,true,blink);journal("hunter_real_ground_jump",r.spec.id());return;
        }
        keys(mc,false,blink&&r.request<0);
        if(r.request<0){
            if(now-r.jump<2||mc.player.onGround()||s.grounded()||now-s.tick()>2)return;
            NetworkHandler.sendToServer(blink?new GuardianJumpPacket():new AbilityRequestPacket(2));r.request=now;
            journal(blink?"hunter_first_real_blink_request":"hunter_real_airborne_weighted_windup_request",r.spec.id());return;
        }
        if(!blink){
            int release=NativeMeleeGameplay.profile(r.spec.hash()).releaseTick();
            if(s.cast()<=0)return;
            if(!r.airRequested){
                long age=s.tick()-s.castStart();
                if(age>=release-1){finishCase(mc,"fixture_missed_actual_weighted_windup_before_jump",s);return;}
                if(age<1||s.busy()<=0||s.grounded()||mc.player.onGround()||GuardianActionClient.actionInstance(mc.player)!=s.cast())return;
                NetworkHandler.sendToServer(new GuardianJumpPacket());r.airRequested=true;
                journal("hunter_real_jump_inside_paid_weighted_windup","authority_cast="+s.cast()+" age="+age);return;
            }
            if(!s.hunter().acceptedAir().isEmpty()&&r.hunterRepeat<0&&now-s.hunter().acceptedAir().getFirst().start()>=4){
                NetworkHandler.sendToServer(new GuardianJumpPacket());r.hunterRepeat=now;
                journal("hunter_repeat_single_charge_air_jump_request","same HIGH_JUMP selection; no injected charges");return;
            }
            if(r.hunterRepeat>=0&&now-s.castStart()>=s.castDuration()+12&&s.uniqueCarriers()==1){
                if(r.hunterClientOverlap<1||r.hunterHeldOverlap<1){finishCase(mc,"hunter_no_actual_FP_cast_and_independent_jump_overlap",s);return;}
                if(r.hunterMaximumClientVy<=.42||!(r.hunterMaximumAirY>r.hunterFirstAirY+.2)){
                    finishCase(mc,"hunter_independent_air_identity_did_not_produce_actual_high_jump_motion",s);return;
                }
                requestCheck(mc,r,s,now);
            }
            return;
        }
        var actions=s.hunter().acceptedAir();if(actions.isEmpty())return;
        if(actions.size()>2){finishCase(mc,"hunter_blink_repeated_or_cooldown_input_created_extra_authority_instances",s);return;}
        var first=actions.getFirst();long age=now-first.start();
        if(r.hunterRepeat<0){
            if(age>5){finishCase(mc,"fixture_missed_blink_repeat_before_original_release",s);return;}
            if(age>=4){NetworkHandler.sendToServer(new GuardianJumpPacket());r.hunterRepeat=now;
                journal("hunter_real_blink_repeat_at_four_ticks","original_authority_instance="+first.instance());}return;
        }
        if(r.hunterCooldown<0&&age>=HunterActionRules.BLINK_TICKS+2){
            if(age>=HunterActionRules.BLINK_COOLDOWN-1){finishCase(mc,"fixture_missed_actual_airborne_blink_cooldown_probe",s);return;}
            if(s.grounded()||mc.player.onGround()){
                if(hunterGroundReady(mc,r,s,now)){keys(mc,true,false);journal("hunter_real_ground_rejump_for_cooldown_probe","");}return;
            }
            NetworkHandler.sendToServer(new GuardianJumpPacket());r.hunterCooldown=now;
            journal("hunter_real_blink_cooldown_rejection_request","age="+age);return;
        }
        if(r.hunterCooldown>=0&&r.hunterSecondRequest<0&&age>=HunterActionRules.BLINK_COOLDOWN+2){
            if(s.grounded()||mc.player.onGround()){
                if(hunterGroundReady(mc,r,s,now)){keys(mc,true,false);journal("hunter_real_ground_rejump_after_blink_cooldown","");}return;
            }
            NetworkHandler.sendToServer(new GuardianJumpPacket());r.hunterSecondRequest=now;
            journal("hunter_real_second_blink_after_cooldown","original_start="+first.start());return;
        }
        if(actions.size()==2&&now-actions.getLast().start()>=HunterActionRules.BLINK_FP_TICKS+5){
            if(!r.hunterClientInstances.containsAll(actions.stream().map(GuardianFeedbackBatchFixture.HunterAction::instance).toList())
                ||!r.hunterRecoveryInstances.containsAll(actions.stream().map(GuardianFeedbackBatchFixture.HunterAction::instance).toList())
                ||!r.hunterNaturalStopInstances.containsAll(actions.stream().map(GuardianFeedbackBatchFixture.HunterAction::instance).toList())
                ||NativeHunterAirActionClient.motion(mc.player)!=null||NativeHunterAirActionClient.blinkTime(mc.player,0)>=0){
                finishCase(mc,"hunter_blink_client_authority_or_original_FP_recovery_lifecycle_missing",s);return;
            }
            requestCheck(mc,r,s,now);
        }
    }
    private static void observeHunterClient(Minecraft mc,Run r,GuardianFeedbackBatchFixture.Snapshot s,long now){
        var air=NativeHunterAirActionClient.motion(mc.player);long identity=NativeHunterAirActionClient.instance(mc.player);
        float time=NativeHunterAirActionClient.time(mc.player,0),lens=NativeHunterAirActionClient.blinkTime(mc.player,0);
        for(var stop:s.hunter().actualStops()){
            if(s.hunter().acceptedAir().stream().anyMatch(a->a.action()==GuardianActionPacket.HUNTER_BLINK
                &&a.instance()==stop.instance()&&a.start()==stop.start()&&a.duration()==HunterActionRules.BLINK_TICKS
                &&stop.duration()==a.duration()))r.hunterNaturalStopInstances.add(stop.instance());
        }
        if(air!=null){
            r.hunterClientAirSamples++;r.hunterClientInstances.add(identity);
            if(air.definition().action()==GuardianActionPacket.HUNTER_JUMP){
                r.hunterMaximumClientVy=Math.max(r.hunterMaximumClientVy,mc.player.getDeltaMovement().y);
                if(Double.isNaN(r.hunterFirstAirY))r.hunterFirstAirY=mc.player.getY();r.hunterMaximumAirY=Math.max(r.hunterMaximumAirY,mc.player.getY());
            }
            var authoritative=s.hunter().acceptedAir().stream().filter(a->a.instance()==identity).findFirst().orElse(null);
            if(authoritative!=null&&(air.start()!=authoritative.start()||air.duration()!=authoritative.duration()||air.definition().action()!=authoritative.action()))r.hunterClientAuthorityMismatch=true;
            if(r.hunterPreviousClientInstance==identity&&time+.01f<r.hunterPreviousClientTime)r.hunterClientRestarted=true;
            if(r.spec.id().equals("hunter_jump_during_cast")&&s.cast()>0&&now-s.castStart()<s.castDuration()-1){
                if(GuardianActionClient.actionInstance(mc.player)!=s.cast()||GuardianActionClient.actionKind(mc.player)!=s.castAction())r.hunterClientReplacedCast=true;
                else r.hunterClientOverlap++;
            }
            r.hunterPreviousClientInstance=identity;r.hunterPreviousClientTime=time;
        }
        @SuppressWarnings("unchecked") var actual=(Map<Integer,?>)field(NativeHunterAirActionClient.class,"ACTIONS");
        var retained=actual.get(mc.player.getId());
        var retainedPacket=retained==null?null:(GuardianActionPacket)observe(retained,"packet");
        if(lens>=HunterActionRules.BLINK_TICKS&&lens<HunterActionRules.BLINK_FP_TICKS&&retainedPacket!=null){
            // Require the original retained Air packet and the real server completion
            // marker. Reading the cached packet never invokes receive/sample/movement.
            var original=s.hunter().acceptedAir().stream().filter(a->a.instance()==retainedPacket.instance()).findFirst().orElse(null);
            if(original!=null&&original.start()==retainedPacket.start()&&original.duration()==retainedPacket.duration()
                &&r.hunterNaturalStopInstances.contains(original.instance()))r.hunterRecoveryInstances.add(original.instance());
            else if(original!=null&&(original.start()!=retainedPacket.start()||original.duration()!=retainedPacket.duration()))r.hunterClientAuthorityMismatch=true;
        }
        if(r.hunter.size()<250){var row=new JsonObject();row.addProperty("tick",now);row.addProperty("server_tick",s.tick());row.addProperty("frame",GuardianPoseSockets.frame());
            row.addProperty("foreground_instance",GuardianActionClient.actionInstance(mc.player));row.addProperty("foreground_action",GuardianActionClient.actionKind(mc.player));row.addProperty("foreground_time",GuardianActionClient.actionTime(mc.player,0));
            var foreground=GuardianActionClient.motion(mc.player);row.addProperty("foreground_actual_motion_clip",foreground==null?"":foreground.definition().clip());
            row.addProperty("air_instance",identity);row.addProperty("air_action",air==null?0:air.definition().action());row.addProperty("air_start",air==null?-1:air.start());row.addProperty("air_duration",air==null?0:air.duration());row.addProperty("air_time",time);row.addProperty("blink_FP_time",lens);
            row.addProperty("retained_air_instance",retainedPacket==null?0:retainedPacket.instance());row.addProperty("retained_air_start",retainedPacket==null?-1:retainedPacket.start());row.addProperty("retained_air_duration",retainedPacket==null?0:retainedPacket.duration());
            row.addProperty("retained_air_server_natural_marker_observed",retainedPacket!=null&&r.hunterNaturalStopInstances.contains(retainedPacket.instance()));
            row.addProperty("grounded",mc.player.onGround());row.add("position",GSON.toJsonTree(mc.player.position()));row.add("velocity",GSON.toJsonTree(mc.player.getDeltaMovement()));r.hunter.add(row);}
    }
    private static void superCase(Minecraft mc,Run run,GuardianFeedbackBatchFixture.Snapshot state,long now){
        keys(mc,false,false);
        if(run.request<0){NetworkHandler.sendToServer(new AbilityRequestPacket(3));run.request=now;journal("real_super_activation_request","");return;}
        if(!state.roaming()||state.busy()>0)return;
        if(!airReady(mc,run,state,now))return;
        if(run.firstAttack<0){NetworkHandler.sendToServer(new AbilityRequestPacket(5));run.firstAttack=now;journal("real_airborne_super_primary_1","");return;}
        if(!run.secondAttack&&now-run.firstAttack>=15){NetworkHandler.sendToServer(new AbilityRequestPacket(5));run.secondAttack=true;journal("real_airborne_super_primary_2","");return;}
        if(run.secondAttack&&state.attacks()>=2&&now-run.firstAttack>=22)requestCheck(mc,run,state,now);
    }
    private static void ammoCase(Minecraft mc,Run run,GuardianFeedbackBatchFixture.Snapshot state,long now){
        keys(mc,false,false);
        if(now-run.ready<32)return;
        if(!run.ammoBaseline){rotate(mc,0,12);IClientPlayerGunOperator.fromLocalPlayer(mc.player).aim(false);return;}
        rotate(mc,18,12);IClientPlayerGunOperator.fromLocalPlayer(mc.player).aim(true);
        if(run.request<0&&now-run.ready>=42){NetworkHandler.sendToServer(new AbilityRequestPacket(2));run.request=now;journal("real_skill_with_ground_ammo_and_rotated_camera","");return;}
        if(run.request>0&&run.ammoPair&&state.cast()>0&&now-state.castStart()>=state.castDuration()+10)requestCheck(mc,run,state,now);
    }
    private static void tripmineCase(Minecraft mc,Run run,GuardianFeedbackBatchFixture.Snapshot state,long now){
        keys(mc,false,false);mc.options.hideGui=true;
        if(run.request<0){NetworkHandler.sendToServer(new AbilityRequestPacket(1));run.request=now;journal("real_paid_tripmine_request","normal C2S grenade slot1");return;}
        var mine=state.tripmine();if(mine==null)return;
        if(now-run.request>100&&mine.fieldTick()<0){finishCase(mc,"tripmine_paid_release_or_real_wall_attachment_missing",state);return;}
        if(now-run.request>160&&!run.tripmineArmedImage){finishCase(mc,"tripmine_actual_armed_colour_or_useful_inspection_frame_missing",state);return;}
        if(mine.armedTick()>=0&&state.busy()==0&&!run.tripmineViewRequested){run.tripmineViewRequested=true;mc.player.connection.sendCommand("d2feedback tripmine_view");journal("tripmine_inspection_view_requested","same real caster identity");}
        if(run.tripmineArmedImage&&!run.tripmineCrossRequested){run.tripmineCrossRequested=true;run.tripmineCrossTick=now;mc.player.connection.sendCommand("d2feedback tripmine_cross");journal("real_target_crossing_requested","world target moves from outside the actual source volume; no trigger call");}
        if(run.tripmineCrossTick>=0&&now-run.tripmineCrossTick>60&&mine.triggerTick()<0){finishCase(mc,"tripmine_actual_source_query_did_not_trigger_after_physical_target_crossing",state);return;}
        if(run.tripmineBurstTimingInvalid){finishCase(mc,"tripmine_burst_not_once_at_actual_damage_event",state);return;}
        if(mine.detonationTick()>=0&&now-mine.detonationTick()>32&&(!run.tripmineBurstTimingObserved||!run.tripmineBurstImage||!run.tripmineLive.containsAll(TRIPMINE_BASE_PARTICLES)||!run.tripmineRasters.containsAll(TRIPMINE_BASE_MATERIALS))){
            finishCase(mc,"tripmine_required_base_records_or_actual_raster_submission_missing",state);return;
        }
        if(mine.detonationTick()>=0&&run.tripmineQuiet>=0&&now-run.tripmineQuiet>=20){
            if(!run.tripmineReleased||!run.tripmineDetonated||!run.tripmineBurstTimingObserved||!run.tripmineArmedImage||!run.tripmineBurstImage||!"source_tail_retired".equals(run.tripmineRetirement)){
                finishCase(mc,"tripmine_release_color_burst_or_natural_client_cleanup_evidence_missing",state);return;
            }
            requestCheck(mc,run,state,now);
        }
    }
    private static void rotate(Minecraft mc,float yaw,float pitch){
        mc.player.setYRot(yaw);mc.player.yRotO=yaw;mc.player.setXRot(pitch);mc.player.xRotO=pitch;
        mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Rot(yaw,pitch,mc.player.onGround()));
    }
    private static void walkToCarrier(Minecraft mc,GuardianFeedbackBatchFixture.Snapshot state){
        if(state.carriers().isEmpty()){keys(mc,false,false);return;}
        var carrier=state.carriers().getFirst();var delta=new Vec3(carrier.x(),carrier.y(),carrier.z()).subtract(mc.player.position());
        rotate(mc,(float)Math.toDegrees(Math.atan2(-delta.x,delta.z)),0);keys(mc,false,delta.horizontalDistance()>.2);
    }
    private static void requestCheck(Minecraft mc,Run run,GuardianFeedbackBatchFixture.Snapshot state,long now){
        if(run.checkRequest<0){
            if(run.spec.id().startsWith("knife_")&&run.finiteHeldFrames<1){finishCase(mc,"no_current_frame_native_FP_held_submission",state);return;}
            run.checkRequest=now;mc.player.connection.sendCommand("d2feedback check");journal("server_checks_requested","");return;
        }
        if(state.checked()){
            if(!NativeSolarSixFxClientObserver.enabled()||!wellCase(run.spec.id()))finishCase(mc,null,state);
        }else if(now-run.checkRequest>40)finishCase(mc,"server_check_ack_timeout",state);
    }
    private static void keys(Minecraft mc,boolean jump,boolean forward){
        mc.options.keyJump.setDown(jump);mc.options.keyUp.setDown(forward);mc.options.keyDown.setDown(false);mc.options.keyLeft.setDown(false);mc.options.keyRight.setDown(false);
        mc.options.keyShift.setDown(false);mc.options.keySprint.setDown(false);mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);
    }
    @SubscribeEvent public static void performanceFrameBegin(RenderFrameEvent.Pre event){
        if(ENABLED&&!done&&initialized&&projectileStarted)GuardianProjectileFeedbackSegment.frameBegin(Minecraft.getInstance());
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post event){if(!ENABLED||done)return;
        if(RECIPIENT){peerFrame(Minecraft.getInstance());return;}
        if(!initialized)return;
        var mc=Minecraft.getInstance();if(mc.player==null||mc.level==null)return;
        long actualFrame=GuardianPoseSockets.frame();
        if(!warmupComplete){if(actualWorldFrame==actualFrame&&warmupLastFrame!=actualFrame){warmupLastFrame=actualFrame;warmupFrames++;}return;}
        if(projectileStarted){GuardianProjectileFeedbackSegment.frame(mc);return;}
        if(thermalStarted){GuardianThermalHudFeedbackSegment.frame(mc);return;}
        if(motionStarted){GuardianMotionFeedbackSegment.frame(mc);return;}
        if(current==null||current.ready<0||cleanupTick>=0)return;var run=current;
        try{
            long frame=GuardianPoseSockets.frame();if(frame==run.lastFrame)return;run.lastFrame=frame;run.renderedFrames++;
            NativeSolarSixFxClientObserver.frame();
            if(run.client.size()<500){var row=new JsonObject();row.addProperty("frame",frame);row.addProperty("tick",mc.level.getGameTime());row.addProperty("camera",mc.options.getCameraType().name());
                row.addProperty("visible_action",GuardianActionClient.actionKind(mc.player));row.addProperty("visible_cast",GuardianActionClient.actionInstance(mc.player));
                var air=GuardianActionClient.airMovementMotion(mc.player);row.addProperty("air_action",air==null?0:air.definition().action());row.addProperty("air_start",air==null?-1:air.start());
                row.addProperty("y",mc.player.getY());row.addProperty("vy",mc.player.getDeltaMovement().y);row.addProperty("grounded",mc.player.onGround());run.client.add(row);
            }
            if(HunterBlinkBodyFeedback.handles(run.spec.id()))return;
            boolean captured=false;
            var sourceFrame=observeStatic("NativeSolarFrameReceipt","latest");
            if(sourceFrame!=null&&((Number)observe(sourceFrame,"serial")).longValue()!=run.lastSourceFrame&&((Number)observe(sourceFrame,"gameTick")).longValue()>=run.ready){
                run.lastSourceFrame=((Number)observe(sourceFrame,"serial")).longValue();
                if(run.sourceFrames.size()<30&&((List<?>)observe(sourceFrame,"casts")).stream().anyMatch(c->((Number)observe(c,"owner")).intValue()==mc.player.getId()))run.sourceFrames.add(GSON.toJsonTree(sourceFrame));
            }
            for(var draw:(List<?>)observeStatic("NativeSkillHeldSourceCapture","diagnosticDraws")){
                var held=observe(draw,"held");
                if(((Number)observe(held,"frame")).longValue()!=frame||((Number)observe(held,"ownerId")).intValue()!=mc.player.getId()||((Number)observe(held,"inventoryHash")).longValue()!=run.spec.hash()||observe(held,"view")!=NativeSkillMeshAssets.View.FP)continue;
                var projection=(Matrix4f)observe(held,"projection");
                if(!projection.isFinite()||!((Matrix4f)observe(held,"worldView")).isFinite()||!((Matrix4f)observe(held,"heldLocalBlocksToWorldRelative")).isFinite())throw new IllegalStateException("Nonfinite actual FP held transform");
                if(run.spec.id().equals("hunter_jump_during_cast")&&((Number)observe(draw,"submittedPasses")).intValue()>0
                    &&NativeHunterAirActionClient.kind(mc.player)==GuardianActionPacket.HUNTER_JUMP
                    &&((Number)observe(held,"cast")).longValue()==GuardianActionClient.actionInstance(mc.player))run.hunterHeldOverlap++;
                run.finiteHeldFrames++;if(run.held.size()<30){var row=new JsonObject();row.addProperty("frame",frame);row.addProperty("cast",(Number)observe(held,"cast"));row.addProperty("action",(Number)observe(held,"actionKind"));row.addProperty("source_time",(Number)observe(held,"sourceTime"));row.addProperty("passes",(Number)observe(draw,"submittedPasses"));row.addProperty("transparent",(Boolean)observe(draw,"transparent"));row.add("projection",GSON.toJsonTree(projection.get(new float[16])));run.held.add(row);}
                captured=true;
            }
            if(run.spec.id().startsWith("knife_")&&captured&&run.screenshots.isEmpty())saveFrame(mc,run,"FP_held_actual_cast");
            if(run.spec.id().equals("ammo_world"))observeAmmo(mc,run,frame);
            if(run.spec.id().equals("paid_tripmine"))observeTripmine(mc,run,frame);
            if(isPvp(run.spec.id()))observePvp(mc,run.pvp,GuardianFeedbackBatchFixture.snapshot(),frame,false);
            if(run.renderedFrames%30==0)writeProgress(false);
        }catch(Throwable error){fatal(mc,error);}
    }
    private static final Set<String> TRIPMINE_BASE_PARTICLES=Set.of("80C44B5C","80C44B5E","80C44B63");
    private static final Set<String> TRIPMINE_BASE_MATERIALS=Set.of("80C44B59","80C44B5D","80C44B62");
    private static void observeTripmine(Minecraft mc,Run run,long frame)throws IOException{
        var state=GuardianFeedbackBatchFixture.snapshot();if(state==null||!state.scenario().equals(run.spec.id())||state.cast()<=0)return;
        Object cast=null;
        for(var value:(List<?>)observeStatic("NativeTripmineGrenadePresentation","diagnosticCasts")){
            Object id=field(value,"id");if(((Number)observe(id,"owner")).intValue()==mc.player.getId()&&((Number)observe(id,"cast")).longValue()==state.cast()){cast=value;run.tripmineIdentity=id;break;}
        }
        if(cast==null){
            if(run.tripmineTracked&&state.tripmine()!=null&&state.tripmine().naturalStopTick()>=0){
                if(run.tripmineQuiet<0){run.tripmineQuiet=mc.level.getGameTime();journal("tripmine_actual_client_cast_retired","");}
                try{var type=Class.forName("com.atlanticpho.destiny2mod.client.render.NativeTripmineGrenadePresentation",false,NativeSolarMcRenderer.class.getClassLoader());run.tripmineRetirement=(String)((Map<?,?>)field(type,"RETIRED")).get(run.tripmineIdentity);}
                catch(ClassNotFoundException error){throw new IllegalStateException(error);}
            }return;
        }
        run.tripmineTracked=true;run.tripmineReleased|=field(cast,"release")!=null;run.tripmineDetonated|=field(cast,"detonation")!=null;
        var mine=state.tripmine();var detonation=(TripmineGrenadeLifecyclePacket)field(cast,"detonation");
        var burstPhases=((List<?>)field(cast,"phases")).stream().filter(p->((Number)field(p,"scope")).intValue()==3).toList();
        boolean damagePhase=false;
        if(!burstPhases.isEmpty()){
            boolean exact=burstPhases.size()==1&&detonation!=null&&((Number)field(burstPhases.getFirst(),"sequence")).intValue()==0x80C44B68
                &&Math.abs(((Number)field(burstPhases.getFirst(),"born")).doubleValue()-detonation.serverTick()/20.0)<=1e-7;
            if(!exact||mine!=null&&mine.detonationTick()>=0&&detonation!=null&&detonation.serverTick()!=mine.detonationTick()
                ||mine!=null&&mine.damageTick()>=0&&detonation!=null&&detonation.serverTick()!=mine.damageTick())run.tripmineBurstTimingInvalid=true;
            damagePhase=exact&&mine!=null&&mine.detonationTick()>=0&&detonation.serverTick()==mine.detonationTick()&&detonation.serverTick()==mine.damageTick();
            run.tripmineBurstTimingObserved|=damagePhase;
        }
        var sourceFrame=observeStatic("NativeSolarFrameReceipt","latest");if(sourceFrame==null||((Number)observe(sourceFrame,"gameTick")).longValue()!=mc.level.getGameTime())return;
        long serial=((Number)observe(sourceFrame,"serial")).longValue();if(serial==run.tripmineSourceSerial)return;
        Object receipt=null;for(var r:(List<?>)observe(NativeSolarMcRenderer.class,"particleReceipts"))if(observe(r,"cast").equals(run.tripmineIdentity)&&((Number)observe(r,"frameSerial")).longValue()==serial){receipt=r;break;}
        if(receipt==null)return;
        run.tripmineSourceSerial=serial;
        var row=new JsonObject();row.addProperty("pose_frame",frame);row.addProperty("completed_source_frame",serial);row.addProperty("tick",mc.level.getGameTime());row.add("particle_receipt",GSON.toJsonTree(receipt));
        long damageAge=detonation==null?-1:mc.level.getGameTime()-detonation.serverTick();
        boolean damageWindow=damagePhase&&!run.tripmineBurstTimingInvalid&&damageAge>=0&&damageAge<=32;
        row.addProperty("detonation_tick",detonation==null?-1:detonation.serverTick());row.addProperty("detonation_age_ticks",damageAge);
        row.addProperty("actual_damage_tick",mine==null?-1:mine.damageTick());
        row.addProperty("burst_scope_count",burstPhases.size());row.addProperty("burst_born_at_actual_damage_event",damagePhase);row.addProperty("counted_damage_source_frame",damageWindow);
        if(!burstPhases.isEmpty())row.addProperty("burst_born_source_seconds",((Number)field(burstPhases.getFirst(),"born")).doubleValue());
        if(damageWindow)run.tripmineDamageSourceFrames++;
        var recordCounts=tripmineRecordCounts(cast,run.tripmineIdentity);row.add("actual_live_source_records",recordCounts);
        var damageRecordTags=new LinkedHashSet<String>();
        for(var value:recordCounts){var record=value.getAsJsonObject();if(damageWindow&&record.get("scope").getAsInt()==3&&record.get("sequence").getAsString().equals("80C44B68")
            &&Math.abs(record.get("phase_born_source_seconds").getAsDouble()-detonation.serverTick()/20.0)<=1e-7&&record.get("records").getAsInt()>0)damageRecordTags.add(record.get("particle").getAsString());}
        var actualLive=(List<?>)observe(receipt,"cpuTags");if(damageWindow)for(var tag:actualLive)if(damageRecordTags.contains(tag.toString()))run.tripmineLive.add(tag.toString());
        var ownRasterTags=(List<?>)observe(receipt,"rasterTags");
        var actualDrawn=new LinkedHashSet<String>();var actualCommands=new JsonArray();
        for(var submission:(List<?>)observe(sourceFrame,"submissions"))if(observe(submission,"stage").equals("Raster")&&((Number)observe(submission,"commands")).longValue()>0&&((Number)observe(submission,"elements")).longValue()>0){
            String tag=observe(submission,"material").toString();if(TRIPMINE_BASE_MATERIALS.contains(tag)&&ownRasterTags.contains(tag)){actualDrawn.add(tag);if(damageWindow)run.tripmineRasters.add(tag);actualCommands.add(GSON.toJsonTree(submission));}
        }
        row.add("actual_base_material_commands",actualCommands);row.addProperty("source_pass",7);row.addProperty("submitted_commands_are_not_pixel_acceptance",true);
        var warning=((List<?>)field(cast,"phases")).stream().filter(p->((Number)field(p,"scope")).intValue()==4).findFirst().orElse(null);
        if(warning!=null){row.addProperty("actual_DC44_owner_identity",scalar(warning,0xDC44E70B));row.addProperty("actual_E729_relation",scalar(warning,0xE729F6E8));}
        var trigger=(TripmineGrenadeLifecyclePacket)field(cast,"trigger");long age=trigger==null?-1:mc.level.getGameTime()-trigger.serverTick();row.addProperty("trigger_age_ticks",age);
        if(run.tripmine.size()<160)run.tripmine.add(row);
        if(!run.tripmineArmedImage&&run.tripmineViewReady&&mc.level.getGameTime()-run.tripmineViewTick>=2&&warning!=null&&trigger==null&&mine!=null&&mc.level.getGameTime()-mine.armedTick()>=12
            &&actualLive.contains("80C44B74")&&scalar(warning,0xDC44E70B)==1f&&scalar(warning,0xE729F6E8)==1f){
            saveFrame(mc,run,"armed_authored_own_color");run.tripmineArmedImage=true;journal("tripmine_armed_actual_source_frame_captured","original color AST; actual owner1/relation1; pixel review pending");
        }
        if(!run.tripmineBurstImage&&damageWindow&&damageAge>=2&&damageAge<=12&&damageRecordTags.containsAll(TRIPMINE_BASE_PARTICLES)&&actualLive.containsAll(TRIPMINE_BASE_PARTICLES)&&actualDrawn.containsAll(TRIPMINE_BASE_MATERIALS)){
            saveFrame(mc,run,"damage_event_three_original_layers");run.tripmineBurstImage=true;journal("tripmine_damage_event_three_base_source_draws_captured","same actual detonation tick; own CPU records/raster tags and native material commands; pixel review pending");
        }
    }
    private static JsonArray tripmineRecordCounts(Object cast,Object id){
        var result=new JsonArray();Object session=field(NativeSolarMcRenderer.class,"session");if(session==null)return result;
        Object collector=field(session,"particles"),castState=((Map<?,?>)field(collector,"casts")).get(id);if(castState==null)return result;
        var effects=(Map<?,?>)field(field(castState,"records"),"effects");
        for(var entry:((Map<?,?>)field(field(cast,"batch"),"entries")).values()){
            String tag=observe(field(entry,"source"),"tag").toString();if(!TRIPMINE_BASE_PARTICLES.contains(tag))continue;
            Object effect=field(entry,"effect"),records=effects.get(effect);int count=0;
            if(records!=null)for(var group:(List<?>)field(records,"groups"))count+=((List<?>)field(group,"records")).size();
            Object phase=field(field(entry,"owner"),"phase");
            var row=new JsonObject();row.addProperty("particle",tag);row.addProperty("records",count);row.addProperty("initial_birth_pending",(Boolean)field(entry,"initialBirthPending"));
            row.addProperty("sequence",String.format("%08X",((Number)field(phase,"sequence")).intValue()));row.addProperty("scope",((Number)field(phase,"scope")).intValue());row.addProperty("phase_born_source_seconds",((Number)field(phase,"born")).doubleValue());result.add(row);
        }return result;
    }
    private static void observeAmmo(Minecraft mc,Run run,long frame)throws IOException{
        var state=GuardianFeedbackBatchFixture.snapshot();if(state==null||!state.scenario().equals(run.spec.id())||state.ammoIds().size()!=2)return;
        if(actualWorldFrame!=frame||actualWorldView==null||actualWorldProjection==null||actualCameraOrigin==null)return;
        var row=new JsonObject();row.addProperty("frame",frame);row.addProperty("tick",mc.level.getGameTime());row.addProperty("yaw",mc.gameRenderer.getMainCamera().getYRot());
        row.addProperty("action",GuardianActionClient.actionKind(mc.player));row.addProperty("camera_origin",mc.gameRenderer.getMainCamera().getPosition().toString());
        var bricks=new JsonArray();
        for(int id:state.ammoIds()){
            var entity=mc.level.getEntity(id);if(!(entity instanceof AmmoPickupEntity))return;
            var point=entity.getPosition(mc.getTimer().getGameTimeDeltaPartialTick(false));var relative=point.subtract(actualCameraOrigin);
            var clip=new Vector4f((float)relative.x,(float)relative.y,(float)relative.z,1).mul(actualWorldView).mul(actualWorldProjection);
            var brick=new JsonObject();brick.addProperty("entity",id);brick.addProperty("world",point.toString());brick.addProperty("clip_x",clip.x);brick.addProperty("clip_y",clip.y);brick.addProperty("clip_w",clip.w);bricks.add(brick);
        }
        row.add("real_world_bricks",bricks);if(run.ammo.size()<90)run.ammo.add(row);
        long age=mc.level.getGameTime()-run.ready;
        if(!run.ammoBaseline&&age>=33&&Math.abs(mc.gameRenderer.getMainCamera().getYRot())<.01){saveFrame(mc,run,"ammo_world_camera_A");run.ammoBaseline=true;journal("ammo_baseline_actual_frame","");}
        else if(run.ammoBaseline&&!run.ammoPair&&age>=44&&GuardianActionClient.actionKind(mc.player)>0&&Math.abs(mc.gameRenderer.getMainCamera().getYRot()-18)<.1){saveFrame(mc,run,"ammo_world_camera_B_rotated_skill");run.ammoPair=true;journal("ammo_rotated_actual_frame_pair","");}
    }
    private static void saveFrame(Minecraft mc,Run run,String label)throws IOException{
        if(NativeSolarSixFxClientObserver.enabled())return;
        // This explicit follow-up subset needs exactly two Tripmine phase
        // frames. Prior knife/ammo PNGs remain attached to r2, never recaptured.
        // The motion segment owns its separate bounded six-frame cap.
        if(captureCount>=2)return;
        String name=String.format("%02d_%s_%s_frame_%d.png",index,run.spec.id(),label,GuardianPoseSockets.frame());
        try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(output.resolve(name));}
        captureCount++;run.screenshots.add(name);
    }
    private static void finishCase(Minecraft mc,String failure,GuardianFeedbackBatchFixture.Snapshot state){
        var run=current;if(run==null||cleanupTick>=0)return;
        var warlockSmall=WarlockSmallAbilityFeedback.finish(run.spec.id());
        if(warlockSmall.get("handled").getAsBoolean())for(var item:warlockSmall.getAsJsonArray("failures"))failure=(failure==null?"":failure+"; ")+item.getAsString();
        var hunterBlink=HunterBlinkBodyFeedback.finish(run.spec.id());
        if(hunterBlink.get("handled").getAsBoolean())for(var item:hunterBlink.getAsJsonArray("failures"))failure=(failure==null?"":failure+"; ")+item.getAsString();
        var fxFailures=NativeSolarSixFxClientObserver.finish(run.spec.id());
        if(!fxFailures.isEmpty())failure=(failure==null?"":failure+"; ")+String.join("; ",fxFailures);
        var row=new JsonObject();row.addProperty("case",run.spec.id());row.addProperty("logic_passed",failure==null&&state!=null&&state.checked());
        if(warlockSmall.get("handled").getAsBoolean())row.add("warlock_small_ability",warlockSmall);
        if(hunterBlink.get("handled").getAsBoolean())row.add("hunter_blink_body",hunterBlink);
        row.addProperty("failure",failure);row.addProperty("visual_acceptance",false);row.addProperty("visual_review_required",!hunterCase(run.spec.id())&&!wellCase(run.spec.id())&&!WarlockSmallAbilityFeedback.handles(run.spec.id())&&!HunterBlinkBodyFeedback.handles(run.spec.id()));
        row.addProperty("finite_actual_FP_held_frames",run.finiteHeldFrames);row.addProperty("rendered_frames",run.renderedFrames);
        row.add("server_final",GSON.toJsonTree(state));row.add("server_samples",run.server);row.add("client_samples",run.client);row.add("actual_held_submissions",run.held);row.add("source_frame_submissions",run.sourceFrames);row.add("world_ammo_samples",run.ammo);row.add("screenshots",run.screenshots);
        if(run.spec.id().equals("paid_tripmine")){
            row.add("tripmine_source_observations",run.tripmine);row.add("required_base_particles",GSON.toJsonTree(TRIPMINE_BASE_PARTICLES));row.add("required_base_materials",GSON.toJsonTree(TRIPMINE_BASE_MATERIALS));
            row.addProperty("scope","PAID_WORLD_DAMAGE_EVENT_BASE_BURST_LOCAL_OWNER_COLOUR_AND_CLEANUP");row.addProperty("full_native_tripmine_complete",false);
            row.addProperty("burst_timing_adapter","MC_DETONATION_EVENT_TO_OWN_ORIGINAL_C44B68_ONCE");row.addProperty("burst_born_at_actual_damage_event",run.tripmineBurstTimingObserved);row.addProperty("early_or_duplicate_burst_observed",run.tripmineBurstTimingInvalid);row.addProperty("actual_damage_source_frames",run.tripmineDamageSourceFrames);
            row.addProperty("draw_submission_passed",run.tripmineBurstTimingObserved&&!run.tripmineBurstTimingInvalid&&run.tripmineLive.containsAll(TRIPMINE_BASE_PARTICLES)&&run.tripmineRasters.containsAll(TRIPMINE_BASE_MATERIALS));
            row.addProperty("pixel_review_status",run.tripmineArmedImage&&run.tripmineBurstImage?"CAPTURED_PENDING_REVIEW":"REQUIRED_PHASE_CAPTURE_MISSING");
            row.addProperty("extra_Guardian_9EA_layers","OUT_OF_SCOPE_NOT_REQUIRED_FOR_REPORTED_BASE_EXPLOSION");row.addProperty("client_retirement",run.tripmineRetirement);
        }
        if(isPvp(run.spec.id())){
            row.add("pvp_controller",run.pvp.json());row.add("pvp_recipient",readSession("peer-status.json"));
            row.addProperty("scope","TWO_REAL_LOCAL_CLIENTS_SAME_PAID_C2E137_DAMAGE_SCOPE5_CONSUMERS");
            row.addProperty("source_9EA_initial_bits","00000000 x4; original template retained");
            row.addProperty("source_dynamic_9EA_publisher_recovered",false);row.addProperty("transparent_original_alpha_is_not_a_missing_draw",true);
            pvpCloseRequested=true;publishPvpControl(mc,mc.level.getGameTime());
        }
        if(hunterCase(run.spec.id())){
            row.addProperty("scope","REAL_HUNTER_AIR_REQUEST_AUTHORITY_CAST_RELEASE_AND_CLOCK_LIFECYCLE_NO_VISUAL_RETEST");
            row.addProperty("case_timeout_ticks",caseTimeout(run.spec.id()));row.addProperty("screenshots_required",0);
            row.add("hunter_actual_client_observations",run.hunter);row.add("hunter_actual_client_air_instances",GSON.toJsonTree(run.hunterClientInstances));
            row.add("hunter_actual_FP_recovery_instances",GSON.toJsonTree(run.hunterRecoveryInstances));
            row.add("hunter_actual_server_natural_stop_instances",GSON.toJsonTree(run.hunterNaturalStopInstances));
            row.addProperty("client_same_cast_during_air_jump_samples",run.hunterClientOverlap);row.addProperty("actual_FP_held_submissions_during_air_jump",run.hunterHeldOverlap);
            row.addProperty("actual_client_air_samples",run.hunterClientAirSamples);row.addProperty("client_original_cast_replaced",run.hunterClientReplacedCast);
            if(Double.isFinite(run.hunterMaximumClientVy))row.addProperty("actual_high_jump_maximum_client_vy",run.hunterMaximumClientVy);
            if(Double.isFinite(run.hunterFirstAirY)&&Double.isFinite(run.hunterMaximumAirY))row.addProperty("actual_height_gain_after_independent_jump",run.hunterMaximumAirY-run.hunterFirstAirY);
            row.addProperty("client_air_clock_restarted",run.hunterClientRestarted);row.addProperty("client_server_air_parameters_differ",run.hunterClientAuthorityMismatch);
            row.addProperty("observer_invokes_receive_sample_or_movement",false);
            if(run.spec.id().equals("hunter_jump_during_cast"))row.addProperty("weighted_release_expected_ticks",NativeMeleeGameplay.profile(run.spec.hash()).releaseTick());
            else{row.addProperty("blink_original_release_ticks",HunterActionRules.BLINK_RELEASE);row.addProperty("blink_original_body_ticks",HunterActionRules.BLINK_TICKS);
                row.addProperty("blink_original_FP_recovery_ticks",HunterActionRules.BLINK_FP_TICKS);row.addProperty("blink_MC_cooldown_ticks",HunterActionRules.BLINK_COOLDOWN);
                row.addProperty("blink_natural_completion_marker","SAME_INSTANCE_START_AND_ACCEPTED_14_TICK_DURATION; CANCEL_STOP_DURATION_ZERO");
                row.addProperty("blink_release_witness","ACTUAL_VANILLA_AWAITING_TELEPORT_REQUEST_AT_6; SERVER_POSITION_AFTER_REAL_CLIENT_ACK_RECORDED_SEPARATELY");}
        }
        if(wellCase(run.spec.id())){
            row.addProperty("scope","REAL_PAID_WARLOCK_WELL_HIGH_AIR_PHYSICAL_LANDING_AND_CANCEL_LOADOUT_LIFECYCLE");
            row.addProperty("case_timeout_ticks",240);row.addProperty("screenshots_required",0);
            row.addProperty("request_tick",run.request);row.addProperty("interruption_request_tick",run.wellInterruptRequest);
            row.addProperty("paid_request_uses_normal_slot3",true);row.addProperty("observer_calls_defer_release_land_or_writes_grounded",false);
            row.addProperty("prepared_survival_policy","precast fixture invulnerability; no post-cast health/position/grounded writes");
            row.addProperty("paid_post_tick_charge_includes_actual_normal_recharge",true);
            row.addProperty("healing_witness","actual SourceHealing owner/target context at LivingHealEvent plus later real HP increase; natural regeneration disabled before cast");
            row.addProperty("field_birth_contact_policy","same paid cast; actual first field observed at its real start with feet contact");
            row.addProperty("later_heal_admission_policy","same actually landed live field identity and source time; current caster feet contact recorded but not required");
            row.addProperty("source_heal_events_retained_before_failure",true);
            var phases=new JsonObject();var well=state==null?null:state.well();
            phases.addProperty("paid_above_six_blocks",well!=null&&well.paidTick()>=0?"EXECUTED":"NOT_EXECUTED");
            phases.addProperty("actual_release_landing_wait",well!=null&&well.pendingFirstTick()>=0?"EXECUTED":"NOT_EXECUTED");
            phases.addProperty("actual_feet_contact",well!=null&&well.contactTick()>=0?"EXECUTED":"NOT_EXECUTED");
            if(run.spec.id().equals("well_high_air_landing")){
                phases.addProperty("actual_field_creation",well!=null&&well.firstField()!=null?"EXECUTED":"NOT_EXECUTED");
                phases.addProperty("source_heal_calls",well!=null&&!well.sourceHeals().isEmpty()?"EXECUTED":"NOT_EXECUTED");
                long observed=well==null||well.firstField()==null||state==null?-1:state.tick()-well.firstField().start();
                row.addProperty("post_field_server_observation_ticks",observed);
                row.addProperty("minimum_post_field_server_ticks",25);
                row.add("required_initial_pulse_offsets_ticks",GSON.toJsonTree(List.of(0,10,20)));
                row.addProperty("later_source_pulse_interval_ticks",10);
                var offsets=new JsonArray();if(well!=null&&well.firstField()!=null)
                    for(var heal:well.sourceHeals())offsets.add(heal.tick()-well.firstField().start());
                row.add("actual_source_pulse_offsets_ticks",offsets);
                phases.addProperty("twenty_five_server_tick_cadence_window",observed>=25?"EXECUTED":"NOT_EXECUTED");
            }else{
                phases.addProperty("requested_cancel_or_loadout",run.wellInterruptRequest>=0?"EXECUTED":"NOT_EXECUTED");
                phases.addProperty("actual_pending_interruption",well!=null&&well.interruptedTick()>=0?"EXECUTED":"NOT_EXECUTED");
                phases.addProperty("forty_live_grounded_ticks",well!=null&&well.alive()&&well.liveGroundedTicks()>=40?"EXECUTED":"NOT_EXECUTED");
            }
            row.add("phase_execution",phases);row.add("well_actual_source_objects",GSON.toJsonTree(well));
        }
        RESULTS.add(row);keys(mc,false,false);IClientPlayerGunOperator.fromLocalPlayer(mc.player).aim(false);
        mc.player.connection.sendCommand("d2feedback cleanup");run.cleanupSent=true;cleanupTick=mc.level.getGameTime();index++;
        journal(failure==null?"case_logic_passed_visual_review_pending":"case_failed",failure==null?run.spec.id():failure);writeProgress(false);
    }
    private static void journal(String event,String detail){
        var row=new JsonObject();var mc=Minecraft.getInstance();row.addProperty("event",event);row.addProperty("detail",detail);
        row.addProperty("case",current==null?"":current.spec.id());row.addProperty("tick",mc.level==null?-1:mc.level.getGameTime());EVENTS.add(row);
        writeProgress(false);
    }
    private static void writeProgress(boolean complete){
        if(output==null)return;
        var root=new JsonObject();root.addProperty("schema",1);root.addProperty("frozen_candidate_sha256",candidate);root.addProperty("complete",complete);
        boolean twoClients=CURRENT_CASES.stream().anyMatch(c->isPvp(c.id()));
        root.addProperty("single_client_launch",!twoClients);root.addProperty("same_frozen_package",true);
        var actualLobby=GuardianFeedbackBatchFixture.pvpLobby();
        root.addProperty("declared_local_player_roles",twoClients?2:1);
        root.addProperty("actual_local_player_roles",mcPlayerRoles(twoClients,actualLobby));
        root.addProperty("same_shader_environment_only",true);root.addProperty("visual_acceptance",false);
        var mc=Minecraft.getInstance();root.addProperty("framebuffer_width",mc.getWindow().getWidth());root.addProperty("framebuffer_height",mc.getWindow().getHeight());root.addProperty("maximum_heap_bytes",Runtime.getRuntime().maxMemory());root.addProperty("iris_loaded",net.neoforged.fml.ModList.get().isLoaded("iris"));
        var motionReceipt=motionStarted?GuardianMotionFeedbackSegment.receipt():null;
        var projectileReceipt=projectileStarted?GuardianProjectileFeedbackSegment.receipt():null;
        var thermalReceipt=thermalStarted?GuardianThermalHudFeedbackSegment.receipt():null;
        int completedMotion=motionReceipt!=null&&motionReceipt.has("completed_cases")?motionReceipt.get("completed_cases").getAsInt():0;
        int completedProjectile=projectileReceipt!=null?projectileReceipt.get("completed_cases").getAsInt():0;
        int completedThermal=thermalReceipt!=null?thermalReceipt.get("completed_cases").getAsInt():0;
        root.addProperty("current_case",current==null?projectileStarted?"projectile_performance_segment":thermalStarted?"thermal_hud_reload_segment":motionStarted?"motion_weapon_segment":"":current.spec.id());
        root.addProperty("completed_cases",RESULTS.size()+completedMotion+completedProjectile+completedThermal);root.addProperty("required_cases",CURRENT_CASES.size()+selectedCount("motion")+selectedCount("projectile")+selectedCount("thermal"));
        root.addProperty("base_completed_cases",RESULTS.size());root.addProperty("base_required_cases",CURRENT_CASES.size());
        root.add("base_required_case_names",GSON.toJsonTree(CURRENT_CASES.stream().map(GuardianFeedbackBatchFixture.Case::id).toList()));
        root.add("motion_required_case_names",selectedNames("motion"));
        root.add("projectile_performance_required_case_names",selectedNames("projectile"));
        root.add("thermal_hud_required_case_names",selectedNames("thermal"));
        root.addProperty("all_logic_passed",complete&&motionComplete&&thermalComplete&&projectileComplete&&!GuardianMotionFeedbackSegment.failed()&&!GuardianThermalHudFeedbackSegment.failed()&&!GuardianProjectileFeedbackSegment.failed()&&RESULTS.size()==CURRENT_CASES.size()&&RESULTS.asList().stream().allMatch(v->v.getAsJsonObject().get("logic_passed").getAsBoolean()));
        root.add("frozen_plan",frozenPlan);root.addProperty("frozen_plan_sha256",frozenPlanSha);root.add("base_selection_ledger",selectionLedger("base",GuardianFeedbackBatchFixture.CASES.stream().map(GuardianFeedbackBatchFixture.Case::id).toList()));
        root.add("referenced_prior_evidence",priorEvidence);root.addProperty("current_base_case_timeout_ticks",CASE_TIMEOUT_TICKS);root.addProperty("declared_batch_watchdog_ticks",BATCH_TICK_BUDGET);
        root.addProperty("shared_warmup_complete",warmupComplete);root.addProperty("shared_warmup_world_frames",warmupFrames);root.addProperty("shared_warmup_minimum_ticks",200);root.addProperty("shared_warmup_minimum_frames",360);root.addProperty("shared_warmup_wall_watchdog_seconds",60);
        if(motionReceipt!=null)root.add("motion_weapon_segment",motionReceipt);
        if(projectileReceipt!=null)root.add("projectile_performance_segment",projectileReceipt);
        if(thermalReceipt!=null)root.add("thermal_hud_reload_segment",thermalReceipt);
        root.add("cases",RESULTS);root.add("events",EVENTS);
        try{Path pending=output.resolve("receipt.pending.json");Files.writeString(pending,GSON.toJson(root));Files.move(pending,output.resolve("receipt.json"),StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}
        catch(IOException error){throw new IllegalStateException("Cannot persist batch evidence",error);}
    }
    private static void releaseSegment(Runnable release,Throwable failure){
        try{release.run();}catch(Throwable cleanup){if(cleanup!=failure)failure.addSuppressed(cleanup);}
    }
    private static void fatal(Minecraft mc,Throwable error){
        done=true;
        try{
            releaseSegment(()->keys(mc,false,false),error);
            if(pvpLobbyStarted){pvpCloseRequested=true;releaseSegment(()->publishPvpControl(mc,mc.level==null?-1:mc.level.getGameTime()),error);}
            if(motionStarted)releaseSegment(()->GuardianMotionFeedbackSegment.cleanup(mc),error);
            if(projectileStarted)releaseSegment(()->GuardianProjectileFeedbackSegment.cleanup(mc),error);
            if(thermalStarted)releaseSegment(()->GuardianThermalHudFeedbackSegment.cleanup(mc),error);
            if(output!=null){var row=new JsonObject();row.addProperty("event","FATAL");row.addProperty("case",current==null?"":current.spec.id());row.addProperty("error",error.toString());EVENTS.add(row);releaseSegment(()->writeProgress(false),error);}
        }finally{mc.stop();}
        throw new IllegalStateException("Integrated feedback batch stopped",error);
    }

    private static int mcPlayerRoles(boolean twoClients,GuardianFeedbackBatchFixture.PvpLobby lobby){
        int actual=Minecraft.getInstance().player==null?0:1;
        return actual==1&&twoClients&&lobby!=null&&lobby.realRemoteConnection()?2:actual;
    }
    private static final class PvpWitness {
        boolean packet,scope5,scope6,zero,body,particleA,retired;
        boolean work4Allocated,work4ProgramVerified,work4GpuType,work4ZeroQualified;
        boolean work4GpuBirth,work4GpuUpdate,work4GpuPrepare,work4Raster;
        int frames,work4ReceiptFrames;long last=-1,cast=-1,lastWork4Receipt=-1;String failure;
        final JsonArray samples=new JsonArray(),work4Samples=new JsonArray();
        boolean work4Satisfied(){return work4Allocated&&work4ProgramVerified&&work4GpuType&&work4ZeroQualified
            &&work4ReceiptFrames>0&&!work4GpuBirth&&!work4GpuUpdate&&!work4GpuPrepare&&!work4Raster;}
        boolean passed(){return packet&&scope5&&zero&&body&&particleA&&work4Satisfied()&&retired&&failure==null;}
        JsonObject json(){var r=new JsonObject();r.addProperty("accepted_real_damage_packet",packet);r.addProperty("scope5_admitted",scope5);r.addProperty("scope6_separate",scope6);
            r.addProperty("own_retained_9EA_four_lanes_zero",zero);r.addProperty("actual_body_material_draw",body);r.addProperty("actual_work1_cpu",particleA);
            var work4=new JsonObject();work4.addProperty("actual_allocated_entry",work4Allocated);work4.addProperty("own_program_verified",work4ProgramVerified);
            work4.addProperty("actual_gpu_birth_type",work4GpuType);work4.addProperty("actual_source_zero_emission_qualified",work4ZeroQualified);
            work4.addProperty("actual_collector_receipt_frames",work4ReceiptFrames);work4.addProperty("actual_gpu_birth_submission",work4GpuBirth);
            work4.addProperty("actual_gpu_update_submission",work4GpuUpdate);work4.addProperty("actual_gpu_prepare_submission",work4GpuPrepare);work4.addProperty("actual_raster_submission",work4Raster);
            work4.addProperty("status",work4Satisfied()?"NOT_EXECUTED_ORIGINAL_ZERO_EMISSION":"REQUIRED_CONDITION_OR_ACTUAL_CONSUMER_UNOBSERVED");
            work4.addProperty("positive_9EA_gpu_birth_verified",false);work4.add("actual_stored_samples",work4Samples);r.add("work4_gpu_birth",work4);
            r.addProperty("scope5_actual_stopped_or_retired",retired);r.addProperty("frames",frames);r.addProperty("cast",cast);r.addProperty("logic_passed",passed());r.addProperty("failure",failure);
            r.addProperty("pixel_acceptance",false);r.addProperty("dynamic_9EA_publisher","NOT_RECOVERED_NO_FORCED_VALUE");r.addProperty("alpha_policy","ORIGINAL_ZERO_RETAINED_NOT_FORCED_VISIBLE");r.add("actual_samples",samples);return r;}
    }
    private static boolean pvpLobbyStarted,pvpCloseRequested,peerConnectRequested,peerPrepared,peerDone;
    private static long pvpLobbyNanos,peerStartNanos,peerJoinedTick=-1,peerLastWrite=-1,peerLastTick=-1;
    private static int peerWorldFrames,peerForwardTicks,peerRouteStableTicks;private static boolean peerRouteReady;
    private static GuardianFeedbackBatchFixture.Snapshot peerServerState;
    private static final PvpWitness peerWitness=new PvpWitness();
    private static Path pvpSession(){
        var path=Path.of(System.getProperty("destiny2mod.guardianFeedbackPvpSession","")).toAbsolutePath().normalize();
        if(!path.startsWith(Path.of("E:/destiny2mod-workspace/validation/runs").toAbsolutePath().normalize()))throw new IllegalStateException("Explicit isolated PVP session required");
        java.util.UUID.fromString(System.getProperty("destiny2mod.guardianFeedbackPvpSessionId",""));return path;
    }
    private static String sessionId(){return System.getProperty("destiny2mod.guardianFeedbackPvpSessionId","");}
    private static long sessionWriteContention;
    private static JsonObject sessionRow(){var r=new JsonObject();r.addProperty("session_id",sessionId());r.addProperty("candidate_sha256",candidate);return r;}
    private static void writeSession(String name,JsonObject row){
        row.addProperty("session_id",sessionId());row.addProperty("candidate_sha256",candidate);
        try{var dir=pvpSession();Files.createDirectories(dir);var tmp=dir.resolve(name+".pending");
            // Windows can deny replacement while the other JVM finishes its
            // brief read. Keep the last complete record and retry this same
            // atomic publication; never expose a partially written payload.
            for(int attempt=0;;attempt++)try{
                row.addProperty("recorder_access_denied_retries",sessionWriteContention);
                Files.writeString(tmp,GSON.toJson(row));
                Files.move(tmp,dir.resolve(name),StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);break;
            }catch(java.nio.file.AccessDeniedException sharing){
                sessionWriteContention++;if(attempt>=5)throw sharing;
                try{Thread.sleep(2L<<attempt);}catch(InterruptedException interrupted){
                    Thread.currentThread().interrupt();throw new IOException("PVP record publication interrupted",interrupted);}
            }
        }
        catch(IOException error){throw new IllegalStateException("Cannot publish bounded local PVP evidence",error);}
    }
    private static JsonObject readSession(String name){
        var p=pvpSession().resolve(name);if(!Files.isRegularFile(p))return new JsonObject();
        try{var r=GSON.fromJson(Files.readString(p),JsonObject.class);
            if(!sessionId().equals(r.get("session_id").getAsString())||!candidate.equals(r.get("candidate_sha256").getAsString()))throw new IllegalStateException("PVP session/candidate differs: "+name);return r;}
        catch(IOException error){throw new IllegalStateException("Cannot read local PVP evidence",error);}
    }
    private static void beginPvpLobby(Minecraft mc){
        pvpSession();if(Integer.getInteger("destiny2mod.guardianFeedbackPvpPort",0)<1024)throw new IllegalStateException("Explicit loopback port required");
        pvpLobbyStarted=true;pvpLobbyNanos=System.nanoTime();mc.player.connection.sendCommand("d2feedback pvp_open");
    }
    private static void publishPvpControl(Minecraft mc,long now){
        var lobby=GuardianFeedbackBatchFixture.pvpLobby();if(lobby==null){if(System.nanoTime()-pvpLobbyNanos>10_000_000_000L)throw new IllegalStateException("Actual loopback listener ready acknowledgement missing");return;}
        if(lobby.failure()!=null)throw new IllegalStateException(lobby.failure());
        var row=sessionRow();row.addProperty("port",lobby.port());row.addProperty("address","127.0.0.1");row.add("server_lobby",GSON.toJsonTree(lobby));
        var state=GuardianFeedbackBatchFixture.snapshot();if(state!=null&&isPvp(state.scenario()))row.add("server_state",GSON.toJsonTree(state));
        row.addProperty("command",pvpCloseRequested?"close":current!=null&&isPvp(current.spec.id())&&current.tripmineCrossRequested&&state!=null&&state.tripmine()!=null&&state.tripmine().triggerTick()<0?"cross":"hold");
        writeSession("controller-state.json",row);
    }
    private static boolean pvpPeerReady(){
        var lobby=GuardianFeedbackBatchFixture.pvpLobby();var peer=readSession("peer-status.json");
        if(peer.has("failure")&&!peer.get("failure").isJsonNull())throw new IllegalStateException("Real PVP recipient: "+peer.get("failure").getAsString());
        if(peer.has("ready")&&peer.get("ready").getAsBoolean()&&lobby!=null&&lobby.realRemoteConnection()&&lobby.peer()!=null
            &&lobby.peer().toString().equals(peer.get("uuid").getAsString())&&lobby.peerEntity()==peer.get("entity").getAsInt())return true;
        if(System.nanoTime()-pvpLobbyNanos>PVP_LOBBY_WALL_SECONDS*1_000_000_000L)throw new IllegalStateException("Real second-client loopback/warmup watchdog");return false;
    }
    private static void peerPreworld(Minecraft mc){
        try{
            if(peerStartNanos==0){peerStartNanos=System.nanoTime();prepareOutput(mc);pvpSession();
                if(CURRENT_CASES.stream().noneMatch(c->isPvp(c.id())))throw new IllegalStateException("Recipient role requires the frozen combined PVP case");
                if(!net.neoforged.fml.ModList.get().isLoaded("iris"))throw new IllegalStateException("Recipient must use the same Iris environment");mc.options.pauseOnLostFocus=false;}
            if(mc.level!=null&&mc.player!=null)return;
            if(System.nanoTime()-peerStartNanos>PVP_LOBBY_WALL_SECONDS*1_000_000_000L)throw new IllegalStateException("Recipient actual connection watchdog");
            var control=readSession("controller-state.json");if(control.has("command")&&control.get("command").getAsString().equals("close")){peerFinish(mc,null);return;}
            if(!peerConnectRequested&&mc.screen instanceof TitleScreen&&mc.getOverlay()==null&&control.has("port")){
                int port=control.get("port").getAsInt();if(port!=Integer.getInteger("destiny2mod.guardianFeedbackPvpPort",0)||!control.get("address").getAsString().equals("127.0.0.1"))throw new IllegalStateException("Only the declared loopback listener is allowed");
                String address="127.0.0.1:"+port;peerConnectRequested=true;
                net.minecraft.client.gui.screens.ConnectScreen.startConnecting(mc.screen,mc,net.minecraft.client.multiplayer.resolver.ServerAddress.parseString(address),
                    new net.minecraft.client.multiplayer.ServerData("Local Guardian recipient",address,net.minecraft.client.multiplayer.ServerData.Type.OTHER),false,null);
            }
        }catch(Throwable e){peerFinish(mc,e.toString());}
    }
    private static void peerTick(Minecraft mc){
        if(peerDone)return;if(mc.level==null||mc.player==null){peerPreworld(mc);return;}
        try{
            if(mc.getSingleplayerServer()!=null)throw new IllegalStateException("Recipient unexpectedly created another world");
            long now=mc.level.getGameTime();if(now==peerLastTick)return;peerLastTick=now;if(peerJoinedTick<0)peerJoinedTick=now;
            if(System.nanoTime()-peerStartNanos>240_000_000_000L)throw new IllegalStateException("Recipient total bounded role watchdog");
            var control=readSession("controller-state.json");keys(mc,false,false);mc.options.pauseOnLostFocus=false;mc.setCameraEntity(mc.player);mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            if(control.has("server_state"))peerServerState=GSON.fromJson(control.get("server_state"),GuardianFeedbackBatchFixture.Snapshot.class);
            if(control.has("command")&&control.get("command").getAsString().equals("close")){peerFinish(mc,null);return;}
            if(peerServerState!=null&&peerServerState.tripmine()!=null&&peerServerState.tripmine().pvp()!=null){
                var pv=peerServerState.tripmine().pvp();if(!pv.targetUuid().equals(mc.player.getUUID())||pv.targetId()!=mc.player.getId())throw new IllegalStateException("Recipient authoritative identity differs");
                if(control.has("command")&&control.get("command").getAsString().equals("cross")&&pv.destination()!=null){
                    var route=peerServerState.tripmine().route();
                    if(!peerRouteReady&&route!=null){
                        Vec3 start=new Vec3(route.startCentre().x,peerServerState.tripmine().targetBox().minY,route.startCentre().z);
                        boolean aligned=mc.player.position().distanceToSqr(start)<.25&&mc.player.onGround();
                        peerRouteStableTicks=aligned?peerRouteStableTicks+1:0;peerRouteReady=peerRouteStableTicks>=2;
                    }
                    var d=pv.destination().subtract(mc.player.position());
                    if(peerRouteReady&&d.horizontalDistance()>.12){rotate(mc,(float)Math.toDegrees(Math.atan2(-d.x,d.z)),0);keys(mc,false,true);peerForwardTicks++;}
                }
            }
            if(peerLastWrite<0||now-peerLastWrite>=5){peerLastWrite=now;peerStatus(mc,null,false);}
        }catch(Throwable e){peerFinish(mc,e.toString());}
    }
    private static void peerFrame(Minecraft mc){
        if(mc.level==null||mc.player==null||peerDone)return;peerWorldFrames++;
        try{if(peerServerState!=null)observePvp(mc,peerWitness,peerServerState,GuardianPoseSockets.frame(),true);}
        catch(Throwable e){peerFinish(mc,e.toString());}
    }
    private static void peerStatus(Minecraft mc,String failure,boolean complete){
        var row=sessionRow();row.addProperty("ready",mc.player!=null&&mc.level!=null&&peerJoinedTick>=0&&mc.level.getGameTime()-peerJoinedTick>=200&&peerWorldFrames>=360&&mc.getOverlay()==null);
        row.addProperty("complete",complete);row.addProperty("failure",failure);row.addProperty("role","recipient");
        row.addProperty("integrated_server",mc.getSingleplayerServer()!=null);row.addProperty("world_frames",peerWorldFrames);row.addProperty("actual_forward_input_ticks",peerForwardTicks);row.addProperty("actual_start_teleport_ack_stable",peerRouteReady);
        if(mc.player!=null){row.addProperty("uuid",mc.player.getUUID().toString());row.addProperty("entity",mc.player.getId());row.addProperty("username",mc.player.getGameProfile().getName());row.addProperty("actual_forward_key",mc.options.keyUp.isDown());}
        row.add("recipient",peerWitness.json());writeSession("peer-status.json",row);
        try{Files.writeString(output.resolve("recipient-receipt.json"),GSON.toJson(row));}catch(IOException e){throw new IllegalStateException(e);}
    }
    private static void peerFinish(Minecraft mc,String failure){
        if(peerDone)return;peerDone=true;done=true;peerWitness.failure=failure;keys(mc,false,false);
        try{peerStatus(mc,failure,true);}catch(Throwable e){com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.error("Recipient evidence publication failed",e);}
        if(mc.getConnection()!=null)mc.disconnect();mc.stop();
    }
    private static void pvpCase(Minecraft mc,Run run,GuardianFeedbackBatchFixture.Snapshot state,long now){
        keys(mc,false,false);var mine=state.tripmine();if(mine==null||mine.pvp()==null)return;
        if(run.request<0){NetworkHandler.sendToServer(new AbilityRequestPacket(1));run.request=now;return;}
        if(mine.armedTick()>=0&&state.busy()==0&&!run.tripmineViewRequested){run.tripmineViewRequested=true;mc.player.connection.sendCommand("d2feedback tripmine_view");}
        if(mine.armedTick()>=0&&now-mine.armedTick()>=16&&run.tripmineViewReady&&!run.tripmineCrossRequested){run.tripmineCrossRequested=true;run.tripmineCrossTick=now;mc.player.connection.sendCommand("d2feedback tripmine_cross");}
        if(run.tripmineCrossTick>=0&&now-run.tripmineCrossTick>100&&mine.triggerTick()<0){finishCase(mc,"real_PVP_recipient_W_input_never_crossed_actual_beam",state);return;}
        var peer=readSession("peer-status.json");if(peer.has("failure")&&!peer.get("failure").isJsonNull()){finishCase(mc,"recipient_role_failed:"+peer.get("failure").getAsString(),state);return;}
        if(mine.detonationTick()>=0&&now-mine.detonationTick()>120){
            boolean other=peer.has("recipient")&&peer.getAsJsonObject("recipient").get("logic_passed").getAsBoolean()
                &&peer.has("actual_forward_input_ticks")&&peer.get("actual_forward_input_ticks").getAsInt()>0
                &&peer.get("actual_start_teleport_ack_stable").getAsBoolean()&&mine.pvp().actualMovementSamples()>0;
            if(!run.pvp.passed()||!other){finishCase(mc,"actual_two_client_scope5_damage_consumers_or_natural_cleanup_missing",state);return;}
            requestCheck(mc,run,state,now);
        }
    }
    private static void observePvp(Minecraft mc,PvpWitness w,GuardianFeedbackBatchFixture.Snapshot state,long frame,boolean peer){
        if(state==null||!isPvp(state.scenario())||state.tripmine()==null||state.tripmine().pvp()==null||frame==w.last)return;w.last=frame;
        var pv=state.tripmine().pvp();if(!pv.realRemoteConnection()||!pv.guardian())return;
        Object actual=null;for(var c:(List<?>)observeStatic("NativeTripmineGrenadePresentation","diagnosticCasts")){
            var id=field(c,"id");if(((Number)observe(id,"owner")).intValue()==pv.ownerId()&&((Number)observe(id,"cast")).longValue()==state.cast()){actual=c;break;}}
        if(actual==null){if(w.scope5)w.retired=true;return;}w.cast=state.cast();boolean selected=false;Object selectedPhase=null;
        for(var phase:(List<?>)field(actual,"phases")){
            int scope=((Number)field(phase,"scope")).intValue();if(scope!=5&&scope!=6)continue;Object recipient=field(phase,"recipient");if(recipient==null)continue;
            var packet=(com.atlanticpho.destiny2mod.network.TripmineRecipientPacket)observe(recipient,"packet");
            if(packet.ownerId()!=pv.ownerId()||packet.castIdentity()!=state.cast()||packet.targetId()!=pv.targetId()||!packet.targetUuid().equals(pv.targetUuid())||packet.serverTick()!=state.tripmine().detonationTick())continue;
            if(!(packet.healthBefore()>packet.healthAfter()||packet.shieldBefore()>packet.shieldAfter()||packet.overshieldBefore()>packet.overshieldAfter()))throw new IllegalStateException("Recipient did not originate from actual positive pool loss");
            w.packet=true;if(scope==6){w.scope6=true;continue;}selected=true;selectedPhase=phase;w.scope5=true;w.frames++;
            Object graph=field(phase,"recipientGraph");if(graph==null)throw new IllegalStateException("Selected scope5 lacks own graph instance");
            // Pure current storage getter only: currentOriginalImport -> graph.current
            // returns values[index]; it never evaluates/read-clears/publishes a channel.
            Object value=observe(graph,"currentOriginalImport");
            var bits=List.of(((Number)observe(value,"xBits")).intValue(),((Number)observe(value,"yBits")).intValue(),((Number)observe(value,"zBits")).intValue(),((Number)observe(value,"wBits")).intValue());
            if(!bits.equals(List.of(0,0,0,0)))throw new IllegalStateException("Unprovided 9EA publisher changed original retained zero");w.zero=true;
            if(Boolean.TRUE.equals(field(phase,"stopped")))w.retired=true;
            if(w.samples.size()<24){var row=new JsonObject();row.addProperty("frame",frame);row.addProperty("tick",mc.level.getGameTime());row.add("actual_packet",GSON.toJsonTree(packet));row.add("retained_9EA_bits",GSON.toJsonTree(bits));row.addProperty("scope",scope);row.addProperty("stopped",Boolean.TRUE.equals(field(phase,"stopped")));row.addProperty("actual_stop_reason",(String)field(phase,"recipientStopReason"));w.samples.add(row);}
        }
        if(w.scope5&&!selected)w.retired=true;
        Object receipt=observeStatic("NativeSolarFrameReceipt","latest");if(receipt!=null&&((Number)observe(receipt,"gameTick")).longValue()==mc.level.getGameTime()&&selected)for(var sub:(List<?>)observe(receipt,"submissions")){
            String material=observe(sub,"material").toString();if(material.equals("80C3A6F1")&&observe(sub,"stage").equals("Raster")&&((Number)observe(sub,"commands")).longValue()>0)w.body=true;
        }
        if(selectedPhase!=null)observeStoredWork4(w,actual,selectedPhase,frame);
        for(var receiptCpu:(List<?>)observe(NativeSolarMcRenderer.class,"particleReceipts"))if(observe(receiptCpu,"cast").equals(field(actual,"id"))){
            var tags=(List<?>)observe(receiptCpu,"cpuTags");w.particleA|=tags.contains("80A5B75A");
            long serial=((Number)observe(receiptCpu,"frameSerial")).longValue();
            if(selected&&serial!=w.lastWork4Receipt){w.lastWork4Receipt=serial;w.work4ReceiptFrames++;
                var gpu=(List<?>)observe(receiptCpu,"gpuTags");var raster=(List<?>)observe(receiptCpu,"rasterTags");
                w.work4GpuBirth|=gpu.contains("80A5B76C");w.work4GpuUpdate|=gpu.contains("80A5B76D");
                w.work4GpuPrepare|=gpu.contains("80A5B76E");w.work4Raster|=raster.contains("80A5B773");
            }
        }
    }

    /** Observe the actual allocated Work4 and already evaluated storage only.
     * No channel query, descriptor getter, CPU stage, sampler or GPU readback. */
    private static void observeStoredWork4(PvpWitness w,Object cast,Object phase,long frame){
        for(var entry:((Map<?,?>)field(field(cast,"batch"),"entries")).values()){
            if(field(field(entry,"owner"),"phase")!=phase
                ||((Number)observe(field(entry,"request"),"workIndex")).intValue()!=4
                ||!observe(field(entry,"source"),"tag").equals("80A5B774"))continue;
            w.work4Allocated=true;Object effect=field(entry,"effect"),runtime=field(effect,"CPU");
            int flags=((Number)field(effect,"flagsAC")).intValue();w.work4GpuType|=(flags&(1<<19))!=0;
            byte[] original=(byte[])field(runtime,"originalProgram");
            if(!w.work4ProgramVerified){
                if(!sha(original).equals("757ee56632054e2d3e8a3f491ea2265b7fedd430e96289faa8b0b3cdb13422e6"))
                    throw new IllegalStateException("Actual Work4 own CPU program differs");
                w.work4ProgramVerified=true;
            }
            Object state=field(runtime,"cpu");var rows=(Map<?,?>)field(state,"scratchRows");var masks=(Map<?,?>)field(state,"scratchWritten");
            float[] rateRow=(float[])rows.get(2*256);Object written=masks.get(2*256);
            if(rateRow==null||!(written instanceof Number mask)||(mask.intValue()&8)==0)continue;
            float rate=rateRow[3],burst=((Number)field(entry,"initializedBurst")).floatValue();
            boolean consumed=!Boolean.TRUE.equals(field(entry,"initialBirthPending")),distanceAbsent=Byte.toUnsignedInt(original[0xEA])==0xFF;
            w.work4ZeroQualified|=w.zero&&w.work4GpuType&&Float.floatToRawIntBits(rate)==0&&burst==0&&distanceAbsent&&consumed;
            if(w.work4Samples.size()<12){var row=new JsonObject();row.addProperty("frame",frame);row.addProperty("actual_flags_AC",Integer.toHexString(flags));
                row.addProperty("stored_stage1_bank2_row0_w_rate",rate);row.addProperty("initialized_burst",burst);
                row.addProperty("distance_descriptor_absent",distanceAbsent);row.addProperty("initial_birth_consumed",consumed);w.work4Samples.add(row);}
        }
    }

    private NativeGuardianFeedbackBatchClientHarness(){}
}
