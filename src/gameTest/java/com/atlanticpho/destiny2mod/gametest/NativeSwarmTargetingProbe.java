package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.NativeSwarmSourceTargeting;
import com.atlanticpho.destiny2mod.ability.NativeSwarmTargeting;
import java.util.*;

/** Pure policy development diagnostic. Does not stand in for the paid cast. */
public final class NativeSwarmTargetingProbe {
    private record Actor(int id){}
    private static final NativeSwarmSourceTargeting.Facts ABSENT=new NativeSwarmSourceTargeting.Facts(){
        public boolean kindMask(int mask){if(mask!=0x1fffffff)throw new AssertionError("unselected category input read");return true;}
        public boolean hasField3c(){return false;}
        public boolean requiredTags(){return false;}
        public boolean ownerReference0(){throw new AssertionError("unselected owner input read");}
    };
    private static final class World implements NativeSwarmTargeting.World<Actor>{
        final List<NativeSwarmTargeting.Candidate<Actor>> candidates=new ArrayList<>();
        final Set<Actor> invalid=new HashSet<>(),blocked=new HashSet<>();
        final List<Float> visited=new ArrayList<>();int calls;
        public boolean validRetainedTarget(Actor a){return !invalid.contains(a);}
        public Iterable<NativeSwarmTargeting.Candidate<Actor>> sphere(float r){check(r==6,"selected spherical radius");calls++;return candidates;}
        public boolean reachable(NativeSwarmTargeting.Candidate<Actor> c){visited.add(c.sampleDistance());return !blocked.contains(c.actor());}
        void add(Actor a,float distance){candidates.add(new NativeSwarmTargeting.Candidate<>(a,distance,ABSENT));}
    }
    private static void check(boolean x,String why){if(!x)throw new AssertionError(why);}
    public static void main(String[] ignored){
        var a=new Actor(1);var b=new Actor(2);var w=new World();var selector=new NativeSwarmTargeting<Actor>();
        w.add(a,4);w.add(b,5);w.blocked.add(a);
        check(selector.step(0,w)==b,"blocked nearest must not hide reachable second candidate");
        check(w.visited.equals(List.of(4f,5f)),"final world checks must follow scoring");
        w.blocked.clear();w.candidates.clear();w.add(a,2);w.add(b,5);
        check(selector.step(33660,w)==b&&w.calls==1,"host first tick must respect native deadline");
        check(selector.step(67251,w)==b&&w.calls==1,"deadline just before boundary");
        check(selector.step(67252,w)==a&&w.calls==2,"valid target must be replaceable at exact deadline");
        w.candidates.clear();
        check(selector.step(134504,w)==a&&selector.decision().equals("retained_after_empty"),"empty query retains valid old target");
        w.invalid.add(a);w.add(b,1);
        check(selector.step(134505,w)==null&&w.calls==3,"dead target clears before next query, no invented immediate refresh");
        check(selector.step(201756,w)==b,"reacquisition after target death at next deadline");
        for(int kind=0;kind<32;kind++)for(int flags=0;flags<8;flags++){
            final int k=kind,v=flags;
            var facts=new NativeSwarmSourceTargeting.Facts(){
                public boolean kindMask(int mask){return ((mask>>>k)&1)!=0;}
                public boolean hasField3c(){return (v&1)!=0;}
                public boolean requiredTags(){return (v&2)!=0;}
                public boolean ownerReference0(){return (v&4)!=0;}
            };
            boolean membership=(flags&1)==0?kind<29:kind==12||kind==15||kind==16;
            check(NativeSwarmSourceTargeting.accepts(facts)==(membership&&(flags&6)!=6),"selected predicate truth table");
        }
        var random=new Random(3199702642L);
        for(int count=1;count<=80;count++)for(int iteration=0;iteration<8;iteration++){
            var x=new World();
            for(int i=0;i<count;i++){var actor=new Actor(i);x.add(actor,random.nextInt(20));x.blocked.add(actor);}
            x.add(new Actor(1000),-1);x.add(new Actor(1001),Float.NaN);x.add(new Actor(1002),999);
            new NativeSwarmTargeting<Actor>().step(0,x);
            check(x.visited.size()==count,"no candidate cap or failed sample admitted");
            for(int i=1;i<count;i++)check(x.visited.get(i)>=x.visited.get(i-1),"native sort must visit ascending distances");
        }
        check(NativeSwarmSourceTargeting.REFRESH_CLOCK_TICKS==67252,"source float clock conversion");
        System.out.println("Swarm source policy PASS: deadline edges, periodic replacement, ordered occlusion, empty retention, death/reacquisition,256 predicate combinations,640 randomized rankings up to80 actors; development diagnostic only");
    }
}
