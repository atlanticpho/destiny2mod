package com.atlanticpho.destiny2mod.client.sound;

/** A sound supplying its own PCM stream on an ordinary MC effect source.
 * Stream delivery does not require the music streaming pool. Selection is
 * recorded separately from successful channel allocation or audible output. */
public interface NativePcmEffectSound {
    interface ChannelRequests {
        boolean destiny2mod$hasPendingStart(net.minecraft.client.resources.sounds.SoundInstance sound);
    }
    void staticPoolSelected();
    boolean staticPool();
}
