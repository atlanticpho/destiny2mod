package com.atlanticpho.destiny2mod.client.bedrock.tacz;

import com.atlanticpho.destiny2mod.client.bedrock.pojo.FaceItem;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.FaceUVsItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.Direction;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * TACZ per-face cube conventions, with omitted faces culled before submission.
 * 1.21.1 适配：1.20.1 的 14 参 addVertex 改为等价链式（字段顺序一致）。
 */
public class BedrockCubePerFace implements BedrockCube {
    public final float minX;
    public final float minY;
    public final float minZ;
    public final float maxX;
    public final float maxY;
    public final float maxZ;
    /** slot/枪口闪光专用：法线强制朝 +Y，避免 1.21.1 entityCutout diffuse 光照导致平面发暗 */
    public boolean forceUpNormal = false;
    private final BedrockPolygon[] polygons;

    /** Share immutable vertices only. Each binding controls its own muzzle-flash normals. */
    public BedrockCubePerFace(BedrockCubePerFace source) {
        minX = source.minX;
        minY = source.minY;
        minZ = source.minZ;
        maxX = source.maxX;
        maxY = source.maxY;
        maxZ = source.maxZ;
        polygons = source.polygons;
    }

    public BedrockCubePerFace(float x, float y, float z, float width, float height, float depth, float delta, float texWidth, float texHeight, FaceUVsItem faces) {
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
        BedrockVertex vertex1 = new BedrockVertex(x -= delta, y -= delta, z -= delta, 0.0f, 0.0f);
        BedrockVertex vertex2 = new BedrockVertex(xEnd += delta, y, z, 0.0f, 8.0f);
        BedrockVertex vertex3 = new BedrockVertex(xEnd, yEnd += delta, z, 8.0f, 8.0f);
        BedrockVertex vertex4 = new BedrockVertex(x, yEnd, z, 8.0f, 0.0f);
        BedrockVertex vertex5 = new BedrockVertex(x, y, zEnd += delta, 0.0f, 0.0f);
        BedrockVertex vertex6 = new BedrockVertex(xEnd, y, zEnd, 0.0f, 8.0f);
        BedrockVertex vertex7 = new BedrockVertex(xEnd, yEnd, zEnd, 8.0f, 8.0f);
        BedrockVertex vertex8 = new BedrockVertex(x, yEnd, zEnd, 8.0f, 0.0f);
        this.polygons[2] = this.getTexturedQuad(new BedrockVertex[]{vertex6, vertex5, vertex1, vertex2}, texWidth, texHeight, Direction.DOWN, faces);
        this.polygons[3] = this.getTexturedQuad(new BedrockVertex[]{vertex3, vertex4, vertex8, vertex7}, texWidth, texHeight, Direction.UP, faces);
        this.polygons[1] = this.getTexturedQuad(new BedrockVertex[]{vertex1, vertex5, vertex8, vertex4}, texWidth, texHeight, Direction.WEST, faces);
        this.polygons[4] = this.getTexturedQuad(new BedrockVertex[]{vertex2, vertex1, vertex4, vertex3}, texWidth, texHeight, Direction.NORTH, faces);
        this.polygons[0] = this.getTexturedQuad(new BedrockVertex[]{vertex6, vertex2, vertex3, vertex7}, texWidth, texHeight, Direction.EAST, faces);
        this.polygons[5] = this.getTexturedQuad(new BedrockVertex[]{vertex5, vertex6, vertex7, vertex8}, texWidth, texHeight, Direction.SOUTH, faces);
    }

    private BedrockPolygon getTexturedQuad(BedrockVertex[] positionsIn, float texWidth, float texHeight, Direction direction, FaceUVsItem faces) {
        // 1.21.1 适配：UV 对换 UP↔DOWN、WEST↔EAST（南北不换）
        Direction uvDirection = direction;
        if (direction == Direction.UP) {
            uvDirection = Direction.DOWN;
        } else if (direction == Direction.DOWN) {
            uvDirection = Direction.UP;
        } else if (direction == Direction.WEST) {
            uvDirection = Direction.EAST;
        } else if (direction == Direction.EAST) {
            uvDirection = Direction.WEST;
        }
        FaceItem face = faces.getFace(uvDirection);
        if (face == FaceItem.EMPTY) return null;
        float u1 = face.getUv()[0];
        float v1 = face.getUv()[1];
        float u2 = u1 + face.getUvSize()[0];
        float v2 = v1 + face.getUvSize()[1];
        return new BedrockPolygon(positionsIn, u1, v1, u2, v2, texWidth, texHeight, false, direction);
    }

    @Override
    public void compile(PoseStack.Pose pose, VertexConsumer consumer, int light, int overlay, float red, float green, float blue, float alpha) {
        Matrix4f matrix4f = pose.pose();
        Matrix3f matrix3f = pose.normal();
        for (BedrockPolygon polygon : this.polygons) {
            if (polygon == null) continue;
            // Scalar affine transforms avoid allocating a normal plus four
            // position vectors per face, per cube, per render pass.
            float px=polygon.normal.x(), py=polygon.normal.y(), pz=polygon.normal.z();
            float nx=org.joml.Math.fma(matrix3f.m00(),px,org.joml.Math.fma(matrix3f.m10(),py,matrix3f.m20()*pz));
            float ny=org.joml.Math.fma(matrix3f.m01(),px,org.joml.Math.fma(matrix3f.m11(),py,matrix3f.m21()*pz));
            float nz=org.joml.Math.fma(matrix3f.m02(),px,org.joml.Math.fma(matrix3f.m12(),py,matrix3f.m22()*pz));
            if (this.forceUpNormal) {
                nx = 0.0f;
                ny = 1.0f;
                nz = 0.0f;
            }
            for (BedrockVertex vertex : polygon.vertices) {
                float x = vertex.pos.x() / 16.0f;
                float y = vertex.pos.y() / 16.0f;
                float z = vertex.pos.z() / 16.0f;
                float vx=org.joml.Math.fma(matrix4f.m00(),x,org.joml.Math.fma(matrix4f.m10(),y,org.joml.Math.fma(matrix4f.m20(),z,matrix4f.m30())));
                float vy=org.joml.Math.fma(matrix4f.m01(),x,org.joml.Math.fma(matrix4f.m11(),y,org.joml.Math.fma(matrix4f.m21(),z,matrix4f.m31())));
                float vz=org.joml.Math.fma(matrix4f.m02(),x,org.joml.Math.fma(matrix4f.m12(),y,org.joml.Math.fma(matrix4f.m22(),z,matrix4f.m32())));
                consumer.addVertex(vx, vy, vz)
                    .setColor(red, green, blue, alpha)
                    .setUv(vertex.u, vertex.v)
                    .setOverlay(overlay)
                    .setLight(light)
                    .setNormal(nx, ny, nz);
            }
        }
    }
}
