package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.client.*;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.client.render.NativeArcboltPresentation;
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
public final class ArcNativeArcboltClientSegment {
    public static final String FEATURE="arc_arcbolt_native_paid_primary_W5_W7_pixels_tail";
    private static final String PRESENT="com.atlanticpho.destiny2mod.client.render.NativeArcboltPresentation";
    private static final Gson JSON=new Gson();
    private static final long MAX_PENDING_BYTES=128L*1024*1024;
    private record Layer(int work,String particle,String cpu,String material,int geometry,int resolution,String vertex,String pixel){}
    private static final List<Layer> LAYERS=List.of(
        new Layer(5,"80C358F0","80C358ED","80C358EE",0,0,"f9353d1b584a9b21cd083bb75fb9bc2301d011584979ce82cd5c3092495d3f4e","a92c16694ea7e1d67a1254890e1818f029b36ca6ed1f5ce024f2a3f2ae4c5df4"),
        new Layer(7,"80C35900","80C31479","80C358FF",1,0,"9be87314ebba91f9d37b5baa5491bef4e56d288d7b14cfa50d3765faa0997f24","4e69da652b855b2753b694462ac40941f0e1cdabe0198a2a4eaa5ea8c2e89dfd"));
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
        int projectile,UUID projectileUuid,boolean carrierAlive,ArcboltLifecyclePacket birth,ArcboltLifecyclePacket terminal,
        float health,float damageTotal,int damageEvents,float expectedPerPulse){}
    private record Producer(Layer layer,long cast,int owner,long frame,Object geometry,float[] clip,float[] anchor,double seconds,Map<String,Object> facts){}
    private record Draw(Producer producer,int fbo,int width,int height,int x,int y,int rw,int rh,Map<String,Object> projection){}
    private record Sample(Draw draw,int[] before,int[] after,Map<String,Object> facts,long born,long bytes){}
    private record Pending(Sample sample,long fence){}
    private static volatile ArcNativeArcboltClientSegment current;
    private final Host host;
    private final ConcurrentLinkedQueue<State> queue=new ConcurrentLinkedQueue<>(),ready=new ConcurrentLinkedQueue<>();
    private final ConcurrentLinkedQueue<String> errors=new ConcurrentLinkedQueue<>();
    private final List<State> server=new ArrayList<>();
    private final List<Map<String,Object>> inputs=new ArrayList<>(),client=new ArrayList<>(),frames=new ArrayList<>(),producers=new ArrayList<>(),pixels=new ArrayList<>(),actualGl=new ArrayList<>();
    private final List<String> checks=new ArrayList<>();
    private final List<Map<String,Object>> work7InputOnly=new ArrayList<>();
    private final Set<Long> work7InputOnlyFrames=new HashSet<>();
    private final Map<Object,Producer> geometry=new IdentityHashMap<>();
    private final Map<Object,Map<String,Object>> recordStates=new IdentityHashMap<>();private final Set<String> recordLifetimeParticles=new LinkedHashSet<>();
    private final Set<String> cpuSeen=new LinkedHashSet<>(),rasterSeen=new LinkedHashSet<>(),glSeen=new LinkedHashSet<>(),positive=new LinkedHashSet<>();
    private final Set<Long> frameSerials=new HashSet<>(),resolveFrames=new LinkedHashSet<>();
    private final Map<String,Integer> attempts=new LinkedHashMap<>();
    private final Set<String> attemptedFrames=new HashSet<>();
    private final ArrayDeque<Pending> pending=new ArrayDeque<>();
    private long pendingBytes;
    private volatile UUID owner,target;
    private volatile boolean done;
    private volatile float damageTotal;
    private volatile int damageEvents;
    private State initial,latest;
    private ArcboltLifecyclePacket birth;
    private long paidIdentity,producerFrame=Long.MIN_VALUE,lastClientTick=-1;
    private int phase,age,total,lastCooldown,payments;
    private boolean awaiting=true,sourceEndedWhileCarrier,carrierRemoved,postSourceDamageObserved,tailAfterRemoval;
    private String failure;
    private Draw draw;
    public ArcNativeArcboltClientSegment(Host host){this.host=Objects.requireNonNull(host);current=this;
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(this);
        host.fixture(p->{try{var t=host.target(p);if(t==null)throw new IllegalStateException("Actual Arcbolt target absent");owner=p.getUUID();target=t.getUUID();ready.add(read(p));}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}});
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
        Object state=((Map<?,?>)field(NativeMeleeAnimations.class,"CASTS")).get(p.getUUID());boolean own=state!=null&&field(state,"owner")==p&&field(state,"level")==p.serverLevel();
        GuardianActionPacket action=own?(GuardianActionPacket)field(state,"packet"):null;
        int count=0,id=-1;long cast=0;UUID uuid=null;boolean alive=false;ArcboltLifecyclePacket birth=null,terminal=null;
        for(Object live:((Map<?,?>)field(NativeArcboltEvents.class,"ACTIVE")).values())if(field(live,"owner")==p){
            count++;if(count>1)throw new IllegalStateException("Multiple paid Arcbolt primary records");cast=((Number)field(live,"identity")).longValue();
            birth=(ArcboltLifecyclePacket)field(live,"birth");terminal=(ArcboltLifecyclePacket)field(live,"terminal");
            Object entity=field(live,"carrier");if(entity instanceof com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity carrier){id=carrier.getId();uuid=carrier.getUUID();alive=!carrier.isRemoved();}}
        var victim=host.target(p);if(victim==null)throw new IllegalStateException("Actual Arcbolt target lost");var selected=NativeGrenadeAnimations.selected(p);var profile=NativeGrenadeGameplay.profile(ArcboltLifecyclePacket.INVENTORY_HASH);
        return new State(p.level().getGameTime(),selected==null?0:selected.inventoryHash(),p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get()),action==null?0:action.action(),action==null?0:action.instance(),count,cast,id,uuid,alive,birth,terminal,victim.getHealth(),damageTotal,damageEvents,profile.damage()*ArmorStatRules.damage(ArmorStat.GRENADE,ArmorEffects.value(p,ArmorStat.GRENADE)));
    }
    public void tick(){if(done)return;try{
        poll();age++;total++;if(total>280)throw new IllegalStateException("Arcbolt primary timeout phase="+phase+" state="+latest);String error=errors.poll();if(error!=null)throw new IllegalStateException(error);
        if(awaiting){var state=ready.poll();if(state==null)return;awaiting=false;initial=latest=state;lastCooldown=state.cooldown();require(state.cooldown()==0&&state.health()==1000,"unpaid fixture has unchanged health1000 target");
            var options=NativeGrenadeAnimations.options(GuardianClass.TITAN,GuardianElement.ARC);int choice=-1;for(int i=0;i<options.size();i++)if(options.get(i).inventoryHash()==ArcboltLifecyclePacket.INVENTORY_HASH)choice=i;
            require(choice>=0,"actual Arc Titan options contain Arcbolt");NetworkHandler.sendToServer(new SkillSelectionPacket(GuardianSkillClient.elementalLoadout,4,choice));phase=1;age=0;}
        for(State state;(state=queue.poll())!=null;){latest=state;server.add(state);if(state.cooldown()>lastCooldown)payments++;lastCooldown=state.cooldown();
            if(paidIdentity==0&&NativeGrenadeAnimations.nativeAction(state.action())&&GuardianActionIdentity.valid(state.identity())&&state.cooldown()>0)paidIdentity=state.identity();
            if(state.grenadeIdentity()!=0&&paidIdentity!=0)require(state.grenadeIdentity()==paidIdentity,"actual primary keeps the paid throw identity");
            if(state.birth()!=null){if(birth==null)birth=state.birth();require(state.birth().equals(birth),"one immutable actual primary birth");require(birth.castIdentity()==paidIdentity,"primary source belongs to actual paid throw");}
            if(birth!=null&&!state.carrierAlive()&&state.terminal()!=null)carrierRemoved=true;
        }
        if(latest==null)return;
        if(phase==1){if(age<6||latest.selected()!=ArcboltLifecyclePacket.INVENTORY_HASH||GuardianSkillClient.loadout==null||AbilityClient.arcBusy())return;
            require(latest.cooldown()==0,"ordinary configured Z precedes payment");KeyMapping.click(AbilityClient.GRENADE.getKey());inputs.add(Map.of("input","normal_configured_GRENADE","actual_key",AbilityClient.GRENADE.getKey().getName(),"server_before",latest));phase=2;age=0;return;}
        if(phase==2){if(birth==null)return;require(paidIdentity!=0&&payments==1,"one configured Z caused one cooldown payment");
            require(server.stream().anyMatch(s->s.grenadeIdentity()==paidIdentity&&s.projectile()==birth.projectileId()&&Objects.equals(s.projectileUuid(),birth.projectileUuid())&&s.carrierAlive()),"actual paid carrier UUID observed in flight");phase=3;age=0;}
        if(phase!=3)return;capture();
        State ended=server.stream().filter(s->s.terminal()!=null).findFirst().orElse(null);if(ended==null||latest.tick()<ended.terminal().publicationTick()+110||!pending.isEmpty())return;
        require(payments==1&&inputs.size()==1,"primary source/tail did not cause another input or payment");require(latest.damageEvents()==1,"unchanged one-target Arcbolt direct damage occurred once");
        require(Math.abs(latest.damageTotal()-latest.expectedPerPulse())<.01&&Math.abs(initial.health()-latest.health()-latest.damageTotal())<.01,"actual unchanged gameplay damage and health agree");
        for(var layer:LAYERS){require(cpuSeen.contains(layer.particle()),"actual original CPU update "+layer.particle());require(glSeen.contains(layer.material())&&rasterSeen.contains(layer.material()),"same paid source reached original GL "+layer.material());require(positive.contains(layer.material()),"independent original HDR contribution "+layer.material());require(recordLifetimeParticles.contains(layer.particle()),"actual sampled record lifetime captured "+layer.particle());}
        require(tailAfterRemoval,"original source records continued after actual primary removal with no replay");require(carrierRemoved&&latest.birth()==null&&latest.grenadeCount()==0,"server actual primary/tail tracking retired");
        var rows=NativeArcboltPresentation.snapshot().stream().filter(r->((Number)r.get("cast")).longValue()==paidIdentity).toList();require(rows.size()==1&&Boolean.TRUE.equals(rows.getFirst().get("stopped"))&&"source_records_drained".equals(rows.getFirst().get("reason")),"client primary and original source records naturally drained");
        require(((Number)rows.getFirst().get("starts")).intValue()==2&&((Number)rows.getFirst().get("ends")).intValue()==2&&((Number)rows.getFirst().get("stops")).intValue()==0,"normal primary END used original Work4 end10 twice without stop18");done=true;
    }catch(Throwable error){failure=error.toString();done=true;}}
    private void capture()throws ReflectiveOperationException{
        var mc=Minecraft.getInstance();boolean normalEndApplied=false;for(var row:NativeArcboltPresentation.snapshot())if(((Number)row.get("cast")).longValue()==paidIdentity){
            require(row.get("owner_uuid").equals(owner.toString()),"same owner UUID bound to primary source");require(((Number)row.get("starts")).intValue()<=2,"source did not restart after actual primary END");
            if(carrierRemoved&&row.get("terminal") instanceof ArcboltLifecyclePacket end&&end.phase()==ArcboltLifecyclePacket.END&&((Number)row.get("ends")).intValue()==2&&!Boolean.TRUE.equals(row.get("stopped")))normalEndApplied=true;
            if(mc.level.getGameTime()!=lastClientTick){client.add(new LinkedHashMap<>(row));lastClientTick=mc.level.getGameTime();}}
        Object frame=staticCall("com.atlanticpho.destiny2mod.client.render.NativeSolarFrameReceipt","latest");if(frame==null)return;long serial=((Number)field(frame,"serial")).longValue();if(frameSerials.contains(serial))return;
        for(Object row:(Collection<?>)staticCall("com.atlanticpho.destiny2mod.client.render.NativeSolarMcRenderer","particleReceipts")){
            Object id=field(row,"cast");if(((Number)field(id,"owner")).intValue()!=birth.ownerId()||((Number)field(id,"cast")).longValue()!=paidIdentity||((Number)field(row,"frameSerial")).longValue()!=serial)continue;
            if(((Number)field(row,"cpuUpdates")).intValue()<=0||((Number)field(row,"rasterDraws")).intValue()<=0)continue;
            if(normalEndApplied&&((Number)field(row,"cpuLive")).intValue()>0)tailAfterRemoval=true;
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
        require(!Boolean.TRUE.equals(call(updated,"gpuBirth")),"Arcbolt selected records use the actual non-GPU lifetime reader");
        for(Object group:(Collection<?>)call(updated,"groups"))for(Object record:(Collection<?>)field(group,"records")){
            Object state=field(record,"state");var descriptor=state.getClass().getDeclaredMethod("originalUncheckedDescriptor",int.class,int.class);descriptor.setAccessible(true);
            float life=((float[])descriptor.invoke(state,5,1))[0],normalizedAge=((float[])descriptor.invoke(state,42,1))[0];
            require(Float.isFinite(life)&&life>0&&Float.isFinite(bound)&&life<=bound+1e-5f,"actual sampled Arcbolt record lifetime stays within original CPU128 maximum");
            require(Float.isFinite(normalizedAge)&&normalizedAge>=0&&normalizedAge<=1,"actual original normalized record age is retained");
            var row=recordStates.get(state);if(row==null){row=new LinkedHashMap<>();row.put("record",recordStates.size()+1);row.put("particle",layer.particle());row.put("CPU",layer.cpu());row.put("work",layer.work());row.put("paid_identity",paidIdentity);row.put("first_source_seconds",seconds);row.put("actual_descriptor5_lifetime_seconds",life);row.put("original_CPU128_maximum_seconds",bound);recordStates.put(state,row);}
            require(Float.floatToRawIntBits(((Number)row.get("actual_descriptor5_lifetime_seconds")).floatValue())==Float.floatToRawIntBits(life),"actual sampled Arcbolt lifetime is not rewritten while the record survives");
            row.put("last_source_seconds",seconds);row.put("last_actual_descriptor42_age",normalizedAge);row.put("last_original_emission_active",active);recordLifetimeParticles.add(layer.particle());
        }
    }
    private static void failed(Throwable error){var s=current;if(s!=null)s.errors.add(error.toString());}
    public static void produced(Object work,List<?> rasters){var s=current;if(s==null||s.done||s.paidIdentity==0)return;try{
        long frame=GuardianPoseSockets.frame();if(s.producerFrame!=frame){s.geometry.clear();s.producerFrame=frame;}
        Object view=call(work,"view"),cast=call(view,"cast");if(!cast.getClass().getName().equals(PRESENT+"$Cast"))return;
        var event=(ArcboltLifecyclePacket)field(field(cast,"accepted"),"release");if(event.castIdentity()!=s.paidIdentity||!event.ownerUuid().equals(s.owner))return;
        Object collected=call(call(work,"frame"),"collected"),source=call(collected,"source");String particle=String.valueOf(call(source,"tag"));var layer=LAYERS.stream().filter(l->l.particle().equals(particle)).findFirst().orElse(null);if(layer==null)return;
        var slot=source.getClass().getDeclaredMethod("requireSlot",int.class);slot.setAccessible(true);s.require(layer.cpu().equals(slot.invoke(source,0))&&layer.material().equals(slot.invoke(source,24)),"original Arcbolt CPU/material dependency "+particle);
        byte[] cpu=(byte[])call(call(collected,"cpuSource"),"originalSource");s.require(Byte.toUnsignedInt(cpu[0x154])==layer.geometry()&&Byte.toUnsignedInt(cpu[0x14E])==7&&Byte.toUnsignedInt(cpu[0x151])==layer.resolution(),"original Arcbolt geometry/category/resolution "+particle);
        var camera=call(call(call(view,"shared"),"values"),"camera");var matrix=(float[])call(camera,"mcClipFromSource");double seconds=((Number)field(cast,"frameAge")).doubleValue();s.observeRecords(work,collected,layer,seconds,cpu);
        for(var raster:rasters)if(layer.material().equals(call(raster,"material"))){Object g=call(raster,"geometry");var facts=new LinkedHashMap<String,Object>();facts.put("work",layer.work());facts.put("particle",particle);facts.put("CPU",layer.cpu());facts.put("material",layer.material());facts.put("source_geometry",layer.geometry());facts.put("source_category",7);facts.put("source_resolution_group",layer.resolution());facts.put("same_geometry_identity",System.identityHashCode(g));
            Object space=field(cast,"space");var convert=space.getClass().getDeclaredMethod("positionFromMc",net.minecraft.world.phys.Vec3.class);convert.setAccessible(true);var actualPoint=(net.minecraft.world.phys.Vec3)field(cast,"lastPoint");var sourcePoint=(net.minecraft.world.phys.Vec3)convert.invoke(space,actualPoint);float[] anchor={(float)sourcePoint.x,(float)sourcePoint.y,(float)sourcePoint.z};facts.put("actual_primary_world_point",List.of(actualPoint.x,actualPoint.y,actualPoint.z));facts.put("actual_primary_source_anchor",anchor.clone());
            if(layer.work()==7)facts.put("actual_W7_CPU_transport",s.work7CpuTransport(work,collected,g,cpu));
            s.geometry.put(g,new Producer(layer,event.castIdentity(),event.ownerId(),frame,g,matrix,anchor,seconds,facts));if(s.producers.size()<32)s.producers.add(facts);}
    }catch(Throwable error){failed(error);}}
    public static void pixelBegin(Object value){var s=current;if(s==null)return;s.draw=null;if(s.done||s.paidIdentity==0)return;try{
        s.poll();Object geometry=call(value,"geometry");var p=s.geometry.get(geometry);if(p==null||p.frame()!=GuardianPoseSockets.frame()||!p.layer().material().equals(call(value,"material")))return;
        Object target=call(value,"targets");int width=((Number)call(target,"originalWidth")).intValue(),height=((Number)call(target,"originalHeight")).intValue();
        var mc=Minecraft.getInstance();int fullWidth=mc.getMainRenderTarget().width,fullHeight=mc.getMainRenderTarget().height;
        int divisor=p.layer().resolution()==0?1:4;s.require(width==Math.max(1,fullWidth/divisor)&&height==Math.max(1,fullHeight/divisor),"actual original resolution target "+p.layer().material());
        s.require(((List<?>)call(target,"colors")).size()==(p.layer().resolution()==0?1:4),"actual original output attachment count "+p.layer().material());
        var clip=new Matrix4f().set(p.clip()).transform(new Vector4f(p.anchor()[0],p.anchor()[1],p.anchor()[2],1));if(!(clip.w>0)||!Float.isFinite(clip.x/clip.w)||!Float.isFinite(clip.y/clip.w))return;
        float nx=clip.x/clip.w,ny=clip.y/clip.w;int rw=Math.min(width,384),rh=Math.min(height,384),cx=Math.round((nx*.5f+.5f)*width),cy=Math.round((ny*.5f+.5f)*height);
        if(cx<0||cx>=width||cy<0||cy>=height)return;
        int x=Math.clamp(cx-rw/2,0,width-rw),y=Math.clamp(cy-rh/2,0,height-rh);
        s.draw=new Draw(p,((Number)call(target,"framebuffer")).intValue(),width,height,x,y,rw,rh,Map.of("source_anchor_clip",List.of(clip.x,clip.y,clip.z,clip.w),"source_anchor_NDC",List.of(nx,ny),"full_target",List.of(fullWidth,fullHeight),"actual_target",List.of(width,height),"ROI",List.of(x,y,rw,rh),"normal_camera",true,"observer_camera_modified",false,"positive_crop_only",true));
    }catch(Throwable error){failed(error);}}
    public static void pixelEnd(){var s=current;if(s!=null)s.draw=null;}
    public static Object pixelBefore(Object device,boolean indexed,int mode,int first,int count,int type,long offset,int base,int instances){var s=current;if(s==null||s.draw==null||s.done)return null;try{
        var d=s.draw;var p=d.producer();var g=p.geometry();s.require(count>0&&instances>0,"positive actual original Arcbolt geometry "+p.layer().material());
        s.require(((Number)call(g,"mode")).intValue()==mode&&((Number)call(g,"count")).intValue()==count&&((Number)call(g,"instances")).intValue()==instances,"same source geometry reaches original GL");
        s.require(indexed&&mode==GL11.GL_TRIANGLES&&count==(p.layer().geometry()==0?6:5184)&&type==GL11.GL_UNSIGNED_SHORT&&offset==0&&base==0&&call(g,"indexBuffer")!=null&&((Number)call(g,"indexBuffer")).intValue()==GL11.glGetInteger(GL15.GL_ELEMENT_ARRAY_BUFFER_BINDING),"original geometry0 quad or original geometry1 model first part consumed once");
        Object pipeline=field(device,"boundRaster");int id=((Number)call(pipeline,"pipeline")).intValue();s.require(id==GL11.glGetInteger(GL41.GL_PROGRAM_PIPELINE_BINDING),"actual Arcbolt raster pipeline bound");
        var stages=new LinkedHashMap<String,Object>();for(String stage:List.of("vertex","pixel")){var program=call(pipeline,stage);var source=call(program,"source");String expected=stage.equals("vertex")?p.layer().vertex():p.layer().pixel();s.require(p.layer().material().equals(call(source,"material"))&&expected.equals(call(source,"wrapperSha256")),"actual original Arcbolt stage wrapper "+p.layer().material()+"/"+stage);stages.put(stage,Map.of("program",call(program,"program"),"material",call(source,"material"),"wrapper_sha256",call(source,"wrapperSha256")));}
        s.require(GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING)==d.fbo()&&d.fbo()!=0,"actual Arcbolt draw target bound");
        int attachments=p.layer().resolution()==0?1:4;var attachmentFacts=new ArrayList<Map<String,Object>>();
        for(int i=0;i<attachments;i++){int attachment=GL30.GL_COLOR_ATTACHMENT0+i;s.require(GL11.glGetInteger(GL20.GL_DRAW_BUFFER0+i)==attachment,"original Arcbolt output-to-attachment mapping");
            int component=GL30.glGetFramebufferAttachmentParameteri(GL30.GL_DRAW_FRAMEBUFFER,attachment,GL30.GL_FRAMEBUFFER_ATTACHMENT_COMPONENT_TYPE);s.require(component==(i<2?GL11.GL_FLOAT:GL30.GL_UNSIGNED_NORMALIZED),"original Arcbolt attachment component type");
            int red=GL30.glGetFramebufferAttachmentParameteri(GL30.GL_DRAW_FRAMEBUFFER,attachment,GL30.GL_FRAMEBUFFER_ATTACHMENT_RED_SIZE),green=GL30.glGetFramebufferAttachmentParameteri(GL30.GL_DRAW_FRAMEBUFFER,attachment,GL30.GL_FRAMEBUFFER_ATTACHMENT_GREEN_SIZE),blue=GL30.glGetFramebufferAttachmentParameteri(GL30.GL_DRAW_FRAMEBUFFER,attachment,GL30.GL_FRAMEBUFFER_ATTACHMENT_BLUE_SIZE);
            if(attachments==4)s.require(i<2?red==11&&green==11&&blue==10:red==8&&green==0&&blue==0,"original quarter R11G11B10F and R8 attachment formats");
            attachmentFacts.add(Map.of("attachment",i,"component",component,"red_bits",red,"green_bits",green,"blue_bits",blue));}
        int[] viewport=new int[4];GL11.glGetIntegerv(GL11.GL_VIEWPORT,viewport);
        s.require(viewport[2]>0&&viewport[3]>0,"actual Arcbolt GL viewport dimensions");
        if(p.layer().work()==7){
            s.require(viewport[0]>=0&&viewport[1]>=0&&viewport[0]+viewport[2]<=d.width()&&viewport[1]+viewport[3]<=d.height(),"actual W7 viewport is inside its real owned attachment");
            var projection=new LinkedHashMap<String,Object>(d.projection());projection.put("prior_anchor_ROI",d.projection().get("ROI"));
            projection.put("ROI",List.of(viewport[0],viewport[1],viewport[2],viewport[3]));projection.put("actual_GL_viewport",viewport.clone());
            projection.put("readback_domain","complete_actual_GL_viewport");projection.put("positive_crop_only",false);
            d=new Draw(p,d.fbo(),d.width(),d.height(),viewport[0],viewport[1],viewport[2],viewport[3],projection);
        }
        var facts=new LinkedHashMap<String,Object>();facts.put("actual_GL_viewport",viewport.clone());
        facts.put("actual_blend_RGB",List.of(GL30.glGetIntegeri(GL14.GL_BLEND_SRC_RGB,0),GL30.glGetIntegeri(GL14.GL_BLEND_DST_RGB,0),GL30.glGetIntegeri(GL20.GL_BLEND_EQUATION_RGB,0)));
        facts.put("actual_blend_enabled",GL30.glIsEnabledi(GL11.GL_BLEND,0));facts.put("indexed",indexed);facts.put("mode",mode);facts.put("count",count);facts.put("instances",instances);facts.put("framebuffer",d.fbo());facts.put("VAO",GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING));facts.put("pipeline",id);facts.put("stages",stages);facts.put("attachments",attachmentFacts);facts.put("actual_projection_crop",d.projection());
        String key=p.layer().material()+":"+p.frame();if(p.seconds()<.05||s.positive.contains(p.layer().material())||s.pending.size()>=4||s.attempts.getOrDefault(p.layer().material(),0)>=4||s.attemptedFrames.contains(key))return new Sample(d,null,null,facts,System.nanoTime(),0);
        if(p.layer().work()==7){
            Object value=p.facts().get("actual_W7_CPU_transport");if(!(value instanceof Map<?,?> transport)||!(transport.get("all_instances_original_CPU_forced_offscreen") instanceof Boolean))throw new IllegalStateException("W7 actual CPU qualification missing");
            if(Boolean.TRUE.equals(transport.get("all_instances_original_CPU_forced_offscreen"))){
                if(s.work7InputOnlyFrames.add(p.frame())&&s.work7InputOnly.size()<64){var row=new LinkedHashMap<String,Object>(p.facts());row.put("paid_identity",p.cast());row.put("actual_owner",p.owner());row.put("source_frame",p.frame());row.put("source_seconds",p.seconds());row.put("observation_class","input_only_original_CPU_forced_offscreen");row.put("framebuffer_measured",false);row.put("RGB_zero_claim",false);row.put("eligible_framebuffer_attempt_consumed",false);s.work7InputOnly.add(row);}
                return new Sample(d,null,null,facts,System.nanoTime(),0);
            }
        }
        long bytes=Math.multiplyExact(Math.multiplyExact((long)d.rw(),d.rh()),32L*attachments);
        if(bytes>MAX_PENDING_BYTES||s.pendingBytes+bytes>MAX_PENDING_BYTES)return new Sample(d,null,null,facts,System.nanoTime(),0);
        if(p.layer().work()==7)facts.put("actual_W7_bound_uniforms",actualWork7Uniforms(pipeline));
        facts.put("actual_readback_bytes_before_and_after",bytes);facts.put("pending_PBO_byte_limit",MAX_PENDING_BYTES);
        int[] before=new int[attachments],after=new int[attachments];var sample=new Sample(d,before,after,facts,System.nanoTime(),bytes);s.pendingBytes+=bytes;try{for(int i=0;i<attachments;i++){before[i]=allocate(d);after[i]=allocate(d);readAsync(sample,i,before[i]);}}catch(Throwable error){release(sample);throw error;}
        s.attempts.merge(p.layer().material(),1,Integer::sum);s.attemptedFrames.add(key);return sample;
    }catch(Throwable error){failed(error);return null;}}

    /** Same produced/pack event, same actual CPU states. Geometry1 has no
     * stage5, prepare, adjacency or descriptor30 post-write. These are clones
     * of the exact bank1 rows consumed by packRecords, not a new source eval. */
    private Map<String,Object> work7CpuTransport(Object work,Object collected,Object geometry,byte[] cpu)throws ReflectiveOperationException{
        if(Byte.toUnsignedInt(cpu[0x154])!=1||Byte.toUnsignedInt(cpu[0x14C])!=8||Byte.toUnsignedInt(cpu[0x14D])!=3)
            throw new IllegalStateException("W7 exact geometry1/CPU8-row source changed");
        var ast=(com.google.gson.JsonObject)call(call(collected,"cpuSource"),"originalAst");
        if(!ast.get("source_sha256").getAsString().equals("59548937ab4d194cca71bad6ddedfb236511cf4226238cf2dc07228467fa5261")
                ||!ast.getAsJsonArray("stages").get(5).getAsJsonArray().isEmpty()
                ||ast.getAsJsonArray("descriptors").get(30).getAsJsonArray().get(0).getAsInt()!=255)
            throw new IllegalStateException("W7 source packing proof changed");
        Object updated=call(work,"frame");if(Boolean.TRUE.equals(call(updated,"gpuBirth")))throw new IllegalStateException("W7 actual CPU stream required");
        var groups=(List<?>)call(updated,"groups");if(groups.size()!=1)throw new IllegalStateException("W7 exact one-primary group required");
        var records=(List<?>)field(groups.getFirst(),"records");int instances=((Number)call(geometry,"instances")).intValue();
        if(instances!=records.size()||instances<=0)throw new IllegalStateException("W7 actual CPU record/instance mapping missing");
        long bytes=Math.multiplyExact((long)instances,7L*16);if(bytes>64L*1024)throw new IllegalStateException("W7 CPU input observation exceeds64KiB budget");
        int[] consumed={15,8,15,7,15,15,15};var layout=new ArrayList<Map<String,Object>>();
        for(int row=0;row<7;row++){
            final int index=row;var attribute=((List<?>)call(geometry,"vertices")).stream().filter(a->{try{return ("TEXCOORD"+index).equals(call(a,"semantic"));}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}}).findFirst().orElseThrow(()->new IllegalStateException("W7 packed attribute missing"));
            if(((Number)call(attribute,"stride")).intValue()!=128||((Number)call(attribute,"divisor")).intValue()!=1
                    ||((Number)call(attribute,"components")).intValue()!=4||((Number)call(attribute,"glType")).intValue()!=GL11.GL_FLOAT)
                throw new IllegalStateException("W7 exact CPU stream ABI changed");
            layout.add(Map.of("semantic","TEXCOORD"+row,"buffer",call(attribute,"sourceBuffer"),"offset",call(attribute,"offset"),"stride",128,"divisor",1,"consumed_mask",consumed[row]));
        }
        boolean allCulled=true;var snapshots=new ArrayList<Map<String,Object>>();
        for(int instance=0;instance<records.size();instance++){
            Object state=field(records.get(instance),"state");var transport=state.getClass().getDeclaredMethod("originalTransportRow",int.class,int.class,int.class);transport.setAccessible(true);
            var mask=state.getClass().getDeclaredMethod("originalWrittenMask",int.class,int.class);mask.setAccessible(true);
            var packed=new LinkedHashMap<String,float[]>();var masks=new LinkedHashMap<String,Integer>();
            for(int row=0;row<7;row++){
                int written=((Number)mask.invoke(state,1,row)).intValue();if((written&consumed[row])!=consumed[row])throw new IllegalStateException("W7 consumed lane lacks actual writer");
                float[] value=(float[])transport.invoke(state,1,row,consumed[row]);for(int lane=0;lane<4;lane++)if((consumed[row]&(1<<lane))!=0&&!Float.isFinite(value[lane]))throw new IllegalStateException("W7 actual consumed CPU input is nonfinite");
                packed.put("TEXCOORD"+row,value.clone());masks.put("TEXCOORD"+row,written);
            }
            float age=packed.get("TEXCOORD1")[3],xy=packed.get("TEXCOORD6")[0]+packed.get("TEXCOORD6")[1];
            boolean ageCull=age>Float.intBitsToFloat(0x3f7fbe77),shapeCull=xy<Float.intBitsToFloat(0x358637bd);
            allCulled&=ageCull||shapeCull;var witness=new LinkedHashMap<String,Object>();
            var life=recordStates.get(state);if(life==null)throw new IllegalStateException("W7 same actual record identity absent");
            witness.put("instance",instance);witness.put("actual_record",life.get("record"));witness.put("actual_descriptor5_lifetime_seconds",life.get("actual_descriptor5_lifetime_seconds"));
            witness.put("packed_bank1_rows",packed);witness.put("actual_written_masks",masks);witness.put("consumed_masks",consumed.clone());
            witness.put("actual_TEXCOORD1_w",age);witness.put("actual_float_TEXCOORD6_x_plus_y",xy);witness.put("original_age_cull",ageCull);witness.put("original_shape_cull",shapeCull);snapshots.add(witness);
        }
        var out=new LinkedHashMap<String,Object>();out.put("actual_CPU_record_instances",snapshots);out.put("actual_stream_layout",layout);out.put("CPU_clone_bytes",bytes);out.put("CPU_clone_budget_bytes",64*1024);
        out.put("all_instances_original_CPU_forced_offscreen",allCulled);out.put("same_produced_pack_event",true);out.put("GPU_buffer_read",false);out.put("unconsumed_padding_is_source_input",false);
        out.put("source_CPU_sha256","59548937ab4d194cca71bad6ddedfb236511cf4226238cf2dc07228467fa5261");return out;
    }
    private static float[] actualUniform4(int program,String name){int location=GL20.glGetUniformLocation(program,name);if(location<0)throw new IllegalStateException("W7 consumed actual uniform missing: "+name);var value=new float[4];GL20.glGetUniformfv(program,location,value);return value;}
    /** Already-bound program uniforms at the same eligible draw; no buffer
     * read, re-evaluation, draw, source setter, or near/depth skip predicate. */
    private static Map<String,Object> actualWork7Uniforms(Object pipeline)throws ReflectiveOperationException{
        var out=new LinkedHashMap<String,Object>();
        for(String stage:List.of("vertex","pixel")){
            int program=((Number)call(call(pipeline,stage),"program")).intValue();var rows=new LinkedHashMap<String,float[]>();
            var names=stage.equals("vertex")?List.of("C_cb0[9]","C_cb0[123]","C_cb1[0]","C_cb1[1]","C_cb1[2]","C_cb1[3]","C_cb1[4]","C_cb1[5]","C_cb1[6]","C_cb12[0]","C_cb12[1]","C_cb12[2]","C_cb12[3]","C_cb12[7]")
                :List.of("C_cb0[97]","C_cb2[0]","C_cb8[7]","C_cb12[12]","C_cb13[1]");
            for(String name:names)rows.put(name,actualUniform4(program,name));out.put(stage,Map.of("actual_program",program,"actual_uniform_rows",rows));
        }
        out.put("uniforms_used_to_skip_framebuffer_measurement",false);out.put("GPU_buffer_read",false);return out;
    }

    private static int allocate(Draw d){int old=GL11.glGetInteger(GL21.GL_PIXEL_PACK_BUFFER_BINDING),buffer=GL15.glGenBuffers();try{GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,buffer);GL15.glBufferData(GL21.GL_PIXEL_PACK_BUFFER,(long)d.rw()*d.rh()*16,GL15.GL_STREAM_READ);return buffer;}catch(Throwable error){GL15.glDeleteBuffers(buffer);throw error;}finally{GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,old);}}
    private static void readAsync(Sample sample,int attachment,int buffer){var d=sample.draw();int oldRead=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING),oldBuffer=GL11.glGetInteger(GL11.GL_READ_BUFFER),oldPack=GL11.glGetInteger(GL21.GL_PIXEL_PACK_BUFFER_BINDING);
        int[] params={GL11.GL_PACK_ALIGNMENT,GL11.GL_PACK_ROW_LENGTH,GL11.GL_PACK_SKIP_ROWS,GL11.GL_PACK_SKIP_PIXELS,GL11.GL_PACK_SWAP_BYTES};int[] values=new int[params.length];for(int i=0;i<params.length;i++)values[i]=GL11.glGetInteger(params[i]);
        try{GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,buffer);for(int i=0;i<params.length;i++)GL11.glPixelStorei(params[i],i==0?4:0);GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,d.fbo());GL11.glReadBuffer(GL30.GL_COLOR_ATTACHMENT0+attachment);GL11.glReadPixels(d.x(),d.y(),d.rw(),d.rh(),GL11.GL_RGBA,GL11.GL_FLOAT,0L);}
        finally{GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,oldRead);GL11.glReadBuffer(oldBuffer);GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,oldPack);for(int i=0;i<params.length;i++)GL11.glPixelStorei(params[i],values[i]);}}
    private static void release(Sample sample){if(sample.before()!=null)for(int buffer:sample.before())if(buffer!=0)GL15.glDeleteBuffers(buffer);if(sample.after()!=null)for(int buffer:sample.after())if(buffer!=0)GL15.glDeleteBuffers(buffer);if(current!=null)current.pendingBytes-=sample.bytes();}
    public static void pixelDiscard(Object token){if(token instanceof Sample sample)release(sample);}
    public static void pixelAfter(Object token){if(!(token instanceof Sample sample))return;var s=current;if(s==null){release(sample);return;}try{
        var p=sample.draw().producer();boolean first=s.glSeen.add(p.layer().material());if(first)s.actualGl.add(Map.of("paid_identity",p.cast(),"frame",p.frame(),"source_seconds",p.seconds(),"actual_original_GL_returned",true,"source",p.facts(),"GL",sample.facts()));
        if(sample.before()==null)return;for(int i=0;i<sample.after().length;i++)readAsync(sample,i,sample.after()[i]);long fence=GL32.glFenceSync(GL32.GL_SYNC_GPU_COMMANDS_COMPLETE,0);if(fence==0)throw new IllegalStateException("Arcbolt passive readback fence missing");s.pending.add(new Pending(sample,fence));
    }catch(Throwable error){release(sample);failed(error);}}
    private void poll(){for(var iterator=pending.iterator();iterator.hasNext();){var p=iterator.next();int status=GL32.glClientWaitSync(p.fence(),0,0);
        if(status==GL32.GL_TIMEOUT_EXPIRED){if(System.nanoTime()-p.sample().born()>10_000_000_000L){errors.add("Arcbolt passive readback fence timeout");GL32.glDeleteSync(p.fence());release(p.sample());iterator.remove();}continue;}
        if(status==GL32.GL_WAIT_FAILED){errors.add("Arcbolt passive readback fence failed");GL32.glDeleteSync(p.fence());release(p.sample());iterator.remove();continue;}
        try{complete(p.sample());}catch(Throwable error){errors.add(error.toString());}finally{GL32.glDeleteSync(p.fence());release(p.sample());iterator.remove();}
    }}
    private void complete(Sample sample){var d=sample.draw();int old=GL11.glGetInteger(GL21.GL_PIXEL_PACK_BUFFER_BINDING);var outputs=new ArrayList<Map<String,Object>>();boolean hdrPositive=false;
        try{for(int attachment=0;attachment<sample.before().length;attachment++){var before=new float[d.rw()*d.rh()*4];var after=new float[before.length];GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,sample.before()[attachment]);GL15.glGetBufferSubData(GL21.GL_PIXEL_PACK_BUFFER,0,before);GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,sample.after()[attachment]);GL15.glGetBufferSubData(GL21.GL_PIXEL_PACK_BUFFER,0,after);
            int changed=0,brighter=0,darker=0,nonfinite=0,positiveChannels=0,negativeChannels=0;float maximum=0,minSigned=0,maxSigned=0;
            for(int i=0;i<after.length;i+=4){boolean c=false,b=false,n=false;for(int k=0;k<3;k++){if(!Float.isFinite(before[i+k])||!Float.isFinite(after[i+k])){nonfinite++;continue;}
                float delta=after[i+k]-before[i+k];c|=Math.abs(delta)>1e-5f;b|=delta>1e-5f;n|=delta< -1e-5f;if(delta>1e-5f)positiveChannels++;if(delta< -1e-5f)negativeChannels++;
                minSigned=Math.min(minSigned,delta);maxSigned=Math.max(maxSigned,delta);maximum=Math.max(maximum,Math.abs(delta));}if(c)changed++;if(b)brighter++;if(n)darker++;}
            if(attachment<2&&changed>0&&brighter>0&&nonfinite==0)hdrPositive=true;
            var stats=new LinkedHashMap<String,Object>();stats.put("attachment",attachment);stats.put("changed_channels_as_RGB_pixels",changed);stats.put("brighter_channels_as_RGB_pixels",brighter);
            stats.put("darker_RGB_pixels",darker);stats.put("positive_RGB_delta_channels",positiveChannels);stats.put("negative_RGB_delta_channels",negativeChannels);stats.put("minimum_signed_delta",minSigned);stats.put("maximum_signed_delta",maxSigned);
            stats.put("nonfinite",nonfinite);stats.put("max_delta",maximum);stats.put("HDR_colour_attachment",sample.before().length==1||attachment<2);outputs.add(stats);
        }}finally{GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,old);}
        var row=new LinkedHashMap<String,Object>(d.producer().facts());row.put("paid_identity",d.producer().cast());row.put("source_frame",d.producer().frame());row.put("source_seconds",d.producer().seconds());row.put("actual_GL",sample.facts());row.put("actual_original_attachment_deltas",outputs);row.put("independent_original_HDR_positive",hdrPositive);row.put("asynchronous_PBO",true);row.put("fence_wait_timeout_nanos",0);row.put("source_draw_replayed",false);row.put("resolved_final_RGB_attributed_per_material",false);row.put("visual_acceptance",false);pixels.add(row);
        if(hdrPositive)positive.add(d.producer().layer().material());
    }
    public Map<String,Object> receipt(){var out=new LinkedHashMap<String,Object>();out.put("case",FEATURE);out.put("complete",done);out.put("all_logic_passed",done&&failure==null);out.put("failure",failure);out.put("paid_throw_identity",paidIdentity);out.put("actual_release",birth);out.put("cooldown_payment_transitions",payments);out.put("checks",List.copyOf(checks));out.put("inputs",List.copyOf(inputs));out.put("actual_server",List.copyOf(server));out.put("actual_client",List.copyOf(client));out.put("actual_source_frames",List.copyOf(frames));out.put("actual_producers",List.copyOf(producers));out.put("actual_independent_attachment_samples",List.copyOf(pixels));out.put("actual_W7_input_only_source_frames",List.copyOf(work7InputOnly));out.put("actual_W7_input_only_frame_count",work7InputOnlyFrames.size());out.put("W7_input_only_is_RGB_measurement",false);out.put("W7_maximum_eligible_framebuffer_measurements",4);out.put("actual_original_GL_returns",List.copyOf(actualGl));out.put("positive_HDR_materials",Set.copyOf(positive));out.put("actual_CPU_particles",Set.copyOf(cpuSeen));out.put("actual_source_record_lifetimes",List.copyOf(recordStates.values()));out.put("actual_record_lifetime_particles",Set.copyOf(recordLifetimeParticles));out.put("CPU128_is_maximum_not_minimum",true);out.put("actual_raster_materials",Set.copyOf(rasterSeen));out.put("actual_GL_materials",Set.copyOf(glSeen));out.put("actual_tail_after_primary_removal",tailAfterRemoval);out.put("readback_attempts",Map.copyOf(attempts));out.put("pending_PBOs",pending.size());out.put("pending_PBO_bytes",pendingBytes);out.put("pending_PBO_byte_limit",MAX_PENDING_BYTES);out.put("actual_primary_pose_lifecycle_is_MC_adapter",true);out.put("native_creator_and_complete_chain",false);out.put("original_core5_count_changed",false);out.put("visual_acceptance",false);return out;}
    public void close(){done=true;draw=null;while(!pending.isEmpty()){var p=pending.removeFirst();GL32.glDeleteSync(p.fence());release(p.sample());}net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(this);if(current==this)current=null;}
}
