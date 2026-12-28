package com.atlanticpho.destiny2mod.client.ghost;

import com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips;
import com.atlanticpho.destiny2mod.client.mobility.EmoteClient;
import com.atlanticpho.destiny2mod.ghost.GhostEntity;
import com.google.gson.Gson;
import java.util.Map;
import java.util.HashMap;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.player.Player;

/** Source third-person Ghost arm clips. MC locomotion and transition weights are adapters. */
public final class GhostThirdPerson extends SimplePreparableReloadListener<Map<String,GhostNativeAssets.Clip>> {
    private static Map<String,GhostNativeAssets.Clip> sockets=Map.of();
    private static final Map<UUID,GhostEntity> owners=new HashMap<>();
    private static net.minecraft.client.multiplayer.ClientLevel indexedLevel;
    private static long indexedTick=Long.MIN_VALUE;
    public static void clear(){owners.clear();indexedLevel=null;indexedTick=Long.MIN_VALUE;}
    private static final class FileData { Map<String,GhostNativeAssets.Clip> clips; }
    public record Held(GhostEntity ghost,String role,float ticks,float weight) {}

    public static Held held(Player player,float partial) {
        var mc=Minecraft.getInstance();
        if(mc.level==null||player.level()!=mc.level||!player.isAlive()||player.isSpectator()
                ||player.isInvisible()||player.isPassenger()||player.isSleeping()
                ||player.isFallFlying()||player.isSwimming()||player==mc.player&&mc.options.getCameraType().isFirstPerson())return null;
        // Skin, armor, sockets and held items query the same pose repeatedly.
        // Index projections once per world tick, rather than scanning all drops
        // and entities for every model part and every rendered player.
        if(indexedLevel!=mc.level||indexedTick!=mc.level.getGameTime()){
            owners.clear();indexedLevel=mc.level;indexedTick=mc.level.getGameTime();
            for(var entity:com.atlanticpho.destiny2mod.client.RenderSubjects.of(mc.level).ghosts())if(entity instanceof GhostEntity candidate
                    &&!candidate.rescue()&&candidate.ownerId()!=null&&!candidate.isRemoved())owners.put(candidate.ownerId(),candidate);
        }
        var ghost=owners.get(player.getUUID());
        if(ghost==null||ghost.isRemoved()||sockets.isEmpty())return null;
        float age=(float)(player.level().getGameTime()-ghost.transitionStarted()+partial);
        if(age<0)return null;
        if(ghost.phase()==GhostEntity.IDLE){
            float entry=sockets.get("ready").duration*20;
            boolean entering=age<entry;
            return new Held(ghost,entering?"ready":"ghost_idle",entering?age:(age-entry)%(sockets.get("ghost_idle").duration*20),Math.min(1,age/2));
        }
        if(ghost.previousPhase()!=GhostEntity.IDLE)return null;
        float exitAge=ghost.phase()==GhostEntity.RECALLING?age:(float)(player.level().getGameTime()-ghost.phaseStarted()+partial);
        float length=sockets.get("ghost_exit").duration*20;
        return exitAge<0||exitAge>=length?null:new Held(ghost,"ghost_exit",exitAge,Math.min(1,(length-exitAge)/2));
    }
    public static EmoteClient.Sample sample(Player player,float partial) {
        return sample(held(player,partial));
    }
    static EmoteClient.Sample sample(Held held){
        if(held==null)return null;
        var clip=GuardianMotionClips.get("ghost/"+held.role());
        return clip==null?null:new EmoteClient.Sample(clip,held.ticks(),held.weight());
    }
    public static boolean ownsProjection(GhostEntity ghost,float partial) {
        var owner=ghost.ownerId()==null?null:ghost.level().getPlayerByUUID(ghost.ownerId());
        if(owner==null||EmoteClient.sample(owner,partial)!=null)return false;
        var held=held(owner,partial);
        return held!=null&&held.ghost()==ghost&&GuardianMotionClips.get("ghost/"+held.role())!=null;
    }
    public static GhostNativeAssets.Pose attachment(Held held) {
        return sockets.get(held.role()).sample(held.ticks()/20,false);
    }
    @Override protected Map<String,GhostNativeAssets.Clip> prepare(ResourceManager manager,ProfilerFiller profiler) {
        try(var reader=manager.getResourceOrThrow(ResourceLocation.parse("destiny2mod:animations/ghost/third_person.json")).openAsReader()){
            var file=new Gson().fromJson(reader,FileData.class);
            return file.clips;
        }catch(Exception e){throw new IllegalStateException("Could not load source third-person Ghost attachment",e);}
    }
    @Override protected void apply(Map<String,GhostNativeAssets.Clip> value,ResourceManager manager,ProfilerFiller profiler){sockets=value;clear();}
}
