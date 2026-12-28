package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import java.util.List;
import java.util.Objects;

/**
 * Original Solar group iteration semantics, not registered with the renderer.
 * Source: 10E8D50, 10ED290 and the immutable tables at 10E9270/10ED5CC.
 * The owner must supply source channel values and actual work callbacks. This
 * class neither selects an entity scope nor admits an incomplete skill to run.
 */
final class NativeSolarSourceGroup {
    record Child(boolean work, int sourceIndex, boolean blocking) {}

    record Range(float minimum, float maximumExclusive) {
        boolean contains(float sourceValue) {
            return sourceValue >= minimum && maximumExclusive > sourceValue;
        }
    }

    /** Original predicate, including the complete tag predicate used by kind3. */
    record Predicate(int kind, int sourceOffset, int mode, int boundIndex, Range range) {
        Predicate(int kind, int offset, byte[] bytes) {
            this(kind, offset, java.nio.ByteBuffer.wrap(bytes).order(java.nio.ByteOrder.LITTLE_ENDIAN));
        }
        private Predicate(int kind, int offset, java.nio.ByteBuffer raw) {
            this(kind, offset, raw.get(8) & 255, raw.getInt(12),
                    kind == 0 ? new Range(raw.getFloat(4), raw.getFloat(8)) : null);
        }
    }

    record Definition(int kind, int flags, float durationMinimum, float durationMaximum,
                      int repeatCount, boolean repeatForever, Predicate startPredicate,
                      Predicate finishPredicate, Range channelGate, boolean restartChildren,
                      List<Child> children,List<Float> choiceWeights) {
        Definition(int kind,int flags,float min,float max,int repeats,boolean forever,Predicate start,
                   Predicate finish,Range gate,boolean restart,List<Child> children){
            this(kind,flags,min,max,repeats,forever,start,finish,gate,restart,children,List.of());
        }
        Definition {
            choiceWeights=List.copyOf(choiceWeights);
            if(kind==2){
                if(children.size()<2||children.size()!=choiceWeights.size())throw new IllegalArgumentException("91E1 choice count");
                double total=0;
                for(float weight:choiceWeights){
                    if(!Float.isFinite(weight)||weight<0||weight>1)throw new IllegalArgumentException("91E1 weight");
                    total+=weight;
                }
                if(Math.abs(total-1)>1e-5)throw new IllegalArgumentException("91E1 distribution");
            }else if(!choiceWeights.isEmpty())throw new IllegalArgumentException("Weights without 91E1");
            if (kind != 0 && kind != 1 && kind != 2 && kind != 6) {
                throw new IllegalArgumentException("Unclosed original Solar group kind");
            }
            if (!Float.isFinite(durationMinimum) || !Float.isFinite(durationMaximum)) {
                throw new IllegalArgumentException("Nonfinite original group duration");
            }
            if (repeatCount < 0 || repeatCount > 255) {
                throw new IllegalArgumentException("Original repeat count is an unsigned byte");
            }
            if (kind == 6 && channelGate == null) {
                throw new IllegalArgumentException("Original channel gate is required");
            }
            children = List.copyOf(children);
        }
    }

    static final class State {
        float selectedDuration;
        long remainingTicks;
        int clockState;
        int iterations;
        int completedChildren;
        boolean childrenActive;
        boolean finishRequested;
        int cursorOrCount;
        boolean channelLatched;

        State(float retainedSourceDuration, boolean sourceCompletionTracking) {
            selectedDuration = retainedSourceDuration;
            childrenActive = !sourceCompletionTracking;
        }

        /** Native completion notification is an increment of one unsigned byte. */
        void childFinished(Child child) {
            if (child.blocking()) completedChildren = (completedChildren + 1) & 255;
        }
    }

    record Started(boolean active, float consumedSeconds) {}

    interface ChildStarter {
        /** Invoke the actual source work/group start path, including its delay. */
        Started start(Child child, float alreadyElapsed);
    }

    interface SourcePredicates {
        /** Includes the original missing-provider branch, rather than supplying a guessed scalar. */
        boolean startPasses();
        boolean finishPasses();
        boolean channelInRange();
    }

    private NativeSolarSourceGroup() {}

    /** One source iteration. The caller owns delay, repeat and active-list insertion. */
    static Started startIteration(Definition source, State state,
                                  NativeSolarWorkClock.SharedRandom random,
                                  float alreadyElapsed, boolean sourceCompletionTracking,
                                  SourcePredicates predicates, ChildStarter children) {
        Objects.requireNonNull(source);
        Objects.requireNonNull(state);
        Objects.requireNonNull(random);
        Objects.requireNonNull(children);
        Objects.requireNonNull(predicates);
        boolean active;
        float consumed;
        if ((source.flags() & 0x18) != 0) {
            state.remainingTicks = NativeSolarWorkClock.INDEFINITE;
            active = true;
            consumed = alreadyElapsed;
        } else {
            float duration = random.range(source.durationMinimum(), source.durationMaximum());
            state.selectedDuration = duration;
            active = duration > alreadyElapsed;
            consumed = active ? alreadyElapsed : duration;
            state.remainingTicks = active
                ? NativeSolarGrenadePhaseClock.toSourceTicks(duration - alreadyElapsed) : 0L;
        }
        state.clockState = 1;
        if (source.children().isEmpty()) return new Started(false, 0.0f);
        if (source.startPredicate() != null && !predicates.startPasses()) {
            return new Started(active, consumed);
        }
        if (source.kind() == 0) {
            state.cursorOrCount = 0;
            boolean blockingActive = false;
            float sum = 0.0f;
            while (state.cursorOrCount < source.children().size() && !blockingActive) {
                Child child = source.children().get(state.cursorOrCount++);
                Started started = children.start(child, alreadyElapsed);
                if (child.blocking()) {
                    sum += started.consumedSeconds();
                    blockingActive = started.active();
                }
            }
            if (sourceCompletionTracking) state.childrenActive = blockingActive;
            return new Started(active || blockingActive, maxSource(consumed, sum));
        }
        if (source.kind() == 2) {
            // One draw per iteration, after the start predicate. Never reroll
            // on child completion or on sampling a later frame.
            float roll=random.range(0f,1f);
            int pick=0;
            for(int i=0;i<source.choiceWeights().size();i++){
                float weight=source.choiceWeights().get(i);
                if(weight>0)pick=i;
                roll-=weight;
                if(roll<0)break;
            }
            var child=source.children().get(pick);
            var started=children.start(child,alreadyElapsed);
            boolean waiting=child.blocking()&&started.active();
            state.cursorOrCount=waiting?1:0;
            if(sourceCompletionTracking)state.childrenActive=waiting;
            return new Started(active||waiting,child.blocking()?maxSource(consumed,started.consumedSeconds()):consumed);
        }
        if (source.kind() == 1) {
            int count = 0;
            float maximum = 0.0f;
            for (Child child : source.children()) {
                Started started = children.start(child, alreadyElapsed);
                if (child.blocking()) {
                    maximum = maxSource(maximum, started.consumedSeconds());
                    if (started.active()) count++;
                }
            }
            state.cursorOrCount = count;
            if (sourceCompletionTracking) state.childrenActive = count > 0;
            return new Started(active || count > 0, maxSource(consumed, maximum));
        }
        if (sourceCompletionTracking) state.childrenActive = true;
        return new Started(active, consumed);
    }

    /** 10ED290, called before the group clock is advanced. */
    static void updateChildren(Definition source, State state, SourcePredicates predicates,
                               ChildStarter children) {
        if (state.finishRequested) return;
        if (source.finishPredicate() != null && predicates.finishPasses()) {
            state.finishRequested = true;
            return;
        }
        if (!state.childrenActive) return;
        if (source.kind() == 1 || source.kind() == 2) {
            if (state.completedChildren != 0) {
                state.cursorOrCount -= state.completedChildren;
                state.completedChildren = 0;
                if (state.cursorOrCount <= 0) state.childrenActive = false;
            }
            return;
        }
        if (source.kind() == 0) {
            if (state.completedChildren == 0) return;
            state.completedChildren = 0;
            while (state.cursorOrCount < source.children().size()) {
                Child child = source.children().get(state.cursorOrCount++);
                Started started = children.start(child, 0.0f);
                if (started.active() && child.blocking()) return;
            }
            state.childrenActive = false;
            return;
        }
        boolean inRange = predicates.channelInRange();
        if (!state.channelLatched) {
            if (inRange) {
                state.channelLatched = true;
                startAll(source, children);
            }
        } else if (!inRange) {
            state.channelLatched = false;
            state.childrenActive = false;
            state.remainingTicks = 0L;
            state.completedChildren = 0;
            return;
        } else if (source.restartChildren() && state.completedChildren != 0
                && state.completedChildren == source.children().size()) {
            if (source.repeatForever() || state.iterations + 1 < source.repeatCount()) {
                if (!source.repeatForever()) state.iterations = (state.iterations + 1) & 255;
                startAll(source, children);
            }
        }
        state.completedChildren = 0;
    }

    enum ClockAction { NONE, START_DELAYED, FINISH, FINISH_FROM_PREDICATE }

    /** 10EC2E0 checks an already-zero clock; decrementing to zero finishes next update. */
    static ClockAction advanceClock(State state, long sourceDeltaTicks) {
        if (state.finishRequested) return ClockAction.FINISH_FROM_PREDICATE;
        if (state.remainingTicks == NativeSolarWorkClock.INDEFINITE) return ClockAction.NONE;
        if (state.remainingTicks != 0L) {
            long step = Long.compareUnsigned(sourceDeltaTicks, state.remainingTicks) > 0
                ? state.remainingTicks : sourceDeltaTicks;
            state.remainingTicks -= step;
            return ClockAction.NONE;
        }
        if (state.clockState == 2) return ClockAction.START_DELAYED;
        return state.childrenActive ? ClockAction.NONE : ClockAction.FINISH;
    }

    private static void startAll(Definition source, ChildStarter children) {
        for (Child child : source.children()) children.start(child, 0.0f);
    }

    private static float maxSource(float previous, float next) {
        return previous - next >= 0.0f ? previous : next;
    }
}
