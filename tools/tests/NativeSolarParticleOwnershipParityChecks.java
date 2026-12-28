package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import java.nio.file.*;
import java.util.*;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Run against both frozen pre-change classes and production output. Exercises
 * snapshot isolation, private transform writes/import precedence, endpoint owner
 * changes and GPU age edge cases; optionally writes raw values for side-by-side comparison. */
public final class NativeSolarParticleOwnershipParityChecks {
    private static final StringBuilder result=new StringBuilder();
    private static int checks;
    private static void check(boolean ok){checks++;if(!ok)throw new AssertionError("Ownership check "+checks);}
    private static NativeSolarParticleCpu.Transform transform(int value){
        return new NativeSolarParticleCpu.Transform(new float[]{value,value+1,value+2,1},new float[]{0,0,0,1});
    }
    private static void capture(Map<Integer,NativeSolarParticleCpu.Transform> values){
        for(int key:new TreeSet<>(values.keySet())){
            result.append(key).append(':');for(float f:values.get(key).position())result.append(Float.floatToRawIntBits(f)).append(',');
        }result.append(';');
    }
    public static void main(String[] args)throws Exception {
        Path root=Path.of(args[0]);ResourceProvider provider=location->{Path path=root.resolve(location.getNamespace()).resolve(location.getPath());
            return Files.isRegularFile(path)?Optional.of(new Resource(null,()->Files.newInputStream(path))):Optional.empty();};
        var assets=NativeSolarSourceAssets.read(provider);
        var cpu=assets.cpu("80C3D7FB");var emitter=cpu.newState(1,Map.of(),Map.of(0,transform(1)));
        var first=emitter.allocateMcRecord(2,emitter.originalTransforms());
        var sibling=emitter.allocateMcRecord(3,emitter.originalTransforms());
        var saved=first.originalTransforms();
        first.supplyOriginalTransform(1,transform(10));first.supplyOriginalTransform(0,transform(11));
        check(sibling.originalTransform(1)==null&&emitter.originalTransform(1)==null);
        first.importOriginalTransforms(emitter);
        check(first.originalTransform(1).position()[0]==10&&first.originalTransform(0).position()[0]==1);
        emitter.supplyOriginalTransform(0,transform(20));
        check(first.originalTransform(0).position()[0]==1&&saved.get(0).position()[0]==1);
        var endpoint=first.allocateMcRecord(4,first.originalTransforms());
        endpoint.importOriginalTransforms(emitter);
        check(endpoint.originalTransform(1).position()[0]==10&&endpoint.originalTransform(0).position()[0]==20);
        var other=cpu.newState(9,Map.of(),Map.of(99,transform(99)));
        var expected=new HashMap<>(first.originalTransforms());var random=new Random(7731);
        for(int step=0;step<500;step++){
            int slot=random.nextInt(24);var value=transform(step);
            if(step%3==0){emitter.supplyOriginalTransform(slot,value);}
            else {first.supplyOriginalTransform(slot,value);expected.put(slot,value);}
            if(step%5==0){var parent=step%10==0?other:emitter;first.importOriginalTransforms(parent);expected.putAll(parent.originalTransforms());}
            var actual=first.originalTransforms();check(actual.keySet().equals(expected.keySet()));
            for(int key:expected.keySet())check(Arrays.equals(actual.get(key).position(),expected.get(key).position()));
            capture(actual);
        }
        capture(saved);check(saved.size()==1&&saved.get(0).position()[0]==1);
        var sourceMath=new NativeSolarFloatMath(Path.of(args[1]));var math=new NativeSolarOriginalMath(sourceMath);
        var inputs=new NativeSolarParticleCpu.Inputs(Map.of(),Map.of(),Map.of(),sourceMath);
        var view=new NativeSolarParticleAttributes.View(new float[4],new float[]{0,0,1,0});
        var pose=new NativeSolarWork33.Pose(new float[]{0,0,0,1},new float[]{0,0,0,1});
        java.lang.reflect.Method fast=null;
        try{fast=NativeSolarParticleRecordUpdate.class.getDeclaredMethod("advanceGpu",NativeSolarParticleCpu.State.class,NativeSolarParticleRecordUpdate.Source.class,float.class,boolean.class,int.class,int.class);}
        catch(NoSuchMethodException baseline){}
        float[] lifetimes={-1,0,Float.intBitsToFloat(0x38D1B716),Float.intBitsToFloat(0x38D1B717),.25f,1,Float.POSITIVE_INFINITY,Float.NaN};
        for(String tag:List.of("80C3D85B","80C346D3")){
            var gpu=assets.cpu(tag);check(gpu.descriptorBank(42)==0||gpu.descriptorBank(42)==1);
            for(int mode:new int[]{0,1,2,3,4,6})for(float life:lifetimes)for(boolean active:new boolean[]{false,true})for(int index=0;index<2;index++){
                var state=gpu.newState(1,Map.of(),Map.of());state.originalDescriptorScalar(42,.25f);
                var source=new NativeSolarParticleRecordUpdate.Source(0,0,mode,0,life);
                for(float delta:new float[]{0,.016f,.1f,1}){
                    if(fast!=null)fast.invoke(null,state,source,delta,active,index,2);
                    else NativeSolarParticleRecordUpdate.advance(state,source,new NativeSolarParticleRecordUpdate.Context(delta,pose,null,view,1,active,index,2,true),inputs,math);
                    result.append(Float.floatToRawIntBits(state.originalUncheckedScalar(42))).append(',');checks++;
                }
            }
        }
        var packed=NativeSolarParticleTransformPack.pack(List.of(pose),1,new short[]{2,1},1,Set.of());
        for(float f:packed.transformsCb9())result.append(Float.floatToRawIntBits(f)).append(',');
        for(float f:packed.locationCb10())result.append(Float.floatToRawIntBits(f)).append(',');
        if(args.length>2)Files.writeString(Path.of(args[2]),result);
        System.out.println("PASS checks="+checks+" valuesLength="+result.length());
    }
}
