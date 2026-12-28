package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.client.*;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.client.render.NativeArcLightningPresentation;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.Gson;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.lwjgl.opengl.*;

/** One actual paid configured Z, original four source Works and independent MC
 * damage cadence. GPU observations read each original draw once. Quarter MRT
 * contributions and the later same-frame original resolve remain separate. */
public final class ArcNativeLightningClientSegment {
    public static final String FEATURE="arc_lightning_native_paid_W1_W2_W3_W5_tail_MRT";
    private static final String PRESENT="com.atlanticpho.destiny2mod.client.render.NativeArcLightningPresentation";
    private static final Gson JSON=new Gson();
    private record Layer(int work,String particle,String cpu,String material,int resolution,String vertex,String pixel){}
    private static final List<Layer> LAYERS=List.of(
        new Layer(1,"80A5BB5A","80A5BB57","80A5B8A4",0,"fff95290506eb35aa55f5f34873974e4506e1cf0e972676223fa1701cc717dca","4a11a1e8bcd30980967fb12ae1c128a2dbc3173cff101dde44cd8094308b6211"),
        new Layer(2,"80A5BB52","80A5BB51","80A5BB91",0,"1d2286b7d62436dfe86e18d55947a8162940599afae91e6b440a0bdac424bc21","f0f2000b40ba04c9e85ae18c3fcac807668d90934e4a2d84e24c3a9bbefa0d2c"),
        new Layer(3,"80A5BB8B","80A5BB85","80A5BB8A",1,"52a812bce2f2bdffdbeff0710238156536652ebb47bc1ce9db5bed43e8ff8315","0ddb0b8779701efbb43957ad195a71aaca9aa497117075a3def2b517e0c534d7"),
        new Layer(5,"80A5BB67","80A5BB66","80A5BB80",1,"da253cf88852957ad215814bb0be8cd9ced28dd7cd044c706d59e060dd5acaa3","a20ecf2d938296b8edd5871770bcd7ec36b57b95eb8b35c90f5f231d6a19275a"));
    public interface Host {
        void server(Consumer<ServerPlayer> work);
        /** Grounded Arc Titan, zero cooldown, no gear, one unchanged health1000
         * target at(.5,80,13.5), open floor and normal horizontal look yaw0/pitch0.
         * Fixture setup only; do not call an ability, spawn/teleport its carrier,
         * move the target after release, alter damage, or pay a second time. */
        void fixture(Consumer<ServerPlayer> ready);
        LivingEntity target(ServerPlayer owner);
    }
    private record State(long tick,long selected,int cooldown,int action,long identity,int grenadeCount,long grenadeIdentity,
        int grenadeAge,int pulseAge,int projectile,UUID projectileUuid,boolean carrierAlive,boolean landed,
        ArcLightningImpactPacket birth,float health,float damageTotal,int damageEvents,float expectedPerPulse){}
    private record Producer(Layer layer,long cast,int owner,long frame,Object geometry,float[] clip,double seconds,Map<String,Object> facts){}
    private record Draw(Producer producer,int fbo,int width,int height,int x,int y,int rw,int rh,Map<String,Object> projection){}
    private record Sample(Draw draw,int[] before,int[] after,Map<String,Object> facts,long born){}
    private record Pending(Sample sample,long fence){}
    private static volatile ArcNativeLightningClientSegment current;
    private final Host host;
    private final ConcurrentLinkedQueue<State> queue=new ConcurrentLinkedQueue<>(),ready=new ConcurrentLinkedQueue<>();
    private final ConcurrentLinkedQueue<String> errors=new ConcurrentLinkedQueue<>();
    private final List<State> server=new ArrayList<>();
    private final List<Map<String,Object>> inputs=new ArrayList<>(),client=new ArrayList<>(),frames=new ArrayList<>(),producers=new ArrayList<>(),pixels=new ArrayList<>(),actualGl=new ArrayList<>();
    private final List<String> checks=new ArrayList<>();
    private final Map<Object,Producer> geometry=new IdentityHashMap<>();
    private final Map<Object,Map<String,Object>> recordStates=new IdentityHashMap<>();private final Set<String> recordLifetimeParticles=new LinkedHashSet<>();
    private final Set<String> cpuSeen=new LinkedHashSet<>(),rasterSeen=new LinkedHashSet<>(),glSeen=new LinkedHashSet<>(),positive=new LinkedHashSet<>();
    private final Set<Long> frameSerials=new HashSet<>(),resolveFrames=new LinkedHashSet<>();
    private final Map<String,Integer> attempts=new LinkedHashMap<>();
    private final Set<String> attemptedFrames=new HashSet<>();
    private final ArrayDeque<Pending> pending=new ArrayDeque<>();
    private volatile UUID owner,target;
    private volatile boolean done;
    private volatile float damageTotal;
    private volatile int damageEvents;
    private State initial,latest;
    private ArcLightningImpactPacket birth;
    private long paidIdentity,producerFrame=Long.MIN_VALUE,lastClientTick=-1;
    private int phase,age,total,lastCooldown,payments;
    private boolean awaiting=true,sourceEndedWhileCarrier,carrierRemoved,postSourceDamageObserved;
    private String failure;
    private Draw draw;
    public ArcNativeLightningClientSegment(Host host){this.host=Objects.requireNonNull(host);current=this;
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(this);
        host.fixture(p->{try{var t=host.target(p);if(t==null)throw new IllegalStateException("Actual Lightning target absent");owner=p.getUUID();target=t.getUUID();ready.add(read(p));}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}});
    }
    public boolean done(){return done;}
    private void require(boolean ok,String message){if(!ok)throw new IllegalStateException(message);if(!checks.contains(message))checks.add(message);}
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public void serverTick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event){if(current!=this||done||!(event.getEntity() instanceof ServerPlayer p)||!p.getUUID().equals(owner))return;
        try{queue.add(read(p));}catch(Throwable error){errors.add(error.toString());}}
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public void incoming(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event){
        if(current!=this||done||!event.getEntity().getUUID().equals(target)||!(event.getSource().getEntity() instanceof ServerPlayer p)||!p.getUUID().equals(owner))return;
        if(event.getSource() instanceof ArmorEffects.AbilityDamageSource a&&a.stat==ArmorStat.GRENADE){damageTotal+=event.getAmount();damageEvents++;}}
    private static Object field(Object object,String name)throws ReflectiveOperationException{Class<?> type=object instanceof Class<?> c?c:object.getClass();var f=type.getDeclaredField(name);f.setAccessible(true);return f.get(object instanceof Class<?>?null:object);}
    private static Object call(Object object,String name)throws ReflectiveOperationException{var m=object.getClass().getDeclaredMethod(name);m.setAccessible(true);return m.invoke(object);}
    private static Object staticCall(String name,String method)throws ReflectiveOperationException{var m=Class.forName(name).getDeclaredMethod(method);m.setAccessible(true);return m.invoke(null);}
    private State read(ServerPlayer p)throws ReflectiveOperationException{
        Object state=((Map<?,?>)field(ArcAbilities.class,"states")).get(p.getUUID());boolean own=state!=null&&field(state,"owner")==p&&field(state,"level")==p.serverLevel();
        GuardianActionPacket action=own?(GuardianActionPacket)field(state,"actionPacket"):null;
        List<?> grenades=own?(List<?>)field(state,"grenades"):List.of();int ga=-1,pa=-1,id=-1;long cast=0;UUID uuid=null;boolean alive=false,landed=false;
        for(Object g:grenades)if(field(g,"kind")==ArcLoadout.Grenade.LIGHTNING){if(cast!=0)throw new IllegalStateException("More than one actual Lightning carrier");
            cast=((Number)field(g,"castIdentity")).longValue();ga=((Number)field(g,"age")).intValue();pa=((Number)field(g,"pulseAge")).intValue();landed=(boolean)field(g,"landed");
            var entity=(PulseGrenadeEntity)field(g,"visual");id=entity.getId();uuid=entity.getUUID();alive=!entity.isRemoved();}
        ArcLightningImpactPacket event=null;for(Object live:((Map<?,?>)field(NativeArcLightningEvents.class,"LIVE")).values())if(field(live,"owner")==p){
            var b=(ArcLightningImpactPacket)field(live,"birth");if(event!=null&&event.castIdentity()!=b.castIdentity())throw new IllegalStateException("Multiple Lightning births for one input");event=b;}
        var victim=host.target(p);if(victim==null)throw new IllegalStateException("Paid Lightning target lost");var selected=NativeGrenadeAnimations.selected(p);
        return new State(p.level().getGameTime(),selected==null?0:selected.inventoryHash(),p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get()),action==null?0:action.action(),action==null?0:action.instance(),
            grenades.size(),cast,ga,pa,id,uuid,alive,landed,event,victim.getHealth(),damageTotal,damageEvents,6*ArmorStatRules.damage(ArmorStat.GRENADE,ArmorEffects.value(p,ArmorStat.GRENADE)));
    }
    public void tick(){if(done)return;try{
        poll();age++;total++;if(total>280)throw new IllegalStateException("Lightning timeout phase="+phase+" state="+latest);
        String error=errors.poll();if(error!=null)throw new IllegalStateException(error);
        if(awaiting){var state=ready.poll();if(state==null)return;awaiting=false;initial=latest=state;lastCooldown=state.cooldown();require(state.cooldown()==0&&state.health()==1000,"unpaid fixture has the unchanged health1000 target");
            var options=NativeGrenadeAnimations.options(GuardianClass.TITAN,GuardianElement.ARC);int choice=-1;for(int i=0;i<options.size();i++)if(options.get(i).inventoryHash()==ArcLightningImpactPacket.INVENTORY_HASH)choice=i;
            require(choice>=0,"actual Arc Titan options contain Lightning hash");NetworkHandler.sendToServer(new SkillSelectionPacket(GuardianSkillClient.elementalLoadout,4,choice));phase=1;age=0;}
        for(State state;(state=queue.poll())!=null;){latest=state;server.add(state);if(state.cooldown()>lastCooldown)payments++;lastCooldown=state.cooldown();
            if(paidIdentity==0&&NativeGrenadeAnimations.nativeAction(state.action())&&GuardianActionIdentity.valid(state.identity())&&state.cooldown()>0)paidIdentity=state.identity();
            if(state.grenadeIdentity()!=0&&paidIdentity!=0)require(state.grenadeIdentity()==paidIdentity,"actual Lightning carrier retains the paid native throw identity");
            if(state.birth()!=null){if(birth==null)birth=state.birth();require(state.birth().equals(birth),"later MC pulses retain the unique first-landed source birth");require(birth.castIdentity()==paidIdentity,"original source birth belongs to the real paid throw");}
            if(birth!=null&&!state.carrierAlive()&&state.tick()>birth.serverTick())carrierRemoved=true;
            if(sourceEndedWhileCarrier&&state.damageEvents()>7)postSourceDamageObserved=true;
        }
        if(latest==null)return;
        if(phase==1){if(age<6||latest.selected()!=ArcLightningImpactPacket.INVENTORY_HASH||GuardianSkillClient.loadout==null||AbilityClient.arcBusy())return;
            require(latest.cooldown()==0,"ordinary configured Z starts before cooldown payment");KeyMapping.click(AbilityClient.GRENADE.getKey());
            inputs.add(Map.of("input","normal_configured_GRENADE","actual_key",AbilityClient.GRENADE.getKey().getName(),"server_before",latest));phase=2;age=0;return;}
        if(phase==2){if(birth==null)return;
            require(paidIdentity!=0&&payments==1,"one normal configured Z caused one cooldown payment");
            require(server.stream().anyMatch(s->s.grenadeIdentity()==paidIdentity&&s.projectile()==birth.projectileId()&&Objects.equals(s.projectileUuid(),birth.projectileUuid())&&s.carrierAlive()&&!s.landed()),"actual immutable carrier UUID was observed in flight");
            require(server.stream().anyMatch(s->s.birth()!=null&&s.landed()&&s.pulseAge()==1&&s.tick()==birth.serverTick()),"source birth is actual first-landed pulse0 only");
            require(latest.health()<initial.health()&&latest.damageEvents()>0,"actual unchanged Lightning cone hurt its real target");phase=3;age=0;}
        if(phase!=3)return;capture();if(latest.tick()<birth.serverTick()+120||!pending.isEmpty())return;
        require(payments==1,"source tail and nine gameplay pulses caused no second payment");
        require(latest.damageEvents()==ArcAbilityRules.PULSE_COUNT,"unchanged nine Lightning gameplay pulses hit the actual target");
        require(Math.abs(latest.damageTotal()-latest.expectedPerPulse()*ArcAbilityRules.PULSE_COUNT)<.01&&Math.abs(initial.health()-latest.health()-latest.damageTotal())<.01,"actual base6 and existing armor-stat scale preserve all nine health changes");
        for(var layer:LAYERS){require(cpuSeen.contains(layer.particle()),"actual original CPU update "+layer.particle());require(glSeen.contains(layer.material())&&rasterSeen.contains(layer.material()),"same paid source raster reached actual GL "+layer.material());require(positive.contains(layer.material()),"independent original material HDR contribution "+layer.material());}
        require(!resolveFrames.isEmpty(),"actual original quarter mask and resolve submissions observed in the matching source frame");
        var terminal=NativeArcLightningPresentation.snapshot().stream().filter(r->((Number)r.get("cast")).longValue()==paidIdentity).findFirst().orElseThrow();
        require(Boolean.TRUE.equals(terminal.get("stopped"))&&"source_records_drained".equals(terminal.get("reason")),"native source drains naturally");
        require(recordLifetimeParticles.containsAll(LAYERS.stream().map(Layer::particle).toList()),"all four actual source particles expose their original sampled record lifetimes");
        require(!recordStates.isEmpty()&&recordStates.values().stream().allMatch(r->((Number)r.get("last_actual_descriptor42_age")).floatValue()==1.0f),"actual sampled source records reach original age1 before natural drain; maximum lifetime is not a minimum duration");
        require(((Number)terminal.get("starts")).intValue()==9&&((Number)terminal.get("ends")).intValue()==9,"nine original particle Works start and end once, not once per gameplay pulse");
        require(sourceEndedWhileCarrier&&postSourceDamageObserved,"source independently ended while the longer MC carrier and later gameplay pulses continued");
        boolean live=false;for(Object cast:((Map<?,?>)field(Class.forName(PRESENT),"CASTS")).values())if(((ArcLightningImpactPacket)field(field(cast,"accepted"),"event")).castIdentity()==paidIdentity)live=true;
        require(!live&&latest.birth()==null&&latest.grenadeCount()==0&&carrierRemoved,"server tracking, client cast and actual 108-tick carrier all cleaned");done=true;
    }catch(Throwable error){failure=error.toString();done=true;}}
    private void capture()throws ReflectiveOperationException{
        var mc=Minecraft.getInstance();for(var row:NativeArcLightningPresentation.snapshot())if(((Number)row.get("cast")).longValue()==paidIdentity){
            require(row.get("projectile_uuid").equals(birth.projectileUuid().toString()),"client original source preserves the actual carrier UUID");
            require(((Number)row.get("starts")).intValue()<=9,"original source does not restart on later MC pulses");
            if(Boolean.TRUE.equals(row.get("stopped"))&&latest.carrierAlive()&&latest.pulseAge()>0)sourceEndedWhileCarrier=true;
            if(mc.level.getGameTime()!=lastClientTick){client.add(new LinkedHashMap<>(row));lastClientTick=mc.level.getGameTime();}}
        Object frame=staticCall("com.atlanticpho.destiny2mod.client.render.NativeSolarFrameReceipt","latest");if(frame==null)return;long serial=((Number)field(frame,"serial")).longValue();if(frameSerials.contains(serial))return;
        for(Object row:(Collection<?>)staticCall("com.atlanticpho.destiny2mod.client.render.NativeSolarMcRenderer","particleReceipts")){
            Object id=field(row,"cast");if(((Number)field(id,"owner")).intValue()!=birth.ownerId()||((Number)field(id,"cast")).longValue()!=paidIdentity||((Number)field(row,"frameSerial")).longValue()!=serial)continue;
            if(((Number)field(row,"cpuUpdates")).intValue()<=0||((Number)field(row,"rasterDraws")).intValue()<=0)continue;
            var cpus=(Collection<?>)field(row,"cpuTags");var rasters=(Collection<?>)field(row,"rasterTags");for(var layer:LAYERS){if(cpus.contains(layer.particle()))cpuSeen.add(layer.particle());if(rasters.contains(layer.material()))rasterSeen.add(layer.material());}
            var submitted=(Collection<?>)field(frame,"submissions");var materials=new HashSet<String>();for(Object submission:submitted)materials.add(String.valueOf(field(submission,"material")));
            if(rasters.contains("80A5BB8A")||rasters.contains("80A5BB80"))if(materials.containsAll(Set.of("80C0D41C","80C0D41F","80C0D40D")))resolveFrames.add(serial);
            frames.add(Map.of("serial",serial,"server_tick",latest.tick(),"actual_particle_receipt",JSON.toJsonTree(row),"completed_submissions",JSON.toJsonTree(submitted)));frameSerials.add(serial);
        }
    }
    /** Reads the actual post-update record state. CPU128 is a maximum tail
     * bound; descriptor5 is the stage6/stage2 sampled record lifetime. No
     * sampler, source clock, age, allocation or retirement is written here. */
    private void observeRecords(Object work,Object collected,Layer layer,double seconds,byte[] cpu)throws ReflectiveOperationException{
        float bound=java.nio.ByteBuffer.wrap(cpu).order(java.nio.ByteOrder.LITTLE_ENDIAN).getFloat(0x128);
        Object updated=call(work,"frame");boolean active=Boolean.TRUE.equals(call(updated,"active"));
        require(!Boolean.TRUE.equals(call(updated,"gpuBirth")),"Lightning selected records use the actual non-GPU lifetime reader");
        for(Object group:(Collection<?>)call(updated,"groups"))for(Object record:(Collection<?>)field(group,"records")){
            Object state=field(record,"state");var descriptor=state.getClass().getDeclaredMethod("originalUncheckedDescriptor",int.class,int.class);descriptor.setAccessible(true);
            float life=((float[])descriptor.invoke(state,5,1))[0],normalizedAge=((float[])descriptor.invoke(state,42,1))[0];
            require(Float.isFinite(life)&&life>0&&Float.isFinite(bound)&&life<=bound+1e-5f,"actual sampled Lightning record lifetime stays within original CPU128 maximum");
            require(Float.isFinite(normalizedAge)&&normalizedAge>=0&&normalizedAge<=1,"actual original normalized record age is retained");
            var row=recordStates.get(state);if(row==null){row=new LinkedHashMap<>();row.put("record",recordStates.size()+1);row.put("particle",layer.particle());row.put("CPU",layer.cpu());row.put("work",layer.work());row.put("paid_identity",paidIdentity);row.put("first_source_seconds",seconds);row.put("actual_descriptor5_lifetime_seconds",life);row.put("original_CPU128_maximum_seconds",bound);recordStates.put(state,row);}
            require(Float.floatToRawIntBits(((Number)row.get("actual_descriptor5_lifetime_seconds")).floatValue())==Float.floatToRawIntBits(life),"actual sampled Lightning lifetime is not rewritten while the record survives");
            row.put("last_source_seconds",seconds);row.put("last_actual_descriptor42_age",normalizedAge);row.put("last_original_emission_active",active);recordLifetimeParticles.add(layer.particle());
        }
    }
    private static void failed(Throwable error){var s=current;if(s!=null)s.errors.add(error.toString());}
    public static void produced(Object work,List<?> rasters){var s=current;if(s==null||s.done||s.paidIdentity==0)return;try{
        long frame=GuardianPoseSockets.frame();if(s.producerFrame!=frame){s.geometry.clear();s.producerFrame=frame;}
        Object view=call(work,"view"),cast=call(view,"cast");if(!cast.getClass().getName().equals(PRESENT+"$Cast"))return;
        var event=(ArcLightningImpactPacket)field(field(cast,"accepted"),"event");if(event.castIdentity()!=s.paidIdentity||!event.ownerUuid().equals(s.owner))return;
        Object collected=call(call(work,"frame"),"collected"),source=call(collected,"source");String particle=String.valueOf(call(source,"tag"));var layer=LAYERS.stream().filter(l->l.particle().equals(particle)).findFirst().orElse(null);if(layer==null)return;
        var slot=source.getClass().getDeclaredMethod("requireSlot",int.class);slot.setAccessible(true);s.require(layer.cpu().equals(slot.invoke(source,0))&&layer.material().equals(slot.invoke(source,24)),"original Lightning CPU/material dependency "+particle);
        byte[] cpu=(byte[])call(call(collected,"cpuSource"),"originalSource");s.require(Byte.toUnsignedInt(cpu[0x154])==0&&Byte.toUnsignedInt(cpu[0x14E])==7&&Byte.toUnsignedInt(cpu[0x151])==layer.resolution(),"original Lightning geometry/category/resolution "+particle);
        var camera=call(call(call(view,"shared"),"values"),"camera");var matrix=(float[])call(camera,"mcClipFromSource");double seconds=((Number)field(cast,"frameAge")).doubleValue();s.observeRecords(work,collected,layer,seconds,cpu);
        for(var raster:rasters)if(layer.material().equals(call(raster,"material"))){Object g=call(raster,"geometry");var facts=new LinkedHashMap<String,Object>();facts.put("work",layer.work());facts.put("particle",particle);facts.put("CPU",layer.cpu());facts.put("material",layer.material());facts.put("source_geometry",0);facts.put("source_category",7);facts.put("source_resolution_group",layer.resolution());facts.put("same_geometry_identity",System.identityHashCode(g));
            s.geometry.put(g,new Producer(layer,event.castIdentity(),event.ownerId(),frame,g,matrix,seconds,facts));if(s.producers.size()<32)s.producers.add(facts);}
    }catch(Throwable error){failed(error);}}
    public static void pixelBegin(Object value){var s=current;if(s==null)return;s.draw=null;if(s.done||s.paidIdentity==0)return;try{
        s.poll();Object geometry=call(value,"geometry");var p=s.geometry.get(geometry);if(p==null||p.frame()!=GuardianPoseSockets.frame()||!p.layer().material().equals(call(value,"material")))return;
        Object target=call(value,"targets");int width=((Number)call(target,"originalWidth")).intValue(),height=((Number)call(target,"originalHeight")).intValue();
        var mc=Minecraft.getInstance();int fullWidth=mc.getMainRenderTarget().width,fullHeight=mc.getMainRenderTarget().height;
        int divisor=p.layer().resolution()==0?1:4;s.require(width==Math.max(1,fullWidth/divisor)&&height==Math.max(1,fullHeight/divisor),"actual original resolution target "+p.layer().material());
        s.require(((List<?>)call(target,"colors")).size()==(p.layer().resolution()==0?1:4),"actual original output attachment count "+p.layer().material());
        var clip=new Matrix4f().set(p.clip()).transform(new Vector4f(0,0,0,1));if(!(clip.w>0)||!Float.isFinite(clip.x/clip.w)||!Float.isFinite(clip.y/clip.w))return;
        float nx=clip.x/clip.w,ny=clip.y/clip.w;int rw=Math.min(width,384),rh=Math.min(height,384),cx=Math.round((nx*.5f+.5f)*width),cy=Math.round((ny*.5f+.5f)*height);
        if(cx<0||cx>=width||cy<0||cy>=height)return;
        int x=Math.clamp(cx-rw/2,0,width-rw),y=Math.clamp(cy-rh/2,0,height-rh);
        s.draw=new Draw(p,((Number)call(target,"framebuffer")).intValue(),width,height,x,y,rw,rh,Map.of("source_anchor_clip",List.of(clip.x,clip.y,clip.z,clip.w),"source_anchor_NDC",List.of(nx,ny),"full_target",List.of(fullWidth,fullHeight),"actual_target",List.of(width,height),"ROI",List.of(x,y,rw,rh),"normal_camera",true,"observer_camera_modified",false,"positive_crop_only",true));
    }catch(Throwable error){failed(error);}}
    public static void pixelEnd(){var s=current;if(s!=null)s.draw=null;}
    public static Object pixelBefore(Object device,boolean indexed,int mode,int first,int count,int type,long offset,int base,int instances){var s=current;if(s==null||s.draw==null||s.done)return null;try{
        var d=s.draw;var p=d.producer();var g=p.geometry();s.require(count>0&&instances>0,"positive actual original Lightning geometry "+p.layer().material());
        s.require(((Number)call(g,"mode")).intValue()==mode&&((Number)call(g,"count")).intValue()==count&&((Number)call(g,"instances")).intValue()==instances,"same source geometry reaches original GL");
        s.require(indexed&&mode==GL11.GL_TRIANGLES&&count==6&&type==GL11.GL_UNSIGNED_SHORT&&offset==0&&base==0&&call(g,"indexBuffer")!=null&&((Number)call(g,"indexBuffer")).intValue()==GL11.glGetInteger(GL15.GL_ELEMENT_ARRAY_BUFFER_BINDING),"original geometry0 indexed quad consumed once");
        Object pipeline=field(device,"boundRaster");int id=((Number)call(pipeline,"pipeline")).intValue();s.require(id==GL11.glGetInteger(GL41.GL_PROGRAM_PIPELINE_BINDING),"actual Lightning raster pipeline bound");
        var stages=new LinkedHashMap<String,Object>();for(String stage:List.of("vertex","pixel")){var program=call(pipeline,stage);var source=call(program,"source");String expected=stage.equals("vertex")?p.layer().vertex():p.layer().pixel();s.require(p.layer().material().equals(call(source,"material"))&&expected.equals(call(source,"wrapperSha256")),"actual original Lightning stage wrapper "+p.layer().material()+"/"+stage);stages.put(stage,Map.of("program",call(program,"program"),"material",call(source,"material"),"wrapper_sha256",call(source,"wrapperSha256")));}
        s.require(GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING)==d.fbo()&&d.fbo()!=0,"actual Lightning draw target bound");
        int attachments=p.layer().resolution()==0?1:4;var attachmentFacts=new ArrayList<Map<String,Object>>();
        for(int i=0;i<attachments;i++){int attachment=GL30.GL_COLOR_ATTACHMENT0+i;s.require(GL11.glGetInteger(GL20.GL_DRAW_BUFFER0+i)==attachment,"original Lightning output-to-attachment mapping");
            int component=GL30.glGetFramebufferAttachmentParameteri(GL30.GL_DRAW_FRAMEBUFFER,attachment,GL30.GL_FRAMEBUFFER_ATTACHMENT_COMPONENT_TYPE);s.require(component==(i<2?GL11.GL_FLOAT:GL30.GL_UNSIGNED_NORMALIZED),"original Lightning attachment component type");
            int red=GL30.glGetFramebufferAttachmentParameteri(GL30.GL_DRAW_FRAMEBUFFER,attachment,GL30.GL_FRAMEBUFFER_ATTACHMENT_RED_SIZE),green=GL30.glGetFramebufferAttachmentParameteri(GL30.GL_DRAW_FRAMEBUFFER,attachment,GL30.GL_FRAMEBUFFER_ATTACHMENT_GREEN_SIZE),blue=GL30.glGetFramebufferAttachmentParameteri(GL30.GL_DRAW_FRAMEBUFFER,attachment,GL30.GL_FRAMEBUFFER_ATTACHMENT_BLUE_SIZE);
            if(attachments==4)s.require(i<2?red==11&&green==11&&blue==10:red==8&&green==0&&blue==0,"original quarter R11G11B10F and R8 attachment formats");
            attachmentFacts.add(Map.of("attachment",i,"component",component,"red_bits",red,"green_bits",green,"blue_bits",blue));}
        var facts=new LinkedHashMap<String,Object>();facts.put("indexed",indexed);facts.put("mode",mode);facts.put("count",count);facts.put("instances",instances);facts.put("framebuffer",d.fbo());facts.put("VAO",GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING));facts.put("pipeline",id);facts.put("stages",stages);facts.put("attachments",attachmentFacts);facts.put("actual_projection_crop",d.projection());
        String key=p.layer().material()+":"+p.frame();if(s.positive.contains(p.layer().material())||s.pending.size()>=4||s.attempts.getOrDefault(p.layer().material(),0)>=4||s.attemptedFrames.contains(key))return new Sample(d,null,null,facts,System.nanoTime());
        int[] before=new int[attachments],after=new int[attachments];var sample=new Sample(d,before,after,facts,System.nanoTime());try{for(int i=0;i<attachments;i++){before[i]=allocate(d);after[i]=allocate(d);readAsync(sample,i,before[i]);}}catch(Throwable error){release(sample);throw error;}
        s.attempts.merge(p.layer().material(),1,Integer::sum);s.attemptedFrames.add(key);return sample;
    }catch(Throwable error){failed(error);return null;}}
    private static int allocate(Draw d){int old=GL11.glGetInteger(GL21.GL_PIXEL_PACK_BUFFER_BINDING),buffer=GL15.glGenBuffers();try{GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,buffer);GL15.glBufferData(GL21.GL_PIXEL_PACK_BUFFER,(long)d.rw()*d.rh()*16,GL15.GL_STREAM_READ);return buffer;}catch(Throwable error){GL15.glDeleteBuffers(buffer);throw error;}finally{GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,old);}}
    private static void readAsync(Sample sample,int attachment,int buffer){var d=sample.draw();int oldRead=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING),oldBuffer=GL11.glGetInteger(GL11.GL_READ_BUFFER),oldPack=GL11.glGetInteger(GL21.GL_PIXEL_PACK_BUFFER_BINDING);
        int[] params={GL11.GL_PACK_ALIGNMENT,GL11.GL_PACK_ROW_LENGTH,GL11.GL_PACK_SKIP_ROWS,GL11.GL_PACK_SKIP_PIXELS,GL11.GL_PACK_SWAP_BYTES};int[] values=new int[params.length];for(int i=0;i<params.length;i++)values[i]=GL11.glGetInteger(params[i]);
        try{GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,buffer);for(int i=0;i<params.length;i++)GL11.glPixelStorei(params[i],i==0?4:0);GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,d.fbo());GL11.glReadBuffer(GL30.GL_COLOR_ATTACHMENT0+attachment);GL11.glReadPixels(d.x(),d.y(),d.rw(),d.rh(),GL11.GL_RGBA,GL11.GL_FLOAT,0L);}
        finally{GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,oldRead);GL11.glReadBuffer(oldBuffer);GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,oldPack);for(int i=0;i<params.length;i++)GL11.glPixelStorei(params[i],values[i]);}}
    private static void release(Sample sample){if(sample.before()!=null)for(int buffer:sample.before())if(buffer!=0)GL15.glDeleteBuffers(buffer);if(sample.after()!=null)for(int buffer:sample.after())if(buffer!=0)GL15.glDeleteBuffers(buffer);}
    public static void pixelDiscard(Object token){if(token instanceof Sample sample)release(sample);}
    public static void pixelAfter(Object token){if(!(token instanceof Sample sample))return;var s=current;if(s==null){release(sample);return;}try{
        var p=sample.draw().producer();boolean first=s.glSeen.add(p.layer().material());if(first)s.actualGl.add(Map.of("paid_identity",p.cast(),"frame",p.frame(),"source_seconds",p.seconds(),"actual_original_GL_returned",true,"source",p.facts(),"GL",sample.facts()));
        if(sample.before()==null)return;for(int i=0;i<sample.after().length;i++)readAsync(sample,i,sample.after()[i]);long fence=GL32.glFenceSync(GL32.GL_SYNC_GPU_COMMANDS_COMPLETE,0);if(fence==0)throw new IllegalStateException("Lightning passive readback fence missing");s.pending.add(new Pending(sample,fence));
    }catch(Throwable error){release(sample);failed(error);}}
    private void poll(){for(var iterator=pending.iterator();iterator.hasNext();){var p=iterator.next();int status=GL32.glClientWaitSync(p.fence(),0,0);
        if(status==GL32.GL_TIMEOUT_EXPIRED){if(System.nanoTime()-p.sample().born()>10_000_000_000L){errors.add("Lightning passive readback fence timeout");GL32.glDeleteSync(p.fence());release(p.sample());iterator.remove();}continue;}
        if(status==GL32.GL_WAIT_FAILED){errors.add("Lightning passive readback fence failed");GL32.glDeleteSync(p.fence());release(p.sample());iterator.remove();continue;}
        try{complete(p.sample());}catch(Throwable error){errors.add(error.toString());}finally{GL32.glDeleteSync(p.fence());release(p.sample());iterator.remove();}
    }}
    private void complete(Sample sample){var d=sample.draw();int old=GL11.glGetInteger(GL21.GL_PIXEL_PACK_BUFFER_BINDING);var outputs=new ArrayList<Map<String,Object>>();boolean hdrPositive=false;
        try{for(int attachment=0;attachment<sample.before().length;attachment++){var before=new float[d.rw()*d.rh()*4];var after=new float[before.length];GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,sample.before()[attachment]);GL15.glGetBufferSubData(GL21.GL_PIXEL_PACK_BUFFER,0,before);GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,sample.after()[attachment]);GL15.glGetBufferSubData(GL21.GL_PIXEL_PACK_BUFFER,0,after);
            int changed=0,brighter=0,nonfinite=0;float maximum=0;for(int i=0;i<after.length;i+=4){boolean c=false,b=false;for(int k=0;k<3;k++){if(!Float.isFinite(before[i+k])||!Float.isFinite(after[i+k])){nonfinite++;continue;}float delta=after[i+k]-before[i+k];c|=Math.abs(delta)>1e-5f;b|=delta>1e-5f;maximum=Math.max(maximum,Math.abs(delta));}if(c)changed++;if(b)brighter++;}
            if(attachment<2&&changed>0&&brighter>0&&nonfinite==0)hdrPositive=true;
            outputs.add(Map.of("attachment",attachment,"changed_channels_as_RGB_pixels",changed,"brighter_channels_as_RGB_pixels",brighter,"nonfinite",nonfinite,"max_delta",maximum,"HDR_colour_attachment",sample.before().length==1||attachment<2));
        }}finally{GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,old);}
        var row=new LinkedHashMap<String,Object>(d.producer().facts());row.put("paid_identity",d.producer().cast());row.put("source_frame",d.producer().frame());row.put("source_seconds",d.producer().seconds());row.put("actual_GL",sample.facts());row.put("actual_original_attachment_deltas",outputs);row.put("independent_original_HDR_positive",hdrPositive);row.put("asynchronous_PBO",true);row.put("fence_wait_timeout_nanos",0);row.put("source_draw_replayed",false);row.put("resolved_final_RGB_attributed_per_material",false);row.put("visual_acceptance",false);pixels.add(row);
        if(hdrPositive)positive.add(d.producer().layer().material());
    }
    public Map<String,Object> receipt(){var out=new LinkedHashMap<String,Object>();out.put("case",FEATURE);out.put("complete",done);out.put("all_logic_passed",done&&failure==null);out.put("failure",failure);out.put("paid_throw_identity",paidIdentity);out.put("actual_birth",birth);out.put("cooldown_payment_transitions",payments);out.put("checks",List.copyOf(checks));out.put("inputs",List.copyOf(inputs));out.put("actual_server",List.copyOf(server));out.put("actual_client",List.copyOf(client));out.put("actual_source_frames",List.copyOf(frames));out.put("actual_producers",List.copyOf(producers));out.put("actual_independent_attachment_samples",List.copyOf(pixels));out.put("actual_original_GL_returns",List.copyOf(actualGl));out.put("positive_HDR_materials",Set.copyOf(positive));out.put("actual_CPU_particles",Set.copyOf(cpuSeen));out.put("actual_source_record_lifetimes",List.copyOf(recordStates.values()));out.put("actual_record_lifetime_particles",Set.copyOf(recordLifetimeParticles));out.put("CPU128_maximum_is_not_minimum_duration",true);out.put("actual_raster_materials",Set.copyOf(rasterSeen));out.put("actual_GL_materials",Set.copyOf(glSeen));out.put("same_frame_original_resolve_frames",Set.copyOf(resolveFrames));out.put("native_source_ended_while_MC_carrier_active",sourceEndedWhileCarrier);out.put("later_MC_damage_without_source_restart",postSourceDamageObserved);out.put("readback_attempts",Map.copyOf(attempts));out.put("pending_PBOs",pending.size());out.put("MC_first_landed_fixed_world_axis_adapter",true);out.put("full_original_Lightning_complete",false);out.put("source_creator_and_unselected_Works_recovered",false);out.put("resolved_final_RGB_attributed_per_material",false);out.put("original_core5_count_changed",false);out.put("visual_acceptance",false);return out;}
    public void close(){done=true;draw=null;while(!pending.isEmpty()){var p=pending.removeFirst();GL32.glDeleteSync(p.fence());release(p.sample());}net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(this);if(current==this)current=null;}
}
