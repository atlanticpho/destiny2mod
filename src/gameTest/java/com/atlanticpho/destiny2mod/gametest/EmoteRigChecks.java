package com.atlanticpho.destiny2mod.gametest;
import com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips;
import com.atlanticpho.destiny2mod.client.mobility.*;
import com.google.gson.*;
import org.joml.*;
final class EmoteRigChecks {
    private static void check(boolean b,String m){if(!b)throw new IllegalStateException(m);}
    private static Vector3f value(GuardianMotionClips.Clip c,String key){return new Vector3f(c.sample(key,0));}
    private static Quaternionf rotation(GuardianMotionClips.Clip c,String key){var v=value(c,key).mul((float)java.lang.Math.PI/180);return new Quaternionf().rotationZYX(v.z,v.y,v.x);}
    private static Vector3f vector(JsonArray a){return new Vector3f(a.get(0).getAsFloat(),a.get(1).getAsFloat(),a.get(2).getAsFloat());}
    static void all(){
        for(String resource:new String[]{"/emote_rig_expected.json","/toast_rig_expected.json"})try(var in=EmoteRigChecks.class.getResourceAsStream(resource)){
            var rows=JsonParser.parseReader(new java.io.InputStreamReader(in,java.nio.charset.StandardCharsets.UTF_8)).getAsJsonArray();
            for(var entry:rows){var row=entry.getAsJsonObject();var c=EmotePose.sample(GuardianMotionClips.get("emotes/"+row.get("clip").getAsString()),row.get("tick").getAsFloat(),1);String p=row.get("part").getAsString();var r=rotation(c,p+".rotation");
                check(r.transform(new Vector3f(0,1,0)).distance(vector(row.getAsJsonArray("upper")))<.0001,"source upper direction "+row);
                check(r.mul(rotation(c,p+".joint_rotation")).transform(new Vector3f(0,1,0)).distance(vector(row.getAsJsonArray("lower")))<.0001,"source lower direction (forward axis) "+row);
                var bend=c.sample(p+".bend",0);float axis=-bend[0]*(float)java.lang.Math.PI/180,angle=bend[1]*(float)java.lang.Math.PI/180;
                var bendDirection=new Quaternionf().rotationAxis(angle,(float)java.lang.Math.cos(axis),0,(float)java.lang.Math.sin(axis)).transform(new Vector3f(0,1,0));
                check(bendDirection.distance(rotation(c,p+".joint_rotation").transform(new Vector3f(0,1,0)))<.0001,"bend fallback forward direction");
            }
        }catch(java.io.IOException e){throw new IllegalStateException(e);}
        for(String name:new String[]{"wave","titan_sit_enter","titan_sit_loop","titan_sit_exit","hunter_sit_enter","hunter_sit_loop","hunter_sit_exit","warlock_sit_enter","warlock_sit_loop","warlock_sit_exit","toast_enter","toast_loop","toast_exit"}){
            var source=GuardianMotionClips.get("emotes/"+name);check(source!=null,"emote loaded "+name);
            for(float t=0;t<=source.length();t+=.5f)for(float weight:new float[]{0,.5f,1})connected(EmotePose.sample(source,t,weight));
        }
        com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[EmoteRig] PASS 156 original upper/lower direction samples, 13 complete clips, interpolated/blended waist/shoulder/hip connections and bend direction");
    }
    private static void connected(GuardianMotionClips.Clip c){
        var torso=rotation(c,"torso.rotation");var origin=value(c,"torso.position");var hip=torso.transform(new Vector3f(0,12,0)).add(origin);var waist=torso.transform(new Vector3f(0,6,0)).add(origin);var upper=new Quaternionf(torso).mul(rotation(c,"torso.joint_rotation"));
        for(String part:new String[]{"head","leftArm","rightArm","leftLeg","rightLeg"}){
            var pivot=switch(part){case "leftArm"->new Vector3f(5,2,0);case "rightArm"->new Vector3f(-5,2,0);case "leftLeg"->new Vector3f(1.9f,12,0);case "rightLeg"->new Vector3f(-1.9f,12,0);default->new Vector3f();};
            boolean top=!part.endsWith("Leg");var expected=(top?upper:torso).transform(new Vector3f(pivot).sub(0,top?6:12,0)).add(top?waist:hip);
            check(expected.distance(value(c,part+".position").add(pivot))<.001,"detached emote "+part);
        }
    }
}
