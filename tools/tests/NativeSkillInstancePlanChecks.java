package com.atlanticpho.destiny2mod.client.render;
import java.util.*;
public final class NativeSkillInstancePlanChecks {
    private record Host(long paid) {}
    private static final class Unit {final Host owner;int clock;Unit(Host owner){this.owner=owner;}}
    public static void main(String[] args){
        int[] calls=new int[2];
        var audio=new NativeSkillInstancePlan.Component<Host,Unit>(Set.of(6,30),h->{calls[0]++;return new Unit(h);});
        var contact=new NativeSkillInstancePlan.Component<Host,Unit>(Set.of(29),h->{calls[1]++;return new Unit(h);});
        List<NativeSkillInstancePlan.Component<Host,?>> registry=List.of(audio,contact);
        var surfacePlan=new NativeSkillInstancePlan<Host>(Set.of(4,30),registry);
        check(calls[0]==0&&calls[1]==0,"preparation must not manufacture an episode");
        var first=new Host(41);var second=new Host(42);
        var a=surfacePlan.bind(first);var b=surfacePlan.bind(second);
        check(calls[0]==2&&calls[1]==0,"one required consumer per actual episode; no unused contact consumer");
        check(a.get(audio).owner==first&&b.get(audio).owner==second,"actual owner identities retained");
        check(a.get(contact)==null&&b.get(contact)==null,"absent source component stays absent");
        a.get(audio).clock=17;check(b.get(audio).clock==0,"mutable clock cannot leak across episodes");
        var particlePlan=new NativeSkillInstancePlan<Host>(Set.of(4),registry);
        var particles=particlePlan.bind(first);
        check(particles.get(audio)==null&&particles.get(contact)==null&&calls[0]==2&&calls[1]==0,"particle-only source registers no unrelated consumers");
        var related=new NativeSkillInstancePlan<Host>(Set.of(6,30),registry).bind(first);
        check(calls[0]==3&&related.get(audio).owner==first,"multiple source dependencies select the same component once");
        System.out.println("PASS 7 instance-plan checks: no preparation side effects, actual owner and mutable-state isolation, source dependency selection, no duplicate components");
    }
    private static void check(boolean value,String reason){if(!value)throw new AssertionError(reason);}
}
