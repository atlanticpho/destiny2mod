package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.client.render.NativeHunterGoldenSourceGrip;
import com.google.gson.*;
import java.lang.reflect.Method;
import java.nio.file.*;
import java.util.*;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Finite Golden source->ADS->action->single-contact-fit regression.
 * Uses packaged source curves and the production pure compositor/constraint.
 * No player, world, native VM, GL, client or Gradle is created. The temporary
 * registry contains only the three real action/reference resource pairs.
 */
public final class GoldenSingleFitCompositionCheck {
    private static final float RAD=(float)(Math.PI/180);
    private static final String[] ACTIONS={"dca2827a_adb5","425966ed_ad56","f38df485_ada9"};
    private static int boundaries;
    private static JsonObject json(Path path)throws Exception{
        return JsonParser.parseString(Files.readString(path)).getAsJsonObject();
    }
    private static GuardianMotionClips.Clip clip(Path assets,String name)throws Exception{
        return GuardianMotionClips.parse(json(assets.resolve("guardian_animations/"+name+".json")));
    }
    private static Vector3f vector(Map<String,float[]> p,String key){return new Vector3f(p.get(key));}
    private static Quaternionf rotation(Map<String,float[]> p,String key){
        var v=vector(p,key).mul(RAD);return new Quaternionf().rotationZYX(v.z,v.y,v.x);
    }
    private static Quaternionf forearm(Map<String,float[]> p){
        return rotation(p,"rightArm.rotation").mul(rotation(p,"rightArm.joint_rotation"));
    }
    private static Vector3f palm(Map<String,float[]> p,Vector3f anchor){
        return vector(p,"rightArm.position").add(-5,2,0)
            .add(rotation(p,"rightArm.rotation").transform(new Vector3f(0,4,0)))
            .add(forearm(p).transform(new Vector3f(anchor).sub(0,4,0)));
    }
    private static Vector3f gunOrigin(GuardianMotionClips.Clip pose,Vector3f anchor,Vector3f grip){
        var p=GuardianPoseComposition.snapshot(pose,0);
        return palm(p,anchor).sub(forearm(p).mul(rotation(p,"weapon.rotation")).transform(new Vector3f(grip).mul(16)));
    }
    private static double angle(Quaternionf a,Quaternionf b){
        var d=new Quaternionf(a).normalize().invert().mul(new Quaternionf(b).normalize());
        return Math.toDegrees(2*Math.atan2(Math.sqrt(d.x*d.x+d.y*d.y+d.z*d.z),Math.abs(d.w)));
    }
    private static GuardianMotionClips.Clip fit(GuardianMotionClips.Clip source,Vector3f right,Vector3f left,Vector3f grip){
        var p=GuardianPoseComposition.snapshot(source,0);
        if(!NativeSuperWristConstraint.fitGoldenContinuous(p,right,left,grip))
            throw new AssertionError("Real Golden source contact fit failed");
        return GuardianPoseComposition.frozen(p);
    }
    private static double difference(GuardianMotionClips.Clip a,GuardianMotionClips.Clip b){
        var first=GuardianPoseComposition.snapshot(a,0);var second=GuardianPoseComposition.snapshot(b,0);
        if(!first.keySet().equals(second.keySet()))throw new AssertionError("Restored composition channels differ");
        double error=0;
        for(String key:first.keySet()){
            if(key.endsWith("rotation"))error=Math.max(error,angle(rotation(first,key),rotation(second,key)));
            else error=Math.max(error,vector(first,key).distance(vector(second,key)));
        }
        return error;
    }
    private static void require(boolean value,String message){if(!value)throw new AssertionError(message);boundaries++;}
    private static void cacheBoundaries(GuardianMotionClips.Clip fitted,GuardianMotionClips.Clip source,
                                        GuardianMotionClips.Clip renderFit,GuardianMotionClips.Clip renderSource){
        var level=new Object();long cast=301;var c=new NativeGuardianSuperMotion.GoldenSources(level,cast);
        c.remember(70,0,fitted,source);c.remember(70,.4f,renderFit,renderSource);
        require(c.source(70,0,fitted)==source,"Zero partial slot lost its own source");
        require(c.source(70,.4f,renderFit)==renderSource,"Render partial slot lost its own source");
        require(c.source(70,.7f,renderFit)==renderFit,"A different render partial borrowed a source");
        var equal=new GuardianMotionClips.Clip(fitted.length(),fitted.tracks(),fitted.localRig(),
            fitted.blendIn(),fitted.blendOut(),fitted.interpolation());
        require(equal.equals(fitted)&&equal!=fitted,"Identity negative must be structurally equal");
        require(c.source(70,0,equal)==equal,"Structural equality impersonated a fitted object");
        require(c.source(71,0,fitted)==fitted,"New tick reused an old source");
        require(c.source(71,.4f,renderFit)==renderFit,"New tick retained the render slot");
        c.remember(71,0,fitted,source);
        var nextCast=new NativeGuardianSuperMotion.GoldenSources(level,cast+1);
        require(c.level==level&&c.cast!=nextCast.cast,"Cast identity boundary changed");
        require(nextCast.source(71,0,fitted)==fitted,"A fresh cast inherited old source slots");
        var nextLevel=new NativeGuardianSuperMotion.GoldenSources(new Object(),cast);
        require(c.level!=nextLevel.level&&c.cast==nextLevel.cast,"Level identity boundary changed");
        require(nextLevel.source(71,0,fitted)==fitted,"A fresh level inherited old source slots");
    }
    public static void main(String[] args)throws Exception{
        Path assets=Path.of(args[0]).resolve("assets/destiny2mod");
        var aim=clip(assets,"hunter_golden/native_245114_iron_sight_80a8a724");
        var aimRef=clip(assets,"hunter_golden/native_245114_iron_sight_80a8a724_reference");
        var registry=new HashMap<String,GuardianMotionClips.Clip>();
        for(String suffix:ACTIONS){String name="native_245114_priority_action_"+suffix;
            registry.put(name,clip(assets,name));registry.put(name+"_reference",clip(assets,name+"_reference"));}
        var clipsField=GuardianMotionClips.class.getDeclaredField("clips");clipsField.setAccessible(true);
        var previousRegistry=clipsField.get(null);clipsField.set(null,Map.copyOf(registry));
        var refsField=NativeHunterGoldenMotion.class.getDeclaredField("actionReferences");refsField.setAccessible(true);
        var previousRefs=refsField.get(null);refsField.set(null,null);
        Method ads=NativeHunterGoldenMotion.class.getDeclaredMethod("additive",GuardianMotionClips.Clip.class,
            GuardianMotionClips.Clip.class,GuardianMotionClips.Clip.class,float.class,float.class,boolean.class);
        ads.setAccessible(true);
        try{
            JsonObject tp=null;for(var value:json(assets.resolve("native_skills/hunter/golden_gun/held_bindings.json")).getAsJsonArray("bindings")){
                var row=value.getAsJsonObject();if(row.get("view").getAsString().equals("tp")){tp=row;break;}}
            if(tp==null)throw new AssertionError("Own Golden TP binding absent");
            float[] matrix=new float[16];for(int i=0;i<16;i++)matrix[i]=tp.getAsJsonArray("mesh_to_locator").get(i).getAsFloat();
            var rawGrip=NativeHunterGoldenSourceGrip.sourceSU();
            var grip=new Matrix4f().set(matrix).transformPosition(new Vector3f(rawGrip.y,-rawGrip.z,-rawGrip.x)
                .div(NativeSkillMetric.SOURCE_UNITS_PER_BLOCK));
            int cases=0;double maximumFixed=0,maximumOldShift=0;var groups=new JsonArray();
            GuardianMotionClips.Clip sampleFit=null,sampleSource=null,renderFit=null,renderSource=null;
            for(int bank:new int[]{36,37,64}){
                var raw=clip(assets,"super_layered/solar_375052468_row_"+bank);
                var base=GuardianPoseComposition.connected(GuardianPoseComposition.snapshot(raw,0));
                for(boolean aiming:new boolean[]{false,true})for(boolean slim:new boolean[]{false,true}){
                    var afterAds=aiming?(GuardianMotionClips.Clip)ads.invoke(null,base,aim,aimRef,aim.lastKeyTick(),1f,false):base;
                    var right=new Vector3f(slim?-.5f:-1,9,0);var left=new Vector3f(slim?.5f:1,9,0);
                    var fitted=fit(afterAds,right,left,grip);var cache=new NativeGuardianSuperMotion.GoldenSources(new Object(),42);
                    cache.remember(100,.4f,fitted,afterAds);var restored=cache.source(100,.4f,fitted);
                    require(restored==afterAds,"Base did not restore its exact post-ADS source");
                    double groupOld=0;
                    for(String suffix:ACTIONS){var action=registry.get("native_245114_priority_action_"+suffix);
                        for(float time:new float[]{0,action.lastKeyTick()/2,action.lastKeyTick()}){
                            var expected=fit(NativeHunterGoldenMotion.actionDelta(afterAds,action,time,1),right,left,grip);
                            var actual=fit(NativeHunterGoldenMotion.actionDelta(restored,action,time,1),right,left,grip);
                            var old=fit(NativeHunterGoldenMotion.actionDelta(fitted,action,time,1),right,left,grip);
                            maximumFixed=Math.max(maximumFixed,difference(expected,actual));
                            double shift=gunOrigin(expected,right,grip).distance(gunOrigin(old,right,grip));
                            groupOld=Math.max(groupOld,shift);maximumOldShift=Math.max(maximumOldShift,shift);cases++;
                        }
                    }
                    var group=new JsonObject();group.addProperty("bank",bank);group.addProperty("ADS",aiming);group.addProperty("slim",slim);
                    group.addProperty("old_extra_fit_max_gun_shift_pixels",groupOld);groups.add(group);
                    if(sampleFit==null){sampleFit=fitted;sampleSource=afterAds;}
                    else if(renderFit==null){renderFit=fitted;renderSource=afterAds;}
                }
            }
            cacheBoundaries(sampleFit,sampleSource,renderFit,renderSource);
            if(cases!=108||maximumFixed>1e-4||maximumOldShift<.5)
                throw new AssertionError("Golden single-fit regression boundary changed: "+cases+"/"+maximumFixed+"/"+maximumOldShift);
            var result=new JsonObject();result.addProperty("cases",cases);result.addProperty("cache_contract_checks",boundaries);
            result.addProperty("maximum_restored_vs_independent_single_fit_error",maximumFixed);
            result.addProperty("old_extra_fit_maximum_gun_shift_pixels",maximumOldShift);result.add("actual_source_groups",groups);
            result.addProperty("production_pure_actionDelta_executed",true);result.addProperty("production_constraint_executed",true);
            result.addProperty("production_GoldenSources_executed",true);result.addProperty("player_or_world_created",false);
            result.addProperty("native_VM_or_client_run",false);result.addProperty("visual_acceptance",false);
            result.addProperty("domain_boundary_scope","Actual level/cast fields and cold new-domain slots; no simulated player transition.");
            if(args.length>1)Files.writeString(Path.of(args[1]),new GsonBuilder().setPrettyPrinting().create().toJson(result)+"\n");
            System.out.println("GOLDEN_SINGLE_FIT_COMPOSITION_PASS cases="+cases+" cache_checks="+boundaries
                +" restored_error="+maximumFixed+" old_extra_fit_gun_shift_px="+maximumOldShift+" client=false visual=false");
        }finally{clipsField.set(null,previousRegistry);refsField.set(null,previousRefs);}
    }
    private GoldenSingleFitCompositionCheck(){}
}
