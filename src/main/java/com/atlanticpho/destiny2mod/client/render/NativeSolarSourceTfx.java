package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.Map;

/**
 * Unregistered translation of the decoded screen/light source TFX expressions.
 * Callers supply the original buffer defaults and every referenced extern.
 * This class is deliberately not invoked by the incomplete skill renderer.
 */
public final class NativeSolarSourceTfx {
    interface OriginalMath {
        /** Original RSQRTPS estimate; this is not1/sqrt or a guessed constant. */
        float reciprocalSqrtEstimate(float value);
        /** Original CVTPS2DQ followed by CVTDQ2PS, including its rounding mode. */
        float roundIntegerToFloat(float value);
    }

    private NativeSolarSourceTfx() {}

    /** Compiled dye outputs driven exclusively by Frame[0]. Each instance owns its clock. */
    public static final class FrameOutputs {
        private static final OriginalMath ROUNDED=new OriginalMath(){
            public float roundIntegerToFloat(float x){return (float)Math.rint(x);}
            public float reciprocalSqrtEstimate(float x){throw new UnsupportedOperationException("No RSQRT in frame-only dye programs");}
        };
        private final float[] seconds=new float[4];
        private final Map<String,float[]> providers=Map.of("1:0:float",seconds,"1:1:float",seconds);
        private final java.util.List<Output> writes=new java.util.ArrayList<>();
        public void add(int base,Map<Integer,JsonObject> outputs){
            for(var entry:outputs.entrySet()){
                int row=entry.getKey();
                if(row<0||row>=21)throw new IllegalArgumentException("Invalid dye output "+row);
                writes.add(new Output(base+4*row,4,Node.compile(entry.getValue(),0)));
            }
        }
        public void update(float time,float[] fields){
            if(writes.isEmpty())return;
            java.util.Arrays.fill(seconds,time);
            for(var write:writes)System.arraycopy(expression(write.expression(),providers,ROUNDED),0,fields,write.offset(),4);
        }
    }


    /** Immutable material defaults and output layout, prepared with the source
     * generation. Only the referenced providers and native expressions vary
     * between draws; their evaluation order and arithmetic remain unchanged. */
    static final class Prepared {
        private final float[] defaults;
        private final Output[] outputs;
        private final int count;
        private final boolean constant, hasOutputs;

        private Prepared(JsonArray originalDefaults, JsonObject decodedProgram, boolean rawBits) {
            defaults = new float[originalDefaults.size()*4];
            int at=0;
            for(int i=0;i<originalDefaults.size();i++){
                var row=originalDefaults.get(i).getAsJsonArray();
                for(int lane=0;lane<4;lane++){
                    var value=row.get(lane);
                    defaults[at++]=rawBits?Float.intBitsToFloat((int)value.getAsLong()):value.getAsFloat();
                }
            }
            var entries=decodedProgram.getAsJsonObject("outputs");
            hasOutputs=entries.size()!=0;
            if(!hasOutputs){outputs=null;count=0;constant=true;return;}
            Output[] writes=new Output[entries.size()];
            int size=0;
            for(var entry:entries.entrySet()){
                int row=Integer.parseInt(entry.getKey());
                var output=entry.getValue().getAsJsonObject();
                int length=output.get("type").getAsString().equals("mat4")?16:4;
                writes[size++]=new Output(row*4,length,Node.compile(output.getAsJsonObject("expression"),0));
            }
            // Writes are whole vec4 rows. Drop only fully shadowed outputs.
            var rows=new java.util.BitSet(originalDefaults.size());
            for(int i=size-1;i>=0;i--){
                var output=writes[i];
                int from=output.offset()/4,to=from+output.length()/4;
                if(rows.nextClearBit(from)>=to)writes[i]=null;
                else rows.set(from,to);
            }
            rows.clear();
            int active=0;
            for(int i=0;i<size;i++){
                var output=writes[i];
                if(output==null)continue;
                int from=output.offset()/4,to=from+output.length()/4;
                var lanes=output.expression().preparedValue;
                int next=rows.nextSetBit(from);
                if(lanes!=null&&(next<0||next>=to)){
                    System.arraycopy(lanes,0,defaults,output.offset(),output.length());
                }else{
                    rows.set(from,to);
                    writes[active++]=output;
                }
            }
            if(active>0)java.util.Arrays.fill(writes,active,size,null);
            count=active;
            constant=active==0;
            outputs=constant?null:writes;
        }
        int defaultBits(int row,int lane){return Float.floatToRawIntBits(defaults[row*4+lane]);}
        boolean hasOutputs() { return hasOutputs; }
        void collectInputs(java.util.Set<String> keys) {
            for(int i=0;i<count;i++)outputs[i].expression().collectInputs(keys);
        }
        /** Borrowed by the device only. Dynamic expressions and nonstandard
         * bind slots keep their ordinary validation and private result rows. */
        float[] immutablePrefix(int length) {
            if(!constant||length<0||length>defaults.length)return null;
            return length==defaults.length?defaults:java.util.Arrays.copyOf(defaults,length);
        }
    }

    static void publishChannels(java.util.List<NativeSolarOwnedMaterialBindings.ObjectChannel> inputs,NativeSolarObjectChannels.Snapshot channels,Map<String,float[]> values) {
        for(var input:inputs){
            var value=channels.originalOp92(input.hash());
            values.put(input.providerKey(),new float[]{Float.intBitsToFloat(value.xBits()),Float.intBitsToFloat(value.yBits()),
                    Float.intBitsToFloat(value.zBits()),Float.intBitsToFloat(value.wBits())});
        }
    }

    record Parameter(Prepared program, java.util.List<NativeSolarOwnedMaterialBindings.ObjectChannel> channels) {
        static Parameter prepare(JsonObject source) {
            var ast=source.getAsJsonObject("AST");
            var defaults=source.getAsJsonObject("arrays").getAsJsonObject("defaults").getAsJsonArray("values");
            var channels=new java.util.ArrayList<NativeSolarOwnedMaterialBindings.ObjectChannel>();
            for(var element:ast.getAsJsonArray("inputs")){
                var input=element.getAsJsonObject();
                if(input.get("kind").getAsString().equals("object_channel")){
                    String key=input.get("key").getAsString();
                    channels.add(new NativeSolarOwnedMaterialBindings.ObjectChannel(key,Integer.parseUnsignedInt(key,16)));
                }
            }
            return new Parameter(NativeSolarSourceTfx.prepare(defaults,ast),java.util.List.copyOf(channels));
        }
        float[] bind(Map<String,float[]> providers,OriginalMath math){
            return NativeSolarSourceTfx.bind(program,providers,math);
        }
    }

    private record Output(int offset, int length, Node expression) {}

    /** The source AST is private to the resource generation. Provider keys,
      * constants, arity and swizzles are decoded here, before drawing. */
    private static final class Node {
        final String op, providerKey;
        final int inputLength, mergeCount;
        final float[] constant;
        private enum Lane { X, Y, Z, W }
        private static final Lane[] LANES=Lane.values();
        final Lane[] components;
        final Node arg;
        final Node[] args;
        final float[][] table;
        private final float[] preparedValue;
        private Node(float[] value) {
            op="constant";
            constant=preparedValue=value;
            providerKey=null;
            inputLength=mergeCount=0;
            components=null;
            arg=null;
            args=null;
            table=null;
        }
        private Node(JsonObject source, int depth) {
            if (depth > 128) throw new IllegalArgumentException("Invalid source AST");
            op = source.get("op").getAsString();
            table=switch(op){
                case "gradient4" -> NativeSolarTfxGradient.prepare(source.getAsJsonArray("constants"),6);
                case "gradient8" -> NativeSolarTfxGradient.prepare(source.getAsJsonArray("constants"),11);
                case "spline4" -> NativeSolarTfxGradient.prepare(source.getAsJsonArray("constants"),5);
                case "spline8","spline8_fallback" -> NativeSolarTfxGradient.prepare(source.getAsJsonArray("constants"),10);
                default -> null;
            };
            constant = op.equals("constant") ? vector(source.getAsJsonArray("value")) : null;
            preparedValue=constant;
            if (op.equals("input")) {
                String kind = source.get("kind").getAsString();
                providerKey = source.has("key")
                        ? (kind.equals("object_channel") ? "" : kind + ":") + source.get("key").getAsString()
                        : source.get("extern").getAsInt() + ":" + source.get("index").getAsInt() + ":" + kind;
                inputLength = kind.equals("mat4") ? 16 : 4;
            } else { providerKey = null; inputLength = 0; }
            arg = source.has("arg") ? compile(source.getAsJsonObject("arg"), depth + 1) : null;
            JsonArray children = source.getAsJsonArray("args");
            int arity = switch(op) {
                case "lerp", "mad" -> 3;
                case "matrix_product", "transform_vec4", "dot", "spline8_fallback", "merge",
                     "add", "subtract", "multiply", "divide", "min", "max", "cubic" -> 2;
                default -> 0;
            };
            args = arity == 0 ? null : new Node[arity];
            if (args != null) for (int i = 0; i < args.length; i++) args[i] = compile(children.get(i).getAsJsonObject(), depth + 1);
            if (op.equals("swizzle")) {
                components = new Lane[4];
                for (int i = 0; i < 4; i++) components[i] = LANES[source.getAsJsonArray("components").get(i).getAsInt()];
            } else components = null;
            mergeCount = op.equals("merge") ? source.get("count").getAsInt() : 0;
        }
        void collectInputs(java.util.Set<String> keys){
            if(providerKey!=null)keys.add(providerKey);
            if(arg!=null)arg.collectInputs(keys);
            if(args!=null)for(var child:args)child.collectInputs(keys);
        }
        static Node compile(JsonObject source, int depth) {
            if (source == null) throw new IllegalArgumentException("Invalid source AST");
            var node=new Node(source, depth);
            // Evaluate source-invariant expressions with the resource generation.
            // Native estimate/rounding operations retain their actual math provider.
            boolean invariant=!node.op.equals("input")&&!node.op.equals("normalize_xyz_native")
                    &&!NativeSolarTfxOperations.handles(node.op);
            if(node.arg!=null)invariant&=node.arg.preparedValue!=null;
            if(node.args!=null)for(var child:node.args)invariant&=child.preparedValue!=null;
            // Dynamic parents need only this value, never the folded subtree.
            if(invariant && node.preparedValue==null)return new Node(expression(node,Map.of(),null));
            return node;
        }
    }

    static Prepared prepareMaterial(JsonObject material,JsonObject decodedProgram) {
        var exact=material.getAsJsonArray("cbuffer_u32");
        return new Prepared(exact==null?material.getAsJsonArray("cbuffer"):exact,decodedProgram,exact!=null);
    }

    static Prepared prepare(JsonArray originalDefaults, JsonObject decodedProgram) {
        return new Prepared(originalDefaults, decodedProgram,false);
    }

    static float[] bind(JsonArray originalDefaults, JsonObject decodedProgram,
                        Map<String, float[]> providers) {
        return bind(originalDefaults, decodedProgram, providers, null);
    }

    static float[] bind(JsonArray originalDefaults, JsonObject decodedProgram,
                        Map<String, float[]> providers, OriginalMath originalMath) {
        return bind(prepare(originalDefaults, decodedProgram), providers, originalMath);
    }

    static float[] bind(Prepared program, Map<String, float[]> providers, OriginalMath originalMath) {
        return bindPrefix(program, providers, originalMath, program.defaults.length);
    }

    // The material ABI can read a prefix of a larger TFX output bank.
    // Unread output expressions have no side effects. Extents and opcodes
    // are validated during preparation, providers at their actual reads.
    static float[] bindPrefix(Prepared program, Map<String,float[]> providers, OriginalMath originalMath, int length) {
        if(length<0 || length>program.defaults.length)
            throw new IllegalArgumentException("Invalid original TFX buffer extent");
        return bindInto(program,providers,originalMath,new float[length]);
    }

    /** Caller owns the exact ABI extent, including all unwritten padding. */
    static float[] bindInto(Prepared program,Map<String,float[]> providers,OriginalMath originalMath,float[] rows) {
        int length=rows.length;
        if(length>program.defaults.length)
            throw new IllegalArgumentException("Invalid original TFX buffer extent");
        System.arraycopy(program.defaults,0,rows,0,length);
        if(program.constant)return rows;
        var scratch=SCRATCH.get();
        // A provider may re-enter the interpreter while its caller still
        // holds operands. Only the final rows escape the synchronous bind.
        if(scratch.busy)scratch=new Scratch();
        scratch.busy=true;
        try {
            for (int i=0;i<program.count;i++) {
                var output=program.outputs[i];
                if(output.offset()>=length)continue;
                float[] value=expression(output.expression(),providers,originalMath,scratch,0);
                if(value.length!=output.length())
                    throw new IllegalArgumentException("Original TFX output shape or range differs");
                System.arraycopy(value,0,rows,output.offset(),Math.min(output.length(),length-output.offset()));
            }
        } finally {scratch.busy=false;}
        return rows;
    }

    // The compiler bounds depth at 128. A child can reuse the space above
    // its already evaluated siblings. No scene or provider references here.
    private static final ThreadLocal<Scratch> SCRATCH=ThreadLocal.withInitial(Scratch::new);
    private static final class Scratch {
        private final float[][] vectors=new float[3*129][],matrices=new float[3*129][];
        boolean busy;
        float[] take(int slot,int size){
            var pool=size==4?vectors:matrices;
            if(pool[slot]==null)pool[slot]=new float[size];
            return pool[slot];
        }
    }

    private static float[] vector(JsonArray values) {
        if (values.size() != 4) throw new IllegalArgumentException("Original float4 required");
        return new float[]{values.get(0).getAsFloat(), values.get(1).getAsFloat(),
                values.get(2).getAsFloat(), values.get(3).getAsFloat()};
    }

    private static float[] expression(Node node, Map<String, float[]> providers,
                                      OriginalMath originalMath) {
        // Compile-time folding and external callers own their result.
        return expression(node,providers,originalMath,null,0);
    }
    private static float[] expression(Node node,Map<String,float[]> providers,OriginalMath originalMath,
                                      Scratch scratch,int slot){
        if(node.preparedValue!=null)return node.preparedValue;
        String op = node.op;
        if (op.equals("constant")) return node.constant;
        if (op.equals("input")) {
            float[] value = providers.get(node.providerKey);
            if (value == null || value.length != node.inputLength)
                throw new IllegalArgumentException("Missing original TFX provider: " + node.providerKey);
            return value;
        }
        if (node.arg != null) {
            float[] a = expression(node.arg,providers,originalMath,scratch,slot+1);
            if (a.length != 4) throw new IllegalArgumentException("Unary source operation needs float4");
            if(op.equals("spline8"))return NativeSolarTfxSplineFallback.originalC2efe0(a,node.table);
            if(op.equals("gradient4"))return NativeSolarTfxGradient.original526c9c(a,node.table);
            if(op.equals("gradient8"))return NativeSolarTfxGradient.originalE038b0(a,node.table);
            if (NativeSolarTfxOperations.handles(op))
                return NativeSolarTfxOperations.unary(op, a, node.table, originalMath);
            if (op.equals("normalize_xyz_native")) {
                if (originalMath == null) throw new IllegalArgumentException("Original RSQRTPS provider required");
                //525448/52542D: x/y/z determine the length; all four lanes are scaled.
                float sum = (a[1] * a[1] + a[0] * a[0]) + a[2] * a[2];
                float estimate = originalMath.reciprocalSqrtEstimate(sum);
                float product = estimate * estimate;
                product *= 0.5f * sum;
                float reciprocal = 0.5f - product;
                reciprocal *= estimate;
                reciprocal += estimate;
                if (Float.isNaN(reciprocal)) reciprocal = estimate;
                float[] out=scratch==null?new float[4]:scratch.take(slot,4);
                if (reciprocal != Float.POSITIVE_INFINITY)
                    for (int i = 0; i < 4; i++) out[i] = reciprocal * a[i];
                else java.util.Arrays.fill(out,0f);
                return out;
            }
            float[] out=scratch==null?new float[4]:scratch.take(slot,4);
            for (int i = 0; i < 4; i++) {
                out[i] = switch (op) {
                    case "swizzle" -> a[node.components[i].ordinal()];
                    case "saturate" -> sourceMin(sourceMax(a[i], 0.0f), 1.0f);
                    case "negate" -> -a[i];
                    case "is_zero" -> a[i]==0f?1f:0f;
                    case "absolute" -> sourceMax(0f-a[i],a[i]);
                    default -> throw new IllegalArgumentException("Untranslated source unary: " + op);
                };
            }
            return out;
        }
        Node[] arguments = node.args;
        float[] a = expression(arguments[0],providers,originalMath,scratch,slot+1);
        float[] b = expression(arguments[1],providers,originalMath,scratch,slot+2);
        if (op.equals("matrix_product")) {
            if (a.length != 16 || b.length != 16) throw new IllegalArgumentException("Two source matrices required");
            float[] out=scratch==null?new float[16]:scratch.take(slot,16);
            for (int row = 0; row < 4; row++) {
                transformRow(a, b, row * 4, out, row * 4);
            }
            return out;
        }
        if (op.equals("transform_vec4")) {
            if (a.length != 16 || b.length != 4) throw new IllegalArgumentException("Source matrix and vector required");
            float[] out=scratch==null?new float[4]:scratch.take(slot,4);
            transformRow(a, b, 0, out, 0);
            return out;
        }
        if (a.length != 4 || b.length != 4) throw new IllegalArgumentException("Two source vectors required");
        float[] c = arguments.length == 3
                ? expression(arguments[2],providers,originalMath,scratch,slot+3) : null;
        if (c != null && c.length != 4) throw new IllegalArgumentException("Third source vector required");
        float[] out=scratch==null?new float[4]:scratch.take(slot,4);
        if (op.equals("dot")) return NativeSolarTfxOperations.dot(a, b);
        if (op.equals("spline8_fallback")) return NativeSolarTfxSplineFallback.originalC2ebb0(a,b,node.table);
        if (op.equals("merge")) {
            int count = node.mergeCount;
            if (count < 1 || count > 3) throw new IllegalArgumentException("Original merge count differs");
            System.arraycopy(a, 0, out, 0, count);
            System.arraycopy(b, 0, out, count, 4 - count);
            return out;
        }
        for (int i = 0; i < 4; i++) {
            out[i] = switch (op) {
                case "add" -> a[i] + b[i];
                case "subtract" -> a[i] - b[i];
                case "multiply" -> a[i] * b[i];
                case "divide" -> a[i] / b[i];
                case "min" -> sourceMin(a[i], b[i]);
                case "max" -> sourceMax(a[i], b[i]);
                // 524EBE uses x*x and two partial sums, not Horner reassociation.
                case "cubic" -> (b[0] * a[i] + b[1]) * (a[i] * a[i]) + (b[2] * a[i] + b[3]);
                // Decoder convention: args1 is base; opcode19 reverses its first two source stack entries.
                case "lerp" -> b[i] + (a[i] - b[i]) * c[i];
                case "mad" -> a[i] * b[i] + c[i];
                default -> throw new IllegalArgumentException("Untranslated source operation: " + op);
            };
        }
        return out;
    }

    /** Exact addition grouping of current5260B9 and526229. Java float keeps each operation float32. */
    private static void transformRow(float[] matrix, float[] vector, int at, float[] out, int destination) {
        for (int i = 0; i < 4; i++) {
            out[destination + i] = (vector[at + 3] * matrix[12 + i] + vector[at + 2] * matrix[8 + i])
                    + (vector[at + 1] * matrix[4 + i] + vector[at] * matrix[i]);
        }
    }

    // SSE min/max choose the second operand for unordered inputs and equal signed zeros.
    private static float sourceMin(float a, float b) { return a < b ? a : b; }
    private static float sourceMax(float a, float b) { return a > b ? a : b; }
}
