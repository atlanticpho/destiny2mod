package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.animation.NativeGuardianWeaponActions;
import com.atlanticpho.destiny2mod.client.animation.SourceSwordPoseCache;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeChargeControls;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeControlPosePlayer;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeObjectPoseMapper;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockGunModel;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockPart;
import com.atlanticpho.destiny2mod.combat.SourceBowProfile;
import com.google.gson.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4d;
import org.joml.Quaterniond;
import org.joml.Vector3d;
import org.joml.Vector3f;

/** Original weapon-only charge/nock controls in the TP owner. The FP camera,
 * FP arms and model root are deliberately absent from the applied pose. */
public final class NativeBowWorldPose implements AutoCloseable {
    public record Contact(int bone,Matrix4d local){
        public Contact { local=new Matrix4d(local); }
        @Override public Matrix4d local(){return new Matrix4d(local);}
    }
    public record Profile(NativeChargeControls.Definition controls,int root,double units,Contact grip,Contact support,
                          Map<String,String> clips,Map<String,Float> durations){
        public Profile { clips=Map.copyOf(clips);durations=Map.copyOf(durations); }
    }
    public record Frame(Map<String,NativeObjectPoseMapper.LocalPose> parts,Vector3f grip,Vector3f support,float charge,boolean nocking){}
    private static volatile Map<ResourceLocation,Profile> profiles=Map.of();
    private static final Map<Player,Session> SESSIONS=new WeakHashMap<>();
    private static Object world;
    public static long appliedFrames;
    private static final class Session {
        ItemStack stack;int slot;ResourceLocation id;NativeChargeControls controls;
        double updated=Double.NaN,cachedTime=Double.NaN;long frame=-1;
        Frame cached;
    }
    private BedrockPart[] previous;
    private float[] values;
    private int count;
    public static void release(Player player){SESSIONS.remove(player);}
    /** Resource definitions are installed by the shared reload owner. World or
     * body-pose retirement only releases the mutable player sessions. */
    public static void clear(){SESSIONS.clear();world=null;}
    public static void installProfiles(Map<ResourceLocation,Profile> prepared){
        profiles=Map.copyOf(prepared);SESSIONS.clear();
    }
    private static void resources(){var mc=Minecraft.getInstance();
        if(world!=mc.level){SESSIONS.clear();world=mc.level;}
    }
    /** Compile the actual TP runtime/mount pair during resource preparation.
     * Curves use the same generation-owned reader as the FP definitions. */
    public static Profile prepareProfile(JsonObject runtime,JsonObject mounts,NativeControlPosePlayer.Resources resources){
        var source=runtime.getAsJsonObject("source_charge_controls");
        if(source==null||!source.get("runtime_enabled").getAsBoolean())return null;
        var sockets=mounts.getAsJsonObject("source").getAsJsonArray("rows");
        var names=new HashMap<Long,Integer>();
        for(var row:source.getAsJsonObject("source_rig").getAsJsonArray("skeleton")){
            var bone=row.getAsJsonObject();names.put(Long.parseUnsignedLong(bone.get("hash").getAsString(),16),bone.get("index").getAsInt());
        }
        Contact grip=null,support=null;
        for(var row:sockets){var socket=row.getAsJsonObject();String name=socket.has("name")&&!socket.get("name").isJsonNull()?socket.get("name").getAsString():"";
            if(!name.equals("grip")&&!name.equals("support"))continue;
            int bone=names.get(Long.parseUnsignedLong(socket.get("parent_hash").getAsString(),16));
            var contact=new Contact(bone,matrix(socket.getAsJsonArray("local_matrix")));
            if(name.equals("grip"))grip=contact;else support=contact;
        }
        var rig=source.getAsJsonObject("weapon_rig");
        int root=names.get(Long.parseUnsignedLong(rig.getAsJsonArray("source").get(0).getAsJsonObject().get("hash").getAsString(),16));
        var clips=new HashMap<String,String>();var durations=new HashMap<String,Float>();
        for(var row:source.getAsJsonArray("plans")){var plan=row.getAsJsonObject();clips.put(plan.get("action").getAsString(),plan.get("base_clip").getAsString());}
        for(var row:source.getAsJsonArray("clips")){var clip=row.getAsJsonObject();durations.put(clip.get("tag").getAsString(),clip.get("duration_seconds").getAsFloat());}
        if(grip==null||support==null||!clips.containsKey("idle")||!clips.containsKey("reload_full"))throw new IllegalArgumentException("Original bow contact/action owner is incomplete");
        return new Profile(new NativeChargeControls.Definition(source,resources),root,rig.get("units_per_metre").getAsDouble(),grip,support,clips,durations);
    }
    public static Frame sample(Player player,ItemStack stack,float partial){
        resources();if(SourceBowProfile.of(stack)==null||player.level()!=world||!NativeWeaponInstance.same(stack,player.getMainHandItem()))return null;
        var gun=IGun.getIGunOrNull(stack);if(gun==null)return null;var id=gun.getGunId(stack);var p=profiles.get(id);if(p==null)return null;
        var s=SESSIONS.get(player);int slot=NativeWeaponInstance.slot(player);
        if(s==null||!s.id.equals(id)||s.slot!=slot||!NativeWeaponInstance.same(s.stack,stack)){
            s=new Session();s.stack=stack.copy();s.slot=slot;s.id=id;s.controls=new NativeChargeControls(p.controls);SESSIONS.put(player,s);
        }
        double now=player.level().getGameTime()+SourceSwordPoseCache.partial(partial);long frame=GuardianPoseSockets.frame();
        if(s.frame==frame&&s.cachedTime==now)return s.cached;
        var mc=Minecraft.getInstance();float charge=0;boolean held=false;String token=null;
        if(player==mc.player){var input=com.atlanticpho.destiny2mod.client.input.WeaponChargeInput.renderSnapshot(stack);
            if(input!=null){charge=input.fraction();held=!input.released();token=input.token();}}
        else {var input=com.atlanticpho.destiny2mod.client.sound.NativeChargeAudio.renderSnapshot(player,stack);
            if(input!=null){charge=Math.clamp(input.elapsedSeconds()/input.durationSeconds(),0,1);held=true;token="remote";}}
        float dt=Double.isNaN(s.updated)||now<=s.updated?0:(float)((now-s.updated)/20.);s.updated=Math.max(Double.isNaN(s.updated)?now:s.updated,now);
        s.controls.request(token);s.controls.begin(charge,held&&charge>=1,dt);
        float nock=NativeGuardianWeaponActions.bowNockPhase(player,partial);boolean nocking=nock>=0;
        String action=nocking?"reload_full":"idle",clip=p.clips.get(action);
        float phase=nocking?nock:(float)((now/20.)%p.durations.get(clip))/p.durations.get(clip);
        var objects=s.controls.sampleObjects(action,clip,phase,null,0);
        var inverse=transform(objects.source()[p.root]).invert();
        var grip=contact(p.grip,inverse,objects.source(),p.units);var support=contact(p.support,inverse,objects.source(),p.units);
        s.cached=new Frame(objects.mapped(),grip,support,charge,nocking);s.cachedTime=now;s.frame=frame;return s.cached;
    }
    public static NativeBowWorldPose begin(BedrockGunModel model,ItemStack stack,Player player,float partial){
        var scope=new NativeBowWorldPose();if(player==null)return scope;var frame=sample(player,stack,partial);if(frame==null)return scope;
        scope.previous=new BedrockPart[frame.parts.size()];
        scope.values=new float[frame.parts.size()*10];
        for(var row:frame.parts.entrySet()){
            var part=model.getNode(row.getKey());
            if(part==null||part.name==null||!part.name.startsWith("native_")||part.getParent()==null||part.getParent().name==null||!part.getParent().name.startsWith("native_"))continue;
            int index=scope.count*10;scope.previous[scope.count++]=part;
            scope.values[index++]=part.offsetX;
            scope.values[index++]=part.offsetY;
            scope.values[index++]=part.offsetZ;
            scope.values[index++]=part.additionalQuaternion.x;
            scope.values[index++]=part.additionalQuaternion.y;
            scope.values[index++]=part.additionalQuaternion.z;
            scope.values[index++]=part.additionalQuaternion.w;
            scope.values[index++]=part.xScale;
            scope.values[index++]=part.yScale;
            scope.values[index++]=part.zScale;
            var pose=row.getValue();var position=pose.positionPixels();var rotation=pose.rotationXyzw();var size=pose.scale();
            part.offsetX=(float)position[0]/16;part.offsetY=-(float)position[1]/16;part.offsetZ=(float)position[2]/16;
            part.additionalQuaternion.set((float)rotation[0],(float)rotation[1],(float)rotation[2],(float)rotation[3]);
            part.xScale=(float)size[0];part.yScale=(float)size[1];part.zScale=(float)size[2];
        }
        if(scope.count!=0)appliedFrames++;
        return scope;
    }
    public static NativeBowWorldPose begin(BedrockGunModel model,ItemStack stack){
        var context=HeldWeaponRenderContext.current();
        return context!=null&&context.owner() instanceof Player p?begin(model,stack,p,context.partialTick()):new NativeBowWorldPose();
    }
    @Override public void close(){
        while(count>0){
            var p=previous[--count];previous[count]=null;int i=count*10;
            p.offsetX=values[i];p.offsetY=values[i+1];p.offsetZ=values[i+2];
            p.additionalQuaternion.set(values[i+3],values[i+4],values[i+5],values[i+6]);
            p.xScale=values[i+7];p.yScale=values[i+8];p.zScale=values[i+9];
        }
    }
    private static Vector3f contact(Contact contact,Matrix4d inverse,double[][] source,double units){
        var point=new Matrix4d(inverse).mul(transform(source[contact.bone])).mul(contact.local).getTranslation(new Vector3d());
        return new Vector3f((float)(point.y*units),(float)(-point.z*units),(float)(-point.x*units));
    }
    private static Matrix4d transform(double[] v){return new Matrix4d().translationRotateScale(new Vector3d(v[4],v[5],v[6]),new Quaterniond(v[0],v[1],v[2],v[3]).normalize(),v[7]);}
    private static Matrix4d matrix(JsonArray v){var m=new Matrix4d();for(int r=0;r<4;r++)for(int c=0;c<4;c++)m.set(c,r,v.get(r).getAsJsonArray().get(c).getAsDouble());return m.determineProperties();}
    private NativeBowWorldPose(){}
}
