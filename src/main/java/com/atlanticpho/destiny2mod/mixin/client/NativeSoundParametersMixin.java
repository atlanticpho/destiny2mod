package com.atlanticpho.destiny2mod.mixin.client;

import com.atlanticpho.destiny2mod.client.sound.GunSoundInstance;
import com.atlanticpho.destiny2mod.client.sound.NativeSoundChannelParameters;
import java.util.Map;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(SoundEngine.class)
public abstract class NativeSoundParametersMixin implements NativeSoundChannelParameters {
    @Shadow @Final private Map<SoundInstance,ChannelAccess.ChannelHandle> instanceToChannel;
    @Shadow private float calculatePitch(SoundInstance sound){throw new AssertionError();}
    @Shadow private float calculateVolume(SoundInstance sound){throw new AssertionError();}

    @Override public boolean destiny2mod$updateParameters(SoundInstance sound){
        var channel=instanceToChannel.get(sound);if(channel==null)return false;
        float pitch=calculatePitch(sound),volume=calculateVolume(sound);
        boolean relative=sound.isRelative();var position=new Vec3(sound.getX(),sound.getY(),sound.getZ());
        float blend=sound instanceof GunSoundInstance gun?gun.sourcePositioningBlend():Float.NaN;
        channel.execute(actual->{
            actual.setPitch(pitch);actual.setVolume(volume);actual.setRelative(relative);actual.setSelfPosition(position);
            if(sound instanceof GunSoundInstance gun){gun.channelParametersApplied(pitch,volume);gun.channelPositioningApplied(blend);}
        });
        return true;
    }

}
