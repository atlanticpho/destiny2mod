package com.atlanticpho.destiny2mod.client.render;
import java.util.*;
public final class NativeRenderBindingsChecks {
 static int checks;
 static void check(boolean ok,String msg){checks++;if(!ok)throw new AssertionError(msg);}
 static void immutable(Runnable change){try{change.run();throw new AssertionError("mutable bindings");}catch(UnsupportedOperationException expected){checks++;}}
 public static void main(String[] args){
  var input=new HashMap<String,Integer>();input.put("shared",1);input.put("replaced",2);
  var changes=new HashMap<String,Integer>();changes.put("replaced",3);changes.put("pass",4);
  var first=NativeRenderBindings.overlay(input,changes);input.put("shared",90);changes.put("pass",91);
  check(first.equals(Map.of("shared",1,"replaced",3,"pass",4)),"Published input aliases a mutable builder");
  check(first.size()==3,"Duplicate key counted twice");check(NativeRenderBindings.snapshot(first)==first,"Snapshot flattened existing frame");
  var next=NativeRenderBindings.overlay(first,Map.of("replaced",7,"next",8));
  check(first.get("replaced")==3&&next.get("replaced")==7,"Pass changes crossed ownership");
  check(new HashMap<>(next).equals(Map.of("shared",1,"replaced",7,"pass",4,"next",8)),"Layer enumeration disagrees with lookup");
  immutable(()->first.put("new",1));immutable(()->first.remove("shared"));immutable(()->first.entrySet().iterator().next().setValue(2));
  var borrowed=NativeRenderBindings.duringBind(input,changes);
  check(borrowed.get("shared")==90&&borrowed.get("replaced")==3,"Dispatch override precedence");
  var frozen=NativeRenderBindings.snapshot(borrowed);
  input.clear();changes.clear();
  check(frozen.equals(Map.of("shared",90,"replaced",3,"pass",91)),"Borrowed maps escaped dispatch");
  var values=Map.of("a",new float[]{1,2,3,4});var resources=Map.<String,Object>of("a","owned");
  var buffers=NativeRenderBindings.overlay(values,Map.of("b",new float[]{5}));
  var actual=new NativeSolarMcParticleRenderer.Inputs(buffers,buffers,resources,new NativeSolarOwnedMaterialBindings.OriginalMaterialCBuffer(true,0));
  check(actual.scalars()==buffers&&actual.buffers()==buffers,"Inputs flattened immutable binding layers");
  var probe=java.nio.ByteBuffer.allocate(112).order(java.nio.ByteOrder.LITTLE_ENDIAN);
  for(int i=0;i<25;i++)probe.putFloat(i*4,3*i+.25f);
  for(float scale:new float[]{1f,2f,.75f}){
   var rows=NativeSolarLightGridFrame.probeRows(probe,scale);
   check(rows.size()==10,"grid scope shape");
   for(int i=0;i<25;i++){
    var row=rows.get(i<20?"96:"+(i/4)+":vec4":"96:"+i+":float");
    float value=probe.getFloat(4*i);
    if((i<8&&i%4<3)||(i>=16&&i<20)||i>=23)value/=scale;
    if(i<20)check(row[i%4]==value,"vector scale");
    else for(float v:row)check(v==value,"scalar replication");
   }
  }
  var rows=NativeSolarLightGridFrame.probeRows(probe,1f);
  var constants=new float[]{1,2,3,4};
  var light=new NativeSolarMcLightFrame.Frame(List.of(),probe,null,constants,rows,Map.of("C_cb3",constants));
  var combined=light.withLights(List.of());
  rows.get("96:22:float")[0]=32;probe.putFloat(88,-1);constants[0]=9;
  combined.gridConstantBuffer()[0]=50;combined.gridScalars().get("96:22:float")[0]=10;
  check(light.gridConstantBuffer()[0]==1 && combined.gridFrameBuffers().get("C_cb3")[0]==1,"buffer escaped");
  check(light.gridScalars().get("96:22:float")[0]==66.25f && combined.probe96().getFloat(88)==66.25f,"probe escaped");
  check(combined.scalarsForBinding()==light.scalarsForBinding()&&combined.buffersForBinding()==light.buffersForBinding(),"duplicated frame");
  check(combined.probe96().isReadOnly(),"probe writable");
  System.out.println("PASS NativeRenderBindingsChecks: "+checks+" checks");
 }
}
