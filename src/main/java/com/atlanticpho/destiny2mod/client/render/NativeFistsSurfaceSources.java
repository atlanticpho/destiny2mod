package com.atlanticpho.destiny2mod.client.render;
import java.util.*;
/** Fresh873F children: all19 actual wrappers/82 source Works and five exact
 * Work16 requests. Dynamic selection still requires the real top-root bitset. */
final class NativeFistsSurfaceSources {
    static final Set<Integer> SEQUENCES=Set.of(0x80D82443,0x80D860AB,0x80D8DD06,0x80D8DD07,0x80D8DD23,0x80D8DD44,0x80D8DD75,0x80D8DDCA,0x80D8DDE8,0x80D8DDEF,0x80D8DDF0,0x80D8DDF1,0x80D8DDF2,0x80D8DF38,0x80D8DF39,0x80D8DF3A,0x80D8DF3B,0x80D8E6AB,0x80D8E71C);
    private static final Map<Integer,List<Integer>> WRAPPERS=Map.ofEntries(Map.entry(0x80D86B04,List.of(0x80D82443)),Map.entry(0x80D8A06A,List.of(0x80D8E6AB)),Map.entry(0x80D8A0C4,List.of(0x80D8E71C)),Map.entry(0x80D8D5D8,List.of(0x80D8DF38)),Map.entry(0x80D8D5DB,List.of(0x80D8DF39)),Map.entry(0x80D8D5DE,List.of(0x80D8DF3A)),Map.entry(0x80D8D5E1,List.of(0x80D8DF3B)),Map.entry(0x80D8DB81,List.of(0x80D8DD07)),Map.entry(0x80D8DB84,List.of(0x80D8DD06)),Map.entry(0x80D8DE88,List.of(0x80D8DD23)),Map.entry(0x80D8DEAE,List.of(0x80D8DD44)),Map.entry(0x80D8DECD,List.of(0x80D8DD75)),Map.entry(0x80D8DEF3,List.of(0x80D8DDCA)),Map.entry(0x80D8DF22,List.of(0x80D8DDE8)),Map.entry(0x80D8DF26,List.of(0x80D8DDEF)),Map.entry(0x80D8DF29,List.of(0x80D8DDF0)),Map.entry(0x80D8DF2B,List.of(0x80D8DDF1)),Map.entry(0x80D8DF2D,List.of(0x80D8DDF2)),Map.entry(0x80D912B6,List.of(0x80D860AB)));
    private static final Map<Integer,Integer> GRAPHS=Map.ofEntries(Map.entry(0x80D86B04,0x80D8E5E7),Map.entry(0x80D8A06A,0x80D8E7A4),Map.entry(0x80D8A0C4,0x80D8E785),Map.entry(0x80D8D5D8,0x00000000),Map.entry(0x80D8D5DB,0x00000000),Map.entry(0x80D8D5DE,0x00000000),Map.entry(0x80D8D5E1,0x00000000),Map.entry(0x80D8DB81,0x00000000),Map.entry(0x80D8DB84,0x80D8EA81),Map.entry(0x80D8DE88,0x00000000),Map.entry(0x80D8DEAE,0x00000000),Map.entry(0x80D8DECD,0x00000000),Map.entry(0x80D8DEF3,0x00000000),Map.entry(0x80D8DF22,0x00000000),Map.entry(0x80D8DF26,0x80D8E785),Map.entry(0x80D8DF29,0x00000000),Map.entry(0x80D8DF2B,0x00000000),Map.entry(0x80D8DF2D,0x00000000),Map.entry(0x80D912B6,0x00000000));
    private static final List<NativeSolarWork16.Definition> WORK16=List.of(
        new NativeSolarWork16.Definition(0x80D8DD07,0,2912,2,new NativeSolarWork16.Reference(0xFFFFFFFF,0,0x7FFB8C0FF4810000L),0,new float[]{0,0,0,0},new float[]{0,0,0,1},0,0,1,1,null,List.of(),false),
        new NativeSolarWork16.Definition(0x80D8DDE8,1,7696,2,new NativeSolarWork16.Reference(0xFFFFFFFF,0,0x27DF6B00790F0000L),1,new float[]{0,0,0,0},new float[]{0,0,0,1},0,0,1,1,null,List.of(),false),
        new NativeSolarWork16.Definition(0x80D8DDF0,1,7824,2,new NativeSolarWork16.Reference(0xFFFFFFFF,0,0x27DF6B00790F0000L),1,new float[]{0,0,0,0},new float[]{0,0,0,1},0,0,1,1,null,List.of(),false),
        new NativeSolarWork16.Definition(0x80D8DDF1,3,5600,2,new NativeSolarWork16.Reference(0xFFFFFFFF,0,0x7E197AAA4B030000L),2,new float[]{0,0,0,0},new float[]{0,0,0,1},0,0,1,1,null,List.of(),false),
        new NativeSolarWork16.Definition(0x80D8DDF2,4,6768,2,new NativeSolarWork16.Reference(0xFFFFFFFF,0,0x27DF6B00790F0000L),1,new float[]{0,0,0,0},new float[]{0,0,0,1},0,0,1,1,null,List.of(),false));
    static List<Integer> sequences(int wrapper){return WRAPPERS.get(wrapper);}
    static boolean ownsWrapper(int wrapper){return WRAPPERS.containsKey(wrapper);}
    static int graph(int wrapper){return Objects.requireNonNull(GRAPHS.get(wrapper),"Unowned actual surface wrapper");}
    static NativeSolarWork16.Definition work16(int sequence,int work){
        for(int i=0;i<WORK16.size();i++){
            var s=WORK16.get(i);
            if(s.ownerResource()==sequence&&s.workIndex()==work)return s;
        }
        throw new IllegalArgumentException("Unowned source surface Work16");
    }
    private NativeFistsSurfaceSources(){}
}
