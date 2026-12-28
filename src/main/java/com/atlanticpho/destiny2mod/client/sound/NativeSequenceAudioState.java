package com.atlanticpho.destiny2mod.client.sound;

import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeParameterInterpolation;
import com.atlanticpho.destiny2mod.client.render.NativeObjectChannels;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.util.*;

/** Owned expression/range consumer. Input producers are declared MC adapters;
 * this is not an implementation of the original sequence VM or Wwise mixer. */
public final class NativeSequenceAudioState implements NativeAudioRtpcMix.Inputs {
    private record Channel(String hash, NativeObjectChannels.Expression expression,
                           NativeParameterInterpolation.Spec interpolation) {}
    private record Gate(String key,float minimum,float maximum) {}
    public record Transition(int index,boolean entered) {}
    public static final class Definition {
        private final List<Channel> channels;private final List<List<Gate>> gates;
        private final Set<String> inputs;private final Map<String,float[]> initial;
        private Definition(List<Channel> channels,List<List<Gate>> gates,Set<String> inputs,Map<String,float[]> initial){
            this.channels=List.copyOf(channels);this.gates=gates.stream().map(List::copyOf).toList();
            this.inputs=Set.copyOf(inputs);this.initial=Map.copyOf(initial);
        }
    }
    private final List<Channel> channels;
    private final List<List<Gate>> gates;
    private final Set<String> inputs;
    private final Map<String,float[]> values=new HashMap<>(),velocities=new HashMap<>();
    private final boolean[] active;

    public NativeSequenceAudioState(JsonObject profile){this(prepare(profile));}
    public NativeSequenceAudioState(Definition definition){
        channels=definition.channels;gates=definition.gates;inputs=definition.inputs;
        for(var channel:channels){
            values.put(channel.hash,definition.initial.get(channel.hash).clone());
            if(channel.interpolation!=null)velocities.put(channel.hash,new float[4]);
        }
        active=new boolean[gates.size()];
    }
    public static Definition prepare(JsonObject profile){return prepare(profile,new Gson());}
    static Definition prepare(JsonObject profile,Gson gson){
        var channels=new ArrayList<Channel>();var gates=new ArrayList<List<Gate>>();
        var inputs=new HashSet<String>();var initialValues=new HashMap<String,float[]>();
        if(profile.get("schema").getAsInt()!=1)throw new IllegalArgumentException("Unsupported source sequence audio");
        inputs.addAll(profile.getAsJsonObject("inputs").keySet());
        var keys=new HashSet<String>();int previous=-1;
        for(var element:profile.getAsJsonArray("channels")){
            var row=element.getAsJsonObject();String key=row.get("hash").getAsString();int index=row.get("index").getAsInt();
            if(index<=previous||!keys.add(key))throw new IllegalArgumentException("Original audio channel order");previous=index;

            NativeObjectChannels.Expression expression=null;NativeParameterInterpolation.Spec interpolation=null;
            if("engine_leaf".equals(row.get("status").getAsString())){
                if(!inputs.contains(key))throw new IllegalArgumentException("Missing audio host adapter "+key);
            }else{
                if(!"decoded".equals(row.get("status").getAsString()))throw new IllegalArgumentException("Undecoded audio expression");
                expression=gson.fromJson(row.get("expression"),NativeObjectChannels.Expression.class);
            }
            float[] initial=new float[4];
            if(row.has("interpolation")){
                var source=row.getAsJsonObject("interpolation");
                if(!source.has("spec"))throw new IllegalArgumentException("Undecoded audio interpolation");
                interpolation=new NativeParameterInterpolation.Spec(source.getAsJsonObject("spec"));
                for(int i=0;i<4;i++)initial[i]=source.getAsJsonArray("initial").get(i).getAsFloat();
            }
            channels.add(new Channel(key,expression,interpolation));initialValues.put(key,initial);
        }
        for(var element:profile.getAsJsonArray("voices")){
            var list=new ArrayList<Gate>();
            for(var item:element.getAsJsonObject().getAsJsonArray("gates")){
                var row=item.getAsJsonObject();String key=row.get("key").getAsString();
                float min=row.get("minimum").getAsFloat(),max=row.get("maximum").getAsFloat();
                if(!keys.contains(key)||!Float.isFinite(min)||!Float.isFinite(max)||min>max)throw new IllegalArgumentException("Invalid source audio gate");
                list.add(new Gate(key,min,max));
            }
            if(list.isEmpty())throw new IllegalArgumentException("Unconditional source voice in conditional plan");gates.add(list);
        }
        return new Definition(channels,gates,inputs,initialValues);
    }
    public List<Transition> step(float dt,Map<String,Float> host){
        if(!Float.isFinite(dt)||dt<0)throw new IllegalArgumentException("Invalid sequence audio clock");
        for(String key:inputs){
            Float input=host.get(key);if(input==null||!Float.isFinite(input))throw new IllegalArgumentException("Unbound source audio input "+key);
            var old=values.get(key);
            if(old==null||Float.compare(old[0],input)!=0||Float.compare(old[1],input)!=0
                    ||Float.compare(old[2],input)!=0||Float.compare(old[3],input)!=0)
                values.put(key,new float[]{input,input,input,input});
        }
        for(var channel:channels)if(channel.expression!=null){
            var target=channel.expression.evaluate(values);
            if(channel.interpolation!=null){
                var next=NativeParameterInterpolation.step(channel.interpolation,values.get(channel.hash),target,dt,velocities.get(channel.hash));
                values.put(channel.hash,next.value());velocities.put(channel.hash,next.velocity());
            }else values.put(channel.hash,target);
        }
        List<Transition> transitions=null;
        for(int i=0;i<gates.size();i++){
            boolean next=true;for(var gate:gates.get(i)){float value=values.get(gate.key)[0];next&=value>=gate.minimum&&value<=gate.maximum;}
            if(next!=active[i]){
                if(transitions==null)transitions=new ArrayList<>();
                active[i]=next;transitions.add(new Transition(i,next));
            }
        }
        return transitions==null?List.of():transitions;
    }
    public Map<String,Float> values(){var result=new LinkedHashMap<String,Float>();for(var c:channels)result.put(c.hash,values.get(c.hash)[0]);return Collections.unmodifiableMap(result);}
    public float sample(String hash){var value=values.get(hash);if(value==null)throw new IllegalArgumentException("Unbound source voice input "+hash);return value[0];}
    public List<Boolean> active(){var result=new ArrayList<Boolean>();for(boolean value:active)result.add(value);return Collections.unmodifiableList(result);}
}
