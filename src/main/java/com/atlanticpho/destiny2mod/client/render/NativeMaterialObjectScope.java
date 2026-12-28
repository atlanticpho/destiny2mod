package com.atlanticpho.destiny2mod.client.render;

import java.util.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeParameterInterpolation;

/** Selected-art namespace routing adapter. Source expressions and local index
 * order are retained; the cross-object dependency order is an MC schedule,
 * not a claim that native object handles or registration order were recovered. */
public final class NativeMaterialObjectScope {
    public static final class Import {
        public String source_object,source_hash,target_hash,namespace;
    }
    public static final class ObjectProgram {
        public String id,owner,component,sha256;
        public NativeObjectChannels.Channel[] channels;
        public Import[] imports;
        public Map<String,String> engine_inputs;
    }
    public static final class Binding { public String object,hash; }
    public static final class Graph {
        public int schema;
        public ObjectProgram[] objects;
        public Map<String,Binding> bindings;
        public boolean native_handles_recovered,native_cross_object_order_verified;
        private transient Map<String,Map<String,NativeParameterInterpolation.Spec>> interpolators=Map.of();
        private transient boolean parentAim,requiresFiring;
        public Set<String> keys(){return bindings==null?Set.of():Set.copyOf(bindings.keySet());}
        private boolean usesParentAim(){return parentAim;}
        public void prepare(){
            var compiled=new HashMap<String,Map<String,NativeParameterInterpolation.Spec>>();
            parentAim=requiresFiring=false;
            for(var object:objects){
                if(object.engine_inputs==null)object.engine_inputs=Map.of();
                parentAim|=object.engine_inputs.containsValue("mc_fp_iron_sight");
                requiresFiring|=object.engine_inputs.containsValue("weapon_firing");
                var specs=new HashMap<String,NativeParameterInterpolation.Spec>();
                for(var channel:object.channels)if(channel.interpolation!=null)
                    specs.put(channel.hash,new NativeParameterInterpolation.Spec(channel.interpolation.spec));
                compiled.put(object.id,Map.copyOf(specs));
            }
            interpolators=Map.copyOf(compiled);
        }
    }
    public static final class State {
        private final Graph graph;
        private final Map<String,Map<String,float[]>> values=new LinkedHashMap<>();
        private final Map<String,Map<String,float[]>> velocities=new HashMap<>();

        private final boolean requiresFiring;
        public State(Graph graph){
            this.graph=graph;requiresFiring=graph.requiresFiring;
            for(var p:graph.objects){var local=new HashMap<String,float[]>();var speed=new HashMap<String,float[]>();
                for(var c:p.channels){local.put(c.hash,c.interpolation==null?new float[4]:c.interpolation.initial);
                    if(c.interpolation!=null){speed.put(c.hash,new float[4]);}}
                values.put(p.id,local);velocities.put(p.id,speed);
            }
        }
        public Map<String,float[]> step(int rounds,float firing,float dt,float aim){
            if(!Float.isFinite(dt)||dt<0||!Float.isFinite(firing)||firing<0||firing>1||!Float.isFinite(aim))throw new IllegalArgumentException("Material scope input");
            for(var p:graph.objects){var local=values.get(p.id);
                // Published rows are read-only. Input and interpolation writes
                // replace the local row, so imports retain their sampled value.
                if(p.imports!=null)for(var e:p.imports)local.put(e.target_hash,values.get(e.source_object).get(e.source_hash));
                for(var e:p.engine_inputs.entrySet())local.put(e.getKey(),NativeObjectChannels.splat(switch(e.getValue()){
                    case "weapon_firing" -> firing;
                    case "rounds_loaded" -> Math.max(0,rounds);
                    case "mc_fp_iron_sight" -> Math.clamp(aim,0f,1f);
                    default -> throw new IllegalArgumentException("Material scope engine adapter");
                }));
                for(var c:p.channels)if(c.expression!=null){
                    var target=c.expression.evaluate(local);float[] out;var spec=graph.interpolators.get(p.id).get(c.hash);
                    if(spec!=null){var next=NativeParameterInterpolation.step(spec,local.get(c.hash),target,dt,velocities.get(p.id).get(c.hash));out=next.value();velocities.get(p.id).put(c.hash,next.velocity());}else out=target;
                    local.put(c.hash,out); // Native local scheduler commits immediately by index.
                }
            }
            var result=new HashMap<String,float[]>();graph.bindings.forEach((key,b)->result.put(key,values.get(b.object).get(b.hash).clone()));return result;
        }
        public Map<String,Map<String,float[]>> snapshot(){
            var result=new LinkedHashMap<String,Map<String,float[]>>();values.forEach((object,table)->{var copy=new HashMap<String,float[]>();table.forEach((key,value)->copy.put(key,value.clone()));result.put(object,copy);});return result;
        }
    }
    private static final class Held {ItemStack stack;Object world;int slot;long tick;State state;Map<String,float[]> result=Map.of();}
    // The original parent.fp_iron_sight value belongs to the first-person view.
    // A world draw of the same weapon may follow it in the same 60 Hz step.
    // Keep separate states for this explicit view adapter; ordinary firing
    // scopes still share their existing single evaluation per object/step.
    private record ScopeView(Graph graph,boolean firstPerson){}
    private static ScopeView view(Graph graph,boolean firstPerson){return new ScopeView(graph,graph.usesParentAim()&&firstPerson);}
    private static final Map<LivingEntity,Map<ScopeView,Held>> HELD=new WeakHashMap<>();
    private static final Map<Graph,Held> PREVIEWS=new IdentityHashMap<>();
    public static Map<String,float[]> sampleHeld(Graph graph,ItemStack stack,LivingEntity owner,double seconds,int rounds,float aim){
        return sampleHeld(graph,stack,owner,seconds,rounds,aim,true);
    }
    public static Map<String,float[]> sampleHeld(Graph graph,ItemStack stack,LivingEntity owner,double seconds,int rounds,float aim,boolean firstPerson){
        if(owner==null)return samplePreview(graph,stack,null,seconds,rounds,aim);
        var sessions=HELD.computeIfAbsent(owner,e->new HashMap<>());var held=sessions.computeIfAbsent(view(graph,firstPerson),g->new Held());
        return sample(graph,held,stack,owner,owner.level(),seconds,rounds,aim);
    }
    public static Map<String,float[]> samplePreview(Graph graph,ItemStack stack,Object world,double seconds,int rounds,float aim){
        return sample(graph,PREVIEWS.computeIfAbsent(graph,g->new Held()),stack,null,world,seconds,rounds,aim);
    }
    private static Map<String,float[]> sample(Graph graph,Held held,ItemStack stack,LivingEntity owner,Object world,double seconds,int rounds,float aim){
        if(!Double.isFinite(seconds))throw new IllegalArgumentException("Material scope clock");
        long now=(long)Math.floor(seconds*60);int slot=NativeWeaponInstance.slot(owner);
        if(held.state==null||!NativeWeaponInstance.same(held.stack,stack)||held.slot!=slot||held.world!=world||now-held.tick>600){held.state=new State(graph);held.tick=now-1;}
        now=Math.max(now,held.tick); // A late render consumer cannot rewind the same object instance.
        held.stack=stack;held.slot=slot;held.world=world;
        while(held.tick<now){float firing=owner==null||!held.state.requiresFiring?0:NativeMaterialFiringInput.sample(stack,owner,(held.tick+1)/60.0,aim);
            if(Float.isNaN(firing))throw new IllegalStateException("Scoped weapon_firing requires an admitted lifecycle profile");
            held.result=held.state.step(rounds,firing,1f/60f,aim);held.tick++;}
        return held.result;
    }
    public static Map<String,Map<String,float[]>> snapshot(Graph graph,LivingEntity owner){return snapshot(graph,owner,true);}
    public static Map<String,Map<String,float[]>> snapshot(Graph graph,LivingEntity owner,boolean firstPerson){var all=HELD.get(owner);var held=all==null?null:all.get(view(graph,firstPerson));return held==null?Map.of():held.state.snapshot();}
    public static void clear(){HELD.clear();PREVIEWS.clear();}
    @net.neoforged.fml.common.EventBusSubscriber(modid=com.atlanticpho.destiny2mod.Destiny2Mod.MODID,value=net.neoforged.api.distmarker.Dist.CLIENT)
    public static final class Cleanup {
        @net.neoforged.bus.api.SubscribeEvent public static void tick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event){
            var world=net.minecraft.client.Minecraft.getInstance().level;
            HELD.entrySet().removeIf(entry->{var owner=entry.getKey();if(!owner.isAlive()||owner.level()!=world)return true;
                entry.getValue().entrySet().removeIf(session->{var held=session.getValue();return held.world!=world||held.slot!=NativeWeaponInstance.slot(owner)||!NativeWeaponInstance.same(held.stack,owner.getMainHandItem());});return entry.getValue().isEmpty();});
        }
    }
    private static void vector(float[] value){if(value==null||value.length!=4)throw new IllegalArgumentException("Scoped float4");for(float v:value)if(!Float.isFinite(v))throw new IllegalArgumentException("Scoped nonfinite vector");}
    private NativeMaterialObjectScope(){}
}
