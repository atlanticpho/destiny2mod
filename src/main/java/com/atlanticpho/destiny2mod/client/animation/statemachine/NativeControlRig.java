package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HexFormat;

/**
 * Original F61420 descriptor evaluation for the first-person rigs exported by
 * source_progressive_controls.py. Controls are xyzw quaternion, xyz position,
 * uniform scale. This executes descriptor order, not skeleton-parent order.
 * Unsupported descriptor modes are rejected during loading.
 */
public final class NativeControlRig {
    private static final double[] IDENTITY = {0, 0, 0, 1, 0, 0, 0, 1};
    private final Descriptor[] descriptors;
    private final double[][] bind;
    private final int[] parents;
    private final double[][] parentBindLocal;

    private record Descriptor(int bone, int reference, int referenceMode, int propagation) { }

    private NativeControlRig(Descriptor[] descriptors, double[][] bind, int[] parents) {
        this.descriptors = descriptors;
        this.bind = bind;
        this.parents = parents;
        parentBindLocal = new double[bind.length][];
        for (Descriptor descriptor : descriptors) {
            if (descriptor.propagation != 0) continue;
            int parent = parents[descriptor.bone];
            if (parent < 0) throw new IllegalArgumentException("Missing propagated parent");
            int grandparent = parents[parent];
            if (grandparent >= 0) {
                parentBindLocal[parent] = compose(inverse(bind[grandparent]), bind[parent]);
            }
        }
    }

    public static NativeControlRig fromJson(JsonObject document) {
        JsonArray skeleton = document.getAsJsonArray("skeleton");
        double[][] bind = new double[skeleton.size()][8];
        int[] parents = new int[bind.length];
        for (int i = 0; i < bind.length; i++) {
            JsonObject bone = skeleton.get(i).getAsJsonObject();
            parents[i] = bone.get("parent").getAsInt();
            if (parents[i] < -1 || parents[i] >= bind.length) {
                throw new IllegalArgumentException("Skeleton parent is out of range");
            }
            for (int j = 0; j < 4; j++) bind[i][j] = bone.getAsJsonArray("rotation").get(j).getAsDouble();
            for (int j = 0; j < 3; j++) bind[i][j + 4] = bone.getAsJsonArray("position").get(j).getAsDouble();
            bind[i][7] = bone.get("scale").getAsDouble();
            finite(bind[i]);
            if (bind[i][7] == 0) throw new IllegalArgumentException("Singular bind transform");
        }
        JsonArray rows = document.getAsJsonArray("descriptors");
        Descriptor[] descriptors = new Descriptor[rows.size()];
        for (int i = 0; i < descriptors.length; i++) {
            JsonObject row = rows.get(i).getAsJsonObject();
            byte[] raw = HexFormat.of().parseHex(row.get("raw_hex").getAsString());
            ByteBuffer data = ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN);
            int bone = data.getShort(44), reference = data.getShort(4);
            int mode = data.get(8), propagation = data.get(49);
            if (bone < 0 || bone >= bind.length || reference < -1 || reference >= bind.length) {
                throw new IllegalArgumentException("Descriptor bone is out of range");
            }
            descriptors[i] = new Descriptor(bone, reference, mode, propagation);
        }
        return new NativeControlRig(descriptors, bind, parents);
    }

    public int controlCount() { return descriptors.length; }
    public int boneCount() { return bind.length; }

    public double[][] evaluate(float[][] controls) {
        return evaluate(controls,null,controls.length);
    }

    /** Produces original object-space transforms; no MC basis, IK or rounding. */
    public double[][] evaluate(double[][] controls) {
        return evaluate(null,controls,controls.length);
    }
    private double[][] evaluate(float[][] floats,double[][] doubles,int count) {
        if (count != descriptors.length) throw new IllegalArgumentException("Wrong control count");
        double[][] result = new double[bind.length][];
        for (int i = 0; i < bind.length; i++) result[i] = bind[i].clone();
        double[] control = new double[8];
        for (int i = 0; i < descriptors.length; i++) {
            Descriptor d = descriptors[i];
            if ((floats==null?doubles[i].length:floats[i].length)!=8) throw new IllegalArgumentException("Wrong control width");
            if (floats==null) System.arraycopy(doubles[i],0,control,0,8);
            else for(int j=0;j<8;j++)control[j]=floats[i][j];
            finite(control);
            double norm = Math.sqrt(control[0] * control[0] + control[1] * control[1]
                    + control[2] * control[2] + control[3] * control[3]);
            for (int j = 0; j < 4; j++) control[j] = norm == 0 ? 0 : control[j] / norm;
            double[] reference = d.referenceMode == 2 ? result[0]
                    : d.reference == -1 ? IDENTITY : result[d.reference];
            compose(reference, control, result[d.bone]);
            if (d.propagation == 0) {
                int parent = parents[d.bone], grandparent = parents[parent];
                if (grandparent >= 0) compose(result[grandparent], parentBindLocal[parent], result[parent]);
            }
        }
        for (double[] transform : result) finite(transform);
        return result;
    }

    private static void finite(double[] values) {
        for (double value : values) if (!Double.isFinite(value)) throw new IllegalArgumentException("Nonfinite rig input/output");
    }

    private static double[] rotate(double[] q, double x, double y, double z) {
        double dot = q[0] * x + q[1] * y + q[2] * z, w = q[3], ww = w * w - .5;
        return new double[]{
                2 * (q[0] * dot + ww * x + w * (q[1] * z - q[2] * y)),
                2 * (q[1] * dot + ww * y + w * (q[2] * x - q[0] * z)),
                2 * (q[2] * dot + ww * z + w * (q[0] * y - q[1] * x))};
    }

    private static double[] inverse(double[] a) {
        double[] q = {-a[0], -a[1], -a[2], a[3]};
        double[] t = rotate(q, -a[4], -a[5], -a[6]);
        return new double[]{q[0], q[1], q[2], q[3], t[0] / a[7], t[1] / a[7], t[2] / a[7], 1 / a[7]};
    }

    private static double[] compose(double[] a, double[] b) {
        double[] result=new double[8];
        compose(a,b,result);
        return result;
    }

    private static void compose(double[] a,double[] b,double[] out) {
        double[] t = rotate(a, b[4], b[5], b[6]);
        double q0 = a[3] * b[0] + b[3] * a[0] + a[1] * b[2] - a[2] * b[1];
        double q1 = a[3] * b[1] + b[3] * a[1] + a[2] * b[0] - a[0] * b[2];
        double q2 = a[3] * b[2] + b[3] * a[2] + a[0] * b[1] - a[1] * b[0];
        double q3 = a[3] * b[3] - a[0] * b[0] - a[1] * b[1] - a[2] * b[2];
        out[0]=q0;out[1]=q1;out[2]=q2;out[3]=q3;
        out[4] = a[4] + a[7] * t[0];
        out[5] = a[5] + a[7] * t[1];
        out[6] = a[6] + a[7] * t[2];
        out[7] = a[7] * b[7];
    }
}
