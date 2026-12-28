package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.*;
import java.util.*;

/** Source301CE's original B0F visual actor, admitted by one actual accepted
 * MC primary. Its own B0E0.8s lifetime is independent from the999s Work5. */
final class NativeSongOfFlamePrimaryPhase implements NativeThermiteSourceTimeline.Host {
    private static NativeHudCurve strengthCurve;
    private static NativeSolarWork2.Definition preparedWork;
    private static float[] channelInitial;
    private static int channelReferences;
    private static JsonObject sequence,work2,channel,source;
    private static NativeThermiteSourceTimeline.Plan timelinePlan;
    private static final Map<Integer,NativeSolarWork74.Definition> ATTRIBUTES=new LinkedHashMap<>();
    static void prepareSources(NativeSolarSourceAssets assets)throws IOException {
        source=assets.parameter("song_primary_actor");
        for(var v:assets.parameter("song_actor_timeline").getAsJsonArray("sequences")){var row=v.getAsJsonObject();if(row.get("sequence").getAsString().equals("80C34B0F"))sequence=row;}
        var data=assets.parameter("song_actor_work2");
        for(var v:data.getAsJsonArray("works")){var row=v.getAsJsonObject();if(row.get("sequence").getAsString().equals("80C34B0F")&&row.get("work").getAsInt()==0)work2=row;}
        for(var v:data.getAsJsonArray("channels")){var row=v.getAsJsonObject();if(row.get("sequence").getAsString().equals("80C34B0F")&&row.get("index").getAsInt()==0)channel=row;}
        channelInitial=new float[4];
        for(int i=0;i<4;i++)channelInitial[i]=Float.intBitsToFloat(channel.getAsJsonArray("initial_value_bits").get(i).getAsInt());
        channelReferences=channel.get("initial_active_references").getAsInt();
        preparedWork=NativeSolarWork2.Definition.read(HexFormat.of().parseHex(work2.get("raw112").getAsString()));
        timelinePlan=new NativeThermiteSourceTimeline.Plan(sequence);
        strengthCurve=new NativeHudCurve(source.getAsJsonObject("strength").getAsJsonObject("expression"));
        for(var v:source.getAsJsonArray("work74")){var row=v.getAsJsonObject();ATTRIBUTES.put(row.get("work").getAsInt(),NativeSolarWork74.Definition.read(row));}
    }
    static void retireSources(){
        sequence=work2=channel=null;timelinePlan=null;channelInitial=null;preparedWork=null;
        source=null;strengthCurve=null;ATTRIBUTES.clear();
    }
    static void bindBody(NativeSolarMcMeshRenderer meshes)throws IOException {
        meshes.prepareBodyPass(source.get("selected_material").getAsString(),7);
    }
    final NativeSongOfFlamePresentation.Cast cast;
    final NativeThermiteSourceTimeline timeline;
    final NativeSolarWork2.Channel local;
    final Map<Integer,NativeSolarSequenceOwner.Callbacks> callbacks=new LinkedHashMap<>();
    long remaining=NativeSolarGrenadePhaseClock.toSourceTicks(Float.intBitsToFloat(0x3F4CCCCD));
    NativeSolarWorkClock.State materialClock;
    boolean stopped,materialActive;
    NativeSongOfFlamePrimaryPhase(NativeSongOfFlamePresentation.Cast cast){
        this.cast=cast;local=new NativeSolarWork2.Channel(channelInitial,channelReferences);
        // This real primary actor now has its own original Work6 consumer;
        // keep its authored audio edge alongside the visual and attribute work.
        timeline=new NativeThermiteSourceTimeline(timelinePlan,0,this);
    }
    void start(){timeline.start(0);}
    void advance(){if(stopped)return;long dt=NativeSolarGrenadePhaseClock.toSourceTicks(1f/60);timeline.advance(dt);remaining-=Math.min(remaining,dt);if(remaining==0)stop();}
    void stop(){if(stopped)return;stopped=true;timeline.stopAll();materialActive=false;remaining=0;}
    Optional<NativeSongOfFlamePresentation.BodyOverlay> overlay(){
        if(stopped||!materialActive||materialClock==null)return Optional.empty();
        var clock=materialClock;float age=clock.selectedDuration>0?Math.clamp(1-NativeSolarWorkClock.ticksToSeconds(clock.remainingTicks)/clock.selectedDuration,0,1):0;
        var inputs=new LinkedHashMap<String,float[]>();inputs.put("80BA7B45",local.value.clone());
        //B10's same-owner414 uses B0E's actual2EA3/A792 remaining field;
        //it is not the super budget or the Work5's authored999 seconds.
        float seconds=NativeSolarWorkClock.ticksToSeconds(remaining);inputs.put("414428AF",new float[]{seconds,seconds,seconds,seconds});
        NativeSolarMcFrameBindings.scalar(inputs,"44:0:float",age);
        float strength=strengthCurve.evaluateScalar(age);
        NativeSolarMcFrameBindings.scalar(inputs,"44:1:float",strength);
        return Optional.of(new NativeSongOfFlamePresentation.BodyOverlay("80C301C6",Map.copyOf(inputs)));
    }
    @Override public float scalar(int key){throw new IllegalArgumentException("Unbound Song301CE predicate "+Integer.toHexString(key));}
    @Override public float selectDuration(NativeThermiteSourceTimeline.Work work,float authored){return authored;}
    @Override public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){
        if(work.kind()==5){if(work.index()!=4)throw new IllegalArgumentException("Unowned Song primary material");materialClock=clock;materialActive=true;return;}
        NativeSolarSequenceOwner.Callbacks cb;
        if(work.kind()==2){
            cb=NativeSolarWork2.callbacks(preparedWork,new NativeSolarWork2.Inputs(){
                @Override public void activateOriginalSourceChannel(int index,boolean enabled){}
                @Override public NativeSolarWork2.Channel originalOwnerChannel(int index){if(index!=0)throw new IllegalArgumentException("Unowned primary channel");return local;}
                @Override public float[] evaluateOriginal9205(float[] progress){return NativeSolarObjectExpressions.evaluate(work2.getAsJsonObject("expression"),Map.of("original_progress_input0",progress));}
            });
        }else if(work.kind()==6){
            if(work.index()!=5)throw new IllegalArgumentException("Unselected Song primary audio Work");
            cb=cast.primaryAudio.create(work.index());
        }else if(work.kind()==74){
            //The actual MC client has no original interface4/property weak
            //handle. Preserve the original query-miss branch; the existing
            //authoritative MC ability-energy adapter remains on the server.
            cb=NativeSolarWork74.callbacks(Objects.requireNonNull(ATTRIBUTES.get(work.index())),(index,resolve150)->null);
        }else throw new IllegalArgumentException("Unselected Song primary Work");
        callbacks.put(work.index(),cb);if(cb.hasStart08())cb.start08(work.index(),clock,elapsed);
    }
    @Override public void end(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasEnd10())cb.end10(work.index(),clock);if(work.kind()==5)materialActive=false;}
    @Override public void stop(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasStop18())cb.stop18(work.index(),clock);if(work.kind()==5)materialActive=false;}
    @Override public void update(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float dt){var cb=callbacks.get(work.index());if(cb!=null&&cb.hasTick30())cb.tick30(work.index(),clock,dt);}
    @Override public void visibility(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,boolean hidden){}
    @Override public void completed(){}
}
