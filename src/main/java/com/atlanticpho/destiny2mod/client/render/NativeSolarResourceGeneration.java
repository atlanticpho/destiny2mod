package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import java.io.IOException;
import java.util.Map;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Source definitions and immutable GPU inputs outlive individual MC worlds.
 * No scene, entity, cast or world reference belongs to this owner. */
final class NativeSolarResourceGeneration implements AutoCloseable {
    final long identity;
    final NativeSolarSourceAssets assets;
    final NativeSolarMaterialGl device;
    final NativeSolarFloatMath sourceMath;
    final NativeSolarOriginalMath math;
    final com.google.gson.JsonObject staffBinding;
    final NativeStormsEdgeHeldSource.Prepared stormHeld;
    final NativeStormsEdgeParticleScene.Prepared stormParticles;
    record Definitions(NativeHunterGoldenHeldSource.Prepared goldenHeld,NativeBladeBarrageHeldSource.Prepared bladeHeld,
                       NativeFistsWholeActionScene.Prepared fistsActions,NativeFistsBodyMaterialSources.Prepared fistsMaterials,
                       NativeHunterSolarKnifeHeldSource.Prepared knifeHeld,NativeThundercrashEffects thunder,
                       NativeFistsMcAudioPlayback.PreparedSource thunderAudio,NativeCharacterSceneLights.Prepared characterLights) {}
    final Definitions definitions;
    final Map<Integer,NativeSolarMcLightFrame.Definition> lightDefinitions;
    final NativeDaybreakHeldLight.Source daybreakHeldLight;
    final NativeSolarMcScreenFrame screenPrograms;
    final NativeSwarmGrenadePresentation.DroneGate swarmGate;
    final NativeSolarMcSharedBindings sharedBindings;
    final NativeSolarMcParticleRenderer particleRenderer;
    final NativeSolarMcParticleGeometry particleGeometry;
    final NativeSolarMcParticleMrtRenderer particleMrt;
    final NativeSubclassEffects.Resources menuScenes;
    final Map<Integer,NativeSolarMcFlareRenderer.Definition> grenadeFlares,arcFlares;
    final NativeSolarWork39Gl.GeometryStore flareGeometry;
    private final java.util.Set<String> preparedParticles=new java.util.LinkedHashSet<>();

    private NativeSolarResourceGeneration(long identity,NativeSolarSourceAssets assets,
            NativeSolarFloatMath sourceMath,
            NativeStormsEdgeHeldSource.Prepared stormHeld,NativeStormsEdgeParticleScene.Prepared stormParticles,ResourceProvider provider,
            NativeSolarMaterialGl.ProgramTransfer transfer) throws IOException {
        this.identity=identity;this.assets=assets;this.sourceMath=sourceMath;
        math=new NativeSolarOriginalMath(sourceMath);this.stormHeld=stormHeld;this.stormParticles=stormParticles;
        try {
        this.definitions=prepareDefinitions(provider,assets);
        if(NativeTripmineGrenadePresentation.enabled())NativeTripmineRecipientInputs.install(assets);
        var menuDefinitions=NativeSubclassEffects.prepare(assets);
        NativeFistsHudOwnership.bindPrograms();
        NativeSolarWarlockMeleeAuxiliary.installAdditional(assets,"daybreak_fx_auxiliary");
        daybreakHeldLight=NativeDaybreakHeldLight.prepare(assets);
        NativeSongOfFlameCarrierPhase.prepareSources(assets);
        NativeSongOfFlamePrimaryPhase.prepareSources(assets);
        NativeWellOfRadianceParticles.prepareSources(assets);
        if(NativeSolarRiftPresentation.enabled())NativeSolarRiftFieldScene.loadSource(assets);
        NativeSolarWarlockMeleeAuxiliary.installAdditional(assets,"hunter_golden_activation_auxiliary");
        swarmGate=NativeSwarmGrenadePresentation.enabled()?NativeSwarmGrenadePresentation.DroneGate.prepare(
                assets.parameter("swarm_graphs").getAsJsonObject("DRONE").getAsJsonObject("channels").getAsJsonObject("27D02012")):null;
        lightDefinitions=NativeSolarMcLightFrame.prepareDefinitions(assets);
        screenPrograms=new NativeSolarMcScreenFrame(assets,math);
        sharedBindings=new NativeSolarMcSharedBindings(assets,math);
        device=new NativeSolarMaterialGl(assets.shaderSources,transfer);
        flareGeometry=new NativeSolarWork39Gl.GeometryStore(math);
        device.reserveCompleteSourceBindings(assets.allStages());
            grenadeFlares=NativeGrenadeAuxiliary.flareDefinitions(assets);
            for(var source:grenadeFlares.values())assets.registerFlare(source);
            var arc=new java.util.LinkedHashMap<Integer,NativeSolarMcFlareRenderer.Definition>();
            arc.put(0,assets.flareSources.fists);
            arc.putAll(definitions.thunder().flares);
            arcFlares=Map.copyOf(arc);
            for(var source:arcFlares.values())assets.registerFlare(source);
            assets.prepareRegisteredFlares(device,flareGeometry);
            particleRenderer=NativeSolarMcParticleRenderer.create(assets,device,math);
            for(var template:assets.groundProjections.values())particleRenderer.prepareRaster(template.material());
            for(var record:assets.parameter("solar_rift_projection").getAsJsonArray("sources"))
                particleRenderer.prepareRaster(record.getAsJsonObject().get("material").getAsString());
            particleGeometry=new NativeSolarMcParticleGeometry(assets,device,math);
            particleMrt=new NativeSolarMcParticleMrtRenderer(assets,device,math);
            var menuParticles=new java.util.LinkedHashSet<String>();
            for(var scene:menuDefinitions.values())for(var emitter:scene.emitters().values())
                for(var particle:emitter.particles())menuParticles.add(particle.particleTag());
            prepareParticleTags(menuParticles);
            menuScenes=new NativeSubclassEffects.Resources(this,menuDefinitions);
            staffBinding=NativeArcStaffHeldSource.loadSource(assets);
            NativeHunterDefaultHeldFactory.prepareSources(assets);
            NativeSolarGrenadeFactory.installParticleDefinitions(assets);
            NativeFusionGrenadePresentation.prepareSources(assets);
            NativeIncendiaryGrenadePresentation.prepareSources(assets);
            NativeHealingGrenadePresentation.prepareSources(assets);
            NativeSwarmGrenadePresentation.prepareSources(assets);
            NativeTripmineGrenadePresentation.prepareSources(assets);
            NativeFireboltGrenadePresentation.prepareSources(assets);
            NativeThrowingHammerPresentation.prepareSources(assets);
            NativeProximityKnifePresentation.prepareSources(assets);
            NativeHunterSolarKnifePresentation.prepareSources(assets);
            NativeBarricadePresentation.prepareSources(assets);
            NativeSolarWarlockMeleePresentation.prepareSources(assets);
            NativeHammerStrikePresentation.prepareSources(assets);
            NativeHammerOfSolPresentation.prepareSources(assets);
            NativeHunterGoldenFxPresentation.prepareSources(assets);
            NativeHunterGoldenActivationPresentation.prepareSources(assets);
            NativeGoldenProjectilePresentation.prepareSources(assets);
            NativeBladeBarrageFxPresentation.prepareSources(assets);
            NativeDaybreakFxPresentation.prepareSources(assets);
            NativeSongOfFlamePresentation.prepareSources(assets);
            NativeBurningMaulPresentation.prepareSources(assets);
            device.finishGenerationStorage();
        } catch(IOException|RuntimeException|Error failure) {
            try{close();}catch(RuntimeException|Error cleanupFailure){failure.addSuppressed(cleanupFailure);}
            throw failure;
        }
    }
    /** Scene installers declare actual roots and authored dynamic candidates.
     * Their immutable programs/layouts belong to this resource version, not to
     * a world or cast. A new world consumes the same prepared registry. */
    void prepareRegisteredParticles()throws IOException {
        NativeRenderLayout.link(NativeSolarMcParticleCollector.class);
        NativeRenderLayout.link(particleGeometry.getClass());
        prepareParticleTags(assets.registeredParticleTags());
    }
    private void prepareParticleTags(java.util.Collection<String> tags)throws IOException {
        int[] computeSlots={4,8,12,20};
        try(var preparation=particleRenderer.new Preparation()){
            for(String tag:tags){
                if(preparedParticles.contains(tag))continue;
                var particle=assets.particle(tag);var cpu=assets.cpu(particle.requireSlot(0));
                assets.prepareLocationProofs(particle,cpu);
                for(int slot:computeSlots){
                    var material=particle.slots().get(slot);
                    if(material!=null&&!material.equals("FFFFFFFF"))preparation.prepareCompute(material);
                }
                particleMrt.prepareRegisteredParticle(particle.requireSlot(24),Byte.toUnsignedInt(cpu.sourceByte(0x14E)),preparation);
                particleGeometry.prepareRegisteredParticle(tag);
                preparedParticles.add(tag);
            }
            preparation.finish();
        }
    }
    static NativeSolarResourceGeneration create(ResourceProvider provider,NativeSolarSourceAssets assets,long identity,
            NativeSolarMaterialGl.ProgramTransfer transfer)throws IOException {
        var stormHeld=NativeStormsEdgeHeldSource.prepare(assets);
        var stormParticles=NativeStormsEdgeParticleSourceAssetPins.RUNTIME_ADMITTED?NativeStormsEdgeParticleScene.prepare(assets):null;
        return new NativeSolarResourceGeneration(identity,assets,NativeSolarMcNativeLibrary.load(),stormHeld,stormParticles,provider,transfer);
    }
    static Definitions prepareDefinitions(ResourceProvider provider,NativeSolarSourceAssets assets)throws IOException {
        var golden=NativeHunterGoldenHeldSource.prepare(provider,assets);
        var blade=NativeBladeBarrageHeldSource.prepare(assets);
        var knife=NativeHunterSolarKnifeHeldSource.prepare(assets);
        var fistsActions=NativeFistsWholeActionScene.prepare(assets);
        try {
        NativeFistsWholeActionScene.install(fistsActions);
        var fistsMaterials=NativeFistsBodyMaterialSources.prepareSources(assets);
        try {
        NativeFistsBodyMaterialSources.install(fistsMaterials);
        prepareFistsDefinitions(assets);
        var thunder=new NativeThundercrashEffects(assets);thunder.install(assets);
        var thunderAudio=NativeFistsMcAudioPlayback.prepareProfiles(provider,thunder.audioProfiles);
        NativeArcStaffEnergyScene.install(assets);
        // Arc grenade immutable timelines belong to this resource version.
        assets.prepareDaybreakBodyMaterials();
        assets.prepareArcGrenadeEmitters();
        NativeArcPulseScene.install(assets);
        NativeArcFlashbangScene.install(assets);NativeArcboltScene.install(assets);
        var lights=NativeCharacterSceneLights.prepare(provider,assets);
        NativeHunterGoldenHeldSource.resources(golden);NativeBladeBarrageHeldSource.resources(assets,blade);
        return new Definitions(golden,blade,fistsActions,fistsMaterials,knife,thunder,thunderAudio,lights);
        } catch(IOException|RuntimeException|Error failure) {
            NativeFistsBodyMaterialSources.retire(fistsMaterials);
            NativeHunterGoldenHeldSource.retire(golden);NativeBladeBarrageHeldSource.retire(blade);
            throw failure;
        }
        } catch(IOException|RuntimeException|Error failure) {
            NativeFistsWholeActionScene.retire(fistsActions);throw failure;
        }
    }
    /** Existing source consumers register their contracts once for this version.
     * None of these installers owns a Minecraft world or an effect allocation. */
    private static void prepareFistsDefinitions(NativeSolarSourceAssets assets)throws IOException {
        com.atlanticpho.destiny2mod.combat.NativeThirdPersonCameraProfile.prepared();
        NativeFistsFeedbackSourceDefinitions.prepare();
        NativeFistsAllocationRoutes.install(assets);

        NativeFistsWholeStartupScene.install(assets);
        NativeFistsActionCamera.prepareDefinitions();
        NativeFistsHudOwnership.preparePrograms();
        NativeFistsVisualSourceCatalog.install(assets);NativeFistsVisualOriginalWork3.install(assets);NativeFistsPlayerParentChannels.install(assets);
        NativeFistsHudEquipmentSources.install(assets);NativeFistsActionWork16Sources.install(assets);
        NativeFistsSurfaceProjection.install(assets);NativeFistsSurfaceSequenceSettings.install(assets);NativeFistsSurfaceLocalChannels.install(assets);
        NativeFistsActorTagStorage.install(assets);NativeFistsTopRootConditionStorage.install(assets);NativeFistsSurfaceResponse.install(assets);
        NativeFistsSurfaceDynamicSources.install(assets);NativeFistsEquipmentSuppression.install(assets);
    }
    Map<String,Object> snapshot(){
        var result=new java.util.LinkedHashMap<String,Object>();
        result.put("generation",identity);result.putAll(device.resourceSnapshot());result.putAll(assets.resourceSnapshot());
        result.put("golden_held_definition",System.identityHashCode(definitions.goldenHeld()));
        result.put("blade_held_definition",System.identityHashCode(definitions.bladeHeld()));
        result.put("fists_action_definition",System.identityHashCode(definitions.fistsActions()));
        result.put("fists_material_definition",System.identityHashCode(definitions.fistsMaterials()));
        result.put("particle_renderer",System.identityHashCode(particleRenderer));
        result.put("particle_geometry",System.identityHashCode(particleGeometry));
        result.put("particle_mrt",System.identityHashCode(particleMrt));
        result.put("prepared_particle_roots",java.util.Set.copyOf(preparedParticles));
        return Map.copyOf(result);
    }
    @Override public void close(){
        NativeArcStaffHeldSource.retireSources();
        NativeHunterDefaultHeldFactory.clear();
        NativeSolarRiftFieldScene.clearSource();
        NativeWellOfRadianceParticles.retireSources();
        NativeSongOfFlamePrimaryPhase.retireSources();
        NativeSongOfFlameCarrierPhase.retireSources();
        NativeBurningMaulPresentation.retireSources();
        NativeSongOfFlamePresentation.retireSources();
        NativeDaybreakFxPresentation.retireSources();
        NativeBladeBarrageFxPresentation.retireSources();
        NativeGoldenProjectilePresentation.retireSources();
        NativeHunterGoldenActivationPresentation.retireSources();
        NativeHunterGoldenFxPresentation.retireSources();
        NativeHammerOfSolPresentation.retireSources();
        NativeHammerStrikePresentation.retireSources();
        NativeSolarWarlockMeleePresentation.retireSources();
        NativeBarricadePresentation.retireSources();
        NativeHunterSolarKnifePresentation.retireSources();
        NativeProximityKnifePresentation.retireSources();
        NativeThrowingHammerPresentation.retireSources();
        NativeFireboltGrenadePresentation.retireSources();
        NativeTripmineGrenadePresentation.retireSources();
        NativeSwarmGrenadePresentation.retireSources();
        NativeHealingGrenadePresentation.retireSources();
        NativeIncendiaryGrenadePresentation.retireSources();
        NativeFusionGrenadePresentation.retireSources();
        if(definitions!=null){
        NativeHunterGoldenHeldSource.retire(definitions.goldenHeld());NativeBladeBarrageHeldSource.retire(definitions.bladeHeld());
        NativeFistsWholeActionScene.retire(definitions.fistsActions());NativeFistsBodyMaterialSources.retire(definitions.fistsMaterials());
        }
        NativeFistsHudEquipmentSources.clearSources();NativeFistsActionWork16Sources.clearSources();
        NativeFistsSurfaceProjection.clearSources();NativeFistsSurfaceSequenceSettings.clearSources();NativeFistsTopRootConditionStorage.clearSources();
        NativeFistsVisualSourceCatalog.clearSources();NativeFistsVisualOriginalWork3.clearSources();NativeFistsSurfaceLocalChannels.clearSources();
        NativeFistsSurfaceResponse.clearSources();NativeFistsSurfaceDynamicSources.clearSources();NativeFistsPlayerParentChannels.clearResources();
        NativeFistsActorTagStorage.clearResources();NativeFistsEquipmentSuppression.clearResources();
        NativeFistsWholeStartupScene.clearSource();NativeFistsAllocationRoutes.clear();
        NativeFusionAuxiliary.retireResources();
        NativeHammerStrikeAuxiliary.retireResources();
        NativeHunterSolarKnifeAuxiliary.retireResources();
        NativeProximityKnifeAuxiliary.retireResources();
        NativeThermiteAuxiliary.retireResources();
        NativeSolarWarlockMeleeAuxiliary.retireResources();
        NativeThrowingHammerAuxiliary.retireResources();
        NativeTripmineAuxiliary.retireResources();
        NativeArcPulseScene.clearSource();
        NativeArcFlashbangScene.clearSource();NativeArcboltScene.clearSource();
        if(menuScenes!=null)menuScenes.close();
        if(particleMrt!=null)particleMrt.close();
        if(particleGeometry!=null)particleGeometry.close();
        if(particleRenderer!=null)particleRenderer.close();
        if(flareGeometry!=null)flareGeometry.close();
        if(device!=null)device.release();
    }
}
