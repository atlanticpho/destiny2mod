package com.atlanticpho.destiny2mod.client.render;
import java.util.ArrayList;
import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import java.util.List;
/** Prepared dispatch retains source-null slots and binds independent live owners. */
public final class NativeSequenceCallbackProgramChecks {
    public static void main(String[] args) {
        var program=new NativeSolarSequenceOwner.CallbackProgram<List<String>>(
            (o,i,s,v)->v+1,(o,i,s,v)->o.add("start:"+i+":"+v),
            (o,i,s)->o.add("end:"+i),(o,i,s)->o.add("stop:"+i),
            (o,i,s,v)->o.add("tick:"+v),(o,i,s,v)->o.add("hidden:"+v));
        var first=new ArrayList<String>();var second=new ArrayList<String>();
        var a=program.bind(first);var b=program.bind(second);
        a.start08(3,null,.25f);b.start08(4,null,.5f);
        a.tick30(3,null,.125f);a.visibility48(3,null,true);
        b.end10(4,null);a.stop18(3,null);
        if(a.duration00(3,null,2f)!=3f
            ||!first.equals(List.of("start:3:0.25","tick:0.125","hidden:true","stop:3"))
            ||!second.equals(List.of("start:4:0.5","end:4")))throw new AssertionError("Owner/dispatch order changed");
        var empty=new NativeSolarSequenceOwner.CallbackProgram<Object>(null,null,null,null,null,null).bind(new Object());
        if(empty.hasDuration00()||empty.hasStart08()||empty.hasEnd10()||empty.hasStop18()||empty.hasTick30()||empty.hasVisibility48())
            throw new AssertionError("Source-null registry slots changed");
        // Delayed real-pose publication, changing visibility, normal end,
        // cancellation before publication, and restart must keep their ordering.
        var events=new ArrayList<String>();boolean[] available={false};
        var source=new NativeSolarSequenceOwner.Callbacks(null,
            (i,c,t)->events.add("start:"+t),(i,c)->events.add("end"),(i,c)->events.add("stop"),
            (i,c,t)->events.add("tick"),(i,c,h)->events.add("hidden:"+h));
        var deferred=NativeSolarSequenceOwner.awaitPose(source,selector->{
            if(selector!=7)throw new AssertionError("Source route changed");return available[0];},7);
        var clock=new NativeSolarWorkClock.State(1f);
        clock.remainingTicks=NativeSolarGrenadePhaseClock.toSourceTicks(.75f);
        deferred.start08(1,clock,0f);deferred.visibility48(1,clock,true);deferred.tick30(1,clock,.01f);
        if(!events.isEmpty())throw new AssertionError("Missing real pose started work");
        available[0]=true;deferred.tick30(1,clock,.01f);
        if(!events.equals(List.of("start:0.25","hidden:true","tick")))throw new AssertionError(events);
        available[0]=false;deferred.tick30(1,clock,.01f);deferred.end10(1,clock);deferred.end10(1,clock);
        if(!events.equals(List.of("start:0.25","hidden:true","tick","end")))throw new AssertionError(events);
        deferred.start08(1,clock,0f);deferred.stop18(1,clock);available[0]=true;deferred.tick30(1,clock,.01f);
        if(events.size()!=4)throw new AssertionError("Stopped unpublished work restarted");
        deferred.start08(1,clock,0f);deferred.visibility48(1,clock,false);deferred.stop18(1,clock);
        if(!events.subList(4,events.size()).equals(List.of("start:0.0","hidden:true","hidden:false","stop")))throw new AssertionError(events);
        events.clear();available[0]=false;deferred.start08(1,clock,.125f);
        if(!deferred.modelPosePublished()||!events.isEmpty())throw new AssertionError("An unrelated joint used an undrawn attachment");
        available[0]=true;
        if(deferred.modelPosePublished()||deferred.modelPosePublished()||!events.equals(List.of("start:0.125","hidden:false")))
            throw new AssertionError("Immediate particle burst must start once on the matching model draw, before its next tick: "+events);
        deferred.end10(1,clock);
        if(deferred.modelPosePublished()||events.size()!=3)throw new AssertionError("A finished Work kept the drawn-pose request");
        events.clear();
        long[] modelCast={7};
        var older=NativeSolarSequenceOwner.awaitPose(source,i->modelCast[0]==8,1);
        var newer=NativeSolarSequenceOwner.awaitPose(source,i->modelCast[0]==9,1);
        older.start08(1,clock,.25f);newer.start08(1,clock,.5f);
        older.end10(1,clock);modelCast[0]=8;
        if(older.modelPosePublished()||!newer.modelPosePublished()||!events.isEmpty())
            throw new AssertionError("An expired dodge replayed into a different paid action");
        modelCast[0]=9;
        if(newer.modelPosePublished()||newer.modelPosePublished()||!events.equals(List.of("start:0.5","hidden:true")))
            throw new AssertionError("The new dodge must start exactly once on its own submission: "+events);
        if(deferred.hasDuration00())throw new AssertionError("Absent original duration slot invented");
        System.out.println("PASS direct/shared callbacks and real-pose lifetime: dispatch, separate owners, duration, visibility, null source slots");
    }
}
