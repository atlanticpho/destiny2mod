package com.atlanticpho.destiny2mod.client.sound;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.item.IAttachment;
import com.atlanticpho.destiny2mod.client.resource.GunDisplayInstance;
import com.atlanticpho.destiny2mod.client.resource.index.ClientAttachmentIndex;
import com.atlanticpho.destiny2mod.config.common.GunConfig;
import com.atlanticpho.destiny2mod.registry.ModSounds;
import com.atlanticpho.destiny2mod.sound.SoundManager;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * 与 TACZ com.tacz.guns.client.sound.SoundPlayManager 一致。
 * 裁剪：playMessageSound 依赖 TACZ ServerMessageSound 网络消息，项目网络层用 ServerMessageGun* 系列直接调用各 play 方法。
 */
public class SoundPlayManager {
    private static boolean DRY_SOUND_TRACK;
    private static java.lang.ref.WeakReference<GunSoundInstance> localAction=new java.lang.ref.WeakReference<>(null);

    private static void playAction(LivingEntity entity, ResourceLocation event, float volume, float pitch, int distance) {
        var sound=playClientSound(entity,event,volume,pitch,distance);
        if(entity==Minecraft.getInstance().player)localAction=new java.lang.ref.WeakReference<>(sound);
    }

    public static GunSoundInstance playClientSound(Entity entity, @Nullable ResourceLocation name, float volume, float pitch, int distance, boolean loop) {
        return playClientSound(entity,name,volume,pitch,distance,loop,1);
    }
    public static GunSoundInstance playClientSound(Entity entity, @Nullable ResourceLocation name, float volume, float pitch, int distance, boolean loop,float sourceGain) {
        if (name == null) return null;
        Minecraft minecraft = Minecraft.getInstance();
        // Native weapon exports use ordinary sounds.json events, including their variants.
        // Keep the existing fallback for packs without a registered sound event.
        var event = minecraft.getSoundManager().getSoundEvent(name) != null
            ? net.minecraft.sounds.SoundEvent.createVariableRangeEvent(name) : ModSounds.GUN.get();
        GunSoundInstance instance = new GunSoundInstance(event, SoundSource.PLAYERS, volume, pitch, entity, distance, name);
        instance.setLooping(loop);
        instance.sourceGain(sourceGain);
        minecraft.getSoundManager().play(instance);
        return instance;
    }

    public static GunSoundInstance playClientSound(Entity entity, @Nullable ResourceLocation name, float volume, float pitch, int distance) {
        return playClientSound(entity, name, volume, pitch, distance, false);
    }

    public static GunSoundInstance playNativeTailSound(Entity owner,ResourceLocation event,float volume,float pitch,int distance,
                                                       @Nullable NativeFutzBoxProfile profile){
        if(profile==null||!profile.supports(event.toString()))return playClientSound(owner,event,volume,pitch,distance);
        var sound=new NativeFutzBoxSound(owner,event,volume,pitch,distance,profile);
        Minecraft.getInstance().getSoundManager().play(sound);return sound;
    }

    public static void stopPlayGunSound() {
        var sound=localAction.get();
        localAction.clear();
        if(sound!=null)sound.setStop();
    }

    public static void stopPlayGunSound(GunDisplayInstance display, String soundName) {
        var sound=localAction.get();
        if(sound!=null&&sound.getRegistryName()!=null&&sound.getRegistryName().equals(display.getSounds(soundName)))stopPlayGunSound();
    }

    public static void playerRefitSound(ItemStack stack, LocalPlayer player, String sound) {
        IAttachment iAttachment = IAttachment.getIAttachmentOrNull(stack);
        if (iAttachment == null) {
            return;
        }
        ResourceLocation attachmentId = iAttachment.getAttachmentId(stack);
        TimelessAPI.getClientAttachmentIndex(attachmentId).ifPresent(index -> {
            Map<String, ResourceLocation> sounds = index.getSounds();
            if (sounds.containsKey(sound)) {
                playClientSound(player, sounds.get(sound), 1.0f, 1.0f, 32);
            }
        });
    }

    public static void playShootSound(LivingEntity shooter, GunDisplayInstance display) {
        playShootSound(shooter,display,shooter.getMainHandItem());
    }

    public static void playShootSound(LivingEntity shooter, GunDisplayInstance display, ItemStack announcedWeapon) {
        if (NativeWeaponAudio.shoot(shooter, display, announcedWeapon)) return;
        playClientSound(shooter, display.getSounds(SoundManager.SHOOT_SOUND), 0.8f, 0.9f + shooter.getRandom().nextFloat() * 0.125f, GunConfig.DEFAULT_GUN_FIRE_SOUND_DISTANCE.get());
    }

    public static void playSilenceSound(LivingEntity shooter, GunDisplayInstance display) {
        playClientSound(shooter, display.getSounds(SoundManager.SILENCE_SOUND), 0.6f, 0.9f + shooter.getRandom().nextFloat() * 0.125f, GunConfig.DEFAULT_GUN_OTHER_SOUND_DISTANCE.get());
    }

    public static void playDryFireSound(LivingEntity shooter, GunDisplayInstance display) {
        if (DRY_SOUND_TRACK) {
            playClientSound(shooter, display.getSounds(SoundManager.DRY_FIRE_SOUND), 1.0f, 0.9f + shooter.getRandom().nextFloat() * 0.125f, GunConfig.DEFAULT_GUN_OTHER_SOUND_DISTANCE.get());
            DRY_SOUND_TRACK = false;
        }
    }

    public static void resetDryFireSound() {
        DRY_SOUND_TRACK = true;
    }

    public static void playReloadSound(LivingEntity entity, GunDisplayInstance display, boolean isNoAmmo) {
        if (isNoAmmo) {
            playAction(entity, display.getSounds(SoundManager.RELOAD_EMPTY_SOUND), 1.0f, 1.0f, GunConfig.DEFAULT_GUN_OTHER_SOUND_DISTANCE.get());
        } else {
            playAction(entity, display.getSounds(SoundManager.RELOAD_TACTICAL_SOUND), 1.0f, 1.0f, GunConfig.DEFAULT_GUN_OTHER_SOUND_DISTANCE.get());
        }
    }

    public static void playInspectSound(LivingEntity entity, GunDisplayInstance display, boolean isEmpty) {
        if (isEmpty) {
            playAction(entity, display.getSounds(SoundManager.INSPECT_EMPTY_SOUND), 1.0f, 1.0f, GunConfig.DEFAULT_GUN_OTHER_SOUND_DISTANCE.get());
        } else {
            playAction(entity, display.getSounds(SoundManager.INSPECT_SOUND), 1.0f, 1.0f, GunConfig.DEFAULT_GUN_OTHER_SOUND_DISTANCE.get());
        }
    }

    public static void playBoltSound(LivingEntity entity, GunDisplayInstance display) {
        playAction(entity, display.getSounds(SoundManager.BOLT_SOUND), 1.0f, 1.0f, GunConfig.DEFAULT_GUN_OTHER_SOUND_DISTANCE.get());
    }

    public static void playDrawSound(LivingEntity entity, GunDisplayInstance display) {
        playAction(entity, display.getSounds(SoundManager.DRAW_SOUND), 1.0f, 1.0f, GunConfig.DEFAULT_GUN_OTHER_SOUND_DISTANCE.get());
    }

    public static void playPutAwaySound(LivingEntity entity, GunDisplayInstance display) {
        playAction(entity, display.getSounds(SoundManager.PUT_AWAY_SOUND), 1.0f, 1.0f, GunConfig.DEFAULT_GUN_OTHER_SOUND_DISTANCE.get());
    }

    public static void playFireSelectSound(LivingEntity entity, GunDisplayInstance display) {
        playClientSound(entity, display.getSounds(SoundManager.FIRE_SELECT), 1.0f, 1.0f, GunConfig.DEFAULT_GUN_OTHER_SOUND_DISTANCE.get());
    }

    public static void playMeleeBayonetSound(LivingEntity entity, GunDisplayInstance display) {
        playClientSound(entity, display.getSounds(SoundManager.MELEE_BAYONET), 1.0f, 0.9f + entity.getRandom().nextFloat() * 0.125f, GunConfig.DEFAULT_GUN_OTHER_SOUND_DISTANCE.get());
    }

    public static void playMeleePushSound(LivingEntity entity, GunDisplayInstance display) {
        playClientSound(entity, display.getSounds(SoundManager.MELEE_PUSH), 1.0f, 0.9f + entity.getRandom().nextFloat() * 0.125f, GunConfig.DEFAULT_GUN_OTHER_SOUND_DISTANCE.get());
    }

    public static void playMeleeStockSound(LivingEntity entity, GunDisplayInstance display) {
        playClientSound(entity, display.getSounds(SoundManager.MELEE_STOCK), 1.0f, 0.9f + entity.getRandom().nextFloat() * 0.125f, GunConfig.DEFAULT_GUN_OTHER_SOUND_DISTANCE.get());
    }

    public static void playHeadHitSound(LivingEntity entity, GunDisplayInstance display) {
        playClientSound(entity, display.getSounds(SoundManager.HEAD_HIT_SOUND), 1.0f, 1.0f, GunConfig.DEFAULT_GUN_OTHER_SOUND_DISTANCE.get());
    }

    public static void playFleshHitSound(LivingEntity entity, GunDisplayInstance display) {
        playClientSound(entity, display.getSounds(SoundManager.FLESH_HIT_SOUND), 1.0f, 1.0f, GunConfig.DEFAULT_GUN_OTHER_SOUND_DISTANCE.get());
    }

    public static void playKillSound(LivingEntity entity, GunDisplayInstance display) {
        playClientSound(entity, display.getSounds(SoundManager.KILL_SOUND), 1.0f, 1.0f, GunConfig.DEFAULT_GUN_OTHER_SOUND_DISTANCE.get());
    }
}
