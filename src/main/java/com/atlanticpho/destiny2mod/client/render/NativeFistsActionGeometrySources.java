package com.atlanticpho.destiny2mod.client.render;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
/** Every owned geometry1 particle, including startup/shared-CPU declarations.
 * Original particle+20 resource-reference identity selects the same original
 * model; a catalog-local CPU entry is not a condition for model ownership. */
final class NativeFistsActionGeometrySources {
    private static volatile Map<String,String> sources;
    static final class PreparedSources {
        private final Map<String,String> bindings;
        private PreparedSources(Map<String,String> original){bindings=Map.copyOf(original);}
        Map<String,String> bindings(){return bindings;}
        void publish(){sources=bindings;}
        void retire(){if(sources==bindings)sources=null;}
    }
    static void install(NativeSolarSourceAssets assets)throws IOException {
        prepare(assets).publish();
    }
    /** Gather particle identities and their source model bindings for this generation. */
    static PreparedSources prepare(NativeSolarSourceAssets assets)throws IOException {
        var found=new LinkedHashMap<String,String>();var originalReferences=new LinkedHashMap<String,String>();
        for(String parameter:java.util.List.of("arc_fists_action_runtime_geometry","arc_fists_surface_runtime_geometry"))for(var entry:assets.parameter(parameter).getAsJsonObject("particle_models").entrySet()){
            var particle=assets.particle(entry.getKey());
            String model=entry.getValue().getAsString();assets.model(model);
            found.put(entry.getKey(),model);
            originalReferences.putIfAbsent(originalReference(particle),model);
        }
        // A direct source declaration may reuse an existing original model
        // reference under another particle identity. Resolve the full native
        // reference instead of assuming a fixed particle/model census.
        for(String parameter:java.util.List.of("arc_fists_start_emitters","arc_fists_hand_emitters","arc_fists_start_extra_emitters",
                "arc_fists_all_action_emitters","arc_fists_surface_impact_emitters","arc_fists_model_linked_emitters"))
            readDeclarations(assets,parameter,found,originalReferences);
        return new PreparedSources(found);
    }
    private static void readDeclarations(NativeSolarSourceAssets assets,String parameter,Map<String,String> found,
            Map<String,String> originalReferences)throws IOException {
        for(var value:assets.emitterDefinitions(parameter))for(var row:value.particles()){
            String tag=row.particleTag();
            // Dynamic candidates retain their original sentinel here. Their
            // native mappings are registered above and validated when the
            // shared Work preparation resolves the consumed candidate slots.
            if(tag.equals("FFFFFFFF")||found.containsKey(tag))continue;
            var particle=assets.particle(tag);var cpu=assets.cpu(particle.requireSlot(0));
            int geometry=Byte.toUnsignedInt(cpu.sourceByte(0x154));
            NativeSolarMcParticleGeometry.requireGeometryMode(geometry);
            if(geometry!=1)continue;
            String model=matchingModel(particle,originalReferences);
            found.putIfAbsent(tag,model);
        }
    }
    static String matchingModel(NativeSolarSourceAssets.Particle particle,Map<String,String> originalReferences)throws IOException {
        String reference=originalReference(particle),model=originalReferences.get(reference);
        if(model==null)throw new IOException("Unbound original Fists geometry1 model reference for "+particle.tag()+": "+reference);
        return model;
    }
    static String originalReference(NativeSolarSourceAssets.Particle particle)throws IOException{
        byte[] source=particle.original72();if(source.length!=72)throw new IOException("Original particle72 required for geometry1 model identity");
        // Source32 is the complete original direct/hash64 resource reference.
        // Matching all16 bytes preserves its native representation and flags.
        return java.util.HexFormat.of().formatHex(source,0x20,0x30);
    }
    static boolean installed(){return sources!=null;}
    static Map<String,String> bindings(){if(sources==null)throw new IllegalStateException("Fists model source installer not run");return sources;}
    static void clear(){sources=null;}
    private NativeFistsActionGeometrySources(){}
}
