package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.client.*;
import com.atlanticpho.destiny2mod.client.animation.*;
import com.atlanticpho.destiny2mod.client.mobility.EmoteClient;
import com.atlanticpho.destiny2mod.client.render.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.server.level.ServerPlayer;

/** Actual F and movement key mappings. Source direction/speed selection remains the
 * declared MC displacement adapter; this does not claim recovery of B219A354. */
public final class ArcNativeStaffTravelClientSegment {
    public static final String FEATURE="arc_staff_native_travel_actual_input_skin_mesh";
    private static final boolean MATERIAL_GUARD=Boolean.getBoolean("destiny2mod.staffMaterialGuard");
    private static final boolean NAMED_HISTORY=Boolean.getBoolean("destiny2mod.staffNamedHistory");
    private static final boolean NATURAL_EXHAUSTION=Boolean.getBoolean("destiny2mod.staffNaturalExhaustion");
    private static final boolean ALL_COMBOS=Boolean.getBoolean("destiny2mod.staffAllCombos");
    private static final boolean CLOSEOUT=Boolean.getBoolean("destiny2mod.staffCloseout");
    public enum Fixture { GROUND_CHARGE, BLOCKED, AIR_12, WATER, DRY_RETURN, MAUL, HAMMER, DAYBREAK }
    private final List<Map<String,Object>> compatibility=new ArrayList<>(),handoffs=new ArrayList<>(),sharedDraws=new ArrayList<>(),solarResults=new ArrayList<>();
    private int solarIndex,solarIdleAction;private long solarCast;
    private final Set<String> closeoutPhotos=new HashSet<>();
    private static final long[] SOLAR_HASHES={2747500760L,2747500761L,2274196886L};
    public interface Host {
        void server(Consumer<ServerPlayer> work);
        /** GROUND_CHARGE prepares idle Arc Hunter, one charge, food20, empty hands,
         * floor and no nearby entities. BLOCKED places an ordinary solid front wall
         * and teleports the same paid actor against it; do not top up, change ability
         * state, force contact/onGround or call any source sampler. */
        void fixture(Fixture kind,Consumer<ServerPlayer> ready);
    }
    private record Step(String name,boolean up,boolean down,boolean left,boolean right,boolean sprint,float turnPerTick){}
    private static final List<Step> STEPS=List.of(
        new Step("W_walk",true,false,false,false,false,0),new Step("S_walk",false,true,false,false,false,0),
        new Step("A_walk",false,false,true,false,false,0),new Step("D_walk",false,false,false,true,false,0),
        new Step("W_D_diagonal",true,false,false,true,false,0),new Step("S_A_diagonal",false,true,true,false,false,0),
        new Step("W_sprint",true,false,false,false,true,0),new Step("W_turn",true,false,false,false,false,6),
        new Step("A_turn",false,false,true,false,false,-3));
    private record State(long tick,int action,long identity,long start,int active,int charge,int selection,boolean support,boolean sprint,
        String element,double x,double y,double z,int classCooldown,int nativeAction,long nativeIdentity){}
    private record Skin(Object clip,long frame,int step,String kind,Map<String,Object> source){}
    private final Host host;
    private final ConcurrentLinkedQueue<State> queue=new ConcurrentLinkedQueue<>(),ready=new ConcurrentLinkedQueue<>();
    private final List<State> server=new ArrayList<>();
    private final List<Map<String,Object>> inputs=new ArrayList<>(),skins=new ArrayList<>(),meshes=new ArrayList<>(),stops=new ArrayList<>();
    private final List<String> checks=new ArrayList<>();
    private final List<Map<String,Object>> materials=new ArrayList<>(),materialFrames=new ArrayList<>();
    private long lastMaterialFrame=-1,historyIdentity,firstPaidParent;
    private final List<Map<String,Object>> history=new ArrayList<>();
    private final List<Map<String,Object>> transitions=new ArrayList<>(),attackMeshes=new ArrayList<>();
    private final List<Map<String,Object>> sharedWristFrames=new ArrayList<>();
    private final Consumer<NativeSkillMeshRenderer.SolarWristDraw> previousWrist,ourWrist;
    private record Combo(String name,int[] actions,boolean air,boolean guard,boolean moving,boolean recoveryGuard){}
    private static final List<Combo> COMBOS=List.of(
        new Combo("ground_LLL",new int[]{29,46,190},false,false,false,false),
        new Combo("ground_LLH",new int[]{29,46,191},false,false,false,false),
        new Combo("ground_LH",new int[]{29,30},false,false,false,false),
        new Combo("ground_H_C",new int[]{30},false,false,false,false),
        new Combo("air_L",new int[]{192},true,false,false,false),
        new Combo("air_H",new int[]{45},true,false,false,false),
        new Combo("air_LH",new int[]{192,45},true,false,false,false),
        new Combo("moving_guard_LLL",new int[]{29,46,190},false,true,true,false),
        new Combo("moving_LH",new int[]{29,30},false,false,true,false),
        new Combo("air_guard_LH",new int[]{192,45},true,true,false,false),
        new Combo("attack_to_held_guard",new int[]{29,46,191},false,false,false,true));
    private final List<Map<String,Object>> comboResults=new ArrayList<>(),comboAccepted=new ArrayList<>();
    private int suite=Boolean.getBoolean("destiny2mod.staffCloseoutOnly")?3:Boolean.getBoolean("destiny2mod.staffResumeMovement")?1:0,comboIndex,comboStep,comboReleaseAt=-1,comboInputAt;
    private long comboRequestedFrom,comboLastIdentity,comboStartTick;
    private boolean comboWaiting;
    private net.minecraft.client.CameraType paidCameraOrigin;
    private final Map<Long,List<Skin>> actualSkin=new LinkedHashMap<>();
    private final Map<Long,Object> actualHeldCaptures=new LinkedHashMap<>();
    private final Consumer<NativeSkillMeshRenderer.SustainedMeshDraw> previousMesh,ourMesh;
    private static ArcNativeStaffTravelClientSegment current;

    private static final class FacingScope {
        final ArcNativeStaffTravelClientSegment segment;final net.minecraft.world.entity.player.Player owner;final long frame;final float yaw;final float[] before;final Map<String,Object> row;boolean skinMatched;
        FacingScope(ArcNativeStaffTravelClientSegment s,net.minecraft.world.entity.player.Player p,long f,float y,float[] b,Map<String,Object> r){segment=s;owner=p;frame=f;yaw=y;before=b;row=r;}
    }
    private static final ThreadLocal<Deque<FacingScope>> FACING=ThreadLocal.withInitial(ArrayDeque::new);
    private final List<Map<String,Object>> facings=new ArrayList<>(),facingGates=new ArrayList<>(),turnInputs=new ArrayList<>(),attackSkins=new ArrayList<>(),photos=new ArrayList<>();
    private final Set<Integer> photographed=new HashSet<>();private long nextFacingScope,exitAttackIdentity;private int releaseExtraAt=-1;private boolean airSeen;private double airStartY;
    private State latest,stepStart;private int phase,age,total,index,skinBase,meshBase,quiet,stopSkinBase,cancelSkinBase,cancelSettled=-1;
    private long paidIdentity,paidParent,lastServerTick=-1,cancelTick=-1,stopTick=-1;private boolean waiting=true,done;private String failure;
    public ArcNativeStaffTravelClientSegment(Host host){this.host=Objects.requireNonNull(host);current=this;release();
        previousMesh=NativeSkillMeshRenderer.sustainedMeshProbe;ourMesh=draw->{if(previousMesh!=null)previousMesh.accept(draw);mesh(draw);};
        previousWrist=NativeSkillMeshRenderer.solarWristProbe;ourWrist=draw->{
            if(previousWrist!=null)previousWrist.accept(draw);
            if(draw.inventoryHash()!=3769507633L||!draw.worldPass()||draw.poseClip()==null)return;
            var p=Minecraft.getInstance().player;if(p==null||draw.ownerId()!=p.getId())return;
            var actual=NativeArcStaffAttackMotion.transitionSnapshot(p);
            boolean joined=transitions.stream().anyMatch(t->Objects.equals(t.get("frame"),draw.frame())
                &&Objects.equals(t.get("presented_clip_identity"),System.identityHashCode(draw.poseClip())));
            if(sharedWristFrames.stream().noneMatch(t->Objects.equals(t.get("frame"),draw.frame())))
                sharedWristFrames.add(Map.of("frame",draw.frame(),"cast",paidParent,"phase",phase,
                    "action",GuardianActionClient.actionKind(p),"identity",GuardianActionClient.actionInstance(p),
                    "same_actual_skin_pose",joined,"same_controller_pose",Objects.equals(actual.get("presented_clip_identity"),System.identityHashCode(draw.poseClip())),
                    "fitted_palm",draw.mcHandAnchorContract()!=null,"pose_identity",System.identityHashCode(draw.poseClip())));
        };
        NativeSkillMeshRenderer.solarWristProbe=ourWrist;
        NativeSkillMeshRenderer.sustainedMeshProbe=ourMesh;host.fixture(Fixture.GROUND_CHARGE,p->ready.add(read(p)));}
    public boolean done(){return done;}public String failure(){return failure;}
    private static State read(ServerPlayer p){var a=ArcClassAbilities.trackingAction(p);return new State(p.level().getGameTime(),a==null?0:a.action(),a==null?0:a.instance(),a==null?0:a.start(),
        p.getData(ModAttachmentTypes.SUPER_ACTIVE.get()),p.getData(ModAttachmentTypes.SUPER_CHARGE.get()),ArcSuperSelection.selected(p),supported(p),
        p.isSprinting(),GuardianLoadouts.current(p).element().name(),p.getX(),p.getY(),p.getZ(),p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get()),
        nativeAction(p)==null?0:nativeAction(p).action(),nativeAction(p)==null?0:nativeAction(p).instance());}
    private static GuardianActionPacket nativeAction(ServerPlayer p){return GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.HUNTER_THROW);}
    // Server movement packets can leave verticalCollisionBelow false during
    // flat travel. Confirm the current floor, not a previous move's Y collision.
    private static boolean supported(ServerPlayer p){
        var b=p.getBoundingBox();return p.onGround()&&p.level().getBlockCollisions(p,
            new net.minecraft.world.phys.AABB(b.minX,b.minY-1.0E-6,b.minZ,b.maxX,b.minY,b.maxZ)).iterator().hasNext();
    }
    private static void release(){var o=Minecraft.getInstance().options;o.keyUp.setDown(false);o.keyDown.setDown(false);o.keyLeft.setDown(false);o.keyRight.setDown(false);o.keySprint.setDown(false);o.keyAttack.setDown(false);o.keyUse.setDown(false);o.keyJump.setDown(false);o.keyShift.setDown(false);}
    private void check(boolean ok,String text){if(!ok)throw new IllegalStateException(text);if(!checks.contains(text))checks.add(text);}
    private void next(int value){phase=value;age=quiet=0;}
    private void move(){release();var s=STEPS.get(index);var o=Minecraft.getInstance().options;o.keyUp.setDown(s.up());o.keyDown.setDown(s.down());o.keyLeft.setDown(s.left());o.keyRight.setDown(s.right());o.keySprint.setDown(s.sprint());
        stepStart=latest;skinBase=skins.size();meshBase=meshes.size();inputs.add(Map.of("step",index,"name",s.name(),"server_before",latest,"actual_keys",List.of(o.keyUp.getKey().getName(),o.keyDown.getKey().getName(),o.keyLeft.getKey().getName(),o.keyRight.getKey().getName(),o.keySprint.getKey().getName())));age=0;}
    public void tick(){if(done)return;try{
        var mc=Minecraft.getInstance();if(mc.player==null||mc.level==null)throw new IllegalStateException("Travel lost client world");
        total++;age++;if(releaseExtraAt>=0&&total>=releaseExtraAt){mc.options.keyJump.setDown(false);mc.options.keyAttack.setDown(false);releaseExtraAt=-1;}
        if(comboReleaseAt>=0&&total>=comboReleaseAt){mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);comboReleaseAt=-1;}
        if(total>(ALL_COMBOS?3000:NAMED_HISTORY?900:NATURAL_EXHAUSTION?650:350)||age>(phase==27?400:phase>=100?160:90))throw new IllegalStateException("Travel timeout phase="+phase+" step="+index+" server="+latest);
        host.server(p->queue.add(read(p)));for(State s;(s=queue.poll())!=null;)latest=s;
        if(waiting){var s=ready.poll();if(s==null)return;waiting=false;latest=s;
            if(phase==0){check(s.active()==0&&s.charge()==FistsRules.CHARGE,"fixture begins idle with one full charge");if(NAMED_HISTORY){
                    check(s.classCooldown()==0,"history fixture begins with class ability available");
                    NetworkHandler.sendToServer(new GuardianLoadoutRequest(GuardianLoadoutRequest.ELEMENT,0,GuardianElement.SOLAR.ordinal()));next(11);
                }else{NetworkHandler.sendToServer(new SkillSelectionPacket(GuardianSkillClient.elementalLoadout,0,0));next(1);}return;}
            if(phase==201||phase==205||phase==300){next(phase+1);return;}
            if(phase==102){check(s.active()>0&&GuardianActionIdentity.cast(s.identity())==paidParent,"air fixture preserves paid cast");next(103);return;}
            check(s.active()>0,"blocked fixture preserves the existing paid budget");mc.options.keyUp.setDown(true);stopTick=mc.level.getGameTime();next(6);return;}
        if(latest==null)return;if(latest.tick()!=lastServerTick){lastServerTick=latest.tick();server.add(latest);}
        if(MATERIAL_GUARD&&paidParent!=0&&phase<300)materialFrame();
        if(phase>=200){closeoutTick(mc);return;}
        if(phase>=100){comboTick(mc);return;}
        if(phase>=20){materialGuardTick(mc);return;}
        if(phase>=11&&phase<=14){historyPrelude(mc);return;}
        if(phase==1){if(age<5||latest.selection()!=2||GuardianSkillClient.loadout==null||GuardianSkillClient.loadout.superType()!=0||AbilityClient.arcBusy()
                ||SuperClient.charge()!=FistsRules.CHARGE||SuperClient.selection()!=2||GuardianSkillClient.element()!=GuardianElement.ARC
                ||mc.player.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())!=com.atlanticpho.destiny2mod.armor.GuardianClass.HUNTER
                ||!latest.support()||!mc.player.onGround()||mc.screen!=null||mc.getOverlay()!=null)return;
            paidCameraOrigin=mc.options.getCameraType();KeyMapping.click(SuperClient.SUPER.getKey());inputs.add(Map.of("input","normal_F","actual_key",SuperClient.SUPER.getKey().getName(),"server_before",latest,
                "actual_client_charge",SuperClient.charge(),"actual_client_selection",SuperClient.selection(),"actual_client_element",GuardianSkillClient.element().name()));next(2);return;}
        if(phase==2){if(latest.action()!=27||!GuardianActionIdentity.valid(latest.identity()))return;check(latest.active()>0&&latest.charge()<FistsRules.CHARGE,"one real F paid and published action27");paidIdentity=latest.identity();paidParent=GuardianActionIdentity.cast(paidIdentity);next(3);return;}
        if(phase<7){check(latest.active()>0&&latest.selection()==2,"same paid Staff remains active");if(latest.identity()!=0)check(GuardianActionIdentity.cast(latest.identity())==paidParent,"movement publications keep the paid parent cast");}
        if(phase==3){if(latest.action()!=28||!latest.support())return;
            if(CLOSEOUT&&suite==3){mc.options.keyShift.setDown(true);next(200);return;}
            if(ALL_COMBOS&&suite==0){comboStep=0;comboAccepted.clear();comboWaiting=false;comboLastIdentity=0;comboStartTick=latest.tick();next(100);return;}
            if(MATERIAL_GUARD&&(!ALL_COMBOS||suite==2)){next(20);return;}next(4);move();return;}
        if(phase==4){var step=STEPS.get(index);
            if(step.sprint()&&age>=4&&age<14){
                // Original1:61 swizzle [1,0,2,3] makes pose-space X read
                // horizontal angular velocity. Exercise real yaw and pitch.
                float before=mc.player.getXRot(),yawBefore=mc.player.getYRot();double turn=(age<9?3:-3)/.15D;
                mc.player.turn(turn,turn);
                turnInputs.add(Map.of("step",index,"age",age,"before_pitch",before,"after_pitch",mc.player.getXRot(),
                    "before_yaw",yawBefore,"after_yaw",mc.player.getYRot(),"normal_mouse_turn_api",true));
            }
            if(step.turnPerTick()!=0&&age>=4&&age<14){
                float before=mc.player.getYRot();mc.player.turn(step.turnPerTick()/.15D,0);turnInputs.add(Map.of("step",index,"age",age,"before_yaw",before,"after_yaw",mc.player.getYRot(),"normal_mouse_turn_api",true));}
            if(age<18)return;
            double distance=Math.hypot(latest.x()-stepStart.x(),latest.z()-stepStart.z());check(distance>.05,"real server displacement "+STEPS.get(index).name());
            check(skins.subList(skinBase,skins.size()).stream().filter(r->"travel".equals(r.get("kind"))&&Objects.equals(r.get("step"),index)).count()>=2,"actual complete source skin "+STEPS.get(index).name());
            check(skins.subList(skinBase,skins.size()).stream().filter(r->"travel".equals(r.get("kind"))&&Objects.equals(r.get("step"),index))
                .map(r->((Map<?,?>)r.get("source")).get("source_phase")).distinct().count()>=2,
                "actual travelled-distance phase progresses "+STEPS.get(index).name());
            check(meshes.subList(meshBase,meshes.size()).stream().filter(r->Objects.equals(r.get("step"),index)).count()>=2,"same-frame skin, shared wrist and actual native mesh passes "+STEPS.get(index).name());
            check(server.stream().anyMatch(s->s.tick()>=stepStart.tick()+4&&s.tick()<=latest.tick()&&s.sprint()==STEPS.get(index).sprint()),"actual requested walk/sprint state "+STEPS.get(index).name());
            if(step.sprint())check(skins.subList(skinBase,skins.size()).stream().anyMatch(r->{
                Object raw=r.get("source");if(!(raw instanceof Map<?,?> source))return false;
                Object value=source.get("aim_parameter_1_61"),rows=source.get("sources");
                return value instanceof Number n&&Math.abs(n.doubleValue())>1.e-4&&rows instanceof List<?> list
                    &&list.stream().anyMatch(v->v instanceof Map<?,?> m&&Objects.equals(m.get("bank_row"),1067));
            }),"actual sprint consumes bank1067 with nonzero view-driven layer32");
            check(facings.stream().filter(r->Objects.equals(r.get("step"),index)&&Boolean.TRUE.equals(r.get("actual_source_skin_matched"))).count()>=2,"actual body/selector render basis and source skin "+STEPS.get(index).name());
            boolean priorSprint=STEPS.get(index).sprint();index++;if(index<STEPS.size()){
                if(priorSprint&&!STEPS.get(index).sprint()){
                    release();stopSkinBase=skins.size();stopTick=mc.level.getGameTime();
                    inputs.add(Map.of("input","normal_all_keys_released_between_sprint_and_walk","server_before",latest));next(10);return;
                }
                move();return;
            }release();stopSkinBase=skins.size();stopTick=mc.level.getGameTime();next(5);return;}
        if(phase==10){
            check(latest.active()>0&&latest.selection()==2,"normal sprint release retains the same paid Staff budget");
            var source=NativeArcStaffTravelMotion.snapshot(mc.player);double delta=Math.hypot(mc.player.getX()-mc.player.xo,mc.player.getZ()-mc.player.zo);
            boolean stationary=!latest.sprint()&&!mc.player.isSprinting()&&delta==0&&!Boolean.TRUE.equals(source.get("consumed"));quiet=stationary?quiet+1:0;
            if(age>=8)stops.add(Map.of("phase","normal_release_between_sprint_and_walk","client_tick",mc.level.getGameTime(),"actual_displacement",delta,"actual_client_sprinting",mc.player.isSprinting(),"travel",new LinkedHashMap<>(source),"server",latest));
            if(age<16||quiet<6)return;
            check(!latest.sprint()&&!mc.player.isSprinting(),"actual normal W release ended sprint before W_turn");
            check(skins.subList(stopSkinBase,skins.size()).stream().anyMatch(r->"standing".equals(r.get("kind"))&&((Number)r.get("client_tick")).longValue()>=stopTick+8),"actual original standing skin between sprint and W_turn");
            check(absentGateCount(10,true,false)>=2,"actual stationary facing gate relinquished between sprint and W_turn");
            next(4);move();return;
        }
        if(phase==5||phase==6){
            var source=NativeArcStaffTravelMotion.snapshot(mc.player);double delta=Math.hypot(mc.player.getX()-mc.player.xo,mc.player.getZ()-mc.player.zo);
            boolean stationary=delta==0&&!Boolean.TRUE.equals(source.get("consumed"));quiet=stationary?quiet+1:0;
            if(age>=8){stops.add(Map.of("phase",phase==5?"released_keys":"held_W_against_wall","client_tick",mc.level.getGameTime(),"actual_displacement",delta,"travel",new LinkedHashMap<>(source),"server",latest));}
            if(quiet<6||age<16)return;
            check(skins.subList(stopSkinBase,skins.size()).stream().anyMatch(r->"standing".equals(r.get("kind"))&&((Number)r.get("client_tick")).longValue()>=stopTick+8),"actual original standing skin after "+(phase==5?"key release":"blocked W"));
            check(!Boolean.TRUE.equals(source.get("consumed")),"zero displacement does not consume travel "+phase);
            check(absentGateCount(phase,true,false)>=2,"actual zero-displacement Staff facing gate is absent "+phase);
            if(phase==5){release();airStartY=latest.y();mc.options.keyJump.setDown(true);releaseExtraAt=total+2;
                inputs.add(Map.of("input","normal_jump","actual_key",mc.options.keyJump.getKey().getName(),"server_before",latest));next(8);return;}
            release();cancelTick=latest.tick();cancelSkinBase=skins.size();NetworkHandler.sendToServer(new GuardianLoadoutRequest(GuardianLoadoutRequest.ELEMENT,0,GuardianElement.SOLAR.ordinal()));next(7);return;
        }
        if(phase==8){if(!mc.player.onGround()&&latest.y()>airStartY+.05)airSeen=true;
            if(age<18||!airSeen||!mc.player.onGround()||!latest.support())return;
            check(absentGateCount(8,false,false)>=2,"actual normal-jump airborne frames do not retain Staff travel facing");
            release();mc.options.keyAttack.setDown(true);releaseExtraAt=total+2;
            inputs.add(Map.of("input","normal_LEFT_after_turn_and_air","server_before",latest));next(9);return;}
        if(phase==9){check(latest.active()>0,"normal exit attack uses the same paid Staff budget");
            if(NativeArcStaffAttackSource.action(latest.action())){if(exitAttackIdentity==0)exitAttackIdentity=latest.identity();return;}
            if(exitAttackIdentity==0){if(age>30)throw new IllegalStateException("Normal LEFT did not publish an original Staff attack");return;}
            if(latest.action()!=28)return;
            check(attackSkins.size()>=2,"actual source attack skin consumed after travel exits");check(absentGateCount(9,true,true)>=2,"actual attack phase does not retain Staff travel-facing ownership");
            release();waiting=true;stopSkinBase=skins.size();host.fixture(Fixture.BLOCKED,p->ready.add(read(p)));return;}
        if(phase==7){if(!latest.element().equals("SOLAR")||latest.active()!=0)return;
            var source=NativeArcStaffTravelMotion.snapshot(mc.player);if(Boolean.TRUE.equals(source.get("consumed")))return;
            if(SuperClient.active(mc.player))return;if(cancelSettled<0){cancelSettled=total;cancelSkinBase=skins.size();return;}if(total-cancelSettled<8)return;
            Object state=((Map<?,?>)field(NativeArcStaffTravelMotion.class,"SESSIONS")).get(mc.player.getId());
            check(state==null,"real element cancellation removed actual Travel session");check(!SuperClient.active(mc.player),"real element cancellation cleared client super budget");
            check(skins.size()==cancelSkinBase,"no Travel or standing replay after cancellation settled");
            check(facings.stream().filter(r->Boolean.TRUE.equals(r.get("actual_source_skin_matched"))).allMatch(r->Boolean.TRUE.equals(r.get("all_eight_angle_fields_restored"))),"render-facing restores all actual angle fields after source drawing");
            check(facings.stream().anyMatch(r->Boolean.TRUE.equals(r.get("actual_source_skin_matched"))&&Math.abs(((Number)r.get("before_body_minus_render_yaw")).floatValue())>10),"actual walking produced a material vanilla body/view yaw difference before the bridge");
            check(turnInputs.stream().anyMatch(r->Objects.equals(r.get("step"),7))&&turnInputs.stream().anyMatch(r->Objects.equals(r.get("step"),8)),"normal W and strafe both include real camera turning");
            check(consumedBankRows().containsAll(Set.of(1066,1071,1073,1077,1080)),"all five added primary/sync travel rows reach actual skin through ordinary movement");
            if(ALL_COMBOS&&suite==1){suite=2;restartFixture();return;}
            done=true;release();
        }
    }catch(Throwable error){failure=error.toString();done=true;release();}}

    private void restartFixture(){release();paidParent=paidIdentity=0;cancelSettled=-1;waiting=true;next(0);host.fixture(Fixture.GROUND_CHARGE,p->ready.add(read(p)));}
    private void comboInput(Combo combo){
        var mc=Minecraft.getInstance();int action=combo.actions()[comboStep];
        boolean heavy=NativeArcStaffAttackSource.byAction(action).heavy();
        if(combo.name().equals("ground_H_C")){KeyMapping.click(AbilityClient.MELEE.getKey());}
        else{mc.options.keyUse.setDown(heavy);mc.options.keyAttack.setDown(true);comboReleaseAt=total+2;}
        inputs.add(Map.of("combo",combo.name(),"step",comboStep,"input",combo.name().equals("ground_H_C")?"normal_C":heavy?"normal_LEFT_AND_RIGHT":"normal_LEFT","server_before",latest));
        comboRequestedFrom=latest.identity();comboWaiting=true;comboInputAt=total;
    }
    private void comboTick(Minecraft mc)throws ReflectiveOperationException{
        var combo=COMBOS.get(comboIndex);
        if(phase!=108){check(latest.active()>0&&latest.selection()==2,"Combo retains paid Staff "+combo.name());
            if(latest.identity()!=0)check(GuardianActionIdentity.cast(latest.identity())==paidParent,"Combo retains parent "+combo.name());}
        switch(phase){
            case 100->{if(age<8||!ArcIntegrationClientSmoke.imageWritesIdle())return;
                if(combo.moving())mc.options.keyUp.setDown(true);
                if(combo.guard())mc.options.keyUse.setDown(true);
                next(101);}
            case 101->{if(age<12||combo.guard()&&latest.action()!=44)return;
                if(combo.moving())check(Math.hypot(latest.x()-.5,latest.z()-.5)>.05,"Actual movement before "+combo.name());
                if(combo.air()){waiting=true;next(102);host.fixture(Fixture.AIR_12,p->ready.add(read(p)));return;}
                comboInput(combo);next(104);}
            case 103->{if(age<2||mc.player.onGround()||latest.support())return;comboInput(combo);next(104);}
            case 104->{
                if(comboWaiting){
                    if(latest.identity()==comboRequestedFrom||latest.action()!=combo.actions()[comboStep]){
                        if(total-comboInputAt>30)throw new IllegalStateException("Combo request not accepted "+combo.name()+" step="+comboStep+" latest="+latest);
                        return;
                    }
                    check(latest.identity()!=comboLastIdentity,"Distinct accepted combo publication "+combo.name()+" step="+comboStep);
                    comboLastIdentity=latest.identity();comboWaiting=false;
                    comboAccepted.add(Map.of("step",comboStep,"action",latest.action(),"identity",latest.identity(),"start",latest.start(),"accepted_tick",latest.tick(),"source",NativeArcStaffAttackSource.byAction(latest.action()).sourceClip()));
                    if(comboStep==combo.actions().length-1){next(105);return;}
                    comboStep++;
                }
                var current=NativeArcStaffAttackSource.byAction(latest.action());
                if(current==null)return;
                var next=NativeArcStaffAttackSource.byAction(combo.actions()[comboStep]);
                int elapsed=(int)(latest.tick()-latest.start());
                var follow=NativeArcStaffAttackSource.followup(current,next.heavy(),latest.support(),elapsed);
                if(follow!=null&&follow.next().action()==next.action()&&elapsed>=Math.ceil(follow.source().acceptStart()*20)+1)comboInput(combo);
            }
            case 105->{
                if(age==8)picture("staff-combo-"+combo.name());
                if(combo.recoveryGuard()&&age>=6)mc.options.keyUse.setDown(true);
                if(age<28||latest.action()!=(combo.recoveryGuard()?44:28)||!latest.support())return;
                for(var accepted:comboAccepted){int action=((Number)accepted.get("action")).intValue();long id=((Number)accepted.get("identity")).longValue();
                    check(attackSkins.stream().anyMatch(r->r.get("identity") instanceof Number n&&n.longValue()==id),"Actual skin for "+combo.name()+" action="+action);
                    check(attackMeshes.stream().anyMatch(r->Objects.equals(r.get("cast"),paidParent)&&Objects.equals(r.get("action"),action)),"Actual mesh for "+combo.name()+" action="+action);
                }
                check(transitions.stream().anyMatch(r->Objects.equals(r.get("cast"),paidParent)&&intermediate(r)&&Boolean.TRUE.equals(r.get("control_space_transition"))),"Actual source-control transition skin for "+combo.name());
                for(var accepted:comboAccepted)check(sharedWristFrames.stream().anyMatch(r->Objects.equals(r.get("identity"),accepted.get("identity"))
                    &&Boolean.TRUE.equals(r.get("same_actual_skin_pose"))&&Boolean.TRUE.equals(r.get("same_controller_pose"))&&Boolean.TRUE.equals(r.get("fitted_palm"))),
                    "Actual shared skin/weapon final pose "+combo.name()+" action "+accepted.get("action"));
                if(combo.guard())check(transitions.stream().anyMatch(r->Objects.equals(r.get("cast"),paidParent)&&Objects.equals(r.get("previous_action"),44)&&intermediate(r)&&Objects.equals(r.get("previous_source"),"standing_guard_with_owned_base")),"Guard retains old base for "+combo.name());
                if(combo.moving()&&!combo.guard())check(transitions.stream().anyMatch(r->Objects.equals(r.get("cast"),paidParent)&&intermediate(r)&&Objects.equals(r.get("previous_source"),"owned_travel")),"Travel remains sampled after attack acceptance "+combo.name());
                materialState(combo.name());comboResults.add(Map.of("name",combo.name(),"cast",paidParent,"accepted",List.copyOf(comboAccepted),"start_tick",comboStartTick,"end_tick",latest.tick(),"complete",true));
                release();NetworkHandler.sendToServer(new GuardianLoadoutRequest(GuardianLoadoutRequest.ELEMENT,0,GuardianElement.SOLAR.ordinal()));next(108);}
            case 108->{if(latest.active()!=0||SuperClient.active(mc.player)||age<12||!ArcIntegrationClientSmoke.imageWritesIdle())return;
                check(!Boolean.TRUE.equals(NativeArcStaffEnergyPresentation.snapshot(mc.player).get("allocated")),"Combo owner retires "+combo.name());
                comboIndex++;if(comboIndex==COMBOS.size()){suite=1;index=0;exitAttackIdentity=0;airSeen=false;}
                restartFixture();}
            default->throw new IllegalStateException("Unknown combo phase "+phase);
        }
    }

    private void materialFrame()throws ReflectiveOperationException{
        nativeMeshes();
        Object f=field(Class.forName("com.atlanticpho.destiny2mod.client.render.NativeSolarFrameReceipt"),"latest");if(f==null)return;
        long serial=((Number)field(f,"serial")).longValue();if(serial==lastMaterialFrame)return;lastMaterialFrame=serial;
        var selected=new ArrayList<Map<String,Object>>();
        for(var submission:(List<?>)field(f,"submissions")){
            String tag=(String)field(submission,"material");if(!Set.of("80C33607","80C2EA9E","80C2EA57").contains(tag))continue;
            selected.add(Map.of("material",tag,"commands",field(submission,"commands"),"elements",field(submission,"elements"),"domain",field(submission,"domain")));
        }
        materialFrames.add(Map.of("serial",serial,"game_tick",field(f,"gameTick"),"phase",phase,"paid_parent",paidParent,"submissions",selected));
    }
    /** Observer of the ordinary action composition, after its original call. */
    public static void bodyHandoff(AbstractClientPlayer player,int action,GuardianMotionClips.Clip clip,String bone,
            dev.kosmx.playerAnim.api.TransformType type,GuardianActionPlayback.Sample sample,
            dev.kosmx.playerAnim.core.util.Vec3f incoming,dev.kosmx.playerAnim.core.util.Vec3f result){
        var s=current;if(s==null||s.done||s.phase<200||s.phase>=300||player!=Minecraft.getInstance().player
            ||!GuardianPoseSockets.worldPass()||type!=dev.kosmx.playerAnim.api.TransformType.ROTATION||!bone.equals("torso"))return;
        long frame=GuardianPoseSockets.frame();if(s.handoffs.stream().anyMatch(r->Objects.equals(r.get("frame"),frame)))return;
        s.handoffs.add(Map.of("phase",s.phase,"frame",frame,"action",action,"weight",sample.weight(),
            "clip_absent",clip==null,"same_incoming_reference",incoming==result,"crouching",player.isCrouching(),"water",player.isInWater()));
    }
    private void observeSharedDraws()throws ReflectiveOperationException{
        var type=Class.forName("com.atlanticpho.destiny2mod.client.render.NativeSkillHeldSourceCapture");
        var method=type.getDeclaredMethod("diagnosticDraws");method.setAccessible(true);
        for(Object draw:(List<?>)method.invoke(null)){
            Object held=field(draw,"held");long frame=((Number)field(held,"frame")).longValue();
            long inventory=((Number)field(held,"inventoryHash")).longValue();
            if(((Number)field(held,"ownerId")).intValue()!=Minecraft.getInstance().player.getId()
                ||frame<GuardianPoseSockets.frame()-2||sharedDraws.stream().anyMatch(r->Objects.equals(r.get("frame"),frame)&&Objects.equals(r.get("inventory"),inventory)&&Objects.equals(r.get("phase"),phase)))continue;
            sharedDraws.add(Map.of("phase",phase,"frame",frame,"inventory",inventory,"cast",field(held,"cast"),
                "model",field(draw,"model"),"passes",field(draw,"submittedPasses"),"view",field(held,"view").toString(),
                "source_time",field(held,"sourceTime"),"action",field(held,"actionKind"),"matrix",((org.joml.Matrix4f)field(held,"heldLocalBlocksToWorldRelative")).get(new float[16])));
        }
    }
    private boolean compatibilityCase(String name,boolean water,boolean crouch,boolean yields)throws ReflectiveOperationException{
        var p=Minecraft.getInstance().player;
        check(p.isInWater()==water&&p.isCrouching()==crouch,"Actual MC compatibility state "+name);
        check(latest.active()>0&&latest.selection()==2,"Compatibility retains paid Staff budget "+name);
        // A server idle request can expire before its next tick publication while
        // the paid super owner remains live. Validate that owner in materialState;
        // only a present action identity is required to have the same parent.
        if(latest.identity()!=0)check(GuardianActionIdentity.cast(latest.identity())==paidParent,"Compatibility action retains paid parent "+name);
        if(yields)check(handoffs.stream().filter(r->Objects.equals(r.get("phase"),phase)&&Boolean.TRUE.equals(r.get("clip_absent"))&&Boolean.TRUE.equals(r.get("same_incoming_reference"))).count()>=2,"Actual body composition yields unchanged incoming pose "+name);
        check(sharedDraws.stream().filter(r->Objects.equals(r.get("phase"),phase)&&Objects.equals(r.get("inventory"),3769507633L)&&Objects.equals(r.get("cast"),paidParent)).count()>=2,"Actual native held submission retained "+name);
        materialState(name);compatibility.add(Map.of("name",name,"phase",phase,"server",latest,"water",p.isInWater(),"crouching",p.isCrouching(),"swimming",p.isSwimming(),"paid_parent",paidParent));return stablePicture("staff-closeout-"+name);
    }
    private boolean stablePicture(String name)throws ReflectiveOperationException{
        if(!closeoutPhotos.contains(name)){
            if(!ArcIntegrationClientSmoke.imageWritesIdle())return false;
            picture(name);closeoutPhotos.add(name);return false;
        }
        return ArcIntegrationClientSmoke.imageWritesIdle();
    }
    private void startSolar(){release();paidParent=0;waiting=true;next(300);
        host.fixture(new Fixture[]{Fixture.MAUL,Fixture.HAMMER,Fixture.DAYBREAK}[solarIndex],p->ready.add(read(p)));}
    private void closeoutTick(Minecraft mc)throws ReflectiveOperationException{
        observeSharedDraws();
        switch(phase){
            case 200->{if(age<12)return;if(!compatibilityCase("crouch_idle",false,true,true))return;mc.options.keyUp.setDown(true);next(210);}
            case 210->{if(age<12)return;if(!compatibilityCase("crouch_walk",false,true,true))return;mc.options.keyUse.setDown(true);next(211);}
            case 211->{if(age<16||latest.action()!=44)return;if(!compatibilityCase("crouch_guard",false,true,false))return;release();waiting=true;next(201);host.fixture(Fixture.WATER,p->ready.add(read(p)));}
            case 202->{if(age<12)return;if(!compatibilityCase("water_idle",true,false,true))return;mc.options.keyUp.setDown(true);next(203);}
            case 203->{if(age<14)return;if(!compatibilityCase("water_travel",true,false,true))return;mc.options.keySprint.setDown(true);next(212);}
            case 212->{if(age<14)return;check(mc.player.isSwimming(),"Actual normal sprint in water enters MC swimming");if(!compatibilityCase("water_swim",true,false,true))return;release();mc.options.keyUse.setDown(true);next(204);}
            case 204->{if(age<18||latest.action()!=44)return;if(!compatibilityCase("water_guard",true,false,true))return;release();waiting=true;next(205);host.fixture(Fixture.DRY_RETURN,p->ready.add(read(p)));}
            case 206->{if(age<10||latest.action()!=28)return;mc.options.keyUp.setDown(true);next(207);}
            case 207->{if(age<16)return;if(!compatibilityCase("dry_travel_restored",false,false,false))return;check(Boolean.TRUE.equals(NativeArcStaffTravelMotion.snapshot(mc.player).get("consumed")),"Actual native travel resumes after water");
                release();NetworkHandler.sendToServer(new GuardianLoadoutRequest(GuardianLoadoutRequest.ELEMENT,0,GuardianElement.SOLAR.ordinal()));next(208);}
            case 208->{if(age<12||latest.active()!=0||SuperClient.active(mc.player))return;check(!Boolean.TRUE.equals(NativeArcStaffEnergyPresentation.snapshot(mc.player).get("allocated")),"Compatibility cast releases material owner on actual element exit");startSolar();}
            case 301->{if(age<12||GuardianSkillClient.element()!=GuardianElement.SOLAR||SuperClient.charge()!=FistsRules.CHARGE||mc.screen!=null||mc.getOverlay()!=null)return;
                mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);KeyMapping.click(SuperClient.SUPER.getKey());next(302);}
            case 302->{var state=NativeRoamingSuperClient.state(mc.player);if(state==null||state.inventoryHash()!=SOLAR_HASHES[solarIndex]||latest.active()<=0)return;
                check(latest.charge()<FistsRules.CHARGE,"Normal Solar F debits charge "+SOLAR_HASHES[solarIndex]);solarCast=state.castId();next(303);}
            case 303->{if(age<24)return;if(!solarDraw("standing"))return;mc.options.keyUp.setDown(true);next(304);}
            case 304->{if(age<16)return;if(!solarDraw("moving"))return;solarIdleAction=GuardianActionClient.actionKind(mc.player);release();mc.options.keyAttack.setDown(true);releaseExtraAt=total+2;next(305);}
            case 305->{if(age<5)return;if(!stablePicture("shared-"+SOLAR_HASHES[solarIndex]+"-attack-active"))return;if(age<30)return;
                long hash=SOLAR_HASHES[solarIndex];check(sharedDraws.stream().anyMatch(r->Objects.equals(r.get("phase"),305)&&Objects.equals(r.get("inventory"),hash)&&Objects.equals(r.get("cast"),solarCast)&&((Number)r.get("action")).intValue()!=solarIdleAction),"Actual Solar input changes held action "+hash);release();NetworkHandler.sendToServer(new GuardianLoadoutRequest(GuardianLoadoutRequest.ELEMENT,0,GuardianElement.ARC.ordinal()));next(306);}
            case 306->{if(age<16||latest.active()>0||NativeRoamingSuperClient.state(mc.player)!=null)return;
                check(sharedDraws.stream().noneMatch(r->Objects.equals(r.get("phase"),306)&&((Number)r.get("frame")).longValue()>=GuardianPoseSockets.frame()-3&&Objects.equals(r.get("cast"),solarCast)),"Shared Solar held draw retires "+SOLAR_HASHES[solarIndex]);
                solarResults.add(Map.of("inventory",SOLAR_HASHES[solarIndex],"paid_cast",solarCast,"complete",true));
                if(++solarIndex<SOLAR_HASHES.length)startSolar();else{release();done=true;}}
            default->throw new IllegalStateException("Unknown closeout phase "+phase);
        }
    }
    private boolean solarDraw(String label)throws ReflectiveOperationException{
        long hash=SOLAR_HASHES[solarIndex];check(sharedDraws.stream().filter(r->Objects.equals(r.get("phase"),phase)&&Objects.equals(r.get("inventory"),hash)&&Objects.equals(r.get("cast"),solarCast)).count()>=2,"Actual shared native Solar held draw "+hash+" "+label);
        return stablePicture("shared-"+hash+"-"+label);
    }
    private boolean actualMaterial(int phase,String tag){return materialFrames.stream().filter(r->Objects.equals(r.get("phase"),phase)&&Objects.equals(r.get("paid_parent"),paidParent))
        .flatMap(r->((List<Map<String,Object>>)r.get("submissions")).stream()).anyMatch(r->tag.equals(r.get("material"))&&((Number)r.get("commands")).longValue()>0);}
    private void historyValue(String label){
        float[] value={-1,-1,-1,-1};boolean supplied=GuardianActionClient.namedOutput(Minecraft.getInstance().player,"49F1B2CB",0,value);
        check(supplied&&Math.abs(value[0]-.9750548005104065f)<1.e-6,"Actual actor named history retained "+label);
        history.add(Map.of("label",label,"value",value,"server",latest,"writer_identity",historyIdentity,"paid_parent",paidParent));
    }
    private void historyPrelude(Minecraft mc){
        switch(phase){
            case 11->{if(GuardianSkillClient.element()!=GuardianElement.SOLAR||!latest.element().equals("SOLAR"))return;
                NetworkHandler.sendToServer(new SkillSelectionPacket(GuardianSkillClient.elementalLoadout,1,2));next(12);}
            case 12->{if(age<5||GuardianSkillClient.loadout==null||GuardianSkillClient.loadout.classAbility()!=2||!latest.support()||mc.screen!=null||mc.getOverlay()!=null)return;
                KeyMapping.click(AbilityClient.KEY.getKey());inputs.add(Map.of("input","normal_V_Acrobat_history_writer","server_before",latest));next(13);}
            case 13->{if(latest.nativeAction()!=133||GuardianActionClient.actionKind(mc.player)!=133)return;
                check(latest.classCooldown()>0&&GuardianActionIdentity.valid(latest.nativeIdentity()),"Real paid Acrobat action133 writes named output");
                historyIdentity=latest.nativeIdentity();historyValue("actual_Acrobat_writer");next(14);}
            case 14->{if(age<40||GuardianActionClient.actionKind(mc.player)==133||latest.nativeAction()==133||!latest.support())return;
                historyValue("writer_action_retired");NetworkHandler.sendToServer(new GuardianLoadoutRequest(GuardianLoadoutRequest.ELEMENT,0,GuardianElement.ARC.ordinal()));
                NetworkHandler.sendToServer(new SkillSelectionPacket(GuardianSkillClient.elementalLoadout,0,0));next(1);}
        }
    }
    private void materialState(String label){
        var state=NativeArcStaffEnergyPresentation.snapshot(Minecraft.getInstance().player);
        materials.add(Map.of("label",label,"phase",phase,"server",latest,"source",state));
        if(NAMED_HISTORY){historyValue(label);check(Math.abs(((Number)state.get("camera_weight")).floatValue()-.9750548005104065f)<1.e-6,"Actual material consumes actor history "+label);}
        check(Boolean.TRUE.equals(state.get("allocated"))&&((Number)state.get("paid_cast")).longValue()==paidParent,"Material owner retains actual paid cast "+label);
        check(((Number)state.get("source_work0_starts")).intValue()==1&&Boolean.TRUE.equals(state.get("source_work0_active")),"Held request survives action changes "+label);
        var body=(Map<?,?>)state.get("source_body_work41");check(Boolean.TRUE.equals(body.get("active"))&&((Number)body.get("starts")).intValue()==1,"Body request survives action changes "+label);
        check(actualMaterial(phase,"80C2EA9E")&&actualMaterial(phase,"80C2EA57"),"Actual held and body source draw commands "+label);
        check(actualMaterial(phase,"80C33607"),"Actual native base material without converted mesh "+label);
    }
    private void picture(String name)throws ReflectiveOperationException{
        if(!ArcIntegrationClientSmoke.imageWritesIdle())return;
        var method=ArcIntegrationClientSmoke.class.getDeclaredMethod("capture",String.class);method.setAccessible(true);method.invoke(null,name);
        photos.add(Map.of("key",name,"phase",phase,"frame",GuardianPoseSockets.frame()));
    }
    private boolean guardSkin(boolean airborne){return skins.stream().anyMatch(r->{var s=(Map<?,?>)r.get("source");return Objects.equals(s.get("bank_row"),1687)&&Objects.equals(s.get("airborne_base"),airborne);});}
    private void materialGuardTick(Minecraft mc)throws ReflectiveOperationException{
        if(phase<26){check(latest.active()>0&&latest.selection()==2,"Materials and guard keep the actual paid Staff budget");
            if(latest.identity()!=0)check(GuardianActionIdentity.cast(latest.identity())==paidParent,"Guard publications retain the same paid parent");}
        switch(phase){
            case 20->{if(age==8)picture("staff-material-idle");if(age<16)return;materialState("idle");
                mc.options.keyUse.setDown(true);inputs.add(Map.of("input","normal_RIGHT_guard","server_before",latest));next(21);}
            case 21->{if(age==10)picture("staff-ground-guard");if(age<20||latest.action()!=GuardianActionPacket.ARC_STAFF_GUARD)return;
                check(guardSkin(false),"Ground guard reaches actual source skin");materialState("ground_guard");
                mc.options.keyUp.setDown(true);next(22);}
            case 22->{if(age==8)picture("staff-moving-guard");if(age<16)return;
                check(skins.stream().anyMatch(r->{var s=(Map<?,?>)r.get("source");return Objects.equals(s.get("bank_row"),1687)&&Boolean.TRUE.equals(s.get("guard_moving_base"))&&!Boolean.TRUE.equals(s.get("airborne_base"));}),"Moving ground guard composes actual travel base");
                materialState("moving_guard");airStartY=latest.y();airSeen=false;mc.options.keyJump.setDown(true);releaseExtraAt=total+2;next(23);}
            case 23->{if(!mc.player.onGround()&&latest.y()>airStartY+.05){airSeen=true;if(age==6)picture("staff-air-guard");}
                if(age<22||!airSeen||!mc.player.onGround()||!latest.support())return;
                check(guardSkin(true),"Air guard composes source airborne base and guard layers in actual skin");materialState("air_guard");
                release();next(24);}
            case 24->{if(age==8)picture("staff-guard-released");if(age<12||latest.action()!=28)return;materialState("release_guard");
                check(transitionSeen(28,44)&&transitionSeen(44,28),"Actual skin consumes both guard entry and release intermediate request weights");
                mc.options.keyAttack.setDown(true);releaseExtraAt=total+2;inputs.add(Map.of("input","normal_LEFT_transition","server_before",latest));next(31);}
            case 31->{if(age==6)picture("staff-ground-attack-transition");if(age<25||latest.action()!=28)return;
                check(transitions.stream().anyMatch(r->NativeArcStaffAttackSource.action(((Number)r.get("current_action")).intValue())&&intermediate(r)),"Actual ground attack skin consumes dual request weights");
                check(attackMeshes.stream().filter(r->Objects.equals(r.get("cast"),paidParent)).count()>=2,"Actual attack submits native Staff mesh passes in the same paid cast");
                check(attackMeshes.stream().anyMatch(r->Objects.equals(r.get("cast"),paidParent)&&((Number)((Map<?,?>)r.get("draw")).get("source_time")).floatValue()>0
                    &&transitions.stream().anyMatch(t->Objects.equals(t.get("frame"),r.get("frame"))&&intermediate(t))),"Attack socket source clock advances while actual body uses intermediate pose");
                check(server.stream().anyMatch(s->NativeArcStaffAttackSource.action(s.action())&&GuardianActionIdentity.cast(s.identity())==paidParent),"Normal LEFT publishes a same-cast source attack");
                materialState("after_ground_attack");
                mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);mc.options.keyUse.setDown(true);
                inputs.add(Map.of("input","normal_RIGHT_from_MC_first_person","server_before",latest));next(25);}
            case 25->{if(age==10)picture("staff-first-person-guard-entry");if(age<16||latest.action()!=GuardianActionPacket.ARC_STAFF_GUARD)return;
                check(mc.options.getCameraType()==net.minecraft.client.CameraType.THIRD_PERSON_BACK,"FP guard input selects actual TP presentation without a fabricated FP clip");
                materialState("first_person_guard_entry_MC_camera_policy");
                if(NATURAL_EXHAUSTION){inputs.add(Map.of("input","continue_normal_RIGHT_until_natural_exhaustion","server_before",latest));next(27);return;}
                release();cancelTick=latest.tick();NetworkHandler.sendToServer(new GuardianLoadoutRequest(GuardianLoadoutRequest.ELEMENT,0,GuardianElement.SOLAR.ordinal()));next(26);}
            case 27->{
                check(latest.element().equals("ARC")&&latest.selection()==2,"Natural expiry retains Arc and Staff selection without cancellation");
                if(latest.active()>0){
                    check(GuardianActionIdentity.cast(latest.identity())==paidParent,"Natural expiry waits on the original paid cast");
                    if(latest.active()<=30&&materials.stream().noneMatch(r->"before_natural_exhaustion".equals(r.get("label"))))materialState("before_natural_exhaustion");
                    return;
                }
                if(SuperClient.active(mc.player))return;
                if(cancelSettled<0){cancelSettled=total;release();return;}if(total-cancelSettled<8)return;
                check(materials.stream().anyMatch(r->"before_natural_exhaustion".equals(r.get("label"))),"Actual held and body requests remain live near natural expiry");
                var state=NativeArcStaffEnergyPresentation.snapshot(mc.player);materials.add(Map.of("label","naturally_exhausted","server",latest,"source",state));
                check(!Boolean.TRUE.equals(state.get("allocated")),"Natural expiry releases the actual material owner");
                check(latest.action()==0,"Natural expiry stops the actual guard action");
                check(transitions.stream().anyMatch(r->Objects.equals(r.get("phase"),27)&&Boolean.TRUE.equals(r.get("releasing"))
                    &&"standing_guard_with_owned_base".equals(r.get("current_source"))
                    &&((Number)r.get("presentation_weight")).floatValue()>0&&((Number)r.get("presentation_weight")).floatValue()<1),
                    "Natural STOP actual skin retains selected guard and consumes MC cancellation envelope");
                check(!Boolean.TRUE.equals(NativeArcStaffAttackMotion.transitionSnapshot(mc.player).get("active")),"Completed cancellation releases both Staff request slots");
                check(!((Map<?,?>)field(NativeArcStaffStandingMotion.class,"SESSIONS")).containsKey(mc.player.getId())
                    &&!((Map<?,?>)field(NativeArcStaffTravelMotion.class,"SESSIONS")).containsKey(mc.player.getId()),
                    "Completed cancellation releases owned standing and travel sessions");
                check(mc.options.getCameraType()==paidCameraOrigin,"Natural expiry restores its pre-F camera origin");
                var endFrames=materialFrames.stream().filter(r->Objects.equals(r.get("phase"),27)&&((Number)r.get("game_tick")).longValue()>latest.tick()-5).toList();
                check(endFrames.size()>=2&&endFrames.stream().allMatch(r->((List<?>)r.get("submissions")).isEmpty()),"No held or body material submission after natural expiry settles");
                picture("staff-natural-exhaustion");release();
                if(NAMED_HISTORY){historyValue("natural_cast_retired");firstPaidParent=paidParent;
                    // A second fixture charge, followed by ordinary F and the real debit.
                    host.server(p->{p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);GuardianAbilities.sync(p);});next(28);
                }else if(CLOSEOUT){suite=3;paidParent=0;cancelSettled=-1;waiting=true;next(0);host.fixture(Fixture.GROUND_CHARGE,p->ready.add(read(p)));}else done=true;}
            case 28->{if(age<5||SuperClient.charge()!=FistsRules.CHARGE||latest.charge()!=FistsRules.CHARGE||!latest.support())return;
                paidCameraOrigin=mc.options.getCameraType();KeyMapping.click(SuperClient.SUPER.getKey());inputs.add(Map.of("input","normal_second_F_after_fixture_recharge","server_before",latest));next(29);}
            case 29->{if(latest.action()!=27||latest.active()<=0)return;
                check(latest.charge()<FistsRules.CHARGE&&GuardianActionIdentity.cast(latest.identity())!=firstPaidParent,"Second real F spends a separate charge and owns a new cast");
                paidIdentity=latest.identity();paidParent=GuardianActionIdentity.cast(paidIdentity);next(30);}
            case 30->{if(age<18||latest.action()!=28)return;materialState("second_paid_cast");picture("staff-second-cast-history");next(35);}
            case 35->{if(age<4||!ArcIntegrationClientSmoke.imageWritesIdle())return;
                cancelSettled=-1;NetworkHandler.sendToServer(new GuardianLoadoutRequest(GuardianLoadoutRequest.ELEMENT,0,GuardianElement.SOLAR.ordinal()));next(26);}
            case 26->{if(latest.active()!=0||SuperClient.active(mc.player))return;if(cancelSettled<0){cancelSettled=total;return;}if(total-cancelSettled<8)return;
                var state=NativeArcStaffEnergyPresentation.snapshot(mc.player);materials.add(Map.of("label","cancelled","source",state));
                check(!Boolean.TRUE.equals(state.get("allocated")),"Cancellation releases the actual material owner");
                check(mc.options.getCameraType()==paidCameraOrigin,"Paid super end restores its pre-F camera origin");
                check(!actualMaterial(26,"80C2EA9E")||materialFrames.stream().filter(r->Objects.equals(r.get("phase"),26)).skip(Math.max(0,materialFrames.stream().filter(r->Objects.equals(r.get("phase"),26)).count()-2)).allMatch(r->((List<?>)r.get("submissions")).isEmpty()),"No material draw after cancellation settles");
                done=true;release();}
            default->throw new IllegalStateException("Unknown material guard phase "+phase);
        }
    }

    private static float[] playerAngles(net.minecraft.world.entity.player.Player p){return new float[]{p.getYRot(),p.yRotO,p.getXRot(),p.xRotO,p.yBodyRot,p.yBodyRotO,p.yHeadRot,p.yHeadRotO};}
    public static void facingEnter(net.minecraft.world.entity.player.Player p,float yaw){
        var self=current;if(self==null||self.done||self.paidParent==0||p!=Minecraft.getInstance().player)return;
        var row=new LinkedHashMap<String,Object>();long frame=GuardianPoseSockets.frame();float[] before=playerAngles(p);
        row.put("scope",++self.nextFacingScope);row.put("frame",frame);row.put("phase",self.phase);row.put("step",self.index);
        row.put("owner_id",p.getId());row.put("owner_uuid",p.getUUID().toString());row.put("paid_parent",self.paidParent);row.put("render_argument_yaw",yaw);
        row.put("before_angles",before.clone());row.put("before_body_minus_render_yaw",net.minecraft.util.Mth.wrapDegrees(p.yBodyRot-yaw));
        FACING.get().push(new FacingScope(self,p,frame,yaw,before,row));
    }
    public static void facingExit(net.minecraft.world.entity.player.Player p){
        var stack=FACING.get();if(stack.isEmpty()||stack.peek().owner!=p)return;var scope=stack.pop();var self=scope.segment;
        var after=playerAngles(p);scope.row.put("after_angles",after);scope.row.put("actual_source_skin_matched",scope.skinMatched);
        boolean restored=Arrays.equals(scope.before,after);scope.row.put("all_eight_angle_fields_restored",restored);self.facings.add(scope.row);
        if(scope.skinMatched&&!restored){self.failure="Render-only Staff facing did not restore original player angle fields";self.done=true;release();}
        if(scope.skinMatched)try{
            // Observe the capture made inside this exact completed player draw;
            // this path does not call any pose sampler or change the capture.
            var captures=(Map<?,?>)field(Class.forName("com.atlanticpho.destiny2mod.client.render.NativeSkillHeldSourceCapture"),"CURRENT");
            for(var held:captures.values())if(((Number)value(held,"ownerId")).intValue()==p.getId()
                    &&((Number)value(held,"inventoryHash")).longValue()==3769507633L
                    &&((Number)value(held,"cast")).longValue()==self.paidParent
                    &&((Number)value(held,"frame")).longValue()==scope.frame&&value(held,"level")==p.level()){
                self.actualHeldCaptures.put(scope.frame,held);scope.row.put("actual_held_capture_identity",System.identityHashCode(held));
            }
            self.actualHeldCaptures.keySet().removeIf(f->f<scope.frame-2);
        }catch(ReflectiveOperationException e){self.failure=e.toString();self.done=true;release();}
    }
    public static void facingGateReturned(net.minecraft.world.entity.player.Player p,float partial,Float returned){
        var self=current;if(self==null||self.done||self.paidParent==0||p!=Minecraft.getInstance().player)return;
        var row=new LinkedHashMap<String,Object>();row.put("phase",self.phase);row.put("step",self.index);row.put("frame",GuardianPoseSockets.frame());row.put("client_tick",p.level().getGameTime());
        row.put("owner_id",p.getId());row.put("owner_uuid",p.getUUID().toString());row.put("action",GuardianActionClient.actionKind(p));row.put("identity",GuardianActionClient.actionInstance(p));
        row.put("on_ground",p.onGround());row.put("actual_displacement",Math.hypot(p.getX()-p.xo,p.getZ()-p.zo));row.put("partial",partial);
        row.put("returned_nonnull",returned!=null);row.put("returned_yaw",returned);self.facingGates.add(row);
    }
    private void matchFacing(AbstractClientPlayer p,long frame,String bone,Map<String,Object> source){
        if(bone.equals("body"))return;var stack=FACING.get();check(!stack.isEmpty(),"actual travel skin is inside its render-facing scope");var scope=stack.peek();
        check(scope.segment==this&&scope.owner==p&&scope.frame==frame,"exact same player/frame/source skin and facing scope");
        float selected=((Number)source.get("MC_selection_yaw_degrees")).floatValue();
        check(Math.abs(net.minecraft.util.Mth.wrapDegrees(selected-scope.yaw))<.0001f&&Math.abs(net.minecraft.util.Mth.wrapDegrees(p.yBodyRot-selected))<.0001f,
            "actual renderer body yaw equals actual source direction-selection yaw");
        double yaw=Math.toRadians(selected),dx=p.getX()-p.xo,dz=p.getZ()-p.zo;
        double forward=-Math.sin(yaw)*dx+Math.cos(yaw)*dz,left=Math.cos(yaw)*dx+Math.sin(yaw)*dz;
        check(Math.abs(forward-((Number)source.get("MC_actual_forward_displacement")).doubleValue())<1e-9
            &&Math.abs(left-((Number)source.get("MC_actual_left_displacement")).doubleValue())<1e-9,"actual world displacement projects in the actual rendered body basis");
        scope.skinMatched=true;scope.row.put("actual_clip_identity",source.get("completed_clip_identity"));scope.row.put("actual_source",new LinkedHashMap<>(source));
        scope.row.put("actual_body_yaw_inside_skin",p.yBodyRot);scope.row.put("actual_source_skin_bone",bone);
        if(phase==4&&index<STEPS.size()&&(index<=3||index>=6)&&age>=5&&age<=17&&!photographed.contains(index)&&ArcIntegrationClientSmoke.imageWritesIdle()){
            try{var method=ArcIntegrationClientSmoke.class.getDeclaredMethod("capture",String.class);method.setAccessible(true);
                String key="staff-travel-"+index+"-"+STEPS.get(index).name();method.invoke(null,key);photographed.add(index);
                photos.add(Map.of("key",key,"frame",frame,"scope",scope.row.get("scope"),"step",index,"actual_source",new LinkedHashMap<>(source)));
            }catch(ReflectiveOperationException e){throw new IllegalStateException("Shared normal-frame screenshot queue unavailable",e);}
        }
    }
    private void attackSkin(AbstractClientPlayer p,GuardianMotionClips.Clip clip,String bone,dev.kosmx.playerAnim.api.TransformType type,dev.kosmx.playerAnim.core.util.Vec3f result)throws ReflectiveOperationException{
        if(phase!=9&&phase<100||type!=dev.kosmx.playerAnim.api.TransformType.ROTATION||!Set.of("torso","rightArm").contains(bone))return;
        var actual=new LinkedHashMap<String,Object>(NativeArcStaffAttackMotion.snapshot(p));
        if(!Objects.equals(NativeArcStaffAttackMotion.transitionSnapshot(p).get("presented_clip_identity"),System.identityHashCode(clip))||!Boolean.TRUE.equals(actual.get("clock_observed")))return;
        actual.put("actual_consumer","GuardianClipTransform.sample RETURN; same final controller pose");
        if(!(actual.get("identity") instanceof Number id)||GuardianActionIdentity.cast(id.longValue())!=paidParent)return;
        long frame=GuardianPoseSockets.frame();if(attackSkins.stream().anyMatch(x->Objects.equals(x.get("frame"),frame)))return;
        attackSkins.add(Map.of("frame",frame,"client_tick",p.level().getGameTime(),"identity",id.longValue(),"bone",bone,"rotation",List.of(result.getX(),result.getY(),result.getZ()),"actual_source",new LinkedHashMap<>(actual)));
    }
    private long absentGateCount(int targetPhase,boolean ground,boolean attack){return facingGates.stream().filter(r->Objects.equals(r.get("phase"),targetPhase)
        &&Objects.equals(r.get("on_ground"),ground)&&Boolean.FALSE.equals(r.get("returned_nonnull"))
        &&(!attack||NativeArcStaffAttackSource.action(((Number)r.get("action")).intValue()))
        &&(attack||!ground||((Number)r.get("actual_displacement")).doubleValue()==0)).count();}
    private static Object field(Object object,String name)throws ReflectiveOperationException{var type=object instanceof Class<?> c?c:object.getClass();var f=type.getDeclaredField(name);f.setAccessible(true);return f.get(object instanceof Class<?>?null:object);}
    private static Object actualClip(AbstractClientPlayer p,boolean travel)throws ReflectiveOperationException{
        Object s=((Map<?,?>)field(travel?NativeArcStaffTravelMotion.class:NativeArcStaffStandingMotion.class,"SESSIONS")).get(p.getId());if(s==null)return null;
        if(travel&&field(s,"owner")!=p)return null;var sample=(EmoteClient.Sample)field(s,travel?"completed":"pose");return sample==null?null:sample.clip();}
    /** Called only from the original skin transform RETURN. Neither snapshot nor
     * reflection calls a sampler. Reference equality is checked before recording. */
    public static void skin(AbstractClientPlayer p,GuardianMotionClips.Clip clip,String bone,dev.kosmx.playerAnim.api.TransformType type,dev.kosmx.playerAnim.core.util.Vec3f result){
        var self=current;if(self==null||self.done||self.paidParent==0||p!=Minecraft.getInstance().player||!GuardianPoseSockets.worldPass()
            ||type!=dev.kosmx.playerAnim.api.TransformType.ROTATION||!Set.of("body","torso","rightArm").contains(bone))return;
        try{
            var transition=NativeArcStaffAttackMotion.transitionSnapshot(p);
            if(Boolean.TRUE.equals(transition.get("active"))&&Objects.equals(transition.get("presented_clip_identity"),System.identityHashCode(clip))
                    &&self.transitions.stream().noneMatch(r->Objects.equals(r.get("frame"),GuardianPoseSockets.frame()))){
                var observed=new LinkedHashMap<String,Object>(transition);observed.put("frame",GuardianPoseSockets.frame());observed.put("phase",self.phase);
                observed.put("actual_skin_clip_reference_equal",true);observed.put("bone",bone);observed.put("rotation",List.of(result.getX(),result.getY(),result.getZ()));self.transitions.add(observed);
            }
            boolean travel=clip==actualClip(p,true);if(!travel&&clip!=actualClip(p,false)){self.attackSkin(p,clip,bone,type,result);return;}
            var source=travel?NativeArcStaffTravelMotion.snapshot(p):NativeArcStaffStandingMotion.snapshot(p);if(!Boolean.TRUE.equals(source.get("consumed"))||((Number)source.get("cast")).longValue()!=self.paidParent)return;
            long frame=GuardianPoseSockets.frame();if(travel&&((Number)source.get("frame")).longValue()!=frame)return;
            if(travel)self.matchFacing(p,frame,bone,source);
            self.check(Float.isFinite(result.getX())&&Float.isFinite(result.getY())&&Float.isFinite(result.getZ()),"actual native skin rotations finite");
            var sameFrame=self.actualSkin.computeIfAbsent(frame,k->new ArrayList<>());if(sameFrame.stream().anyMatch(s->s.clip()==clip))return;String kind=travel?"travel":"standing";
            sameFrame.add(new Skin(clip,frame,self.index,kind,new LinkedHashMap<>(source)));self.actualSkin.keySet().removeIf(k->k<frame-2);
            var row=new LinkedHashMap<String,Object>();row.put("kind",kind);row.put("step",self.index);row.put("frame",frame);row.put("client_tick",p.level().getGameTime());row.put("source",new LinkedHashMap<>(source));
            row.put("actual_completed_clip_reference_equal",true);row.put("actual_clip_identity",System.identityHashCode(clip));row.put("bone",bone);row.put("rotation",List.of(result.getX(),result.getY(),result.getZ()));self.skins.add(row);
        }catch(Throwable e){self.failure=e.toString();self.done=true;release();}}
    private int convertedStaffMeshDraws;
    private void mesh(NativeSkillMeshRenderer.SustainedMeshDraw draw){
        if(done||paidParent==0||!GuardianPoseSockets.worldPass()||draw.inventoryHash()!=3769507633L||draw.submittedVertices()<=0)return;
        convertedStaffMeshDraws++;failure="Staff submitted redundant converted mesh: "+draw;done=true;release();
    }
    private static Object value(Object object,String name)throws ReflectiveOperationException{
        var method=object.getClass().getDeclaredMethod(name);method.setAccessible(true);return method.invoke(object);
    }
    /** Deferred native submissions join the stored actual skin and wrist from
     * their captured frame. Capture alone is never counted as a mesh draw. */
    private void nativeMeshes()throws ReflectiveOperationException{
        var p=Minecraft.getInstance().player;if(p==null||paidParent==0)return;
        var method=Class.forName("com.atlanticpho.destiny2mod.client.render.NativeSkillHeldSourceCapture").getDeclaredMethod("diagnosticDraws");method.setAccessible(true);
        for(var draw:(List<?>)method.invoke(null)){
            var held=value(draw,"held");long inventory=((Number)value(held,"inventoryHash")).longValue();
            long cast=((Number)value(held,"cast")).longValue(),frame=((Number)value(held,"frame")).longValue();
            int passes=((Number)value(draw,"submittedPasses")).intValue();
            if(inventory!=3769507633L||cast!=paidParent||((Number)value(held,"ownerId")).intValue()!=p.getId()
                    ||!"80C33608".equals(value(draw,"model"))||passes<=0||Boolean.TRUE.equals(value(draw,"transparent")))continue;
            var wrist=sharedWristFrames.stream().filter(r->Objects.equals(r.get("frame"),frame)&&Objects.equals(r.get("cast"),cast)
                &&Boolean.TRUE.equals(r.get("same_actual_skin_pose"))&&Boolean.TRUE.equals(r.get("same_controller_pose"))).findFirst().orElse(null);
            int action=((Number)value(held,"actionKind")).intValue();
            var submission=Map.of("model","80C33608","submitted_passes",passes,"transparent",false,"held_identity",System.identityHashCode(held),"frame",frame,"source_time",value(held,"sourceTime"));
            if(wrist!=null&&NativeArcStaffAttackSource.action(action)&&attackMeshes.stream().noneMatch(r->Objects.equals(r.get("frame"),frame)))
                attackMeshes.add(Map.of("frame",frame,"cast",cast,"action",action,"identity",wrist.get("identity"),"draw",submission,"same_actual_skin_and_wrist",true));
            if(actualHeldCaptures.get(frame)!=held)continue;
            var facing=facings.stream().filter(r->Objects.equals(r.get("frame"),frame)
                &&Objects.equals(r.get("actual_held_capture_identity"),System.identityHashCode(held))).findFirst().orElse(null);
            if(facing==null)continue;
            var skin=actualSkin.getOrDefault(frame,List.of()).stream().filter(r->r.kind().equals("travel")
                &&Objects.equals(System.identityHashCode(r.clip()),facing.get("actual_clip_identity"))).findFirst().orElse(null);
            if(skin==null||meshes.stream().anyMatch(r->Objects.equals(r.get("frame"),frame)))continue;
            var row=new LinkedHashMap<String,Object>();row.put("frame",frame);row.put("step",skin.step());row.put("source",skin.source());
            row.put("actual_skin_reference_verified_at_transform_return",true);row.put("same_skin_mesh_render_scope",facing.get("scope"));
            row.put("actual_clip_identity",System.identityHashCode(skin.clip()));row.put("actual_original_mesh_submission",submission);
            row.put("shared_held_capture",true);row.put("held_record_reference_equal",true);row.put("same_actual_skin_and_wrist",true);meshes.add(row);
        }
    }
    private Set<Integer> consumedBankRows(){
        var rows=new TreeSet<Integer>();
        for(var skin:skins)if("travel".equals(skin.get("kind")))
            for(var item:(List<?>)((Map<?,?>)skin.get("source")).get("sources"))rows.add(((Number)((Map<?,?>)item).get("bank_row")).intValue());
        return rows;
    }
    private static boolean intermediate(Map<String,Object> row){float weight=((Number)row.get("skin_previous_weight")).floatValue();return weight>0.0001f&&weight<0.9999f;}
    private boolean transitionSeen(int from,int to){return transitions.stream().anyMatch(r->Objects.equals(r.get("previous_action"),from)&&Objects.equals(r.get("current_action"),to)&&intermediate(r)&&Boolean.TRUE.equals(r.get("control_space_transition")));}
    public Map<String,Object> receipt(){var out=new LinkedHashMap<String,Object>();out.put("case",FEATURE);out.put("complete",done);out.put("all_logic_passed",done&&failure==null);out.put("failure",failure);out.put("paid_F_identity",paidIdentity);out.put("paid_parent_cast",paidParent);out.put("actual_consumed_bank_rows",consumedBankRows());
        out.put("material_guard_scope",MATERIAL_GUARD);out.put("natural_exhaustion_scope",NATURAL_EXHAUSTION);out.put("named_history_scope",NAMED_HISTORY);out.put("actual_named_history",List.copyOf(history));out.put("first_paid_parent",firstPaidParent);out.put("actual_material_owners",List.copyOf(materials));out.put("actual_material_frames",List.copyOf(materialFrames));
        out.put("checks",List.copyOf(checks));out.put("inputs",List.copyOf(inputs));out.put("actual_server",List.copyOf(server));out.put("actual_skin",List.copyOf(skins));out.put("actual_mesh",List.copyOf(meshes));out.put("actual_stops",List.copyOf(stops));
        out.put("actual_request_transitions",List.copyOf(transitions));
        out.put("actual_shared_wrist_frames",List.copyOf(sharedWristFrames));out.put("converted_staff_mesh_draws",convertedStaffMeshDraws);out.put("converted_mesh_scope","main world pass; shadow-only passes are separate");out.put("mesh_evidence","NativeSkillHeldSourceCapture.submitted after actual source model draw, joined to same-frame skin and wrist");
        out.put("actual_attack_meshes",List.copyOf(attackMeshes));
        out.put("closeout_scope",CLOSEOUT);out.put("compatibility",List.copyOf(compatibility));out.put("actual_body_handoffs",List.copyOf(handoffs));out.put("shared_native_draws",List.copyOf(sharedDraws));out.put("solar_shared_results",List.copyOf(solarResults));
        out.put("all_combos_scope",ALL_COMBOS);out.put("actual_combo_results",List.copyOf(comboResults));
        out.put("actual_render_facing_scopes",List.copyOf(facings));out.put("actual_facing_gate_returns",List.copyOf(facingGates));out.put("actual_normal_turn_inputs",List.copyOf(turnInputs));out.put("actual_attack_exit_skin",List.copyOf(attackSkins));out.put("actual_normal_frame_picture_requests",List.copyOf(photos));
        out.put("original_core5_count_changed",false);out.put("MC_distance_direction_speed_selection",true);out.put("native_B219A354_recovered",false);out.put("whole_Staff_movement_complete",false);out.put("visual_acceptance",false);return out;}
    public void close(){release();if(NativeSkillMeshRenderer.sustainedMeshProbe==ourMesh)NativeSkillMeshRenderer.sustainedMeshProbe=previousMesh;if(NativeSkillMeshRenderer.solarWristProbe==ourWrist)NativeSkillMeshRenderer.solarWristProbe=previousWrist;if(current==this)current=null;done=true;}
}
