package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.gui.*;
import com.atlanticpho.destiny2mod.client.render.NativeSolarMcRenderer;
import com.google.gson.*;
import java.lang.ref.WeakReference;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/** Sequential test-only handoff: weapons, real menus, world lifetime, resource
 * reload, real weapon effects, then the paid Arc batch. One frozen main JAR. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class ResourceLifecycleClientSmoke {
    private static final String PROPERTY="destiny2mod.resourceLifecycle";
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    private static final List<Map<String,Object>> stages=new ArrayList<>();
    private static final Map<String,Boolean> checks=new LinkedHashMap<>();
    private static final List<Double> frameMs=new ArrayList<>();
    private static int phase,age,total;
    private static long lastFrame;
    private static boolean done;
    private static Map<String,Object> initial,beforeWorld,beforeReload;
    private static WeakReference<Object> oldWorld;
    private static CompletableFuture<Void> reload;

    private static Path output;
    private static Map<String,com.atlanticpho.destiny2mod.client.bedrock.BedrockModel.SourceGeometry> initialGunMeshes;
    private static Map<String,com.atlanticpho.destiny2mod.client.bedrock.BedrockModel.SourceGeometry> gunMeshes(){
        var result=new LinkedHashMap<String,com.atlanticpho.destiny2mod.client.bedrock.BedrockModel.SourceGeometry>();
        var index=com.atlanticpho.destiny2mod.client.resource.ClientIndexManager.getAllGuns();
        for(var gun:index){
            var display=gun.getValue().getDefaultDisplay();
            var model=display.getGunModel();
            for(var part:model.sourceGeometry())result.put(gun.getKey()+"/main/"+part.bone(),part);
            var lod=display.getLodModel();
            if(lod!=null)for(var part:lod.getLeft().sourceGeometry())result.put(gun.getKey()+"/lod/"+part.bone(),part);
        }
        return result;
    }
    private static void compareGunGeometry(String stage,boolean sameGeneration){
        var current=gunMeshes();
        boolean sameKeys=!current.isEmpty() && current.keySet().equals(initialGunMeshes.keySet());
        long shared=current.entrySet().stream().filter(e->{
            var before=initialGunMeshes.get(e.getKey());
            return before!=null && before.vertices()==e.getValue().vertices() && before.indices()==e.getValue().indices();
        }).count();
        stages.add(Map.of("label","gun_polygon_"+stage,"mesh_pairs",current.size(),"same_geometry_pairs",shared));
        checks.put("gun polygon buffers "+stage,sameKeys && shared==(sameGeneration?current.size():0));
    }
    private static Map<String,Integer> enemyReads;
    private static int walkerReads;
    private static final List<UUID> enemyIds=new ArrayList<>();
    private static volatile boolean enemiesSpawned,enemiesRemoved;
    private static volatile Throwable enemyFailure;
    private static boolean active(){return Boolean.getBoolean(PROPERTY)&&!done;}
    private static Path output(){
        if(output==null)output=Path.of(System.getProperty(PROPERTY+".output")).toAbsolutePath().normalize();
        return output;
    }
    private static void record(String label){
        var row=new LinkedHashMap<String,Object>();row.put("label",label);row.put("time",Instant.now().toString());
        row.put("resources",NativeSolarMcRenderer.resourceSnapshot());
        var mc=Minecraft.getInstance();row.put("screen",mc.screen==null?"none":mc.screen.getClass().getSimpleName());
        if(!frameMs.isEmpty()){
            var sorted=frameMs.stream().sorted().toList();
            row.put("frames",sorted.size());row.put("frame_ms_median",sorted.get(sorted.size()/2));
            row.put("frame_ms_p95",sorted.get(Math.min(sorted.size()-1,(int)(sorted.size()*.95))));
            row.put("frame_ms_max",sorted.getLast());frameMs.clear();
        }
        stages.add(row);
        if(phase>=1&&phase<=4||phase==10){
            try{
                Files.createDirectories(output());
                try(var image=net.minecraft.client.Screenshot.takeScreenshot(mc.getMainRenderTarget())){
                    var path=output().resolve(label+".png");image.writeToFile(path);row.put("screenshot",path.toString());
                }
            }catch(java.io.IOException error){throw new java.io.UncheckedIOException(error);}
        }
    }
    private static long number(Map<String,Object> row,String key){return ((Number)row.getOrDefault(key,0L)).longValue();}
    private static void compareStatic(Map<String,Object> before,Map<String,Object> after,String label){
        checks.put(label+": same resource generation",Objects.equals(before.get("generation"),after.get("generation")));
        for(String key:List.of("source_programs","source_textures","source_model_buffers","source_payload_reads","source_payload_bytes","source_audio")){
            if(before.containsKey(key)&&after.containsKey(key))checks.put(label+": stable "+key,Objects.equals(before.get(key),after.get(key)));
        }
    }
    private static void next(int value){phase=value;age=0;lastFrame=0;frameMs.clear();}
    @SubscribeEvent public static void frame(RenderFrameEvent.Pre event){
        if(!active())return;
        long now=System.nanoTime();if(lastFrame!=0&&phase>=1&&phase<=4)frameMs.add((now-lastFrame)/1_000_000d);lastFrame=now;
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!active())return;
        var mc=Minecraft.getInstance();
        try{
            if(++total>18000)throw new IllegalStateException("Resource lifecycle batch timeout phase="+phase);
            if(enemyFailure!=null)throw new IllegalStateException("Enemy lifecycle fixture failed",enemyFailure);
            if(phase==0){
                if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null||mc.getOverlay()!=null)return;
                if(Boolean.getBoolean(PROPERTY+".standalone")){
                    if(++age<60)return;
                }else{
                    var receipt=Path.of(System.getProperty("destiny2mod.weaponFirstUse.output")).resolve("weapon-first-use.json");
                    if(!Files.isRegularFile(receipt))return;
                    var weapon=JsonParser.parseString(Files.readString(receipt)).getAsJsonObject();
                    if(!weapon.get("complete").getAsBoolean())return;
                    checks.put("weapon capture completed",weapon.get("passed").getAsBoolean());
                    System.setProperty("destiny2mod.weaponFirstUse","false");
                }
                initialGunMeshes=gunMeshes();
                initial=NativeSolarMcRenderer.resourceSnapshot();record(Boolean.getBoolean(PROPERTY+".standalone")?"world_ready":"weapons_complete");
                mc.setScreen(new GuardianSkillScreen());next(1);return;
            }
            if(phase==6){
                if(mc.level!=null||mc.getSingleplayerServer()!=null)return;
                record("world_closed");
                checks.put("world session released",!Boolean.TRUE.equals(NativeSolarMcRenderer.resourceSnapshot().get("world_session")));
                mc.createWorldOpenFlows().openWorld(System.getProperty("destiny2mod.weaponFirstUse.world"),()->finish(new IllegalStateException("Could not reopen lifecycle fixture")));
                next(7);return;
            }
            if(mc.player==null||mc.level==null||mc.getOverlay()!=null)return;
            if(phase==7){
                if(++age<60)return;
                var after=NativeSolarMcRenderer.resourceSnapshot();record("world_reopened");
                compareStatic(beforeWorld,after,"world transition");
                compareGunGeometry("reopened",true);
                checks.put("world transition: fresh session",!Objects.equals(beforeWorld.get("world_session_identity"),after.get("world_session_identity")));
                System.gc();next(8);return;
            }
            if(phase==8){
                if(++age<40)return;
                checks.put("old client world collected",oldWorld.get()==null);
                beforeReload=NativeSolarMcRenderer.resourceSnapshot();record("before_resource_reload");
                reload=mc.reloadResourcePacks();next(9);return;
            }
            if(phase==9){
                if(!reload.isDone())return;reload.join();
                if(++age<40)return;
                var after=NativeSolarMcRenderer.resourceSnapshot();record("resource_reloaded");
                compareGunGeometry("reloaded",false);initialGunMeshes=null;
                checks.put("resource reload replaced generation",number(after,"generation")>number(beforeReload,"generation"));
                checks.put("resource reload rebuilt world session",Boolean.TRUE.equals(after.get("world_session")));
                mc.setScreen(new GuardianSkillScreen());next(10);return;
            }
            if(phase==10){
                if(++age<30)return;record("skill_menu_after_reload");mc.setScreen(null);
                finish(null);
                if(Boolean.getBoolean(PROPERTY+".standalone"))mc.stop();
                else System.setProperty("destiny2mod.resourceEffects","true");
                return;
            }
            if(phase==11){
                if(!enemiesSpawned||++age<60)return;
                record("first_enemy_spawn_and_render");
                checks.put("Fallen common resources reused on first spawn",enemyReads.equals(com.atlanticpho.destiny2mod.enemy.fallen.FallenAssets.sourceReads()));
                checks.put("Walker common geometry reused on first spawn",walkerReads==com.atlanticpho.destiny2mod.enemy.walker.geometry.WalkerPoseSampler.defaultSourceReads());
                var server=mc.getSingleplayerServer();server.execute(()->{
                    try{for(var world:server.getAllLevels())for(var id:enemyIds){var entity=world.getEntity(id);if(entity!=null)entity.discard();}enemyIds.clear();enemiesRemoved=true;}
                    catch(Throwable error){enemyFailure=error;}
                });next(12);return;
            }
            if(phase==12){
                if(!enemiesRemoved)return;
                beforeWorld=NativeSolarMcRenderer.resourceSnapshot();record("before_world_close");
                oldWorld=new WeakReference<>(mc.level);
                next(6);
                mc.level.disconnect();
                mc.disconnect(new TitleScreen());
                return;
            }
            if(++age<30)return;
            switch(phase){
                case 1->{record("skill_menu");mc.setScreen(new ArmorOverviewScreen());next(2);}
                case 2->{record("equipment_menu");mc.setScreen(new GuardianInventoryScreen(new GuardianMenuSession(null)));next(3);}
                case 3->{record("inventory_menu");mc.setScreen(new GuardianRecordsScreen(new GuardianMenuSession(null),2));next(4);}
                case 4->{record("records_menu");mc.setScreen(null);next(5);}
                case 5->{
                    compareStatic(initial,NativeSolarMcRenderer.resourceSnapshot(),"menus");
                    enemyReads=com.atlanticpho.destiny2mod.enemy.fallen.FallenAssets.sourceReads();
                    walkerReads=com.atlanticpho.destiny2mod.enemy.walker.geometry.WalkerPoseSampler.defaultSourceReads();
                    var server=mc.getSingleplayerServer();var ownerId=mc.player.getUUID();server.execute(()->{
                        try{
                            var owner=Objects.requireNonNull(server.getPlayerList().getPlayer(ownerId));var world=owner.serverLevel();
                            var types=new ArrayList<net.minecraft.world.entity.EntityType<?>>();
                            types.add(com.atlanticpho.destiny2mod.enemy.EnemyEntities.FALLEN_WALKER.get());
                            com.atlanticpho.destiny2mod.enemy.fallen.FallenRegistry.SPECIES.values().forEach(type->types.add(type.get()));
                            int index=0;for(var type:types){
                                var entity=Objects.requireNonNull(type.create(world));
                                entity.moveTo(owner.getX()+(index-2)*3,owner.getY()+1,owner.getZ()+10,180,0);
                                entity.setNoGravity(true);entity.setSilent(true);entity.addTag("d2_resource_lifecycle_fixture");
                                if(entity instanceof net.minecraft.world.entity.Mob mob)mob.setNoAi(true);
                                world.addFreshEntity(entity);enemyIds.add(entity.getUUID());index++;
                            }
                            enemiesSpawned=true;
                        }catch(Throwable error){enemyFailure=error;}
                    });next(11);
                }
                default->throw new IllegalStateException("Unknown lifecycle phase "+phase);
            }
        }catch(Throwable error){finish(error);mc.stop();}
    }
    private static void finish(Throwable error){
        if(done)return;done=true;
        try{
            Files.createDirectories(output());var result=new LinkedHashMap<String,Object>();
            result.put("candidate_sha256",System.getProperty("destiny2mod.guardianFeedbackCandidate"));
            result.put("plan_sha256",System.getProperty(PROPERTY+".planSha256"));
            result.put("complete",error==null);result.put("passed",error==null&&checks.values().stream().allMatch(Boolean::booleanValue));
            result.put("checks",checks);result.put("stages",stages);result.put("error",error==null?null:error.toString());
            result.put("visual_acceptance",false);result.put("effects_handoff_requested",error==null&&!Boolean.getBoolean(PROPERTY+".standalone"));
            Files.writeString(output().resolve("resource-lifecycle.json"),JSON.toJson(result));
        }catch(Exception write){Destiny2Mod.LOGGER.error("Could not save resource lifecycle receipt",write);}
    }
    private ResourceLifecycleClientSmoke(){}
}
