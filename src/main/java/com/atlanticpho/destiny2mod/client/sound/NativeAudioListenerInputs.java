package com.atlanticpho.destiny2mod.client.sound;

import net.minecraft.world.entity.Entity;

/** Current native audio input semantics. Minecraft supplies its listener
 * identity and team relationship instead of executing the D2 actor engine. */
public final class NativeAudioListenerInputs {
    public record Sample(float listenerOwner,float relation) {}
    // The immutable relations are shared by all playback owners.
    private static final Sample UNTRACKED=new Sample(0,2);
    private static final Sample LOCAL=new Sample(1,1);
    private static final Sample ALLY=new Sample(0,1);
    private static final Sample OTHER=new Sample(0,0);
    public static Sample sample(Entity owner,Entity listener){
        if(owner==null||listener==null)return UNTRACKED;
        return owner==listener?LOCAL:owner.isAlliedTo(listener)?ALLY:OTHER;
    }
    private NativeAudioListenerInputs(){}
}
