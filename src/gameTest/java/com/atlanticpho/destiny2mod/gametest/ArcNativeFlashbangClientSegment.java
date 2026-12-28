package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.client.*;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.client.render.NativeArcFlashbangPresentation;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.Gson;
import java.lang.reflect.*;
import java.nio.FloatBuffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffects;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.lwjgl.opengl.*;
import org.lwjgl.system.MemoryUtil;

/** One normal configured grenade-key press. The current MC fuse/damage and fixed
 * world anchor are adapters. Source W3/4/5, material identity and tail remain exact.
 * RGB readback is a cropped positive-contribution witness, not visual acceptance. */
public final class ArcNativeFlashbangClientSegment {
    public static final String FEATURE="arc_flashbang_native_paid_W3_W4_W5_tail_pixels";
    private static final String PRESENT="com.atlanticpho.destiny2mod.client.render.NativeArcFlashbangPresentation";
    private static final Gson JSON=new Gson();
    private record Layer(int work,String particle,String cpu,String material,int geometry){}
    private static final List<Layer> LAYERS=List.of(new Layer(3,"80C43D6B","80C43D68","80C3051D",1),
        new Layer(4,"80C43D71","80C43D70","80C3051E",0),new Layer(5,"80C30529","80C30525","80C30521",0));
    public interface Host {
        void server(Consumer<ServerPlayer> work);
        /** Idle grounded Arc Titan, no gear/perks or regeneration, cooldown0,
         * ordinary gravity, one target at (.5,80,16.5), health1000, no armor/noAI,
         * empty open floor. Point the ordinary throw horizontally. The original
         * W4 shader suppresses its billboard inside 10 source units; the normal
         * paid throw reaches the target using the unchanged 32-tick fuse. Do not invoke ability or
         * source methods, create a carrier, move the target after release or pay twice. */
        void fixture(Consumer<ServerPlayer> ready);
        LivingEntity target(ServerPlayer owner);
    }
    private record State(long tick,long selected,int cooldown,int action,long identity,int grenadeCount,long grenadeIdentity,
        int grenadeAge,int pulseAge,int projectile,UUID projectileUuid,boolean carrierAlive,ArcFlashbangImpactPacket birth,
        float health,int blindEffect,int arcBlind,float damageEventAmount,int damageEvents,float expectedDamage){}
    private final Host host;
    private final ConcurrentLinkedQueue<State> queue=new ConcurrentLinkedQueue<>(),ready=new ConcurrentLinkedQueue<>();
    private final ConcurrentLinkedQueue<String> errors=new ConcurrentLinkedQueue<>();
    private final List<State> server=new ArrayList<>();private final List<Map<String,Object>> inputs=new ArrayList<>(),client=new ArrayList<>(),frames=new ArrayList<>(),pixels=new ArrayList<>(),producerRows=new ArrayList<>(),actualGl=new ArrayList<>();
    private final List<String> checks=new ArrayList<>();private final Set<Long> frameSerials=new HashSet<>(),capturedFrameSerials=new HashSet<>();
    private record CompletedSourceFrame(Object completed,Object particle,long observedServerTick){}
    private final Deque<CompletedSourceFrame> unjoinedFrames=new ArrayDeque<>();
    private final Set<String> cpuSeen=new LinkedHashSet<>(),gpuBirthSeen=new LinkedHashSet<>(),gpuUpdateSeen=new LinkedHashSet<>(),gpuPrepareSeen=new LinkedHashSet<>(),rasterSeen=new LinkedHashSet<>(),positive=new LinkedHashSet<>(),glSeen=new LinkedHashSet<>();
    private final Map<Object,Producer> producers=new IdentityHashMap<>();private final Map<String,Integer> attempts=new LinkedHashMap<>();private final Map<String,Double> lastAttempt=new LinkedHashMap<>();
    private static volatile ArcNativeFlashbangClientSegment current;
    private volatile UUID owner,target;private volatile boolean done;private volatile float damageAmount;private volatile int damageEvents;
    private State latest,initial;private ArcFlashbangImpactPacket birth;private long paidIdentity,producerFrame=Long.MIN_VALUE,lastClientTick=-1;
    private int phase,age,total,paymentTransitions,lastCooldown;private boolean tailSeen,tailGpuSeen,carrierRemoved,awaiting=true;private String failure;
    private record Producer(Layer layer,long cast,int owner,long frame,Object geometry,float[] clipFromSource,float[] originOffset,double seconds,Map<String,Object> details){}
    private record Draw(Producer producer,int framebuffer,int width,int height,int x,int y,int roiWidth,int roiHeight,Map<String,Object> projection){}
    private record Sample(Draw draw,FloatBuffer before,Map<String,Object> gl){}
    private Draw draw;
    public ArcNativeFlashbangClientSegment(Host host){this.host=Objects.requireNonNull(host);current=this;
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(this);
        host.fixture(p->{try{var t=host.target(p);if(t==null)throw new IllegalStateException("Actual Flashbang target absent");owner=p.getUUID();target=t.getUUID();ready.add(read(p));}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}});}
    public boolean done(){return done;}public String failure(){return failure;}
    private void check(boolean ok,String text){if(!ok)throw new IllegalStateException(text);if(!checks.contains(text))checks.add(text);}
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public void serverTick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event){if(current!=this||done||!(event.getEntity() instanceof ServerPlayer p)||!p.getUUID().equals(owner))return;
        try{queue.add(read(p));}catch(Throwable e){errors.add(e.toString());}}
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public void incoming(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event){
        if(current!=this||done||!event.getEntity().getUUID().equals(target)||!(event.getSource().getEntity() instanceof ServerPlayer p)||!p.getUUID().equals(owner))return;
        if(event.getSource() instanceof ArmorEffects.AbilityDamageSource a&&a.stat==ArmorStat.GRENADE){damageAmount=event.getAmount();damageEvents++;}}
    private State read(ServerPlayer p)throws ReflectiveOperationException{
        Object s=((Map<?,?>)field(ArcAbilities.class,"states")).get(p.getUUID());boolean own=s!=null&&field(s,"owner")==p&&field(s,"level")==p.serverLevel();
        GuardianActionPacket a=own?(GuardianActionPacket)field(s,"actionPacket"):null;
        List<?> grenades=own?(List<?>)field(s,"grenades"):List.of();int ga=-1,pa=-1,id=-1;long cast=0;UUID uuid=null;boolean alive=false;
        for(Object g:grenades)if(field(g,"kind")==ArcLoadout.Grenade.FLASHBANG){if(cast!=0)throw new IllegalStateException("More than one real Flashbang carrier");
            cast=((Number)field(g,"castIdentity")).longValue();ga=((Number)field(g,"age")).intValue();pa=((Number)field(g,"pulseAge")).intValue();
            var entity=(PulseGrenadeEntity)field(g,"visual");id=entity.getId();uuid=entity.getUUID();alive=!entity.isRemoved();}
        ArcFlashbangImpactPacket event=null;for(Object live:((Map<?,?>)field(NativeArcFlashbangEvents.class,"LIVE")).values())if(field(live,"owner")==p){
            var b=(ArcFlashbangImpactPacket)field(live,"birth");if(event!=null&&event.castIdentity()!=b.castIdentity())throw new IllegalStateException("Multiple paid Flashbang impact publications");event=b;}
        var victim=host.target(p);var effect=victim==null?null:victim.getEffect(MobEffects.BLINDNESS);var selected=NativeGrenadeAnimations.selected(p);
        return new State(p.level().getGameTime(),selected==null?0:selected.inventoryHash(),p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get()),a==null?0:a.action(),a==null?0:a.instance(),
            grenades.size(),cast,ga,pa,id,uuid,alive,event,victim==null?Float.NaN:victim.getHealth(),effect==null?0:effect.getDuration(),victim==null?0:victim.getData(ModAttachmentTypes.ARC_BLIND.get()),damageAmount,damageEvents,
            5*ArmorStatRules.damage(ArmorStat.GRENADE,ArmorEffects.value(p,ArmorStat.GRENADE)));
    }
    public void tick(){if(done)return;try{
        total++;age++;if(total>240)throw new IllegalStateException("Flashbang timeout phase="+phase+" server="+latest);
        String error=errors.poll();if(error!=null)throw new IllegalStateException(error);
        if(awaiting){var s=ready.poll();if(s==null)return;awaiting=false;initial=latest=s;lastCooldown=s.cooldown();check(s.cooldown()==0&&s.health()==1000,"fixture starts unpaid with untouched target");
            var options=NativeGrenadeAnimations.options(GuardianClass.TITAN,GuardianElement.ARC);int choice=-1;for(int i=0;i<options.size();i++)if(options.get(i).inventoryHash()==ArcFlashbangImpactPacket.INVENTORY_HASH)choice=i;
            check(choice>=0,"actual native grenade options contain Flashbang hash");NetworkHandler.sendToServer(new SkillSelectionPacket(GuardianSkillClient.elementalLoadout,4,choice));phase=1;age=0;}
        for(State s;(s=queue.poll())!=null;){latest=s;server.add(s);if(s.cooldown()>lastCooldown)paymentTransitions++;lastCooldown=s.cooldown();
            if(paidIdentity==0&&NativeGrenadeAnimations.nativeAction(s.action())&&GuardianActionIdentity.valid(s.identity())&&s.cooldown()>0)paidIdentity=s.identity();
            if(s.grenadeIdentity()!=0&&paidIdentity!=0)check(s.grenadeIdentity()==paidIdentity,"actual carrier retains exact paid throw publication");
            if(s.birth()!=null){if(birth==null)birth=s.birth();check(s.birth().castIdentity()==paidIdentity,"actual fuse event retains paid action identity");}
            if(birth!=null&&s.tick()>=birth.serverTick()+12&&!s.carrierAlive())carrierRemoved=true;
        }
        if(latest==null)return;
        if(phase==1){if(age<6||latest.selected()!=ArcFlashbangImpactPacket.INVENTORY_HASH||GuardianSkillClient.loadout==null||AbilityClient.arcBusy())return;
            check(latest.cooldown()==0,"normal grenade mapping starts before payment");KeyMapping.click(AbilityClient.GRENADE.getKey());
            inputs.add(Map.of("input","normal_configured_GRENADE","actual_key",AbilityClient.GRENADE.getKey().getName(),"server_before",latest));phase=2;age=0;return;}
        if(phase==2){if(birth==null)return;
            check(paidIdentity!=0&&paymentTransitions==1,"one normal input caused exactly one cooldown payment");
            check(server.stream().anyMatch(s->s.grenadeIdentity()==paidIdentity&&s.projectile()==birth.projectileId()&&Objects.equals(s.projectileUuid(),birth.projectileUuid())&&s.carrierAlive()&&s.pulseAge()==0),"actual flying carrier UUID observed before fuse");
            check(server.stream().anyMatch(s->s.birth()!=null&&s.grenadeAge()==ArcExpansionRules.FLASH_FUSE&&s.pulseAge()==1),"unchanged real 32-tick fuse published on its first pulse");
            check(latest.health()<initial.health()&&latest.blindEffect()>0&&latest.arcBlind()>0,"actual fuse hurt and blinded the real target");
            check(latest.damageEvents()==1&&latest.damageEventAmount()>0&&Math.abs(initial.health()-latest.health()-latest.damageEventAmount())<.002,"one unchanged actual grenade damage event matches health loss");phase=3;age=0;
            check(Math.abs(latest.damageEventAmount()-latest.expectedDamage())<.002,"unchanged base5 grenade damage with actual existing armor-stat scale");
            check(server.stream().anyMatch(s->s.pulseAge()==1&&s.blindEffect()>=ArcExpansionRules.FLASH_BLIND-1&&s.blindEffect()<=ArcExpansionRules.FLASH_BLIND&&s.arcBlind()>=ArcExpansionRules.FLASH_BLIND-1&&s.arcBlind()<=ArcExpansionRules.FLASH_BLIND),"unchanged actual 80-tick blind at first pulse, allowing only entity tick order");
        }
        if(phase!=3)return;capture();
        if(latest.tick()<birth.serverTick()+85)return;
        check(paymentTransitions==1,"no extra grenade cooldown payment during source tail");check(carrierRemoved,"12-tick carrier ended independently of native source tail");
        for(var l:LAYERS){if(l.work()==5)check(gpuBirthSeen.contains(l.particle())&&gpuUpdateSeen.contains(l.particle())&&gpuPrepareSeen.contains(l.particle()),"actual original GPU birth/update/prepare "+l.particle()+" / 80A5AE06 / 80A5AE03 / 80C30526");else check(cpuSeen.contains(l.particle()),"actual CPU update "+l.particle()+" / "+l.cpu());check(rasterSeen.contains(l.material())&&glSeen.contains(l.material()),"actual source raster and real GL "+l.material());check(positive.contains(l.material()),"independent positive HDR RGB contribution "+l.material());}
        check(tailSeen&&tailGpuSeen,"Work5 actual GPU update/prepare and GL continue after carrier removal");
        var rows=NativeArcFlashbangPresentation.snapshot();var terminal=rows.stream().filter(r->((Number)r.get("cast")).longValue()==paidIdentity).findFirst().orElseThrow();
        check(Boolean.TRUE.equals(terminal.get("stopped"))&&terminal.get("reason").equals("source_records_drained"),"native source records drain naturally");
        check(((Number)terminal.get("elapsed_ticks")).doubleValue()>=61,"native 3.05-second tail not truncated to 12 ticks");
        check(((Number)terminal.get("starts")).intValue()==3&&((Number)terminal.get("ends")).intValue()==3,"three original particle Works created and stopped once");
        boolean live=false;for(Object c:((Map<?,?>)field(Class.forName(PRESENT),"CASTS")).values())if(((ArcFlashbangImpactPacket)field(field(c,"accepted"),"event")).castIdentity()==paidIdentity)live=true;
        check(!live&&latest.birth()==null&&latest.grenadeCount()==0,"server tracking, carrier and client Cast all cleaned");
        check(latest.damageEvents()==1&&Math.abs(latest.health()-server.stream().filter(s->s.damageEvents()==1).findFirst().orElseThrow().health())<.002,"source-only visual tail caused no additional damage");done=true;
    }catch(Throwable e){failure=e.toString();done=true;}}
    private void capture()throws ReflectiveOperationException{
        var mc=Minecraft.getInstance();for(var r:NativeArcFlashbangPresentation.snapshot())if(((Number)r.get("cast")).longValue()==paidIdentity){
            check(r.get("projectile_uuid").equals(birth.projectileUuid().toString()),"client source preserves actual carrier UUID");if(mc.level.getGameTime()!=lastClientTick){client.add(new LinkedHashMap<>(r));lastClientTick=mc.level.getGameTime();}}
        captureCompletedSourceFrame();joinCompletedSourceFrames();
    }
    /** Main's existing RenderFrameEvent.Post calls this after production final
     * composition. Cache immutable completed receipts before the next game
     * tick can overwrite them. An early row is not credited before the real
     * server birth joins its already known paid identity and owner UUID. */
    public static void completedRenderFrame(){var s=current;if(s==null||s.done||s.paidIdentity==0||s.owner==null)return;try{s.captureCompletedSourceFrame();s.joinCompletedSourceFrames();}catch(Throwable e){s.errors.add(e.toString());}}
    private void captureCompletedSourceFrame()throws ReflectiveOperationException{
        var player=Minecraft.getInstance().player;if(player==null||!player.getUUID().equals(owner)||paidIdentity==0)return;
        Object completed=staticCall("com.atlanticpho.destiny2mod.client.render.NativeSolarFrameReceipt","latest");if(completed==null)return;
        long serial=((Number)field(completed,"serial")).longValue();if(capturedFrameSerials.contains(serial))return;
        for(Object particle:(Collection<?>)staticCall("com.atlanticpho.destiny2mod.client.render.NativeSolarMcRenderer","particleReceipts")){
            Object id=field(particle,"cast");if(((Number)field(id,"owner")).intValue()!=player.getId()||((Number)field(id,"cast")).longValue()!=paidIdentity||((Number)field(particle,"frameSerial")).longValue()!=serial)continue;
            unjoinedFrames.addLast(new CompletedSourceFrame(completed,particle,latest==null?-1:latest.tick()));capturedFrameSerials.add(serial);
        }
    }
    private static boolean submitted(Object completed,String stage,String material)throws ReflectiveOperationException{
        for(Object row:(Collection<?>)field(completed,"submissions"))if("particles".equals(field(row,"domain"))&&stage.equals(field(row,"stage"))&&material.equals(field(row,"material"))&&((Number)field(row,"commands")).longValue()>0&&((Number)field(row,"elements")).longValue()>0)return true;
        return false;
    }
    private void joinCompletedSourceFrames()throws ReflectiveOperationException{
        if(birth==null)return;check(birth.castIdentity()==paidIdentity&&birth.ownerUuid().equals(owner),"completed render frames join the actual server paid birth and owner UUID");
        while(!unjoinedFrames.isEmpty()){
            var cached=unjoinedFrames.removeFirst();Object frame=cached.completed(),r=cached.particle(),id=field(r,"cast");long serial=((Number)field(frame,"serial")).longValue(),frameTick=((Number)field(frame,"gameTick")).longValue();
            check(((Number)field(id,"owner")).intValue()==birth.ownerId()&&((Number)field(id,"cast")).longValue()==paidIdentity&&((Number)field(r,"frameSerial")).longValue()==serial,"completed particle and actual GL receipts retain the same paid owner and frame");
            if(frameSerials.contains(serial)||((Number)field(r,"rasterDraws")).intValue()<=0)continue;
            var cpus=(Collection<?>)field(r,"cpuTags");var rasters=(Collection<?>)field(r,"rasterTags");for(var l:LAYERS){if(cpus.contains(l.particle()))cpuSeen.add(l.particle());if(rasters.contains(l.material())&&submitted(frame,"Raster",l.material()))rasterSeen.add(l.material());}
            var gpus=(Collection<?>)field(r,"gpuTags");boolean work5Raster=rasters.contains("80C30521")&&submitted(frame,"Raster","80C30521");
            boolean gpuBirth=work5Raster&&((Number)field(r,"gpuBirthDispatches")).intValue()>0&&gpus.contains("80A5AE06")&&submitted(frame,"Compute","80A5AE06");
            boolean gpuUpdate=work5Raster&&((Number)field(r,"gpuUpdateDispatches")).intValue()>0&&gpus.contains("80A5AE03")&&submitted(frame,"Compute","80A5AE03");
            boolean gpuPrepare=work5Raster&&((Number)field(r,"gpuPrepareDispatches")).intValue()>0&&gpus.contains("80C30526")&&submitted(frame,"Compute","80C30526");
            if(gpuBirth)gpuBirthSeen.add("80C30529");if(gpuUpdate)gpuUpdateSeen.add("80C30529");if(gpuPrepare)gpuPrepareSeen.add("80C30529");
            boolean carrierEnded=server.stream().anyMatch(s->s.tick()>=birth.serverTick()+12&&s.tick()<=frameTick&&!s.carrierAlive()&&s.grenadeCount()==0);
            if(carrierEnded&&frameTick>=birth.serverTick()+13&&gpuUpdate&&gpuPrepare)tailGpuSeen=true;
            frameSerials.add(serial);frames.add(Map.of("serial",serial,"server_tick",cached.observedServerTick(),"completed_frame_game_tick",frameTick,"actual_particle_receipt",JSON.toJsonTree(r),"completed_submissions",JSON.toJsonTree(field(frame,"submissions")),"joined_actual_birth",birth,"owner_uuid",owner.toString(),"capture","completed_render_frame_then_actual_birth_join"));
        }
    }
    private static Object field(Object o,String name)throws ReflectiveOperationException{Class<?> type=o instanceof Class<?> c?c:o.getClass();var f=type.getDeclaredField(name);f.setAccessible(true);return f.get(o instanceof Class<?>?null:o);}
    private static Object call(Object o,String name)throws ReflectiveOperationException{var m=o.getClass().getDeclaredMethod(name);m.setAccessible(true);return m.invoke(o);}
    private static Object staticCall(String c,String name)throws ReflectiveOperationException{var m=Class.forName(c).getDeclaredMethod(name);m.setAccessible(true);return m.invoke(null);}
    private static void failed(Throwable e){var s=current;if(s!=null)s.errors.add(e.toString());}
    /** Collector.rasters RETURN: same geometry object, actual owner, CPU and material. */
    public static void produced(Object work,List<?> rasters){var s=current;if(s==null||s.done||s.paidIdentity==0)return;try{
        long frame=GuardianPoseSockets.frame();if(s.producerFrame!=frame){s.producers.clear();s.producerFrame=frame;}
        Object view=call(work,"view"),cast=call(view,"cast");if(!cast.getClass().getName().equals(PRESENT+"$Cast"))return;
        var event=(ArcFlashbangImpactPacket)field(field(cast,"accepted"),"event");if(event.castIdentity()!=s.paidIdentity||!event.ownerUuid().equals(s.owner))return;
        Object collected=call(call(work,"frame"),"collected"),source=call(collected,"source");String particle=String.valueOf(call(source,"tag"));var layer=LAYERS.stream().filter(l->l.particle().equals(particle)).findFirst().orElse(null);if(layer==null)return;
        var slot=source.getClass().getDeclaredMethod("requireSlot",int.class);slot.setAccessible(true);s.check(layer.cpu().equals(slot.invoke(source,0))&&layer.material().equals(slot.invoke(source,24)),"actual Flashbang particle CPU/material dependency "+particle);
        byte[] cpu=(byte[])call(call(collected,"cpuSource"),"originalSource");s.check(Byte.toUnsignedInt(cpu[0x154])==layer.geometry()&&Byte.toUnsignedInt(cpu[0x14E])==7&&Byte.toUnsignedInt(cpu[0x151])==0,"actual source geometry/category/resolution "+particle);
        if(layer.work()==5){s.check((ByteBuffer.wrap(cpu).order(ByteOrder.LITTLE_ENDIAN).getInt(0x44)&0x10)!=0&&Boolean.TRUE.equals(call(call(work,"frame"),"gpuBirth")),"Work5 actual original bit19 GPU-born route");s.check("80A5AE06".equals(slot.invoke(source,8))&&"80A5AE03".equals(slot.invoke(source,12))&&"80C30526".equals(slot.invoke(source,20)),"Work5 original GPU birth/update/prepare source slots");}
        var camera=call(call(call(view,"shared"),"values"),"camera");var matrix=(float[])call(camera,"mcClipFromSource");double seconds=((Number)field(cast,"frameAge")).doubleValue();
        for(var raster:rasters)if(layer.material().equals(call(raster,"material"))){Object g=call(raster,"geometry");var details=new LinkedHashMap<String,Object>();details.put("work",layer.work());details.put("particle",particle);details.put("CPU",layer.cpu());details.put("material",layer.material());details.put("source_geometry",layer.geometry());details.put("source_category",7);details.put("source_resolution_group",0);details.put("same_geometry_object_identity",System.identityHashCode(g));details.put("actual_particle_source_class",cast.getClass().getName());
            s.producers.put(g,new Producer(layer,event.castIdentity(),event.ownerId(),frame,g,matrix,(float[])call(view,"originOffsetToCommon"),seconds,details));if(s.producerRows.size()<12)s.producerRows.add(details);}
    }catch(Throwable e){failed(e);}}
    public static void pixelBegin(Object d){var s=current;if(s==null)return;s.draw=null;if(s.done||s.paidIdentity==0)return;try{
        Object g=call(d,"geometry");var p=s.producers.get(g);if(p==null||p.cast()!=s.paidIdentity||p.frame()!=GuardianPoseSockets.frame()||!p.layer().material().equals(call(d,"material")))return;
        Object target=call(d,"targets");int w=((Number)call(target,"originalWidth")).intValue(),h=((Number)call(target,"originalHeight")).intValue();
        var offset=p.originOffset();var v=new Matrix4f().set(p.clipFromSource()).transform(new Vector4f(0,0,0,1));if(!(v.w>0)||!Float.isFinite(v.x/v.w)||!Float.isFinite(v.y/v.w))return;
        float nx=v.x/v.w,ny=v.y/v.w;int rw=Math.min(w,384),rh=Math.min(h,384);int cx=Math.round((nx*.5f+.5f)*w),cy=Math.round((ny*.5f+.5f)*h);
        if(cx<0||cx>=w||cy<0||cy>=h)return;int x=Math.clamp(cx-rw/2,0,w-rw),y=Math.clamp(cy-rh/2,0,h-rh);
        s.draw=new Draw(p,((Number)call(target,"framebuffer")).intValue(),w,h,x,y,rw,rh,Map.of("actual_source_anchor_clip",List.of(v.x,v.y,v.z,v.w),"actual_source_anchor_NDC",List.of(nx,ny),"actual_cast_origin_offset_to_common",List.of(offset[0],offset[1],offset[2]),"full_target",List.of(w,h),"actual_crop",List.of(x,y,rw,rh),"crop_only_positive_evidence",true));
    }catch(Throwable e){failed(e);}}
    public static void pixelEnd(){var s=current;if(s!=null)s.draw=null;}
    private static float[] uniform4(int program,String name){int location=GL20.glGetUniformLocation(program,name);if(location<0)return null;var value=new float[4];GL20.glGetUniformfv(program,location,value);return value;}
    /** Read the actual bound W4 inputs only. No source sampler, new draw,
     * source clock, camera, material, or native gate is changed here. */
    private static Map<String,Object> actualWork4Inputs(Object device,Object geometry)throws ReflectiveOperationException{
        var pipeline=field(device,"boundRaster");int program=((Number)call(call(pipeline,"vertex"),"program")).intValue();
        var uniforms=new LinkedHashMap<String,float[]>();
        for(String name:List.of("C_cb1[0]","C_cb1[1]","C_cb1[2]","C_cb1[3]","C_cb12[7]","C_cb0[9]","C_cb0[114]"))uniforms.put(name,uniform4(program,name));
        var packed=new LinkedHashMap<String,float[]>();int old=GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING);
        try{for(Object attribute:(List<?>)call(geometry,"vertices")){
            String name=String.valueOf(call(attribute,"semantic"));if(!Set.of("TEXCOORD1","TEXCOORD2","TEXCOORD5").contains(name))continue;
            if(((Number)call(attribute,"glType")).intValue()!=GL11.GL_FLOAT||((Number)call(attribute,"components")).intValue()!=4)continue;
            var value=new float[4];GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER,((Number)call(attribute,"sourceBuffer")).intValue());
            GL15.glGetBufferSubData(GL15.GL_ARRAY_BUFFER,((Number)call(attribute,"offset")).longValue(),value);packed.put(name,value);
        }}finally{GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER,old);}
        var out=new LinkedHashMap<String,Object>();out.put("actual_bound_vertex_program",program);out.put("actual_vertex_uniform_rows",uniforms);out.put("actual_packed_source_attributes",packed);
        float[] age=packed.get("TEXCOORD1"),position=packed.get("TEXCOORD2"),shape=packed.get("TEXCOORD5"),camera=uniforms.get("C_cb12[7]"),generic=uniforms.get("C_cb0[9]"),opacity=uniforms.get("C_cb0[114]");
        boolean exactZero=false;
        if(age!=null){out.put("actual_original_normalized_age",age[3]);out.put("original_age_cull",age[3]>Float.intBitsToFloat(0x3f7fbe77));exactZero|=age[3]>Float.intBitsToFloat(0x3f7fbe77);}
        if(shape!=null){out.put("actual_original_CPU_opacity",shape[2]);out.put("original_CPU_opacity_cull",shape[2]<Float.intBitsToFloat(0x358637bd));exactZero|=shape[2]<Float.intBitsToFloat(0x358637bd);}
        if(generic!=null&&opacity!=null){out.put("actual_original_generic_visibility",generic[1]);out.put("actual_original_particle_visibility",opacity[0]);exactZero|=generic[1]==0||opacity[0]==0;}
        if(position!=null&&camera!=null&&java.util.stream.IntStream.range(0,4).allMatch(i->uniforms.get("C_cb1["+i+"]")!=null)){
            var centre=new double[3];double squared=0;
            for(int i=0;i<3;i++){centre[i]=uniforms.get("C_cb1[0]")[i]*position[0]+uniforms.get("C_cb1[1]")[i]*position[1]+uniforms.get("C_cb1[2]")[i]*position[2]+uniforms.get("C_cb1[3]")[i];double delta=centre[i]-camera[i];squared+=delta*delta;}
            double distance=Math.sqrt(squared),gate=Math.clamp(Math.min(distance*Float.intBitsToFloat(0x3dcccccd)-1,10000-distance),0,1);
            out.put("actual_particle_centre_from_bound_rows",centre);out.put("distance_from_actual_inputs_source_units",distance);out.put("original_distance_gate_estimate",gate);
            out.put("distance_formula_is_observer_arithmetic",true);out.put("distance_estimate_used_to_skip_readback",false);
        }
        // These exact input conditions force the original VS's own clip branch.
        // An estimated distance is recorded, but never used to omit a readback.
        out.put("original_guaranteed_cull_from_exact_inputs",exactZero);out.put("new_source_evaluation",false);return out;
    }

    public static Object pixelBefore(Object device,boolean indexed,int mode,int first,int count,int type,long offset,int base,int instances){var s=current;if(s==null||s.draw==null||s.done)return null;var d=s.draw;long observationStarted=System.nanoTime();try{
        var p=d.producer();var g=p.geometry();s.check(count>0&&instances>0,"positive actual Flashbang geometry submission "+p.layer().material());
        s.check(((Number)call(g,"mode")).intValue()==mode&&((Number)call(g,"count")).intValue()==count&&((Number)call(g,"instances")).intValue()==instances,"actual Flashbang GL arguments match geometry");
        if(indexed)s.check(call(g,"indexBuffer")!=null&&((Number)call(g,"indexType")).intValue()==type&&((Number)call(g,"indexOffset")).longValue()==offset&&((Number)call(g,"baseVertex")).intValue()==base,"actual indexed Flashbang model ABI");
        else s.check(call(g,"indexBuffer")==null&&((Number)call(g,"first")).intValue()==first,"actual array Flashbang geometry ABI");
        var pipeline=field(device,"boundRaster");int id=((Number)call(pipeline,"pipeline")).intValue();s.check(id==GL11.glGetInteger(GL41.GL_PROGRAM_PIPELINE_BINDING),"actual Flashbang source pipeline bound");
        var stages=new LinkedHashMap<String,Object>();for(String stage:List.of("vertex","pixel")){var program=call(pipeline,stage);var source=call(program,"source");s.check(p.layer().material().equals(call(source,"material")),"actual original Flashbang shader material "+stage);stages.put(stage,Map.of("program",call(program,"program"),"source_material",call(source,"material"),"wrapper_sha256",call(source,"wrapperSha256")));}
        int fbo=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);s.check(fbo==d.framebuffer()&&fbo!=0,"Flashbang actual draw target identity");
        // Geometry/pipeline observations continue through the tail. Each independent
        // material stops framebuffer sampling only after a positive actual result.
        s.check(GL30.glGetFramebufferAttachmentParameteri(GL30.GL_DRAW_FRAMEBUFFER,GL30.GL_COLOR_ATTACHMENT0,GL30.GL_FRAMEBUFFER_ATTACHMENT_COMPONENT_TYPE)==GL11.GL_FLOAT,"actual HDR float attachment");
        var gl=new LinkedHashMap<String,Object>();gl.put("indexed",indexed);gl.put("mode",mode);gl.put("first",first);gl.put("count",count);gl.put("index_type",type);gl.put("index_offset",offset);gl.put("base_vertex",base);gl.put("instances",instances);gl.put("framebuffer",fbo);gl.put("actual_source_stages",stages);gl.put("actual_pipeline",id);gl.put("actual_VAO",GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING));
        if(p.layer().work()==4){var inputs=actualWork4Inputs(device,g);gl.put("actual_source_vertex_inputs",inputs);
            if(Boolean.TRUE.equals(inputs.get("original_guaranteed_cull_from_exact_inputs"))){gl.put("framebuffer_measurement_omitted_for_original_gate",true);gl.put("observer_before_GL_nanos",System.nanoTime()-observationStarted);return new Sample(d,null,gl);}}
        if(s.positive.contains(p.layer().material())||s.attempts.getOrDefault(p.layer().material(),0)>=8||p.seconds()-s.lastAttempt.getOrDefault(p.layer().material(),-1.)<.05)return new Sample(d,null,gl);
        s.lastAttempt.put(p.layer().material(),p.seconds());s.attempts.merge(p.layer().material(),1,Integer::sum);var before=readPixels(d);gl.put("observer_before_GL_nanos",System.nanoTime()-observationStarted);return new Sample(d,before,gl);
    }catch(Throwable e){failed(e);return null;}}
    private static FloatBuffer readPixels(Draw d){int read=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING),buffer=GL11.glGetInteger(GL11.GL_READ_BUFFER),pbo=GL11.glGetInteger(GL21.GL_PIXEL_PACK_BUFFER_BINDING);
        int[] names={GL11.GL_PACK_ALIGNMENT,GL11.GL_PACK_ROW_LENGTH,GL11.GL_PACK_SKIP_ROWS,GL11.GL_PACK_SKIP_PIXELS,GL11.GL_PACK_SWAP_BYTES};int[] values=new int[names.length];for(int i=0;i<names.length;i++)values[i]=GL11.glGetInteger(names[i]);
        var data=MemoryUtil.memAllocFloat(d.roiWidth()*d.roiHeight()*4);try{GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,0);for(int i=0;i<names.length;i++)GL11.glPixelStorei(names[i],i==0?4:0);GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,d.framebuffer());GL11.glReadBuffer(GL30.GL_COLOR_ATTACHMENT0);GL11.glReadPixels(d.x(),d.y(),d.roiWidth(),d.roiHeight(),GL11.GL_RGBA,GL11.GL_FLOAT,data);return data;}
        catch(Throwable e){MemoryUtil.memFree(data);throw e;}finally{GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,read);GL11.glReadBuffer(buffer);GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,pbo);for(int i=0;i<names.length;i++)GL11.glPixelStorei(names[i],values[i]);}}
    public static void pixelDiscard(Object token){if(token instanceof Sample sample&&sample.before()!=null)MemoryUtil.memFree(sample.before());}
    public static void pixelAfter(Object token){if(!(token instanceof Sample sample))return;FloatBuffer after=null;try{var s=current;if(s==null)return;
        var proof=sample.draw().producer();boolean first=s.glSeen.add(proof.layer().material()),tail=proof.layer().work()==5&&proof.seconds()>=.65&&s.carrierRemoved;
        if(first||tail&&!s.tailSeen)s.actualGl.add(Map.of("source",proof.details(),"actual_original_GL_returned",true,"frame",proof.frame(),"source_seconds",proof.seconds(),"paid_identity",proof.cast(),"carrier_already_removed",s.carrierRemoved,"last_actual_server",s.latest,"GL",sample.gl()));if(tail)s.tailSeen=true;
        if(sample.before()==null){
            if(Boolean.TRUE.equals(sample.gl().get("framebuffer_measurement_omitted_for_original_gate"))){var row=new LinkedHashMap<String,Object>(proof.details());row.put("paid_identity",proof.cast());row.put("frame",proof.frame());row.put("source_seconds",proof.seconds());row.put("actual_geometry_GL",sample.gl());row.put("framebuffer_measurement_performed",false);row.put("changed_RGB_pixels",null);row.put("brighter_RGB_pixels",null);row.put("maximum_HDR_delta",null);row.put("original_gate_input_only",true);row.put("visual_acceptance",false);s.pixels.add(row);}
            return;
        }long observationStarted=System.nanoTime();after=readPixels(sample.draw());int changed=0,brighter=0,nonfinite=0;float max=0;
        for(int i=0;i<after.capacity();i+=4){boolean c=false,b=false;for(int k=0;k<3;k++){float a=after.get(i+k),old=sample.before().get(i+k);if(!Float.isFinite(a)||!Float.isFinite(old)){nonfinite++;continue;}float delta=a-old;c|=Math.abs(delta)>1e-5f;b|=delta>1e-5f;max=Math.max(max,Math.abs(delta));}if(c)changed++;if(b)brighter++;}
        var d=sample.draw();var p=d.producer();var row=new LinkedHashMap<String,Object>(p.details());row.put("paid_identity",p.cast());row.put("frame",p.frame());row.put("source_seconds",p.seconds());row.put("actual_geometry_GL",sample.gl());row.put("actual_projection_crop",d.projection());row.put("changed_RGB_pixels",changed);row.put("brighter_RGB_pixels",brighter);row.put("nonfinite_channels",nonfinite);row.put("maximum_HDR_delta",max);row.put("actual_read_before_after_original_call",true);row.put("framebuffer_measurement_performed",true);row.put("observer_after_GL_nanos",System.nanoTime()-observationStarted);row.put("normal_view",true);row.put("camera_modified_by_observer",false);row.put("visual_acceptance",false);s.pixels.add(row);
        if(changed>0&&brighter>0&&nonfinite==0){s.positive.add(p.layer().material());ArcIntegrationClientSmoke.nativePixelsChanged(p.cast(),p.layer().material(),p.layer().particle());}
    }catch(Throwable e){failed(e);}finally{if(sample.before()!=null)MemoryUtil.memFree(sample.before());if(after!=null)MemoryUtil.memFree(after);}}
    public Map<String,Object> receipt(){var out=new LinkedHashMap<String,Object>();out.put("case",FEATURE);out.put("complete",done);out.put("all_logic_passed",done&&failure==null);out.put("failure",failure);out.put("paid_throw_identity",paidIdentity);out.put("actual_birth",birth);out.put("cooldown_payment_transitions",paymentTransitions);out.put("checks",List.copyOf(checks));out.put("inputs",List.copyOf(inputs));out.put("actual_server",List.copyOf(server));out.put("actual_client",List.copyOf(client));out.put("actual_source_frames",List.copyOf(frames));out.put("actual_producers",List.copyOf(producerRows));out.put("actual_HDR_pixel_samples",List.copyOf(pixels));out.put("actual_original_GL_returns",List.copyOf(actualGl));out.put("positive_materials",Set.copyOf(positive));out.put("actual_CPU_particles",Set.copyOf(cpuSeen));out.put("actual_GPU_birth_particles",Set.copyOf(gpuBirthSeen));out.put("actual_GPU_update_particles",Set.copyOf(gpuUpdateSeen));out.put("actual_GPU_prepare_particles",Set.copyOf(gpuPrepareSeen));out.put("Work5_GPU_update_prepare_after_carrier",tailGpuSeen);out.put("completed_render_frame_capture",true);out.put("unjoined_completed_source_frames",unjoinedFrames.size());out.put("actual_raster_materials",Set.copyOf(rasterSeen));out.put("actual_GL_materials",Set.copyOf(glSeen));out.put("Work5_tail_after_carrier",tailSeen);out.put("readback_attempts",Map.copyOf(attempts));out.put("MC_fuse_fixed_world_anchor",true);out.put("native_creator_gates_recovered",false);out.put("original_core5_count_changed",false);out.put("visual_acceptance",false);return out;}
    public void close(){done=true;draw=null;net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(this);if(current==this)current=null;}
}
