package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import com.atlanticpho.destiny2mod.network.NativeThundercrashPhasePacket;
import java.util.*;
import net.minecraft.world.phys.Vec3;

/** Multiple accepted events before a render must not collapse into a snapshot. */
public final class ThundercrashPhasesChecks {
    private static int checks;
    private static final UUID ID=UUID.fromString("afba0689-ec3d-459d-af6a-40f826e98462");
    private static NativeThundercrashPhasePacket packet(int phase,long event,int root,int body,long start,long published){
        return new NativeThundercrashPhasePacket(12,ID,GuardianActionIdentity.of(17,1),GuardianActionIdentity.of(17,phase==2?3:phase+1),event,
            phase,root,body,100,start,published,Vec3.ZERO,new Vec3(2,3,4),new Vec3(0,0,1));
    }
    private static final class Owner implements NativeThundercrashPhases.Owner {
        final List<String> calls=new ArrayList<>();
        public void state(NativeThundercrashPhasePacket p){calls.add("state:"+p.eventSequence());}
        public void begin(int sequence,NativeThundercrashPhasePacket p,boolean restore){calls.add("begin:"+Integer.toHexString(sequence)+":"+restore);}
        public void endHead(String why){calls.add("head:"+why);}
        public void contact(NativeThundercrashPhasePacket p){calls.add("hit:"+p.eventSequence());}
        public void endPaidOwner(){calls.add("END");}
        public void stop(){calls.add("STOP");}
    }
    private static void check(boolean yes,String why){checks++;if(!yes)throw new AssertionError(why);}
    public static void main(String[] args){
        // Current native gate20A620 rejects states0/2/6; accepts1 exactly once.
        // Packet publication must not replace Work19 execution or reset700.
        var input=new NativeThundercrashPhases(packet(0,1,113,113,100,100));
        input.drain(new Owner());input.accept(packet(1,2,113,18,116,116));input.drain(new Owner());
        check(input.sourceAbilityState()==1,"MC flight packet fabricated native activation");
        check(input.sourceStateSeconds(.75)==.75f,"Startup source clock changed");
        check(input.activateSelectedAbility(.7833333333333333),"Bound Work19 activation rejected");
        check(input.sourceAbilityState()==2&&Math.abs(input.sourceStateSeconds(.8)-1f/60)<1e-6,"Native activation did not reset state clock");
        check(!input.activateSelectedAbility(1.2)&&Math.abs(input.sourceStateSeconds(1.2)-.41666667f)<1e-6,"Repeated Work19 reset paid state clock");
        input.accept(packet(2,3,113,120,130,130));input.drain(new Owner());
        check(input.sourceAbilityState()==2,"Contact replaced ability activation state with phase enum");
        input.accept(packet(3,4,113,120,147,147));input.drain(new Owner());
        check(input.sourceAbilityState()==0&&!input.activateSelectedAbility(3),"END admitted a stale activation");
        for(int root:new int[]{113,117})for(int hit:new int[]{120,118}){
            var start=packet(0,1,root,root,100,100);var phases=new NativeThundercrashPhases(start);
            check(phases.accept(packet(1,2,root,18,116,116)),"Flight accepted");
            check(phases.accept(packet(2,3,root,hit,130,130)),"Contact accepted");
            check(phases.accept(packet(2,4,root,hit,130,136)),"First real damage pulse accepted");
            check(phases.accept(packet(2,5,root,hit,130,142)),"Second real damage pulse accepted");
            check(!phases.accept(packet(2,4,root,hit,130,136)),"Duplicate/reordered packet must not replay hits");
            check(phases.accept(packet(3,6,root,hit,147,147)),"Natural END accepted after all contacts");
            check(!phases.accept(packet(2,7,root,hit,130,148)),"No resurrection after terminal fact");
            var owner=new Owner();phases.drain(owner);
            check(owner.calls.equals(List.of("state:1","begin:"+(root==113?"80c3deb0":"80c3deb1")+":false",
                "state:2","state:3","head:actual_contact_replaces_flight_request","begin:"+(hit==120?"80c3dec7":"80c3dec8")+":false",
                "hit:3","state:4","hit:4","state:5","hit:5","state:6","head:actual_natural_END","END")),"Exact source branch/order: "+owner.calls);
            check(phases.pendingCount()==0&&phases.consumedSequence()==6,"Events consumed exactly once");
            int count=owner.calls.size();phases.drain(owner);check(owner.calls.size()==count,"No replay on another render");
        }
        var tracking=new NativeThundercrashPhases(packet(2,3,117,118,130,140).published(145));
        tracking.restoreContactActivation(.7833333333333333);
        check(tracking.sourceAbilityState()==2&&Math.abs(tracking.sourceStateSeconds(2.25)-1.4666667f)<1e-6,"CONTACT tracker lost native activation origin");
        check(!tracking.activateSelectedAbility(2.25),"CONTACT tracker replayed Work19");
        var restored=new Owner();tracking.drain(restored);
        tracking.restoreContactActivation(99);
        check(Math.abs(tracking.sourceStateSeconds(2.5)-1.7166667f)<1e-6,"Restored clock reset after observation began");
        check(restored.calls.equals(List.of("state:3","begin:80c3dec8:true","hit:3")),"Tracking restores the current contact branch, without startup/flight replay");
        var reload=new NativeThundercrashPhases(packet(0,1,113,113,100,100),true);
        reload.restoreContactActivation(.7833333333333333);
        check(reload.sourceStateSeconds(.5)==.5f&&reload.sourceAbilityState()==1,"START restore invented early activation");
        var reloadOwner=new Owner();reload.drain(reloadOwner);
        check(reloadOwner.calls.equals(List.of("state:1","begin:80c3deb0:true")),"Resource reload restores against the retained receipt clock, without fabricating a server publication");
        var stopped=new NativeThundercrashPhases(packet(0,1,113,113,100,100));
        stopped.accept(packet(4,2,113,113,104,104));var stopOwner=new Owner();stopped.drain(stopOwner);
        check(stopOwner.calls.getLast().equals("STOP")&&!stopOwner.calls.contains("END"),"Hard STOP never becomes natural tail completion");
        var discarded=new NativeThundercrashPhases(packet(0,1,113,113,100,100));discarded.discard();var abandoned=new Owner();discarded.drain(abandoned);
        check(abandoned.calls.isEmpty(),"World/owner retirement must not replay pending source requests");
        check(discarded.sourceAbilityState()==0&&!discarded.activateSelectedAbility(1),"Discarded owner accepted Work19");
        System.out.println("PASS ThundercrashPhasesChecks "+checks+"; no client/visual acceptance");
    }
}
