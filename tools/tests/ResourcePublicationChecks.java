package com.atlanticpho.destiny2mod.resource;

import com.atlanticpho.destiny2mod.client.resource.manager.DisplayManager;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.IDisplay;
import com.atlanticpho.destiny2mod.resource.manager.JsonDataManager;
import com.atlanticpho.destiny2mod.resource.manager.StreamingJsonDataManager;
import com.atlanticpho.destiny2mod.resource.network.CommonNetworkCache;
import com.atlanticpho.destiny2mod.resource.network.DataType;
import com.atlanticpho.destiny2mod.util.ResourceScanner;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.ByteArrayInputStream;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

/** Actual loader/compiler checks. Argument: the current src/main/resources directory. No client or GL. */
public final class ResourcePublicationChecks {
    private static final Gson GSON=new Gson();
    private static int checks;
    private static final ResourceLocation FIRST=id("first"),SECOND=id("second");
    public static final class Value {int number;}
    public static final class Display implements IDisplay {
        private static final Map<String,Integer> INITIALIZATIONS=new HashMap<>();
        String name;boolean reject;int number;transient int initialized;
        @Override public void init(){
            INITIALIZATIONS.merge(name,1,Integer::sum);initialized++;
            if(reject)throw new IllegalArgumentException("display init rejected "+name);
        }
    }
    private static final class JsonLoader extends JsonDataManager<Value> {
        JsonLoader(){super(Value.class,GSON,"fixture","PublicationJsonChecks");}
        void load(Map<ResourceLocation,JsonElement> values){var b=builder();values.forEach(b::add);super.apply(b.build(),null,null);}
        void load(ResourceManager resources){super.apply(super.prepare(resources,null),resources,null);}
    }
    private static final class Displays extends DisplayManager<Display> {
        Displays(){super(Display.class,GSON,"fixture","PublicationDisplayChecks");}
        void load(Map<ResourceLocation,JsonElement> values){var b=builder();values.forEach(b::add);super.apply(b.build(),null,null);}
    }
    private static final class Streaming extends StreamingJsonDataManager<Value> {
        Streaming(){super(Value.class,GSON,FileToIdConverter.json("fixture"),"PublicationStreamingChecks");}
        Generation<Value> stage(ResourceManager resources){return super.prepare(resources,null);}
        void publish(Generation<Value> values){super.apply(values,null,null);}
        void load(ResourceManager resources){publish(stage(resources));}
    }
    private ResourcePublicationChecks(){}
    private static ResourceLocation id(String value){return ResourceLocation.fromNamespaceAndPath("publication_fixture",value);}
    private static void check(boolean result,String reason){checks++;if(!result)throw new AssertionError(reason);}
    private static void rejected(Runnable operation,String reason){
        try{operation.run();throw new AssertionError("Accepted invalid candidate: "+reason);}
        catch(JsonParseException|IllegalArgumentException expected){checks++;}
    }
    private static void immutable(Runnable mutation,String reason){
        try{mutation.run();throw new AssertionError("Mutable published generation: "+reason);}
        catch(UnsupportedOperationException expected){checks++;}
    }
    private static Map<ResourceLocation,JsonElement> documents(String first,String second){
        var result=new LinkedHashMap<ResourceLocation,JsonElement>();
        if(first!=null)result.put(FIRST,JsonParser.parseString(first));
        if(second!=null)result.put(SECOND,JsonParser.parseString(second));
        return result;
    }

    private static void jsonPublication(){
        var loader=new JsonLoader();loader.load(documents("{\"number\":11}",null));
        var old=loader.getAllData();var oldValue=old.get(FIRST);
        rejected(()->loader.load(documents("{\"number\":22}","{\"number\":\"invalid\"}")),"bad row after a valid row");
        check(loader.getAllData()==old&&loader.getData(FIRST)==oldValue&&oldValue.number==11,"JSON failure retains the complete old generation");
        rejected(()->loader.load(documents("null",null)),"null typed JSON");
        check(loader.getAllData()==old,"null candidate is not published");
        var malformed=resources(Map.of(id("fixture/broken.json"),List.of("{\"number\":")));
        rejected(()->loader.load(malformed),"scanner parse failure");
        check(loader.getAllData()==old,"scanner failure cannot reach apply/publication");
        loader.load(documents(null,"{\"number\":33}"));
        check(loader.getData(FIRST)==null&&loader.getData(SECOND).number==33,"successful JSON replacement drops prior IDs only in the new generation");
        check(old.size()==1&&old.get(FIRST)==oldValue&&oldValue.number==11,"JSON replacement preserves previously retained map/value references");
        immutable(()->loader.getAllData().put(FIRST,new Value()),"JSON map");
        loader.load(Map.of());
        check(old.size()==1&&old.get(FIRST).number==11,"JSON empty generation does not clear an old snapshot");
    }

    private static void displayPublication(){
        Display.INITIALIZATIONS.clear();var loader=new Displays();
        loader.load(documents("{\"name\":\"old\",\"number\":11}",null));
        var old=loader.getAllData();var oldDisplay=old.get(FIRST);
        check(oldDisplay.initialized==1&&Display.INITIALIZATIONS.get("old")==1,"Display.init runs exactly once before initial publication");
        rejected(()->loader.load(documents("{\"name\":\"new\",\"number\":22}","{\"name\":\"bad\",\"reject\":true}")),"display init failure");
        check(Display.INITIALIZATIONS.get("new")==1&&Display.INITIALIZATIONS.get("bad")==1,"each attempted display is initialized once, including the failing one");
        check(loader.getAllData()==old&&loader.getData(FIRST)==oldDisplay&&oldDisplay.number==11,"a later display init failure publishes no partial generation");
        check(Display.INITIALIZATIONS.get("old")==1,"failed reload never reinitializes a published display");
        loader.load(documents(null,"{\"name\":\"replacement\",\"number\":44}"));
        check(loader.getData(SECOND).initialized==1&&Display.INITIALIZATIONS.get("replacement")==1,"replacement display is initialized once");
        check(old.get(FIRST)==oldDisplay&&oldDisplay.initialized==1,"old display snapshot survives successful replacement");
        immutable(()->loader.getAllData().clear(),"display map");
    }

    private static void streamingPublication(){
        var loader=new Streaming();
        loader.load(resources(Map.of(id("fixture/first.json"),List.of("{\"number\":11}"))));
        var old=loader.getAllData();var oldValue=old.get(FIRST);
        var next=loader.stage(resources(Map.of(id("fixture/second.json"),List.of("{\"number\":55}"))));
        check(loader.getAllData()==old&&loader.getData(SECOND)==null,"successful streaming prepare does not publish");
        var files=new LinkedHashMap<ResourceLocation,List<String>>();
        files.put(id("fixture/first.json"),List.of("{\"number\":22}"));files.put(id("fixture/second.json"),List.of("{\"number\":"));
        rejected(()->loader.load(resources(files)),"streaming parse failure after one decoded resource");
        check(loader.getAllData()==old&&loader.getData(FIRST)==oldValue&&oldValue.number==11,"streaming failure preserves the previous generation");
        rejected(()->loader.load(resources(Map.of(id("fixture/null.json"),List.of("null")))),"null streamed document");
        check(loader.getAllData()==old,"null streaming candidate is not published");
        loader.publish(next);
        try{next.entries().clear();throw new AssertionError("Mutable prepared generation");}
        catch(UnsupportedOperationException expected){checks++;}
        check(loader.getData(FIRST)==null&&loader.getData(SECOND).number==55,"streamed publication copies the candidate map");
        check(old.size()==1&&old.get(FIRST)==oldValue,"streamed replacement preserves old snapshot references");
        immutable(()->loader.getAllData().clear(),"streamed map");
        loader.publish(new StreamingJsonDataManager.Generation<>(Map.of(),Map.of()));
        check(old.get(FIRST).number==11,"streamed clear/replacement leaves an old snapshot intact");
    }

    private static void scannerStacks(){
        var converter=FileToIdConverter.json("fixture");
        var valid=resources(Map.of(id("fixture/layered.json"),List.of("{\"number\":1}","{\"number\":2}")));
        var layers=ResourceScanner.scanDirectoryAll(valid,converter,GSON).get(id("layered"));
        check(layers.size()==2&&layers.getFirst().getAsJsonObject().get("number").getAsInt()==1
            &&layers.getLast().getAsJsonObject().get("number").getAsInt()==2,"scanner retains ordered resource stack layers");
        var badLower=resources(Map.of(id("fixture/layered.json"),List.of("{\"number\":","{\"number\":2}")));
        rejected(()->ResourceScanner.scanDirectoryAll(badLower,converter,GSON),"malformed lower resource layer cannot be silently omitted");
        rejected(()->ResourceScanner.scanDirectory(resources(Map.of(id("fixture/broken.json"),List.of("{\"number\":"))),converter,GSON),"malformed top resource document");
    }

    private static void networkPublication(Path resourceRoot)throws Exception{
        var exported=exportBuiltinDocuments(resourceRoot.resolve("data"));var raw=exported.documents();
        check(raw.get(DataType.GUN_DATA).size()>0&&raw.get(DataType.GUN_INDEX).size()>0,"actual built-in raw gun and index documents are present");
        check(raw.keySet().iterator().next()==DataType.GUN_INDEX,"wire fixture deliberately places indices before raw data");
        var firstIndex=raw.get(DataType.GUN_INDEX).entrySet().iterator().next();
        var firstData=ResourceLocation.parse(JsonParser.parseString(firstIndex.getValue()).getAsJsonObject().get("data").getAsString());
        check(raw.get(DataType.GUN_DATA).containsKey(firstData),"selected actual gun index has its actual raw document");
        var minimal=new LinkedHashMap<DataType,Map<ResourceLocation,String>>();
        minimal.put(DataType.GUN_INDEX,Map.of(firstIndex.getKey(),firstIndex.getValue()));
        minimal.put(DataType.AMMO_INDEX,raw.get(DataType.AMMO_INDEX));
        minimal.put(DataType.GUN_DATA,Map.of(firstData,raw.get(DataType.GUN_DATA).get(firstData)));
        var tag=id("scope");var allowed=id("weapon");
        minimal.put(DataType.ATTACHMENT_TAGS,Map.of(tag,"[\"old\"]"));
        minimal.put(DataType.ALLOW_ATTACHMENT_TAGS,Map.of(allowed,"[\"old\"]"));
        var cache=CommonNetworkCache.INSTANCE;var original=cache.snapshot();
        try{
            var active=CommonNetworkCache.prepare(minimal);cache.publish(active);
            var activeData=active.getGunData(firstData);var activeEntries=active.getAllGuns();
            var full=copy(raw);full.computeIfAbsent(DataType.ATTACHMENT_TAGS,k->new LinkedHashMap<>()).put(tag,"[\"new\"]");
            full.computeIfAbsent(DataType.ALLOW_ATTACHMENT_TAGS,k->new LinkedHashMap<>()).put(allowed,"[\"new\"]");
            var candidate=CommonNetworkCache.prepare(full);
            var reserved=copy(full);
            reserved.put(DataType.RECIPES,Map.of(tag,"{}"));
            reserved.put(DataType.RECIPE_FILTER,Map.of(tag,"{}"));
            check(CommonNetworkCache.prepare(reserved).getAllGuns().size()==candidate.getAllGuns().size(),
                "Existing unconsumed wire groups must not reject consumed resource generations");
            check(cache.snapshot()==active&&cache.getGunData(firstData)==activeData,"full network prepare cannot change the active owner");
            check(candidate.getAllGuns().size()==raw.get(DataType.GUN_INDEX).size(),"every real built-in gun index is prepared");
            check(candidate.getAllAmmos().size()==raw.get(DataType.AMMO_INDEX).size(),"every real built-in ammo index is prepared");
            check(candidate.getAllAttachments().size()==raw.get(DataType.ATTACHMENT_INDEX).size()
                &&candidate.getAllBlocks().size()==raw.get(DataType.BLOCK_INDEX).size(),"all supplied attachment/block indices are prepared");
            for(var entry:raw.get(DataType.GUN_DATA).entrySet()){
                var decoded=candidate.getGunData(entry.getKey());var server=exported.owner().getGunData(entry.getKey());
                check(decoded!=null,"actual gun data decoded: "+entry.getKey());
                check(decoded.getRoundsPerMinute()==server.getRoundsPerMinute(),"network RPM uses the actual server loader's conversion: "+entry.getKey());
            }
            for(var entry:candidate.getAllGuns()){
                var referenced=entry.getValue().getPojo().getData();
                check(entry.getValue().getGunData()==candidate.getGunData(referenced),"index points into its own prepared candidate: "+entry.getKey());
            }
            check(candidate.getGunData(firstData)!=activeData&&candidate.getGunIndex(firstIndex.getKey()).getGunData()!=activeData,"same-ID candidate index cannot borrow the active raw object");
            check(active.getAttachmentTags(tag).equals(Set.of("old"))&&candidate.getAttachmentTags(tag).equals(Set.of("new")),"tag generations have separate owner storage");
            var bad=copy(minimal);bad.get(DataType.GUN_DATA).put(firstData,"{\"ammo_amount\":");
            rejected(()->cache.fromNetwork(bad),"bad raw network JSON");
            check(cache.snapshot()==active&&cache.getGunData(firstData)==activeData,"failed fromNetwork retains the old active snapshot");
            var missing=copy(minimal);missing.get(DataType.GUN_DATA).clear();
            rejected(()->CommonNetworkCache.prepare(missing),"missing candidate raw data despite same ID in active owner");
            check(cache.snapshot()==active&&active.getGunIndex(firstIndex.getKey()).getGunData()==activeData,"missing-data failure has no global-owner fallback or partial publish");
            var nullData=copy(minimal);nullData.get(DataType.GUN_DATA).put(firstData,"null");
            rejected(()->CommonNetworkCache.prepare(nullData),"null network raw data");
            check(cache.snapshot()==active,"null network candidate retains the active generation");
            full.values().forEach(Map::clear);
            check(candidate.getAllGuns().size()==raw.get(DataType.GUN_INDEX).size(),"mutating input document maps cannot mutate a compiled candidate");
            immutable(()->candidate.getAllGuns().clear(),"prepared gun entries");
            immutable(()->candidate.getAttachmentTags(tag).add("injected"),"prepared nested tag set");
            immutable(()->candidate.getAllowAttachmentTags(allowed).clear(),"prepared nested allow-tag set");
            cache.publish(candidate);
            check(cache.snapshot()==candidate&&cache.getGunData(firstData)==candidate.getGunData(firstData),"explicit publish selects the entire prepared candidate");
            var candidateEntries=candidate.getAllGuns();var candidateData=candidate.getGunData(firstData);
            cache.clear();
            check(cache.getAllGuns().isEmpty()&&cache.getGunData(firstData)==null,"clear selects an empty generation");
            check(activeEntries.size()==1&&active.getGunData(firstData)==activeData,"clear leaves the prior active snapshot/entry view valid");
            check(candidateEntries.size()==raw.get(DataType.GUN_INDEX).size()&&candidate.getGunData(firstData)==candidateData
                &&candidate.getAttachmentTags(tag).equals(Set.of("new")),"clear leaves the replaced full snapshot and its nested data valid");
            cache.fromNetwork(minimal);
            check(cache.getAllGuns().size()==1&&candidateEntries.size()==raw.get(DataType.GUN_INDEX).size(),"later publication does not mutate retained earlier generation views");
            System.out.println("NETWORK_BUILTIN_DOCUMENTS gun_data="+raw.get(DataType.GUN_DATA).size()+" gun_index="+raw.get(DataType.GUN_INDEX).size()+" ammo_index="+raw.get(DataType.AMMO_INDEX).size());
        }finally{cache.publish(original);}
    }

    private static LinkedHashMap<DataType,Map<ResourceLocation,String>> copy(Map<DataType,Map<ResourceLocation,String>> source){
        var result=new LinkedHashMap<DataType,Map<ResourceLocation,String>>();source.forEach((type,rows)->result.put(type,new LinkedHashMap<>(rows)));return result;
    }
    private record Exported(CommonAssetsManager owner,Map<DataType,Map<ResourceLocation,String>> documents) {}
    private static Exported exportBuiltinDocuments(Path data)throws Exception{
        var inputs=readBuiltinDocuments(data);var files=new LinkedHashMap<ResourceLocation,List<String>>();
        var directories=Map.of(DataType.GUN_DATA,"data/guns",DataType.ATTACHMENT_DATA,"data/attachments",DataType.BLOCK_DATA,"data/blocks",
            DataType.GUN_INDEX,"index/guns",DataType.AMMO_INDEX,"index/ammo",DataType.ATTACHMENT_INDEX,"index/attachments",DataType.BLOCK_INDEX,"index/blocks",DataType.ATTACHMENT_TAGS,"tacz_tags/attachments");
        inputs.forEach((type,rows)->rows.forEach((id,json)->files.put(id.withPath(directories.get(type)+"/"+id.getPath()+".json"),List.of(json))));
        var manager=resources(files);var owner=new CommonAssetsManager();var listeners=new ArrayList<PreparableReloadListener>();
        owner.reloadAndRegister(listeners::add);
        // Invoke the protected lifecycle on the actual registered production loaders.
        // No test-side JSON normalization: getNetworkCache supplies the real exported wire documents.
        for(var listener:listeners){
            var declaring=listener.getClass();
            var prepare=declaring.getDeclaredMethod("prepare",ResourceManager.class,ProfilerFiller.class);
            var apply=declaring.getDeclaredMethod("apply",prepare.getReturnType(),ResourceManager.class,ProfilerFiller.class);
            prepare.setAccessible(true);apply.setAccessible(true);
            try{
                var prepared=prepare.invoke(listener,manager,null);
                check(owner.getAllGuns().isEmpty(),"Preparation must not publish candidate indexes");
                apply.invoke(listener,prepared,manager,null);
                var active=owner.getAllGuns();
                var wire=owner.getNetworkCache();
                check(!active.isEmpty(),"Raw data and indexes published together");
                var missing=new LinkedHashMap<>(files);
                missing.keySet().removeIf(id->id.getPath().startsWith("data/guns/"));
                try {
                    prepare.invoke(listener,resources(missing),null);
                    throw new AssertionError("Index without candidate data bound to previous generation");
                } catch(InvocationTargetException expected) {
                    check(expected.getCause() instanceof com.google.gson.JsonParseException,
                        "Index without matching raw data fails during preparation");
                }
                check(owner.getAllGuns().equals(active)&&owner.getNetworkCache().equals(wire),
                    "Failed candidate must preserve active indexes and network cache");
                var empty=resources(Map.of());
                var cleared=prepare.invoke(listener,empty,null);
                check(owner.getAllGuns().equals(active),"Empty candidate not published during preparation");
                apply.invoke(listener,cleared,empty,null);
                check(owner.getAllGuns().isEmpty()&&owner.getNetworkCache().values().stream().allMatch(Map::isEmpty),
                    "Removal retires indexes and network cache");
                apply.invoke(listener,prepared,manager,null);
            }
            catch(InvocationTargetException error){
                if(error.getCause() instanceof Exception cause)throw cause;
                if(error.getCause() instanceof Error cause)throw cause;
                throw error;
            }
        }
        var local=CommonAssetsManager.localClient();
        listeners.clear();
        local.reloadAndRegister(listeners::add);
        for(var listener:listeners) {
            var prepare=listener.getClass().getDeclaredMethod("prepare",ResourceManager.class,ProfilerFiller.class);
            var apply=listener.getClass().getDeclaredMethod("apply",prepare.getReturnType(),ResourceManager.class,ProfilerFiller.class);
            prepare.setAccessible(true);
            apply.setAccessible(true);
            apply.invoke(listener,prepare.invoke(listener,manager,null),manager,null);
        }
        check(local.getAllGuns().size()==owner.getAllGuns().size(),"Local client loads all built-in indexes");
        for(var gun:owner.getAllGuns())check(local.getGunIndex(gun.getKey())!=null,"Local index resolved");
        check(local.getNetworkCache().get(DataType.GUN_DATA).isEmpty(),"Local resource pack does not serialize server wire data");
        var exported=owner.getNetworkCache();var wire=new LinkedHashMap<DataType,Map<ResourceLocation,String>>();
        for(var type:inputs.keySet())wire.put(type,new LinkedHashMap<>(exported.getOrDefault(type,Map.of())));
        return new Exported(owner,wire);
    }
    private static Map<DataType,Map<ResourceLocation,String>> readBuiltinDocuments(Path data)throws Exception{
        if(!Files.isDirectory(data))throw new IllegalArgumentException("Expected current resources directory with data/: "+data.getParent());
        var directories=new LinkedHashMap<DataType,String>();
        directories.put(DataType.GUN_INDEX,"index/guns");directories.put(DataType.AMMO_INDEX,"index/ammo");
        directories.put(DataType.ATTACHMENT_INDEX,"index/attachments");directories.put(DataType.BLOCK_INDEX,"index/blocks");
        directories.put(DataType.GUN_DATA,"data/guns");directories.put(DataType.ATTACHMENT_DATA,"data/attachments");directories.put(DataType.BLOCK_DATA,"data/blocks");
        directories.put(DataType.ATTACHMENT_TAGS,"tacz_tags/attachments");
        var result=new LinkedHashMap<DataType,Map<ResourceLocation,String>>();
        List<Path> namespaces;try(var paths=Files.list(data)){namespaces=paths.filter(Files::isDirectory).sorted().toList();}
        for(var directory:directories.entrySet()){
            var rows=new LinkedHashMap<ResourceLocation,String>();
            for(var namespace:namespaces){var folder=namespace.resolve(directory.getValue());if(!Files.isDirectory(folder))continue;
                List<Path> files;try(var paths=Files.walk(folder)){files=paths.filter(path->Files.isRegularFile(path)&&path.toString().endsWith(".json")).sorted().toList();}
                for(var file:files){String name=folder.relativize(file).toString().replace('\\','/');name=name.substring(0,name.length()-5);
                    rows.put(ResourceLocation.fromNamespaceAndPath(namespace.getFileName().toString(),name),Files.readString(file,StandardCharsets.UTF_8));
                }
            }
            result.put(directory.getKey(),rows);
        }
        return result;
    }

    /** Real Resource/openAsReader IO with fixture contents; Gson and all loaders remain production code. */
    private static ResourceManager resources(Map<ResourceLocation,List<String>> files){
        var stacks=new LinkedHashMap<ResourceLocation,List<Resource>>();
        files.forEach((id,layers)->stacks.put(id,layers.stream().map(json->new Resource(null,()->new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)))).toList()));
        return new ResourceManager(){
            @Override public Set<String> getNamespaces(){var namespaces=new HashSet<String>();stacks.keySet().forEach(id->namespaces.add(id.getNamespace()));return Set.copyOf(namespaces);}
            @Override public Optional<Resource> getResource(ResourceLocation id){var layers=getResourceStack(id);return layers.isEmpty()?Optional.empty():Optional.of(layers.getLast());}
            @Override public List<Resource> getResourceStack(ResourceLocation id){return stacks.getOrDefault(id,List.of());}
            @Override public Map<ResourceLocation,Resource> listResources(String path,Predicate<ResourceLocation> filter){
                var result=new LinkedHashMap<ResourceLocation,Resource>();listResourceStacks(path,filter).forEach((id,layers)->result.put(id,layers.getLast()));return result;
            }
            @Override public Map<ResourceLocation,List<Resource>> listResourceStacks(String path,Predicate<ResourceLocation> filter){
                var result=new LinkedHashMap<ResourceLocation,List<Resource>>();stacks.forEach((id,layers)->{if(id.getPath().startsWith(path+"/")&&filter.test(id))result.put(id,layers);});return result;
            }
            @Override public Stream<PackResources> listPacks(){return Stream.empty();}
        };
    }
    public static void main(String[] args)throws Exception{
        if(args.length!=1)throw new IllegalArgumentException("ResourcePublicationChecks <src/main/resources>");
        jsonPublication();displayPublication();streamingPublication();scannerStacks();networkPublication(Path.of(args[0]));
        System.out.println("RESOURCE_PUBLICATION_CHECKS_PASS checks="+checks+" actual_loaders=true actual_builtin_documents=true client_gpu_prepare_executed=false");
    }
}
