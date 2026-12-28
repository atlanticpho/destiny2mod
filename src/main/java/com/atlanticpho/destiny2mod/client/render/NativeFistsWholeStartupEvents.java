package com.atlanticpho.destiny2mod.client.render;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Concrete D860 event dispatch: every source callback has one owned consumer.
 * The full Fists owner supplies its shared child-actor/audio/feedback engines;
 * they receive the same paid actor allocation and actual source clock as all
 * later action sequences, never a second cast or an immediate sound shortcut. */
final class NativeFistsWholeStartupEvents implements NativeFistsWholeStartupScene.Events {
    interface OwnedConsumer {
        void frame(long actualSourceNow);
        void endPaidOwner(String actualReason);
        void hardStop(String actualReason);
        boolean released();
        Map<String,Object> snapshot();
    }
    interface Audio extends OwnedConsumer {
        float selectDuration(NativeThermiteSourceTimeline.Work actualSource,float authored);
        NativeSolarSequenceOwner.Callbacks create(NativeThermiteSourceTimeline.Work actualSource,NativeSolarWorkClock.State actualClock);
    }
    interface Children extends OwnedConsumer {
        /** Source W6 creates 333BE/B94E with its own allocation/creation-input
         * context. Returning the root player or a no-op callback is not valid. */
        NativeSolarSequenceOwner.Callbacks create(NativeThermiteSourceTimeline.Work actualSource,NativeSolarWorkClock.State actualClock);
    }
    interface Feedback extends NativeFistsWork13.Scene,OwnedConsumer {}
    private final Audio audio;
    private final Children children;
    private final Feedback feedback;
    private final NativeFistsWholeEquipmentHost.Unit equipment;
    private final Map<Integer,NativeFistsWork13> originalFeedback=new LinkedHashMap<>();
    private boolean ended,stopped;
    NativeFistsWholeStartupEvents(NativeFistsStartPresentation.Cast actualPaidOwner,
            Audio actualAudio,Children actualChildren,Feedback actualFeedback){
        Objects.requireNonNull(actualPaidOwner);audio=Objects.requireNonNull(actualAudio);children=Objects.requireNonNull(actualChildren);feedback=Objects.requireNonNull(actualFeedback);
        if(feedback.actualPaidCast()!=actualPaidOwner.identity().cast())throw new IllegalArgumentException("Feedback consumer must use the exact raw paid Fists identity");
        equipment=new NativeFistsWholeEquipmentHost.Unit(actualPaidOwner.owner,actualPaidOwner.identity().cast());
    }
    public Set<Integer> supportedKinds(){return Set.of(6,13,16,18,19);}
    public float selectDuration(NativeThermiteSourceTimeline.Work work,float authored){return work.kind()==6?audio.selectDuration(work,authored):authored;}
    public NativeSolarSequenceOwner.Callbacks create(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){
        if(stopped||ended)throw new IllegalStateException("Actual paid Fists event owner already ended");
        return switch(work.kind()){
            case 6->require(audio.create(work,clock),work);
            case 13->{var original=new NativeFistsWork13(NativeFistsWork13.require(NativeFistsWholeStartupScene.SEQUENCE,work.index()),feedback);if(originalFeedback.putIfAbsent(work.index(),original)!=null)throw new IllegalStateException("Original Fists feedback Work cannot be born twice");yield original.callbacks();}
            case 16->require(children.create(work,clock),work);
            case 18,19->equipment.create(work,clock);
            default->throw new IllegalArgumentException("Foreign complete Fists event kind");
        };
    }
    private static NativeSolarSequenceOwner.Callbacks require(NativeSolarSequenceOwner.Callbacks cb,NativeThermiteSourceTimeline.Work source){if(cb==null||!cb.hasStart08())throw new IllegalStateException("Missing actual original Fists consumer: "+source.index());return cb;}
    public void frame(long actualSourceNow){if(stopped)return;audio.frame(actualSourceNow);children.frame(actualSourceNow);feedback.frame(actualSourceNow);}
    public void endPaidOwner(String reason){if(ended||stopped)return;ended=true;equipment.endPaidOwner(reason);audio.endPaidOwner(reason);children.endPaidOwner(reason);feedback.endPaidOwner(reason);}
    public void hardStop(String reason){if(stopped)return;stopped=true;equipment.hardStop(reason);audio.hardStop(reason);children.hardStop(reason);for(var original:originalFeedback.values())original.hardStop();feedback.hardStop(reason);}
    public boolean released(){return ended&&equipment.released()&&audio.released()&&children.released()&&feedback.released();}
    public Map<String,Object> snapshot(){return Map.of("actual_equipment",equipment.snapshot(),"actual_source_audio",audio.snapshot(),"actual_child_actors",children.snapshot(),"actual_feedback",feedback.snapshot(),"paid_owner_ended",ended,"hard_stopped",stopped,"native_creator_phase_verified",false);}
}
