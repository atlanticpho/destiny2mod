package com.atlanticpho.destiny2mod.ability;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/** Source components compiled with their actual catalogue owners. */
public final class GuardianAdditionalComponents {
    record Maul(String sourceComponent,List<NativeBurningMaulAttackSource.Route> attacks,
                List<NativeBurningMaulHitSource.Hit> hits,NativeBurningMaulRegionSource.Loaded regions,
                com.atlanticpho.destiny2mod.client.render.NativeBurningMaulHeavyCombatTimeline.Plan heavyRegion,NativeBurningMaulWaveSource.Source wave) {}
    record Data(it.unimi.dsi.fastutil.longs.Long2ObjectMap<NativeWarlockGlidePhysics.Parameters> glides,Map<Long,NativeStormsEdge.Config> storms,NativeBladeRootMotion.Source bladeRootMotion,NativeCastTranslations.Data castTracks,
                Map<Integer,NativeDaybreakActions.Swing> daybreakSwings,Map<Long,NativeWellOfRadianceLanding.Tuning> wellLanding,
                Map<Long,NativeIcarusDashProfile.Profile> icarus,NativeTitanBarricadeSources.Sources barricades,
                Map<Long,NativeBarricadeGeometry.Surface> barricadeGeometry,Map<Long,Maul> maul,
                Map<Long,NativeHammerOfSolSourceMotion.Source> hammerMotion,
                Map<Integer,GamblerDodgeMotion.Point[]> gamblerMotion,Map<Integer,MarksmanDodgeSample.Point[]> marksmanMotion) {}

    /** Source documents are private to this preparation pass. */
    static final class Inputs {
        private final NativeSequenceAnimations.Data sequences;
        Inputs(NativeSequenceAnimations.Data sequences){this.sequences=sequences;}
        JsonObject json(String path)throws IOException {
            try(var stream=GuardianAdditionalComponents.class.getResourceAsStream(path)){
                if(stream==null)throw new IOException("Missing Guardian source component "+path);
                return JsonParser.parseReader(new java.io.InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonObject();
            }
        }
        long inventoryForAction(int action) {
            for(var binding:sequences.bindings())if(binding.action()==action)return binding.inventoryHash();
            throw new IllegalStateException("Missing source action owner "+action);
        }
    }

    static Data loadDefinitions(NativeSequenceAnimations.Data sequences) {
        var inputs=new Inputs(sequences);
        try {
            var storms=NativeSuperGameplay.reactivations();
            var blade=NativeBladeRootMotion.loadDefinitions(inputs);
            var daybreak=NativeDaybreakActions.loadDefinitions(inputs,sequences);
            var wellDoc=inputs.json("/data/destiny2mod/warlock_well_landing.json");
            var well=Map.of(wellDoc.get("inventory_hash").getAsLong(),NativeWellOfRadianceLanding.loadDefinitions(wellDoc));
            var dashDoc=inputs.json("/data/destiny2mod/icarus_dash_mc_adapter.json");
            var icarus=Map.of(dashDoc.get("inventory_hash").getAsLong(),NativeIcarusDashProfile.loadDefinitions(dashDoc));
            var barricades=NativeTitanBarricadeSources.loadDefinitions(inputs);
            var geometry=NativeBarricadeGeometry.loadDefinitions(inputs,barricades.items());
            var attacks=inputs.json("/data/destiny2mod/native_burning_maul_attacks.json");
            var heavy=inputs.json("/data/destiny2mod/native_burning_maul_heavy.json");
            var maulOwner=attacks.get("inventory_hash").getAsLong();
            var maul=new Maul(attacks.get("source_component").getAsString(),
                NativeBurningMaulAttackSource.loadDefinitions(attacks),NativeBurningMaulHitSource.loadDefinitions(inputs),
                NativeBurningMaulRegionSource.loadDefinitions(inputs),NativeBurningMaulHeavyRegionSource.loadDefinitions(heavy),
                NativeBurningMaulWaveSource.loadDefinitions(heavy));
            var hammerDoc=inputs.json("/data/destiny2mod/native_hammer_of_sol_source_motion.json");
            var hammer=Map.of(hammerDoc.get("inventory_hash").getAsLong(),NativeHammerOfSolSourceMotion.loadDefinitions(hammerDoc,inputs));

            var glides=NativeWarlockGlidePhysics.loadDefinitions(inputs);

            return new Data(glides,storms,blade,NativeCastTranslations.prepare(inputs),daybreak,well,icarus,barricades,geometry,Map.of(maulOwner,maul),hammer,
                GamblerDodgeMotion.loadDefinitions(inputs),MarksmanDodgeSample.loadDefinitions(inputs));
        }catch(IOException error){throw new IllegalStateException("Cannot compile Guardian source components",error);}
    }

    public static Map<String,Integer> sourceSnapshot() {
        var data=GuardianSkillDefinitions.additionalComponents();
        return Map.of("storms",data.storms().size(),"blade_actions",1,"daybreak_actions",data.daybreakSwings().size(),
            "well_landings",data.wellLanding().size(),"icarus",data.icarus().size(),"barricade_items",data.barricades().items().size(),
            "barricade_surfaces",data.barricadeGeometry().size(),"maul_components",data.maul().size(),
            "hammer_motion",data.hammerMotion().size(),"dodge_curves",data.gamblerMotion().size()+data.marksmanMotion().size());
    }
    private GuardianAdditionalComponents() {}
}
