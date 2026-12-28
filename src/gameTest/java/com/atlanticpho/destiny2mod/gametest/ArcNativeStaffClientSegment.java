package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.client.*;
import com.atlanticpho.destiny2mod.client.animation.NativeArcStaffAttackMotion;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;

/** Additional native-feature segment. All actions enter through real F/C/mouse mappings.
 * The fixture may grant the initial charge/place targets/raise the player; it must not
 * invoke ability request/start/phase methods, forge motion packets or top up after F. */
public final class ArcNativeStaffClientSegment {
    public enum Fixture { GROUND_CHARGE, AIR_12 }
    public interface Host {
        /** Execute on the real integrated server. Errors must reach the parent test. */
        void server(Consumer<ServerPlayer> work);
        /** GROUND_CHARGE starts with a prepared, idle Arc Hunter. Grant full energy and
         * place targets without activating a super. AIR_12 teleports that same paid actor
         * 12 blocks above its current floor, velocity zero, ordinary gravity/flying=false.
         * Invoke ready on the server after setup; never set onGround/contact flags. */
        void fixture(Fixture fixture,Consumer<ServerPlayer> ready);
    }
    private enum Input { LEFT, C, LEFT_AND_RIGHT }
    private record Step(String source,int action,Input input,boolean followup,boolean air,int inputAge,int lastAge){}
    private static final List<Step> STEPS=List.of(
        new Step("80A8A937",29,Input.LEFT,false,false,0,0),
        new Step("80A8A966",46,Input.LEFT,true,false,7,12),
        new Step("80A8A92A",190,Input.LEFT,true,false,7,13),
        new Step("80A8A937",29,Input.LEFT,false,false,0,0),
        new Step("80A8A966",46,Input.LEFT,true,false,7,12),
        new Step("80A8A933",191,Input.LEFT_AND_RIGHT,true,false,7,13),
        new Step("80A8A972",30,Input.C,false,false,0,0),
        new Step("80A8A92D",192,Input.LEFT,false,true,0,0),
        new Step("80A8A935",45,Input.LEFT_AND_RIGHT,true,true,4,8));
    private record State(long tick,int action,long identity,long start,int duration,int active,int busy,int charge,
        int meleeCooldown,int selection,int meleeChoice,boolean support,boolean onGround,boolean verticalCollisionBelow,boolean floorBlockCollision,
        double x,double y,double z,double vx,double vy,double vz){}
    private record Accepted(int step,String source,int action,long identity,long tick,long start){}
    private final Host host;
    private final ConcurrentLinkedQueue<State> states=new ConcurrentLinkedQueue<>(),fixtureStates=new ConcurrentLinkedQueue<>();
    private final List<Map<String,Object>> inputs=new ArrayList<>(),serverEvidence=new ArrayList<>(),skin=new ArrayList<>(),mesh=new ArrayList<>();
    private final List<Accepted> accepted=new ArrayList<>();
    private final ConcurrentLinkedQueue<Map<String,Object>> supportReads=new ConcurrentLinkedQueue<>();
    private final List<Map<String,Object>> actualSupportReads=new ArrayList<>();
    private Map<String,Object> transientGroundSelector=Map.of(),actualAirSelector=Map.of();
    private final List<Map<String,Object>> initialContactTransients=new ArrayList<>(),initialInputScheduleEvents=new ArrayList<>();
    private long latestInitialContactTransient=-1,measuredInitialContactPeriod=-1,plannedInitialInputTick=-1,predictedInitialRequestTick=-1;
    private Map<String,Object> initialInputSchedule=Map.of();
    private final Set<String> skinKeys=new HashSet<>(),meshKeys=new HashSet<>();
    private final List<String> checks=new ArrayList<>();
    private State latest;private long paidCast,paidIdentity,lastServerTick=-1;
    private int phase,age,total,index,releaseAt,requestAt;private boolean fixturePending,sent,airReady,done;
    private String failure;
    private boolean cContactMoving;
    private long cContactStartedTick=-1;
    private double cContactStartX,cContactStartZ;
    private final List<Map<String,Object>> cContactInputFixture=new ArrayList<>();
    private static ArcNativeStaffClientSegment current;
    private final Map<Long,Map<String,Object>> idleSkinFrames=new LinkedHashMap<>();
    private final List<Map<String,Object>> initialIdleWitnesses=new ArrayList<>();
    private long readyIdleFrame=-1,readyIdleTick=-1;
    private Map<String,Object> latestIdleWitness=Map.of(),firstMouseReadiness=Map.of();
    private boolean firstMouseReadyObserved;
    private final Consumer<com.atlanticpho.destiny2mod.client.render.NativeSkillMeshRenderer.SustainedMeshDraw> previousContinuousMesh,ourContinuousMesh;
    /** The parent calls after the actual Emote skin RETURN, using its exact clip. */
    public static void actualStandingSkinConsumed(Map<String,Object> source,int actualClip){
        var self=current;if(self==null||self.done||self.paidCast==0||!Boolean.TRUE.equals(source.get("consumed")))return;
        if(!(source.get("cast") instanceof Number cast)||cast.longValue()!=self.paidCast
            ||!(source.get("completed_clip_identity") instanceof Number clip)||clip.intValue()!=actualClip)return;
        long frame=com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.frame();
        self.idleSkinFrames.put(frame,new LinkedHashMap<>(source));while(self.idleSkinFrames.size()>8)self.idleSkinFrames.remove(self.idleSkinFrames.keySet().iterator().next());
    }
    private void continuousMesh(com.atlanticpho.destiny2mod.client.render.NativeSkillMeshRenderer.SustainedMeshDraw draw){
        var mc=Minecraft.getInstance();var p=mc.player;if(done||paidCast==0||p==null||draw.ownerId()!=p.getId()
            ||draw.inventoryHash()!=3769507633L||draw.roaming()||draw.submittedVertices()<=0||!draw.hand().equals("RIGHT")
            ||GuardianActionClient.actionKind(p)!=28||GuardianActionIdentity.cast(GuardianActionClient.actionInstance(p))!=paidCast
            ||!com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.worldPass())return;
        long frame=com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.frame();var skin=idleSkinFrames.get(frame);if(skin==null)return;
        readyIdleFrame=frame;readyIdleTick=p.level().getGameTime();
        latestIdleWitness=Map.of("frame",frame,"client_tick",readyIdleTick,"paid_parent",paidCast,
            "actual_completed_standing_skin",skin,"actual_original_mesh_submission",draw,"same_frame_skin_and_mesh",true);
        if(initialIdleWitnesses.size()<8)initialIdleWitnesses.add(latestIdleWitness);
    }
    private boolean initialIdleReady(){
        var mc=Minecraft.getInstance();return latest.action()==28&&GuardianActionClient.actionKind(mc.player)==28
            &&GuardianActionIdentity.cast(GuardianActionClient.actionInstance(mc.player))==paidCast&&readyIdleFrame>=0
            &&com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.frame()-readyIdleFrame<=1
            &&mc.level.getGameTime()-readyIdleTick<=2&&ArcIntegrationClientSmoke.imageWritesIdle();
    }
    public ArcNativeStaffClientSegment(Host host){this.host=Objects.requireNonNull(host);current=this;
        previousContinuousMesh=com.atlanticpho.destiny2mod.client.render.NativeSkillMeshRenderer.sustainedMeshProbe;
        ourContinuousMesh=draw->{if(previousContinuousMesh!=null)previousContinuousMesh.accept(draw);continuousMesh(draw);};
        com.atlanticpho.destiny2mod.client.render.NativeSkillMeshRenderer.sustainedMeshProbe=ourContinuousMesh;
        releaseInputs();requestFixture(Fixture.GROUND_CHARGE);}
    public boolean done(){return done;}
    public String failure(){return failure;}
    private void check(boolean value,String label){if(!value)throw new IllegalStateException(label);checks.add(label);}
    private static State read(ServerPlayer p){
        var packet=ArcClassAbilities.trackingAction(p);var box=p.getBoundingBox();var velocity=p.getDeltaMovement();
        boolean floorBlockCollision=p.level().getBlockCollisions(p,new net.minecraft.world.phys.AABB(box.minX,box.minY-1.0E-6,box.minZ,box.maxX,box.minY,box.maxZ)).iterator().hasNext();
        return new State(p.level().getGameTime(),packet==null?0:packet.action(),packet==null?0:packet.instance(),
            packet==null?0:packet.start(),packet==null?0:packet.duration(),p.getData(ModAttachmentTypes.SUPER_ACTIVE.get()),p.getData(ModAttachmentTypes.ARC_BUSY.get()),
            p.getData(ModAttachmentTypes.SUPER_CHARGE.get()),p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get()),
            ArcSuperSelection.selected(p),NativeMeleeAnimations.available(p)?NativeMeleeAnimations.choice(p):ArcClassAbilities.choice(p,"melee"),p.onGround()&&floorBlockCollision,
            p.onGround(),p.verticalCollisionBelow,floorBlockCollision,p.getX(),p.getY(),p.getZ(),velocity.x,velocity.y,velocity.z);
    }
    private void requestFixture(Fixture fixture){fixturePending=true;host.fixture(fixture,p->fixtureStates.add(read(p)));}
    private void next(int phase){this.phase=phase;age=0;}
    private static void releaseInputs(){var mc=Minecraft.getInstance();mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);AbilityClient.MELEE.setDown(false);}
    private void press(Input input){
        if(index==0){firstMouseReadyObserved=true;firstMouseReadiness=Map.of("actual_idle_witness",latestIdleWitness,"server_before",stateMap(latest),"picture_writer_idle_before_mouse",ArcIntegrationClientSmoke.imageWritesIdle());}
        releaseInputs();var mc=Minecraft.getInstance();
        if(input==Input.C)KeyMapping.click(AbilityClient.MELEE.getKey());
        else {mc.options.keyAttack.setDown(true);mc.options.keyUse.setDown(input==Input.LEFT_AND_RIGHT);releaseAt=total+2;}
        var row=new LinkedHashMap<String,Object>();row.put("step",index);row.put("target_source",STEPS.get(index).source());row.put("actual_input",input.name());
        row.put("normal_input_ordinal",index+1);row.put("owner_id",mc.player.getId());row.put("owner_uuid",mc.player.getUUID().toString());
        row.put("paid_F_identity",paidIdentity);row.put("expected_next_staff_request_sequence",nextStaffRequestSequence());
        row.put("wire_sequence_field_available",false);
        row.put("client_tick",mc.level.getGameTime());row.put("server_before",stateMap(latest));inputs.add(row);sent=true;requestAt=total;
    }
    public void tick(){
        if(done)return;try{
            var mc=Minecraft.getInstance();if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null)throw new IllegalStateException("Staff segment lost its actual client/server");
            total++;age++;if(releaseAt>0&&total>=releaseAt){releaseInputs();releaseAt=0;}
            if(total>420||age>100)throw new IllegalStateException("Staff segment timeout phase="+phase+" index="+index+" state="+latest);
            host.server(p->states.add(read(p)));for(State s;(s=states.poll())!=null;)latest=s;
            if(latest==null)return;
            for(Map<String,Object> row;(row=supportReads.poll())!=null;)
                if(row.get("owner_id") instanceof Number owner&&owner.intValue()==mc.player.getId())actualSupportReads.add(row);
            if(latest.tick()!=lastServerTick){lastServerTick=latest.tick();serverEvidence.add(stateMap(latest));observeInitialContactTransient(latest);}
            if(fixturePending){var ready=fixtureStates.poll();if(ready==null)return;fixturePending=false;latest=ready;
                if(phase==0){check(ready.active()==0,"fixture did not activate Staff");check(ready.charge()==FistsRules.CHARGE,"initial fixture granted one full paid charge");
                    NetworkHandler.sendToServer(new SkillSelectionPacket(GuardianSkillClient.elementalLoadout,0,0));NetworkHandler.sendToServer(new SkillSelectionPacket(GuardianSkillClient.elementalLoadout,3,1));next(1);return;}
                check(GuardianActionIdentity.cast(ready.identity())==paidCast||ready.action()==0,"air fixture preserved the paid super identity");airReady=true;
            }
            if(phase==1){if(age<5||latest.selection()!=2||latest.meleeChoice()!=1||GuardianSkillClient.loadout==null
                    ||GuardianSkillClient.loadout.superType()!=0||GuardianSkillClient.loadout.melee()!=1||AbilityClient.arcBusy())return;
                check(latest.active()==0&&latest.charge()==FistsRules.CHARGE,"Staff begins idle and fully charged before actual F");
                KeyMapping.click(SuperClient.SUPER.getKey());next(2);return;}
            if(phase==2){if(latest.action()!=27||!GuardianActionIdentity.valid(latest.identity()))return;
                check(latest.active()>0&&latest.charge()<FistsRules.CHARGE,"real F paid for Staff and published action27");
                paidIdentity=latest.identity();paidCast=GuardianActionIdentity.cast(paidIdentity);ArcStaffEnergyPixelObserver.paid(paidIdentity);next(3);return;}
            if(phase!=3)return;
            checkLive();
            if(index==STEPS.size()){
                var last=accepted.getLast();if(!witnessed(last)||!idle(latest)||latest.tick()-last.start()<24)return;
                for(var a:accepted)check(witnessed(a),"actual native skin and submitted original socket mesh "+a.source()+" identity="+a.identity());
                check(accepted.stream().map(Accepted::source).distinct().count()==7,"seven original source clips consumed from one paid Staff");
                transientGroundSelector=selectorRead(accepted.get(6),true,true);
                actualAirSelector=selectorRead(accepted.get(7),false,false);
                check(!transientGroundSelector.isEmpty(),"actual normal C slot2 request returned A972 ground on real floor with verticalCollisionBelow=false; exact raw-paid/request/publication chain required");
                check(!actualAirSelector.isEmpty(),"actual staffRequest selector retained the real airborne A92D route");
                done=true;releaseInputs();releaseCContactMovement();return;
            }
            var step=STEPS.get(index);
            if(sent){
                if(latest.action()==step.action()&&GuardianActionIdentity.valid(latest.identity())
                        &&(accepted.isEmpty()||latest.identity()!=accepted.getLast().identity())){
                    check(GuardianActionIdentity.cast(latest.identity())==paidCast,"attack publication belongs to the one paid F cast");
                    check(latest.meleeCooldown()==0,"Staff input did not consume selected Disorienting Blow cooldown");
                    accepted.add(new Accepted(index,step.source(),step.action(),latest.identity(),latest.tick(),latest.start()));if(index==6)releaseCContactMovement();index++;sent=false;age=0;return;
                }
                if(total-requestAt>30)throw new IllegalStateException("Normal input did not produce "+step.source()+" state="+latest);return;
            }
            if(!accepted.isEmpty()){
                var previous=accepted.getLast();
                if(step.followup()){
                    if(latest.action()!=previous.action()||latest.identity()!=previous.identity())throw new IllegalStateException("Followup lost original preceding publication "+previous+" actual="+latest);
                    long elapsed=latest.tick()-latest.start();
                    if(elapsed>step.lastAge())throw new IllegalStateException("Native followup input window missed; no synthetic retry "+step.source()+" elapsed="+elapsed);
                    if(elapsed<step.inputAge()||!witnessed(previous))return;
                    // Wait for actual contact inside the unchanged source window before the first input.
                    if(step.air()?latest.support():!latest.support())return;
                    check(step.air()?!latest.support():latest.support(),"actual support condition at followup input "+step.source());
                }else {
                    if(!idle(latest))return;
                    check(witnessed(previous),"previous attack actually reached skin and original prop consumers "+previous.source());
                }
            }else if(!idle(latest)||!initialIdleReady())return;
            if(index==6&&!actualCContactInputReady())return;
            if(step.air()&&!step.followup()&&!airReady){requestFixture(Fixture.AIR_12);return;}
            if(step.air()&&latest.support())return;
            if(!step.air())check(latest.support(),"actual grounded root/followup input "+step.source());
            press(step.input());
        }catch(Throwable error){failure=error.toString();done=true;releaseInputs();releaseCContactMovement();}
    }
    private void observeInitialContactTransient(State sample){
        if(index!=0||sent||paidCast==0||(sample.action()!=27&&sample.action()!=28)||GuardianActionIdentity.cast(sample.identity())!=paidCast
                ||!sample.onGround()||!sample.floorBlockCollision()||sample.verticalCollisionBelow())return;
        var row=new LinkedHashMap<>(stateMap(sample));row.put("paid_cast",paidCast);initialContactTransients.add(row);
        if(latestInitialContactTransient>=0){
            long positiveGap=sample.tick()-latestInitialContactTransient;
            // Fixture period estimate only: skipped snapshots must not enlarge an observed cycle.
            if(positiveGap>0)measuredInitialContactPeriod=measuredInitialContactPeriod<=0?positiveGap:Math.min(measuredInitialContactPeriod,positiveGap);
        }
        latestInitialContactTransient=sample.tick();
    }
    private long nextStaffRequestSequence(){
        long last=0;for(var row:actualSupportReads)if(row.get("raw_paid_F_identity") instanceof Number paid&&paid.longValue()==paidIdentity
            &&row.get("staff_request_sequence") instanceof Number sequence)last=Math.max(last,sequence.longValue());
        return last+1;
    }
    private boolean actualCContactInputReady(){
        var mc=Minecraft.getInstance();
        if(!cContactMoving){
            check(latest.support(),"normal C contact fixture starts on actual floor support");
            cContactMoving=true;cContactStartedTick=latest.tick();cContactStartX=latest.x();cContactStartZ=latest.z();
            mc.options.keyLeft.setDown(true);
            cContactInputFixture.add(Map.of("event","vanilla_strafe_key_started","server_before",stateMap(latest),
                "same_paid_F",paidIdentity,"normal_C_step",6,"contact_flags_written",false));return false;
        }
        double moved=Math.hypot(latest.x()-cContactStartX,latest.z()-cContactStartZ);
        if(latest.tick()-cContactStartedTick>20||moved>2)throw new IllegalStateException("Normal C floor-contact input fixture did not obtain the real condition in its bounded movement window");
        boolean ready=latest.onGround()&&latest.floorBlockCollision()&&!latest.verticalCollisionBelow()&&moved>1.0E-4;
        if(ready)cContactInputFixture.add(Map.of("event","actual_server_contact_before_normal_C","server_before",stateMap(latest),
            "actual_horizontal_displacement",moved,"vanilla_strafe_key_down",mc.options.keyLeft.isDown(),"selector_RETURN_still_required",true));
        return ready;
    }
    private void releaseCContactMovement(){
        if(!cContactMoving)return;Minecraft.getInstance().options.keyLeft.setDown(false);cContactMoving=false;
        cContactInputFixture.add(Map.of("event","vanilla_strafe_key_released","contact_flags_written",false));
    }
    private void checkLive(){
        if(latest.active()<=0)throw new IllegalStateException("The single paid Staff expired before seven clips completed; no energy refill permitted");
        if(latest.selection()!=2)throw new IllegalStateException("Staff selection changed during segment");
    }
    // Tracking hides a body at its source deadline before the next server Post may
    // clear the host action. Wait for busy=0 in that gap; an actual idle28 is ready.
    private static boolean idle(State s){return s.action()==28||s.action()==0&&s.busy()==0;}
    private boolean witnessed(Accepted a){return skin.stream().anyMatch(r->Objects.equals(r.get("identity"),a.identity()))
        &&mesh.stream().anyMatch(r->Objects.equals(r.get("identity"),a.identity())&&Objects.equals(r.get("body_clip"),"arc/arc_staff_attack_"+a.source().toLowerCase()));}
    /** Call only from the parent's real EmoteAnimation.get3DTransform RETURN witness.
     * The source's completed clip identity must have been captured at actual motionFrame RETURN. */
    public static void actualSkinConsumed(Map<String,Object> source,int actualClipIdentity,String bone,float[] rotation){
        var self=current;if(self==null||self.done||self.paidCast==0)return;
        if(!(source.get("actual_completed_clip_identity") instanceof Number clip)||clip.intValue()!=actualClipIdentity
                ||!(source.get("identity") instanceof Number identity)||GuardianActionIdentity.cast(identity.longValue())!=self.paidCast)return;
        if(!Set.of("body","torso","rightArm").contains(bone)||rotation.length!=3)return;
        for(float value:rotation)if(!Float.isFinite(value)){self.failure="Nonfinite actual Staff skin";self.done=true;releaseInputs();self.releaseCContactMovement();return;}
        long tick=Minecraft.getInstance().level.getGameTime();String key=identity+":"+tick+":"+bone;
        if(!self.skinKeys.add(key))return;var row=new LinkedHashMap<String,Object>();row.put("identity",identity.longValue());row.put("actual_clip_identity",actualClipIdentity);
        row.put("bone",bone);row.put("client_tick",tick);row.put("rotation",rotation.clone());row.put("source",new LinkedHashMap<>(source));self.skin.add(row);
    }
    /** Invoked after original attach and each original vertex() have actually returned. */
    public static void actualMeshSubmitted(Map<String,Object> row){
        var self=current;if(self==null||self.done||self.paidCast==0)return;
        if(!(row.get("identity") instanceof Number identity)||GuardianActionIdentity.cast(identity.longValue())!=self.paidCast
                ||!(row.get("vertex_returns") instanceof Number vertices)||vertices.intValue()<=0
                ||!Boolean.TRUE.equals(row.get("same_socket_vertex_matrix"))||!Boolean.TRUE.equals(row.get("world_pass")))return;
        String key=identity+":"+row.get("render_frame");if(self.meshKeys.add(key))self.mesh.add(new LinkedHashMap<>(row));
    }
    /** Test-addon RETURN probe only; never invokes an input or changes contact. */
    public static void actualStaffSupportRead(Map<String,Object> row){
        var self=current;if(self!=null&&!self.done&&self.paidCast>0)self.supportReads.add(new LinkedHashMap<>(row));
    }
    private Map<String,Object> selectorRead(Accepted publication,boolean grounded,boolean transientFlag){
        var input=inputs.stream().filter(row->row.get("step") instanceof Number step&&step.intValue()==publication.step()).findFirst().orElse(Map.of());
        String expectedInput=grounded?"C":"LEFT";int expectedSlot=grounded?2:5;
        if(!expectedInput.equals(input.get("actual_input"))||!Objects.equals(input.get("normal_input_ordinal"),publication.step()+1)
            ||!(input.get("expected_next_staff_request_sequence") instanceof Number expectedSequence))return Map.of();
        for(var row:actualSupportReads)if("staffRequest".equals(row.get("helper_caller"))
                &&Objects.equals(row.get("owner_id"),Minecraft.getInstance().player.getId())
                &&Objects.equals(row.get("owner_uuid"),Minecraft.getInstance().player.getUUID().toString())
                &&Boolean.TRUE.equals(row.get("staff_request_return_observed"))&&Objects.equals(row.get("request_slot"),expectedSlot)
                &&Objects.equals(row.get("request_state_identity"),row.get("request_state_identity_at_return"))&&!row.containsKey("request_probe_error")
                &&row.get("raw_paid_F_identity") instanceof Number paid&&paid.longValue()==paidIdentity
                &&row.get("staff_request_sequence") instanceof Number sequence&&sequence.longValue()==expectedSequence.longValue()
                &&row.get("server_tick") instanceof Number tick&&tick.longValue()==publication.start()
                &&row.get("before_identity") instanceof Number prior&&GuardianActionIdentity.cast(prior.longValue())==paidCast
                &&Objects.equals(row.get("after_action"),publication.action())
                &&row.get("after_identity") instanceof Number actual&&actual.longValue()==publication.identity()
                &&row.get("after_start") instanceof Number start&&start.longValue()==publication.start()
                &&Objects.equals(row.get("support_return"),grounded)&&Objects.equals(row.get("on_ground"),grounded)
                &&Objects.equals(row.get("floor_block_collision"),grounded)
                &&(!transientFlag||Boolean.FALSE.equals(row.get("vertical_collision_below")))){
            var proof=new LinkedHashMap<>(row);proof.put("associated_input",input);proof.put("associated_publication",publication);
            proof.put("association","same actual staffRequest entry/helper RETURN/method RETURN, owner/raw-paid/request ordinal and published source packet; tick/pending reads excluded");return proof;
        }
        return Map.of();
    }
    public static boolean observing(){return current!=null&&!current.done&&current.paidCast>0;}
    public static boolean observing(ServerPlayer player){var local=Minecraft.getInstance().player;return observing()&&local!=null
        &&local.getId()==player.getId()&&local.getUUID().equals(player.getUUID());}
    public Map<String,Object> receipt(){var result=new LinkedHashMap<String,Object>();result.put("complete",done);result.put("failure",failure);
        result.put("all_logic_passed",done&&failure==null);result.put("paid_F_identity",paidIdentity);result.put("paid_cast",paidCast);
        result.put("expected_unique_sources",7);result.put("accepted",List.copyOf(accepted));result.put("checks",List.copyOf(checks));
        result.put("inputs",List.copyOf(inputs));result.put("server",List.copyOf(serverEvidence));result.put("actual_skin",List.copyOf(skin));result.put("actual_mesh",List.copyOf(mesh));
        result.put("initial_actual_idle_skin_and_mesh",List.copyOf(initialIdleWitnesses));result.put("first_mouse_waited_for_actual_idle_and_picture_writer",firstMouseReadyObserved);result.put("first_mouse_readiness",firstMouseReadiness);
        result.put("actual_staff_support_helper_reads",List.copyOf(actualSupportReads));result.put("actual_transient_ground_selector",transientGroundSelector);
        result.put("actual_airborne_selector",actualAirSelector);result.put("normal_input_send_is_not_server_selector_receipt",true);
        result.put("initial_actual_contact_transients",List.copyOf(initialContactTransients));result.put("initial_input_schedule_events",List.copyOf(initialInputScheduleEvents));
        result.put("initial_input_schedule",initialInputSchedule);result.put("actual_C_contact_input_fixture",List.copyOf(cContactInputFixture));
        result.put("visual_acceptance",false);result.put("GPU_visibility_verified",false);return result;}
    public void close(){releaseInputs();releaseCContactMovement();if(com.atlanticpho.destiny2mod.client.render.NativeSkillMeshRenderer.sustainedMeshProbe==ourContinuousMesh)com.atlanticpho.destiny2mod.client.render.NativeSkillMeshRenderer.sustainedMeshProbe=previousContinuousMesh;if(current==this)current=null;}
    private static Map<String,Object> stateMap(State s){var row=new LinkedHashMap<String,Object>();row.put("server_tick",s.tick());row.put("action",s.action());row.put("identity",s.identity());
        row.put("start",s.start());row.put("duration",s.duration());row.put("active",s.active());row.put("busy",s.busy());row.put("charge",s.charge());row.put("melee_cooldown",s.meleeCooldown());
        row.put("selection",s.selection());row.put("melee_choice",s.meleeChoice());row.put("support",s.support());row.put("position",List.of(s.x(),s.y(),s.z()));
        row.put("on_ground",s.onGround());row.put("vertical_collision_below",s.verticalCollisionBelow());row.put("floor_block_collision",s.floorBlockCollision());
        row.put("delta_movement",List.of(s.vx(),s.vy(),s.vz()));return row;}
}
