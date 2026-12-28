package com.atlanticpho.destiny2mod.world.vex.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Vector3f;

/** Prepared once per device type. No world, GPU or per-frame state is held by this shared geometry. */
final class DeviceGeometry {
    final float[] positions, normals, palette;
    final int[] solid, wash, glow;

    DeviceGeometry(float[] positions, float[] normals, float[] palette, int[] solid, int[] wash, int[] glow) {
        this.positions = positions;
        this.normals = normals;
        this.palette = palette;
        this.solid = solid;
        this.wash = wash;
        this.glow = glow;
    }

    /** Allocate at renderer construction. Each render-thread renderer owns its own scratch space. */
    final class Frame {
        final Vector3f[] transformed = vectors(positions.length/3);
        final Vector3f[] directions = vectors(normals.length/3);
        final int[] colors = new int[palette.length/5];
        private float previousPulse = Float.NaN;
        private static Vector3f[] vectors(int n) {
            Vector3f[] out = new Vector3f[n];
            for (int i=0; i<n; i++) out[i]=new Vector3f();
            return out;
        }

        void prepare(PoseStack.Pose pose, float pulse) {
            if (pulse != previousPulse) {
                for (int i=0, p=0; i<colors.length; i++, p+=5) {
                    float factor=255f * (1f - (1f - pulse) * palette[p+4]);
                    colors[i]=(int)palette[p+3] << 24 | Math.round(palette[p]*factor) << 16
                            | Math.round(palette[p+1]*factor) << 8 | Math.round(palette[p+2]*factor);
                }
                previousPulse = pulse;
            }
            var m = pose.pose();
            for (int i=0, p=0; i<transformed.length; i++, p+=3)
                m.transformPosition(positions[p], positions[p+1], positions[p+2], transformed[i]);
            for (int i=0, p=0; i<directions.length; i++, p+=3)
                pose.transformNormal(normals[p], normals[p+1], normals[p+2], directions[i]);
        }

        // Four position indices followed by normal and palette index.
        void draw(int[] faces, VertexConsumer out, int light, int overlay) {
            for (int i=0; i<faces.length; i+=6) {
                Vector3f n = directions[faces[i+4]];
                int color = colors[faces[i+5]];
                put(out, transformed[faces[i]], color, n, light, overlay);
                put(out, transformed[faces[i+1]], color, n, light, overlay);
                put(out, transformed[faces[i+2]], color, n, light, overlay);
                put(out, transformed[faces[i+3]], color, n, light, overlay);
            }
        }
        private static void put(VertexConsumer out, Vector3f p, int color, Vector3f n, int light, int overlay) {
            out.addVertex(p.x, p.y, p.z, color, 0.5f, 0.5f, overlay, light, n.x, n.y, n.z);
        }
    }
}
