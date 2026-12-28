package com.atlanticpho.destiny2mod.client.ghost;

import com.atlanticpho.destiny2mod.ghost.GhostEntity;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.EntityBoundSoundInstance;

import net.minecraft.sounds.*;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Source event timestamps, spatialized by Minecraft; no gameplay effects. */
@EventBusSubscriber(modid = "destiny2mod", value = Dist.CLIENT)
public final class GhostAudio {
    private static final Map<UUID, VoiceState> STATES = new HashMap<>();
    private static Level world;
    private static GhostNativeAssets.Model assets;
    private static final class VoiceState {
        final GhostSoundTimeline cursor = new GhostSoundTimeline();
        final List<EntityBoundSoundInstance> voices = new ArrayList<>();
        void stop(Minecraft mc) { voices.forEach(mc.getSoundManager()::stop); voices.clear(); }
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance(); var model = GhostNativeAssets.current();
        if (world != mc.level || assets != model) {
            STATES.values().forEach(s -> s.stop(mc)); STATES.clear(); world = mc.level; assets = model;
        }
        if (world == null || model == null || mc.isPaused()) return;
        
        for (var entity : com.atlanticpho.destiny2mod.client.RenderSubjects.of(mc.level).ghosts()) if (entity instanceof GhostEntity ghost && !ghost.isRemoved()) {
            var state = STATES.computeIfAbsent(ghost.getUUID(), id -> new VoiceState());
            if ((ghost.phase() == GhostEntity.SCANNING || ghost.phase() == GhostEntity.PAUSED)
                    && GhostHands.ownsProjection(ghost)) {
                state.stop(mc);
                continue;
            }
            var playback = GhostPlayback.sample(ghost, model, 0);
            String key=playback.key();
            if (!Objects.equals(state.cursor.key(),key)) state.stop(mc);
            state.voices.removeIf(voice -> !Minecraft.getInstance().getSoundManager().isActive(voice));
            var markers = model.audio().get(playback.role());
            for (String sound : state.cursor.advance(key, playback.seconds(), model.clips().get(playback.role()).duration, playback.loop(), markers)) {
                var voice = new EntityBoundSoundInstance(model.sounds().get(sound),
                    SoundSource.PLAYERS, .65f, 1, ghost, ghost.getRandom().nextLong());
                state.voices.add(voice); mc.getSoundManager().play(voice);
            }
        }
    }
    static void leave(GhostEntity ghost){
        if(ghost.level()!=world)return;
        var state=STATES.remove(ghost.getUUID());
        if(state!=null)state.stop(Minecraft.getInstance());
    }
    private GhostAudio() {}
}
