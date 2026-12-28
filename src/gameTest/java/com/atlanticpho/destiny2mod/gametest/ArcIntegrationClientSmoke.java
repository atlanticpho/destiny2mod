package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.client.*;
import com.atlanticpho.destiny2mod.client.render.NativeArcSuperAudio;
import com.atlanticpho.destiny2mod.client.render.NativeArcSkillAudio;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.GsonBuilder;
import java.lang.reflect.Field;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;
import net.minecraft.client.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** One isolated real-client batch. Setup grants energy and places targets;
 * production selection packets and F/C bindings own every tested action. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class ArcIntegrationClientSmoke {
    private record Snapshot(long tick,int generation,String kind,long superHash,int superChoice,int meleeChoice,int charge,int active,int busy,
        int meleeCooldown,int action,long identity,int classAction,long classIdentity,double x,double y,double z,
        float yaw,float pitch,boolean shoulder,
        int projectiles,NativeStormsEdge.State storm,float targetHealth,float hiddenHealth,double hiddenDistanceSquared,boolean hiddenVisible,
        long paidAudioInventory,long paidAudioIdentity) {}
    private record AudioEvent(int owner,long inventory,long identity,int sequence,int work,int playback,String phase,long clientTick) {}
    private record PcmRead(int playback,int owner,int sequence,int work,int bytes,int nonzero) {}
    private record Arrival(int throwNumber,long serverTick,long clientTick,Vec3 serverPosition,Vec3 clientPosition,double hiddenDistanceSquared,boolean hiddenVisible) {}
    private record FailedCase(String name,int phase,String error) {}
    private static final long[] AUDIO={119041298L,1081893461L,2708585279L};
    private static final AABB FIXTURE_CORRIDOR=new AABB(-8,80,-4,9,87,73);
    private static final List<String> checks=new ArrayList<>(),completed=new ArrayList<>(),pictures=new ArrayList<>();
    private static final List<Snapshot> evidence=new ArrayList<>();
    private static final List<AudioEvent> audioEvents=new ArrayList<>();
    private static final List<Arrival> arrivals=new ArrayList<>();
    private static final List<FailedCase> failedCases=new ArrayList<>();
    private static final List<FailedCase> failedNativeFeatures=new ArrayList<>();
    private static final List<String> completedNativeFeatures=new ArrayList<>();
    private static final List<Map<String,Object>> nativeSkin=new ArrayList<>(),nativeStops=new ArrayList<>();
    private static final List<com.google.gson.JsonObject> nativeRenders=new ArrayList<>();
    private static final Set<String> nativeRenderKeys=new HashSet<>();
    private static final Set<String> nativeSampleKeys=new HashSet<>(),nativePictures=new HashSet<>();
    private static final ConcurrentLinkedQueue<Map<String,Object>> stormContacts=new ConcurrentLinkedQueue<>();
    private record ImpactResult(long identity,Snapshot actualAfterDamage) {}
    private static final ConcurrentLinkedQueue<ImpactResult> stormImpacts=new ConcurrentLinkedQueue<>();
    private static final ConcurrentLinkedQueue<Map<String,Object>> fixtureIsolation=new ConcurrentLinkedQueue<>();
    private static final ConcurrentLinkedQueue<PcmRead> pcm=new ConcurrentLinkedQueue<>();
    private static final Set<Long> throwIdentities=new LinkedHashSet<>();
    private static final Set<Long> paidAudioCasts=new LinkedHashSet<>();
    private static final List<Entity> fixtures=new ArrayList<>();
    private static final List<BlockPos> walls=new ArrayList<>();
    private static volatile Snapshot latest;
    private static volatile String serverFailure;
    private static volatile int generation;
    private static volatile boolean preparedServer;
    private static LivingEntity target,hidden;
    private static boolean prepared,worldRequested,staffAttackSeen,audioPaid;
    private static volatile boolean done;
    private static int phase,age,startup,throwNumber,audioIndex,captureFrame,renderFrames;
    private static long lastEvidence=-1;
    private static Vec3 throwOrigin;
    private static Path output;
    private static String captureName;
    private static final List<Map<String,Object>> finalSourceFrames=new ArrayList<>();
    private static final Queue<Map<String,Object>> positiveSourceFrames=new ArrayDeque<>();
    private static final Queue<Map<String,Object>> staffSourceFrames=new ArrayDeque<>();
    private static final Set<String> staffSourceFrameKeys=new HashSet<>();
    /** Optional same-frame final target capture after the real GL call. Its
     * asynchronous source result is pending here, not passed. Screenshot cost
     * is opt-in so source measurement does not force a synchronous full frame. */
    public static void nativeStaffSourceDrawQueued(long cast,String material,String work,long sourceFrame){
        if(!Boolean.getBoolean("destiny2mod.arcStaffSourcePictures")||!active()||!prepared||done||output==null)return;
        String key=cast+":"+material+":"+work+":"+sourceFrame;if(staffSourceFrameKeys.add(key))staffSourceFrames.add(Map.of(
            "cast",cast,"material",material,"work",work,"source_render_frame",sourceFrame,"pixel_readback_pending_at_trigger",true));
    }
    private static final Set<String> positiveSourceFrameKeys=new HashSet<>();
    /** Only an actual positive source-material pixel observation can request
     * this same-frame final main-target picture; no additional draw occurs. */
    public static void nativePixelsChanged(long cast,String material,String particle){
        if(!active()||!prepared||done||output==null)return;
        String key=cast+":"+material+":"+particle;if(positiveSourceFrameKeys.add(key))positiveSourceFrames.add(Map.of(
            "cast",cast,"material",material,"particle",particle,"source_render_frame",com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.frame()));
    }
    private static final Set<String> requiredNativeFeatures=new LinkedHashSet<>();
    private static List<Map<String,Object>> audioLayerResults=List.of();
    private static Map<String,Object> thunderStartReceipt;
    private static void readNativeRequirements()throws java.io.IOException {
        var plan=com.google.gson.JsonParser.parseString(Files.readString(Path.of(System.getProperty("destiny2mod.guardianFeedbackPlan")))).getAsJsonObject();
        var required=plan.getAsJsonArray("native_additional_features");
        if(required!=null)for(var value:required)if(!requiredNativeFeatures.add(value.getAsString()))throw new IllegalStateException("Duplicate required native feature");
    }
    private static ArcNativeRiftClientSegment riftSegment;
    private static Map<String,Object> riftSegmentReceipt;
    private static final List<Map<String,Object>> scheduledClientSounds=new ArrayList<>();
    public static void soundScheduled(net.minecraft.client.resources.sounds.SoundInstance sound){
        if(!active()||done||!prepared||scheduledClientSounds.size()>=1024)return;
        var mc=Minecraft.getInstance();var row=new LinkedHashMap<String,Object>();row.put("event",sound.getLocation().toString());row.put("source",sound.getSource().name());
        if(minorBatch!=null&&sound.getClass().getName().equals("com.atlanticpho.destiny2mod.client.render.NativeSolarMcAudioPlayback$Voice")){
            try{
                var session=field(sound,"session");var definition=field(session,"source");
                row.put("playback",System.identityHashCode(field(session,"this$0")));
                row.put("sequence",String.format(java.util.Locale.ROOT,"%08X",((Number)field(definition,"sequence")).intValue()));
                row.put("work",((Number)field(definition,"workIndex")).intValue());
            }catch(ReflectiveOperationException exception){throw new IllegalStateException("Source sound owner",exception);}
        }
        row.put("phase",phase);row.put("age",age);row.put("client_tick",mc.level==null?-1:mc.level.getGameTime());scheduledClientSounds.add(row);
    }
    private static void startRiftSegment(){
        riftSegment=new ArcNativeRiftClientSegment(new ArcNativeRiftClientSegment.Host(){
            public void server(Consumer<ServerPlayer> work){ArcIntegrationClientSmoke.server(work);}
            public void fixture(Consumer<ServerPlayer> ready){ArcIntegrationClientSmoke.server(p->{setup(p,GuardianClass.WARLOCK);ready.accept(p);});}
        });next(70);
    }
    private static ArcNativeArcboltClientSegment arcboltSegment;
    private static Map<String,Object> arcboltSegmentReceipt;
    private static void startArcboltSegment(){
        arcboltSegment=new ArcNativeArcboltClientSegment(new ArcNativeArcboltClientSegment.Host(){
            public void server(Consumer<ServerPlayer> work){ArcIntegrationClientSmoke.server(work);}
            public LivingEntity target(ServerPlayer owner){return ArcIntegrationClientSmoke.target;}
            public void fixture(Consumer<ServerPlayer> ready){ArcIntegrationClientSmoke.server(p->{setup(p,GuardianClass.TITAN);
                p.getFoodData().setFoodLevel(10);p.teleportTo(p.serverLevel(),.5,80,.5,0,0);targets(p,13,false);ready.accept(p);
            });}
        });next(84);
    }
    private static ArcNativePulseClientSegment pulseSegment;
    private static Map<String,Object> pulseSegmentReceipt;
    private static void startPulseSegment(){
        pulseSegment=new ArcNativePulseClientSegment(new ArcNativePulseClientSegment.Host(){
            public void server(Consumer<ServerPlayer> work){ArcIntegrationClientSmoke.server(work);}
            public LivingEntity target(ServerPlayer owner){return ArcIntegrationClientSmoke.target;}
            public boolean capture(String label){if(captureName!=null)return false;ArcIntegrationClientSmoke.capture(label);return true;}
            public void fixture(Consumer<ServerPlayer> ready){ArcIntegrationClientSmoke.server(p->{setup(p,GuardianClass.TITAN);
                p.getFoodData().setFoodLevel(10);p.teleportTo(p.serverLevel(),.5,80,.5,0,0);targets(p,13,false);ready.accept(p);
            });}
        });next(85);
    }
    private static boolean grenadeOnly(){return Boolean.getBoolean("destiny2mod.arcGrenadeBatchOnly");}
    private static ArcGrenadeBatchClient grenadeBatch;
    private static boolean minorOnly(){return Boolean.getBoolean("destiny2mod.arcMinorPhotonBatch");}
    private static ArcMinorPhotonBatch minorBatch;
    private static boolean thunderOnly(){return Boolean.getBoolean("destiny2mod.thundercrashCompleteOnly");}
    private static ArcNativeThundercrashClientSegment thunderSegment;
    private static Map<String,Object> thunderSegmentReceipt;
    private static void startThunderSegment(){
        thunderSegment=new ArcNativeThundercrashClientSegment(new ArcNativeThundercrashClientSegment.Host(){
            public void server(Consumer<ServerPlayer> work){ArcIntegrationClientSmoke.server(work);}
            public boolean capture(String label){if(captureName!=null)return false;ArcIntegrationClientSmoke.capture(label);return true;}
            public void fixture(ArcNativeThundercrashClientSegment.Trial trial,Consumer<ServerPlayer> ready){ArcIntegrationClientSmoke.server(p->{
                setup(p,GuardianClass.TITAN);
                // Thundercrash uses the airspace above the ordinary ground
                // corridor. Prior aerial test actors survive a JVM restart.
                isolateFixtureCorridor(p,new AABB(-8,87,-4,9,132,73));
                boolean ground=trial==ArcNativeThundercrashClientSegment.Trial.GROUND_SUPPORT||trial==ArcNativeThundercrashClientSegment.Trial.GROUND_OTHER;
                boolean support=trial==ArcNativeThundercrashClientSegment.Trial.GROUND_SUPPORT||trial==ArcNativeThundercrashClientSegment.Trial.AIR_SUPPORT;
                double y=ground?80:trial==ArcNativeThundercrashClientSegment.Trial.NATURAL_END?110:89;
                p.teleportTo(p.serverLevel(),.5,y,.5,0,support?80:trial==ArcNativeThundercrashClientSegment.Trial.NATURAL_END?-20:0);
                p.setDeltaMovement(Vec3.ZERO);p.setNoGravity(!ground);
                if(trial==ArcNativeThundercrashClientSegment.Trial.GROUND_OTHER||trial==ArcNativeThundercrashClientSegment.Trial.AIR_OTHER)
                    target=target(p,new Vec3(.5,ground?85:y,13));
                else if(support)target=target(p,new Vec3(2.5,80,2.5));
                if(trial==ArcNativeThundercrashClientSegment.Trial.AIR_OTHER)
                    for(int x=-3;x<=3;x++)for(int height=80;height<=100;height++){
                        var at=new BlockPos(x,height,13);p.serverLevel().setBlock(at,Blocks.STONE.defaultBlockState(),2);walls.add(at);
                    }
                ready.accept(p);
            });}
        });next(86);
    }
    private static ArcNativeThunderclapClientSegment thunderclapSegment;
    private static Map<String,Object> thunderclapSegmentReceipt;
    private static void startThunderclapSegment(){
        thunderclapSegment=new ArcNativeThunderclapClientSegment(new ArcNativeThunderclapClientSegment.Host(){
            public void server(Consumer<ServerPlayer> work){ArcIntegrationClientSmoke.server(work);}
            public LivingEntity target(ServerPlayer owner){return ArcIntegrationClientSmoke.target;}
            public boolean capture(String label){if(captureName!=null)return false;ArcIntegrationClientSmoke.capture(label);return true;}
            public void fixture(Consumer<ServerPlayer> ready){ArcIntegrationClientSmoke.server(p->{setup(p,GuardianClass.TITAN);targets(p,2.3,false);ready.accept(p);});}
        });next(83);
    }
    private static ArcNativeLightningClientSegment lightningSegment;
    private static Map<String,Object> lightningSegmentReceipt;
    private static void startLightningSegment(){
        lightningSegment=new ArcNativeLightningClientSegment(new ArcNativeLightningClientSegment.Host(){
            public void server(Consumer<ServerPlayer> work){ArcIntegrationClientSmoke.server(work);}
            public LivingEntity target(ServerPlayer owner){return ArcIntegrationClientSmoke.target;}
            public void fixture(Consumer<ServerPlayer> ready){ArcIntegrationClientSmoke.server(p->{setup(p,GuardianClass.TITAN);
                p.getFoodData().setFoodLevel(10);p.teleportTo(p.serverLevel(),.5,80,.5,0,0);targets(p,13,false);ready.accept(p);
            });}
        });next(82);
    }
    private static ArcNativeStaffTravelClientSegment travelSegment;
    private static ArcNativeFlashbangClientSegment flashbangSegment;
    private static Map<String,Object> travelSegmentReceipt,flashbangSegmentReceipt;
    private static void startTravelSegment(){
        travelSegment=new ArcNativeStaffTravelClientSegment(new ArcNativeStaffTravelClientSegment.Host(){
            public void server(Consumer<ServerPlayer> work){ArcIntegrationClientSmoke.server(work);}
            public void fixture(ArcNativeStaffTravelClientSegment.Fixture kind,Consumer<ServerPlayer> ready){ArcIntegrationClientSmoke.server(p->{
                if(kind==ArcNativeStaffTravelClientSegment.Fixture.GROUND_CHARGE){setup(p,GuardianClass.HUNTER);p.getFoodData().setFoodLevel(20);p.getFoodData().setSaturation(20);}
                else if(kind==ArcNativeStaffTravelClientSegment.Fixture.AIR_12){p.teleportTo(p.serverLevel(),p.getX(),p.getY()+12,p.getZ(),p.getYRot(),p.getXRot());p.setDeltaMovement(Vec3.ZERO);p.setNoGravity(false);p.getAbilities().flying=false;p.onUpdateAbilities();}
                else if(kind==ArcNativeStaffTravelClientSegment.Fixture.WATER||kind==ArcNativeStaffTravelClientSegment.Fixture.DRY_RETURN){
                    clearFixtures(p);
                    if(kind==ArcNativeStaffTravelClientSegment.Fixture.WATER){
                        // Physical basin keeps fluid updates inside the owned fixture footprint.
                        for(int x=-4;x<=4;x++)for(int z=-2;z<=21;z++)if(x==-4||x==4||z==-2||z==21)for(int y=80;y<=83;y++){
                            var at=new BlockPos(x,y,z);p.serverLevel().setBlock(at,Blocks.STONE.defaultBlockState(),2);walls.add(at);}
                        for(int x=-3;x<=3;x++)for(int z=-1;z<=20;z++)for(int y=80;y<=82;y++){
                            var at=new BlockPos(x,y,z);p.serverLevel().setBlock(at,Blocks.WATER.defaultBlockState(),2);walls.add(at);}
                    }
                    p.teleportTo(p.serverLevel(),.5,80,.5,0,0);p.setDeltaMovement(Vec3.ZERO);
                }else if(kind==ArcNativeStaffTravelClientSegment.Fixture.MAUL||kind==ArcNativeStaffTravelClientSegment.Fixture.HAMMER||kind==ArcNativeStaffTravelClientSegment.Fixture.DAYBREAK){
                    var guardian=kind==ArcNativeStaffTravelClientSegment.Fixture.DAYBREAK?GuardianClass.WARLOCK:GuardianClass.TITAN;
                    setup(p,guardian);p.getFoodData().setFoodLevel(20);p.getFoodData().setSaturation(20);
                    p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(guardian,GuardianElement.SOLAR));
                    long hash=kind==ArcNativeStaffTravelClientSegment.Fixture.MAUL?2747500760L:kind==ArcNativeStaffTravelClientSegment.Fixture.HAMMER?2747500761L:2274196886L;
                    var options=NativeSuperAnimations.options(guardian,GuardianElement.SOLAR);int selected=-1;
                    for(int i=0;i<options.size();i++)if(options.get(i).inventoryHash()==hash)selected=i;
                    if(selected<0)throw new IllegalStateException("Shared Solar fixture selection absent "+hash);
                    NativeSuperAnimations.select(p,selected+NativeSuperAnimations.offset(guardian,GuardianElement.SOLAR));GuardianAbilities.sync(p);
                }
                else {clearFixtures(p);for(int x=-1;x<=1;x++)for(int y=80;y<=83;y++){var at=new BlockPos(x,y,1);p.serverLevel().setBlock(at,Blocks.STONE.defaultBlockState(),2);walls.add(at);}
                    p.teleportTo(p.serverLevel(),.5,80,.5,0,0);p.setDeltaMovement(Vec3.ZERO);}
                ready.accept(p);
            });}
        });next(80);
    }
    private static void startFlashbangSegment(){
        flashbangSegment=new ArcNativeFlashbangClientSegment(new ArcNativeFlashbangClientSegment.Host(){
            public void server(Consumer<ServerPlayer> work){ArcIntegrationClientSmoke.server(work);}
            public LivingEntity target(ServerPlayer owner){return ArcIntegrationClientSmoke.target;}
            public void fixture(Consumer<ServerPlayer> ready){ArcIntegrationClientSmoke.server(p->{setup(p,GuardianClass.TITAN);
                p.getFoodData().setFoodLevel(10);p.teleportTo(p.serverLevel(),.5,80,.5,0,0);targets(p,16,false);ready.accept(p);
            });}
        });next(81);
    }
    private static ArcNativeFistsCompleteClientSegment fistsCompleteSegment;
    private static Map<String,Object> fistsCompleteSegmentReceipt;
    private static boolean needsFistsComplete(){return requiredNativeFeatures.contains(ArcNativeFistsCompleteClientSegment.FEATURE);}
    private static boolean fistsOnly(){return Boolean.getBoolean("destiny2mod.fistsCompleteOnly");}
    private static void afterSelectedFists(Throwable error){
        if(requiredNativeFeatures.contains(ArcNativeStaffTravelClientSegment.FEATURE))startTravelSegment();
        else finish(error);
    }
    // Preserve the original 2/4 feature census as its original named subset.
    // The independently required full-lifetime feature is recorded separately.
    private static long priorFistsFeatureCensus(){return completedNativeFeatures.stream().filter(n->!n.equals(ArcNativeFistsCompleteClientSegment.FEATURE)).count()
        +failedNativeFeatures.stream().filter(n->!n.name().equals(ArcNativeFistsCompleteClientSegment.FEATURE)).count();}
    private static void startFistsCompleteSegment(){
        fistsCompleteSegment=new ArcNativeFistsCompleteClientSegment(new ArcNativeFistsCompleteClientSegment.Host(){
            public void server(Consumer<ServerPlayer> work){ArcIntegrationClientSmoke.server(work);}
            public void fixture(int caseIndex,Consumer<ServerPlayer> ready){ArcIntegrationClientSmoke.server(p->{
                setup(p,GuardianClass.TITAN);
                if(caseIndex==4){
                    for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++){var at=new BlockPos(x,88,z);p.serverLevel().setBlock(at,Blocks.STONE.defaultBlockState(),2);walls.add(at);}
                    p.teleportTo(p.serverLevel(),.5,89,.5,java.util.Set.of(),0,0);
                }
                // Give the real third-person item layer a visible item for the Work61 reader.
                p.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND,
                        new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STICK));
                if(caseIndex<5)targets(p,16,false);
                ready.accept(p);
            });}
            public LivingEntity target(ServerPlayer p){return ArcIntegrationClientSmoke.target;}
            public void combatTarget(ServerPlayer p,int stage){double distance=stage==0||stage==3?2.3:4.0;
                var previous=ArcIntegrationClientSmoke.target;
                if(previous!=null&&fixtures.remove(previous))previous.discard();
                ArcIntegrationClientSmoke.target=null;
                if(stage==2)return;
                Vec3 look=p.getLookAngle();Vec3 horizontal=new Vec3(look.x,0,look.z).normalize();
                Vec3 point=p.position().add(horizontal.scale(distance));
                ArcIntegrationClientSmoke.target=ArcIntegrationClientSmoke.target(p,stage==3?point:groundPoint(p,point),EntityType.HUSK);
                // Diagnostic visibility only: preserve the actual contact target,
                // collision and damage while keeping it out of the pose picture.
                if(stage==0&&Boolean.getBoolean("destiny2mod.fistsBodyVisualSequence"))
                    ArcIntegrationClientSmoke.target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        net.minecraft.world.effect.MobEffects.INVISIBILITY,200,0,false,false));
                // A networked landing can occur beyond the aim point. Keep a second stationary
                // witness beside the travel lane; neither target is moved to meet the attack.
                if(stage==1){
                    var side=new Vec3(-horizontal.z,0,horizontal.x);
                    ArcIntegrationClientSmoke.target(p,groundPoint(p,p.position().add(horizontal.scale(11)).add(side.scale(2))),EntityType.HUSK);
                }}
            private Vec3 groundPoint(ServerPlayer p,Vec3 point){
                int y=p.serverLevel().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        net.minecraft.util.Mth.floor(point.x),net.minecraft.util.Mth.floor(point.z));
                return new Vec3(point.x,y,point.z);
            }
            public boolean capture(String label){if(captureName!=null)return false;ArcIntegrationClientSmoke.capture(label);return true;}
            public void kill(ServerPlayer p){p.setInvulnerable(false);if(!p.hurt(p.damageSources().genericKill(),Float.MAX_VALUE)||p.isAlive())throw new IllegalStateException("Actual complete-Fists genericKill failed");}
            public void transfer(ServerPlayer p,boolean toNether){var destination=Objects.requireNonNull(p.getServer().getLevel(toNether?net.minecraft.world.level.Level.NETHER:net.minecraft.world.level.Level.OVERWORLD));
                for(int x=-8;x<=8;x++)for(int z=-8;z<=12;z++){destination.setBlock(new BlockPos(x,79,z),Blocks.STONE.defaultBlockState(),2);for(int y=80;y<=88;y++)destination.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);}
                if(p.changeDimension(new net.minecraft.world.level.portal.DimensionTransition(destination,new Vec3(.5,80,.5),Vec3.ZERO,0,0,net.minecraft.world.level.portal.DimensionTransition.DO_NOTHING))==null)throw new IllegalStateException("Actual complete-Fists dimension transition rejected");}
        });next(61);
    }
    private static void afterFistsStanding(){if(needsFistsComplete())startFistsCompleteSegment();else{server(p->setup(p,GuardianClass.TITAN));next(30);}}
    private static void recordNextNativeFeature(Map<String,Object> row,int atPhase){var name=String.valueOf(row.get("case"));
        if(Boolean.TRUE.equals(row.get("all_logic_passed")))completedNativeFeatures.add(name);
        else failedNativeFeatures.add(new FailedCase(name,atPhase,String.valueOf(row.get("failure"))));
    }
    private static ArcNativeStaffClientSegment staffSegment;
    private static Map<String,Object> staffSegmentReceipt;
    private static final Map<Integer,Map<String,Object>> completedStaffFrames=new HashMap<>();
    private static final List<Map<String,Object>> paidAudioCaseProofs=new ArrayList<>();
    public static void nativeActionComposed(net.minecraft.client.player.AbstractClientPlayer player,
            com.atlanticpho.destiny2mod.client.animation.GuardianActionDefinitions.Definition definition,
            com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips.Clip clip,String bone,
            dev.kosmx.playerAnim.api.TransformType type,
            com.atlanticpho.destiny2mod.client.animation.GuardianActionPlayback.Sample sample,
            dev.kosmx.playerAnim.core.util.Vec3f result){
        if(minorBatch!=null&&player==Minecraft.getInstance().player&&sample.active()&&sample.weight()>0&&type==dev.kosmx.playerAnim.api.TransformType.ROTATION)
            minorBatch.body(GuardianActionClient.actionInstance(player),definition.clip());
        ArcNativeThunderclapClientSegment.skin(player,definition,clip,bone,type,sample,result);
        if(sample.active()&&sample.weight()>0&&type==dev.kosmx.playerAnim.api.TransformType.ROTATION)
            ArcNativeFistsCompleteObserver.skin(player,definition.action(),GuardianActionClient.actionInstance(player),bone,definition.clip(),sample.time(),sample.weight(),new float[]{result.getX(),result.getY(),result.getZ()});
        if(!active()||done||player!=Minecraft.getInstance().player||!definition.clip().startsWith("arc/arc_staff_attack_")||!sample.active()||sample.weight()<=0)return;
        var source=new LinkedHashMap<>(com.atlanticpho.destiny2mod.client.animation.NativeArcStaffAttackMotion.snapshot(player));
        if(!Boolean.TRUE.equals(source.get("clock_observed"))||!definition.clip().equals(source.get("body_clip"))||!Objects.equals(definition.action(),source.get("action")))return;
        source.put("actual_completed_clip_identity",System.identityHashCode(clip));source.put("actual_completed_sample_time",sample.time());
        source.put("actual_completed_sample_weight",sample.weight());source.put("actual_completed_body_clip",definition.clip());source.put("actual_consumer","GuardianActionComposition.sample RETURN");
        completedStaffFrames.put(System.identityHashCode(clip),source);nativeSkinConsumed(player,clip,bone,type,result);
    }
    public static void nativeMotionReturned(net.minecraft.world.entity.LivingEntity entity,GuardianActionClient.MotionFrame frame){
        ArcNativeThunderclapClientSegment.motion(entity,frame);
        if(!active()||done||frame==null||entity!=Minecraft.getInstance().player||!frame.definition().clip().startsWith("arc/arc_staff_attack_"))return;
        var p=(net.minecraft.client.player.AbstractClientPlayer)entity;
        var source=new LinkedHashMap<>(com.atlanticpho.destiny2mod.client.animation.NativeArcStaffAttackMotion.snapshot(p));
        source.put("actual_completed_clip_identity",System.identityHashCode(frame.clip()));source.put("actual_completed_sample_time",frame.sample().time());
        source.put("actual_completed_sample_weight",frame.sample().weight());source.put("actual_completed_body_clip",frame.definition().clip());
        completedStaffFrames.put(System.identityHashCode(frame.clip()),source);
    }
    private static void startStaffSegment(){
        if(nativePixels())ArcStaffEnergyPixelObserver.beginRun();
        staffSegment=new ArcNativeStaffClientSegment(new ArcNativeStaffClientSegment.Host(){
            public void server(Consumer<ServerPlayer> work){ArcIntegrationClientSmoke.server(work);}
            public void fixture(ArcNativeStaffClientSegment.Fixture kind,Consumer<ServerPlayer> ready){ArcIntegrationClientSmoke.server(p->{
                if(kind==ArcNativeStaffClientSegment.Fixture.GROUND_CHARGE){setup(p,GuardianClass.HUNTER);targets(p,2.3,false);}
                else {clearFixtures(p);for(int x=-1;x<=1;x++)for(int z=0;z<=4;z++)for(int y=80;y<=96;y++)p.serverLevel().setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);
                    p.teleportTo(p.serverLevel(),.5,92,.5,0,0);p.setDeltaMovement(Vec3.ZERO);p.setNoGravity(false);
                    p.getAbilities().flying=false;p.onUpdateAbilities();targets(p,2.3,false);}
                ready.accept(p);
            });}
        });next(60);
    }
    private static void afterStaffSegment(){audioIndex=0;server(p->setup(p,GuardianClass.TITAN));next(nativeAssets()?50:30);}
    private static Consumer<NativeArcSuperAudio.SourceEvent> priorSuper,ourSuper;
    private static Consumer<NativeArcSkillAudio.SourceEvent> priorSkill,ourSkill;
    public static boolean active(){return Boolean.getBoolean("destiny2mod.arcIntegrationClientSmoke");}
    public static String recordedJson(Object value){return ArcNativeReceiptJson.encode(value);}
    /** Read only, on the real server immediately after production arrival damage. */
    public static void stormImpactCompleted(GuardianSkillProjectileEntity projectile){
        if(active()&&!done&&projectile.getOwner() instanceof ServerPlayer owner)
            stormImpacts.add(new ImpactResult(projectile.castIdentity(),snapshot(owner)));
    }
    private static boolean nativeVisuals(){return Boolean.getBoolean("destiny2mod.arcNativeVisualChecks");}
    private static boolean nativeAssets(){return Boolean.getBoolean("destiny2mod.arcNativeAssetChecks");}
    private static boolean nativePixels(){return Boolean.getBoolean("destiny2mod.arcNativePixelChecks");}
    public static void nativeSkinConsumed(net.minecraft.client.player.AbstractClientPlayer player,
            com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips.Clip clip,String bone,
            dev.kosmx.playerAnim.api.TransformType type,dev.kosmx.playerAnim.core.util.Vec3f result){
        if(Life.enabled()){Life.ArrivalActive.skin(player,clip,bone,type,result);return;}
        if(type==dev.kosmx.playerAnim.api.TransformType.ROTATION && player==Minecraft.getInstance().player
                && ArcNativeFistsCompleteClientSegment.observer()!=null){
            var ground=com.atlanticpho.destiny2mod.client.animation.NativeFistsStandingMotion.snapshot(player);
            if(ground.containsKey("locomotion_profile") && Objects.equals(ground.get("completed_clip_identity"),System.identityHashCode(clip))){
                ArcNativeFistsCompleteObserver.groundSkin(player,ground,bone,result);
                return;
            }
        }
        if(!active()||!nativeVisuals()||done||type!=dev.kosmx.playerAnim.api.TransformType.ROTATION
                ||!Set.of("body","torso","rightArm").contains(bone)||player!=Minecraft.getInstance().player)return;
        ArcNativeStaffTravelClientSegment.skin(player,clip,bone,type,result);
        var storm=com.atlanticpho.destiny2mod.client.animation.NativeStormsEdgeMotion.snapshot(player);
        var chaos=com.atlanticpho.destiny2mod.client.animation.NativeChaosReachMotion.snapshot(player);
        var staff=com.atlanticpho.destiny2mod.client.animation.NativeArcStaffStandingMotion.snapshot(player);
        var fists=com.atlanticpho.destiny2mod.client.animation.NativeFistsStandingMotion.snapshot(player);
        int identity=System.identityHashCode(clip);String kind;Map<String,Object> source;
        if(Objects.equals(storm.get("actual_completed_clip_identity"),identity)){kind="storm_arrival";source=storm;}
        else if(Objects.equals(chaos.get("completed_clip_identity"),identity)){kind="chaos_reach";source=chaos;}
        else if(Objects.equals(staff.get("completed_clip_identity"),identity)){kind="arc_staff_standing";source=staff;}
        else if(!fists.containsKey("locomotion_profile")&&Objects.equals(fists.get("completed_clip_identity"),identity)){kind="fists_standing";source=fists;}
        else if(completedStaffFrames.containsKey(identity)){kind="arc_staff_attack";source=completedStaffFrames.get(identity);}
        else return;
        if(kind.equals("fists_standing"))ArcNativeFistsCompleteObserver.standingSkin(player,source,identity,bone,new float[]{result.getX(),result.getY(),result.getZ()});
        if(kind.equals("storm_arrival"))ArcNativePixelObserver.actualBodyConsumed(source,identity);
        if(kind.equals("arc_staff_standing")||kind.equals("arc_staff_attack"))ArcStaffEnergyPixelObserver.skin(kind,source,identity);
        if(kind.equals("arc_staff_standing"))ArcNativeStaffClientSegment.actualStandingSkinConsumed(source,identity);
        if(kind.equals("arc_staff_attack"))ArcNativeStaffClientSegment.actualSkinConsumed(source,identity,bone,new float[]{result.getX(),result.getY(),result.getZ()});
        String key=kind+":"+source.get("cast")+":"+source.get("identity")+":"+player.level().getGameTime()+":"+bone;
        if(!nativeSampleKeys.add(key))return;
        if(!Float.isFinite(result.getX())||!Float.isFinite(result.getY())||!Float.isFinite(result.getZ())){
            serverFailure="Nonfinite actual Arc skin transform";return;}
        var row=new LinkedHashMap<String,Object>();row.put("kind",kind);row.put("bone",bone);row.put("client_tick",player.level().getGameTime());
        row.put("clip_identity",identity);row.put("rotation_radians",new float[]{result.getX(),result.getY(),result.getZ()});row.put("source",source);nativeSkin.add(row);
        double time=((Number)source.get(kind.equals("storm_arrival")?"source_time_ticks":"elapsed_ticks")).doubleValue();
        String scene=kind+"-"+source.get("cast")+"-"+(kind.equals("storm_arrival")?(time<14?"early":"late"):kind.equals("arc_staff_attack")?source.get("source_clip"):kind.endsWith("standing")?"standing":source.get("stage"));
        if(time>=4&&captureName==null&&nativePictures.add(scene))capture(scene);
    }
    @SuppressWarnings("unchecked") private static List<Map<String,Object>> nativeSources(String kind){
        return nativeSkin.stream().filter(r->r.get("kind").equals(kind)).map(r->(Map<String,Object>)r.get("source")).toList();
    }
    private static void check(boolean yes,String text){if(!yes)throw new IllegalStateException(text);checks.add(text);}
    private static int checkpointSequence;
    private static final List<Map<String,Object>> durablePhaseCheckpoints=new ArrayList<>();
    /** Preserve actual completed results across the observed render-thread crash.
     * This is an incomplete checkpoint, never a final receipt or a new sample. */
    private static void phaseCheckpoint(int from,int to){
        if(output==null||!prepared)return;
        try{
            var row=new LinkedHashMap<String,Object>();
            row.put("schema",1);row.put("status","in_progress_phase_checkpoint");row.put("complete",false);row.put("all_logic_passed",false);
            row.put("frozen_candidate_sha256",System.getProperty("destiny2mod.guardianFeedbackCandidate",""));
            row.put("frozen_plan_sha256",System.getProperty("destiny2mod.guardianFeedbackPlanSha256",""));
            row.put("from_phase",from);row.put("next_phase",to);row.put("cases",List.copyOf(completed));row.put("failed_cases",List.copyOf(failedCases));
            row.put("completed_native_features",List.copyOf(completedNativeFeatures));row.put("failed_native_features",List.copyOf(failedNativeFeatures));
            row.put("checks",List.copyOf(checks));row.put("server_snapshots",List.copyOf(evidence));row.put("storm_contacts",List.copyOf(stormContacts));
            row.put("storm_impact_results",List.copyOf(stormImpacts));row.put("network_arrivals",List.copyOf(arrivals));
            row.put("actual_native_skin_consumers",List.copyOf(nativeSkin));row.put("native_pose_stops",List.copyOf(nativeStops));
            row.put("actual_held_render_receipts",nativeRenders.stream().filter(r->r.has("kind")&&r.get("kind").getAsString().equals("held")).toList());
            row.put("actual_native_pixel_readbacks",ArcNativePixelObserver.rows());row.put("paid_audio_case_proofs",List.copyOf(paidAudioCaseProofs));
            row.put("actual_Staff_paid_server_origins",List.copyOf(staffPaidServerProofs));
            row.put("original_audio_layer_features",ArcNativeAudioLayerObserver.results(Set.copyOf(throwIdentities)));
            row.put("staff_native_attack_segment",staffSegmentReceipt);row.put("rift_native_field_segment",riftSegmentReceipt);
            row.put("staff_native_travel_segment",travelSegmentReceipt);row.put("flashbang_native_segment",flashbangSegmentReceipt);row.put("lightning_native_segment",lightningSegmentReceipt);row.put("arcbolt_native_segment",arcboltSegmentReceipt);row.put("pulse_native_W3_W4_segment",pulseSegmentReceipt);
            row.put("thunderclap_ABF6_body_segment",thunderclapSegmentReceipt);
            if(fistsCompleteSegmentReceipt!=null)row.put("fists_complete_lifetime_checkpoint","fists-complete-lifetime-terminal.json");
            row.put("thundercrash_start_six_source_layers",thunderStartReceipt);
            row.put("fists_start_six_source_layers",ArcNativeFistsStartObserver.receipt());
            row.put("fists_hand_four_source_layers",ArcNativeFistsHandObserver.receipt());
            if(nativePixels()){
                row.put("staff_native_energy_feature",ArcStaffEnergyPixelObserver.result());
                row.put("staff_native_base_surface_feature",ArcStaffSurfacePixelObserver.baseResult());
                row.put("staff_native_independent_layers_feature",ArcStaffSurfacePixelObserver.layersResult());
            }
            row.put("same_frame_final_source_pictures",List.copyOf(finalSourceFrames));row.put("visual_acceptance",false);row.put("audible_acceptance",false);
            Path path=output.resolve(String.format(java.util.Locale.ROOT,"phase-checkpoint-%03d-%d-to-%d.json",++checkpointSequence,from,to));
            Files.writeString(path,recordedJson(row),StandardOpenOption.CREATE_NEW);
            durablePhaseCheckpoints.add(Map.of("path",path.toString(),"from_phase",from,"next_phase",to,"final_acceptance",false));
        }catch(java.io.IOException error){throw new IllegalStateException("Cannot persist actual Arc phase checkpoint",error);}
    }
    private static void next(int value){int from=phase;phase=value;age=0;phaseCheckpoint(from,value);}
    private static void server(Consumer<ServerPlayer> work){var mc=Minecraft.getInstance();var server=mc.getSingleplayerServer();var id=mc.player.getUUID();
        server.execute(()->{try{var p=Objects.requireNonNull(server.getPlayerList().getPlayer(id));work.accept(p);latest=snapshot(p);}
            catch(Throwable error){serverFailure=error.toString();Destiny2Mod.LOGGER.error("[ArcIntegration] server",error);}});}
    private static final Set<Long> staffPaidProofKeys=java.util.concurrent.ConcurrentHashMap.newKeySet();
    private static final ConcurrentLinkedQueue<Map<String,Object>> staffPaidServerProofs=new ConcurrentLinkedQueue<>();
    /** Actual server paid origin, read from the exact current owner state. This
     * does not infer payment from the audio callback or an attack publication. */
    private static long paidStaffIdentity(ServerPlayer p){
        try{
            var states=(Map<?,?>)staticField(ArcClassAbilities.class,"STATES");var state=states.get(p.getUUID());
            if(state==null||field(state,"owner")!=p||field(state,"level")!=p.serverLevel()
                    ||field(state,"guardianClass")!=GuardianClass.HUNTER||field(state,"element")!=GuardianElement.ARC)return 0;
            long identity=((Number)field(state,"superCastIdentity")).longValue();
            if(GuardianActionIdentity.valid(identity)&&staffPaidProofKeys.add(identity)){
                var proof=new LinkedHashMap<String,Object>();proof.put("owner_id",p.getId());proof.put("owner_uuid",p.getUUID().toString());
                proof.put("owner_object_identity",System.identityHashCode(p));proof.put("level",p.level().dimension().location().toString());
                proof.put("server_tick",p.level().getGameTime());proof.put("identity",identity);proof.put("cast",GuardianActionIdentity.cast(identity));
                proof.put("inventory",3769507633L);proof.put("charge",p.getData(ModAttachmentTypes.SUPER_CHARGE.get()));
                proof.put("super_active",p.getData(ModAttachmentTypes.SUPER_ACTIVE.get()));proof.put("exact_owner_and_level_match",true);
                proof.put("actual_reader","ArcClassAbilities.State.superCastIdentity, after real paid F");staffPaidServerProofs.add(proof);
            }
            return identity;
        }catch(ReflectiveOperationException failure){throw new IllegalStateException("Actual Staff paid origin observer",failure);}
    }
    private static Snapshot snapshot(ServerPlayer p){
        var selected=NativeSuperAnimations.selected(p);int legacy=ArcSuperSelection.selected(p);
        long hash=selected!=null?selected.inventoryHash():switch(legacy){case 1->119041298L;case 2->3769507633L;case 3->1081893460L;default->119041299L;};
        var packet=GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.HUNTER_THROW);var legacyPacket=ArcClassAbilities.trackingAction(p);
        var arcPacket=GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.ARC);var fistsPacket=FistsAbilities.trackingAction(p);
        long paidInventory=0,paidIdentity=0;
        if(arcPacket!=null&&arcPacket.action()==15&&p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())>0){paidInventory=2708585279L;paidIdentity=arcPacket.instance();}
        else if(hash==119041298L&&fistsPacket!=null&&p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0&&p.getData(ModAttachmentTypes.SUPER_CHARGE.get())<FistsRules.CHARGE){paidInventory=hash;paidIdentity=fistsPacket.instance();}
        else if(hash==119041299L&&fistsPacket!=null&&p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0&&p.getData(ModAttachmentTypes.SUPER_CHARGE.get())<FistsRules.CHARGE){paidInventory=hash;paidIdentity=fistsPacket.instance();}
        else if(hash==1081893461L&&packet!=null&&selected!=null&&packet.action()==selected.action()&&p.getData(ModAttachmentTypes.SUPER_CHARGE.get())<FistsRules.CHARGE){paidInventory=hash;paidIdentity=packet.instance();}
        else if(hash==3769507633L&&GuardianLoadouts.isArc(p)&&p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())==GuardianClass.HUNTER
                &&p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0&&p.getData(ModAttachmentTypes.SUPER_CHARGE.get())<FistsRules.CHARGE){
            long actual=paidStaffIdentity(p);if(GuardianActionIdentity.valid(actual)){paidInventory=hash;paidIdentity=actual;}
        }
        int projectiles=0;for(var e:p.serverLevel().getAllEntities())if(e instanceof GuardianSkillProjectileEntity shot&&shot.getOwner()==p&&!shot.isRemoved()&&shot.inventoryHash()==NativeStormsEdge.INVENTORY)projectiles++;
        return new Snapshot(p.level().getGameTime(),generation,p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()).name(),hash,
            NativeSuperAnimations.available(p)?NativeSuperAnimations.choice(p):legacy,
            NativeMeleeAnimations.available(p)?NativeMeleeAnimations.choice(p):ArcLoadout.melee(p).ordinal(),
            p.getData(ModAttachmentTypes.SUPER_CHARGE.get()),p.getData(ModAttachmentTypes.SUPER_ACTIVE.get()),p.getData(ModAttachmentTypes.ARC_BUSY.get()),
            p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get()),packet==null?0:packet.action(),packet==null?0:packet.instance(),
            legacyPacket==null?0:legacyPacket.action(),legacyPacket==null?0:legacyPacket.instance(),p.getX(),p.getY(),p.getZ(),
            p.getYRot(),p.getXRot(),com.atlanticpho.destiny2mod.combat.NativeThirdPersonView.isShoulder(p),projectiles,
            NativeStormsEdge.state(p),target==null?-1:target.getHealth(),hidden==null?-1:hidden.getHealth(),
            hidden==null?-1:hidden.getBoundingBox().distanceToSqr(p.getBoundingBox().getCenter()),
            hidden!=null&&MeleeCombat.visible(p,p.getBoundingBox().getCenter(),hidden.getBoundingBox().getCenter()),paidInventory,paidIdentity);
    }
    private static void clearFixtures(ServerPlayer p){fixtures.forEach(Entity::discard);fixtures.clear();target=hidden=null;
        walls.forEach(at->p.serverLevel().setBlock(at,Blocks.AIR.defaultBlockState(),2));walls.clear();}
    private static boolean nonFixtureEntity(Entity entity){
        return !entity.isRemoved()&&!(entity instanceof Player)&&!fixtures.contains(entity);
    }
    /** Only the already-cleared validation corridor; preserve players and current fixtures. */
    private static void isolateFixtureCorridor(ServerPlayer p){
        isolateFixtureCorridor(p,FIXTURE_CORRIDOR);
    }
    private static void isolateFixtureCorridor(ServerPlayer p,AABB corridor){
        var level=p.serverLevel();var removed=new ArrayList<Map<String,Object>>();
        for(var entity:level.getEntities(p,corridor,ArcIntegrationClientSmoke::nonFixtureEntity)){
            removed.add(Map.of("id",entity.getId(),"type",EntityType.getKey(entity.getType()).toString(),"position",entity.position()));
            entity.discard();
        }
        var remaining=level.getEntities(p,corridor,ArcIntegrationClientSmoke::nonFixtureEntity).stream().map(Entity::getId).toList();
        fixtureIsolation.add(Map.of("server_tick",level.getGameTime(),
            "bounds",List.of(corridor.minX,corridor.minY,corridor.minZ,corridor.maxX,corridor.maxY,corridor.maxZ),
            "removed_entities",List.copyOf(removed),"remaining_non_fixture_ids",remaining));
        if(!remaining.isEmpty())throw new IllegalStateException("Non-fixture entities remain in isolated Arc corridor: "+remaining);
    }
    private static LivingEntity target(ServerPlayer p,Vec3 position){return target(p,position,EntityType.IRON_GOLEM);}
    private static LivingEntity target(ServerPlayer p,Vec3 position,EntityType<? extends Mob> type){var e=type.create(p.serverLevel());e.addTag("arc_integration_feedback");e.setNoAi(true);e.setNoGravity(true);e.setPos(position);
        e.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);e.setHealth(1000);p.serverLevel().addFreshEntity(e);fixtures.add(e);return e;}
    private static void targets(ServerPlayer p,double distance,boolean wall){clearFixtures(p);Vec3 origin=p.position();target=target(p,origin.add(0,0,distance));
        if(wall){double wallZ=Math.floor(origin.z+distance+2);
            // Keep the golem's .7 half width clear of the wall even after a
            // teleport changes the player's fractional block position.
            hidden=target(p,new Vec3(origin.x,origin.y,wallZ+2));for(int x=-4;x<=4;x++)for(int y=-1;y<=5;y++){
            var at=BlockPos.containing(origin.add(x,y,distance+2));walls.add(at);p.serverLevel().setBlock(at,Blocks.STONE_BRICKS.defaultBlockState(),2);}}
        generation++;
    }
    private static void setup(ServerPlayer p,GuardianClass kind){
        GuardianAbilities.cancel(p);clearFixtures(p);p.setGameMode(GameType.SURVIVAL);p.setInvulnerable(true);p.setNoGravity(false);
        p.getAbilities().flying=false;p.onUpdateAbilities();p.getInventory().clearContent();p.removeAllEffects();p.setHealth(p.getMaxHealth());
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),kind);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(kind,GuardianElement.ARC));
        p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),0);
        p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),0);p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),0);
        var level=p.serverLevel();level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
        level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,p.server);
        // This fixture's raised landing platform survives a client exit. Remove
        // that exact owned footprint as well as the in-process tracked blocks.
        for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++)level.setBlock(new BlockPos(x,88,z),Blocks.AIR.defaultBlockState(),2);
        for(int x=-1;x<=1;x++)for(int z=-1;z<=7;z++)level.setBlock(new BlockPos(x,95,z),Blocks.AIR.defaultBlockState(),2);
        for(int x=-8;x<=8;x++)for(int z=-4;z<=72;z++){
            level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);
            for(int y=80;y<87;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);
        }
        isolateFixtureCorridor(p);
        p.teleportTo(level,.5,80,.5,0,0);p.setDeltaMovement(Vec3.ZERO);
        GuardianMovementEvents.sync(p,"");GuardianAbilities.sync(p);preparedServer=true;generation++;
    }
    private static void select(int slot,int choice){NetworkHandler.sendToServer(new SkillSelectionPacket(GuardianSkillClient.elementalLoadout,slot,choice));}
    private static void click(KeyMapping key){KeyMapping.click(key.getKey());}
    private static boolean clientKind(GuardianClass kind){var p=Minecraft.getInstance().player;return p!=null&&p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())==kind
        &&GuardianSkillClient.loadout!=null&&GuardianSkillClient.loadout.guardianClass()==kind.ordinal();}
    private static boolean choices(int superChoice,int melee){var l=GuardianSkillClient.loadout;return l!=null&&l.superType()==superChoice&&l.melee()==melee;}
    private static java.util.concurrent.ExecutorService imageWriter;
    private static final List<java.util.concurrent.CompletableFuture<Void>> imageWrites=new ArrayList<>();
    private static final ConcurrentLinkedQueue<Map<String,Object>> actualImageWrites=new ConcurrentLinkedQueue<>();
    /** Read the real main target on this exact source frame. Only immutable
     * captured pixels cross to the writer; no worker touches a live target. */
    private static void queueScreenshot(Path path){
        long frame=com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.frame();
        var capturedPose=new LinkedHashMap<String,Object>();
        var mc=Minecraft.getInstance();
        if((ArcNativeFistsCompleteClientSegment.observer()!=null||thunderOnly())&&mc.player!=null){
            var motion=GuardianActionClient.motionFrame(mc.player,mc.getTimer().getGameTimeDeltaPartialTick(false));
            if(motion!=null){
                capturedPose.put("action",motion.definition().action());capturedPose.put("clip",motion.definition().clip());
                capturedPose.put("source_tick",motion.sample().time());capturedPose.put("weight",motion.sample().weight());
                for(String bone:List.of("torso","leftLeg","rightLeg")){
                    var position=motion.clip().sample(bone+".position",motion.sample().time());
                    if(position!=null)capturedPose.put(bone+".position",position.clone());
                }
            }
            if(thunderOnly())capturedPose.put("actual_flight_layers",com.atlanticpho.destiny2mod.client.animation.NativeThundercrashMotion.snapshot(mc.player));
        }
        long started=System.nanoTime();var image=Screenshot.takeScreenshot(Minecraft.getInstance().getMainRenderTarget());
        long readbackNanos=System.nanoTime()-started;
        java.util.concurrent.CompletableFuture<Void> task;
        try{
            if(imageWriter==null)imageWriter=java.util.concurrent.Executors.newSingleThreadExecutor(work->{
                var thread=new Thread(work,"ArcIntegration-image-writer");thread.setDaemon(true);return thread;
            });
            task=java.util.concurrent.CompletableFuture.runAsync(()->{
                long writeStarted=System.nanoTime();String failure=null;
                try(var captured=image){captured.writeToFile(path);}
                catch(Throwable error){failure=error.toString();throw new java.util.concurrent.CompletionException(error);}
                finally{var row=new LinkedHashMap<String,Object>();row.put("path",path.toString());row.put("source_capture_frame",frame);
                    if(!capturedPose.isEmpty())row.put("actual_capture_pose",capturedPose);
                    row.put("framebuffer_readback_nanos",readbackNanos);row.put("asynchronous_PNG_write_nanos",System.nanoTime()-writeStarted);
                    row.put("success",failure==null);if(failure!=null)row.put("error",failure);
                    row.put("same_frame_live_target_read",true);row.put("worker_reads_live_target",false);row.put("image_owned_and_closed_by_single_writer",true);
                    actualImageWrites.add(row);}
            },imageWriter);
        }catch(RuntimeException|Error schedulingFailure){image.close();throw schedulingFailure;}
        imageWrites.add(task);
    }
    /** Readiness only. It does not render, sample a source or wait on a worker. */
    public static boolean imageWritesIdle(){return captureName==null&&positiveSourceFrames.isEmpty()&&staffSourceFrames.isEmpty()
        &&imageWrites.stream().allMatch(java.util.concurrent.CompletableFuture::isDone);}
    private static Throwable finishImageWrites(Throwable error){
        for(var task:imageWrites)try{task.join();}catch(java.util.concurrent.CompletionException failure){
            var cause=new IllegalStateException("Actual screenshot PNG writer failed",failure.getCause());
            if(error==null)error=cause;else error.addSuppressed(cause);
        }
        if(imageWriter!=null)imageWriter.shutdown();return error;
    }
    private static void capture(String label){if(captureName==null){captureName=label;captureFrame=renderFrames;}}
    @SubscribeEvent public static void frame(RenderFrameEvent.Post event){if(Life.enabled()){Life.frames++;Life.ArrivalActive.frame();return;}if(!active()||done)return;renderFrames++;
        ArcNativeThunderclapClientSegment.frameCompleted();
        ArcNativeFistsCompleteClientSegment.completedRenderFrame();
        ArcNativeFlashbangClientSegment.completedRenderFrame();ArcNativeThundercrashStartObserver.frame();ArcNativeFistsStartObserver.frame();ArcNativeFistsHandObserver.frame();
        if(minorBatch!=null)minorBatch.endFrame();
        if(nativeAssets())try{for(var row:ArcNativeRenderObserver.capture())if(nativeRenderKeys.add(row.toString()))nativeRenders.add(row);}
            catch(Throwable error){finish(error);return;}
        if(!positiveSourceFrames.isEmpty()||!staffSourceFrames.isEmpty())try{
            var triggers=new ArrayList<Map<String,Object>>();while(!positiveSourceFrames.isEmpty())triggers.add(positiveSourceFrames.remove());
            var staffTriggers=new ArrayList<Map<String,Object>>();while(!staffSourceFrames.isEmpty())staffTriggers.add(staffSourceFrames.remove());
            long actualFrame=com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.frame();var path=output.resolve("native-final-frame-"+actualFrame+".png");
            queueScreenshot(path);
            pictures.add(path.toString());finalSourceFrames.add(Map.of("path",path.toString(),"capture_render_frame",actualFrame,"actual_positive_material_triggers",List.copyOf(triggers),"actual_Staff_source_draw_triggers",List.copyOf(staffTriggers),"visual_acceptance",false));
        }catch(Throwable error){finish(error);return;}
        if(captureName==null||renderFrames<captureFrame+2)return;
        try{var path=output.resolve(captureName+".png");queueScreenshot(path);pictures.add(path.toString());captureName=null;}
        catch(Throwable error){finish(error);}
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(Life.enabled()){Life.tick();return;}
        if(!active()||done)return;var mc=Minecraft.getInstance();mc.options.pauseOnLostFocus=false;mc.noRender=false;
        try{
            if(serverFailure!=null)throw new IllegalStateException(serverFailure);
            if(++startup>(minorOnly()?11500:6000))throw new IllegalStateException("Arc integration startup/total timeout phase="+phase);
            if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
            if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){
                if(!worldRequested&&mc.screen instanceof net.minecraft.client.gui.screens.TitleScreen){worldRequested=true;
                    mc.createWorldOpenFlows().openWorld(System.getProperty("destiny2mod.arcIntegrationWorld","heat-preview"),()->serverFailure="Cannot open isolated Arc integration world");}
                return;
            }
            if(mc.getOverlay()!=null)return;if(fistsCompleteSegment==null||!fistsCompleteSegment.preservesLifecycleScreen())mc.setScreen(null);mc.options.hideGui=false;
            if(!prepared){
                prepared=true;var game=mc.gameDirectory.toPath().toAbsolutePath().normalize();
                check(game.startsWith(Path.of("E:/destiny2mod-workspace/validation/runs").toAbsolutePath().normalize()),"isolated managed validation client");
                check(mc.getSingleplayerServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().startsWith(game.resolve("saves")),"isolated validation save");
                output=Path.of(System.getProperty("destiny2mod.arcIntegrationEvidence",System.getProperty("destiny2mod.guardianFeedbackOutput",game.resolve("arc-integration-evidence").toString())));Files.createDirectories(output);
                mc.options.setCameraType(nativeVisuals()?CameraType.THIRD_PERSON_BACK:CameraType.FIRST_PERSON);mc.options.renderDistance().set(4);mc.options.framerateLimit().set(60);
                mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
                readNativeRequirements();ArcNativeAudioLayerObserver.begin();installAudioProbes();
                if(minorOnly()){
                    minorBatch=new ArcMinorPhotonBatch(new ArcMinorPhotonBatch.Host(){
                        public void setupCase(GuardianClass kind,long item,boolean amplified,boolean longSlam,java.util.function.BiConsumer<UUID,Set<UUID>> ready){
                            server(p->{setup(p,kind);GuardianSkillSelection.sync(p);
                                p.getFoodData().setFoodLevel(20);
                                if(item==1232050830L){p.setData(ModAttachmentTypes.AMPLIFIED.get(),amplified?250:0);p.teleportTo(p.serverLevel(),.5,80,.5,0,-12);}
                                double offset=item==2708585276L||item==2708585277L?13:item==1232050830L?7
                                        :item==1232050831L?com.atlanticpho.destiny2mod.ability.ArcAbilityRules.CHAIN_RANGE:2;
                                var landing=p.position();
                                if(item==2708585276L&&longSlam){
                                    // Normal sprint and jump on this runway leave a 16-block drop to the existing targets.
                                    for(int x=-1;x<=1;x++)for(int z=-1;z<=7;z++){
                                        var at=new BlockPos(x,95,z);p.serverLevel().setBlock(at,Blocks.SMOOTH_STONE.defaultBlockState(),2);walls.add(at);
                                    }
                                    p.teleportTo(p.serverLevel(),.5,96,.5,0,0);
                                }
                                var primary=target(p,landing.add(0,0,offset));var second=target(p,landing.add(1.4,0,offset+2));
                                ready.accept(p.getUUID(),Set.of(primary.getUUID(),second.getUUID()));});
                        }
                        public void captureFrame(String label){capture(label);}
                    },output,requiredNativeFeatures);
                    next(89);
                }else if(grenadeOnly()){
                    grenadeBatch=new ArcGrenadeBatchClient(new ArcGrenadeBatchClient.Host(){
                        public void setupCase(GuardianClass kind,long inventory,java.util.function.BiConsumer<UUID,Set<UUID>> ready){
                            server(p->{setup(p,kind);
                                // Put the Skip seed on the floor before the first target so its seekers have flight distance.
                                p.teleportTo(p.serverLevel(),.5,80,.5,0,inventory==146194908L?38:5);
                                targets(p,9,false);var far=target(p,p.position().add(0,0,14));var near=target(p,p.position().add(0,0,5));
                                ready.accept(p.getUUID(),Set.of(target.getUUID(),far.getUUID(),near.getUUID()));});
                        }
                        public void captureFrame(String label){capture(label);}
                    },output,requiredNativeFeatures);
                    next(88);
                }else if(thunderOnly()){check(requiredNativeFeatures.equals(Set.of(ArcNativeThundercrashClientSegment.FEATURE)),"Exact Thundercrash full phase plan required");startThunderSegment();}
                else if(fistsOnly()){
                    if(needsFistsComplete())startFistsCompleteSegment();
                    else{
                        check(requiredNativeFeatures.equals(Set.of(ArcNativeStaffTravelClientSegment.FEATURE)),"Standalone continuation requires the exact Staff travel plan");
                        startTravelSegment();
                    }
                }else{server(p->{setup(p,GuardianClass.HUNTER);targets(p,8,true);});next(0);}
                return;
            }
            if(staffSegment!=null&&!staffSegment.done())staffSegment.tick();
            ArcStaffEnergyPixelObserver.tick();
            if(riftSegment!=null&&!riftSegment.done())riftSegment.tick();
            if(travelSegment!=null&&!travelSegment.done())travelSegment.tick();
            if(flashbangSegment!=null&&!flashbangSegment.done())flashbangSegment.tick();
            if(lightningSegment!=null&&!lightningSegment.done())lightningSegment.tick();
            if(thunderclapSegment!=null&&!thunderclapSegment.done())thunderclapSegment.tick();
            if(thunderSegment!=null&&!thunderSegment.done())thunderSegment.tick();
            if(arcboltSegment!=null&&!arcboltSegment.done())arcboltSegment.tick();
            if(pulseSegment!=null&&!pulseSegment.done())pulseSegment.tick();
            if(fistsCompleteSegment!=null&&!fistsCompleteSegment.done())fistsCompleteSegment.tick();
            ArcNativeThundercrashStartObserver.tick();ArcNativeFistsStartObserver.tick();ArcNativeFistsHandObserver.tick();
            if(minorOnly()){
                minorBatch.tick();
                if(minorBatch.done()){for(var row:minorBatch.results())recordNextNativeFeature(row,89);finish(null);}
                return;
            }
            if(grenadeOnly()){
                grenadeBatch.tick();
                if(grenadeBatch.done()){
                    for(var row:grenadeBatch.results())recordNextNativeFeature(row,88);
                    finish(null);
                }
                return;
            }
            age++;if(age>(phase==86?3300:phase==80&&Boolean.getBoolean("destiny2mod.staffAllCombos")?3000:phase==61?2800:phase==70?950:450))throw new IllegalStateException("Arc integration phase timeout "+phase+" state="+latest);
            server(p->{});var s=latest;if(s==null||!preparedServer)return;
            ArcNativeAudioLayerObserver.paidSnapshot(s.paidAudioInventory(),s.paidAudioIdentity());
            ArcNativeThundercrashStartObserver.serverSnapshot(s.tick(),s.paidAudioInventory(),s.paidAudioIdentity(),s.charge(),s.active());
            ArcNativeFistsStartObserver.serverSnapshot(s.tick(),s.paidAudioInventory(),s.paidAudioIdentity(),s.charge(),s.active());
            ArcNativeFistsHandObserver.serverSnapshot(s.tick(),s.paidAudioInventory(),s.paidAudioIdentity(),s.charge(),s.active());
            if(s.tick()!=lastEvidence&&age%5==0){lastEvidence=s.tick();evidence.add(s);}
            if(phase==7&&(s.classAction()==29||s.classAction()==30||s.classAction()==GuardianActionPacket.ARC_STAFF_SWEEP_REVERSE||s.classAction()==GuardianActionPacket.ARC_STAFF_AIR_SLAM))staffAttackSeen=true;
            if(phase==32&&s.paidAudioInventory()==AUDIO[audioIndex]&&GuardianActionIdentity.valid(s.paidAudioIdentity())){
                audioPaid=true;paidAudioCasts.add(GuardianActionIdentity.cast(s.paidAudioIdentity()));}
            if(captureName!=null)return;
            switch(phase){
                case 0->{if(age<20||!clientKind(GuardianClass.HUNTER))return;select(0,2);next(1);}
                case 1->{if(age<8||s.superHash()!=NativeStormsEdge.INVENTORY||SuperClient.importedSelection()==null||SuperClient.importedSelection().inventoryHash()!=NativeStormsEdge.INVENTORY)return;
                    check(s.charge()==FistsRules.CHARGE,"first Storm's Edge starts with full paid charge");throwNumber=1;throwOrigin=new Vec3(s.x(),s.y(),s.z());click(SuperClient.SUPER);next(2);}
                case 2->{
                    if(s.identity()>0&&s.action()==GuardianActionPacket.NATIVE_STORMS_EDGE)throwIdentities.add(s.identity());
                    for(var contact:stormContacts)if(throwIdentities.contains(((Number)contact.get("identity")).longValue())&&contact.get("chosen_destination")==null)
                        throw new IllegalStateException("Actual Storm's Edge contact rejected every safe destination: "+contact);
                    boolean arrived=s.targetHealth()<1000&&(throwNumber==3?s.storm()==null:s.storm()!=null&&s.storm().ready()&&s.storm().throwsRemaining()==3-throwNumber);
                    if(!arrived||s.busy()>0||age<36)return;
                    if(nativeVisuals()&&throwNumber==3){
                        var last=com.atlanticpho.destiny2mod.client.animation.NativeStormsEdgeMotion.snapshot(mc.player);
                        if(!Boolean.TRUE.equals(last.get("stopped")))return;
                        check(Boolean.TRUE.equals(last.get("consumed")),"third throw exhausted its budget but completed actual source arrival skin playback");
                        check("source_end".equals(last.get("reason")),"third arrival completed its independent full source clock instead of being cut by server expiry");
                        nativeStops.add(last);
                        if(nativeAssets()){
                            var particles=com.atlanticpho.destiny2mod.client.render.NativeStormsEdgeParticlePresentation.snapshot(mc.player);
                            if(!Boolean.TRUE.equals(particles.get("stopped"))||!ArcNativeRenderObserver.arrivalRenderRetired(throwIdentities))return;
                            check(true,"third arrival source stop retired its actual held capture and particle collector");nativeStops.add(particles);
                        }
                    }
                    Vec3 serverPosition=new Vec3(s.x(),s.y(),s.z()),clientPosition=mc.player.position();
                    // The server snapshot and client packet are asynchronous; allow ordinary
                    // gravity settling, but require the real client to arrive at the server.
                    if(clientPosition.distanceTo(serverPosition)>.75)return;
                    check(serverPosition.distanceTo(throwOrigin)>3&&clientPosition.distanceTo(throwOrigin)>3,"throw "+throwNumber+" actually teleported both server and network client player");
                    double radius=NativeSuperGameplay.profile(NativeStormsEdge.INVENTORY).radius();
                    var impact=stormImpacts.stream().filter(r->throwIdentities.contains(r.identity())&&r.actualAfterDamage().generation()==s.generation()).reduce((a,b)->b).orElseThrow();
                    var damage=impact.actualAfterDamage();
                    // Air arrivals can fall or be pushed before this network convergence check.
                    // Radius and cover belong to the actual damage instant, not that later position.
                    check(damage.hiddenDistanceSquared()>=0&&damage.hiddenDistanceSquared()<=radius*radius&&!damage.hiddenVisible(),"throw "+throwNumber+" wall target is inside the real arrival radius and occluded");
                    check(damage.targetHealth()<1000&&damage.hiddenHealth()==1000&&s.hiddenHealth()==1000,"throw "+throwNumber+" arrival damage respected the real wall");
                    arrivals.add(new Arrival(throwNumber,s.tick(),mc.level.getGameTime(),serverPosition,clientPosition,damage.hiddenDistanceSquared(),damage.hiddenVisible()));
                    check(s.charge()<FistsRules.CHARGE/2&&s.projectiles()==0,"throw "+throwNumber+" retained one paid budget and consumed its carrier");
                    if(throwNumber<3){if(throwNumber==1)capture("storms-edge-first-arrival-budget");server(p->{targets(p,8,true);
                        if(nativeVisuals()&&throwNumber==1){target.setPos(target.position().add(0,3,0));hidden.setPos(hidden.position().add(0,3,0));
                            float pitch=-(float)Math.toDegrees(Math.atan2(target.getY()+target.getBbHeight()/2.0-p.getEyeY(),8));
                            p.connection.teleport(p.getX(),p.getY(),p.getZ(),0,pitch);
                        }else if(nativeVisuals())p.connection.teleport(p.getX(),p.getY(),p.getZ(),0,0);
                    });next(3);}
                    else{check(throwIdentities.size()==3,"three normal F inputs used three distinct server actions");
                        if(nativeVisuals()){
                            var source=nativeSources("storm_arrival");
                            check(source.stream().map(r->r.get("cast")).distinct().count()==3,"three paid/recast arrival identities reached actual native skin transforms");
                            check(source.stream().map(r->r.get("source_bank_row")).collect(java.util.stream.Collectors.toSet()).containsAll(Set.of(2134,2141)),"real support and airborne arrivals consumed both original bank branches");
                            if(nativeAssets())for(long cast:throwIdentities){
                                check(nativeRenders.stream().anyMatch(r->r.get("kind").getAsString().equals("held")&&r.get("cast").getAsLong()==cast
                                    &&r.get("model").getAsString().equals("80C35066")&&r.get("submittedPasses").getAsInt()>0),"actual source arrival dagger submitted for cast "+cast);
                                check(nativeRenders.stream().anyMatch(r->r.get("kind").getAsString().equals("particle")
                                    &&r.getAsJsonObject("cast").get("cast").getAsLong()==cast&&r.get("cpuLive").getAsInt()>0&&r.get("rasterDraws").getAsInt()>0
                                    &&r.getAsJsonArray("cpuTags").toString().contains("80C34A99")&&r.getAsJsonArray("rasterTags").toString().contains("80C34A95")),"actual original arrival visible category7 Work3 particle CPU records and material raster submitted for cast "+cast);
                                check(nativeRenders.stream().anyMatch(r->r.get("kind").getAsString().equals("particle")
                                    &&r.getAsJsonObject("cast").get("cast").getAsLong()==cast&&r.get("cpuLive").getAsInt()>0&&r.get("rasterDraws").getAsInt()>0
                                    &&r.getAsJsonArray("cpuTags").toString().contains("80C34AB7")&&r.getAsJsonArray("rasterTags").toString().contains("80C34AB6")),"actual original Work8 particle80C34AB7 CPU80C34AB3 and material80C34AB6 raster submitted for cast "+cast);
                            }
                            if(nativePixels())for(long cast:throwIdentities){
                                check(ArcNativePixelObserver.changed(cast,"80C34AB6"),"actual original Work8 geometry1 draw changed real HDR framebuffer RGB pixels for cast "+cast);
                                check(ArcNativePixelObserver.normalWork8WithSocket(cast),"normal-view Work8 positive RGB used original indexed geometry and the same actual skin/body/socket2 cast frame for cast "+cast);
                            }
                            if(nativeAssets()){
                                check(nativeRenders.stream().filter(r->r.get("kind").getAsString().equals("held"))
                                    .allMatch(r->r.get("sourceTime").getAsDouble()<35.0*20/30),"actual arrival dagger draws end at original clip frame35 event");
                                check(source.stream().anyMatch(r->((Number)r.get("source_time_ticks")).doubleValue()>24),"actual arrival body continues beyond the original dagger destroy event");
                            }
                        }
                        completed.add("storms_edge_three_real_F_throws");select(0,0);select(3,1);next(4);}
                }
                case 3->{if(age<10||s.storm()==null||!s.storm().ready()||!NativeStormsEdgeClient.ready()||s.targetHealth()!=1000)return;
                    throwNumber++;throwOrigin=new Vec3(s.x(),s.y(),s.z());click(SuperClient.SUPER);next(2);}
                case 45->{if(age<20||!clientKind(GuardianClass.HUNTER)||!s.kind().equals(GuardianClass.HUNTER.name()))return;
                    select(0,0);select(3,1);next(4);}
                case 4->{if(age<10||s.superChoice()!=0||s.meleeChoice()!=1||!choices(0,1))return;
                    server(p->{GuardianAbilities.cancel(p);p.teleportTo(p.serverLevel(),.5,80,.5,0,0);p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),0);targets(p,2.3,false);GuardianAbilities.sync(p);});next(5);}
                case 5->{if(age<15||s.charge()!=FistsRules.CHARGE||AbilityClient.arcBusy())return;click(SuperClient.SUPER);next(6);}
                case 6->{if(age<(nativeAssets()?110:40)||s.active()<=0||s.busy()>0)return;
                    if(nativeAssets()){
                        var poses=nativeSources("arc_staff_standing");
                        check(!poses.isEmpty()&&poses.stream().anyMatch(r->((Number)r.get("elapsed_ticks")).doubleValue()>70),"actual paid Staff standing source skin continues beyond one original loop and idle heartbeat");
                        check(poses.stream().map(r->r.get("last_publication_tick")).distinct().count()>1,"real Staff idle publications retain the same standing activity clock");
                    }
                    check(s.meleeChoice()==1,"Disorienting Blow stays selected during Arc Staff");click(AbilityClient.MELEE);next(7);}
                case 7->{if(age<23)return;check(staffAttackSeen&&s.targetHealth()<1000,"actual C binding dispatched an Arc Staff attack and hit a real target");
                    check(s.meleeCooldown()==0&&s.active()>0,"Arc Staff C did not consume the selected ordinary melee");check(nativeSources("arc_staff_attack").stream().anyMatch(r->"80A8A972".equals(r.get("source_clip"))),"normal C consumed the original ground secondary A972 in actual skin");
                    capture("arc-staff-after-C-attack");completed.add("arc_staff_C_disorienting_selection");if(nativeAssets())startStaffSegment();else afterStaffSegment();}
                case 60->{if(staffSegment==null||!staffSegment.done())return;staffSegmentReceipt=staffSegment.receipt();
                    if(nativePixels())ArcStaffEnergyPixelObserver.expect(staffSegmentReceipt);
                    var failure=staffSegment.failure();staffSegment.close();staffSegment=null;check(failure==null,"actual one-paid Staff seven source attack clips: "+failure);
                    completedNativeFeatures.add("arc_staff_native_seven_attack_clips");afterStaffSegment();}
                case 50->{if(age<20||!clientKind(GuardianClass.TITAN)||!s.kind().equals(GuardianClass.TITAN.name()))return;select(0,0);next(51);}
                case 51->{if(age<10||s.superHash()!=119041299L||s.superChoice()!=0||s.charge()!=FistsRules.CHARGE)return;if(nativeAssets()){ArcNativeFistsStartObserver.arm(s.tick(),s.charge(),s.active());ArcNativeFistsHandObserver.arm(s.tick(),s.charge(),s.active());}click(SuperClient.SUPER);next(52);}
                case 52->{if(age<160)return;
                    check(s.active()>0&&s.paidAudioInventory()==119041299L&&GuardianActionIdentity.valid(s.paidAudioIdentity()),"additional Fists standing check used a real paid F input and live authority cast");
                    var poses=nativeSources("fists_standing");long cast=GuardianActionIdentity.cast(s.paidAudioIdentity());
                    boolean idleLoopObserved=poses.stream().anyMatch(r->((Number)r.get("cast")).longValue()==cast&&((Number)r.get("elapsed_ticks")).doubleValue()>115);
                    // The real action13 publication begins after paid cast startup.
                    // Retain the original >115 source-tick requirement; bounded
                    // waiting does not count startup as an already rendered loop.
                    if(!idleLoopObserved&&age<300)return;
                    check(idleLoopObserved,"actual paid Fists standing main source skin continues beyond its 165-frame loop");
                    check(poses.stream().map(r->r.get("last_publication_tick")).distinct().count()>1,"real Fists idle publications retain one source activity clock");
                    if(ArcNativeFistsStartObserver.attempted())ArcNativeFistsStartObserver.finish();
                    if(ArcNativeFistsHandObserver.attempted())ArcNativeFistsHandObserver.finish();
                    completedNativeFeatures.add("arc_fists_native_standing");afterFistsStanding();}
                case 61->{if(fistsCompleteSegment==null||!fistsCompleteSegment.done())return;fistsCompleteSegmentReceipt=fistsCompleteSegment.receipt();
                    ArcNativeStandaloneReceipt.save("fists-complete-lifetime",fistsCompleteSegmentReceipt);fistsCompleteSegment.close();fistsCompleteSegment=null;
                    recordNextNativeFeature(fistsCompleteSegmentReceipt,61);
                    if(fistsOnly())afterSelectedFists(null);else{server(p->setup(p,GuardianClass.TITAN));next(30);}}
                case 30->{GuardianClass kind=AUDIO[audioIndex]==1081893461L?GuardianClass.WARLOCK:GuardianClass.TITAN;if(age<20||!clientKind(kind)||!s.kind().equals(kind.name()))return;
                    if(AUDIO[audioIndex]==2708585279L)select(3,1);else select(0,1);next(31);}
                case 31->{boolean clap=AUDIO[audioIndex]==2708585279L;
                    if(age<10||GuardianSkillClient.loadout==null||(clap?(s.meleeChoice()!=1||GuardianSkillClient.loadout.melee()!=1):(s.superHash()!=AUDIO[audioIndex]||GuardianSkillClient.loadout.superType()!=1)))return;
                    if(nativeAssets()&&AUDIO[audioIndex]==119041298L)ArcNativeThundercrashStartObserver.arm(s.tick(),s.charge(),s.active());
                    audioPaid=false;paidAudioCasts.clear();if(clap){AbilityClient.MELEE.setDown(true);click(AbilityClient.MELEE);}else click(SuperClient.SUPER);next(32);}
                case 32->{if(AUDIO[audioIndex]==119041298L&&ArcNativeThundercrashStartObserver.attempted()){
                        for(var source:audioEvents)if(source.inventory()==119041298L&&source.phase().equals("start")){
                            boolean nonzero=pcm.stream().anyMatch(r->r.playback()==source.playback()&&r.owner()==source.owner()&&r.sequence()==source.sequence()&&r.work()==source.work()&&r.bytes()>0&&r.nonzero()>0);
                            ArcNativeThundercrashStartObserver.audioEvidence(source.owner(),source.identity(),source.sequence(),source.work(),source.playback(),nonzero);
                        }
                        if(ArcNativeThundercrashStartObserver.shouldRequestStop()){
                            ArcNativeThundercrashStartObserver.stopRequested();
                            NetworkHandler.sendToServer(new GuardianLoadoutRequest(GuardianLoadoutRequest.ELEMENT,0,GuardianElement.SOLAR.ordinal()));
                        }
                    }
                    if(AUDIO[audioIndex]==2708585279L&&age==22)AbilityClient.MELEE.setDown(false);
                    if(nativeVisuals()&&AUDIO[audioIndex]==1081893461L){if(age==40)mc.options.keyUp.setDown(true);if(age==58)mc.options.keyUp.setDown(false);}
                    if(age<110)return;long inventory=AUDIO[audioIndex];check(audioPaid,"real server paid Arc audio activation "+inventory);
                    var starts=audioEvents.stream().filter(e->e.inventory()==inventory&&e.phase().equals("start")).toList();
                    check(starts.size()==1,"one original Arc source dispatch for paid action "+inventory);
                    var start=starts.getFirst();check(paidAudioCasts.contains(GuardianActionIdentity.cast(start.identity())),"Arc source dispatch belongs to this actual paid server cast "+inventory);
                    check(pcm.stream().anyMatch(r->r.playback()==start.playback()&&r.owner()==start.owner()&&r.sequence()==start.sequence()&&r.work()==start.work()&&r.bytes()>0&&r.nonzero()>0),"actual MC AudioStream returned nonzero PCM for this paid owner and source Work "+inventory);
                    if(nativeVisuals()&&inventory==1081893461L){
                        var source=nativeSources("chaos_reach");
                        check(source.stream().anyMatch(r->"entry".equals(r.get("stage")))&&source.stream().anyMatch(r->"sustain".equals(r.get("stage"))),"paid Chaos entry and sustained source poses reached actual skin consumer");
                        check(source.stream().anyMatch(r->{var v=(float[])r.get("MC_engine4_intent");return v!=null&&(Math.abs(v[0])>.1||Math.abs(v[1])>.1);}),"real movement input reached original Chaos direction filters");
                    }
                    paidAudioCaseProofs.add(Map.of("inventory",inventory,"start",start,"paid_casts",Set.copyOf(paidAudioCasts),"matching_nonzero_PCM",pcm.stream().filter(r->r.playback()==start.playback()&&r.owner()==start.owner()&&r.sequence()==start.sequence()&&r.work()==start.work()&&r.nonzero()>0).toList()));
                    completed.add("arc_source_audio_"+inventory);audioIndex++;
                    if(audioIndex==AUDIO.length){server(p->GuardianAbilities.cancel(p));next(40);}
                    else{server(p->setup(p,AUDIO[audioIndex]==1081893461L?GuardianClass.WARLOCK:GuardianClass.TITAN));next(30);}}
                case 40->{if(age<15||s.active()>0||s.busy()>0||NativeStormsEdgeClient.remaining()>0)return;check(completed.size()+failedCases.size()==5,"all five frozen Arc integration cases attempted");
                    if(nativeAssets())check(priorFistsFeatureCensus()==2,"additional real paid Staff attacks and Fists standing features attempted separately from the five Arc cases");
                    if(nativeAssets())startRiftSegment();else finish(null);}
                case 70->{if(riftSegment==null||!riftSegment.done())return;riftSegmentReceipt=riftSegment.receipt();riftSegment.close();riftSegment=null;
                    for(Object value:(List<?>)riftSegmentReceipt.get("additional_native_results")){var row=(Map<?,?>)value;var name=String.valueOf(row.get("case"));
                        if(Boolean.TRUE.equals(row.get("all_logic_passed")))completedNativeFeatures.add(name);else failedNativeFeatures.add(new FailedCase(name,70,String.valueOf(row.get("failure"))));}
                    check(priorFistsFeatureCensus()==4,"four additional native features recorded separately from frozen core5");
                    // The original four feature results are finalized first.
                    // Staff VFX has its own outcome; it cannot fail the already
                    // accepted seven-attack skin/mesh feature or any core case.
                    if(nativePixels()){
                        var energy=ArcStaffEnergyPixelObserver.result();
                        if(Boolean.TRUE.equals(energy.get("all_logic_passed")))completedNativeFeatures.add(ArcStaffEnergyPixelObserver.FEATURE);
                        else failedNativeFeatures.add(new FailedCase(ArcStaffEnergyPixelObserver.FEATURE,70,String.valueOf(energy.get("failure"))));
                        for(var surface:List.of(ArcStaffSurfacePixelObserver.baseResult(),ArcStaffSurfacePixelObserver.layersResult())){
                            String name=String.valueOf(surface.get("case"));
                            if(Boolean.TRUE.equals(surface.get("all_logic_passed")))completedNativeFeatures.add(name);
                            else failedNativeFeatures.add(new FailedCase(name,70,String.valueOf(surface.get("failure"))));
                        }
                    }
                    startTravelSegment();}
                case 80->{if(travelSegment==null||!travelSegment.done())return;travelSegmentReceipt=travelSegment.receipt();travelSegment.close();travelSegment=null;
                    ArcNativeStandaloneReceipt.save("staff-native-travel",travelSegmentReceipt);
                    recordNextNativeFeature(travelSegmentReceipt,80);if(fistsOnly())finish(null);else startFlashbangSegment();}
                case 81->{if(flashbangSegment==null||!flashbangSegment.done())return;flashbangSegmentReceipt=flashbangSegment.receipt();flashbangSegment.close();flashbangSegment=null;
                    recordNextNativeFeature(flashbangSegmentReceipt,81);startLightningSegment();}
                case 84->{if(age==20)capture("arcbolt-normal-paid-primary-source");
                    if(arcboltSegment==null||!arcboltSegment.done())return;arcboltSegmentReceipt=arcboltSegment.receipt();ArcNativeStandaloneReceipt.save("arcbolt-native-primary",arcboltSegmentReceipt);arcboltSegment.close();arcboltSegment=null;
                    recordNextNativeFeature(arcboltSegmentReceipt,84);startPulseSegment();}
                case 86->{if(thunderSegment==null||!thunderSegment.done())return;thunderSegmentReceipt=thunderSegment.receipt();ArcNativeStandaloneReceipt.save("thundercrash-complete",thunderSegmentReceipt);thunderSegment.close();thunderSegment=null;recordNextNativeFeature(thunderSegmentReceipt,86);finish(null);}
                case 85->{if(pulseSegment==null||!pulseSegment.done())return;pulseSegmentReceipt=pulseSegment.receipt();ArcNativeStandaloneReceipt.save("pulse-native-w3-w4",pulseSegmentReceipt);pulseSegment.close();pulseSegment=null;
                    recordNextNativeFeature(pulseSegmentReceipt,85);finish(null);}
                case 82->{if(age==60)capture("arc-lightning-normal-paid-source");
                    if(lightningSegment==null||!lightningSegment.done())return;lightningSegmentReceipt=lightningSegment.receipt();lightningSegment.close();lightningSegment=null;
                    recordNextNativeFeature(lightningSegmentReceipt,82);startThunderclapSegment();}
                case 83->{if(thunderclapSegment==null||!thunderclapSegment.done())return;thunderclapSegmentReceipt=thunderclapSegment.receipt();thunderclapSegment.close();thunderclapSegment=null;
                    recordNextNativeFeature(thunderclapSegmentReceipt,83);startArcboltSegment();}
                default->throw new IllegalStateException("Unknown Arc integration phase");
            }
        }catch(Throwable error){if(!continueAfterCaseFailure(error))finish(error);}
    }
    /** Independent cases keep their failures and still run the remaining real actions. */
    private static boolean continueAfterCaseFailure(Throwable error){
        if(phase==61&&fistsCompleteSegment!=null){fistsCompleteSegment.failed(error);fistsCompleteSegmentReceipt=fistsCompleteSegment.receipt();
            ArcNativeStandaloneReceipt.save("fists-complete-lifetime",fistsCompleteSegmentReceipt);recordNextNativeFeature(fistsCompleteSegmentReceipt,61);
            fistsCompleteSegment.close();fistsCompleteSegment=null;serverFailure=null;captureName=null;
            if(fistsOnly())afterSelectedFists(error);else{server(p->setup(p,GuardianClass.TITAN));next(30);}return true;}
        boolean storm=phase>=0&&phase<=3,staff=phase>=4&&phase<=7||phase==45,audio=phase>=30&&phase<=32,fists=phase>=50&&phase<=52,staffExtra=phase==60;
        var mc=Minecraft.getInstance();if(!preparedServer||mc.player==null||mc.level==null||mc.getSingleplayerServer()==null||!storm&&!staff&&!audio&&!fists&&!staffExtra)return false;
        if(staffExtra){failedNativeFeatures.add(new FailedCase("arc_staff_native_seven_attack_clips",phase,error.toString()));
            if(staffSegment!=null){staffSegmentReceipt=staffSegment.receipt();if(nativePixels())ArcStaffEnergyPixelObserver.expect(staffSegmentReceipt);staffSegment.close();staffSegment=null;}serverFailure=null;captureName=null;afterStaffSegment();return true;}
        if(fists){failedNativeFeatures.add(new FailedCase("arc_fists_native_standing",phase,error.toString()));
            if(ArcNativeFistsStartObserver.attempted())ArcNativeFistsStartObserver.finish(error.toString());
            if(ArcNativeFistsHandObserver.attempted())ArcNativeFistsHandObserver.finish();
            Destiny2Mod.LOGGER.error("[ArcIntegration] additional native Fists check failed",error);serverFailure=null;captureName=null;
            afterFistsStanding();return true;}
        String name=storm?"storms_edge_three_real_F_throws":staff?"arc_staff_C_disorienting_selection":"arc_source_audio_"+AUDIO[audioIndex];
        failedCases.add(new FailedCase(name,phase,error.toString()));Destiny2Mod.LOGGER.error("[ArcIntegration] case failed; continuing: "+name,error);
        serverFailure=null;captureName=null;AbilityClient.MELEE.setDown(false);SuperClient.SUPER.setDown(false);
        if(storm){server(p->setup(p,GuardianClass.HUNTER));next(45);}
        else if(staff){if(nativeAssets())startStaffSegment();else afterStaffSegment();}
        else if(++audioIndex<AUDIO.length){server(p->setup(p,AUDIO[audioIndex]==1081893461L?GuardianClass.WARLOCK:GuardianClass.TITAN));next(30);}
        else{server(p->{GuardianAbilities.cancel(p);clearFixtures(p);});next(40);}
        return true;
    }
    private static Object field(Object object,String name)throws ReflectiveOperationException{var f=object.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(object);}
    /** RETURN witness for the actual placement. Rechecks geometry read-only to explain a rejected candidate. */
    public static void stormDestination(GuardianSkillProjectileEntity projectile,Entity direct,Vec3 point,Vec3 chosen){
        if(Life.enabled()){Life.contact(projectile,direct,point,chosen);return;}
        if(!active()||done||stormContacts.size()>=12||!(projectile.getOwner() instanceof ServerPlayer p))return;
        var evidence=new LinkedHashMap<String,Object>();evidence.put("server_tick",p.level().getGameTime());evidence.put("identity",projectile.castIdentity());
        evidence.put("owner_position",p.position());evidence.put("yaw",p.getYRot());evidence.put("pitch",p.getXRot());
        evidence.put("shoulder",com.atlanticpho.destiny2mod.combat.NativeThirdPersonView.isShoulder(p));evidence.put("launch_direction",projectile.launchDirection());
        evidence.put("actual_impact_point",point);evidence.put("direct",direct==null?"none":EntityType.getKey(direct.getType()).toString());
        evidence.put("direct_id",direct==null?-1:direct.getId());evidence.put("fixture_target",direct==target);evidence.put("chosen_destination",chosen);
        Vec3 normal=direct instanceof LivingEntity?projectile.launchDirection().reverse():projectile.surfaceNormal();
        if(normal.lengthSqr()<1e-8)normal=projectile.launchDirection().reverse();normal=normal.normalize();
        Vec3 feet=point.add(normal.scale(p.getBbWidth()/2.0+.12)).add(0,normal.y>.5?0:normal.y<-.5?-p.getBbHeight():-p.getBbHeight()/2.0,0);
        var candidates=new ArrayList<Map<String,Object>>();
        for(double distance:new double[]{0,.35,.7,1.05})for(double lift:new double[]{0,.35,-.35}){
            Vec3 candidate=feet.add(projectile.launchDirection().reverse().scale(distance)).add(0,lift,0);
            var box=p.getBoundingBox().move(candidate.subtract(p.position()));var row=new LinkedHashMap<String,Object>();row.put("uncorrected_feet",candidate);boolean loaded=true;
            for(int x=BlockPos.containing(box.minX,0,0).getX()>>4;x<=BlockPos.containing(box.maxX,0,0).getX()>>4;x++)
                for(int z=BlockPos.containing(0,0,box.minZ).getZ()>>4;z<=BlockPos.containing(0,0,box.maxZ).getZ()>>4;z++)if(!p.serverLevel().hasChunk(x,z))loaded=false;
            row.put("chunks_loaded",loaded);
            if(loaded){double support=box.minY;for(var shape:p.serverLevel().getBlockCollisions(p,box))if(!shape.isEmpty()){
                    double top=shape.bounds().maxY;if(top<=point.y+.06)support=Math.max(support,top);}
                double rise=support-box.minY;if(rise>0&&rise<=p.getBbHeight()/2.0+.35){candidate=candidate.add(0,rise,0);box=p.getBoundingBox().move(candidate.subtract(p.position()));}
                row.put("no_collision",p.serverLevel().noCollision(p,box));row.put("visible_from_impact",MeleeCombat.visible(p,point.add(normal.scale(.06)),box.getCenter()));}
            row.put("feet",candidate);row.put("inside_build_height",box.minY>=p.serverLevel().getMinBuildHeight()&&box.maxY<=p.serverLevel().getMaxBuildHeight());
            row.put("inside_border",p.serverLevel().getWorldBorder().isWithinBounds(box));candidates.add(row);
        }
        evidence.put("candidates",candidates);stormContacts.add(evidence);
    }
    private static Object staticField(Class<?> type,String name)throws ReflectiveOperationException{var f=type.getDeclaredField(name);f.setAccessible(true);return f.get(null);}
    private static void installAudioProbes(){
        priorSuper=NativeArcSuperAudio.sourceEventProbe;ourSuper=e->{if(priorSuper!=null)priorSuper.accept(e);audioEvent(NativeArcSuperAudio.class,e.owner(),e.identity(),e.inventory(),e.sequence(),e.work(),e.phase());};NativeArcSuperAudio.sourceEventProbe=ourSuper;
        priorSkill=NativeArcSkillAudio.sourceEventProbe;ourSkill=e->{if(priorSkill!=null)priorSkill.accept(e);audioEvent(NativeArcSkillAudio.class,e.owner(),e.identity(),e.inventory(),e.sequence(),e.work(),e.phase());};NativeArcSkillAudio.sourceEventProbe=ourSkill;
    }
    private static void audioEvent(Class<?> type,Entity owner,long identity,long inventory,int sequence,int work,String phase){if(done||owner!=Minecraft.getInstance().player)return;
        try{var voices=(Map<?,?>)staticField(type,"VOICES");var wrapper=type==NativeArcSkillAudio.class?voices.get(identity):voices.get(GuardianActionIdentity.cast(identity));Object playback=wrapper==null?null:field(wrapper,"audio");
            if(minorBatch!=null&&phase.equals("start")&&minorBatch.inventory()==inventory&&playback!=null)minorBatch.audio(identity,System.identityHashCode(playback),sequence,work);
            if(grenadeBatch!=null&&type==NativeArcSkillAudio.class&&playback!=null)
                grenadeBatch.actionSound(inventory,identity,System.identityHashCode(playback),sequence,work,phase);
            audioEvents.add(new AudioEvent(owner.getId(),inventory,identity,sequence,work,playback==null?0:System.identityHashCode(playback),phase,Minecraft.getInstance().level.getGameTime()));
        }catch(ReflectiveOperationException error){serverFailure="Arc audio owner observer: "+error;}
    }
    /** Audio-thread observer: duplicate returned bytes only; never read/advance a source stream. */
    public static void pcmReturned(Object stream,ByteBuffer returned){if(!active()||done||returned==null)return;
        ArcNativeAudioLayerObserver.pcmReturned(stream,returned);
        try{Object voice=field(stream,"voice"),session=field(voice,"session"),playback=field(session,"this$0");
            if(minorBatch==null&&!String.valueOf(field(playback,"eventPrefix")).startsWith("native_skills.arc."))return;
            Object source=field(session,"source");var bytes=returned.duplicate().order(ByteOrder.LITTLE_ENDIAN);int count=bytes.remaining(),nonzero=0;
            while(bytes.remaining()>=2)if(bytes.getShort()!=0)nonzero++;
            if(minorBatch!=null)minorBatch.pcm(System.identityHashCode(playback),((Number)field(source,"sequence")).intValue(),((Number)field(source,"workIndex")).intValue(),nonzero);
            else if(grenadeBatch!=null)grenadeBatch.pcm(System.identityHashCode(playback),((Number)field(source,"sequence")).intValue(),((Number)field(source,"workIndex")).intValue(),nonzero);
            else if(pcm.size()<256)pcm.add(new PcmRead(System.identityHashCode(playback),((Entity)field(playback,"owner")).getId(),
                ((Number)field(source,"sequence")).intValue(),((Number)field(source,"workIndex")).intValue(),count,nonzero));
        }catch(ReflectiveOperationException error){serverFailure="Arc PCM observer: "+error;}
    }
    private static void finish(Throwable error){if(done)return;
        audioLayerResults=minorOnly()||grenadeOnly()||fistsOnly()||thunderOnly()?List.of():ArcNativeAudioLayerObserver.results(Set.copyOf(throwIdentities));
        for(var row:audioLayerResults)recordNextNativeFeature(row,phase);
        ArcNativeAudioLayerObserver.close();
        if(ArcNativeFistsStartObserver.attempted())recordNextNativeFeature(ArcNativeFistsStartObserver.finish(error==null?null:error.toString()),phase);
        if(ArcNativeFistsHandObserver.attempted())recordNextNativeFeature(ArcNativeFistsHandObserver.finish(),phase);
        if(ArcNativeThundercrashStartObserver.attempted()){thunderStartReceipt=ArcNativeThundercrashStartObserver.finish();recordNextNativeFeature(thunderStartReceipt,phase);}
        if(fistsCompleteSegment!=null){fistsCompleteSegmentReceipt=fistsCompleteSegment.receipt();recordNextNativeFeature(fistsCompleteSegmentReceipt,phase);}
        if(thunderSegment!=null){thunderSegmentReceipt=thunderSegment.receipt();recordNextNativeFeature(thunderSegmentReceipt,phase);ArcNativeStandaloneReceipt.save("thundercrash-complete",thunderSegmentReceipt);thunderSegment.close();thunderSegment=null;}
        var attempted=new LinkedHashSet<>(completedNativeFeatures);for(var failure:failedNativeFeatures)attempted.add(failure.name());
        var missing=new LinkedHashSet<>(requiredNativeFeatures);missing.removeAll(attempted);
        boolean allRequiredAttempted=missing.isEmpty();
        for(String name:missing)failedNativeFeatures.add(new FailedCase(name,phase,"Required native feature was not attempted"));
        int requiredCore=minorOnly()||grenadeOnly()||fistsOnly()||thunderOnly()?0:5;
        boolean coreAttempted=completed.size()+failedCases.size()==requiredCore;
        // Retain actual partial feature results on an interrupted finish, too.
        // These getters do not step the observer or turn a partial into a pass.
        if(thunderclapSegment!=null)thunderclapSegmentReceipt=thunderclapSegment.receipt();
        if(arcboltSegment!=null)arcboltSegmentReceipt=arcboltSegment.receipt();
        if(pulseSegment!=null)pulseSegmentReceipt=pulseSegment.receipt();
        phaseCheckpoint(phase,phase);
        done=true;AbilityClient.MELEE.setDown(false);Minecraft.getInstance().options.keyUp.setDown(false);
        if(staffSegment!=null){staffSegmentReceipt=staffSegment.receipt();staffSegment.close();staffSegment=null;}
        if(riftSegment!=null){riftSegmentReceipt=riftSegment.receipt();riftSegment.close();riftSegment=null;}
        if(travelSegment!=null){travelSegmentReceipt=travelSegment.receipt();travelSegment.close();travelSegment=null;}
        if(flashbangSegment!=null){flashbangSegmentReceipt=flashbangSegment.receipt();flashbangSegment.close();flashbangSegment=null;}
        if(lightningSegment!=null){lightningSegmentReceipt=lightningSegment.receipt();lightningSegment.close();lightningSegment=null;}
        if(arcboltSegment!=null){arcboltSegmentReceipt=arcboltSegment.receipt();ArcNativeStandaloneReceipt.save("arcbolt-native-primary",arcboltSegmentReceipt);arcboltSegment.close();arcboltSegment=null;}
        if(pulseSegment!=null){pulseSegmentReceipt=pulseSegment.receipt();ArcNativeStandaloneReceipt.save("pulse-native-w3-w4",pulseSegmentReceipt);pulseSegment.close();pulseSegment=null;}
        if(fistsCompleteSegment!=null){fistsCompleteSegmentReceipt=fistsCompleteSegment.receipt();ArcNativeStandaloneReceipt.save("fists-complete-lifetime",fistsCompleteSegmentReceipt);fistsCompleteSegment.close();fistsCompleteSegment=null;}
        if(NativeArcSuperAudio.sourceEventProbe==ourSuper)NativeArcSuperAudio.sourceEventProbe=priorSuper;
        if(NativeArcSkillAudio.sourceEventProbe==ourSkill)NativeArcSkillAudio.sourceEventProbe=priorSkill;
        error=finishImageWrites(error);
        try{if(output==null){output=Path.of(System.getProperty("destiny2mod.guardianFeedbackOutput",Minecraft.getInstance().gameDirectory.toPath().resolve("arc-integration-evidence").toString()));Files.createDirectories(output);}
            var receipt=new LinkedHashMap<String,Object>();receipt.put("frozen_candidate_sha256",System.getProperty("destiny2mod.guardianFeedbackCandidate",""));
            receipt.put("frozen_plan_sha256",System.getProperty("destiny2mod.guardianFeedbackPlanSha256",""));
            receipt.put("complete",error==null&&coreAttempted&&allRequiredAttempted);receipt.put("all_logic_passed",error==null&&coreAttempted&&allRequiredAttempted&&failedCases.isEmpty()&&failedNativeFeatures.isEmpty());
            receipt.put("original_core_logic_passed",completed.size()==5&&failedCases.isEmpty());
            receipt.put("required_native_features",requiredNativeFeatures);receipt.put("unattempted_native_features",missing);
            receipt.put("all_logic_includes_required_native_features",true);receipt.put("original_audio_layer_features",audioLayerResults);receipt.put("visual_acceptance",false);receipt.put("audible_acceptance",false);
            if(grenadeBatch!=null){receipt.put("grenade_cases",grenadeBatch.results());grenadeBatch.close();}
            if(minorBatch!=null){receipt.put("arc_minor_cases",minorBatch.results());minorBatch.close();}
            receipt.put("scope",minorOnly()?"arc_minor_24":grenadeOnly()?"arc_grenade_batch":thunderOnly()?"thundercrash_complete_owned_phases":fistsOnly()?(needsFistsComplete()?"selected_fists_cases_and_required_native_features":"staff_travel_only"):"arc_integration");
            receipt.put("completed_cases",completed.size());receipt.put("required_cases",requiredCore);receipt.put("cases",completed);receipt.put("checks",checks);receipt.put("phase",phase);
            receipt.put("error",error==null?(failedCases.isEmpty()&&failedNativeFeatures.isEmpty()?null:"Independent failures: "+failedCases+"; additional features: "+failedNativeFeatures):error.toString());receipt.put("failed_cases",failedCases);
            receipt.put("server_snapshots",evidence);receipt.put("storm_contacts",List.copyOf(stormContacts));receipt.put("storm_impact_results",List.copyOf(stormImpacts));receipt.put("network_arrivals",arrivals);receipt.put("source_events",audioEvents);receipt.put("actual_pcm_reads",List.copyOf(pcm));receipt.put("pictures",pictures);
            receipt.put("fixture_isolation",List.copyOf(fixtureIsolation));
            receipt.put("native_visual_checks",nativeVisuals());receipt.put("actual_native_skin_consumers",nativeSkin);receipt.put("native_pose_stops",nativeStops);
            receipt.put("native_asset_checks",nativeAssets());receipt.put("actual_native_render_receipts",nativeRenders);
            receipt.put("same_frame_final_source_pictures",finalSourceFrames);receipt.put("actual_asynchronous_image_writes",List.copyOf(actualImageWrites));
            receipt.put("native_pixel_checks",nativePixels());receipt.put("actual_native_pixel_readbacks",ArcNativePixelObserver.rows());
            receipt.put("rift_native_field_segment",riftSegmentReceipt);receipt.put("actual_scheduled_client_sounds",scheduledClientSounds);
            receipt.put("staff_native_attack_segment",staffSegmentReceipt);receipt.put("paid_audio_case_proofs",paidAudioCaseProofs);
            receipt.put("staff_native_travel_segment",travelSegmentReceipt);receipt.put("flashbang_native_segment",flashbangSegmentReceipt);
            receipt.put("staff_native_energy_feature",nativePixels()?ArcStaffEnergyPixelObserver.result():Map.of("attempted",false));
            receipt.put("staff_native_base_surface_feature",nativePixels()?ArcStaffSurfacePixelObserver.baseResult():Map.of("attempted",false));
            receipt.put("staff_native_independent_layers_feature",nativePixels()?ArcStaffSurfacePixelObserver.layersResult():Map.of("attempted",false));
            receipt.put("actual_Staff_paid_server_origins",List.copyOf(staffPaidServerProofs));
            receipt.put("lightning_native_segment",lightningSegmentReceipt);
            receipt.put("fists_complete_lifetime_segment",fistsCompleteSegmentReceipt);
            receipt.put("thunderclap_ABF6_body_segment",thunderclapSegmentReceipt);receipt.put("arcbolt_native_segment",arcboltSegmentReceipt);receipt.put("pulse_native_W3_W4_segment",pulseSegmentReceipt);
            receipt.put("thundercrash_complete_segment",thunderSegmentReceipt);
            receipt.put("thundercrash_start_six_source_layers",thunderStartReceipt);
            receipt.put("fists_start_six_source_layers",ArcNativeFistsStartObserver.receipt());
            receipt.put("fists_hand_four_source_layers",ArcNativeFistsHandObserver.receipt());
            receipt.put("completed_native_features",completedNativeFeatures);receipt.put("failed_native_features",failedNativeFeatures);
            receipt.put("durable_phase_checkpoints",durablePhaseCheckpoints);
            receipt.put("unresolved",List.of("Complete original Arc particle/material and held-prop reconstruction","Full native continuous Arc super movement/attack actions and current reader version boundaries","Visual and audible user acceptance"));
            Files.writeString(output.resolve("receipt.json"),recordedJson(receipt));
        }catch(Exception write){Destiny2Mod.LOGGER.error("[ArcIntegration] receipt",write);}
        if(error!=null)Destiny2Mod.LOGGER.error("[ArcIntegration] failed phase="+phase,error);else Destiny2Mod.LOGGER.info("[ArcIntegration] five cases attempted: {} passed, {} failed; additional native features: {} passed, {} failed; visual/audio acceptance stays open",completed.size(),failedCases.size(),completedNativeFeatures.size(),failedNativeFeatures.size());
        Minecraft.getInstance().stop();
    }
    /** Separate real-input lifecycle batch. No production lifecycle callback is invoked by this fixture. */
    private static final class Life {
        private static final String[] IDS={"storms_edge_miss_fuse_and_expiry","storms_edge_element_cancel_in_flight",
            "storms_edge_death_respawn_in_flight","storms_edge_dimension_transfer_in_flight"};
        private record Carrier(String uuid,int id,long identity,String dimension,int age,int fuse,Vec3 position) {}
        private record View(int caseNumber,long tick,long originalWorldTick,int playerId,int playerObject,String uuid,String dimension,
            boolean alive,boolean originalPlayer,String element,int charge,int busy,int active,long selected,int superChoice,
            NativeStormsEdge.State state,Vec3 position,List<Carrier> owned,List<Carrier> oldCarriers,List<Map<String,Object>> rawSessions,List<Map<String,Object>> arrivalActive) {}
        private record Wire(int caseNumber,int step,String direction,String payload,long nano,StormsEdgeStatePacket storm,StormsEdgeArrivalPacket arrival,
            int slot,long value,String command,Map<String,Object> lastClientSample) {}
        private static final java.util.concurrent.atomic.AtomicBoolean pending=new java.util.concurrent.atomic.AtomicBoolean();
        private static final ConcurrentLinkedQueue<Wire> wire=new ConcurrentLinkedQueue<>();
        private static final ConcurrentLinkedQueue<Map<String,Object>> notes=new ConcurrentLinkedQueue<>(),contacts=new ConcurrentLinkedQueue<>();
        private static final List<View> snapshots=new ArrayList<>();
        private static final List<Map<String,Object>> clientSamples=new ArrayList<>(),results=new ArrayList<>();
        private static final List<String> assertions=new ArrayList<>(),passed=new ArrayList<>();
        private static volatile View latest;
        private static volatile Map<String,Object> lastClientSample=Map.of();
        private static volatile String failure;
        private static volatile int caseNumber,step;
        private static volatile boolean finished,clientHookReady,serverHookReady,armed,expectSolarFlight,solarFlightObserved,deathApplied;
        private static volatile String carrierUuid;
        private static volatile int carrierId;
        private static volatile long castIdentity,expires;
        private static volatile ServerPlayer originalServerPlayer;
        private static volatile net.minecraft.server.level.ServerLevel originalServerLevel;
        private static net.minecraft.server.MinecraftServer integrated;
        private static UUID playerUuid;
        private static net.minecraft.client.player.LocalPlayer originalClientPlayer;
        private static net.minecraft.client.multiplayer.ClientLevel originalClientLevel;
        private static io.netty.channel.Channel clientChannel,serverChannel;
        private static Path directory;
        private static boolean started,openRequested,dimensionWarmupDone;
        private static int total,age,frames,netherFrame=-1,stableTicks,stableFrame;
        private static long lastSampleTick=-1,negativeTick,negativeRequests;
        private static Vec3 origin;
        static boolean enabled(){return Boolean.getBoolean("destiny2mod.arcLifecycleClientSmoke");}
        private static void require(boolean condition,String message){if(!condition)throw new IllegalStateException(message);}
        private static void verify(boolean condition,String message){require(condition,message);assertions.add(IDS[caseNumber]+": "+message);}
        private static void go(int next){step=next;age=0;stableTicks=0;stableFrame=frames;}
        private static void note(String event,Map<String,Object> values){var row=new LinkedHashMap<String,Object>();
            row.put("case",caseNumber);row.put("step",step);row.put("event",event);row.putAll(values);notes.add(Collections.unmodifiableMap(row));}
        private static Carrier carrier(GuardianSkillProjectileEntity shot)throws ReflectiveOperationException {
            return new Carrier(shot.getUUID().toString(),shot.getId(),shot.castIdentity(),shot.level().dimension().location().toString(),
                ((Number)field(shot,"age")).intValue(),shot.payload()==null?0:shot.payload().fuseTicks(),shot.position());
        }
        private static List<Carrier> oldCarriers()throws ReflectiveOperationException {
            var found=new ArrayList<Carrier>();if(carrierUuid==null)return found;
            for(var level:integrated.getAllLevels())for(var entity:level.getAllEntities())
                if(entity instanceof GuardianSkillProjectileEntity shot&&!shot.isRemoved()&&shot.inventoryHash()==NativeStormsEdge.INVENTORY
                    &&(shot.getUUID().toString().equals(carrierUuid)||shot.castIdentity()==castIdentity))found.add(carrier(shot));
            return List.copyOf(found);
        }
        private static Object observedFloat(float value){return Float.isFinite(value)?Float.valueOf(value):Float.toString(value);}
        private static Map<String,Object> pendingSnapshot(GuardianActionPacket packet){
            if(packet==null)return null;var row=new LinkedHashMap<String,Object>();
            row.put("entity_id",packet.entityId());row.put("action",packet.action());row.put("start",packet.start());row.put("duration",packet.duration());
            row.put("dx",observedFloat(packet.dx()));row.put("dx_raw_bits",Float.floatToRawIntBits(packet.dx()));
            row.put("dz",observedFloat(packet.dz()));row.put("dz_raw_bits",Float.floatToRawIntBits(packet.dz()));
            row.put("instance",packet.instance());row.put("facing",observedFloat(packet.facing()));row.put("facing_raw_bits",Float.floatToRawIntBits(packet.facing()));
            row.put("server_published_tick",packet.serverPublishedTick());return Collections.unmodifiableMap(row);
        }
        private static List<Map<String,Object>> rawSessions()throws ReflectiveOperationException {
            var found=new ArrayList<Map<String,Object>>();var sessions=(Map<?,?>)staticField(NativeStormsEdge.class,"SESSIONS");
            for(var entry:sessions.entrySet())if(entry.getKey() instanceof ServerPlayer owner&&owner.getUUID().equals(playerUuid)){
                var session=entry.getValue();var level=(net.minecraft.server.level.ServerLevel)field(session,"level");
                var projectile=(GuardianSkillProjectileEntity)field(session,"projectile");var row=new LinkedHashMap<String,Object>();
                row.put("owner_uuid",owner.getUUID().toString());row.put("owner_id",owner.getId());row.put("owner_object",System.identityHashCode(owner));
                row.put("same_original_owner",owner==originalServerPlayer);row.put("session_object",System.identityHashCode(session));
                row.put("identity",field(session,"identity"));row.put("until",field(session,"until"));row.put("flight_identity",field(session,"flightIdentity"));
                row.put("dimension",level.dimension().location().toString());row.put("pending",pendingSnapshot((GuardianActionPacket)field(session,"pending")));
                row.put("projectile_uuid",projectile==null?null:projectile.getUUID().toString());found.add(Collections.unmodifiableMap(row));
            }
            return List.copyOf(found);
        }
        private static View view(ServerPlayer p,int requestedCase)throws ReflectiveOperationException {
            var owned=new ArrayList<Carrier>();for(var level:integrated.getAllLevels())for(var entity:level.getAllEntities())
                if(entity instanceof GuardianSkillProjectileEntity shot&&!shot.isRemoved()&&shot.getOwner()==p&&shot.inventoryHash()==NativeStormsEdge.INVENTORY)owned.add(carrier(shot));
            var selection=NativeSuperAnimations.selected(p);
            return new View(requestedCase,p.level().getGameTime(),originalServerLevel==null?p.level().getGameTime():originalServerLevel.getGameTime(),
                p.getId(),System.identityHashCode(p),p.getUUID().toString(),p.level().dimension().location().toString(),p.isAlive(),p==originalServerPlayer,
                GuardianLoadouts.current(p).element().name(),p.getData(ModAttachmentTypes.SUPER_CHARGE.get()),p.getData(ModAttachmentTypes.ARC_BUSY.get()),
                p.getData(ModAttachmentTypes.SUPER_ACTIVE.get()),selection==null?0:selection.inventoryHash(),NativeSuperAnimations.available(p)?NativeSuperAnimations.choice(p):-1,
                NativeStormsEdge.state(p),p.position(),List.copyOf(owned),oldCarriers(),rawSessions(),ArrivalActive.rawServer());
        }
        private static boolean submit(String label,Consumer<ServerPlayer> work){
            if(!pending.compareAndSet(false,true))return false;int requestedCase=caseNumber;
            integrated.execute(()->{try{var p=Objects.requireNonNull(integrated.getPlayerList().getPlayer(playerUuid));work.accept(p);
                    latest=view(Objects.requireNonNull(integrated.getPlayerList().getPlayer(playerUuid)),requestedCase);
                }catch(Throwable error){failure=label+": "+error;Destiny2Mod.LOGGER.error("[ArcLife] "+label,error);}
                finally{pending.set(false);}});return true;
        }
        private static void platform(net.minecraft.server.level.ServerLevel level){
            level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,integrated);
            level.getGameRules().getRule(GameRules.RULE_DO_IMMEDIATE_RESPAWN).set(false,integrated);
            for(int x=-8;x<=8;x++)for(int z=-4;z<=72;z++){
                level.getChunkAt(new BlockPos(x,80,z));level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);
                for(int y=80;y<87;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);
            }
        }
        private static void setupTransfer(ServerPlayer p,net.minecraft.server.level.ServerLevel destination,String event){
            require(p.isAlive()&&castIdentity==0&&requests()==0,"Setup transfer must precede any paid F in this case");
            try{require(rawSessions().isEmpty(),"Setup transfer must not hide a surviving private session");}
            catch(ReflectiveOperationException error){throw new IllegalStateException(error);}
            platform(destination);p.setInvulnerable(true);
            require(p.changeDimension(new net.minecraft.world.level.portal.DimensionTransition(destination,new Vec3(.5,80,.5),Vec3.ZERO,0,0,
                net.minecraft.world.level.portal.DimensionTransition.DO_NOTHING))!=null,"Actual setup dimension transition rejected");
            note(event,Map.of("scope","setup_before_paid_case","server_tick",p.level().getGameTime(),"dimension",p.level().dimension().location().toString()));
        }
        private static boolean stableContext(Minecraft mc,View s,String dimension){
            if(mc.player==null||mc.level==null||!mc.player.isAlive()||!s.alive()||mc.screen!=null||mc.getOverlay()!=null
                ||!s.dimension().equals(dimension)||!mc.level.dimension().location().toString().equals(dimension)){
                stableTicks=0;stableFrame=frames;return false;
            }
            return ++stableTicks>=10&&frames>=stableFrame+2;
        }
        private static void prepare(ServerPlayer p){
            require(p.isAlive()&&p.serverLevel().dimension()==Level.OVERWORLD,"Case preparation requires the actual alive Overworld player");
            require(NativeStormsEdge.state(p)==null,"Case preparation must not clear a surviving session");
            try{require(rawSessions().isEmpty(),"Case preparation found a private session for this UUID, including old owner objects");}
            catch(ReflectiveOperationException error){throw new IllegalStateException(error);}
            for(var level:integrated.getAllLevels())for(var entity:level.getAllEntities())
                require(!(entity instanceof GuardianSkillProjectileEntity shot&&!shot.isRemoved()&&shot.inventoryHash()==NativeStormsEdge.INVENTORY
                    &&shot.getOwner()!=null&&shot.getOwner().getUUID().equals(playerUuid)),"Case preparation must not discard an old carrier");
            p.setGameMode(GameType.SURVIVAL);p.setInvulnerable(true);p.setNoGravity(false);p.getAbilities().flying=false;p.onUpdateAbilities();
            p.getInventory().clearContent();p.removeAllEffects();p.setHealth(p.getMaxHealth());
            p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.HUNTER);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
            p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.HUNTER,GuardianElement.ARC));
            p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);
            platform(p.serverLevel());if(caseNumber==3)platform(Objects.requireNonNull(integrated.getLevel(Level.NETHER)));
            clearFixtures(p);isolateFixtureCorridor(p);
            p.setRespawnPosition(Level.OVERWORLD,new BlockPos(0,80,0),0,true,false);
            p.teleportTo(p.serverLevel(),.5,80,.5,0,0);p.setDeltaMovement(Vec3.ZERO);p.fallDistance=0;
            GuardianAbilities.sync(p);installServerObserver(p);
            note("case_fixture_before_paid_input",Map.of("server_tick",p.level().getGameTime(),"charge",p.getData(ModAttachmentTypes.SUPER_CHARGE.get())));
        }
        private static GuardianSkillProjectileEntity requireFlight(ServerPlayer p,String operation){
            require(p.isAlive()&&p==originalServerPlayer&&p.serverLevel()==originalServerLevel,"Original owner changed before "+operation);
            var entity=originalServerLevel.getEntity(UUID.fromString(carrierUuid));
            require(entity instanceof GuardianSkillProjectileEntity,"Actual carrier absent before "+operation);
            var shot=(GuardianSkillProjectileEntity)entity;
            try{var c=carrier(shot);var state=NativeStormsEdge.state(p);
                require(!shot.isRemoved()&&shot.getOwner()==p&&c.id()==carrierId&&c.identity()==castIdentity&&state!=null&&state.sessionId()==castIdentity
                    &&c.age()>=0&&c.fuse()>0&&c.age()<c.fuse(),"Actual carrier no longer in flight before "+operation);
                note(operation,Map.of("server_tick",p.level().getGameTime(),"carrier",c,"session",state));return shot;
            }catch(ReflectiveOperationException error){throw new IllegalStateException(error);}
        }
        private static void bindAndTrigger(ServerPlayer p){
            originalServerPlayer=p;originalServerLevel=p.serverLevel();var state=NativeStormsEdge.state(p);
            require(state!=null&&state.sessionId()==castIdentity,"Paid session changed before lifecycle operation");
            expires=p.level().getGameTime()+state.remainingTicks();requireFlight(p,"server_in_flight_before_operation");
            if(caseNumber==2){p.setInvulnerable(false);boolean hurt=p.hurt(p.damageSources().genericKill(),Float.MAX_VALUE);
                require(hurt&&!p.isAlive(),"genericKill did not actually kill the caster");deathApplied=true;
                note("accepted_genericKill_death",Map.of("server_tick",p.level().getGameTime(),"owner_object",System.identityHashCode(p),"charge",p.getData(ModAttachmentTypes.SUPER_CHARGE.get())));
            }else if(caseNumber==3){var nether=Objects.requireNonNull(integrated.getLevel(Level.NETHER));
                require(p.changeDimension(new net.minecraft.world.level.portal.DimensionTransition(nether,new Vec3(.5,80,.5),Vec3.ZERO,0,0,
                    net.minecraft.world.level.portal.DimensionTransition.DO_NOTHING))!=null,"Actual Nether transition was rejected");}
            armed=true;
        }
        private static void installClientObserver(Minecraft mc){
            clientChannel=mc.getConnection().getConnection().channel();clientChannel.eventLoop().execute(()->{try{
                clientChannel.pipeline().addBefore("packet_handler","arc_lifecycle_readonly",new io.netty.channel.ChannelDuplexHandler(){
                    @Override public void channelRead(io.netty.channel.ChannelHandlerContext ctx,Object message)throws Exception {
                        try{observe("S2C",message);}catch(Throwable error){failure="S2C observer: "+error;}finally{super.channelRead(ctx,message);}
                    }
                    @Override public void write(io.netty.channel.ChannelHandlerContext ctx,Object message,io.netty.channel.ChannelPromise promise)throws Exception {
                        try{observe("C2S",message);}catch(Throwable error){failure="C2S observer: "+error;}finally{super.write(ctx,message,promise);}
                    }
                });clientHookReady=true;
            }catch(Throwable error){failure="Client network observer: "+error;}});
        }
        private static void installServerObserver(ServerPlayer p){
            if(serverHookReady)return;serverChannel=p.connection.getConnection().channel();serverChannel.eventLoop().execute(()->{try{
                serverChannel.pipeline().addBefore("packet_handler","arc_lifecycle_server_readonly",new io.netty.channel.ChannelDuplexHandler(){
                    @Override public void channelRead(io.netty.channel.ChannelHandlerContext ctx,Object message)throws Exception {
                        try{if(expectSolarFlight&&message instanceof net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket packet
                                &&packet.payload() instanceof GuardianLoadoutRequest request&&request.action()==GuardianLoadoutRequest.ELEMENT
                                &&request.slot()==0&&request.value()==GuardianElement.SOLAR.ordinal()){
                            integrated.execute(()->{try{requireFlight(Objects.requireNonNull(integrated.getPlayerList().getPlayer(playerUuid)),"server_received_real_Solar_request_in_flight");solarFlightObserved=true;}
                                catch(Throwable error){failure="Solar request flight witness: "+error;}finally{expectSolarFlight=false;}});
                        }
                        if(ArrivalActive.expectSolar&&message instanceof net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket packet
                                &&packet.payload() instanceof GuardianLoadoutRequest request&&request.action()==GuardianLoadoutRequest.ELEMENT
                                &&request.slot()==0&&request.value()==GuardianElement.SOLAR.ordinal()){
                            integrated.execute(()->{try{ArrivalActive.requireServerActive(Objects.requireNonNull(integrated.getPlayerList().getPlayer(playerUuid)),"server_received_real_Solar_request_during_arrival_ACTIVE");ArrivalActive.solarObserved=true;}
                                catch(Throwable error){failure="Solar request arrival ACTIVE witness: "+error;}finally{ArrivalActive.expectSolar=false;}});
                        }}catch(Throwable error){failure="Server network observer: "+error;}finally{super.channelRead(ctx,message);}
                    }
                });serverHookReady=true;
            }catch(Throwable error){failure="Server network observer installation: "+error;}});
        }
        private static void observe(String direction,Object message){if(finished)return;
            Object payload=message instanceof net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket p?p.payload():
                message instanceof net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket p?p.payload():null;
            StormsEdgeStatePacket storm=payload instanceof StormsEdgeStatePacket p?p:null;StormsEdgeArrivalPacket arrival=payload instanceof StormsEdgeArrivalPacket p?p:null;int slot=-1;long value=-1;String command="";
            if(payload instanceof AbilityRequestPacket p)slot=p.slot();
            else if(payload instanceof GuardianLoadoutRequest p){slot=p.slot();value=p.value();command="loadout_action_"+p.action();}
            else if(payload instanceof SkillSelectionPacket p){slot=p.slot();value=p.choice();}
            else if(payload instanceof SkillLoadoutPacket p)value=p.superType();
            else if(message instanceof net.minecraft.network.protocol.game.ServerboundClientCommandPacket p)command=p.getAction().name();
            else if(storm==null&&arrival==null)return;
            wire.add(new Wire(caseNumber,step,direction,payload==null?message.getClass().getSimpleName():payload.getClass().getSimpleName(),
                System.nanoTime(),storm,arrival,slot,value,command,lastClientSample));
        }
        private static Map<String,Object> sampleClient(Minecraft mc)throws ReflectiveOperationException {
            var row=new LinkedHashMap<String,Object>();var raw=(StormsEdgeStatePacket)staticField(NativeStormsEdgeClient.class,"state");
            var rawWorld=staticField(NativeStormsEdgeClient.class,"world");row.put("case",caseNumber);row.put("step",step);
            row.put("client_tick",mc.level==null?-1:mc.level.getGameTime());row.put("level_object",System.identityHashCode(mc.level));
            row.put("dimension",mc.level==null?"none":mc.level.dimension().location().toString());
            row.put("player_object",System.identityHashCode(mc.player));row.put("player_id",mc.player==null?-1:mc.player.getId());
            row.put("alive",mc.player!=null&&mc.player.isAlive());row.put("same_original_player",mc.player==originalClientPlayer);
            row.put("same_original_level",mc.level==originalClientLevel);row.put("raw_state",raw);row.put("raw_state_world_is_current",rawWorld==mc.level);
            row.put("raw_world_object",System.identityHashCode(rawWorld));row.put("public_remaining",NativeStormsEdgeClient.remaining());
            row.put("public_throws",NativeStormsEdgeClient.throwsRemaining());row.put("public_ready",NativeStormsEdgeClient.ready());
            row.put("client_charge",SuperClient.charge());row.put("client_element",GuardianSkillClient.element().name());
            var selected=SuperClient.importedSelection();row.put("client_selected",selected==null?0:selected.inventoryHash());
            var visible=new ArrayList<Integer>();if(mc.level!=null)for(var entity:mc.level.entitiesForRendering())
                if(entity instanceof GuardianSkillProjectileEntity shot&&!shot.isRemoved()&&shot.inventoryHash()==NativeStormsEdge.INVENTORY
                    &&(shot.getUUID().toString().equals(carrierUuid)||shot.castIdentity()==castIdentity&&castIdentity>0))visible.add(shot.getId());
            row.put("old_carrier_ids_in_current_client_level",List.copyOf(visible));row.put("arrival_sources",ArrivalActive.rawClient(mc));return Collections.unmodifiableMap(row);
        }
        private static boolean selected(Minecraft mc,View s){var selection=SuperClient.importedSelection();return mc.player!=null&&mc.level!=null&&mc.player.isAlive()
            &&s.alive()&&s.element().equals("ARC")&&GuardianSkillClient.element()==GuardianElement.ARC&&s.selected()==NativeStormsEdge.INVENTORY
            &&selection!=null&&selection.inventoryHash()==NativeStormsEdge.INVENTORY&&s.dimension().equals("minecraft:overworld")&&mc.level.dimension()==Level.OVERWORLD;}
        private static long requests(){return wire.stream().filter(w->w.caseNumber()==caseNumber&&w.direction().equals("C2S")&&w.payload().equals("AbilityRequestPacket")&&w.slot()==3).count();}
        private static boolean closed(){return wire.stream().anyMatch(w->w.caseNumber()==caseNumber&&w.direction().equals("S2C")&&w.storm()!=null
            &&w.storm().sessionId()==castIdentity&&w.storm().remainingTicks()==0&&w.storm().throwsRemaining()==0&&!w.storm().ready());}
        private static void beforeExpiry(View s){require(s.originalWorldTick()<expires,"Restored context reached original expiry; cancellation evidence would be vacuous");}
        private static long contactCount(){return contacts.stream().filter(r->((Number)r.get("case")).intValue()==caseNumber&&((Number)r.get("identity")).longValue()==castIdentity).count();}
        private static void noOldBudget(Minecraft mc,View s){
            require(s.state()==null&&s.rawSessions().isEmpty()&&s.oldCarriers().isEmpty()&&s.owned().isEmpty(),"Old private session or carrier remains on the server");
            require(NativeStormsEdgeClient.remaining()==0&&!NativeStormsEdgeClient.ready()&&NativeStormsEdgeClient.throwsRemaining()==0,"Old budget remains in public HUD");
            require(((List<?>)lastClientSample.get("old_carrier_ids_in_current_client_level")).isEmpty(),"Old carrier is still in current client rendering world");
            if(caseNumber>0){beforeExpiry(s);require(contactCount()==0,"Cancelled old flight still reached an arrival callback");}
        }
        static void contact(GuardianSkillProjectileEntity shot,Entity direct,Vec3 point,Vec3 chosen){if(finished)return;
            try{var row=new LinkedHashMap<String,Object>();row.put("case",caseNumber);row.put("identity",shot.castIdentity());row.put("carrier",carrier(shot));
                row.put("server_tick",shot.level().getGameTime());row.put("direct_id",direct==null?-1:direct.getId());row.put("impact_point",point);
                row.put("chosen_destination",chosen);contacts.add(Collections.unmodifiableMap(row));}
            catch(Throwable error){failure="Actual fuse/contact witness: "+error;}
        }
        static void tick(){if(finished)return;var mc=Minecraft.getInstance();mc.options.pauseOnLostFocus=false;mc.noRender=false;
            try{
                if(failure!=null)throw new IllegalStateException(failure);require(++total<=8000,"Lifecycle startup/total timeout");
                if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
                if(!started){
                    if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){if(!openRequested&&mc.screen instanceof net.minecraft.client.gui.screens.TitleScreen){openRequested=true;
                        mc.createWorldOpenFlows().openWorld(System.getProperty("destiny2mod.arcIntegrationWorld","heat-preview"),()->failure="Cannot open lifecycle validation world");}return;}
                    if(mc.getOverlay()!=null)return;
                    var game=mc.gameDirectory.toPath().toAbsolutePath().normalize();integrated=mc.getSingleplayerServer();playerUuid=mc.player.getUUID();
                    require(game.startsWith(Path.of("E:/destiny2mod-workspace/validation/runs").toAbsolutePath().normalize()),"Isolated managed validation client required");
                    require(integrated.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().startsWith(game.resolve("saves")),"Isolated validation save required");
                    directory=Path.of(System.getProperty("destiny2mod.arcIntegrationEvidence",System.getProperty("destiny2mod.guardianFeedbackOutput",game.resolve("arc-lifecycle-evidence").toString())));Files.createDirectories(directory);
                    require(nativeVisuals()&&nativeAssets(),"Additional arrival lifecycle requires actual native visual/asset observers in the frozen plan");
                    mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);mc.options.hideGui=false;mc.options.framerateLimit().set(60);mc.options.renderDistance().set(4);
                    mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
                    installClientObserver(mc);started=true;go(-3);
                }
                require(++age<=700,"Lifecycle phase timeout "+step+" snapshot="+latest);
                lastClientSample=sampleClient(mc);if(age%5==0)clientSamples.add(lastClientSample);
                var s=latest;if(s!=null&&s.caseNumber()==caseNumber&&s.tick()!=lastSampleTick){lastSampleTick=s.tick();snapshots.add(s);}
                if(step==0){if(caseNumber==3&&!dimensionWarmupDone){
                        if(submit("setup_dimension_warmup_Nether",p->setupTransfer(p,Objects.requireNonNull(integrated.getLevel(Level.NETHER)),"setup_dimension_warmup_Nether")))go(60);
                    }else if(submit("prepare_case",Life::prepare))go(1);return;}
                if(s==null||s.caseNumber()!=caseNumber){if(!pending.get())submit("readonly_server_snapshot",p->{});return;}
                if(step>=100){ArrivalActive.tick(mc,s);if(!pending.get())submit("readonly_additional_arrival_snapshot",p->{});return;}
                switch(step){
                    case -3->{if(mc.player==null||mc.level==null)break;
                        if(!mc.player.isAlive()||!s.alive()){
                            if(!(mc.screen instanceof net.minecraft.client.gui.screens.DeathScreen death))break;
                            var buttons=death.children().stream().filter(x->x instanceof net.minecraft.client.gui.components.Button button&&button.active
                                &&button.getMessage().getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents text&&text.getKey().equals("deathScreen.respawn")).toList();
                            if(buttons.isEmpty())break;require(buttons.size()==1,"Setup recovery needs one enabled real respawn button");
                            ((net.minecraft.client.gui.components.Button)buttons.getFirst()).onPress();
                            note("setup_saved_dead_player_respawn_button",Map.of("scope","setup_before_paid_case","server_tick",s.tick()));go(-2);break;
                        }
                        if(!s.dimension().equals("minecraft:overworld")){
                            if(submit("setup_saved_dimension_return",p->setupTransfer(p,integrated.overworld(),"setup_saved_dimension_return")))go(-1);
                        }else go(-1);}
                    case -2->{if(mc.player==null||!mc.player.isAlive()||!s.alive()||mc.screen!=null)break;
                        note("setup_saved_dead_player_respawn_complete",Map.of("scope","setup_before_paid_case","server_tick",s.tick(),"client_sample",lastClientSample));go(-3);}
                    case -1->{if(!stableContext(mc,s,"minecraft:overworld"))break;
                        note("setup_initial_Overworld_stable",Map.of("scope","setup_before_paid_case","server_tick",s.tick(),"client_sample",lastClientSample));go(0);}
                    case 60->{if(!stableContext(mc,s,"minecraft:the_nether"))break;
                        note("setup_dimension_warmup_Nether_stable",Map.of("scope","setup_before_paid_case","server_tick",s.tick(),"client_sample",lastClientSample));
                        if(submit("setup_dimension_warmup_Overworld",p->setupTransfer(p,integrated.overworld(),"setup_dimension_warmup_Overworld")))go(61);}
                    case 61->{if(!stableContext(mc,s,"minecraft:overworld"))break;
                        note("setup_dimension_warmup_Overworld_stable",Map.of("scope","setup_before_paid_case","server_tick",s.tick(),"client_sample",lastClientSample));
                        dimensionWarmupDone=true;go(0);}
                    case 1->{if(age<10||!clientHookReady||!serverHookReady||!clientKind(GuardianClass.HUNTER)||!s.element().equals("ARC"))break;
                        select(0,2);go(2);}
                    case 2->{if(!selected(mc,s)||s.charge()!=FistsRules.CHARGE||SuperClient.charge()!=FistsRules.CHARGE||s.busy()>0||AbilityClient.arcBusy()||mc.screen!=null)break;
                        verify(requests()==0,"No earlier F request in this independent case");origin=s.position();click(SuperClient.SUPER);note("real_F_paid_input",Map.of("server_tick",s.tick()));go(3);}
                    case 3->{if(s.state()==null||s.owned().isEmpty())break;var shot=s.owned().stream().filter(c->c.identity()==s.state().sessionId()).findFirst().orElse(null);if(shot==null)break;
                        require(s.charge()<FistsRules.CHARGE,"First F did not spend the paid budget");carrierUuid=shot.uuid();carrierId=shot.id();castIdentity=shot.identity();
                        originalClientPlayer=mc.player;originalClientLevel=mc.level;
                        if(submit("bind_paid_flight_and_trigger",Life::bindAndTrigger))go(caseNumber==0?10:caseNumber==1?20:caseNumber==2?30:40);}
                    case 10->{var contact=contacts.stream().filter(r->((Number)r.get("case")).intValue()==caseNumber&&((Number)r.get("identity")).longValue()==castIdentity).findFirst().orElse(null);
                        if(!armed||contact==null||s.state()==null||!s.state().ready()||s.busy()>0||mc.player==null)break;
                        if(mc.player.position().distanceTo(s.position())>.75)break;
                        var c=(Carrier)contact.get("carrier");verify(c.age()==c.fuse()&&c.fuse()>0&&((Number)contact.get("direct_id")).intValue()==-1&&contact.get("chosen_destination")!=null,"Empty corridor reached the actual private-age fuse branch without a direct hit");
                        verify(s.position().distanceTo(origin)>3&&mc.player.position().distanceTo(origin)>3,"Real server and network client arrived after the missed throw fuse");
                        verify(s.oldCarriers().isEmpty()&&s.state().throwsRemaining()==2,"Fuse consumed the real carrier and retained two throws");go(11);}
                    case 11->{if(s.originalWorldTick()<expires||s.state()!=null||!closed()||NativeStormsEdgeClient.remaining()>0)break;
                        var first=wire.stream().filter(w->w.caseNumber()==caseNumber&&w.storm()!=null&&w.storm().sessionId()==castIdentity&&w.storm().remainingTicks()>0).findFirst().orElseThrow();
                        verify(first.storm().remainingTicks()==200&&first.storm().serverTick()+200==expires,"Window expires 200 server ticks after original paid start");go(50);}
                    case 20->{if(!armed)break;expectSolarFlight=true;NetworkHandler.sendToServer(new GuardianLoadoutRequest(GuardianLoadoutRequest.ELEMENT,0,GuardianElement.SOLAR.ordinal()));go(21);}
                    case 21->{if(!s.element().equals("SOLAR")||GuardianSkillClient.element()!=GuardianElement.SOLAR||!solarFlightObserved||!closed()||!s.oldCarriers().isEmpty())break;
                        require(s.rawSessions().isEmpty(),"Solar cancellation left a private session behind");
                        beforeExpiry(s);verify(NativeStormsEdgeClient.remaining()==0&&contactCount()==0,"Real in-flight Solar selection closed the session before arrival");
                        NetworkHandler.sendToServer(new GuardianLoadoutRequest(GuardianLoadoutRequest.ELEMENT,0,GuardianElement.ARC.ordinal()));go(22);}
                    case 22->{if(!s.element().equals("ARC")||GuardianSkillClient.element()!=GuardianElement.ARC)break;select(0,2);go(50);}
                    case 30->{if(!deathApplied||!(mc.screen instanceof net.minecraft.client.gui.screens.DeathScreen death)||mc.player==null||mc.player.isAlive())break;
                        var buttons=death.children().stream().filter(x->x instanceof net.minecraft.client.gui.components.Button button&&button.active
                            &&button.getMessage().getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents text&&text.getKey().equals("deathScreen.respawn")).toList();
                        if(buttons.isEmpty())break;verify(buttons.size()==1&&NativeStormsEdgeClient.remaining()==0,"Actual death screen offers one enabled respawn button and hides old HUD");
                        ((net.minecraft.client.gui.components.Button)buttons.getFirst()).onPress();note("real_DeathScreen_respawn_button",Map.of("server_tick",s.tick()));go(31);}
                    case 31->{if(mc.player==null||mc.level==null||mc.player==originalClientPlayer||!mc.player.isAlive()||!s.alive()||s.originalPlayer()||mc.screen!=null)break;
                        beforeExpiry(s);require(s.superChoice()==2&&s.selected()==NativeStormsEdge.INVENTORY,"New ServerPlayer did not preserve the selected Storm's Edge super");
                        require(s.element().equals("ARC"),"Copied respawn loadout lost Arc");
                        var respawn=wire.stream().filter(w->w.caseNumber()==caseNumber&&w.direction().equals("C2S")&&w.command().equals("PERFORM_RESPAWN")).findFirst().orElseThrow();
                        var preserved=SuperClient.importedSelection();if(preserved==null||preserved.inventoryHash()!=NativeStormsEdge.INVENTORY
                            ||wire.stream().noneMatch(w->w.caseNumber()==caseNumber&&w.direction().equals("S2C")&&w.payload().equals("SkillLoadoutPacket")&&w.value()==2&&w.nano()>respawn.nano()))break;
                        verify(wire.stream().anyMatch(w->w.caseNumber()==caseNumber&&w.command().equals("PERFORM_RESPAWN")),"DeathScreen sent real PERFORM_RESPAWN and produced new LocalPlayer and ServerPlayer");
                        verify(s.state()==null&&s.rawSessions().isEmpty()&&s.oldCarriers().isEmpty()&&s.charge()<FistsRules.CHARGE,"New owner retains only low paid charge and no old carrier/private session");
                        verify(s.superChoice()==2&&preserved.inventoryHash()==NativeStormsEdge.INVENTORY,"Respawn preserves Storm's Edge on both sides without manual reselection");
                        note("actual_respawn_selection_preserved_without_reselection",Map.of("preserved_without_reselection",true,"server_choice",s.superChoice(),"server_selected",s.selected(),"client_sample",lastClientSample));go(50);}
                    case 40->{if(!armed||mc.level==null||!s.dimension().equals("minecraft:the_nether")||mc.level.dimension()!=Level.NETHER)break;
                        if(netherFrame<0){netherFrame=frames;note("actual_Nether_client_context",Map.of("client_sample",lastClientSample));break;}if(frames<netherFrame+2)break;
                        beforeExpiry(s);verify(mc.level!=originalClientLevel&&s.state()==null&&s.rawSessions().isEmpty()&&s.oldCarriers().isEmpty()&&NativeStormsEdgeClient.remaining()==0,"Actual Nether server and rendered client context discard the old private session and carrier");
                        if(submit("real_return_to_Overworld",p->{require(p.serverLevel().dimension()==Level.NETHER,"Return must start from actual Nether");
                            require(p.changeDimension(new net.minecraft.world.level.portal.DimensionTransition(integrated.overworld(),new Vec3(.5,80,.5),Vec3.ZERO,0,0,
                                net.minecraft.world.level.portal.DimensionTransition.DO_NOTHING))!=null,"Actual return dimension transition rejected");}))go(41);}
                    case 41->{if(mc.level==null||mc.player==null||mc.level.dimension()!=Level.OVERWORLD||!s.dimension().equals("minecraft:overworld")||mc.screen!=null)break;
                        beforeExpiry(s);verify(mc.level!=originalClientLevel,"Return uses current ClientLevel; discarded old Java world is not treated as rendered residue");select(0,2);go(50);}
                    case 50->{if(!selected(mc,s)||mc.screen!=null||s.busy()>0||s.active()>0||AbilityClient.arcBusy()||pending.get())break;
                        if(caseNumber>0)require(s.originalWorldTick()+12<expires,"Too late to test restored context before old expiry");noOldBudget(mc,s);
                        verify(s.charge()<FistsRules.CHARGE&&SuperClient.charge()<FistsRules.CHARGE,"Restored Storm selection has only low paid charge, allowing ordinary recharge");
                        verify(requests()==1,"Exactly one actual paid F request preceded lifecycle cancellation");negativeRequests=requests();negativeTick=s.tick();
                        note("low_energy_real_F_attempt",Map.of("server_tick",s.tick(),"closed_packet_seen",closed(),"client_sample",lastClientSample));click(SuperClient.SUPER);go(51);}
                    case 51->{if(!selected(mc,s)||pending.get())break;noOldBudget(mc,s);if(s.tick()-negativeTick<12)break;
                        verify(requests()==negativeRequests,"Low-energy real F input did not send a new ability request or revive the old budget");
                        ArrivalActive.afterOriginal(mc,s,Map.of("id",IDS[caseNumber],"passed",true,"session",castIdentity,"expiry_server_tick",expires,"final_snapshot",s,"final_client_sample",lastClientSample,"closed_packet_seen",closed()));}
                    default->throw new IllegalStateException("Unknown lifecycle step "+step);
                }
                if(!pending.get())submit("readonly_server_snapshot",p->{});
            }catch(Throwable error){finish(error);}
        }
        private static void completeCase(Map<String,Object> result){
            results.add(result);passed.add(IDS[caseNumber]);if(++caseNumber==IDS.length){finish(null);return;}
            carrierUuid=null;castIdentity=0;expires=0;originalServerPlayer=null;originalServerLevel=null;originalClientPlayer=null;originalClientLevel=null;
            armed=false;expectSolarFlight=false;solarFlightObserved=false;deathApplied=false;netherFrame=-1;lastSampleTick=-1;ArrivalActive.reset();go(0);
        }
        /** Extra checks run only after each original flight/expiry contract passes. */
        private static final class ArrivalActive {
            private static final String MOTION="com.atlanticpho.destiny2mod.client.animation.NativeStormsEdgeMotion";
            private static final String PARTICLE="com.atlanticpho.destiny2mod.client.render.NativeStormsEdgeParticlePresentation";
            private static final List<Map<String,Object>> skin=new ArrayList<>(),completed=new ArrayList<>();
            private static final List<com.google.gson.JsonObject> renders=new ArrayList<>();
            private static final Set<String> renderKeys=new HashSet<>(),skinKeys=new HashSet<>();
            private static final Set<Long> retired=new HashSet<>();
            private static final Map<Long,Long> retiredPoseFrame=new HashMap<>();
            private static Map<String,Object> originalResult;
            private static long arrivalCast,arrivalUntil,requestBaseline,restoreTick;
            private static int restoredFrame,ownerObjectBefore;
            private static net.minecraft.client.player.LocalPlayer ownerBefore;
            private static net.minecraft.client.multiplayer.ClientLevel levelBefore;
            private static volatile boolean expectSolar,solarObserved;
            private static volatile long operationTick=-1;
            private static void reset(){originalResult=null;arrivalCast=arrivalUntil=requestBaseline=restoreTick=0;
                ownerBefore=null;levelBefore=null;expectSolar=solarObserved=false;operationTick=-1;}
            private static long number(Map<String,Object> row,String key){return ((Number)row.get(key)).longValue();}
            private static void markRetired(long cast){retired.add(cast);retiredPoseFrame.put(cast,com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.frame());}
            private static List<Map<String,Object>> rawServer()throws ReflectiveOperationException {
                var rows=new ArrayList<Map<String,Object>>();
                for(var e:((Map<?,?>)staticField(NativeStormsEdgeArrival.class,"ACTIVE")).entrySet())
                    if(e.getKey() instanceof ServerPlayer p&&p.getUUID().equals(playerUuid)){
                        Object active=e.getValue();var packet=(StormsEdgeArrivalPacket)field(active,"start");
                        var level=(net.minecraft.server.level.ServerLevel)field(active,"level");
                        rows.add(Map.of("owner_id",p.getId(),"owner_object",System.identityHashCode(p),"owner_alive",p.isAlive(),
                            "dimension",level.dimension().location().toString(),"server_tick",level.getGameTime(),"start",packet,"until",field(active,"until")));
                    }
                return List.copyOf(rows);
            }
            /** Direct field observation: never invokes a production receive, tick, frame or clear. */
            private static Map<String,Object> rawClient(Minecraft mc)throws ReflectiveOperationException {
                var poses=new ArrayList<Map<String,Object>>();var accepted=new ArrayList<Map<String,Object>>();var live=new ArrayList<Map<String,Object>>();
                var motion=Class.forName(MOTION);var particles=Class.forName(PARTICLE);
                for(var e:((Map<?,?>)staticField(motion,"ARRIVALS")).entrySet())if(e.getKey() instanceof Player p&&p.getUUID().equals(playerUuid)){
                    Object s=e.getValue();var packet=(StormsEdgeArrivalPacket)field(s,"packet");
                    poses.add(Map.of("cast",packet.castIdentity(),"owner_id",p.getId(),"owner_object",System.identityHashCode(p),
                        "owner_is_current",p==mc.player,"world_is_current",p.level()==mc.level,
                        "stopped",field(s,"stopped"),"consumed",field(s,"consumed"),"consumed_frame",field(s,"consumedFrame"),"source_time",field(s,"consumedTime")));
                }
                for(var e:((Map<?,?>)staticField(particles,"ACCEPTED")).entrySet())if(playerUuid.equals(field(e.getKey(),"owner")))
                    accepted.add(Map.of("cast",field(e.getKey(),"cast"),"stopped",field(e.getValue(),"stopped"),"reason",field(e.getValue(),"reason"),
                        "source_starts",field(e.getValue(),"starts"),"source_ends",field(e.getValue(),"ends")));
                for(var e:((Map<?,?>)staticField(particles,"CASTS")).entrySet())if(playerUuid.equals(field(e.getKey(),"owner")))
                    live.add(Map.of("cast",field(e.getKey(),"cast"),"closed",field(e.getValue(),"closed")));
                return Map.of("body",poses,"particle_accepted",accepted,"particle_live",live,
                    "body_world_is_current",staticField(motion,"world")==mc.level,"particle_world_is_current",staticField(particles,"level")==mc.level);
            }
            private static void skin(net.minecraft.client.player.AbstractClientPlayer player,
                    com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips.Clip clip,String bone,
                    dev.kosmx.playerAnim.api.TransformType type,dev.kosmx.playerAnim.core.util.Vec3f value){
                if(!started||finished||player!=Minecraft.getInstance().player||type!=dev.kosmx.playerAnim.api.TransformType.ROTATION
                        ||!Set.of("body","torso","rightArm").contains(bone))return;
                var actual=com.atlanticpho.destiny2mod.client.animation.NativeStormsEdgeMotion.snapshot(player);
                if(!Objects.equals(actual.get("actual_completed_clip_identity"),System.identityHashCode(clip)))return;
                long cast=number(actual,"cast");if(retired.contains(cast)){failure="Retired arrival replayed an actual skin transform: "+cast;return;}
                if(!Float.isFinite(value.getX())||!Float.isFinite(value.getY())||!Float.isFinite(value.getZ())){failure="Nonfinite actual lifecycle arrival skin";return;}
                String key=cast+":"+actual.get("render_frame")+":"+bone;
                if(skinKeys.add(key))skin.add(Map.of("case",caseNumber,"step",step,"bone",bone,"cast",cast,"source",actual,
                    "clip_identity",System.identityHashCode(clip),"rotation_radians",new float[]{value.getX(),value.getY(),value.getZ()}));
            }
            private static void frame(){if(!started||finished||Minecraft.getInstance().level==null)return;
                try{for(var row:ArcNativeRenderObserver.capture()){
                    String kind=row.get("kind").getAsString();if(!kind.equals("held")&&!kind.equals("particle"))continue;
                    long cast=kind.equals("held")?row.get("cast").getAsLong():row.getAsJsonObject("cast").get("cast").getAsLong();
                    if(retired.contains(cast)&&(kind.equals("particle")||row.get("frame").getAsLong()>retiredPoseFrame.get(cast)))
                        throw new IllegalStateException("Retired arrival replayed a production "+kind+" draw: "+cast);
                    if(renderKeys.add(row.toString())){var copy=row.deepCopy();copy.addProperty("case",caseNumber);copy.addProperty("step",step);renders.add(copy);}
                }}catch(Throwable error){failure="Arrival lifecycle read-only render witness: "+error;}
            }
            private static StormsEdgeArrivalPacket start(long cast){return wire.stream().filter(w->w.caseNumber()==caseNumber&&w.arrival()!=null
                &&!w.arrival().stopped()&&(cast==0||w.arrival().castIdentity()==cast)).map(Wire::arrival).findFirst().orElse(null);}
            private static boolean stopObserved(){return wire.stream().anyMatch(w->w.caseNumber()==caseNumber&&w.arrival()!=null
                &&w.arrival().castIdentity()==arrivalCast&&w.arrival().stopped());}
            private static boolean consumers(long cast){return skin.stream().anyMatch(r->number(r,"cast")==cast)
                &&renders.stream().anyMatch(r->r.get("kind").getAsString().equals("held")&&r.get("cast").getAsLong()==cast
                    &&r.get("model").getAsString().equals("80C35066")&&r.get("submittedPasses").getAsInt()>0)
                &&renders.stream().anyMatch(r->r.get("kind").getAsString().equals("particle")&&r.getAsJsonObject("cast").get("cast").getAsLong()==cast
                    &&r.get("cpuLive").getAsInt()>0&&r.get("rasterDraws").getAsInt()>0
                    &&r.getAsJsonArray("cpuTags").toString().contains("80C34A99")&&r.getAsJsonArray("rasterTags").toString().contains("80C34A95"));}
            private static void requireServerActive(ServerPlayer p,String operation)throws ReflectiveOperationException {
                requireActiveWindow();
                var live=rawServer().stream().filter(r->((StormsEdgeArrivalPacket)r.get("start")).castIdentity()==arrivalCast).findFirst().orElseThrow();
                require(p.isAlive()&&p.level().getGameTime()<number(live,"until")&&number(live,"owner_id")==p.getId(),"Arrival already ended before "+operation);
                require(p.level().getGameTime()+2<number(live,"until"),"Arrival operation lacks time before natural stop");
                operationTick=p.level().getGameTime();note(operation,Map.of("scope","additional_arrival_ACTIVE","active",live,"client_sample",lastClientSample));
            }
            @SuppressWarnings("unchecked") private static void requireActiveWindow(){
                var raw=(Map<String,Object>)lastClientSample.get("arrival_sources");
                var body=((List<Map<String,Object>>)raw.get("body")).stream().filter(r->number(r,"cast")==arrivalCast
                    &&Boolean.TRUE.equals(r.get("world_is_current"))&&Boolean.TRUE.equals(r.get("owner_is_current"))).findFirst().orElseThrow();
                require(!Boolean.TRUE.equals(body.get("stopped"))&&((Number)body.get("source_time")).doubleValue()+2<35.0*20/30,
                    "Actual ACTIVE operation must precede original dagger frame35 with transport margin");
                require(((List<Map<String,Object>>)raw.get("particle_live")).stream().anyMatch(r->number(r,"cast")==arrivalCast&&!Boolean.TRUE.equals(r.get("closed"))),
                    "Actual arrival particle source is no longer ACTIVE before operation");
            }
            @SuppressWarnings("unchecked") private static boolean retired(Minecraft mc,View s,long cast)throws ReflectiveOperationException {
                if(!s.arrivalActive().isEmpty())return false;
                var raw=(Map<String,Object>)lastClientSample.get("arrival_sources");
                if(((List<Map<String,Object>>)raw.get("body")).stream().anyMatch(r->number(r,"cast")==cast
                    &&Boolean.TRUE.equals(r.get("world_is_current"))&&!Boolean.TRUE.equals(r.get("stopped"))))return false;
                if(((List<Map<String,Object>>)raw.get("particle_live")).stream().anyMatch(r->number(r,"cast")==cast))return false;
                return ArcNativeRenderObserver.arrivalRenderRetired(Set.of(cast));
            }
            private static void earlyStop(View s){
                require(operationTick>=0&&operationTick<arrivalUntil,"ACTIVE operation was not witnessed before source end");
                var stop=wire.stream().filter(w->w.caseNumber()==caseNumber&&w.arrival()!=null&&w.arrival().castIdentity()==arrivalCast&&w.arrival().stopped()).findFirst().orElseThrow();
                require(!stop.arrival().naturalEnd()&&stop.arrival().serverTick()<arrivalUntil,"Cancellation STOP arrived at natural expiry instead of from ACTIVE operation");
                require(s.arrivalActive().isEmpty(),"Old server ACTIVE survived cancellation");
            }
            private static void afterOriginal(Minecraft mc,View s,Map<String,Object> result)throws ReflectiveOperationException {
                originalResult=result;requestBaseline=requests();
                if(caseNumber==0){var packet=start(castIdentity);require(packet!=null&&consumers(packet.castIdentity()),"Miss/fuse arrival never reached actual skin, original dagger and Work3 raster consumers");
                    arrivalCast=packet.castIdentity();arrivalUntil=packet.serverTick()+NativeStormsEdgeArrival.END_SERVER_TICKS;
                    require(retired(mc,s,arrivalCast),"Naturally finished arrival retained body, dagger or particle render state");
                    var stop=wire.stream().filter(w->w.caseNumber()==caseNumber&&w.arrival()!=null&&w.arrival().castIdentity()==arrivalCast&&w.arrival().stopped()).findFirst().orElseThrow();
                    require(stop.arrival().naturalEnd()&&stop.arrival().serverTick()==arrivalUntil,"Natural arrival STOP did not follow its independent27tick deadline");
                    markRetired(arrivalCast);complete(mc,s,"arrival_natural_end_then_original_budget_expiry");
                }else go(100);
            }
            private static void complete(Minecraft mc,View s,String name){
                verify(wire.stream().filter(w->w.caseNumber()==caseNumber&&w.arrival()!=null&&w.arrival().castIdentity()==arrivalCast&&!w.arrival().stopped()).count()==1,
                    "Additional arrival has one actual START and no same-cast network replay");
                var sub=new LinkedHashMap<String,Object>();sub.put("id",name);sub.put("passed",true);sub.put("cast",arrivalCast);sub.put("source_until",arrivalUntil);
                sub.put("actual_operation_tick",operationTick);sub.put("paid_requests_before_addition",requestBaseline);sub.put("paid_requests_final",requests());
                sub.put("actual_skin_held_particle_consumers",true);sub.put("final_snapshot",s);sub.put("final_client_sample",lastClientSample);completed.add(sub);
                var result=new LinkedHashMap<>(originalResult);result.put("additional_subchecks",List.of(sub));completeCase(result);
            }
            private static void tick(Minecraft mc,View s)throws ReflectiveOperationException {
                switch(step){
                    case 100->{if(submit("prepare_additional_arrival_hit",p->{try{require(rawServer().isEmpty(),"Additional fixture must not hide an old arrival ACTIVE");}
                        catch(ReflectiveOperationException e){throw new IllegalStateException(e);}prepare(p);targets(p,8,false);
                        note("additional_arrival_fixture_before_paid_F",Map.of("original_in_flight_case_already_passed",true,"server_tick",p.level().getGameTime()));}))go(101);}
                    case 101->{if(!clientKind(GuardianClass.HUNTER)||!s.element().equals("ARC"))break;select(0,2);go(102);}
                    case 102->{if(!selected(mc,s)||s.charge()!=FistsRules.CHARGE||SuperClient.charge()!=FistsRules.CHARGE||s.busy()>0||AbilityClient.arcBusy()||mc.screen!=null)break;
                        require(requests()==requestBaseline,"Additional fixture sent unexpected F");ownerBefore=mc.player;ownerObjectBefore=s.playerObject();levelBefore=mc.level;click(SuperClient.SUPER);go(103);}
                    case 103->{var packet=start(0);if(packet==null)break;arrivalCast=packet.castIdentity();arrivalUntil=packet.serverTick()+NativeStormsEdgeArrival.END_SERVER_TICKS;
                        require(requests()==requestBaseline+1&&s.charge()<FistsRules.CHARGE,"Additional real F was not exactly one paid cast");
                        require(s.tick()+2<arrivalUntil,"Actual source body/held/particle consumers did not start before arrival operation deadline");
                        if(!consumers(arrivalCast))break;requireActiveWindow();
                        var contact=contacts.stream().filter(r->number(r,"identity")==arrivalCast).findFirst().orElseThrow();
                        require(number(contact,"direct_id")>=0&&contact.get("chosen_destination")!=null,"Additional arrival did not come from the real F direct hit");
                        note("additional_arrival_three_actual_consumers_started",Map.of("cast",arrivalCast,"server_tick",s.tick(),"active",s.arrivalActive(),"client_sample",lastClientSample));
                        if(caseNumber==1){expectSolar=true;NetworkHandler.sendToServer(new GuardianLoadoutRequest(GuardianLoadoutRequest.ELEMENT,0,GuardianElement.SOLAR.ordinal()));go(110);}
                        else if(submit("cancel_actual_arrival_ACTIVE",p->{try{requireServerActive(p,caseNumber==2?"arrival_ACTIVE_before_genericKill":"arrival_ACTIVE_before_Nether");}
                            catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
                            if(caseNumber==2){p.setInvulnerable(false);require(p.hurt(p.damageSources().genericKill(),Float.MAX_VALUE)&&!p.isAlive(),"Additional ACTIVE genericKill failed");}
                            else require(p.changeDimension(new net.minecraft.world.level.portal.DimensionTransition(Objects.requireNonNull(integrated.getLevel(Level.NETHER)),new Vec3(.5,80,.5),Vec3.ZERO,0,0,
                                net.minecraft.world.level.portal.DimensionTransition.DO_NOTHING))!=null,"Additional ACTIVE Nether transition rejected");}))go(caseNumber==2?120:130);}
                    case 110->{if(!solarObserved||!stopObserved()||!s.element().equals("SOLAR")||GuardianSkillClient.element()!=GuardianElement.SOLAR||!retired(mc,s,arrivalCast))break;
                        earlyStop(s);markRetired(arrivalCast);NetworkHandler.sendToServer(new GuardianLoadoutRequest(GuardianLoadoutRequest.ELEMENT,0,GuardianElement.ARC.ordinal()));go(111);}
                    case 111->{if(!s.element().equals("ARC")||GuardianSkillClient.element()!=GuardianElement.ARC)break;select(0,2);go(150);}
                    case 120->{if(!(mc.screen instanceof net.minecraft.client.gui.screens.DeathScreen death)||mc.player==null||mc.player.isAlive())break;
                        if(!stopObserved()||!retired(mc,s,arrivalCast))break;earlyStop(s);markRetired(arrivalCast);
                        var buttons=death.children().stream().filter(x->x instanceof net.minecraft.client.gui.components.Button b&&b.active
                            &&b.getMessage().getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents t&&t.getKey().equals("deathScreen.respawn")).toList();
                        if(buttons.isEmpty())break;require(buttons.size()==1,"Additional ACTIVE death requires one actual respawn button");
                        ((net.minecraft.client.gui.components.Button)buttons.getFirst()).onPress();go(121);}
                    case 121->{if(mc.player==null||mc.player==ownerBefore||!mc.player.isAlive()||!s.alive()||mc.screen!=null)break;
                        require(s.playerObject()!=ownerObjectBefore,"Additional ACTIVE respawn did not replace ServerPlayer");
                        require(s.superChoice()==2&&s.selected()==NativeStormsEdge.INVENTORY,"Additional ACTIVE respawn lost original Storm selection");go(150);}
                    case 130->{if(mc.level==null||mc.level==levelBefore||mc.level.dimension()!=Level.NETHER||!s.dimension().equals("minecraft:the_nether")||mc.screen!=null)break;
                        if(!stopObserved()||!retired(mc,s,arrivalCast))break;earlyStop(s);markRetired(arrivalCast);
                        if(submit("additional_arrival_return_Overworld",p->require(p.changeDimension(new net.minecraft.world.level.portal.DimensionTransition(integrated.overworld(),new Vec3(.5,80,.5),Vec3.ZERO,0,0,
                            net.minecraft.world.level.portal.DimensionTransition.DO_NOTHING))!=null,"Additional arrival return rejected")))go(131);}
                    case 131->{if(mc.level==null||mc.level==levelBefore||mc.level.dimension()!=Level.OVERWORLD||!s.dimension().equals("minecraft:overworld")||mc.screen!=null)break;select(0,2);go(150);}
                    case 150->{if(!selected(mc,s)||mc.screen!=null||s.busy()>0||s.active()>0||AbilityClient.arcBusy()||pending.get())break;
                        require(retired(mc,s,arrivalCast)&&s.state()==null&&s.rawSessions().isEmpty()&&s.owned().isEmpty()&&NativeStormsEdgeClient.remaining()==0,"Restored context retained an arrival or recast budget");
                        require(s.charge()<FistsRules.CHARGE&&SuperClient.charge()<FistsRules.CHARGE,"Additional ACTIVE cancellation refunded paid charge");
                        earlyStop(s);restoreTick=s.tick();restoredFrame=frames;click(SuperClient.SUPER);go(151);}
                    case 151->{require(retired(mc,s,arrivalCast),"Restored context replayed an old body, held prop or particle collector");
                        require(requests()==requestBaseline+1,"Low-energy F after ACTIVE cancellation sent a new ability request");
                        if(s.tick()-restoreTick<12||frames<restoredFrame+2)break;
                        complete(mc,s,caseNumber==1?"arrival_ACTIVE_element_cancel_restore_no_replay":caseNumber==2?"arrival_ACTIVE_death_respawn_no_replay":"arrival_ACTIVE_dimension_roundtrip_no_replay");}
                    default->throw new IllegalStateException("Unknown additional arrival lifecycle step "+step);
                }
            }
        }

        private static void finish(Throwable error){if(finished)return;finished=true;AbilityClient.MELEE.setDown(false);SuperClient.SUPER.setDown(false);
            try{if(directory==null)directory=Path.of(System.getProperty("destiny2mod.guardianFeedbackOutput",Minecraft.getInstance().gameDirectory.toPath().resolve("arc-lifecycle-evidence").toString()));Files.createDirectories(directory);
                var receipt=new LinkedHashMap<String,Object>();receipt.put("frozen_candidate_sha256",System.getProperty("destiny2mod.guardianFeedbackCandidate",""));
                receipt.put("frozen_plan_sha256",System.getProperty("destiny2mod.guardianFeedbackPlanSha256",""));receipt.put("arc_lifecycle",true);
                receipt.put("complete",error==null&&passed.size()==IDS.length);receipt.put("all_logic_passed",error==null&&passed.size()==IDS.length);
                receipt.put("visual_acceptance",false);receipt.put("audible_acceptance",false);receipt.put("required_cases",IDS.length);receipt.put("completed_cases",passed.size());
                receipt.put("cases",passed);receipt.put("case_results",results);receipt.put("checks",assertions);receipt.put("phase",step);receipt.put("error",error==null?null:error.toString());
                receipt.put("failed_cases",error==null?List.of():List.of(Map.of("name",caseNumber<IDS.length?IDS[caseNumber]:"lifecycle_finish","phase",step,"error",error.toString())));
                receipt.put("not_attempted_cases",Arrays.asList(IDS).subList(Math.min(IDS.length,caseNumber+1),IDS.length));
                receipt.put("server_snapshots",snapshots);receipt.put("client_raw_and_public_states",clientSamples);receipt.put("network_packets",List.copyOf(wire));
                receipt.put("lifecycle_observations",List.copyOf(notes));receipt.put("storm_contacts",List.copyOf(contacts));receipt.put("fixture_isolation",List.copyOf(fixtureIsolation));
                receipt.put("additional_arrival_active_schema",1);receipt.put("additional_required_subchecks",4);receipt.put("additional_completed_subchecks",ArrivalActive.completed.size());
                receipt.put("additional_arrival_active_results",ArrivalActive.completed);receipt.put("arrival_actual_native_skin",ArrivalActive.skin);receipt.put("arrival_actual_native_render_receipts",ArrivalActive.renders);
                receipt.put("unresolved",List.of("Original Destiny lifecycle clocks and Arc visuals are not accepted by these MC lifecycle tests","Audible and visual user acceptance"));
                Files.writeString(directory.resolve("receipt.json"),new GsonBuilder().setPrettyPrinting().create().toJson(receipt));
            }catch(Throwable write){Destiny2Mod.LOGGER.error("[ArcLife] receipt",write);}
            if(error!=null)Destiny2Mod.LOGGER.error("[ArcLife] actual lifecycle case failed",error);
            Minecraft.getInstance().stop();
        }
    }
    private ArcIntegrationClientSmoke(){}
}
