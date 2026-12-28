package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;

/** A validated media binding belongs to a resource version. Only the equipped
 * loadout and actual playing sessions keep decoded samples strongly reachable. */
final class SkillAudioMedia {
    private static final Set<SkillAudioMedia> published=Collections.newSetFromMap(new WeakHashMap<>());
    private static volatile Set<Long> equipped=Set.of();
    private final ResourceLocation id;
    private final Resource file;
    private final Set<Long> owners=new HashSet<>();
    private volatile boolean wanted;
    private CompletableFuture<PreparedAudioClip> pinned;
    private WeakReference<CompletableFuture<PreparedAudioClip>> shared;

    SkillAudioMedia(ResourceProvider resources,ResourceLocation id)throws IOException{
        this.id=id;
        file=resources.getResourceOrThrow(id);
    }
    SkillAudioMedia rebind(ResourceProvider resources)throws IOException{
        var next=new SkillAudioMedia(resources,id);
        next.owners.addAll(owners);
        return next;
    }
    private boolean selected(){
        for(Long key:owners)if(equipped.contains(key))return true;
        return false;
    }
    // Called on the reload worker before publication. A real pack override
    // is revalidated even if its resource location did not change.
    static void prepareSelected(Collection<SkillAudioMedia> media)throws IOException{
        var decoder=new PreparedAudioClip.Decoder();
        for(var source:media)if(source.selected()){
            var clip=decoder.prepare(source.provider(),source.id);
            source.pinned=CompletableFuture.completedFuture(clip);
            source.shared=new WeakReference<>(source.pinned);
        }
    }
    private ResourceProvider provider(){return key->key.equals(id)?Optional.of(file):Optional.empty();}

    // Publication, equipment changes and disconnect run on the client thread.
    // A queued warmup rechecks the owner so a rapid switch skips stale work.
    static void publish(Collection<SkillAudioMedia> media){
        var queue=new ArrayList<SkillAudioMedia>();
        for(var item:media)if(published.add(item)&&item.select())queue.add(item);
        warm(queue);
    }
    static void retire(Collection<SkillAudioMedia> media){
        for(var item:media)if(published.remove(item)){
            synchronized(item){item.wanted=false;item.pinned=null;}
        }
    }
    static void equip(Set<Long> hashes){
        if(equipped.equals(hashes))return;
        equipped=Set.copyOf(hashes);
        var queue=new ArrayList<SkillAudioMedia>();
        for(var source:published)if(source.select())queue.add(source);
        warm(queue);
    }
    private synchronized boolean select(){
        wanted=selected();
        if(!wanted)pinned=null;
        return wanted&&pinned==null;
    }
    private static void warm(List<SkillAudioMedia> queue){
        if(queue.isEmpty())return;
        Util.nonCriticalIoPool().execute(()->{
            var decoder=new PreparedAudioClip.Decoder();
            for(var source:queue)if(source.wanted)source.load(decoder);
        });
    }

    // Only creation of the future is synchronized. No resource I/O, decoding
    // or waiting occurs under the monitor or on the game/audio thread.
    private CompletableFuture<PreparedAudioClip> load(PreparedAudioClip.Decoder worker){
        CompletableFuture<PreparedAudioClip> result;
        synchronized(this){
            if(worker!=null&&!wanted)return null;
            if(pinned!=null)return pinned;
            result=shared==null?null:shared.get();
            if(result!=null&&!result.isCompletedExceptionally()){
                if(wanted)pinned=result;
                return result;
            }
            result=new CompletableFuture<>();
            shared=new WeakReference<>(result);
            if(wanted)pinned=result;
        }
        final var target=result;
        if(worker==null)Util.nonCriticalIoPool().execute(()->decode(new PreparedAudioClip.Decoder(),target));
        else decode(worker,target);
        return target;
    }
    private void decode(PreparedAudioClip.Decoder decoder,CompletableFuture<PreparedAudioClip> target){
        try{
            target.complete(decoder.prepare(provider(),id));
        }catch(IOException|RuntimeException error){
            synchronized(this){if(pinned==target)pinned=null;}
            target.completeExceptionally(error);
            com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.error("Cannot prepare sound {}",id,error);
        }
    }

    static CompletableFuture<Map<String,PreparedAudioClip>> acquire(Map<String,SkillAudioMedia> media,JsonObject nodes,String root){
        var node=nodes.getAsJsonObject(root);
        if("CAkSound".equals(node.get("kind").getAsString())){
            var leaf=node.get("media").getAsString();
            return media.get(leaf).load(null).thenApply(clip->Map.of(leaf,clip));
        }
        var leaves=new HashSet<String>();
        collect(nodes,root,leaves,new HashSet<>());
        return acquire(media,leaves);
    }
    // A continuing cursor can choose any of these descendants on the audio thread.
    private static void collect(JsonObject nodes,String id,Set<String> leaves,Set<String> visited){
        if(!visited.add(id))return;
        var node=nodes.getAsJsonObject(id);
        switch(node.get("kind").getAsString()){
            case "CAkSound" -> {if(!node.get("silence").getAsBoolean())leaves.add(node.get("media").getAsString());}
            case "CAkRanSeqCntr" -> {
                for(var c:node.getAsJsonArray("choices"))collect(nodes,c.getAsJsonObject().get("node").getAsString(),leaves,visited);
            }
            case "CAkSwitchCntr" -> {
                for(var branch:node.getAsJsonObject("switches").entrySet())
                    for(var c:branch.getValue().getAsJsonArray())collect(nodes,c.getAsString(),leaves,visited);
            }
        }
    }
    static CompletableFuture<Map<String,PreparedAudioClip>> acquire(Map<String,SkillAudioMedia> media,Collection<String> leaves){
        var requested=new HashMap<String,CompletableFuture<PreparedAudioClip>>();
        java.util.function.Function<String,CompletableFuture<PreparedAudioClip>> load=key->
                Objects.requireNonNull(media.get(key),"Unbound media").load(null);
        for(String leaf:leaves)requested.computeIfAbsent(leaf,load);
        return CompletableFuture.allOf(requested.values().toArray(CompletableFuture[]::new)).thenApply(ready->{
            var clips=new HashMap<String,PreparedAudioClip>();
            requested.forEach((key,future)->clips.put(key,future.getNow(null)));
            return Map.copyOf(clips);
        });
    }
    void bind(long inventory){if(inventory>0)owners.add(inventory);}
    private static void identities(JsonObject source,Set<Long> out){
        if(source.has("inventory_hash"))out.add(source.get("inventory_hash").getAsLong());
        if(source.has("inventory_hashes"))for(var item:source.getAsJsonArray("inventory_hashes"))out.add(item.getAsLong());
        out.remove(0L);
    }

    static void index(JsonObject bank,Map<String,SkillAudioMedia> clips){
        Set<Long> all=new HashSet<>();
        if(bank.has("item"))all.add(bank.get("item").getAsLong());
        identities(bank,all);
        var works=new HashMap<String,Set<Long>>();
        if(bank.has("works"))for(var row:bank.getAsJsonArray("works")){
            var work=row.getAsJsonObject();
            var ids=new HashSet<Long>();
            identities(work,ids);
            if(ids.isEmpty()&&work.has("sequence"))legacyOwner(work.get("sequence").getAsString(),ids);
            works.computeIfAbsent(work.get("sound").getAsString(),k->new HashSet<>()).addAll(ids);
        }
        if(!bank.has("sound_definitions"))return;
        for(var value:bank.getAsJsonArray("sound_definitions")){
            var definition=value.getAsJsonObject();
            var owners=works.getOrDefault(definition.get("sound").getAsString(),Set.of());
            for(var e:definition.getAsJsonObject("nodes").entrySet()){
                var node=e.getValue().getAsJsonObject();
                if(!node.has("media")||node.get("media").isJsonNull()||node.has("silence")&&node.get("silence").getAsBoolean())continue;
                var clip=clips.get(node.get("media").getAsString());
                if(clip!=null)clip.owners.addAll(owners.isEmpty()?all:owners);
            }
        }
    }

    // Older Work6 exports identify the actor by sequence, not inventory.
    // These are the same actor bindings used by their presentation drivers.
    private static void legacyOwner(String sequence,Set<Long> ids){
        switch(sequence){
            case "80C348B1","80C35CE3","80C35D14"->ids.add(com.atlanticpho.destiny2mod.ability.NativeWarlockSuperMovement.DAYBREAK);
            case "80C34BDE","80C34B0F"->ids.add(com.atlanticpho.destiny2mod.network.SongOfFlameFxPacket.INVENTORY);
            case "80D824B7"->ids.add(com.atlanticpho.destiny2mod.network.SolarWarlockMeleeLifecyclePacket.CELESTIAL);
            case "80C3D634","80C3D65A","80C3D668"->ids.add(com.atlanticpho.destiny2mod.ability.NativeSolarSuperMovement.HAMMER_OF_SOL);
            case "80C3B374","80C3B4A2","80C3B408","80C3B4A1","80C3B40E","80C3B41E"->ids.add(com.atlanticpho.destiny2mod.ability.NativeSolarSuperMovement.BURNING_MAUL);
        }
    }
}
