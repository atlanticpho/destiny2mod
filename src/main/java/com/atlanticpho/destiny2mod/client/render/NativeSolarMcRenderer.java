package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL42;
import org.lwjgl.opengl.GL43;

/** One registration/lifetime and one frame submission for the complete Solar
 * Grenade. Every source branch is assembled before device admission. Failures
 * reject the whole frame; they never select an older partial grenade layer.
 */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class NativeSolarMcRenderer {
    /** Optional isolated game-test capture. No readback installed in normal clients. */
    private static final java.util.Set<String> VORTEX_SURFACE_LIGHTS=java.util.Set.of("80A5B32D");
    private static final java.util.Set<String> RELIC_SURFACE_LIGHTS=java.util.Set.of("80C35A90","80C35AC3","80C35B0F");
    // Work33 reads MC surface roughness from the length of the packed normal.
    private static final java.util.Set<String> SOUL_SURFACE_LIGHTS=java.util.Set.of(
            "80D90303","80C37C82","80C37C8D","80C37CC2","80C37D1B","80C38672","80C38AB4","80C38322");
    // Resolve the frame callbacks on the same worker that owns the
    // selected skill layout. No GL object or world is needed for linking.
    static void linkFrameLayout(){NativeRenderLayout.link(Session.class);}
    private static Session session;
    private static ClientLevel level;
    private static NativeSolarResourceGeneration resourceGeneration;
    static NativeSolarResourceGeneration menuResourceGeneration(){return resourceGeneration;}
    private static long nextResourceGeneration,nextSession;
    public static Map<String,Object> resourceSnapshot(){
        if(resourceGeneration==null)return Map.of("generation",0L,"world_session",false);
        var result=new java.util.LinkedHashMap<>(resourceGeneration.snapshot());result.put("world_session",session!=null&&level!=null);
        result.put("source_audio",NativeSourceAudioResources.diagnostics());
        result.put("world_session_identity",session==null?0L:session.identity);
        return Map.copyOf(result);
    }
    static boolean hasSession(){return session!=null;}

    @EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        private static final NativeSolarSourcePreparation sources=new NativeSolarSourcePreparation();
        @SubscribeEvent public static void prepare(net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent event){
            event.registerReloadListener(sources);
        }
        @SubscribeEvent(priority=EventPriority.LOWEST)
        public static void reload(RegisterShadersEvent event) throws IOException {
            NativeRenderLayout.installEquippedLayouts();
            replace(event.getResourceProvider(),Minecraft.getInstance().level,true);
        }
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void tick(ClientTickEvent.Pre event) {
        var mc=Minecraft.getInstance();
        if(mc.level==null){if(level!=null)dispose();return;}
        // Shader registration builds the unbound session once. Bind its first world
        // in place, preserving packets received between login and the first tick.
        if(session!=null&&level==null){
            try(var scope=new NativeSolarGlScope(GL11.glGetInteger(GL20.GL_MAX_COMBINED_TEXTURE_IMAGE_UNITS),
                    GL11.glGetInteger(GL43.GL_MAX_SHADER_STORAGE_BUFFER_BINDINGS),GL11.glGetInteger(GL42.GL_MAX_IMAGE_UNITS))){
                session.targets.prepareWorld(mc.getMainRenderTarget());
                level=mc.level;
            }
            return;
        }
        if(session==null||level!=mc.level)try{replace(mc.getResourceManager(),mc.level,false);}
        catch(IOException error){throw new IllegalStateException("Complete Solar Grenade initialization failed",error);}
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void render(RenderLevelStageEvent event) {
        if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_LEVEL||session==null)return;
        if(Minecraft.getInstance().level!=level)return;
        try{session.render(event);}
        catch(IOException error){throw new IllegalStateException("Complete Solar Grenade frame failed",error);}
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {if(level!=null)dispose();}
    @SubscribeEvent public static void removed(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent event) {
        if(event.getLevel().isClientSide)NativeFistsBodyMaterialStack.removed(event.getEntity(),event.getLevel());
    }
    /** Resolve source phase entry before any world pass can sample the player's pose. */
    public static void beginWorldFrame(float partial){
        if(session!=null&&level!=null&&Minecraft.getInstance().level==level)session.prepareFistsFrame(partial);
    }
    /** GameRenderer.renderLevel tail: the actual hand has now been drawn. */
    public static void finishFrame() {
        if(session==null||level==null)return;
        try{session.finishFrame();}
        catch(IOException error){throw new IllegalStateException("Complete Solar Grenade final composition failed",error);}
    }
    private static void replace(ResourceProvider provider,ClientLevel actualLevel,boolean reload) throws IOException {
        RenderSystem.assertOnRenderThread();
        // Acquire the matching CPU graph before retiring any live GPU state.
        var prepared=reload?Registration.sources.take(provider):null;
        // Packets for a newly joined world can precede its first client tick.
        // Closing the menu/previous-world Session must not discard those events.
        // A same-world shader reload retains its existing reset behavior.
        var pending=new ArrayList<Runnable>();
        // A real placed Rift survives a same-world resource reload with its
        // original authority clock; old GPU/source actors are rebuilt below.
        if(actualLevel!=null)pending.add(NativeSolarRiftPresentation.preservePending(actualLevel));
        if(actualLevel!=null)pending.add(NativeStormsEdgeParticlePresentation.preservePending(actualLevel));
        if(actualLevel!=null)pending.add(NativeArcFlashbangPresentation.preservePending(actualLevel));
        if(actualLevel!=null)pending.add(NativeArcLightningPresentation.preservePending(actualLevel));
        if(actualLevel!=null)pending.add(NativeArcPulsePresentation.preservePending(actualLevel));
        if(actualLevel!=null)pending.add(NativeThundercrashStartPresentation.preservePending(actualLevel));
        if(actualLevel!=null)pending.add(NativeFistsStartPresentation.preserveLiveEpisodes(actualLevel));
        if(actualLevel!=null)pending.add(NativeFistsHostFacts.preserveLiveEpisodes(actualLevel));
        if(actualLevel!=null)pending.add(NativeArcboltPresentation.preservePending(actualLevel));
        if(actualLevel!=null&&level!=actualLevel){
            pending.add(NativeBladeBarrageFxPresentation.preservePending(actualLevel));
            pending.add(NativeDaybreakFxPresentation.preservePending(actualLevel));
            pending.add(NativeSolarWarlockMeleePresentation.preservePending(actualLevel));
            pending.add(NativeSongOfFlamePresentation.preservePending(actualLevel));
            pending.add(NativeWellOfRadianceParticles.preservePending(actualLevel));
        }
        dispose();
        //Initialization can touch every staged shader's registers. Save all
        //host slots once here; ordinary frames save only their consumed range.
        try(var scope=new NativeSolarGlScope(GL11.glGetInteger(GL20.GL_MAX_COMBINED_TEXTURE_IMAGE_UNITS),
                GL11.glGetInteger(GL43.GL_MAX_SHADER_STORAGE_BUFFER_BINDINGS),GL11.glGetInteger(GL42.GL_MAX_IMAGE_UNITS));
            var transfer=reload?new NativeSolarMaterialGl.ProgramTransfer():null) {
            if(reload){
                var previous=resourceGeneration;
                resourceGeneration=null;
                if(previous!=null){
                    try(previous){previous.device.detachUnused(transfer);}
                }
                resourceGeneration=NativeSolarResourceGeneration.create(provider,prepared,++nextResourceGeneration,transfer);
            }
            session=Session.create(resourceGeneration,actualLevel!=null,reload);level=actualLevel;
            // The phase reload listener applies after shader registration.
            // A new world session reuses the already installed phase definitions.
            if(!reload)session.meshes.preparePhaseModels();
            pending.forEach(Runnable::run);
        }
    }
    static void phaseResourcesApplied(){
        RenderSystem.assertOnRenderThread();
        if(session==null)return;
        try(var scope=new NativeSolarGlScope(GL11.glGetInteger(GL20.GL_MAX_COMBINED_TEXTURE_IMAGE_UNITS),
                GL11.glGetInteger(GL43.GL_MAX_SHADER_STORAGE_BUFFER_BINDINGS),GL11.glGetInteger(GL42.GL_MAX_IMAGE_UNITS))){
            session.meshes.preparePhaseModels();
        }catch(IOException e){throw new java.io.UncheckedIOException("Phase model resources",e);}
    }
    private static void dispose() {

        if(session!=null){session.close();session=null;}level=null;
    }

    private static final class Session implements AutoCloseable,NativeSolarSourceInputs.OriginalLength {
        private final long identity=++nextSession;
        private NativeSolarMaterialGl device;
        private NativeSolarMcFrameTargets targets;
        private NativeSolarMcFrameBindings frameBindings;
        private NativeSolarMcSharedBindings sharedBindings;
        private NativeSolarMcAtmosphere atmosphere;
        private NativeSolarMcAuxScenes.Batch auxiliaries;
        private NativeSolarMcFlareRenderer flares;
        private NativeSolarSourceAssets sourceAssets;
        private NativeSolarFlares auxiliaryFlares;
        private NativeSolarMcLightRenderer lights;
        private NativeSolarMcMeshRenderer meshes;
        private NativeSolarMcParticleCollector particles;
        private NativeSolarMcWaterSurfaceReceiver waterSurfaces;
        private NativeSolarMcEventParticleRenderer eventParticles;
        private NativeSolarMcLegacyEventRenderer legacyEventParticles;
        private NativeThermiteGroundProjection thermiteGround;
        private NativeWellFieldProjection wellGround;
        private NativeSolarRiftFieldProjection riftGround;
        private NativeFistsSurfaceProjectionRenderer fistsProjections;
        private NativeSolarMcScreenRenderer screens;
        private NativeSolarMcColourFeedback feedback;
        private NativeSolarOriginalMath math;
        private NativeSolarFloatMath fistsSourceMath;
        private NativeSolarGlRenderStates.Prepared renderStates;
        private static final Map<String,float[]> WELL_CHANNELS=Map.of("A98CE5CA",new float[]{1,1,1,1});
        private static final NativeSolarWork33.Pose GOLDEN_ORIGIN=new NativeSolarWork33.Pose(new float[]{0,0,0,1},new float[]{0,0,0,1});
        private NativeSolarMcSpace commonSpace;
        private double previousSeconds=Double.NaN;
        private boolean closed;
        private record Pending(NativeSolarMcFrameBindings.Frame frame,List<NativeSolarMcScreenFrame.View> screens,
                               NativeSolarMcFrameTargets.Target distortion,List<NativeSolarMcParticleCollector.Raster> post,List<NativeSolarGrenadeFactory.Cast> casts,
                               Map<NativeSolarGrenadeFactory.Cast,NativeSolarMcSharedBindings.Frame> shared,
                               List<NativeHammerStrikePresentation.Cast> strikes,Map<NativeHammerStrikePresentation.Cast,NativeSolarMcSharedBindings.Frame> strikeShared,
                               NativeSolarMcSharedBindings.Frame heldShared,float partial,
                               NativeSolarMcFrame.WorldSnapshot worldCamera,NativeSolarMcLightRenderer.GridResult lightGrid,
                               NativeSolarMcAtmosphere.Frame atmosphere,
                               java.util.Set<NativeSolarGrenadeOwner.Identity> worldParticles,boolean preserveHdrHue) {}
        private Pending pending;
        private record WellBodySurface(NativeWellBdcaScene cast,NativeWellBdcaScene.BodyOverlay overlay,NativeSolarMcSharedBindings.Frame shared) {}
        private List<WellBodySurface> pendingWellBodies=List.of();
        private record FistsBodySurface(NativeFistsBodyMaterialStack.Overlay overlay,NativeSolarMcSharedBindings.Frame shared) {}
        private List<FistsBodySurface> pendingFistsBodies=List.of();
        private boolean pendingEmpty;

        static Session create(NativeSolarResourceGeneration generation,boolean world,boolean reload) throws IOException {
            NativeRenderLayout.link(Session.class);
            var result=new Session();
            try{
                result.initialize(generation);
                // Scene installers have now declared the remaining inputs for this resource generation.
                if(reload){
                    generation.prepareRegisteredParticles();
                    generation.assets.prepareRegisteredFlares(generation.device,generation.flareGeometry);
                }
                if(world)result.targets.prepareWorld(Minecraft.getInstance().getMainRenderTarget());
                return result;
            }
            catch(IOException|RuntimeException|Error failure){
                try{result.close();}
                catch(RuntimeException|Error cleanupFailure){failure.addSuppressed(cleanupFailure);}
                throw failure;
            }
        }
        private void initialize(NativeSolarResourceGeneration generation) throws IOException {
            var assets=generation.assets;
            sourceAssets=assets;
            var sourceMath=generation.sourceMath;fistsSourceMath=sourceMath;math=generation.math;
            device=generation.device;targets=new NativeSolarMcFrameTargets(device);
            renderStates=assets.renderStates();
            frameBindings=assets.frameBindings(math);
            sharedBindings=generation.sharedBindings;atmosphere=new NativeSolarMcAtmosphere(device);
            auxiliaries=new NativeSolarMcAuxScenes.Batch();
            //Only non-owned query records consume this fallback random stream;
            //owned type24 records carry the source no-cooldown flag.
            var queryRandom=new NativeSolarWorkClock.SharedRandom(0);
            auxiliaryFlares=new NativeSolarFlares(generation,renderStates);
            flares=auxiliaryFlares.base(queryRandom);
            lights=new NativeSolarMcLightRenderer(assets,device,math,sourceMath,generation.lightDefinitions);
            meshes=new NativeSolarMcMeshRenderer(assets,device,math,sourceMath);
            var heldBinding=generation.definitions.bladeHeld();
            meshes.prepareHeldModel(heldBinding.model(),heldBinding.baseMaterials(),heldBinding.replacements(),heldBinding.additions());
            particles=new NativeSolarMcParticleCollector(generation);
            waterSurfaces=new NativeSolarMcWaterSurfaceReceiver(device);
            waterSurfaces.prepare();
            eventParticles=new NativeSolarMcEventParticleRenderer(assets,device,particles.sourceRaster(),math);
            legacyEventParticles=new NativeSolarMcLegacyEventRenderer();
            thermiteGround=new NativeThermiteGroundProjection(assets,device,particles.sourceRaster());
            wellGround=new NativeWellFieldProjection(assets,device,particles.sourceRaster());
            fistsProjections=new NativeFistsSurfaceProjectionRenderer(assets,device,particles.sourceRaster());
            riftGround=new NativeSolarRiftFieldProjection(assets,device,particles.sourceRaster());
            screens=new NativeSolarMcScreenRenderer(assets,device,math,generation.screenPrograms);
            feedback=new NativeSolarMcColourFeedback(assets,device,math,sourceMath);
            NativeHunterSolarKnifeHeldSource.install(generation.definitions.knifeHeld());
            var resources=new NativeSolarGrenadeFactory.Resources(assets,sourceMath,math,flares,auxiliaries);
            NativeSolarGrenadeFactory.installComplete(resources);
            NativeThermiteGrenadePresentation.install(resources);
            NativeFusionGrenadePresentation.install(resources);
            NativeIncendiaryGrenadePresentation.install(resources);
            NativeHealingGrenadePresentation.install(resources);
            NativeSwarmGrenadePresentation.install(resources,generation.swarmGate);
            NativeTripmineGrenadePresentation.install(resources);
            NativeFireboltGrenadePresentation.install(resources);
            NativeThrowingHammerPresentation.install(resources);
            NativeProximityKnifePresentation.install(resources);
            NativeHunterSolarKnifePresentation.install(resources);
            NativeBarricadePresentation.configureMcInputs(new NativeBarricadePresentation.McInputs(1,1,0,0));
            NativeBarricadePresentation.install(resources);
            NativeSolarWarlockMeleePresentation.install(resources);
            NativeHammerStrikePresentation.install(resources,meshes);
            NativeHammerOfSolPresentation.install(resources);
            NativeHammerOfSolHeldSource.install(resources);
            NativeBurningMaulHeldSource.install(resources);
            NativeHunterGoldenHeldSource.install(resources);
            NativeHunterGoldenFxPresentation.install(resources);
            NativeHunterGoldenActivationPresentation.install(resources);
            NativeGoldenProjectilePresentation.install(resources);
            NativeBladeBarrageFxPresentation.install(resources,meshes);
            NativeDaybreakHeldSource.install(resources,meshes);
            NativeStormsEdgeHeldSource.install(resources,generation.stormHeld);
            NativeArcStaffHeldSource.install(resources,meshes,generation.staffBinding);
            NativeDaybreakFxPresentation.install(resources,generation.daybreakHeldLight);
            NativeWellOfRadiancePresentation.install(resources,meshes);
            NativeWellOfRadianceParticles.install(resources,meshes);
            NativeSolarRiftPresentation.install(resources);
            NativeStormsEdgeParticlePresentation.install(resources,generation.stormParticles);
            NativeArcFlashbangPresentation.install(resources);
            NativeArcLightningPresentation.install(resources);
            NativeArcGrenadePhases.graphics(resources);
            NativeArcPulsePresentation.install(resources);
            NativeThundercrashStartPresentation.install(resources,generation.definitions.thunder(),generation.definitions.thunderAudio());
            var fistsResources=resources;
            NativeFistsHostFacts.install(fistsResources,new NativeFistsCompleteBindings(fistsResources));
            NativeFistsStartPresentation.install(fistsResources);
            NativeArcboltPresentation.install(resources);
            NativeArcStaffEnergyPresentation.install(resources);
            for(var material:NativeArcStaffEnergyScene.materialDependencies())meshes.prepareSourceMaterial(material);
            NativeSongOfFlamePresentation.install(resources,meshes);
            NativeBurningMaulPresentation.install(resources);
            meshes.preparePalettes();
        }
        /** Empty source families own no mutable per-frame container. */
        private static <K,V> Map<K,V> framesFor(java.util.Collection<?> owners){
            return owners.isEmpty()?Map.of():new IdentityHashMap<>();
        }
        @Override public float length(float x,float y,float z){
            return NativeFistsWholeParticleInputs.sourceLength(fistsSourceMath,x,y,z);
        }
        void prepareFistsFrame(float partial){
            NativeFistsPlayerParentChannels.actualWorldFrame(partial,fistsSourceMath,this);
            NativeFistsHostFacts.worldFrame(partial);
        }
        @NativeRenderLayout.FrameEntry
        void render(RenderLevelStageEvent event) throws IOException {
            if(closed)throw new IllegalStateException("Retired complete grenade renderer");
            if(pending!=null||pendingEmpty)throw new IllegalStateException("The previous grenade frame did not reach final composition");
            var mc=Minecraft.getInstance();var casts=NativeSolarGrenadeFactory.liveCasts();
            float thermitePartial=event.getPartialTick().getGameTimeDeltaPartialTick(false);
            var thermites=NativeThermiteGrenadePresentation.liveCasts(thermitePartial);
            var fusions=NativeFusionGrenadePresentation.liveCasts(thermitePartial);
            var incendiaries=NativeIncendiaryGrenadePresentation.liveCasts(thermitePartial);
            var firebolts=NativeFireboltGrenadePresentation.liveCasts(thermitePartial);
            var healings=NativeHealingGrenadePresentation.liveCasts(thermitePartial);
            var swarms=NativeSwarmGrenadePresentation.liveCasts(thermitePartial);
            var tripmineCasts=NativeTripmineGrenadePresentation.liveCasts(thermitePartial);
            var hammers=NativeThrowingHammerPresentation.liveCasts(thermitePartial);
            var proximityKnives=NativeProximityKnifePresentation.liveCasts(thermitePartial);
            var hunterKnives=NativeHunterSolarKnifePresentation.liveCasts(thermitePartial);
            var goldenFx=NativeHunterGoldenFxPresentation.liveCasts(thermitePartial);
            var goldenActivation=NativeHunterGoldenActivationPresentation.liveCasts(thermitePartial);
            var goldenShots=NativeGoldenProjectilePresentation.liveCasts(thermitePartial);
            var wellFields=NativeWellOfRadiancePresentation.liveFields();
            var wellParticles=NativeWellOfRadianceParticles.liveCasts(thermitePartial,wellFields);
            var riftFields=NativeSolarRiftPresentation.liveCasts(thermitePartial);
            var stormParticles=NativeStormsEdgeParticlePresentation.liveCasts(thermitePartial);
            var flashbangs=NativeArcFlashbangPresentation.liveCasts(thermitePartial);
            var lightnings=NativeArcLightningPresentation.liveCasts(thermitePartial);
            var arcPulses=NativeArcPulsePresentation.liveCasts(thermitePartial);
            var grenades=NativeArcGrenadePhases.particleScenes(thermitePartial,arcPulses);
            var thunderStarts=NativeThundercrashStartPresentation.liveCasts(thermitePartial);
            var fistsStarts=NativeFistsStartPresentation.liveCasts(thermitePartial);
            NativeFistsHostFacts.liveSources(thermitePartial); // Each phase publishes into its own actual paid Cast batch, exactly once.
            var arcbolts=NativeArcboltPresentation.liveCasts(thermitePartial);
            var staffEnergy=NativeArcStaffEnergyPresentation.liveCasts(thermitePartial);
            var songs=NativeSongOfFlamePresentation.liveCasts(thermitePartial);
            var songAuxiliary=NativeSongOfFlamePresentation.worldAuxiliaryCasts(thermitePartial);
            var fistsBodyTargets=NativeFistsBodyMaterialStack.actualTargets();
            List<FistsBodySurface> fistsBodyFrames=fistsBodyTargets.isEmpty()?List.of():new ArrayList<>();
            var daybreakFx=NativeDaybreakFxPresentation.liveCasts(thermitePartial);
            var bladeFx=NativeBladeBarrageFxPresentation.liveCasts(thermitePartial);
            var tripmines=NativeBladeBarrageFxPresentation.withDamageRecipients(tripmineCasts);
            var barricades=NativeBarricadePresentation.liveCasts(thermitePartial);
            var warlocks=NativeSolarWarlockMeleePresentation.liveCasts(thermitePartial);
            var strikes=NativeHammerStrikePresentation.liveCasts(thermitePartial);
            var solarHammers=NativeHammerOfSolPresentation.liveCasts(thermitePartial);
            var mauls=NativeBurningMaulPresentation.liveCasts(thermitePartial);
            Map<NativeTripmineGrenadePresentation.Cast,NativeSolarMcSharedBindings.Frame> tripmineFrames=framesFor(tripmines);
            Map<NativeSwarmGrenadePresentation.Cast,NativeSolarMcSharedBindings.Frame> swarmFrames=framesFor(swarms);
            Map<NativeProximityKnifePresentation.Cast,NativeSolarMcSharedBindings.Frame> proximityFrames=framesFor(proximityKnives);
            Map<NativeSolarRiftPresentation.FieldCast,NativeSolarMcSharedBindings.Frame> riftFieldFrames=framesFor(riftFields);
            Map<NativeSongOfFlamePresentation.Cast,NativeSolarMcSharedBindings.Frame> songFrames=framesFor(songs);
            Map<NativeWellBdcaScene,NativeSolarMcSharedBindings.Frame> wellBodyFrames=framesFor(wellParticles);
            Map<NativeWellOfRadianceParticles.FieldCast,NativeSolarMcSharedBindings.Frame> wellFieldFrames=framesFor(wellParticles);
            Map<NativeBladeBarrageFxPresentation.Cast,NativeSolarMcSharedBindings.Frame> bladeFrames=framesFor(bladeFx);
            Map<NativeArcGrenadeParticles,NativeSolarMcSharedBindings.Frame> grenadeFrames=framesFor(grenades);
            Map<NativeHunterSolarKnifePresentation.Cast,NativeSolarMcSharedBindings.Frame> hunterFrames=framesFor(hunterKnives);
            Map<NativeThrowingHammerPresentation.Cast,NativeSolarMcSharedBindings.Frame> hammerFrames=framesFor(hammers);
            Map<NativeHammerOfSolPresentation.Cast,NativeSolarMcSharedBindings.Frame> solarHammerFrames=framesFor(solarHammers);
            Map<NativeBurningMaulPresentation.Cast,NativeSolarMcSharedBindings.Frame> maulFrames=framesFor(mauls);
            Map<NativeHammerStrikePresentation.Cast,NativeSolarMcSharedBindings.Frame> strikeFrames=framesFor(strikes);
            Map<NativeBarricadePresentation.Cast,NativeSolarMcSharedBindings.Frame> barricadeFrames=framesFor(barricades);
            // A paid Golden prop owns a real held-only frame; no unrelated
            // grenade/VFX cast is required to reach the existing held stages.
            boolean sourceCastsEmpty=casts.isEmpty()&&thermites.isEmpty()&&fusions.isEmpty()&&incendiaries.isEmpty()&&firebolts.isEmpty()&&healings.isEmpty()&&tripmines.isEmpty()&&swarms.isEmpty()&&hammers.isEmpty()&&barricades.isEmpty()&&warlocks.isEmpty()&&strikes.isEmpty()&&proximityKnives.isEmpty()&&hunterKnives.isEmpty()&&goldenFx.isEmpty()&&goldenActivation.isEmpty()&&goldenShots.isEmpty()&&wellParticles.isEmpty()&&riftFields.isEmpty()&&stormParticles.isEmpty()&&flashbangs.isEmpty()&&lightnings.isEmpty()&&grenades.isEmpty()&&arcPulses.isEmpty()&&thunderStarts.isEmpty()&&fistsStarts.isEmpty()&&fistsBodyTargets.isEmpty()&&!NativeFistsHostFacts.hasPendingOrLive()&&arcbolts.isEmpty()&&staffEnergy.isEmpty()&&songs.isEmpty()&&bladeFx.isEmpty()&&daybreakFx.isEmpty()&&solarHammers.isEmpty()&&mauls.isEmpty();
            boolean goldenHeldFrame=NativeHunterGoldenHeldSource.needsFrame(thermitePartial);
            var worldHeld=NativeSkillHeldSourceCapture.current(NativeSkillMeshAssets.View.TP);
            for(var held:worldHeld)if(held.inventoryHash()==com.atlanticpho.destiny2mod.ability.SolarPassives.CRACK){
                goldenHeldFrame=true;
                break;
            }
            boolean bladeHeldFrame=NativeBladeBarrageHeldSource.needsFrame();
            boolean daybreakHeldFrame=NativeDaybreakHeldSource.needsFrame();
            boolean stormHeldFrame=NativeStormsEdgeHeldSource.needsFrame();
            boolean staffHeldFrame=NativeArcStaffHeldSource.needsFrame();
            var songFirstPersonIds=NativeSongOfFlamePresentation.firstPersonIds();
            var retainedParticleIds=new java.util.LinkedHashSet<>(songFirstPersonIds);
            retainedParticleIds.addAll(NativeHunterGoldenFxPresentation.firstPersonIds());
            retainedParticleIds.addAll(NativeHunterGoldenActivationPresentation.firstPersonIds());
            retainedParticleIds.addAll(NativeGoldenProjectilePresentation.firstPersonIds());
            boolean hasFirstPersonParticles=!retainedParticleIds.isEmpty();
            // Camera visibility controls raster submission, not ownership of the GPU particle state.
            NativeArcWarlockBodyEffect.retainOwners(retainedParticleIds);
            var eventRecords=NativeSolarLayerRuntime.sharedEventRecords(event);
            var legacyEvents=NativeSolarLayerRuntime.sharedLegacyEvents(event);
            if(sourceCastsEmpty&&!goldenHeldFrame&&!bladeHeldFrame&&!daybreakHeldFrame&&!stormHeldFrame&&!staffHeldFrame&&!VoidAspectView.relicFrame()&&wellFields.isEmpty()&&!hasFirstPersonParticles&&eventRecords.isEmpty()&&legacyEvents.isEmpty()) {
                // Live allocations were retired on the first empty world frame.
                if(!Double.isNaN(previousSeconds))
                try(var scope=device.beginCompleteSourceScope()){particles.retireAbsent(retainedParticleIds);auxiliaryFlares.retireInstances();}
                else if(particles.hasAbsentOwners(retainedParticleIds)){
                    try(var scope=device.beginCompleteSourceScope()){particles.retireAbsent(retainedParticleIds);}
                }
                previousSeconds=Double.NaN;
                if(commonSpace!=null) {
                    float partial=event.getPartialTick().getGameTimeDeltaPartialTick(false);
                    screens.advanceHistory(NativeSolarMcFrame.historyClip(event,commonSpace),
                            (mc.level.getGameTime()+partial)/20.0f);
                }
                pendingEmpty=true;
                return;
            }
            if(commonSpace==null&&sourceCastsEmpty)commonSpace=new NativeSolarMcSpace(event.getCamera().getPosition(),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            if(commonSpace==null&&NativeFistsHostFacts.hasPendingOrLive())commonSpace=new NativeSolarMcSpace(event.getCamera().getPosition(),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            if(commonSpace==null&&!goldenShots.isEmpty())commonSpace=new NativeSolarMcSpace(goldenShots.getFirst().space().positionToMc(Vec3.ZERO),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            if(commonSpace==null&&!goldenActivation.isEmpty())commonSpace=new NativeSolarMcSpace(goldenActivation.getFirst().space().positionToMc(Vec3.ZERO),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            if(commonSpace==null&&!wellParticles.isEmpty())commonSpace=new NativeSolarMcSpace(wellParticles.getFirst().space().positionToMc(Vec3.ZERO),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            if(commonSpace==null&&!riftFields.isEmpty())commonSpace=new NativeSolarMcSpace(riftFields.getFirst().space().positionToMc(Vec3.ZERO),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            if(commonSpace==null&&!staffEnergy.isEmpty())commonSpace=new NativeSolarMcSpace(staffEnergy.getFirst().space().positionToMc(Vec3.ZERO),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            if(commonSpace==null&&!stormParticles.isEmpty())commonSpace=new NativeSolarMcSpace(stormParticles.getFirst().space().positionToMc(Vec3.ZERO),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            if(commonSpace==null&&!flashbangs.isEmpty())commonSpace=new NativeSolarMcSpace(flashbangs.getFirst().space().positionToMc(Vec3.ZERO),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            if(commonSpace==null&&!lightnings.isEmpty())commonSpace=new NativeSolarMcSpace(lightnings.getFirst().space().positionToMc(Vec3.ZERO),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            if(commonSpace==null&&!grenades.isEmpty())commonSpace=grenades.getFirst().space;
            if(commonSpace==null&&!arcPulses.isEmpty())commonSpace=new NativeSolarMcSpace(arcPulses.getFirst().space().positionToMc(Vec3.ZERO),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            if(commonSpace==null&&!thunderStarts.isEmpty())commonSpace=new NativeSolarMcSpace(thunderStarts.getFirst().space().positionToMc(Vec3.ZERO),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            if(commonSpace==null&&!fistsStarts.isEmpty())commonSpace=new NativeSolarMcSpace(fistsStarts.getFirst().space().positionToMc(Vec3.ZERO),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            if(commonSpace==null&&!fistsBodyTargets.isEmpty())commonSpace=new NativeSolarMcSpace(fistsBodyTargets.getFirst().actualSourceSpace().positionToMc(Vec3.ZERO),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            if(commonSpace==null&&!arcbolts.isEmpty())commonSpace=new NativeSolarMcSpace(arcbolts.getFirst().space().positionToMc(Vec3.ZERO),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            if(commonSpace==null&&!songs.isEmpty())commonSpace=new NativeSolarMcSpace(songs.getFirst().space().positionToMc(Vec3.ZERO),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            if(commonSpace==null&&!bladeFx.isEmpty())commonSpace=new NativeSolarMcSpace(bladeFx.getFirst().space().positionToMc(Vec3.ZERO),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            if(commonSpace==null&&!daybreakFx.isEmpty())commonSpace=new NativeSolarMcSpace(daybreakFx.getFirst().space().positionToMc(Vec3.ZERO),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            if(commonSpace==null)commonSpace=new NativeSolarMcSpace((!casts.isEmpty()?casts.getFirst().space():!thermites.isEmpty()?thermites.getFirst().space():!fusions.isEmpty()?fusions.getFirst().space():!incendiaries.isEmpty()?incendiaries.getFirst().space():!firebolts.isEmpty()?firebolts.getFirst().space():!healings.isEmpty()?healings.getFirst().space():!tripmines.isEmpty()?tripmines.getFirst().space():!swarms.isEmpty()?swarms.getFirst().space():!hammers.isEmpty()?hammers.getFirst().space():!barricades.isEmpty()?barricades.getFirst().space():!warlocks.isEmpty()?warlocks.getFirst().space():!strikes.isEmpty()?strikes.getFirst().space():!proximityKnives.isEmpty()?proximityKnives.getFirst().space():!hunterKnives.isEmpty()?hunterKnives.getFirst().space():!goldenFx.isEmpty()?goldenFx.getFirst().space():!solarHammers.isEmpty()?solarHammers.getFirst().space():mauls.getFirst().space()).positionToMc(Vec3.ZERO),NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            float partial=event.getPartialTick().getGameTimeDeltaPartialTick(false);
            double seconds=(mc.level.getGameTime()+partial)/20.0;
            float delta=Double.isNaN(previousSeconds)?0:(float)Math.max(0,seconds-previousSeconds);
            previousSeconds=Double.isNaN(previousSeconds)?seconds:Math.max(previousSeconds,seconds);
            var target=mc.getMainRenderTarget();
            var worldCamera=NativeSolarMcFrame.snapshot(event);
            var camera=NativeSolarMcFrame.capture(worldCamera,commonSpace,target.width,target.height);
            var environment=NativeSolarMcFrameBindings.Environment.capture(commonSpace,(float)seconds,delta,partial,1);
            var common=frameBindings.capture(camera,environment);
            Map<NativeSolarChildActors.Node,float[]> nodeOffsets=framesFor(casts);
            // Each family appends one group per cast in its own live list order. Particle
            // order differs (e.g. swarm before firebolt), so each starts at its own range.
            List<NativeSolarMcLightFrame.Group> lightGroups=new ArrayList<>();
            List<NativeSolarMcScreenFrame.View> screenGroups=new ArrayList<>();
            var lightInstances=auxiliaries.lights();var screenInstances=auxiliaries.screens();
            int castsLight=lightGroups.size();
            for(var cast:casts) {
                var offset=commonSpace.offsetFrom(cast.space());
                for(var node:cast.originalNodes())nodeOffsets.put(node,offset);
                // Every source family and the common scene use the same character metric.
                // Shared flares therefore retain their source matrix and need only this origin shift.
                if(cast.space().unitsPerBlock()!=commonSpace.unitsPerBlock())throw new IllegalStateException("Solar cast metric differs from the common scene");
                var castFrame=worldCamera.frame(cast.space(),(float)seconds,delta,frameBindings,camera,partial);
                float scale=cast.space().scaleTo(commonSpace);
                var castLights=new ArrayList<NativeSolarMcAuxScenes.Light>();
                for(var item:lightInstances)if(cast.owns(item.owner()))castLights.add(item);
                lightGroups.add(new NativeSolarMcLightFrame.Group(castLights,
                        cast.registry(),castFrame,cast.viewerActor(),offset,List.of(),scale));
                var castScreens=new ArrayList<NativeSolarMcAuxScenes.Screen>();
                for(var item:screenInstances)if(cast.owns(item.owner()))castScreens.add(item);
                screenGroups.add(new NativeSolarMcScreenFrame.View(castScreens,
                        castFrame,cast.viewerActor(),offset,List.of(),scale));
            }

            int thermitesLight=lightGroups.size();
            for(var cast:thermites) {
                var offset=commonSpace.offsetFrom(cast.space());
                var castFrame=worldCamera.frame(cast.space(),(float)seconds,delta,frameBindings,camera,partial);
                float scale=cast.space().scaleTo(commonSpace);
                lightGroups.add(new NativeSolarMcLightFrame.Group(List.of(),cast.registry,castFrame,cast.viewerActor(),offset,cast.lights(),scale));
                screenGroups.add(new NativeSolarMcScreenFrame.View(List.of(),castFrame,cast.viewerActor(),offset,cast.screens(),scale));
            }
            int fusionsLight=lightGroups.size();
            for(var cast:fusions) {
                var offset=commonSpace.offsetFrom(cast.space());
                var castFrame=worldCamera.frame(cast.space(),(float)seconds,delta,frameBindings,camera,partial);
                float scale=cast.space().scaleTo(commonSpace);
                lightGroups.add(new NativeSolarMcLightFrame.Group(List.of(),cast.registry,castFrame,cast.viewerActor(),offset,cast.lights(),scale));
                screenGroups.add(new NativeSolarMcScreenFrame.View(List.of(),castFrame,cast.viewerActor(),offset,cast.screens(),scale));
            }
            int incendiariesLight=lightGroups.size();
            for(var cast:incendiaries) {
                var offset=commonSpace.offsetFrom(cast.space());
                var castFrame=worldCamera.frame(cast.space(),(float)seconds,delta,frameBindings,camera,partial);
                float scale=cast.space().scaleTo(commonSpace);
                lightGroups.add(new NativeSolarMcLightFrame.Group(List.of(),cast.registry,castFrame,cast.viewerActor(),offset,cast.lights(),scale));
                screenGroups.add(new NativeSolarMcScreenFrame.View(List.of(),castFrame,cast.viewerActor(),offset,cast.screens(),scale));
            }
            int healingsLight=lightGroups.size();
            for(var cast:healings) {
                var offset=commonSpace.offsetFrom(cast.space());
                var castFrame=worldCamera.frame(cast.space(),(float)seconds,delta,frameBindings,camera,partial);
                float scale=cast.space().scaleTo(commonSpace);
                lightGroups.add(new NativeSolarMcLightFrame.Group(List.of(),cast.registry,castFrame,cast.viewerActor(),offset,cast.lights(),scale));
                screenGroups.add(new NativeSolarMcScreenFrame.View(List.of(),castFrame,cast.viewerActor(),offset,cast.screens(),scale));
            }
            int tripminesLight=lightGroups.size();
            for(var cast:tripmines) {
                var offset=commonSpace.offsetFrom(cast.space());
                var castFrame=worldCamera.frame(cast.space(),(float)seconds,delta,frameBindings,camera,partial);
                float scale=cast.space().scaleTo(commonSpace);
                lightGroups.add(new NativeSolarMcLightFrame.Group(List.of(),cast.registry,castFrame,cast.viewerActor(),offset,cast.lights(),scale));
                screenGroups.add(new NativeSolarMcScreenFrame.View(List.of(),castFrame,cast.viewerActor(),offset,cast.screens(),scale));
            }
            List<NativeArcGrenadeParticles> grenadeAuxiliaries=grenades;
            if(!lightnings.isEmpty()){
                grenadeAuxiliaries=new ArrayList<>(grenades);
                for(var cast:lightnings)grenadeAuxiliaries.add(cast.scene.particles);
            }
            // Select local highlight handling by emitting owner. Unrelated
            // events and shared child sequences can coexist in this frame.
            boolean aspectFrame=false,aspectLight=false;
            boolean preserveHdrHue=false,spectralStreaks=false;
            for(var grenade:grenadeAuxiliaries){
                spectralStreaks|=grenade.sequence()==0x80C391CC;
                boolean arcAspect=grenade.definition.arcAspect();
                aspectFrame|=grenade.aspectOwner;
                if(grenade.auxiliary==null||!grenade.auxiliary.hasLive())continue;
                preserveHdrHue|=grenade.sequence()==0x80C356CE;
                var castFrame=worldCamera.timedFrame(commonSpace,grenade.space,(float)seconds,delta,frameBindings,camera,partial);
                var offset=castFrame.camera().offsetToCommon();
                float scale=grenade.space.scaleTo(commonSpace);
                // Both the vortex and the pickup lights decode roughness from
                // length(2*normal-1)*4-3. A unit MC normal turns stone into a
                // mirror. Keep the original light intensity and model normals.
                var lightsForPhase=grenade.auxiliary.lights();
                aspectLight|=grenade.aspectOwner&&!lightsForPhase.isEmpty();
                var roughMaterials=switch(grenade.sequence()){
                    case 0x80C356CE -> VORTEX_SURFACE_LIGHTS;
                    case 0x80C35AED -> RELIC_SURFACE_LIGHTS;
                    case 0x80D91B18,0x80C33513,0x80C33538,0x80C33557,0x80C33575,0x80C3400A,
                            0x80C340AE,0x80C336EB -> SOUL_SURFACE_LIGHTS;
                    default -> java.util.Set.<String>of();
                };
                lightGroups.add(new NativeSolarMcLightFrame.Group(List.of(),grenade.registry,castFrame,grenade.viewerActor(),
                        // Arc aspect and Stasis Work33 pixel programs decode
                        // 4*length(2*rgb-1)-3, including shared light materials.
                        offset,lightsForPhase,scale,arcAspect||grenade.definition.stasisLights()||!roughMaterials.isEmpty(),roughMaterials));
                screenGroups.add(new NativeSolarMcScreenFrame.View(List.of(),castFrame,grenade.viewerActor(),offset,grenade.auxiliary.screens(),scale,grenade.inventory));
            }
            int fireboltsLight=lightGroups.size();
            for(var cast:firebolts) {
                var offset=commonSpace.offsetFrom(cast.space());
                var castFrame=worldCamera.frame(cast.space(),(float)seconds,delta,frameBindings,camera,partial);
                float scale=cast.space().scaleTo(commonSpace);
                lightGroups.add(new NativeSolarMcLightFrame.Group(List.of(),cast.registry,castFrame,cast.viewerActor(),offset,cast.lights(),scale));
                screenGroups.add(new NativeSolarMcScreenFrame.View(List.of(),castFrame,cast.viewerActor(),offset,cast.screens(),scale));
            }
            int swarmsLight=lightGroups.size();
            for(var cast:swarms) {
                var offset=commonSpace.offsetFrom(cast.space());
                var castFrame=worldCamera.frame(cast.space(),(float)seconds,delta,frameBindings,camera,partial);
                float scale=cast.space().scaleTo(commonSpace);
                lightGroups.add(new NativeSolarMcLightFrame.Group(List.of(),cast.registry,castFrame,cast.viewerActor(),offset,cast.lights(),scale,true));
                screenGroups.add(new NativeSolarMcScreenFrame.View(List.of(),castFrame,cast.viewerActor(),offset,cast.screens(),scale));
            }
            int hammersLight=lightGroups.size();
            for(var cast:hammers){
                var offset=commonSpace.offsetFrom(cast.space());
                var castFrame=worldCamera.frame(cast.space(),(float)seconds,delta,frameBindings,camera,partial);
                float scale=cast.space().scaleTo(commonSpace);
                // These five admitted Work33 lights read t0=3:18 and decode
                // normal length as specular width (len*4-3), like A5A756.
                // D90463 even owns the identical original Pixel program.
                lightGroups.add(new NativeSolarMcLightFrame.Group(List.of(),cast.registry,castFrame,cast.viewerActor(),offset,cast.lights(),scale,true,
                        java.util.Set.of("80C38B9D","80D9020E","80C38BD4","80D90463")));
                screenGroups.add(new NativeSolarMcScreenFrame.View(List.of(),castFrame,cast.viewerActor(),offset,cast.screens(),scale));
            }
            int proximityKnivesLight=lightGroups.size();
            for(var cast:proximityKnives){
                var offset=commonSpace.offsetFrom(cast.space());
                var castFrame=worldCamera.frame(cast.space(),(float)cast.frameSeconds(seconds),cast.frameDeltaSeconds(delta),frameBindings,camera,partial);
                float scale=cast.space().scaleTo(commonSpace);
                lightGroups.add(new NativeSolarMcLightFrame.Group(List.of(),cast.registry,castFrame,cast.viewerActor(),offset,cast.lights(),scale));
                screenGroups.add(new NativeSolarMcScreenFrame.View(List.of(),castFrame,cast.viewerActor(),offset,cast.screens(),scale));
            }
            int hunterKnivesLight=lightGroups.size();
            for(var cast:hunterKnives){
                var offset=commonSpace.offsetFrom(cast.space());
                var castFrame=worldCamera.frame(cast.space(),(float)cast.frameSeconds(seconds),cast.frameDeltaSeconds(delta),frameBindings,camera,partial);
                float scale=cast.space().scaleTo(commonSpace);
                lightGroups.add(new NativeSolarMcLightFrame.Group(List.of(),cast.registry,castFrame,cast.viewerActor(),offset,cast.lights(),scale));
                screenGroups.add(new NativeSolarMcScreenFrame.View(List.of(),castFrame,cast.viewerActor(),offset,cast.screens(),scale));
            }
            int goldenFxLight=lightGroups.size();
            for(var cast:goldenFx){
                var offset=commonSpace.offsetFrom(cast.space());
                var castFrame=worldCamera.frame(cast.space(),(float)cast.frameSeconds(seconds),cast.frameDeltaSeconds(delta),frameBindings,camera,partial);
                float scale=cast.space().scaleTo(commonSpace);
                lightGroups.add(new NativeSolarMcLightFrame.Group(List.of(),cast.registry,castFrame,cast.viewerActor(),offset,cast.lights(),scale));
                screenGroups.add(new NativeSolarMcScreenFrame.View(List.of(),castFrame,cast.viewerActor(),offset,cast.screens(),scale));
            }
            int bladeFxLight=lightGroups.size();
            for(var cast:bladeFx){
                var offset=commonSpace.offsetFrom(cast.space());
                var castFrame=worldCamera.frame(cast.space(),(float)cast.frameSeconds(seconds),cast.frameDeltaSeconds(delta),frameBindings,camera,partial);
                float scale=cast.space().scaleTo(commonSpace);
                lightGroups.add(new NativeSolarMcLightFrame.Group(List.of(),cast.registry,castFrame,cast.viewerActor(),offset,cast.lights(),scale));
                screenGroups.add(new NativeSolarMcScreenFrame.View(List.of(),castFrame,cast.viewerActor(),offset,cast.screens(),scale));
            }
            int riftFieldsLight=lightGroups.size();
            for(var cast:riftFields){
                var offset=commonSpace.offsetFrom(cast.space());
                var castFrame=worldCamera.frame(cast.space(),(float)cast.frameSeconds(seconds),cast.frameDeltaSeconds(delta),frameBindings,camera,partial);
                float scale=cast.space().scaleTo(commonSpace);
                // All four exact original Rift PS read3:18 and decode4*normalLength-3.
                lightGroups.add(new NativeSolarMcLightFrame.Group(List.of(),cast.registry,castFrame,cast.viewerActor(),offset,cast.lights(),scale,true,
                        java.util.Set.of("80C36D21","80C32BF8","80C32BFA","80C32BE0")));
                screenGroups.add(new NativeSolarMcScreenFrame.View(List.of(),castFrame,cast.viewerActor(),offset,cast.screens(),scale,cast.inventoryHash()));
            }
            for(var raw:wellParticles){
                if(!(raw instanceof NativeWellOfRadianceParticles.FieldCast cast))continue;
                var emitted=cast.lights();
                if(emitted.isEmpty())continue;
                var castFrame=worldCamera.timedFrame(commonSpace,cast.space(),(float)cast.frameSeconds(seconds),cast.frameDeltaSeconds(delta),frameBindings,camera,partial);
                var offset=castFrame.camera().offsetToCommon();
                // Both original PS decode the shared normal length as4L-3,
                // matching the existing rough-MC surface contract. Its target
                // preserves native models' authored normal magnitude verbatim.
                lightGroups.add(new NativeSolarMcLightFrame.Group(List.of(),cast.registry,castFrame,cast.viewerActor(),offset,emitted,cast.space().scaleTo(commonSpace),true,
                        java.util.Set.of("80C2F783","80C2F78A")));
            }
            for(var raw:wellParticles){
                if(!(raw instanceof NativeWellBdcaScene cast))continue;
                var castFrame=worldCamera.timedFrame(commonSpace,cast.space(),(float)cast.frameSeconds(seconds),cast.frameDeltaSeconds(delta),frameBindings,camera,partial);
                var offset=castFrame.camera().offsetToCommon();
                float scale=cast.space().scaleTo(commonSpace);
                lightGroups.add(new NativeSolarMcLightFrame.Group(List.of(),cast.registry,castFrame,cast.viewerActor(),offset,cast.lights(),scale));
                screenGroups.add(new NativeSolarMcScreenFrame.View(List.of(),castFrame,cast.viewerActor(),offset,cast.screens(),scale));
            }
            for(var cast:songAuxiliary){
                var emitted=cast.lights();
                if(emitted.isEmpty())continue;
                var castFrame=worldCamera.timedFrame(commonSpace,cast.space(),(float)cast.frameSeconds(seconds),cast.frameDeltaSeconds(delta),frameBindings,camera,partial);
                var offset=castFrame.camera().offsetToCommon();
                lightGroups.add(new NativeSolarMcLightFrame.Group(List.of(),cast.registry,castFrame,cast.viewerActor(),offset,emitted,cast.space().scaleTo(commonSpace)));
            }
            int daybreakFxLight=lightGroups.size();
            for(var cast:daybreakFx){
                var offset=commonSpace.offsetFrom(cast.space());
                var castFrame=worldCamera.frame(cast.space(),(float)cast.frameSeconds(seconds),cast.frameDeltaSeconds(delta),frameBindings,camera,partial);
                float scale=cast.space().scaleTo(commonSpace);
                lightGroups.add(new NativeSolarMcLightFrame.Group(List.of(),cast.registry,castFrame,cast.viewerActor(),offset,cast.lights(),scale));
                screenGroups.add(new NativeSolarMcScreenFrame.View(List.of(),castFrame,cast.viewerActor(),offset,cast.screens(),scale));
            }
            int barricadesLight=lightGroups.size();
            for(var cast:barricades){
                var offset=commonSpace.offsetFrom(cast.space());
                var castFrame=worldCamera.frame(cast.space(),(float)seconds,delta,frameBindings,camera,partial);
                float scale=cast.space().scaleTo(commonSpace);
                lightGroups.add(new NativeSolarMcLightFrame.Group(List.of(),cast.registry,castFrame,cast.viewerActor(),offset,cast.lights(),scale));
                screenGroups.add(new NativeSolarMcScreenFrame.View(List.of(),castFrame,cast.viewerActor(),offset,cast.screens(),scale,cast.placed.inventoryHash()));
            }
            int warlocksLight=lightGroups.size();
            for(var cast:warlocks){
                var offset=commonSpace.offsetFrom(cast.space());
                var castFrame=worldCamera.frame(cast.space(),(float)cast.frameSeconds(seconds),cast.frameDeltaSeconds(delta),frameBindings,camera,partial);
                float scale=cast.space().scaleTo(commonSpace);
                lightGroups.add(new NativeSolarMcLightFrame.Group(List.of(),cast.registry,castFrame,cast.viewerActor(),offset,cast.lights(),scale));
                screenGroups.add(new NativeSolarMcScreenFrame.View(List.of(),castFrame,cast.viewerActor(),offset,cast.screens(),scale));
            }
            int goldenActivationLight=lightGroups.size();
            for(var cast:goldenActivation){
                var offset=commonSpace.offsetFrom(cast.space());
                var castFrame=worldCamera.frame(cast.space(),(float)cast.frameSeconds(seconds),cast.frameDeltaSeconds(delta),frameBindings,camera,partial);
                float scale=cast.space().scaleTo(commonSpace);
                lightGroups.add(new NativeSolarMcLightFrame.Group(List.of(),cast.registry,castFrame,cast.viewerActor(),offset,cast.lights(),scale));
                screenGroups.add(new NativeSolarMcScreenFrame.View(List.of(),castFrame,cast.viewerActor(),offset,cast.screens(),scale));
            }
            int solarHammersLight=lightGroups.size();
            for(var cast:solarHammers){
                var offset=commonSpace.offsetFrom(cast.space());
                var castFrame=worldCamera.frame(cast.space(),(float)cast.frameSeconds(seconds),cast.frameDeltaSeconds(delta),frameBindings,camera,partial);
                float scale=cast.space().scaleTo(commonSpace);
                lightGroups.add(new NativeSolarMcLightFrame.Group(List.of(),cast.registry,castFrame,cast.viewerActor(),offset,cast.lights(),scale));
                screenGroups.add(new NativeSolarMcScreenFrame.View(List.of(),castFrame,cast.viewerActor(),offset,cast.screens(),scale));
            }
            int maulsLight=lightGroups.size();
            for(var cast:mauls){
                var offset=commonSpace.offsetFrom(cast.space());
                var castFrame=worldCamera.frame(cast.space(),(float)cast.frameSeconds(seconds),cast.frameDeltaSeconds(delta),frameBindings,camera,partial);
                float scale=cast.space().scaleTo(commonSpace);
                lightGroups.add(new NativeSolarMcLightFrame.Group(List.of(),cast.registry,castFrame,cast.viewerActor(),offset,cast.lights(),scale));
                screenGroups.add(new NativeSolarMcScreenFrame.View(List.of(),castFrame,cast.viewerActor(),offset,cast.screens(),scale));
            }
            int strikesLight=lightGroups.size();
            for(var cast:strikes){
                var offset=commonSpace.offsetFrom(cast.space());
                var castFrame=worldCamera.frame(cast.space(),(float)seconds,delta,frameBindings,camera,partial);
                float scale=cast.space().scaleTo(commonSpace);
                lightGroups.add(new NativeSolarMcLightFrame.Group(List.of(),cast.registry,castFrame,cast.viewerActor(),offset,cast.lights(),scale));
                screenGroups.add(new NativeSolarMcScreenFrame.View(List.of(),castFrame,cast.viewerActor(),offset,cast.screens(),scale));
            }
            int thunderStartsLight=lightGroups.size();
            for(var cast:thunderStarts){
                var offset=commonSpace.offsetFrom(cast.space());
                var castFrame=worldCamera.frame(cast.space(),(float)cast.frameSeconds(seconds),cast.frameDeltaSeconds(delta),frameBindings,camera,partial);
                int viewer=cast.owner==Minecraft.getInstance().getCameraEntity()?cast.owner.getId():-1;
                float scale=cast.space().scaleTo(commonSpace);
                lightGroups.add(new NativeSolarMcLightFrame.Group(List.of(),cast.registry,castFrame,viewer,offset,cast.lights(),scale));
                screenGroups.add(new NativeSolarMcScreenFrame.View(List.of(),castFrame,viewer,offset,cast.screens(),scale));
            }
            int fistsStartsLight=lightGroups.size();
            for(var cast:fistsStarts){
                var offset=commonSpace.offsetFrom(cast.space());
                var castFrame=worldCamera.frame(cast.space(),(float)cast.frameSeconds(seconds),cast.frameDeltaSeconds(delta),frameBindings,camera,partial);
                int viewer=cast.owner==Minecraft.getInstance().getCameraEntity()?cast.owner.getId():-1;
                var ownedLights=new ArrayList<NativeSolarMcLightFrame.Input>(cast.scene.lights());ownedLights.addAll(NativeFistsHostFacts.lights(cast));
                var ownedScreens=new ArrayList<NativeSolarMcScreenFrame.Input>();
                cast.scene.screens(ownedScreens);
                NativeFistsHostFacts.screens(cast,ownedScreens);
                float scale=cast.space().scaleTo(commonSpace);
                lightGroups.add(new NativeSolarMcLightFrame.Group(List.of(),cast.registry,castFrame,viewer,offset,ownedLights,scale));
                screenGroups.add(new NativeSolarMcScreenFrame.View(List.of(),castFrame,viewer,offset,ownedScreens,scale));
            }
            try(var scope=device.beginCompleteSourceScope()) {
                targets.capture(camera);
                var lightGrid=lights.prepareGrid(lightGroups,common,mc.options.getCameraType().isFirstPerson(),
                        NativeSolarMcLightFrame.GridSettings.forMcSpace(commonSpace),targets);
                var sky=atmosphere.capture(common,targets);
                var commonShared=sharedBindings.bind(common,sky.resources(),lightGrid,new float[3],sky.advancedRows(),sky.transparentScalars());
                var projectionSpace=commonSpace;
                NativeFistsSurfaceProjectionRenderer.ActualFrames actualFistsProjectionFrames=null;
                float[] projectionViewport=null;
                if(NativeFistsHostFacts.surfacePool().hasStamps()){
                    projectionViewport=new float[52];
                    projectionViewport[48]=targets.width();projectionViewport[49]=targets.height();
                    projectionViewport[50]=1f/targets.width();projectionViewport[51]=1f/targets.height();
                    var projectionFrames=new IdentityHashMap<NativeFistsSurfaceProjection.ActualHost,NativeSolarMcSharedBindings.Frame>();
                    java.util.function.Function<NativeFistsSurfaceProjection.ActualHost,NativeSolarMcSharedBindings.Frame> project=actual->{
                        var space=actual.space();
                        var offset=projectionSpace.offsetFrom(space);
                        var localFrame=worldCamera.frame(space,(float)seconds,delta,frameBindings,camera,partial);
                        return sharedBindings.bind(localFrame,sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),space.scaleTo(projectionSpace));
                    };
                    actualFistsProjectionFrames=host->projectionFrames.computeIfAbsent(host,project);
                }
                Map<NativeSolarGrenadeFactory.Cast,NativeSolarMcSharedBindings.Frame> sharedFrames=framesFor(casts);
                Map<NativeThermiteGrenadePresentation.Cast,NativeSolarMcSharedBindings.Frame> thermiteFrames=framesFor(thermites);
                List<NativeSolarMcParticleCollector.View> particleGroups=new ArrayList<>();
                for(var cast:casts) {
                    var group=lightGroups.get(castsLight++);
                    var offset=group.offsetToCommon();
                    var shared=sharedBindings.bind(group.castFrame(),sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),group.scaleToCommon());
                    sharedFrames.put(cast,shared);meshes.opaque(cast,shared,targets,targets.scene());
                    particleGroups.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                }
                for(var cast:thermites) {
                    var group=lightGroups.get(thermitesLight++);
                    var offset=group.offsetToCommon();
                    var shared=sharedBindings.bind(group.castFrame(),sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),group.scaleToCommon());
                    thermiteFrames.put(cast,shared);
                    particleGroups.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                }
                for(var cast:fusions) {
                    var group=lightGroups.get(fusionsLight++);
                    var offset=group.offsetToCommon();
                    var shared=sharedBindings.bind(group.castFrame(),sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),group.scaleToCommon());
                    particleGroups.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                }
            for(var cast:incendiaries) {
                    var group=lightGroups.get(incendiariesLight++);
                    var offset=group.offsetToCommon();
                    var shared=sharedBindings.bind(group.castFrame(),sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),group.scaleToCommon());
                    particleGroups.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                }
            for(var cast:healings) {
                    var group=lightGroups.get(healingsLight++);
                    var offset=group.offsetToCommon();
                    var shared=sharedBindings.bind(group.castFrame(),sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),group.scaleToCommon());
                    particleGroups.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                }
            for(var cast:tripmines) {
                    var group=lightGroups.get(tripminesLight++);
                    var offset=group.offsetToCommon();
                    var shared=sharedBindings.bind(group.castFrame(),sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),group.scaleToCommon());
                    meshes.rigidTripmine(cast,shared,targets,targets.scene(),false);
                    tripmineFrames.put(cast,shared);
                    particleGroups.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                }
            for(var cast:swarms) {
                    var group=lightGroups.get(swarmsLight++);
                    var offset=group.offsetToCommon();
                    var shared=sharedBindings.bind(group.castFrame(),sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),group.scaleToCommon());
                    meshes.rigidSwarm(cast,shared,targets,targets.scene(),false);
                    swarmFrames.put(cast,shared);
                    particleGroups.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                }
                for(var cast:firebolts) {
                    var group=lightGroups.get(fireboltsLight++);
                    var offset=group.offsetToCommon();
                    var shared=sharedBindings.bind(group.castFrame(),sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),group.scaleToCommon());
                    particleGroups.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                }
                for(var cast:hammers){
                    var group=lightGroups.get(hammersLight++);
                    var offset=group.offsetToCommon();
                    var shared=sharedBindings.bind(group.castFrame(),sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),group.scaleToCommon());
                    NativeThrowingHammerRigidRenderer.frame(cast,meshes,shared,targets,targets.scene(),false);
                    hammerFrames.put(cast,shared);particleGroups.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                }
                for(var cast:proximityKnives){
                    var group=lightGroups.get(proximityKnivesLight++);
                    var offset=group.offsetToCommon();
                    var shared=sharedBindings.bind(group.castFrame(),sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),group.scaleToCommon());
                    NativeProximityKnifeRigidRenderer.frame(cast,meshes,shared,targets,targets.scene(),false);
                    proximityFrames.put(cast,shared);particleGroups.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                }
                for(var cast:hunterKnives){
                    var group=lightGroups.get(hunterKnivesLight++);
                    var offset=group.offsetToCommon();
                    var shared=sharedBindings.bind(group.castFrame(),sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),group.scaleToCommon());

                    NativeHunterSolarKnifeRigidRenderer.frame(cast,meshes,shared,targets,targets.scene(),false);
                    hunterFrames.put(cast,shared);particleGroups.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                }
                for(var cast:goldenFx){
                    var group=lightGroups.get(goldenFxLight++);
                    var offset=group.offsetToCommon();
                    var shared=sharedBindings.bind(group.castFrame(),sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),group.scaleToCommon());
                    particleGroups.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                }
                for(var cast:goldenActivation){
                    var group=lightGroups.get(goldenActivationLight++);
                    var offset=group.offsetToCommon();
                    var shared=sharedBindings.bind(group.castFrame(),sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),group.scaleToCommon());
                    particleGroups.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                }
                for(var cast:goldenShots){
                    var offset=commonSpace.offsetFrom(cast.space());
                    var castFrame=worldCamera.frame(cast.space(),(float)cast.frameSeconds(seconds),cast.frameDeltaSeconds(delta),frameBindings,camera,partial);
                    var shared=sharedBindings.bind(castFrame,sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),cast.space().scaleTo(commonSpace));
                    particleGroups.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                }
                for(var cast:riftFields){
                    var group=lightGroups.get(riftFieldsLight++);
                    var offset=group.offsetToCommon();
                    var shared=sharedBindings.bind(group.castFrame(),sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),group.scaleToCommon());
                    riftFieldFrames.put(cast,shared);particleGroups.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                }
                for(var cast:staffEnergy){
                    var offset=commonSpace.offsetFrom(cast.space());
                    var castFrame=worldCamera.frame(cast.space(),(float)cast.frameSeconds(seconds),cast.frameDeltaSeconds(delta),frameBindings,camera,partial);
                    var shared=sharedBindings.bind(castFrame,sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),cast.space().scaleTo(commonSpace));
                    particleGroups.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                }
                for(var cast:stormParticles){
                    var offset=commonSpace.offsetFrom(cast.space());
                    var castFrame=worldCamera.frame(cast.space(),(float)cast.frameSeconds(seconds),cast.frameDeltaSeconds(delta),frameBindings,camera,partial);
                    var shared=sharedBindings.bind(castFrame,sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),cast.space().scaleTo(commonSpace));
                    particleGroups.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                }
                for(var cast:flashbangs){
                    var offset=commonSpace.offsetFrom(cast.space());
                    var castFrame=worldCamera.frame(cast.space(),(float)cast.frameSeconds(seconds),cast.frameDeltaSeconds(delta),frameBindings,camera,partial);
                    var shared=sharedBindings.bind(castFrame,sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),cast.space().scaleTo(commonSpace));
                    particleGroups.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                }
                for(var cast:lightnings){
                    var castFrame=worldCamera.timedFrame(commonSpace,cast.space(),(float)cast.frameSeconds(seconds),cast.frameDeltaSeconds(delta),frameBindings,camera,partial);
                    var offset=castFrame.camera().offsetToCommon();
                    var shared=sharedBindings.bind(castFrame,sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),cast.space().scaleTo(commonSpace));
                    particleGroups.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                }
                for(var cast:grenades){
                    if(!cast.particleViewAvailable&&!cast.hasFlightModel())continue;
                    var castFrame=worldCamera.timedFrame(commonSpace,cast.space,(float)cast.frameSeconds(seconds),cast.frameDeltaSeconds(delta),frameBindings,camera,partial);
                    var offset=castFrame.camera().offsetToCommon();
                    var shared=sharedBindings.bind(castFrame,sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),cast.space.scaleTo(commonSpace));
                    if(cast.hasFlightModel())grenadeFrames.put(cast,shared);
                    if(cast.particleViewAvailable)particleGroups.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                }
                for(var cast:arcPulses){
                    var offset=commonSpace.offsetFrom(cast.space());
                    var castFrame=worldCamera.frame(cast.space(),(float)cast.frameSeconds(seconds),cast.frameDeltaSeconds(delta),frameBindings,camera,partial);
                    var shared=sharedBindings.bind(castFrame,sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),cast.space().scaleTo(commonSpace));
                    particleGroups.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                }
                for(var cast:thunderStarts){
                    var group=lightGroups.get(thunderStartsLight++);
                    var offset=group.offsetToCommon();
                    var shared=sharedBindings.bind(group.castFrame(),sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),group.scaleToCommon());
                    particleGroups.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                }
                for(var cast:fistsStarts){
                    var group=lightGroups.get(fistsStartsLight++);
                    var offset=group.offsetToCommon();
                    var shared=sharedBindings.bind(group.castFrame(),sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),group.scaleToCommon());
                    particleGroups.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                }
                for(var bodyTarget:fistsBodyTargets)for(var overlay:NativeFistsBodyMaterialStack.overlaysForActualTarget(bodyTarget)){
                    var space=overlay.target().actualSourceSpace();
                    var castFrame=worldCamera.timedFrame(commonSpace,space,(float)seconds,delta,frameBindings,camera,partial);
                    var offset=castFrame.camera().offsetToCommon();
                    var shared=sharedBindings.bind(castFrame,sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),space.scaleTo(commonSpace));
                    fistsBodyFrames.add(new FistsBodySurface(overlay,shared));
                }
                for(var cast:arcbolts){
                    var offset=commonSpace.offsetFrom(cast.space());
                    var castFrame=worldCamera.frame(cast.space(),(float)cast.frameSeconds(seconds),cast.frameDeltaSeconds(delta),frameBindings,camera,partial);
                    var shared=sharedBindings.bind(castFrame,sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),cast.space().scaleTo(commonSpace));
                    particleGroups.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                }
                for(var cast:wellParticles){
                    var castFrame=worldCamera.timedFrame(commonSpace,cast.space(),(float)cast.frameSeconds(seconds),cast.frameDeltaSeconds(delta),frameBindings,camera,partial);
                    var offset=castFrame.camera().offsetToCommon();
                    var shared=sharedBindings.bind(castFrame,sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),cast.space().scaleTo(commonSpace));
                    if(cast instanceof NativeWellBdcaScene body)wellBodyFrames.put(body,shared);
                    if(cast instanceof NativeWellOfRadianceParticles.FieldCast field)wellFieldFrames.put(field,shared);
                    particleGroups.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                }
                for(var cast:songs){
                    var castFrame=worldCamera.timedFrame(commonSpace,cast.space(),(float)cast.frameSeconds(seconds),cast.frameDeltaSeconds(delta),frameBindings,camera,partial);
                    var offset=castFrame.camera().offsetToCommon();
                    var shared=sharedBindings.bind(castFrame,sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),cast.space().scaleTo(commonSpace));
                    songFrames.put(cast,shared);particleGroups.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                }
                for(var cast:bladeFx){
                    var group=lightGroups.get(bladeFxLight++);
                    var offset=group.offsetToCommon();
                    var shared=sharedBindings.bind(group.castFrame(),sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),group.scaleToCommon());
                    bladeFrames.put(cast,shared);particleGroups.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                }
                for(var cast:daybreakFx){
                    var group=lightGroups.get(daybreakFxLight++);
                    var offset=group.offsetToCommon();
                    var shared=sharedBindings.bind(group.castFrame(),sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),group.scaleToCommon());
                    particleGroups.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                }
                for(var cast:barricades){
                    var group=lightGroups.get(barricadesLight++);
                    var offset=group.offsetToCommon();
                    var shared=sharedBindings.bind(group.castFrame(),sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),group.scaleToCommon());
                    barricadeFrames.put(cast,shared);particleGroups.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                }
                for(var cast:warlocks){
                    var group=lightGroups.get(warlocksLight++);
                    var offset=group.offsetToCommon();
                    var shared=sharedBindings.bind(group.castFrame(),sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),group.scaleToCommon());
                    particleGroups.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                }
                for(var cast:solarHammers){
                    var group=lightGroups.get(solarHammersLight++);
                    var offset=group.offsetToCommon();
                    var shared=sharedBindings.bind(group.castFrame(),sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),group.scaleToCommon());

                    NativeHammerOfSolRigidRenderer.frame(cast,meshes,shared,targets,targets.scene(),false);
                    solarHammerFrames.put(cast,shared);                    particleGroups.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                }
                for(var cast:mauls){
                    var group=lightGroups.get(maulsLight++);
                    var offset=group.offsetToCommon();
                    var shared=sharedBindings.bind(group.castFrame(),sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),group.scaleToCommon());
                    maulFrames.put(cast,shared);
                    particleGroups.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                }
                for(var cast:strikes){
                    var group=lightGroups.get(strikesLight++);
                    var offset=group.offsetToCommon();
                    var shared=sharedBindings.bind(group.castFrame(),sky.resources(),lightGrid,offset,sky.advancedRows(),sky.transparentScalars(),group.scaleToCommon());
                    strikeFrames.put(cast,shared);particleGroups.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                }
                // This is an explicit MC lifecycle input: only a currently
                // deployed, accepted field supplies strength1 to this import.
                // The original sword TFX curve/emission remains unchanged.
                for(var field:wellFields)NativeWellOfRadiancePresentation.render(field,commonSpace,meshes,
                    commonShared,targets,targets.scene(),false,WELL_CHANNELS);
                for(var entry:grenadeFrames.entrySet())entry.getKey().drawFlightModel(meshes,entry.getValue(),targets,targets.scene(),false);
                var props=new ArrayList<>(worldHeld);
                props.addAll(NativeStormsEdgeHeldSource.current());
                VoidAspectView.appendRelics(props);
                for(var held:props)drawHeldProp(held,commonShared,targets.scene(),false);
                for(var body:fistsBodyFrames)if(body.overlay().sourceStage()==0){
                    var overlay=body.overlay();
                    meshes.posedSurfaceSourceOpaque(overlay.target().actualTarget(),overlay.target().actualSourceSpace(),
                        overlay.material(),overlay.inputs(),body.shared(),targets,targets.scene(),false);
                }

                if(actualFistsProjectionFrames!=null)fistsProjections.render(NativeFistsHostFacts.surfacePool(),actualFistsProjectionFrames,targets,targets.scene(),false,projectionViewport);
                // Advance source CPU/GPU records once, then publish world
                // fields before lighting consumes the actual water normals.
                var preparedParticles=particles.prepare(particleGroups,commonShared,targets,delta,retainedParticleIds);
                var particleWorld=particles.worldFields(preparedParticles,commonShared,targets);
                waterSurfaces.frame(particleWorld,Minecraft.getInstance().level,commonSpace,commonShared,targets);

                var lit=targets.scene();
                if(lightGrid.hasLights()){
                    var lightResult=lights.raster(lightGrid,commonShared,targets);
                    lit=targets.createTarget("solar_lit_scene",targets.width(),targets.height(),GL30.GL_RGBA16F);
                    targets.composeWorldLight(targets.scene(),lightResult.diffuse(),lightResult.specular(),lit,aspectLight);
                }

                if(actualFistsProjectionFrames!=null)fistsProjections.render(NativeFistsHostFacts.surfacePool(),actualFistsProjectionFrames,targets,lit,true,projectionViewport);
                for(var cast:casts) {

                    meshes.translucent(cast,sharedFrames.get(cast),targets,lit);
                }
                for(var cast:tripmines){
                    meshes.rigidTripmine(cast,tripmineFrames.get(cast),targets,lit,true);
                    NativeTripmineRecipientSurface.frame(cast,meshes,tripmineFrames.get(cast),targets,lit,false);
                }
                for(var cast:swarms)meshes.rigidSwarm(cast,swarmFrames.get(cast),targets,lit,true);
                for(var cast:hammers)NativeThrowingHammerRigidRenderer.frame(cast,meshes,hammerFrames.get(cast),targets,lit,true);
                for(var cast:proximityKnives)NativeProximityKnifeRigidRenderer.frame(cast,meshes,proximityFrames.get(cast),targets,lit,true);
                for(var entry:grenadeFrames.entrySet())entry.getKey().drawFlightModel(meshes,entry.getValue(),targets,lit,true);
                for(var cast:hunterKnives){NativeHunterSolarKnifeRigidRenderer.frame(cast,meshes,hunterFrames.get(cast),targets,lit,true);}
                for(var cast:solarHammers){NativeHammerOfSolRigidRenderer.frame(cast,meshes,solarHammerFrames.get(cast),targets,lit,true);}
                for(var cast:proximityKnives)for(var overlay:NativeProximityKnifeTargetSurface.overlays(cast)){

                    meshes.posedSurfaceSource(overlay.target(),cast.space(),overlay.material(),overlay.inputs(),proximityFrames.get(cast),targets,lit,false);
                }
                var barricadeSurfaces=barricades.isEmpty()?null:new NativeBarricadeRigidRenderer.Surface[barricades.size()];
                int surfaceIndex=0;
                for(var cast:barricades)barricadeSurfaces[surfaceIndex++]=NativeBarricadeRigidRenderer.surface(cast,meshes,barricadeFrames.get(cast),targets,lit);
                drawStrikeSurfaces(strikes,strikeFrames,lit,false);
                for(var cast:mauls)if(cast.owner instanceof net.minecraft.client.player.AbstractClientPlayer player)
                    for(var overlay:NativeBurningMaulPresentation.bodyOverlays(player))if(overlay.cast()==cast&&overlay.sourceStage()==7){

                        meshes.posedSurfaceSource(player,cast.space(),overlay.material(),overlay.inputs(),maulFrames.get(cast),targets,lit,false);
                    }
                for(var field:wellFields)NativeWellOfRadiancePresentation.render(field,commonSpace,meshes,
                    commonShared,targets,lit,true,WELL_CHANNELS);
                for(var cast:songs)if(cast.paidOwnerBodyActive()){
                    var actualSurface=NativeSongOfFlamePaidBodySurface.mcSurfaceFrame(cast.owner,cast.space(),partial);
                    var overlay=cast.paidOwnerBodyOverlay(actualSurface).orElseThrow();

                    meshes.posedSongPaidSurfaceSource(cast.owner,cast.space(),overlay.material(),overlay.inputs(),songFrames.get(cast),targets,lit,false,
                            actualSurface);
                }
                for(var cast:songs)if(cast.bodyOverlay().isPresent()){
                    var overlay=cast.bodyOverlay().orElseThrow();

                    meshes.posedSurfaceSource(cast.owner,cast.space(),overlay.material(),overlay.inputs(),songFrames.get(cast),targets,lit,false);
                }
                for(var entry:wellBodyFrames.entrySet())for(var overlay:entry.getKey().bodyOverlays())if(overlay.sourceStage()==7){

                    meshes.posedSurfaceSource(entry.getKey().owner,entry.getKey().space(),overlay.material(),overlay.inputs(),entry.getValue(),targets,lit,false);
                }
                for(var cast:bladeFx)for(var overlay:NativeBladeBarrageFxPresentation.bodyOverlays(cast.owner))
                    if(overlay.cast()==cast&&overlay.sourceStage()==7)
                        meshes.posedSurfaceSource(cast.owner,cast.space(),overlay.material(),overlay.inputs(),bladeFrames.get(cast),targets,lit,false);
                for(var body:fistsBodyFrames)if(body.overlay().sourceStage()==7){
                    var overlay=body.overlay();
                    var material=overlay.material();
                    meshes.posedSurfaceSource(overlay.target().actualTarget(),overlay.target().actualSourceSpace(),material,overlay.inputs(),body.shared(),targets,lit,false);
                }
                for(var held:props)drawHeldProp(held,commonShared,lit,true);
                for(var cast:thermites)thermiteGround.render(cast,thermiteFrames.get(cast),targets,lit);

                for(var entry:wellFieldFrames.entrySet())wellGround.render(entry.getKey(),entry.getValue(),targets,lit);

                for(var entry:riftFieldFrames.entrySet())riftGround.render(entry.getKey(),entry.getValue(),targets,lit);
                // Both Rift variants use the same projection path across elements.
                // Resolve before drawing companions and other transparent effects.
                if(!riftFieldFrames.isEmpty()){
                    lit=targets.fieldDisplay(lit);
                }

                var particleResult=particles.renderPrepared(preparedParticles,commonShared,targets,lit,null);
                var scene=particleResult.scene();
                eventParticles.render(eventRecords,commonSpace,commonShared,targets,scene);
                legacyEventParticles.render(legacyEvents,event,targets,scene);
                var distortion=NativeTwilightHeldSource.distortion(commonSpace,meshes,commonShared,targets,particleResult.distortion());
                for(var entry:grenadeFrames.entrySet())
                    distortion=entry.getKey().distortion(meshes,entry.getValue(),targets,distortion);
                for(var entry:wellBodyFrames.entrySet())for(var overlay:entry.getKey().bodyOverlays())if(overlay.sourceStage()==8){

                    distortion=meshes.posedSurfaceSourceDistortion(entry.getKey().owner,entry.getKey().space(),overlay.material(),overlay.inputs(),entry.getValue(),targets,distortion);
                }
                for(var cast:bladeFx)for(var overlay:NativeBladeBarrageFxPresentation.bodyOverlays(cast.owner))
                    if(overlay.cast()==cast&&overlay.sourceStage()==8)
                        distortion=meshes.posedSurfaceSourceDistortion(cast.owner,cast.space(),overlay.material(),overlay.inputs(),bladeFrames.get(cast),targets,distortion);
                for(var cast:mauls)if(cast.owner instanceof net.minecraft.client.player.AbstractClientPlayer player)
                    for(var overlay:NativeBurningMaulPresentation.bodyOverlays(player))if(overlay.cast()==cast&&overlay.sourceStage()==8){

                        distortion=meshes.posedSurfaceSourceDistortion(player,cast.space(),overlay.material(),overlay.inputs(),maulFrames.get(cast),targets,distortion);
                    }
                for(var body:fistsBodyFrames)if(body.overlay().sourceStage()==8){
                    var overlay=body.overlay();
                    var material=overlay.material();
                    distortion=meshes.posedSurfaceSourceDistortion(overlay.target().actualTarget(),overlay.target().actualSourceSpace(),material,overlay.inputs(),body.shared(),targets,distortion);
                }
                surfaceIndex=0;
                for(var cast:barricades)distortion=NativeBarricadeRigidRenderer.distortion(cast,meshes,barricadeSurfaces[surfaceIndex++],targets,distortion);
                var flareFrame=auxiliaryFlares.new Frame(event,commonShared,targets,scene,environment.exposure(),camera.width(),camera.height());
                if(flares.batch().hasLiveInstances()){
                    var flareInputs=flareFrame.inputs();

                    flares.frame(camera,(float)seconds,environment.exposure(),flareInputs,flareInputs,null,
                            node->java.util.Objects.requireNonNull(nodeOffsets.get(node),"A flare has no live owning cast"));
                }
                List<NativeSolarFlares.Owner> completeFistsFlareOwners=fistsStarts.isEmpty()&&thunderStarts.isEmpty()?List.of():new ArrayList<>();
                for(var cast:fistsStarts){completeFistsFlareOwners.add(cast.scene);completeFistsFlareOwners.addAll(NativeFistsHostFacts.flareOwners(cast));}
                for(var cast:thunderStarts)completeFistsFlareOwners.addAll(cast.flares());
                float flareSeconds=(float)seconds;
                var sources=auxiliaryFlares.sources;
                flareFrame.arc(completeFistsFlareOwners,flareSeconds);
                for(var cast:firebolts)for(var phase:cast.phases)flareFrame.grenade(phase.auxiliary,cast.random,flareSeconds);
                for(var grenade:grenadeAuxiliaries)if(grenade.auxiliary!=null)flareFrame.grenade(grenade.auxiliary,grenade.random,flareSeconds);
                for(var cast:healings){
                    for(var phase:cast.phases)flareFrame.collect(phase.auxiliary.flares());
                    flareFrame.cast(cast,sources.healing,cast.random,cast.space(),flareSeconds);
                }
                for(var cast:tripmines)for(var phase:cast.phases)
                    flareFrame.phase(phase,phase.auxiliary.flaresBySource(),sources.tripmine,cast.random,cast.space(),flareSeconds);
                for(var cast:hammers)for(var phase:cast.phases)
                    flareFrame.phase(phase,phase.auxiliary.flaresBySource(),sources.hammer,cast.random,cast.space(),flareSeconds);
                for(var cast:proximityKnives)for(var phase:cast.phases)
                    flareFrame.phase(phase,phase.auxiliary.flaresBySource(),sources.proximity,cast.random,cast.space(),flareSeconds);
                for(var cast:warlocks){
                    for(var phase:cast.phases)flareFrame.collect(phase.auxiliary.flares());
                    flareFrame.cast(cast,sources.warlock,cast.random,cast.space(),flareSeconds);
                }
                for(var cast:solarHammers)for(var phase:cast.phases)
                    flareFrame.phase(phase,phase.auxiliary.flaresBySource(),sources.hammerOfSol,cast.random,cast.space(),(float)cast.frameSeconds(flareSeconds));
                for(var cast:mauls)for(var phase:cast.phases)
                    flareFrame.phase(phase,phase.auxiliary.flaresBySource(),sources.maul,cast.random,cast.space(),(float)cast.frameSeconds(flareSeconds));
                flareFrame.finishGroups();
                flareFrame.activations(daybreakFx,goldenActivation,seconds);
                flareFrame.fields(wellFieldFrames,riftFieldFrames,flareSeconds);
                boolean detail=aspectFrame&&!preserveHdrHue&&!spectralStreaks;
                scene=targets.solarGlare(scene,spectralStreaks,detail);
                var worldParticleIds=new java.util.LinkedHashSet<NativeSolarGrenadeOwner.Identity>();
                for(var view:particleGroups)worldParticleIds.add(view.cast().identity());
                // Transfer this frame's private collections. finishFrame consumes pending once.
                pending=new Pending(common,screenGroups,distortion,particleResult.post(),List.copyOf(casts),sharedFrames,strikes,strikeFrames,commonShared,partial,
                    worldCamera,lightGrid,sky,worldParticleIds,preserveHdrHue);
                var wellBodies=new java.util.ArrayList<WellBodySurface>();
                for(var entry:wellBodyFrames.entrySet())for(var overlay:entry.getKey().bodyOverlays())
                    if(overlay.sourceStage()==7)wellBodies.add(new WellBodySurface(entry.getKey(),overlay,entry.getValue()));
                pendingWellBodies=wellBodies;
                pendingFistsBodies=fistsBodyFrames;
                for(var cast:grenades)if(cast.inventory==2708585276L){
                    scene=targets.fieldDisplay(scene);
                    break;
                }
                targets.present(scene,preserveHdrHue);
            }

        }
        @NativeRenderLayout.FrameEntry
        void finishFrame() throws IOException {
            var frame=pending;
            var wellBodies=pendingWellBodies;pendingWellBodies=List.of();
            var fistsBodies=pendingFistsBodies;pendingFistsBodies=List.of();
            if(frame==null){if(pendingEmpty){pendingEmpty=false;}return;}
            pending=null;
            try(var scope=device.beginCompleteSourceScope()) {
                targets.captureCompletedColour();var scene=targets.scene();
                drawHandProps(frame.heldShared(),scene);
                for(var body:fistsBodies)if(body.overlay().sourceStage()==0&&NativeFistsBodyMaterialStack.isSelected(body.overlay())){
                    var overlay=body.overlay();
                    meshes.posedSurfaceSourceOpaque(overlay.target().actualTarget(),overlay.target().actualSourceSpace(),
                        overlay.material(),overlay.inputs(),body.shared(),targets,scene,true);
                }
                for(var body:wellBodies){

                    meshes.posedSurfaceSource(body.cast().owner,body.cast().space(),body.overlay().material(),body.overlay().inputs(),body.shared(),targets,scene,true);
                }
                for(var body:fistsBodies)if(body.overlay().sourceStage()==7&&NativeFistsBodyMaterialStack.isSelected(body.overlay())){
                    var overlay=body.overlay();
                    var material=overlay.material();
                    meshes.posedSurfaceSource(overlay.target().actualTarget(),overlay.target().actualSourceSpace(),material,overlay.inputs(),body.shared(),targets,scene,true);
                }

                for(var cast:frame.casts())meshes.firstPersonSurface(cast,frame.shared().get(cast),targets,scene);
                drawStrikeSurfaces(frame.strikes(),frame.strikeShared(),scene,true);
                var songHands=NativeSongOfFlamePresentation.firstPersonCasts(frame.partial());
                var goldenHands=NativeHunterGoldenFxPresentation.firstPersonCasts(frame.partial());
                var goldenActivationHands=NativeHunterGoldenActivationPresentation.firstPersonCasts(frame.partial());
                var goldenShots=new ArrayList<NativeGoldenProjectilePresentation.Cast>();
                for(var shot:NativeGoldenProjectilePresentation.firstPersonCasts(frame.partial()))
                    if(!frame.worldParticles().contains(shot.identity()))goldenShots.add(shot);
                List<NativeSolarMcParticleCollector.Raster> latePost=List.of();
                var completedScreens=frame.screens();
                var completedDistortion=frame.distortion();
                for(var body:fistsBodies)if(body.overlay().sourceStage()==8&&NativeFistsBodyMaterialStack.isSelected(body.overlay())){
                    var overlay=body.overlay();
                    var material=overlay.material();
                    completedDistortion=meshes.posedSurfaceSourceDistortion(overlay.target().actualTarget(),overlay.target().actualSourceSpace(),
                        material,overlay.inputs(),body.shared(),targets,completedDistortion,true);
                }
                if(!songHands.isEmpty()||!goldenHands.isEmpty()||!goldenActivationHands.isEmpty()||!goldenShots.isEmpty()){
                    var lateBaseline=targets.createTarget("mc_solar_late_baseline",targets.width(),targets.height(),org.lwjgl.opengl.GL30.GL_RGBA16F);
                    targets.copy(scene,lateBaseline);
                    int goldenCount=goldenHands.size()+goldenActivationHands.size();
                    var views=new java.util.ArrayList<NativeSolarMcParticleCollector.View>(goldenCount+songHands.size()+goldenShots.size());
                    NativeSolarMcLightRenderer.GridView lateGrid=frame.lightGrid();
                    boolean handLights=false;
                    List<NativeSolarMcLightFrame.Group> groups=goldenCount==0?List.of():new ArrayList<>(goldenCount);
                    for(var cast:goldenHands){
                        var offset=commonSpace.offsetFrom(cast.space());
                        var environment=frame.frame().environment().withClock((float)cast.frameSeconds(frame.frame().environment().seconds()),cast.frameDeltaSeconds(frame.frame().environment().deltaSeconds()));
                        var castFrame=frameBindings.capture(NativeSolarMcFrame.capture(frame.worldCamera(),cast.space(),targets.width(),targets.height()),environment);
                        var emitted=cast.lights();
                        handLights|=!emitted.isEmpty();
                        groups.add(new NativeSolarMcLightFrame.Group(List.of(),cast.registry,castFrame,cast.viewerActor(),offset,emitted,cast.space().scaleTo(commonSpace)));
                    }
                    for(var cast:goldenActivationHands){
                        var offset=commonSpace.offsetFrom(cast.space());
                        var environment=frame.frame().environment().withClock((float)cast.frameSeconds(frame.frame().environment().seconds()),cast.frameDeltaSeconds(frame.frame().environment().deltaSeconds()));
                        var castFrame=frameBindings.capture(NativeSolarMcFrame.capture(frame.worldCamera(),cast.space(),targets.width(),targets.height()),environment);
                        var emitted=cast.lights();
                        handLights|=!emitted.isEmpty();
                        groups.add(new NativeSolarMcLightFrame.Group(List.of(),cast.registry,castFrame,cast.viewerActor(),offset,emitted,cast.space().scaleTo(commonSpace)));
                    }
                    if(handLights){
                        var prepared=lights.prepareAdditionalGrid(groups,frame.frame(),true,NativeSolarMcLightFrame.GridSettings.forMcSpace(commonSpace),targets,frame.lightGrid());
                        lateGrid=prepared;
                        var added=lights.raster(prepared,frame.heldShared(),targets);
                        var lit=targets.createTarget("mc_solar_late_lit",targets.width(),targets.height(),GL30.GL_RGBA16F);
                        targets.compose(NativeSolarMcFrameTargets.Composition.LIGHT,scene,added.diffuse(),added.specular(),lit);scene=lit;
                    }
                    int handIndex=0;
                    for(var cast:goldenHands){
                        var group=groups.get(handIndex++);
                        var shared=sharedBindings.bind(group.castFrame(),frame.atmosphere().resources(),lateGrid,group.offsetToCommon(),frame.atmosphere().advancedRows(),frame.atmosphere().transparentScalars(),group.scaleToCommon());
                        views.add(new NativeSolarMcParticleCollector.View(cast,shared,group.offsetToCommon()));
                    }
                    for(var cast:goldenActivationHands){
                        var group=groups.get(handIndex++);
                        var shared=sharedBindings.bind(group.castFrame(),frame.atmosphere().resources(),lateGrid,group.offsetToCommon(),frame.atmosphere().advancedRows(),frame.atmosphere().transparentScalars(),group.scaleToCommon());
                        views.add(new NativeSolarMcParticleCollector.View(cast,shared,group.offsetToCommon()));
                        completedScreens.add(new NativeSolarMcScreenFrame.View(List.of(),group.castFrame(),group.viewerActor(),group.offsetToCommon(),cast.screens(),group.scaleToCommon()));
                    }
                    for(var cast:songHands){
                        var offset=commonSpace.offsetFrom(cast.space());
                        var environment=frame.frame().environment().withClock((float)cast.frameSeconds(frame.frame().environment().seconds()),cast.frameDeltaSeconds(frame.frame().environment().deltaSeconds()));
                        var castFrame=frameBindings.capture(NativeSolarMcFrame.capture(frame.worldCamera(),cast.space(),targets.width(),targets.height()),environment);
                        var shared=sharedBindings.bind(castFrame,frame.atmosphere().resources(),lateGrid,offset,frame.atmosphere().advancedRows(),frame.atmosphere().transparentScalars(),cast.space().scaleTo(commonSpace));
                        if(cast.paidOwnerBodyActive()){
                            var actualSurface=NativeSongOfFlamePaidBodySurface.mcSurfaceFrame(cast.owner,cast.space(),frame.partial());
                            var overlay=cast.paidOwnerBodyOverlay(actualSurface).orElseThrow();

                            meshes.posedSongPaidSurfaceSource(cast.owner,cast.space(),overlay.material(),overlay.inputs(),shared,targets,scene,true,
                                    actualSurface);
                        }
                        if(cast.bodyOverlay().isPresent()){
                            var overlay=cast.bodyOverlay().orElseThrow();

                            meshes.posedSurfaceSource(cast.owner,cast.space(),overlay.material(),overlay.inputs(),shared,targets,scene,true);
                        }
                        views.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                    }
                    for(var cast:goldenShots){
                        var offset=commonSpace.offsetFrom(cast.space());
                        var environment=frame.frame().environment().withClock((float)cast.frameSeconds(frame.frame().environment().seconds()),cast.frameDeltaSeconds(frame.frame().environment().deltaSeconds()));
                        var castFrame=frameBindings.capture(NativeSolarMcFrame.capture(frame.worldCamera(),cast.space(),targets.width(),targets.height()),environment);
                        var shared=sharedBindings.bind(castFrame,frame.atmosphere().resources(),lateGrid,offset,frame.atmosphere().advancedRows(),frame.atmosphere().transparentScalars(),cast.space().scaleTo(commonSpace));
                        views.add(new NativeSolarMcParticleCollector.View(cast,shared,offset));
                    }

                    var result=particles.frame(views,frame.heldShared(),targets,scene,frame.frame().environment().deltaSeconds(),frame.worldParticles(),completedDistortion);
                    scene=result.scene();completedDistortion=result.distortion();latePost=result.post();
                    auxiliaryFlares.hands(goldenActivationHands,frame.worldCamera(),frame.heldShared(),targets,scene,
                            frame.frame().environment().seconds(),frame.frame().environment().exposure());
                    scene=targets.solarGlare(scene,lateBaseline,"mc_solar_late");
                }

                var screenFrame=screens.collect(completedScreens);

                var preScreenScene=scene;
                var screenColour=screenFrame.colour();
                // Shared class scenes also run on other subclasses. Carry the actual
                // winning owner's inventory through screen sorting and weighting.
                long inventory=screenColour==null?0:screenColour.inventory();
                boolean classFlash=(inventory==2209081649L||inventory==2209081648L
                        ||inventory==2722641740L||inventory==2722641741L)&&switch(screenColour.sourceTag()){
                    case 0x80C32B0F,0x80C3316D,0x80C32F3D,0x80C33151,0x80C32F7C,
                         0x80C37CC8,0x80D9031A,0x80D9031B,0x80C38A71,0x80C3BEDD,0x80C38ADE -> true;
                    default -> false;
                };
                // Work23's additive pass can exceed 19x on these paid casts.
                // Restrict the MC display conversion to the winning source owner.
                boolean superFlash=screenColour!=null&&com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket.voidSuper(inventory);
                boolean slamFlash=screenColour!=null&&screenColour.sourceTag()==0x80D906D1&&inventory==2708585276L;
                boolean stormFlash=inventory==2481624867L&&screenColour.sourceTag()==0x80A5B874;
                // These Work23 colour channels reach ~5 in linear HDR. Preserve
                // the original selection and any separate radial channel.
                boolean aspectFlash=screenColour!=null&&switch(screenColour.sourceTag()){
                    case 0x80C328AD -> inventory==1293395728L;
                    case 0x80C3362A -> inventory==1293395729L;
                    // Surge shares these native colour and radial records
                    // with other effects. Only its own screen is an aspect hit.
                    case 0x80D8CB1E -> inventory==1293395730L;
                    case 0x80C38263 -> inventory==4194622037L;
                    default -> false;
                };
                // Crystal birth shares the additive HDR colour path. Preserve its
                // independent radial pass and the original per-instance weights.
                boolean crystalFlash=screenColour!=null&&(NativeArcGrenadePhases.currentDefinitions().stasisScreenOwners.contains(inventory)
                        ||inventory==1399217L&&switch(screenColour.sourceTag()){
                    case 0x80C3BB83,0x80C3BA95,0x80C3D2BF,0x80C3BAD3,
                         0x80C3BEDD,0x80C3A23E,0x80C3D2E3,0x80C3D322,0x80C36506,
                         0x80C3D239,0x80C3D23A,0x80C3D23C,0x80C3D23D,0x80C3D2A9,0x80C3D2AA -> true;
                    default -> false;
                });
                boolean mappedImpact=crystalFlash||aspectFlash||stormFlash||slamFlash||superFlash||classFlash||screenColour!=null&&switch(screenColour.sourceTag()){
                    case 0x80C3DF72,0x80D90618,0x80D9061A,0x80D9063F -> true;
                    default -> false;
                };
                boolean bladeFlash=screenColour!=null
                        &&(screenColour.sourceTag()==0x80A5BE56||screenColour.sourceTag()==0x80A5BE9A);
                // These two existing paths resolve after the full screen chain.
                // All other Work23 screens fit only the additive light, before
                // any unrelated radial blur, colour grade and camera effects.
                scene=screens.render(screenFrame,frame.frame(),targets,scene,completedDistortion,
                        NativeSolarMcScreenCameraSettings.capture(frame.frame()),!mappedImpact&&!bladeFlash);
                // These Work23 records also use the original additive nine-tap
                // screen pass. Resolve its gain before an LDR Minecraft target.
                if(mappedImpact)scene=targets.normalizedScreenHdr(scene,screenColour.colourStrength());
                if(bladeFlash){

                    scene=targets.normalizedScreenHdr(scene,screenColour.colourStrength());
                }
                scene=feedback.frame(screenFrame,frame.frame(),targets,scene,
                        NativeSolarMcColourFeedback.Settings.mc()).colour();
                var radial=screenFrame.radial();
                // Use the same MC visibility composition for the negative/low-LUT
                // part of a flash too. Gain conversion alone can black out the actor.
                if(mappedImpact&&(radial==null||(crystalFlash||aspectFlash||classFlash||superFlash||slamFlash||stormFlash)&&radial.inventory()==inventory)){

                    scene=targets.impactScreenReadability(preScreenScene,scene);
                }
                if(bladeFlash
                        &&(radial==null||radial.sourceTag()==0x80A5BE54)){

                    scene=targets.impactScreenReadability(preScreenScene,scene);
                }
                particles.renderPost(frame.post(),targets,scene);
                if(!latePost.isEmpty())particles.renderPost(latePost,targets,scene);
                targets.present(scene,frame.preserveHdrHue());
            }finally{lights.endFrame();atmosphere.endFrame();}

        }
        private void drawHandProps(NativeSolarMcSharedBindings.Frame shared,NativeSolarMcFrameTargets.Target scene)throws IOException {
            var held=NativeSkillHeldSourceCapture.current(NativeSkillMeshAssets.View.FP);
            if(held.isEmpty())return;
            // Captured projection and origin belong to the individual item. Keep the
            // original opaque-before-transparent order even for overlapping items.
            var passes=new NativeSolarMcSharedBindings.Frame[held.size()];
            var current=shared.values();
            for(int i=0;i<held.size();i++){
                var item=held.get(i);
                var camera=NativeSolarMcFrame.captureHand(commonSpace,targets.width(),targets.height(),item);
                var hand=frameBindings.capture(camera,current.environment());
                passes[i]=shared.withValues(current.withHandView(hand));
                drawHeldProp(item,passes[i],scene,false);
            }
            for(int i=0;i<held.size();i++)drawHeldProp(held.get(i),passes[i],scene,true);
        }

        private void drawHeldProp(NativeSkillHeldSourceCapture.Held held,NativeSolarMcSharedBindings.Frame actual,
                                  NativeSolarMcFrameTargets.Target scene,boolean transparent)throws IOException {
            if(held.inventoryHash()==NativeTwilightHeldSource.INVENTORY)
                NativeTwilightHeldSource.render(held,commonSpace,meshes,actual,targets,scene,transparent);
            else if(NativeThrowingHammerHeldSource.supports(held.inventoryHash()))
                NativeThrowingHammerHeldSource.render(held,commonSpace,meshes,actual,targets,scene,transparent);
            else if(NativeHammerOfSolHeldSource.supports(held.inventoryHash()))
                NativeHammerOfSolHeldSource.render(held,commonSpace,meshes,actual,targets,scene,transparent);
            else if(NativeBurningMaulHeldSource.supports(held.inventoryHash()))
                NativeBurningMaulHeldSource.render(held,commonSpace,meshes,actual,targets,scene,transparent);
            else if(held.inventoryHash()==com.atlanticpho.destiny2mod.ability.SolarPassives.CRACK){
                meshes.heldGoldenSource(NativeHunterGoldenPalette.BIND,held.sourceTime(),GOLDEN_ORIGIN,java.util.Map.of(),
                    actual,targets,scene,transparent,
                    NativeHunterGoldenFpUnits.sourceModelToSourceWorld(held,commonSpace),false);
            }
            else if(NativeHunterGoldenHeldSource.supports(held.inventoryHash()))
                NativeHunterGoldenHeldSource.render(held,commonSpace,meshes,actual,targets,scene,transparent);
            else if(NativeBladeBarrageHeldSource.supports(held.inventoryHash()))
                NativeBladeBarrageHeldSource.render(held,commonSpace,meshes,actual,targets,scene,transparent);
            else if(NativeStormsEdgeHeldSource.supports(held.inventoryHash()))
                NativeStormsEdgeHeldSource.render(held,commonSpace,meshes,actual,targets,scene,transparent);
            else if(NativeArcStaffHeldSource.supports(held.inventoryHash()))
                NativeArcStaffHeldSource.render(held,commonSpace,meshes,actual,targets,scene,transparent);
            else if(NativeDaybreakHeldSource.supports(held.inventoryHash()))
                NativeDaybreakHeldSource.render(held,commonSpace,meshes,actual,targets,scene,transparent);
            else if(NativeHunterSolarKnifeHeldSource.supports(held.inventoryHash()))
                NativeHunterSolarKnifeHeldSource.render(held,commonSpace,meshes,actual,targets,scene,transparent);
        }

        private void drawStrikeSurfaces(List<NativeHammerStrikePresentation.Cast> casts,
                Map<NativeHammerStrikePresentation.Cast,NativeSolarMcSharedBindings.Frame> frames,
                NativeSolarMcFrameTargets.Target scene,boolean firstPerson)throws IOException {

            for(var cast:casts)if(cast.owner instanceof net.minecraft.client.player.AbstractClientPlayer player)
                for(var overlay:NativeHammerStrikePresentation.bodyOverlays(player))if(overlay.cast()==cast)
                    meshes.posedSurfaceSource(player,cast.space(),overlay.material(),overlay.inputs(),frames.get(cast),targets,scene,firstPerson);
        }

        @Override public void close() {
            if(closed)return;
            closed=true;
            pending=null;pendingWellBodies=List.of();pendingFistsBodies=List.of();
            NativeSkillHeldSourceCapture.clear();
            NativeHammerOfSolHeldSource.clear();
            NativeBurningMaulHeldSource.clear();
            NativeHunterGoldenHeldSource.clear();
            NativeHunterGoldenFxPresentation.clear();
            NativeHunterGoldenActivationPresentation.clear();
            NativeGoldenProjectilePresentation.clear();
            NativeBladeBarrageFxPresentation.clear();
            NativeDaybreakHeldSource.clear();
            NativeStormsEdgeHeldSource.clear();
            NativeArcStaffHeldSource.clear();
            NativeDaybreakFxPresentation.clear();
            NativeWellOfRadiancePresentation.clear();
            NativeWellOfRadianceParticles.clear();
            NativeSolarRiftPresentation.clear();
            NativeStormsEdgeParticlePresentation.clear();
            NativeArcFlashbangPresentation.clear();
            NativeArcLightningPresentation.clear();
            NativeArcGrenadePhases.graphics(null);
            NativeArcPulsePresentation.clear();
            NativeThundercrashStartPresentation.clear();
            NativeFistsHostFacts.clear("source_session_clear");NativeFistsActorTagStorage.clear();NativeFistsEquipmentSuppression.clear();
            NativeFistsStartPresentation.clear();NativeFistsBodyMaterialStack.clear("source_session_clear");NativeFistsControlTagStorage.clear();
            NativeFistsWholeAudio.clear("source_session_clear");NativeFistsActionCamera.clear("source_session_clear");NativeFistsPlayerParentChannels.clear();
            NativeArcboltPresentation.clear();
            NativeArcStaffEnergyPresentation.clear();
            NativeSongOfFlamePresentation.clear();
            NativeBurningMaulPresentation.clear();
            NativeHammerOfSolPresentation.clear();NativeHunterSolarKnifePresentation.clear();NativeProximityKnifePresentation.clear();NativeHammerStrikePresentation.clear();NativeSolarWarlockMeleePresentation.clear();NativeBarricadePresentation.clear();NativeThrowingHammerPresentation.clear();NativeSwarmGrenadePresentation.clear();NativeTripmineGrenadePresentation.clear();NativeHealingGrenadePresentation.clear();NativeFireboltGrenadePresentation.clear();NativeIncendiaryGrenadePresentation.clear();NativeFusionGrenadePresentation.clear();NativeThermiteGrenadePresentation.clear();NativeSolarGrenadeFactory.uninstallComplete();
            if(device==null)return;
            try(var scope=device.beginCompleteSourceScope()) {
                if(eventParticles!=null)eventParticles.close();
                if(waterSurfaces!=null)waterSurfaces.close();
                if(legacyEventParticles!=null)legacyEventParticles.close();
                if(fistsProjections!=null)fistsProjections.close();if(thermiteGround!=null)thermiteGround.close();if(wellGround!=null)wellGround.close();if(riftGround!=null)riftGround.close();if(particles!=null)particles.close();if(meshes!=null)meshes.close();if(screens!=null)screens.close();
                if(feedback!=null)feedback.close();if(lights!=null)lights.close();if(flares!=null)flares.close();
                if(auxiliaryFlares!=null)auxiliaryFlares.close();
                if(auxiliaries!=null)auxiliaries.clear();if(targets!=null)targets.close();device.releaseWorldStorage();
            }
        }
    }
    private NativeSolarMcRenderer(){}
}
