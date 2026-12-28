package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.atlanticpho.destiny2mod.client.render.NativeBowWorldPose;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;
import com.atlanticpho.destiny2mod.client.animation.NativeGuardianBodySockets;
import net.minecraft.server.packs.resources.ResourceManager;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.GunDisplay;
import com.atlanticpho.destiny2mod.resource.CommonAssetsManager;

/** Actual display factories own FP controls. TP bow rigs/mounts retain their
 * ResourceManager view; source control payloads retain their pinned reader. */
public final class NativeProgressiveDefinitions {
    public record Runtime(NativeSourceProfile profile,NativeProgressiveController.Definition progressive,NativeChargeControls.Definition charge) {}
    public record Generation(Map<String,Runtime> firstPerson, Map<ResourceLocation,NativeBowWorldPose.Profile> worldBows) {
        public Generation {
            firstPerson=Map.copyOf(firstPerson);
            worldBows=Map.copyOf(worldBows);
        }
    }
    @FunctionalInterface public interface WorldProfiles {
        NativeBowWorldPose.Profile prepare(String gunId,NativeControlPosePlayer.Resources curves);
    }
    private static volatile Generation current=new Generation(Map.of(),Map.of());
    private NativeProgressiveDefinitions(){}
    public static Generation prepare(ResourceManager manager,CommonAssetsManager common,Map<ResourceLocation,GunDisplay> displays,
                                     NativeGuardianBodySockets.Prepared sockets){
        var previous=current;
        var controls=cached(NativeProgressiveController::preparedClip);
        var firstPerson=new LinkedHashMap<String,Runtime>();
        var worldBows=new LinkedHashMap<ResourceLocation,NativeBowWorldPose.Profile>();
        for(var gun:common.getAllGuns()){
            var id=gun.getKey();
            var mounts=sockets.readMount(manager,id);
            var display=displays.get(gun.getValue().getPojo().getDisplay());
            if(display==null||display.getStateMachineLocation()==null)continue;
            var params=display.getStateMachineParam();
            var configured=params==null?null:params.get("native_profile");
            var root=GunAnimationStateMachines.profileName(display.getStateMachineLocation().toString(),
                    configured instanceof String name?name:null);
            if(root==null)continue;
            firstPerson.computeIfAbsent(root,key->preparePinned(key,previous.firstPerson.get(key),controls,manager));
            // The TP rig follows the gun id, never its FP alias.
            if(gun.getValue().getGunData().getSourceBow()==null||mounts==null)continue;
            var location=ResourceLocation.fromNamespaceAndPath(id.getNamespace(),"native/"+id.getPath()+"_runtime.json");
            var resource=manager.getResource(location);
            if(resource.isEmpty())continue;
            JsonObject runtime;
            try(var input=resource.get().openAsReader()){runtime=worldControls(input);}
            catch(java.io.IOException e){throw new IllegalStateException("Cannot read native control declaration "+location,e);}
            if(NativeSourceProfile.activeCharge(runtime)==null)continue;
            var profile=NativeBowWorldPose.prepareProfile(runtime,mounts,controls);
            if(profile!=null)worldBows.put(id,profile);
        }
        return new Generation(firstPerson,worldBows);
    }

    // Classpath profiles are fixed. Thermal profiles read their current pack inputs.
    private static Runtime preparePinned(String id, Runtime previous,
            NativeControlPosePlayer.Resources controls, ResourceManager manager) {
        if(previous!=null&&previous.profile().thermalComplete==null)return previous;
        try {
            JsonObject document;
            try(var input=NativeSourceProfile.openPinned(id)){
                byte[] data=input.readAllBytes();
                document=com.atlanticpho.destiny2mod.resource.manager.PinnedJson.catalog(data);
            }
            return compile(document,controls,location->{
                try(var input=manager.open(ResourceLocation.parse(location))) {
                    return input.readAllBytes();
                } catch(java.io.IOException error) {
                    throw new IllegalStateException("Cannot prepare thermal pose payload "+location,error);
                }
            });
        } catch(java.io.IOException error) {
            throw new IllegalStateException("Cannot prepare native controls "+id,error);
        }
    }


    // The selected TP item may override the FP root. Stream its own pack
    // resource, consuming only the declaration NativeBowWorldPose reads.
    static JsonObject worldControls(java.io.Reader input)throws java.io.IOException {
        var reader=new com.google.gson.stream.JsonReader(input);
        reader.setLenient(true);
        var result=new JsonObject();
        reader.beginObject();
        while(reader.hasNext()){
            String key=reader.nextName();
            if(key.equals("source_charge_controls"))result.add(key,JsonParser.parseReader(reader));
            else reader.skipValue();
        }
        reader.endObject();
        if(reader.peek()!=com.google.gson.stream.JsonToken.END_DOCUMENT)
            throw new com.google.gson.JsonSyntaxException("Trailing data in native world profile");
        return result;
    }
    private static String profileReference(JsonObject display){
        String factory=display.has("state_machine")&&!display.get("state_machine").isJsonNull()?display.get("state_machine").getAsString():null;
        var params=display.has("state_machine_param")&&!display.get("state_machine_param").isJsonNull()?display.getAsJsonObject("state_machine_param"):null;
        return GunAnimationStateMachines.nativeProfileReference(factory,params);
    }
    private static Map<String,JsonObject> referencedProfiles(Map<String,JsonObject> displays,Function<String,JsonObject> profiles){
        var declarations=new LinkedHashMap<String,JsonObject>();
        for(var display:displays.values()){
            var root=profileReference(display);
            if(root!=null)declarations.computeIfAbsent(root,id->{
                var document=profiles.apply(id);
                if(!isRuntime(document))throw new IllegalArgumentException("Native FP factory references unsupported runtime "+id);
                return document;
            });
        }
        return declarations;
    }
    /** Both views share decoded payloads only by their complete source identity.
     * Their rig/mapper/plan definitions and mutable held sessions remain separate. */
    public static Generation prepareGeneration(Map<String,JsonObject> displays,Map<String,String> gunDisplays,
            Function<String,JsonObject> profiles,WorldProfiles worldProfiles,NativeControlPosePlayer.Resources source){
        return prepareGeneration(displays,gunDisplays,profiles,worldProfiles,source,NativeSourceProfile::readPinnedThermalPayload);
    }
    public static Generation prepareGeneration(Map<String,JsonObject> displays,Map<String,String> gunDisplays,
            Function<String,JsonObject> profiles,WorldProfiles worldProfiles,NativeControlPosePlayer.Resources source,Function<String,byte[]> thermalPayloads){
        var curves=cached(source);
        var references=new LinkedHashMap<String,String>();
        displays.forEach((path,display)->references.put(path,profileReference(display)));
        return assemble(references,gunDisplays,id->{
            var document=profiles.apply(id);
            if(!isRuntime(document))throw new IllegalArgumentException("Native FP factory references unsupported runtime "+id);
            return compile(document,curves,thermalPayloads);
        },worldProfiles,curves);
    }
    private static Generation assemble(Map<String,String> displays, Map<String,String> gunDisplays,
            Function<String,Runtime> build, WorldProfiles worldProfiles, NativeControlPosePlayer.Resources curves) {
        // Finish each unique FP document before opening the next. Only compiled
        // definitions and shared curve payloads need to survive the barrier.
        var firstPerson=new LinkedHashMap<String,Runtime>();
        for(var root:displays.values()){
            if(root!=null)firstPerson.computeIfAbsent(root,build);
        }
        var worldBows=new LinkedHashMap<ResourceLocation,NativeBowWorldPose.Profile>();
        for(var entry:gunDisplays.entrySet()){
            var display=displays.get(entry.getValue());
            if(display==null)continue;
            var profile=worldProfiles.prepare(entry.getKey(),curves);
            if(profile!=null)worldBows.put(ResourceLocation.parse(entry.getKey()),profile);
        }
        return new Generation(firstPerson,worldBows);
    }
    /** Pure FP declaration compiler, retained for source parity checks. */
    public static Map<String,Runtime> prepareDisplays(Map<String,JsonObject> displays,Function<String,JsonObject> profiles,
                                                     NativeControlPosePlayer.Resources source){
        return compileDefinitions(referencedProfiles(displays,profiles),cached(source),NativeSourceProfile::readPinnedThermalPayload);
    }
    public static Map<String,Runtime> prepareDefinitions(Map<String,JsonObject> declarations,NativeControlPosePlayer.Resources source){
        return prepareDefinitions(declarations,source,NativeSourceProfile::readPinnedThermalPayload);
    }
    public static Map<String,Runtime> prepareDefinitions(Map<String,JsonObject> declarations,NativeControlPosePlayer.Resources source,Function<String,byte[]> thermalPayloads){
        return compileDefinitions(declarations,cached(source),thermalPayloads);
    }
    private static NativeControlPosePlayer.Resources cached(NativeControlPosePlayer.Resources source){
        var curves=new HashMap<String,NativeControlClip>();
        return location->curves.computeIfAbsent(location,source::load);
    }
    private static Map<String,Runtime> compileDefinitions(Map<String,JsonObject> declarations,NativeControlPosePlayer.Resources curves,Function<String,byte[]> thermalPayloads){
        var result=new LinkedHashMap<String,Runtime>();
        for(var entry:declarations.entrySet()){
            var document=entry.getValue();if(!isRuntime(document))continue;
            result.put(entry.getKey(),compile(document,curves,thermalPayloads));
        }
        return Map.copyOf(result);
    }
    private static Runtime compile(JsonObject document,NativeControlPosePlayer.Resources curves,
                                   Function<String,byte[]> thermalPayloads){
        var progressive=NativeSourceProfile.activeProgressive(document);var charge=NativeSourceProfile.activeCharge(document);
        return new Runtime(new NativeSourceProfile(document,false,false,NativeSourceProfile.prepareThermal(document,thermalPayloads)),
            progressive==null?null:new NativeProgressiveController.Definition(progressive,curves),
            charge==null?null:new NativeChargeControls.Definition(charge,curves));
    }
    private static boolean isRuntime(JsonObject document){return document.has("scheduler")&&"native_full_pose_v1".equals(document.get("scheduler").getAsString());}
    public static void apply(Generation prepared){
        current=prepared;NativeBowWorldPose.installProfiles(prepared.worldBows());
    }
    public static Runtime require(String id){
        var runtime=current.firstPerson.get(id);if(runtime==null)throw new IllegalArgumentException("Native FP runtime was not prepared: "+id);return runtime;
    }
}
