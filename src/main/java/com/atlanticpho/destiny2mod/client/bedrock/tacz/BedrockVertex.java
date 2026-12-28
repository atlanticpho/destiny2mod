package com.atlanticpho.destiny2mod.client.bedrock.tacz;

import org.joml.Vector3f;

/** 与 TACZ com.tacz.guns.client.model.bedrock.BedrockVertex 逐字一致。 */
public class BedrockVertex {
    public final Vector3f pos;
    public final float u;
    public final float v;

    public BedrockVertex(float x, float y, float z, float u, float v) {
        this(new Vector3f(x, y, z), u, v);
    }

    public BedrockVertex(BedrockVertex old, float u, float v) {
        this(old.pos, u, v);
    }

    public BedrockVertex(Vector3f pos, float u, float v) {
        this.pos = pos;
        this.u = u;
        this.v = v;
    }

    public BedrockVertex remap(float u, float v) {
        return new BedrockVertex(this, u, v);
    }
}
