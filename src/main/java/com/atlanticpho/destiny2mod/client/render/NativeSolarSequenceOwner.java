package com.atlanticpho.destiny2mod.client.render;

import java.util.List;
import java.util.Objects;

/**
 * Source sequence owner:10E8A30/10EA040/10EAD60/10ECDD0/10EA430.
 * Unregistered; every work callback and actor/channel input must be bound by
 * the complete skill. This does not admit an incomplete sequence for execution.
 */
final class NativeSolarSequenceOwner implements NativeSolarSourceGroup.ChildStarter {
    record Settings(int originalCatchUpLimit285DE60, boolean originalTrackChildren285DE74) {}
    record Work(NativeSolarWorkClock.SourceDefinition source, int parentPacked, Callbacks callbacks) {
        Work { Objects.requireNonNull(source); Objects.requireNonNull(callbacks); }
    }
    record Group(NativeSolarSourceGroup.Definition source, int parentPacked,
                 NativeSolarWorkClock.SourceDefinition delayDefinition) {
        Group { Objects.requireNonNull(source); Objects.requireNonNull(delayDefinition); }
    }
    interface Duration { float select(int work, NativeSolarWorkClock.State state, float selected); }
    interface Start { void invoke(int work, NativeSolarWorkClock.State state, float elapsedSeconds); }
    interface Action { void invoke(int work, NativeSolarWorkClock.State state); }
    interface Tick { void invoke(int work, NativeSolarWorkClock.State state, float deltaSeconds); }
    interface Visibility { void invoke(int work, NativeSolarWorkClock.State state, boolean hidden); }

    /** Null entries are legal only for source-confirmed null registry slots. */
    static class Callbacks {
        static final Callbacks NONE=new Callbacks();
        static final int DURATION=1, START=2, END=4, STOP=8, TICK=16, VISIBILITY=32;
        private final int slots;
        private final Duration duration;
        private final Start start;
        private final Action end,stop;
        private final Tick tick;
        private final Visibility visibility;
        Callbacks() { this(0); }
        Callbacks(int slots) {
            this.slots=slots;duration=null;start=null;end=null;stop=null;tick=null;visibility=null;
        }
        Callbacks(Duration duration,Start start,Action end,Action stop,Tick tick,Visibility visibility) {
            this.duration=duration;this.start=start;this.end=end;this.stop=stop;this.tick=tick;this.visibility=visibility;
            slots=mask(duration,start,end,stop,tick,visibility);
        }
        private static int mask(Object duration,Object start,Object end,Object stop,Object tick,Object visibility) {
            return (duration==null?0:DURATION)|(start==null?0:START)|(end==null?0:END)
                |(stop==null?0:STOP)|(tick==null?0:TICK)|(visibility==null?0:VISIBILITY);
        }
        int slots(){return slots;}
        final boolean hasDuration00(){return (slots()&DURATION)!=0;}
        final boolean hasStart08(){return (slots()&START)!=0;}
        final boolean hasEnd10(){return (slots()&END)!=0;}
        final boolean hasStop18(){return (slots()&STOP)!=0;}
        final boolean hasTick30(){return (slots()&TICK)!=0;}
        final boolean hasVisibility48(){return (slots()&VISIBILITY)!=0;}
        float duration00(int i,NativeSolarWorkClock.State s,float v){return duration.select(i,s,v);}
        void start08(int i,NativeSolarWorkClock.State s,float v){start.invoke(i,s,v);}
        void end10(int i,NativeSolarWorkClock.State s){end.invoke(i,s);}
        void stop18(int i,NativeSolarWorkClock.State s){stop.invoke(i,s);}
        void tick30(int i,NativeSolarWorkClock.State s,float v){tick.invoke(i,s,v);}
        void visibility48(int i,NativeSolarWorkClock.State s,boolean v){visibility.invoke(i,s,v);}
    }

    /** One adapter object for an actual binding, with ordinary virtual calls.
     * No per-slot closures or generated callback classes are constructed. */
    private static final class BoundCallbacks<T> extends Callbacks {
        private final CallbackProgram<T> program;private final T owner;
        BoundCallbacks(CallbackProgram<T> program,T owner){
            super(Callbacks.mask(program.duration,program.start,program.end,program.stop,program.tick,program.visibility));
            this.program=program;this.owner=owner;
        }
        @Override float duration00(int i,NativeSolarWorkClock.State s,float v){return program.duration.select(owner,i,s,v);}
        @Override void start08(int i,NativeSolarWorkClock.State s,float v){program.start.invoke(owner,i,s,v);}
        @Override void end10(int i,NativeSolarWorkClock.State s){program.end.invoke(owner,i,s);}
        @Override void stop18(int i,NativeSolarWorkClock.State s){program.stop.invoke(owner,i,s);}
        @Override void tick30(int i,NativeSolarWorkClock.State s,float v){program.tick.invoke(owner,i,s,v);}
        @Override void visibility48(int i,NativeSolarWorkClock.State s,boolean v){program.visibility.invoke(owner,i,s,v);}
    }

    /** A route can arrive after its Work starts. This is Work-local state;
     * it never blocks the whole skill or supplies an invented pose. */
    static PoseCallbacks awaitPose(Callbacks source,java.util.function.IntPredicate present,int selector){
        return new PoseCallbacks(source,present,selector);
    }
    static final class PoseCallbacks extends Callbacks {
        private final Callbacks source;private final java.util.function.IntPredicate present;private final int selector;
        private boolean wanted,started,visible=true;
        private int work;
        private float pendingElapsed;
        private NativeSolarWorkClock.State clock;
        boolean modelPosePublished(){
            if(wanted&&!started)tryStart(work,clock,pendingElapsed);
            return wanted&&!started;
        }
        PoseCallbacks(Callbacks source,java.util.function.IntPredicate present,int selector){
            super(START|END|STOP|TICK|VISIBILITY|(source.hasDuration00()?DURATION:0));
            this.source=source;this.present=present;this.selector=selector;
        }
        private void tryStart(int i,NativeSolarWorkClock.State s,float elapsed){
            if(wanted&&!started&&present.test(selector)){
                source.start08(i,s,elapsed);started=true;
                if(source.hasVisibility48())source.visibility48(i,s,visible);
            }
        }
        @Override float duration00(int i,NativeSolarWorkClock.State s,float v){return source.duration00(i,s,v);}
        @Override void start08(int i,NativeSolarWorkClock.State s,float elapsed){
            wanted=true;work=i;clock=s;pendingElapsed=elapsed;tryStart(i,s,elapsed);
        }
        @Override void end10(int i,NativeSolarWorkClock.State s){wanted=false;if(started&&source.hasEnd10())source.end10(i,s);started=false;}
        @Override void stop18(int i,NativeSolarWorkClock.State s){wanted=false;if(started&&source.hasStop18())source.stop18(i,s);started=false;}
        @Override void tick30(int i,NativeSolarWorkClock.State s,float dt){
            if(!wanted)return;
            if(!started){
                pendingElapsed=Math.max(pendingElapsed,s.selectedDuration-NativeSolarWorkClock.ticksToSeconds(s.remainingTicks));
                tryStart(i,s,pendingElapsed);
                if(!started)return;
            }else if(!source.hasTick30()||!present.test(selector))return;
            if(source.hasTick30())source.tick30(i,s,dt);
        }
        @Override void visibility48(int i,NativeSolarWorkClock.State s,boolean hidden){visible=hidden;if(started&&source.hasVisibility48())source.visibility48(i,s,hidden);}
    }
    interface OwnerDuration<T> { float select(T owner,int work,NativeSolarWorkClock.State state,float selected); }
    interface OwnerStart<T> { void invoke(T owner,int work,NativeSolarWorkClock.State state,float elapsed); }
    interface OwnerAction<T> { void invoke(T owner,int work,NativeSolarWorkClock.State state); }
    interface OwnerTick<T> { void invoke(T owner,int work,NativeSolarWorkClock.State state,float delta); }
    interface OwnerVisibility<T> { void invoke(T owner,int work,NativeSolarWorkClock.State state,boolean hidden); }

    /** Executable registry slots belong to the prepared definition. Binding a
     * real Work only supplies its owner; it does not construct a new set of
     * skill-specific lambda call sites. Null source slots remain null. */
    record CallbackProgram<T>(OwnerDuration<T> duration,OwnerStart<T> start,
            OwnerAction<T> end,OwnerAction<T> stop,OwnerTick<T> tick,OwnerVisibility<T> visibility) {
        Callbacks bind(T owner){return new BoundCallbacks<>(this,owner);}
    }
    interface Inputs {
        /** Actual10E8680 predicate, including its source missing-provider branch. */
        boolean startPredicatePasses(int group, NativeSolarSourceGroup.Predicate sourcePredicate);
        boolean finishPredicatePasses(int group, NativeSolarSourceGroup.Predicate sourcePredicate);
        /** Actual10ED290 scope/optional-provider branch, then source low<=value<high. */
        boolean channelInRange(int group, NativeSolarSourceGroup.Range sourceRange);
        /** Original644930 actor flag; start callback receives its inverse. */
        boolean actor644930();
        /** Original16CB190 completion publication and source343/3A8 owner termination policy. */
        void rootCompleted();
    }

    private final List<Work> works;
    private final List<Group> groups;
    private final NativeSolarWorkClock.State[] workState;
    private final NativeSolarSourceGroup.State[] groupState;
    private final float[] selectedGroupDelay;
    private final boolean[] disabledGroups;
    private final NativeSolarActiveNodes activeWorks;
    private final NativeSolarActiveNodes activeGroups;
    private final NativeSolarWorkClock.SharedRandom random;
    private final Settings settings;
    private final Inputs inputs;

    NativeSolarSequenceOwner(List<Work> works, List<Group> groups,
                            NativeSolarWorkClock.State[] originalWorkState,
                            NativeSolarSourceGroup.State[] originalGroupState,
                            float[] originalGroupDelay, boolean[] originalDisabledGroups,
                            int originalWorkCursor, int originalGroupCursor,
                            int[] originalActiveWorks, int[] originalActiveGroups,
                            NativeSolarWorkClock.SharedRandom sharedRandom,
                            Settings sourceSettings, Inputs sourceInputs) {
        // Both factories transfer their instance arrays and private Work list here.
        this.works = works;
        this.groups = List.copyOf(groups);
        if (originalWorkState.length != works.size() || originalGroupState.length != groups.size()
                || originalGroupDelay.length != groups.size() || originalDisabledGroups.length != groups.size())
            throw new IllegalArgumentException("Complete source owner state arrays required");
        workState = originalWorkState;
        groupState = originalGroupState;
        selectedGroupDelay = originalGroupDelay;
        disabledGroups = originalDisabledGroups;
        for (var state : workState) Objects.requireNonNull(state);
        for (var state : groupState) Objects.requireNonNull(state);
        for (int index : originalActiveWorks) {
            if (index < 0 || index >= works.size())
                throw new IllegalArgumentException("Active work index is outside the source owner");
        }
        for (int index : originalActiveGroups) {
            if (index < 0 || index >= groups.size())
                throw new IllegalArgumentException("Active group index is outside the source owner");
        }
        activeWorks = new NativeSolarActiveNodes(works.size(), originalWorkCursor, originalActiveWorks);
        activeGroups = new NativeSolarActiveNodes(groups.size(), originalGroupCursor, originalActiveGroups);
        random = Objects.requireNonNull(sharedRandom);
        settings = Objects.requireNonNull(sourceSettings);
        inputs = Objects.requireNonNull(sourceInputs);
    }

    @Override public NativeSolarSourceGroup.Started start(NativeSolarSourceGroup.Child child, float elapsed) {
        return child.work() ? startWork(child.sourceIndex(), elapsed)
                : startGroup(child.sourceIndex(), true, elapsed);
    }

    /** Actual310/314 membership counts used by10ECC40, independent of clocks. */
    int activeGroupCount() { return activeGroups.count(); }
    int activeWorkCount() { return activeWorks.count(); }

    /** Read the real per-node clock state; no active-list count is reused as a child lifetime. */
    boolean isActive(NativeSolarSourceGroup.Child child) {
        int index=child.sourceIndex(),size=child.work()?workState.length:groupState.length;
        if(index<0||index>=size)throw new IllegalArgumentException("Node outside this source owner");
        return child.work()?workState[index].clockState!=0:groupState[index].clockState!=0;
    }
    /**10EDCB0 dispatches to10EEAC0 or force-finishes a non-idle group. */
    void forceStop(NativeSolarSourceGroup.Child child) {
        int index = child.sourceIndex();
        if (child.work()) {
            var state = workState[index];
            if (state.clockState == 0) return;
            var stop = works.get(index).callbacks();
            if (state.clockState == 1 && stop.hasStop18()) stop.stop18(index, state);
            removeWork(index); //10EEAC0 does not notify its parent.
        } else if (groupState[index].clockState != 0) finishGroup(index, true);
    }

    /**10EDDD0 clears all eight source318 bitset words before10ED6C0. */
    void clearOriginalDisabledGroups() { java.util.Arrays.fill(disabledGroups, false); }

    /**10EAD60: source delay consumes elapsed before the running work starts. */
    private NativeSolarSourceGroup.Started startWork(int index, float elapsed) {
        Work work = works.get(index);
        var state = workState[index];
        float delayConsumed = 0.0f;
        if (NativeSolarWorkClock.hasDelay(work.source())) {
            var delay = NativeSolarWorkClock.selectDelay(work.source(), random, elapsed);
            state.delayed(delay);
            delayConsumed = delay.consumedSeconds();
            if (delay.pending()) {
                activeWorks.insert(index);
                return new NativeSolarSourceGroup.Started(true, delayConsumed);
            }
        }
        var started = startRunningWork(index, elapsed - delayConsumed);
        return new NativeSolarSourceGroup.Started(true, delayConsumed + started.consumedSeconds());
    }

    private record DurationSlot(Callbacks callbacks,int index,NativeSolarWorkClock.State state)
            implements NativeSolarWorkClock.DurationOverride {
        static final DurationSlot UNMODIFIED=new DurationSlot(null,0,null);
        public float apply(float selected){return callbacks==null?selected:callbacks.duration00(index,state,selected);}
    }
    private NativeSolarWorkClock.Start startRunningWork(int index, float elapsed) {
        Work work = works.get(index);
        var state = workState[index];
        var cb = work.callbacks();
        var started = NativeSolarWorkClock.start(work.source(), random, elapsed,
                state.selectedDuration,cb.hasDuration00()?new DurationSlot(cb,index,state):DurationSlot.UNMODIFIED);
        state.started(started);
        activeWorks.insert(index);
        if (cb.hasStart08()) cb.start08(index, state, elapsed);
        if (cb.hasVisibility48()) cb.visibility48(index, state, !inputs.actor644930());
        return started;
    }

    /**10E8A30. Uses the actual source catch-up setting; no invented loop cap. */
    private NativeSolarSourceGroup.Started startGroup(int index, boolean reset, float elapsed) {
        var group = groups.get(index);
        var source = group.source();
        var state = groupState[index];
        float consumed = 0.0f;
        if (!disabledGroups[index]) {
            if (reset) { state.iterations = 0; state.completedChildren = 0; }
            state.childrenActive = !settings.originalTrackChildren285DE74();
            state.finishRequested = false;
            int catchUps = 0;
            while (true) {
                float previous = consumed;
                float remainingElapsed = elapsed - consumed;
                float delayConsumed = 0.0f;
                if (NativeSolarWorkClock.hasDelay(group.delayDefinition())) {
                    var delay = NativeSolarWorkClock.selectDelay(group.delayDefinition(), random, remainingElapsed);
                    selectedGroupDelay[index] = delay.selectedSeconds();
                    state.remainingTicks = delay.remainingTicks();
                    delayConsumed = delay.consumedSeconds();
                    if (delay.pending()) {
                        state.clockState = 2;
                        activeGroups.insert(index);
                        return new NativeSolarSourceGroup.Started(true, (0.0f + delayConsumed) + previous);
                    }
                }
                var started = startIteration(index, remainingElapsed - delayConsumed);
                if (started.active())
                    return new NativeSolarSourceGroup.Started(true,
                            (started.consumedSeconds() + delayConsumed) + previous);
                consumed += started.consumedSeconds() + delayConsumed;
                if (!(elapsed > consumed)) break;
                if (!source.repeatForever()) {
                    if (state.iterations + 1 >= source.repeatCount()) break;
                    state.iterations = (state.iterations + 1) & 255;
                }
                if (catchUps >= settings.originalCatchUpLimit285DE60()) break;
                stopChildren(source.children());
                catchUps++;
            }
        }
        if (reset && elapsed == 0.0f) disabledGroups[index] = true;
        finishGroup(index, true);
        return new NativeSolarSourceGroup.Started(false, consumed);
    }

    private NativeSolarSourceGroup.Started startIteration(int index, float elapsed) {
        var source = groups.get(index).source();
        //10E8EFA inserts even for an empty group or a failed start predicate.
        activeGroups.insert(index);
        return NativeSolarSourceGroup.startIteration(source, groupState[index], random, elapsed,
                settings.originalTrackChildren285DE74(), predicates(index), this);
    }

    /**10EA430: work pass before group pass, preserving mutable sorted cursors. */
    void advance(long sourceDeltaTicks) { advanceOriginal10Ea430(sourceDeltaTicks); }
    /**Source return records entering either active list, even when the pass removes its last item. */
    boolean advanceOriginal10Ea430(long sourceDeltaTicks) {
        boolean enteredActiveList=activeWorks.count()>0;
        activeWorks.beginFrame();
        while (activeWorks.hasCurrent()) {
            int index = activeWorks.current();
            var work = works.get(index);
            var state = workState[index];
            var tick = work.callbacks();
            // Execute before clock consumption, as advanceClock's source tick
            // contract requires, without allocating a closure for every live Work.
            if(state.clockState==1&&tick.hasTick30())
                tick.tick30(index,state,NativeSolarWorkClock.ticksToSeconds(sourceDeltaTicks));
            var action = NativeSolarWorkClock.advanceClock(state, sourceDeltaTicks,null);
            if (action == NativeSolarWorkClock.ClockAction.START_DELAYED) startRunningWork(index, 0.0f);
            else if (action == NativeSolarWorkClock.ClockAction.FINISH) {
                var end = work.callbacks();
                if (end.hasEnd10()) end.end10(index, state);
                removeWork(index);
                notifyParent(work.parentPacked(), (work.source().flags() & 1) != 0, false, false);
            }
            activeWorks.advanceAfter(index);
        }
        enteredActiveList|=activeGroups.count()>0;
        activeGroups.beginFrame();
        while (activeGroups.hasCurrent()) {
            int index = activeGroups.current();
            updateGroup(index, sourceDeltaTicks);
            activeGroups.advanceAfter(index);
        }
        return enteredActiveList;
    }

    private void updateGroup(int index, long delta) {
        var source = groups.get(index).source();
        var state = groupState[index];
        NativeSolarSourceGroup.updateChildren(source, state, predicates(index), this);
        var action = NativeSolarSourceGroup.advanceClock(state, delta);
        switch (action) {
            case START_DELAYED -> startIteration(index, 0.0f);
            case FINISH -> finishGroup(index, false);
            case FINISH_FROM_PREDICATE -> {
                int parent = groups.get(index).parentPacked();
                boolean force = (parent & 255) == 255;
                if (!force) {
                    var parentSource = groups.get(parent >>> 16).source();
                    force = parentSource.repeatCount() > 0 || parentSource.repeatForever();
                }
                finishGroup(index, force);
            }
            default -> { }
        }
    }

    /**10EA040 removes the parent before recursively stopping its children. */
    private void finishGroup(int index, boolean force) {
        var group = groups.get(index);
        var source = group.source();
        var state = groupState[index];
        activeGroups.remove(index);
        state.remainingTicks = 0;
        state.clockState = 0;
        stopChildren(source.children());
        state.completedChildren = 0;
        state.childrenActive = false;
        state.finishRequested = false;
        if (source.kind() == 6) state.channelLatched = false;
        else state.cursorOrCount = 0;
        if (!force && (source.repeatForever() || state.iterations + 1 < source.repeatCount())) {
            if (!source.repeatForever()) state.iterations = (state.iterations + 1) & 255;
            startGroup(index, false, 0.0f);
            return;
        }
        boolean disabled = disabledGroups[index];
        notifyParent(group.parentPacked(), (source.flags() & 1) != 0, disabled, !force && !disabled);
    }

    private void stopChildren(List<NativeSolarSourceGroup.Child> children) {
        for (var child : children) forceStop(child);
    }

    private void removeWork(int index) {
        activeWorks.remove(index);
        workState[index].remainingTicks = 0;
        workState[index].clockState = 0;
    }

    private void notifyParent(int packed, boolean nonblocking, boolean disabled, boolean immediate) {
        if ((packed & 255) == 255) { inputs.rootCompleted(); return; }
        int parent = packed >>> 16;
        if (!nonblocking && !disabled)
            groupState[parent].completedChildren = (groupState[parent].completedChildren + 1) & 255;
        if (immediate) updateGroup(parent, 0L);
    }

    private NativeSolarSourceGroup.SourcePredicates predicates(int index) {
        var source = groups.get(index).source();
        return new NativeSolarSourceGroup.SourcePredicates() {
            @Override public boolean startPasses() {
                return inputs.startPredicatePasses(index, source.startPredicate());
            }
            @Override public boolean finishPasses() {
                return inputs.finishPredicatePasses(index, source.finishPredicate());
            }
            @Override public boolean channelInRange() {
                return inputs.channelInRange(index, source.channelGate());
            }
        };
    }
}
