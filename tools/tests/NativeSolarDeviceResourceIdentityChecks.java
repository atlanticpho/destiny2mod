package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Actual pinned source adapters and resource-generation ownership, without a
 * GL context. This does not measure frame time or prove device execution. */
public final class NativeSolarDeviceResourceIdentityChecks {
    private static int checks;
    private static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    private static NativeSolarMaterialGl.ShaderKey key(NativeSolarMaterialGl.StageText source,String actual,boolean feedback,boolean retain,Object selection){
        return NativeSolarMaterialGl.shaderKey(source,actual,new NativeSolarMaterialGl.LinkConfiguration(feedback,retain),selection);
    }
    private static void shaders(NativeSolarSourceAssets assets,Map<String,Integer> opens)throws Exception{
        int before=opens.values().stream().mapToInt(Integer::intValue).sum();
        var source=assets.stageText("80A5B6C0","Pixel");
        int once=opens.values().stream().mapToInt(Integer::intValue).sum();
        check(once==before+1,"Actual pinned wrapper was not read exactly once");
        check(source==assets.stageText(source.material(),source.stage()),"Stage text reloaded within one source generation");
        check(once==opens.values().stream().mapToInt(Integer::intValue).sum(),"Cached stage re-read or rehashed its resource");
        String plain=NativeSolarMaterialGl.adaptedSource(source,Map.of(),false,false);
        String field=NativeSolarMaterialGl.adaptedSource(source,Map.of(),false,true);
        check(!plain.equals(field)&&field.contains("SourceMcFieldOriginShift"),"Actual category22 field adapter was not exercised");
        var base=NativeSolarMaterialGl.selection(source,Map.of(),false,false);
        var plainKey=key(source,plain,false,false,base);var fieldKey=key(source,field,false,false,NativeSolarMaterialGl.selection(source,Map.of(),false,true));
        check(!plainKey.equals(fieldKey),"Wrapper selection merged real plain/field GLSL variants");
        check(plainKey.originalWrapperId().equals(fieldKey.originalWrapperId()),"Fixture did not retain one native wrapper identity");
        check(plainKey.equals(key(source,plain,false,false,base)),"Identical actual program could not be shared across consumers");
        check(!plainKey.equals(key(source,plain,true,false,base)),"Transform-feedback link mode aliased the normal stage");
        check(!plainKey.equals(key(source,plain,false,true,base)),"Retained production-shader diagnostic variant aliased the normal stage");
        JsonObject changedAbi=source.originalAbi();changedAbi.addProperty("source_fixture_other_ABI",1);
        var other=new NativeSolarMaterialGl.StageText(source.material(),source.stage(),source.originalWrapper(),source.wrapperId(),changedAbi);
        check(!plainKey.equals(key(other,plain,false,false,NativeSolarMaterialGl.selection(other,Map.of(),false,false))),"Different actual ABI reused one linked reflection layout");
        String otherIdentity=other.bindingIdentity();changedAbi.addProperty("caller_mutation",true);
        other.originalAbi().addProperty("diagnostic_mutation",true);
        check(otherIdentity.equals(other.bindingIdentity())&&!other.originalAbi().has("caller_mutation")&&!other.originalAbi().has("diagnostic_mutation"),"Shared stage text exposed mutable ABI");
        var song=assets.stageText("80A5A64E","Vertex");
        String normal=NativeSolarMaterialGl.adaptedSource(song,Map.of("TEXCOORD0",0),false,false);
        String posed=NativeSolarMaterialGl.adaptedSource(song,Map.of("TEXCOORD0",0),true,false);
        String otherLocation=NativeSolarMaterialGl.adaptedSource(song,Map.of("TEXCOORD0",1),false,false);
        check(posed.contains(NativeSongOfFlameSurfaceVertexAdapter.POLICY)&&!normal.equals(posed),"Actual Song surface adapter was not exercised");
        check(!key(song,normal,false,false,NativeSolarMaterialGl.selection(song,Map.of("TEXCOORD0",0),false,false)).equals(key(song,posed,false,false,NativeSolarMaterialGl.selection(song,Map.of("TEXCOORD0",0),true,false))),"Actual Song adapter reused the ordinary stage");
        check(!normal.equals(otherLocation)&&!key(song,normal,false,false,NativeSolarMaterialGl.selection(song,Map.of("TEXCOORD0",0),false,false)).equals(key(song,otherLocation,false,false,NativeSolarMaterialGl.selection(song,Map.of("TEXCOORD0",1),false,false))),"Different actual semantic locations reused one vertex program");
    }
    private static void buffers(NativeSolarSourceAssets assets,Map<String,Integer> opens)throws Exception{
        String tag="80C3A649"; // Actual four-byte source skin buffer referenced by nine source models.
        int before=opens.values().stream().mapToInt(Integer::intValue).sum();
        var source=assets.modelBufferData(tag);
        int once=opens.values().stream().mapToInt(Integer::intValue).sum();
        check(once==before+2,"Actual original model header/payload were not read exactly once");
        check(source==assets.modelBufferData(tag),"Model buffer reconstructed per consumer");
        check(once==opens.values().stream().mapToInt(Integer::intValue).sum(),"Second model consumer re-read pinned source bytes");
        byte[] payload=source.payload(),header=source.header(),payloadSnapshot=payload.clone(),headerSnapshot=header.clone();
        payload[0]^=0x7f;header[0]^=0x7f;
        check(Arrays.equals(source.payload(),payloadSnapshot)&&Arrays.equals(source.header(),headerSnapshot),"Model data getter exposed the generation's source bytes");
        check(assets.modelBufferBytes(tag)==payloadSnapshot.length&&Arrays.equals(assets.modelBuffer(tag),payloadSnapshot),"Byte-count/view accessor changed original payload");
        Field cache=NativeSolarSourceAssets.class.getDeclaredField("decodedModelBuffers");cache.setAccessible(true);
        var entry=((Map<?,?>)cache.get(assets)).get(tag);Method key=entry.getClass().getDeclaredMethod("key");key.setAccessible(true);
        var actual=(NativeSolarMaterialGl.SourceBufferKey)key.invoke(entry);
        check(actual.stride()==source.stride()&&actual.payloadBytes()==payloadSnapshot.length,"Model buffer key lost its native layout/length");
        check(actual.equals(new NativeSolarMaterialGl.SourceBufferKey(tag,actual.headerSha256(),actual.payloadSha256(),actual.stride(),actual.payloadBytes())),"Same original buffer did not share a device key");
        check(!actual.equals(new NativeSolarMaterialGl.SourceBufferKey(tag,actual.headerSha256(),"0".repeat(64),actual.stride(),actual.payloadBytes())),"Changed original payload aliased cached storage");
        check(!actual.equals(new NativeSolarMaterialGl.SourceBufferKey("different_source_tag",actual.headerSha256(),actual.payloadSha256(),actual.stride(),actual.payloadBytes())),"Equal bytes erased logical native buffer identity");
        check(!actual.equals(new NativeSolarMaterialGl.SourceBufferKey(tag,actual.headerSha256(),actual.payloadSha256(),actual.stride()+1,actual.payloadBytes())),"Different source stream layout aliased cached storage");
    }
    private static void override(NativeSolarSourceAssets assets)throws Exception{
        var source=assets.parameter("tripmine_model_override");
        var actual=NativeSolarMcMeshRenderer.modelAdditionalMaterials(source);
        int expected=0;
        for(int stage=0;stage<source.getAsJsonArray("additional").size();stage++){
            int index=source.getAsJsonArray("additional").get(stage).getAsInt();
            if(index>=0){expected++;check(source.getAsJsonArray("materials").get(index).getAsString().equals(actual.get(stage)),"Static override selected a different original material");}
            else check(!actual.containsKey(stage),"Static override invented an absent source material");
        }
        check(expected==actual.size(),"Static override included unselected material entries");
        String selected=actual.get(7);check(selected!=null,"Actual Tripmine source stage7 was not exercised");
        source.getAsJsonArray("materials").set(0,new com.google.gson.JsonPrimitive("caller_mutation"));
        check(selected.equals(actual.get(7)),"Prepared override retained its mutable caller JSON");
        try{actual.put(7,"mutate");throw new AssertionError("Prepared override map is mutable");}
        catch(UnsupportedOperationException expectedImmutable){checks++;}
    }
    private static int reads(Map<String,Integer> opens){return opens.values().stream().mapToInt(Integer::intValue).sum();}
    private static String firstSource(NativeSolarSourceAssets assets,String field)throws Exception{
        var member=NativeSolarSourceAssets.class.getDeclaredField(field);member.setAccessible(true);
        return (String)((Map<?,?>)member.get(assets)).keySet().iterator().next();
    }
    private static void staticDefinitions(NativeSolarSourceAssets assets,Map<String,Integer> opens,ResourceProvider provider)throws Exception{
        String tag=firstSource(assets,"particles");int before=reads(opens);
        var particle=assets.particle(tag);int once=reads(opens);
        check(once==before+1,"Particle definition was not read once");
        for(int work=0;work<32;work++)check(assets.particle(tag)==particle,"Particle allocations rebuilt their immutable definition");
        check(reads(opens)==once,"Particle allocations reopened or rehashed static source bytes");
        var raw=particle.original72();var original=raw.clone();raw[0]^=0x7f;
        check(Arrays.equals(particle.original72(),original),"Particle getter exposed retained source bytes");
        String parameter=firstSource(assets,"parameters");before=reads(opens);
        var parsed=assets.parameter(parameter);once=reads(opens);
        check(once==before+1,"Parameter definition was not parsed from one resource read");
        parsed.addProperty("external_mutation",true);
        check(!assets.parameter(parameter).has("external_mutation")&&reads(opens)==once,"Parameter cache lost caller isolation or reread source JSON");
        String resource=firstSource(assets,"originalResources");before=reads(opens);
        var bytes=assets.originalResource(resource);once=reads(opens);var snapshot=bytes.clone();bytes[0]^=0x7f;
        check(once==before+1,"Original definition was not read once");
        check(Arrays.equals(assets.originalResource(resource),snapshot)&&reads(opens)==once,"Original definition cache reread its resource or leaked mutable bytes");
        var next=NativeSolarSourceAssets.read(provider);before=reads(opens);
        check(next.particle(tag)!=particle&&reads(opens)==before+1,"Resource generation reused a retired particle definition");
        before=reads(opens);check(!next.parameter(parameter).has("external_mutation")&&reads(opens)==before+1,"Resource generation reused a retired JSON definition");
    }
    public static void main(String[] args)throws Exception{
        if(args.length>1)throw new IllegalArgumentException("Optional actual assets directory only");
        Path root=args.length==0?Path.of("src/main/resources/assets"):Path.of(args[0]);Map<String,Integer> opens=new HashMap<>();
        ResourceProvider provider=location->{Path path=root.resolve(location.getNamespace()).resolve(location.getPath());
            return Files.isRegularFile(path)?Optional.of(new Resource(null,()->{opens.merge(location.toString(),1,Integer::sum);return Files.newInputStream(path);})):Optional.empty();};
        var assets=NativeSolarSourceAssets.read(provider);shaders(assets,opens);buffers(assets,opens);staticDefinitions(assets,opens,provider);override(assets);
        System.out.println("PASS NativeSolarDeviceResourceIdentityChecks: "+checks+" actual-source identity/ownership checks; GL_executed=false performance_measured=false");
    }
}
