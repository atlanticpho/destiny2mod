package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.network.protocol.game.*;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import org.lwjgl.glfw.GLFW;

/** Normal paid super3/primary5 requests with same-frame original source receipts.
 * TP observer, scene references and refill are diagnostic setup only. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeHammerOfSolFullClientHarness {
    private static final boolean ENABLED=Boolean.getBoolean("destiny2mod.hammerOfSolFullHarness");
    private static final boolean CANCEL_AFTER_CHILDREN=ENABLED&&Boolean.getBoolean("destiny2mod.hammerOfSolCancelAfterChildren");
    private static boolean cancelAfterChildren(){return CANCEL_AFTER_CHILDREN&&scenario.equals("cancel");}
    private static JsonObject cancelChildrenBeforeEnd,cancelChildrenAfterEnd;private static long cancelRequestClientOrdinal=-1;
    private static final long HASH=HammerOfSolLifecyclePacket.INVENTORY_HASH;
    private static final CameraType OWNER_CAMERA=CameraType.valueOf(System.getProperty("destiny2mod.hammerOfSolOwnerCamera","FIRST_PERSON"));
    private static final int MIN_SURFACE_WIDTH=640,MIN_SURFACE_HEIGHT=360;
    private record Surface(int targetWidth,int targetHeight,int viewWidth,int viewHeight,
            int framebufferWidth,int framebufferHeight,int windowWidth,int windowHeight,boolean iconified){
        boolean valid(){return !iconified&&framebufferWidth>=MIN_SURFACE_WIDTH&&framebufferHeight>=MIN_SURFACE_HEIGHT
            &&targetWidth==framebufferWidth&&targetHeight==framebufferHeight&&viewWidth==framebufferWidth&&viewHeight==framebufferHeight
            &&windowWidth==framebufferWidth&&windowHeight==framebufferHeight;}
    }
    private static final String[] CASES=ENABLED?cases():new String[]{"side"};
    private static String[] cases(){String value=System.getProperty("destiny2mod.solarGrenadeDiagnosticCase","suite");
        return switch(value){case "suite"->new String[]{"ground","enemy","far","long","fragment_enemy","cover","cancel"};
            case "fragments"->new String[]{"far","long","fragment_enemy","cover","cancel"};
            case "ground","enemy","side","far","owner","long","fragment_enemy","cover","cancel"->new String[]{value};default->throw new IllegalArgumentException("Unknown Hammer of Sol case "+value);};}
    private static final int OWNER_PRIMARY_COUNT=ownerPrimaryCount();
    private static int ownerPrimaryCount(){if(!ENABLED)return 1;int count=Integer.getInteger("destiny2mod.hammerOfSolPrimaryCount",1);
        if(count<1||count>3||count>1&&(CASES.length!=1||!CASES[0].equals("owner")))throw new IllegalArgumentException("Repeated Hammer of Sol primary is an owner-only 2|3 development option");return count;}
    private static int index;private static String scenario=CASES[0];private static Path output;
    private static int primaryRequests;
    private static final Map<Integer,Integer> REPEAT_ARM_FRAMES=new TreeMap<>(),REPEAT_CARRIER_FRAMES=new TreeMap<>();
    private static final Map<Integer,JsonObject> REPEAT_HELD=new TreeMap<>();
    private static boolean repeatedOwner(){return scenario.equals("owner")&&OWNER_PRIMARY_COUNT>1;}
    private static long ticks,begin=-1,ready=-1,requested=-1,cast=-1,start=-1,lastTick=-1,lastReceipt=-1,quiet=-1,lastActualDraw=-1,lastHeldPoseFrame=-1;
    private static NativeSolarGrenadeOwner.Identity identity;
    private static int chargeAfter,stableFrames,castArmFrames,attackArmFrames,heldFrames,cpuBirths,particleRasterFrames,carrierFrames,sourceCarrierFrames;
    private static boolean configured,primary,cancelRequested,checkSent,checkAck,done,respawnRequested,lateHeldCaptured;
    private static ArmorStand observer;private static Vec3 observerEye;private static String cameraStage="prepaid_TP";
    private static Surface stableSurface;private static long lastRestoreTick=Long.MIN_VALUE;private static int surfaceRestorations;
    private static long capturedImageFrame=-1;private static String capturedImageName;
    private static int ownerThirdPersonFrames,ownerFirstPersonDuringSuper;
    private static final List<java.util.concurrent.CompletableFuture<Void>> PNG_WRITES=new ArrayList<>();
    private static final Set<String> PACKET_KEYS=new LinkedHashSet<>(),PICTURED=new TreeSet<>(),MATERIALS=new TreeSet<>();
    private static final Set<Integer> OBSERVED=new TreeSet<>(),CHILD_OBSERVED=new TreeSet<>(),CHILD_PHASES=new TreeSet<>();
    private static final List<JsonObject> FRAGMENT_EVIDENCE=new ArrayList<>();
    private static final Map<String,JsonObject> FRAGMENT_STAGE_IMAGES=new LinkedHashMap<>();
    private static final Map<Integer,Vec3> FRAGMENT_FIRST_RENDERED_POSITIONS=new HashMap<>();
    private static Vec3 lastActualChildCentre;
    private static final Map<Integer,HammerOfSolLifecyclePacket> RELEASES=new TreeMap<>();
    private static final List<JsonObject> ARM_EVIDENCE=new ArrayList<>(),HELD_EVIDENCE=new ArrayList<>(),CARRIER_EVIDENCE=new ArrayList<>();
    private static final Map<String,JsonObject> SOURCE_CHOICES=new LinkedHashMap<>();
    private static final Set<String> CPU_TAGS=new TreeSet<>(),GPU_TAGS=new TreeSet<>(),RASTER_TAGS=new TreeSet<>(),SOURCE_PHASES=new TreeSet<>();
    private static final Map<String,JsonObject> EXPECTED_SOURCES=new LinkedHashMap<>();
    @SubscribeEvent public static void chat(ClientChatReceivedEvent.System e){if(!ENABLED||done)return;var mc=Minecraft.getInstance();if(mc.level==null)return;String text=e.getMessage().getString();
        if(text.equals("[HammerOfSolFixture] READY "+scenario)){ready=ticks;journal("actual_fixture_ready",null);}
        if(text.startsWith("[HammerOfSolFixture] PAID ")){var a=text.split(" ");cast=Long.parseLong(a[2]);start=Long.parseLong(a[3]);chargeAfter=Integer.parseInt(a[4]);
            identity=new NativeSolarGrenadeOwner.Identity(mc.player.getId(),cast);journal("actual_normal_kernel_paid_super7200",null);}
        if(text.equals("[HammerOfSolFixture] CHECK "+cast+" PASS"))checkAck=true;
    }
    private static List<HammerOfSolLifecyclePacket> packets(){return identity==null?List.of():NativeHammerOfSolPresentation.diagnosticPackets(identity);}
    private static HammerOfSolLifecyclePacket phase(int n){return packets().stream().filter(p->p.phase()==n).findFirst().orElse(null);}
    private static boolean live(){return identity!=null&&NativeHammerOfSolPresentation.diagnosticCasts().stream().anyMatch(c->c.id.equals(identity));}
    private static void collectPackets(){for(var p:packets()){
        if(p.ownerId()!=identity.owner()||p.castIdentity()!=cast)fail("foreign Hammer of Sol lifecycle identity");
        if(p.phase()==HammerOfSolLifecyclePacket.RELEASE)RELEASES.putIfAbsent(p.projectileId(),p);
        if(PACKET_KEYS.add(p.phase()+"/"+p.ordinal())){var evidence=new JsonObject();evidence.add("actual_packet",new Gson().toJsonTree(p));journal("actual_lifecycle_packet",evidence);}
    }}
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){if(!ENABLED||done)return;var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null)return;
        long now=++ticks;lastTick=mc.level.getGameTime();if(begin<0)begin=now;
        if(output==null)output=mc.gameDirectory.toPath().resolve("hammer-of-sol-development-diagnostic").resolve(System.getProperty("destiny2mod.solarGrenadeDiagnosticLabel","run1")).resolve(scenario);
        if(now-begin>1500)fail("actual paid flow watchdog");
        if(mc.player.isDeadOrDying()){if(!respawnRequested){respawnRequested=true;mc.player.connection.send(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.PERFORM_RESPAWN));journal("actual_respawn_requested_before_fixture",null);}return;}
        if(!configured){configured=true;mc.setScreen(null);mc.options.hideGui=true;mc.player.connection.sendCommand("d2hammersolfull "+scenario);return;}
        if(ready<0)return;
        if(requested<0&&now-ready>=40&&stableFrames>=120&&stableSurface!=null&&stableSurface.valid()&&surface().equals(stableSurface)){
            aim();requested=now;NetworkHandler.sendToServer(new AbilityRequestPacket(3));journal("actual_normal_paid_super3_C2S",null);return;}
        if(cast<=0)return;collectPackets();
        var held=phase(HammerOfSolLifecyclePacket.HELD);var end=phase(HammerOfSolLifecyclePacket.END);
        if(held!=null&&phase(HammerOfSolLifecyclePacket.CAST_END)!=null&&!primary&&!cancelRequested&&heldFrames>0&&(!repeatedOwner()||REPEAT_HELD.containsKey(0))&&actualServerTick()-held.serverTick()>=20){
            if(scenario.equals("cancel")&&!cancelAfterChildren()){cancelRequested=true;NetworkHandler.sendToServer(new AbilityRequestPacket(3));journal("actual_normal_owner_cancel3_C2S",null);}
            else{primary=true;if(repeatedOwner())primaryRequests=1;aim();NetworkHandler.sendToServer(new AbilityRequestPacket(5));journal("actual_normal_budget_paid_primary5_C2S",null);}
        }
        requestNextOwnerPrimary();
        if(cancelAfterChildren()&&primary&&!cancelRequested&&cancelChildrenBeforeEnd!=null&&cancelChildrenAlive()&&phase(HammerOfSolLifecyclePacket.END)==null){
            var actualSuper=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(mc.player);
            if(actualSuper!=null&&actualSuper.inventoryHash()==HASH&&actualSuper.castId()==cast){cancelRequested=true;cancelRequestClientOrdinal=ticks;
                NetworkHandler.sendToServer(new AbilityRequestPacket(3));journal("actual_normal_slot3_END_after_four_live_children_C2S",cancelChildrenBeforeEnd);}
        }
        for(var row:RELEASES.entrySet()){var entity=mc.level.getEntity(row.getKey());
            if(entity instanceof GuardianSkillProjectileEntity g&&g.inventoryHash()==HASH&&g.birthGameTime()>=start)OBSERVED.add(g.getId());
        }
        sampleFragmentEntities(false);
        boolean carriersGone=NativeHammerOfSolFragmentsClient.diagnosticPackets(identity).stream().filter(p->p.phase()==HammerOfSolFragmentPacket.BORN).noneMatch(p->mc.level.getEntity(p.entityId())instanceof com.atlanticpho.destiny2mod.entity.NativeHammerOfSolFragmentEntity)&&RELEASES.keySet().stream().noneMatch(id->mc.level.getEntity(id)instanceof GuardianSkillProjectileEntity);
        if(end!=null&&!live()&&carriersGone){
            if(quiet<0){quiet=now;capture("actual_source_scope_retired");journal("actual_source_scope_retired",null);}
            if(now-quiet>=20){
                if(lastActualDraw>quiet)fail("original source draws continued through quiet20");
                requireFlow();if(!checkSent){checkSent=true;mc.player.connection.sendCommand("d2hammersolfull check");return;}
                if(!checkAck)return;capture("quiet20");finishImages();journal("DEVELOPMENT_FLOW_CAPTURED_NOT_VISUAL_ACCEPTANCE",null);
                if(index+1==CASES.length){done=true;mc.options.hideGui=false;mc.setCameraEntity(mc.player);mc.stop();}else next(now);
            }
        }
    }
    private static boolean previousOwnerAttackFinished(){
        if(primaryRequests==0)return true;
        var previous=packets().stream().filter(p->p.phase()==HammerOfSolLifecyclePacket.ATTACK&&p.ordinal()==primaryRequests-1).findFirst().orElse(null);
        if(previous==null)return false;
        var profile=Objects.requireNonNull(NativeRoamingSupers.profile(HASH));var action=Objects.requireNonNull(NativeSequenceAnimations.action(181));
        var mc=Minecraft.getInstance();return actualServerTick()>=previous.serverTick()+Math.max(profile.primaryCooldown(),action.duration())
            &&!(GuardianActionClient.actionKind(mc.player)==181&&GuardianActionClient.actionInstance(mc.player)==previous.actionIdentity());
    }
    private static void requestNextOwnerPrimary(){
        if(!repeatedOwner()||!primary||primaryRequests>=OWNER_PRIMARY_COUNT||phase(HammerOfSolLifecyclePacket.END)!=null)return;
        var acceptedAttacks=packets().stream().filter(p->p.phase()==HammerOfSolLifecyclePacket.ATTACK).toList();
        if(acceptedAttacks.size()!=primaryRequests)return; // Never retry an unacknowledged C2S and risk a second budget spend.
        var previous=acceptedAttacks.stream().filter(p->p.ordinal()==primaryRequests-1).findFirst().orElse(null);
        if(previous==null||REPEAT_ARM_FRAMES.getOrDefault(previous.ordinal(),0)==0||REPEAT_CARRIER_FRAMES.getOrDefault(previous.ordinal(),0)==0)return;
        var profile=Objects.requireNonNull(NativeRoamingSupers.profile(HASH));var action=Objects.requireNonNull(NativeSequenceAnimations.action(181));
        var mc=Minecraft.getInstance();
        if(actualServerTick()<previous.serverTick()+Math.max(profile.primaryCooldown(),action.duration()))return;
        if(GuardianActionClient.actionKind(mc.player)==181&&GuardianActionClient.actionInstance(mc.player)==previous.actionIdentity())return;
        if(!REPEAT_HELD.containsKey(primaryRequests))return;
        var evidence=new JsonObject();evidence.addProperty("requested_ordinal",primaryRequests);evidence.addProperty("previous_actual_action_identity",previous.actionIdentity());
        evidence.addProperty("previous_actual_server_attack_tick",previous.serverTick());evidence.addProperty("actual_now_server_tick",actualServerTick());
        evidence.addProperty("original_attack_duration_ticks",action.duration());evidence.addProperty("MC_primary_cooldown_ticks",profile.primaryCooldown());
        primaryRequests++;aim();NetworkHandler.sendToServer(new AbilityRequestPacket(5));journal("actual_next_normal_budget_paid_primary5_C2S",evidence);
    }
    private static void aim(){var mc=Minecraft.getInstance();float pitch=scenario.equals("ground")||scenario.equals("fragment_enemy")?35:scenario.equals("long")?-10:0;
        mc.player.setYRot(0);mc.player.setXRot(pitch);mc.player.connection.send(new ServerboundMovePlayerPacket.Rot(0,pitch,mc.player.onGround()));}
    @SubscribeEvent public static void pre(RenderFrameEvent.Pre e){if(!ENABLED||done)return;var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null||ready<0)return;
        if(requested<0)ensureDiagnosticSurface();
        if(scenario.equals("owner")){
            mc.setCameraEntity(mc.player);if(requested<0)mc.options.setCameraType(OWNER_CAMERA);
            cameraStage=requested<0?"prepaid_actual_owner_"+OWNER_CAMERA:"normal_actual_owner_camera_unmodified";return;
        }
        Vec3 look=mc.player.position().add(0,1,0),eye=mc.player.position().add(-3.5,1.8,2.5);String stage=requested<0?"prepaid_TP":"paid_owner_TP";
        var contact=phase(HammerOfSolLifecyclePacket.CONTACT);
        if(contact!=null&&actualServerTick()-contact.serverTick()<=30){look=contact.position().add(0,.45,0);eye=look.add(-4,1.5,-3);stage="actual_contact_side";}
        else if(!RELEASES.isEmpty())for(var release:RELEASES.values())if(mc.level.getEntity(release.projectileId())instanceof GuardianSkillProjectileEntity g){
            look=g.getPosition(mc.getTimer().getGameTimeDeltaPartialTick(false));eye=look.add(-3,.6,0);stage="actual_carrier_side";break;
        }
        // Diagnostic observer only: follow actual tracked child positions,
        // and retain that last real centre for the actual removal frame.
        boolean heldWitnessDue=start>0&&actualServerTick()-start>=80&&!lateHeldCaptured;
        var childPoints=new ArrayList<Vec3>();if(identity!=null&&!heldWitnessDue)for(var born:NativeHammerOfSolFragmentsClient.diagnosticPackets(identity))
            if(born.phase()==HammerOfSolFragmentPacket.BORN&&mc.level.getEntity(born.entityId())instanceof com.atlanticpho.destiny2mod.entity.NativeHammerOfSolFragmentEntity child
                    &&child.castIdentity()==cast&&child.ownerId()==identity.owner())childPoints.add(child.getPosition(mc.getTimer().getGameTimeDeltaPartialTick(false)));
        if(!childPoints.isEmpty()){Vec3 sum=Vec3.ZERO;for(var point:childPoints)sum=sum.add(point);lastActualChildCentre=sum.scale(1./childPoints.size());look=lastActualChildCentre.add(0,.3,0);eye=look.add(-5,2.5,-5);stage="actual_child_group_side";}
        else if(lastActualChildCentre!=null&&!heldWitnessDue){look=lastActualChildCentre.add(0,.3,0);eye=look.add(-5,2.5,-5);stage="actual_last_child_centre_after_removal";}
        positionObserver(eye,look);cameraStage=stage;mc.setCameraEntity(observer);mc.options.setCameraType(CameraType.FIRST_PERSON);
    }
    private static void positionObserver(Vec3 eye,Vec3 look){var mc=Minecraft.getInstance();if(observer==null)observer=new ArmorStand(mc.level,eye.x,eye.y,eye.z);
        observerEye=eye;var d=look.subtract(eye);float yaw=(float)Math.toDegrees(Math.atan2(-d.x,d.z)),pitch=(float)Math.toDegrees(Math.atan2(-d.y,d.horizontalDistance()));
        observer.setPos(eye.x,eye.y-observer.getEyeHeight(),eye.z);observer.setYRot(yaw);observer.yRotO=yaw;observer.setYHeadRot(yaw);observer.yHeadRotO=yaw;
        observer.setXRot(pitch);observer.xRotO=pitch;observer.setOldPosAndRot();
    }
    @SubscribeEvent public static void post(RenderFrameEvent.Post event){if(!ENABLED||done||output==null)return;var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null)return;
        if(requested<0){
            var actual=surface();boolean stable=actual.valid()&&(scenario.equals("owner")
                ?mc.getCameraEntity()==mc.player&&mc.options.getCameraType()==OWNER_CAMERA
                :observer!=null&&mc.getCameraEntity()==observer&&mc.options.getCameraType().isFirstPerson()
                &&mc.gameRenderer.getMainCamera().getPosition().distanceToSqr(observerEye)<1e-8);
            if(stable){if(!actual.equals(stableSurface))stableFrames=0;stableSurface=actual;stableFrames++;}
            else{stableFrames=0;stableSurface=null;}
        }
        if(cast<=0)return;collectPackets();observeExpectedSources();sampleCastArm();sampleAttackArm();
        if(scenario.equals("owner")&&phase(HammerOfSolLifecyclePacket.HELD)!=null&&com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.active(mc.player)){
            if(mc.options.getCameraType().isFirstPerson())ownerFirstPersonDuringSuper++;else ownerThirdPersonFrames++;
        }
        for(var r:NativeSolarMcRenderer.particleReceipts())if(r.cast().equals(identity)){
            // Totals are diagnostics only. They do not substitute actual pixels or source stages.
            if(r.frameSerial()>lastReceipt){cpuBirths+=r.cpuBirths();if(r.rasterDraws()>0){particleRasterFrames++;lastActualDraw=ticks;}}
            boolean changed=CPU_TAGS.addAll(r.cpuTags());changed|=GPU_TAGS.addAll(r.gpuTags());changed|=RASTER_TAGS.addAll(r.rasterTags());
            if(changed){var evidence=new JsonObject();evidence.add("actual_same_cast_particle_receipt",new Gson().toJsonTree(r));journal("actual_source_stage_tags_first_seen",evidence);}
        }
        var receipt=NativeSolarFrameReceipt.latest();if(receipt==null||receipt.serial()==lastReceipt)return;lastReceipt=receipt.serial();
        var actualMaterials=new TreeSet<String>();for(var d:receipt.submissions())if(d.stage().equals("Raster")&&d.commands()>0){actualMaterials.add(d.material());MATERIALS.add(d.material());}
        sampleHeld(receipt,actualMaterials);sampleCarrier(receipt,actualMaterials);sampleFragmentEntities(true);observeCancelChildrenFrame(receipt);
        var contact=phase(HammerOfSolLifecyclePacket.CONTACT);
        if(contact!=null&&PICTURED.add("actual_contact")){String name=capture("actual_contact");var row=new JsonObject();row.addProperty("actual_frame_png",name);row.add("actual_contact_packet",new Gson().toJsonTree(contact));
            row.add("actual_frame_source_submissions",new Gson().toJsonTree(receipt.submissions()));journal("actual_contact_same_frame_png",row);}
        if(repeatedOwner())for(var release:RELEASES.values()){
            var ownContact=packets().stream().filter(p->p.phase()==HammerOfSolLifecyclePacket.CONTACT&&p.ordinal()==release.ordinal()&&p.projectileId()==release.projectileId()&&p.actionIdentity()==release.actionIdentity()).findFirst().orElse(null);
            if(ownContact!=null&&ownContact.serverTick()<=actualServerTick()+1e-8&&PICTURED.add("actual_contact_ordinal_"+release.ordinal())){
                var row=new JsonObject();row.addProperty("ordinal",release.ordinal());row.addProperty("actual_contact_age_ticks",actualServerTick()-ownContact.serverTick());
                row.add("actual_own_contact_packet",new Gson().toJsonTree(ownContact));row.addProperty("actual_frame_png",capture("actual_owner_primary_"+release.ordinal()+"_contact"));journal("actual_owner_primary_contact_same_frame_png",row);
            }
        }
        var held=phase(HammerOfSolLifecyclePacket.HELD);
        if(held!=null&&!lateHeldCaptured&&phase(HammerOfSolLifecyclePacket.END)==null&&actualServerTick()-held.serverTick()>=80
                &&lastHeldPoseFrame==GuardianPoseSockets.frame()){lateHeldCaptured=true;capture("actual_sustained_held_80ticks");journal("actual_sustained_paid_super",null);}
    }
    private static void sampleCastArm(){var mc=Minecraft.getInstance();var p=mc.player;float partial=mc.getTimer().getGameTimeDeltaPartialTick(false);
        if(GuardianActionClient.actionKind(p)!=86||GuardianActionClient.actionInstance(p)!=cast)return;
        var entry=NativeSuperAnimations.action(86);var motion=GuardianActionClient.motionFrame(p,partial);float age=GuardianActionClient.actionTime(p,partial);
        if(entry==null||entry.inventoryHash()!=HASH||age<0||age>=entry.duration()||motion==null||motion.definition().action()!=86||!motion.sample().active()||motion.sample().weight()<=0)return;
        var hand=GuardianPoseSockets.current(p,GuardianPoseSockets.View.THIRD_PERSON,GuardianPoseSockets.Socket.RIGHT_HAND);
        if(hand.isEmpty()||hand.get().frame()!=GuardianPoseSockets.frame())return;
        var arm=GuardianActionClient.castJoint(p,"rightArm",partial);if(arm==null||!arm.isFinite())return;
        castArmFrames++;if(castArmFrames>4)return;
        var row=new JsonObject();row.addProperty("actual_action_kind",86);row.addProperty("actual_action_instance",cast);row.addProperty("actual_action_time_ticks",age);
        row.addProperty("actual_clip",motion.definition().clip());row.addProperty("actual_clip_time",motion.sample().time());row.addProperty("actual_clip_weight",motion.sample().weight());
        row.addProperty("actual_right_arm",arm.toString());row.addProperty("actual_socket_frame",hand.get().frame());row.addProperty("actual_socket_world",hand.get().worldPosition().toString());
        if(castArmFrames==1)row.addProperty("actual_frame_png",capture("actual_cast86_arm"));ARM_EVIDENCE.add(row);journal("actual_cast86_current_TP_hand_and_motion",row);
    }
    private static void sampleHeld(NativeSolarFrameReceipt.Frame receipt,Set<String> materials){var mc=Minecraft.getInstance();var hand=GuardianPoseSockets.current(mc.player,GuardianPoseSockets.View.THIRD_PERSON,GuardianPoseSockets.Socket.RIGHT_HAND);
        if(hand.isEmpty()||hand.get().frame()!=GuardianPoseSockets.frame())return;
        var draws=NativeSkillHeldSourceCapture.diagnosticDraws().stream().filter(d->d.model().equals("80C34226")&&d.submittedPasses()>0
            &&d.held().ownerId()==identity.owner()&&d.held().inventoryHash()==HASH&&d.held().cast()==cast&&d.held().view()==NativeSkillMeshAssets.View.TP
            &&d.held().level()==mc.level&&d.held().frame()==hand.get().frame()).toList();
        if(draws.stream().noneMatch(d->!d.transparent())||draws.stream().noneMatch(NativeSkillHeldSourceCapture.Draw::transparent)
                ||!materials.containsAll(Set.of("80C3421E","80C3421A","80C34220")))return;
        heldFrames++;lastHeldPoseFrame=hand.get().frame();lastActualDraw=ticks;
        if(repeatedOwner()){if(primaryRequests>=OWNER_PRIMARY_COUNT||!previousOwnerAttackFinished()||GuardianActionClient.actionKind(mc.player)==181||REPEAT_HELD.containsKey(primaryRequests))return;}
        else if(HELD_EVIDENCE.size()>=4)return;
        var row=new JsonObject();row.addProperty("actual_pose_frame",hand.get().frame());row.addProperty("actual_receipt_frame",receipt.serial());
        row.addProperty("actual_socket_world",hand.get().worldPosition().toString());row.addProperty("actual_view","TP");row.addProperty("model","80C34226");
        row.add("actual_same_frame_materials",new Gson().toJsonTree(materials));var actual=new JsonArray();
        for(var d:draws){var h=d.held();var v=new JsonObject();v.addProperty("cast",h.cast());v.addProperty("action",h.actionKind());v.addProperty("pose_frame",h.frame());
            v.addProperty("source_time",h.sourceTime());v.addProperty("transparent",d.transparent());v.addProperty("submitted_passes",d.submittedPasses());
            v.add("actual_held_to_world_relative",new Gson().toJsonTree(h.heldLocalBlocksToWorldRelative().get(new float[16])));actual.add(v);}
        row.add("actual_held_draws",actual);
        if(repeatedOwner()){row.addProperty("before_requested_ordinal",primaryRequests);row.addProperty("actual_frame_png",capture("actual_owner_primary_"+primaryRequests+"_C34226_held_before_C2S"));REPEAT_HELD.put(primaryRequests,row.deepCopy());}
        else if(HELD_EVIDENCE.isEmpty())row.addProperty("actual_frame_png",capture("actual_C34226_held_opaque_and_transparent"));
        HELD_EVIDENCE.add(row);journal("actual_original_held_same_cast_same_frame",row);
    }
    private static void sampleAttackArm(){var mc=Minecraft.getInstance();var p=mc.player;float partial=mc.getTimer().getGameTimeDeltaPartialTick(false);
        var attack=repeatedOwner()?packets().stream().filter(row->row.phase()==HammerOfSolLifecyclePacket.ATTACK&&row.actionIdentity()==GuardianActionClient.actionInstance(p)).findFirst().orElse(null):phase(HammerOfSolLifecyclePacket.ATTACK);if(attack==null||attack.actionIdentity()<=0||GuardianActionClient.actionKind(p)!=181
                ||GuardianActionClient.actionInstance(p)!=attack.actionIdentity())return;
        var action=NativeSequenceAnimations.action(181);var motion=GuardianActionClient.motionFrame(p,partial);float age=GuardianActionClient.actionTime(p,partial);
        if(action==null||age<0||age>=action.duration()||motion==null||motion.definition().action()!=181
                ||!motion.sample().active()||motion.sample().weight()<=0)return;
        var hand=GuardianPoseSockets.current(p,GuardianPoseSockets.View.THIRD_PERSON,GuardianPoseSockets.Socket.RIGHT_HAND);
        if(hand.isEmpty()||hand.get().frame()!=GuardianPoseSockets.frame())return;
        attackArmFrames++;int ordinalFrames=repeatedOwner()?REPEAT_ARM_FRAMES.merge(attack.ordinal(),1,Integer::sum):attackArmFrames;if(ordinalFrames>4)return;
        var row=new JsonObject();row.addProperty("actual_action_kind",181);row.addProperty("actual_action_identity",attack.actionIdentity());row.addProperty("super_cast",cast);
        row.addProperty("ordinal",attack.ordinal());row.addProperty("actual_action_time_ticks",age);row.addProperty("actual_clip",motion.definition().clip());
        row.addProperty("actual_clip_time",motion.sample().time());row.addProperty("actual_hand_frame",hand.get().frame());row.addProperty("actual_hand_world",hand.get().worldPosition().toString());
        if(ordinalFrames==1)row.addProperty("actual_frame_png",capture(repeatedOwner()?"actual_owner_primary_"+attack.ordinal()+"_A8AE_attack181_hand":"actual_A8AE_attack181_hand"));ARM_EVIDENCE.add(row);journal("actual_independent_attack181_current_hand",row);
    }
    private static void sampleCarrier(NativeSolarFrameReceipt.Frame receipt,Set<String> materials){var mc=Minecraft.getInstance();
        for(var release:RELEASES.values())if(mc.level.getEntity(release.projectileId())instanceof GuardianSkillProjectileEntity g&&g.inventoryHash()==HASH){
            OBSERVED.add(g.getId());carrierFrames++;
            var draws=NativeHammerOfSolRigidRenderer.diagnosticDraws(cast).stream().filter(d->d.frame()==GuardianPoseSockets.frame()
                &&d.cast()==cast&&d.ordinal()==release.ordinal()&&d.projectileId()==release.projectileId()&&d.actionIdentity()==release.actionIdentity()
                &&d.model().equals("80C34258")&&d.submittedPasses()>0&&!d.nearCameraSkipped()).toList();
            boolean actualBoth=draws.stream().anyMatch(d->!d.transparent())&&draws.stream().anyMatch(NativeHammerOfSolRigidRenderer.Draw::transparent);
            if(actualBoth){sourceCarrierFrames++;lastActualDraw=ticks;if(repeatedOwner())REPEAT_CARRIER_FRAMES.merge(release.ordinal(),1,Integer::sum);}
            boolean firstOriginal=actualBoth&&CARRIER_EVIDENCE.stream().noneMatch(r->(!repeatedOwner()||r.get("ordinal").getAsInt()==release.ordinal())&&r.get("actual_source_C34258_opaque_transparent_same_frame").getAsBoolean());
            if(repeatedOwner()){if(CARRIER_EVIDENCE.stream().filter(r->r.get("ordinal").getAsInt()==release.ordinal()).count()>=3&&!firstOriginal)continue;}
            else if(CARRIER_EVIDENCE.size()>=6&&!firstOriginal)return;
            var row=new JsonObject();row.addProperty("actual_projectile",g.getId());row.addProperty("ordinal",release.ordinal());row.addProperty("actual_client_entity_age",g.tickCount);
            row.addProperty("actual_interpolated_position",g.getPosition(mc.getTimer().getGameTimeDeltaPartialTick(false)).toString());row.addProperty("actual_velocity",g.getDeltaMovement().toString());
            row.addProperty("actual_synced_cast_identity",g.castIdentity());row.addProperty("actual_inventory_hash",g.inventoryHash());
            row.addProperty("actual_client_owner_id",g.getOwner()==null?-1:g.getOwner().getId());
            row.addProperty("actual_pose_frame",GuardianPoseSockets.frame());row.addProperty("actual_receipt_frame",receipt.serial());row.addProperty("original_flight_draw_not_inferred_from_held_C34226",true);
            row.addProperty("actual_source_C34258_opaque_transparent_same_frame",actualBoth);row.add("actual_source_C34258_draws",new Gson().toJsonTree(draws));
            row.add("actual_frame_materials",new Gson().toJsonTree(materials));row.addProperty("actual_frame_png",capture("actual_live_carrier_"+g.getId()+"_"+carrierFrames));
            CARRIER_EVIDENCE.add(row);journal("actual_real_carrier_and_separate_original_source_draw",row);
        }
    }
    private static void sampleFragmentEntities(boolean rendered){if(identity==null)return;var mc=Minecraft.getInstance();var observed=new JsonArray();
        var packets=NativeHammerOfSolFragmentsClient.diagnosticPackets(identity);var births=packets.stream().filter(p->p.phase()==HammerOfSolFragmentPacket.BORN).toList();
        boolean actualProgress=false,actualStoppedContact=false;
        for(var p:births)if(mc.level.getEntity(p.entityId())instanceof com.atlanticpho.destiny2mod.entity.NativeHammerOfSolFragmentEntity f){
            if(f.castIdentity()!=cast||f.ownerId()!=identity.owner()||f.parentProjectile()!=p.parentProjectile()||f.fragmentOrdinal()!=p.fragmentOrdinal()||f.selectedWork()!=p.selectedWork())fail("actual tracked child identity/source work mismatch");CHILD_OBSERVED.add(f.getId());
            Vec3 point=f.getPosition(mc.getTimer().getGameTimeDeltaPartialTick(false));
            var row=new JsonObject();row.addProperty("child",f.getId());row.addProperty("actual_client_entity_age",f.tickCount);row.addProperty("parent",p.parentProjectile());row.addProperty("ordinal",p.fragmentOrdinal());row.addProperty("selected_work",p.selectedWork());row.addProperty("parent_elapsed_seconds",p.parentElapsedSeconds());row.addProperty("actual_source_age_ticks",actualServerTick()-p.serverTick());row.addProperty("actual_birth_server_tick",p.serverTick());row.addProperty("actual_position",point.toString());row.addProperty("actual_velocity",f.getDeltaMovement().toString());observed.add(row);
            if(rendered){var first=FRAGMENT_FIRST_RENDERED_POSITIONS.putIfAbsent(f.getId(),point);if(first!=null&&first.distanceToSqr(point)>=.03*.03)actualProgress=true;
                var contact=packets.stream().filter(e->e.entityId()==f.getId()&&e.phase()==HammerOfSolFragmentPacket.CONTACT&&e.serverTick()<=actualServerTick()+1e-8).findFirst().orElse(null);
                if(contact!=null&&f.getDeltaMovement().lengthSqr()<1e-12){actualStoppedContact=true;row.add("actual_own_contact_packet",new Gson().toJsonTree(contact));}}
        }
        for(var c:NativeHammerOfSolPresentation.diagnosticCasts())if(c.id.equals(identity))for(var phase:c.phases)if(phase.scope==5&&phase.sequence==0x80C3D666)CHILD_PHASES.add(phase.projectileId);
        if(!rendered)return;
        if(observed.size()>0){captureFragmentStage("birth",observed,packets);if(actualProgress)captureFragmentStage("progressed",observed,packets);if(actualStoppedContact)captureFragmentStage("actual_contact_stationary",observed,packets);}
        boolean ownExpiry=!births.isEmpty()&&births.stream().allMatch(b->packets.stream().anyMatch(e->e.entityId()==b.entityId()&&e.phase()==HammerOfSolFragmentPacket.REMOVED&&e.reason().equals("source_expiry")&&e.serverTick()-b.serverTick()==200&&e.serverTick()<=actualServerTick()+1e-8));
        if(ownExpiry&&births.stream().noneMatch(b->mc.level.getEntity(b.entityId())instanceof com.atlanticpho.destiny2mod.entity.NativeHammerOfSolFragmentEntity))captureFragmentStage("source_expiry_entities_absent",observed,packets);
        if(observed.size()>0&&FRAGMENT_EVIDENCE.size()<8){var row=new JsonObject();row.addProperty("actual_pose_frame",GuardianPoseSockets.frame());row.addProperty("actual_receipt_frame",lastReceipt);row.add("actual_real_children",observed);row.add("actual_source_requests_and_admissions",new Gson().toJsonTree(NativeHammerOfSolFragmentsClient.diagnostic(identity)));if(FRAGMENT_EVIDENCE.isEmpty())row.addProperty("actual_frame_png",FRAGMENT_STAGE_IMAGES.get("birth").get("actual_frame_png").getAsString());FRAGMENT_EVIDENCE.add(row);journal("actual_real_child_entities_and_source_phases",row);}
    }
    private static void captureFragmentStage(String stage,JsonArray entities,List<HammerOfSolFragmentPacket> packets){if(FRAGMENT_STAGE_IMAGES.containsKey(stage))return;
        var mc=Minecraft.getInstance();var row=new JsonObject();row.addProperty("stage",stage);row.addProperty("actual_pose_frame",GuardianPoseSockets.frame());row.addProperty("actual_receipt_frame",lastReceipt);row.addProperty("actual_source_server_tick",actualServerTick());row.addProperty("actual_super_elapsed_ticks",actualSuperAge());row.addProperty("actual_camera_stage",cameraStage);row.addProperty("actual_camera",mc.gameRenderer.getMainCamera().getPosition().toString());row.addProperty("actual_last_child_centre",String.valueOf(lastActualChildCentre));row.add("actual_current_child_entities",entities.deepCopy());row.add("actual_child_lifecycle_packets",new Gson().toJsonTree(packets));
        var phases=new JsonArray();for(var c:NativeHammerOfSolPresentation.diagnosticCasts())if(c.id.equals(identity))for(var p:c.phases)if(p.scope==5){var v=new JsonObject();v.addProperty("actual_sequence",String.format("%08X",p.sequence));v.addProperty("actual_child",p.projectileId);v.addProperty("actual_source_age_seconds",c.simulationTime-p.born);v.addProperty("actual_source_head_stopped",p.stopped);phases.add(v);}row.add("actual_child_source_phases",phases);
        row.addProperty("actual_frame_png",capture("actual_C310C8_"+stage));FRAGMENT_STAGE_IMAGES.put(stage,row);journal("actual_child_stage_same_frame_png",row);
    }
    private static void requireFlow(){finishImages();if(repeatedOwner())requireOwnerRepeatedFlow();if(cancelAfterChildren())requireCancelAfterChildren();
        if(scenario.equals("owner")&&(ownerThirdPersonFrames==0||ownerFirstPersonDuringSuper>0||Minecraft.getInstance().options.getCameraType()!=OWNER_CAMERA))fail("normal owner super camera lost TP during active state or did not restore actual original camera");
        if(castArmFrames==0||heldFrames==0)fail("actual cast86 arm or same-frame original held opaque/trans missing");
        if(stableFrames<120)fail("TP observer was not stable before the real paid cast");
        requireSourceStages();
        if(!scenario.equals("cancel")&&!scenario.equals("owner")&&!FRAGMENT_STAGE_IMAGES.keySet().containsAll(Set.of("birth","progressed","actual_contact_stationary","source_expiry_entities_absent")))fail("actual child birth/progression/stationary own-contact/10s removal same-frame PNG evidence incomplete");
        var childPackets=NativeHammerOfSolFragmentsClient.diagnosticPackets(identity);var births=childPackets.stream().filter(p->p.phase()==HammerOfSolFragmentPacket.BORN).toList();
        if(scenario.equals("cancel")&&!cancelAfterChildren()){if(!births.isEmpty()||!CHILD_OBSERVED.isEmpty())fail("cancel leaked actual child");}
        else{var ids=new TreeSet<Integer>(births.stream().map(HammerOfSolFragmentPacket::entityId).toList());if(ids.size()!=4*RELEASES.size()||!CHILD_OBSERVED.containsAll(ids)||!CHILD_PHASES.containsAll(ids)||FRAGMENT_EVIDENCE.isEmpty())fail("actual four independent children or own C3D666 source phases not observed");if(childPackets.stream().filter(p->p.phase()==HammerOfSolFragmentPacket.REMOVED).count()!=ids.size())fail("actual child endpoint/removal packets missing");}

        if(!"source_tail_retired".equals(NativeHammerOfSolPresentation.diagnosticRetirement(identity)))fail("natural source did not independently drain; STOP/watchdog is not a pass");
        if((!scenario.equals("cancel")||cancelAfterChildren())&&(RELEASES.isEmpty()||!OBSERVED.containsAll(RELEASES.keySet())||carrierFrames==0||sourceCarrierFrames==0||attackArmFrames==0||phase(4)==null||phase(5)==null||!lateHeldCaptured&&!cancelAfterChildren()))
            fail("actual primary/carrier/contact/remove/sustained held flow incomplete");
        if(scenario.equals("cancel")&&!cancelAfterChildren()&&(!cancelRequested||primary||!RELEASES.isEmpty()))fail("normal held cancellation leaked primary");
    }
    private static boolean cancelChildrenAlive(){
        if(identity==null||RELEASES.size()!=1)return false;var mc=Minecraft.getInstance();var release=RELEASES.values().iterator().next();
        var contact=phase(HammerOfSolLifecyclePacket.CONTACT);var complete=phase(HammerOfSolLifecyclePacket.REGION_COMPLETED);
        if(contact==null||complete==null||contact.projectileId()!=release.projectileId()||complete.projectileId()!=release.projectileId()
            ||complete.ordinal()!=release.ordinal()||contact.actionIdentity()!=release.actionIdentity()||complete.actionIdentity()!=release.actionIdentity()
            ||complete.serverTick()>actualServerTick()+1e-8)return false;
        var births=NativeHammerOfSolFragmentsClient.diagnosticPackets(identity).stream().filter(p->p.phase()==HammerOfSolFragmentPacket.BORN).toList();
        if(births.size()!=4||new HashSet<>(births.stream().map(HammerOfSolFragmentPacket::fragmentOrdinal).toList()).size()!=4)return false;
        return births.stream().allMatch(p->p.castIdentity()==cast&&p.ownerId()==identity.owner()&&p.parentProjectile()==release.projectileId()
            &&p.parentOrdinal()==release.ordinal()&&p.serverTick()<=actualServerTick()+1e-8
            &&mc.level.getEntity(p.entityId())instanceof com.atlanticpho.destiny2mod.entity.NativeHammerOfSolFragmentEntity child
            &&child.isAlive()&&!child.isRemoved()&&child.castIdentity()==cast&&child.ownerId()==identity.owner()
            &&child.parentProjectile()==p.parentProjectile()&&child.fragmentOrdinal()==p.fragmentOrdinal());
    }
    private static void observeCancelChildrenFrame(NativeSolarFrameReceipt.Frame receipt){
        if(!cancelAfterChildren()||!cancelChildrenAlive())return;
        var end=phase(HammerOfSolLifecyclePacket.END);boolean afterEnd=cancelRequested&&end!=null&&end.serverTick()<=actualServerTick()+1e-8;
        if(afterEnd?cancelChildrenAfterEnd!=null:cancelRequested||cancelChildrenBeforeEnd!=null)return;
        var source=NativeHammerOfSolPresentation.diagnosticCasts().stream().filter(c->c.id.equals(identity)).findFirst().orElse(null);if(source==null)return;
        var births=NativeHammerOfSolFragmentsClient.diagnosticPackets(identity).stream().filter(p->p.phase()==HammerOfSolFragmentPacket.BORN).toList();
        if(afterEnd&&births.stream().anyMatch(p->actualServerTick()>=p.serverTick()+200))return;
        var ids=new HashSet<>(births.stream().map(HammerOfSolFragmentPacket::entityId).toList());
        var actualChildPhases=source.phases.stream().filter(p->p.scope==5&&p.sequence==0x80C3D666&&!p.stopped&&ids.contains(p.projectileId)).toList();if(actualChildPhases.isEmpty())return;
        var childMaterials=new TreeSet<String>();for(var row:EXPECTED_SOURCES.values())if(row.get("sequence").getAsString().equals("80C3D666")&&row.has("expected_raster_material")&&!row.get("expected_raster_material").isJsonNull())childMaterials.add(row.get("expected_raster_material").getAsString());
        var actualRasters=new TreeSet<String>();for(var r:NativeSolarMcRenderer.particleReceipts())if(r.cast().equals(identity)&&r.frameSerial()==receipt.serial()&&r.rasterDraws()>0)for(var material:r.rasterTags())if(childMaterials.contains(material))actualRasters.add(material);
        if(actualRasters.isEmpty())return;
        // These exact source leaves are only selected by C3D666 in this family.
        // Refuse ambiguous material attribution rather than counting parent FX.
        if(EXPECTED_SOURCES.values().stream().anyMatch(row->!row.get("sequence").getAsString().equals("80C3D666")&&row.has("expected_raster_material")&&!row.get("expected_raster_material").isJsonNull()&&actualRasters.contains(row.get("expected_raster_material").getAsString())))fail("Ambiguous parent/child raster receipt cannot authorize cancel-after-children");
        var mc=Minecraft.getInstance();var row=new JsonObject();row.addProperty("actual_pose_frame",GuardianPoseSockets.frame());row.addProperty("actual_receipt_frame",receipt.serial());row.addProperty("actual_client_tick_event_ordinal",ticks);
        row.addProperty("actual_server_tick",actualServerTick());row.addProperty("actual_source_simulation_seconds",source.simulationTime);row.add("actual_scope5_raster_materials",new Gson().toJsonTree(actualRasters));
        var observed=new JsonArray();for(var born:births){var child=mc.level.getEntity(born.entityId());var entity=new JsonObject();entity.add("actual_BORN",new Gson().toJsonTree(born));entity.addProperty("actual_alive",child.isAlive());entity.addProperty("actual_client_age",child.tickCount);entity.addProperty("actual_position",child.getPosition(mc.getTimer().getGameTimeDeltaPartialTick(false)).toString());observed.add(entity);}row.add("actual_four_live_children",observed);
        row.add("actual_CONTACT",new Gson().toJsonTree(phase(HammerOfSolLifecyclePacket.CONTACT)));row.add("actual_REGION_COMPLETED",new Gson().toJsonTree(phase(HammerOfSolLifecyclePacket.REGION_COMPLETED)));
        row.add("actual_same_frame_same_cast_particle_receipts",new Gson().toJsonTree(NativeSolarMcRenderer.particleReceipts().stream().filter(r->r.cast().equals(identity)&&r.frameSerial()==receipt.serial()&&r.rasterDraws()>0).toList()));
        row.add("actual_scope5_child_ids",new Gson().toJsonTree(actualChildPhases.stream().map(p->p.projectileId).toList()));row.addProperty("actual_frame_png",capture(afterEnd?"actual_scope5_child_raster_after_early_END_before_200tick_expiry":"actual_four_live_children_scope5_raster_before_cancel_C2S"));
        if(afterEnd){row.add("actual_early_END",new Gson().toJsonTree(end));cancelChildrenAfterEnd=row;journal("actual_scope5_child_raster_same_frame_after_early_END_before_expiry",row);}
        else{cancelChildrenBeforeEnd=row;journal("actual_four_live_children_scope5_raster_same_frame_before_cancel",row);}
    }
    private static void requireCancelAfterChildren(){
        if(!cancelRequested||cancelRequestClientOrdinal<0||!primary||cancelChildrenBeforeEnd==null||cancelChildrenAfterEnd==null||RELEASES.size()!=1||packets().stream().filter(p->p.phase()==HammerOfSolLifecyclePacket.ATTACK).count()!=1)fail("Post-child cancellation requires one real paid primary and same-frame actual child raster/PNG both before and after early END");
        var held=phase(HammerOfSolLifecyclePacket.HELD);var end=phase(HammerOfSolLifecyclePacket.END);var complete=phase(HammerOfSolLifecyclePacket.REGION_COMPLETED);
        var profile=Objects.requireNonNull(NativeRoamingSupers.profile(HASH));
        if(held==null||end==null||complete==null||end.serverTick()<complete.serverTick()||end.serverTick()>=held.serverTick()+profile.durationTicks()-profile.primaryCost()
            ||packets().stream().anyMatch(p->p.phase()==HammerOfSolLifecyclePacket.STOP))fail("Normal post-child slot3 must cause early END, not natural budget expiry or STOP");
        var children=NativeHammerOfSolFragmentsClient.diagnosticPackets(identity);var births=children.stream().filter(p->p.phase()==HammerOfSolFragmentPacket.BORN).toList();
        if(births.size()!=4)fail("Post-child END changed actual child count");
        for(var birth:births)if(birth.serverTick()>end.serverTick()||children.stream().filter(p->p.entityId()==birth.entityId()&&p.phase()==HammerOfSolFragmentPacket.REMOVED&&p.reason().equals("source_expiry")&&p.serverTick()-birth.serverTick()==200&&p.serverTick()>end.serverTick()).count()!=1
            ||Minecraft.getInstance().level.getEntity(birth.entityId())!=null)fail("Normal early END truncated a released child's independent 200tick lifetime/absence");
    }
    private static void requireOwnerRepeatedFlow(){
        var attacks=packets().stream().filter(p->p.phase()==HammerOfSolLifecyclePacket.ATTACK).sorted(Comparator.comparingInt(HammerOfSolLifecyclePacket::ordinal)).toList();
        if(primaryRequests!=OWNER_PRIMARY_COUNT||attacks.size()!=OWNER_PRIMARY_COUNT||RELEASES.size()!=OWNER_PRIMARY_COUNT)fail("Repeated owner did not perform exactly its actual normal C2S/accepted attacks");
        var identities=new HashSet<Long>();
        for(int ordinal=0;ordinal<OWNER_PRIMARY_COUNT;ordinal++){
            var attack=attacks.get(ordinal);int ownOrdinal=ordinal;
            if(attack.ordinal()!=ordinal||!GuardianActionIdentity.valid(attack.actionIdentity())||attack.actionIdentity()==cast||!identities.add(attack.actionIdentity()))fail("Repeated owner reused an action identity/ordinal");
            var release=RELEASES.values().stream().filter(p->p.ordinal()==ownOrdinal&&p.actionIdentity()==attack.actionIdentity()).findFirst().orElse(null);
            if(release==null||REPEAT_ARM_FRAMES.getOrDefault(ordinal,0)==0||!REPEAT_HELD.containsKey(ordinal)||REPEAT_CARRIER_FRAMES.getOrDefault(ordinal,0)==0
                ||ARM_EVIDENCE.stream().noneMatch(row->row.has("ordinal")&&row.get("ordinal").getAsInt()==ownOrdinal&&row.has("actual_frame_png"))
                ||CARRIER_EVIDENCE.stream().noneMatch(row->row.get("ordinal").getAsInt()==ownOrdinal&&row.get("actual_source_C34258_opaque_transparent_same_frame").getAsBoolean()&&row.has("actual_frame_png"))
                ||!PICTURED.contains("actual_contact_ordinal_"+ordinal))fail("An actual repeated primary lacks its own held/arm/carrier/contact same-frame image");
            for(int phase:new int[]{HammerOfSolLifecyclePacket.CONTACT,HammerOfSolLifecyclePacket.REMOVED,HammerOfSolLifecyclePacket.REGION_COMPLETED})
                if(packets().stream().filter(p->p.phase()==phase&&p.ordinal()==ownOrdinal&&p.projectileId()==release.projectileId()&&p.actionIdentity()==attack.actionIdentity()).count()!=1)fail("A repeated parent lacks its own exact lifecycle endpoint");
            var children=NativeHammerOfSolFragmentsClient.diagnosticPackets(identity);var births=children.stream().filter(p->p.phase()==HammerOfSolFragmentPacket.BORN&&p.parentOrdinal()==ownOrdinal&&p.parentProjectile()==release.projectileId()).toList();
            if(births.size()!=4||new HashSet<>(births.stream().map(HammerOfSolFragmentPacket::fragmentOrdinal).toList()).size()!=4)fail("A repeated actual parent did not produce four own children");
            for(var birth:births){
                if(children.stream().filter(p->p.entityId()==birth.entityId()&&p.phase()==HammerOfSolFragmentPacket.REMOVED&&p.reason().equals("source_expiry")&&p.serverTick()-birth.serverTick()==200).count()!=1
                    ||Minecraft.getInstance().level.getEntity(birth.entityId())!=null)fail("A repeated actual child did not reach its own 200tick expiry/absence");
            }
        }
        if(packets().stream().anyMatch(p->p.phase()==HammerOfSolLifecyclePacket.STOP))fail("Repeated owner exited through STOP instead of natural budget/tails");
    }
    /** Derive expectations from the installed pinned source tables through the
     * same explicit runtime admission/filter. A rejected native input branch is
     * never turned into an unconditional visual expectation. */
    private static void observeExpectedSources(){
        for(var c:NativeHammerOfSolPresentation.diagnosticCasts())if(c.id.equals(identity))for(var phase:c.phases){
            String phaseKey=String.format("%08X",phase.sequence)+"/"+phase.scope;if(!SOURCE_PHASES.add(phaseKey))continue;
            try{
                String prefix=phase.scope<=1?"hammer_of_sol_cast_held_":"hammer_of_sol_attack_";JsonObject authored=null;
                for(var value:c.resource().assets().parameter(prefix+"timeline").getAsJsonArray("sequences"))if(Integer.parseUnsignedInt(value.getAsJsonObject().get("sequence").getAsString(),16)==phase.sequence){authored=value.getAsJsonObject();break;}
                if(authored==null)throw new IllegalStateException("Actual Hammer of Sol phase lacks its own source timeline "+phaseKey);
                var selected=NativeHammerOfSolInputs.runtimeTimeline(authored);var groups=new HashMap<Integer,JsonObject>();var works=new HashMap<Integer,JsonObject>();
                for(var value:selected.getAsJsonArray("groups")){var g=value.getAsJsonObject();groups.put(g.get("index").getAsInt(),g);}
                for(var value:selected.getAsJsonArray("works")){var w=value.getAsJsonObject();works.put(w.get("index").getAsInt(),w);}
                var reachable=new TreeSet<Integer>();var visited=new HashSet<Integer>();var queue=new ArrayDeque<Integer>();queue.add(0);
                while(!queue.isEmpty()){int index=queue.removeFirst();if(!visited.add(index))continue;var group=Objects.requireNonNull(groups.get(index),"Selected source group missing");
                    for(var value:group.getAsJsonArray("children")){int packed=value.getAsInt();if((packed&255)==0)queue.add(packed>>>16);else reachable.add(packed>>>16);}}
                for(int index:reachable){var work=Objects.requireNonNull(works.get(index));if(work.get("kind").getAsInt()!=4
                        ||!NativeHammerOfSolInputs.admitParticle(phase.sequence,index)||NativeHammerOfSolInputs.needsUnrecoveredInput(phase.sequence,index))continue;
                    var emitter=c.batch.sourceDefinition(phase.sequence,index);
                    for(var value:emitter.particles()){String particle=value.particleTag();var definition=c.resource().assets().particle(particle);
                        var cpu=c.resource().assets().cpu(definition.requireSlot(0));int category=Byte.toUnsignedInt(cpu.originalSource()[0x14E]);
                        boolean visibleConsumer=category==7||category==8||category==22,gpuBorn=!definition.requireSlot(8).equals("FFFFFFFF");
                        var row=new JsonObject();row.addProperty("sequence",String.format("%08X",phase.sequence));row.addProperty("scope",phase.scope);row.addProperty("actual_actor",phase.actorId);row.addProperty("first_actual_ordinal",phase.ordinal);
                        row.addProperty("work",index);row.addProperty("source_offset",work.get("offset").getAsInt());row.addProperty("source_name_hash",work.get("name_hash").getAsString());row.addProperty("parent_group",work.get("parent").getAsInt());
                        row.add("configured_delay_range",work.get("configured_delay_range").deepCopy());row.add("configured_duration_range",work.get("configured_duration_range").deepCopy());row.add("source_sequence",authored.get("source").deepCopy());
                        row.addProperty("particle",particle);row.addProperty("CPU_definition",definition.requireSlot(0));row.addProperty("actual_source_category",category);row.addProperty("required_visible_consumer",visibleConsumer);row.addProperty("GPU_birth_path",gpuBorn);
                        row.add("expected_CPU_receipt_particle",visibleConsumer&&!gpuBorn?new JsonPrimitive(particle):JsonNull.INSTANCE);
                        var compute=new JsonArray();if(visibleConsumer)for(int slot:new int[]{8,12,20}){String tag=definition.requireSlot(slot);if(!tag.equals("FFFFFFFF"))compute.add(tag);}row.add("expected_GPU_materials",compute);
                        row.add("expected_raster_material",visibleConsumer?new JsonPrimitive(definition.requireSlot(24)):JsonNull.INSTANCE);
                        row.addProperty("boundary",visibleConsumer?"Exact currently admitted MC source pipeline; same-cast receipt union is actual dispatch/draw submission, not per-ordinal pixel visibility or visual acceptance.":"Original category has no MC visible raster consumer; selected source definition retained, no required CPU collect/raster count.");
                        EXPECTED_SOURCES.put(phaseKey+"/"+index+"/"+particle,row);
                    }
                }
            }catch(java.io.IOException error){throw new IllegalStateException("Actual Hammer of Sol source expectation could not be read",error);}
        }
    }
    private static void requireSourceStages(){
        if(!SOURCE_PHASES.containsAll(Set.of("80C3D634/0","80C33606/1")))fail("actual CAST/HELD source phases were not observed");
        if(!CPU_TAGS.contains("80C347EF")||!GPU_TAGS.contains("80C347EC")||!RASTER_TAGS.contains("80C347ED"))
            fail("actual same-cast CAST Work8 C347EF CPU birth -> original C347EC prepare -> C347ED raster missing");
        if(EXPECTED_SOURCES.values().stream().noneMatch(r->r.get("sequence").getAsString().equals("80C3D634")&&r.get("work").getAsInt()==8&&r.get("particle").getAsString().equals("80C347EF")))
            fail("CAST Work8 original source identity was not recorded");
        for(var row:EXPECTED_SOURCES.values())if(row.get("required_visible_consumer").getAsBoolean()){
            var missing=new TreeSet<String>();if(!row.get("expected_CPU_receipt_particle").isJsonNull()&&!CPU_TAGS.contains(row.get("expected_CPU_receipt_particle").getAsString()))missing.add("CPU particle "+row.get("particle").getAsString());
            for(var tag:row.getAsJsonArray("expected_GPU_materials"))if(!GPU_TAGS.contains(tag.getAsString()))missing.add("GPU material "+tag.getAsString());
            if(!RASTER_TAGS.contains(row.get("expected_raster_material").getAsString())
                &&(scenario.equals("far")||scenario.equals("long")||!NativeHammerOfSolGeometryEvidence.onlySingleRecord(identity,row.get("particle").getAsString())))
                missing.add("raster material "+row.get("expected_raster_material").getAsString());
            if(!missing.isEmpty())fail("actual admitted source layers missing at "+row.get("sequence").getAsString()+"/Work"+row.get("work").getAsInt()+": "+missing);
        }
        if(!scenario.equals("cancel")||cancelAfterChildren()){
            if(!SOURCE_PHASES.containsAll(Set.of("80C3D65A/3","80C3D664/4")))fail("actual FLIGHT/CONTACT source phases were not observed");
            for(var release:RELEASES.values()){
                var contact=packets().stream().filter(p->p.phase()==HammerOfSolLifecyclePacket.CONTACT&&p.ordinal()==release.ordinal()&&p.projectileId()==release.projectileId()&&p.actionIdentity()==release.actionIdentity()).findFirst().orElse(null);
                var completed=packets().stream().filter(p->p.phase()==HammerOfSolLifecyclePacket.REGION_COMPLETED&&p.ordinal()==release.ordinal()&&p.projectileId()==release.projectileId()&&p.actionIdentity()==release.actionIdentity()).findFirst().orElse(null);
                if(contact==null||completed==null||completed.serverTick()<contact.serverTick())fail("actual CONTACT own region completion missing; blocked native visual gates are not a substitute");
            }
        }
    }
    private static double actualSuperAge(){var mc=Minecraft.getInstance();return identity!=null&&com.atlanticpho.destiny2mod.client.NativeSkillClientClock.bound(identity.owner(),cast)
            ?com.atlanticpho.destiny2mod.client.NativeSkillClientClock.elapsedTicks(identity.owner(),cast,mc.getTimer().getGameTimeDeltaPartialTick(false)):-1;}
    private static double actualServerTick(){double age=actualSuperAge();return age<0?-1:start+age;}
    private static Surface surface(){var mc=Minecraft.getInstance();var window=mc.getWindow();var target=mc.getMainRenderTarget();
        int[] width={0},height={0};GLFW.glfwGetFramebufferSize(window.getWindow(),width,height);
        return new Surface(target.width,target.height,target.viewWidth,target.viewHeight,width[0],height[0],window.getWidth(),window.getHeight(),
            GLFW.glfwGetWindowAttrib(window.getWindow(),GLFW.GLFW_ICONIFIED)==GLFW.GLFW_TRUE);
    }
    private static void ensureDiagnosticSurface(){
        var actual=surface();if(actual.valid())return;stableFrames=0;stableSurface=null;
        if(lastRestoreTick!=Long.MIN_VALUE&&ticks-lastRestoreTick<20)return;
        lastRestoreTick=ticks;surfaceRestorations++;var mc=Minecraft.getInstance();
        var before=new JsonObject();before.add("actual_surface_before_restore",new Gson().toJsonTree(actual));journal("diagnostic_restore_actual_window_before_paid",before);
        // Real development-client surface restoration. No image is enlarged,
        // no cast time changes, and the resize must complete before120 frames.
        GLFW.glfwRestoreWindow(mc.getWindow().getWindow());mc.getWindow().setWindowed(1280,720);
    }
    private static String capture(String label){var mc=Minecraft.getInstance();long frame=GuardianPoseSockets.frame();
        // All evidence requests in this already-rendered frame reference the
        // same real PNG. Do not spend the short flight on duplicate readbacks
        // or invent separate images for attack and carrier evidence.
        if(capturedImageFrame==frame&&capturedImageName!=null)return capturedImageName;
        String name=label+"_actual_super_age_"+actualSuperAge()+"_pose_frame_"+frame+".png";
        var actual=surface();if(!actual.valid())fail("actual screenshot surface is minimized, below640x360, or has not completed resize: "+actual);
        try{Files.createDirectories(output);var image=Screenshot.takeScreenshot(mc.getMainRenderTarget());
            if(image.getWidth()<MIN_SURFACE_WIDTH||image.getHeight()<MIN_SURFACE_HEIGHT||image.getWidth()!=actual.targetWidth()||image.getHeight()!=actual.targetHeight()){
                int width=image.getWidth(),height=image.getHeight();image.close();fail("actual screenshot dimensions disagree with the stable real framebuffer: "+width+"x"+height);}
            Path path=output.resolve(name);
            // Read the real completed frame here; encode its owned pixel copy
            // off-thread so PNG I/O cannot consume the short flight window.
            PNG_WRITES.add(java.util.concurrent.CompletableFuture.runAsync(()->{try(image){image.writeToFile(path);}catch(java.io.IOException error){throw new java.io.UncheckedIOException(error);}}));}
        catch(Exception e){throw new IllegalStateException(e);}capturedImageFrame=frame;capturedImageName=name;return name;
    }
    private static void finishImages(){for(var write:PNG_WRITES)write.join();PNG_WRITES.clear();}
    private static void journal(String event,JsonObject evidence){if(output==null)return;var mc=Minecraft.getInstance();var row=new JsonObject();row.addProperty("event",event);row.addProperty("case",scenario);
        row.addProperty("cast",cast);row.addProperty("inventory_hash",HASH);row.addProperty("server_cast_start",start);row.addProperty("actual_game_tick",mc.level.getGameTime());
        row.addProperty("actual_client_tick_event_ordinal",ticks);
        row.addProperty("raw_client_world_minus_server_start_ticks",start<0?-1:mc.level.getGameTime()-start);row.addProperty("actual_super_elapsed_ticks",actualSuperAge());row.addProperty("actual_pose_frame",GuardianPoseSockets.frame());row.addProperty("actual_receipt_frame",lastReceipt);
        if(identity!=null&&com.atlanticpho.destiny2mod.client.NativeSkillClientClock.bound(identity.owner(),cast))
            row.add("actual_source_clock",new Gson().toJsonTree(com.atlanticpho.destiny2mod.client.NativeSkillClientClock.diagnostic(identity.owner(),cast,mc.getTimer().getGameTimeDeltaPartialTick(false))));
        row.addProperty("cancel_after_children_mode",cancelAfterChildren());row.addProperty("actual_cancel_C2S_client_ordinal",cancelRequestClientOrdinal);row.add("actual_children_frame_before_cancel",cancelChildrenBeforeEnd==null?JsonNull.INSTANCE:cancelChildrenBeforeEnd);row.add("actual_children_frame_after_early_END",cancelChildrenAfterEnd==null?JsonNull.INSTANCE:cancelChildrenAfterEnd);
        row.addProperty("requested_primary_count",OWNER_PRIMARY_COUNT);row.addProperty("actual_primary_C2S_count",repeatedOwner()?primaryRequests:primary?1:0);
        row.add("actual_per_ordinal_attack_arm_frames",new Gson().toJsonTree(REPEAT_ARM_FRAMES));row.add("actual_per_ordinal_original_carrier_frames",new Gson().toJsonTree(REPEAT_CARRIER_FRAMES));row.add("actual_per_ordinal_pre_request_native_held",new Gson().toJsonTree(REPEAT_HELD));
        row.addProperty("normal_kernel_super_cost",7200);row.addProperty("actual_post_paid_charge",chargeAfter);row.addProperty("actual_stable_TP_frames_before_paid",stableFrames);
        row.add("actual_render_surface",new Gson().toJsonTree(surface()));row.addProperty("actual_surface_restorations_before_paid",surfaceRestorations);
        row.add("actual_stable_surface_before_paid",stableSurface==null?JsonNull.INSTANCE:new Gson().toJsonTree(stableSurface));
        row.addProperty("actual_cast86_arm_frames",castArmFrames);row.addProperty("actual_attack181_arm_frames",attackArmFrames);row.addProperty("actual_original_held_frames",heldFrames);row.addProperty("actual_real_carrier_frames",carrierFrames);row.addProperty("actual_original_C34258_carrier_frames",sourceCarrierFrames);
        row.add("actual_fragment_packets",identity==null?new JsonArray():new Gson().toJsonTree(NativeHammerOfSolFragmentsClient.diagnosticPackets(identity)));row.add("actual_observed_child_ids",new Gson().toJsonTree(CHILD_OBSERVED));row.add("actual_child_source_phase_ids",new Gson().toJsonTree(CHILD_PHASES));row.add("actual_fragment_entity_evidence",new Gson().toJsonTree(FRAGMENT_EVIDENCE));row.add("actual_fragment_stage_images",new Gson().toJsonTree(FRAGMENT_STAGE_IMAGES));
        row.addProperty("cpu_births_diagnostic_only",cpuBirths);row.addProperty("particle_raster_frames_diagnostic_only",particleRasterFrames);
        row.add("actual_same_cast_CPU_particle_tags",new Gson().toJsonTree(CPU_TAGS));row.add("actual_same_cast_GPU_material_tags",new Gson().toJsonTree(GPU_TAGS));row.add("actual_same_cast_raster_material_tags",new Gson().toJsonTree(RASTER_TAGS));
        row.add("actual_observed_source_phases",new Gson().toJsonTree(SOURCE_PHASES));row.add("actual_admitted_source_stage_expectations",new Gson().toJsonTree(EXPECTED_SOURCES.values()));
        if(identity!=null)row.add("actual_original_flight_strip_geometry",new Gson().toJsonTree(NativeHammerOfSolGeometryEvidence.diagnostic(identity)));
        row.addProperty("actual_camera_stage",cameraStage);row.addProperty("actual_camera",mc.gameRenderer.getMainCamera().getPosition().toString());row.addProperty("actual_camera_type",mc.options.getCameraType().name());
        row.addProperty("actual_owner_automatic_TP_frames",ownerThirdPersonFrames);row.addProperty("actual_owner_FP_frames_during_active_super",ownerFirstPersonDuringSuper);
        row.addProperty("actual_retirement_reason",identity==null?null:NativeHammerOfSolPresentation.diagnosticRetirement(identity));row.addProperty("quiet_start",quiet);
        row.add("actual_original_materials",new Gson().toJsonTree(MATERIALS));row.add("actual_cast_arm_evidence",new Gson().toJsonTree(ARM_EVIDENCE));
        row.add("actual_held_evidence",new Gson().toJsonTree(HELD_EVIDENCE));row.add("actual_carrier_evidence",new Gson().toJsonTree(CARRIER_EVIDENCE));if(evidence!=null)row.add("evidence",evidence);
        if(identity!=null)for(var c:NativeHammerOfSolPresentation.diagnosticCasts())if(c.id.equals(identity))for(var p:c.phases){
            var choice=new JsonObject();choice.addProperty("sequence",String.format("%08X",p.sequence));choice.addProperty("scope",p.scope);
            choice.addProperty("ordinal",p.ordinal);choice.addProperty("projectile",p.projectileId);choice.addProperty("source_born_seconds",p.born);
            choice.add("actual_rejected_groups",new Gson().toJsonTree(p.rejectedGroups));choice.add("actual_rejected_works",new Gson().toJsonTree(p.rejectedWorks));
            SOURCE_CHOICES.put(p.sequence+"/"+p.scope+"/"+p.ordinal+"/"+p.projectileId,choice);
        }row.add("actual_last_observed_source_selection_boundaries",new Gson().toJsonTree(SOURCE_CHOICES.values()));
        row.addProperty("development_diagnostic",true);row.addProperty("visual_acceptance_passed",false);
        row.addProperty("full_original_runtime_restored",false);
        try{Files.createDirectories(output);Files.writeString(output.resolve("timeline.jsonl"),row+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);}catch(Exception e){throw new IllegalStateException(e);}
    }
    private static void next(long now){index++;scenario=CASES[index];output=null;identity=null;observer=null;observerEye=null;cameraStage="prepaid_TP";
        cancelChildrenBeforeEnd=cancelChildrenAfterEnd=null;cancelRequestClientOrdinal=-1;primaryRequests=0;REPEAT_ARM_FRAMES.clear();REPEAT_CARRIER_FRAMES.clear();REPEAT_HELD.clear();ownerThirdPersonFrames=ownerFirstPersonDuringSuper=0;
        begin=now;ready=requested=cast=start=lastReceipt=quiet=lastActualDraw=lastHeldPoseFrame=-1;chargeAfter=stableFrames=castArmFrames=attackArmFrames=heldFrames=cpuBirths=particleRasterFrames=carrierFrames=sourceCarrierFrames=0;
        configured=primary=cancelRequested=checkSent=checkAck=respawnRequested=lateHeldCaptured=false;stableSurface=null;lastRestoreTick=Long.MIN_VALUE;surfaceRestorations=0;capturedImageFrame=-1;capturedImageName=null;PACKET_KEYS.clear();PICTURED.clear();MATERIALS.clear();OBSERVED.clear();RELEASES.clear();ARM_EVIDENCE.clear();HELD_EVIDENCE.clear();CARRIER_EVIDENCE.clear();SOURCE_CHOICES.clear();CPU_TAGS.clear();GPU_TAGS.clear();RASTER_TAGS.clear();SOURCE_PHASES.clear();EXPECTED_SOURCES.clear();CHILD_OBSERVED.clear();CHILD_PHASES.clear();FRAGMENT_EVIDENCE.clear();FRAGMENT_STAGE_IMAGES.clear();FRAGMENT_FIRST_RENDERED_POSITIONS.clear();lastActualChildCentre=null;}
    private static void fail(String message){finishImages();journal("FAIL:"+message,null);done=true;Minecraft.getInstance().stop();throw new IllegalStateException(message);}
    private NativeHammerOfSolFullClientHarness(){}
}
