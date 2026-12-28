import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.InactiveProfiler;

/** Executes production preparation on current assets, without a game or GL.
 * Frozen-resource checks exercise teardown ownership, not a second parser. */
public final class NativeStaticResourceReloadCheck {
    private static final String BASE="com.atlanticpho.destiny2mod.client.";
    private static void check(boolean value,String why){if(!value)throw new AssertionError(why);}
    private static Object call(Class<?> type,Object receiver,String name,Object...args)throws Exception{
        for(Method method:type.getDeclaredMethods()){
            if(!method.getName().equals(name)||method.isBridge()||method.getParameterCount()!=args.length)continue;
            boolean accepts=true;for(int i=0;i<args.length;i++)if(!method.getParameterTypes()[i].isInstance(args[i]))accepts=false;
            if(!accepts)continue;method.setAccessible(true);
            try{return method.invoke(receiver,args);}catch(java.lang.reflect.InvocationTargetException error){throw new AssertionError(type.getSimpleName()+"."+name,error.getCause());}
        }
        throw new NoSuchMethodException(type.getName()+"."+name);
    }
    private static Object value(Object record,String name)throws Exception{return call(record.getClass(),record,name);}
    private static Class<?> motion(String name)throws Exception{return Class.forName(BASE+"animation."+name);}
    private static void publish(String name,Object...args)throws Exception{call(motion(name),null,"resources",args);}
    private static Object field(Class<?> type,String name)throws Exception{var field=type.getDeclaredField(name);field.setAccessible(true);return field.get(null);}

    public static void main(String[] args)throws Exception{
        var resources=new DirectoryResources(Path.of(args[0]));
        var type=motion("NativeSuperMotionResources");var listener=type.getField("INSTANCE").get(null);
        var first=call(type,listener,"prepare",resources,InactiveProfiler.INSTANCE);
        publish("NativeGuardianSuperMotion",value(first,"routes"));
        publish("NativeArcStaffStandingMotion",value(first,"staffStanding"));publish("NativeArcStaffTravelMotion",value(first,"staffTravel"));
        publish("NativeFistsStandingMotion",value(first,"fistsStanding"));publish("NativeChaosReachMotion",value(first,"chaos"),value(first,"chaosTimeline"));
        publish("NativeWarlockSuperMotion",value(first,"daybreakAim"),value(first,"daybreakAir"),value(first,"daybreakActivation"),value(first,"daybreakJump"),value(first,"daybreakGlide"));
        publish("NativeBladeBarrageMotion",value(first,"blade"));publish("NativeHunterGoldenLookMotion",value(first,"goldenLook"));
        publish("NativeHunterBlinkMotion",value(first,"hunterBlink"));publish("NativeWarlockBlinkMotion",value(first,"warlockBlink"));
        publish("NativeGuardianWeaponActions",value(first,"weaponActions"));publish("NativeGuardianWeaponAim",value(first,"weaponAim"));publish("NativeGuardianBowPose",value(first,"bow"));
        var owned=new HashMap<Class<?>,Map<String,Object>>();
        for(String name:List.of("NativeArcStaffStandingMotion","NativeArcStaffTravelMotion","NativeFistsStandingMotion","NativeChaosReachMotion"))
            owned.put(motion(name),Map.of("sampler",field(motion(name),"sampler")));
        owned.put(motion("NativeWarlockSuperMotion"),Map.of("aim",field(motion("NativeWarlockSuperMotion"),"aim"),"air",field(motion("NativeWarlockSuperMotion"),"air")));
        owned.put(motion("NativeBladeBarrageMotion"),Map.of("controls",field(motion("NativeBladeBarrageMotion"),"controls")));
        owned.put(motion("NativeHunterGoldenLookMotion"),Map.of("controls",field(motion("NativeHunterGoldenLookMotion"),"controls")));
        for(String name:List.of("NativeGuardianWeaponActions","NativeGuardianWeaponAim"))owned.put(motion(name),Map.of("profiles",field(motion(name),"profiles")));
        owned.put(motion("NativeGuardianBowPose"),Map.of("stances",field(motion("NativeGuardianBowPose"),"stances")));
        var audioType=Class.forName(BASE+"render.NativeSourceAudioResources");var audio=audioType.getField("INSTANCE").get(null);
        var audioPrepared=call(audioType,audio,"prepare",resources,InactiveProfiler.INSTANCE);
        var playbackPrepared=(Map<?,?>)value(audioPrepared,"playback");
        check(!playbackPrepared.isEmpty(),"No source audio formats discovered");call(audioType,audio,"apply",audioPrepared,resources,InactiveProfiler.INSTANCE);
        var solarAudio=new HashMap<Class<?>,Object>();
        for(String name:List.of("NativeSolarGrenadeAudio","NativeTitanSuperAudio","NativeWarlockSuperAudio")){
            var owner=Class.forName(BASE+"render."+name);var sources=field(owner,"SOURCES");
            check(sources instanceof Map<?,?> map&&!map.isEmpty(),"Work6 source bank missing: "+name);solarAudio.put(owner,sources);
        }
        var sourceOpensBefore=call(audioType,null,"diagnostics");
        for(String path:List.of("native_skills/solar/grenade_audio.json","native_skills/titan/super_audio.json","native_skills/titan/hammer_fragment_audio.json","native_skills/warlock/super_audio.json"))
            check(resources.opens.getOrDefault(ResourceLocation.fromNamespaceAndPath("destiny2mod",path),0)==1,"Work6/Playback metadata decoded its shared file more than once: "+path);
        var arcOwners=new HashMap<Class<?>,Object>();
        for(String name:List.of("NativeArcSuperAudio","NativeArcStaffAudio","NativeArcSkillAudio","NativeStormsEdgeArrivalAudio")){
            var owner=Class.forName(BASE+"render."+name);var prepared=call(owner,null,"prepare",resources);call(owner,null,"reload",prepared);arcOwners.put(owner,prepared);
        }
        var socketType=Class.forName(BASE+"render.NativeStormsEdgeSocketSource");var socket=socketType.getField("INSTANCE").get(null);
        var socketPrepared=call(socketType,socket,"prepare",resources,InactiveProfiler.INSTANCE);
        call(socketType,socket,"apply",socketPrepared,resources,InactiveProfiler.INSTANCE);var curves=field(socketType,"CURVES");
        var assetsType=Class.forName(BASE+"render.NativeSolarSourceAssets");var assets=call(assetsType,null,"read",resources);
        var heldType=Class.forName(BASE+"render.NativeStormsEdgeHeldSource");var held=call(heldType,null,"prepare",assets);
        var particleType=Class.forName(BASE+"render.NativeStormsEdgeParticleScene");var particles=call(particleType,null,"prepare",assets);
        check(held!=null&&particles!=null,"Storm generation inputs were not completely prepared");
        call(particleType,null,"install",particles);var timeline=field(particleType,"timelineSource");
        check(resources.mediaReads==0,"Metadata reload decoded PCM media");int reads=resources.reads;resources.frozen=true;
        call(motion("NativeGuardianWeaponActions"),null,"clear");
        for(var entry:owned.entrySet())for(var binding:entry.getValue().entrySet())
            check(field(entry.getKey(),binding.getKey())==binding.getValue(),"Teardown discarded static "+entry.getKey().getSimpleName()+"."+binding.getKey());
        for(var entry:arcOwners.entrySet()){
            call(entry.getKey(),null,"clear");String name=entry.getKey().getSimpleName().equals("NativeArcSuperAudio")?"sources":"source";
            check(field(entry.getKey(),name)==entry.getValue(),"World teardown discarded Arc audio definitions");
        }
        call(socketType,null,"clear");check(field(socketType,"CURVES")==curves,"World teardown discarded socket curves");
        call(Class.forName(BASE+"render.NativeStormsEdgeParticlePresentation"),null,"clear");
        check(field(particleType,"timelineSource")==timeline,"World teardown discarded particle definitions");
        for(String name:List.of("NativeHammerOfSolPresentation","NativeBurningMaulPresentation","NativeDaybreakFxPresentation","NativeSongOfFlamePresentation"))call(Class.forName(BASE+"render."+name),null,"clear");
        for(var entry:solarAudio.entrySet())check(field(entry.getKey(),"SOURCES")==entry.getValue(),"World presentation teardown retired shared Work6 sources: "+entry.getKey().getSimpleName());
        check(call(audioType,null,"diagnostics").equals(sourceOpensBefore),"World teardown repeated source audio preparation");
        check(resources.reads==reads,"Teardown reopened resources");resources.frozen=false;
        var second=call(type,listener,"prepare",resources,InactiveProfiler.INSTANCE);
        check(value(first,"staffTravel")!=value(second,"staffTravel"),"Reload reused previous motion generation");
        System.out.println("PASS production motion/audio prepare; audio_profiles="+playbackPrepared.size()+" resource_reads="+resources.reads+"; teardown retained static objects without I/O; next reload replaces generation");
    }

    private static final class DirectoryResources implements ResourceManager {
        final Map<ResourceLocation,Path> files=new TreeMap<>();final Map<ResourceLocation,Integer> opens=new HashMap<>();boolean frozen;int reads,mediaReads;
        DirectoryResources(Path assets)throws Exception{
            try(var paths=Files.walk(assets)){paths.filter(Files::isRegularFile).forEach(path->{var relative=assets.relativize(path);if(relative.getNameCount()>1)
                {var id=ResourceLocation.tryBuild(relative.getName(0).toString(),relative.subpath(1,relative.getNameCount()).toString().replace('\\','/'));if(id!=null)files.put(id,path);}});}
        }
        private void available(){check(!frozen,"Runtime path accessed resources after prepare");}
        @Override public Optional<Resource> getResource(ResourceLocation id){available();var path=files.get(id);return path==null?Optional.empty():Optional.of(new Resource(null,()->{
            available();reads++;opens.merge(id,1,Integer::sum);if(path.toString().endsWith(".ogg"))mediaReads++;return Files.newInputStream(path);
        }));}
        @Override public Map<ResourceLocation,Resource> listResources(String prefix,Predicate<ResourceLocation> filter){
            available();if(prefix.isEmpty())throw new IllegalArgumentException("PathPackResources cannot enumerate an empty resource directory");
            var result=new TreeMap<ResourceLocation,Resource>();files.keySet().stream().filter(id->id.getPath().startsWith(prefix+"/")).filter(filter).forEach(id->result.put(id,getResource(id).orElseThrow()));return result;
        }
        @Override public Set<String> getNamespaces(){var result=new java.util.HashSet<String>();files.keySet().forEach(id->result.add(id.getNamespace()));return Set.copyOf(result);}
        @Override public List<Resource> getResourceStack(ResourceLocation id){return getResource(id).map(List::of).orElseGet(List::of);}
        @Override public Map<ResourceLocation,List<Resource>> listResourceStacks(String prefix,Predicate<ResourceLocation> filter){if(prefix.isEmpty())throw new IllegalArgumentException("PathPackResources cannot enumerate an empty resource directory");var result=new TreeMap<ResourceLocation,List<Resource>>();listResources(prefix,filter).forEach((id,resource)->result.put(id,List.of(resource)));return result;}
        @Override public Stream<PackResources> listPacks(){return Stream.empty();}
    }
}
