package com.atlanticpho.destiny2mod.client.resource.pojo.display.gun;

import com.google.gson.*;
import com.google.gson.annotations.SerializedName;

/** Source RGB-mask material. Placement belongs to its CrosshairSet layer. */
public final class ReticleMaterial {
    public String program;
    public boolean srgb;
    @SerializedName("red_tint") public float[] redTint;
    @SerializedName("green_tint") public float[] greenTint;
    @SerializedName("blue_tint") public float[] blueTint;
    @SerializedName("alpha_weights") public float[] alphaWeights;
    public float opacity;
    public float gain;
    @SerializedName("arrow_load_input") public boolean arrowLoadInput;
    public float[] affine;
    public JsonObject control;
    @SerializedName("flow_texture") public String flowTexture;
    private transient net.minecraft.resources.ResourceLocation flowImage;
    public net.minecraft.resources.ResourceLocation flowImage(){return flowImage;}
    @SerializedName("flow_srgb") public boolean flowSrgb;
    @SerializedName("flow_wrap") public boolean[] flowWrap;
    @SerializedName("flow_color") public float[] flowColor;
    @SerializedName("motion_parameters") public float[] motionParameters;
    @SerializedName("flow_parameters") public float[][] flowParameters;
    @SerializedName("dynamic_parameters") public java.util.Map<String,com.atlanticpho.destiny2mod.client.render.NativeMaterialTime.Expression> dynamicParameters;
    /** Explicit MC adapter, not a claim of native Reticle stencil/HDR reconstruction. */
    @SerializedName("engine_adapter") public String engineAdapter;
    private transient Expression expression;
    private transient com.atlanticpho.destiny2mod.client.render.NativeMaterialTime.Expression[] dynamicRows;

    public void init() {
        expression = parse(control, 0, new int[]{0});
        if(isFlow()) {
            var id=net.minecraft.resources.ResourceLocation.parse(flowTexture);
            flowImage=net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(id.getNamespace(),"textures/"+id.getPath()+".png");
            dynamicRows = new com.atlanticpho.destiny2mod.client.render.NativeMaterialTime.Expression[10];
            for(var entry:dynamicParameters.entrySet()){
                int slot=Integer.parseInt(entry.getKey());
                dynamicRows[slot-7]=entry.getValue();
            }
        }
    }

    public float[] evaluate(float aimProgress) { return evaluate(aimProgress,1); }
    public float[] evaluate(float aimProgress,float arrowLoad) {
        if (expression == null) throw new IllegalStateException("Reticle material not initialized");
        if (!Float.isFinite(aimProgress)||!Float.isFinite(arrowLoad)) throw new IllegalArgumentException("Invalid reticle input");
        double[] value = expression.value(Math.clamp(aimProgress, 0, 1),Math.clamp(arrowLoad,0,1));
        float[] result = new float[4];
        for (int i = 0; i < 4; i++) {
            result[i] = (float)value[i];
            if (!Float.isFinite(result[i])) throw new IllegalArgumentException("Non-finite reticle expression");
        }
        return result;
    }

    public boolean isAffine() {return "d2_reticle_rgb_affine_v1".equals(program)||isFlow();}
    public boolean isFlow() {return "d2_reticle_rgb_flow_v1".equals(program);}
    public boolean isWeighted() {return "d2_reticle_rgb_weighted_v1".equals(program);}
    public float[][] evaluateFlow(double seconds,float aim,float motion) {
        if(!isFlow())return null;
        float[][] rows = flowParameters.clone();
        var objects=java.util.Map.of("0E36F79F",new float[]{motion,motion,motion,motion});
        for (int i=0;i<dynamicRows.length;i++) {
            var expression = dynamicRows[i];
            if (expression == null) continue;
            rows[i] = expression.evaluate(seconds,aim,objects);
            for(float v:rows[i])if(!Float.isFinite(v))throw new IllegalArgumentException("Nonfinite flow expression");
        }
        return rows;
    }
    @FunctionalInterface private interface Expression { double[] value(double aim,double arrowLoad); }

    private Expression parse(JsonObject node, int depth, int[] count) {
        if (node == null || depth > 32 || ++count[0] > 256)
            throw new IllegalArgumentException("Invalid reticle expression size");
        try {
            String op = node.get("op").getAsString();
            if (op.equals("input")) {
                if (!node.get("kind").getAsString().equals("object_channel")
                        || !(node.get("key").getAsString().equals("79FD498A") || arrowLoadInput && node.get("key").getAsString().equals("97394C37")))
                    throw new IllegalArgumentException("Unbound reticle runtime input");
                boolean loaded=node.get("key").getAsString().equals("97394C37");
                return (aim,arrow) -> {double v=loaded?arrow:aim;return new double[]{v,v,v,v};};
            }
            if (op.equals("constant")) {
                double[] v = vector(node.getAsJsonArray("value"));
                return (aim,arrow) -> v.clone();
            }
            if (op.equals("add") || op.equals("subtract") || op.equals("multiply")
                    || op.equals("divide") || op.equals("min") || op.equals("max")) {
                var args = node.getAsJsonArray("args");
                var left=parse(args.get(0).getAsJsonObject(),depth+1,count);
                var right=parse(args.get(1).getAsJsonObject(),depth+1,count);
                return (aim,arrow) -> {
                    var a=left.value(aim,arrow);var b=right.value(aim,arrow);
                    for (int i=0;i<4;i++) a[i]=switch(op) {
                        case "add" -> a[i]+b[i]; case "subtract" -> a[i]-b[i];
                        case "multiply" -> a[i]*b[i]; case "divide" -> a[i]/b[i];
                        case "min" -> Math.min(a[i],b[i]); default -> Math.max(a[i],b[i]);
                    };
                    return a;
                };
            }
            var arg=parse(node.getAsJsonObject("arg"),depth+1,count);
            if (op.equals("saturate")) return (aim,arrow) -> {
                var v=arg.value(aim,arrow);for(int i=0;i<4;i++)v[i]=Math.clamp(v[i],0,1);return v;
            };
            if (op.equals("swizzle")) {
                double[] raw=vector(node.getAsJsonArray("components"));int[] indices=new int[4];
                for(int i=0;i<4;i++) {
                    indices[i]=(int)raw[i];
                }
                return (aim,arrow) -> {
                    var v=arg.value(aim,arrow);
                    double x=v[indices[0]],y=v[indices[1]],z=v[indices[2]],w=v[indices[3]];
                    v[0]=x;v[1]=y;v[2]=z;v[3]=w;
                    return v;
                };
            }
            if (op.equals("spline4")) {
                var constants=node.getAsJsonArray("constants");
                double[][] c=new double[5][];for(int i=0;i<5;i++)c[i]=vector(constants.get(i).getAsJsonArray());
                return (aim,arrow) -> {
                    var v=arg.value(aim,arrow);
                    int step=v[0]>=c[4][0]?1:0;
                    double total=0;
                    for(int i=0;i<4;i++) {
                        int next=i<3&&v[i+1]>=c[4][i+1]?1:0;
                        total+=((c[0][i]*v[i]+c[1][i])*v[i]*v[i]+c[2][i]*v[i]+c[3][i])*(step^next);
                        step=next;
                    }
                    java.util.Arrays.fill(v,total);
                    return v;
                };
            }
            throw new IllegalArgumentException("Unsupported reticle expression: "+op);
        } catch (NullPointerException | IllegalStateException | ClassCastException e) {
            throw new IllegalArgumentException("Malformed reticle expression",e);
        }
    }

    private static double[] vector(JsonArray array) {
        double[] result=new double[4];
        for(int i=0;i<4;i++) {
            result[i]=array.get(i).getAsDouble();
        }
        return result;
    }
}

