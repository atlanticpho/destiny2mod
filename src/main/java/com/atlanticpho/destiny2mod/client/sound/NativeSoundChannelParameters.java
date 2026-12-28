package com.atlanticpho.destiny2mod.client.sound;

import net.minecraft.client.resources.sounds.SoundInstance;

/** The host's live channel update, including its existing category settings. */
public interface NativeSoundChannelParameters {
    boolean destiny2mod$updateParameters(SoundInstance sound);

}
