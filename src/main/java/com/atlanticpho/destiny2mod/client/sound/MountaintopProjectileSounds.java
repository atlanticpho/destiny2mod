package com.atlanticpho.destiny2mod.client.sound;

import com.atlanticpho.destiny2mod.entity.MountaintopGrenade;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.EntityBoundSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

public final class MountaintopProjectileSounds {
    private MountaintopProjectileSounds() {}
    public static void start(MountaintopGrenade grenade) {
        if(!grenade.flightSound().isBlank())Minecraft.getInstance().getSoundManager().play(new Flight(grenade));
    }
    private static final class Flight extends EntityBoundSoundInstance {
        private final MountaintopGrenade grenade;
        Flight(MountaintopGrenade grenade) {
            super(SoundEvent.createVariableRangeEvent(ResourceLocation.parse(grenade.flightSound())),
                SoundSource.PLAYERS,.35f,1,grenade,grenade.getUUID().getLeastSignificantBits());
            this.grenade=grenade;
            looping=true;delay=0;
        }
        @Override public void tick(){super.tick();if(grenade.isStuck())stop();}
    }
}
