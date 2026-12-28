package com.atlanticpho.destiny2mod.client.animation;

import com.google.gson.*;
import com.atlanticpho.destiny2mod.combat.SourceSwordProfile;
import java.nio.file.*;
import java.util.*;

/** Plain-Java checks of the production clock/cache and sword track sampler.
 * This does not construct a Minecraft client or certify visual fidelity. */
public final class SourceSwordPoseCacheChecks {
    private static int checks;
    private static int cachedEnabledCalls;
    private static final class CountingActions extends LinkedHashMap<String,SourceSwordProfile.Action> {
        int traversals;
        CountingActions(Map<String,SourceSwordProfile.Action> original) {super(original);}
        @Override public Set<Map.Entry<String,SourceSwordProfile.Action>> entrySet() {traversals++;return super.entrySet();}
    }
    private static void check(boolean condition,String message) {
        checks++;if(!condition)throw new AssertionError(message);
    }
    private static void close(double actual,double expected,String message) {
        check(Math.abs(actual-expected)<1e-12,message+": "+actual+" != "+expected);
    }
    private static void clocks() {
        var clock=new SourceSwordPoseCache<Object>();
        check(clock.begin(100),"Initial tick");clock.rate(.1);
        var zero=new Object();var rendered=new Object();clock.put(0,zero);clock.put(.75f,rendered);
        for(int i=0;i<2000;i++) {
            check(!clock.begin(100),"Same-tick activity/render queries do not advance");
            close(clock.phase(.75f),.075,"Render phase");
            close(clock.phase(0),0,"Activity query is read-only");
            check(clock.get(0)==zero&&clock.get(.75f)==rendered,"Independent activity/render cache entries");
        }
        check(clock.begin(101),"New tick");
        close(clock.phase(0),.1,"Commit exactly one tick");
        check(clock.get(0)==null&&clock.get(.75f)==null,"Tick invalidates samples");
        clock.rate(0);close(clock.phase(.9f),.1,"Stopped phase");
        check(clock.begin(102),"Stopped tick");close(clock.phase(0),.1,"Stopped clock stays still");
        clock.rate(.2);clock.put(.5f,rendered);clock.invalidate();
        check(clock.get(.5f)==null,"Same-tick action invalidation");close(clock.phase(.5f),.2,"Invalidation does not advance phase");
        check(clock.begin(105),"Skipped tick");close(clock.phase(0),.5,"Invisible catch-up bounded to two ticks");
        check(clock.begin(4),"Backwards/world clock reset");close(clock.phase(0),0,"Reset tick phase");
        clock.rate(Double.NaN);close(clock.phase(.5f),0,"Nonfinite rate rejected");
        clock.rate(.1);close(clock.phase(Float.NaN),0,"Nonfinite partial rejected");
        close(clock.phase(-1),0,"Negative partial bounded");close(clock.phase(2),.1,"Partial above one bounded");
        var fast=new SourceSwordPoseCache<Object>();var slow=new SourceSwordPoseCache<Object>();
        for(int tick=0;tick<200;tick++) {
            fast.begin(tick);slow.begin(tick);fast.rate(.037);slow.rate(.037);
            for(int frame=0;frame<60;frame++) {fast.phase(frame/60f);fast.phase(0);fast.phase(frame/60f);}
            slow.phase(.5f);slow.phase(0);
            close(fast.phase(.75f),slow.phase(.75f),"Render frequency independent phase");
        }
    }
    private static void profiles(Path root)throws Exception {
        var gson=new Gson();
        var registry=JsonParser.parseString(Files.readString(root.resolve("src/main/resources/assets/destiny2mod/generated_weapons.json"))).getAsJsonArray();
        for(var row:registry){
            var weaponRow=row.getAsJsonObject();
            if(!weaponRow.has("type")||!"sword".equals(weaponRow.get("type").getAsString()))continue;
            long weapon=Long.parseLong(weaponRow.get("id").getAsString().substring(7));
            var json=JsonParser.parseString(Files.readString(root.resolve("src/main/resources/assets/destiny2_gunpack/data/guns/weapon_"+weapon+"_data.json"))).getAsJsonObject().getAsJsonObject("source_sword");
            var profile=gson.fromJson(json,SourceSwordProfile.class);
            var actions=new CountingActions(profile.actions);profile.actions=actions;
            profile.validate();check(profile.enabled(),"Loaded sword enabled");int once=actions.traversals;
            check(once>0,"Resource validation traverses full action map");
            for(int i=0;i<10000;i++) {check(profile.enabled(),"Repeated enabled");cachedEnabledCalls++;}
            check(actions.traversals==once,"Repeated enabled does not traverse actions");
            profile.validate();check(actions.traversals>once,"Explicit validate forces traversal");
            String sha=profile.sourceSha256;profile.sourceSha256="invalid";
            boolean failed=false;try {profile.validate();}catch(IllegalArgumentException expected) {failed=true;}
            check(failed,"Explicit revalidation rejects invalid data");
            profile.sourceSha256=sha;int before=actions.traversals;
            profile.validate();check(profile.enabled()&&actions.traversals>before,"Repaired resource validates before publication");
            // A fresh resource object is checked at its loading boundary.
            var reload=gson.fromJson(json,SourceSwordProfile.class);reload.sourceSha256="invalid";
            failed=false;try {reload.validate();}catch(IllegalArgumentException expected) {failed=true;}
            check(failed,"Reload instance independently validates");
            profile.runtimeEnabled=false;check(!profile.enabled(),"Disabled profile");profile.runtimeEnabled=true;
            before=actions.traversals;check(profile.enabled()&&actions.traversals==before,"Enable selection does not traverse resource structure");
            check(!gson.toJsonTree(profile).getAsJsonObject().has("validated"),"Validation state not serialized");
        }
    }
    public static void main(String[] args)throws Exception {
        clocks();
        var root=Path.of(args[0]);profiles(root);long scalarComparisons=0;double worst=0;int clips=0,tracks=0;
        try(var paths=Files.list(root.resolve("src/main/resources/assets/destiny2mod/guardian_animations/swords"))) {
            for(var path:paths.filter(p->p.toString().endsWith(".json")).sorted().toList()) {
                var json=JsonParser.parseString(Files.readString(path)).getAsJsonObject();
                Map<String,List<GuardianMotionClips.Frame>> values=new HashMap<>();
                for(var entry:json.getAsJsonObject("tracks").entrySet()) {
                    List<GuardianMotionClips.Frame> frames=new ArrayList<>();
                    for(var row:entry.getValue().getAsJsonArray()) {
                        var a=row.getAsJsonArray();frames.add(new GuardianMotionClips.Frame(a.get(0).getAsFloat(),a.get(1).getAsFloat(),a.get(2).getAsFloat(),a.get(3).getAsFloat()));
                    }
                    values.put(entry.getKey(),List.copyOf(frames));
                }
                var interpolation=json.has("interpolation")&&"linear".equals(json.get("interpolation").getAsString())
                    ?GuardianMotionClips.Interpolation.LINEAR:GuardianMotionClips.Interpolation.SMOOTHSTEP;
                var clip=new GuardianMotionClips.Clip(json.get("length_ticks").getAsInt(),values,true,0,0,interpolation);
                Set<Float> times=new TreeSet<>(List.of(-1f,0f));
                for(var frames:values.values()){
                    float end=frames.getLast().tick();
                    times.add(end+1);
                    for(int i=0;i<137;i++)times.add(end*(i+.37f)/137);
                    for(var frame:frames)times.add(frame.tick());
                }
                for(float time:times){
                    var pose=SourceSwordPose.snapshot(clip,time);
                    for(var key:values.keySet()){
                        var expected=clip.sample(key,time);var actual=pose.get(key);
                        for(int axis=0;axis<3;axis++){
                            double error=Math.abs(expected[axis]-actual[axis]);worst=Math.max(worst,error);scalarComparisons++;
                            check(error<=.0001,"Track interpolation parity "+path.getFileName()+" "+key+" @"+time+" axis"+axis+" error"+error);
                        }
                    }
                }
                tracks+=values.size();
                clips++;
            }
        }
        var report=new LinkedHashMap<String,Object>();report.put("status","PASS");report.put("checks",checks);
        report.put("production_helpers",List.of(SourceSwordPoseCache.class.getName(),SourceSwordPose.class.getName()+".snapshot",SourceSwordProfile.class.getName()+".enabled/validate"));
        report.put("enabled_calls_without_action_retraversal",cachedEnabledCalls);
        report.put("source_clips",clips);report.put("source_tracks",tracks);report.put("scalar_comparisons",scalarComparisons);report.put("max_scalar_error",worst);
        report.put("actual_client_run",false);report.put("original_native_animation_fidelity_verified",false);report.put("fps_or_allocation_improvement_measured",false);
        Files.writeString(Path.of(args[1]),new GsonBuilder().setPrettyPrinting().create().toJson(report));
        System.out.println("PASS sword pose clock/cache + "+clips+" existing clips, "+scalarComparisons+" scalar comparisons; max error "+worst);
    }
}
