package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Exercise actual domain insertion/removal and source named setters without
 * a Minecraft world, rendering, source Work clocks or paid-action simulation. */
public final class NativeFistsRelatedNamespaceChecks {
    private static int checks;
    private static void check(boolean condition,String message){
        checks++;
        if(!condition)throw new AssertionError(message);
    }
    private static JsonObject graph(int id,boolean importer){
        var graph=new JsonObject();graph.addProperty("component",String.format("%08X",id));
        var channels=new JsonObject();var channel=new JsonObject();
        channel.addProperty("bytecode","");channel.add("inputs",new JsonArray());
        var bits=new JsonArray();bits.add("3E800000");bits.add("80000000");bits.add("00000000");bits.add("00000000");
        channel.add("runtime_initial_bits",bits);channels.add("12345678",channel);graph.add("channels",channels);
        var tables=new JsonObject();var parents=new JsonArray();var local=new JsonArray();
        var row=new JsonObject();row.addProperty("namespace","811C9DC5");row.addProperty("hash","12345678");row.addProperty("target_hash","12345678");
        (importer?parents:local).add(row);tables.add("parent",parents);tables.add("local",local);graph.add("namespace_tables",tables);
        var range=new JsonArray();range.add(-1);range.add(-1);graph.add("optional_import_range",range);
        return graph;
    }
    private static NativeFistsVisualChannels.Context provider(String name,int id,float[] value){
        return new NativeFistsVisualChannels.Context(name,id,graph(id,false),null,Map.of(),
            (context,key)->value.clone(),(context,channel,dependencies)->{throw new AssertionError("No source expression expected");});
    }
    private static List<NativeFistsVisualChannels.OriginalImportDomain> domain(NativeFistsVisualChannels.Context... providers){
        return List.of(new NativeFistsVisualChannels.OriginalImportDomain("811C9DC5",List.of(providers),
            Set.of("12345678"),"explicit actual MC domain fixture"));
    }
    public static void main(String[] args)throws Exception{
        var consumer=new NativeFistsVisualChannels.Context("actual-consumer",1,graph(1,true),null,Map.of(),
            (context,key)->null,(context,channel,dependencies)->{throw new AssertionError("No source expression expected");});
        consumer.bindOriginalImportDomains(domain());consumer.beginFrame(10);
        var initial=consumer.value("12345678");
        check(initial[0]==0.25f&&Float.floatToRawIntBits(initial[1])==0x80000000,"Unbound storage lost source raw initial bits");
        float[] firstValue={2,3,4,5};var first=provider("first-live-allocation",2,firstValue);
        consumer.replaceOriginalImportDomains(domain(first));
        check(consumer.scalar("12345678")==2,"New provider was not adopted in the current frame");
        var earlier=provider("new-earlier-provider",3,new float[]{7,7,7,7});
        consumer.replaceOriginalImportDomains(domain(earlier,first));
        check(consumer.scalar("12345678")==2,"New provider stole an existing live binding");
        firstValue[0]=3;consumer.beginFrame(11);
        check(consumer.scalar("12345678")==3,"Bound provider did not publish its actual next-frame value");
        consumer.replaceOriginalImportDomains(domain());
        check(consumer.scalar("12345678")==0.25f,"Actual unlink retained the last provider value");
        check(((Number)consumer.snapshot().get("actual_provider_unbinds")).longValue()==1,"Actual provider unlink was not recorded");
        consumer.replaceOriginalImportDomains(domain(earlier));
        check(consumer.scalar("12345678")==7,"Released input did not retry another actual provider");
        check(((Number)consumer.snapshot().get("actual_provider_binds")).longValue()==2,"Provider adoption count changed");
        var unsupported=provider("unimplemented-native-player-feature",4,new float[]{99,99,99,99});
        unsupported.limitMcExportedKeys(Set.of());
        consumer.replaceOriginalImportDomains(domain(unsupported));
        check(consumer.scalar("12345678")==0.25f,"Unimplemented native player export was advertised as a live MC feature");

        Path root=Path.of("src/main/resources/assets");
        ResourceProvider resources=location->{
            Path file=root.resolve(location.getNamespace()).resolve(location.getPath());
            return Files.isRegularFile(file)?Optional.of(new Resource(null,()->Files.newInputStream(file))):Optional.empty();
        };
        var assets=NativeSolarSourceAssets.read(resources);
        NativeFistsVisualSourceCatalog.install(assets);NativeFistsVisualOriginalWork3.install(assets);
        var rootCells=new NativeFistsVisualInputCells("real-root","80C310AB",NativeFistsVisualSourceCatalog.getters());
        var modelCells=new NativeFistsVisualInputCells("real-model","80C333EB",NativeFistsVisualSourceCatalog.getters());
        check(rootCells.hasOriginalName("3BBA9E35")&&!modelCells.hasOriginalName("3BBA9E35"),"Named cell query borrowed an unrelated cell");
        var setterGraph=NativeFistsVisualSourceCatalog.graph(0x80C3D866);
        // This fixture exercises the named setter, without a physical actor
        // or its independent speed-history consumer schedule.
        setterGraph.remove("actual_interpolated_consumer_keys");
        var rootContext=new NativeFistsVisualChannels.Context("real-root",0x80C3D866,
            setterGraph,null,Map.of(),(context,key)->rootCells.read(0x80C3D866,key),
            (context,channel,dependencies)->{throw new AssertionError("Named setter test does not evaluate source expressions");});
        rootContext.beginFrame(20);
        rootCells.writeOriginalName("3BBA9E35",new float[]{9,9,9,9},"actual preceding setter fixture",20);
        var source=new JsonObject();source.addProperty("schema","8080847E");source.addProperty("offset",6680);
        var work=new NativeThermiteSourceTimeline.Work(2,3,List.of(),source);
        int[] queries={0},invalidations={0};boolean[] eligible={false};
        var callbacks=NativeFistsVisualOriginalWork3.callbacks(0x80C3D86C,work,key->{
            queries[0]++;
            check(key.equals("3BBA9E35"),"Source Work3 queried a different original name");
            return eligible[0]?new NativeFistsVisualOriginalWork3.Target(rootContext,rootCells):null;
        },()->{invalidations[0]++;rootContext.invalidateOriginalPublication(20);});
        callbacks.start08(2,null,0);callbacks.tick30(2,null,0.05f);
        check(rootCells.read(0x80C3D866,"3BBA9E35")[0]==9&&invalidations[0]==0,"Actual query miss silently wrote the paid root");
        eligible[0]=true;callbacks.tick30(2,null,0.05f);
        check(rootCells.read(0x80C3D866,"3BBA9E35")[0]==0&&invalidations[0]==1,"Actual named target did not receive the source zero write on retry");
        callbacks.end10(2,null);
        check(queries[0]==2,"Work3 END performed an extra lookup or setter write");
        check(rootCells.read(0x80C3D866,"3BBA9E35")[0]==0,"Source END+70=0 reset the source cell");
        System.out.println("PASS NativeFistsRelatedNamespaceChecks: "+checks+" checks; live insertion, first binding, actual unlink/reset/retry, source D86C named setter and owner isolation; client=false");
    }
}
