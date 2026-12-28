package com.atlanticpho.destiny2mod.client.render;

import java.io.IOException;
import java.io.UncheckedIOException;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;

final class NativeSolarSourcePreparation extends PreparedShaderInputs<NativeSolarSourceAssets> {
    private volatile NativeSolarSourceAssets.Installation installed;

    @Override protected NativeSolarSourceAssets load(ResourceManager manager,ProfilerFiller profiler){
        try {
            long start=System.nanoTime();
            NativeSolarMcRenderer.linkFrameLayout();
            NativeRenderLayout.link(NativeSolarGrenadeFactory.Cast.class);
            NativeRenderLayout.link(NativeSolarChildActors.Node.class);
            NativeRenderLayout.link(NativeSolarMcSceneLight.class);
            NativeRenderLayout.link(NativeSolarMcFrameTargets.class);
            NativeRenderLayout.link(NativeSolarMcAtmosphere.class);
            NativeRenderLayout.link(NativeSolarMcSharedBindings.class);
            NativeRenderLayout.link(NativeSolarFlares.Frame.class);
            NativeRenderLayout.link(NativeSolarMcLightRenderer.class);
            NativeRenderLayout.link(NativeSolarMcColourFeedback.class);
            NativeRenderLayout.link(NativeSolarMcCameraFeedback.class);
            NativeRenderLayout.link(NativeSolarMcParticleRecords.class);
            NativeRenderLayout.link(NativeSolarMcParticleMrtRenderer.class);
            com.atlanticpho.destiny2mod.ability.NativeSolarComponentConditionSources.prepare();
            NativeSolarWork29PresentationConditionSources.prepare();
            int sequences=NativeSolarSequenceSources.preparedCount();
            int expressions=NativeSolarMcChildTargetSources.preparedCount();
            com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.debug("Prepared {} linked Solar sequence definitions and {} contact expressions",sequences,expressions);
            var dependencies=installed;
            var assets=NativeSolarSourceAssets.read(manager);
            if(dependencies!=null)assets.prepareInstallation(dependencies);
            assets.prepareFlareShaders();
            com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.debug("Prepared skill catalogues in {} ms",(System.nanoTime()-start)/1_000_000);
            return assets;
        } catch(IOException error){
            throw new UncheckedIOException("Cannot prepare skill source catalogues",error);
        }
    }

    @Override protected void installed(NativeSolarSourceAssets assets){
        installed=assets.installation();
    }
}
