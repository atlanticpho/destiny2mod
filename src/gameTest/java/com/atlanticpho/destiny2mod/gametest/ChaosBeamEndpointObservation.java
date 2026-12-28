package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.network.ChaosReachBeamStartPacket;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Observes the integrated server's final collider ray, the decoded packet and the
 * independent endpoint actor. Nothing in this probe creates a packet, actor or draw. */
public final class ChaosBeamEndpointObservation {
    static final int PARENT=0x80C3AFF7,CHILD=0x80D825AE;
    record Layer(int work,String material,float duration){}
    static final Map<String,Layer> layers=Map.of(
            "80D8EA0E",new Layer(2,"80D8EF19",.4f),"80D8EE6C",new Layer(3,"80D8EF1C",1f),
            "80D9259A",new Layer(5,"80D8EA71",.0001f),"80D8ED79",new Layer(8,"80D8EA8A",.0001f),
            "80D8ED7B",new Layer(9,"80D8ED7E",.0001f),"80D8DBCC",new Layer(13,"80D8E448",.0001f));
    private static final boolean ENABLED=Boolean.getBoolean("destiny2mod.arcSuperPresentationSmoke");
    private static final long DELAY=NativeSolarGrenadePhaseClock.toSourceTicks(.1f);
    private static final long STEP=NativeSolarGrenadePhaseClock.toSourceTicks(1f/60);
    private static final Map<Long,List<ServerRay>> rays=new ConcurrentHashMap<>();
    private static final Map<Long,java.util.Set<Long>> damageCalls=new ConcurrentHashMap<>();
    private static final Map<Long,Received> packets=new ConcurrentHashMap<>();
    private static final Map<Long,Observed> casts=new LinkedHashMap<>();
    private static Object armedRay;
    private static ServerRay lastDamageRay;
    private static volatile String error;

    private record ServerRay(int owner,long tick,Vec3 origin,Vec3 end,Vec3 direction,int target){}
    private record FixtureMove(int target,long tick,Vec3 from,Vec3 to){}
    private static volatile FixtureMove fixtureMove;
    static void fixtureMoved(Entity target,Vec3 from){
        fixtureMove=new FixtureMove(target.getId(),target.level().getGameTime(),from,target.position());
    }
    private record Received(ChaosReachBeamStartPacket first,int count){}
    private static final class Observed {
        int parentStarts,childStarts,parentOwner,childOwner;
        long workAt,worldTick;
        float elapsed,childAge;
        Object startingParent,child,particles;
        Vec3 point;
        Quaternionf childRotation;
        boolean withinParent;
        final Map<Integer,Float> workDurations=new LinkedHashMap<>();
        final Map<Integer,Map<String,Object>> draws=new LinkedHashMap<>();
    }

    /** Armed immediately before beam() invokes ray() with its selected firing line.
     * The independent shoulder-camera sight ray has already returned here. */
    public static void armRay(Object cast){if(ENABLED)armedRay=cast;}
    public static void rayResult(Object cast,Vec3 origin,Vec3 direction,Object returned){
        if(!ENABLED||armedRay!=cast)return;
        armedRay=null;
        try{
            ServerPlayer owner=(ServerPlayer)get(cast,"owner");
            long paid=(long)get(cast,"identity");
            Entity target=(Entity)get(returned,"target");
            var actual=new ServerRay(owner.getId(),owner.serverLevel().getGameTime(),origin,(Vec3)get(returned,"end"),direction,
                    target==null?-1:target.getId());
            rays.compute(paid,(key,old)->{
                var observed=old==null?new ArrayList<ServerRay>():new ArrayList<>(old);
                observed.add(actual);return List.copyOf(observed);
            });
        }catch(ReflectiveOperationException e){error=e.toString();}
    }
    public static void damage(Object cast,long tick){
        if(!ENABLED)return;
        try{
            long paid=(long)get(cast,"identity");
            damageCalls.computeIfAbsent(paid,k->ConcurrentHashMap.newKeySet()).add(tick);
            var observed=rays.get(paid);
            if(observed!=null&&!observed.isEmpty())lastDamageRay=observed.getLast();
        }catch(ReflectiveOperationException e){error=e.toString();}
    }
    static boolean justHit(Entity target){
        return lastDamageRay!=null&&lastDamageRay.target==target.getId()
                &&target.level().getGameTime()-lastDamageRay.tick<=1;
    }
    public static void packet(ChaosReachBeamStartPacket packet){
        if(ENABLED&&packet.spawnEndpointChild())packets.compute(packet.castIdentity(),(key,old)->new Received(old==null?packet:old.first,old==null?1:old.count+1));
    }
    public static void work(Object phase,Object work,Object clock,float elapsed,boolean returning){
        if(!ENABLED)return;
        try{
            int sequence=(int)get(get(phase,"definition"),"sequence"),index=(int)get(work,"index");
            if(sequence!=PARENT&&sequence!=CHILD)return;
            long paid=(long)get(phase,"paid");
            var cast=casts.computeIfAbsent(paid,k->new Observed());
            if(sequence==PARENT&&index==19){
                if(returning){cast.startingParent=null;return;}
                cast.parentStarts++;
                cast.parentOwner=((Entity)get(phase,"owner")).getId();
                cast.startingParent=phase;
                cast.workAt=(long)get(phase,"sourceTime");
                cast.elapsed=elapsed;
            }else if(sequence==CHILD&&!returning&&cast.child==phase){
                cast.workDurations.put(index,(float)get(clock,"selectedDuration"));
            }
        }catch(ReflectiveOperationException e){error=e.toString();}
    }
    public static void start(Object phase,float age){
        if(!ENABLED)return;
        try{
            if((int)get(get(phase,"definition"),"sequence")!=CHILD)return;
            long paid=(long)get(phase,"paid");
            var cast=casts.computeIfAbsent(paid,k->new Observed());
            cast.childStarts++;
            cast.childOwner=((Entity)get(phase,"owner")).getId();
            cast.child=phase;
            cast.childAge=age;
            cast.withinParent=cast.startingParent!=null&&cast.startingParent!=phase;
            cast.point=(Vec3)get(phase,"point");
            cast.worldTick=((Entity)get(phase,"owner")).level().getGameTime();
            cast.particles=get(phase,"particles");
            float[] q=(float[])get(get(cast.particles,"pose"),"rotation");
            cast.childRotation=new Quaternionf(q[0],q[1],q[2],q[3]);
        }catch(ReflectiveOperationException e){error=e.toString();}
    }
    static void drawn(long paid,int work,Object scene,Map<String,Object> fact){
        var cast=casts.get(paid);
        if(cast!=null&&cast.particles==scene)cast.draws.putIfAbsent(work,fact);
    }
    private static Object get(Object owner,String field)throws ReflectiveOperationException{
        Field f=owner.getClass().getDeclaredField(field);f.setAccessible(true);return f.get(owner);
    }
    private static List<Double> xyz(Vec3 v){return List.of(v.x,v.y,v.z);}
    private static Vec3 axis(Quaternionf rotation,int x,int y,int z){
        var v=rotation.transform(new Vector3f(x,y,z));
        return new Vec3(v.x,v.y,v.z);
    }

    private static void compareBasis(Observed cast,ServerRay sample,Map<String,Object> result,Map<String,String> failed){
        Vec3 delta=sample.end.subtract(sample.origin);
        Vec3 forward=new Vec3(delta.x,-delta.z,delta.y).normalize();
        Vec3 tangent=new Vec3(-forward.y,forward.x,0);
        if(tangent.lengthSqr()<=Float.intBitsToFloat(0x322BCC76))tangent=new Vec3(1,0,0);
        Vec3 up=forward.cross(tangent).normalize();
        Vec3 side=up.cross(forward).normalize();
        var rotation=cast.childRotation;
        var actualX=axis(rotation,1,0,0);
        var actualY=axis(rotation,0,1,0);
        var actualZ=axis(rotation,0,0,1);
        var forwardOnly=new Quaternionf().rotationTo(1,0,0,(float)forward.x,(float)forward.y,(float)forward.z);
        double oldSideError=side.distanceTo(axis(forwardOnly,0,1,0));
        result.put("child_birth_basis",Map.of("expected_forward",xyz(forward),"actual_forward",xyz(actualX),
                "expected_side",xyz(side),"actual_side",xyz(actualY),"expected_up",xyz(up),"actual_up",xyz(actualZ),
                "forward_only_side_error",oldSideError));
        if(oldSideError<0.05)failed.put("chaos_endpoint_oblique_fixture","The fixture did not distinguish the two roll conventions");
        if(forward.distanceTo(actualX)>1e-4||side.distanceTo(actualY)>1e-4||up.distanceTo(actualZ)>1e-4)
            failed.put("chaos_endpoint_rotation","The independent actor did not inherit all three axes of the sampled beam frame");
    }
    private static Map<String,Object> rayFact(ServerRay ray){
        return Map.of("owner",ray.owner,"tick",ray.tick,"target",ray.target,"origin",xyz(ray.origin),"end",xyz(ray.end),
                "direction",xyz(ray.direction));
    }
    static void report(long paid,int owner,Map<String,Object> evidence,Map<String,String> failed){
        var observed=rays.getOrDefault(paid,List.of());var received=packets.get(paid);var cast=casts.get(paid);
        var first=observed.isEmpty()?null:observed.getFirst();
        var samples=first==null?List.<ServerRay>of():observed.stream().filter(r->r.tick==first.tick+2).toList();
        var sample=samples.size()==1?samples.getFirst():null;
        var damageTicks=damageCalls.getOrDefault(paid,java.util.Set.of());
        var later=first==null?List.<ServerRay>of():observed.stream().filter(r->r.tick>=first.tick+5&&(r.tick-first.tick)%5==0).toList();
        var result=new LinkedHashMap<String,Object>();evidence.put("chaos_beam_endpoint_child",result);
        var move=fixtureMove;
        if(move!=null)result.put("fixture_motion",Map.of("target",move.target,"tick",move.tick,
                "before",xyz(move.from),"after",xyz(move.to)));
        result.put("paid_cast",paid);result.put("owner",owner);
        if(error!=null)failed.put("chaos_endpoint_probe",error);
        if(first!=null)result.put("first_server_damage_ray",rayFact(first));
        if(sample!=null){
            result.put("server_spawn_sample",rayFact(sample));
            result.put("endpoint_displacement_after_first_ray_blocks",sample.end.distanceTo(first.end));
            if(cast!=null&&cast.childRotation!=null)compareBasis(cast,sample,result,failed);
            else failed.put("chaos_endpoint_rotation","Missing endpoint actor transform");
        }
        result.put("server_ticks_with_damage_call",damageTicks.stream().sorted().toList());
        result.put("subsequent_damage_ray_ticks",later.stream().map(ServerRay::tick).toList());
        if(received!=null){
            var p=received.first;
            result.put("received",Map.of("owner",p.actorId(),"cast",p.castIdentity(),"ray_tick",p.rayTick(),"sampled_tick",p.sampledTick(),
                    "end",xyz(p.endpoint()),"endpoint_minus_origin",xyz(p.direction()),"packets",received.count));
        }
        if(cast!=null){
            result.put("parent_sequence",Integer.toHexString(PARENT));result.put("child_sequence",Integer.toHexString(CHILD));
            result.put("parent_owner",cast.parentOwner);result.put("child_owner",cast.childOwner);
            result.put("parent_work19_starts",cast.parentStarts);result.put("independent_child_starts",cast.childStarts);
            result.put("child_started_inside_work19",cast.withinParent);
            result.put("parent_source_ticks_at_work",cast.workAt);result.put("required_delay_source_ticks",DELAY);result.put("source_step_ticks",STEP);
            result.put("parent_callback_elapsed",cast.elapsed);result.put("child_initial_age",cast.childAge);
            result.put("child_start_world_tick",cast.worldTick);if(cast.point!=null)result.put("child_origin",xyz(cast.point));
            result.put("observed_work_durations_seconds",cast.workDurations);result.put("completed_draws",cast.draws);
            result.put("started_without_completed_draw",layers.values().stream().map(Layer::work).sorted()
                    .filter(work->cast.workDurations.containsKey(work)&&!cast.draws.containsKey(work)).toList());
        }
        boolean same=first!=null&&first.owner==owner&&sample!=null&&sample.owner==owner&&received!=null&&received.count==1
                &&received.first.actorId()==owner&&received.first.rayTick()==first.tick&&received.first.sampledTick()==sample.tick
                &&sample.end.distanceToSqr(received.first.endpoint())<1e-10
                &&sample.end.subtract(sample.origin).distanceToSqr(received.first.direction())<1e-10;
        if(!same||damageTicks.contains(sample.tick))failed.put("chaos_server_spawn_sample","Expected the sole endpoint packet to carry the no-damage server sample exactly two ticks after the first damage ray");
        if(first==null||sample==null||move==null||first.target!=move.target||sample.target!=move.target
                ||move.tick<first.tick||move.tick>sample.tick||move.from.distanceTo(move.to)<0.99
                ||!damageTicks.contains(first.tick)||sample.end.distanceTo(first.end)<0.5)
            failed.put("chaos_moving_target","The original damage ray and the +2 tick sample must hit the same moved fixture at distinct positions");
        if(later.isEmpty())failed.put("chaos_endpoint_single_publication","Could not compare the one child against subsequent damage rays");
        if(cast==null||cast.parentStarts!=1||cast.childStarts!=1||cast.parentOwner!=owner||cast.childOwner!=owner||!cast.withinParent||cast.childAge!=0||cast.workAt<DELAY||cast.workAt>DELAY+STEP
                ||sample==null||cast.point==null||sample.end.distanceToSqr(cast.point)>1e-8)
            failed.put("chaos_endpoint_child","Expected one independent actor at the sampled endpoint at the authored 0.1 s delay");
        if(cast==null||layers.values().stream().anyMatch(layer->
                Math.abs(cast.workDurations.getOrDefault(layer.work,-1f)-layer.duration)>1e-7))
            failed.put("chaos_endpoint_work_durations","One or more of the six authored Works did not start with its original duration");
        for(var layer:layers.values())if(cast==null||!cast.draws.containsKey(layer.work))
            failed.put("chaos_endpoint_draw_"+layer.work,"Expected a completed original material draw from this endpoint actor and Work");
    }
    private ChaosBeamEndpointObservation(){}
}
