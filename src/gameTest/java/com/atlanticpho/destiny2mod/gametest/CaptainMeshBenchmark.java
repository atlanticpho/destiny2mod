package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.render.MeshShaders;
import com.atlanticpho.destiny2mod.enemy.fallen.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.google.gson.GsonBuilder;
import net.minecraft.client.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import org.lwjgl.opengl.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/** Isolated test only. Identical scene and query window for legacy and current renderers. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class CaptainMeshBenchmark {
    private static final boolean ENABLED=Boolean.getBoolean("destiny2mod.captainBenchmark");
    private static final List<FallenInfantryEntity> actors=new ArrayList<>();
    private static final ArrayDeque<Query> free=new ArrayDeque<>(),pending=new ArrayDeque<>();
    private static final List<Sample> samples=new ArrayList<>();
    private static final Set<FallenInfantryEntity> seen=Collections.newSetFromMap(new IdentityHashMap<>());
    private static final FallenVariant[] models=FallenVariant.ALL.values().stream()
            .filter(v->v.species().equals("captain")).toArray(FallenVariant[]::new);
    private static volatile int ready=-1;
    private static volatile String failure;
    private static int scene=-1,warm,errors,age;
    private static long start,prior,begin=System.nanoTime(),reloadStart;
    private static boolean active,done;
    private static Path output;
    private static CompletableFuture<?> reload;
    private static Query current;
    private static final class Sample {int scene;long frameNs,renderNs,gpuSpanNs,entityNs;int count;}
    private static long entityStart,entities;
    public static void enter(net.minecraft.world.entity.Entity entity){
        if(active && entity instanceof FallenInfantryEntity e && e.species().equals("captain")){
            seen.add(e);entityStart=System.nanoTime();
        }
    }
    public static void leave(net.minecraft.world.entity.Entity entity){
        if(active && entity instanceof FallenInfantryEntity e && e.species().equals("captain")) entities+=System.nanoTime()-entityStart;
    }
    private static class Query {
        int a=GL15.glGenQueries(),b=GL15.glGenQueries();
        Sample sample;
        void close(){GL15.glDeleteQueries(a);GL15.glDeleteQueries(b);}
    }
    private static void poll(){
        while(!pending.isEmpty() && GL15.glGetQueryObjecti(pending.peek().b,GL15.GL_QUERY_RESULT_AVAILABLE)!=0){
            var q=pending.remove();
            q.sample.gpuSpanNs=GL33.glGetQueryObjectui64(q.b,GL15.GL_QUERY_RESULT)-GL33.glGetQueryObjectui64(q.a,GL15.GL_QUERY_RESULT);
            q.sample=null;
            free.add(q);
        }
    }
    private static void setup(Minecraft mc,int id){
        UUID uuid=mc.player.getUUID();
        var server=mc.getSingleplayerServer();
        server.execute(()->{
            try {
                ServerPlayer p=server.getPlayerList().getPlayer(uuid);
                var level=p.serverLevel();
                server.tickRateManager().setFrozen(false);
                p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
                p.setGameMode(GameType.SPECTATOR);
                p.teleportTo(level,0,250-p.getEyeHeight(),0,180,0);
                level.setDayTime(6000);
                level.setWeatherParameters(60000,0,false,false);
                if(id==0 && actors.isEmpty()){
                    var prior=new ArrayList<FallenInfantryEntity>();
                    for(var e:level.getAllEntities()) if(e instanceof FallenInfantryEntity f && f.getTags().contains("captain-bench"))prior.add(f);
                    prior.forEach(FallenInfantryEntity::discard);
                }
                
                for(int i=0;i<50;i++){
                    double z=23+(i/10)*1.1;
                    var e=actors.size()==i?FallenRegistry.SPECIES.get("captain").get().create(level):actors.get(i);
                    e.setVariant(models[id==0?0:i%models.length]);
                    if(actors.size()!=i)continue;
                    e.setNoAi(true);e.setNoGravity(true);e.setPersistenceRequired();e.setInvulnerable(true);
                    e.addTag("captain-bench");
                    e.moveTo((i%10-4.5)*z*.181,250-1.9+(i/10-2)*.196*z,-z,0,0);
                    if(!level.addFreshEntity(e))throw new IllegalStateException("Spawn rejected");
                    actors.add(e);
                }
                ready=id;
            } catch(Throwable t){failure=t.toString();}
        });
    }

    private static void log(String value){Destiny2Mod.LOGGER.info("[Captain50] {}",value);}
    private static void advance(Minecraft mc,int next){
        scene=next;warm=0;age=0;prior=0;
        if(next<=1)setup(mc,next);
        if(next==2){reloadStart=System.nanoTime();reload=mc.reloadResourcePacks();}
    }
    // Photon clouds intersect the original 250-high timing scene. Also take an
    // unobscured lineup below the clouds after the last timing window.
    private static void lineup(Minecraft mc){
        var server=mc.getSingleplayerServer();
        UUID uuid=mc.player.getUUID();
        ready=-1;age=0;scene=4;
        server.execute(()->{
            try{
                for(var actor:actors)actor.teleportTo(actor.getX(),actor.getY()-110,actor.getZ());
                var player=server.getPlayerList().getPlayer(uuid);
                player.teleportTo(player.serverLevel(),0,140-player.getEyeHeight(),0,180,0);
                ready=4;
            }catch(Throwable t){failure=t.toString();}
        });
    }
    private static void inspect(Minecraft mc,int model){
        var server=mc.getSingleplayerServer();
        UUID uuid=mc.player.getUUID();
        ready=-1;age=0;scene=5+model;
        server.execute(()->{
            try {
                var actor=actors.get(25);
                if(model==0){
                    for(var other:actors)if(other!=actor)other.discard();
                    var player=server.getPlayerList().getPlayer(uuid);
                    player.teleportTo(player.serverLevel(),actor.getX(),actor.getY()+1.9-player.getEyeHeight(),actor.getZ()+4.8,180,0);
                }
                actor.setVariant(models[model]);
                ready=5+model;
            }catch(Throwable t){failure=t.toString();}
        });
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!ENABLED||done)return;
        var mc=Minecraft.getInstance();mc.options.pauseOnLostFocus=false;mc.noRender=false;
        try{
            if(failure!=null)throw new IllegalStateException(failure);
            if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null)return;
            if(++age>2400)throw new IllegalStateException("Timeout "+scene+" ready="+ready+" seen="+seen.size());
            if(mc.getOverlay()!=null)return;
            if(mc.screen!=null)mc.setScreen(null);
            if(scene>=4){
                int id=scene-5;
                if(ready!=scene||age<32)return;
                try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){
                    image.writeToFile(output.resolve(id<0?"lineup.png":models[id].id()+".png"));
                }
                if(id+1<models.length)inspect(mc,id+1);
                else{log("COMPLETE frames="+samples.size()+" errors="+errors);done=true;mc.stop();}
                return;
            }
            if(scene<0){
                output=mc.gameDirectory.toPath().toAbsolutePath().normalize();
                if(!Files.isRegularFile(output.resolve("captain-test-only")))throw new IllegalStateException("Isolated fixture required");
                mc.options.hideGui=true;mc.options.fov().set(60);mc.options.enableVsync().set(false);
                mc.options.renderDistance().set(4);mc.options.simulationDistance().set(5);
                mc.options.framerateLimit().set(260);mc.getWindow().updateVsync(false);
                mc.options.bobView().set(false);mc.options.setCameraType(CameraType.FIRST_PERSON);
                for(int i=0;i<48;i++)free.add(new Query());
                log("start ms="+(System.nanoTime()-begin)/1000000+" gpu="+GL11.glGetString(GL11.GL_RENDERER));
                advance(mc,0);
            }else if(scene==2 && reload.isDone()){
                reload.join();log("reloaded ms="+(System.nanoTime()-reloadStart)/1000000);advance(mc,3);
            }
        }catch(Throwable t){fail(mc,t);}
    }
    private static void fail(Minecraft mc,Throwable t){done=true;Destiny2Mod.LOGGER.error("[Captain50] FAIL",t);mc.stop();}
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void pre(RenderFrameEvent.Pre event){
        if(!ENABLED||done)return;
        if(scene>=4)return;
        poll();active=scene>=0&&scene!=2&&ready==Math.min(scene,1)&&age>15&&Minecraft.getInstance().getOverlay()==null;
        if(!active)return;
        seen.clear();entities=0;current=free.poll();
        if(current!=null)GL33.glQueryCounter(current.a,GL33.GL_TIMESTAMP);
        start=System.nanoTime();
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void post(RenderFrameEvent.Post event){
        if(!ENABLED||done||!active)return;
        active=false;var mc=Minecraft.getInstance();
        try{
            var row=new Sample();row.renderNs=System.nanoTime()-start;row.entityNs=entities;
            if(current!=null){GL33.glQueryCounter(current.b,GL33.GL_TIMESTAMP);current.sample=row;pending.add(current);}
            if(GL11.glGetError()!=GL11.GL_NO_ERROR)errors++;
            if(seen.size()!=50){if(warm>0)warm=0;return;}
            row.scene=scene;row.count=seen.size();row.frameNs=start-prior;prior=start;
            warm++;
            if(warm==10){
                boolean iris=MeshShaders.isIrisShaderPackInUse();log("scene="+scene+" seen=50 iris="+iris+" errors="+errors);
                if(iris!=Boolean.getBoolean("test.photon"))throw new IllegalStateException("Shader pack selection");
            }
            if(warm==100){
                try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(output.resolve("scene-"+scene+".png"));}
            }
            if(warm>150&&warm<=750)samples.add(row);
            if(warm==800){
                if(scene<2)advance(mc,scene+1);
                else{
                    poll();for(var q:free)q.close();for(var q:pending)q.close();
                    Files.writeString(output.resolve("timing.json"),new GsonBuilder().create().toJson(samples));
                    pending.clear();free.clear();lineup(mc);
                }
            }
        }catch(Throwable t){fail(mc,t);}
    }
}
