package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.atlanticpho.destiny2mod.perk.NativePerkStats;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** Actual installed declaration closure and fixed-definition/live-session ownership.
 * Run with compiled production classes, MC dependencies and the assets directory.
 * This check does not create a world, GL context, ItemStack or render event. */
public final class NativeProgressiveDefinitionsChecks {
    private record Curve(String location) {}
    private static int checks;
    private static void check(boolean yes,String why){checks++;if(!yes)throw new AssertionError(why);}
    private static JsonObject read(Path path){
        try{return JsonParser.parseString(Files.readString(path)).getAsJsonObject();}
        catch(java.io.IOException e){throw new IllegalStateException(path.toString(),e);}
    }
    private static Object field(Object value,String name)throws Exception{
        Field field=value.getClass().getDeclaredField(name);field.setAccessible(true);return field.get(value);
    }
    private static Path resource(Path assets,String location){String[] p=location.split(":",2);return assets.resolve(p[0]).resolve(p[1]);}
    private static Curve curve(JsonObject row){return new Curve(row.get("resource").getAsString());}
    private static NativePerkStats owner(JsonObject bundle){
        var stats=new NativePerkStats();stats.source=new Gson().fromJson(bundle.getAsJsonObject("providers").get("source"),NativePerkStats.Source.class);return stats;
    }
    private static void same(Map<String,NativeControlPosePlayer.Correction> left,Map<String,NativeControlPosePlayer.Correction> right){
        check(left.keySet().equals(right.keySet()),"prepared/explicit sampler output set");
        for(String key:left.keySet()){
            var a=left.get(key);var b=right.get(key);
            for(int c=0;c<4;c++)for(int r=0;r<4;r++)check(Double.doubleToLongBits(a.delta().get(c,r))==Double.doubleToLongBits(b.delta().get(c,r)),"changed original matrix "+key);
            check(java.util.Arrays.equals(a.restPixels(),b.restPixels()),"changed source rest "+key);
        }
    }
    public static void main(String[] args)throws Exception{
        if(args.length<1||args.length>2)throw new IllegalArgumentException("assets-directory [report.json]");
        Path assets=Path.of(args[0]);var displays=new LinkedHashMap<String,JsonObject>();
        try(var paths=Files.walk(assets)){
            for(Path path:paths.filter(p->p.getFileName().toString().endsWith(".json")).sorted().toList()){
                Path relative=assets.relativize(path);
                if(relative.getNameCount()<4||!relative.getName(1).toString().equals("display")||!relative.getName(2).toString().equals("guns"))continue;
                displays.put(relative.toString(),read(path));
            }
        }
        // Test-side source declaration truth, independent of the factory resolver.
        var declarations=new LinkedHashMap<String,JsonObject>();
        for(var display:displays.values()){
            String factory=display.has("state_machine")?display.get("state_machine").getAsString():null;String root=null;
            var params=display.getAsJsonObject("state_machine_param");
            if("destiny2_gunpack:native_source_state_machine".equals(factory))root=params.get("native_profile").getAsString();
            if("destiny2_gunpack:mountaintop_source_state_machine".equals(factory))root=params!=null&&params.has("native_profile")?params.get("native_profile").getAsString():"destiny2_gunpack:mountaintop";
            if(root!=null){String[] r=root.split(":",2);declarations.put(root,read(assets.resolve(r[0]).resolve("native/"+r[1]+"_runtime.json")));}
        }
        var expected=new HashSet<Curve>();var programs=new LinkedHashMap<String,JsonObject>();int supported=0;
        for(var entry:declarations.entrySet()){
            var document=entry.getValue();if(!document.has("scheduler")||!"native_full_pose_v1".equals(document.get("scheduler").getAsString()))continue;
            supported++;
            var charge=NativeSourceProfile.activeCharge(document);
            if(charge!=null)for(var row:charge.getAsJsonArray("clips"))expected.add(curve(row.getAsJsonObject()));
            var bundle=NativeSourceProfile.activeProgressive(document);if(bundle==null)continue;programs.put(entry.getKey(),bundle);
            if(bundle.get("schema").getAsInt()==2)for(var row:bundle.getAsJsonArray("clips"))expected.add(curve(row.getAsJsonObject()));
        }
        check(!programs.isEmpty()&&!expected.isEmpty(),"no installed progressive declarations");
        var loaded=new HashMap<Curve,NativeControlClip>();var reads=new HashMap<Curve,Integer>();
        NativeControlPosePlayer.Resources reader=(location)->{
            var key=new Curve(location);reads.merge(key,1,Integer::sum);
            try{
                byte[] bytes=Files.readAllBytes(resource(assets,location));
                var clip=new NativeControlClip(JsonParser.parseString(new String(bytes,java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject());loaded.put(key,clip);return clip;
            }catch(java.io.IOException e){throw new IllegalStateException(location,e);}
        };
        for(var source:declarations.values()){
            var projected=NativeProgressiveDefinitions.worldControls(new java.io.StringReader(source.toString()));
            check(projected.size()<=1&&java.util.Objects.equals(source.get("source_charge_controls"),
                  projected.get("source_charge_controls")),"world controls projection differs");
        }
        var profileReads=new HashMap<String,Integer>();
        var prepared=NativeProgressiveDefinitions.prepareDisplays(displays,root->{
            check(declarations.containsKey(root),"FP owner read nonreferenced/foreign runtime: "+root);
            profileReads.merge(root,1,Integer::sum);return declarations.get(root);
        },reader);
        check(profileReads.keySet().equals(declarations.keySet()),"missed actual display factory reference");
        check(profileReads.values().stream().allMatch(n->n==1),"same FP root parsed repeatedly across displays");
        check(prepared.size()==supported,"runtime schema selection differs from actual declarations");
        check(reads.keySet().equals(expected),"loaded undeclared control or missed declared control");
        check(reads.values().stream().allMatch(n->n==1),"shared payload decoded more than once per generation identity");
        int readCount=reads.values().stream().mapToInt(Integer::intValue).sum(),sampledPlans=0;
        String chosen=null;JsonObject chosenDocument=null;NativeProgressiveController.Definition chosenDefinition=null;
        for(var entry:programs.entrySet()){
            String id=entry.getKey();var bundle=entry.getValue();var runtime=prepared.get(id);
            check(runtime!=null&&runtime.progressive()!=null,"enabled source not prepared: "+id);
            check(runtime.profile().progressive==null,"raw progressive JSON retained beside compiled definition");
            var investment=owner(bundle);var a=new NativeProgressiveController(runtime.progressive(),investment,()->.1);var b=new NativeProgressiveController(runtime.progressive(),investment,()->.9);
            check(field(a,"session")!=field(b,"session"),"sessions shared between held weapons");
            check(field(a,"clocks")!=field(b,"clocks"),"layer clocks shared between held weapons");
            check(field(a,"poseCache")!=field(b,"poseCache")&&field(a,"channelCache")!=field(b,"channelCache"),"sample caches shared between held weapons");
            var sa=(NativeAnimationInputSession)field(a,"session");var sb=(NativeAnimationInputSession)field(b,"session");
            check(sa.parameters()!=sb.parameters(),"mutable parameter states shared");
            check(field(sa,"definition")==field(sb,"definition"),"fixed parameter/route definition recompiled per held instance");
            var player=(NativeControlPosePlayer)field(a,"controlPlayer");
            check(player==field(b,"controlPlayer"),"fixed rig/control plan recompiled per held instance");
            if(player!=null){
                // Independent explicit-reader player: same declared source payloads,
                // no resource-owner/player cache and no controller runtime state.
                var reference=new NativeControlPosePlayer(bundle,(NativeControlPosePlayer.Resources)(location)->loaded.get(new Curve(location)));
                for(var value:bundle.getAsJsonArray("plans")){
                    var plan=value.getAsJsonObject();String action=plan.get("action").getAsString(),clip=plan.get("base_clip").getAsString();
                    for(float phase:new float[]{0,.371f,1})same(player.sample(action,clip,phase,null,0,key->.5,(i,c,s,d)->phase),reference.sample(action,clip,phase,null,0,key->.5,(i,c,s,d)->phase));
                    sampledPlans++;
                }
                if(chosen==null){chosen=id;chosenDocument=declarations.get(id).deepCopy();chosenDefinition=runtime.progressive();}
            }
        }
        check(reads.values().stream().mapToInt(Integer::intValue).sum()==readCount,"creating or sampling held controllers reread source payloads");
        check(sampledPlans>0&&chosen!=null,"no actual source control plan sampled");
        var selectedBundle=programs.get(chosen);var selectedOwner=owner(selectedBundle);
        var selectedPlayer=(NativeControlPosePlayer)field(new NativeProgressiveController(chosenDefinition,selectedOwner,()->.2),"controlPlayer");
        var firstPlan=selectedBundle.getAsJsonArray("plans").get(0).getAsJsonObject();String action=firstPlan.get("action").getAsString(),clip=firstPlan.get("base_clip").getAsString();
        var priorSample=selectedPlayer.sample(action,clip,.37f,null,0,key->.5,(i,c,s,d)->.37f);
        // Input JSON is caller-owned and may be discarded/mutated after prepare.
        selectedBundle.getAsJsonObject("providers").getAsJsonObject("source").addProperty("inventory_hash","changed_after_prepare");
        selectedBundle.getAsJsonObject("parameters").getAsJsonObject("parameters").entrySet().clear();
        selectedBundle.getAsJsonArray("plans").asList().clear();selectedBundle.getAsJsonObject("source_rig").getAsJsonArray("controls_rest").asList().clear();
        var another=new NativeProgressiveController(chosenDefinition,selectedOwner,()->.8);
        check(field(another,"controlPlayer")==selectedPlayer,"prepared source player replaced by caller JSON");
        same(priorSample,selectedPlayer.sample(action,clip,.37f,null,0,key->.5,(i,c,s,d)->.37f));
        NativeProgressiveDefinitions.apply(new NativeProgressiveDefinitions.Generation(prepared,Map.of()));
        check(NativeProgressiveDefinitions.require(chosen)==prepared.get(chosen),"published snapshot mismatch");
        try{
            NativeProgressiveDefinitions.prepareDefinitions(Map.of(chosen,chosenDocument),l->{throw new IllegalArgumentException("missing declared payload "+l);});
            throw new AssertionError("missing declared resource was swallowed");
        }catch(IllegalArgumentException expectedFailure){check(expectedFailure.getMessage().startsWith("missing declared payload"),"changed missing-resource boundary");}
        check(NativeProgressiveDefinitions.require(chosen)==prepared.get(chosen),"failed prepare replaced published generation");
        String alias="ownership_fixture:new_structurally_valid_source";
        var newDisplay=new JsonObject();newDisplay.addProperty("state_machine","destiny2_gunpack:native_source_state_machine");
        var newParams=new JsonObject();newParams.addProperty("native_profile",alias);newDisplay.add("state_machine_param",newParams);
        final JsonObject aliasDocument=chosenDocument;
        var aliasGeneration=NativeProgressiveDefinitions.prepareDisplays(Map.of("unlisted_new_gun_display",newDisplay),root->{
            check(alias.equals(root),"new gun reference was rewritten");return aliasDocument;
        },reader);
        check(aliasGeneration.size()==1&&aliasGeneration.get(alias).progressive()!=null,"new valid declaration requires Java weapon ID whitelist");
        check(aliasGeneration.get(alias).progressive()!=chosenDefinition,"definition retained across resource generations");
        var aliasController=new NativeProgressiveController(aliasGeneration.get(alias).progressive(),selectedOwner,()->.4);
        check(field(aliasController,"controlPlayer")!=selectedPlayer,"rig/plan compilation escaped resource generation");
        var unrelated=new JsonObject();unrelated.addProperty("state_machine","unregistered:new_factory");unrelated.add("state_machine_param",newParams);
        var noProfile=new JsonObject();noProfile.addProperty("state_machine","destiny2_gunpack:native_source_state_machine");
        var vanillaDisplay=new JsonObject();vanillaDisplay.add("state_machine",com.google.gson.JsonNull.INSTANCE);vanillaDisplay.add("state_machine_param",com.google.gson.JsonNull.INSTANCE);
        var noDependencies=NativeProgressiveDefinitions.prepareDisplays(Map.of("unknown",unrelated,"optional",noProfile,"default",vanillaDisplay),root->{throw new AssertionError("optional/unknown factory read runtime "+root);},reader);
        check(noDependencies.isEmpty(),"unknown/default/optional factory acquired an FP resource contract");
        check(GunAnimationStateMachines.nativeProfileReference(null,newParams)==null,"default factory gained an FP dependency");
        check(GunAnimationStateMachines.nativeProfileReference("unregistered:new_factory",newParams)==null,"unknown factory fallback gained an FP dependency");
        check("destiny2_gunpack:mountaintop".equals(GunAnimationStateMachines.nativeProfileReference("destiny2_gunpack:mountaintop_source_state_machine",null)),"legacy factory no-parameter default changed");
        check(alias.equals(GunAnimationStateMachines.nativeProfileReference("destiny2_gunpack:mountaintop_source_state_machine",newParams)),"explicit profile no longer overrides legacy default");
        var invalidType=new JsonObject();invalidType.addProperty("native_profile",42);
        check("destiny2_gunpack:mountaintop".equals(GunAnimationStateMachines.nativeProfileReference("destiny2_gunpack:mountaintop_source_state_machine",invalidType)),"non-string profile no longer uses legacy default");
        var report=new JsonObject();report.addProperty("checks",checks);report.addProperty("display_declarations",displays.size());report.addProperty("referenced_runtimes",declarations.size());report.addProperty("supported_schedulers",supported);report.addProperty("progressive_programs",programs.size());report.addProperty("unique_declared_clips",expected.size());report.addProperty("sampled_source_plans",sampledPlans);
        report.addProperty("closure_exact",true);report.addProperty("controller_creation_source_reads",0);report.addProperty("held_sessions_independent",true);report.addProperty("prepared_vs_explicit_player_bitwise_equal",true);report.addProperty("gl_or_client_verified",false);
        if(args.length==2){Path output=Path.of(args[1]);if(output.getParent()!=null)Files.createDirectories(output.getParent());Files.writeString(output,new Gson().toJson(report));}
        System.out.println("PASS "+report);
    }
}
