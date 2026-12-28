package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.NativeResourceIndex;
import com.google.gson.JsonParser;
import java.util.List;
import java.util.LinkedHashMap;
import net.minecraft.server.packs.resources.Resource;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

/** Source Work6 audio metadata is shared by all casts in a resource generation.
 * Media bindings are versioned. PCM is held by loadout and playback owners. */
public final class NativeSourceAudioResources extends SimplePreparableReloadListener<NativeSourceAudioResources.Prepared> {
    public static final NativeSourceAudioResources INSTANCE=new NativeSourceAudioResources();
    private record Input(ResourceLocation id,boolean installed) {}
    private volatile Banks installed;
    record Prepared(Banks banks,int sourceOpens,NativeArcGrenadePhases.Definitions grenadePhases) {}
    record Banks(List<Input> inputs, Map<ResourceLocation,Map<String,ResourceLocation>> bindings,
                 Map<Long,NativeVoidGrenadeAudio.Work> voidGrenades,Map<ResourceLocation,NativeSolarMcAudioPlayback.Profile> playback,
                    Map<Long,NativeSolarGrenadeAudio.Source> grenades,
                    Map<Integer,NativeSolarSuperSustain.Source> sustain,NativeTitanSuperAudio.Prepared titan,Map<Long,NativeSolarWork6.Definition> warlock,Map<NativeArcSkillAudio.ScheduleKey,NativeArcSkillAudio.Schedule> arcMelee,NativeStormtranceDischargeAudio.Source stormDischarge) {
        Banks {
            inputs=List.copyOf(inputs);
            bindings=Map.copyOf(bindings);
            playback=Map.copyOf(playback);
            grenades=Map.copyOf(grenades);
            warlock=Map.copyOf(warlock);
        }
    }
    private static long generation,sourceOpens;
    public static Map<String,Object> diagnostics(){return Map.of("generation",generation,"source_opens",sourceOpens,
            "ogg_decodes",PreparedAudioClip.decodes(),"ogg_reused",PreparedAudioClip.reused());}

    @Override protected Prepared prepare(ResourceManager manager,ProfilerFiller profiler){
        var files=new LinkedHashMap<ResourceLocation,Resource>();
        files.putAll(manager.listResources("solar",NativeResourceIndex::audio));
        files.putAll(NativeResourceIndex.skillAudio(manager));
        var previous=installed;

        var clips=new HashMap<ResourceLocation,SkillAudioMedia>();
        try{
            boolean reuse=previous!=null&&sameInputs(files,previous.inputs());
            var banks=reuse?refreshMedia(manager,previous,clips)
                    :decode(manager,files,clips);
            com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.debug(
                    "[AudioBanks] files={} metadataReused={} clips={}",
                    files.size(),reuse,clips.size());
            if(!reuse)NativeArcSkillAudio.preparePlayback(banks.arcMelee());
            SkillAudioMedia.prepareSelected(clips.values());
            // Phase files have their own dependencies and never inherit a bank hit.
            return new Prepared(banks,reuse?0:files.size(),NativeArcGrenadePhases.prepare(manager));
        }catch(IOException error){throw new IllegalStateException("Source audio preparation failed",error);}
    }

    public static void equipmentChanged(){
        var loadout=com.atlanticpho.destiny2mod.client.GuardianSkillClient.elementalLoadout;
        var slots=com.atlanticpho.destiny2mod.client.GuardianSkillClient.loadout;
        if(loadout==null||slots==null){SkillAudioMedia.equip(java.util.Set.of());return;}
        var hashes=new java.util.HashSet<Long>(loadout.aspects());
        hashes.addAll(loadout.fragments());
        int[] selected={slots.superType(),slots.classAbility(),slots.jump(),slots.melee(),slots.grenade()};
        for(int slot=0;slot<selected.length;slot++){
            var choice=com.atlanticpho.destiny2mod.client.GuardianSkillIcons.selectedChoice(
                    loadout.guardianClass(),loadout.element(),slot,selected[slot]);
            if(choice!=null)hashes.add(choice.inventoryHash());
        }
        hashes.remove(0L);
        SkillAudioMedia.equip(hashes);
    }

    private static boolean sameInputs(Map<ResourceLocation,Resource> files,List<Input> previous){
        if(files.size()!=previous.size())return false;
        int i=0;
        for(var entry:files.entrySet()){
            var prior=previous.get(i++);
            if(!prior.installed()||!prior.id().equals(entry.getKey())||!ModelBlocks.installed(entry.getValue()))return false;
        }
        return true;
    }

    // A profile may keep its clock/RTPC definitions when only an OGG changes.
    // Always re-resolve the actual media. Voice cursors belong to playback.
    private static Banks refreshMedia(ResourceManager manager,Banks previous,
            Map<ResourceLocation,SkillAudioMedia> clips)throws IOException{
        var profiles=new HashMap<ResourceLocation,NativeSolarMcAudioPlayback.Profile>();
        for(var entry:previous.bindings().entrySet()){
            var profile=previous.playback().get(entry.getKey());
            var media=new HashMap<String,SkillAudioMedia>();
            for(var binding:entry.getValue().entrySet()){
                var id=binding.getValue();
                var clip=clips.get(id);
                if(clip==null){
                    clip=profile.media().get(binding.getKey()).rebind(manager);
                    clips.put(id,clip);
                }
                media.put(binding.getKey(),clip);
            }
            profiles.put(entry.getKey(),new NativeSolarMcAudioPlayback.Profile(
                profile.eventPrefix(),profile.outputChannels(),profile.spatialPoints(),
                profile.definitions(),profile.defaults(),Map.copyOf(media),profile.mixes(),profile.clocks()));
        }
        return new Banks(previous.inputs(),previous.bindings(),previous.voidGrenades(),profiles,
                previous.grenades(),previous.sustain(),previous.titan(),previous.warlock(),previous.arcMelee(),
                previous.stormDischarge());
    }

    private static Banks decode(ResourceManager manager,Map<ResourceLocation,Resource> files,
            Map<ResourceLocation,SkillAudioMedia> clips){
        var inputs=new java.util.ArrayList<Input>();
        var bindings=new HashMap<ResourceLocation,Map<String,ResourceLocation>>();
        var voidGrenades=new HashMap<Long,NativeVoidGrenadeAudio.Work>();
        var prepared=new HashMap<ResourceLocation,NativeSolarMcAudioPlayback.Profile>();
        var arcMelee=new HashMap<NativeArcSkillAudio.ScheduleKey,NativeArcSkillAudio.Schedule>();
        NativeStormtranceDischargeAudio.Source stormDischarge=null;
        var grenades=new HashMap<Long,NativeSolarGrenadeAudio.Source>();
        var warlock=new HashMap<Long,NativeSolarWork6.Definition>();
        var titanSources=new HashMap<Long,NativeSolarWork6.Definition>();
        var sustain=new HashMap<Integer,NativeSolarSuperSustain.Source>();
        var titanProfiles=new HashMap<Long,ResourceLocation>();int titanBanks=0;
        for(var entry:files.entrySet())try(var input=entry.getValue().openAsReader()){
            var root=JsonParser.parseReader(input).getAsJsonObject();
            inputs.add(new Input(entry.getKey(),ModelBlocks.installed(entry.getValue())));
            NativeVoidGrenadeAudio.prepare(entry.getKey(),root,voidGrenades);
            NativeArcSkillAudio.prepare(entry.getKey(),root,arcMelee);
            if(root.has("discharge_child_sequence"))stormDischarge=NativeStormtranceDischargeAudio.prepare(entry.getKey(),root);
            var grenade=NativeSolarGrenadeAudio.prepare(entry.getKey(),root);if(grenade!=null){
                for(var work:grenade.entrySet())if(grenades.putIfAbsent(work.getKey(),work.getValue())!=null)
                    throw new IOException("Duplicate original grenade sound work "+work.getKey());
            }
            var selectedWarlock=NativeWarlockSuperAudio.prepare(entry.getKey(),root);if(selectedWarlock!=null)warlock.putAll(selectedWarlock);
            var titan=NativeTitanSuperAudio.prepare(entry.getKey(),root);
            if(titan!=null){
                titanBanks++;for(var row:titan.sources().entrySet())if(titanSources.putIfAbsent(row.getKey(),row.getValue())!=null)throw new IOException("Duplicate Titan source audio Work");
                titanProfiles.putAll(titan.profiles());
            }
            if(!root.has("sound_definitions")||!root.has("media")||!root.has("work_count"))continue;
            if(root.get("schema").getAsInt()!=1)throw new IOException("Unsupported source audio schema: "+entry.getKey());
            int channels=root.has("output_channels")?root.get("output_channels").getAsInt():1;
            if(channels!=1&&channels!=2)throw new IOException("Unsupported source audio output channels");
            var definitions=new HashMap<Integer,com.google.gson.JsonObject>();
            for(var element:root.getAsJsonArray("sound_definitions")){
                var value=element.getAsJsonObject();definitions.put(Integer.parseUnsignedInt(value.get("sound").getAsString(),16),value);
            }
            var defaults=new HashMap<String,Float>();
            for(var value:root.getAsJsonObject("original_parameter_defaults").entrySet())
                defaults.put(value.getKey(),value.getValue().getAsJsonObject().get("value").getAsFloat());
            var media=new HashMap<String,SkillAudioMedia>();
            var ids=new HashMap<String,ResourceLocation>();
            var policy=root.getAsJsonObject("host_policy");
            if(policy!=null&&policy.has("solar_sustain")&&policy.get("solar_sustain").getAsBoolean())
                NativeSolarSuperSustain.prepare(entry.getKey(),root,sustain);
            for(var element:root.getAsJsonArray("media")){
                var value=element.getAsJsonObject();var resource=ResourceLocation.parse(value.get("resource").getAsString());
                var clip=clips.get(resource);
                if(clip==null){
                    clip=new SkillAudioMedia(manager,resource);
                    clips.put(resource,clip);
                }
                ids.put(value.get("id").getAsString(),resource);
                media.put(value.get("id").getAsString(),clip);
            }
            SkillAudioMedia.index(root,media);
            bindings.put(entry.getKey(),Map.copyOf(ids));
            prepared.put(entry.getKey(),new NativeSolarMcAudioPlayback.Profile(
                root.has("sound_event_prefix")?root.get("sound_event_prefix").getAsString():"solar.2216698406.",channels,
                policy!=null&&policy.has("void_sequence_audio")&&policy.get("void_sequence_audio").getAsBoolean(),
                Map.copyOf(definitions),Map.copyOf(defaults),Map.copyOf(media)));
        }catch(IOException error){throw new IllegalStateException("Could not prepare source audio "+entry.getKey(),error);}
        if(!prepared.isEmpty())NativeSolarMcAudioPlayback.linkPlayback();
        if(!prepared.containsKey(NativeSolarGrenadeAudio.ARC_PROFILE)||!prepared.containsKey(ResourceLocation.parse("destiny2mod:native_skills/solar/grenade_audio.json")))throw new IllegalStateException("Required grenade audio profile missing");
        if(!NativeWarlockSuperAudio.hasRequiredProfiles(prepared))throw new IllegalStateException("Required Warlock super sound sources missing");
        if(titanBanks!=2)throw new IllegalStateException("Required Titan super and fragment audio banks missing");
        return new Banks(inputs,bindings,Map.copyOf(voidGrenades),prepared,grenades,Map.copyOf(sustain),
                new NativeTitanSuperAudio.Prepared(Map.copyOf(titanSources),Map.copyOf(titanProfiles)),
                warlock,Map.copyOf(arcMelee),stormDischarge);
    }

    @Override protected void apply(Prepared next,ResourceManager manager,ProfilerFiller profiler){
        var prepared=next.banks();
        NativeStormtranceDischargeAudio.install(prepared.stormDischarge());
        NativeArcSkillAudio.reload(prepared.arcMelee());
        NativeArcGrenadePhases.install(next.grenadePhases());
        NativeSolarMcRenderer.phaseResourcesApplied();
        NativeSolarGrenadeAudio.resources(prepared.grenades());NativeTitanSuperAudio.resources(prepared.titan());NativeWarlockSuperAudio.resources(prepared.warlock());
        NativeSolarSuperSustain.install(prepared.sustain());
        if(installed!=null)for(var profile:installed.playback().values())SkillAudioMedia.retire(profile.media().values());
        for(var profile:prepared.playback().values())SkillAudioMedia.publish(profile.media().values());
        NativeSolarMcAudioPlayback.resources(prepared.playback());
        NativeVoidGrenadeAudio.install(prepared.voidGrenades());
        NativeSolarRiftPresentation.resumeAudio();
        installed=prepared;
        generation++;sourceOpens+=next.sourceOpens();
    }
}
