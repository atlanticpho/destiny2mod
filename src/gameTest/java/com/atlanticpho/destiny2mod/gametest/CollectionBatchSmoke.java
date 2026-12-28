package com.atlanticpho.destiny2mod.gametest;
import com.atlanticpho.destiny2mod.collection.CollectionCatalogue;
import com.atlanticpho.destiny2mod.client.gameplay.LocalPlayerRecoil;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.client.render.NativeLensRenderer;
import com.atlanticpho.destiny2mod.client.render.NativeProjectileEffects;
import com.atlanticpho.destiny2mod.client.render.NativeBeamEffects;
import com.atlanticpho.destiny2mod.client.render.NativePerkParticles;
import com.atlanticpho.destiny2mod.client.render.NativeAreaEffect;
import com.atlanticpho.destiny2mod.client.render.SourceRocketVisualState;
import com.atlanticpho.destiny2mod.item.SourceSwordItem;
import com.atlanticpho.destiny2mod.client.animation.SourceSwordPose;
import com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips;
import com.atlanticpho.destiny2mod.client.collection.*;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.google.gson.*;
import net.minecraft.client.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import com.atlanticpho.destiny2mod.client.mobility.SparrowExhaust;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import java.nio.file.*;
import java.util.*;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.client.render.WeaponResourcePreparation;
import com.atlanticpho.destiny2mod.client.render.UploadState;
import com.atlanticpho.destiny2mod.client.mobility.EmoteClient;

/** Batch registration/loading/render evidence, separate from native behavior fidelity. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class CollectionBatchSmoke {
    private static final boolean TEXTURE_TEST=Boolean.getBoolean("destiny2mod.textureProbe");
    private static void sample(String label){
        try{
            Files.createDirectories(OUT);
            var r=Runtime.getRuntime();
            long direct=java.lang.management.ManagementFactory.getPlatformMXBeans(java.lang.management.BufferPoolMXBean.class)
                .stream().filter(b->b.getName().equals("direct")).mapToLong(b->b.getMemoryUsed()).sum();
            Files.writeString(OUT.resolve("usage.csv"),System.currentTimeMillis()+","+label+","+(r.totalMemory()-r.freeMemory())+","+direct+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);
        }catch(java.io.IOException e){throw new IllegalStateException(e);}
    }
    private static String info(){
        return glGetTexLevelParameteri(GL_TEXTURE_2D,0,GL_TEXTURE_WIDTH)+"x"+glGetTexLevelParameteri(GL_TEXTURE_2D,0,GL_TEXTURE_HEIGHT)
           +" format="+Integer.toHexString(glGetTexLevelParameteri(GL_TEXTURE_2D,0,GL_TEXTURE_INTERNAL_FORMAT))
           +" levels="+(1+glGetTexParameteri(GL_TEXTURE_2D,0x813D))+" compressed="+glGetTexLevelParameteri(GL_TEXTURE_2D,0,0x86a1);
    }
    private static void gunEvidence(Minecraft mc,String id){
        var sizes=new LinkedHashMap<String,String>();
        try(var state=new UploadState()){
            for(var suffix:List.of("", "_n", "_s", "_e")){
                var key=ResourceLocation.fromNamespaceAndPath("destiny2_gunpack","textures/gun/uv/"+id+suffix+".png");
                var texture=mc.getTextureManager().getTexture(key,null);
                if(texture!=null){texture.bind();sizes.put(key.toString(),info());}
            }
        }
        textures.put(id,sizes);
    }
    private static boolean weaponsOnly;
    private static int paintIndex;
    private static long propBefore,recoilErrors;
    private static float originalPitch,originalYaw;
    private static void recoil(Minecraft mc,String id){
        var stack=mc.player.getMainHandItem();
        var data=com.atlanticpho.destiny2mod.item.GunDataAccess.gunData(stack).orElseThrow();
        var stats=data.getNativePerkStats();
        if(stats==null||data.getSourceRecoil()==null){defect("Missing recoil "+id);return;}
        for(String channel:stats.curves.keySet())if(!Double.isFinite(stats.valueFor(stack,channel,false)))defect("Nonfinite "+id+channel);
        var p=mc.player;
        originalPitch=p.getXRot();originalYaw=p.getYRot();
        long before=LocalPlayerRecoil.angularShots;
        recoilErrors=LocalPlayerRecoil.angularFailures;
        for(int n=0;n<3;n++)LocalPlayerRecoil.fired(p,stack,data);
        if(LocalPlayerRecoil.angularShots!=before+3)defect("Angular dispatch "+id);
        record("recoil",id,"shots="+(LocalPlayerRecoil.angularShots-before)+" channels="+stats.curves.size()+" fraction="+LocalPlayerRecoil.angularFraction());
    }
    private static List<String> ornaments;
    private static int tick,index,phase,waitUntil,checkedFrames;
    private static final Map<String,Object> uploads=new LinkedHashMap<>();
    private static final Map<String,Object> textures=new LinkedHashMap<>();
    @SubscribeEvent public static void frame(net.neoforged.neoforge.client.event.RenderFrameEvent.Pre event){
        if(!Boolean.getBoolean("destiny2mod.collectionBatchSmoke")||finished)return;
        var mc=Minecraft.getInstance();
        long w=mc.getWindow().getWindow();
        if(glfwGetWindowAttrib(w,GLFW_VISIBLE)!=0||glfwGetWindowAttrib(w,GLFW_FOCUSED)!=0||
            glfwGetInputMode(w,GLFW_CURSOR)!=GLFW_CURSOR_NORMAL||mc.mouseHandler.isMouseGrabbed())
            throw new AssertionError("Expected hidden collection window without desktop input");
        if(checkedFrames==0)com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[CollectionWindow] hidden and unfocused, cursor normal, GL={}",glGetString(GL_VERSION));
        if(TEXTURE_TEST&&checkedFrames==0){
            sample("startup");
            try{Files.writeString(OUT.resolve("pid"),Long.toString(ProcessHandle.current().pid()));}
            catch(java.io.IOException e){throw new IllegalStateException(e);}
        }
        checkedFrames++;
    }
    private static void textureEvidence(Minecraft mc,String id){
        Map<String,String> sizes=new LinkedHashMap<>();
        try(var state=new UploadState()){
            for(var key:CollectionAssets.model(id).inputs()){
                if(sizes.containsKey(key.toString()))continue;
                mc.getTextureManager().getTexture(key).bind();
                int width=glGetTexLevelParameteri(GL_TEXTURE_2D,0,GL_TEXTURE_WIDTH);
                int height=glGetTexLevelParameteri(GL_TEXTURE_2D,0,GL_TEXTURE_HEIGHT);
                if(width<=0||height<=0)defect("Empty GL texture "+key);
                sizes.put(key.toString(),TEXTURE_TEST?info():width+"x"+height);
            }
        }
        textures.put(id,sizes);
    }
    private static boolean finished,started;
    private static final List<String> defects=new ArrayList<>();
    private static void defect(String reason){
        defects.add(reason);
        com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.error("[CollectionBatch] {}",reason);
    }
    private static volatile boolean serverReady;
    private static volatile long worldTick, swordDeadline;
    @SubscribeEvent public static void worldClock(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event){
        if(Boolean.getBoolean("destiny2mod.collectionBatchSmoke"))worldTick=event.getServer().overworld().getGameTime();
        if(Boolean.getBoolean("destiny2mod.gearNativeProbe")&&serverFailure==null){
            try{GearNativeProbe.observeHolster(worldTick);}catch(Throwable t){serverFailure=t;}
        }
    }
    private static volatile Throwable serverFailure;
    private static final List<Map<String,Object>> rows=new ArrayList<>();
    private static List<String> weapons, swords;
    private static long previousDraws;
    private static void server(Minecraft mc,java.util.function.Consumer<net.minecraft.server.level.ServerPlayer> work){
        var service=mc.getSingleplayerServer();
        var uuid=mc.player.getUUID();
        serverReady=false;
        // Client ticks can continue while the integrated server is paused or
        // catching up. Measure combo inputs on the same world clock as combat.
        int ticks=switch(phase){
            case 20,21,22,23->35;case 24->8;case 25->34;case 26->18;case 27,30->32;
            case 28,31,34->22;case 29->50;case 32->18;case 33->4;case 10->35;case 11->9;case 12->7;case 13->12;case 14->15;default->0;};
        service.execute(()->{
            try {
                work.accept(service.getPlayerList().getPlayer(uuid));
                swordDeadline=service.overworld().getGameTime()+ticks;
                serverReady=true;
            }
            catch(Throwable failure){serverFailure=failure;}
        });
    }
    private static void checkClip(String id){
        if(id!=null&&GuardianMotionClips.get(SourceSwordPose.resource(id))==null)
            throw new AssertionError("Missing prepared clip: "+id);
    }
    private static final String BLADE="weapon_3049715579", EYES="weapon_2399110176", GRIP="weapon_370712896";
    private static final Map<String,Set<String>> liveLayers=new TreeMap<>();
    private static long launches;
    private static int targetId;
    // Eyes has two transparent draws and three opaque PBR charts. Only the
    // former submit through the late lens renderer when Photon is enabled.
    private static final Map<String,Long> baselineUpdates=new TreeMap<>();
    private static final Map<String,Set<String>> chartConstants=new TreeMap<>();
    private static void sampleEyesAtlas(boolean baseline){
        var snapshot=com.atlanticpho.destiny2mod.client.render.SourceOpaquePbrAtlas.snapshotForTest();
        if(Boolean.TRUE.equals(snapshot.get("failed")))throw new AssertionError("Eyes PBR atlas failed");
        var charts=(Map<?,?>)snapshot.get("materials");
        for(String id:List.of("80CFB2D2","80CFB974","80CFB975")){
            if(!(charts.get(id) instanceof Map<?,?> chart))continue;
            long count=((Number)chart.get("updates")).longValue();
            if(baseline){baselineUpdates.put(id,count);continue;}
            if(count<=baselineUpdates.getOrDefault(id,0L))continue;
            String sha=String.valueOf(chart.get("last_constants_sha256"));
            if(sha.equals("null")||sha.isBlank())continue;
            chartConstants.computeIfAbsent(id,key->new HashSet<>()).add(sha);
        }
    }
    private static void special(Minecraft mc){
        int step=phase;
        switch(step){
            case 20 -> {
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                server(mc,p->{
                    p.teleportTo(p.serverLevel(),0,80,3,180,0);
                    var stack=new ItemStack(ModRegistry.GENERATED_GUNS.get(BLADE));
                    ((SourceSwordItem)stack.getItem()).initializeStoredComponents(stack);
                    p.getInventory().selected=0;p.getInventory().setItem(0,stack);p.inventoryMenu.broadcastChanges();
                });
            }
            case 21,22,23 -> server(mc,p->{
                if(!SourceSwordCombat.attack(p,false))defect("Light declined "+step);
                String key=SourceSwordCombat.actionState(p).action();
                record("praxic-combo",BLADE,key);
                if(!("light_"+(step-20)).equals(key))defect("Bad light chain "+key);
            });
            case 24 -> server(mc,p->{
                PraxicBladeCombat.heavy(p,true);PraxicBladeCombat.heavy(p,false);
                var state=SourceSwordCombat.actionState(p);
                record("praxic-finisher",BLADE,String.valueOf(state.action()));
                if(!"heavy".equals(state.action())||PraxicBladeCombat.away(p))defect("Praxic finisher");
            });
            case 25 -> {capture(mc,"praxic_finisher");server(mc,p->{});}
            case 26 -> server(mc,p->{
                p.teleportTo(p.serverLevel(),0,80,3,180,0);
                var target=net.minecraft.world.entity.EntityType.ZOMBIE.create(p.serverLevel());
                target.setNoAi(true);target.setNoGravity(true);target.setPos(1.2,80.65,-.6);
                target.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new ItemStack(net.minecraft.world.item.Items.NETHERITE_HELMET));
                p.serverLevel().addFreshEntity(target);targetId=target.getId();
                PraxicBladeCombat.heavy(p,true);PraxicBladeCombat.heavy(p,false);
                if(PraxicBladeCombat.away(p))defect("Windup reported as flying");
            });
            case 27,30 -> {
                capture(mc,step==27?"praxic_tracking":"praxic_charged");
                boolean hidden=com.atlanticpho.destiny2mod.perk.SharedPerkEffects.state(mc.player.getMainHandItem()).getBoolean("renegades_praxic_out");
                server(mc,p->{
                    var f=PraxicBladeCombat.flightState(p);
                    record("praxic-flight",BLADE,"hidden="+hidden+" "+f);
                    if(!hidden||!f.away()||f.charged()!=(step==30)||f.returning())defect("Praxic flight "+step+" "+f);
                    if(step==27){
                        if(f.hits()!=1)defect("Tracking contacts "+f);
                        var target=p.level().getEntity(targetId);
                        if(target!=null)target.discard();
                        SourceSwordCombat.attack(p,false);
                    }
                    else{
                        if(f.position()==null||Math.abs(f.position().distanceTo(f.origin())-24)>.05)defect("Praxic hold distance");
                        PraxicBladeCombat.heavy(p,false);
                    }
                    if(!PraxicBladeCombat.flightState(p).returning())defect("Recall not entered");
                });
            }
            case 28,31 -> server(mc,p->{
                var f=PraxicBladeCombat.flightState(p);
                record("praxic-return",BLADE,f.toString());
                if(f.away()||f.returning()||f.charged()||f.position()!=null||f.hits()!=0)defect("Stale blade after recall "+f);
            });
            case 29 -> server(mc,p->PraxicBladeCombat.heavy(p,true));
            case 32 -> {
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                server(mc,p->{
                    var gun=new ItemStack(ModRegistry.GENERATED_GUNS.get(GRIP));
                    p.getInventory().setItem(0,gun);p.inventoryMenu.broadcastChanges();
                    p.teleportTo(p.serverLevel(),0,80,3,180,9);
                    var pos=p.position().add(0,.5,-5);
                    var projectile=new net.minecraft.world.entity.projectile.Snowball(p.serverLevel(),p);
                    projectile.setDeltaMovement(0,0,-1);
                    int n=StasisCrystalCombat.chargedImpact(p.serverLevel(),projectile,p,pos,SourceChargeGrenade.of(gun));
                    record("grip-charged-impact",GRIP,"created="+n);
                    if(n==0)defect("No Grip crystals");
                });
            }
            case 33 -> {
                var crystals=mc.level.getEntitiesOfClass(com.atlanticpho.destiny2mod.entity.StasisCrystalEntity.class,mc.player.getBoundingBox().inflate(10));
                record("grip-native-surface",GRIP,"formed="+crystals.size());
                if(crystals.isEmpty()||crystals.stream().anyMatch(b->b.skillBlock()||b.planter()!=mc.player.getId()||b.growth(0)!=1||b.lifetime()<=0))defect("Grip surface clock");
                capture(mc,"grip_crystals");
                server(mc,p->{
                    for(var b:p.level().getEntitiesOfClass(com.atlanticpho.destiny2mod.entity.StasisCrystalEntity.class,p.getBoundingBox().inflate(10)))
                        b.hurt(p.damageSources().playerAttack(p),10000);
                });
            }
            case 34 -> {capture(mc,"grip_fracture");server(mc,p->{
                p.getInventory().setItem(0,ItemStack.EMPTY);p.inventoryMenu.broadcastChanges();
                p.teleportTo(p.serverLevel(),0,80,3,180,-12);
            });}
            case 35 -> {
                liveLayers.clear();baselineUpdates.clear();chartConstants.clear();sampleEyesAtlas(true);
                NativeLensRenderer.submittedLayer=(layer,inputs)->{
                    if(!inputs.containsKey("CF0637C7"))return;
                    String value="target="+inputs.get("1067404C")[0]+" marked="+inputs.get("7B8F8685")[0]+" fire="+inputs.get("59E4FF8D")[0];
                    liveLayers.computeIfAbsent(layer.material,x->new TreeSet<>()).add(value);
                };
                combatAge=0;
            }
            case 36 -> {
                sampleEyesAtlas(false);
                if(!combatTick(mc,EYES))return;
                combatAge=0;NativeLensRenderer.submittedLayer=null;
                record("eyes-live-materials",EYES,"launches="+launches+" "+liveLayers);
                com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[EyesMaterials] {} {}",launches,liveLayers);
                var counts=new TreeMap<String,Integer>();
                chartConstants.forEach((material,hashes)->counts.put(material,hashes.size()));
                record("eyes-pbr-constants",EYES,counts.toString());
                uploads.put("eyes-pbr",com.atlanticpho.destiny2mod.client.render.SourceOpaquePbrAtlas.snapshotForTest());
                if(counts.size()!=3||counts.values().stream().anyMatch(n->n<2))defect("Missing or static Eyes PBR charts "+counts);
                if(launches!=6||!liveLayers.keySet().containsAll(Set.of("80CFB2BB","80CFFBF3"))||!liveLayers.toString().contains("target=1.0")||!liveLayers.toString().contains("fire=1.0"))defect("Eyes inputs "+launches+" "+liveLayers);
                server(mc,p->{var target=p.level().getEntity(targetId);if(target!=null)target.discard();});
                phase=37;index=0;waitUntil=tick+15;return;
            }
            case 37 -> {
                if(Boolean.getBoolean("destiny2mod.collectionSpecial")){finish(mc,null);return;}
                phase=10;return;
            }
        }
        phase++;
    }
    private static void swordPhase(Minecraft mc){
        if(index==swords.size()){
            index=0;phase=0;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            return;
        }
        String id=swords.get(index);
        switch(phase){
            case 10 -> {
                mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                var stack=new ItemStack(ModRegistry.GENERATED_GUNS.get(id));
                var profile=SourceSwordCombat.profile(stack);
                if(profile==null||profile.guard==null)throw new AssertionError("Missing sword profile "+id);
                checkClip(profile.idleClip);checkClip(profile.guard.clip);checkClip(profile.guard.enterClip);checkClip(profile.guard.exitClip);
                for(var action:profile.actions.values())checkClip(action.clip);
                if(profile.locomotion!=null)for(var set:profile.locomotion.motionSets)for(var sample:set.samples)checkClip(sample.clip);
                previousDraws=SourceSwordPose.heldDraws;
                server(mc,p->{
                    p.teleportTo(p.serverLevel(),0,80,3,180,0);
                    p.getAbilities().flying=false;p.onUpdateAbilities();
                    p.getInventory().selected=0;
                    var held=stack.copy();
                    ((SourceSwordItem)held.getItem()).initializeStoredComponents(held);
                    p.getInventory().setItem(0,held);p.inventoryMenu.broadcastChanges();
                });
                waitUntil=tick+35;
            }
            case 11 -> {
                capture(mc,id+"_idle");
                record("sword-mount",id,SourceSwordPose.heldDraws>previousDraws?"drawn":"not observed");
                if(SourceSwordPose.heldDraws==previousDraws)defect("No held blade draw "+id);
                server(mc,p->{
                    SourceSwordCombat.guard(p,true);
                    if(!SourceSwordCombat.guarding(p))throw new AssertionError("Guard rejected "+id);
                });
                waitUntil=tick+9;
            }
            case 12 -> {
                capture(mc,id+"_guard");
                server(mc,p->{
                    SourceSwordCombat.guard(p,false);
                    if(SourceSwordCombat.guarding(p)||!SourceSwordCombat.attack(p,false))throw new AssertionError("Light rejected "+id);
                });
                waitUntil=tick+7;
            }
            case 13 -> {
                capture(mc,id+"_light");
                server(mc,p->{
                    var state=SourceSwordCombat.actionState(p);
                    if(state==null||state.action()==null||!state.action().startsWith("light"))throw new AssertionError("Unexpected light "+id+" "+state);
                    if(!SourceSwordCombat.attack(p,true))throw new AssertionError("Heavy rejected "+id);
                });
                waitUntil=tick+12;
            }
            case 14 -> {
                capture(mc,id+"_followup");
                server(mc,p->{
                    var state=SourceSwordCombat.actionState(p);
                    var transition=SourceSwordCombat.followUpTransition(p);
                    var profile=SourceSwordCombat.profile(p.getMainHandItem());
                    boolean window=profile.actions.get("light_1").followUps.stream().anyMatch(w->w.input.equals("heavy"));
                    if(window&&(transition==null||!"heavy".equals(state.action())))throw new AssertionError("Missing heavy transition "+id+" "+state);
                    if(transition!=null)record("sword-server-ticks",id,"start="+transition.fromTick()+" input="+transition.receivedTick()+" due="+transition.deadlineTick()+" executed="+transition.executedTick());
                    record("sword-guard-light-heavy",id,transition!=null?"transition "+transition.sourceWindow():"queued="+state.queuedHeavy());
                });
                waitUntil=tick+15;
            }
            case 15 -> {
                server(mc,p->{
                    var state=SourceSwordCombat.actionState(p);
                    record("sword-action-after-queue",id,String.valueOf(state.action()));
                });
                index++;phase=10;waitUntil=tick+2;return;
            }
            default -> throw new IllegalStateException("Unknown sword phase");
        }
        phase++;
    }
    // A second pass exercises gun input and server decisions in the same isolated world setup.
    // Only the game-owned key state is used for charged triggers. No OS input is sent.
    private static volatile String expectedVariant;
    private static int combatAge,triggerTick,releaseTick;
    private static long releaseAt;
    private static boolean smooth,stall;
    private static boolean sideFlightProbe;
    private static boolean beamTest,beamCaptured,beamTiming;
    private static Set<String> beamFixtures=Set.of();
    private static long beamStart,beamEnd,maxBeamGap,lastSubmissions;
    private static int drawnFrames,skippedFrames,pendingFrames;
    private static long beamPackets,beamSegments;
    private static String beamView;
    private static List<String> limits=List.of();
    private static int requestedRounds;
    private static boolean repeatBowDraw,capturedRedraw;
    private static long shotsAtTrigger, rejectedAtTrigger, confirmedAtTrigger;
    private static final StringBuilder trajectory=new StringBuilder("weapon,limit,ns,shots,pitch,yaw,queuedPitch,usedPitch,pending,sourceDuration,failures,releaseTick,cameraPitch,cameraYaw\n");
    private static float cameraPitch,cameraYaw;
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST)
    public static void view(net.neoforged.neoforge.client.event.ViewportEvent.ComputeCameraAngles event){
        if(smooth){cameraPitch=event.getPitch();cameraYaw=event.getYaw();}
        if(rideAge>=130&&rideAge<200){
            event.setYaw(rideAge<155?90:rideAge<178?-90:135);
            event.setPitch(rideAge<178?3:19);
        }
    }
    @SubscribeEvent public static void trajectory(net.neoforged.neoforge.client.event.RenderFrameEvent.Post event){
        if(!smooth||finished||gunUnderTest==null||triggerTick==0)return;
        if(beamTest&&beamTiming){
            if(lastSubmissions!=NativeBeamEffects.drawSubmissions){
                lastSubmissions=NativeBeamEffects.drawSubmissions;
                long now=System.nanoTime();
                if(beamStart==0)beamStart=now;
                else maxBeamGap=Math.max(maxBeamGap,now-beamEnd);
                beamEnd=now;drawnFrames++;
                skippedFrames+=pendingFrames;pendingFrames=0;
            }else if(beamStart!=0)pendingFrames++;
        }
        var p=Minecraft.getInstance().player;
        if(p!=null)trajectory.append(gunUnderTest).append(',').append(Minecraft.getInstance().options.framerateLimit().get()).append(',').append(System.nanoTime()).append(',')
            .append(LocalPlayerRecoil.angularShots).append(',').append(p.getXRot()).append(',').append(p.getYRot()).append(',')
            .append(LocalPlayerRecoil.queuedAimPitchRadians()).append(',').append(LocalPlayerRecoil.consumedAimPitchRadians()).append(',')
            .append(LocalPlayerRecoil.pendingAimCount()).append(',').append(LocalPlayerRecoil.lastShotDuration()).append(',')
            .append(LocalPlayerRecoil.angularFailures).append(',').append(releaseTick).append(',').append(cameraPitch).append(',').append(cameraYaw).append('\n');
    }
    private static float adsPeak;
    private static volatile String gunUnderTest;
    private static volatile int admitted,magazine,leastAmmo,currentAmmo,observations;
    private static int observedAtRelease;
    private static volatile int projectiles,expectedVolley,reloadPlan;
    private static long muzzleStart,pathStart,particleStart,contactStart,contactFrames,flightFrames;
    private static boolean shotImpactCapture;
    private static int contactPixels;
    private static boolean pelletTest(String id){
        return exoticChecks&&(id.equals("weapon_1523151869")||id.equals("weapon_1168625549")||id.equals("weapon_92459755"));
    }
    private static void probeContact(Minecraft mc,String id,Runnable draw){
        var target=mc.getMainRenderTarget();
        try(var before=net.minecraft.client.Screenshot.takeScreenshot(target)){
            draw.run();
            try(var after=net.minecraft.client.Screenshot.takeScreenshot(target)){
                for(int y=0;y<after.getHeight();y++)for(int x=0;x<after.getWidth();x++)
                    if(((before.getPixelRGBA(x,y)^after.getPixelRGBA(x,y))&0xffffff)!=0)contactPixels++;
                if(contactPixels>0){
                    NativePerkParticles.pelletProbe=null;
                    var dir=OUT.resolve("screenshots");
                    before.writeToFile(dir.resolve(id+"_before.png"));
                    after.writeToFile(dir.resolve(id+"_impact.png"));
                }
            }
        }catch(java.io.IOException ex){throw new IllegalStateException(ex);}
    }
    private static final Set<String> liveOptics=new LinkedHashSet<>();
    private static long firstCore,firstStrip;
    private static boolean exhaustCheck;
    private static long firstWake;
    private static void engineView(Minecraft mc){
        var vehicles=models.stream().filter(e->e.kind().equals("sparrow")).toList();
        int slot=(rideAge-200)/88,step=(rideAge-200)%88;
        var v=(com.atlanticpho.destiny2mod.mobility.SparrowEntity)mc.player.getVehicle();
        if(slot>=vehicles.size()){mc.setCameraEntity(mc.player);finish(mc,null);return;}
        String id=vehicles.get(slot).id();
        if(step==0){
            mc.options.keyUp.setDown(false);mc.options.keyUse.setDown(false);mc.options.keyAttack.setDown(false);
            server(mc,p->{
                var vehicle=(com.atlanticpho.destiny2mod.mobility.SparrowEntity)p.getVehicle();
                vehicle.park();vehicle.collectionId(id);vehicle.setPos(0,80,3);
            });
        }
        // The detached test camera follows the mount. Simulate only the isolated game's mappings.
        float yaw=v.getYRot();
        var target=v.position().add(net.minecraft.world.phys.Vec3.directionFromRotation(0,yaw).scale(step<54?-2.8:-3.4));
        var camera=new net.minecraft.world.entity.decoration.ArmorStand(mc.level,target.x,v.getY()-.87,target.z);
        float side=yaw-(step<54?90:56);
        camera.setYRot(side);camera.setYHeadRot(side);camera.yHeadRotO=side;
        camera.setXRot(5);camera.setOldPosAndRot();
        mc.setCameraEntity(camera);mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        if(step==20||step==51||step==58){
            var eye=mc.gameRenderer.getMainCamera();
            record("engine-camera",id,"yaw="+yaw+" eye="+eye.getYRot()+" offset="+eye.getPosition().subtract(v.position()));
        }
        if(step==20){
            if(!id.equals(v.collectionId()))throw new AssertionError("Unsynced Sparrow "+id);
            firstWake=SparrowExhaust.wakeSegments;firstCore=SparrowExhaust.plumes;firstStrip=SparrowExhaust.strips;
            capture(mc,id+"_park");
            mc.options.keyUp.setDown(true);
        }
        if(step==32){
            capture(mc,id+"_cruise");
            if(SparrowExhaust.plumes!=firstCore)defects.add(id+" boost core active before boost");
            mc.options.keyUse.setDown(true);
        }
        if(step==51||step==58){
            capture(mc,id+"_boost"+step);
            long cores=SparrowExhaust.plumes-firstCore,strips=SparrowExhaust.strips-firstStrip;
            record("engine",id,"tick="+step+" speed="+v.groundSpeed()+" boost="+v.boosting()+" plumes="+cores+" strips="+strips+" axialTotal="+SparrowExhaust.axialPoints+" interiorTotal="+SparrowExhaust.interiorSamples+" wakeSegments="+(SparrowExhaust.wakeSegments-firstWake));
            if(step==58){
                if(!v.boosting()||cores<=0||strips<=0||SparrowExhaust.wakeSegments<=firstWake||v.groundSpeed()<=0)defects.add(id+" boost test failed");
                mc.options.keyUse.setDown(false);mc.options.keyUp.setDown(false);mc.options.keyAttack.setDown(true);
            }
        }
        if(step==74){firstWake=SparrowExhaust.wakeSegments;firstCore=SparrowExhaust.plumes;}
        if(step==86){
            capture(mc,id+"_brake");
            if(v.boosting()||SparrowExhaust.plumes!=firstCore)defects.add(id+" core after braking");
            mc.options.keyAttack.setDown(false);
        }
    }
    private static boolean exoticChecks,exoticDone;
    private static int exoticTick;
    private static long lastExoticTick=Long.MIN_VALUE;
    private static volatile long firstLightTick,secondLightTick,cageStart;
    @SubscribeEvent public static void measureRelicContact(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post event){
        if(event.getEntity()!=subject||!(event.getSource() instanceof ShotContext.GunDamageSource g)
                ||!(g.getEntity() instanceof net.minecraft.server.level.ServerPlayer p)
                ||!g.shot().weaponSnapshot().is(com.atlanticpho.destiny2mod.registry.ModRegistry.EFFIGY_ORB.get()))return;
        var data=SourceEffigyOrbCombat.data(g.shot().weaponSnapshot());
        long now=p.level().getGameTime(),start=data.getLong("effigy_action_tick");
        com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[RelicDamage] action={} air={} start={} now={} delay={} supported={} actual={}",
                data.getString("effigy_action"),data.getBoolean("effigy_air"),start,now,now-start,SourceEffigyOrbCombat.supported(p),event.getNewDamage());
    }
    private static volatile java.util.UUID lightOwner;
    @SubscribeEvent public static void checkSecondLight(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event){
        if(lightOwner==null)return;
        var p=event.getServer().getPlayerList().getPlayer(lightOwner);
        if(p==null)return;
        long elapsed=p.level().getGameTime()-firstLightTick;
        try{
            if(elapsed==7){
                if(subject.getHealth()>=1000)throw new AssertionError("Missing delayed light hit "+p.position()+" "+p.getLookAngle());
                subject.discard();SourceEffigyOrbCombat.input(p,0);
                if(!SourceEffigyOrbCombat.data(p.getMainHandItem()).contains("effigy_queued"))
                    throw new AssertionError("Second light was not queued at +7");
            }
            if(elapsed>=10){
                var data=SourceEffigyOrbCombat.data(p.getMainHandItem());
                if(data.getBoolean("effigy_light_first")||data.contains("effigy_queued")
                        ||data.getLong("effigy_action_tick")!=firstLightTick+10)
                    throw new AssertionError("Buffered second light failed "+elapsed+" "+data);
                secondLightTick=data.getLong("effigy_action_tick");lightOwner=null;
            }
        }catch(Throwable ex){serverFailure=ex;lightOwner=null;}
    }
    private static net.minecraft.world.entity.monster.Husk subject;
    private static float ticuuArea;
    private static net.minecraft.world.entity.item.ItemEntity relic;
    private static volatile long firstPulse;
    private static volatile boolean restored,deadPool;
    private static volatile String stowedId;
    private static ItemStack exoticGun(net.minecraft.server.level.ServerPlayer p,String id){
        var stack=new ItemStack(fixtureItem(id));
        ((com.atlanticpho.destiny2mod.item.GunItem)stack.getItem()).initializeStoredComponents(stack);
        ShotContext.ensureWeaponId(stack);p.getInventory().selected=0;p.getInventory().setItem(0,stack);
        p.inventoryMenu.broadcastChanges();return stack;
    }
    private static net.minecraft.world.entity.monster.Husk actor(net.minecraft.server.level.ServerPlayer p){
        var e=net.minecraft.world.entity.EntityType.HUSK.create(p.serverLevel());
        e.setNoAi(true);e.setPersistenceRequired();e.setPos(0,80,-2);
        e.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000);
        e.setHealth(1000);p.serverLevel().addFreshEntity(e);return e;
    }
    // An integrated server can advance several ticks during one software-rendered
    // frame. Drive hits and the actual landing on its clock, never the FPS clock.
    private static volatile int focusTick=-1;
    private static volatile boolean focusedRelic,carryObserved,frontReady;
    private static long carryBaseline;
    private static int focusWait;
    private static net.minecraft.server.level.ServerPlayer focusPlayer;
    private static int focusFrame,focusShots;
    private static void focusedView(Minecraft mc){
        if(focusTick<0){
            mc.options.hideGui=true;
            mc.setCameraEntity(mc.player);
            mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            carryBaseline=com.atlanticpho.destiny2mod.client.animation.SourceEffigyMotion.heldFrames;
            server(mc,p->{
                p.teleportTo(p.serverLevel(),0,80,-1,180,5);
                // Install and stow in the same transaction. An unrelated lens
                // shader must not consume the entire flight before the first frame.
                var gun=new ItemStack(fixtureItem("weapon_1363238943"));
                ((com.atlanticpho.destiny2mod.item.GunItem)gun.getItem()).initializeStoredComponents(gun);
                ShotContext.ensureWeaponId(gun);
                p.getInventory().selected=0;p.getInventory().setItem(0,gun);
                stowedId=ShotContext.weaponId(gun);
                var target=actor(p);
                target.hurt(ShotContext.capture(p,gun).damageSource(p.damageSources().playerAttack(p),false),2000);
                var list=p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                        target.getBoundingBox().inflate(3),e->e.getItem().getItem() instanceof com.atlanticpho.destiny2mod.item.SourceEffigyOrbItem);
                if(list.size()!=1)throw new AssertionError("sphere count "+list.size());
                relic=list.getFirst();target.discard();relic.setNoPickUpDelay();
                if(!SourceEffigyOrbCombat.pickUp(p,relic))throw new AssertionError("pickup");
                p.serverLevel().getServer().tickRateManager().setTickRate(6);
                focusPlayer=p;focusTick=0;
            });
            return;
        }
        int n=focusTick;
        if(n>=98){mc.options.setCameraType(CameraType.FIRST_PERSON);frontReady=true;}
        if(n<40&&com.atlanticpho.destiny2mod.client.animation.SourceEffigyMotion.heldFrames-carryBaseline>=4)carryObserved=true;
        if(focusFrame==checkedFrames)return;
        focusFrame=checkedFrames;
        if(n>=35&&n<=91)capture(mc,"air-"+n+"-"+checkedFrames);
        if(n>=130&&n<=255&&(n%4==0||n%10==1||n%10==2))capture(mc,"judgment-"+n+"-"+checkedFrames);
        if(n<260)return;
        long draws=NativePerkParticles.beamDraws-firstCageContact;
        var air=com.atlanticpho.destiny2mod.client.animation.SourceEffigyMotion.airSlamFrames;
        var slam=com.atlanticpho.destiny2mod.client.animation.SourceEffigyMotion.slamFrames;
        var masks=com.atlanticpho.destiny2mod.client.render.DivinityCageRenderer.maskedCages;
        var pulses=com.atlanticpho.destiny2mod.client.render.DivinityCageRenderer.pulsedCages;
        record("air","restore","sameGun="+restored+" air="+air+" slam="+slam);
        record("cage","judgment","realShots="+focusShots+" beamDraws="+draws+" masks="+masks+" pulses="+pulses);
        if(!restored||air==0||slam<=air)defect("air pose or restore missing");
        if(focusShots<2||masks==0||pulses==0||draws==0)defect("cage or beam evidence missing");
        finish(mc,null);
    }
    @SubscribeEvent public static void focusServer(net.neoforged.neoforge.event.tick.ServerTickEvent.Post e){
        if(!focusedRelic||focusTick<0||focusTick>=260||serverFailure!=null)return;
        var p=focusPlayer;
        if(p==null||p.serverLevel().getServer()!=e.getServer())return;
        try{
            int n=focusTick+1;
            if((n==24&&!carryObserved)||(n==108&&!frontReady)){
                if(++focusWait>=240)throw new AssertionError("camera phase never drawn "+n);
                return;
            }
            if(n==42){
                p.teleportTo(p.serverLevel(),0,83,-1,180,5);
                p.setOnGround(false);
                subject=actor(p);subject.setPos(2,80,-1);
                SourceEffigyOrbCombat.input(p,1);
                if(!SourceEffigyOrbCombat.data(p.getMainHandItem()).getBoolean("effigy_wait_ground"))throw new AssertionError("no lift");
            }
            if(n>=42&&n<=80){
                var tag=SourceEffigyOrbCombat.data(p.getMainHandItem());
                boolean grounded=SourceEffigyOrbCombat.supported(p);
                com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[AirContact] step={} game={} y={} support={} wait={} contact={} hp={} held={}",
                    n,p.level().getGameTime(),p.getY(),grounded,tag.getBoolean("effigy_wait_ground"),tag.getLong("effigy_contact"),
                    subject.getHealth(),SourceEffigyOrbCombat.holding(p));
                if(!grounded&&subject.getHealth()<1000)throw new AssertionError("early contact");
            }
            if(n>42&&n<=93&&!restored&&!SourceEffigyOrbCombat.holding(p)){
                int copies=0;
                for(int i=0;i<p.getInventory().getContainerSize();i++)
                    if(stowedId.equals(ShotContext.weaponId(p.getInventory().getItem(i))))copies++;
                restored=!stowedId.isEmpty()&&stowedId.equals(ShotContext.weaponId(p.getMainHandItem()))
                        &&copies==1&&subject.getHealth()<1000;
                if(!restored)throw new AssertionError("restoration without contact or wrong identity");
                // Only after checking the restored main hand, put the gun away
                // to keep the rest of this shot focused on body contact.
                p.getInventory().setItem(4,p.getMainHandItem());
                p.getInventory().setItem(0,ItemStack.EMPTY);
                p.inventoryMenu.broadcastChanges();
            }
            if(n==93)subject.discard();
            if(n==108){
                p.teleportTo(p.serverLevel(),0,80,3,180,10);
                exoticGun(p,"weapon_4103414242");subject=actor(p);
                firstCageContact=NativePerkParticles.beamDraws;
            }
            if(n>=120&&n<258){
                var stack=p.getMainHandItem();
                if(n>=138&&n%10==0){
                    var cage=SourceDivinityCombat.cage(subject);
                    if(cage==null)throw new AssertionError("missing cage before "+n);
                    var direction=cage.center().subtract(p.getEyePosition()).normalize();
                    p.setXRot((float)-Math.toDegrees(Math.asin(direction.y)));
                    p.setYRot((float)Math.toDegrees(Math.atan2(-direction.x,direction.z)));
                    float hp=subject.getHealth();
                    ((com.atlanticpho.destiny2mod.item.GunItem)stack.getItem()).shoot(null,stack,p::getXRot,p::getYRot,p);
                    if(subject.getHealth()>=hp)throw new AssertionError("no real beam damage "+n);
                    focusShots++;
                }else SourceDivinityCombat.hit(p,ShotContext.capture(p,stack),subject);
                if((n>=129)!=(SourceDivinityCombat.cage(subject)!=null))throw new AssertionError("cage step "+n);
            }
            if(n==260){subject.discard();focusPlayer=null;e.getServer().tickRateManager().setTickRate(20);}
            focusTick=n;
        }catch(Throwable err){serverFailure=err;}
    }
    private static long firstCageContact;
    private static boolean groundContactPose,airContactPose;
    private static boolean contactPose(Minecraft mc,boolean air,int step){
        if(subject==null||!(mc.level.getEntity(subject.getId()) instanceof net.minecraft.world.entity.LivingEntity victim)
                ||victim.hurtTime<=0)return false;
        var pose=com.atlanticpho.destiny2mod.client.animation.SourceEffigyMotion.presentation(mc.player,0);
        boolean grounded=pose!=null&&pose.clip()==com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips.get("effigy/80a8aaf2")
                &&pose.time()>=12.37f;
        record("impact",air?"air":"ground","step="+step+" hurtTime="+victim.hurtTime+" pose="+(pose==null?-1:pose.time())
                +" y="+mc.player.getY()+" holding="+SourceEffigyOrbCombat.holding(mc.player));
        if(!grounded)defects.add("Damage visible before contact pose "+step);
        capture(mc,air?"impact-air":"impact-ground");
        return true;
    }
    private static volatile int bloomCrystal=-1;
    private static java.util.List<String> previewIds=java.util.List.of();
    private static void crystalView(Minecraft mc,int step){
        if(step==496||step==533){
            boolean large=step==533;
            mc.setCameraEntity(mc.player);mc.options.hideGui=true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc,p->{
                p.teleportTo(p.serverLevel(),0,80,3,180,7);
                p.getInventory().selected=0;
                var gun=CollectionPerkProbe.gun(p,0,1094998581L,0,large?2078520142L:2922950962L,0);
                var shot=ShotContext.capture(p,gun);
                // Three credited deaths must create two crystals, not every other kill.
                for(int i=0;i<3;i++){
                    var enemy=actor(p);
                    // Keep the complete 3 m ring on the existing 11-block-wide strip.
                    enemy.setPos(0,80,-25+10*i);
                    if(!enemy.hurt(shot.damageSource(p.damageSources().playerAttack(p),false),2000)||enemy.isAlive())
                        throw new AssertionError("Corpsebloom kill failed "+i);
                    if(i==1)com.atlanticpho.destiny2mod.perk.SourceExpandedPerks.reloaded(p,gun);
                    enemy.discard();
                }
            });
        }
        if(step==501||step==538)capture(mc,"corpsebloom-ring-"+step);
        if(step==500||step==537)capture(mc,step==500?"corpsebloom-base-link":"corpsebloom-enhanced-link");
        if(step==505||step==542)server(mc,p->{
            var blocks=p.serverLevel().getEntitiesOfClass(com.atlanticpho.destiny2mod.entity.StasisCrystalEntity.class,
                    p.getBoundingBox().inflate(25),e->e.planter()==p.getId()&&e.formed());
            if(blocks.size()!=2)throw new AssertionError("Corpsebloom live crystal count "+blocks.size());
            for(var e:blocks){
                double z=e.getZ()<-10?-15:-5;
                double radius=Math.hypot(e.getX(),e.getZ()-z);
                if(Math.abs(radius-3)>.001||!e.bloom()||e.travel()!=4||e.wall()!=(step==542)||e.quake()!=(step==505))throw new AssertionError("Corpsebloom "+e.position());
            }
            if(blocks.stream().filter(e->e.getZ()<-10).count()!=1)throw new AssertionError("duplicate bloom site");
            bloomCrystal=blocks.stream().filter(e->e.getZ()>-10).findFirst().orElseThrow().getId();
        });
        if(step==509||step==546){
            if(!(mc.level.getEntity(bloomCrystal) instanceof com.atlanticpho.destiny2mod.entity.StasisCrystalEntity block))
                throw new AssertionError("Missing client crystal");
            var camera=new net.minecraft.world.entity.decoration.ArmorStand(mc.level,block.getX(),80.35,block.getZ()+6.1);
            camera.setYRot(180);camera.setYHeadRot(180);camera.yHeadRotO=180;
            camera.setXRot(9);camera.setOldPosAndRot();mc.setCameraEntity(camera);
            record("corpsebloom",block.wall()?"enhanced":"base","kills=3 crystals=2 radius=3 height="+block.top()+" age="+block.age());
        }
        if(step==514||step==551)capture(mc,step==514?"corpsebloom-base":"corpsebloom-enhanced");
        if(step==516||step==553)server(mc,p->{
            for(var block:p.serverLevel().getEntitiesOfClass(com.atlanticpho.destiny2mod.entity.StasisCrystalEntity.class,
                p.getBoundingBox().inflate(25),e->e.planter()==p.getId()))block.fracture();
        });
        if(step==520||step==557)capture(mc,step==520?"corpsebloom-base-break":"corpsebloom-enhanced-break");
        if(step==566){
            var camera=new net.minecraft.world.entity.decoration.ArmorStand(mc.level,3,79.65,-23);
            camera.setYRot(90);camera.setYHeadRot(90);camera.yHeadRotO=90;
            camera.setXRot(17);camera.setOldPosAndRot();mc.setCameraEntity(camera);
            server(mc,p->{
                var gun=CollectionPerkProbe.gun(p,0,2558925366L,0,831391274L,0);
                subject=actor(p);subject.setPos(0,80,-28);
                var enemy=actor(p);enemy.setPos(0,80,-18);
                var shot=ShotContext.capture(p,gun);
                if(!enemy.hurt(shot.damageSource(p.damageSources().playerAttack(p),true),2000)||enemy.isAlive())
                    throw new AssertionError("Hatchling precision kill");
                enemy.discard();
            });
        }
        if(step==568||step==574||step==577||step==580||step==583||step==586)capture(mc,"threadling-"+step);
        if(step==593)server(mc,p->{
            if(subject.getHealth()>=1000)throw new AssertionError("Hatchling did not reach target");
            record("trait","hatchling","targetHealth="+subject.getHealth());
            subject.discard();
        });
        if(step==599){
            var camera=new net.minecraft.world.entity.decoration.ArmorStand(mc.level,3.5,80.45,-21);
            camera.setYRot(90);camera.setYHeadRot(90);camera.yHeadRotO=90;
            camera.setXRot(5);camera.setOldPosAndRot();mc.setCameraEntity(camera);
            server(mc,p->{
                var gun=CollectionPerkProbe.gun(p,0,52683113L,2289534249L,0,0);
                subject=actor(p);subject.setPos(0,80,-21);
                var shot=ShotContext.capture(p,gun);
                var enemy=actor(p);
                if(!enemy.hurt(shot.damageSource(p.damageSources().playerAttack(p),false),2000)||enemy.isAlive())
                    throw new AssertionError("Burst kill");
                enemy.discard();
                com.atlanticpho.destiny2mod.perk.SourceExpandedPerks.reloaded(p,gun);
                com.atlanticpho.destiny2mod.perk.SourceExpandedPerks.hit(p,shot,subject,false);
            });
        }
        if(step==609||step==617||step==619||step==621||step==624)capture(mc,"bewildering-"+step);
        if(step==627)server(mc,p->{
            if(!subject.hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS)||subject.getHealth()>=1000)
                throw new AssertionError("Burst damage/blind");
            record("trait","bewildering","blind=true targetHealth="+subject.getHealth());
            subject.discard();
        });
        if(step==631){
            for(String layer:List.of("spawnHalo","bloomShell","shock","refraction")){
                long submitted=com.atlanticpho.destiny2mod.client.render.NativeTraitActors.submissions(layer);
                if(submitted==0)throw new AssertionError("Missing layer "+layer);
                record("layer",layer,"draws="+submitted);
            }
            long n=com.atlanticpho.destiny2mod.client.render.NativeTraitActors.sceneCopies();
            if(n==0)throw new AssertionError("No scene snapshot");
            record("layer","distortion","snapshots="+n);
            mc.setCameraEntity(mc.player);mc.options.hideGui=false;
            server(mc,p->{
                p.teleportTo(p.serverLevel(),0,80,3,180,5);
                var gun=CollectionPerkProbe.gun(p,0,2907129557L,4115637021L,0,0);
                subject=actor(p);subject.setPos(2,80,-2);
                var enemy=actor(p);
                if(!enemy.hurt(ShotContext.capture(p,gun).damageSource(p.damageSources().playerAttack(p),false),2000)||enemy.isAlive())
                    throw new AssertionError("Sunshot kill");
                enemy.discard();
            });
        }
        if(step==636)server(mc,p->{
            if(subject.getHealth()>=1000||!new com.atlanticpho.destiny2mod.combat.SourcePerkBridge().scorched(subject))
                throw new AssertionError("Sun Blast scorch");
            record("trait","sun-blast","scorch=true health="+subject.getHealth());subject.discard();
        });
        if(step==638||step==640)server(mc,p->{
            var gun=CollectionPerkProbe.gun(p,0,3260753130L,3239299468L,3298446480L,0);
            var marked=actor(p);var near=actor(p);near.setPos(2,80,-2);
            com.atlanticpho.destiny2mod.perk.ExoticWeaponEffects.hit(p,ShotContext.capture(p,gun),marked,false);
            if(!com.atlanticpho.destiny2mod.perk.ExoticWeaponEffects.marked(marked))throw new AssertionError("Sacred Flame");
            var state=com.atlanticpho.destiny2mod.perk.SharedPerkEffects.state(gun);
            state.putBoolean("aim",true);state.putBoolean("perfect_draw",step==640);
            gun.set(com.atlanticpho.destiny2mod.component.ModDataComponents.PERK_ACTIVE.get(),state);
            com.atlanticpho.destiny2mod.perk.ExoticWeaponEffects.hit(p,ShotContext.capture(p,gun),marked,true);
            float amount=1000-near.getHealth();
            if(amount<=0||com.atlanticpho.destiny2mod.perk.ExoticWeaponEffects.marked(marked)
                    ||step==640&&Math.abs(amount-2*ticuuArea)>.001)throw new AssertionError("Causality "+amount+" vs "+ticuuArea);
            ticuuArea=amount;record("trait","causality-"+step,"damage="+amount);
            near.discard();marked.discard();
        });
        if(step==643)server(mc,p->{
            var gun=CollectionPerkProbe.gun(p,0,1594120904L,3837077246L,3556949035L,0);
            subject=actor(p);subject.setPos(0,80,-6);
            for(int i=1;i<=10;i++){
                com.atlanticpho.destiny2mod.perk.NoTimeToExplainEffects.hit(p,ShotContext.capture(p,gun),subject,true);
                if(com.atlanticpho.destiny2mod.perk.NoTimeToExplainEffects.active(p)!=(i==10))throw new AssertionError("Time-slip "+i);
            }
        });
        if(step==660)server(mc,p->{
            if(subject.getHealth()>=1000)throw new AssertionError("Portal projectile");
            record("trait","time-slip","stacks=10 health="+subject.getHealth());subject.discard();
        });
        if(step==663){
            if(!Files.isRegularFile(OUT.resolve("equipment-sockets"))){exoticDone=true;return;}
            server(mc,p->{
                p.getPersistentData().putString("destiny2mod.collection.ghost","collectible_573576346");
                var ghost=com.atlanticpho.destiny2mod.ghost.GhostMods.state(p);
                if(ghost.get(1)!=0)com.atlanticpho.destiny2mod.ghost.GhostMods.apply(p,ghost.getFirst(),1,0);
                var gun=CollectionPerkProbe.gun(p,5,2302346155L,0,0,0);
                com.atlanticpho.destiny2mod.combat.ShotContext.ensureWeaponId(gun);
                p.inventoryMenu.broadcastChanges();
            });
            mc.options.hideGui=false;
            mc.player.getPersistentData().putString("destiny2mod.collection.ghost","collectible_573576346");
            mc.setScreen(com.atlanticpho.destiny2mod.client.gui.ArmorModsScreen.ghost(null));
        }
        if(step==682)selectModCell(mc,6);
        if(step==686)selectModCell(mc,-3);
        if(step==690)selectModCell(mc,1);
        if(step==696){
            capture(mc,"ghost-sockets");
            if(mc.player.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GHOST_MODS.get()).get(1)!=1820053064)
                throw new AssertionError("Ghost state not replicated");
            server(mc,p->{
                var keys=com.atlanticpho.destiny2mod.ghost.GhostMods.state(p);
                if(keys.get(1)!=1820053064||keys.get(4)!=(int)3142708267L)throw new AssertionError("Ghost XP request "+keys);
                record("equipment","ghost","xp=1820053064 activity=3142708267 revision="+keys.getFirst());
            });
        }
        if(step==700){
            var gun=mc.player.getInventory().getItem(5);
            var display=com.atlanticpho.destiny2mod.api.TimelessAPI.getGunDisplay(gun).orElseThrow();
            float base=display.getIronZoom(EquipmentPlugTests.withMod(gun,0));
            float high=display.getIronZoom(EquipmentPlugTests.withMod(gun,1847129788L));
            float low=display.getIronZoom(EquipmentPlugTests.withMod(gun,2649250174L));
            if(Math.abs(base-4.5f)>.001f||Math.abs(high-4.7f)>.001f||Math.abs(low-4.3f)>.001f)
                throw new AssertionError("Optics "+base+" "+high+" "+low);
            record("equipment","optics","base="+base+" high="+high+" low="+low);
            mc.setScreen(new com.atlanticpho.destiny2mod.client.gui.WeaponWorkshopScreen(gun));
        }
        if(step==724)selectModCell(mc,5);
        if(step==740){
            capture(mc,"weapon-sockets");
            server(mc,p->{
                var gun=p.getInventory().getItem(5);
                if(!com.atlanticpho.destiny2mod.workshop.WeaponMods.active(gun,1588595445L))
                    throw new AssertionError("Weapon replacement packet");
                record("equipment","weapon_2302346155","plug=1588595445 inventory=5");
            });
        }
        if(step==745){
            mc.setScreen(null);
            server(mc,EquipmentPlugTests::prepareHelmet);
        }
        if(step==755)mc.setScreen(new com.atlanticpho.destiny2mod.client.gui.ArmorModsScreen(null,
                com.atlanticpho.destiny2mod.armor.ArmorSlot.HEAD,1));
        if(step==780)selectModCell(mc,1);
        if(step==800){
            capture(mc,"equipment-armor");
            server(mc,p->{
                var helmet=com.atlanticpho.destiny2mod.armor.ArmorEquipment.get(p,com.atlanticpho.destiny2mod.armor.ArmorSlot.HEAD);
                var data=helmet.get(com.atlanticpho.destiny2mod.component.ModDataComponents.ARMOR_DATA.get());
                if(com.atlanticpho.destiny2mod.armor.ArmorMod.installed(data,1)!=com.atlanticpho.destiny2mod.armor.ArmorMod.DYNAMO)
                    throw new AssertionError("Helmet socket request");
                record("equipment","helmet","dynamo=2414626352 energy="+data.energyUsed());
            });
        }
        if(step==805){
            mc.setScreen(null);
            var request=OUT.resolve("preview-44.txt");
            if(!Files.exists(request)){exoticDone=true;return;}
            try{previewIds=Files.readAllLines(request);}
            catch(java.io.IOException e){throw new java.io.UncheckedIOException(e);}
        }
        if(step>=806){
            int index=(step-806)/10,local=(step-806)%10;
            if(index>=previewIds.size()){mc.setScreen(null);exoticDone=true;return;}
            String key=previewIds.get(index);
            if(local==0){
                var stack=new ItemStack(ModRegistry.GENERATED_GUNS.get(key));
                ((com.atlanticpho.destiny2mod.item.GunItem)stack.getItem()).initializeStoredComponents(stack);
                mc.setScreen(new com.atlanticpho.destiny2mod.client.gui.OrnamentProbe.Base(stack));
            }
            if(local==9){capture(mc,"check-"+key);record("inspect44",key,"workshop yaw=0");}
        }
    }
    // Dispatch to the isolated screen in its own coordinate system. No GLFW, cursor or desktop input.
    private static void selectModCell(Minecraft mc,int index){
        if(!(mc.screen instanceof com.atlanticpho.destiny2mod.client.gui.ArmorModsScreen page))
            throw new AssertionError("Missing original mod tab "+mc.screen);
        double scale=Math.min(page.width/640f,page.height/360f);
        double x=Math.round((page.width-640*scale)/2)+(339+Math.floorMod(index,6)*105+48)*scale/3;
        double y=Math.round((page.height-360*scale)/2)+(353+Math.floorDiv(index,6)*105+48)*scale/3;
        if(!page.mouseClicked(x,y,0))throw new AssertionError("Source slot "+index+" did not accept action");
    }
    private static void exoticView(Minecraft mc){
        // A render catch-up must not inject several nominal 20 Hz shots in one world tick.
        long clock=worldTick;
        if(clock<=lastExoticTick)return;
        lastExoticTick=clock;
        int step=exoticTick++;
        // Keep first-person gun optics from covering the target and the orb.
        if(step==0)mc.options.hideGui=true;
        if(step==270)mc.options.hideGui=false;
        if(step==0){
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc,p->{p.teleportTo(p.serverLevel(),0,80,3,180,10);
                exoticGun(p,"weapon_4103414242");subject=actor(p);});
        }
        if(step>=10&&step<105)server(mc,p->{
            var shot=ShotContext.capture(p,p.getMainHandItem());
            if(step==42||step==97){
                var stack=p.getMainHandItem();
                var cage=SourceDivinityCombat.cage(subject);
                if(cage==null)throw new AssertionError("missing real-shot cage");
                var direction=cage.center().subtract(p.getEyePosition()).normalize();
                p.setXRot((float)-Math.toDegrees(Math.asin(direction.y)));
                p.setYRot((float)Math.toDegrees(Math.atan2(-direction.x,direction.z)));
                float before=subject.getHealth();
                ((com.atlanticpho.destiny2mod.item.GunItem)stack.getItem()).shoot(null,stack,p::getXRot,p::getYRot,p);
                if(subject.getHealth()>=before)throw new AssertionError("real beam failed on cage");
            }else if(step<74||step>=86)SourceDivinityCombat.hit(p,shot,subject); // stop refreshing across the first gate
            var cage=SourceDivinityCombat.cage(subject);
            if(step<19&&cage!=null)throw new AssertionError("Judgment before hit 10");
            if(step==19&&cage==null)throw new AssertionError("No cage on hit 10");
            if(step==19)cageStart=p.level().getGameTime();
            if(cage!=null&&cage.pulse()>0)firstPulse=cage.pulse();
        });
        if(step==39)firstCageContact=NativePerkParticles.beamDraws;
        if(step==43||(step>=77&&step<=84)||step==97)capture(mc,"divinity-"+step);
        if(step==108){
            long impacts=NativePerkParticles.beamDraws-firstCageContact;
            if(impacts==0)defects.add("No real cage contact particles");
            var works=com.atlanticpho.destiny2mod.client.render.DivinityCageRenderer.workDraws;
            record("cage","works","submitted="+java.util.Arrays.toString(works));
            long modelTriangles=com.atlanticpho.destiny2mod.client.render.DivinityCageRenderer.modelTriangles;
            if(modelTriangles==0||modelTriangles!=1920L*com.atlanticpho.destiny2mod.client.render.DivinityCageRenderer.maskedCages)defects.add("Missing overload particle topology");
            record("cage","judgment","modelTriangles="+modelTriangles+" realShotContactDraws="+impacts+" pulse="+firstPulse+" sinceCage="+(firstPulse-cageStart)+" pulseFrames="+com.atlanticpho.destiny2mod.client.render.DivinityCageRenderer.pulsedCages+" masks="+com.atlanticpho.destiny2mod.client.render.DivinityCageRenderer.maskedCages);
            if(firstPulse-cageStart!=60||com.atlanticpho.destiny2mod.client.render.DivinityCageRenderer.pulsedCages==0||com.atlanticpho.destiny2mod.client.render.DivinityCageRenderer.maskedCages==0)defects.add("Cage pulse or material not observed");
            server(mc,p->{subject.discard();subject=actor(p);
                var gun=exoticGun(p,"weapon_2357297366");
                var shot=ShotContext.capture(p,gun);
                com.atlanticpho.destiny2mod.perk.RollWorld.explosion(p,shot,subject.position(),subject);
                com.atlanticpho.destiny2mod.perk.RollWorld.explosion(p,shot,subject.position(),subject);
                com.atlanticpho.destiny2mod.perk.RollWorld.explosion(p,shot,new net.minecraft.world.phys.Vec3(4,80.04,-2),null);
            });
        }
        if(step==136)capture(mc,"witherhoard-direct");
        if(step==140)server(mc,p->{if(subject.getHealth()>=1000)throw new AssertionError("No blight damage");
            subject.kill();});
        if(step==165)capture(mc,"witherhoard-transfer");
        if(step==171)server(mc,p->{subject=actor(p);});
        if(step==202)server(mc,p->{deadPool=subject.getHealth()<1000;subject.discard();});
        if(step==237){
            record("blight","direct-and-pool","infection="+NativePerkParticles.infectionDraws+" ground="+NativePerkParticles.groundDraws+" mesh="+NativePerkParticles.poolMeshes+" rim="+NativePerkParticles.poolRims+" transfer="+deadPool);
            if(!deadPool||NativePerkParticles.poolMeshes==0||NativePerkParticles.poolRims==0||NativePerkParticles.infectionDraws==0||NativePerkParticles.groundDraws==0)defects.add("Blight not observed");
            server(mc,p->{var gun=exoticGun(p,"weapon_1363238943");subject=actor(p);
                var shot=ShotContext.capture(p,gun);
                subject.hurt(shot.damageSource(p.damageSources().playerAttack(p),false),2000);
                var list=p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                        subject.getBoundingBox().inflate(3),e->e.getItem().getItem() instanceof com.atlanticpho.destiny2mod.item.SourceEffigyOrbItem);
                if(list.size()!=1)throw new AssertionError("Effigy kill produced "+list.size()+" relics");
                relic=list.getFirst();});
        }
        if(step==267)capture(mc,"effigy-ground");
        if(step==270){
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            server(mc,p->{p.teleportTo(p.serverLevel(),0,80,-1,180,10);
                if(!SourceEffigyOrbCombat.pickUp(p,relic)&&!SourceEffigyOrbCombat.holding(p))throw new AssertionError("Orb pickup");});
        }
        if(step==274||step==291||step==321||step==338||step==355||step==392){
            boolean side=step==291||step==338||step==392;
            boolean far=step==321;
            var player=mc.player;
            var camera=new net.minecraft.world.entity.decoration.ArmorStand(mc.level,player.getX(),
                    player.getY()-(far?-.45:.72),player.getZ()-(far?5:0));
            float yaw=side?78:0;
            camera.setYRot(yaw);camera.setYHeadRot(yaw);camera.yHeadRotO=yaw;
            camera.setXRot(far?12:4);camera.setOldPosAndRot();
            mc.setCameraEntity(camera);mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        }
        if(step==288)capture(mc,"effigy-front");
        if(step==295)capture(mc,"effigy-side");
        if(step==296)mc.player.setDeltaMovement(0,0,-.36);
        if(step==298){
            var state=com.atlanticpho.destiny2mod.client.animation.NativeGuardianGroundPose.diagnostic(mc.player,.5f);
            record("carry","movement",state.toString());
            capture(mc,"effigy-moving");
        }
        if(step>=303&&step<=326&&step%4==0)server(mc,p->SourceEffigyOrbCombat.input(p,2));
        if(step==316)capture(mc,"effigy-guard");
        if(step==324)capture(mc,"effigy-field");
        if(step==327)server(mc,p->SourceEffigyOrbCombat.input(p,3));
        if(step==335)capture(mc,"effigy-release");
        if(step==310)server(mc,p->{
            p.invulnerableTime=0;p.hurt(p.damageSources().magic(),1);
        });
        if(step==342)server(mc,p->{
            subject=actor(p);subject.setPos(p.position().add(p.getLookAngle().scale(2).multiply(1,0,1)));
            SourceEffigyOrbCombat.input(p,0);
            if(subject.getHealth()!=1000)throw new AssertionError("Premature light contact");
            firstLightTick=p.level().getGameTime();lightOwner=p.getUUID();
        });
        if(step==360)server(mc,p->{
            if(secondLightTick!=firstLightTick+10||lightOwner!=null)throw new AssertionError("Missing second light confirmation");
            record("combo","effigy","first="+firstLightTick+" buffered=7 second="+secondLightTick);
        });
        if(step==348||step==354||step==364||step==371)capture(mc,"effigy-light-"+step);
        if(step==386)server(mc,p->{
            subject=actor(p);subject.setPos(p.position().add(2,0,0));
            SourceEffigyOrbCombat.input(p,1);
            if(!SourceEffigyOrbCombat.holding(p)||subject.getHealth()!=1000)throw new AssertionError("Premature slam");
        });
        if(step>=396&&step<406&&!groundContactPose)groundContactPose=contactPose(mc,false,step);
        if(step==406)server(mc,p->{
            if(subject.getHealth()>=1000)throw new AssertionError("Slam missed");
            subject.discard();
            restored=p.getMainHandItem().is(fixtureItem("weapon_1363238943").value());});
        if(step==390||step==395||step==399||step==407)capture(mc,"effigy-slam-"+step);
        if(step==421)server(mc,p->{
            stowedId=ShotContext.weaponId(p.getMainHandItem());
            subject=actor(p);
            var shot=ShotContext.capture(p,p.getMainHandItem());
            subject.hurt(shot.damageSource(p.damageSources().playerAttack(p),false),2000);
            var list=p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                    subject.getBoundingBox().inflate(3),e->e.getItem().getItem() instanceof com.atlanticpho.destiny2mod.item.SourceEffigyOrbItem);
            if(list.size()!=1)throw new AssertionError("Second orb absent");
            relic=list.getFirst();
        });
        if(step==435)server(mc,p->{
            if(!SourceEffigyOrbCombat.holding(p)&&!SourceEffigyOrbCombat.pickUp(p,relic))throw new AssertionError("Second pickup");
        });
        // A detached armor stand suppresses LocalPlayer movement packets.
        // Keep the real player as the camera through takeoff and landing.
        if(step==449){
            mc.setCameraEntity(mc.player);mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
        }
        if(step==452)server(mc,p->p.teleportTo(p.serverLevel(),0,83,-1,180,5));
        if(step==455)server(mc,p->{
            if(p.onGround())throw new AssertionError("Air test failed to take off");
            subject=actor(p);subject.setPos(2,80,-1);
            SourceEffigyOrbCombat.input(p,1);
            if(!SourceEffigyOrbCombat.holding(p))throw new AssertionError("Air slam consumed on input");
        });
        if((step>=455&&step<=470)||step==480)server(mc,p->{
            var data=SourceEffigyOrbCombat.data(p.getMainHandItem());
            com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[AirContact] game={} y={} grounded={} wait={} contact={} health={} holding={}",
                    p.level().getGameTime(),p.getY(),p.onGround(),data.getBoolean("effigy_wait_ground"),data.getLong("effigy_contact"),
                    subject.getHealth(),SourceEffigyOrbCombat.holding(p));
            if(!SourceEffigyOrbCombat.supported(p)&&subject.getHealth()!=1000)throw new AssertionError("Damage before landing");
        });
        if(step>=459&&step<489&&!airContactPose)airContactPose=contactPose(mc,true,step);
        if(step==489&&(!groundContactPose||!airContactPose))defects.add("Missing slam hurt-frame sample");
        if(step==489)server(mc,p->{
            int copies=0;
            for(int i=0;i<p.getInventory().getContainerSize();i++)
                if(stowedId.equals(ShotContext.weaponId(p.getInventory().getItem(i))))copies++;
            if(stowedId.isEmpty()||copies!=1||!stowedId.equals(ShotContext.weaponId(p.getMainHandItem()))
                    ||!p.getMainHandItem().is(fixtureItem("weapon_1363238943").value())||subject.getHealth()>=1000)
                throw new AssertionError("Air slam contact or restore failed "+p.position()+" grounded="+p.onGround()+" held="+p.getMainHandItem());
            subject.discard();
        });
        if(step==458||step==462||(step>=463&&step<=467)||step==470||step==474||step==478||step==482||step==486)capture(mc,"effigy-air-"+step);
        if(step==495){
            mc.setCameraEntity(mc.player);
            long carry=com.atlanticpho.destiny2mod.client.animation.SourceEffigyMotion.heldFrames;
            long guard=com.atlanticpho.destiny2mod.client.animation.SourceEffigyMotion.guardFrames;
            long light=com.atlanticpho.destiny2mod.client.animation.SourceEffigyMotion.lightFrames;
            long slam=com.atlanticpho.destiny2mod.client.animation.SourceEffigyMotion.slamFrames;
            long raised=com.atlanticpho.destiny2mod.client.animation.SourceEffigyMotion.raisedFrames;
            long air=com.atlanticpho.destiny2mod.client.animation.SourceEffigyMotion.airSlamFrames;
            if(raised==0||raised>=slam||air==0)defects.add("Slam lift/contact not seen");
            record("carry","third-person","raised="+raised+" air="+air+" carry="+carry+" guarding="+guard+" light="+light+" slam="+slam);
            if(Math.min(Math.min(carry,guard),Math.min(light,slam))==0)defects.add("Effigy pose path missing");
            long items=com.atlanticpho.destiny2mod.client.render.SourceEffigyOrbRenderer.maskedItems;
            long guards=com.atlanticpho.destiny2mod.client.render.SourceEffigyOrbRenderer.maskedFields;
            record("orb","transmutation","items="+items+" fields="+guards+" restored="+restored);
            if(!restored||items==0||guards==0)defects.add("Effigy orb or guard not observed");
            exoticDone=!Files.isRegularFile(OUT.resolve("crystal-rolls"));
        }
        if(step>495)crystalView(mc,step);
    }
    private static int rideAge;
    private static void mountedView(Minecraft mc){
        if(rideAge++==0){
            SparrowDynamicChecks.all();
            exhaustCheck=Files.isRegularFile(OUT.resolve("exhaust"));
            SparrowExhaustChecks.all();
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            server(mc,p->{
                p.getInventory().setItem(0,ItemStack.EMPTY);p.inventoryMenu.broadcastChanges();
                p.teleportTo(p.serverLevel(),0,80,3,180,0);
            });
        }else if(rideAge==36){
            String key=models.stream().filter(e->e.kind().equals("sparrow")).findFirst().orElseThrow().id();
            server(mc,p->{
                String result=com.atlanticpho.destiny2mod.mobility.MobilityService.summon(p);
                if(!result.isEmpty())throw new AssertionError("Mounted fixture: "+result);
                ((com.atlanticpho.destiny2mod.mobility.SparrowEntity)p.getVehicle()).collectionId(key);
            });
        }else if(rideAge==98||rideAge==130||rideAge==155||rideAge==178||rideAge==199){
            var player=mc.player;
            var sample=com.atlanticpho.destiny2mod.client.mobility.SparrowPresentationClient.sample(player,0);
            if(sample==null)throw new AssertionError("No seated driver sample");
            var vehicle=(com.atlanticpho.destiny2mod.mobility.SparrowEntity)player.getVehicle();
            capture(mc,"driver_"+rideAge);
            record("driver",vehicle.collectionId(),"phase="+vehicle.ridePhase()+" offset="+player.position().subtract(vehicle.position())+" camera="+mc.gameRenderer.getMainCamera().getPosition().subtract(vehicle.position()));
            if(rideAge==98)mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            if(rideAge>=130&&rideAge<199){
                var camera=new net.minecraft.world.entity.decoration.ArmorStand(mc.level,vehicle.getX(),vehicle.getY()-.45,vehicle.getZ());
                camera.setYRot(rideAge==130?90:rideAge==155?-90:135);
                camera.setXRot(rideAge==178?25:0);
                camera.setOldPosAndRot();
                mc.setCameraEntity(camera);
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            }
        }else if(rideAge>=200&&exhaustCheck)engineView(mc);
        else if(rideAge==200){mc.setCameraEntity(mc.player);finish(mc,null);}
    }
    private static boolean sawFlash;
    @SubscribeEvent public static void projectile(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e){
        if(gunUnderTest!=null&&!e.loadedFromDisk()&&!e.getLevel().isClientSide()&&e.getEntity() instanceof com.atlanticpho.destiny2mod.entity.DestinyBullet b
                &&b.getOwner() instanceof net.minecraft.server.level.ServerPlayer){
            projectiles++;
            if(b.isBowArrow())arrows++;
            if(expectedVolley>1)com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info(
                "[VolleyProbe] gun={} num={} t={} direction={}",gunUnderTest,projectiles,System.nanoTime(),b.getDeltaMovement().normalize());
        }
    }
    private static final StringBuilder chargeTrace=new StringBuilder("weapon,frame,stage,phase,hold,samples\n");
    private static volatile int arrows;
    private static long baselineAudio;
    private static volatile boolean reloadStarted,reloadActive;
    private static boolean capturedReload;
    private static long serverInterval,clientInterval;
    private static long liveInterval(net.minecraft.world.entity.LivingEntity player,ItemStack stack){
        var mode=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack).getFireMode(stack);
        return com.atlanticpho.destiny2mod.item.GunDataAccess.gunData(stack).orElseThrow().getShootInterval(player,mode);
    }
    @SubscribeEvent public static void shoot(com.atlanticpho.destiny2mod.api.event.common.GunShootEvent e){
        String id=gunUnderTest;
        if(id!=null&&!e.isCanceled()&&e.getShooter() instanceof net.minecraft.server.level.ServerPlayer
            &&e.getGunItemStack().is(fixtureItem(id).value())){
            if(admitted==0)serverInterval=liveInterval(e.getShooter(),e.getGunItemStack());
            admitted++;
        }
    }
    @SubscribeEvent public static void observe(net.neoforged.neoforge.event.tick.ServerTickEvent.Post e){
        String id=gunUnderTest;
        if(id==null)return;
        for(var player:e.getServer().getPlayerList().getPlayers()){
            var stack=player.getMainHandItem();
            if(!stack.is(fixtureItem(id).value()))continue;
            currentAmmo=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack).getCurrentAmmoCount(stack);
            leastAmmo=Math.min(leastAmmo,currentAmmo);
            // GunItem.finishShotReload owns empty magazines via its server deadline.
            // Manual reload also has a synchronized operator state.
            reloadActive=player.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_RELOAD_UNTIL.get())
                >player.level().getGameTime()||com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(player)
                .getSynReloadState().getStateType().isReloading();
            if(heatCycle)reloadActive=com.atlanticpho.destiny2mod.combat.HeatWeapons.state(stack).venting();
            if(reloadActive)reloadStarted=true;
            if(wideArms&&reloadStarted) {
                var plan=player.getPersistentData().getCompound("d2_segmented_reload");
                com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[PhaseTest] {} tick={} ammo={} loop={} exit={} active={}",
                    id,player.level().getGameTime(),currentAmmo,plan.getInt("loop_index"),plan.getBoolean("exit_started"),reloadActive);
            }
            observations++;
        }
    }
    private static boolean perkFixture,prismFixture,impactWall;
    private static long areaBeforeShot,areaDrawsBeforeShot;
    private static int probeStage,probeVictim;
    private static long probeStart;
    private static boolean recordedFlight;
    private static volatile int poisonHits;
    private static float initialRadius,initialIntensity;
    private static long startDraws,startReceived;

    @SubscribeEvent public static void conditionalBeam(com.atlanticpho.destiny2mod.api.event.client.SourceEffectChannelEvent e){
        if(prismFixture&&beamTest&&"9F03B41A".equals(e.getChannel()))e.bind(1f);
    }

    private static void checkPerkVisuals(Minecraft mc){
        long now=mc.level.getGameTime();
        if(probeStage==0){
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.player.setXRot(0);mc.player.xRotO=0;mc.player.setYRot(180);mc.player.yRotO=180;
            server(mc,p->{
                p.getInventory().selected=0;
                CollectionPerkProbe.gun(p,0,2069224589L,3504197951L,0,0);
                p.inventoryMenu.broadcastChanges();
            });
            probeStart=now;probeStage=-1;return;
        }
        if(probeStage==-1&&now-probeStart>=30){
            startDraws=NativeAreaEffect.draws;startReceived=NativeAreaEffect.received;
            server(mc,p->com.atlanticpho.destiny2mod.perk.RollWorld.impact(p,
                ShotContext.capture(p,p.getMainHandItem()),new net.minecraft.world.phys.Vec3(-1,81.5,-5),null));
            probeStart=now;probeStage=-2;return;
        }
        if(probeStage==-2){
            if(NativeAreaEffect.draws>startDraws&&initialRadius==0){
                initialRadius=NativeAreaEffect.lastRadius;initialIntensity=NativeAreaEffect.lastIntensity;
            }
            if(now-probeStart>=12&&initialRadius>0&&NativeAreaEffect.lastRadius>initialRadius){
                capture(mc,"thousand_aoe");probeStage=-3;
            }else if(now-probeStart>=30){
                defect("missing or static area particle");probeStage=-3;
            }
            return;
        }
        if(probeStage==-3&&now-probeStart>=32){
            record("perk-particles","aoe","received="+(NativeAreaEffect.received-startReceived)+" draws="+(NativeAreaEffect.draws-startDraws)+
                " radius="+initialRadius+".."+NativeAreaEffect.lastRadius+" intensity="+initialIntensity+".."+NativeAreaEffect.lastIntensity);
            if(NativeAreaEffect.received-startReceived!=1||NativeAreaEffect.draws-startDraws<2||NativeAreaEffect.lastIntensity==initialIntensity)
                defect("area controls unchanged or wrong count");
            probeStage=0;
            server(mc,p->{
                p.getInventory().selected=0;
                CollectionPerkProbe.gun(p,0,3824673936L,3242533954L,0,0);
                var target=new net.minecraft.world.entity.monster.Zombie(p.serverLevel());
                target.setNoAi(true);target.setNoGravity(true);target.setInvulnerable(true);
                target.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new ItemStack(net.minecraft.world.item.Items.NETHERITE_HELMET));
                target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1024);
                target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
                target.setHealth(1024);target.setPos(-2,80.6,-4);p.serverLevel().addFreshEntity(target);probeVictim=target.getId();
                p.inventoryMenu.broadcastChanges();
            });
            probeStart=now;probeStage++;return;
        }
        if(probeStage==1&&now-probeStart>=36){
            server(mc,p->{
                var victim=new net.minecraft.world.entity.monster.Zombie(p.serverLevel());
                victim.setPos(3,80.6,-4);
                com.atlanticpho.destiny2mod.perk.SourceExpandedPerks.kill(p,ShotContext.capture(p,p.getMainHandItem()),victim,true);
                victim.discard();
            });
            probeStart=now;probeStage++;return;
        }
        if(probeStage==2){
            if(!recordedFlight&&NativePerkParticles.flightDraws>0&&now-probeStart>=8){
                capture(mc,"nanite_flight");recordedFlight=true;
            }
            if(now-probeStart<40)return;
            record("perk-particles","nanites","flight="+NativePerkParticles.flightDraws+" attached="+NativePerkParticles.attachedDraws);
            if(!recordedFlight||NativePerkParticles.attachedDraws==0)defect("nanite rendering absent");
            capture(mc,"nanite_attached");
            server(mc,p->{
                var target=p.level().getEntity(probeVictim);
                int count=target==null?0:target.getPersistentData().getInt("batch_n_nanites");
                record("perk-particles","arrivals","count="+count);
                if(count!=9)defect("Unexpected nanite arrivals "+count+" target="+target);
                if(target!=null)target.discard();
                var gun=CollectionPerkProbe.gun(p,0,3973202132L,2921090754L,0,0);
                var victim=new net.minecraft.world.entity.monster.Zombie(p.serverLevel());
                for(int side:new int[]{-1,1}){
                    victim.setPos(side*1.5,81,-3);
                    com.atlanticpho.destiny2mod.perk.SourceExpandedPerks.kill(p,ShotContext.capture(p,gun),victim,false);
                }
                victim.discard();
                var poisonTarget=new net.minecraft.world.entity.monster.Zombie(p.serverLevel()){
                    @Override public boolean hurt(net.minecraft.world.damagesource.DamageSource source,float amount){
                        if(source instanceof ShotContext.GunDamageSource)poisonHits++;
                        return true;
                    }
                };
                poisonTarget.setPos(p.position().add(0,0,-5));
                for(int i=0;i<2;i++)com.atlanticpho.destiny2mod.perk.WeaponPerkEvents.onHit(p,ShotContext.capture(p,gun),poisonTarget,false);
                p.inventoryMenu.broadcastChanges();
            });
            probeStart=now;probeStage++;return;
        }
        if(probeStage==3&&now-probeStart>=36){
            record("perk-particles","remnants","layers="+NativePerkParticles.remnantDraws);
            if(NativePerkParticles.remnantDraws==0)defect("remnant rendering absent");
            capture(mc,"thorn_remnants");
            server(mc,p->p.teleportTo(p.serverLevel(),0,80,-2,180,0));
            probeStart=now;probeStage++;return;
        }
        if(probeStage==4&&now-probeStart>=15){
            var state=mc.player.getMainHandItem().get(com.atlanticpho.destiny2mod.component.ModDataComponents.PERK_ACTIVE.get());
            if(state==null||state.contains("batch_remnants")||state.getLong("batch_r_devourer")<=now)defect("remnant pickup did not synchronize");
            else record("perk-particles","pickup","consumed and devourer active");
            record("perk-probe","thorn-refresh","applications=2 poisonHits="+poisonHits);
            if(poisonHits!=4)defect("same tick poison count "+poisonHits);
            finish(mc,null);
        }
    }

    private static final java.util.Map<String,List<String>> artViews=new java.util.HashMap<>();
    private static final Set<String> artMeshes=new HashSet<>();
    private static void artSlot(ItemStack stack,String id,int phase){
        var plug=ResourceLocation.fromNamespaceAndPath("destiny2mod","source_"+artViews.get(id).get(phase));
        boolean arrow=artViews.get(id).get(2).equals("arrow");
        var data=new com.atlanticpho.destiny2mod.component.WeaponPerkData(null,arrow?null:plug,null,
            arrow?List.of(plug):List.of(),0,List.of(),0,List.of(),0,0,0,0,
            com.atlanticpho.destiny2mod.component.WeaponPerkData.MasterworkStat.STABILITY,List.of());
        stack.set(com.atlanticpho.destiny2mod.component.ModDataComponents.WEAPON_PERK_DATA.get(),data);
    }
    private static Set<String> viewsOnly=Set.of(),sprintOnly=Set.of();
    private static long sprintProgress;
    private static boolean trackTransition,recordedTransition;
    private static int sprintSamples;
    private static boolean sprintCheck(Minecraft mc,String id) {
        int age=combatAge++;
        var player=mc.player;
        if(age==0){
            sprintProgress=-1;sprintSamples=0;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc,p->{
                p.teleportTo(p.serverLevel(),0,80,3,180,0);
                var stack=new ItemStack(fixtureItem(id));
                ((com.atlanticpho.destiny2mod.item.GunItem)stack.getItem()).initializeStoredComponents(stack);
                p.getInventory().selected=0;
                p.getInventory().setItem(0,stack);
                p.inventoryMenu.broadcastChanges();
            });
            return false;
        }
        var stack=player.getMainHandItem();
        if(age>85){
            mc.options.keyUp.setDown(false);
            player.setSprinting(false);
            defect("No moving sprint loop "+id+" samples="+sprintSamples);
            return true;
        }
        if(age<15 || !stack.is(fixtureItem(id).value()))return false;
        // Input state belongs to the isolated test client. No OS input events.
        mc.options.keyUp.setDown(true);
        player.setSprinting(true);
        if(TimelessAPI.getGunDisplay(stack).orElseThrow().getAnimationStateMachine()
                instanceof com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine machine){
            var snap=machine.shotPlaybackSnapshot();
            if("sprint_loop".equals(snap.get("action"))&&player.onGround()){
                long progress=((Number)snap.get("progress_ns")).longValue();
                if(progress!=sprintProgress)sprintSamples++;
                if(sprintSamples>=5){
                    record("sprint-loop",id,"changed="+sprintSamples+" previous="+sprintProgress+" current="+progress);
                    probeGrip(mc,id+"_sprint");capture(mc,id+"_sprint");
                    mc.options.keyUp.setDown(false);
                    player.setSprinting(false);
                    return true;
                }
                sprintProgress=progress;
            }
        }
        return false;
    }
    private static net.minecraft.core.Holder<net.minecraft.world.item.Item> fixtureItem(String id) {
        return switch (id) {
            case "mountaintop" -> ModRegistry.MOUNTAINTOP_GUN;
            case "mindbendersambition" -> ModRegistry.MINDBENDERS_GUN;
            default -> ModRegistry.GENERATED_GUNS.get(id);
        };
    }

    private static final List<String> materialCases=new ArrayList<>();
    private static int materialFrames;
    private static int heatStartIndex=Integer.MAX_VALUE;
    private static int hotTicks,coolTicks;
    private static boolean heatViewTick(Minecraft mc,String id){
        int age=combatAge++;
        if(age==0){
            hotTicks=coolTicks=0;mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.player.setXRot(-10);mc.player.xRotO=-10;
            server(mc,p->{
                var stack=new ItemStack(fixtureItem(id));
                ((com.atlanticpho.destiny2mod.item.GunItem)stack.getItem()).initializeStoredComponents(stack);
                ShotContext.ensureWeaponId(stack);
                var gun=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack);
                gun.setCurrentAmmoCount(stack,com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(stack));
                p.getInventory().selected=0;p.getInventory().setItem(0,stack);p.inventoryMenu.broadcastChanges();
            });
            return false;
        }
        var stack=mc.player.getMainHandItem();
        if(age>1450){defect("Missing heat cycle "+id+" hotTicks="+hotTicks+" finalState="+com.atlanticpho.destiny2mod.combat.HeatWeapons.state(stack));return true;}
        if(!stack.is(fixtureItem(id).value()))return false;
        if(age==45){
            capture(mc,id+"_cold");
            // Accelerate accepted heat increments on the isolated server.
            // Leave overheat entry, vent transitions and recovery on game ticks.
            server(mc,p->{
                var held=p.getMainHandItem();
                for(int i=0;i<512&&!com.atlanticpho.destiny2mod.combat.HeatWeapons.state(held).overheated();i++)
                    if(!com.atlanticpho.destiny2mod.combat.HeatWeapons.accepted(p,held))break;
                p.inventoryMenu.broadcastChanges();
            });
        }
        if(age<=45)return false;
        var heat=com.atlanticpho.destiny2mod.combat.HeatWeapons.state(stack);
        if(heat.overheated()){
            hotTicks++;
            if(hotTicks==3||hotTicks==9||hotTicks==16||hotTicks==25){
                capture(mc,id+"_hot_"+hotTicks);
                record("thermal-hot",id,"tick="+hotTicks+" heat="+heat.heat()+" stage="+heat.animationStage());
            }
        }
        if(hotTicks>0&&!heat.venting()&&heat.heat()<.01f&&++coolTicks==8){
            capture(mc,id+"_cold_again");record("thermal-reset",id,"ticks="+hotTicks+" heat="+heat.heat());
            return true;
        }
        return false;
    }
    private static boolean materialTick(Minecraft mc,String id){
        int age=combatAge++;
        String shader=materialCases.get(index);
        String label=id+"_"+index;
        if(age==0){
            materialFrames=0;mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.player.setXRot(-10);mc.player.xRotO=-10;
            server(mc,p->{
                p.getInventory().selected=0;
                var stack=new ItemStack(fixtureItem(id));
                ((com.atlanticpho.destiny2mod.item.GunItem)stack.getItem()).initializeStoredComponents(stack);
                ShotContext.ensureWeaponId(stack);
                if(!shader.equals("factory"))stack.set(com.atlanticpho.destiny2mod.component.ModDataComponents.GUN_SKIN.get(),shader);
                p.getInventory().setItem(0,stack);p.inventoryMenu.broadcastChanges();
            });
            return false;
        }
        if(age>650)throw new AssertionError("Material load timeout "+label);
        var stack=mc.player.getMainHandItem();
        if(age<16||!stack.is(fixtureItem(id).value())||!shader.equals(stack.getOrDefault(
            com.atlanticpho.destiny2mod.component.ModDataComponents.GUN_SKIN.get(),"factory")))return false;
        var display=TimelessAPI.getGunDisplay(stack).orElseThrow();
        if(!shader.equals("factory")){
            if(com.atlanticpho.destiny2mod.client.skin.GunSkins.failed(stack,display.getBaseModelTexture(),display.getGeoLocation()))
                throw new AssertionError("Skin failure "+label);
            if(com.atlanticpho.destiny2mod.client.skin.GunSkins.materialFor(stack,display.getBaseModelTexture(),display.getGeoLocation())==null)return false;
        }
        int n=++materialFrames;
        if(n==40)capture(mc,label+"_hip");
        if(n==43)mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
        if(n==61)capture(mc,label+"_world");
        if(n==63)mc.setScreen(com.atlanticpho.destiny2mod.client.gui.CollectionMenuProbe.inspect(stack.copy()));
        if(n==85)capture(mc,label+"_detail");
        if(n==86&&index==0){
            if(Files.isRegularFile(OUT.resolve("screen-input"))){
                try{record("shader-input",id,com.atlanticpho.destiny2mod.client.gui.CollectionMenuProbe.checkShaderInput(mc));}
                catch(ReflectiveOperationException|AssertionError error){defect("Shader check "+error);}
            }
            mc.setScreen(com.atlanticpho.destiny2mod.client.gui.CollectionMenuProbe.actionRows());
        }
        if(n==90&&index==0)capture(mc,"source_action_rows");
        if(n<92)return false;
        mc.setScreen(null);
        mc.options.setCameraType(CameraType.FIRST_PERSON);
        record("material",label,shader+" "+com.atlanticpho.destiny2mod.client.render.SourceOpaquePbrAtlas.snapshotForTest());
        return true;
    }
    private static boolean combatTick(Minecraft mc,String id){
        int age=combatAge++;
        if(age==0){
            hudFixture=null;
            capturedRedraw=false;
            baselineAudio=com.atlanticpho.destiny2mod.client.sound.NativeWeaponAudio.shotAnnouncements;
            if(Boolean.getBoolean("destiny2mod.collectionOptics")){
                liveOptics.clear();
                NativeLensRenderer.submittedLayer=(layer,inputs)->liveOptics.add(layer.material);
            }
            if(frameAudit){observedModel=null;postReloadTick=0;}
            waitForHipTicks=0;
            if(!viewsOnly.isEmpty())mc.options.setCameraType(CameraType.FIRST_PERSON);
            beamTest=beamFixtures.contains(id);
            if(beamTest){
                int repeat=0;
                while(index>repeat&&id.equals(weapons.get(index-repeat-1)))repeat++;
                boolean third=repeat%2==1;
                lastSubmissions=NativeBeamEffects.drawSubmissions;
                drawnFrames=skippedFrames=pendingFrames=0;beamStart=beamEnd=maxBeamGap=0;
                mc.options.setCameraType(third?CameraType.THIRD_PERSON_BACK:CameraType.FIRST_PERSON);
                beamView=third?"third_person":"first_person";beamCaptured=false;
                beamPackets=NativeBeamEffects.acceptedPackets;beamSegments=NativeBeamEffects.renderedSegments;
                areaBeforeShot=NativeAreaEffect.received;areaDrawsBeforeShot=NativeAreaEffect.draws;
            }else if(!beamFixtures.isEmpty())mc.options.setCameraType(CameraType.FIRST_PERSON);
            if(sideFlightProbe && !beamTest)mc.options.setCameraType(
                    NativeProjectileEffects.profile(ResourceLocation.fromNamespaceAndPath("destiny2_gunpack",id))==null
                            ?CameraType.THIRD_PERSON_BACK:CameraType.FIRST_PERSON);
            if(!limits.isEmpty())mc.options.framerateLimit().set(Integer.parseInt(limits.get(index)));
            triggerTick=releaseTick=0;capturedReload=false;adsPeak=0;
            float pitch=exoticChecks&&NativeProjectileEffects.profile(ResourceLocation.fromNamespaceAndPath("destiny2_gunpack",id))==null?14:-12;
            mc.player.setXRot(pitch);mc.player.xRotO=pitch;
            server(mc,p->{
                p.getInventory().selected=0;
                if(impactWall&&beamTest&&index==0){
                    for(int x=-5;x<=5;x++)for(int y=80;y<=92;y++)
                        p.serverLevel().setBlockAndUpdate(new net.minecraft.core.BlockPos(x,y,-14),
                            net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
                }
                var stack=new ItemStack(fixtureItem(id));
                var gun=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack);
                ((com.atlanticpho.destiny2mod.item.GunItem)stack.getItem()).initializeStoredComponents(stack);
                if(artViews.containsKey(id))artSlot(stack,id,0);
                magazine=com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(stack);
                gun.setCurrentAmmoCount(stack,magazine);
                heatCycle=frameAudit&&com.atlanticpho.destiny2mod.combat.HeatWeapons.isHeat(stack);
                if(wideArms&&!viewsOnly.contains(id)&&magazine>3)
                    gun.setCurrentAmmoCount(stack,magazine-2);
                if(id.equals(EYES)){
                    ShotContext.ensureWeaponId(stack);
                    var target=net.minecraft.world.entity.EntityType.ZOMBIE.create(p.serverLevel());
                    target.setNoAi(true);target.setNoGravity(true);target.setInvulnerable(true);target.addTag("D2RangeTarget");
                    target.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new ItemStack(net.minecraft.world.item.Items.NETHERITE_HELMET));
                    target.setPos(0,83.25,-9);p.serverLevel().addFreshEntity(target);targetId=target.getId();
                }
                p.getInventory().setItem(0,stack);p.inventoryMenu.broadcastChanges();
                var profile=com.atlanticpho.destiny2mod.item.GunDataAccess.gunData(stack).orElseThrow();
                expectedVolley=profile.getTimedVolley()==null?profile.getBulletData().getBulletAmount():profile.getTimedVolley().projectileCount;
                reloadPlan=com.atlanticpho.destiny2mod.item.GunItem.reloadTotalTicks(stack,p,magazine);
                projectiles=arrows=0;
                admitted=0;leastAmmo=currentAmmo=magazine;reloadStarted=reloadActive=false;
                gunUnderTest=viewsOnly.contains(id)||artViews.containsKey(id)?null:id;
            });
            return false;
        }
        var player=mc.player;
        var op=com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator.fromLocalPlayer(player);
        var stack=player.getMainHandItem();
        if(!stack.is(fixtureItem(id).value())){
            if(age>120)throw new AssertionError("Equip timed out "+id);
            return false;
        }
        if(artViews.containsKey(id)){
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            if(age==48||age==140)capture(mc,id+"_art_hip_"+(age<90?0:1));
            if(age==50||age==142)op.aim(true);
            if(age==76||age==170){
                var b=com.atlanticpho.destiny2mod.client.render.WeaponArt.select(ResourceLocation.fromNamespaceAndPath("destiny2_gunpack",id),stack);
                if(b==null)throw new AssertionError("Missing profile "+id);
                boolean alt=age==170;
                var expected=new HashSet<String>();
                b.selected().forEach((key,value)->{if((value.viewFlags()&5)!=0)expected.add(key);});
                record("art",id,"selected="+b.selected().keySet()+" visible="+expected+" submitted="+artMeshes);
                if(b.selected().keySet().stream().anyMatch(k->k.startsWith("d2art_"))!=alt||
                        (alt&&(expected.isEmpty()||!artMeshes.equals(expected))))defect("Branch mismatch "+id);
                capture(mc,id+"_art_ads_"+(alt?1:0));
            }
            if(age==79||age==171)op.aim(false);
            if(age==89){
                artMeshes.clear();
                com.atlanticpho.destiny2mod.client.render.WeaponArt.submitted=artMeshes::add;
                NativeLensRenderer.submittedLayer=(layer,inputs)->{
                    for(String bone:layer.bones)if(bone.startsWith("d2art_"))artMeshes.add(bone);
                };
                server(mc,p->{
                    artSlot(p.getMainHandItem(),id,1);
                    p.getInventory().setChanged();p.inventoryMenu.broadcastChanges();
                });
            }
            if(age<175)return false;
            com.atlanticpho.destiny2mod.client.render.WeaponArt.submitted=null;
            NativeLensRenderer.submittedLayer=null;
            artMeshes.clear();
            return true;
        }
        if(wideArms){
            hudFixture=age>=13&&age<=20?id:null;
            // Long ready clips can still suppress the HUD at tick 20.
            // Observe an actual draw before capturing the first hip frame.
            if((requireHipDraw||requireHipFor.contains(id)) && age==20 && !observedHud.contains(id)){
                if(++waitForHipTicks>120)throw new AssertionError("No firing reticle "+id);
                combatAge=20;
                return false;
            }
            if(frameAudit){
                if(observedModel!=stack.getItem()){observedModel=stack.getItem();beginAudit(mc,id,stack);}
                var sm=TimelessAPI.getGunDisplay(stack).orElseThrow().getAnimationStateMachine();
                if(sm instanceof com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine machine){
                    String action=String.valueOf(machine.currentSourceAction());
                    if((action.startsWith("vent")||action.startsWith("reload")||action.equals("chamber_1")||action.contains("fire"))&&snapshots.add(action))
                        capture(mc,id+"_stage_"+action);
                }
            }else if(!viewsOnly.contains(id) && age>=15){
                var display=TimelessAPI.getGunDisplay(stack).orElseThrow();
                var model=display.getGunModel();
                if(age==15||observedModel!=model){
                    observedModel=model;
                    partNames=model.getIndexBones().keySet().stream().filter(s->s.startsWith("native_")).sorted().toList();
                }
                var stage=display.getAnimationStateMachine() instanceof com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine m
                    ?String.valueOf(m.currentSourceAction()):"other";
                int sampleAge=age;
                var nodes=partNames;
                com.atlanticpho.destiny2mod.client.event.FirstPersonRenderGunEvent.posedModelProbe=posed->{
                    if(posed!=model)return;
                    for(String name:nodes){
                        var n=posed.getNode(name);
                        if(n!=null){
                            // Match the actual part draw, including animated offsets
                            // and the additional quaternion. Exclude parent motion.
                            var local=new com.mojang.blaze3d.vertex.PoseStack();
                            n.translateAndRotateAndScale(local);
                            var matrix=local.last().pose();
                            record("live-part",id,stage+" "+sampleAge+" "+name+" "
                                +matrix.m30()+" "+matrix.m31()+" "+matrix.m32()+" "
                                +matrix.m00()+" "+matrix.m01()+" "+matrix.m02()+" "
                                +matrix.m10()+" "+matrix.m11()+" "+matrix.m12()+" "
                                +matrix.m20()+" "+matrix.m21()+" "+matrix.m22());
                        }
                    }
                };
                if(stage.startsWith("reload")&&sampleAge%6==0)capture(mc,id+"_"+stage+"_"+sampleAge);
            }
        }
        if(viewsOnly.contains(id)){
            if(age==21){recordedTransition=false;probeGrip(mc,id+"_hip");capture(mc,id+"_hip");}
            if(triggerTick!=0){
                if(age==triggerTick+2)op.aim(false);
                return age>=triggerTick+5;
            }
            if(age>21){
                op.aim(true);
                adsPeak=Math.max(adsPeak,op.getClientAimingProgress(1));
                if(trackTransition&&adsPeak>0&&adsPeak<1){
                    var lens=TimelessAPI.getGunDisplay(stack).orElseThrow().getNativeHandFov();
                    if(lens==null||!lens.hasPoseCurve())throw new AssertionError("Unbound source pose "+id);
                    record("transition",id,"raw="+adsPeak+" pose="+lens.poseProgress(adsPeak));
                    if(!recordedTransition&&adsPeak>=.33f){
                        recordedTransition=true;probeGrip(mc,id+"_transition");capture(mc,id+"_transition");
                    }
                }
                if(age>=35 && (adsPeak>=.99f||age>=65)){
                    if(trackTransition&&!recordedTransition)defect("No intermediate pose "+id);
                    probeGrip(mc,id+"_ads");capture(mc,id+"_ads");
                    record("paired-views",id,"ADS="+adsPeak);
                    if(adsPeak<.99f)defect("ADS not reached "+id);
                    triggerTick=age;
                }
            }
            return false;
        }
        if(id.equals(EYES)){
            var state=SourceRocketVisualState.snapshot(player,stack);
            if(state!=null)launches=Math.max(launches,state.launches());
            if(age==18)capture(mc,"eyes_before");
            if(age==55)capture(mc,"eyes_lock");
            if(age==34)capture(mc,"eyes_acquiring");
            if(age==45||age==65){
                record("eyes-client",id,"state="+state+" stack="+ShotContext.weaponId(stack));
                server(mc,p->{
                    var opServer=com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(p);
                    var e=p.level().getEntity(targetId);
                    String diagnostic="aim="+opServer.getSynAimingProgress()+" reload="+opServer.getSynReloadState().getStateType()
                        +" stack="+ShotContext.weaponId(p.getMainHandItem())+" locks="+SourceRocketTracking.lockedTargets(p)
                        +" target="+e+" dot="+(e==null?null:p.getLookAngle().dot(e.getBoundingBox().getCenter().subtract(p.getEyePosition()).normalize()));
                    record("eyes-server",id,diagnostic);
                    com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[EyesServer] {}",diagnostic);
                });
            }
        }
        if(beamTest&&!beamTiming&&!beamCaptured&&triggerTick!=0&&NativeBeamEffects.pixelsVerified(ResourceLocation.fromNamespaceAndPath("destiny2_gunpack",id),beamView,prismFixture)){
            capture(mc,id+"_"+beamView+"_beam");beamCaptured=true;
        }
        if(exoticChecks&&triggerTick!=0&&!shotImpactCapture&&NativePerkParticles.contactDraws>contactFrames){
            shotImpactCapture=true;capture(mc,id+"_contact");
        }
        if(smooth&&!sawFlash&&triggerTick!=0&&com.atlanticpho.destiny2mod.client.render.NativeMuzzleFlash.renderedLayers>muzzleStart){
            sawFlash=true;capture(mc,id+"_muzzle");
        }
        if(age>=20&&triggerTick==0){
            if(age==20&&Boolean.getBoolean("destiny2mod.collectionOptics")){
                liveOptics.clear();
                Set<ResourceLocation> inputs=new LinkedHashSet<>();
                var display=TimelessAPI.getGunDisplay(stack).orElseThrow();
                display.getCrosshairs().textureReads(inputs);
                var missing=inputs.stream().filter(x->mc.getTextureManager().getTexture(x,null)==null).toList();
                if(!missing.isEmpty())defect("Reticle textures absent before ADS "+id+" "+missing);
                record("reticle-before-ads",id,"textures="+inputs+" missing="+missing.size());
            }
            if (age == 20) {probeGrip(mc,id+"_hip");capture(mc, id + "_hip");}
            op.aim(true);
            adsPeak=Math.max(adsPeak,op.getClientAimingProgress(1));
            boolean inspectCharge=vertexCycle&&id.equals("weapon_1685137410");
            if(inspectCharge&&(age==51||age==78||age==103))capture(mc,id+"_charge_"+age);
            if(age>=(inspectCharge?111:id.equals(EYES)?70:35)&&(adsPeak>=.99f||age>=65)){
                probeGrip(mc,id+"_ads");capture(mc,id+"_ads");
                if(Boolean.getBoolean("destiny2mod.collectionOptics")){
                    record("scope-materials",id,"drawn="+liveOptics);
                    NativeLensRenderer.submittedLayer=null;
                }
                uploads.put(id,WeaponResourcePreparation.snapshotForTest());
                if(NativeProjectileEffects.pixelProbeEnabled())NativeProjectileEffects.resetPixelProbe();
                pathStart=NativeProjectileEffects.acceptedEntityPaths+NativeProjectileEffects.acceptedTracerPaths;
                // Oblique view for angle-gated flight passes. Only change the
                // test camera. Leave the player's muzzle and server aim intact.
                if(sideFlightProbe&&!beamTest&&NativeProjectileEffects.profile(ResourceLocation.fromNamespaceAndPath("destiny2_gunpack",id))!=null){
                    var aim=mc.player.getLookAngle();
                    // View the fast projectile further downrange. The near plane at
                    // six blocks can miss its head before the first readback.
                    boolean storm=exoticChecks&&id.equals("weapon_412265080");
                    var focus=mc.player.getEyePosition().add(aim.scale(storm?22:6));
                    float yaw=mc.player.getYRot()-90;
                    if(storm)focus=focus.subtract(net.minecraft.world.phys.Vec3.directionFromRotation(0,yaw).scale(7));
                    var camera=new net.minecraft.world.entity.decoration.ArmorStand(mc.level,focus.x,focus.y-1.7,focus.z);
                    camera.setYRot(yaw);camera.setYHeadRot(yaw);camera.yHeadRotO=yaw;
                    camera.setXRot(0);camera.setOldPosAndRot();
                    mc.setCameraEntity(camera);mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                }
                particleStart=NativeProjectileEffects.renderedBillboards+NativeProjectileEffects.renderedRibbonSegments;
                if(pelletTest(id)){
                    contactPixels=0;
                    NativePerkParticles.pelletProbe=draw->probeContact(mc,id,draw);
                    // Aim the diagnostic camera at the floor intersection.
                    var point=mc.player.getEyePosition().add(mc.player.getLookAngle().scale(6.3));
                    var camera=new net.minecraft.world.entity.decoration.ArmorStand(mc.level,point.x,point.y-1.55,point.z);
                    float yaw=mc.player.getYRot()-90;
                    camera.setYRot(yaw);camera.setYHeadRot(yaw);camera.yHeadRotO=yaw;
                    camera.setXRot(18);camera.setOldPosAndRot();
                    mc.setCameraEntity(camera);mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                }
                flightFrames=com.atlanticpho.destiny2mod.client.render.ClientTracerStore.pelletDraws;
                contactStart=NativePerkParticles.contacts;contactFrames=NativePerkParticles.contactDraws;shotImpactCapture=false;
                muzzleStart=com.atlanticpho.destiny2mod.client.render.NativeMuzzleFlash.renderedLayers;
                sawFlash=false;
                triggerTick=age;
                clientInterval=liveInterval(player,stack);
                appliedAtTrigger=LocalPlayerRecoil.appliedShots;
                shotsAtTrigger=LocalPlayerRecoil.angularShots;rejectedAtTrigger=LocalPlayerRecoil.rejected;confirmedAtTrigger=LocalPlayerRecoil.confirmed;
                var charge=com.atlanticpho.destiny2mod.combat.WeaponChargeProfile.active(stack,player);
                var mode=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack).getFireMode(stack);
                requestedRounds=smooth&&!frameAudit&&mode==com.atlanticpho.destiny2mod.api.item.gun.FireMode.AUTO?Math.min(magazine,10):1;
                // A ten-shot volley at 120 RPM cannot finish before 4500 ms even
                // with an immediate first shot. Allow input dispatch and server acknowledgement.
                long budgetMs = requestedRounds>1
                        ? (requestedRounds-1L)*clientInterval + 1000L
                        : charge==null?350:charge.duration(stack)+350;
                releaseAt=System.nanoTime()+budgetMs*1_000_000L;
                if(stall&&id.equals("weapon_4153087276")){
                    stall=false;
                    mc.getSingleplayerServer().execute(()->java.util.concurrent.locks.LockSupport.parkNanos(360_000_000L));
                }
                mc.options.keyAttack.setDown(true);
            }
        }else if(triggerTick!=0&&releaseTick==0){
            if(repeatBowDraw && requestedRounds==2 && mc.options.keyAttack.isDown() && releaseAt-System.nanoTime()<1_750_000_000L && !capturedRedraw){capture(mc,id+"_redraw_mid");capturedRedraw=true;}
            if(admitted>=requestedRounds||System.nanoTime()>=releaseAt){
                mc.options.keyAttack.setDown(false);
                observedAtRelease=observations;
                releaseTick=age;
            }
        }else if(releaseTick!=0){
            int elapsed=age-releaseTick;
            if(elapsed==3&&!smooth)capture(mc,id+"_fire");
            if(exoticChecks&&id.equals("weapon_412265080")){
                if(elapsed==5||elapsed==12||elapsed==18)capture(mc,id+"_flight"+elapsed);
            }
            if(smooth&&Boolean.getBoolean("destiny2mod.collectionOptics")&&elapsed==5)
                capture(mc,id+"_flight");
            if(elapsed==3)op.aim(false);
            if(elapsed==14&&id.equals(EYES))capture(mc,"eyes_hip_volley");
            if((heatCycle&&elapsed>=1&&!reloadStarted&&elapsed%4==1)||(elapsed>=6&&!reloadStarted&&currentAmmo<magazine&&elapsed%6==0
                    &&(expectedVolley<=1||projectiles>=expectedVolley*admitted||elapsed>=30)))op.reload();
            if(reloadActive&&!capturedReload&&elapsed>=5){probeGrip(mc,id+"_reload");capture(mc,id+"_reload");capturedReload=true;}
            boolean done=reloadStarted&&!reloadActive&&(heatCycle||currentAmmo>leastAmmo);
            // GunShootEvent runs before consumption and projectile creation.
            // Judge the reload on server ticks observed for this held item.
            int serverElapsed=observations-observedAtRelease;
            int deadline=Math.max(120,reloadPlan+70);
            boolean timeout=serverElapsed>deadline||elapsed>deadline*3;
            boolean noShot=serverElapsed>=32&&admitted==0&&leastAmmo==magazine;
            if(frameAudit&&done&&!timeout){
                if(postReloadTick==0)postReloadTick=age;
                if(repeatBowDraw && requestedRounds==1 && com.atlanticpho.destiny2mod.combat.SourceBowProfile.of(stack)!=null) {
                    if(age-postReloadTick<3)return false;
                    capture(mc,id+"_redraw_start");
                    requestedRounds=2;
                    reloadStarted=false;
                    postReloadTick=0;
                    releaseTick=0;
                    releaseAt=System.nanoTime()+2_000_000_000L;
                    mc.options.keyAttack.setDown(true);
                    return false;
                }
                if(age-postReloadTick<10)return false;
                capture(mc,id+"_settled");
            }
            if(elapsed>=(id.equals(EYES)?25:exoticChecks&&id.equals("weapon_412265080")?24:7)&&(done||timeout||noShot)){
                String summary="ADS="+adsPeak+" serverShots="+admitted+" mag="+magazine+" low="+leastAmmo+" final="+currentAmmo+" reloadStarted="+reloadStarted+" feed="+done;
                if(smooth){
                    if(exoticChecks){
                        if((id.equals("weapon_4103414242")||id.equals("weapon_1363238943"))
                                &&(NativePerkParticles.contacts==contactStart||NativePerkParticles.contactDraws==contactFrames))
                            defect("Beam contact missing "+id);
                        if(pelletTest(id)){
                            NativePerkParticles.pelletProbe=null;
                            mc.setCameraEntity(mc.player);
                            summary+=" impactRGB="+contactPixels;
                            if(contactPixels==0)defect("No visible impact pixels "+id);
                            long steps=com.atlanticpho.destiny2mod.client.render.ClientTracerStore.pelletDraws-flightFrames;
                            summary+=" pelletFlightDraws="+steps;
                            if(steps==0||NativePerkParticles.contacts==contactStart||NativePerkParticles.contactDraws==contactFrames)
                                defect("Missing shotgun flight or contact "+id);
                        }
                        summary+=" contacts="+(NativePerkParticles.contacts-contactStart)+" contactDraws="+(NativePerkParticles.contactDraws-contactFrames);
                    }
                    summary+=" projectiles="+projectiles+" expectedPerShot="+expectedVolley+" muzzleLayers="+
                        (com.atlanticpho.destiny2mod.client.render.NativeMuzzleFlash.renderedLayers-muzzleStart);
                    summary+=" nativePaths="+(NativeProjectileEffects.acceptedEntityPaths+NativeProjectileEffects.acceptedTracerPaths-pathStart)
                            +" nativeParticles="+(NativeProjectileEffects.renderedBillboards+NativeProjectileEffects.renderedRibbonSegments-particleStart);
                    if(expectedVolley>1&&projectiles!=admitted*expectedVolley)defect("Physical projectile mismatch "+id+" "+summary);
                    if(NativeProjectileEffects.pixelProbeEnabled()){
                        var profileForProbe=NativeProjectileEffects.profile(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("destiny2_gunpack",id));
                        if(profileForProbe!=null)for(var layer:profileForProbe.layers)
                            summary+=" pixels"+layer.mode+"="+NativeProjectileEffects.pixelChanges(layer.mode);
                    }
                    long rejected=LocalPlayerRecoil.rejected-rejectedAtTrigger;
                    long aimShots=LocalPlayerRecoil.angularShots-shotsAtTrigger-rejected;
                    var definition=com.atlanticpho.destiny2mod.item.GunDataAccess.gunData(stack).orElseThrow();
                    summary+=" arrows="+arrows+" audioEvents="+(com.atlanticpho.destiny2mod.client.sound.NativeWeaponAudio.shotAnnouncements-baselineAudio);
                    if(definition.getSourceBow()!=null&&admitted>0&&(arrows==0||arrows!=projectiles))defect("Bow arrow mismatch "+id+" "+summary);
                    var angular=definition.getSourceRecoil();
                    boolean expectsAngular=angular!=null&&angular.hasAngularMotion();
                    // Server-owned rocket launches present each accepted bolt
                    // without creating a local prediction at trigger time.
                    var volley=definition.getSourceRocketVolley();
                    boolean serverBolts=definition.getSourceRocketTracking()!=null;
                    long expectedApplications=(long)admitted*(serverBolts?volley.projectileCount:1);
                    long expectedConfirmations=expectsAngular&&!serverBolts?admitted:0;
                    summary+=" predicted="+(serverBolts?0:aimShots+rejected)+" rejected="+rejected+" confirmed="+(LocalPlayerRecoil.confirmed-confirmedAtTrigger)
                        +" expectedApplications="+expectedApplications;
                    if(serverBolts&&rejected!=0)defect("Unexpected rocket prediction "+id);
                    if(LocalPlayerRecoil.awaiting()!=0||LocalPlayerRecoil.confirmed-confirmedAtTrigger!=expectedConfirmations)
                        defect("Unmatched local predictions "+id);
                    if(!expectsAngular){
                        var recoil=definition.getRecoil();
                        boolean hasCurve=angular!=null&&angular.supported() || recoil!=null&&(
                            recoil.getPitch()!=null&&recoil.getPitch().length>1||recoil.getYaw()!=null&&recoil.getYaw().length>1);
                        long applied=LocalPlayerRecoil.appliedShots-appliedAtTrigger;
                        summary+=" recoilSource="+(hasCurve?"curve":"empty")+" localApplications="+applied;
                        if(applied!=(hasCurve?expectedApplications:0))defect("Authored recoil count "+id+" "+summary);
                    }
                    summary+=" aimShots="+aimShots+" clientInterval="+clientInterval+" serverInterval="+serverInterval;
                    if(aimShots!=(expectsAngular?expectedApplications:0)||LocalPlayerRecoil.pendingAimCount()!=0)defect("Aim/server count "+id+" "+summary);
                }
                if(beamTest){
                    long packets=NativeBeamEffects.acceptedPackets-beamPackets,segments=NativeBeamEffects.renderedSegments-beamSegments;
                    var resource=ResourceLocation.fromNamespaceAndPath("destiny2_gunpack",id);
                    boolean pixels=NativeBeamEffects.pixelsVerified(resource,beamView,prismFixture);
                    int remain=NativeBeamEffects.activeCount(resource);
                    double span=(beamEnd-beamStart)/1e6;
                    String evidence=beamTiming?" frames="+drawnFrames+" skipped="+skippedFrames+" spanMs="+span+" maxGapMs="+maxBeamGap/1e6:" pixels="+pixels;
                    record("beam",id,beamView+" packets="+packets+" segments="+segments+evidence+" remaining="+remain);
                    if(impactWall){
                        long hits=NativeAreaEffect.received-areaBeforeShot,draws=NativeAreaEffect.draws-areaDrawsBeforeShot;
                        record("wall-impact",id,beamView+" bolts="+projectiles+" impacts="+hits+" draws="+draws);
                        if(hits!=projectiles||draws==0)defect("missing or repeated delayed impacts "+hits+"/"+projectiles);
                    }
                    boolean valid=beamTiming?drawnFrames>1&&span>=500&&skippedFrames==0:pixels;
                    // Hitscan sends one tracer per admitted shot, volleys one per projectile.
                    var beamProfile=NativeBeamEffects.profile(resource);
                    long expectedPackets=beamProfile!=null&&beamProfile.projectile_volley?projectiles:admitted;
                    if(!valid||segments==0||packets!=expectedPackets||expectedPackets<=0||remain!=0)defect("Beam "+id+" "+beamView);
                }
                if(sideFlightProbe&&!beamTest&&NativeProjectileEffects.profile(ResourceLocation.fromNamespaceAndPath("destiny2_gunpack",id))!=null){
                    mc.setCameraEntity(mc.player);
                    mc.options.setCameraType(CameraType.FIRST_PERSON);
                }
                record("gun-cycle",id,summary);
                if(wideArms){
                    com.atlanticpho.destiny2mod.client.event.FirstPersonRenderGunEvent.posedModelProbe=null;
                    if(frameAudit)endAudit(id);
                    if(!heatCycle&&currentAmmo!=magazine)defect("Incomplete ammo feed "+id);
                }
                com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[CollectionBatch] {} {}",id,summary);
                if(adsPeak<.99f||admitted<requestedRounds||!done)defect(id+" "+summary);
                gunUnderTest=null;
                return true;
            }
        }
        return false;
    }
    private static List<CollectionCatalogue.Entry> models;
    private static List<CollectionCatalogue.Entry> emotes;
    private static final Path OUT=Path.of(System.getProperty("destiny2mod.collectionBatchReport","collection-batch-report"));
    private static void record(String type,String id,String status){rows.add(Map.of("kind",type,"id",id,"status",status));}
    private static org.joml.Matrix4f partMatrix(com.atlanticpho.destiny2mod.client.bedrock.BedrockPart part) {
        var chain = new java.util.ArrayDeque<com.atlanticpho.destiny2mod.client.bedrock.BedrockPart>();
        for (;part!=null;part=part.getParent()) chain.push(part);
        var pose = new com.mojang.blaze3d.vertex.PoseStack();
        for (var node:chain) node.translateAndRotateAndScale(pose);
        return pose.last().pose();
    }

    public static final boolean wideArms=Boolean.getBoolean("destiny2mod.collectionBatchSmoke")
            &&Files.isRegularFile(OUT.resolve("wide-arms"));
    private static final Set<String> observedHud=new HashSet<>();
    private static final boolean requireHipDraw=wideArms&&Files.isRegularFile(OUT.resolve("require-hip-draw"));
    private static Set<String> requireHipFor=Set.of();
    private static int waitForHipTicks;
    private static String hudFixture;
    private static Object observedModel;
    private static List<String> partNames=List.of();
    public static void hudDraw(com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.ReticleProgram program,
                               float fov,float angle) {
        if(frameAudit&&gunUnderTest!=null&&!finished)draws.append(checkedFrames).append(',').append(gunUnderTest).append(',').append(program.sourceTag).append('\n');
        if(!wideArms||hudFixture==null||finished)return;
        if(observedHud.add(hudFixture)){
            var stack=Minecraft.getInstance().player.getMainHandItem();
            var stats=com.atlanticpho.destiny2mod.item.GunDataAccess.gunData(stack).orElseThrow().getNativePerkStats();
            double radians=program.usesAutoAim()&&stats!=null?stats.valueFor(stack,"aim_assist",false):0;
            record("hip-program",hudFixture,"tag="+program.sourceTag+" auto="+program.usesAutoAim()
                +" projected="+angle+" fov="+fov+" primitives="+program.primitives.size()
                +" radians="+radians+" scalar="+com.atlanticpho.destiny2mod.perk.SharedPerkEffects.aimAssistCone(stack));
        }
    }

    // Test-only. Collect the final poses used by both arm draws and by the weapon
    // before the renderer clears animation transforms. No input or desktop access.
    private static final boolean frameAudit=wideArms&&Files.isRegularFile(OUT.resolve("every-frame"));
    private static final StringBuilder poses=new StringBuilder();
    private static final Set<String> snapshots=new HashSet<>();
    private static volatile boolean heatCycle;
    private static long appliedAtTrigger;
    private static int postReloadTick;
    private static long drawSerial=-1;
    private static float leftFace,rightFace;
    private static final StringBuilder draws=new StringBuilder("frame,id,program\n");
    private static final boolean vertexCycle=frameAudit&&Files.isRegularFile(OUT.resolve("vertex-cycle"));
    private static final StringBuilder chargeSamples=new StringBuilder("frame,bone,input,minX,maxX\n");
    public static void vertexSample(String bone,float[] original,float[] posed,float input){
        if(!vertexCycle||finished)return;
        float lo=Float.POSITIVE_INFINITY,hi=Float.NEGATIVE_INFINITY;
        for(int i=0;i<posed.length;i+=8){
            float dx=posed[i]-original[i];
            lo=Math.min(lo,dx);hi=Math.max(hi,dx);
        }
        chargeSamples.append(checkedFrames).append(',').append(bone).append(',').append(input).append(',')
            .append(lo).append(',').append(hi).append('\n');
    }
    private static void beginAudit(Minecraft mc,String id,ItemStack stack){
        var display=TimelessAPI.getGunDisplay(stack).orElseThrow();
        var model=display.getGunModel();
        var renderer=(net.minecraft.client.renderer.entity.player.PlayerRenderer)mc.getEntityRenderDispatcher().getRenderer(mc.player);
        var nodes=model.getIndexBones().keySet().stream()
            .filter(s->s.startsWith("native_")||s.equals("slide2")||s.equals("body9")||s.equals("panel")).sorted().toList();
        var random=net.minecraft.util.RandomSource.create(0);
        snapshots.clear();
        poses.setLength(0);
        poses.append("frame,tick,age,stage,ads,thermalPass,opening,displacement,leftFace,rightFace,leftPalm,rightPalm");
        for(var s:nodes) poses.append(',').append(s);
        poses.append('\n');
        com.atlanticpho.destiny2mod.client.render.WeaponArmTemporalScope.drawProbe=(hand,part,pose,aligned)->{
            boolean right=hand==net.minecraft.world.entity.HumanoidArm.RIGHT;
            if(!aligned||part!=(right?renderer.getModel().rightArm:renderer.getModel().leftArm))return;
            if(drawSerial!=checkedFrames){drawSerial=checkedFrames;leftFace=rightFace=-1;}
            var cube=part.getRandomCube(random);
            var local=new com.mojang.blaze3d.vertex.PoseStack();
            local.last().pose().set(pose.last().pose());
            part.translateAndRotate(local);
            var center=local.last().pose().transformPosition(new org.joml.Vector3f(
                (cube.minX+cube.maxX)/32f,cube.maxY/16,(cube.minZ+cube.maxZ)/32f));
            var target=pose.last().pose().transformPosition(new org.joml.Vector3f((right?-6:6)/16f,12/16f,0));
            float err=center.distance(target)*16;
            if(cube.maxX-cube.minX!=4||!(err<.002))defect("arm "+id+" "+checkedFrames+" "+hand+" "+err);
            if(right)rightFace=err;else leftFace=err;
        };
        com.atlanticpho.destiny2mod.client.event.FirstPersonRenderGunEvent.posedModelProbe=posed->{
            if(posed!=model)return;
            String stage=display.getAnimationStateMachine() instanceof com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine sm
                ?String.valueOf(sm.currentSourceAction()):"legacy";
            float ads=com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator.fromLocalPlayer(mc.player).getClientAimingProgress(1);
            if(display.getAnimationStateMachine() instanceof com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine live
                    &&live.chargeController()!=null){
                var charge=live.chargeController();
                chargeTrace.append(id).append(',').append(checkedFrames).append(',').append(stage).append(',')
                        .append(charge.phase()).append(',').append(charge.holdWeight()).append(',').append(charge.poseEvaluations()).append('\n');
            }
            poses.append(checkedFrames).append(',').append(worldTick).append(',').append(combatAge).append(',').append(stage)
                .append(',').append(ads).append(',')
                .append(com.atlanticpho.destiny2mod.client.render.NativeThermalWeaponParts.appliedFrames).append(',')
                .append(com.atlanticpho.destiny2mod.client.render.NativeThermalWeaponParts.lastOpening).append(',')
                .append(com.atlanticpho.destiny2mod.client.render.NativeThermalWeaponParts.lastDisplacement).append(',').append(drawSerial==checkedFrames?leftFace:-1)
                .append(',').append(drawSerial==checkedFrames?rightFace:-1);
            for(String side:List.of("lefthand","righthand")){
                var attach=posed.getNode(side+"_pos");
                var palm=posed.getNode(side);
                if(attach==null||palm==null){defect("missing hand "+id+" "+side);poses.append(",-1");continue;}
                boolean right=side.equals("righthand");
                var tip=partMatrix(attach).transformPosition(new org.joml.Vector3f((right?6:-6)/16f,-12/16f,0));
                float gap=tip.distance(partMatrix(palm).getTranslation(new org.joml.Vector3f()))*16;
                poses.append(',').append(gap);
                // The independent old rig authors its arm cuboid from y=8
                // to 20, with the hand pivot one model pixel inside at y=19.
                float targetError=id.equals("mindbendersambition")
                    ?tip.distance(partMatrix(palm).transformPosition(new org.joml.Vector3f(0,-1/16f,0)))*16:gap;
                if(!(targetError<.002)&&snapshots.add("bad"+side))
                    defect("arm endpoint "+id+" "+stage+" "+targetError);
            }
            var local=new com.mojang.blaze3d.vertex.PoseStack();
            for(String name:nodes){
                local.setIdentity();
                posed.getNode(name).translateAndRotateAndScale(local);
                var m=local.last().pose();
                poses.append(',').append(m.m30()).append(' ').append(m.m31()).append(' ').append(m.m32())
                    .append(' ').append(m.m00()).append(' ').append(m.m01()).append(' ').append(m.m02())
                    .append(' ').append(m.m10()).append(' ').append(m.m11()).append(' ').append(m.m12())
                    .append(' ').append(m.m20()).append(' ').append(m.m21()).append(' ').append(m.m22());
            }
            poses.append('\n');
        };
    }
    private static void endAudit(String id){
        com.atlanticpho.destiny2mod.client.render.WeaponArmTemporalScope.drawProbe=null;
        com.atlanticpho.destiny2mod.client.event.FirstPersonRenderGunEvent.posedModelProbe=null;
        if(poses.indexOf("\n")==poses.length()-1)defect("No first-person pose frames for "+id);
        try{Files.writeString(OUT.resolve(id+".poses.csv"),poses);}catch(java.io.IOException e){throw new IllegalStateException(e);}
    }

    private static void probeGrip(Minecraft mc,String key) {
        if(frameAudit)return;
        if (!mc.options.getCameraType().isFirstPerson()) return;
        var expected=TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow().getGunModel();
        var renderer=(net.minecraft.client.renderer.entity.player.PlayerRenderer)mc.getEntityRenderDispatcher().getRenderer(mc.player);
        var seen=new HashSet<String>();
        com.atlanticpho.destiny2mod.client.render.WeaponArmTemporalScope.drawProbe=(hand,part,pose,aligned)->{
            boolean right=hand==net.minecraft.world.entity.HumanoidArm.RIGHT;
            if(part!=(right?renderer.getModel().rightArm:renderer.getModel().leftArm)||!seen.add(hand+"_"+aligned))return;
            var cube=part.getRandomCube(net.minecraft.util.RandomSource.create(1L));
            if(wideArms&&cube.maxX-cube.minX!=4)defect("Not a wide arm "+key);
            var arm=new com.mojang.blaze3d.vertex.PoseStack();
            arm.last().pose().set(pose.last().pose());
            if(!aligned && cube.maxX-cube.minX==3)arm.translate((right?-.5:.5)/16,0,0);
            part.translateAndRotate(arm);
            var face=arm.last().pose().transformPosition(new org.joml.Vector3f(
                (cube.minX+cube.maxX)/32f,cube.maxY/16,(cube.minZ+cube.maxZ)/32f));
            var target=pose.last().pose().transformPosition(new org.joml.Vector3f((right?-6:6)/16f,12/16f,0));
            float gap=face.distance(target)*16;
            record(aligned?"face-after":"face-before",key,"side="+hand+" width="+(cube.maxX-cube.minX)+" gapPx="+gap+" roll="+part.zRot);
            if(aligned&&!(gap<.002f))defect("arm face "+key+" "+hand+" "+gap);
            if(seen.size()==4)com.atlanticpho.destiny2mod.client.render.WeaponArmTemporalScope.drawProbe=null;
        };
        var previous=com.atlanticpho.destiny2mod.client.event.FirstPersonRenderGunEvent.posedModelProbe;
        com.atlanticpho.destiny2mod.client.event.FirstPersonRenderGunEvent.posedModelProbe = model -> {
            com.atlanticpho.destiny2mod.client.event.FirstPersonRenderGunEvent.posedModelProbe=previous;
            if (previous!=null) previous.accept(model);
            if (model!=expected) {defect("Unexpected render owner "+key);return;}
            if(!key.startsWith("mindbendersambition_"))measureGrip(model,key);
        };
    }

    private static void measureGrip(com.atlanticpho.destiny2mod.client.bedrock.BedrockGunModel model,String key) {
        for (var name:new String[]{"righthand","lefthand"}) {
            var part = model.getNode(name+"_pos");
            if (part==null || model.getNode(name)==null) { defect("missing palm node "+key+" "+name); continue; }
            boolean right=name.equals("righthand");
            var tip = partMatrix(part).transformPosition(new org.joml.Vector3f((right?6:-6)/16f,-12/16f,0));
            var palm = partMatrix(model.getNode(name)).getTranslation(new org.joml.Vector3f());
            float error = tip.distance(palm)*16;
            var root = model.getNode("native_4a0810c4");
            float rootGap = root==null?-1:tip.distance(partMatrix(root).getTranslation(new org.joml.Vector3f()))*16;
            record("contact-"+name,key,"endpointToPalmPx="+error+" endpointToRootPx="+rootGap);
            if (!(error<0.002f)) defect("palm endpoint "+key+" "+name+" "+error);
        }
    }

    private static void capture(Minecraft mc,String id){
        if(TEXTURE_TEST)sample(id);
        try{Files.createDirectories(OUT);com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[CollectionBatch] capture {}",id);Screenshot.grab(OUT.toFile(),id+".png",mc.getMainRenderTarget(),m->{});}catch(Exception e){throw new IllegalStateException(e);}
    }
    private static net.minecraft.world.entity.monster.Zombie gearHost;
    private static long gearShot;
    private static void gearPass(Minecraft mc){
        if(serverFailure!=null)throw new AssertionError("integrated gear",serverFailure);
        if(tick>800)throw new AssertionError("gear phase "+phase);
        if(!started){
            started=true;phase=801;
            if(mc.screen!=null)mc.setScreen(null);
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc,p->{
                p.getInventory().clearContent();
                p.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
                p.teleportTo(p.serverLevel(),0.5,80,0.5,0,0);
                p.getPersistentData().putString("destiny2mod.collection.ghost","collectible_573576346");
                p.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GHOST_MODS.get(),List.of(0,0,0,0,0));
                p.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.CLASS_CHOSEN.get(),true);
                p.getAbilities().flying=true;p.onUpdateAbilities();
                GearNativeProbe.detectors(p);
                GearNativeProbe.blade(p);
                GearNativeProbe.groups(p);
                GearNativeProbe.shatter(p);
                EquipmentPlugTests.allies(p);
                GearNativeProbe.origins(p);
                GearNativeProbe.holster(p);
                p.inventoryMenu.broadcastChanges();
            });
            return;
        }
        if(!serverReady||mc.getOverlay()!=null||checkedFrames<12)return;
        if(phase==801||phase==802){
            if(mc.screen!=null){mc.setScreen(null);return;}
        }
        if(phase==801){
            if(mc.player.getMainHandItem().getItem()!=ModRegistry.MINDBENDERS_GUN.get())return;
            record("gear-runtime","12 detectors, Sword Logic, Mindbender","server assertions passed, weapon synced");
            record("gear-runtime","Problem Solver","2+1 independent counts, splash excluded, 0.75 output, 200/250 ticks");
            record("gear-runtime","Shattershafts","4 bows, 10-block crossing and residual sweep, 1+3+3, obstruction and recursion");
            record("gear-runtime","Fikrul allies","three summoned, pursuit, four updates to damage");
            waitUntil=tick+40;phase=802;
        }else if(phase==802&&tick>=waitUntil&&GearNativeProbe.holsterDone){
            record("gear-runtime","Overflowing Holster","two server transfers at 75 and 150, 3x loaded and zero reserve");
            capture(mc,"mindbender");
            phase=807;
            server(mc,p->{
                gearShot=p.level().getGameTime();
                GearNativeProbe.launchVisibleSplit(p);
                p.inventoryMenu.broadcastChanges();
            });
        }else if(phase==807&&worldTick-gearShot>=30){
            int arrows=0;
            for(var e:mc.level.entitiesForRendering())if(e instanceof com.atlanticpho.destiny2mod.entity.DestinyBullet b&&b.isBowArrow())arrows++;
            if(arrows<7&&worldTick-gearShot<40)return;
            if(arrows!=7)throw new AssertionError("synchronized arrows "+arrows);
            if(mc.screen!=null)throw new AssertionError("unexpected screen "+mc.screen.getClass());
            record("gear-runtime","Shattershafts client","seven synchronized arrow entities");
            capture(mc,"shatter");
            phase=803;
            server(mc,p->{
                gearShot=p.level().getGameTime();
                gearHost=GearNativeProbe.liveAdhesive(p);
                p.inventoryMenu.broadcastChanges();
            });
        }else if(phase==803){
            waitUntil=tick+34;phase=804;
        }else if(phase==804&&tick>=waitUntil){
            capture(mc,"adhesive");
            phase=805;
            server(mc,p->{
                GearNativeProbe.verifyLiveAdhesive(gearHost,gearShot);
                gearHost=null;
                p.inventoryMenu.broadcastChanges();
            });
        }else if(phase==805){
            record("gear-runtime","Adhesive Ordnance","kinetic hit and exact exhaust deadline verified");
            phase=806;waitUntil=tick+25;
        }else if(phase==806&&tick>=waitUntil)finish(mc,null);
    }
    private static void finish(Minecraft mc,Throwable failure){
        finished=true;
        if(failure==null&&!defects.isEmpty())failure=new AssertionError(String.join(", ",defects));
        try{Files.createDirectories(OUT);if(frameAudit){Files.writeString(OUT.resolve("hud.csv"),draws);Files.writeString(OUT.resolve("charge.csv"),chargeTrace);}if(vertexCycle)Files.writeString(OUT.resolve("vertex.csv"),chargeSamples);if(smooth)Files.writeString(OUT.resolve("frames.csv"),trajectory);Files.writeString(OUT.resolve("report.json"),new GsonBuilder().setPrettyPrinting().create().toJson(Map.of("hiddenFrames",checkedFrames,"textures",textures,"uploads",uploads,"passed",failure==null,"error",failure==null?"":failure.toString(),"rows",rows,"scope","Installed registry, live resource loading and rendered views; no native behavior or visual acceptance claim")));}
        catch(Exception e){throw new IllegalStateException(e);}
        if(failure!=null)com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.error("[CollectionBatch] FAILED",failure);
        else com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[CollectionBatch] PASS entries={}",rows.size());
        if(mc.level!=null){mc.level.disconnect();mc.disconnect();}
        mc.stop();
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!Boolean.getBoolean("destiny2mod.collectionBatchSmoke")||finished)return;
        var mc=Minecraft.getInstance();mc.options.pauseOnLostFocus=false;
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null)return;
        try{
            // This harness drives actions directly. No tick needs desktop input.
            if(mc.mouseHandler.isMouseGrabbed()){
                mc.mouseHandler.releaseMouse();
                throw new AssertionError("Collection test unexpectedly captured the mouse");
            }
            tick++;
            if(Boolean.getBoolean("destiny2mod.gearNativeProbe")){gearPass(mc);return;}
            if(!started){
                started=true;
                if(mc.screen!=null)mc.setScreen(null);
                try(var reader=Files.newBufferedReader(OUT.getParent().resolve("installed.json"))){
                    var data=JsonParser.parseReader(reader).getAsJsonObject();weapons=new ArrayList<>();for(var row:data.getAsJsonArray("weapons"))weapons.add("weapon_"+row.getAsJsonObject().get("inventory_hash").getAsLong());
                }
                if(weapons.size()!=44||CollectionCatalogue.ENTRIES.size()!=42)throw new AssertionError("Requested batch count differs");
                swords=ModRegistry.GENERATED_GUNS.entrySet().stream().filter(e->e.getValue().value() instanceof SourceSwordItem).map(Map.Entry::getKey).toList();
                if(swords.isEmpty())throw new AssertionError("No swords registered");
                if(Boolean.getBoolean("destiny2mod.collectionFocus")){
                    for(String id:List.of("weapon_2490460292","weapon_1731355324","weapon_1983149589")){
                        var gun=new ItemStack(ModRegistry.GENERATED_GUNS.get(id));
                        var stats=com.atlanticpho.destiny2mod.item.GunDataAccess.gunData(gun).orElseThrow().getNativePerkStats();
                        if(stats==null||stats.curves==null||stats.curves.isEmpty())throw new AssertionError("Missing native stat channels "+id);
                        for(var key:stats.curves.keySet())if(!Double.isFinite(stats.valueFor(gun,key,false)))defect("Nonfinite investment "+id+" "+key);
                        record("stat-channels",id,stats.curves.keySet().toString());
                    }
                }
                phase=20;
                if(TEXTURE_TEST){
                    phase=0;
                    try{record("collection-menu","sockets",com.atlanticpho.destiny2mod.client.gui.CollectionMenuProbe.check());}
                    catch(AssertionError e){defect(e.toString());}
                    weaponsOnly=Files.isRegularFile(OUT.resolve("weapons-only"));
                    ornaments=Files.readAllLines(OUT.getParent().resolve("ornaments.txt"));
                    weapons=new ArrayList<>(Files.readAllLines(Files.isRegularFile(OUT.resolve("fixtures.txt"))?OUT.resolve("fixtures.txt"):OUT.getParent().resolve("fixtures.txt")));
                    mc.options.setCameraType(CameraType.FIRST_PERSON);
                    sample("world");
                    smooth=Files.isRegularFile(OUT.resolve("smooth"));
                    repeatBowDraw=Files.isRegularFile(OUT.resolve("repeat-bow-draw"));
                    if(Files.isRegularFile(OUT.resolve("heat-start")))heatStartIndex=Integer.parseInt(Files.readString(OUT.resolve("heat-start")).trim());
                    if(Files.isRegularFile(OUT.resolve("material-pairs.txt")))materialCases.addAll(Files.readAllLines(OUT.resolve("material-pairs.txt")));
                    trackTransition=Files.isRegularFile(OUT.resolve("track-transition"));
                    if(Files.isRegularFile(OUT.resolve("require-hip-for.txt")))
                        requireHipFor=Set.copyOf(Files.readAllLines(OUT.resolve("require-hip-for.txt")));
                    if(Files.isRegularFile(OUT.resolve("sprint-only.txt")))
                        sprintOnly=new HashSet<>(Files.readAllLines(OUT.resolve("sprint-only.txt")));
                    if(Files.isRegularFile(OUT.resolve("views-only.txt")))
                        viewsOnly=new HashSet<>(Files.readAllLines(OUT.resolve("views-only.txt")));
                    perkFixture=Files.isRegularFile(OUT.resolve("perk-fixture"));
                    sideFlightProbe=Files.isRegularFile(OUT.resolve("side-view"));
                    focusedRelic=Files.isRegularFile(OUT.resolve("orb-focus"));
                    if(Files.isRegularFile(OUT.resolve("art-views.txt")))
                        for(String line:Files.readAllLines(OUT.resolve("art-views.txt"))){
                            var fields=line.split(" ");
                            artViews.put(fields[0],List.of(fields[1],fields[2],fields[3]));
                        }
                    exoticChecks=Files.isRegularFile(OUT.resolve("exotic-fields"));
                    if(exoticChecks&&Files.isRegularFile(OUT.resolve("equipment-only")))exoticTick=663;
                    if(Files.isRegularFile(OUT.resolve("projectile-pixels")))System.setProperty("destiny2mod.collectionProjectilePixels","true");
                    impactWall=Files.isRegularFile(OUT.resolve("impact-wall"));
                    prismFixture=Files.isRegularFile(OUT.resolve("prism"));
                    if(Files.isRegularFile(OUT.resolve("beam"))){
                        var targets=Files.readAllLines(OUT.resolve("beam"));
                        beamFixtures=new HashSet<>(targets.isEmpty()?weapons:targets);
                        beamTiming=Files.isRegularFile(OUT.resolve("timing"));
                        if(!beamTiming)System.setProperty("destiny2mod.collectionBeamPixels","true");
                    }
                    stall=Files.isRegularFile(OUT.resolve("stall"));
                    if(smooth){
                        phase=6;
                        if(Files.isRegularFile(OUT.resolve("limits.txt")))limits=Files.readAllLines(OUT.resolve("limits.txt"));
                    }
                }
                if(Boolean.getBoolean("destiny2mod.collectionFocus"))
                    weapons.retainAll(List.of("weapon_2490460292","weapon_1731355324","weapon_1983149589"));
                if(Boolean.getBoolean("destiny2mod.collectionOptics")){
                    phase=6;
                    weapons.removeIf(id->TimelessAPI.getGunDisplay(new ItemStack(ModRegistry.GENERATED_GUNS.get(id)))
                        .orElseThrow().getCrosshairs()==null);
                    if(weapons.isEmpty())throw new AssertionError("Missing optics fixtures");
                }else if(Boolean.getBoolean("destiny2mod.collectionRetest")){
                    phase=2;
                    weapons.removeIf(id->swords.contains(id)||com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(
                        new ItemStack(ModRegistry.GENERATED_GUNS.get(id)))!=1);
                    if(weapons.isEmpty())throw new AssertionError("Missing single-shot fixtures");
                }
                models=CollectionCatalogue.ENTRIES.values().stream().filter(e->!e.model().isEmpty()).toList();
                emotes=CollectionCatalogue.ENTRIES.values().stream().filter(e->e.kind().equals("emote")).toList();
                for(var e:CollectionCatalogue.ENTRIES.values()){
                    if(!ModRegistry.COLLECTION_ITEMS.containsKey(e.id()))throw new AssertionError("Collection item absent "+e.id());
                    if(e.kind().equals("emote")&&!com.atlanticpho.destiny2mod.mobility.EmoteDefinitions.requestable(e.action()))throw new AssertionError("Emote action absent "+e.id());
                    record("collection-registration",e.id(),"passed");
                }
                var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                    try{var p=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);p.setGameMode(GameType.CREATIVE);p.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.setInvulnerable(true);p.getInventory().clearContent();
                        if(TEXTURE_TEST){
                            try{for(var result:CollectionPerkProbe.run(p))record("perk-probe","server",result);}
                            catch(AssertionError e){defect(e.toString());}
                            p.serverLevel().setDayTime(Files.isRegularFile(OUT.resolve("night"))?18000:6000);
                            p.serverLevel().setWeatherParameters(6000,0,false,false);
                        }
                        for(int x=-5;x<=5;x++)for(int z=-34;z<=5;z++)p.serverLevel().setBlockAndUpdate(new net.minecraft.core.BlockPos(x,79,z),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
                        p.teleportTo(p.serverLevel(),0,80,3,180,0);serverReady=true;
                    }catch(Throwable e){serverFailure=e;}
                });waitUntil=tick+60;return;
            }
            if(serverFailure!=null){
                if(phase<10||phase>=20)throw new IllegalStateException(serverFailure);
                if(phase==10&&index==0)throw new IllegalStateException(serverFailure);
                defect(swords.get(phase==10?index-1:index)+" "+serverFailure);
                serverFailure=null;serverReady=true;if(phase!=10)index++;phase=10;waitUntil=tick+2;
            }
            if(!serverReady)return;
            if((phase<=10||phase==11)&&tick<waitUntil)return;
            if(phase>=20){if(worldTick>=swordDeadline&&tick>=waitUntil)special(mc);return;}
            if(phase>=10){if(worldTick>=swordDeadline)swordPhase(mc);return;}
            if(phase==-3){
                var candidate=models.getFirst();
                if(candidate.id().equals(CollectionCatalogue.selected(mc.player,candidate.kind())))
                    defect("Selection without possession");
                server(mc,p->{
                    if(candidate.id().equals(CollectionCatalogue.selected(p,candidate.kind())))
                        throw new AssertionError("Server accepted unowned equipment");
                    p.getInventory().setItem(0,new ItemStack(ModRegistry.COLLECTION_ITEMS.get(candidate.id())));
                    p.inventoryMenu.broadcastChanges();
                });
                phase=-4;waitUntil=tick+10;return;
            }
            if(phase==-4){
                var candidate=models.getFirst();
                net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                        new com.atlanticpho.destiny2mod.collection.CollectionEquipment.Select(candidate.id()));
                phase=-5;waitUntil=tick+20;return;
            }
            if(phase==-5){
                var candidate=models.getFirst();
                if(!candidate.id().equals(CollectionCatalogue.selected(mc.player,candidate.kind())))
                    defect("Owned selection did not round trip");
                else record("equipment-request",candidate.id(),"unowned rejected, owned synchronized");
                mc.setScreen(new CollectionPreviewScreen(mc.screen,candidate.kind()));
                phase=-6;waitUntil=tick+35;return;
            }
            if(phase==-6){
                capture(mc,"equipped_sparrow");finish(mc,null);return;
            }
            if(phase==9){
                capture(mc,"emote_menu");
                mc.setScreen(new CollectionPreviewScreen(mc.screen,"ship"));
                phase=-2;waitUntil=tick+35;return;
            }
            if(phase==-2){
                capture(mc,"equipment_menu");
                if(Files.isRegularFile(OUT.resolve("reconnect"))){
                    for(String kind:List.of("ghost","ship","sparrow")){
                        var previous=models.stream().filter(e->e.kind().equals(kind)).toList().getLast();
                        if(!previous.id().equals(CollectionCatalogue.selected(mc.player,kind)))defect("Lost on reconnect "+kind);
                        else record("reconnect",kind,previous.id());
                    }
                    net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                        new com.atlanticpho.destiny2mod.collection.CollectionEquipment.Select(models.getFirst().id()));
                    phase=-3;waitUntil=tick+15;return;
                }
                mc.setScreen(null);phase=2;return;
            }
            if(phase==7&&TEXTURE_TEST){
                if(index==ornaments.size()){finish(mc,null);return;}
                mc.setScreen(new com.atlanticpho.destiny2mod.client.gui.OrnamentProbe(ornaments.get(index)));
                phase=8;waitUntil=tick+10;return;
            }
            if(phase==8&&TEXTURE_TEST){
                if(mc.screen instanceof com.atlanticpho.destiny2mod.client.gui.OrnamentProbe probe&&probe.visibleFrames>=4){
                    var id="ornament_"+ornaments.get(index++);
                    textures.put(id,probe.evidence());
                    capture(mc,id);record("ornament-display",id,"passed");mc.setScreen(null);phase=7;
                }else if(tick>waitUntil+200)throw new AssertionError("No ornament "+ornaments.get(index));
                return;
            }
            if(phase==6){
                if(index==weapons.size()){
                    if(focusedRelic)focusedView(mc);
                    else if(exoticChecks&&!exoticDone)exoticView(mc);
                    else if(perkFixture)checkPerkVisuals(mc);
                    else if(Files.isRegularFile(OUT.resolve("mounted")))mountedView(mc);
                    else finish(mc,null);
                    return;
                }
                String id=weapons.get(index);
                if(swords.contains(id)){index++;return;}
                if(index>=heatStartIndex){
                    if(heatViewTick(mc,id)){index++;combatAge=0;}
                    return;
                }
                if(index<materialCases.size()){
                    if(materialTick(mc,id)){index++;combatAge=0;}
                    return;
                }
                if(index>0 && sprintOnly.contains(id)?sprintCheck(mc,id):combatTick(mc,id)){index++;combatAge=0;}
                return;
            }
            if(phase==0){
                if(index==weapons.size()){
                    if(weaponsOnly){finish(mc,null);return;}
                    index=0;phase=2;
                    if(TEXTURE_TEST&&ornaments.isEmpty()){
                        mc.setScreen(new com.atlanticpho.destiny2mod.client.gui.CharacterCollectionScreen(null));
                        phase=9;
                    }
                    server(mc,p->{p.getInventory().setItem(0,ItemStack.EMPTY);p.inventoryMenu.broadcastChanges();});
                    waitUntil=tick+20;return;
                }
                String id=weapons.get(index);var holder=ModRegistry.GENERATED_GUNS.getOrDefault(id, id.equals("mountaintop")?ModRegistry.MOUNTAINTOP_GUN:null);if(holder==null)throw new AssertionError("Weapon absent "+id);
                var stack=new ItemStack(holder);
                if(TEXTURE_TEST){
                    if(stack.getItem() instanceof SourceSwordItem sword){
                        sword.initializeStoredComponents(stack);
                        mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                        previousDraws=SourceSwordPose.heldDraws;
                    }else mc.options.setCameraType(CameraType.FIRST_PERSON);
                }
                if(TimelessAPI.getGunDisplay(stack).isEmpty())throw new AssertionError("Display absent "+id);
                mc.player.getInventory().selected=0;mc.player.getInventory().setItem(0,stack.copy());
                var uuid=mc.player.getUUID();serverReady=false;mc.getSingleplayerServer().execute(()->{
                    try{var p=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);p.getInventory().selected=0;p.getInventory().setItem(0,stack.copy());p.inventoryMenu.broadcastChanges();serverReady=true;}catch(Throwable e){serverFailure=e;}
                });phase=1;waitUntil=tick+(swords.contains(id)||!TEXTURE_TEST?35:12);
            }else if(phase==1){
                if(TEXTURE_TEST){
                    String key=weapons.get(index);
                    boolean ready=((List<?>)WeaponResourcePreparation.snapshotForTest().get("instances")).stream()
                        .anyMatch(row->row instanceof Map<?,?> m&&String.valueOf(m.get("gun")).endsWith(":"+key)&&Boolean.TRUE.equals(m.get("ready")));
                    if(swords.contains(key)){
                        mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                        ready=SourceSwordPose.heldDraws>previousDraws;
                        if(weaponsOnly||key.equals("weapon_3049715579")){
                            int age=tick-waitUntil;
                            float pitch=age<18?-30:age<36?18:0;
                            mc.player.setXRot(pitch);mc.player.xRotO=pitch;
                            if(age==15||age==32)capture(mc,key+"_pitch_"+age);
                            if(age<51)return;
                            record("sword-render",key,"held="+(SourceSwordPose.heldDraws-previousDraws)+" blade="+com.atlanticpho.destiny2mod.client.render.RenegadesEnergyRenderer.bladeDraws+" resolved="+com.atlanticpho.destiny2mod.client.render.RenegadesEnergyRenderer.resolvedStrips);
                        }
                    }
                    if(key.equals("weapon_1983149589")){
                        if(tick==waitUntil+23)capture(mc,"whisper_phase_a");
                        if(tick==waitUntil+41)capture(mc,"whisper_phase_b");
                        if(tick<waitUntil+58)return;
                    }
                    if(tick<waitUntil+12||(!ready&&tick<waitUntil+180))return;
                    if(!ready)defect("Transfer not ready "+key);
                    gunEvidence(mc,key);
                }
                uploads.put(weapons.get(index),WeaponResourcePreparation.snapshotForTest());
                if(!mc.player.getMainHandItem().is(ModRegistry.GENERATED_GUNS.getOrDefault(weapons.get(index),ModRegistry.MOUNTAINTOP_GUN).value()))defect("Weapon switch "+weapons.get(index));
                capture(mc,weapons.get(index));record("weapon-display",weapons.get(index),"passed");
                if(TEXTURE_TEST&&!swords.contains(weapons.get(index))&&weapons.get(index).startsWith("weapon_")){
                    recoil(mc,weapons.get(index));phase=-8;waitUntil=tick+5;return;
                }
                index++;phase=0;}
            else if(phase==-8){
                if(LocalPlayerRecoil.pendingAimCount()!=0&&tick<waitUntil+10)return;
                var p=mc.player;
                float delta=p.getXRot()-originalPitch,yaw=p.getYRot()-originalYaw;
                if(!Float.isFinite(delta+yaw+LocalPlayerRecoil.angularOffsetLength())||LocalPlayerRecoil.angularFailures!=recoilErrors)defect("Recoil frame "+weapons.get(index));
                record("recoil-frame",weapons.get(index),"pitch="+delta+" yaw="+yaw+" offset="+LocalPlayerRecoil.angularOffsetLength());
                p.setXRot(originalPitch);p.setYRot(originalYaw);p.xRotO=originalPitch;p.yRotO=originalYaw;
                index++;phase=0;
            }
            else if(phase==2){
                if(index==models.size()&&TEXTURE_TEST&&!ornaments.isEmpty()){index=0;phase=7;mc.setScreen(null);return;}
                if(index==models.size()){index=0;phase=4;if(mc.screen instanceof CollectionPreviewScreen)mc.setScreen(null);mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);return;}
                var entry=models.get(index);
                server(mc,p->{
                    var stack=new ItemStack(ModRegistry.COLLECTION_ITEMS.get(entry.id()));
                    p.getInventory().setItem(0,stack);
                    var hand=net.minecraft.world.InteractionHand.MAIN_HAND;
                    String before=CollectionCatalogue.selected(p,entry.kind());
                    p.setShiftKeyDown(true);
                    try{ stack.use(p.level(),p,hand); } finally{p.setShiftKeyDown(false);}
                    if(!before.equals(CollectionCatalogue.selected(p,entry.kind())))throw new AssertionError("Preview equipped "+entry.id());
                    stack.use(p.level(),p,hand);
                    if(!entry.id().equals(CollectionCatalogue.selected(p,entry.kind())))throw new AssertionError("Equip failed "+entry.id());
                    record("collection-use",entry.id(),"preview retained selection and equip succeeded");
                    if(entry.kind().equals("sparrow")){
                        if(com.atlanticpho.destiny2mod.mobility.MobilityService.current(p)==null){
                            var reason=com.atlanticpho.destiny2mod.mobility.MobilityService.summon(p);
                            if(!reason.isEmpty())defect("Sparrow summon "+reason);
                        }
                        var vehicle=com.atlanticpho.destiny2mod.mobility.MobilityService.current(p);
                        if(vehicle!=null&&entry.id().equals(vehicle.collectionId()))record("sparrow-equipped",entry.id(),"matched");
                        else defect("Sparrow selection "+entry.id());
                    }else{
                        com.atlanticpho.destiny2mod.mobility.MobilityService.clearVehicle(p);
                        if(entry.kind().equals("ghost")){
                            var ghost=com.atlanticpho.destiny2mod.ghost.GhostService.summon(p);
                            if(ghost!=null&&entry.id().equals(ghost.collectionId()))record("ghost-equipped",entry.id(),"matched");
                            else defect("Ghost selection "+entry.id());
                        }
                    }
                });
                mc.setScreen(new CollectionPreviewScreen(entry));phase=3;waitUntil=tick+12;
            }else if(phase==3){
                var model=models.get(index);
                if(!model.id().equals(CollectionCatalogue.selected(mc.player,model.kind())))defect("Client selection "+model.id());
                else record("collection-sync",model.id(),"matched");
                if(!(mc.screen instanceof CollectionPreviewScreen))defect("Lost preview "+model.id());
                if(!CollectionAssets.fullResolution(model.id())&&tick<waitUntil+140)return;
                if(!CollectionAssets.fullResolution(model.id()))defect("Incomplete collection texture transfer "+model.id());
                textureEvidence(mc,model.id());
                capture(mc,model.id());record("collection-display",models.get(index).id(),"passed");
                var screen=(CollectionPreviewScreen)mc.screen;
                paintIndex=0;
                screen.cycleShader();screen.applyShader();phase=-7;waitUntil=tick+6;
            }else if(phase==-7){
                var screen=(CollectionPreviewScreen)mc.screen;
                var model=models.get(index);
                String key=screen.selection();
                if(!key.equals(CollectionCatalogue.appearance(mc.player,model.kind()))&&tick<waitUntil+40)return;
                if(!key.equals(CollectionCatalogue.appearance(mc.player,model.kind())))defect("Shader sync "+key);
                var paint=CollectionAssets.model(model.id()).paint();
                if(!paint.containsKey(CollectionCatalogue.dye(key)))defect("No shader "+key);
                record("shader",model.id(),key);
                capture(mc,model.id()+"_dye"+paintIndex);
                if(++paintIndex<paint.size()){
                    screen.cycleShader();screen.applyShader();waitUntil=tick+5;return;
                }
                server(mc,p->{
                    if(!key.equals(CollectionCatalogue.appearance(p,model.kind())))throw new AssertionError("Server appearance "+key);
                    if(model.kind().equals("ghost")&&!key.equals(com.atlanticpho.destiny2mod.ghost.GhostService.current(p).collectionAppearance()))throw new AssertionError("Ghost dye");
                    if(model.kind().equals("sparrow")&&!key.equals(com.atlanticpho.destiny2mod.mobility.MobilityService.current(p).collectionAppearance()))throw new AssertionError("Sparrow dye");
                });
                index++;phase=2;
            }
            else if(phase==4){
                if(index==emotes.size()){
                    if(!Boolean.getBoolean("destiny2mod.collectionCombat")){finish(mc,null);return;}
                    Files.writeString(OUT.resolve("display.json"),new GsonBuilder().setPrettyPrinting().create().toJson(
                        Map.of("passed",defects.isEmpty(),"error",String.join(", ",defects),"hiddenFrames",checkedFrames,
                        "textures",textures,"uploads",uploads,"rows",rows)));
                    server(mc,p->{
                        com.atlanticpho.destiny2mod.mobility.EmoteService.cancel(p);
                        p.getInventory().setItem(0,ItemStack.EMPTY);p.inventoryMenu.broadcastChanges();
                        p.teleportTo(p.serverLevel(),0,80,3,180,-12);
                    });
                    mc.options.setCameraType(CameraType.FIRST_PERSON);
                    index=0;phase=6;waitUntil=tick+20;return;
                }
                var entry=emotes.get(index);var uuid=mc.player.getUUID();serverReady=false;mc.player.getInventory().setItem(0,ItemStack.EMPTY);
                mc.getSingleplayerServer().execute(()->{
                    try{var p=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);p.getInventory().setItem(0,ItemStack.EMPTY);p.getAbilities().flying=false;p.onUpdateAbilities();p.setOnGround(true);
                        for(var variant:GuardianClass.values())if(entry.englishName().startsWith(variant.getSerializedName().substring(0,1).toUpperCase(Locale.ROOT)+variant.getSerializedName().substring(1)+" "))
                            p.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUARDIAN_CLASS.get(),variant);
                        var stack=new ItemStack(ModRegistry.COLLECTION_ITEMS.get(entry.id()));
                        p.getInventory().setItem(0,stack);
                        stack.use(p.level(),p,net.minecraft.world.InteractionHand.MAIN_HAND);
                        expectedVariant=p.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUARDIAN_CLASS.get()).getSerializedName();
                        record("emote-variant",entry.id(),expectedVariant);
                        if(!com.atlanticpho.destiny2mod.mobility.EmoteService.active(p))throw new AssertionError("Emote did not start "+entry.id());serverReady=true;
                    }catch(Throwable e){serverFailure=e;}
                });phase=5;
                propBefore=com.atlanticpho.destiny2mod.client.mobility.ToastProps.propDraws;
                waitUntil=tick+(List.of(9,16,17).contains(entry.action())?55:12);
            }else{
                if(!EmoteClient.playing(mc.player,emotes.get(index).action(),expectedVariant)||EmoteClient.sample(mc.player,0)==null)defect("Missing client emote "+emotes.get(index).id());
                if(List.of(9,16,17).contains(emotes.get(index).action())){
                    var draws=com.atlanticpho.destiny2mod.client.mobility.ToastProps.propDraws-propBefore;
                    record("prop",emotes.get(index).id(),"draws="+draws);
                    if(draws<=0)defect("No prop draw "+emotes.get(index).id());
                }
                capture(mc,"emote_"+emotes.get(index).inventoryHash());record("emote-start",emotes.get(index).id(),"passed");index++;phase=4;}
        }catch(Throwable error){finish(mc,error);}
    }
}
