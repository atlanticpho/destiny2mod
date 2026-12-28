package com.atlanticpho.destiny2mod.client.animation;

import java.util.Arrays;

/** Prepared data shared by the playback channels of one resource generation. */
public class AnimationChannelContent {
    public float[] keyframeTimeS;
    // glTF uses variable-width rows. Bedrock stores a contiguous XYZ track.
    public float[][] values;
    public float[] xyz;
    public float[] post;
    public LerpMode[] lerpModes;

    public enum LerpMode {
        LINEAR,
        SPHERICAL_LINEAR,
        CATMULLROM,
        SPHERICAL_SQUAD
    }

    public AnimationChannelContent() {
    }

    public AnimationChannelContent(AnimationChannelContent source) {
        if (source.keyframeTimeS != null) {
            this.keyframeTimeS = Arrays.copyOf(source.keyframeTimeS, source.keyframeTimeS.length);
        }
        if (source.xyz != null) this.xyz = source.xyz.clone();
        if (source.post != null) this.post = source.post.clone();
        if (source.values != null) {
            this.values = Arrays.stream(source.values).map(values -> Arrays.copyOf(values, values.length)).toArray(float[][]::new);
        }
        if (source.lerpModes != null) {
            this.lerpModes = Arrays.copyOf(source.lerpModes, source.lerpModes.length);
        }
    }
}
