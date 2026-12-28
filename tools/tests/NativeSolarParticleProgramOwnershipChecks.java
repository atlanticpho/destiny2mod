package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import com.google.gson.JsonElement;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.LinkedHashSet;
import java.util.HashMap;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Actual emitter/record allocation over shipped CPU programs. No VM math,
 * world or GPU is needed to verify immutable program and mutable bank owners. */
public final class NativeSolarParticleProgramOwnershipChecks {
    private static int checks;
    private static final Field PROGRAM,CPUS;
    static {
        try {
            PROGRAM=NativeSolarParticleCpu.State.class.getDeclaredField("program");PROGRAM.setAccessible(true);
            CPUS=NativeSolarSourceAssets.class.getDeclaredField("cpus");CPUS.setAccessible(true);
        }catch(ReflectiveOperationException error){throw new ExceptionInInitializerError(error);}
    }
    private static void check(boolean ok,String message){checks++;if(!ok)throw new AssertionError(message);}
    private static void bits(float[] actual,float[] expected,String message){
        check(actual.length==expected.length,message+" length");
        for(int i=0;i<actual.length;i++)check(Float.floatToRawIntBits(actual[i])==Float.floatToRawIntBits(expected[i]),message+" lane"+i);
    }
    private static void defaults(NativeSolarParticleCpu.State state,JsonObject source){
        String[] names={"constants","defaults"};int[] banks={3,6};
        for(int table=0;table<2;table++){
            var rows=source.getAsJsonArray(names[table]);
            for(int row=0;row<rows.size();row++){
                float[] expected=new float[4];for(int lane=0;lane<4;lane++)expected[lane]=rows.get(row).getAsJsonArray().get(lane).getAsFloat();
                bits(state.originalRow(banks[table],row),expected,names[table]+row);
                check(state.originalWrittenMask(banks[table],row)==15,"Source defaults lost their original written mask");
            }
        }
    }
    private static Set<String> channelKeys(JsonElement value){
        var result=new LinkedHashSet<String>();
        if(value.isJsonObject()){
            var object=value.getAsJsonObject();
            if(object.has("op")&&object.get("op").isJsonPrimitive()&&object.get("op").getAsString().equals("channel"))result.add(object.get("key").getAsString());
            for(var entry:object.entrySet())result.addAll(channelKeys(entry.getValue()));
        }else if(value.isJsonArray())for(var child:value.getAsJsonArray())result.addAll(channelKeys(child));
        return result;
    }
    private static void immutable(Set<String> values){
        try{values.add("external_mutation");throw new AssertionError("CPU metadata is mutable");}
        catch(UnsupportedOperationException expected){checks++;}
    }
    private static int reads(Map<Object,Integer> opened){return opened.values().stream().mapToInt(Integer::intValue).sum();}
    private static void exercise(Path root,NativeSolarSourceAssets assets,String tag,Map<Object,Integer> opened)throws Exception {
        var cpu=assets.cpu(tag);int preparedReads=reads(opened);
        check(assets.cpu(tag)==cpu&&reads(opened)==preparedReads,"Same resource generation reread/reparsed its CPU source");
        // Read the independent fixture from the source catalog. Runtime programs retain only compiled code.
        var catalog=(Map<?,?>)CPUS.get(assets);
        var path=net.minecraft.resources.ResourceLocation.parse(((JsonObject)catalog.get(tag)).getAsJsonObject("AST").get("resource").getAsString());
        var original=com.atlanticpho.destiny2mod.resource.manager.PinnedJson.read(Files.readAllBytes(root.resolve(path.getNamespace()).resolve(path.getPath())));
        var raw=cpu.originalSource();int firstByte=raw[0];raw[0]^=0x55;
        check(cpu.originalSource()[0]==firstByte,"Diagnostic source byte getter exposes the retained source");
        check(cpu.sourceByte(0)==firstByte,"Scalar source reader did not retain admitted bytes");
        var view=cpu.sourceView();check(view.isReadOnly(),"Runtime source view exposes mutable resource storage");
        view.position(7);check(cpu.sourceView().position()==0,"One runtime reader changed another reader's cursor");
        check(cpu.flags()==java.nio.ByteBuffer.wrap(cpu.originalSource()).order(java.nio.ByteOrder.LITTLE_ENDIAN).getInt(0x44),"Typed flags differ from original source bytes");
        var descriptors=original.getAsJsonArray("descriptors");
        for(int index=0;index<descriptors.size();index++){
            var pair=descriptors.get(index).getAsJsonArray();
            check(cpu.descriptorBank(index)==pair.get(0).getAsInt()&&cpu.descriptorScalar(index)==pair.get(1).getAsInt(),"Typed source descriptor differs: "+index);
        }
        check(List.copyOf(cpu.channelKeys()).equals(List.copyOf(channelKeys(original))),"Prepared channel order/keys differ from the old complete AST traversal");
        immutable(cpu.channelKeys());
        for(int stage=0;stage<8;stage++){
            var operations=original.getAsJsonArray("stages").get(stage).getAsJsonArray();
            check(cpu.stageEmpty(stage)==operations.isEmpty(),"Typed stage emptiness differs: "+stage);
            check(List.copyOf(cpu.channelKeys(stage)).equals(List.copyOf(channelKeys(operations))),"Prepared stage channel keys differ: "+stage);
            immutable(cpu.channelKeys(stage));
        }
        float[] allocated={1,2,3,4};
        var emitter=cpu.newState(17,Map.of(4*64+7,allocated),Map.of());
        Object program=PROGRAM.get(emitter);defaults(emitter,original);
        var caller=original.deepCopy();
        var independent=new NativeSolarSourceAssets.Cpu(cpu.originalSource(),caller);
        caller.getAsJsonArray("defaults").add(new com.google.gson.JsonArray());
        caller.getAsJsonArray("stages").remove(0);
        defaults(independent.newState(17,Map.of(4*64+7,new float[]{1,2,3,4}),Map.of()),original);
        for(int i=0;i<8;i++)check(independent.stageEmpty(i)==original.getAsJsonArray("stages").get(i).getAsJsonArray().isEmpty(),"Caller changed compiled stage "+i);
        var otherEmitter=cpu.newState(23,Map.of(4*64+7,new float[]{40,41,42,43}),Map.of());
        check(PROGRAM.get(otherEmitter)==program,"Same CPU emitters recompiled their read-only program");
        otherEmitter.supplyOriginalRow(4,7,new float[]{50,51,52,53});
        bits(emitter.originalRow(4,7),new float[]{1,2,3,4},"Independent emitter bank mutation crossed owners");
        otherEmitter.originalSeed(77);check(emitter.originalSeed()==17,"Independent emitter RNG mutation crossed owners");
        allocated[0]=90;bits(emitter.originalRow(4,7),new float[]{1,2,3,4},"Emitter allocation isolation");
        var first=emitter.allocateMcRecord(31,Map.of());var second=emitter.allocateMcRecord(47,Map.of());
        check(PROGRAM.get(first)==program&&PROGRAM.get(second)==program,"Each record copied its entire immutable program");
        defaults(first,original);defaults(second,original);
        // Bank2 is intentionally shared source scratch; bank4 is a copied emitter snapshot.
        first.supplyOriginalRow(4,7,new float[]{5,6,7,8});
        bits(emitter.originalRow(4,7),new float[]{1,2,3,4},"Record write changed emitter bank");
        bits(second.originalRow(4,7),new float[]{1,2,3,4},"Record write changed sibling bank");
        check(first.originalSeed()==31&&second.originalSeed()==47&&emitter.originalSeed()==17,"Record RNG ownership changed");
        first.originalSeed(99);check(second.originalSeed()==47&&emitter.originalSeed()==17,"Record RNG crossed owners");
        check(first.originalWrittenMask(0,0)==0&&first.originalWrittenMask(1,0)==0,"Fresh record banks became supplied by allocation");
        emitter.supplyOriginalRow(2,3,new float[]{9,10,11,12});
        check(otherEmitter.originalWrittenMask(2,3)==0,"Independent emitters share scratch or written masks");
        bits(first.originalRow(2,3),new float[]{9,10,11,12},"Existing shared emitter scratch was detached");
        second.supplyOriginalRow(2,3,new float[]{13,14,15,16});
        bits(emitter.originalRow(2,3),new float[]{13,14,15,16},"Existing source scratch sharing changed");
        first.supplyOriginalRow(0,0,new float[]{21,22,23,24});first.supplyOriginalRow(1,0,new float[]{25,26,27,28});

        float[] transport=new float[12];java.util.Arrays.fill(transport,-1f);
        first.copyOriginalTransportRow(1,0,15,transport,4);
        bits(java.util.Arrays.copyOfRange(transport,4,8),new float[]{25,26,27,28},"Direct destination transport");
        check(transport[3]==-1f&&transport[8]==-1f,"Transport overwrote adjacent records");
        transport[4]=999;bits(first.originalRow(1,0),new float[]{25,26,27,28},"Destination transport aliased source state");
        var byteTransport=java.nio.ByteBuffer.allocate(16).order(java.nio.ByteOrder.LITTLE_ENDIAN);
        first.putOriginalTransportRow(1,0,15,byteTransport);byteTransport.flip();
        float[] fromBytes=new float[4];byteTransport.asFloatBuffer().get(fromBytes);
        bits(fromBytes,new float[]{25,26,27,28},"Direct GPU transport byte order");
        first.copyOriginalTransportRow(1,200,0,transport,4);
        bits(java.util.Arrays.copyOfRange(transport,4,8),new float[4],"Unconsumed padding transport");
        check(first.originalWrittenMask(1,200)==0,"Transport initialized unwritten source lanes");
        try{first.copyOriginalTransportRow(1,200,1,transport,4);throw new AssertionError("Missing consumed lane admitted");}
        catch(IllegalArgumentException expected){checks++;}
        var endpoint=first.allocateMcRecord(53,Map.of());endpoint.copyOriginalRecordFrom(first,1,1);
        check(PROGRAM.get(endpoint)==program,"Endpoint expansion copied the whole program");
        bits(endpoint.originalRow(0,0),first.originalRow(0,0),"Endpoint bank0 copy");
        bits(endpoint.originalRow(1,0),first.originalRow(1,0),"Endpoint bank1 copy");
        endpoint.supplyOriginalRow(0,0,new float[]{30,31,32,33});
        bits(first.originalRow(0,0),new float[]{21,22,23,24},"Endpoint write changed its parent record");
        first.supplyOriginalRow(4,230,new float[]{8,7,6,5});
        first.importMcEmitter(emitter);
        bits(first.originalRow(4,230),new float[]{8,7,6,5},"Import discarded a record-only row");
        bits(first.originalRow(4,7),emitter.originalRow(4,7),"Import did not refresh a shared row");
        emitter.supplyOriginalRow(4,7,new float[]{19,18,17,16});
        bits(second.originalRow(4,7),new float[]{1,2,3,4},"Published snapshot followed a later emitter write");
        second.importMcEmitter(emitter);
        bits(second.originalRow(4,7),new float[]{19,18,17,16},"Next import missed a later emitter write");
        for(int record=0;record<128;record++)check(PROGRAM.get(emitter.allocateMcRecord(record,Map.of()))==program,"Birth count grew immutable program copies");
        var other=new NativeSolarParticleCpu.State(original,17,Map.of(),Map.of());
        check(PROGRAM.get(other)!=program,"Independent emitter borrowed another mutable caller's preparation");
    }
    public static void main(String[] args)throws Exception {
        if(args.length>1)throw new IllegalArgumentException("Optional actual assets directory only");
        Path root=args.length==0?Path.of("src/main/resources/assets"):Path.of(args[0]);
        ResourceProvider provider=location->{Path path=root.resolve(location.getNamespace()).resolve(location.getPath());
            return Files.isRegularFile(path)?Optional.of(new Resource(null,()->Files.newInputStream(path))):Optional.empty();};
        var opened=new HashMap<Object,Integer>();var delegate=provider;
        provider=location->delegate.getResource(location).map(resource->new Resource(null,()->{opened.merge(location,1,Integer::sum);return resource.open();}));
        var assets=NativeSolarSourceAssets.read(provider);
        for(String tag:List.of("80C3150C","80C322BC","80C34AB3"))exercise(root,assets,tag,opened);
        var nextGeneration=NativeSolarSourceAssets.read(provider);
        var first=assets.cpu("80C3150C");var next=nextGeneration.cpu("80C3150C");
        check(first!=next,"Different resource generations share a memoized CPU");
        check(PROGRAM.get(first.newState(1,Map.of(),Map.of()))!=PROGRAM.get(next.newState(1,Map.of(),Map.of())),"Different resource generations share a prepared CPU program");
        System.out.println("PASS NativeSolarParticleProgramOwnershipChecks: "+checks+" checks; generation-scoped CPU IO/program/metadata, independent emitter and record banks/RNG, preserved emitter scratch sharing, isolated diagnostics; performance_measured=false");
    }
}
