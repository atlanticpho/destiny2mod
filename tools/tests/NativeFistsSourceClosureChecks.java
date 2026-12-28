package com.atlanticpho.destiny2mod.client.render;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Optional;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Exercise installed consumers and source ownership without a world or GL. */
public final class NativeFistsSourceClosureChecks {
    private static int checks;
    private static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    public static void main(String[] args)throws Exception{
        if(args.length>1)throw new IllegalArgumentException("Optional actual assets directory only");
        Path root=args.length==0?Path.of("src/main/resources/assets"):Path.of(args[0]);
        ResourceProvider provider=location->{Path path=root.resolve(location.getNamespace()).resolve(location.getPath());
            return Files.isRegularFile(path)?Optional.of(new Resource(null,()->Files.newInputStream(path))):Optional.empty();};
        var assets=NativeSolarSourceAssets.read(provider);
        var production=NativeFistsWholeActionScene.prepareSources(assets);
        var geometry=NativeFistsActionGeometrySources.prepare(assets);
        int workCount=0,particleCount=0,auxiliaryCount=0;
        for(var entry:production.sequences().entrySet()){
            int sequence=entry.getKey();
            for(var item:entry.getValue().getAsJsonArray("works")){
                var row=item.getAsJsonObject();
                workCount++;
                int kind=row.get("kind").getAsInt();
                if(kind==4){
                    int index=row.get("index").getAsInt();
                    var definition=assets.particleWorkDefinition(sequence,index);
                    check(definition.sequence()==sequence&&definition.workIndex()==index&&definition.sourceOffset()==row.get("offset").getAsInt(),
                            "Incorrect installed Work4 for "+Integer.toHexString(sequence)+"/"+index);
                    particleCount++;
                }else if(kind==23||kind==33||kind==39)auxiliaryCount++;
            }
        }
        check(production.sequences().size()==46&&workCount==410&&particleCount==213&&auxiliaryCount==53,
                "Source timelines or installed particle consumers changed");
        var source=assets.parameter("arc_fists_all_action_timeline").getAsJsonArray("sequences").get(0).getAsJsonObject();
        String original=source.get("sequence").getAsString();
        source.addProperty("sequence","caller_mutation");
        check(production.sequences().get(Integer.parseUnsignedInt(original,16)).get("sequence").getAsString().equals(original),
                "Caller mutation changed installed sequence");
        String next="12345678";
        check(geometry.bindings().size()==14&&geometry.bindings().values().stream().distinct().count()==6,"Current genuine source model bindings changed");
        var references=new LinkedHashMap<String,String>();
        for(var entry:geometry.bindings().entrySet())references.put(NativeFistsActionGeometrySources.originalReference(assets.particle(entry.getKey())),entry.getValue());
        var selected=geometry.bindings().entrySet().iterator().next();var particle=assets.particle(selected.getKey());
        var alias=new NativeSolarSourceAssets.Particle(next,particle.original72(),particle.slots());
        check(NativeFistsActionGeometrySources.matchingModel(alias,references).equals(selected.getValue()),"A same-native-reference particle required a Java tag/count change");
        byte[] altered=particle.original72();altered[0x20]^=1;
        try{NativeFistsActionGeometrySources.matchingModel(new NativeSolarSourceAssets.Particle(next,altered,particle.slots()),references);throw new AssertionError("Unmapped original native reference was replaced");}
        catch(IOException expected){checks++;}
        NativeSolarMcParticleGeometry.requireGeometryMode(5);
        try{NativeSolarMcParticleGeometry.requireGeometryMode(7);throw new AssertionError("Unsupported geometry mode was accepted");}
        catch(IllegalArgumentException expected){check(expected.getMessage().contains("7"),"Unsupported mode did not name the actual consumer gap");}
        System.out.println("PASS NativeFistsSourceClosureChecks: "+checks+" checks; actual46/410/213/53 and14/6 source census, installed particle consumers, source isolation and original reference matching; GL=false client=false");
    }
}
