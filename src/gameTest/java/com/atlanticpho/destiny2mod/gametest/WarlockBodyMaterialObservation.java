package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.ArcClassAbilities;
import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.atlanticpho.destiny2mod.client.SuperClient;
import com.atlanticpho.destiny2mod.client.animation.NativeChaosReachMotion;
import com.atlanticpho.destiny2mod.network.ChaosReachBeamStartPacket;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;

/** Links the exact overlay input object to the completed posed-mesh draw in the Photon smoke. */
public final class WarlockBodyMaterialObservation {
    private static final boolean ENABLED = Boolean.getBoolean("destiny2mod.arcSuperPresentationSmoke")
            && !Boolean.getBoolean("destiny2mod.chaosChestDistance");
    private static final int STORM = 0x80C36154, CHAOS = 0x80C3AF8C;
    private record Cast(int actor, long paid, int sequence, int work) {}
    private static final class Draws {
        int draws, vertices, energyChecks, wrongInputs, afterClose, observedExitFrames, firstPerson, thirdPerson;
        boolean closed;
        float min = Float.POSITIVE_INFINITY, max = Float.NEGATIVE_INFINITY;
        double largestError;
        Map<String,Object> first, last;
    }
    private record Overlay(Cast cast, LivingEntity target, Map<String,float[]> inputs, String material,int stage) {}
    private static final Map<String,Map<String,Object>> entryDraws=new LinkedHashMap<>();
    private static final Map<Cast,Draws> rows = new LinkedHashMap<>();
    private static final Map<Long,Integer> paidOwners = new LinkedHashMap<>();
    private static final Map<Long,ChaosReachBeamStartPacket> rays = new LinkedHashMap<>();
    private static Overlay pending;
    private static String error;
    private static boolean running = true;

    private WarlockBodyMaterialObservation() {}

    public static void paid(int actor,long cast) {
        if (ENABLED && running) paidOwners.put(cast,actor);
    }

    public static void ray(ChaosReachBeamStartPacket packet) {
        if (!ENABLED || !running) return;
        var prior = rays.get(packet.castIdentity());
        if (prior == null || packet.sampledTick() >= prior.sampledTick()) rays.put(packet.castIdentity(),packet);
    }

    public static void inputs(Object overlay,Map<String,float[]> inputs) {
        if (!ENABLED || !running) return;
        pending = null;
        try {
            int sequence = (int) field(overlay,"sequence"), work = (int) field(overlay,"work");
            int entryResource=entryResource(sequence,work);
            if (!selected(sequence,work)&&entryResource==0) return;
            Object binding = field(overlay,"target");
            var source = (LivingEntity) field(binding,"actualSequenceActor");
            var target = (LivingEntity) field(binding,"actualTarget");
            if (source != Minecraft.getInstance().player) return;
            var cast = new Cast(source.getId(),(long)field(overlay,"paidCast"),sequence,work);
            int stage=(int)field(overlay,"sourceStage");
            if (source != target || (int)field(overlay,"sourceResource") != (entryResource==0?0x80A5B485:entryResource)
                    || entryResource==0&&stage!=7) error = "Wrong Warlock Work5 entity/resource/stage for "+cast;
            pending = new Overlay(cast,target,inputs,(String)field(overlay,"material"),stage);
        } catch (ReflectiveOperationException e) {error=e.toString();}
    }

    public static void submitted(LivingEntity target,String material,Map<String,float[]> inputs,boolean fp,int vertices) {
        if (!ENABLED || !running) return;
        var overlay = pending;
        pending = null;
        if (overlay == null || overlay.inputs() != inputs || vertices <= 0) return;
        var k = overlay.cast();
        if(entryResource(k.sequence(),k.work())!=0){
            if(target!=overlay.target()||!material.equals(overlay.material())){error="Paid entry mesh has a different owner/material";return;}
            if(!Integer.valueOf(k.actor()).equals(paidOwners.get(k.paid())))return;
            String key=Integer.toHexString(k.sequence())+"/"+k.work()+"/"+overlay.stage();
            entryDraws.putIfAbsent(key,Map.of("cast",k.paid(),"actor",target.getId(),"source_work",k.work(),"stage",overlay.stage(),
                    "material",material,"vertices",vertices,"first_person",fp));
            return;
        }
        var row = rows.computeIfAbsent(k, ignored -> new Draws());
        row.draws++;
        row.vertices += vertices;
        if (fp) row.firstPerson++; else row.thirdPerson++;
        if (row.closed) row.afterClose++;
        if (target != overlay.target() || !material.equals(overlay.material()) || !"80A5B480".equals(material)) {
            error = "Completed draw does not use the Work5 target and source stage-7 material: "+k+" "+material;
            return;
        }
        float[] fraction = inputs.get("5033FF29"), parent = inputs.get("4CB26149");
        if (fraction == null || fraction.length != 4 || parent == null || parent.length != 4
                || !Float.isFinite(parent[0]) || !(fraction[0] >= 0 && fraction[0] <= 1)
                || fraction[1] != fraction[0] || fraction[2] != fraction[0] || fraction[3] != fraction[0]) {
            error = "Invalid shader scalar input on "+k;
            return;
        }
        if (!Integer.valueOf(k.actor()).equals(paidOwners.get(k.paid()))) return;
        double expected, tolerance;
        var facts = new LinkedHashMap<String,Object>();
        if (k.sequence() == STORM) {
            int remaining = SuperClient.remaining(target);
            expected = remaining / (double)ArcClassAbilities.DURATION;
            tolerance = 1e-6;
            facts.put("remaining_ticks",remaining);
            facts.put("maximum",ArcClassAbilities.DURATION);
        } else {
            var packet = rays.get(k.paid());
            var authority = NativeRoamingSuperClient.state(target);
            if (packet==null || packet.actorId()!=k.actor() || authority==null
                    || authority.entityId()!=k.actor() || authority.castId()!=k.paid() || authority.maximum()<=0) return;
            var session = NativeChaosReachMotion.releasedCasts().stream().filter(s->s.ownerId()==k.actor() && s.paidCast()==k.paid()).findFirst().orElse(null);
            if (session==null) return;
            float partial=Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
            double sourceTick=authority.serverTick()-(authority.maximum()-authority.remaining())+session.ageTicks(partial);
            expected=Math.clamp(packet.energyFraction()-(sourceTick-packet.sampledTick())/authority.maximum(),0,1);
            tolerance=1.0/authority.maximum()+1e-6;
            facts.put("ray_sample_tick",packet.sampledTick()); facts.put("ray_energy",packet.energyFraction());
            facts.put("draw_source_tick",sourceTick); facts.put("budget_publication_tick",authority.serverTick());
            facts.put("published_remaining",authority.remaining()); facts.put("maximum",authority.maximum());
        }
        double difference=Math.abs(fraction[0]-expected);
        row.largestError=Math.max(row.largestError,difference);
        if (difference>tolerance) row.wrongInputs++;
        row.energyChecks++;
        row.min=Math.min(row.min,fraction[0]); row.max=Math.max(row.max,fraction[0]);
        facts.put("material",material);facts.put("geometry_entity",target.getId());facts.put("posed_vertices",vertices);
        facts.put("5033FF29",fraction[0]);facts.put("4CB26149",parent[0]);facts.put("expected_fraction",expected);
        facts.put("allowed_difference",tolerance);facts.put("first_person",fp);
        if (row.first==null) row.first=facts;
        row.last=facts;
    }

    public static void closed(Object host) {
        if (!ENABLED || !running) return;
        try {
            int sequence=(int)field(field(host,"definition"),"sequence");
            int work=sequence==STORM?12:8;
            if (!selected(sequence,work)) return;
            var owner=(LivingEntity)field(host,"owner");
            var row=rows.get(new Cast(owner.getId(),(long)field(host,"paid"),sequence,work));
            if (row!=null) row.closed=true;
        } catch (ReflectiveOperationException e) {error=e.toString();}
    }

    public static void frame() {
        if (ENABLED && running) for (var row:rows.values()) if (row.closed) row.observedExitFrames++;
    }

    static void finish(Map<String,Object> report,Map<String,String> failures) {
        if (!ENABLED || !running) return;
        running=false;
        var result=new LinkedHashMap<String,Object>();
        boolean storm=false,chaos=false;
        for (var entry:rows.entrySet()) {
            var key=entry.getKey();var row=entry.getValue();
            String name=Integer.toHexString(key.sequence())+"/W"+key.work()+"/"+key.actor()+"/"+key.paid();
            var detail=new LinkedHashMap<String,Object>();
            detail.put("actor",key.actor());detail.put("paid_cast",key.paid());detail.put("sequence",Integer.toHexString(key.sequence()));detail.put("work",key.work());
            detail.put("source_resource","80A5B485");detail.put("submitted_stage",7);detail.put("geometry_material","80A5B480");
            detail.put("completed_draws",row.draws);detail.put("total_vertices",row.vertices);
            detail.put("third_person_draws",row.thirdPerson);detail.put("first_person_draws",row.firstPerson);
            detail.put("compared_energy_samples",row.energyChecks);detail.put("mismatched_energy_samples",row.wrongInputs);
            detail.put("max_abs_difference",row.largestError);
            if(row.energyChecks>0){detail.put("energy_min",row.min);detail.put("energy_max",row.max);detail.put("first",row.first);detail.put("last",row.last);}
            detail.put("closed",row.closed);detail.put("frames_observed_after_close",row.observedExitFrames);detail.put("draws_after_close",row.afterClose);
            result.put(name,detail);
            if(row.afterClose>0 || row.wrongInputs>0) failures.put("warlock_body_"+name,"Incorrect energy or a completed draw after its source owner closed");
            if(row.energyChecks>=2 && row.max>row.min && row.thirdPerson>0 && row.observedExitFrames>0 && row.afterClose==0 && row.wrongInputs==0){
                if(key.sequence()==STORM)storm=true; else chaos=true;
            }
        }
        report.put("warlock_work5_completed_body_draws",result);
        report.put("warlock_paid_entry_completed_body_draws",new LinkedHashMap<>(entryDraws));
        for(String key:java.util.List.of("80d82d34/0","80d82d34/26","80d8300d/5","80d8300d/29")){
            if(entryDraws.keySet().stream().noneMatch(s->s.startsWith(key+"/")))failures.put("warlock_entry_body_"+key,"No same-cast posed body submission");
        }
        if(error!=null)failures.put("warlock_body_draw_binding",error);
        if(!storm)failures.put("stormtrance_body_material","No completed same-cast Work12 body draws with changing energy and post-close frames");
        if(!chaos)failures.put("chaos_reach_body_material","No completed same-cast Work8 body draws with changing beam-verified energy and post-close frames");
    }

    private static boolean selected(int sequence,int work){
        return sequence==STORM && work==12 || sequence==CHAOS && work==8;
    }
    private static int entryResource(int sequence,int work){
        if(sequence==0x80D82D34)return work==0?0x80D86E8C:work==26?0x80D86C91:0;
        if(sequence==0x80D8300D)return work==5?0x80D86C1D:work==29?0x80D86C91:0;
        return 0;
    }
    private static Object field(Object o,String name)throws ReflectiveOperationException{
        var f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);
    }
}

