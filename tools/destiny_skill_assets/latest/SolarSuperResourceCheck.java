package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipFile;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Offline source-reader preflight, compiled beside the build tools only.
 * Never package this helper in either production or a NeoForge test module.
 * This checks actual particle, light and screen readers; it creates no GL
 * context and cannot provide an appearance or gameplay verdict. */
public final class SolarSuperResourceCheck {
    public static void main(String[] args)throws Exception {
        Path root=Path.of(args[0]),library=Path.of(args[1]).toAbsolutePath();
        Set<String> reads=new TreeSet<>();
        ZipFile archive=Files.isRegularFile(root)?new ZipFile(root.toFile()):null;
        ResourceProvider provider=id->{
            String name="assets/"+id.getNamespace()+"/"+id.getPath();
            if(archive!=null){
                var entry=archive.getEntry(name);if(entry==null)return Optional.empty();reads.add(id.toString());
                return Optional.of(new Resource(null,()->archive.getInputStream(entry)){
                    @Override public String sourcePackId(){return "mod/destiny2mod";}
                });
            }
            Path path=root.resolve("assets").resolve(id.getNamespace()).resolve(id.getPath());
            if(!Files.isRegularFile(path))return Optional.empty();reads.add(id.toString());
            return Optional.of(new Resource(null,()->Files.newInputStream(path)));
        };
        var assets=NativeSolarSourceAssets.read(provider);
        NativeSongOfFlamePaidBodySurface.install(assets.parameter("song_paid_owner_body"));
        NativeWellPersistentScene.loadSource(assets);
        var inventory=SolarSuperParticleBirthCheck.inventory(assets);
        Set<String> cpu=new TreeSet<>(),materials=new TreeSet<>();
        for(String tag:inventory.keySet()){
            var source=assets.particle(tag);var program=source.requireSlot(0);
            if(cpu.add(program))NativeSolarParticleRecordUpdate.Source.of(assets.cpu(program).originalSource());
            String raster=source.requireSlot(24);
            if(materials.add(raster)){assets.stage(raster,"Vertex");assets.stage(raster,"Pixel");}
        }
        // Match the real Session registration order. Work33 references raster,
        // compute and parameter resources independently of particle shaders.
        NativeSolarWarlockMeleeAuxiliary.installAdditional(assets,"daybreak_fx_auxiliary");
        NativeSolarWarlockMeleeAuxiliary.installAdditional(assets,"song_actor_auxiliary");
        NativeSolarWarlockMeleeAuxiliary.installAdditional(assets,"well_bdca_auxiliary");
        var sourceMath=new NativeSolarFloatMath(library);var math=new NativeSolarOriginalMath(sourceMath);
        WellBdcaSourceGraphCheck.check(assets,math,sourceMath);
        SolarSuperAuxiliaryCheck.check(assets,math,sourceMath);
        GoldenActivationAuxiliaryCheck.check(assets,math,sourceMath);
        try(var reader=provider.getResourceOrThrow(net.minecraft.resources.ResourceLocation.parse("destiny2mod:native_skills/hunter/golden_gun/held.json")).openAsReader()){
            var creation=NativeHunterGoldenCreation.read(com.google.gson.JsonParser.parseReader(reader).getAsJsonObject());
            System.out.println("SOURCE_GOLDEN_CREATION_CONTRACT source_seconds="+creation.sourceSeconds()+" TP_visible_seconds="+creation.thirdPersonVisibleSeconds()+" FP_ready_handoff_closed=false");
        }
        SolarSuperMaterialRouteCheck.check(assets);
        SolarSuperParticleGeometryCheck.check(assets,inventory.keySet());
        SolarSuperParticleBirthCheck.check(assets,math,sourceMath,inventory);
        new NativeSolarMcLightFrame(assets,math,sourceMath,NativeSolarMcLightFrame.prepareDefinitions(assets));
        for(var stage:assets.allStages())assets.stageText(stage.material(),stage.stage());
        System.out.println("SOLAR_SUPER_RESOURCE_GRAPH_PASS particles="+inventory.size()+" cpu="+cpu.size()
                +" particle_raster_pairs="+materials.size()+" staged_shaders="+assets.allStages().size()
                +" resources_read="+reads.size()+" light_reader=true screen_reader=true GPU=false client=false visual=false");
        if(archive!=null)archive.close();
    }
    private SolarSuperResourceCheck(){}
}
