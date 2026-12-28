package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeChargeControls;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeControlClip;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeControlPosePlayer;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeProgressiveDefinitions;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;

/** Actual TP runtime/mount ownership without a world, player or GL context. */
public final class NativeBowWorldPoseChecks {
    private record Curve(String location) {}
    private static int checks;
    private static void check(boolean yes,String why){checks++;if(!yes)throw new AssertionError(why);}
    private static JsonObject read(Path path)throws Exception{return JsonParser.parseString(Files.readString(path)).getAsJsonObject();}
    private static Object field(String name)throws Exception{
        Field field=NativeBowWorldPose.class.getDeclaredField(name);field.setAccessible(true);return field.get(null);
    }
    private static Object field(Object owner,String name)throws Exception{
        Field field=owner.getClass().getDeclaredField(name);field.setAccessible(true);return field.get(owner);
    }
    private static void same(double[][] a,double[][] b){
        check(a.length==b.length,"source pose size changed");
        for(int i=0;i<a.length;i++)check(java.util.Arrays.equals(a[i],b[i]),"source pose changed at "+i);
    }
    private static int bone(JsonObject source,String hash){
        long identity=Long.parseUnsignedLong(hash,16);
        for(var value:source.getAsJsonObject("source_rig").getAsJsonArray("skeleton")){
            var row=value.getAsJsonObject();if(Long.parseUnsignedLong(row.get("hash").getAsString(),16)==identity)return row.get("index").getAsInt();
        }
        throw new AssertionError("source bone not found "+hash);
    }
    private static void contact(NativeBowWorldPose.Contact actual,String name,JsonObject source,JsonObject mounts){
        JsonObject expected=null;
        for(var value:mounts.getAsJsonObject("source").getAsJsonArray("rows")){
            var row=value.getAsJsonObject();if(row.has("name")&&!row.get("name").isJsonNull()&&name.equals(row.get("name").getAsString()))expected=row;
        }
        check(expected!=null,"missing actual source contact "+name);
        check(actual.bone()==bone(source,expected.get("parent_hash").getAsString()),"contact bound to another source bone");
        var matrix=actual.local();var expectedMatrix=expected.getAsJsonArray("local_matrix");
        for(int r=0;r<4;r++)for(int c=0;c<4;c++)check(matrix.get(c,r)==expectedMatrix.get(r).getAsJsonArray().get(c).getAsDouble(),"contact matrix changed");
        double original=actual.local().m30();matrix.m30(original+100);
        check(actual.local().m30()==original,"contact matrix accessor exposes fixed data");
    }
    private static JsonObject pinned(Path assets,String location){
        try{
            String[] parts=location.split(":",2);byte[] bytes=Files.readAllBytes(assets.resolve(parts[0]).resolve(parts[1]));
            return JsonParser.parseString(new String(bytes,java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
        }catch(Exception error){throw new IllegalStateException(location,error);}
    }
    /** Exercise the retained JSON/Function constructor, independently of the
     * resource owner's definition and decoded-curve cache. */
    private static NativeChargeControls explicit(JsonObject source,Path assets)throws Exception{
        var constructor=NativeChargeControls.class.getDeclaredConstructor(JsonObject.class,Function.class);constructor.setAccessible(true);
        return constructor.newInstance(source,(Function<String,JsonObject>)location->pinned(assets,location));
    }
    private static void parity(NativeChargeControls prepared,NativeChargeControls reference,String action,String clip){
        prepared.request("parity");reference.request("parity");
        for(float[] frame:new float[][]{{.2f,0,.02f},{1,1,.05f},{1,1,.2f},{.4f,0,.03f}}){
            prepared.begin(frame[0],frame[1]!=0,frame[2]);reference.begin(frame[0],frame[1]!=0,frame[2]);
            check(prepared.holdWeight()==reference.holdWeight()&&prepared.holdPhase()==reference.holdPhase(),"prepared/legacy hold state differs");
            var a=prepared.sampleObjects(action,clip,.37f,null,0);var b=reference.sampleObjects(action,clip,.37f,null,0);
            same(a.source(),b.source());check(a.mapped().keySet().equals(b.mapped().keySet()),"prepared/legacy mapper differs");
            for(String key:a.mapped().keySet())same(a.mapped().get(key).matrixPixels(),b.mapped().get(key).matrixPixels());
        }
    }
    private static int integrated(Path assets)throws Exception{
        var displays=new LinkedHashMap<String,JsonObject>();var gunDisplays=new LinkedHashMap<String,String>();
        var fpDocuments=new LinkedHashMap<String,JsonObject>();var worldDocuments=new LinkedHashMap<String,JsonObject>();var mountsByGun=new LinkedHashMap<String,JsonObject>();
        var fpRootByGun=new LinkedHashMap<String,String>();String overrideGun=null;String alias="ownership_fixture:fp_charge_alias";
        try(var paths=Files.walk(assets)){
            for(Path index:paths.filter(p->p.getFileName().toString().endsWith(".json")).sorted().toList()){
                Path relative=assets.relativize(index);if(relative.getNameCount()!=4||!relative.getName(1).toString().equals("index")||!relative.getName(2).toString().equals("guns"))continue;
                String gun=relative.getName(0)+":"+index.getFileName().toString().replace(".json","");var gunId=ResourceLocation.parse(gun);
                Path runtime=assets.resolve(gunId.getNamespace()).resolve("native/"+gunId.getPath()+"_runtime.json");if(!Files.isRegularFile(runtime))continue;
                var world=read(runtime);var source=world.getAsJsonObject("source_charge_controls");if(source==null||!source.get("runtime_enabled").getAsBoolean())continue;
                var displayId=ResourceLocation.parse(read(index).get("display").getAsString());String displayKey=displayId.getNamespace()+":display/guns/"+displayId.getPath()+".json";
                var display=read(assets.resolve(displayId.getNamespace()).resolve("display/guns/"+displayId.getPath()+".json"));
                String root=display.getAsJsonObject("state_machine_param").get("native_profile").getAsString();var rootId=ResourceLocation.parse(root);
                var fp=read(assets.resolve(rootId.getNamespace()).resolve("native/"+rootId.getPath()+"_runtime.json"));
                var mounts=read(runtime.resolveSibling(gunId.getPath()+"_mounts.json"));
                if(overrideGun==null){
                    overrideGun=gun;root=alias;display.getAsJsonObject("state_machine_param").addProperty("native_profile",root);
                    // Explicit test-only RM override: same pinned clips, distinct
                    // rig descriptor, mapper name/units and physical mount.
                    var descriptor=source.getAsJsonObject("source_rig").getAsJsonArray("descriptors").get(0).getAsJsonObject();
                    byte[] raw=java.util.HexFormat.of().parseHex(descriptor.get("raw_hex").getAsString());raw[8]=(byte)(raw[8]==2?3:2);descriptor.addProperty("raw_hex",java.util.HexFormat.of().formatHex(raw));
                    var rig=source.getAsJsonObject("weapon_rig");rig.getAsJsonObject("bone_names").addProperty("0","tp_override_weapon");rig.addProperty("units_per_metre",rig.get("units_per_metre").getAsDouble()+2);
                    for(var value:mounts.getAsJsonObject("source").getAsJsonArray("rows")){
                        var row=value.getAsJsonObject();if(row.has("name")&&!row.get("name").isJsonNull()&&"grip".equals(row.get("name").getAsString())){
                            var axis=row.getAsJsonArray("local_matrix").get(0).getAsJsonArray();axis.set(3,new com.google.gson.JsonPrimitive(axis.get(3).getAsDouble()+.125));
                        }
                    }
                }
                displays.put(displayKey,display);gunDisplays.put(gun,displayKey);fpDocuments.put(root,fp);worldDocuments.put(gun,world);mountsByGun.put(gun,mounts);fpRootByGun.put(gun,root);
            }
        }
        check(!worldDocuments.isEmpty()&&overrideGun!=null,"no actual indexed charge roots");
        var reads=new HashMap<Curve,Integer>();var visited=new java.util.HashSet<String>();
        // Deliberately no memo here: only the production generation may share.
        NativeControlPosePlayer.Resources rawReader=(location)->{
            reads.merge(new Curve(location),1,Integer::sum);return new NativeControlClip(pinned(assets,location));
        };
        var generation=NativeProgressiveDefinitions.prepareGeneration(displays,gunDisplays,root->{
            check(fpDocuments.containsKey(root),"FP alias resolved as TP gun");return fpDocuments.get(root);
        },(gun,curves)->{
            check(worldDocuments.containsKey(gun),"TP lookup used FP profile alias");visited.add(gun);
            return NativeBowWorldPose.prepareProfile(worldDocuments.get(gun),mountsByGun.get(gun),curves);
        },rawReader);
        check(visited.equals(worldDocuments.keySet()),"actual TP gun roots not visited");
        check(generation.firstPerson().keySet().equals(fpDocuments.keySet()),"FP declaration keys changed");
        check(generation.worldBows().size()==worldDocuments.size()&&!generation.worldBows().containsKey(ResourceLocation.parse(alias)),"TP profile incorrectly keyed by FP alias");
        var expected=new java.util.HashSet<Curve>();
        for(var document:fpDocuments.values())for(var value:document.getAsJsonObject("source_charge_controls").getAsJsonArray("clips")){
            var row=value.getAsJsonObject();expected.add(new Curve(row.get("resource").getAsString()));
        }
        check(reads.keySet().equals(expected)&&reads.values().stream().allMatch(n->n==1),"FP/TP did not decode each exact source tuple once");
        int readCount=reads.values().stream().mapToInt(Integer::intValue).sum();
        for(String gun:worldDocuments.keySet()){
            var fp=generation.firstPerson().get(fpRootByGun.get(gun));var tp=generation.worldBows().get(ResourceLocation.parse(gun));
            check(fp.charge()!=null,"FP charge definition omitted");
            var a=new NativeChargeControls(fp.charge());var b=new NativeChargeControls(tp.controls());var another=new NativeChargeControls(tp.controls());
            check(field(a,"player")!=field(b,"player"),"FP and TP fixed rig/mapper incorrectly aliased");
            check(field(b,"player")==field(another,"player"),"TP fixed player recompiled per session");
            a.begin(.2f,false,.02f);b.begin(1,true,.1f);another.begin(.6f,false,.02f);
            float before=a.holdWeight();b.begin(1,true,.3f);
            check(a.phase()==.2f&&another.phase()==.6f&&a.holdWeight()==before,"FP/TP held inputs shared");
            float tpBefore=b.holdPhase(),weightBefore=b.holdWeight();another.request("new request");
            check(b.holdPhase()==tpBefore&&b.holdWeight()==weightBefore,"another TP request reset existing hold clock");
            String idle=tp.clips().get("idle");var fpSource=fpDocuments.get(fpRootByGun.get(gun)).getAsJsonObject("source_charge_controls");var tpSource=worldDocuments.get(gun).getAsJsonObject("source_charge_controls");
            parity(new NativeChargeControls(fp.charge()),explicit(fpSource,assets),"idle",idle);
            parity(new NativeChargeControls(tp.controls()),explicit(tpSource,assets),"idle",idle);
            if(gun.equals(overrideGun)){
                check(b.sampleObjects("idle",idle,.37f,null,0).mapped().containsKey("tp_override_weapon"),"TP mapper override was replaced by FP mapping");
                check(!a.sampleObjects("idle",idle,.37f,null,0).mapped().containsKey("tp_override_weapon"),"TP mapper leaked into FP");
                check(tp.units()==tpSource.getAsJsonObject("weapon_rig").get("units_per_metre").getAsDouble(),"TP unit override ignored");
                contact(tp.grip(),"grip",tpSource,mountsByGun.get(gun));
            }
        }
        check(reads.values().stream().mapToInt(Integer::intValue).sum()==readCount,"held session or parity sampling reopened prepared source reader");
        return worldDocuments.size();
    }
    public static void main(String[] args)throws Exception{
        if(args.length<1||args.length>2)throw new IllegalArgumentException("assets-directory [report.json]");
        Path assets=Path.of(args[0]);var curves=new HashMap<Curve,NativeControlClip>();int[] reads={0};
        NativeControlPosePlayer.Resources resources=(location)->curves.computeIfAbsent(new Curve(location),key->{
            try{
                String[] parts=location.split(":",2);byte[] bytes=Files.readAllBytes(assets.resolve(parts[0]).resolve(parts[1]));
                reads[0]++;return new NativeControlClip(JsonParser.parseString(new String(bytes,java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject());
            }catch(Exception error){throw new IllegalStateException(location,error);}
        });
        var profiles=new LinkedHashMap<ResourceLocation,NativeBowWorldPose.Profile>();int sampled=0;
        try(var paths=Files.walk(assets)){
            for(Path path:paths.filter(p->p.getFileName().toString().endsWith("_runtime.json")).sorted().toList()){
                Path relative=assets.relativize(path);if(relative.getNameCount()!=3||!relative.getName(1).toString().equals("native"))continue;
                var runtime=read(path);var source=runtime.getAsJsonObject("source_charge_controls");
                if(source==null||!source.get("runtime_enabled").getAsBoolean())continue;
                String name=path.getFileName().toString().replace("_runtime.json","");var mounts=read(path.resolveSibling(name+"_mounts.json"));
                var profile=NativeBowWorldPose.prepareProfile(runtime,mounts,resources);
                check(profile!=null,"active charge profile omitted");
                check(profile.root()==bone(source,source.getAsJsonObject("weapon_rig").getAsJsonArray("source").get(0).getAsJsonObject().get("hash").getAsString()),"weapon root changed");
                check(profile.units()==source.getAsJsonObject("weapon_rig").get("units_per_metre").getAsDouble(),"weapon unit scale changed");
                contact(profile.grip(),"grip",source,mounts);contact(profile.support(),"support",source,mounts);
                check(profile.clips().containsKey("idle")&&profile.clips().containsKey("reload_full"),"TP action routing incomplete");
                int preparedReads=reads[0];var a=new NativeChargeControls(profile.controls());var b=new NativeChargeControls(profile.controls());
                a.request("first");b.request("other");a.begin(.65f,false,.02f);b.begin(.2f,false,.02f);
                String idle=profile.clips().get("idle");var prior=a.sampleObjects("idle",idle,.37f,null,0).source();
                b.begin(1,true,.1f);check(a.phase()==.65f&&b.phase()==1,"TP charge state shared between sessions");
                same(prior,a.sampleObjects("idle",idle,.37f,null,0).source());
                String nock=profile.clips().get("reload_full");check(a.sampleObjects("reload_full",nock,.4f,null,0).source().length>0,"actual nock source not sampled");
                // Input documents can be released/mutated after compilation.
                source.getAsJsonArray("plans").asList().clear();source.getAsJsonObject("source_rig").getAsJsonArray("skeleton").asList().clear();
                mounts.getAsJsonObject("source").getAsJsonArray("rows").asList().clear();
                var replacement=new NativeChargeControls(profile.controls());replacement.begin(.65f,false,.02f);
                same(prior,replacement.sampleObjects("idle",idle,.37f,null,0).source());
                check(reads[0]==preparedReads,"new TP session reopened/decoded source controls");sampled+=2;
                profiles.put(ResourceLocation.fromNamespaceAndPath(relative.getName(0).toString(),name),profile);
            }
        }
        check(!profiles.isEmpty()&&!curves.isEmpty(),"no actual TP charge declarations checked");
        var inactive=new JsonObject();check(NativeBowWorldPose.prepareProfile(inactive,null,l->{throw new AssertionError("inactive curve read");})==null,"missing optional charge became mandatory");
        var disabled=new JsonObject();var charge=new JsonObject();charge.addProperty("runtime_enabled",false);disabled.add("source_charge_controls",charge);
        check(NativeBowWorldPose.prepareProfile(disabled,null,l->{throw new AssertionError("disabled curve read");})==null,"disabled charge admitted");
        var supplied=new HashMap<>(profiles);NativeBowWorldPose.installProfiles(supplied);supplied.clear();
        check(((Map<?,?>)field("profiles")).size()==profiles.size(),"published profiles retain caller mutable map");
        @SuppressWarnings("unchecked") var sessions=(Map<Object,Object>)field("SESSIONS");sessions.put(null,new Object());
        NativeBowWorldPose.clear();check(sessions.isEmpty(),"world/body retirement retained TP session");
        check(((Map<?,?>)field("profiles")).size()==profiles.size(),"world/body retirement cleared resource definitions");
        sessions.put(null,new Object());NativeBowWorldPose.installProfiles(Map.of());
        check(sessions.isEmpty()&&((Map<?,?>)field("profiles")).isEmpty(),"new generation retained stale TP definitions/sessions");
        int integrated=integrated(assets);
        var report=new JsonObject();report.addProperty("checks",checks);report.addProperty("tp_profiles",profiles.size());report.addProperty("unique_source_curves",curves.size());report.addProperty("integrated_fp_tp_roots",integrated);
        report.addProperty("sampled_actions",sampled);report.addProperty("session_source_reads",0);report.addProperty("gl_or_client_verified",false);
        if(args.length==2){Path output=Path.of(args[1]);if(output.getParent()!=null)Files.createDirectories(output.getParent());Files.writeString(output,new Gson().toJson(report));}
        System.out.println("PASS "+report);
    }
}
