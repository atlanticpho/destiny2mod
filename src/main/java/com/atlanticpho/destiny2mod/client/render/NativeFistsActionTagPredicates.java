package com.atlanticpho.destiny2mod.client.render;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;
/** Four exact current Fists91FD/976E predicates. Actual tags are host inputs,
 * not empty manufactured state; source's own query-miss branch is explicit. */
final class NativeFistsActionTagPredicates {
    record Source(int sequence,int group,int offset,ByteBuffer mask) {
  Source(int sequence,int group,int offset,byte[] bytes){this(sequence,group,offset,ByteBuffer.wrap(bytes).asReadOnlyBuffer().order(ByteOrder.LITTLE_ENDIAN));}
 }
    static final List<Source> ALL=List.of(
        new Source(0x80A5BA8C,4,4784,hex("0000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000004000000000000000000000000000000001000000")),
        new Source(0x80A5BA8C,5,5032,hex("0000000000000000000000000000000000000000000000000000000000000000000000000000000040000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000010000")),
        new Source(0x80A5BA87,14,7624,hex("0000000000000000000000000000000000000000000000000000000000000000000000000000000000000002000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000010000")),
        new Source(0x80A5BA8A,1,2808,hex("0000000000000000000000000000000000000000000000000000000000000000000000000000000000000002000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000010000")));
    /** Original storage and an MC identity correspondence are distinct domains.
     * The MC branch contains only the two labels actually consumed by these masks;
     * it has no manufactured native977A query result or native tag buffers. */
    record ActualTags(int actualSourceActor,boolean actual977AQueryPresent,int[] component30,int[] component68,int[] definition68,
                      java.util.Map<Integer,Boolean> exactMCIdentityLabels) {
        ActualTags(int actor,boolean query,int[] c30,int[] c68,int[] d68){this(actor,query,c30,c68,d68,java.util.Map.of());}
        ActualTags {exactMCIdentityLabels=java.util.Map.copyOf(exactMCIdentityLabels);
            if(exactMCIdentityLabels.isEmpty()){
                component30=component30.clone();component68=component68.clone();definition68=definition68.clone();
                if(component30.length!=14||component68.length!=14||definition68.length!=14)throw new IllegalArgumentException("Actual977A tag buffer shape");
            } else if(actual977AQueryPresent||component30!=null||component68!=null||definition68!=null
                    ||!exactMCIdentityLabels.keySet().equals(java.util.Set.of(326,345)))throw new IllegalArgumentException("Different actual MC consumed-label domain");
        }
        static ActualTags actualMCIdentity(int actor,boolean vexSwarm,boolean enforcer){
            return new ActualTags(actor,false,null,null,null,java.util.Map.of(326,vexSwarm,345,enforcer));
        }
    }
    static boolean test(int sequence,int group,NativeSolarSourceGroup.Predicate predicate,ActualTags actual) {
        if(actual.actualSourceActor()==-1)return false;
        if(predicate.mode()==255)return true;
  for(var row:ALL)if(row.sequence()==sequence&&row.group()==group){
   var mask=row.mask();
   if(mask.get(112)==0&&!intersects(mask,0,actual))return false;
   return mask.get(113)!=0||!intersects(mask,56,actual);
  }
  throw new IllegalArgumentException("Foreign Fists source tag predicate");
 }
 private static boolean intersects(ByteBuffer mask,int at,ActualTags actual){
        if(!actual.exactMCIdentityLabels().isEmpty()){
            for(var label:actual.exactMCIdentityLabels().entrySet()){
    int i=label.getKey();
    if(label.getValue()&&(mask.getInt(at+4*(i/32))&(1<<(i%32)))!=0)return true;
   }
   return false;
        }
        if(!actual.actual977AQueryPresent())return false;
        for(int i=0;i<14;i++)if((mask.getInt(at+4*i)&(actual.component30()[i]|actual.component68()[i]|actual.definition68()[i]))!=0)return true;
        return false;
    }
    private static byte[] hex(String value){return HexFormat.of().parseHex(value);}
    private NativeFistsActionTagPredicates(){}
}
