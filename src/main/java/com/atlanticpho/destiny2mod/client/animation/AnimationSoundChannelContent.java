package com.atlanticpho.destiny2mod.client.animation;

import java.util.Arrays;
import net.minecraft.resources.ResourceLocation;

/** 与 TACZ com.tacz.guns.api.client.animation.AnimationSoundChannelContent 逐字一致。 */
public class AnimationSoundChannelContent {
    public double[] keyframeTimeS;
    public ResourceLocation[] keyframeSoundName;

    public AnimationSoundChannelContent() {
    }

    public AnimationSoundChannelContent(AnimationSoundChannelContent source) {
        if (source.keyframeTimeS != null) {
            this.keyframeTimeS = Arrays.copyOf(source.keyframeTimeS, source.keyframeTimeS.length);
        }
        if (source.keyframeSoundName != null) {
            this.keyframeSoundName = Arrays.copyOf(source.keyframeSoundName, source.keyframeSoundName.length);
        }
    }
}
