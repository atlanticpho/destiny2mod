package com.atlanticpho.destiny2mod.client.render;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Opt-in whole-skill acceptance evidence. Counts commands actually submitted
 * by the shared source device; neither stage availability nor a CPU draw plan
 * is counted as a rendered pixel. Publication waits for final hand composition.
 */
final class NativeSolarFrameReceipt {
    private static final boolean ENABLED=Boolean.getBoolean("destiny2mod.voidFxClientSmoke")||Boolean.getBoolean("destiny2mod.arcNativeVisualChecks")||Boolean.getBoolean("destiny2mod.arcNativeAssetChecks")||Boolean.getBoolean("destiny2mod.guardianFeedbackBatch")||Boolean.getBoolean("destiny2mod.solarGrenadeFullHarness")||Boolean.getBoolean("destiny2mod.thermiteGrenadeFullHarness")||Boolean.getBoolean("destiny2mod.fusionGrenadeFullHarness")||Boolean.getBoolean("destiny2mod.incendiaryGrenadeFullHarness")||Boolean.getBoolean("destiny2mod.fireboltGrenadeFullHarness")||Boolean.getBoolean("destiny2mod.healingGrenadeFullHarness")||Boolean.getBoolean("destiny2mod.tripmineGrenadeFullHarness")||Boolean.getBoolean("destiny2mod.swarmGrenadeFullHarness")||Boolean.getBoolean("destiny2mod.throwingHammerFullHarness")||Boolean.getBoolean("destiny2mod.barricadeFullHarness")||Boolean.getBoolean("destiny2mod.solarMeleeFullHarness")||Boolean.getBoolean("destiny2mod.hammerStrikeFullHarness")||Boolean.getBoolean("destiny2mod.proximityKnifeFullHarness")||Boolean.getBoolean("destiny2mod.hunterSolarKnifeFullHarness")||Boolean.getBoolean("destiny2mod.hammerOfSolFullHarness")||Boolean.getBoolean("destiny2mod.burningMaulFullHarness");
    record Submission(String domain,String material,String stage,int colourTargets,long commands,long elements) {}
    record Frame(long serial,long gameTick,List<NativeSolarGrenadeOwner.Identity> casts,List<Submission> submissions,List<Map<String,Object>> screens) {
        Frame {casts=List.copyOf(casts);submissions=List.copyOf(submissions);screens=List.copyOf(screens);}
    }
    private record Key(String domain,String material,String stage,int colourTargets) {}
    private static final Map<Key,long[]> pending=new LinkedHashMap<>();
    private static List<NativeSolarGrenadeOwner.Identity> casts;
    private static String domain;
    private static long serial,gameTick;
    private static Frame latest;
    private static List<Map<String,Object>> screens=List.of();

    static void begin(long tick,java.util.Collection<NativeSolarGrenadeFactory.Cast> live) {
        if(!ENABLED)return;
        if(casts!=null)throw new IllegalStateException("A complete Solar frame receipt was not finalized");
        pending.clear();screens=List.of();casts=live.stream().map(NativeSolarGrenadeFactory.Cast::identity).toList();gameTick=tick;domain="initialization";
    }
    /** Opt-in values from the actual screen draw inputs, not pixel acceptance. */
    static void screens(NativeSolarMcScreenFrame.Frame frame){
        if(!ENABLED||casts==null)return;
        screens=frame.effects().stream().map(effect->{
            var row=new LinkedHashMap<String,Object>();row.put("instance",effect.instance());row.put("source",String.format("%08X",effect.sourceTag()));
            row.put("selected_actor",effect.selectedActor());row.put("age",effect.age());row.put("normalized_age",effect.normalizedAge());
            row.put("weight",effect.weight());row.put("colour_strength",effect.colourStrength());row.put("radial_strength",effect.radialStrength());
            row.put("source_parameters",effect.sourceParameters());row.put("colour_selected",frame.colour()!=null&&frame.colour().instance()==effect.instance());
            row.put("radial_selected",frame.radial()!=null&&frame.radial().instance()==effect.instance());return Map.copyOf(row);
        }).toList();
    }
    static void domain(String name){if(ENABLED&&casts!=null)domain=name;}
    static void draw(String material,int colourTargets,int count,int instances) {
        if(count>0&&instances>0)add(material,"Raster",colourTargets,(long)count*instances);
    }
    static void compute(String material,int x,int y,int z) {
        if(x>0&&y>0&&z>0)add(material,"Compute",0,(long)x*y*z);
    }
    private static void add(String material,String stage,int targets,long elements) {
        if(!ENABLED||casts==null)return;
        var totals=pending.computeIfAbsent(new Key(domain,material,stage,targets),ignored->new long[2]);
        totals[0]++;totals[1]+=elements;
    }
    static void complete() {
        if(!ENABLED||casts==null)return;
        var submitted=pending.entrySet().stream().map(e->new Submission(e.getKey().domain(),e.getKey().material(),
                e.getKey().stage(),e.getKey().colourTargets(),e.getValue()[0],e.getValue()[1])).toList();
        latest=new Frame(++serial,gameTick,casts,submitted,screens);pending.clear();screens=List.of();casts=null;domain=null;
    }
    static Frame latest(){return latest;}
    static long pendingSerial(){return ENABLED&&casts!=null?serial+1:0;}
    static void abort(){if(!ENABLED)return;pending.clear();screens=List.of();casts=null;domain=null;latest=null;}
    private NativeSolarFrameReceipt(){}
}
