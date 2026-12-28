package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;

/** Thermite presentation timing from its actual sequence declarations.
 * MC supplies terrain, combat, sound and creation callbacks explicitly. This
 * does not reproduce native actor pools or claim those host callbacks have
 * native semantics. Constructing this timeline never draws an effect. */
public final class NativeThermiteSourceTimeline {
    // Only preparation may share immutable subtrees. Callback consumers
    // still receive private trees and cannot mutate a sibling or another cast.
    private record SourceRow(JsonObject data) {}
    record Work(int index,int kind,List<Integer> particles,int offset,SourceRow snapshot) {
        Work {particles=List.copyOf(particles);}
        Work(int index,int kind,List<Integer> particles,JsonObject source){
            this(index,kind,particles,source.has("offset")?source.get("offset").getAsInt():0,new SourceRow(source.deepCopy()));
        }
        public JsonObject source(){return snapshot.data.deepCopy();}
    }
    interface Host {
        float scalar(int actualKey);
        /** A complete nonrange source record is dispatched only to its actual
         * owner/context reader. Existing range-only skills never call this. */
        default boolean sourcePredicate(int originalGroup,NativeSolarSourceGroup.Predicate source,boolean finish) {
            throw new IllegalArgumentException("Actual nonrange source predicate provider required");
        }
        float selectDuration(Work work,float authoredDuration);
        void start(Work work,NativeSolarWorkClock.State clock,float elapsedSeconds);
        void end(Work work,NativeSolarWorkClock.State clock);
        void stop(Work work,NativeSolarWorkClock.State clock);
        void update(Work work,NativeSolarWorkClock.State clock,float deltaSeconds);
        void visibility(Work work,NativeSolarWorkClock.State clock,boolean hidden);
        void completed();
    }
    private final NativeSolarSequenceOwner owner;
    private final NativeSolarSourceGroup.Child root;
    private final int workCount,groupCount;
    private boolean started;

    NativeThermiteSourceTimeline(JsonObject data,int mcSeed,Host host) {
        this(new Plan(data),mcSeed,host);
    }
    public static Plan maulPlan(JsonObject data) {
        return new Plan(data,false);
    }
    static Plan thermitePlan(JsonObject data) {
        return new Plan(data,false);
    }
    private record WorkPlan(Work work,NativeSolarWorkClock.SourceDefinition clock,int parent,ByteBuffer initial) {}
    /** Resource-generation data. Initial bytes are accessed by absolute offset.
     * Only clocks, callbacks, random streams and active state belong to the actor. */
    private record Binding(Plan plan,Host host) {}
    public static final class Plan {
        private static final NativeSolarSequenceOwner.CallbackProgram<Binding> CALLBACKS=new NativeSolarSequenceOwner.CallbackProgram<>(
            (b,i,s,d)->b.host.selectDuration(b.plan.works.get(i).work(),d),
            (b,i,s,t)->b.host.start(b.plan.works.get(i).work(),s,t),
            (b,i,s)->b.host.end(b.plan.works.get(i).work(),s),
            (b,i,s)->b.host.stop(b.plan.works.get(i).work(),s),
            (b,i,s,d)->b.host.update(b.plan.works.get(i).work(),s,d),
            (b,i,s,h)->b.host.visibility(b.plan.works.get(i).work(),s,h));
        private final List<WorkPlan> works;
        private final java.util.Set<Integer> workKinds;
        java.util.Set<Integer> workKinds(){return workKinds;}
        /** Prepare an invariant activation timestamp only for an unconditional
         * root path. Conditional/random schedules need their actual owner history. */
        double fixedWorkStartSeconds(int index,double stepSeconds){
            var work=works.get(index);var clock=work.clock();
            if(clock.flags()!=0||clock.delayMinimum()!=clock.delayMaximum())
                throw new IllegalArgumentException("Work start depends on instance state");
            var child=new NativeSolarSourceGroup.Child(true,index,true);
            int parent=work.parent();
            while(!child.equals(root)){
                var group=groups.get(parent>>>16);var definition=group.source();
                var delay=group.delayDefinition();
                if((parent&255)!=0||definition.flags()!=0||definition.repeatCount()!=0||definition.repeatForever()
                        ||definition.startPredicate()!=null||definition.finishPredicate()!=null||definition.channelGate()!=null
                        ||delay.delayMinimum()!=0||delay.delayMaximum()!=0
                        ||definition.durationMinimum()!=0||definition.durationMaximum()!=0
                        ||!definition.children().contains(child)
                        ||(definition.kind()!=1&&!(definition.kind()==0&&definition.children().getFirst().equals(child))))
                    throw new IllegalArgumentException("Work start has a conditional or preceding owner");
                child=new NativeSolarSourceGroup.Child(false,parent>>>16,true);parent=group.parentPacked();
            }
            var selected=NativeSolarWorkClock.selectDelay(clock,new NativeSolarWorkClock.SharedRandom(0),0);
            if(!selected.pending())return 0;
            var state=new NativeSolarWorkClock.State(0);state.delayed(selected);
            long ticks=com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks((float)stepSeconds);
            double seconds=0;
            do {seconds+=stepSeconds;} while(NativeSolarWorkClock.advanceClock(state,ticks,null)!=NativeSolarWorkClock.ClockAction.START_DELAYED);
            return seconds;
        }
        private final List<NativeSolarSequenceOwner.Group> groups;
        private final ByteBuffer[] initialGroups;
        private final int[] keys,gates,activeWorks,activeGroups;
        int boundKey(int index){return keys[index];}
        private final int workCursor,groupCursor;
        private final float[] delays;
        private final boolean[] disabled;
        private final NativeSolarSourceGroup.Child root;
        Plan(JsonObject data){
            this(data,true);
        }
        // Phase callbacks consume indices, clocks, particles and the original offset.
        // Only legacy callbacks that read arbitrary JSON need a declaration snapshot.
        Plan(JsonObject data,boolean callbackJson){this(data,callbackJson,null,null);}
        Plan(JsonObject data,boolean callbackJson,java.util.Set<Integer> activeWorkRows,java.util.Set<Integer> activeGroupRows){
            var workRows=data.getAsJsonArray("works");
            var workPlans=new ArrayList<WorkPlan>(workRows.size());
            var kinds=new java.util.HashSet<Integer>();
            for(var value:workRows){
                var row=value.getAsJsonObject();int index=row.get("index").getAsInt();
                var clock=new NativeSolarWorkClock.SourceDefinition(row.get("kind").getAsInt(),hex(row.get("flags").getAsString()),
                    f(row,"configured_delay_range",0),f(row,"configured_delay_range",1),
                    f(row,"configured_duration_range",0),f(row,"configured_duration_range",1));
                kinds.add(clock.kind());
                var tags=row.getAsJsonArray("particles");
                List<Integer> particles=List.of();
                if(tags!=null&&!tags.isEmpty()){
                    particles=new ArrayList<>(tags.size());
                    for(var particle:tags)particles.add(hex(particle.getAsString()));
                }
                // Projected branches retain the authored Work number for their owning callback.
                int sourceIndex=row.has("source_index")?row.get("source_index").getAsInt():index;
                workPlans.add(new WorkPlan(new Work(sourceIndex,clock.kind(),particles,
                        row.has("offset")?row.get("offset").getAsInt():0,
                    callbackJson?new SourceRow(row):null),clock,row.get("parent_packed").getAsInt(),runtime(row,20)));
            }
            works=workPlans;
            workKinds=java.util.Set.copyOf(kinds);
            var rows=data.getAsJsonArray("groups");
            var groups=new ArrayList<NativeSolarSequenceOwner.Group>(rows.size());
            initialGroups=new ByteBuffer[rows.size()];gates=new int[rows.size()];delays=new float[rows.size()];disabled=new boolean[rows.size()];
            var words=ints(data.getAsJsonArray("disabled_words"));
            if(words.length!=8)throw new IllegalArgumentException("Original disabled bitset requires eight words");
            for(var value:rows){
                var row=value.getAsJsonObject();int index=row.get("index").getAsInt();
                int kind=row.get("kind").getAsInt(),flags=row.get("flags").getAsInt();
                var children=new ArrayList<NativeSolarSourceGroup.Child>(row.getAsJsonArray("children").size());
                for(var child:row.getAsJsonArray("children")) {
                    int packed=child.getAsInt();boolean work=(packed&255)!=0;int ordinal=packed>>>16;
                    if(activeWorkRows!=null&&!(work?activeWorkRows:activeGroupRows).contains(ordinal))continue;
                    var childRows=work?workRows:rows;
                    if(ordinal>=childRows.size())throw new IllegalArgumentException("Original group child leaves source");
                    var item=childRows.get(ordinal).getAsJsonObject();
                    int childFlags=work?hex(item.get("flags").getAsString()):item.get("flags").getAsInt();
                    children.add(new NativeSolarSourceGroup.Child(work,ordinal,(childFlags&1)==0));
                }
                var gate=row.has("channel_gate")&&!row.get("channel_gate").isJsonNull()?row.getAsJsonObject("channel_gate"):null;
                List<Float> weights=List.of();
                if(row.has("choice_weights")){
                    var sourceWeights=row.getAsJsonArray("choice_weights");
                    weights=new ArrayList<>(sourceWeights.size());
                    for(var val:sourceWeights)weights.add(val.getAsFloat());
                }
                var definition=new NativeSolarSourceGroup.Definition(kind,flags,f(row,"duration_range",0),f(row,"duration_range",1),
                    row.get("repeat_count").getAsInt(),row.get("repeat_forever").getAsBoolean(),
                    predicate(row,"start_predicate"),predicate(row,"finish_predicate"),
                    gate==null?null:new NativeSolarSourceGroup.Range(gate.get("minimum").getAsFloat(),gate.get("maximum_exclusive").getAsFloat()),
                    gate!=null&&gate.get("restart").getAsBoolean(),children,weights);
                var clock=new NativeSolarWorkClock.SourceDefinition(kind,flags,f(row,"delay_range",0),f(row,"delay_range",1),
                    f(row,"duration_range",0),f(row,"duration_range",1));
                groups.add(new NativeSolarSequenceOwner.Group(definition,row.get("parent_packed").getAsInt(),clock));
                var raw=runtime(row,40);
                initialGroups[index]=raw;delays[index]=raw.getFloat(0);
                disabled[index]=(words[index>>>5]&(1<<(index&31)))!=0;
                if(gate!=null)gates[index]=gate.get("channel").getAsInt();
            }
            this.groups=groups;
            var bound=data.getAsJsonArray("bound_keys");keys=new int[bound.size()];
            for(int i=0;i<keys.length;i++)keys[i]=hex(bound.get(i).getAsString());
            workCursor=data.get("work_cursor").getAsInt();groupCursor=data.get("group_cursor").getAsInt();
            activeWorks=ints(data.getAsJsonArray("active_works"));activeGroups=ints(data.getAsJsonArray("active_groups"));
            int packed=data.get("root_packed").getAsInt();
            if(packed==-1)throw new IllegalArgumentException("Thermite phase has no declared root");
            root=new NativeSolarSourceGroup.Child((packed&255)!=0,packed>>>16,true);
        }
    }
    NativeThermiteSourceTimeline(Plan plan,int mcSeed,Host host){
        Objects.requireNonNull(host);
        workCount=plan.works.size();groupCount=plan.groups.size();root=plan.root;
        var works=new ArrayList<NativeSolarSequenceOwner.Work>(workCount);
        var workStates=new NativeSolarWorkClock.State[workCount];
        var dispatch=Plan.CALLBACKS.bind(new Binding(plan,host));
        for(var work:plan.works){
            var clock=work.clock();var raw=work.initial();
            var state=new NativeSolarWorkClock.State(raw.getFloat(4));
            state.selectedDelay=raw.getFloat(0);state.remainingTicks=raw.getLong(8);state.clockState=Byte.toUnsignedInt(raw.get(16));
            workStates[works.size()]=state;
            var callbacks=clock.kind()==0?NativeSolarWork0.callbacks(clock):dispatch;
            works.add(new NativeSolarSequenceOwner.Work(clock,work.parent(),callbacks));
        }
        var groupStates=new NativeSolarSourceGroup.State[groupCount];
        for(int index=0;index<groupCount;index++){
            var raw=plan.initialGroups[index];
            var state=new NativeSolarSourceGroup.State(raw.getFloat(4),true);
            state.remainingTicks=raw.getLong(8);state.clockState=Byte.toUnsignedInt(raw.get(16));
            state.iterations=Byte.toUnsignedInt(raw.get(24));state.completedChildren=Byte.toUnsignedInt(raw.get(25));
            state.childrenActive=raw.get(26)!=0;state.finishRequested=raw.get(27)!=0;
            state.cursorOrCount=raw.getInt(32);state.channelLatched=raw.get(32)!=0;
            groupStates[index]=state;
        }
        var inputs=new NativeSolarSequenceOwner.Inputs() {
            private float scalar(int index) {
                if(index<0||index>=plan.keys.length)throw new IllegalArgumentException("Missing actual Thermite bound channel");
                return host.scalar(plan.keys[index]);
            }
            private boolean passes(int originalGroup,NativeSolarSourceGroup.Predicate p,boolean finish) {
                if(p.kind()!=0)return host.sourcePredicate(originalGroup,p,finish);
                return p.range().contains(scalar(p.boundIndex()));
            }
            @Override public boolean startPredicatePasses(int group,NativeSolarSourceGroup.Predicate p){return passes(group,p,false);}
            @Override public boolean finishPredicatePasses(int group,NativeSolarSourceGroup.Predicate p){return passes(group,p,true);}
            @Override public boolean channelInRange(int group,NativeSolarSourceGroup.Range range) {
                return range.contains(scalar(plan.gates[group]));
            }
            //Registry644930 is a suppression flag test (bits10/7/2), not
            //"is visible". An ordinary MC owner has those flags clear;
            //the registry supplies inverse=true to Work4/33 visibility48.
            @Override public boolean actor644930(){return false;}
            @Override public void rootCompleted(){host.completed();}
        };
        owner=new NativeSolarSequenceOwner(works,plan.groups,workStates,groupStates,plan.delays.clone(),plan.disabled.clone(),
            plan.workCursor,plan.groupCursor,plan.activeWorks,plan.activeGroups,
            new NativeSolarWorkClock.SharedRandom(mcSeed),new NativeSolarSequenceOwner.Settings(100,true),inputs);
    }
    void start(float actualAgeSeconds) {
        if(started)throw new IllegalStateException("An actual Thermite phase cannot be replayed twice");
        started=true;owner.clearOriginalDisabledGroups();owner.start(root,actualAgeSeconds);
    }
    void advance(long originalDeltaTicks){if(!started)throw new IllegalStateException("Phase has not started");owner.advance(originalDeltaTicks);}
    void stop(){if(started)owner.forceStop(root);}
    /** MC scope retirement also stops nonblocking Works that can outlive
     * their completed root group. Original root completion is not their clock. */
    void stopAll(){if(!started)return;owner.forceStop(root);for(int i=0;i<workCount;i++)owner.forceStop(new NativeSolarSourceGroup.Child(true,i,true));}
    /** Explicit owner shutdown may stop a declared subtree while a separate
     * selected ending branch continues. No authored clocks are replaced. */
    void stopSubtree(boolean work,int sourceIndex){var node=subtree(work,sourceIndex);if(started)owner.forceStop(node);}
    boolean subtreeActive(boolean work,int sourceIndex){var node=subtree(work,sourceIndex);return started&&owner.isActive(node);}
    private NativeSolarSourceGroup.Child subtree(boolean work,int sourceIndex){
        if(sourceIndex<0||sourceIndex>=(work?workCount:groupCount))throw new IllegalArgumentException("Subtree outside the loaded source sequence");
        return new NativeSolarSourceGroup.Child(work,sourceIndex,true);
    }
    boolean active(){return owner.activeGroupCount()!=0||owner.activeWorkCount()!=0;}
    private static ByteBuffer runtime(JsonObject row,int bytes) {
        byte[] raw=HexFormat.of().parseHex(row.getAsJsonObject("runtime").get("raw").getAsString());
        if(raw.length!=bytes)throw new IllegalArgumentException("Thermite original runtime template length differs");
        return ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN);
    }
    private static NativeSolarSourceGroup.Predicate predicate(JsonObject row,String name) {
        if(!row.has(name)||row.get(name).isJsonNull())return null;
        var p=row.getAsJsonObject(name);return new NativeSolarSourceGroup.Predicate(p.get("kind").getAsInt(),
            p.get("offset").getAsInt(),HexFormat.of().parseHex(p.get("raw").getAsString()));
    }
    private static int hex(String value){return (int)Long.parseUnsignedLong(value,16);}
    private static float f(JsonObject row,String name,int index){return row.getAsJsonArray(name).get(index).getAsFloat();}
    private static int[] ints(JsonArray rows){int[] result=new int[rows.size()];for(int i=0;i<result.length;i++)result[i]=rows.get(i).getAsInt();return result;}
}
