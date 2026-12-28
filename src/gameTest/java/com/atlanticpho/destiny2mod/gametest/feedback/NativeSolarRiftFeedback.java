package com.atlanticpho.destiny2mod.gametest.feedback;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.client.*;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.gametest.GuardianMotionFeedbackFixture.Spec;
import com.atlanticpho.destiny2mod.gametest.GuardianMotionFeedbackFixture.Snapshot;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.*;
import java.lang.reflect.Field;
import java.util.*;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** Actual V/selection/walk/shot driver and read-only successful consumer hooks.
 * No subscriber, source evaluation, synthetic field/packet or cooldown refill. */
public final class NativeSolarRiftFeedback {
    private static final long HEAL=2979486803L,EMPOWER=2979486802L;
    private static final String PREFIX="warlock_solar_rift_",PRESENT="com.atlanticpho.destiny2mod.client.render.NativeSolarRiftPresentation";
    private static final String RECEIPT="com.atlanticpho.destiny2mod.client.render.NativeSolarFrameReceipt";
    private static final Gson JSON=new Gson();
    private static final Set<String> LIGHTS=Set.of("80C36D21","80C32BF8","80C32BFA","80C32BE0");
    private enum Step { SELECT,BASELINE,FIRST_V,FIRST_DEPLOY,INSIDE,LEAVE,OUTSIDE,RETURN,NATURAL,COOLDOWN,SECOND_DEPLOY,HARD,FINISH,DONE }
    private record Watch(long generation,UUID owner,long inventory,int target){}
    private record Origin(long frame,long serial,long cast,int owner,int sequence,int work,String particle,String material,Object geometry){}
    private record Projection(Object cast,long frame,long serial,Map<String,long[]> before){}
    private static final class Trial {
        final JsonObject deploy;final long cast,field,start,until;final Vec3 anchor;
        final List<JsonObject> frames=new ArrayList<>();final Set<String> particleWorks=new LinkedHashSet<>(),lightMaterials=new LinkedHashSet<>(),lightWorks=new LinkedHashSet<>();
        long stop=-1,firstDrawTick=-1,lastDrawTick=-1,serverGone=-1,photoFrame=-1;int quiet,groundFrames,particleFrames,lightFrames,modeFrames,lateModeFrames;
        boolean serverJoined,actionJoined,clientActionJoined,spendJoined,closed;Object actualCast;JsonObject clientAction,latestFrame;
        Trial(JsonObject p){deploy=p.deepCopy();cast=n(p,"castIdentity");field=n(p,"fieldEvent");start=n(p,"startedTick");until=n(p,"untilTick");anchor=vec(p.getAsJsonObject("anchor"));}
    }
    private static final class Run {
        final Spec spec;final long generation,inventory;final Set<String> failures=new LinkedHashSet<>();
        final JsonArray inputs=new JsonArray(),packets=new JsonArray(),server=new JsonArray(),gameplay=new JsonArray();
        final List<JsonObject> allServer=new ArrayList<>(),allGameplay=new ArrayList<>();final Map<Long,JsonObject> clientActions=new HashMap<>();
        Step step=Step.SELECT;long entered=-1,v1=-1,v2=-1,exit=-1,hard=-1,shotUntil=-1,lastServer=-1;
        int choice=-1,shotBursts;long enteredServer;boolean selectionSent,baselineShot,insideShot,outsideShot,hardSent,photoRequested,ready,overflow;
        JsonObject latest;Trial first,second;long firstSpend=-1;Object level;
        Run(Spec spec,long generation){this.spec=spec;this.generation=generation;inventory=healing(spec)?HEAL:EMPOWER;}
    }
    private static Run current;private static volatile Watch watch;private static long generation;
    private static final ArrayDeque<JsonObject> SERVER=new ArrayDeque<>();private static boolean overflow;
    private static final Map<String,Field> FIELDS=new java.util.concurrent.ConcurrentHashMap<>();
    private static final Map<Object,JsonObject> SPENDS=new java.util.concurrent.ConcurrentHashMap<>(),DAMAGE=new java.util.concurrent.ConcurrentHashMap<>();
    private static final Map<String,JsonObject> DAMAGE_RESULTS=new java.util.concurrent.ConcurrentHashMap<>(),HURTS=new java.util.concurrent.ConcurrentHashMap<>();
    private static final IdentityHashMap<Object,Origin> ORIGINS=new IdentityHashMap<>();
    private static final IdentityHashMap<Object,Projection> PROJECTIONS=new IdentityHashMap<>();
    private static final List<JsonObject> DRAWN=new ArrayList<>();private static long drawFrame=-1,drawSerial=-1,lastComplete=-1;
    private static Map<String,long[]> lightsBefore;private static long lightFrame,lightSerial;
    public static List<Spec> cases(){return List.of(new Spec(PREFIX+"healing_lifecycle","destiny2mod:sunshot_gun","solar_rift",1500,false,false,0),
        new Spec(PREFIX+"empowering_lifecycle","destiny2mod:sunshot_gun","solar_rift",1500,false,false,0));}
    public static boolean matches(Spec s){return s!=null&&matches(s.id());}
    public static boolean matches(String id){return id!=null&&(id.equals(PREFIX+"healing_lifecycle")||id.equals(PREFIX+"empowering_lifecycle"));}
    public static boolean healing(Spec s){return s!=null&&s.id().equals(PREFIX+"healing_lifecycle");}
    public static void begin(Spec s){cleanup();if(matches(s))current=new Run(s,generation);}
    private static Object f(Object o,String name){if(o==null)return null;Class<?> c=o instanceof Class<?> x?x:o.getClass();String key=c.getName()+"#"+name;
        try{Field a=FIELDS.get(key);if(a==null){a=c.getDeclaredField(name);a.setAccessible(true);FIELDS.put(key,a);}return a.get(o instanceof Class<?>?null:o);}
        catch(ReflectiveOperationException e){throw new IllegalStateException("Actual Rift reader missing "+key,e);}}
    private static Object sf(String cls,String name){try{return f(Class.forName(cls),name);}catch(ClassNotFoundException e){throw new IllegalStateException("Actual Rift class absent "+cls,e);}}
    private static long number(Object o,String key){Object x=f(o,key);if(!(x instanceof Number n))throw new IllegalStateException("Actual numeric field "+key);return n.longValue();}
    private static long n(JsonObject o,String key){return o.get(key).getAsLong();}
    private static boolean b(JsonObject o,String key){return o.has(key)&&o.get(key).getAsBoolean();}
    private static Vec3 vec(JsonObject o){return new Vec3(o.get("x").getAsDouble(),o.get("y").getAsDouble(),o.get("z").getAsDouble());}
    private static void require(Run r,boolean pass,String why){if(!pass)r.failures.add(why);}
    private static Map<?,?> map(Object o){if(!(o instanceof Map<?,?> m))throw new IllegalStateException("Actual Rift map required");return m;}
    private static Collection<?> values(Object o){return o instanceof Map<?,?> m?m.values():o instanceof Collection<?> c?c:List.of();}
    private static JsonObject row(String type,long tick){var j=new JsonObject();j.addProperty("type",type);j.addProperty("actual_tick",tick);return j;}
    private static void enqueue(JsonObject j){var w=watch;if(w==null)return;j.addProperty("generation",w.generation());synchronized(SERVER){if(SERVER.size()>=4096){overflow=true;return;}SERVER.addLast(j);}}
    /** The action packet deliberately uses NaN for an unspecified facing on non-dodges.
     * Keep this optional input missing in JSON; identity, source timing and axis remain actual. */
    private static JsonElement actionSnapshot(GuardianActionPacket a){
        if(a==null)return JsonNull.INSTANCE;
        var j=new JsonObject();j.addProperty("entityId",a.entityId());j.addProperty("action",a.action());
        j.addProperty("start",a.start());j.addProperty("duration",a.duration());j.addProperty("dx",a.dx());j.addProperty("dz",a.dz());
        j.addProperty("instance",a.instance());j.addProperty("serverPublishedTick",a.serverPublishedTick());
        boolean present=Float.isFinite(a.facing());j.add("facing",present?new JsonPrimitive(a.facing()):JsonNull.INSTANCE);
        j.addProperty("facing_present",present);
        if(!present){j.addProperty("facing_missing_reason",Float.isNaN(a.facing())?"packet_unspecified_facing":"packet_nonfinite_facing");
            j.addProperty("facing_original_f32_bits",Integer.toUnsignedString(Float.floatToRawIntBits(a.facing()),16));}
        return j;
    }
    private static Object actualRift(ServerPlayer p){return map(sf("com.atlanticpho.destiny2mod.ability.NativeClassGameplay","RIFTS")).get(p);}
    private static JsonObject field(Object rift){if(rift==null)return null;var j=new JsonObject();var profile=(NativeClassGameplay.Profile)f(rift,"profile");
        j.addProperty("inventory",profile.inventoryHash());j.addProperty("cast",number(rift,"castIdentity"));j.addProperty("field",number(rift,"effectId"));
        j.addProperty("start",number(rift,"started"));j.addProperty("until",number(rift,"until"));j.addProperty("radius",profile.radius());j.add("anchor",JSON.toJsonTree(f(rift,"position")));
        j.addProperty("actual_record_object",System.identityHashCode(rift));return j;}
    private static long ownGrant(ServerPlayer p){Object state=map(sf("com.atlanticpho.destiny2mod.ability.NativeClassGameplay","EMPOWERED")).get(p);if(state==null)return -1;
        Object grant=map(f(state,"grants")).get(p);return grant==null?-1:number(grant,"until");}
    /** No state mutation: called by the existing Fixture's actual server tick. */
    public static void serverTick(ServerPlayer p,Spec s){var w=watch;if(w==null||!matches(s)||!w.owner().equals(p.getUUID()))return;
        var j=row("server",p.level().getGameTime());j.addProperty("owner",p.getId());j.addProperty("owner_object",System.identityHashCode(p));j.addProperty("UUID",p.getUUID().toString());
        j.addProperty("dimension",p.level().dimension().location().toString());j.add("position",JSON.toJsonTree(p.position()));j.addProperty("grounded",p.onGround());
        var entry=NativeClassAnimations.selected(p);j.addProperty("selected_inventory",entry==null?0:entry.inventoryHash());j.addProperty("cooldown",p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get()));j.addProperty("actual_class_stat",ArmorEffects.value(p,ArmorStat.CLASS));j.addProperty("actual_class_recovery_step",ArmorEffects.step(p,ArmorStat.CLASS));
        j.addProperty("paid_super",p.getData(ModAttachmentTypes.SUPER_ACTIVE.get()));j.addProperty("element",p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()).element().name());
        var a=GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.HUNTER_THROW);j.add("actual_action",actionSnapshot(a));
        var rift=actualRift(p);var r=field(rift);j.add("field",r);if(rift!=null)j.addProperty("inside_actual_radius",p.getBoundingBox().distanceToSqr((Vec3)f(rift,"position"))<=Math.pow(((NativeClassGameplay.Profile)f(rift,"profile")).radius(),2));
        j.addProperty("health",p.getHealth());j.addProperty("own_grant_until",ownGrant(p));j.addProperty("actual_empowered_reader_until",p.getPersistentData().getLong("d2_empowered_until"));enqueue(j);}
    public static void spendBegin(ServerPlayer p,NativeClassGameplay.Profile profile){var w=watch;if(w==null||!w.owner().equals(p.getUUID())||profile.inventoryHash()!=w.inventory())return;
        var j=row("paid_spend",p.level().getGameTime());j.addProperty("inventory",profile.inventoryHash());j.addProperty("before",p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get()));SPENDS.put(p,j);}
    public static void spendReturned(ServerPlayer p,NativeClassGameplay.Profile profile){var j=SPENDS.remove(p);if(j==null)return;j.addProperty("after",p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get()));enqueue(j);}
    /** Called only around pulse's one original SourceHealing.heal invocation. */
    public static void healingReturned(LivingEntity healer,LivingEntity target,float amount,float before,float after){var w=watch;
        if(w==null||w.inventory()!=HEAL||!(healer instanceof ServerPlayer p)||!p.getUUID().equals(w.owner())||target!=p)return;
        var j=row("owned_Rift_heal_consumed",p.level().getGameTime());j.add("field",field(actualRift(p)));j.addProperty("amount_argument",amount);j.addProperty("before",before);j.addProperty("after",after);enqueue(j);}
    private static String hitKey(LivingEntity target,DamageSource source){return System.identityHashCode(target)+"/"+System.identityHashCode(source);}
    private static ServerPlayer gunOwner(DamageSource source){var w=watch;return w!=null&&w.inventory()==EMPOWER&&source instanceof ShotContext.GunDamageSource
        &&source.getEntity() instanceof ServerPlayer p&&p.getUUID().equals(w.owner())?p:null;}
    public static void armorDamageBegin(LivingIncomingDamageEvent e){var p=gunOwner(e.getSource());var w=watch;if(p==null||w==null||e.getEntity().getId()!=w.target())return;
        var j=row("actual_GunDamageSource_ArmorEffects",p.level().getGameTime());j.addProperty("before",e.getAmount());j.addProperty("target",e.getEntity().getId());
        j.addProperty("source_object",System.identityHashCode(e.getSource()));j.addProperty("own_grant_until",ownGrant(p));j.addProperty("reader_until",p.getPersistentData().getLong("d2_empowered_until"));
        float base=ArmorStatRules.damage(ArmorStat.WEAPONS,ArmorEffects.value(p,ArmorStat.WEAPONS));var gun=(ShotContext.GunDamageSource)e.getSource();
        boolean actium=ActiumEffect.buff(p)&&ActiumEffect.weapon(gun.shot().weaponSnapshot());if(actium)base*=1.1f;
        j.addProperty("actual_other_weapon_scale",base);j.addProperty("actual_Actium_consumer",actium);j.add("field",field(actualRift(p)));DAMAGE.put(e,j);}
    public static void armorDamageReturned(LivingIncomingDamageEvent e){var j=DAMAGE.remove(e);if(j==null)return;j.addProperty("after",e.getAmount());j.addProperty("canceled",e.isCanceled());DAMAGE_RESULTS.put(hitKey(e.getEntity(),e.getSource()),j);}
    public static void hurtBegin(LivingEntity target,DamageSource source){var p=gunOwner(source);var w=watch;if(p==null||w==null||target.getId()!=w.target())return;
        var j=row("actual_hurt",p.level().getGameTime());j.addProperty("health_before",target.getHealth());HURTS.put(hitKey(target,source),j);}
    public static void hurtReturned(LivingEntity target,DamageSource source,boolean accepted){String key=hitKey(target,source);var before=HURTS.remove(key);var damage=DAMAGE_RESULTS.remove(key);if(before==null)return;
        if(damage==null)return;damage.addProperty("hurt_accepted",accepted);damage.add("health_before",before.get("health_before"));damage.addProperty("health_after",target.getHealth());enqueue(damage);}
    private static JsonObject packet(Object p){var j=new JsonObject();for(String key:List.of("phase","ownerId","owner","inventoryHash","castIdentity","fieldEvent","startedTick","publishedTick","untilTick","anchor"))j.add(key,JSON.toJsonTree(f(p,key)));return j;}
    /** RETURN of the real receive; no receiver call is made by this observer. */
    public static void lifecycleReturned(Object actual){var r=current;var mc=Minecraft.getInstance();if(r==null||mc.player==null)return;var p=packet(actual);
        if(n(p,"inventoryHash")!=r.inventory||n(p,"ownerId")!=mc.player.getId()||!p.get("owner").getAsString().equals(mc.player.getUUID().toString()))return;
        p.addProperty("delivery_tick",mc.level.getGameTime());p.addProperty("actual_receive_RETURN",true);r.packets.add(p);
        Trial t=trial(r,n(p,"fieldEvent"));if(n(p,"phase")==0){if(t==null){t=new Trial(p);if(r.first==null)r.first=t;else if(r.v2>=0&&r.second==null)r.second=t;else{require(r,false,"unexpected_third_Rift_field");return;}}
            require(r,t.cast==n(p,"castIdentity")&&t.start==n(p,"startedTick")&&t.until==n(p,"untilTick"),"tracking_refresh_restarted_actual_field");}
        else if(t!=null&&t.stop<0)t.stop=n(p,"publishedTick");}
    private static Trial trial(Run r,long id){return r.first!=null&&r.first.field==id?r.first:r.second!=null&&r.second.field==id?r.second:null;}
    private static Trial castTrial(Run r,long cast){return r.first!=null&&r.first.cast==cast?r.first:r.second!=null&&r.second.cast==cast?r.second:null;}
    private static JsonObject actualField(JsonObject sample){return sample.has("field")&&sample.get("field").isJsonObject()?sample.getAsJsonObject("field"):null;}
    private static void drain(Run r){synchronized(SERVER){r.overflow|=overflow;while(!SERVER.isEmpty()){var j=SERVER.removeFirst();if(n(j,"generation")!=r.generation)continue;
        if(j.get("type").getAsString().equals("server")){r.latest=j;r.allServer.add(j);require(r,n(j,"paid_super")==0,"Rift_case_started_unrelated_paid_super");
            if(r.server.size()<400&&(n(j,"actual_tick")%10==0||n(j,"cooldown")==0||j.has("actual_action")&&j.get("actual_action").isJsonObject()))r.server.add(j);
            for(var t:new Trial[]{r.first,r.second})if(t!=null){var a=actualField(j);if(a!=null&&n(a,"field")==t.field){t.serverJoined=true;require(r,n(a,"cast")==t.cast&&n(a,"start")==t.start&&n(a,"until")==t.until,"server_packet_field_clock_mismatch");}
                else if(t.serverJoined&&t.serverGone<0)t.serverGone=n(j,"actual_tick");}
        }else{r.allGameplay.add(j);if(r.gameplay.size()<300)r.gameplay.add(j);}
    }}for(var t:new Trial[]{r.first,r.second})if(t!=null){for(var a:r.allServer)if(a.get("actual_action") instanceof JsonObject action&&n(action,"instance")==t.cast){
        t.actionJoined=n(action,"action")==159;require(r,t.start-n(action,"start")==NativeClassGameplay.profile(r.inventory).releaseTick(),"actual_action159_release_to_DEPLOY_not_profile8");
        for(var e:r.allGameplay)if(e.get("type").getAsString().equals("paid_spend")&&n(e,"actual_tick")==n(action,"start")){t.spendJoined=true;require(r,n(e,"before")==0&&n(e,"after")==900,"class_payment_did_not_consume_actual900_cooldown");}}
        require(r,t.until-t.start==300,"actual_Rift_DEPLOY_duration_not300");}}
    private static void event(Run r,String name,long now){var j=row(name,now);if(r.latest!=null)j.addProperty("latest_actual_server_tick",n(r.latest,"actual_tick"));r.inputs.add(j);}
    private static void step(Run r,Step s,long now){r.step=s;r.entered=now;r.enteredServer=r.latest==null?0:n(r.latest,"actual_tick");r.shotUntil=-1;r.shotBursts=0;event(r,"phase_"+s,now);}
    private static void keys(Minecraft mc,int forward,boolean shoot){mc.options.keyUp.setDown(forward>0);mc.options.keyDown.setDown(forward<0);mc.options.keyLeft.setDown(false);mc.options.keyRight.setDown(false);
        mc.options.keyJump.setDown(false);mc.options.keyShift.setDown(false);mc.options.keySprint.setDown(false);mc.options.keyAttack.setDown(shoot);mc.options.keyUse.setDown(false);}
    private static boolean clientReady(){Object s=f(AbilityClient.class,"state");return s instanceof AbilityStatePacket a&&a.available()&&a.cooldown()==0;}
    private static boolean configured(Run r){return r.latest!=null&&n(r.latest,"selected_inventory")==r.inventory&&GuardianSkillClient.loadout!=null&&GuardianSkillClient.loadout.classAbility()==r.choice
        &&GuardianSkillClient.elementalLoadout!=null&&GuardianSkillClient.elementalLoadout.element()==GuardianElement.SOLAR;}
    private static boolean readyV(Minecraft mc,Run r){return configured(r)&&n(r.latest,"cooldown")==0&&clientReady()&&b(r.latest,"grounded")&&mc.player.onGround();}
    private static void pressV(Minecraft mc,Run r,long now){KeyMapping.click(AbilityClient.KEY.getKey());event(r,"normal_registered_V_mapping_"+AbilityClient.KEY.getKey().getName(),now);}
    private static void shoot(Minecraft mc,Run r,long now,String why){if(r.shotUntil>=0&&now-r.shotUntil>=10&&r.shotBursts<3)r.shotUntil=-1;if(r.shotUntil<0&&r.shotBursts<3){r.shotUntil=now+2;r.shotBursts++;event(r,why+"_burst"+r.shotBursts,now);}if(r.shotUntil>=0&&now<r.shotUntil){
        var target=mc.level.getEntity(watch.target());if(target!=null){var point=target.getBoundingBox().getCenter();var eye=mc.player.getEyePosition();float pitch=mc.player.getXRot(),yaw=mc.player.getYRot();
            for(int i=0;i<8;i++){var origin=com.atlanticpho.destiny2mod.combat.NativeThirdPersonAim.cameraOrigin(mc.player,eye,pitch,yaw);var direction=com.atlanticpho.destiny2mod.combat.NativeThirdPersonAim.cameraDirection(pitch,yaw);var wanted=point.subtract(origin);
                double actualPitch=Math.toDegrees(Math.atan2(-direction.y,Math.hypot(direction.x,direction.z))),actualYaw=Math.toDegrees(Math.atan2(-direction.x,direction.z));
                float dp=(float)(Math.toDegrees(Math.atan2(-wanted.y,Math.hypot(wanted.x,wanted.z)))-actualPitch),dy=net.minecraft.util.Mth.wrapDegrees((float)(Math.toDegrees(Math.atan2(-wanted.x,wanted.z))-actualYaw));
                pitch=Math.clamp(pitch+dp,-89,89);yaw+=dy;if(Math.abs(dp)+Math.abs(dy)<.001)break;}
            mc.player.turn(net.minecraft.util.Mth.wrapDegrees(yaw-mc.player.getYRot())/.15,(pitch-mc.player.getXRot())/.15);}
        keys(mc,0,true);com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator.fromLocalPlayer(mc.player).shoot();}}
    private static boolean damage(Run r,boolean empowered,long after){for(var e:r.allGameplay)if(e.get("type").getAsString().equals("actual_GunDamageSource_ArmorEffects")&&n(e,"actual_tick")>=after
        &&b(e,"hurt_accepted")&&!b(e,"canceled")&&e.get("health_after").getAsFloat()<e.get("health_before").getAsFloat()){
        boolean own=n(e,"own_grant_until")>n(e,"actual_tick");if(own!=empowered)continue;
        float before=e.get("before").getAsFloat(),actual=e.get("after").getAsFloat(),base=e.get("actual_other_weapon_scale").getAsFloat();
        float expected=before*base*(own?1.2f:1);require(r,Math.abs(expected-actual)<=Math.max(1e-5,Math.abs(expected)*1e-5),"actual_GunDamageSource_Rift_scale_differed_from_original1_2_writer");
        require(r,(n(e,"reader_until")>n(e,"actual_tick"))==own,"actual_empower_reader_not_owned_Rift_grant");return true;}return false;}
    private static boolean healed(Run r,Trial t){return r.allGameplay.stream().anyMatch(e->e.get("type").getAsString().equals("owned_Rift_heal_consumed")&&actualField(e)!=null&&n(actualField(e),"field")==t.field&&e.get("after").getAsFloat()>e.get("before").getAsFloat());}
    private static boolean fieldGone(Run r,Trial t){return t!=null&&t.stop>=0&&t.serverGone>=0&&t.quiet>=3&&t.closed;}
    public static void tick(Minecraft mc,Spec spec,Snapshot fixture,int age,long now){var r=current;if(r==null||!matches(spec)||mc.player==null||fixture==null||!fixture.id().equals(spec.id()))return;
        watch=new Watch(r.generation,mc.player.getUUID(),r.inventory,fixture.target());r.level=mc.level;keys(mc,0,false);mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);if(mc.getCameraEntity()!=mc.player)mc.setCameraEntity(mc.player);
        drain(r);if(r.latest==null)return;
        long actionIdentity=GuardianActionClient.actionInstance(mc.player);
        if(GuardianActionClient.actionKind(mc.player)==159&&actionIdentity>0&&!r.clientActions.containsKey(actionIdentity)){
            var motion=GuardianActionClient.motion(mc.player);if(motion!=null){var a=new JsonObject();a.addProperty("actual_instance",actionIdentity);a.addProperty("actual_action",motion.definition().action());
                a.addProperty("actual_start",motion.start());a.addProperty("actual_duration",motion.duration());a.addProperty("actual_cached_clip_object",System.identityHashCode(motion.clip()));
                a.addProperty("actual_clip_local_rig",motion.clip().localRig());a.addProperty("actual_client_tick",now);r.clientActions.put(actionIdentity,a);}}
        for(var t:new Trial[]{r.first,r.second})if(t!=null&&r.clientActions.containsKey(t.cast)){t.clientActionJoined=true;t.clientAction=r.clientActions.get(t.cast);}

        switch(r.step){
            case SELECT->{if(!r.selectionSent){var options=NativeClassAnimations.options(GuardianClass.WARLOCK,GuardianElement.SOLAR);for(int k=0;k<options.size();k++)if(options.get(k).entry()!=null&&options.get(k).entry().inventoryHash()==r.inventory)r.choice=k;
                require(r,r.choice>=0,"actual_mode_not_in_class_options");if(r.choice>=0){NetworkHandler.sendToServer(new SkillSelectionPacket(GuardianSkillClient.elementalLoadout,1,r.choice));r.selectionSent=true;event(r,"normal_class_selection_packet",now);}}
                if(readyV(mc,r)&&age>=40){if(r.inventory==EMPOWER)step(r,Step.BASELINE,now);else step(r,Step.FIRST_V,now);}}
            case BASELINE->{shoot(mc,r,now,"actual_baseline_gun_input");if(damage(r,false,r.enteredServer)){r.shotUntil=-1;step(r,Step.FIRST_V,now);}}
            case FIRST_V->{if(readyV(mc,r)){pressV(mc,r,now);r.v1=now;step(r,Step.FIRST_DEPLOY,now);}}
            case FIRST_DEPLOY->{if(r.first!=null&&r.first.serverJoined)step(r,Step.INSIDE,now);}
            case INSIDE->{if(r.first==null)break;long live=n(r.latest,"actual_tick")-r.first.start;
                if(r.inventory==EMPOWER&&live>=22)shoot(mc,r,now,"actual_in_field_gun_input");
                if(live>=45&&(r.inventory==HEAL?healed(r,r.first):damage(r,true,r.first.start))){r.shotUntil=-1;step(r,Step.LEAVE,now);}}
            case LEAVE->{keys(mc,-1,false);var a=actualField(r.latest);if(a!=null&&!b(r.latest,"inside_actual_radius")&&mc.player.position().distanceTo(r.first.anchor)>3.7){r.exit=n(r.latest,"actual_tick");step(r,Step.OUTSIDE,now);}}
            case OUTSIDE->{long t=n(r.latest,"actual_tick");require(r,!b(r.latest,"inside_actual_radius"),"actor_reentered_before_outside_window");
                if(r.inventory==HEAL){boolean outsideHeal=r.allGameplay.stream().anyMatch(e->e.get("type").getAsString().equals("owned_Rift_heal_consumed")&&n(e,"actual_tick")>r.exit+1);
                    require(r,!outsideHeal,"owned_Rift_heal_called_outside_actual_radius");if(t-r.exit>=25)step(r,Step.RETURN,now);}
                else if(t-r.exit>=20&&n(r.latest,"own_grant_until")<=t&&n(r.latest,"actual_empowered_reader_until")<=t){shoot(mc,r,now,"actual_outside_after15tick_grant_expiry_gun_input");
                    if(damage(r,false,r.exit+20)){r.shotUntil=-1;step(r,Step.RETURN,now);}}}
            case RETURN->{keys(mc,1,false);if(b(r.latest,"inside_actual_radius")&&mc.player.position().distanceTo(r.first.anchor)<2){keys(mc,0,false);step(r,Step.NATURAL,now);}}
            case NATURAL->{if(fieldGone(r,r.first)&&n(r.latest,"own_grant_until")<=n(r.latest,"actual_tick")){
                require(r,r.first.stop==r.first.until&&r.first.serverGone==r.first.until,"normal_STOP_and_actual_field_retirement_not_exact300_deadline");step(r,Step.COOLDOWN,now);}}
            case COOLDOWN->{if(readyV(mc,r)){event(r,"actual_paid900_counter_recovered_to_zero_without_refill",now);pressV(mc,r,now);r.v2=now;step(r,Step.SECOND_DEPLOY,now);}}
            case SECOND_DEPLOY->{if(r.second!=null&&r.second.serverJoined&&n(r.latest,"actual_tick")-r.second.start>=25&&r.second.modeFrames>=2){
                NetworkHandler.sendToServer(new GuardianLoadoutRequest(GuardianLoadoutRequest.ELEMENT,0,GuardianElement.ARC.ordinal()));r.hard=n(r.latest,"actual_tick");r.hardSent=true;event(r,"normal_ELEMENT_ARC_hard_field_exit",now);step(r,Step.HARD,now);}}
            case HARD->{if(fieldGone(r,r.second)&&r.latest.get("element").getAsString().equals("ARC")&&GuardianSkillClient.elementalLoadout.element()==GuardianElement.ARC
                    &&n(r.latest,"own_grant_until")<=n(r.latest,"actual_tick")&&n(r.latest,"actual_empowered_reader_until")<=n(r.latest,"actual_tick")){
                require(r,r.second.stop<r.second.until,"hard_STOP_not_before_original300_deadline");step(r,Step.FINISH,now);}}
            case FINISH->{if(now-r.entered>=8){step(r,Step.DONE,now);r.ready=true;}}
            case DONE->{}
        }
    }
    private static long serial(){return sf(RECEIPT,"casts")==null?0:((Number)sf(RECEIPT,"serial")).longValue()+1;}
    private static void drawSync(){long frame=GuardianPoseSockets.frame(),serial=serial();if(frame!=drawFrame||serial!=drawSerial){ORIGINS.clear();PROJECTIONS.clear();DRAWN.clear();drawFrame=frame;drawSerial=serial;}}
    private static Object actualCast(long cast,int owner){for(Object c:values(sf(PRESENT,"CASTS"))){Object id=f(c,"id");if(number(id,"cast")==cast&&number(id,"owner")==owner)return c;}return null;}
    /** Actual Collector.rasters RETURN: index original Work -> geometry only. */
    public static void particleOrigins(Object work,List<?> rasters){var r=current;if(r==null||serial()==0)return;drawSync();Object view=f(work,"view"),cast=f(view,"cast");if(!cast.getClass().getName().equals(PRESENT+"$FieldCast"))return;
        Object event=f(cast,"event");if(number(event,"inventoryHash")!=r.inventory)return;Object collected=f(f(work,"frame"),"collected"),effect=f(collected,"effect"),entry=null;
        for(Object e:values(f(f(cast,"batch"),"entries")))if(f(e,"effect")==effect){entry=e;break;}if(entry==null){require(r,false,"actual_Rift_effect_not_in_own_batch");return;}
        Object request=f(entry,"request"),phase=f(f(entry,"owner"),"phase");int seq=(int)number(phase,"sequence"),wi=(int)number(request,"workIndex");String particle=String.valueOf(f(f(entry,"source"),"tag"));
        for(Object raster:rasters){Object geometry=f(raster,"geometry");ORIGINS.put(geometry,new Origin(drawFrame,drawSerial,number(event,"castIdentity"),(int)number(event,"ownerId"),seq,wi,particle,String.valueOf(f(raster,"material")),geometry));}}
    /** Actual successful raster draw RETURN; no render/source method is called. */
    public static void particleDrawReturned(Object draw){var r=current;if(r==null||serial()==0)return;drawSync();Object geometry=f(draw,"geometry");var origin=ORIGINS.get(geometry);if(origin==null||number(geometry,"count")<=0||number(geometry,"instances")<=0)return;
        Object id=map(f(f(draw,"vertex"),"resources")).get("mc:particle_cast");if(id==null||number(id,"cast")!=origin.cast()||number(id,"owner")!=origin.owner())return;
        if(!origin.material().equals(String.valueOf(f(draw,"material"))))return;
        var row=row("actual_particle_draw_RETURN",Minecraft.getInstance().level.getGameTime());row.addProperty("frame",drawFrame);row.addProperty("serial",drawSerial);row.addProperty("cast",origin.cast());
        row.addProperty("owner",origin.owner());row.addProperty("sequence",String.format("%08X",origin.sequence()));row.addProperty("work",origin.work());row.addProperty("particle",origin.particle());row.addProperty("material",origin.material());
        row.addProperty("geometry_object",System.identityHashCode(geometry));row.addProperty("commands",1);DRAWN.add(row);}
    private static Map<String,long[]> pending(){var out=new LinkedHashMap<String,long[]>();for(var e:map(sf(RECEIPT,"pending")).entrySet()){
        Object k=e.getKey();String key=f(k,"domain")+"|"+f(k,"material")+"|"+f(k,"stage");out.put(key,((long[])e.getValue()).clone());}return out;}
    private static long added(Map<String,long[]> before,String domain,String material){long result=0;for(var e:pending().entrySet())if(e.getKey().startsWith(domain+"|"+material+"|Raster"))result+=e.getValue()[0]-(before.containsKey(e.getKey())?before.get(e.getKey())[0]:0);return result;}
    public static void projectionBegin(Object cast){var r=current;if(r==null||serial()==0||number(f(cast,"event"),"inventoryHash")!=r.inventory)return;drawSync();PROJECTIONS.put(cast,new Projection(cast,drawFrame,drawSerial,pending()));}
    public static void projectionReturned(Object cast){var r=current;if(r==null)return;var before=PROJECTIONS.remove(cast);if(before==null||before.frame()!=GuardianPoseSockets.frame()||before.serial()!=serial())return;
        String material=r.inventory==HEAL?"80C370D6":"80C3717A";long count=added(before.before(),"solar_rift_field_projection",material);if(count<=0)return;
        Object event=f(cast,"event");var row=row("actual_ground_draw_RETURN",Minecraft.getInstance().level.getGameTime());row.addProperty("frame",before.frame());row.addProperty("serial",before.serial());row.addProperty("cast",number(event,"castIdentity"));row.addProperty("field",number(event,"fieldEvent"));row.addProperty("material",material);row.addProperty("commands",count);
        var stamp=f(f(cast,"scene"),"projectionStamp");var stampRow=new JsonObject();if(stamp!=null)for(String name:List.of("sequence","work","resource","material","fieldEvent","quaternion","position","extent","sphereRadius","duration","born","destroyed","actualDrawFrame","actualDrawReceiptSerial","actualRemainingSeconds","actualOpacity","actualFactionRelationship","actualUploadedVertices","actualPassOverride","actualCameraInside"))stampRow.add(name,JSON.toJsonTree(f(stamp,name)));row.add("actual_projection_stamp",stampRow);DRAWN.add(row);var t=trial(r,number(event,"fieldEvent"));if(t!=null)t.actualCast=cast;}
    public static void lightsBegin(){if(current==null||serial()==0)return;drawSync();lightsBefore=pending();lightFrame=drawFrame;lightSerial=drawSerial;}
    public static void lightsReturned(Object result){var r=current;if(r==null||lightsBefore==null||lightFrame!=GuardianPoseSockets.frame()||lightSerial!=serial())return;
        for(Object actual:values(f(f(result,"lights"),"lights"))){String material=String.valueOf(f(actual,"rasterMaterial"));if(!LIGHTS.contains(material))continue;
            long count=added(lightsBefore,"light_raster",material);if(count<=0)continue;long handle=number(actual,"instance");
            for(Object cast:values(sf(PRESENT,"CASTS")))if(number(f(cast,"event"),"inventoryHash")==r.inventory)
                for(Object phase:values(f(f(cast,"scene"),"phases")))for(var item:map(f(f(phase,"auxiliary"),"lights")).entrySet())if(number(item.getValue(),"handle")==handle){
                    Object event=f(cast,"event");var row=row("actual_light_raster_RETURN",Minecraft.getInstance().level.getGameTime());row.addProperty("frame",lightFrame);row.addProperty("serial",lightSerial);
                    row.addProperty("cast",number(event,"castIdentity"));row.addProperty("field",number(event,"fieldEvent"));row.addProperty("sequence",String.format("%08X",(int)number(phase,"sequence")));
                    row.addProperty("work",((Number)item.getKey()).intValue());row.addProperty("source_tag",String.format("%08X",(int)number(actual,"sourceTag")));row.addProperty("actual_MC_light_handle",handle);
                    row.addProperty("material",material);row.addProperty("commands",1);row.addProperty("actual_material_total_commands",count);DRAWN.add(row);
                }
        }lightsBefore=null;}
    /** RETURN of Session.finishFrame: join only this completed receipt serial. */
    public static void frameCompleted(){var r=current;var mc=Minecraft.getInstance();if(r==null||mc.player==null)return;Object receipt=sf(RECEIPT,"latest");if(receipt==null)return;long serial=number(receipt,"serial");if(serial==lastComplete)return;lastComplete=serial;
        for(var t:new Trial[]{r.first,r.second})if(t!=null){Object live=null;for(Object c:values(sf(PRESENT,"CASTS")))if(number(f(c,"event"),"fieldEvent")==t.field)live=c;
            if(live!=null)t.actualCast=live;boolean accepted=values(sf(PRESENT,"ACCEPTED")).stream().anyMatch(a->number(f(a,"event"),"fieldEvent")==t.field);
            t.closed=t.actualCast!=null&&Boolean.TRUE.equals(f(t.actualCast,"closed"))&&map(f(f(t.actualCast,"batch"),"entries")).isEmpty();
            List<JsonObject> actual=DRAWN.stream().filter(j->n(j,"serial")==serial&&n(j,"frame")==GuardianPoseSockets.frame()
                &&(!j.has("cast")||n(j,"cast")==t.cast)).toList();boolean ground=actual.stream().anyMatch(j->j.get("type").getAsString().equals("actual_ground_draw_RETURN")&&n(j,"field")==t.field);
            boolean particles=actual.stream().anyMatch(j->j.get("type").getAsString().equals("actual_particle_draw_RETURN"));boolean lights=actual.stream().anyMatch(j->j.get("type").getAsString().equals("actual_light_raster_RETURN"));
            String modeSequence=r.inventory==HEAL?"80C32C70":"80C32BEE";
            boolean modeParticle=actual.stream().anyMatch(j->j.get("type").getAsString().equals("actual_particle_draw_RETURN")&&j.get("sequence").getAsString().equals(modeSequence)
                &&(r.inventory==HEAL?Set.of(13L,14L,15L).contains(n(j,"work")):n(j,"work")==16));
            Set<String> modeLights=new HashSet<>();for(var j:actual)if(j.get("type").getAsString().equals("actual_light_raster_RETURN"))modeLights.add(j.get("sequence").getAsString()+":"+n(j,"work")+"/"+j.get("material").getAsString());
            boolean persistentLights=modeLights.containsAll(r.inventory==HEAL?Set.of("80C32C70:3/80C32BF8","80C32C70:4/80C32BFA"):Set.of("80C32BEE:14/80C32BE0"));
            if(live!=null&&ground){long tick=number(receipt,"gameTick");if(t.firstDrawTick<0)t.firstDrawTick=tick;t.lastDrawTick=tick;t.groundFrames++;if(particles)t.particleFrames++;if(lights)t.lightFrames++;
                if(modeParticle&&persistentLights){t.modeFrames++;if(tick-t.start>=260)t.lateModeFrames++;if(tick-t.start>=30)t.photoFrame=GuardianPoseSockets.frame();}
                for(var j:actual){if(j.get("type").getAsString().equals("actual_particle_draw_RETURN"))t.particleWorks.add(j.get("sequence").getAsString()+":"+n(j,"work"));if(j.get("type").getAsString().equals("actual_light_raster_RETURN")){t.lightMaterials.add(j.get("material").getAsString());t.lightWorks.add(j.get("sequence").getAsString()+":"+n(j,"work"));}}
                {var row=row("completed_actual_Rift_source_frame",tick);row.addProperty("serial",serial);row.addProperty("frame",GuardianPoseSockets.frame());row.addProperty("cast",t.cast);row.addProperty("field",t.field);
                    row.add("actual_successful_draws",JSON.toJsonTree(actual));row.addProperty("actual_cast_object",System.identityHashCode(live));row.add("actual_frame_time",JSON.toJsonTree(f(live,"frameTime")));row.add("actual_simulation_time",JSON.toJsonTree(f(live,"simulationTime")));t.latestFrame=row;if(t.frames.size()<64&&(t.frames.size()<8||tick%20==0))t.frames.add(row);}}
            if(t.stop>=0&&live==null&&!accepted&&t.closed&&!ground&&!particles&&!lights)t.quiet++;else t.quiet=0;
        }}
    public static String frameCaptureKey(){var r=current;if(r==null||r.photoRequested||r.first==null)return null;var t=r.first;
        if(t.groundFrames>=3&&t.photoFrame==GuardianPoseSockets.frame())return r.spec.id()+"-actual-paid-Rift-field";return null;}
    public static JsonObject photoEvidence(){var r=current;var j=new JsonObject();if(r==null||frameCaptureKey()==null)return j;j.addProperty("actual_frame",r.first.photoFrame);j.addProperty("actual_cast",r.first.cast);j.addProperty("actual_field",r.first.field);j.add("actual_completed_source_frame",r.first.latestFrame==null?new JsonObject():r.first.latestFrame);return j;}
    public static void photoCaptured(){if(current!=null&&frameCaptureKey()!=null)current.photoRequested=true;}
    public static boolean ready(){return current!=null&&current.ready;}
    private static JsonObject trialJson(Run r,Trial t,boolean normal){var out=new JsonObject();if(t==null){require(r,false,"actual_paid_Rift_trial_missing");return out;}
        out.add("actual_DEPLOY",t.deploy);out.addProperty("actual_STOP_publication",t.stop);out.addProperty("actual_server_first_absent_tick",t.serverGone);out.addProperty("actual_server_identity_join",t.serverJoined);
        out.addProperty("actual_action159_identity_join",t.actionJoined);out.add("actual_client_action159",t.clientAction);out.addProperty("actual_spend0_to900_join",t.spendJoined);out.addProperty("actual_ground_frames",t.groundFrames);out.addProperty("actual_particle_frames",t.particleFrames);out.addProperty("actual_light_frames",t.lightFrames);out.addProperty("actual_selected_mode_ground_particle_persistent_light_frames",t.modeFrames);out.addProperty("actual_selected_mode_late260_frames",t.lateModeFrames);
        out.add("actual_original_particle_works",JSON.toJsonTree(t.particleWorks));out.add("actual_original_light_materials",JSON.toJsonTree(t.lightMaterials));out.add("actual_original_light_works",JSON.toJsonTree(t.lightWorks));out.add("actual_completed_frames",JSON.toJsonTree(t.frames));
        out.addProperty("actual_source_draw_tick_span",t.lastDrawTick-t.firstDrawTick);out.addProperty("actual_quiet_frames",t.quiet);out.addProperty("actual_cast_closed_batch_empty",t.closed);
        require(r,t.serverJoined&&t.actionJoined&&t.clientActionJoined&&t.spendJoined,"actual_paid159_field_spend_packet_identity_join_missing");require(r,t.until-t.start==300,"actual300_field_deadline_missing");
        require(r,t.modeFrames>=2&&!t.particleWorks.isEmpty(),"original_Rift_ground_particle_light_successful_consumers_missing");
        require(r,fieldGone(r,t),"actual_Rift_STOP_scene_quiet_cleanup_missing");if(normal)require(r,t.stop==t.until&&t.serverGone==t.until&&t.lastDrawTick-t.firstDrawTick>=260&&t.lateModeFrames>=2,"actual_full300_lifecycle_or260_draw_span_missing");
        else require(r,t.stop>=t.start&&t.stop<t.until,"actual_hard_STOP_before_original_deadline_missing");return out;}
    public static JsonObject finish(Spec spec){var r=current;var out=new JsonObject();out.addProperty("handled",r!=null&&matches(spec));if(r==null||!matches(spec)){out.add("failures",new JsonArray());return out;}
        require(r,r.ready&&!r.overflow,"Rift_actual_lifecycle_incomplete_or_observation_overflow");require(r,r.v1>=0&&r.v2>=0&&r.hardSent,"two_real_V_inputs_and_normal_element_hard_exit_missing");
        if(r.first!=null&&r.second!=null){require(r,r.first.cast!=r.second.cast&&r.first.field!=r.second.field,"second_Rift_reused_paid_or_field_identity");
            out.addProperty("actual_DEPLOY_start_interval_ticks",r.second.start-r.first.start);out.addProperty("900_wall_ticks_required_despite_armor_recovery",false);}
        require(r,r.photoRequested,"actual_paid_Rift_photo_join_not_requested");if(r.inventory==HEAL)require(r,r.first!=null&&healed(r,r.first)&&r.exit>=0,"actual_owned_heal_and_radius_exit_missing");
        else require(r,r.first!=null&&damage(r,false,0)&&damage(r,true,r.first.start)&&damage(r,false,r.exit+20),"actual_GunDamageSource_before_inside_outside1_2_consumption_missing");
        out.add("normal300_trial",trialJson(r,r.first,true));out.add("hard_element_trial",trialJson(r,r.second,false));out.add("actual_inputs",r.inputs);out.add("actual_delivered_packets",r.packets);out.add("actual_server_samples",r.server);out.add("actual_gameplay_consumers",r.gameplay);
        out.addProperty("source_resource_version","245114");out.addProperty("retained_getter_machinecode_ABI","245048");out.addProperty("gameplay_lifetime_cooldown_radius_MC_adapter",true);out.addProperty("native_external_modifier_actor_initialization_recovered",false);
        out.addProperty("observer_reexecutes_source_pose_clock_or_draw",false);out.addProperty("case_cooldown_refilled",false);out.addProperty("visual_acceptance",false);out.add("failures",JSON.toJsonTree(r.failures));return out;}
    public static void cleanup(){current=null;watch=null;SPENDS.clear();DAMAGE.clear();DAMAGE_RESULTS.clear();HURTS.clear();synchronized(SERVER){SERVER.clear();overflow=false;generation++;}ORIGINS.clear();PROJECTIONS.clear();DRAWN.clear();drawFrame=drawSerial=lastComplete=-1;lightsBefore=null;}
    private NativeSolarRiftFeedback(){}
}
