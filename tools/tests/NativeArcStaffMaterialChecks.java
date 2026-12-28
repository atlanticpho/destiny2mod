package com.atlanticpho.destiny2mod.client.render;

import java.nio.file.*;
import java.util.*;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Installed declarations and source-clock ownership, without a GL/client bootstrap. */
public final class NativeArcStaffMaterialChecks {
    private static int checks;
    private static void check(boolean yes,String text){checks++;if(!yes)throw new AssertionError(text);}
    private static final class Host implements NativeThermiteSourceTimeline.Host {
        float ability=1;final Map<Integer,Integer> starts=new HashMap<>(),ends=new HashMap<>(),stops=new HashMap<>();
        final Map<Integer,NativeSolarWorkClock.State> live=new HashMap<>();
        public float scalar(int key){if(key!=0x8B399753)throw new AssertionError("Unexpected selected channel");return ability;}
        public float selectDuration(NativeThermiteSourceTimeline.Work w,float duration){return duration;}
        public void start(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State clock,float age){
            check(live.putIfAbsent(w.index(),clock)==null,"No overlapping instance of the same Work");starts.merge(w.index(),1,Integer::sum);
        }
        public void end(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State c){check(live.remove(w.index())==c,"Ends exact Work clock");ends.merge(w.index(),1,Integer::sum);}
        public void stop(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State c){check(live.remove(w.index())==c,"Stops exact Work clock");stops.merge(w.index(),1,Integer::sum);}
        public void update(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State c,float dt){}
        public void visibility(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State c,boolean hidden){}
        public void completed(){}
    }
    private static NativeThermiteSourceTimeline.Plan plan(String name)throws Exception{
        var f=NativeArcStaffEnergyScene.class.getDeclaredField(name);f.setAccessible(true);return (NativeThermiteSourceTimeline.Plan)f.get(null);
    }
    private static void step(NativeThermiteSourceTimeline timeline,int count){for(int i=0;i<count;i++)timeline.advance(com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(.05f));}
    public static void main(String[] args)throws Exception{
        Path root=Path.of("src/main/resources/assets");
        ResourceProvider provider=id->{var p=root.resolve(id.getNamespace()).resolve(id.getPath());return Files.isRegularFile(p)?Optional.of(new Resource(null,()->Files.newInputStream(p))):Optional.empty();};
        var assets=NativeSolarSourceAssets.read(provider);
        NativeArcStaffHeldSource.loadSource(assets);NativeArcStaffEnergyScene.install(assets);
        // Work0 plus the existing stage 0/7 pairs from 80C36277 (0, 8) and 80C33654 (15).
        check(Set.copyOf(NativeArcStaffHeldSource.materialDependencies()).equals(Set.of(
                "80C2EA9E","80C2E485","80C2E493","80C2E4C8","80C2E4D4","80C38110","80C3811C")),
                "Staff and aspect overlays selected");
        check(Set.copyOf(NativeArcStaffEnergyScene.materialDependencies()).equals(Set.of("80C2EA57")),"Body bundle chooses actual posed-geometry vertex ABI");
        check(NativeArcStaffHeldSource.materialStrength()==1,"Original three strength curves remain unit strength");
        var camera=NativeArcStaffHeldSource.initialCameraWeight();camera[0]=1;
        check(NativeArcStaffHeldSource.initialCameraWeight()[0]==0,"Each cast owns its authored camera cell");
        for(String name:List.of("timelinePlan","bodyTimelinePlan")){
            int work=name.equals("timelinePlan")?0:41;
            var h=new Host();var t=new NativeThermiteSourceTimeline(plan(name),1,h);t.start(0);
            // Kind6 samples its source channel during the first sequence advance.
            step(t,1);
            check(h.live.containsKey(work),"Material starts under actual selected ancestor path "+work);
            check(h.live.get(work).selectedDuration==50,"Source material Work duration50 retained "+work);
            step(t,20);check(h.starts.get(work)==1,"One second does not recreate request "+work);
            step(t,990);check(h.starts.get(work)>=2,"Source repeating parent renews at authored end "+work);
            check(h.ends.getOrDefault(work,0)>=1,"Renewal releases prior request "+work);
            t.stopAll();check(h.live.isEmpty(),"Owner stop releases all selected Works "+work);
            int before=h.stops.getOrDefault(work,0);t.stopAll();check(h.stops.getOrDefault(work,0)==before,"Repeated owner cleanup has no double release");
        }
        var denied=new Host();denied.ability=0;var gate=new NativeThermiteSourceTimeline(plan("bodyTimelinePlan"),3,denied);gate.start(0);step(gate,5);
        check(!denied.live.containsKey(41),"Inactive source ability gate does not install body request");gate.stopAll();
        System.out.println("PASS Staff material source/lifecycle "+checks+" checks; Work0+41; GL=false client=false visual_acceptance=false");
    }
}
