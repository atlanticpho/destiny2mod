package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.client.*;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/** Fresh, genuinely paid lifetimes. Setup occurs only between cases.
 * No tested action invokes FistsAbilities, a source sampler, a source gate,
 * a lifecycle callback or an energy setter. This remains a real-client test,
 * not proof of unvisited source predicates or visual/listening acceptance. */
public final class ArcNativeFistsCompleteClientSegment {
    public static final String FEATURE="arc_fists_complete_lifetime_actual_inputs_and_source_channels";
    public static final List<String> CASES=List.of("fists_paid_start_move_punch_slam_aftershock_natural_END",
        "fists_real_element_STOP_cleanup","fists_real_death_respawn_cleanup","fists_real_world_change_cleanup",
        "fists_airborne_request_landing_body_and_natural_END","fists_uninterrupted_natural_drain",
        "fists_shared_seismic_ground_air_hit_miss","seismic_C_ground_hit","seismic_C_ground_miss",
        "seismic_C_air_hit","seismic_C_air_miss");
    public interface Host {
        void server(Consumer<ServerPlayer> work);
        /** Idle Arc Titan, original selection0, exactly one full charge and a
         * normal stone floor. Only called between completed cases. */
        void fixture(int caseIndex,Consumer<ServerPlayer> ready);
        LivingEntity target(ServerPlayer owner);
        /** Real ordinary target placement only. Does not alter the caster,
         * its paid lifetime/energy/action, contact flags or source inputs. */
        void combatTarget(ServerPlayer owner,int stage);
        boolean capture(String label);
        /** Actual genericKill damage. No direct mod cancellation. */
        void kill(ServerPlayer owner);
        /** Actual Nether/Overworld DimensionTransition, with an ordinary
         * receiving floor. No direct mod lifecycle callback. */
        void transfer(ServerPlayer owner,boolean toNether);
    }
    record State(long tick,int owner,int playerObject,String uuid,String dimension,boolean alive,
        int charge,int active,int busy,int action,long actionIdentity,int selection,int target,String targetUuid,
        float targetHealth,double x,double y,double z,boolean ground,boolean sprinting,double movementSpeed,double jumpStrength,int bodyAction,int duration,int meleeCooldown,boolean collisionBelow,long actionStart){}
    private final Host host;private final ConcurrentLinkedQueue<State> queue=new ConcurrentLinkedQueue<>(),ready=new ConcurrentLinkedQueue<>();
    private final List<Map<String,Object>> results=new ArrayList<>();private final List<String> checks=new ArrayList<>();
    private final List<State> server=new ArrayList<>();private final List<Map<String,Object>> inputs=new ArrayList<>();
    private final Set<String> capturedSourceActions=new HashSet<>();
    private final List<Map<String,Object>> shoulderReturns=new ArrayList<>();
    private int shoulderRound;private long shoulderIdentity,shoulderStart;private boolean shoulderSkinSeen;
    private final int firstCase=Integer.getInteger("destiny2mod.fistsFirstCase",0);
    private final int endCase=Integer.getInteger("destiny2mod.fistsEndCase",CASES.size());
    private final ArcNativeFistsCompleteObserver observer;
    private State latest,baseline,movementStart;private Object originalClientPlayer,originalClientLevel;
    private int caseIndex,step,age,total,quiet;private long paidIdentity,paidStartTick=-1,lastCleanupFrame=-1;
    private float contactInitialHealth;private volatile boolean awaiting=true,done;private boolean worldBack;private String failure;
    private static volatile ArcNativeFistsCompleteClientSegment current;
    /** One real startup frame for stage-by-stage colour attribution; no source replay. */
    public static boolean startupLayerCaptureRequested(){
        var run=current;var mc=Minecraft.getInstance();
        if(run==null||run.done||mc.player==null)return false;
        if(Boolean.getBoolean("destiny2mod.fistsAwayLayers")||Boolean.getBoolean("destiny2mod.fistsBodyDrawReplay"))
            return run.caseIndex==5&&run.step==21&&run.age>=40;
        if(run.caseIndex!=4)return false;
        var frame=GuardianActionClient.motionFrame(mc.player,0);
        return frame!=null&&frame.definition().action()==10&&frame.sample().active()&&frame.sample().time()>=1;
    }
    public ArcNativeFistsCompleteClientSegment(Host host){
        if(current!=null)throw new IllegalStateException("Complete Fists segment already owns its input scope");
        if(firstCase<0||firstCase>=endCase||endCase>CASES.size())throw new IllegalArgumentException("Fists case range outside actual case table");
        caseIndex=firstCase;
        this.host=Objects.requireNonNull(host);observer=new ArcNativeFistsCompleteObserver();
        check(System.getProperty("destiny2mod.guardianFeedbackCandidate","").matches("[0-9a-fA-F]{64}"),"fresh actual candidate SHA is bound");
        check(System.getProperty("destiny2mod.guardianFeedbackPlanSha256","").matches("[0-9a-fA-F]{64}"),"fresh actual plan SHA is bound");
        current=this;release();fixture();
    }
    private void check(boolean value,String message){if(!value)throw new IllegalStateException(message);checks.add(message);}
    private State read(ServerPlayer p){var a=caseIndex>=7?GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.ARC):FistsAbilities.trackingAction(p);var t=host.target(p);
        return new State(p.level().getGameTime(),p.getId(),System.identityHashCode(p),p.getUUID().toString(),p.level().dimension().location().toString(),p.isAlive(),
            p.getData(ModAttachmentTypes.SUPER_CHARGE.get()),p.getData(ModAttachmentTypes.SUPER_ACTIVE.get()),p.getData(ModAttachmentTypes.ARC_BUSY.get()),
            a==null?0:a.action(),a==null?0:a.instance(),caseIndex>=7?ArcLoadout.melee(p).ordinal():ArcSuperSelection.selected(p),t==null?-1:t.getId(),t==null?"":t.getUUID().toString(),t==null?-1:t.getHealth(),p.getX(),p.getY(),p.getZ(),p.onGround(),p.isSprinting(),p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED),p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.JUMP_STRENGTH),a==null?0:a.bodyAction(),a==null?0:a.duration(),p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get()),p.verticalCollisionBelow,a==null?0:a.start());}
    private void fixture(){awaiting=true;host.fixture(caseIndex,p->{queue.clear();ready.add(read(p));});}
    private void go(int value){step=value;age=0;}
    private void noteInput(String key,boolean down,String method){inputs.add(Map.of("case",CASES.get(caseIndex),"key",key,"down",down,"method",method,
        "client_tick",Minecraft.getInstance().level==null?-1:Minecraft.getInstance().level.getGameTime(),"latest_server_tick",latest==null?-1:latest.tick(),"actual_frame",GuardianPoseSockets.frame()));}
    private void click(KeyMapping key,String name){KeyMapping.click(key.getKey());noteInput(name,true,"ordinary KeyMapping.click");}
    private void movement(boolean forward,boolean sprint){var mc=Minecraft.getInstance();mc.options.keyUp.setDown(forward);mc.options.keySprint.setDown(sprint);noteInput("forward",forward,"ordinary movement KeyMapping.setDown");noteInput("sprint",sprint,"ordinary sprint KeyMapping.setDown");}
    private void use(boolean down){Minecraft.getInstance().options.keyUse.setDown(down);noteInput("use / actual SuperClient slot6",down,"ordinary keyUse.setDown; no AbilityRequestPacket injected by fixture");}
    private static void release(){var mc=Minecraft.getInstance();mc.options.keyUp.setDown(false);mc.options.keyDown.setDown(false);mc.options.keyLeft.setDown(false);mc.options.keyRight.setDown(false);mc.options.keySprint.setDown(false);mc.options.keyJump.setDown(false);mc.options.keyShift.setDown(false);mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);AbilityClient.MELEE.setDown(false);SuperClient.SUPER.setDown(false);}
    public boolean preservesLifecycleScreen(){return !done&&caseIndex>=2;}
    public void tick(){if(done)return;try{
        if(++total>4200||++age>650)throw new IllegalStateException("Complete Fists timeout case="+caseIndex+" step="+step+" state="+latest);
        if(awaiting){var initial=ready.poll();if(initial==null)return;latest=baseline=initial;awaiting=false;server.clear();inputs.clear();paidIdentity=0;paidStartTick=-1;quiet=0;lastCleanupFrame=-1;worldBack=false;
            var mc=Minecraft.getInstance();originalClientPlayer=mc.player;originalClientLevel=mc.level;
            if(caseIndex<7)observer.begin(caseIndex,CASES.get(caseIndex),initial.uuid());
            check(initial.alive()&&initial.active()==0&&initial.busy()==0&&initial.charge()==FistsRules.CHARGE,"case "+caseIndex+" starts idle with one actual paid charge");
            if(caseIndex>=7){shoulderIdentity=0;shoulderSkinSeen=false;shoulderReturns.clear();NetworkHandler.sendToServer(new SkillSelectionPacket(GuardianSkillClient.elementalLoadout,3,0));noteInput("Seismic selection0",true,"ordinary SkillSelectionPacket before C");go(110);}
            else{NetworkHandler.sendToServer(new SkillSelectionPacket(GuardianSkillClient.elementalLoadout,0,0));noteInput("Fists selection0",true,"ordinary SkillSelectionPacket before paid F");go(0);}}
        host.server(p->queue.add(read(p)));for(State s;(s=queue.poll())!=null;){latest=s;server.add(s);}
        var mc=Minecraft.getInstance();if(mc.player==null||mc.level==null)return;
        if(caseIndex>=7){tickSeismic();return;}
        if(caseIndex==0||caseIndex==4||caseIndex==6){
            var frame=GuardianActionClient.motionFrame(mc.player,0);
            if(frame!=null&&frame.sample().active()&&frame.definition().action()==10){
                int interval=(int)frame.sample().time()/6;
                String key=caseIndex+":startup-interval:"+interval;
                if(interval>0&&!capturedSourceActions.contains(key)&&host.capture("fists-startup-"+caseIndex+"-source-tick-"+(interval*6)))capturedSourceActions.add(key);
            }
            if(frame!=null&&frame.sample().active()&&frame.definition().action()==11){
                int interval=(int)frame.sample().time()/4;
                String key=caseIndex+":"+shoulderRound+":shoulder-interval:"+interval;
                if(interval>0&&!capturedSourceActions.contains(key)&&host.capture("fists-shoulder-"+caseIndex+"-round-"+shoulderRound+"-source-tick-"+(interval*4)))capturedSourceActions.add(key);
                if(caseIndex==6&&step==83){
                    int selected=NativeTitanDashAnimations.seismicAction(shoulderRound<2);
                    check(frame.definition().clip().equals(NativeTitanDashAnimations.action(selected).clip()),"actual rendered shoulder uses the accepted ground/air source clip in round "+shoulderRound);
                    if(!shoulderSkinSeen)shoulderReturns.add(Map.of("round",shoulderRound,"clip",frame.definition().clip(),"source_time",frame.sample().time(),"frame",GuardianPoseSockets.frame()));
                    shoulderSkinSeen=true;
                }
            }
            if(frame!=null&&frame.sample().active()&&frame.sample().time()>=1&&!frame.definition().clip().isEmpty()&&frame.definition().action()!=13){
                String clip=frame.definition().clip(),key=caseIndex+":"+frame.definition().action()+":"+clip;
                if(!capturedSourceActions.contains(key)&&host.capture("fists-native-"+caseIndex+"-action-"+frame.definition().action()+"-"+clip.substring(Math.max(0,clip.length()-4))))capturedSourceActions.add(key);
            }
        }
        if(step==0){if(age<10||GuardianSkillClient.element()!=GuardianElement.ARC||latest.selection()!=0||SuperClient.selection()!=0||latest.charge()!=FistsRules.CHARGE||SuperClient.charge()!=FistsRules.CHARGE||mc.screen!=null)return;
            // Let the shader pack's startup title expire before judging poses.
            if(caseIndex==firstCase&&(Boolean.getBoolean("destiny2mod.fistsBodyDrawReplay")||Boolean.getBoolean("destiny2mod.fistsBodyVisualSequence"))&&age<300)return;
            click(SuperClient.SUPER,"F");go(1);return;}
        if(step==1){var start=observer.paidStart();if(start==null||latest.active()<=0)return;
            check(latest.charge()<FistsRules.CHARGE&&(latest.action()==10||latest.action()==13),"ordinary F actually spent the one server budget and entered Fists authority");
            paidIdentity=start.paidIdentity();paidStartTick=start.serverTick();check(GuardianActionIdentity.cast(latest.actionIdentity())==GuardianActionIdentity.cast(paidIdentity),"current server action belongs to the exact paid F parent");
            go(2);return;}
        if(step==2){if(latest.action()!=13||latest.active()<=0||age<25)return;
            check(Math.abs(latest.movementSpeed()-baseline.movementSpeed()*(1+FistsRules.SPEED_BONUS))<1e-6,"actual Fists owner receives its movement multiplier");
            check(Math.abs(latest.jumpStrength()-baseline.jumpStrength()-FistsRules.JUMP_BONUS)<1e-6,"actual Fists owner receives its jump enhancement");
            if(!host.capture("fists-complete-"+caseIndex+"-actual-paid-idle"))return;go(3);return;}
        if(step==3){if(!ArcIntegrationClientSmoke.imageWritesIdle())return;if(caseIndex==6){shoulderRound=0;go(80);}else if(caseIndex==0){movementStart=latest;observer.movementInput("walk_forward");movement(true,false);go(10);}else if(caseIndex==4){host.server(p->{host.combatTarget(p,1);ready.add(read(p));});go(14);}else if(caseIndex==5){
            if(Boolean.getBoolean("destiny2mod.fistsBodyVisualSequence")){
                movementStart=latest;observer.movementInput("leave_cast_ground");movement(true,true);go(22);
            }else go(21);
        }else go(30);return;}
        if(step==80){
            if(latest.action()!=13||!latest.ground()||!mc.player.onGround())return;
            shoulderIdentity=0;shoulderSkinSeen=false;
            host.server(p->{host.combatTarget(p,shoulderRound==0?0:2);ready.add(read(p));});go(81);return;
        }
        if(step==81){var target=ready.poll();if(target==null)return;latest=target;contactInitialHealth=target.targetHealth();
            check(latest.active()>FistsRules.PUNCH_COST+22,"same paid super funds shoulder round "+shoulderRound);
            if(shoulderRound>=2){mc.options.keyJump.setDown(true);noteInput("jump",true,"ordinary jump before airborne shoulder");go(82);}
            else{mc.options.keyAttack.setDown(true);noteInput("LMB",true,"ordinary grounded shoulder input");go(83);}return;
        }
        if(step==82){if(latest.ground()||mc.player.onGround())return;
            mc.options.keyJump.setDown(false);
            if(shoulderRound==2){host.server(p->{host.combatTarget(p,3);ready.add(read(p));});go(84);return;}
            mc.options.keyAttack.setDown(true);noteInput("LMB",true,"ordinary shoulder after both server/client report airborne");go(83);return;
        }
        if(step==84){var target=ready.poll();if(target!=null){latest=target;contactInitialHealth=target.targetHealth();}
            if(latest.target()<0||mc.level.getEntity(latest.target())==null)return;
            check(!latest.ground()&&!mc.player.onGround(),"real jump remains airborne when the stationary airborne contact target is visible");
            var actualTarget=mc.level.getEntity(latest.target());var eye=mc.player.getEyePosition();
            var centre=actualTarget.getBoundingBox().getCenter();var delta=centre.subtract(eye);
            float yaw=(float)Math.toDegrees(Math.atan2(-delta.x,delta.z));
            float pitch=(float)-Math.toDegrees(Math.atan2(delta.y,delta.horizontalDistance()));
            // Jump elevation continues while the target spawn crosses the network.
            // Aim through the ordinary view input, not a target/owner relocation.
            mc.player.turn(net.minecraft.util.Mth.wrapDegrees(yaw-mc.player.getYRot())/.15,
                    (pitch-mc.player.getXRot())/.15);
            inputs.add(Map.of("input","aim_at_stationary_air_target","eye",List.of(eye.x,eye.y,eye.z),
                    "target_centre",List.of(centre.x,centre.y,centre.z),"target_box",actualTarget.getBoundingBox().toString(),
                    "yaw",mc.player.getYRot(),"pitch",mc.player.getXRot(),"target_moved",false));
            go(85);return;
        }
        if(step==85){
            // Let the normal movement packet publish that view before the attack.
            if(age<2)return;
            check(!latest.ground()&&!mc.player.onGround(),"aimed shoulder request still has actual airborne support state");
            mc.options.keyAttack.setDown(true);noteInput("LMB",true,"ordinary airborne shoulder after actual target aim and normal view publication");go(83);return;
        }
        if(step==83){
            if(age>=2)mc.options.keyAttack.setDown(false);
            if(latest.action()==11){
                int selected=NativeTitanDashAnimations.seismicAction(shoulderRound<2);
                check(latest.bodyAction()==selected&&latest.duration()==NativeTitanDashAnimations.action(selected).duration(),"server accepted source body and lifetime for round "+shoulderRound);
                if(shoulderIdentity==0){shoulderStart=latest.actionStart();movement(shoulderRound%2==0,false);}
                shoulderIdentity=latest.actionIdentity();
            }
            if(shoulderIdentity==0||latest.action()!=13)return;
            boolean expectedHit=shoulderRound%2==0;
            check(observer.actualAcceptedContactIdentity(shoulderIdentity)==expectedHit,"exact shoulder action contact matches hit/miss round "+shoulderRound);
            if(expectedHit)check(latest.targetHealth()<contactInitialHealth,"shoulder round actually damaged its target "+shoulderRound);
            check(shoulderSkinSeen,"actual client sampled shoulder round "+shoulderRound);
            long returnedAt=latest.actionStart()-shoulderStart;
            int expectedReturn=shoulderRound==0?16:shoulderRound==1?22:17;
            check(Math.abs(returnedAt-expectedReturn)<=1,"actual server shoulder recovery follows input and source event in round "+shoulderRound+": "+returnedAt);
            movement(false,false);host.capture("fists-shoulder-"+caseIndex+"-round-"+shoulderRound+"-returned-locomotion");
            shoulderReturns.add(Map.of("round",shoulderRound,"action_identity",shoulderIdentity,"expected_hit",expectedHit,"actual_contact",observer.actualAcceptedContactIdentity(shoulderIdentity),"movement_held",expectedHit,"actual_return_ticks",returnedAt));
            if(++shoulderRound<4)go(80);else go(20);return;
        }
        if(step==22){
            if(distance(latest,movementStart)<24)return;
            check(GuardianActionIdentity.cast(latest.actionIdentity())==GuardianActionIdentity.cast(paidIdentity),"moving trail observation retains paid cast after leaving original ground");
            // Keep the view direction while crossing it with ordinary strafe
            // input. Forward movement leaves the trail behind the camera.
            movement(false,false);mc.options.keyRight.setDown(true);
            observer.movementInput("strafe_right_trail_away_from_cast_ground");go(24);return;
        }
        if(step==24){
            if(age%4==0&&age<=28)host.capture("fists-body-away-moving-trail-tick-"+age);
            if(age<28)return;
            mc.options.keyRight.setDown(false);movement(false,false);observer.movementInput("stop_away_from_cast_ground");go(23);return;
        }
        if(step==23){
            if(age<12||!latest.ground()||mc.player.getDeltaMovement().horizontalDistanceSqr()>.0001)return;
            check(distance(latest,movementStart)>=24,"ordinary W/sprint moved the same paid actor at least24 blocks away from its cast ground before stationary body observation");
            check(GuardianActionIdentity.cast(latest.actionIdentity())==GuardianActionIdentity.cast(paidIdentity),"leaving the cast ground retained the same paid super");
            inputs.add(Map.of("observation","stationary_away_from_cast_ground","cast_ground",List.of(movementStart.x(),movementStart.y(),movementStart.z()),
                "actual_stopped_position",List.of(latest.x(),latest.y(),latest.z()),"actual_horizontal_distance",distance(latest,movementStart),"teleported",false,"ground_effects_suppressed",false));
            observer.movementInput("idle_away_from_cast_ground");go(21);return;
        }
        if(step==10){if(age==4)host.capture("fists-motion-walk-forward");if(age<12)return;check(distance(latest,movementStart)>.04,"normal W caused actual server displacement during the same paid cast");movementStart=latest;observer.movementInput("sprint_forward");movement(true,true);go(11);return;}
        if(step==11){
            if(age==4)host.capture("fists-motion-sprint");
            if(age==5){mc.player.turn(0,80);noteInput("look during sprint",true,"actual LocalPlayer.turn; source view velocity is observed, not injected");}
            if(age==8)host.capture("fists-motion-sprint-looking");
            if(age==9)mc.player.turn(0,-80);
            if(age<12)return;check(server.stream().anyMatch(s->s.tick()>=movementStart.tick()&&s.sprinting())&&distance(latest,movementStart)>.04,"normal sprint key caused actual server sprinting and displacement during the same paid cast");movement(false,false);go(70);return;}
        if(step>=70&&step<=76){
            var options=mc.options;
            if(age==1){
                options.keyUp.setDown(false);options.keyDown.setDown(step==71);
                options.keyLeft.setDown(step==72||step==75);options.keyRight.setDown(step==73);
                options.keyShift.setDown(step==74||step==75);
                observer.movementInput(List.of("stop","walk_back","strafe_left","strafe_right","crouch_idle","crouch_left","resume_idle").get(step-70));
                movementStart=latest;
            }
            if(age==5)host.capture("fists-motion-"+List.of("stop","back","left","right","crouch-idle","crouch-left","resume").get(step-70));
            if(age<12)return;
            if(step<76){go(step+1);return;}
            options.keyJump.setDown(true);observer.movementInput("ordinary_jump");go(77);return;
        }
        if(step==77){
            if(mc.player.onGround())return;
            mc.options.keyJump.setDown(false);go(78);return;
        }
        if(step==78){
            if(!mc.player.onGround()||!latest.ground())return;
            observer.movementInput("post_jump");
            host.server(p->{host.combatTarget(p,0);ready.add(read(p));});go(12);return;
        }
        if(step==12){var target=ready.poll();if(target!=null){latest=target;contactInitialHealth=target.targetHealth();}
            if(latest.action()!=13||latest.target()<0||!(mc.level.getEntity(latest.target())instanceof LivingEntity actualTarget)||!actualTarget.getUUID().toString().equals(latest.targetUuid())||age<4)return;
            check(latest.active()>FistsRules.PUNCH_COST+FistsRules.PUNCH,"same original paid energy can fund normal LMB shoulder");mc.options.keyAttack.setDown(true);noteInput("LMB held",true,"ordinary keyAttack.setDown");go(13);return;}
        if(step==13){if(age>=16)mc.options.keyAttack.setDown(false);if(!observer.fact(NativeFistsHostFactPacket.CONTACT,11)||age<16||latest.action()!=13)return;
            check(server.stream().filter(s->s.action()==11).map(State::actionIdentity).distinct().count()==1,"held LMB cannot restart or repay an unfinished shoulder");
            check(latest.targetHealth()<contactInitialHealth,"real LMB shoulder contact actually damaged the ordinary target");
            host.capture("fists-complete-actual-shoulder-contact");check(observer.samePaidAction(11),"real shoulder action11 retained the one paid parent");
            host.server(p->{host.combatTarget(p,1);ready.add(read(p));});go(14);return;}
        if(step==14){var target=ready.poll();if(target!=null)latest=target;
            if(latest.action()!=13||latest.target()<0||mc.level.getEntity(latest.target())==null||age<5)return;
            check(latest.active()>FistsRules.SLAM_COST+FistsRules.SLAM,"same original paid energy can fund normal-use slam");
            float before=mc.player.getXRot();mc.player.setXRot(35f);inputs.add(Map.of("normal_MC_view_input_pitch_before",before,"normal_MC_view_input_pitch_after",35f,"server_tick",latest.tick(),"source_sampler_called",false));
            if(caseIndex==4){mc.options.keyJump.setDown(true);noteInput("jump",true,"ordinary keyJump.setDown before the heavy request");go(17);}else{use(true);go(15);}return;}
        if(step==17){if(latest.ground()||mc.player.onGround())return;
            mc.options.keyJump.setDown(false);noteInput("jump",false,"ordinary keyJump release after actual server airborne state");use(true);go(15);return;}
        if(step==15){if(age>=2)use(false);if(!observer.samePaidAction(12))return;use(false);go(16);return;}
        if(step==16){if(!observer.fact(NativeFistsHostFactPacket.LAUNCHED,12)||!observer.fact(NativeFistsHostFactPacket.LANDED,12)||observer.factCount(NativeFistsHostFactPacket.AFTERSHOCK)<3||!observer.actualAcceptedContact(12))return;
            check(observer.airborneHeavyRequest()==(caseIndex==4),"heavy request carries the actual expected ground/airborne server predicate");
            if(!host.capture("fists-complete-"+caseIndex+"-actual-landed-aftershocks"))return;check(observer.factCount(NativeFistsHostFactPacket.AFTERSHOCK)==3,"actual landed slam published all three ordinary server aftershocks");
            check(observer.actualAcceptedContact(12),"actual slam/aftershock damaged a real contact target with authoritative damageAccepted=true");go(20);return;}
        if(step==20){if(latest.active()>0||!observer.fact(NativeFistsHostFactPacket.NATURAL_END,-1))return;
            if(!host.capture("fists-complete-"+caseIndex+"-actual-natural-END-tail"))return;check(!observer.fact(NativeFistsHostFactPacket.HARD_STOP,-1),"nominal case reached actual natural END without fixture cancellation");go(100);return;}
        if(step==21){
            if(Boolean.getBoolean("destiny2mod.fistsBodyVisualSequence")&&age%3==0&&age<=180
                    &&(!Boolean.getBoolean("destiny2mod.fistsExternalRecording")||age==3))
                host.capture("fists-body-away-from-cast-stationary-tick-"+age);
            if(Boolean.getBoolean("destiny2mod.fistsBodyDrawReplay")&&age%20==0&&age<=180)
                host.capture("fists-body-sustain-tick-"+age);
            if(latest.active()>0)return;
            check(observer.fact(NativeFistsHostFactPacket.NATURAL_END,-1),"uninterrupted super ends naturally");
            var active=server.stream().filter(s->s.active()>0).toList();
            long expiry=active.getFirst().tick()+active.getFirst().active();
            check(active.stream().allMatch(s->s.tick()+s.active()==expiry),"natural drain has exactly one tick owner and no hidden deductions");
            check(active.stream().allMatch(s->s.action()==10||s.action()==13),"idle energy case has no paid attack");
            check(expiry-paidStartTick==FistsRules.DURATION-1||expiry-paidStartTick==FistsRules.DURATION,"natural lifetime matches its declared full budget within tick admission order");
            go(100);return;
        }
        if(step==30){check(latest.tick()-paidStartTick<FistsRules.DURATION,"lifecycle action is before original natural expiry");
            if(caseIndex==1){NetworkHandler.sendToServer(new GuardianLoadoutRequest(GuardianLoadoutRequest.ELEMENT,0,GuardianElement.SOLAR.ordinal()));noteInput("element SOLAR",true,"ordinary GuardianLoadoutRequest");go(31);}
            else if(caseIndex==2){host.server(host::kill);noteInput("actual genericKill",true,"ordinary server damage; no mod cancellation");go(40);}
            else{host.server(p->host.transfer(p,true));noteInput("actual Nether transition",true,"real DimensionTransition; no mod lifecycle callback");go(50);}return;}
        if(step==31){if(GuardianSkillClient.element()!=GuardianElement.SOLAR||latest.active()!=0||!observer.fact(NativeFistsHostFactPacket.HARD_STOP,-1))return;check(!observer.fact(NativeFistsHostFactPacket.NATURAL_END,-1),"real element change used STOP rather than natural END");go(100);return;}
        if(step==40){if(latest.alive()||mc.player.isAlive()||!(mc.screen instanceof net.minecraft.client.gui.screens.DeathScreen death))return;
            var buttons=death.children().stream().filter(x->x instanceof net.minecraft.client.gui.components.Button b&&b.active&&b.getMessage().getContents()instanceof net.minecraft.network.chat.contents.TranslatableContents t&&t.getKey().equals("deathScreen.respawn")).toList();
            if(buttons.isEmpty())return;check(buttons.size()==1,"real DeathScreen presents one actual enabled respawn button");((net.minecraft.client.gui.components.Button)buttons.getFirst()).onPress();noteInput("respawn",true,"actual DeathScreen button onPress sends PERFORM_RESPAWN");go(41);return;}
        if(step==41){if(!latest.alive()||!mc.player.isAlive()||mc.player==originalClientPlayer||latest.playerObject()==baseline.playerObject()||mc.screen!=null)return;
            check(latest.uuid().equals(baseline.uuid())&&latest.active()==0,"real respawn replaced client/server actor objects and did not restore old super energy");go(100);return;}
        if(step==50){if(!latest.dimension().equals("minecraft:the_nether")||!mc.level.dimension().location().toString().equals("minecraft:the_nether")||mc.level==originalClientLevel)return;
            if(age<5)return;check(latest.active()==0,"actual receiving world discarded the old active paid state");host.server(p->host.transfer(p,false));worldBack=true;go(51);return;}
        if(step==51){if(!worldBack||!latest.dimension().equals("minecraft:overworld")||!mc.level.dimension().location().toString().equals("minecraft:overworld")||mc.level==originalClientLevel||mc.screen!=null)return;
            check(latest.active()==0,"actual Overworld return has no revived old paid energy");go(100);return;}
        if(step==100){var cleanup=observer.lastCleanup();if(cleanup==null)return;long frame=((Number)cleanup.get("actual_frame")).longValue();if(frame==lastCleanupFrame)return;lastCleanupFrame=frame;
            quiet=Boolean.TRUE.equals(cleanup.get("all_observed_owner_resources_released"))&&latest.active()==0?quiet+1:0;
            if(quiet<3||observer.pendingReads()!=0)return;
            check(Math.abs(latest.movementSpeed()-baseline.movementSpeed())<1e-6&&Math.abs(latest.jumpStrength()-baseline.jumpStrength())<1e-6,"ending the actual Fists owner restores both mobility attributes");completeCase();}
    }catch(Throwable error){failure=error.toString();done=true;release();observer.failure(failure);}}
    /** Ordinary sprint, jump and C; each standalone melee gets its own idle fixture. */
    private void tickSeismic(){var mc=Minecraft.getInstance();boolean air=caseIndex>=9,hit=(caseIndex-7)%2==0;
        int expected=NativeTitanDashAnimations.seismicAction(!air);
        var frame=GuardianActionClient.motionFrame(mc.player,0);
        if(frame!=null&&frame.sample().active()&&NativeTitanDashAnimations.seismic(frame.definition().action())){
            if(!shoulderSkinSeen)shoulderReturns.add(Map.of("action",frame.definition().action(),"expected_action",expected,"clip",frame.definition().clip(),"source_time",frame.sample().time(),"actual_frame",GuardianPoseSockets.frame(),"client_ground",mc.player.onGround(),"client_collision_below",mc.player.verticalCollisionBelow));
            check(frame.definition().action()==expected&&frame.definition().clip().equals(NativeTitanDashAnimations.action(expected).clip()),"ordinary C renders its actual support-selected Seismic clip: observed="+frame.definition()+", expected="+expected+", latest="+latest);
            shoulderSkinSeen=true;int interval=(int)frame.sample().time()/4;
            String key=caseIndex+":C:"+interval;
            if(interval>0&&!capturedSourceActions.contains(key)&&host.capture("seismic-C-case-"+caseIndex+"-source-tick-"+(interval*4)))capturedSourceActions.add(key);
        }
        if(step==110){if(age<(caseIndex==firstCase?300:10)||mc.screen!=null||latest.selection()!=0||latest.active()!=0||latest.meleeCooldown()!=0)return;
            movementStart=latest;movement(true,true);go(111);return;}
        if(step==111){if(age<ArcAbilityRules.SPRINT_TICKS+10)return;
            check(latest.sprinting()&&distance(latest,movementStart)>2,"ordinary sprint actually moved before charged C");
            if(air){mc.options.keyJump.setDown(true);noteInput("jump",true,"ordinary jump while sprint remains held");go(112);}
            else{host.server(p->{host.combatTarget(p,hit?0:2);ready.add(read(p));});go(113);}return;}
        if(step==112){if(latest.ground()||mc.player.onGround())return;
            mc.options.keyJump.setDown(false);host.server(p->{host.combatTarget(p,hit?3:2);ready.add(read(p));});go(113);return;}
        if(step==113){var target=ready.poll();if(target==null)return;latest=target;contactInitialHealth=target.targetHealth();
            check((!latest.ground())==air&&(!mc.player.onGround())==air,"C is requested in actual intended ground/air state");
            click(AbilityClient.MELEE,"C");go(114);return;}
        if(step==114){if(NativeTitanDashAnimations.seismic(latest.action())){
                check(latest.action()==expected&&latest.bodyAction()==expected&&latest.duration()==NativeTitanDashAnimations.action(expected).duration(),"server C selects original Seismic body and lifetime");
                if(shoulderIdentity==0){shoulderIdentity=latest.actionIdentity();shoulderStart=latest.actionStart();movement(hit,false);}
            }
            // Authority.tracking retains the accepted publication for identity;
            // its presence is not evidence that gameplay or body playback is active.
            if(shoulderIdentity==0||latest.busy()!=0||age<25||frame!=null&&frame.sample().active())return;
            check(shoulderSkinSeen&&latest.meleeCooldown()>0,"ordinary C pays melee cooldown and reaches actual client body sampling");
            check(latest.active()==0&&latest.charge()==FistsRules.CHARGE,"small Seismic never consumes super energy");
            check(hit?latest.targetHealth()<contactInitialHealth:latest.target()<0,"real standalone Seismic hit/miss fixture result");
            check(hit?latest.meleeCooldown()>ArcAbilityRules.missCooldown():latest.meleeCooldown()<=ArcAbilityRules.missCooldown(),"server hit/miss cooldown follows real dash resolution");
            if(!air&&hit){
                var retired=server.stream().filter(s->s.tick()>shoulderStart&&s.actionIdentity()!=shoulderIdentity&&s.busy()==0).findFirst().orElseThrow();
                check(Math.abs(retired.tick()-shoulderStart-16)<=1,"held ordinary movement retires C on source recovery event, before full22-tick clip");
            }
            release();var row=new LinkedHashMap<String,Object>();row.put("case",CASES.get(caseIndex));row.put("actual_action_identity",shoulderIdentity);row.put("actual_body_returns",List.copyOf(shoulderReturns));row.put("server",List.copyOf(server));row.put("normal_inputs",List.copyOf(inputs));row.put("gameplay_checks",List.copyOf(checks));row.put("complete",true);row.put("all_logic_passed",true);row.put("visual_acceptance",false);row.put("source_execution_coverage","ordinary C admission, selected body, cost, damage/miss and retirement only; not full VFX/audio acceptance");
            ArcNativeStandaloneReceipt.save("fists-complete-case-"+caseIndex,row);results.add(Map.copyOf(row));advanceCase();
        }
    }
    private static double distance(State a,State b){return Math.hypot(a.x()-b.x(),a.z()-b.z());}
    private void completeCase(){release();var raw=observer.result();var row=new LinkedHashMap<String,Object>();row.put("case",CASES.get(caseIndex));row.put("actual_paid_identity",paidIdentity);row.put("server",List.copyOf(server));row.put("normal_inputs",List.copyOf(inputs));row.put("raw_source_observer",raw);
        row.put("gameplay_checks",List.copyOf(checks));if(caseIndex==6)row.put("actual_shoulder_branches",List.copyOf(shoulderReturns));row.put("complete",true);row.put("gameplay_logic_passed",true);row.put("source_execution_complete",raw.get("source_execution_complete"));row.put("gpu_readback_diagnostic_complete",raw.get("gpu_readback_diagnostic_complete"));row.put("appearance_review",raw.get("appearance_review"));row.put("all_logic_passed",Boolean.TRUE.equals(raw.get("source_execution_complete")));
        ArcNativeStandaloneReceipt.save("fists-complete-case-"+caseIndex,row);
        row.remove("raw_source_observer");row.put("raw_source_receipt","fists-complete-case-"+caseIndex+"-terminal.json");results.add(Map.copyOf(row));
        advanceCase();}
    private void advanceCase(){if(++caseIndex==endCase){done=true;observer.finish();return;}step=0;age=0;fixture();}
    public boolean done(){return done;}
    public Map<String,Object> receipt(){var r=new LinkedHashMap<String,Object>();r.put("case",FEATURE);r.put("complete",done&&results.size()==endCase-firstCase);r.put("all_logic_passed",done&&failure==null&&results.size()==endCase-firstCase&&results.stream().allMatch(x->Boolean.TRUE.equals(x.get("all_logic_passed"))));r.put("failure",failure);r.put("required_cases",CASES.subList(firstCase,endCase));var excluded=new ArrayList<>(CASES.subList(0,firstCase));excluded.addAll(CASES.subList(endCase,CASES.size()));r.put("excluded_cases",excluded);r.put("actual_results",List.copyOf(results));r.put("unattempted_cases",CASES.subList(Math.min(caseIndex+(failure==null?0:1),endCase),endCase));
        if(failure!=null){r.put("failed_case",caseIndex<CASES.size()?CASES.get(caseIndex):"terminal");r.put("failed_case_server",List.copyOf(server));r.put("failed_case_inputs",List.copyOf(inputs));if(caseIndex<7)r.put("failed_case_observer",observer.result());if(caseIndex>=6){r.put("failed_shoulder_round",shoulderRound);r.put("actual_shoulder_branches",List.copyOf(shoulderReturns));}}
        r.put("fresh_paid_casts_required",endCase-firstCase);r.put("fresh_paid_super_casts_required",Math.max(0,Math.min(7,endCase)-firstCase));r.put("ordinary_C_casts_required",Math.max(0,endCase-Math.max(7,firstCase)));r.put("old_phase52_standing_is_full_skill_evidence",false);r.put("source_conditional_branches",observer.sourceCensus());r.put("unvisited_source_predicates_are_not_passed",true);r.put("visual_acceptance",false);r.put("audible_acceptance",false);return r;}
    public void failed(Throwable error){if(failure==null)failure=error.toString();done=true;release();observer.failure(failure);}
    public void close(){release();observer.finish();if(current==this)current=null;}
    public static void completedRenderFrame(){var s=current;if(s!=null&&!s.done&&s.caseIndex<7)s.observer.frame();}
    public static void received(NativeFistsHostFactPacket p){var s=current;if(s!=null&&!s.done&&!s.awaiting)s.observer.received(p);}
    public static void pcmReturned(Object stream,java.nio.ByteBuffer returned){var s=current;if(s!=null&&!s.done&&!s.awaiting)s.observer.pcmReturned(stream,returned);}
    public static boolean stationaryBodyObservation(){
        var s=current;return s!=null&&!s.done&&s.caseIndex==5&&s.step==21&&s.age>=10;
    }
    public static ArcNativeFistsCompleteObserver observer(){var s=current;return s==null||s.done||s.awaiting||s.caseIndex>=7?null:s.observer;}
}
