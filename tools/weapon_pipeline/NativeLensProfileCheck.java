import java.nio.file.*;
import java.util.*;
import com.google.gson.*;
import com.atlanticpho.destiny2mod.client.render.NativeLensRenderer;
import com.atlanticpho.destiny2mod.client.render.NativeObjectChannels;
import com.atlanticpho.destiny2mod.client.render.NativeLensDefinitions;
import java.io.ByteArrayInputStream;
import java.lang.reflect.Method;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.InactiveProfiler;

/** Loads the exact exported profile through the production renderer validator. */
public final class NativeLensProfileCheck {
    private static void require(boolean yes,String reason){if(!yes)throw new AssertionError(reason);}
    private static ResourceLocation id(String path){return ResourceLocation.fromNamespaceAndPath("definition_check",path);}
    private static ResourceManager resources(Map<ResourceLocation,List<String>> files,AtomicInteger scans,AtomicInteger opens,boolean broken){
        return new ResourceManager(){
            private Resource resource(String json){return new Resource(null,()->{opens.incrementAndGet();return new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));});}
            public Set<String> getNamespaces(){return Set.of("definition_check");}
            public Optional<Resource> getResource(ResourceLocation id){var rows=getResourceStack(id);return rows.isEmpty()?Optional.empty():Optional.of(rows.getLast());}
            public List<Resource> getResourceStack(ResourceLocation id){return files.getOrDefault(id,List.of()).stream().map(this::resource).toList();}
            public Map<ResourceLocation,Resource> listResources(String path,Predicate<ResourceLocation> filter){
                scans.incrementAndGet();if(broken)throw new IllegalStateException("actual provider discovery fixture");
                var result=new LinkedHashMap<ResourceLocation,Resource>();
                files.forEach((key,rows)->{if(key.getPath().startsWith(path+"/")&&filter.test(key))result.put(key,resource(rows.getLast()));});return result;
            }
            public Map<ResourceLocation,List<Resource>> listResourceStacks(String path,Predicate<ResourceLocation> filter){
                var result=new LinkedHashMap<ResourceLocation,List<Resource>>();
                files.forEach((key,rows)->{if(key.getPath().startsWith(path+"/")&&filter.test(key))result.put(key,getResourceStack(key));});return result;
            }
            public Stream<PackResources> listPacks(){return Stream.empty();}
        };
    }
    @SuppressWarnings("unchecked") private static Map<ResourceLocation,?> table(Object prepared,String name)throws Exception{
        var field=prepared.getClass().getDeclaredField(name);field.setAccessible(true);return (Map<ResourceLocation,?>)field.get(prepared);
    }
    private static int definitionPublication(Path root,Map<ResourceLocation,NativeLensRenderer.Profile> expected)throws Exception{
        var files=new LinkedHashMap<ResourceLocation,List<String>>();
        try(var paths=Files.walk(root)){
            for(var path:paths.filter(p->p.getFileName().toString().endsWith("_lens.json")).sorted().toList())
                files.put(id("native/"+root.relativize(path).toString().replace('\\','/')),List.of(Files.readString(path)));
        }
        var scans=new AtomicInteger();var opens=new AtomicInteger();var provider=resources(files,scans,opens,false);
        var owner=new NativeLensDefinitions();
        Method prepare=NativeLensDefinitions.class.getDeclaredMethod("prepare",ResourceManager.class,ProfilerFiller.class);prepare.setAccessible(true);
        Method lookup=NativeLensRenderer.class.getDeclaredMethod("profile",ResourceLocation.class);lookup.setAccessible(true);
        var active=NativeLensDefinitions.class.getDeclaredField("current");active.setAccessible(true);Object saved=active.get(null);
        try{
            Object candidate=prepare.invoke(owner,provider,InactiveProfiler.INSTANCE);
            require(active.get(null)==saved,"prepare published an unfinished generation");
            var parsed=table(candidate,"profiles");require(parsed.keySet().equals(expected.keySet()),"discovered profile IDs differ from exported paths");
            require(table(candidate,"rejected").isEmpty(),"real exported profile rejected");
            var gson=new Gson();
            for(var entry:expected.entrySet())require(gson.toJsonTree(entry.getValue()).equals(gson.toJsonTree(parsed.get(entry.getKey()))),"prepared profile changed native definition "+entry.getKey());
            try{parsed.clear();throw new AssertionError("prepared map is mutable");}catch(UnsupportedOperationException correct){}
            Method apply=NativeLensDefinitions.class.getDeclaredMethod("apply",candidate.getClass(),ResourceManager.class,ProfilerFiller.class);apply.setAccessible(true);
            apply.invoke(owner,candidate,provider,InactiveProfiler.INSTANCE);
            int preparedOpens=opens.get(),preparedScans=scans.get();
            for(var key:expected.keySet())for(int repeat=0;repeat<4;repeat++)require(lookup.invoke(null,key)==parsed.get(key),"draw lookup lost prepared identity");
            require(lookup.invoke(null,id("not_defined"))==null,"absent optional definition must stay absent");
            require(opens.get()==preparedOpens&&scans.get()==preparedScans,"draw lookup performed resource IO");

            String valid="{\"schema\":1,\"layers\":[]}";
            var optional=new LinkedHashMap<ResourceLocation,List<String>>();
            optional.put(id("native/nested/valid_lens.json"),List.of(valid));
            optional.put(id("native/bad_json_lens.json"),List.of("{"));
            optional.put(id("native/overridden_lens.json"),List.of(valid,"{\"schema\":0,\"layers\":[]}"));
            optional.put(id("native/ignored.json"),List.of("{"));
            var optionalProvider=resources(optional,scans,opens,false);
            Object next=prepare.invoke(owner,optionalProvider,InactiveProfiler.INSTANCE);
            require(active.get(null)==candidate,"next prepare changed active definitions");
            require(table(next,"profiles").keySet().equals(Set.of(id("nested/valid"))),"nested ID or optional invalid-resource policy differs");
            require(table(next,"rejected").keySet().equals(Set.of(id("native/bad_json_lens.json"),id("native/overridden_lens.json"))),"invalid optional resources lack exact diagnostics");
            apply.invoke(owner,next,optionalProvider,InactiveProfiler.INSTANCE);
            require(lookup.invoke(null,id("overridden"))==null,"invalid top-priority override resurrected a lower resource");
            require(parsed.keySet().equals(expected.keySet()),"publication mutated the previous snapshot");
            try{prepare.invoke(owner,resources(files,scans,opens,true),InactiveProfiler.INSTANCE);throw new AssertionError("provider failure swallowed");}
            catch(InvocationTargetException failure){require(failure.getCause() instanceof IllegalStateException,"unexpected provider exception");}
            require(active.get(null)==next,"failed discovery destroyed the active generation");
            return parsed.size();
        }finally{active.set(null,saved);}
    }
    public static void main(String[] args)throws Exception {
        if(args.length<2)throw new IllegalArgumentException("NativeLensProfileCheck <native-directory> <object-cases.json|--definitions-only>");
        boolean definitionsOnly="--definitions-only".equals(args[1]);
        var gson=new Gson();int profiles=0,layers=0,expressions=0;
        Path root=Path.of(args[0]);var expected=new LinkedHashMap<ResourceLocation,NativeLensRenderer.Profile>();
        try(var paths=Files.walk(root)){
            for(var path:paths.filter(p->p.getFileName().toString().endsWith("_lens.json")).sorted().toList()){
                var profile=gson.fromJson(Files.readString(path),NativeLensRenderer.Profile.class);
                NativeLensRenderer.validate(profile);profiles++;layers+=profile.layers.length;
                String relative=root.relativize(path).toString().replace('\\','/');
                expected.put(id(relative.substring(0,relative.length()-"_lens.json".length())),profile);
            }
        }
        require(profiles>0,"no real exported lens profiles supplied");
        int prepared=definitionPublication(root,expected);
        if(!definitionsOnly)for(var element:JsonParser.parseString(Files.readString(Path.of(args[1]))).getAsJsonArray()){
            var row=element.getAsJsonObject();var input=new HashMap<String,float[]>();
            for(var pair:row.getAsJsonObject("inputs").entrySet())input.put(pair.getKey(),gson.fromJson(pair.getValue(),float[].class));
            var expression=gson.fromJson(row.get("expression"),NativeObjectChannels.Expression.class);
            expression.validate(input.keySet(),0);var actual=expression.evaluate(input);
            var expectedVector=gson.fromJson(row.get("expected"),float[].class);
            for(int i=0;i<4;i++)if(Math.abs(actual[i]-expectedVector[i])/Math.max(1,Math.abs(expectedVector[i]))>2e-5)
                throw new AssertionError(row.get("profile")+" expression mismatch "+Arrays.toString(actual)+" / "+Arrays.toString(expectedVector));
            expressions++;
        }
        System.out.println("LENS_PROFILE_OK profiles="+profiles+" layers="+layers+" objectCases="+(definitionsOnly?"NOT_RUN":expressions)+" preparedParity="+prepared+" renderIO=0 optionalFailure=true atomicPublication=true");
    }
}
