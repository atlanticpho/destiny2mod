package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.client.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;

/** Two additional native-feature cases. Normal V pays for each Arc field and normal F
 * starts Chaos while that field is live. Reflection only reads actual objects/receipts.
 * Native creator gates remain unresolved; the fixed240 lifetime is the MC adapter. */
public final class ArcNativeRiftClientSegment {
    public interface Host {
        void server(Consumer<ServerPlayer> work);
        /** Clear old skills/fixtures; prepare an idle grounded Arc Warlock, empty inventory,
         * no armor/regen effects, full super charge, zero class cooldown, ordinary gravity,
         * invulnerable on the isolated floor. Invoke ready on the real server after setup.
         * This does not activate V/F, create a field, or alter a native clock. */
        void fixture(Consumer<ServerPlayer> ready);
    }
    private static final long[] HASHES={25156515L,25156514L};
    private static final long CHAOS=1081893461L;
    private static final String PRESENT="com.atlanticpho.destiny2mod.client.render.NativeSolarRiftPresentation";
    private static final Gson JSON=new Gson();
    private static final Map<String,Field> FIELDS=new ConcurrentHashMap<>();
    private static final Map<String,Method> METHODS=new ConcurrentHashMap<>();
    private record State(int trial,long tick,int owner,String kind,String element,int classChoice,int cooldown,
        int charge,int food,float health,long empoweredUntil,int classAction,long classIdentity,int riftTicks,long riftUntil,
        SolarRiftLifecyclePacket tracking,SolarRiftLifecyclePacket actualField,boolean roaming,long roamingHash,long roamingIdentity,
        long selectedSuper,boolean emptyHand,double distanceToAnchor,long healthResetTick){}
    private static final class Trial {
        final int index;final long inventory;final List<State> server=new ArrayList<>();
        final List<Map<String,Object>> client=new ArrayList<>(),frames=new ArrayList<>(),inputs=new ArrayList<>();
        final List<String> checks=new ArrayList<>();final Set<Long> frameSerials=new HashSet<>();
        volatile SolarRiftLifecyclePacket field;volatile long healthResetTick=-1;
        long vTick=-1,fTick=-1,lastClientTick=-1;boolean selectChaos,pressedF,clientJoined,roamingJoined,expiryChecked;
        int sourceFrames,roamingFrames;Object actualCast;String failure;boolean complete;
        Trial(int index){this.index=index;inventory=HASHES[index];}
    }
    private final Host host;private final ConcurrentLinkedQueue<State> samples=new ConcurrentLinkedQueue<>();
    private final ConcurrentLinkedQueue<String> errors=new ConcurrentLinkedQueue<>();
    private final ConcurrentLinkedQueue<State> ready=new ConcurrentLinkedQueue<>();private final List<Trial> trials=new ArrayList<>();
    private volatile UUID owner;private volatile Trial trial;private volatile boolean done;
    private State latest;private int phase,age,total,chaosChoice=-1;private boolean fixturePending;
    private static volatile ArcNativeRiftClientSegment current;
    public ArcNativeRiftClientSegment(Host host){this.host=Objects.requireNonNull(host);current=this;
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(this);begin(0);}
    public boolean done(){return done;}
    public String failure(){return trials.stream().filter(t->t.failure!=null).map(t->t.inventory+": "+t.failure).reduce((a,b)->a+"; "+b).orElse(null);}
    private void begin(int index){
        owner=null;latest=null;phase=0;age=0;fixturePending=true;trial=new Trial(index);trials.add(trial);var t=trial;
        host.fixture(p->{p.getFoodData().setFoodLevel(10);p.getFoodData().setSaturation(0);p.setHealth(8);
            p.getPersistentData().remove("d2_empowered_until");owner=p.getUUID();ready.add(read(p,t));});
    }
    /** Real server Post, after production default-priority gameplay/lifecycle updates.
     * The only mutation is the explicitly requested post-expiry health fixture. */
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public void serverTick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event){
        var self=this;if(current!=self||self.done||!(event.getEntity() instanceof ServerPlayer p)||!p.getUUID().equals(self.owner))return;
        try{var t=self.trial;var field=t.field;long now=p.level().getGameTime();
            if(t.index==0&&field!=null&&now>=field.untilTick()+2&&t.healthResetTick<0){p.setHealth(8);t.healthResetTick=now;}
            self.samples.add(read(p,t));
        }catch(Throwable error){self.errors.add(error.toString());}
    }
    @SuppressWarnings("unchecked") private static State read(ServerPlayer p,Trial t){
        var map=(WeakIdentityMap<ServerPlayer,?>)sf(NativeArcRiftLifecycle.class,"FIELDS");Object actual=map.get(p);
        SolarRiftLifecyclePacket field=actual==null?null:(SolarRiftLifecyclePacket)f(actual,"packet");
        Object state=((Map<?,?>)sf(ArcClassAbilities.class,"STATES")).get(p.getUUID());
        boolean own=state!=null&&f(state,"owner")==p&&f(state,"level")==p.serverLevel();
        var packet=GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.CLASS);var roaming=NativeRoamingSupers.trackingState(p);
        var selected=NativeSuperAnimations.selected(p);var anchor=t.field==null?field:t.field;
        return new State(t.index,p.level().getGameTime(),p.getId(),ArcClassAbilities.kind(p).name(),GuardianLoadouts.current(p).element().name(),
            ArcClassAbilities.choice(p,"class"),p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get()),p.getData(ModAttachmentTypes.SUPER_CHARGE.get()),
            p.getFoodData().getFoodLevel(),p.getHealth(),p.getPersistentData().getLong("d2_empowered_until"),packet==null?0:packet.action(),packet==null?0:packet.instance(),
            own?((Number)f(state,"riftTicks")).intValue():0,own?((Number)f(state,"riftUntil")).longValue():0,
            NativeArcRiftLifecycle.tracking(p),field,NativeRoamingSupers.owns(p),roaming==null?0:roaming.inventoryHash(),roaming==null?0:roaming.castIdentity(),
            selected==null?0:selected.inventoryHash(),p.getMainHandItem().isEmpty()&&p.getOffhandItem().isEmpty(),anchor==null?-1:p.position().distanceTo(anchor.anchor()),t.healthResetTick);
    }
    private void check(boolean pass,String text){if(!pass)throw new IllegalStateException(text);trial.checks.add(text);}
    private static void same(SolarRiftLifecyclePacket expected,SolarRiftLifecyclePacket actual){
        if(actual==null||actual.inventoryHash()!=expected.inventoryHash()||actual.castIdentity()!=expected.castIdentity()
            ||actual.fieldEvent()!=expected.fieldEvent()||actual.startedTick()!=expected.startedTick()||actual.untilTick()!=expected.untilTick()
            ||actual.ownerId()!=expected.ownerId()||!actual.owner().equals(expected.owner())||!actual.anchor().equals(expected.anchor()))
            throw new IllegalStateException("Rift actual identity/anchor/deadline changed");
    }
    public void tick(){
        if(done)return;try{
            var mc=Minecraft.getInstance();if(mc.player==null||mc.level==null)throw new IllegalStateException("Rift actual client disappeared");
            if(++total>1100||++age>450)throw new IllegalStateException("Rift segment timeout phase="+phase+" field="+trial.inventory);
            String serverError=errors.poll();if(serverError!=null)throw new IllegalStateException("Actual Rift server observer: "+serverError);
            var t=trial;for(State s;(s=samples.poll())!=null;)if(s.trial()==t.index){latest=s;t.server.add(s);}
            if(fixturePending){State r;do{r=ready.poll();}while(r!=null&&r.trial()!=t.index);if(r==null)return;fixturePending=false;latest=r;t.server.add(r);
                check(r.kind().equals("WARLOCK")&&r.element().equals("ARC")&&r.food()==10&&r.emptyHand(),"real Arc Warlock empty-hand food10 fixture");
                check(r.cooldown()==0&&r.charge()==FistsRules.CHARGE&&r.actualField()==null&&!r.roaming(),"fixture clears old skill and grants one full super charge");
                NetworkHandler.sendToServer(new SkillSelectionPacket(GuardianSkillClient.elementalLoadout,0,0));NetworkHandler.sendToServer(new SkillSelectionPacket(GuardianSkillClient.elementalLoadout,1,t.index));phase=1;return;
            }
            if(latest==null)return;
            if(phase==1){Object clientState=sf(AbilityClient.class,"state");
                if(latest.classChoice()!=t.index||GuardianSkillClient.loadout==null||GuardianSkillClient.loadout.classAbility()!=t.index
                    ||!(clientState instanceof AbilityStatePacket a)||!a.available()||a.cooldown()!=0||AbilityClient.arcBusy())return;
                t.vTick=latest.tick();KeyMapping.click(AbilityClient.KEY.getKey());input("normal_V",t);phase=2;return;}
            if(phase==2){if(latest.tracking()==null)return;var p=latest.tracking();
                check(p.inventoryHash()==t.inventory&&latest.cooldown()>0,"actual V deployment pays class cooldown and preserves Arc inventory");
                check(latest.classAction()==24&&latest.classIdentity()==p.castIdentity()&&GuardianActionIdentity.valid(p.castIdentity()),"deployed field belongs to real accepted action24");
                check(p.untilTick()-p.startedTick()==240&&latest.riftUntil()==p.untilTick(),"gameplay and original-field presentation share fixed world240 deadline");
                same(p,latest.actualField());t.field=p;phase=3;
            }
            if(phase!=3)return;
            var field=t.field;long now=latest.tick(),fieldAge=now-field.startedTick();
            captureClient(t);
            if(now<field.untilTick()){
                same(field,latest.tracking());same(field,latest.actualField());
                if(latest.riftTicks()!=field.untilTick()-now)throw new IllegalStateException("Rift gameplay clock paused/drifted at age "+fieldAge);
            }
            if(fieldAge>=120&&!t.selectChaos){
                chaosChoice=-1;for(int i=0;i<NativeSuperAnimations.options(GuardianClass.WARLOCK,GuardianElement.ARC).size()+NativeSuperAnimations.offset(GuardianClass.WARLOCK,GuardianElement.ARC);i++){
                    var entry=NativeSuperAnimations.selected(GuardianClass.WARLOCK,GuardianElement.ARC,i);if(entry!=null&&entry.inventoryHash()==CHAOS)chaosChoice=i;}
                check(chaosChoice>=0,"Chaos choice resolves by actual source inventory");NetworkHandler.sendToServer(new SkillSelectionPacket(GuardianSkillClient.elementalLoadout,0,chaosChoice));t.selectChaos=true;input("normal_Chaos_selection",t);
            }
            if(fieldAge>=145&&!t.pressedF){
                if(latest.selectedSuper()!=CHAOS||SuperClient.importedSelection()==null||SuperClient.importedSelection().inventoryHash()!=CHAOS){
                    if(fieldAge>165)throw new IllegalStateException("Normal Chaos selection did not synchronize");return;}
                check(latest.charge()==FistsRules.CHARGE&&!latest.roaming(),"Chaos begins from the one fixture charge while Rift is live");
                KeyMapping.click(SuperClient.SUPER.getKey());t.pressedF=true;t.fTick=now;input("normal_F_Chaos",t);
            }
            if(latest.roaming()&&latest.roamingHash()==CHAOS&&GuardianActionIdentity.valid(latest.roamingIdentity())&&latest.charge()<FistsRules.CHARGE)t.roamingJoined=true;
            if(fieldAge>=180&&!t.roamingJoined)throw new IllegalStateException("Real paid F did not enter Chaos native roaming during Rift");
            if(now>=field.untilTick()+2&&!t.expiryChecked){
                var exact=t.server.stream().filter(s->s.tick()==field.untilTick()+2).findFirst().orElseThrow(()->new IllegalStateException("Missing actual until+2 server Post"));
                check(exact.actualField()==null&&exact.tracking()==null&&exact.riftTicks()==0,"until+2 actual FIELDS and gameplay field are retired");
                check(exact.roaming()&&exact.roamingHash()==CHAOS,"world240 expires while actual NativeRoaming owns the actor");
                check(clientAbsent(t),"until+2 client ACCEPTED and CASTS contain no old Arc field");
                if(t.index==0)check(exact.healthResetTick()==field.untilTick()+2&&exact.health()==8,"authorized health8 fixture ran at exact until+2 server Post");
                else check(exact.empoweredUntil()<=field.untilTick()+5,"empowering last writer retains at most its existing fifteen-tick buff tail");
                t.expiryChecked=true;
            }
            if(now>=field.untilTick()+22){
                var late=t.server.stream().filter(s->s.tick()>=field.untilTick()+2&&s.tick()<=field.untilTick()+22).toList();
                check(late.size()==21,"all twenty-one actual expiry-window server samples retained");
                check(late.stream().allMatch(s->s.actualField()==null&&s.riftTicks()==0),"expired Rift does not resume inside the native roaming early-return branch");
                if(t.index==0){check(late.stream().allMatch(s->s.health()==8&&s.food()==10),"health stays8 through until+22 with natural regeneration disabled by food10");
                    check(t.server.stream().anyMatch(s->s.tick()>field.startedTick()&&s.tick()<field.untilTick()&&s.health()>8),"healing field actually healed before expiry");}
                else {long bound=late.getFirst().empoweredUntil();check(late.stream().allMatch(s->s.empoweredUntil()<=bound&&s.empoweredUntil()<=field.untilTick()+5),"no empowering timestamp rewrite through until+22");
                    check(t.server.stream().anyMatch(s->s.tick()>field.startedTick()&&s.tick()<field.untilTick()&&s.empoweredUntil()>s.tick()),"empowering field actually wrote a live buff before expiry");}
                check(t.clientJoined&&t.sourceFrames>=2&&t.roamingFrames>=1,"Arc field source CPU/particle/material execution joined before and during actual Chaos");
                check(clientAbsent(t),"client field remains absent without replay at until+22");finishCase(null);
            }
        }catch(Throwable error){finishCase(error.toString());}
    }
    private void input(String name,Trial t){t.inputs.add(Map.of("input",name,"server_tick",latest.tick(),"client_tick",Minecraft.getInstance().level.getGameTime()));}
    private void finishCase(String error){var t=trial;t.failure=error;t.complete=true;owner=null;if(t.index==0)begin(1);else done=true;}
    private static boolean matches(SolarRiftLifecyclePacket p,Trial t){return t.field!=null&&p.castIdentity()==t.field.castIdentity()&&p.fieldEvent()==t.field.fieldEvent()&&p.owner().equals(t.field.owner());}
    private boolean clientAbsent(Trial t){for(String name:List.of("ACCEPTED","CASTS"))for(Object o:((Map<?,?>)sf(PRESENT,name)).values())if(matches((SolarRiftLifecyclePacket)f(o,"event"),t))return false;return true;}
    private void captureClient(Trial t){
        boolean accepted=false;Object cast=null;for(Object a:((Map<?,?>)sf(PRESENT,"ACCEPTED")).values())if(matches((SolarRiftLifecyclePacket)f(a,"event"),t)){
            same(t.field,(SolarRiftLifecyclePacket)f(a,"event"));accepted=true;}
        for(Object c:((Map<?,?>)sf(PRESENT,"CASTS")).values())if(matches((SolarRiftLifecyclePacket)f(c,"event"),t)){same(t.field,(SolarRiftLifecyclePacket)f(c,"event"));cast=c;}
        long tick=Minecraft.getInstance().level.getGameTime();if(t.lastClientTick!=tick){t.lastClientTick=tick;t.client.add(Map.of("client_tick",tick,"server_tick",latest.tick(),"accepted",accepted,"cast",cast!=null));}
        if(cast==null)return;t.actualCast=cast;t.clientJoined|=accepted;
        Object scene=f(cast,"scene");var sequences=new LinkedHashSet<String>();for(Object phase:(Collection<?>)f(scene,"phases"))sequences.add(String.format("%08X",((Number)f(phase,"sequence")).intValue()));
        String mode=t.index==0?"80C32C70":"80C32BEE";if(!sequences.equals(Set.of("80C32B1D",mode)))throw new IllegalStateException("Different original Arc field sequences "+sequences);
        Object frame=call("com.atlanticpho.destiny2mod.client.render.NativeSolarFrameReceipt","latest");if(frame==null)return;
        long serial=((Number)f(frame,"serial")).longValue();if(t.frameSerials.contains(serial))return;
        Object receipt=null;for(Object r:(Collection<?>)call("com.atlanticpho.destiny2mod.client.render.NativeSolarMcRenderer","particleReceipts")){
            Object id=f(r,"cast");if(((Number)f(id,"owner")).intValue()==t.field.ownerId()&&((Number)f(id,"cast")).longValue()==t.field.castIdentity()
                &&((Number)f(r,"frameSerial")).longValue()==serial)receipt=r;}
        if(receipt==null||((Number)f(receipt,"cpuUpdates")).intValue()<=0||((Number)f(receipt,"rasterDraws")).intValue()<=0)return;
        var cpu=(Collection<?>)f(receipt,"cpuTags");var raster=(Collection<?>)f(receipt,"rasterTags");var ownedMode=new ArrayList<Map<String,Object>>();
        for(Object entry:((Map<?,?>)f(f(cast,"batch"),"entries")).values()){
            Object phase=f(f(entry,"owner"),"phase");String seq=String.format("%08X",((Number)f(phase,"sequence")).intValue());String tag=String.valueOf(f(f(entry,"source"),"tag"));
            if(seq.equals(mode)&&cpu.contains(tag))ownedMode.add(Map.of("sequence",seq,"work",f(f(entry,"request"),"workIndex"),"particle",tag));
        }
        var submissions=new ArrayList<Object>();boolean ground=false,particle=false;String groundMaterial=t.index==0?"80C370D6":"80C3717A";
        for(Object submission:(Collection<?>)f(frame,"submissions"))if("Raster".equals(f(submission,"stage"))&&((Number)f(submission,"commands")).longValue()>0){
            String material=String.valueOf(f(submission,"material"));if(raster.contains(material)){submissions.add(submission);particle=true;}
            if(groundMaterial.equals(material)&&"solar_rift_field_projection".equals(f(submission,"domain"))){submissions.add(submission);ground=true;}
        }
        if(!ground||!particle||ownedMode.isEmpty())return;t.frameSerials.add(serial);t.sourceFrames++;if(latest.roaming()&&latest.roamingHash()==CHAOS)t.roamingFrames++;
        if(t.frames.size()<6||latest.tick()%20==0){var row=new LinkedHashMap<String,Object>();row.put("serial",serial);row.put("server_tick",latest.tick());row.put("completed_frame_game_tick",f(frame,"gameTick"));
            row.put("inventory",t.inventory);row.put("cast",t.field.castIdentity());row.put("field",t.field.fieldEvent());row.put("original_sequences",sequences);
            row.put("actual_cast_object",System.identityHashCode(cast));row.put("actual_particle_receipt",JSON.toJsonTree(receipt));row.put("actual_owned_mode_works",ownedMode);
            row.put("actual_completed_Raster_submissions",JSON.toJsonTree(submissions));row.put("roaming",latest.roaming());t.frames.add(row);}
    }
    public Map<String,Object> receipt(){var out=new LinkedHashMap<String,Object>();out.put("complete",done);out.put("all_logic_passed",done&&failure()==null);out.put("failure",failure());
        var results=new ArrayList<Map<String,Object>>();for(var t:trials){var row=new LinkedHashMap<String,Object>();row.put("case",t.index==0?"arc_native_healing_rift_world240":"arc_native_empowering_rift_world240");
            row.put("inventory",t.inventory);row.put("complete",t.complete);row.put("all_logic_passed",t.complete&&t.failure==null);row.put("failure",t.failure);row.put("field",t.field);
            row.put("normal_V_tick",t.vTick);row.put("normal_F_Chaos_tick",t.fTick);row.put("health_fixture_tick",t.healthResetTick);row.put("checks",List.copyOf(t.checks));row.put("inputs",List.copyOf(t.inputs));
            row.put("actual_server",List.copyOf(t.server));row.put("actual_client_maps",List.copyOf(t.client));row.put("actual_source_frames",List.copyOf(t.frames));row.put("source_frame_count",t.sourceFrames);row.put("during_Chaos_source_frame_count",t.roamingFrames);results.add(row);}
        out.put("additional_native_results",results);out.put("original_core5_count_changed",false);out.put("MC_fixed240_lifetime",true);out.put("native_creator_gates_reproduced",false);out.put("visual_acceptance",false);return out;}
    public void close(){owner=null;done=true;net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(this);if(current==this)current=null;}
    private static Object sf(Class<?> type,String name){return f(type,name);}
    private static Object sf(String type,String name){try{return f(Class.forName(type),name);}catch(ClassNotFoundException e){throw new IllegalStateException(e);}}
    private static Object f(Object object,String name){if(object==null)return null;Class<?> type=object instanceof Class<?> c?c:object.getClass();String key=type.getName()+"#"+name;
        try{Field field=FIELDS.get(key);if(field==null){field=type.getDeclaredField(name);field.setAccessible(true);FIELDS.put(key,field);}return field.get(object instanceof Class<?>?null:object);}
        catch(ReflectiveOperationException e){throw new IllegalStateException("Actual Rift field reader missing "+key,e);}}
    private static Object call(String name,String method){String key=name+"#"+method;try{Method actual=METHODS.get(key);if(actual==null){actual=Class.forName(name).getDeclaredMethod(method);actual.setAccessible(true);METHODS.put(key,actual);}return actual.invoke(null);}
        catch(ReflectiveOperationException e){throw new IllegalStateException("Actual Rift receipt reader missing "+key,e);}}
}
