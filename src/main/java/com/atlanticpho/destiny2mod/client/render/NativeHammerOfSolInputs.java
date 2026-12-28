package com.atlanticpho.destiny2mod.client.render;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.*;
/** Actual selected subset; an absent native producer is never a generic zero. */
final class NativeHammerOfSolInputs {
 private static final Map<Integer,Set<Integer>> PARTICLES=new LinkedHashMap<>();
 private static NativeSolarObjectChannels.Row flightInput,flightOutput;
 private static final Map<Integer,Map<Integer,String>> BLOCKED_GROUPS=new LinkedHashMap<>(),BLOCKED_WORKS=new LinkedHashMap<>();
 static void install(NativeSolarSourceAssets assets)throws IOException{
  PARTICLES.clear();BLOCKED_GROUPS.clear();BLOCKED_WORKS.clear();JsonObject r=assets.parameter("hammer_of_sol_cast_held_selection").getAsJsonObject("runtime_executable_without_unknown_named_inputs");
  for(var e:Map.of("CAST_particle_work_indices",0x80C3D634,"HELD_particle_work_indices",0x80C33606).entrySet()){
   var set=new LinkedHashSet<Integer>();for(var v:r.getAsJsonArray(e.getKey()))set.add(v.getAsInt());PARTICLES.put(e.getValue(),set);
  }
  var contract=assets.parameter("hammer_of_sol_attack_inputs");var nativeFlight=contract.getAsJsonObject("flight_790d");
  var flightCode=HexFormat.of().parseHex(nativeFlight.get("bytecode").getAsString());var constants=new ArrayList<com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4>();
  for(var v:nativeFlight.getAsJsonArray("constant_bits")){var a=v.getAsJsonArray();if(a.size()!=4)throw new IOException("Original constant float4 bits required");constants.add(new com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4(hex(a.get(0).getAsString()),hex(a.get(1).getAsString()),hex(a.get(2).getAsString()),hex(a.get(3).getAsString())));}
  var baseline=nativeFlight.getAsJsonArray("baseline_bits");if(baseline.size()!=4)throw new IOException("Actual875C source baseline four lanes required");var flightBaseline=new float[4];for(int lane=0;lane<4;lane++){flightBaseline[lane]=Float.intBitsToFloat(hex(baseline.get(lane).getAsString()));if(!Float.isFinite(flightBaseline[lane]))throw new IOException("Authored875C baseline is nonfinite");}
  // No parameter messages are sent by this host. Both rows are fixed by the installed baseline.
  var transformed=NativeSolarGraphExpressions.evaluate(flightCode,constants,i->{
   if(i!=0)throw new IllegalStateException("Unselected own flight expression input");
   return flightBaseline;
  });
  flightInput=new NativeSolarObjectChannels.Row(0xD2163A00,bits(flightBaseline));
  flightOutput=new NativeSolarObjectChannels.Row(0x790D7C72,bits(transformed));
  var selection=contract.getAsJsonObject("runtime_selection");if(selection==null)throw new IOException("Own attack input/selection boundary missing");
  for(var v:selection.getAsJsonArray("particle_works")){var row=v.getAsJsonObject();int seq=hex(row.get("sequence").getAsString()),work=row.get("work").getAsInt();PARTICLES.computeIfAbsent(seq,k->new LinkedHashSet<>()).add(work);}
  PARTICLES.replaceAll((seq,works)->Set.copyOf(works));
  loadBlocks(selection,"blocked_groups","group",BLOCKED_GROUPS);if(selection.has("blocked_works"))loadBlocks(selection,"blocked_works","work",BLOCKED_WORKS);

 }
 private static int hex(String text){return Integer.parseUnsignedInt(text,16);}
 private static void loadBlocks(JsonObject root,String array,String index,Map<Integer,Map<Integer,String>> target)throws IOException{for(var v:root.getAsJsonArray(array)){var row=v.getAsJsonObject();int seq=hex(row.get("sequence").getAsString());String reason=row.get("reason").getAsString();if(reason.isBlank())throw new IOException("Source rejection must preserve actual missing producer");
  // This one recorded block was only a missing MC audio host. Its own pinned
  // Work6 is now installed; no unresolved native input or enhanced gate opens.
  if(array.equals("blocked_works")&&seq==0x80C3D668&&row.get(index).getAsInt()==0&&NativeTitanSuperAudio.supports(seq,0))continue;
  target.computeIfAbsent(seq,k->new LinkedHashMap<>()).put(row.get(index).getAsInt(),reason);}}
 static void append(NativeHammerOfSolPresentation.Phase phase,List<NativeSolarObjectChannels.Row> rows){
  if(phase.sequence==0x80C3D644||phase.sequence==0x80C3D65A||phase.sequence==0x80C3D664){
   // Exact basic item local event/reset and each own875C DCF instance.
   // Later native live messages are unknown; this MC host dispatches none.
   rows.add(new NativeSolarObjectChannels.Row(0xD18A18C0,com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4.broadcastBits(Float.floatToRawIntBits(0))));
   rows.add(new NativeSolarObjectChannels.Row(0x99C04C89,com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4.broadcastBits(Float.floatToRawIntBits(1))));
   rows.add(new NativeSolarObjectChannels.Row(0xDCF6345E,com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4.broadcastBits(Float.floatToRawIntBits(0))));
  }
  if(phase.sequence==0x80C3D664){
   var release=phase.cast.event(com.atlanticpho.destiny2mod.network.HammerOfSolLifecyclePacket.RELEASE,phase.ordinal);
   var contact=phase.cast.event(com.atlanticpho.destiny2mod.network.HammerOfSolLifecyclePacket.CONTACT,phase.ordinal);
   if(release==null||contact==null||release.projectileId()!=phase.projectileId||contact.projectileId()!=phase.projectileId)throw new IllegalStateException("Actual same-parent release/contact required for original elapsed predicate");
   float age=com.atlanticpho.destiny2mod.ability.NativeHammerOfSolFragmentSource.parentElapsed(release.serverTick(),contact.serverTick());
   rows.add(new NativeSolarObjectChannels.Row(0x0179D3CE,com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4.broadcastBits(Float.floatToRawIntBits(age))));
  }
  if(phase.sequence!=0x80C3D65A&&phase.sequence!=0x80C3D666)return;
  rows.add(flightInput);rows.add(flightOutput);
 }
 private static com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4 bits(float[] v){return new com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4(Float.floatToRawIntBits(v[0]),Float.floatToRawIntBits(v[1]),Float.floatToRawIntBits(v[2]),Float.floatToRawIntBits(v[3]));}
 static Map<Integer,String> blockedGroups(int sequence){return Map.copyOf(BLOCKED_GROUPS.getOrDefault(sequence,Map.of()));}
 static boolean admitParticle(int sequence,int work){return PARTICLES.getOrDefault(sequence,Set.of()).contains(work);}
 static boolean needsUnrecoveredInput(int sequence,int work){return sequence==0x80C3D634&&(work==28||work==29)||sequence==0x80C33606&&(work==2||work==5);}
 /** Preserve original table/flags/clock; the MC visual host admits only the
  * actual unconditional initial subtree instead of evaluating unknown state. */
 static JsonObject runtimeTimeline(JsonObject original){
  var data=original.deepCopy();int seq=Integer.parseUnsignedInt(data.get("sequence").getAsString(),16);
  if(seq==0x80C3D634){var root=data.getAsJsonArray("groups").get(0).getAsJsonObject();var children=new com.google.gson.JsonArray();
   // Work30 is the original unconditional root sound, independent from the
   // gated roaming/body branches. Preserve that own event beside initial G1.
   for(var v:root.getAsJsonArray("children")){int packed=v.getAsInt();if((packed&255)==0&&(packed>>>16)==1||packed==(30<<16|1))children.add(packed);}if(children.size()!=2)throw new IllegalStateException("Original initial G1/root audio child changed");root.add("children",children);
  }
  var groups=BLOCKED_GROUPS.getOrDefault(seq,Map.of());var works=BLOCKED_WORKS.getOrDefault(seq,Map.of());
  for(var v:data.getAsJsonArray("groups")){var group=v.getAsJsonObject();var children=new com.google.gson.JsonArray();if(!groups.containsKey(group.get("index").getAsInt()))for(var child:group.getAsJsonArray("children")){int packed=child.getAsInt();if((packed&255)==0? !groups.containsKey(packed>>>16):!works.containsKey(packed>>>16))children.add(packed);}group.add("children",children);}
  return data;
 }
 private NativeHammerOfSolInputs(){}
}
