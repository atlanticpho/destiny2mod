package com.atlanticpho.destiny2mod.gametest.feedback;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.client.GuardianSkillClient;
import com.atlanticpho.destiny2mod.client.NativeIcarusDashClient;
import com.atlanticpho.destiny2mod.client.animation.NativeSkillCastClock;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.gametest.GuardianMotionFeedbackFixture.Spec;
import com.atlanticpho.destiny2mod.gametest.GuardianMotionFeedbackFixture.Snapshot;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.GuardianLoadoutRequest;
import com.atlanticpho.destiny2mod.network.IcarusDashStatePacket;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.google.gson.*;
import java.lang.reflect.Field;
import java.util.*;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

/** Test-only actual-input driver. It never starts a cast directly, writes a
 * velocity/budget, samples native motion, or renders a replacement frame. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeIcarusDashFeedback {
    private static final String CASE="warlock_icarus_dash_core",PHOTO=CASE+"-actual-inventory-after-confirmed-dash";
    private static final Gson JSON=new Gson();
    private enum Step { BASE,UNSELECTED_JUMP,UNSELECTED_WINDOW,EQUIP,GROUND_WINDOW,FIRST_JUMP,FIRST_START,FIRST_RUN,
        COOLDOWN_JUMP,COOLDOWN_WINDOW,WAIT_READY,SECOND_JUMP,SECOND_START,SECOND_RUN,MENU,ELEMENT,SETTLE,DONE }
    private record Watch(long generation,UUID owner){}
    private record Authority(long generation,long tick,UUID owner,int entity,int ownerObject,String dimension,
        boolean alive,boolean removed,boolean grounded,int airJumps,String guardian,String element,List<Long> aspects,
        int paidSuper,boolean selected,Map<String,Object> dash,Vec3 position,Vec3 delta,float yaw){}
    private record ClientActual(long tick,int ownerObject,IcarusDashStatePacket packet,long publication,
        boolean stopped,boolean cancelRequested,double lastConsumedElapsed,Vec3 position,Vec3 delta,boolean grounded){}
    private static final class Trial {
        final int forward,left;final long press;final Vec3 pressPosition,serverPressPosition;
        long instance=-1,accepted=-1,firstStoppedPublication=-1,serverRetirement=-1;boolean serverMatched;
        IcarusDashStatePacket packet;Vec3 lastPosition,serverRetirementPosition;float serverYaw;
        final List<ClientActual> client=new ArrayList<>();final List<Authority> server=new ArrayList<>();
        Trial(int forward,int left,long press,Vec3 position,Vec3 serverPosition){this.forward=forward;this.left=left;this.press=press;pressPosition=position;serverPressPosition=serverPosition;}
    }
    private static final class Run {
        final Spec spec;final long generation;final Set<String> failures=new LinkedHashSet<>();
        final JsonArray inputs=new JsonArray();final List<Authority> authority=new ArrayList<>();
        final List<ClientActual> client=new ArrayList<>();final Set<Long> instances=new LinkedHashSet<>();
        Step step=Step.BASE;long entered=-1,jump=-1,firstClientTick=-1,lastClientTick=-1,menuOpened=-1,capturedAt=-1;
        long priorServerInstance=-1;Authority latest;Trial first,second;
        boolean queried,equipSent,repeatPressed,groundRejected,unselectedRejected,cooldownRejected,elementSent,ready;
        boolean overflow,photoIssued;int guiPosts;InventoryScreen inventory;final Set<Long> guiFrames=new LinkedHashSet<>();
        Run(Spec spec,long generation){this.spec=spec;this.generation=generation;}
    }
    private static Run current;private static volatile Watch watch;private static long generation;
    private static final ArrayDeque<Authority> SERVER=new ArrayDeque<>();private static boolean overflow;
    private static final Map<String,Field> FIELDS=new HashMap<>();
    public static List<Spec> cases(){return List.of(new Spec(CASE,"minecraft:air","warlock_air_dash",400,false,false,2274196886L));}
    public static boolean matches(Spec spec){return spec!=null&&CASE.equals(spec.id());}
    public static void begin(Spec spec){cleanup();if(matches(spec))current=new Run(spec,generation);}
    /** Shared Fixture server-tick hook: reads already-published state only. */
    public static void serverTick(ServerPlayer p,Spec spec){
        var w=watch;if(w==null||!matches(spec)||!w.owner().equals(p.getUUID()))return;
        var loadout=p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());
        var actual=new Authority(w.generation(),p.level().getGameTime(),p.getUUID(),p.getId(),System.identityHashCode(p),
            p.level().dimension().location().toString(),p.isAlive(),p.isRemoved(),p.onGround(),p.getData(ModAttachmentTypes.AIR_JUMPS.get()),
            p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()).name(),loadout.element().name(),List.copyOf(loadout.aspects()),
            p.getData(ModAttachmentTypes.SUPER_ACTIVE.get()),NativeIcarusDashProfile.equipped(loadout),
            Map.copyOf(NativeIcarusDash.snapshot(p)),p.position(),p.getDeltaMovement(),p.getYRot());
        synchronized(SERVER){if(SERVER.size()>=512){overflow=true;return;}SERVER.addLast(actual);}
    }
    private static Object field(Object target,String name){
        Class<?> type=target instanceof Class<?> c?c:target.getClass();String key=type.getName()+"#"+name;
        try{var f=FIELDS.get(key);if(f==null){f=type.getDeclaredField(name);f.setAccessible(true);FIELDS.put(key,f);}return f.get(target instanceof Class<?>?null:target);}
        catch(ReflectiveOperationException e){throw new IllegalStateException("Actual Icarus consumer field missing: "+key,e);}
    }
    private static ClientActual client(Minecraft mc,long now){
        Object raw=field(NativeIcarusDashClient.class,"STATES");if(!(raw instanceof Map<?,?> rows))throw new IllegalStateException("Icarus actual STATES is not a map");
        Object state=rows.get(mc.player.getUUID());if(state==null||field(state,"owner")!=mc.player)return null;
        return new ClientActual(now,System.identityHashCode(mc.player),(IcarusDashStatePacket)field(state,"start"),
            ((Number)field(state,"publication")).longValue(),(Boolean)field(state,"stopped"),(Boolean)field(state,"cancelRequested"),
            ((NativeSkillCastClock)field(state,"clock")).lastElapsedTicks(),mc.player.position(),mc.player.getDeltaMovement(),mc.player.onGround());
    }
    private static long number(Map<String,Object> map,String key){Object value=map.get(key);if(!(value instanceof Number n))throw new IllegalStateException("Actual Icarus snapshot missing "+key);return n.longValue();}
    private static boolean active(Authority a){return a!=null&&Boolean.TRUE.equals(a.dash().get("active"));}
    private static long instance(Authority a){return active(a)?number(a.dash(),"instance"):-1;}
    private static void require(Run r,boolean pass,String why){if(!pass)r.failures.add(why);}
    private static void event(Run r,String input,long now){var j=new JsonObject();j.addProperty("input",input);j.addProperty("client_tick",now);
        if(r.latest!=null)j.addProperty("latest_actual_server_tick",r.latest.tick());r.inputs.add(j);}
    private static void step(Run r,Step next,long now){r.step=next;r.entered=now;r.jump=-1;event(r,"phase_"+next.name(),now);}
    private static void keys(Minecraft mc,boolean forward,boolean left,boolean jump){
        mc.options.keyUp.setDown(forward);mc.options.keyLeft.setDown(left);mc.options.keyJump.setDown(jump);
        mc.options.keyDown.setDown(false);mc.options.keyRight.setDown(false);mc.options.keyShift.setDown(false);
        mc.options.keySprint.setDown(false);mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);
        NativeIcarusDashClient.KEY.setDown(false);
    }
    private static void press(Minecraft mc,Run r,int forward,int left,long now,String why){
        keys(mc,forward>0,left>0,false);KeyMapping.click(NativeIcarusDashClient.KEY.getKey());
        event(r,why+"_registered_key_"+NativeIcarusDashClient.KEY.getKey().getName(),now);
    }
    private static boolean grounded(Minecraft mc,Run r){return r.latest!=null&&r.latest.grounded()&&mc.player.onGround();}
    private static boolean airborne(Minecraft mc,Run r){return r.latest!=null&&!r.latest.grounded()&&!mc.player.onGround();}
    private static boolean jump(Minecraft mc,Run r,long now){
        if(r.jump<0){if(!grounded(mc,r))return false;r.jump=now;keys(mc,false,false,true);event(r,"ordinary_ground_jump_key",now);return false;}
        return now>r.jump&&airborne(mc,r);
    }
    private static Trial trial(Run r,long instance){return r.first!=null&&r.first.instance==instance?r.first:r.second!=null&&r.second.instance==instance?r.second:null;}
    private static void drain(Run r){
        synchronized(SERVER){r.overflow|=overflow;while(!SERVER.isEmpty()){
            var a=SERVER.removeFirst();if(a.generation()!=r.generation)continue;r.latest=a;r.authority.add(a);
            require(r,a.paidSuper()==0,"paid_super_was_activated_in_ordinary_Icarus_case");
            long identity=instance(a);if(identity>0){r.instances.add(identity);var t=trial(r,identity);if(t!=null)t.server.add(a);}
            else if(r.priorServerInstance>0){var t=trial(r,r.priorServerInstance);if(t!=null&&t.serverRetirement<0){t.serverRetirement=a.tick();t.serverRetirementPosition=a.position();}}
            r.priorServerInstance=identity;
        }}
    }
    private static long lastActiveTick(Trial t){return t.server.stream().mapToLong(Authority::tick).max().orElse(-1);}
    /** Fixture reads and network cancellation can run at different sites in one server tick.
     * Bound the real STOP publication by actual same-instance authority observations. */
    private static boolean publicationWithinObservedRetirement(long publication,long lastActive,long firstInactive){
        return lastActive>=0&&firstInactive>=lastActive&&publication>=lastActive&&publication<=firstInactive;
    }
    private static void observe(Run r,ClientActual c){
        if(c==null)return;r.client.add(c);var t=trial(r,c.packet().instance());if(t==null)return;
        if(t.firstStoppedPublication<0){t.client.add(c);t.lastPosition=c.position();if(c.stopped())t.firstStoppedPublication=c.publication();}
        for(var a:r.authority)if(instance(a)==t.instance&&!t.serverMatched){
            t.serverMatched=true;t.serverYaw=a.yaw();
            var p=c.packet();var profile=NativeIcarusDashProfile.profile();
            require(r,number(a.dash(),"start_tick")==p.start(),"server_client_start_identity_mismatch");
            require(r,number(a.dash(),"deadline_tick")==p.start()+p.duration(),"server_client_deadline_mismatch");
            require(r,number(a.dash(),"ready_tick")==p.readyTick(),"server_client_ready_tick_mismatch");
            require(r,p.duration()==profile.durationTicks()&&p.readyTick()-p.start()==profile.cooldownTicks(),"actual_profile_clock_mismatch");
            var axis=NativeIcarusDashProfile.axis(t.forward,t.left,a.yaw());
            require(r,Math.abs(p.vx()-axis.x()*profile.blocksPerTick())<1e-6&&Math.abs(p.vz()-axis.z()*profile.blocksPerTick())<1e-6,"actual_server_direction_or_speed_mismatch");
            for(var earlier:r.authority)if(instance(earlier)==t.instance&&!t.server.contains(earlier))t.server.add(earlier);
        }
    }
    private static boolean accept(Run r,Trial t,ClientActual c,long now){
        if(c==null||c.stopped()||c.cancelRequested()||c.packet().phase()!=IcarusDashStatePacket.START
            ||r.first!=t&&r.first!=null&&c.packet().instance()==r.first.instance)return false;
        t.packet=c.packet();t.instance=c.packet().instance();t.accepted=now;observe(r,c);event(r,"actual_server_confirmed_START_"+t.instance,now);return true;
    }
    /** Called by the existing Segment's ClientTick.Post driver. */
    public static void tick(Minecraft mc,Spec spec,Snapshot fixture,int age,long now){
        var r=current;if(r==null||!matches(spec)||mc.player==null||mc.level==null)return;
        if(r.firstClientTick<0){r.firstClientTick=now;r.entered=now;watch=new Watch(r.generation,mc.player.getUUID());}
        r.lastClientTick=now;keys(mc,false,false,false);mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        if(mc.getCameraEntity()!=mc.player)mc.setCameraEntity(mc.player);
        if(fixture==null||!fixture.id().equals(spec.id()))return;
        drain(r);var c=client(mc,now);observe(r,c);if(r.latest==null)return;
        switch(r.step){
            case BASE->{
                if(!r.queried){NetworkHandler.sendToServer(new GuardianLoadoutRequest(GuardianLoadoutRequest.QUERY,0,0));r.queried=true;event(r,"actual_loadout_query",now);}
                if(r.latest.guardian().equals("WARLOCK")&&r.latest.element().equals("SOLAR")&&!r.latest.selected()
                    &&GuardianSkillClient.elementalLoadout!=null&&GuardianSkillClient.elementalLoadout.guardianClass().name().equals("WARLOCK")
                    &&GuardianSkillClient.elementalLoadout.element()==GuardianElement.SOLAR&&!NativeIcarusDashClient.selected()&&grounded(mc,r)&&age>=4)
                    step(r,Step.UNSELECTED_JUMP,now);
            }
            case UNSELECTED_JUMP->{if(jump(mc,r,now)){press(mc,r,1,0,now,"unselected_air_W_plus_dash");step(r,Step.UNSELECTED_WINDOW,now);}}
            case UNSELECTED_WINDOW->{
                require(r,r.instances.isEmpty()&&c==null,"unselected_key_created_dash");
                if(now-r.entered>=8&&grounded(mc,r)){r.unselectedRejected=r.instances.isEmpty()&&c==null;
                    NetworkHandler.sendToServer(new GuardianLoadoutRequest(GuardianLoadoutRequest.ASPECT,0,NativeIcarusDashProfile.INVENTORY));r.equipSent=true;
                    event(r,"normal_ASPECT_slot0_equip_83039195",now);step(r,Step.EQUIP,now);}
            }
            case EQUIP->{if(r.latest.selected()&&NativeIcarusDashClient.selected()&&grounded(mc,r)){
                press(mc,r,1,0,now,"selected_ground_W_plus_dash");step(r,Step.GROUND_WINDOW,now);}}
            case GROUND_WINDOW->{
                require(r,r.instances.isEmpty()&&c==null,"ground_key_created_dash");
                if(now-r.entered>=8&&grounded(mc,r)){r.groundRejected=r.instances.isEmpty()&&c==null;step(r,Step.FIRST_JUMP,now);}
            }
            case FIRST_JUMP->{if(jump(mc,r,now)){r.first=new Trial(1,0,now,mc.player.position(),r.latest.position());press(mc,r,1,0,now,"selected_air_forward_dash");step(r,Step.FIRST_START,now);}}
            case FIRST_START->{keys(mc,true,false,false);if(accept(r,r.first,c,now))step(r,Step.FIRST_RUN,now);}
            case FIRST_RUN->{
                if(!r.repeatPressed&&c!=null&&!c.stopped()&&instance(r.latest)==r.first.instance){
                    press(mc,r,1,0,now,"repeat_key_while_observed_active_identity");r.repeatPressed=true;}
                if(r.first.serverRetirement>=0&&r.first.firstStoppedPublication>=0){
                    require(r,r.first.packet!=null&&r.first.serverRetirement==r.first.packet.start()+r.first.packet.duration(),"forward_dash_did_not_reach_actual_natural_deadline");
                    require(r,r.first.packet!=null&&r.first.firstStoppedPublication==r.first.packet.start()+r.first.packet.duration(),"natural_STOP_publication_not_actual_deadline");
                    require(r,r.instances.size()==1,"repeat_created_second_instance_before_cooldown");step(r,Step.COOLDOWN_JUMP,now);}
            }
            case COOLDOWN_JUMP->{if(jump(mc,r,now)){
                require(r,number(r.latest.dash(),"ready_tick")>r.latest.tick()&&NativeIcarusDashClient.cooldownTicks()>0,"cooldown_rejection_input_not_inside_real_cooldown");
                press(mc,r,1,0,now,"fresh_air_jump_dash_during_real_cooldown");step(r,Step.COOLDOWN_WINDOW,now);}}
            case COOLDOWN_WINDOW->{
                require(r,r.instances.size()==1&&c!=null&&c.packet().instance()==r.first.instance,"cooldown_key_created_new_instance");
                if(now-r.entered>=8&&grounded(mc,r)){r.cooldownRejected=r.instances.size()==1;step(r,Step.WAIT_READY,now);}
            }
            case WAIT_READY->{if(!active(r.latest)&&grounded(mc,r)&&r.latest.tick()>=number(r.latest.dash(),"ready_tick")&&NativeIcarusDashClient.cooldownTicks()==0){
                event(r,"actual_server_ready_tick_reached_and_client_cooldown_zero",now);step(r,Step.SECOND_JUMP,now);}}
            case SECOND_JUMP->{if(jump(mc,r,now)){r.second=new Trial(0,1,now,mc.player.position(),r.latest.position());press(mc,r,0,1,now,"actual_ready_air_left_dash");step(r,Step.SECOND_START,now);}}
            case SECOND_START->{if(accept(r,r.second,c,now))step(r,Step.SECOND_RUN,now);}
            case SECOND_RUN->{if(c!=null&&c.packet().instance()==r.second.instance&&!c.stopped()&&!c.cancelRequested()
                    &&along(mc.player.position(),r.second.pressPosition,r.second.packet)>.20
                    &&instance(r.latest)==r.second.instance&&along(r.latest.position(),r.second.serverPressPosition,r.second.packet)>.10){
                r.inventory=new InventoryScreen(mc.player);r.guiPosts=0;r.menuOpened=now;mc.setScreen(r.inventory);
                event(r,"actual_InventoryScreen_open_after_second_confirmed_START",now);step(r,Step.MENU,now);}}
            case MENU->{
                require(r,mc.screen==r.inventory,"actual_inventory_screen_closed_before_GUI_capture");
                if(r.second.firstStoppedPublication>=0&&r.second.serverRetirement>=0){
                    require(r,c!=null&&c.cancelRequested()&&c.stopped(),"menu_did_not_publish_exact_instance_cancel_and_STOP");
                    require(r,r.second.packet!=null&&r.second.firstStoppedPublication<r.second.packet.start()+r.second.packet.duration(),"menu_STOP_not_before_original_deadline");
                    require(r,publicationWithinObservedRetirement(r.second.firstStoppedPublication,lastActiveTick(r.second),r.second.serverRetirement),"menu_STOP_publication_outside_actual_server_retirement_observation_interval");
                    if(r.photoIssued&&now>r.capturedAt){mc.setScreen(null);
                        NetworkHandler.sendToServer(new GuardianLoadoutRequest(GuardianLoadoutRequest.ELEMENT,0,GuardianElement.ARC.ordinal()));r.elementSent=true;
                        event(r,"normal_ELEMENT_ARC_after_menu_retirement",now);step(r,Step.ELEMENT,now);}
                }
            }
            case ELEMENT->{if(r.latest.element().equals("ARC")&&GuardianSkillClient.elementalLoadout!=null
                    &&GuardianSkillClient.elementalLoadout.element()==GuardianElement.ARC&&!active(r.latest)&&!NativeIcarusDashClient.active(mc.player))step(r,Step.SETTLE,now);}
            case SETTLE->{require(r,!active(r.latest)&&!NativeIcarusDashClient.active(mc.player)&&!r.latest.selected(),"Icarus_force_or_selection_remained_after_element_change");
                if(now-r.entered>=8){step(r,Step.DONE,now);r.ready=true;}}
            case DONE->{}
        }
    }
    /** Counts only the actual opened InventoryScreen's ordinary completed GUI
     * render callbacks. Screenshot is deferred to a later ClientTick, outside
     * world rendering, so the framebuffer contains the completed GUI. */
    @SubscribeEvent public static void screenCompleted(ScreenEvent.Render.Post event){var r=current;var mc=Minecraft.getInstance();
        if(r!=null&&r.step==Step.MENU&&r.inventory!=null&&event.getScreen()==r.inventory&&mc.screen==r.inventory){r.guiPosts++;r.guiFrames.add(GuardianPoseSockets.frame());}}
    public static String completedGuiCaptureKey(){var r=current;return r!=null&&r.step==Step.MENU&&r.guiFrames.size()>=2&&!r.photoIssued
        &&Minecraft.getInstance().screen==r.inventory&&r.guiFrames.contains(GuardianPoseSockets.frame())?PHOTO:null;}
    public static JsonObject completedGuiCaptureEvidence(){var r=current;var out=new JsonObject();if(r==null||completedGuiCaptureKey()==null)return out;
        out.addProperty("actual_screen_class",r.inventory.getClass().getName());out.addProperty("actual_screen_object",System.identityHashCode(r.inventory));
        out.addProperty("actual_completed_GUI_render_Post_count",r.guiPosts);out.add("actual_GUI_world_frame_ids",JSON.toJsonTree(r.guiFrames));
        out.addProperty("previous_completed_GUI_world_frame",GuardianPoseSockets.frame());out.addProperty("capture_phase","ClientTick.Post reads previous completed main FBO before closing screen");
        out.addProperty("K_menu_claim",false);return out;}
    /** Segment calls this only after its real capture appended the named SHOTS
     * entry. A denied/limited capture must not acknowledge this request. */
    public static void completedGuiCaptureIssued(long now){var r=current;if(r==null||completedGuiCaptureKey()==null)throw new IllegalStateException("No completed actual GUI capture is pending");
        r.photoIssued=true;r.capturedAt=now;event(r,"existing_controller_captured_previous_completed_InventoryScreen_frame",now);}
    public static boolean ready(){return current!=null&&current.ready;}
    private static double along(Vec3 actual,Vec3 origin,IcarusDashStatePacket packet){return ((actual.x-origin.x)*packet.vx()+(actual.z-origin.z)*packet.vz())/Math.hypot(packet.vx(),packet.vz());}
    private static JsonObject trialJson(Run r,Trial t,boolean natural){
        var out=new JsonObject();if(t==null)return out;out.addProperty("actual_instance",t.instance);out.addProperty("input_client_tick",t.press);
        out.addProperty("accepted_client_tick",t.accepted);out.add("actual_START",JSON.toJsonTree(t.packet));out.addProperty("actual_first_stopped_state_publication_tick",t.firstStoppedPublication);
        out.addProperty("actual_server_last_active_tick",lastActiveTick(t));out.addProperty("actual_server_first_inactive_tick",t.serverRetirement);
        out.addProperty("actual_STOP_publication_within_server_retirement_observation_interval",publicationWithinObservedRetirement(t.firstStoppedPublication,lastActiveTick(t),t.serverRetirement));out.addProperty("actual_server_client_identity_joined",t.serverMatched);
        out.add("actual_client_Post_after_runtime_consumer",JSON.toJsonTree(t.client));out.add("actual_server_active_samples",JSON.toJsonTree(t.server));
        require(r,t.instance>0&&t.packet!=null&&t.serverMatched,"confirmed_dash_missing_actual_both_end_identity");
        if(t.packet!=null&&t.lastPosition!=null){double dx=t.lastPosition.x-t.pressPosition.x,dz=t.lastPosition.z-t.pressPosition.z;
            double distance=Math.hypot(dx,dz),speed=Math.hypot(t.packet.vx(),t.packet.vz());
            double along=(dx*t.packet.vx()+dz*t.packet.vz())/speed;out.addProperty("actual_client_horizontal_displacement",distance);out.addProperty("actual_client_displacement_along_accepted_direction",along);
            require(r,along>(natural?.75:.15),"confirmed_dash_did_not_move_along_real_accepted_direction");}
        if(t.packet!=null&&t.serverRetirementPosition!=null){double distance=along(t.serverRetirementPosition,t.serverPressPosition,t.packet);
            out.addProperty("actual_server_displacement_along_accepted_direction",distance);require(r,distance>(natural?.75:.15),"confirmed_dash_missing_actual_server_directional_displacement");}
        if(natural){var moving=t.client.stream().filter(a->!a.grounded()&&!a.stopped()&&!a.cancelRequested()&&a.lastConsumedElapsed()<a.packet().duration()).toList();
            double lo=Double.POSITIVE_INFINITY,hi=Double.NEGATIVE_INFINITY,minHeight=lo,maxHeight=hi;boolean gravity=false;
            for(int i=0;i<moving.size();i++){var a=moving.get(i);lo=Math.min(lo,a.delta().y);hi=Math.max(hi,a.delta().y);minHeight=Math.min(minHeight,a.position().y);maxHeight=Math.max(maxHeight,a.position().y);
                if(i>0&&a.tick()>moving.get(i-1).tick()&&a.delta().y<moving.get(i-1).delta().y-.01)gravity=true;}
            out.addProperty("actual_airborne_Post_samples",moving.size());out.addProperty("actual_vertical_gravity_decrease_observed",gravity);
            if(!moving.isEmpty()){out.addProperty("actual_vertical_velocity_min",lo);out.addProperty("actual_vertical_velocity_max",hi);out.addProperty("actual_height_range",maxHeight-minHeight);}
            require(r,moving.size()>=3&&gravity&&hi-lo>.02&&maxHeight-minHeight>.02,"actual_vertical_gravity_or_height_progression_missing");
            double serverLo=Double.POSITIVE_INFINITY,serverHi=Double.NEGATIVE_INFINITY;for(var a:t.server){serverLo=Math.min(serverLo,a.position().y);serverHi=Math.max(serverHi,a.position().y);}
            if(!t.server.isEmpty())out.addProperty("actual_server_height_range",serverHi-serverLo);require(r,t.server.size()>=3&&serverHi-serverLo>.02,"actual_server_height_progression_missing");}
        return out;
    }
    public static JsonObject finish(Spec spec){var r=current;var out=new JsonObject();out.addProperty("handled",r!=null&&matches(spec));if(r==null||!matches(spec))return out;
        require(r,r.ready&&r.step==Step.DONE,"Icarus_normal_input_lifecycle_not_completed");require(r,!r.overflow,"actual_server_observation_queue_overflow");
        require(r,r.unselectedRejected&&r.groundRejected&&r.cooldownRejected,"actual_unselected_ground_or_cooldown_rejection_missing");
        require(r,r.repeatPressed&&r.instances.size()==2,"exactly_two_confirmed_instances_with_repeat_rejected_missing");
        require(r,r.photoIssued&&r.guiFrames.size()>=2,"actual_two_GUI_frames_and_later_tick_capture_missing");require(r,r.elementSent,"normal_element_change_request_missing");
        out.add("actual_forward_natural",trialJson(r,r.first,true));out.add("actual_side_menu_cancel",trialJson(r,r.second,false));
        out.add("actual_inputs",r.inputs);out.add("actual_server_snapshots",JSON.toJsonTree(r.authority));out.add("actual_client_snapshots",JSON.toJsonTree(r.client));
        out.add("actual_instances",JSON.toJsonTree(r.instances));out.add("actual_MC_profile",JSON.toJsonTree(NativeIcarusDashProfile.profile()));
        out.addProperty("actual_inventory_GUI_render_Posts",r.guiPosts);out.addProperty("actual_inventory_open_client_tick",r.menuOpened);
        out.add("actual_inventory_GUI_world_frame_ids",JSON.toJsonTree(r.guiFrames));
        out.addProperty("GUI_capture_issued_on_later_client_tick",r.capturedAt);out.addProperty("GUI_photo_name",PHOTO);out.addProperty("photo_is_K_menu",false);
        out.addProperty("profile_MC_adapter",true);out.addProperty("native_clip_or_FX_recovered",false);out.addProperty("Heat_Rises_extra_dash_or_cure_tested",false);
        out.addProperty("death_dimension_or_active_element_change_tested",false);out.addProperty("observer_writes_velocity_budgets_or_source_clock",false);
        out.addProperty("visual_acceptance",false);out.add("failures",JSON.toJsonTree(r.failures));return out;
    }
    public static void cleanup(){current=null;watch=null;synchronized(SERVER){SERVER.clear();overflow=false;generation++;}}
    private NativeIcarusDashFeedback(){}
}
