package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.resource.manager.ResourceNumbers;
import com.atlanticpho.destiny2mod.resource.manager.ClientArrayInput;

import com.google.gson.*;
import com.google.gson.stream.JsonReader;
import java.io.IOException;
import java.io.Reader;
import com.atlanticpho.destiny2mod.client.PreparedJson;
import com.atlanticpho.destiny2mod.Destiny2Mod;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.profiling.ProfilerFiller;
import java.util.*;

/** Editable authored tracks. Rotations/bends in degrees, translations in model pixels. */
public final class GuardianMotionClips extends SimplePreparableReloadListener<Map<String,GuardianMotionClips.Motion>> {
    // Native idle cycles can exceed five seconds; preserve their source period.
    // Cast lifetime/legality remains owned by the action definitions and server.
    public static final int MAX_LENGTH_TICKS=20*60;
    public record Frame(float tick,float x,float y,float z){}
    // Keep the public List view for tools and clip composition. The animation
    // sampler reads the arrays directly, including for wrist rotations.
    private static final class Track extends AbstractList<Frame> implements RandomAccess {
        private float[] ticks,xyz;
        private int count;
        Track(int size) {
            ticks=new float[size];
            xyz=new float[size*3];
        }
        private void key(float tick,float x,float y,float z){
            if(count==ticks.length){
                int size=count*2;
                ticks=Arrays.copyOf(ticks,size);
                xyz=Arrays.copyOf(xyz,size*3);
            }
            ticks[count]=tick;
            int at=3*count++;
            xyz[at]=x;xyz[at+1]=y;xyz[at+2]=z;
        }
        // Called only during loading, before the immutable clip is published.
        private void finish(float[] shared){
            if(shared!=null && shared.length==count && Arrays.equals(ticks,0,count,shared,0,count))ticks=shared;
            else if(count!=ticks.length)ticks=Arrays.copyOf(ticks,count);
            int used=count*3;
            if(count>1 && Arrays.equals(xyz,0,used-3,xyz,3,used))used=3;
            if(used!=xyz.length)xyz=Arrays.copyOf(xyz,used);
        }
        @Override public int size(){return count;}
        @Override public Frame get(int i){
            int a=xyz.length==3?0:i*3;
            return new Frame(ticks[i],xyz[a],xyz[a+1],xyz[a+2]);
        }
    }
    public enum Interpolation { SMOOTHSTEP, LINEAR }
    public record Clip(int length,Map<String,List<Frame>> tracks,boolean localRig,float blendIn,float blendOut,Interpolation interpolation,boolean exactBody,
                       float phaseStartTick,float phaseEndTick,float phaseDurationTicks,Map<String,float[]> namedOutputs,int activityClass,float lastKeyTick) {
        public Clip(int length,Map<String,List<Frame>> tracks,boolean localRig,float blendIn,float blendOut,Interpolation interpolation,boolean exactBody,
                    float phaseStartTick,float phaseEndTick,float phaseDurationTicks,Map<String,float[]> namedOutputs,int activityClass) {
            this(length,tracks,localRig,blendIn,blendOut,interpolation,exactBody,phaseStartTick,phaseEndTick,phaseDurationTicks,namedOutputs,activityClass,endTick(tracks));
        }
        public Clip { Objects.requireNonNull(interpolation,"interpolation"); }
        public Clip(int length,Map<String,List<Frame>> tracks,boolean localRig,float blendIn,float blendOut,Interpolation interpolation,boolean exactBody,
                    float phaseStartTick,float phaseEndTick,float phaseDurationTicks,Map<String,float[]> namedOutputs){
            this(length,tracks,localRig,blendIn,blendOut,interpolation,exactBody,phaseStartTick,phaseEndTick,phaseDurationTicks,namedOutputs,0);
        }
        public Clip(int length,Map<String,List<Frame>> tracks,boolean localRig,float blendIn,float blendOut,Interpolation interpolation,boolean exactBody,
                    float phaseStartTick,float phaseEndTick,float phaseDurationTicks){
            this(length,tracks,localRig,blendIn,blendOut,interpolation,exactBody,phaseStartTick,phaseEndTick,phaseDurationTicks,Map.of());
        }
        public Clip(int length,Map<String,List<Frame>> tracks,boolean localRig,float blendIn,float blendOut,Interpolation interpolation){
            this(length,tracks,localRig,blendIn,blendOut,interpolation,localRig&&exactBodyTracks(tracks),0,0,0);
        }
        private static boolean exactBodyTracks(Map<String,?> tracks){
            if(!tracks.containsKey("head.position")||!tracks.containsKey("head.rotation"))return false;
            if(!tracks.containsKey("torso.position")||!tracks.containsKey("torso.rotation")||!tracks.containsKey("torso.joint_rotation"))return false;
            if(!tracks.containsKey("leftArm.position")||!tracks.containsKey("leftArm.rotation")||!tracks.containsKey("leftArm.joint_rotation"))return false;
            if(!tracks.containsKey("rightArm.position")||!tracks.containsKey("rightArm.rotation")||!tracks.containsKey("rightArm.joint_rotation"))return false;
            if(!tracks.containsKey("leftLeg.position")||!tracks.containsKey("leftLeg.rotation")||!tracks.containsKey("leftLeg.joint_rotation"))return false;
            if(!tracks.containsKey("rightLeg.position")||!tracks.containsKey("rightLeg.rotation")||!tracks.containsKey("rightLeg.joint_rotation"))return false;
            return true;
        }
        public Clip(int length,Map<String,List<Frame>> tracks,boolean localRig,float blendIn,float blendOut){this(length,tracks,localRig,blendIn,blendOut,Interpolation.SMOOTHSTEP);}
        public Clip(int length,Map<String,List<Frame>> tracks,boolean localRig){this(length,tracks,localRig,2,3);}
        private static float endTick(Map<String,List<Frame>> tracks){
            float end=0;
            for(var keys:tracks.values()){
                if(keys.isEmpty()) continue;
                end=Math.max(end,keys instanceof Track track ? track.ticks[track.ticks.length-1] : keys.getLast().tick());
            }
            return end;
        }
        /** Source movement markers change only their interval's rate. Outside
         * that interval the original clock runs at one source second per second. */
        public float phaseTime(float elapsed){
            if(elapsed<=phaseStartTick)return elapsed;
            float phaseElapsed=elapsed-phaseStartTick;
            return phaseElapsed<phaseDurationTicks
                    ?phaseStartTick+phaseElapsed*(phaseEndTick-phaseStartTick)/phaseDurationTicks
                    :phaseEndTick+phaseElapsed-phaseDurationTicks;
        }
        public float weight(float elapsed,int duration){return Math.clamp(Math.min(blendIn<=0?1:elapsed/blendIn,blendOut<=0?1:(duration-elapsed)/blendOut),0,1);}
        /** Prepared source named float4 curves. These are independent of bone masks and pose fade. */
        public boolean namedOutput(String name,float time,float[] destination){
            var keys=namedOutputs.get(name);if(keys==null)return false;
            int end=keys.length/5;
            int low=1,high=end;
            while(low<high){
                int mid=(low+high)>>>1;
                if(time<=keys[mid*5])high=mid;
                else low=mid+1;
            }
            int a=(low-1)*5,b=Math.min(low,end-1)*5;
            float t=a==b?0:Math.clamp((time-keys[a])/(keys[b]-keys[a]),0,1);
            for(int i=0;i<4;i++)destination[i]=keys[a+i+1]+(keys[b+i+1]-keys[a+i+1])*t;
            return true;
        }
        public float[] sample(String key,float time) {return sample(key,time,null);}
        private static float[] write(float[] dst,float x,float y,float z){
            if(dst==null)return new float[]{x,y,z};
            dst[0]=x;dst[1]=y;dst[2]=z;return dst;
        }
        float[] sample(String key,float time,float[] dst) {
            var frames=tracks.get(key);if(frames==null)return null;
            Track track=frames instanceof Track packed?packed:null;
            int a=0,b=frames.size()-1;
            float start=track==null?frames.getFirst().tick():track.ticks[0];
            float end=track==null?frames.getLast().tick():track.ticks[b];
            if(time<=start){
                if(track!=null)return write(dst,track.xyz[0],track.xyz[1],track.xyz[2]);
                var first=frames.getFirst();
                return write(dst,first.x(),first.y(),first.z());
            }
            // Preserve the authored endpoint pair past the end of the track.
            if(time<=end){
                int low=1,high=b;
                while(low<high){
                    int mid=(low+high)>>>1;
                    if(time<=(track==null?frames.get(mid).tick():track.ticks[mid]))high=mid;
                    else low=mid+1;
                }
                a=low-1;b=low;
                start=track==null?frames.get(a).tick():track.ticks[a];
                end=track==null?frames.get(b).tick():track.ticks[b];
            }
            float alpha=Math.clamp((time-start)/Math.max(.001f,end-start),0,1);
            if(interpolation==Interpolation.SMOOTHSTEP)alpha=alpha*alpha*(3-2*alpha);
            float ax,ay,az,bx,by,bz;
            if(track!=null){
                float[] xyz=track.xyz;
                if(xyz.length==3)a=b=0;
                ax=xyz[3*a];ay=xyz[3*a+1];az=xyz[3*a+2];
                bx=xyz[3*b];by=xyz[3*b+1];bz=xyz[3*b+2];
            }else{
                Frame first=frames.get(a),last=frames.get(b);
                ax=first.x();ay=first.y();az=first.z();
                bx=last.x();by=last.y();bz=last.z();
            }
            boolean rotationKey=key.endsWith(".rotation")||key.endsWith(".joint_rotation");
            if(rotationKey&&(tracks.containsKey("weapon.wrist_source_contract")
                    ||key.equals("leftHand.rotation")||key.equals("rightHand.rotation"))){
                if(alpha<=0)return write(dst,ax,ay,az);
                if(alpha>=1)return write(dst,bx,by,bz);
                return rotationAngles(quaternion(ax,ay,az).slerp(quaternion(bx,by,bz),alpha),dst==null?new float[3]:dst,0);
            }
            return write(dst,ax+(bx-ax)*alpha,ay+(by-ay)*alpha,az+(bz-az)*alpha);
        }
    }
    public static final GuardianMotionClips INSTANCE=new GuardianMotionClips();
    private static final PreparedJson<Clip> preparedClips=new PreparedJson<>(reader->read(reader,new JsonObject()));
    private static final PreparedJson<Clip> bundledClips=new PreparedJson<>(reader->
            readTracks(new com.atlanticpho.destiny2mod.resource.manager.GeometryReader(reader),new JsonObject(),false));
    private static volatile Map<String,Motion> clips=Map.of();
    private static volatile Map<String,Clip> weaponClips=Map.of();
    public static Clip get(String name){
        if(name.startsWith("weapons/"))return weaponClips.get(name);
        Motion motion=clips.get(name);
        return motion==null?null:motion.clip();
    }

    static void weapons(Map<String,Clip> prepared){weaponClips=prepared;}

    static Map<String,Clip> prepareWeapons(ResourceManager manager,Set<String> names)throws IOException {
        var result=new HashMap<String,Clip>();
        for(var name:names){
            var id=net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("destiny2mod","guardian_animations/"+name+".json");
            var source=ClientArrayInput.resolve(manager,id);
            var resource=source.resource();
            if(!source.binary()){
                result.put(name,prepareClip(resource,id.toString()));
                continue;
            }
            try(var stream=resource.open()){
                var input=new ClientArrayInput(stream,0x504f5301);
                var metadata=input.metadata();
                var tracks=new HashMap<String,List<Frame>>();
                int count=input.count(65536);
                for(int i=0;i<count;i++){
                    var key=input.readUTF();
                    int length=input.count(1<<18);
                    var rows=new Track(length);
                    for(int row=0;row<length;row++)
                        rows.key(input.scalar(),input.scalar(),input.scalar(),input.scalar());
                    tracks.put(key,rows);
                }
                input.end();
                result.put(name,bind(metadata,tracks));
            }
        }
        return Map.copyOf(result);
    }
    /** Read the pose once. Scene owners also need the registration and clip
     * identity, so retain only non-track fields in the caller's metadata. */
    public static Clip read(Reader input, JsonObject metadata) throws IOException {
        var in=new JsonReader(input);
        in.setLenient(true);
        return readTracks(in,metadata,true);
    }
    private static Clip readTracks(JsonReader in, JsonObject metadata,boolean fullMetadata) throws IOException {
        Map<String,List<Frame>> tracks=new HashMap<>();
        in.beginObject();
        while(in.hasNext()){
            String name=in.nextName();
            if(!name.equals("tracks")){
                if(fullMetadata||BINDING_FIELDS.contains(name))metadata.add(name,JsonParser.parseReader(in));
                else in.skipValue();
                continue;
            }
            in.beginObject();
            while(in.hasNext()){
                String key=in.nextName();
                var frames=new Track(4);
                in.beginArray();
                while(in.hasNext()){
                    in.beginArray();
                    frames.key(scalar(in),scalar(in),scalar(in),scalar(in));
                    in.endArray();
                }
                in.endArray();
                tracks.put(key,frames);
            }
            in.endObject();
        }
        in.endObject();
        
        return bind(metadata,tracks);
    }
    private static float scalar(JsonReader in)throws IOException{
        return in instanceof com.atlanticpho.destiny2mod.resource.manager.GeometryReader g
                ?g.nextFloat(false):ResourceNumbers.decimal(in.nextString(),false);
    }
    // Some action definitions already own their JSON document.
    public static Clip parse(JsonObject root) {
        Map<String,List<Frame>> tracks=new HashMap<>();
        for(var entry:root.getAsJsonObject("tracks").entrySet()){
            String key=entry.getKey();
            var rows=entry.getValue().getAsJsonArray();
            var frames=new Track(rows.size());
            for(var element:rows){
                var a=element.getAsJsonArray();
                frames.key(a.get(0).getAsFloat(),a.get(1).getAsFloat(),a.get(2).getAsFloat(),a.get(3).getAsFloat());
            }
            tracks.put(key,frames);
        }
        return bind(root,tracks);
    }
    private static Clip bind(JsonObject root,Map<String,List<Frame>> tracks) {
        int length=root.get("length_ticks").getAsInt();
        boolean localRig=root.has("rig");
        handDisplayDeltas(tracks);
        float[] clock=null;
        for(var rows:tracks.values()){
            var track=(Track)rows;
            track.finish(clock);
            if(clock==null && track.size()>=3)clock=track.ticks;
        }
        float blendIn=root.has("blend_in_ticks")?root.get("blend_in_ticks").getAsFloat():0;
        float blendOut=root.has("blend_out_ticks")?root.get("blend_out_ticks").getAsFloat():0;
        var interpolation=root.has("interpolation")&&"linear".equals(root.get("interpolation").getAsString())
                ?Interpolation.LINEAR:Interpolation.SMOOTHSTEP;
        Map<String,float[]> outputs=Map.of();
        if(root.has("source_named_outputs")){
            outputs=new HashMap<>();
            for(var entry:root.getAsJsonObject("source_named_outputs").entrySet()){
                var rows=entry.getValue().getAsJsonArray();
                var values=new float[rows.size()*5];int at=0;
                for(var element:rows){
                    var row=element.getAsJsonArray();
                    for(int i=0;i<5;i++)values[at++]=row.get(i).getAsFloat();
                }
                outputs.put(entry.getKey(),values);
            }
        }
        int activityClass=root.has("source_activity_class")?root.get("source_activity_class").getAsInt():0;
        float start=0,end=0,duration=0;
        if(root.has("source_phase_clock")){
            var phase=root.getAsJsonObject("source_phase_clock");
            start=phase.get("start_tick").getAsFloat();
            end=phase.get("end_tick").getAsFloat();
            duration=phase.get("duration_ticks").getAsFloat();
        }
        return new Clip(length,Map.copyOf(tracks),localRig,blendIn,blendOut,interpolation,
                localRig&&Clip.exactBodyTracks(tracks),start,end,duration,Map.copyOf(outputs),activityClass);
    }
    private static void handDisplayDeltas(Map<String,List<Frame>> tracks){
        // Source Hand rotations are relative to the forearm. Bake H once before publication.
        displayDelta((Track)tracks.get("leftHand.rotation"),-(float)Math.sqrt(.5));
        displayDelta((Track)tracks.get("rightHand.rotation"),(float)Math.sqrt(.5));
    }
    private static void displayDelta(Track track,float y){
        if(track==null)return;
        var h=new org.joml.Quaternionf(0,y,0,(float)Math.sqrt(.5));
        float[] xyz=track.xyz;
        for(int i=0;i<track.size()*3;i+=3)
            rotationAngles(quaternion(xyz[i],xyz[i+1],xyz[i+2]).mul(h),xyz,i);
    }
    private static org.joml.Quaternionf quaternion(float x,float y,float z){
        float rad=(float)Math.PI/180;return new org.joml.Quaternionf().rotationZYX(z*rad,y*rad,x*rad);
    }
    private static float[] rotationAngles(org.joml.Quaternionf q,float[] result,int i){
        q.normalize();float rad=(float)Math.PI/180;
        double x=q.x,y=q.y,z=q.z,w=q.w,sx=2*(w*x+y*z),cx=1-2*(x*x+y*y),cy=Math.hypot(sx,cx);
        result[i]=(float)((cy>1e-8?Math.atan2(sx,cx):0)/rad);
        result[i+1]=(float)(Math.atan2(2*(w*y-z*x),cy)/rad);
        result[i+2]=(float)((cy>1e-8?Math.atan2(2*(w*z+x*y),1-2*(y*y+z*z)):Math.atan2(2*(w*z-x*y),1-2*(x*x+z*z)))/rad);
        return result;
    }
    /** For callers that consume only the immutable pose, never caller-specific metadata. */
    public static Clip prepareClip(Resource resource,String id)throws IOException {
        return ("mod/destiny2mod".equals(resource.sourcePackId())?bundledClips:preparedClips).read(resource,id);
    }

    private static final Set<String> BINDING_FIELDS=Set.of("length_ticks","rig","blend_in_ticks","blend_out_ticks",
            "interpolation","source_named_outputs","source_activity_class","source_phase_clock",
            "source_clip","inventory_hash","source_actor","composition_complete","native_fp_schema",
            "target_view","source_view","source_end_ticks","retarget_arm_constraint","all_arm_owner_lanes_accepted",
            "segment_frames","target_geometry");
    public record Motion(Clip clip,boolean installed,JsonObject metadata,NativeGuardianFPAssets.Clip firstPerson,
                         com.atlanticpho.destiny2mod.client.mobility.SparrowRiderPose.Base rider){}
    public static Motion motion(String name){return clips.get(name);}
    // Every listener finishes preparation before publication. Share by current manager and clip.
    private static final Map<ResourceManager,java.util.concurrent.ConcurrentMap<String,Motion>> preparing=new WeakHashMap<>();
    public static Motion motion(ResourceManager manager,String name,Resource resource)throws IOException{
        java.util.concurrent.ConcurrentMap<String,Motion> index;
        synchronized(preparing){index=preparing.computeIfAbsent(manager,k->new java.util.concurrent.ConcurrentHashMap<>());}
        try{
            return index.computeIfAbsent(name,k->{
                boolean fixed=com.atlanticpho.destiny2mod.client.render.ModelBlocks.installed(resource);
                var previous=fixed?clips.get(k):null;
                if(previous!=null&&previous.installed)return previous;
                try(var reader=resource.openAsReader()){
                    var metadata=new JsonObject();
                    var clip="mod/destiny2mod".equals(resource.sourcePackId())
                            ?readTracks(new com.atlanticpho.destiny2mod.resource.manager.GeometryReader(reader),metadata,false)
                            :read(reader,metadata);
                    var arms=k.startsWith("fp/")&&metadata.has("native_fp_schema")?NativeGuardianFPAssets.decodeArms(metadata):null;
                    metadata.keySet().retainAll(Set.of("inventory_hash","source_actor","source_clip","composition_complete"));
                    var rider=k.startsWith("pike/")||k.equals("sparrow/driver_seated")?
                        com.atlanticpho.destiny2mod.client.mobility.SparrowRiderPose.prepare(clip):null;
                return new Motion(clip,fixed,metadata,arms,rider);
                }catch(IOException e){throw new java.io.UncheckedIOException(e);}
            });
        }catch(java.io.UncheckedIOException e){throw e.getCause();}
    }

    @Override protected Map<String,Motion> prepare(ResourceManager manager,ProfilerFiller profiler) {
        Map<String,Motion> result=new HashMap<>();
        // ResourceManager chooses the highest-priority resource-pack override for each ID.
        for(var entry:manager.listResources("guardian_animations",id->id.getNamespace().equals("destiny2mod")&&!id.getPath().startsWith("guardian_animations/weapons/")&&id.getPath().endsWith(".json")).entrySet()) {
            String path=entry.getKey().getPath(),name=path.substring("guardian_animations/".length(),path.length()-5);
            try {
                result.put(name,motion(manager,name,entry.getValue()));
            }catch(Exception e){Destiny2Mod.LOGGER.error("Could not load Guardian action {}",entry.getKey(),e);}
        }
        return Map.copyOf(result);
    }
    @Override protected void apply(Map<String,Motion> loaded,ResourceManager manager,ProfilerFiller profiler){
        synchronized(preparing){preparing.remove(manager);}
        clips=loaded;NativeGuardianWeaponActions.clear();com.atlanticpho.destiny2mod.client.GuardianActionClient.clearNamedOutputs();}
}
