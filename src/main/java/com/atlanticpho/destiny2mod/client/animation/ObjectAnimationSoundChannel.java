package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.client.sound.SoundPlayManager;
import java.util.Arrays;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/** 与 TACZ com.tacz.guns.api.client.animation.ObjectAnimationSoundChannel 逐字一致。 */
public class ObjectAnimationSoundChannel {
    public AnimationSoundChannelContent content;

    public ObjectAnimationSoundChannel() {
    }

    public ObjectAnimationSoundChannel(AnimationSoundChannelContent content) {
        this.content = content;
    }

    public void playSound(double fromTimeS, double toTimeS, Entity entity, int distance, float volume, float pitch) {
        if (this.content == null) {
            return;
        }
        float mixVolume = volume;
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            mixVolume *= 1.0f - Math.min(1.0f, (float) Math.sqrt(player.distanceToSqr(entity.getEyePosition(0.0f))) / (float) distance);
            mixVolume *= mixVolume;
        }
        final float soundVolume = mixVolume;
        forEachSound(fromTimeS, toTimeS,
            name -> SoundPlayManager.playClientSound(entity, name, soundVolume, pitch, distance));
    }

    /** Emit (from, to], including frame zero when a clip starts or loops. */
    public void forEachSound(double fromTimeS, double toTimeS, Consumer<ResourceLocation> play) {
        if (content == null || content.keyframeTimeS.length == 0 || fromTimeS == toTimeS) return;
        if (fromTimeS > toTimeS) {
            forEachSound(fromTimeS, Double.POSITIVE_INFINITY, play);
            // At exactly zero defer the marker until time starts advancing.
            if (toTimeS > 0) emitRange(0, toTimeS, play);
        } else {
            emitRange(fromTimeS, toTimeS, play);
        }
    }

    private void emitRange(double fromTimeS, double toTimeS, Consumer<ResourceLocation> play) {
        int from = fromTimeS == 0 ? -1 : this.computeIndex(fromTimeS, false);
        int to = this.computeIndex(toTimeS, false);
        for (int i = from + 1; i <= to; ++i) play.accept(content.keyframeSoundName[i]);
    }

    public double getEndTimeS() {
        return this.content.keyframeTimeS[this.content.keyframeTimeS.length - 1];
    }

    private int computeIndex(double timeS, boolean open) {
        double[] times = content.keyframeTimeS;
        int low = 0, high = times.length;
        while (low < high) {
            int mid = (low + high) >>> 1;
            if (times[mid] < timeS || !open && times[mid] == timeS) low = mid + 1;
            else high = mid;
        }
        return low - 1;
    }
}
