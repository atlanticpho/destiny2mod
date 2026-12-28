package com.atlanticpho.destiny2mod.client.sound;

import com.atlanticpho.destiny2mod.mixin.client.SoundManagerAccessor;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.EntityBoundSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;

/** Entity-owned voice using the host SoundManager or the actual NativePcmEffectSound stream. */
public class GunSoundInstance extends EntityBoundSoundInstance {
    final net.minecraft.world.entity.LivingEntity weaponOwner;
    private final ResourceLocation registryName;
    private final float baseVolume;
    private final int audibleDistance;
    private float sourceGain=1;
    private float sourcePositioningBlend=Float.NaN,submittedPositioningBlend=Float.NaN;
    private float submittedVolume=Float.NaN,submittedPitch=Float.NaN;
    private volatile float appliedVolume=Float.NaN,appliedPitch=Float.NaN;
    private volatile float appliedPositioningBlend=Float.NaN;
    private volatile long parameterUpdates;

    public GunSoundInstance(SoundEvent sound, SoundSource source, float volume, float pitch, Entity entity, int distance, ResourceLocation registryName) {
        super(sound, source, volume, pitch, entity, net.minecraft.util.RandomSource.create().nextLong());
        this.attenuation = SoundInstance.Attenuation.NONE;
        this.registryName = registryName;
        weaponOwner=entity instanceof net.minecraft.world.entity.LivingEntity living
                &&com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(living.getMainHandItem())!=null?living:null;
        this.baseVolume = volume;
        this.audibleDistance = Math.max(1, distance);
        updateVolume();
    }

    private void updateVolume() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            float attenuation=1.0f-Math.min((float)Math.sqrt(player.distanceToSqr(this.x,this.y,this.z))/audibleDistance,1.0f);
            this.volume=baseVolume*attenuation*attenuation*sourceGain;
        }
    }

    @Override public void tick() { super.tick(); updateVolume(); }

    public void setStop() {
        this.stop();
    }

    public void setLooping(boolean value) { this.looping=value; this.delay=0; }

    /** Original static Wwise voice gain after the host's distance attenuation. */
    public void sourceGain(float value) {
        if(!Float.isFinite(value)||value<0)throw new IllegalArgumentException("Invalid original sound gain");
        sourceGain=value;updateVolume();
    }

    /** Apply continuous original voice parameters at render cadence, while
     * retaining the host's SoundSource/category volume and channel ownership. */
    public void sourceParameters(float gain,float pitch){
        sourceParameters(gain,pitch,sourcePositioningBlend);
    }
    /** The recovered listener-owner input has only the native 0/100 endpoints.
     * Relative/centered versus world-positioned channels are an MC adapter;
     * this does not claim to execute the original spatialization DSP. */
    public void sourceParameters(float gain,float pitch,float positioningBlend){
        if(!Float.isFinite(gain)||gain<0||!Float.isFinite(pitch)||pitch<=0)
            throw new IllegalArgumentException("Invalid original voice parameters");
        if(!Float.isNaN(positioningBlend)&&positioningBlend!=0&&positioningBlend!=100)
            throw new IllegalArgumentException("Unsupported original positioning blend");
        sourcePositioningBlend=positioningBlend;
        if(!Float.isNaN(positioningBlend))this.relative=positioningBlend==0;
        sourceGain=gain;this.pitch=pitch;updateVolume();
        if(this.volume==submittedVolume&&this.getPitch()==submittedPitch&&
                Float.floatToIntBits(positioningBlend)==Float.floatToIntBits(submittedPositioningBlend))return;
        var engine=((SoundManagerAccessor)Minecraft.getInstance().getSoundManager()).destiny2mod$soundEngine();
        if(((NativeSoundChannelParameters)engine).destiny2mod$updateParameters(this)){
            submittedVolume=this.volume;submittedPitch=this.getPitch();submittedPositioningBlend=positioningBlend;
        }
    }
    public void channelParametersApplied(float pitch,float volume){appliedPitch=pitch;appliedVolume=volume;parameterUpdates++;}
    public void channelPositioningApplied(float blend){appliedPositioningBlend=blend;}
    @Override public double getX(){return relative?0:super.getX();}
    @Override public double getY(){return relative?0:super.getY();}
    @Override public double getZ(){return relative?0:super.getZ();}
    public float sourceGain(){return sourceGain;}
    public float sourcePositioningBlend(){return sourcePositioningBlend;}
    public float appliedPitch(){return appliedPitch;}
    public float appliedVolume(){return appliedVolume;}
    public float appliedPositioningBlend(){return appliedPositioningBlend;}
    public long parameterUpdates(){return parameterUpdates;}

    public ResourceLocation getRegistryName() {
        return this.registryName;
    }
}

