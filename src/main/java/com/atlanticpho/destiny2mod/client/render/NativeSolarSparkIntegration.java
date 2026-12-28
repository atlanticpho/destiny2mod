package com.atlanticpho.destiny2mod.client.render;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import java.util.LinkedHashMap;

/** Explicit MC long-frame integration for the certified C32085 and C3B35A paths.
 * Their authored drag can zero candidate velocity when fed an entire stalled
 * frame, before the source's surface-tangent and raster normalizations.
 * MC advances the unchanged kernel in <=1/60s steps, preserving total elapsed
 * time and the original single birth submission. This is not a native dt cap.
 * Scene/depth are the one real current MC frame during these substeps. */
final class NativeSolarSparkIntegration {
    static final float MAX_STEP_SECONDS=1.0f/60.0f;
    private static final String CPU_SHA="bcd7f192f150fba9160b91c5c7a9318b5107d579e9f0edd77db2160720dba068";
    private static final String MAUL_CPU_SHA="f002b58082fc86d29cc5d3c60a0628bc2a4615f8b20b48a2eb952832eb4d09c0";
    private static final Map<NativeSolarGrenadeOwner.Identity,Map<NativeSolarOwnedParticleRuntime,Allocation>> ALLOCATIONS=new LinkedHashMap<>();
    private static final class Allocation {
        final double sourceBorn;boolean submitted;
        Allocation(double sourceBorn){this.sourceBorn=sourceBorn;}
    }
    /** allocationSourceSeconds applies only to the original short-burst MC
     * handoff. Maul integrates its actual cast frame interval, so that field
     * is explicitly absent rather than a fabricated allocation timestamp. */
    record FramePlan(Plan integration,String timeOwner,Double allocationSourceSeconds,double currentSourceSeconds,
                     float renderElapsedSeconds,int newBirths,int existingRecords,boolean stoppedBurstOnlyHandoff) {
        double intervalStartSeconds(){return currentSourceSeconds-integration.elapsedSeconds();}
    }
    record Plan(float elapsedSeconds,int steps,float stepSeconds) {
        Plan {
            if(!Float.isFinite(elapsedSeconds)||elapsedSeconds<0||steps<1
                    ||!Float.isFinite(stepSeconds)||stepSeconds<0||stepSeconds>MAX_STEP_SECONDS)
                throw new IllegalArgumentException("Finite bounded actual MC GPU step required");
        }
        double integratedSeconds(){return (double)stepSeconds*steps;}
    }
    static Plan plan(float elapsed) {
        if(!Float.isFinite(elapsed)||elapsed<0)throw new IllegalArgumentException("Actual MC elapsed required");
        double count=Math.max(1,Math.ceil((double)elapsed/MAX_STEP_SECONDS));
        if(count>Integer.MAX_VALUE)throw new IllegalArgumentException("Unrepresentable actual MC GPU interval");
        int steps=(int)count;return new Plan(elapsed,steps,elapsed/steps);
    }
    static boolean selected(NativeSolarMcParticleRecords.Updated actual) {return selected(actual.collected());}
    static boolean selected(NativeSolarMcParticleScene.Collected actual) {return certified(actual.source(),actual.cpuSource());}
    /** Keep selected()'s short stopped-burst birth policy separate: Maul
     * continuously emits mixed existing/new records under its own Work. */
    static boolean integrationSelected(NativeSolarMcParticleRecords.Updated actual) {
        return selected(actual)||maul(actual.collected());
    }
    private static boolean maul(NativeSolarMcParticleScene.Collected actual) {
        return actual.source().tag().equals("80C3B35A");
    }
    private static boolean certified(NativeSolarSourceAssets.Particle particle,NativeSolarSourceAssets.Cpu cpu) {
        return particle.tag().equals("80C32085");
    }
    static void prepareBurst(NativeSolarSourceAssets.Particle particle,NativeSolarSourceAssets.Cpu cpu) {
        if(particle.tag().equals("80C3B35A")){
            byte[] bytes=cpu.originalSource();
            if(!particle.requireSlot(0).equals("80C3B359")||!particle.requireSlot(8).equals("80C345E6")
                    ||!particle.requireSlot(12).equals("80C3483A")||!particle.requireSlot(20).equals("80C3483B")
                    ||!particle.requireSlot(24).equals("80C3483C")
                    ||Byte.toUnsignedInt(bytes[0x40])!=2||Byte.toUnsignedInt(bytes[0x41])!=1
                    ||Byte.toUnsignedInt(bytes[0x14C])!=4||Byte.toUnsignedInt(bytes[0x14D])!=6
                    ||Byte.toUnsignedInt(bytes[0x154])!=0)
                throw new IllegalArgumentException("Certified own Maul GPU integration source changed");
            return;
        }
        if(!certified(particle,cpu))return;
        {
            byte[] bytes=cpu.originalSource();
            if(!particle.requireSlot(8).equals("80A5AE06")||!particle.requireSlot(12).equals("80A5AE03")
                    ||Byte.toUnsignedInt(bytes[0x14C])!=4||Byte.toUnsignedInt(bytes[0x14D])!=6)
                throw new IllegalArgumentException("Certified MC spark integration source changed");
            }
    }
    static void allocated(NativeSolarGrenadeOwner.Identity cast,NativeSolarSourceAssets.Particle particle,
                          NativeSolarSourceAssets.Cpu cpu,NativeSolarOwnedParticleRuntime runtime,double sourceSeconds) {
        if(!certified(particle,cpu))return;
        if(!Double.isFinite(sourceSeconds))throw new IllegalArgumentException("Actual source allocation clock required");
        if(!ALLOCATIONS.containsKey(cast)&&ALLOCATIONS.size()>=512)throw new IllegalStateException("MC spark owner capacity exceeded");
        var owner=ALLOCATIONS.computeIfAbsent(cast,k->new IdentityHashMap<>());
        if(owner.size()>=8||owner.putIfAbsent(runtime,new Allocation(sourceSeconds))!=null)
            throw new IllegalStateException("MC spark allocation identity was reused");
    }
    static FramePlan framePlan(NativeSolarMcParticleCollector.Source cast,NativeSolarMcParticleRecords.Updated actual,float renderElapsed) {
        if(maul(actual.collected())) {
            if(!(cast instanceof NativeBurningMaulPresentation.Cast owner)||!Double.isFinite(owner.simulationTime))
                throw new IllegalArgumentException("Actual Maul cast clock required for its own continuous spark");
            int births=actual.groups().stream().mapToInt(g->g.newBirths).sum();
            int old=actual.groups().stream().mapToInt(g->g.records.size()-g.newBirths).sum();
            // C345E6 births once in the first source queue; C3483A then advances
            // all actual old/new records through the same total frame interval.
            // Never apply elapsed-since-emitter-allocation to later Maul births.
            return new FramePlan(plan(renderElapsed),"MAUL_CONTINUOUS_ACTUAL_CAST_FRAME_INTERVAL",null,
                    owner.simulationTime,renderElapsed,births,old,false);
        }
        if(!selected(actual))throw new IllegalArgumentException("Certified spark source required");
        var owner=ALLOCATIONS.get(cast.identity());var allocation=owner==null?null:owner.get(actual.collected().effect().CPU);
        if(allocation==null)throw new IllegalStateException("Actual MC spark source allocation was not recorded");
        double sourceNow;
        if(cast instanceof NativeIncendiaryGrenadePresentation.Cast c)sourceNow=c.simulationTime;
        else if(cast instanceof NativeFusionGrenadePresentation.Cast c)sourceNow=c.simulationTime;
        else if(cast instanceof NativeArcGrenadeParticles arc)sourceNow=arc.currentSeconds();
        else throw new IllegalArgumentException("New MC spark family requires its actual source clock");
        int births=actual.groups().stream().mapToInt(g->g.newBirths).sum();
        int old=actual.groups().stream().mapToInt(g->g.records.size()-g.newBirths).sum();
        if(births>0) {
            // Certified stage0 owns the one pending burst. Stage1 cannot
            // restart it; the selected short Work supplies no second burst.
            // Never apply one dt to an unforeseen mixed old/new group.
            if(old>0||allocation.submitted)throw new IllegalStateException("Unclosed mixed/repeated certified spark birth");
            double elapsed=sourceNow-allocation.sourceBorn;
            if(!Double.isFinite(elapsed)||elapsed<0)throw new IllegalStateException("MC spark allocation clock is after its render clock");
            return new FramePlan(plan((float)elapsed),"NEW_BURST_SOURCE_ALLOCATION_TO_CURRENT_SOURCE_SIM",allocation.sourceBorn,
                    sourceNow,renderElapsed,births,old,(actual.collected().effect().flagsAC&1)==0);
        }
        if(!allocation.submitted)throw new IllegalStateException("Existing MC spark records have no completed birth");
        return new FramePlan(plan(renderElapsed),"EXISTING_RECORDS_ACTUAL_RENDER_ELAPSED",allocation.sourceBorn,
                sourceNow,renderElapsed,births,old,false);
    }
    static void completedFrame(NativeSolarMcParticleCollector.Source cast,NativeSolarMcParticleRecords.Updated actual,FramePlan frame) {
        if(maul(actual.collected()))return; // No burst-only allocation bookkeeping for a continuous emitter.
        if(frame.newBirths()>0)ALLOCATIONS.get(cast.identity()).get(actual.collected().effect().CPU).submitted=true;
    }
    static void retireAbsent(Set<NativeSolarGrenadeOwner.Identity> live) {
        ALLOCATIONS.keySet().removeIf(key->!live.contains(key));
    }
    private NativeSolarSparkIntegration(){}
}
