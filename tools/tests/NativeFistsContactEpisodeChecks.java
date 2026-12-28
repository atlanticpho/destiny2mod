package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.google.gson.JsonObject;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.world.entity.LivingEntity;

/** Original B954 four-iteration timeline -> real contact callback factory.
 * Only the MC contact/event ledger is tested; no entity, collision, feedback
 * view, game world, GL context or network packet is invented. */
public final class NativeFistsContactEpisodeChecks {
    private static int checks;
    private static void check(boolean ok,String message){checks++;if(!ok)throw new AssertionError(message);}
    private static NativeSolarWork16.Frame frame(float x){return new NativeSolarWork16.Frame(new float[]{0,0,0,1},new float[]{x,0,0,1});}
    private static final class Host implements NativeFistsContactChildren.Host {
        long tick;int frames;boolean available=true;
        final Object allocation=new Object();
        @Override public int sequence(){return 0x80C3B954;}
        @Override public Object actualAllocation(){return allocation;}
        @Override public long sourceNow(){return tick;}
        @Override public List<NativeFistsContactChildren.Contact> actualConfirmedContacts(){return List.of();}
        @Override public long actualContactSourceTick(com.atlanticpho.destiny2mod.network.NativeFistsHostFactPacket packet){throw new AssertionError("No actual server CONTACT in this timeline fixture");}
        @Override public float[] actualLocalContactFeedbackPoint(){return null;}
        @Override public float actualGlobalSourceSeconds(){return NativeSolarWorkClock.ticksToSeconds(tick);}
        @Override public List<NativeSolarWork33.Pose> actualSourceFrames(int selector){
            if(!available)return List.of();
            var f=frame(++frames*10);return List.of(new NativeSolarWork33.Pose(f.quaternion(),f.positionAndScale()));
        }
        @Override public float[] currentBoundInput(int index){throw new AssertionError("B954 C8 is an original constant");}
        @Override public LivingEntity actualControlledSourceActor(){throw new AssertionError("No actual CONTACT requires an actor in this fixture");}
        @Override public NativeSolarMcSpace space(){throw new AssertionError("No scene or feedback view is installed");}
        @Override public NativeSolarFloatMath math(){throw new AssertionError("No fake target/feedback math must run");}
        @Override public NativeSolarWorkClock.SharedRandom actualSharedRandom(){throw new AssertionError("Contact query frames do not allocate a Work16 actor");}
        @Override public NativeSolarWork33.Pose actualSelectedActorFrame(){throw new AssertionError("No feedback view is present");}
        @Override public NativeSolarWork16.Frame actualTargetFrame(LivingEntity target){throw new AssertionError("No actual target is present");}
        @Override public NativeFistsContactAngle.ActualView actualContactView(LivingEntity target){throw new AssertionError("No actual target is present");}
        @Override public void allocateActualChild(NativeFistsActionChildren.Request request){throw new AssertionError("This is a query lifecycle check");}
        @Override public void allocateActualContactChild(NativeFistsContactChildren.Request request){throw new AssertionError("A contact child requires a real accepted server CONTACT");}
        @Override public void enqueueActualContactFeedback(NativeFistsContactChildren.Feedback request){throw new AssertionError("Absent local view must not enqueue feedback");}
    }
    private static final class TimelineHost implements NativeThermiteSourceTimeline.Host {
        final Host host=new Host();
        final NativeFistsContactChildren contacts=new NativeFistsContactChildren(host);
        final Map<Integer,NativeSolarSequenceOwner.Callbacks> callbacks=new LinkedHashMap<>();
        int starts,ends,stops;
        @Override public float scalar(int key){throw new AssertionError("Actual B954 has no bound channels");}
        @Override public float selectDuration(NativeThermiteSourceTimeline.Work work,float authored){return authored;}
        @Override public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){
            if(work.kind()!=29)return; // Other original callbacks are outside this lifecycle fixture.
            var callback=contacts.create(work,clock);callbacks.put(work.index(),callback);starts++;
            callback.start08(work.index(),clock,elapsed);
            check(clock.remainingTicks==0,"Actual instant Work29 did not keep its source4CA completion contract");
        }
        @Override public void end(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){var callback=callbacks.get(work.index());if(callback!=null){ends++;callback.end10(work.index(),clock);}}
        @Override public void stop(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){var callback=callbacks.get(work.index());if(callback!=null){stops++;callback.stop18(work.index(),clock);}}
        @Override public void update(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float delta){var callback=callbacks.get(work.index());if(callback!=null&&callback.hasTick30())callback.tick30(work.index(),clock,delta);}
        @Override public void visibility(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,boolean hidden){}
        @Override public void completed(){}
    }
    @SuppressWarnings("unchecked")
    private static List<Map<String,Object>> episodes(NativeFistsContactChildren contacts){return (List<Map<String,Object>>)contacts.snapshot().get("actual_source_scopes");}
    private static void actualTimeline(JsonObject source){
        check(source.get("sequence").getAsString().equals("80C3B954")
            &&source.getAsJsonArray("groups").get(1).getAsJsonObject().get("repeat_count").getAsInt()==4,
            "Actual four-iteration contact source changed");
        var actual=new TimelineHost();var timeline=new NativeThermiteSourceTimeline(source,91,actual,Set.of(0x80C3B954));
        timeline.start(0);
        for(int step=1;step<=80&&timeline.active();step++){
            actual.host.tick=NativeSolarGrenadePhaseClock.toSourceTicks(step/60f);
            timeline.advance(NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));
        }
        check(!timeline.active()&&actual.starts==4,"The actual repeating group did not START Work29 four times");
        check(actual.ends==4,"Instant repeated query heads did not receive their real END callbacks");
        var episodes=episodes(actual.contacts);check(episodes.size()==4&&actual.host.frames==4,"Source repeats reused or discarded a query frame");
        for(int index=0;index<4;index++){
            var episode=episodes.get(index);check(((Number)episode.get("query_episode")).intValue()==index+1,"Query episode identities were reused");
            check(((float[])episode.get("frozen_query_position"))[0]==(index+1)*10,"A repeat borrowed an earlier source query frame");
            check(episode.get("source_head").equals("ENDED"),"An instant END destroyed or failed to drain the source query head");
            check(Boolean.FALSE.equals(episode.get("closed")),"Instant END erased delayed-contact ownership");
        }
        actual.contacts.actualConfirmedContactsChanged();check(episodes(actual.contacts).size()==4,"Contact delivery restarted an original Work");
        actual.contacts.endActualContactScope("actual_MC_action_scope_END");
        check(episodes(actual.contacts).stream().allMatch(e->Boolean.TRUE.equals(e.get("closed"))),"Actual action END did not close all repeat episodes");
        var stopped=new TimelineHost();var stopTimeline=new NativeThermiteSourceTimeline(source,17,stopped,Set.of(0x80C3B954));
        stopTimeline.start(0);stopTimeline.stopAll();
        check(stopped.starts==1&&stopped.stops==1&&episodes(stopped.contacts).getFirst().get("source_head").equals("STOPPED"),
            "Forced source group STOP did not reach the active query episode");
        // A missing frame blocks only that START. A later real repeat samples
        // again instead of creating an idle query or retaining a stale frame.
        var pending=new TimelineHost();pending.host.available=false;
        var pendingTimeline=new NativeThermiteSourceTimeline(source,23,pending,Set.of(0x80C3B954));pendingTimeline.start(0);
        check(episodes(pending.contacts).isEmpty(),"Missing source pose produced a fabricated query");
        pending.host.available=true;
        for(int step=1;step<=80&&pendingTimeline.active();step++){
            pending.host.tick=NativeSolarGrenadePhaseClock.toSourceTicks(step/60f);
            pendingTimeline.advance(NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));
        }
        check(pending.starts==4&&episodes(pending.contacts).size()==3,"A blocked first START prevented later real repeat episodes");
    }
    private static void delayedEvents(){
        var source=NativeFistsContactSources.require(0x80C3B954,1);
        var scope=new NativeFistsContactChildren.QueryScope(source);
        var original=frame(10);var first=scope.start(original,10,1);original.positionAndScale()[0]=999;
        check(first.frame.positionAndScale()[0]==10,"Query did not freeze its actual START frame");
        scope.finish(first,false,11);var second=scope.start(frame(20),20,2);
        check(scope.claim(101,15)==first,"Late CONTACT used the newest frame instead of its own START-time window");
        check(scope.claim(101,15)==null,"The same accepted contact was consumed twice");
        check(scope.claim(102,20)==second,"Boundary contact did not select the real next START");
        check(scope.claim(103,1)==first,"A contact preceding visual query delivery lost its first actual source frame");
        scope.finish(second,false,21);var third=scope.start(frame(30),30,3);
        check(scope.claim(102,20)==null,"A later loop replayed an old accepted contact event");
        scope.finish(third,true,35);
        check(scope.claim(104,34)==third,"STOP discarded an already-accepted contact awaiting delivery");
        check(scope.claim(105,40)==null&&scope.afterStop.contains(105L),"STOP admitted a future event outside its source episode");
        var fourth=scope.start(frame(50),50,4);
        check(scope.claim(105,40)==null,"A new START resurrected a rejected post-STOP event");
        var fifth=scope.start(frame(60),60,5);
        check(fourth.head==NativeFistsContactChildren.Head.RESTARTED&&scope.claim(106,55)==fourth,
            "A valid next START without an END reused or destroyed the preceding frozen episode");
        check(scope.claim(107,65)==fifth,"New events did not reach the new query frame");
        var different=new NativeFistsContactChildren.QueryScope(NativeFistsContactSources.require(0x80C3B9B0,27));
        var other=different.start(frame(70),10,6);
        check(different.claim(101,15)==other,"Dedupe crossed into a different original source Work effect");
        scope.closed=true;check(scope.claim(108,65)==null,"Ended actual action scope accepted a late future contact");
        boolean rejected=false;try{scope.start(frame(80),80,7);}catch(IllegalStateException expected){rejected=true;}
        check(rejected,"A source callback restarted a closed actual action scope");
    }
    public static void main(String[] args)throws Exception {
        if(args.length!=1)throw new IllegalArgumentException("Actual assets directory required");Path root=Path.of(args[0]);
        ResourceProvider provider=location->{Path file=root.resolve(location.getNamespace()).resolve(location.getPath());
            return Files.isRegularFile(file)?Optional.of(new Resource(null,()->Files.newInputStream(file))):Optional.empty();};
        var assets=NativeSolarSourceAssets.read(provider);JsonObject source=null;
        for(var raw:assets.parameter("arc_fists_all_action_timeline").getAsJsonArray("sequences")){
            var sequence=raw.getAsJsonObject();if(sequence.get("sequence").getAsString().equals("80C3B954"))source=sequence;
        }
        check(source!=null,"Pinned B954 source timeline missing");actualTimeline(source);delayedEvents();
        System.out.println("PASS: Fists actual Work29 repeat episodes "+checks+" checks; pinned four-loop source, fresh frames, instant END, source STOP, late-event time ownership and per-Work dedupe; MC=false GL=false");
    }
}
