package com.atlanticpho.destiny2mod.client.render;

import java.lang.reflect.Proxy;
import java.util.List;

/** Finite offline detach/reacquire regression. Tool-only flat classpath;
 * creates no source effect, world, GL context, or particle record. */
public final class ParticleTailBoundsCheck {
    public static void main(String[] args){
        int[] samples={0};
        var inputs=(NativeSolarMcParticleScene.Inputs)Proxy.newProxyInstance(
            NativeSolarMcParticleScene.Inputs.class.getClassLoader(),new Class<?>[]{NativeSolarMcParticleScene.Inputs.class},
            (proxy,method,arguments)->{
                if(!method.getName().equals("bounds"))throw new AssertionError("Bounds history called another source input");
                @SuppressWarnings("unchecked") var poses=(List<NativeSolarWork33.Pose>)arguments[1];
                if(poses.isEmpty())throw new AssertionError("Empty attachment reached bounds provider");
                samples[0]++;var p=poses.getFirst().positionScale();return new NativeSolarSourceInputs.Bounds(p[0],p[1],p[2],4);
            });
        var initial=new NativeSolarSourceInputs.Bounds(12,34,56,3);
        var first=new NativeSolarParticleSampledBounds(initial);
        List<NativeSolarWork33.Pose> detached=List.of();
        first.sample(null,detached,inputs);
        require(first.current()==initial&&samples[0]==0&&detached.isEmpty(),"Initial real bounds were lost or a pose was supplied");
        var actual=List.of(new NativeSolarWork33.Pose(new float[]{.1f,.2f,.3f,.9f},new float[]{8,9,10,1}));
        first.sample(null,actual,inputs);var moved=first.current();
        require(moved.equals(new NativeSolarSourceInputs.Bounds(8,9,10,4))&&samples[0]==1,"A real new attachment did not update bounds");
        for(int frame=0;frame<100;frame++)first.sample(null,detached,inputs);
        require(first.current()==moved&&samples[0]==1&&detached.isEmpty(),"Detached frames fabricated a sample or modified birth poses");
        var otherInitial=new NativeSolarSourceInputs.Bounds(-5,-6,-7,2);
        var second=new NativeSolarParticleSampledBounds(otherInitial);second.sample(null,detached,inputs);
        require(second.current()==otherInitial&&first.current()==moved,"Two source allocations shared spatial history");
        var failing=(NativeSolarMcParticleScene.Inputs)Proxy.newProxyInstance(
            NativeSolarMcParticleScene.Inputs.class.getClassLoader(),new Class<?>[]{NativeSolarMcParticleScene.Inputs.class},
            (proxy,method,arguments)->{throw new IllegalArgumentException("Actual bounds producer failed");});
        boolean rejected=false;try{first.sample(null,actual,failing);}catch(IllegalArgumentException expected){rejected=true;}
        require(rejected&&first.current()==moved,"An actual source error was swallowed or replaced with zero bounds");
        rejected=false;try{new NativeSolarParticleSampledBounds(null);}catch(NullPointerException expected){rejected=true;}
        require(rejected,"An allocation without real initial bounds was admitted");
        System.out.println("PARTICLE_TAIL_BOUNDS_PASS checks=6 detached_frames=101 actual_bounds_calls=1 pose_supplied=false GPU=false client=false");
    }
    private static void require(boolean value,String message){if(!value)throw new AssertionError(message);}
    private ParticleTailBoundsCheck(){}
}
