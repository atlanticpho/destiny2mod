package com.atlanticpho.destiny2mod.client.bedrock.tacz;

import net.minecraft.core.Direction;
import org.joml.Vector3f;

/** 与 TACZ com.tacz.guns.client.model.bedrock.BedrockPolygon 逐字一致。 */
public class BedrockPolygon {
    public final BedrockVertex[] vertices;
    public final Vector3f normal;

    public BedrockPolygon(BedrockVertex[] vertices, float texU0, float texV0, float texU1, float texV1, float width, float height, boolean mirror, Direction direction) {
        this.vertices = vertices;
        float left=texU0/width,right=texU1/width,top=texV0/height,bottom=texV1/height;
        this.vertices[0]=this.vertices[0].remap(right,top);
        this.vertices[1]=this.vertices[1].remap(left,top);
        this.vertices[2]=this.vertices[2].remap(left,bottom);
        this.vertices[3]=this.vertices[3].remap(right,bottom);
        if (mirror) {
            int i = this.vertices.length;
            for (int j = 0; j < i / 2; ++j) {
                BedrockVertex bedrockVertex = this.vertices[j];
                this.vertices[j] = this.vertices[i - 1 - j];
                this.vertices[i - 1 - j] = bedrockVertex;
            }
        }
        this.normal = direction.step();
        if (mirror) {
            this.normal.mul(-1.0f, 1.0f, 1.0f);
        }
    }
}
