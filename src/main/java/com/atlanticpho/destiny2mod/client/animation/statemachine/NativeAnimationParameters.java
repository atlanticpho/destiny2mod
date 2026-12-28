package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Source-owned state/action parameters. Missing inputs never become zero or one. */
public final class NativeAnimationParameters {
    public static final class UnavailableInput extends IllegalStateException {
        public UnavailableInput(String message) { super(message); }
    }

    private record Identity(String key, String action) {}
    private record Cached(float[] value, float[] velocity, long epoch) {}
    private record Row(String key, int namespace, String status, List<String> dependencies,
                       String property, String actionInput, Integer engineKind, boolean hasInterpolation,
                       Fallback fallback, Expression expression, NativeParameterInterpolation.Spec interpolation) {}
    private record Fallback(boolean initializes, float[] initial, boolean recovered, String algorithm, float[] value) {}
    @FunctionalInterface private interface Expression { float[] evaluate(Map<String, float[]> inputs); }

    /** Fixed rows/expressions are compiled once by the resource owner. Nothing
     * mutable from the input JSON or a runtime state is exposed by this object. */
    public static final class Program {
        private final Map<String,Row> rows;
        private Program(JsonObject source){
            var compiled=new HashMap<String,Row>();
            for (var entry : source.getAsJsonObject("parameters").entrySet()) {
                JsonObject data = entry.getValue().getAsJsonObject();
                String key = entry.getKey(), status = text(data, "status");
                int namespace = data.get("namespace").getAsInt();
                var deps=data.getAsJsonArray("dependencies");
                List<String> dependencies = deps==null ? List.of() : new ArrayList<>(deps.size());
                if (deps!=null) for(var dependency:deps)dependencies.add(dependency.getAsString());
                Expression expression = status.equals("expression") && text(data, "expression_status").equals("decoded")
                        ? compile(data.getAsJsonObject("expression")) : null;
                NativeParameterInterpolation.Spec spec = data.has("interpolation") && bool(data.getAsJsonObject("interpolation"), "execution_recovered")
                        ? new NativeParameterInterpolation.Spec(data.getAsJsonObject("interpolation")) : null;
                var fallback=data.has("fallback")?compileFallback(data.getAsJsonObject("fallback")):null;
                Integer engineKind=status.equals("engine_input")?data.get("engine_kind_raw").getAsInt():null;
                compiled.put(key,new Row(key,namespace,status,dependencies,status.equals("property_input")?text(data,"property_hash"):null,status.equals("action_input")?text(data,"input_hash"):null,
                    engineKind,data.has("interpolation"),fallback,expression,spec));
            }
            rows=compiled;
        }
        public NativeAnimationParameters newState(){return new NativeAnimationParameters(this);}
    }
    public static Program compileProgram(JsonObject source){return new Program(source);}

    private final Map<String, Row> rows;
    private final Map<String, Cached> state = new HashMap<>();
    private final Map<String, Map<String, Cached>> actionState = new HashMap<>();
    private final Set<Identity> resolving = new HashSet<>();
    private final Map<Identity, Integer> evaluations = new HashMap<>();
    private Map<String, float[]> properties = Map.of();
    private Map<Integer, float[]> engine = Map.of();
    private Map<String, Map<String, float[]>> actions = Map.of();
    private float dt;
    private long epoch;

    public NativeAnimationParameters(Reader reader) { this(JsonParser.parseReader(reader).getAsJsonObject()); }

    public NativeAnimationParameters(JsonObject program) {this(compileProgram(program));}
    public NativeAnimationParameters(Program program) {rows=java.util.Objects.requireNonNull(program).rows;}

    public void begin(float deltaSeconds, Map<String, float[]> properties, Map<Integer, float[]> engine,
                      Map<String, Map<String, float[]>> actions) {
        beginFrame(deltaSeconds,copyVectors(properties),engine,actions);
    }

    // The session supplies its own property table. External caller vectors are
    // copied on input and all reads exposed outside this object are cloned.
    void beginFrame(float deltaSeconds, Map<String, float[]> ownedProperties, Map<Integer, float[]> engine,
                    Map<String, Map<String, float[]>> actions) {
        if (!Float.isFinite(deltaSeconds) || deltaSeconds < 0) throw new IllegalArgumentException("Invalid parameter delta time");
        dt = deltaSeconds; epoch++; evaluations.clear();
        this.properties = ownedProperties; this.engine = copyVectors(engine);
        if (actions == null || actions.isEmpty()) { this.actions = Map.of(); return; }
        Map<String, Map<String, float[]>> actionCopy = new HashMap<>();
        actions.forEach((name, values) -> actionCopy.put(name, copyVectors(values)));
        this.actions=actionCopy;
    }

    public void releaseAction(String action) { actionState.remove(action); }
    public float[] read(String key) { return read(key, null); }

    public float[] read(String key, String action) { return resolve(key,action).clone(); }

    // The expression evaluator and interpolation only read their input vectors.
    // Only callers outside this state receive a mutable copy.
    private float[] resolve(String key, String action) {
        Row row = rows.get(key);
        if (row == null) throw new IllegalArgumentException("Unknown owned parameter " + key);
        Map<String, Cached> storage = storage(row, action);
        Cached old = storage.get(key);
        if (old != null && old.epoch == epoch) return old.value;
        Identity identity = new Identity(key, row.namespace == 1 ? null : action);
        if (!resolving.add(identity)) throw new IllegalArgumentException("Cyclic live parameter dependency " + key);
        try {
            float[] value, velocity;
            if (old == null && row.hasInterpolation && row.fallback!=null) {
                value = fallback(row, null); velocity = new float[4];
            } else {
                try {
                    value = switch (row.status) {
                        case "expression" -> {
                            if (row.expression == null) throw new UnavailableInput("Unsupported expression " + key);
                            Map<String, float[]> inputs = new HashMap<>();
                            for (String dependency : row.dependencies) inputs.put(dependency, resolve(dependency, action));
                            yield row.expression.evaluate(inputs);
                        }
                        case "property_input" -> required(properties.get(row.property), key);
                        case "action_input" -> required(action == null ? null : actions.getOrDefault(action, Map.of()).get(row.actionInput), key);
                        case "engine_input" -> required(engine.get(row.engineKind), key);
                        default -> throw new UnavailableInput("Unsupported parameter " + key);
                    };
                } catch (UnavailableInput error) {
                    value = fallback(row, old);
                }
                NativeParameterInterpolation.validate(value);
                velocity = old == null ? new float[4] : old.velocity;
                if (old != null && row.hasInterpolation) {
                    if (row.interpolation == null) throw new UnavailableInput("Unsupported interpolation " + key);
                    NativeParameterInterpolation.State update = NativeParameterInterpolation.step(row.interpolation, old.value, value, dt, velocity);
                    value = update.value(); velocity = update.velocity();
                }
            }
            NativeParameterInterpolation.validate(value); NativeParameterInterpolation.validate(velocity);
            storage.put(key, new Cached(value, velocity, epoch));
            evaluations.merge(identity, 1, Integer::sum);
            return value;
        } finally { resolving.remove(identity); }
    }

    public int evaluations(String key, String action) {
        Row row = rows.get(key);
        return evaluations.getOrDefault(new Identity(key, row != null && row.namespace == 1 ? null : action), 0);
    }

    public float[] velocity(String key, String action) {
        Row row = rows.get(key);
        if (row == null) throw new IllegalArgumentException("Unknown owned parameter " + key);
        Cached cached = storage(row, action).get(key);
        return cached == null ? new float[4] : cached.velocity.clone();
    }

    private Map<String, Cached> storage(Row row, String action) {
        if (row.namespace == 1) return state;
        if (action == null) throw new UnavailableInput("No active action for " + row.key);
        return actionState.computeIfAbsent(action, ignored -> new HashMap<>());
    }

    private float[] fallback(Row row, Cached old) {
        Fallback fallback = row.fallback;
        if (old == null && fallback != null && fallback.initializes)
            return fallback.initial.clone();
        if (fallback == null || !fallback.recovered)
            throw new UnavailableInput("No recovered fallback for " + row.key);
        return switch (fallback.algorithm) {
            case "previous_or_default" -> old != null ? old.value.clone() : fallbackValue(fallback.value);
            case "constant" -> fallbackValue(fallback.value);
            case "zero" -> new float[4];
            default -> throw new IllegalArgumentException("Unsupported fallback");
        };
    }
    private static Fallback compileFallback(JsonObject data){
        boolean initializes=bool(data,"initialization_common_to_vector_fallbacks"),recovered=bool(data,"execution_recovered");
        String algorithm=recovered?text(data,"algorithm"):"";
        float[] initial=initializes?vector(data.getAsJsonArray("initial_value_raw")):null;
        float[] value=recovered&&(algorithm.equals("constant")||algorithm.equals("previous_or_default"))&&data.has("value_raw")?vector(data.getAsJsonArray("value_raw")):null;
        return new Fallback(initializes,initial,recovered,algorithm,value);
    }
    private static float[] fallbackValue(float[] value){
        if(value==null)throw new IllegalArgumentException("Expected source float4");return value.clone();
    }

    private static <K> Map<K, float[]> copyVectors(Map<K, float[]> source) {
        if (source == null || source.isEmpty()) return Map.of();
        Map<K, float[]> result = new HashMap<>();
        source.forEach((key, value) -> { NativeParameterInterpolation.validate(value); result.put(key, value.clone()); });
        return result;
    }

    public static float[] scalar(float value) {
        if (!Float.isFinite(value)) throw new IllegalArgumentException("Nonfinite input");
        return new float[]{value, value, value, value};
    }

    private static float[] required(float[] value, String key) {
        if (value == null) throw new UnavailableInput("Input unavailable for " + key);
        return value;
    }

    private static String text(JsonObject data, String key) { return data.has(key) ? data.get(key).getAsString() : ""; }
    private static boolean bool(JsonObject data, String key) { return data.has(key) && data.get(key).getAsBoolean(); }
    private static float[] vector(JsonArray array) {
        float[] result = new float[4];
        for (int i = 0; i < 4; i++) result[i] = array.get(i).getAsFloat();
        return result;
    }

    private static Expression compile(JsonObject node) {
        String op = text(node, "op");
        if (op.equals("constant")) { float[] value = vector(node.getAsJsonArray("value")); return inputs -> value; }
        if (op.equals("input")) { String name = text(node, "hash"); return inputs -> required(inputs.get(name), name); }
        List<Expression> expressions = new ArrayList<>();
        for (JsonElement arg : node.getAsJsonArray("args")) expressions.add(compile(arg.getAsJsonObject()));
        int[] components = op.equals("swizzle") ? new int[4] : null;
        if (components != null) {
            JsonArray array = node.getAsJsonArray("components");
            for (int i = 0; i < 4; i++) {
                components[i] = array.get(i).getAsInt();
            }
        }
        List<float[]> constants = new ArrayList<>();
        if (node.has("constants")) for (JsonElement value : node.getAsJsonArray("constants")) constants.add(vector(value.getAsJsonArray()));
        return inputs -> {
            float[] a = expressions.get(0).evaluate(inputs);
            float[] b = expressions.size()>1 ? expressions.get(1).evaluate(inputs) : null;
            float[] c = expressions.size()>2 ? expressions.get(2).evaluate(inputs) : null;
            if (op.equals("splat_x")) return scalar(a[0]);
            if (op.equals("length")) return scalar((float) Math.sqrt((a[0]*a[0] + a[2]*a[2]) + (a[1]*a[1] + a[3]*a[3])));
            if (op.equals("indexed_random")) {
                float x = (float) Math.floor(a[0]);
                float total = (x*(float)(1/1.043501)+x*(float)(1/.113777))+(x*(float)(1/.794471)+x*(float)(1/.015101));
                float fraction = (float)(total-Math.floor(total));
                float value = (fraction*fraction)*251f; return scalar((float)(value-Math.floor(value)));
            }
            if (op.equals("spline4_const") || op.equals("spline8_const")) {
                int bank=op.equals("spline8_const") && constants.get(9)[0]<=a[0] ? 4:0;
                float[] knots=constants.get(op.equals("spline8_const") ? (bank==4?9:8):4);
                int bits=0;
                for(int i=0;i<4;i++) if((knots[i]<=a[i])!=(i<3 && knots[i+1]<=a[i+1])) {
                    float square=a[i]*a[i], cubic=(a[i]*constants.get(bank)[i]+constants.get(bank+1)[i])*square;
                    float linear=a[i]*constants.get(bank+2)[i]+constants.get(bank+3)[i];
                    bits^=Float.floatToRawIntBits(cubic+linear);
                }
                return scalar(Float.intBitsToFloat(bits));
            }
            float[] result = new float[4];
            if (op.equals("swizzle")) { for (int i = 0; i < 4; i++) result[i] = a[components[i]]; return result; }
            if (op.equals("merge_y") || op.equals("merge_z") || op.equals("merge_w")) {
                int width = op.equals("merge_y") ? 1 : op.equals("merge_z") ? 2 : 3;
                System.arraycopy(a,0,result,0,width); System.arraycopy(b,0,result,width,4-width); return result;
            }
            if (op.equals("lerp_const")) {
                float[] lo=constants.get(0), hi=constants.get(1);
                for (int i=0;i<4;i++) result[i]=lo[i]+a[i]*(hi[i]-lo[i]); return result;
            }
            if (op.equals("cubic")) {
                for (int i=0;i<4;i++) result[i]=((a[i]*b[0]+b[1])*(a[i]*a[i]))+(a[i]*b[2]+b[3]); return result;
            }
            for(int i=0;i<4;i++) {
                float x=a[i];
                result[i]=switch(op) {
                    case "add" -> x+b[i]; case "subtract" -> x-b[i]; case "multiply" -> x*b[i]; case "divide" -> x/b[i];
                    case "is_zero" -> x==0?1:0; case "negate" -> -x; case "fraction" -> (float)(x-Math.floor(x));
                    case "min" -> x<b[i]?x:b[i]; case "max" -> x>b[i]?x:b[i]; case "step" -> !(b[i]<x)?1:0;
                    case "multiply_add" -> x*b[i]+c[i];
                    case "clamp" -> Math.min(Math.max(x,b[i]),c[i]);
                    case "saturate" -> Math.min(x>0?x:0,1);
                    default -> throw new IllegalArgumentException("Unsupported source AST operation "+op);
                };
            }
            return result;
        };
    }
}
