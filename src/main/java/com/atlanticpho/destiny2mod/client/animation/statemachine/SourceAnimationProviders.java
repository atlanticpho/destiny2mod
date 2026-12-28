package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.atlanticpho.destiny2mod.perk.NativePerkStats;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.DoubleSupplier;
import net.minecraft.world.item.ItemStack;

/** Owned barrel translation expressions, evaluated against current socket/perk inputs.
 * This is not the recoil VM. Missing writers/conditions never become a zero or a default.
 * The accepted-shot scheduler supplies the final rate explicitly; source slots 0/1 are
 * not silently equated with the final CB3FC0 rate or with the burst recovery interval. */
public final class SourceAnimationProviders {
    private record Provider(Node expression, String unavailable) {}
    private final NativePerkStats owner;
    private final Map<Integer,Provider> providers;

    /** Fixed provider expressions compiled by the resource owner. */
    public static final class Definition {
        private final Map<Integer,Provider> providers;
        public Definition(JsonObject program){
            var providers=new HashMap<Integer,Provider>();
            for(var entry:program.getAsJsonArray("providers")) {
                JsonObject row=entry.getAsJsonObject();int slot=row.get("index").getAsInt();
                String status=text(row,"status");
                Provider provider;
                if(status.equals("expression")) {
                    provider=new Provider(new Node(row.getAsJsonObject("expression"),0),null);
                } else if(status.equals("typed_default")) {
                    provider=new Provider(new Node(row.getAsJsonObject("default").get("value").getAsDouble()),null);
                } else if(status.equals("blocked")) {
                    provider=new Provider(null,text(row,"reason"));
                } else throw new IllegalArgumentException("Unknown provider status "+status);
                providers.put(slot,provider);
            }
            this.providers=providers;
        }
        public List<String> unavailable(Set<Integer> required,Map<String,Boolean> conditions){
            return unavailableProviders(providers,required,conditions);
        }
    }
    public SourceAnimationProviders(JsonObject program,NativePerkStats owner){this(new Definition(program),owner);}
    public SourceAnimationProviders(Definition definition,NativePerkStats owner){
        this.owner=Objects.requireNonNull(owner,"Missing owned source investment inputs");
        providers=definition.providers;
    }

    /** Values are evaluated afresh: changing a selected plug or live perk updates the next call. */
    public NativeAnimationFiringInput.SourceProviders sourceProviders(ItemStack stack, Map<String,Boolean> nativeConditions) {
        Objects.requireNonNull(stack,"Missing weapon instance");
        Map<String,Boolean> conditions=nativeConditions==null?Map.of():Map.copyOf(nativeConditions);
        return slot->value(slot,stack,conditions);
    }

    public float value(int slot, ItemStack stack, Map<String,Boolean> nativeConditions) {
        Provider provider=providers.get(slot);
        if(provider==null||provider.expression==null)
            throw new IllegalStateException("Unbound animation provider slot "+slot+": "+(provider==null?"absent":provider.unavailable));
        double result=provider.expression.evaluate(stack,nativeConditions==null?Map.of():nativeConditions,owner);
        finite(result);float scalar=(float)result;
        if(!Float.isFinite(scalar))throw new IllegalStateException("Animation provider exceeds scalar range");
        return scalar;
    }

    /** Only conditions supplied with recovered semantics may satisfy a conditional expression. */
    public List<String> unavailable(Set<Integer> required,Map<String,Boolean> nativeConditions){
        return unavailableProviders(providers,required,nativeConditions);
    }
    private static List<String> unavailableProviders(Map<Integer,Provider> providers,Set<Integer> required,Map<String,Boolean> nativeConditions){
        var issues=new ArrayList<String>();
        for(int slot:new TreeSet<>(required)) {
            Provider provider=providers.get(slot);
            if(provider==null||provider.expression==null) {
                issues.add("slot "+slot+": "+(provider==null?"absent":provider.unavailable));continue;
            }
            var conditions=new TreeSet<String>();provider.expression.conditions(conditions);
            for(String condition:conditions)if(nativeConditions==null||nativeConditions.get(condition)==null)
                issues.add("slot "+slot+": missing native condition "+condition);
        }
        return List.copyOf(issues);
    }

    /** rawScope is the barrel's >.5 selection input, not an independently eased display weight.
     * effectiveRate is evaluated on every call by the real shot scheduler. It is an explicit
     * MC integration input until all native CB3FC0 modifiers have been recovered. */
    public NativeAnimationFiringInput.Providers firing(ItemStack stack, float rawScope,
            Map<String,Boolean> nativeConditions, DoubleSupplier effectiveRate) {
        double rate=Objects.requireNonNull(effectiveRate).getAsDouble();finite(rate);
        if(rate<0||rate>Float.MAX_VALUE)throw new IllegalArgumentException("Invalid evaluated shot rate");
        return NativeAnimationFiringInput.providers(sourceProviders(stack,nativeConditions),rawScope,(float)rate);
    }

    /** Use the accepted inter-bolt interval for burst fire, not burst minInterval / recovery.
     * Call with the scheduler's current dynamic interval, not a stored initial RPM. */
    public static double scheduledRate(long acceptedShotIntervalMs) {
        if(acceptedShotIntervalMs<=0)throw new IllegalArgumentException("Missing accepted-shot interval");
        return 1000d/acceptedShotIntervalMs;
    }

    private static String text(JsonObject row,String key) {
        return row.get(key).getAsString();
    }
    private static void finite(double value) {
        if(!Double.isFinite(value))throw new IllegalStateException("Nonfinite animation provider");
    }

    private static final class Node {
        final String op, condition;
        final Node[] args;
        final double constant;
        final NativePerkStats.Curve curve;
        Node(double value){op="constant";condition=null;args=new Node[0];constant=value;curve=null;}
        Node(JsonObject json,int depth) {
            if(json==null||depth>64)throw new IllegalArgumentException("Invalid animation provider expression");
            op=text(json,"op");condition=op.equals("conditional")?text(json,"condition"):null;
            int count=switch(op) {
                case "constant","curve"->0;
                case "bounded_complement"->1;
                case "multiply","divide_zero_safe","conditional"->2;
                case "burst_interval"->3;
                default->throw new IllegalArgumentException("Unsupported animation provider operation "+op);
            };
            args=new Node[count];constant=op.equals("constant")?json.get("value").getAsDouble():0;
            if(op.equals("conditional")) {
                args[0]=new Node(json.getAsJsonObject("if_true"),depth+1);
                args[1]=new Node(json.getAsJsonObject("if_false"),depth+1);
            } else if(count>0) {
                JsonArray values=json.getAsJsonArray("args");
                for(int i=0;i<count;i++)args[i]=new Node(values.get(i).getAsJsonObject(),depth+1);
            }
            if(op.equals("curve")) {
                curve=new NativePerkStats.Curve();curve.stat=text(json,"stat");
                curve.minimum=json.get("minimum").getAsDouble();curve.maximum=json.get("maximum").getAsDouble();
                var samples=json.getAsJsonArray("values");
                curve.values=new ArrayList<>(samples.size());
                for(var value:samples)curve.values.add(value.getAsDouble());
                if(json.has("fixed_input"))curve.fixedInput=json.get("fixed_input").getAsDouble();
            } else curve=null;
        }
        void conditions(Set<String> result) {
            if(condition!=null)result.add(condition);
            for(var arg:args)arg.conditions(result);
        }
        double evaluate(ItemStack stack,Map<String,Boolean> inputs,NativePerkStats owner) {
            if(op.equals("constant"))return constant;
            if(op.equals("curve")){double value=owner.ownedCurveValue(stack,curve,false);finite(value);return value;}
            if(op.equals("conditional")) {
                Boolean value=inputs.get(condition);
                if(value==null)throw new IllegalStateException("Missing native animation condition "+condition);
                return args[value?0:1].evaluate(stack,inputs,owner);
            }
            if(op.equals("bounded_complement")) {
                // E82DE9: native scalar subtraction/clamps, verified by the
                // E867E0 oracle. This is not a reciprocal of recovery time.
                float a=(float)args[0].evaluate(stack,inputs,owner);
                if(!Float.isFinite(a))throw new IllegalStateException("Nonfinite scalar input");
                return Math.min(.95f,Math.max(.05f,1f-a));
            }
            double a=args[0].evaluate(stack,inputs,owner), b=args[1].evaluate(stack,inputs,owner);
            double result;
            if(op.equals("multiply"))result=a*b;
            else if(op.equals("divide_zero_safe"))result=b!=0?a/b:0;
            else {
                double c=args[2].evaluate(stack,inputs,owner);
                result=b!=0?1/b-(c>1&&a>0?c/a:0):0;
            }
            finite(result);return result;
        }
    }
}
