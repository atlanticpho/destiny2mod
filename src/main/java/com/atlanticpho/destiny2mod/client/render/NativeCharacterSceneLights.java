package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.GuardianElement;
import com.google.gson.*;
import java.io.IOException;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Main cinematic 80A5E7C3 light actors. These are standalone 6A58 components,
 * not hand particles or fabricated Work33 instances. Reload owns decoded curves;
 * the displayed scene owns only the requested family and action clocks. */
final class NativeCharacterSceneLights {
    private record Clip(double seconds,String[] channels,float[][][] samples) {}
    private record Transition(int target,Integer request) {}
    private record State(int row,List<Transition> transitions) {}
    private record Graph(int initial,List<State> states) {}
    private record Definition(int tag,NativeSolarMcLightFrame.Definition programs) {}
    private record Actor(int identity,Definition light,Matrix4f pose,NativeSolarLightView.Instance view,Graph graph,Clip[] clips) {}
    record Prepared(List<Actor> actors,Map<Integer,NativeSolarMcLightFrame.Definition> definitions) {}

    static Prepared prepare(ResourceProvider manager,NativeSolarSourceAssets assets) throws IOException {
        var id=ResourceLocation.fromNamespaceAndPath("destiny2mod","native_skills/character_scene/lights.json");
        try(var reader=manager.getResourceOrThrow(id).openAsReader()) {
            var data=JsonParser.parseReader(reader).getAsJsonObject();
            var definitions=new HashMap<String,Definition>();var programs=new HashMap<Integer,NativeSolarMcLightFrame.Definition>();
            for(var entry:data.getAsJsonObject("definitions").entrySet()) {
                var row=entry.getValue().getAsJsonObject();String raster=row.get("raster").getAsString(),compute=row.get("compute").getAsString();
                var source=new NativeSolarMcLightFrame.Definition(
                        assets.parameterProgram(row.get("shading").getAsString()),
                        assets.parameterProgram(row.get("visibility").getAsString()),
                        assets.stage(raster,"Vertex"),assets.stage(raster,"Pixel"),assets.stage(compute,"Compute"),matrix(row.getAsJsonArray("authored_columns")));
                int tag=hash(entry.getKey());definitions.put(entry.getKey(),new Definition(tag,source));programs.put(tag,source);
            }
            var clips=new HashMap<String,Clip>();
            for(var entry:data.getAsJsonObject("clips").entrySet()) {
                var row=entry.getValue().getAsJsonObject();double seconds=row.get("seconds").getAsDouble();
                var names=row.getAsJsonArray("channels");String[] channels=new String[names.size()];
                for(int i=0;i<channels.length;i++)channels[i]=names.get(i).getAsString();
                var samples=row.getAsJsonArray("samples");float[][][] values=new float[samples.size()][channels.length][];
                if(!(seconds>0)||!Double.isFinite(seconds)||samples.size()<2)throw new IOException("Invalid light clip extent");
                for(int i=0;i<values.length;i++) {
                var sample=samples.get(i).getAsJsonArray();
                    for(int c=0;c<channels.length;c++)values[i][c]=vector(sample.get(c).getAsJsonArray(),4);
                }
                clips.put(entry.getKey(),new Clip(seconds,channels,values));
            }
            var graphs=new HashMap<String,Graph>();
            for(var entry:data.getAsJsonObject("graphs").entrySet()) {
                var row=entry.getValue().getAsJsonObject();var states=new ArrayList<State>();
                for(var value:row.getAsJsonArray("states")) {
                    var state=value.getAsJsonObject();var transitions=new ArrayList<Transition>();
                    for(var item:state.getAsJsonArray("transitions")) {
                        var transition=item.getAsJsonObject();var request=transition.get("request");
                        transitions.add(new Transition(transition.get("target").getAsInt(),request.isJsonNull()?null:hash(request.getAsString())));
                    }
                    states.add(new State(state.get("row").getAsInt(),List.copyOf(transitions)));
                }
                int initial=row.get("initial").getAsInt();
                if(initial<0||initial>=states.size())throw new IOException("Invalid light initial state");
                for(var state:states)for(var tr:state.transitions)if(tr.target<0||tr.target>=states.size())throw new IOException("Invalid light transition target");
                graphs.put(entry.getKey(),new Graph(initial,List.copyOf(states)));
            }
            var actors=new ArrayList<Actor>();
            for(var item:data.getAsJsonArray("actors")) {
                var row=item.getAsJsonObject();var definition=Objects.requireNonNull(definitions.get(row.get("light").getAsString()));
                var graph=Objects.requireNonNull(graphs.get(row.get("graph").getAsString()));var references=row.getAsJsonArray("clips");
                var actions=new Clip[references.size()];for(int i=0;i<actions.length;i++)actions[i]=Objects.requireNonNull(clips.get(references.get(i).getAsString()));
                for(var state:graph.states)if(state.row<0||state.row>=actions.length)throw new IOException("Invalid light action row");
                // Static actor pose + actual F9BDDA3D locator was composed once
                // by the converter. All 126 original clips proved this invariant.
                Matrix4f pose=matrix(row.getAsJsonArray("pose_columns"));Vector3f scale=pose.getScale(new Vector3f());
                Quaternionf q=pose.getUnnormalizedRotation(new Quaternionf());
                var sourcePose=new NativeSolarWork33.Pose(new float[]{q.x,q.y,q.z,q.w},new float[]{pose.m30(),pose.m31(),pose.m32(),scale.x});
                actors.add(new Actor(hash(row.get("actor").getAsString()),definition,pose,new NativeSolarLightView.Instance(0,sourcePose,0,1),graph,actions));
            }
            return new Prepared(List.copyOf(actors),Map.copyOf(programs));
        }
    }

    static final class Display {
        private final Prepared prepared;
        private final int[] state;
        private final double[] entered;
        private Integer requested;
        private double sampledAt=Double.NaN;
        private final float[][][] channels;
        private final Clip[] sampled;
        Display(Prepared prepared) {
            this.prepared=prepared;state=new int[prepared.actors.size()];entered=new double[state.length];
            channels=new float[state.length][][];sampled=new Clip[state.length];
            for(int i=0;i<state.length;i++){
                var actor=prepared.actors.get(i);
                state[i]=actor.graph.initial;
                int count=0;
                for(var clip:actor.clips)count=Math.max(count,clip.channels.length);
                channels[i]=new float[count][4];
            }
        }
        private void advance(int i,double seconds) {
            Actor actor=prepared.actors.get(i);
            while(true) {
                State current=actor.graph.states.get(state[i]);double end=entered[i]+actor.clips[current.row].seconds;
                if(seconds<end)return;
                Transition completion=null;for(var tr:current.transitions)if(tr.request==null){completion=tr;break;}
                if(completion==null)return;
                entered[i]=end;state[i]=completion.target;
            }
        }
        private void request(GuardianElement element,double seconds) {
            if(element==null)return; // No invented ARC family while server data is absent.
            int next=switch(element){case ARC,SOLAR,VOID->0x4408C618;case STASIS,STRAND->0x16614EAE;case PRISMATIC->0x38C4512D;};
            if(requested!=null&&requested==next)return;
            requested=next;sampledAt=Double.NaN;
            for(int i=0;i<state.length;i++) {
                advance(i,seconds);Actor actor=prepared.actors.get(i);
                for(var tr:actor.graph.states.get(state[i]).transitions)if(tr.request!=null&&tr.request==next){state[i]=tr.target;entered[i]=seconds;break;}
            }
        }
        // Actor tracks belong to the display. Camera bindings belong to one draw.
        private void evaluate(GuardianElement element,double seconds){
            request(element,seconds);
            if(sampledAt==seconds)return;
            for(int i=0;i<state.length;i++){
                advance(i,seconds);
                var actor=prepared.actors.get(i);
                var clip=sampled[i]=actor.clips[actor.graph.states.get(state[i]).row];
                double sample=Math.clamp((seconds-entered[i])/clip.seconds,0,1)*(clip.samples.length-1);
                int a=(int)sample,b=Math.min(a+1,clip.samples.length-1);float blend=(float)(sample-a);
                for(int channel=0;channel<clip.channels.length;channel++)for(int lane=0;lane<4;lane++){
                    float left=clip.samples[a][channel][lane];
                    channels[i][channel][lane]=left+(clip.samples[b][channel][lane]-left)*blend;
                }
            }
            sampledAt=seconds;
        }
        List<NativeSolarMcLightFrame.Light> sample(GuardianElement element,double seconds,NativeSolarMcFrameBindings.Frame frame,NativeSolarOriginalMath math) {
            if(element==null){
                if(requested!=null){
                    for(int i=0;i<state.length;i++){state[i]=prepared.actors.get(i).graph.initial;entered[i]=seconds;}
                    requested=null;sampledAt=Double.NaN;
                }
                return List.of();
            }
            evaluate(element,seconds);
            float[] eye=frame.camera().cameraSource();var lights=new ArrayList<NativeSolarMcLightFrame.Light>(state.length);
            Matrix4f relativeView=new Matrix4f().translation(-eye[0],-eye[1],-eye[2]);
            float[] pixelToRelative=new Matrix4f(relativeView).mul(new Matrix4f().set(frame.scalarProviders().get("2:40:mat4"))).get(new float[16]);
            for(int i=0;i<state.length;i++) {
                Actor actor=prepared.actors.get(i);Clip clip=sampled[i];
                Map<String,float[]> providers=new HashMap<>();
                for(int channel=0;channel<clip.channels.length;channel++)providers.put(clip.channels[channel],channels[i][channel].clone());
                Matrix4f relative=new Matrix4f(relativeView).mul(actor.pose);
                providers.put("2:40:mat4",pixelToRelative);providers.put("4:8:mat4",relative.get(new float[16]));
                providers.put("4:4:mat4",relative.mul(actor.light.programs.authored()).invert().get(new float[16]));
                providers.put("4:68:float",NativeSolarMcLightFrame.ONE); // MC scene visibility; no world-distance fade.
                providers.put("4:70:float",NativeSolarMcLightFrame.ZERO); // A14AE0 writes subtype4 output+24=0.
                scalar(providers,"4:71:float",actor.view.pose().scale);
                providers.put("4:72:float",NativeSolarMcLightFrame.ONE); // FDACC8 subtype4 instance+28, separate from original933E38F4 energy.
                providers.put("15:0:mat4",NativeSolarMcLightFrame.IDENTITY);providers.put("67:14:vec4",NativeSolarMcLightFrame.ZERO);
            providers=NativeRenderBindings.overlay(frame.scalarProviders(),providers);
                var programs=actor.light.programs;var parameters=new NativeSolarGrenadeSourceLighting.OriginalParameterRows(programs.shading().bind(providers,math),programs.visibility().bind(providers,math));
                lights.add(new NativeSolarMcLightFrame.Light(actor.identity,actor.light.tag,programs.pixel().material(),programs.compute().material(),
                        actor.view,providers,parameters,false));
            }
            return lights;
        }
    }
    private static int hash(String value){return Integer.parseUnsignedInt(value,16);}
    private static Matrix4f matrix(JsonArray data) throws IOException{return new Matrix4f().set(vector(data,16));}
    private static float[] vector(JsonArray data,int size) throws IOException {
        if(data.size()!=size)throw new IOException("Invalid light vector shape");float[] result=new float[size];
        for(int i=0;i<size;i++){result[i]=data.get(i).getAsFloat();if(!Float.isFinite(result[i]))throw new IOException("Nonfinite light input");}return result;
    }
    private static void scalar(Map<String,float[]> values,String key,float value){values.put(key,new float[]{value,value,value,value});}
    private NativeCharacterSceneLights(){}
}
