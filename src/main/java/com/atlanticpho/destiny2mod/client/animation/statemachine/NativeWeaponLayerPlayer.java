package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.google.gson.JsonObject;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.joml.Matrix4d;
import org.joml.Quaternionf;
import org.joml.Vector3d;

/** Independent weapon-owner layer. Original sparse controls, compositor, FK,
 * mapping, parameter interpolation and clock are shared with the source player.
 * The successful-shot property producer is an explicit Minecraft adapter. */
public final class NativeWeaponLayerPlayer {
    /** Fixed source streams and bind transforms belong to the resource owner.
     * Player construction creates only an independent parameter/clock state. */
    public static final class Definition {
        private final NativeControlClip clip;
        private final NativeControlRig rig;
        private final NativeObjectPoseMapper mapper;
        private final NativeAnimationParameters.Program parameters;
        private final NativeAnimationLayerClock.Spec clock;
        private final float[][] base;
        private final Map<String,Matrix4d> inverseBase=new LinkedHashMap<>();
        private final String property;
        public Definition(JsonObject document) {
            var layer=document.getAsJsonObject("layer");
            clock=NativeAnimationLayerClock.Spec.read(layer.getAsJsonObject("clock"));
            clip=new NativeControlClip(document.getAsJsonObject("clip"));
            var mapping=document.getAsJsonObject("mapping");
            rig=NativeControlRig.fromJson(mapping.getAsJsonObject("source_rig"));
            mapper=NativeObjectPoseMapper.fromJson(mapping);
            var controls=document.getAsJsonArray("base_controls");base=new float[controls.size()][8];
            for(int i=0;i<base.length;i++){
                var values=controls.get(i).getAsJsonArray();
                for(int j=0;j<8;j++)base[i][j]=values.get(j).getAsFloat();
            }
            parameters=NativeAnimationParameters.compileProgram(document.getAsJsonObject("parameters"));
            property=document.get("firing_property").getAsString();
            var origin=mapper.map(rig.evaluate(compose(this,0)));
            for(var item:document.getAsJsonArray("rotation_bones")){
                String name=item.getAsString();var pose=origin.get(name);
                inverseBase.put(name,matrix(pose.matrixPixels()).invert());
            }
        }
        public NativeWeaponLayerPlayer newPlayer(){return new NativeWeaponLayerPlayer(this);}
    }
    private final Definition definition;
    private final NativeAnimationParameters parameters;
    private float time,speed;
    private boolean initialized;
    public NativeWeaponLayerPlayer(JsonObject document){this(new Definition(document));}
    public NativeWeaponLayerPlayer(Definition definition){
        this.definition=java.util.Objects.requireNonNull(definition);parameters=definition.parameters.newState();
    }

    public Map<String,Quaternionf> advance(float dt,boolean firing) {
        advanceClock(dt,firing);
        return sample(phase());
    }
    public void advanceClock(float dt,boolean firing){
        parameters.begin(dt,Map.of(definition.property,NativeAnimationParameters.scalar(firing?1:0)),Map.of(),Map.of());
        speed=parameters.read(definition.clock.parameter())[0];
        time=NativeAnimationLayerClock.advance(definition.clock,time,definition.clip.duration(),dt,!initialized,speed);initialized=true;

    }

    /** Sampling is separate from clock advancement for source/native fixtures. */
    public Map<String,Quaternionf> sample(float phase) {
        var poses=definition.mapper.map(definition.rig.evaluate(compose(definition,phase)));
        var result=new LinkedHashMap<String,Quaternionf>();
        var position=new Vector3d();var scale=new Vector3d();
        for(var e:definition.inverseBase.entrySet()){
            var delta=matrix(poses.get(e.getKey()).matrixPixels());
            e.getValue().mul(delta,delta);
            delta.getTranslation(position);delta.getScale(scale);
            // This admitted family rotates a fixed pivot. Other source layer
            // motion needs a full transform adapter, never silently discard it.
            if(position.length()>0.0001||Math.max(Math.abs(scale.x-1),Math.max(Math.abs(scale.y-1),Math.abs(scale.z-1)))>0.0001)
                throw new IllegalArgumentException("Owned layer is not a fixed-pivot rotation: "+e.getKey()+" position="+position+" scale="+scale);
            result.put(e.getKey(),delta.getUnnormalizedRotation(new Quaternionf()).normalize());
        }
        return result;
    }
    private static float[][] compose(Definition definition,float phase){return NativeControlCompositor.compose(definition.base,List.of(new NativeControlCompositor.Layer(1,1,List.of(new NativeControlCompositor.Source(definition.clip.sample(phase,definition.base.length),1)))));}
    private static Matrix4d matrix(double[][] a){var result=new Matrix4d();for(int r=0;r<4;r++)for(int c=0;c<4;c++)result.set(c,r,a[r][c]);return result.determineProperties();}
    public float phase(){return time/definition.clip.duration();}
    public float speed(){return speed;}
    public float duration(){return definition.clip.duration();}
}
