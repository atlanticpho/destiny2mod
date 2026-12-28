package com.atlanticpho.destiny2mod.client.bedrock.tacz;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.Direction;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

/**
 * 与 TACZ com.tacz.guns.client.model.bedrock.BedrockCubeBox 逐字一致。
 * 1.21.1 适配：1.20.1 的 14 参 addVertex 改为等价链式（字段顺序一致）。
 */
public class BedrockCubeBox implements BedrockCube {
    public final float minX;
    public final float minY;
    public final float minZ;
    public final float maxX;
    public final float maxY;
    public final float maxZ;
    private final BedrockPolygon[] polygons;

    public BedrockCubeBox(float texOffX, float texOffY, float x, float y, float z, float width, float height, float depth, float delta, boolean mirror, float texWidth, float texHeight) {
        this.minX = x;
        this.minY = y;
        this.minZ = z;
        this.maxX = x + width;
        this.maxY = y + height;
        this.maxZ = z + depth;
        this.polygons = new BedrockPolygon[6];
        float xEnd = x + width;
        float yEnd = y + height;
        float zEnd = z + depth;
        x -= delta;
        y -= delta;
        z -= delta;
        xEnd += delta;
        yEnd += delta;
        zEnd += delta;
        if (mirror) {
            float tmp = xEnd;
            xEnd = x;
            x = tmp;
        }
        BedrockVertex vertex1 = new BedrockVertex(x, y, z, 0.0f, 0.0f);
        BedrockVertex vertex2 = new BedrockVertex(xEnd, y, z, 0.0f, 8.0f);
        BedrockVertex vertex3 = new BedrockVertex(xEnd, yEnd, z, 8.0f, 8.0f);
        BedrockVertex vertex4 = new BedrockVertex(x, yEnd, z, 8.0f, 0.0f);
        BedrockVertex vertex5 = new BedrockVertex(x, y, zEnd, 0.0f, 0.0f);
        BedrockVertex vertex6 = new BedrockVertex(xEnd, y, zEnd, 0.0f, 8.0f);
        BedrockVertex vertex7 = new BedrockVertex(xEnd, yEnd, zEnd, 8.0f, 8.0f);
        BedrockVertex vertex8 = new BedrockVertex(x, yEnd, zEnd, 8.0f, 0.0f);
        int dx = (int) width;
        int dy = (int) height;
        int dz = (int) depth;
        float p1 = texOffX + (float) dz;
        float p2 = texOffX + (float) dz + (float) dx;
        float p3 = texOffX + (float) dz + (float) dx + (float) dx;
        float p4 = texOffX + (float) dz + (float) dx + (float) dz;
        float p5 = texOffX + (float) dz + (float) dx + (float) dz + (float) dx;
        float p6 = texOffY + (float) dz;
        float p7 = texOffY + (float) dz + (float) dy;
        float p8 = texOffY;
        float p9 = texOffX;
        this.polygons[2] = new BedrockPolygon(new BedrockVertex[]{vertex6, vertex5, vertex1, vertex2}, p1, p8, p2, p6, texWidth, texHeight, mirror, Direction.DOWN);
        this.polygons[3] = new BedrockPolygon(new BedrockVertex[]{vertex3, vertex4, vertex8, vertex7}, p2, p6, p3, p8, texWidth, texHeight, mirror, Direction.UP);
        this.polygons[1] = new BedrockPolygon(new BedrockVertex[]{vertex1, vertex5, vertex8, vertex4}, p9, p6, p1, p7, texWidth, texHeight, mirror, Direction.WEST);
        this.polygons[4] = new BedrockPolygon(new BedrockVertex[]{vertex2, vertex1, vertex4, vertex3}, p1, p6, p2, p7, texWidth, texHeight, mirror, Direction.NORTH);
        this.polygons[0] = new BedrockPolygon(new BedrockVertex[]{vertex6, vertex2, vertex3, vertex7}, p2, p6, p4, p7, texWidth, texHeight, mirror, Direction.EAST);
        this.polygons[5] = new BedrockPolygon(new BedrockVertex[]{vertex5, vertex6, vertex7, vertex8}, p4, p6, p5, p7, texWidth, texHeight, mirror, Direction.SOUTH);
    }

    @Override
    public void compile(PoseStack.Pose pose, VertexConsumer consumer, int light, int overlay, float red, float green, float blue, float alpha) {
        Matrix4f matrix4f = pose.pose();
        Matrix3f matrix3f = pose.normal();
        for (BedrockPolygon polygon : this.polygons) {
            float nx=org.joml.Math.fma(matrix3f.m00(),polygon.normal.x(),org.joml.Math.fma(matrix3f.m10(),polygon.normal.y(),matrix3f.m20()*polygon.normal.z()));
            float ny=org.joml.Math.fma(matrix3f.m01(),polygon.normal.x(),org.joml.Math.fma(matrix3f.m11(),polygon.normal.y(),matrix3f.m21()*polygon.normal.z()));
            float nz=org.joml.Math.fma(matrix3f.m02(),polygon.normal.x(),org.joml.Math.fma(matrix3f.m12(),polygon.normal.y(),matrix3f.m22()*polygon.normal.z()));
            for (BedrockVertex vertex : polygon.vertices) {
                float x = vertex.pos.x() / 16.0f;
                float y = vertex.pos.y() / 16.0f;
                float z = vertex.pos.z() / 16.0f;
                consumer.addVertex(matrix4f,x,y,z)
                    .setColor(red, green, blue, alpha)
                    .setUv(vertex.u, vertex.v)
                    .setOverlay(overlay)
                    .setLight(light)
                    .setNormal(nx, ny, nz);
            }
        }
    }
}
