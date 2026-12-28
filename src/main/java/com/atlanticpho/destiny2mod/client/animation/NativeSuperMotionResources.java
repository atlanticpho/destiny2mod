package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeBladeBarrageBodyControls;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;

/** Prepares the motion formats owned by the existing action renderers.
 * Resource directories and format declarations discover their inputs; runtime
 * pose requests consume the published samplers without opening resources. */
public final class NativeSuperMotionResources extends com.atlanticpho.destiny2mod.client.BulkAssetReloadListener<NativeSuperMotionResources.Prepared> {
    public static final NativeSuperMotionResources INSTANCE=new NativeSuperMotionResources();

    record Prepared(NativeGuardianSuperMotion.Resources routes,
                    NativeArcStaffStandingControlSampler staffStanding,NativeArcStaffTravelControlSampler staffTravel,
                    NativeFistsStandingControlSampler fistsStanding,NativeChaosReachControlSampler chaos,
                    NativeChaosReachTimeline chaosTimeline,NativeStormtranceGlideExit stormGlideExit,NativeStormtranceDischarge stormDischarge,
                    NativeThundercrashControlSampler thundercrash,NativeGuardianAimMotion daybreakAim,
                    NativeDaybreakAirMotion daybreakAir,NativeDaybreakActivationMotion daybreakActivation,
                    NativeDaybreakJumpMotion daybreakJump,NativeDaybreakGlideMotion daybreakGlide,
                    NativeBladeBarrageBodyControls blade,NativeHunterGoldenLookMotion.Resources goldenLook,
                    NativeHunterGoldenMotion.Resources goldenAim,NativeHunterBlinkMotion.Request hunterBlink,
                    NativeWarlockBlinkMotion.Request warlockBlink,NativeGuardianWeaponActions.Resources weaponActions,
                    NativeGuardianWeaponAim.Resources weaponAim,NativeGuardianBowPose.Resources bow,
                    Map<String,GuardianMotionClips.Clip> weaponClips){}



    private static final class Controls {

        private final Map<String,Object> byKind=new HashMap<>();


        <T> T require(String kind,Class<T> type)throws IOException{
            var sampler=byKind.get(kind);
            if(sampler==null)throw new IOException("Missing native motion format "+kind);
            return type.cast(sampler);
        }
    }

    private static JsonObject read(Resource resource)throws IOException{
        try(var reader=resource.openAsReader()){return JsonParser.parseReader(reader).getAsJsonObject();}
    }

    private static void discover(ResourceManager manager,String directory,boolean controlsOnly,Map<String,JsonObject> definitions,Controls controls)throws IOException{
        var inputs=controlsOnly?com.atlanticpho.destiny2mod.client.NativeResourceIndex.skillControls(manager)
                :manager.listResources(directory,id->{
                    String path=id.getPath();
                    return path.endsWith("_controls.json")||path.endsWith("_request.json")
                            ||path.endsWith("_motion.json")||path.endsWith("_aim.json")||path.endsWith("_layer.json");
                });
        for(var entry:inputs.entrySet()){
            com.google.gson.JsonElement data;
            try(var reader=entry.getValue().openAsReader()){
                if("mod/destiny2mod".equals(entry.getValue().sourcePackId())){
                    var tokens=new com.atlanticpho.destiny2mod.resource.manager.GeometryReader(reader);
                    data=JsonParser.parseReader(tokens);
                }else data=JsonParser.parseReader(reader);
            }
            if(!data.isJsonObject())continue;
            JsonObject root=data.getAsJsonObject();
            String kind=root.has("kind")?root.get("kind").getAsString():
                root.has("held_actor")&&root.has("weight_parameter")&&root.has("reference_sha256")?"golden_ads_layer":
                root.has("source_request")&&root.has("target_clip")?(root.has("character_class")&&root.get("character_class").getAsString().equals("hunter")?"hunter_blink_request":"warlock_blink_request"):
                root.has("clips")&&root.has("parameter_program")?"guardian_super_motion_routes":
                root.has("layer")&&root.get("layer").getAsString().equals("iron_sight_offset")?"guardian_weapon_aim":
                root.has("weapons")&&root.has("profiles")?"guardian_bow_draw":
                root.has("profiles")&&root.has("actor")&&root.has("view")?"guardian_weapon_actions":null;
            if(kind==null)continue;
            Object sampler=switch(kind){
                case "native_arc_staff_standing_primary_layers" -> new NativeArcStaffStandingControlSampler(root);
                case "native_arc_staff_travel_complete_subset" -> new NativeArcStaffTravelControlSampler(root);
                case "native_fists_standing_primary" -> new NativeFistsStandingControlSampler(root);
                case "native_golden_current_look_controls" -> NativeHunterGoldenLookMotion.prepare(root);
                case "native_thundercrash_work29_controls" -> new NativeThundercrashControlSampler(root);
                case "native_chaos_reach_entry_sustain_controls" -> new NativeChaosReachControlSampler(root);
                case "native_blade_current_body" -> new NativeBladeBarrageBodyControls(root);
                default -> null;
            };
            if(sampler!=null)controls.byKind.putIfAbsent(kind,sampler);
            else definitions.putIfAbsent(kind,root);
        }
    }

    private static JsonObject definition(Map<String,JsonObject> definitions,String kind)throws IOException{
        var root=definitions.get(kind);if(root==null)throw new IOException("Missing native motion format "+kind);return root;
    }

    private static void rootMetadata(ResourceManager manager,Map<String,JsonObject> definitions)throws IOException{
        // These existing format contracts live at the pack namespace root.
        // PathPackResources cannot enumerate an empty resource directory,
        // and a filename prefix is not a resource directory. Resolve the four
        // metadata formats directly; content under actual directories remains
        // discovered by kind, with no weapon or skill preload-ID list.
        for(String kind:List.of("guardian_super_motion_routes","guardian_weapon_actions","guardian_weapon_aim","guardian_bow_draw")){
            for(String namespace:manager.getNamespaces()){
                var id=ResourceLocation.fromNamespaceAndPath(namespace,kind+".json");
                var resource=manager.getResource(id);
        if(resource.isPresent())definitions.putIfAbsent(kind,read(resource.get()));
            }
        }
    }

    @Override protected Prepared prepare(ResourceManager manager,ProfilerFiller profiler){
        try{
            var controls=new Controls();
            var definitions=new HashMap<String,JsonObject>();
            discover(manager,"arc",false,definitions,controls);discover(manager,"warlock",false,definitions,controls);discover(manager,"hunter",false,definitions,controls);
            discover(manager,"native_skills",true,definitions,controls);
            rootMetadata(manager,definitions);
            // Collect dependencies as the three consumers validate their own selections.
            var requested=new java.util.LinkedHashSet<String>();
            var actions=NativeGuardianWeaponActions.prepare(definition(definitions,"guardian_weapon_actions"),requested);
            var aim=NativeGuardianWeaponAim.prepare(definition(definitions,"guardian_weapon_aim"),requested);
            var bow=NativeGuardianBowPose.prepare(definition(definitions,"guardian_bow_draw"),requested);

            var routes=definition(definitions,"guardian_super_motion_routes");
            var chaos=controls.require("native_chaos_reach_entry_sustain_controls",NativeChaosReachControlSampler.class);
            var activation=definition(definitions,"native_daybreak_glide_activation_controls");
            var sustained=definition(definitions,"native_daybreak_sustained_glide_controls");
            return new Prepared(NativeGuardianSuperMotion.prepare(routes,manager),
                controls.require("native_arc_staff_standing_primary_layers",NativeArcStaffStandingControlSampler.class),
                controls.require("native_arc_staff_travel_complete_subset",NativeArcStaffTravelControlSampler.class),
                controls.require("native_fists_standing_primary",NativeFistsStandingControlSampler.class),chaos,
                new NativeChaosReachTimeline(chaos.entryDuration(),chaos.primaryDuration(true),chaos.overlayDuration()),
                new NativeStormtranceGlideExit(definition(definitions,"native_stormtrance_glide_exit_controls"),
                        definition(definitions,"native_stormtrance_glide_enter_controls")),
                new NativeStormtranceDischarge(definition(definitions,"native_stormtrance_discharge_controls")),
                controls.require("native_thundercrash_work29_controls",NativeThundercrashControlSampler.class),
                new NativeGuardianAimMotion("warlock/daybreak_row_1458",definition(definitions,"completed_solar_aim_grid"),manager),
                new NativeDaybreakAirMotion(definition(definitions,"completed_daybreak_air_grid"),manager),
                new NativeDaybreakActivationMotion(activation),
                new NativeDaybreakJumpMotion(definition(definitions,"native_daybreak_double_jump_controls")),
                new NativeDaybreakGlideMotion(sustained),
                controls.require("native_blade_current_body",NativeBladeBarrageBodyControls.class),
                controls.require("native_golden_current_look_controls",NativeHunterGoldenLookMotion.Resources.class),
                NativeHunterGoldenMotion.prepare(definition(definitions,"golden_ads_layer")),
                NativeHunterBlinkMotion.Request.parse(definition(definitions,"hunter_blink_request")),
                NativeWarlockBlinkMotion.prepare(definition(definitions,"warlock_blink_request")),
                actions,aim,bow,GuardianMotionClips.prepareWeapons(manager,requested));
        }catch(Exception error){throw new IllegalStateException("Could not prepare native motion resources",error);}
    }

    @Override protected void apply(Prepared prepared,ResourceManager manager,ProfilerFiller profiler){
        NativeGuardianSuperMotion.resources(prepared.routes());
        NativeArcStaffStandingMotion.resources(prepared.staffStanding());NativeArcStaffTravelMotion.resources(prepared.staffTravel());
        NativeFistsStandingMotion.resources(prepared.fistsStanding());NativeChaosReachMotion.resources(prepared.chaos(),prepared.chaosTimeline());
        NativeStormtranceGlideExit.resources(prepared.stormGlideExit());
        NativeStormtranceDischarge.publish(prepared.stormDischarge(),prepared.stormGlideExit());
        NativeThundercrashMotion.resources(prepared.thundercrash());
        NativeWarlockSuperMotion.resources(prepared.daybreakAim(),prepared.daybreakAir(),prepared.daybreakActivation(),prepared.daybreakJump(),prepared.daybreakGlide());
        NativeBladeBarrageMotion.resources(prepared.blade());NativeHunterGoldenMotion.resources(prepared.goldenAim());
        NativeHunterGoldenLookMotion.resources(prepared.goldenLook());
        NativeHunterBlinkMotion.resources(prepared.hunterBlink());NativeWarlockBlinkMotion.resources(prepared.warlockBlink());
        GuardianMotionClips.weapons(prepared.weaponClips());
        NativeGuardianWeaponActions.resources(prepared.weaponActions());NativeGuardianWeaponAim.resources(prepared.weaponAim());NativeGuardianBowPose.resources(prepared.bow());

    }
}
