package com.atlanticpho.destiny2mod.client.sound;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import java.io.IOException;
import net.minecraft.client.sounds.ChunkedSampleByteBuf;
import net.minecraft.client.sounds.JOrbisAudioStream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Only sample-accurate choice rows own decoded PCM. Other sounds remain host events. */
public final class NativeSampleAccurateAudio {
    private static final int MAX_CLIP_BYTES=8*1024*1024;
    private NativeSampleAccurateAudio(){}

    static NativeSampleAccurateStream.Clip decode(ResourceProvider provider,ResourceLocation resource){
        try(var input=provider.open(resource);var decoder=new JOrbisAudioStream(input)){
            // Match FloatSampleSource.readAll conversion without reserving the maximum per clip.
            var samples=new ChunkedSampleByteBuf(16384);
            while(decoder.readChunk(samples)){
                if(samples.size()>MAX_CLIP_BYTES)throw new IOException("Source playlist clip exceeds PCM limit");
            }
            return new NativeSampleAccurateStream.Clip(decoder.getFormat(),samples.get());
        }catch(IOException|RuntimeException error){
            // Preserve independent alternatives. A missing selected clip stops only its own voice.
            Destiny2Mod.LOGGER.warn("Cannot prepare source playlist clip {}",resource,error);
            return null;
        }
    }

    /** Current generation: playlists, voice starts, clips, PCM bytes. */
    public static long[] counters(){return NativeWeaponAudioResources.pcmCounters();}
}
