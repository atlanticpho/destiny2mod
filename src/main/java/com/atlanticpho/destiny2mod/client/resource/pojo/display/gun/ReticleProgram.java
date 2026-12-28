package com.atlanticpho.destiny2mod.client.resource.pojo.display.gun;

import com.atlanticpho.destiny2mod.client.resource.pojo.display.IDisplay;
import com.google.gson.JsonObject;
import com.google.gson.annotations.SerializedName;
import net.minecraft.resources.ResourceLocation;
import java.util.List;

/** The weapon's line-art expressions only. No CUI hierarchy or native HUD state machine. */
public final class ReticleProgram implements IDisplay {
    public String adapter;
    @SerializedName("source_tag") public String sourceTag;
    @SerializedName("reference_extent") public float referenceExtent;
    @SerializedName("pixel_alignment_raw") public int pixelAlignment = -1;
    public List<Expression> expressions;
    public List<Primitive> primitives;

    private transient boolean usesAutoAim;
    private transient int workspace;
    public boolean usesAutoAim() { return usesAutoAim; }

    public void init() {
        usesAutoAim = false;
        workspace = 0;
        for (var expression : expressions) {
            if (expression.expression != null) {
                expression.compiled = Node.parse(expression.expression, 0);
                // Release the JSON tree after lowering the expression.
                expression.expression = null;
            }
            workspace = Math.max(workspace, expression.compiled.space());
            usesAutoAim |= expression.compiled.readsAutoAim();
        }
        for (var p : primitives) {
            if (p.texture != null) p.texture = IDisplay.converter.idToFile(p.texture);
        }
    }

    /** Retain the zero-assist API for previews without an equipped item. */
    public float[] evaluate(float viewportHeight, float bloom, float fovRadians) {
        return evaluate(viewportHeight,bloom,fovRadians,0);
    }

    public float[] evaluate(float viewportHeight,float bloom,float fovRadians,float autoAim) {
        if (!Float.isFinite(autoAim) || !Float.isFinite(viewportHeight) || viewportHeight <= 0 || !Float.isFinite(bloom)
                || !Float.isFinite(fovRadians)) throw new IllegalArgumentException("Invalid reticle inputs");
        float[] values = new float[expressions.size()];
        float[] lanes = new float[workspace];
        for (int i = 0; i < values.length; i++) {
            var e = expressions.get(i);
            e.compiled.evaluate(bloom, fovRadians, autoAim, e.scaled ? referenceExtent : 1, lanes, 0);
            float scaled = lanes[0] * (e.scaled ? viewportHeight / referenceExtent : 1);
            values[i] = Float.isFinite(scaled) && Float.isFinite(lanes[1]) && Float.isFinite(lanes[2]) && Float.isFinite(lanes[3]) ? scaled : 0;
        }
        return values;
    }

    /** Source alignment is in physical pixels, independent of Minecraft GUI scale. */
    public float alignOrigin(float coordinate, float guiScale) {
        return pixelAlignment == 0 ? ((float)Math.floor(coordinate * guiScale) + .5f) / guiScale : coordinate;
    }

    public static final class Expression {
        public JsonObject expression;
        @SerializedName("viewport_scaled") public boolean scaled;
        private transient Node compiled;
    }

    public static final class Primitive {
        public String kind;
        public int[] origin, start, end;
        @SerializedName("half_extent") public int[] halfExtent;
        @SerializedName("thickness_expression") public int thickness;
        @SerializedName("opacity_expression") public int opacity;
        @SerializedName("rotation_degrees_expression") public int rotation;
        @SerializedName("mirror_x") public boolean mirrorX;
        @SerializedName("mirror_y") public boolean mirrorY;
        @SerializedName("symmetry_raw") public int symmetry;
        @SerializedName("size_mode_raw") public int sizeMode;
        public ResourceLocation texture;
    }

    private record Node(String op, String input, float[] constant, int[] components, float[][] spline, Node[] args) {
        static Node parse(JsonObject json, int depth) {
            if (json == null || depth > 64) throw new IllegalArgumentException("Invalid reticle expression tree");
            String op = json.get("op").getAsString();
            int arity = switch (op) {
                case "constant", "input" -> 0;
                case "swizzle", "lerp_const", "spline4_const", "saturate", "is_zero", "sign", "negate" -> 1;
                case "add", "subtract", "multiply", "divide", "min", "max", "step" -> 2;
                case "multiply_add", "clamp", "lerp" -> 3;
                default -> throw new IllegalArgumentException("Unsupported reticle expression " + op);
            };
            Node[] args = new Node[arity];
            if (arity > 0) {
                var array = json.getAsJsonArray("args");
                for (int i = 0; i < arity; i++) args[i] = parse(array.get(i).getAsJsonObject(), depth + 1);
            }
            float[] constant = null; int[] components = null; float[][] spline = null; String input = null;
            if (op.equals("constant")) constant = vector(json.getAsJsonArray("value"));
            if (op.equals("input")) {
                input = json.get("hash").getAsString();
            }
            if (op.equals("swizzle")) {
                var array = json.getAsJsonArray("components");
                components = new int[4];
                for (int i = 0; i < 4; i++) {
                    components[i] = array.get(i).getAsInt();
                }
            }
            if (op.equals("lerp_const") || op.equals("spline4_const")) {
                var array = json.getAsJsonArray("constants");
                int rows = op.equals("lerp_const") ? 2 : 5;
                spline = new float[rows][];
                for (int i = 0; i < rows; i++) spline[i] = vector(array.get(i).getAsJsonArray());
            }
            return new Node(op, input, constant, components, spline, args);
        }
        private static float[] vector(com.google.gson.JsonArray a) {
            float[] result = new float[4];
            for (int i = 0; i < 4; i++) {
                result[i] = a.get(i).getAsFloat();
            }
            return result;
        }
        int space() {
            int size = 4;
            for (int i=0;i<args.length;i++) size=Math.max(size,4*(1+i)+args[i].space());
            return size;
        }
        boolean readsAutoAim() {
            if ("C4255DF6".equals(input)) return true;
            if (args != null) for (Node child : args) if (child.readsAutoAim()) return true;
            return false;
        }
        void evaluate(float bloom, float fov, float autoAim, float inputScale, float[] work, int base) {
            if (op.equals("constant")) { System.arraycopy(constant,0,work,base,4); return; }
            if (op.equals("input")) {
                java.util.Arrays.fill(work, base, base+4, switch (input) {
                case "C29096C3" -> bloom * inputScale;
                case "4EC47F43" -> fov * inputScale;
                case "C4255DF6" -> autoAim * inputScale;
                default -> 0; // The weapon HUD widget does not publish perk_active.
                });
                return;
            }
            int first = base+4;
            for (int i = 0; i < args.length; i++) args[i].evaluate(bloom, fov, autoAim, inputScale, work, first+4*i);
            if (op.equals("spline4_const")) {
                int bits = 0;
                for (int i = 0; i < 4; i++) {
                    float x = work[first+i];
                    boolean current = spline[4][i] <= x;
                    boolean next = i < 3 && spline[4][i + 1] <= work[first+i + 1];
                    if (current != next) {
                        float cubic = (x * spline[0][i] + spline[1][i]) * (x * x);
                        float linear = x * spline[2][i] + spline[3][i];
                        bits ^= Float.floatToRawIntBits(cubic + linear);
                    }
                }
                java.util.Arrays.fill(work,base,base+4,Float.intBitsToFloat(bits));
                return;
            }
            for (int i = 0; i < 4; i++) {
                float a = work[first+i], b = args.length > 1 ? work[first+4+i] : 0;
                work[base+i] = switch (op) {
                    case "add" -> a + b; case "subtract" -> a - b; case "multiply" -> a * b;
                    case "divide" -> a / b; case "is_zero" -> a == 0 ? 1 : 0;
                    case "min" -> a < b ? a : b; case "max" -> a > b ? a : b;
                    case "step" -> !(b < a) ? 1 : 0;
                    case "multiply_add" -> a * b + work[first+8+i];
                    case "lerp" -> a + (b - a) * work[first+8+i];
                    // CUI 0x43 interpolates the two authored constant rows;
                    // it is not the three-stack-operand 0x13 instruction.
                    case "lerp_const" -> spline[0][i] + a * (spline[1][i] - spline[0][i]);
                    case "sign" -> Math.signum(a);
                    case "negate" -> -a;
                    case "clamp" -> Math.min(Math.max(a, b), work[first+8+i]);
                    case "saturate" -> Math.min(a > 0 ? a : 0, 1);
                    case "swizzle" -> work[first+components[i]];
                    default -> throw new IllegalStateException("Uncompiled reticle operation");
                };
            }
        }
    }
}
