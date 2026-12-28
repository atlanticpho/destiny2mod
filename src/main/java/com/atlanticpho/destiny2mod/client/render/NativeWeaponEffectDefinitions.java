package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.resource.manager.ResourceNumbers;

import com.atlanticpho.destiny2mod.client.NativeResourceIndex;
import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.google.gson.Gson;
import java.io.Reader;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;

/** CPU definitions used by the actual weapon socket capture. One resource
 * generation owns discovery, complete validation and publication for both
 * readers; shader registration and capture never reopen their JSON resources. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
public final class NativeWeaponEffectDefinitions extends SimplePreparableReloadListener<NativeWeaponEffectDefinitions.Prepared> {
    private static final String DIRECTORY="native/",WORLD="_world_effects.json",PERK="_perk_particles.json",BEAM="_beam_effects.json";
    private static final Gson GSON=ResourceNumbers.arrays(new com.google.gson.GsonBuilder()).create();
    // World smoke tracks and casing vertices contain no pack lookups or GL
    // objects. Keep layer identity separate per gun, even for identical files.
    private record Published(Prepared definitions,long generation){}
    private static volatile Published current=new Published(new Prepared(Map.of(),Map.of(),Map.of(),Map.of(),0),0);

    /** Source DTOs are separate from shots and sockets. Preparing beam uniform
     * plans does not resolve a sampler, allocate a GL ID or evaluate a frame. */
    static final class Prepared {
        private final Map<ResourceLocation,NativeWeaponEffects.Profile> worlds;
        private final Map<ResourceLocation,NativeBeamEffects.Profile> beams;
        private final Map<ResourceLocation,NativePerkParticles.Profile> perks;
        private final Map<ResourceLocation,String> rejected;
        private final long prepareNanos;
        private Prepared(Map<ResourceLocation,NativeWeaponEffects.Profile> worlds,
                         Map<ResourceLocation,NativeBeamEffects.Profile> beams,
                         Map<ResourceLocation,NativePerkParticles.Profile> perks,Map<ResourceLocation,String> rejected,long prepareNanos){
            this.perks=Map.copyOf(perks);
            this.worlds=Map.copyOf(worlds);this.beams=Map.copyOf(beams);
            this.rejected=Map.copyOf(rejected);this.prepareNanos=prepareNanos;
        }
    }
    @SubscribeEvent public static void register(RegisterClientReloadListenersEvent event){
        event.registerReloadListener(new NativeWeaponEffectDefinitions());
        event.registerReloadListener(new WeaponArt());
    }
    public static void releaseAreaMeshes(){
        for(var profile:current.definitions.perks.values())if(profile.area!=null)profile.area.close();
    }
    static NativePerkParticles.Profile perk(ResourceLocation id){return id==null?null:current.definitions.perks.get(id);}
    static long generation(){return current.generation;}
    static NativeWeaponEffects.Profile world(ResourceLocation id){return id==null?null:current.definitions.worlds.get(id);}
    static NativeBeamEffects.Profile beam(ResourceLocation id){return id==null?null:current.definitions.beams.get(id);}
    static NativeBeamEffects.Profile readBeam(Reader reader,ResourceManager manager,ResourceLocation id){
        var p=GSON.fromJson(reader,NativeBeamEffects.Profile.class);
        if(p.field_model!=null){
            p.fieldLayer=p.field_model.prepare(manager);
        }
        for(var l:p.layers){
            var maps=l.expression_variants==null?List.of(l.expressions):Arrays.asList(l.expression_variants);
            l.samplers=new NativeMipTexture.Sampler[l.textures==null?1:l.textures.length];
            for(int i=0;i<l.samplers.length;i++)
                l.samplers[i]=NativeMuzzleFlash.sourceSampler(i==0?l.texture:l.textures[i]);
            if(p.field_mask_particle!=null&&p.field_mask_particle.equals(l.particle)&&"first_person".equals(l.perspective)){
                p.fieldMask=l.samplers[1];
                p.fieldLayer=new NativePerkParticles.Layer();
                p.fieldLayer.samplers=new NativeMipTexture.Sampler[]{p.fieldMask};
            }
            // Runtime input maps and uniform outputs remain private per variant.
            l.uniformPlans=new NativeBeamUniforms[maps.size()];
            for(int variant=0;variant<maps.size();variant++)l.uniformPlans[variant]=new NativeBeamUniforms(maps.get(variant));
        }
        return p;
    }
    @Override protected Prepared prepare(ResourceManager resources,ProfilerFiller profiler){
        long started=System.nanoTime();
        var curves=new EffectCurveReader(resources,"world");
        var worlds=new LinkedHashMap<ResourceLocation,NativeWeaponEffects.Profile>();
        var perks=new LinkedHashMap<ResourceLocation,NativePerkParticles.Profile>();
        // Reload-local deduplication of shared authored chains. No global pack references.
        var perkBlocks=new java.util.HashMap<ResourceLocation,BlockTexture>();
        var beams=new LinkedHashMap<ResourceLocation,NativeBeamEffects.Profile>();
        var rejected=new LinkedHashMap<ResourceLocation,String>();
        // Pack priority is resolved before parsing. An invalid optional top
        // resource remains absent, with the original exception/log boundary.
        for(var entry:NativeResourceIndex.json(resources,id->id.getPath().endsWith(PERK)||id.getPath().endsWith(WORLD)||id.getPath().endsWith(BEAM)).entrySet()){
            var source=entry.getKey();String path=source.getPath();boolean beam=path.endsWith(BEAM);
            String suffix=beam?BEAM:path.endsWith(PERK)?PERK:WORLD;
            ResourceLocation id=source;
            try{
                id=ResourceLocation.fromNamespaceAndPath(source.getNamespace(),path.substring(DIRECTORY.length(),path.length()-suffix.length()));
                if(PERK.equals(suffix)){
                    try(var reader=entry.getValue().openAsReader()){
                        var p=GSON.fromJson(reader,NativePerkParticles.Profile.class);
                        p.prepare(resources,perkBlocks);
                        perks.put(id,p);
                        if(p.summon){
                            var descriptor=id.withPath(DIRECTORY+id.getPath()+"_actor.json");
                            var resource=resources.getResource(descriptor);
                            if(resource.isPresent())try(var actorReader=resource.get().openAsReader()){
                                var actor=GSON.fromJson(actorReader,PerkActor.class);
                                actor.prepare(resources);
                                p.actor=actor;
                            }catch(Exception failure){
                                rejected.put(descriptor,failure.toString());
                                Destiny2Mod.LOGGER.warn("Invalid actor {}",descriptor,failure);
                            }
                        }
                    }
                }else if(beam){
                    NativeBeamEffects.Profile profile;
                    try(var reader=entry.getValue().openAsReader()){profile=readBeam(reader,resources,id);}
                    beams.put(id,profile);
                }else{
                    var profile=curves.read(source,entry.getValue(),NativeWeaponEffects.Profile.class);
                    worlds.put(id,profile);
                }
            }catch(Exception error){
                rejected.put(source,error.toString());
                Destiny2Mod.LOGGER.warn(beam?"Invalid original beam {}":"Invalid source world effects {}",id,error);
            }
        }
        return new Prepared(worlds,beams,perks,rejected,System.nanoTime()-started);
    }
    @Override protected void apply(Prepared prepared,ResourceManager resources,ProfilerFiller profiler){
        releaseAreaMeshes();
        current=new Published(prepared,current.generation+1);
        Destiny2Mod.LOGGER.info("[NativeWeaponEffectDefinitions] world={}, beam={}, rejected_optional={}, prepare_ms={}, perk_profiles={}",
            prepared.worlds.size(),prepared.beams.size(),prepared.rejected.size(),prepared.prepareNanos*1e-6,prepared.perks.size());
    }
}
