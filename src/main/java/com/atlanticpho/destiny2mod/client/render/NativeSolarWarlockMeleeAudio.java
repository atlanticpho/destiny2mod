package com.atlanticpho.destiny2mod.client.render;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;

/** Celestial Fire's own single Work6, on its existing accepted action scene.
 * Original event, media, local/remote playlist and source callback timing stay
 * intact. MC supplies the selected actor position and relationship input. */
public final class NativeSolarWarlockMeleeAudio implements AutoCloseable {
    private static final ResourceLocation PROFILE=ResourceLocation.parse("destiny2mod:native_skills/warlock/celestial_fire/audio.json");
    static final NativeSolarWork6.Definition SOURCE=new NativeSolarWork6.Definition(
        0x80D824B7,4,12584,0x80D4ADE9,0x8E2155ED,NativeSolarWork6.EMPTY_NAME,
        List.of(new NativeSolarWork6.Route(25248,0,NativeSolarWork6.EMPTY_NAME)),
        List.of(new NativeSolarWork6.Parameter(12720,0xE729F6E8,0)));

    /** Dispatch/lifecycle witness only; it is not proof of audible acceptance. */
    public record SourceEvent(int owner,long cast,int sequence,int work,int sound,int entry,String callback,Float sourceElapsed){}
    private final NativeSolarWarlockMeleePresentation.Cast cast;
    private final NativeSolarMcAudioPlayback playback;

    NativeSolarWarlockMeleeAudio(NativeSolarWarlockMeleePresentation.Cast cast){
        this.cast=cast;
        playback=new NativeSolarMcAudioPlayback(cast.owner,cast.id.cast(),PROFILE,cast.owner::position);
    }

    private void event(String callback,Float elapsed){

    }

    NativeSolarSequenceOwner.Callbacks callbacks(NativeSolarWarlockMeleePresentation.Phase phase,NativeThermiteSourceTimeline.Work work){
        if(phase.sequence!=SOURCE.sequence()||work.index()!=SOURCE.workIndex()||work.kind()!=6
            ||work.source().get("offset").getAsInt()!=SOURCE.sourceOffset())
            throw new IllegalArgumentException("Unselected Celestial Fire audio work");
        return new NativeSolarSequenceOwner.Callbacks(null,(index,state,elapsed)->{
            // The timeline's real bound_keys[0] is E729F6E8. Reuse this same
            // phase's existing published MC relationship; never manufacture a
            // missing native graph provider or borrow a different skill graph.
            float relation=Float.intBitsToFloat(phase.channels().query(0xE729F6E8).orElseThrow().xBits());
            var parameters=NativeSolarAudioParameters.ownedWork6(
                List.of(new NativeSolarWork6.ParameterValue(0xE729F6E8,relation)),-1,null);
            // This original route0 selects the actor. The explicit MC entity
            // playback host supplies that actor's actual position. No native
            // socket/attachment lookup is invented for the absent host pool.
            playback.playOneShot(SOURCE,null,parameters);event("start",elapsed);
        },(index,state)->event("end",null),(index,state)->event("stop",null),null,null);
    }

    /** Same source-simulation step as the existing particle/action owner. */
    void advance(float delta){playback.frame(delta);}
    boolean released(){return playback.idle();}
    /** An original one-shot has no controlled handle: normal Work end/stop
     * leaves its media tail alive. Explicit owner/branch close retires it. */
    @Override public void close(){playback.close();event("MC_owner_close",null);}
}
