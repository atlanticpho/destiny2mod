package com.atlanticpho.destiny2mod.client.render;
import java.util.List;
/** All actual Fists contact-child sources, with original cylinder and literal creation inputs. */
final class NativeFistsContactSources {
    record Creation(int key,int[] originalValueBits){Creation{originalValueBits=originalValueBits.clone();}}
    record Actor(int originalChildOffset,int wrapper,int originalSelector){}
    record Source(int sequence,int work,int originalOffset,int feedbackResource,float feedbackScale178,int frameSelector,float radius,float length,float split,int C8BoundInput,List<Creation> creation,List<Actor> actors){Source{creation=List.copyOf(creation);actors=List.copyOf(actors);}}
    static final List<Source> ALL=List.of(
        new Source(0x80C3B94E,1,6000,0x80C3A64A,Float.intBitsToFloat(0x40400000),1,Float.intBitsToFloat(0x40E00000),Float.intBitsToFloat(0x40A00000),Float.intBitsToFloat(0x3E99999A),1,List.of(),List.of(new Actor(9528,0x80C3A390,145))),
        new Source(0x80C3B94E,2,10768,0xFFFFFFFF,Float.intBitsToFloat(0x00000000),1,Float.intBitsToFloat(0x41000000),Float.intBitsToFloat(0x40A00000),Float.intBitsToFloat(0x3E99999A),-1,List.of(new Creation(0x4A1485CB,new int[]{0x3FC00000,0x3FC00000,0x3FC00000,0x3FC00000})),List.of(new Actor(13224,0x80C3A128,145))),
        new Source(0x80C3B954,1,5216,0x80C3A8D9,Float.intBitsToFloat(0x40400000),0,Float.intBitsToFloat(0x40D00000),Float.intBitsToFloat(0x41000000),Float.intBitsToFloat(0x3E99999A),-1,List.of(),List.of(new Actor(7880,0x80C2EB2D,145))),
        new Source(0x80C3B9B0,27,34224,0x80C3A64A,Float.intBitsToFloat(0x40400000),0,Float.intBitsToFloat(0x40C00000),Float.intBitsToFloat(0x40D00000),Float.intBitsToFloat(0x3F266666),-1,List.of(),List.of(new Actor(36824,0x80C3A390,145))),
        new Source(0x80C3B9B0,47,47744,0x80C3A64A,Float.intBitsToFloat(0x40400000),0,Float.intBitsToFloat(0x40C00000),Float.intBitsToFloat(0x40D00000),Float.intBitsToFloat(0x3F266666),-1,List.of(),List.of(new Actor(50344,0x80C3A390,145))),
        new Source(0x80C3B9B0,67,61264,0x80C3A64A,Float.intBitsToFloat(0x40400000),0,Float.intBitsToFloat(0x40C00000),Float.intBitsToFloat(0x40D00000),Float.intBitsToFloat(0x3F266666),-1,List.of(),List.of(new Actor(63864,0x80C3A390,145))));
    static Source require(int sequence,int work){
        for(int i=0;i<ALL.size();i++){
            var s=ALL.get(i);
            if(s.sequence()==sequence&&s.work()==work)return s;
        }
        throw new IllegalArgumentException("Not an original Fists Work29 source");
    }
    private NativeFistsContactSources(){}
}
