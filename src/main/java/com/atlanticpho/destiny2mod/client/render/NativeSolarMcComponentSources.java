package com.atlanticpho.destiny2mod.client.render;
import java.util.List;
/** Locked actual Work27/29 component source; MC recipient adaptation is separate. */
final class NativeSolarMcComponentSources {
record Source(int tag,int selectorC0,int scalar14Bits,int scalar18Bits,List<Integer> feedback,int payloadCount) {}
static Source require(int tag){return switch(tag){
case 0x80C3BA46 -> COMP_80C3BA46;
case 0x80C3BA47 -> COMP_80C3BA47;
case 0x80C3BA48 -> COMP_80C3BA48;
case 0x80C3BA49 -> COMP_80C3BA49;
case 0x80C3BA4A -> COMP_80C3BA4A;
case 0x80C3BA4B -> COMP_80C3BA4B;
case 0x80C3BA4C -> COMP_80C3BA4C;
case 0x80C3BA4D -> COMP_80C3BA4D;
case 0x80C3BA4E -> COMP_80C3BA4E;
case 0x80C3BA4F -> COMP_80C3BA4F;
case 0x80C3BA50 -> COMP_80C3BA50;
case 0x80C3BA51 -> COMP_80C3BA51;
case 0x80C3BA52 -> COMP_80C3BA52;
case 0x80C3BA53 -> COMP_80C3BA53;
case 0x80C3BA7C -> COMP_80C3BA7C;
case 0x80C3BA7D -> COMP_80C3BA7D;
case 0x80A5A782 -> COMP_80A5A782;
case 0x80C32939 -> COMP_80C32939;
case 0x80C3293A -> COMP_80C3293A;
case 0x80C3BA3D -> COMP_80C3BA3D;
case 0x80C3BA3E -> COMP_80C3BA3E;
default -> throw new IllegalArgumentException("Unowned MC component effect");
};}
private NativeSolarMcComponentSources(){}

    private static final Source COMP_80C3BA46=new Source(0x80C3BA46,0,0x40400000,0x40400000,List.of(),0);
    private static final Source COMP_80C3BA47=new Source(0x80C3BA47,0,0x40A00000,0x40A00000,List.of(),0);
    private static final Source COMP_80C3BA48=new Source(0x80C3BA48,0,0x41200000,0x41200000,List.of(),0);
    private static final Source COMP_80C3BA49=new Source(0x80C3BA49,0,0x41700000,0x41700000,List.of(),0);
    private static final Source COMP_80C3BA4A=new Source(0x80C3BA4A,0,0x41A00000,0x41A00000,List.of(),0);
    private static final Source COMP_80C3BA4B=new Source(0x80C3BA4B,0,0x41F00000,0x41F00000,List.of(),0);
    private static final Source COMP_80C3BA4C=new Source(0x80C3BA4C,0,0x42200000,0x42200000,List.of(),0);
    private static final Source COMP_80C3BA4D=new Source(0x80C3BA4D,0,0x42340000,0x42340000,List.of(),0);
    private static final Source COMP_80C3BA4E=new Source(0x80C3BA4E,0,0x42480000,0x42480000,List.of(),0);
    private static final Source COMP_80C3BA4F=new Source(0x80C3BA4F,0,0x42700000,0x42700000,List.of(),0);
    private static final Source COMP_80C3BA50=new Source(0x80C3BA50,0,0x428C0000,0x428C0000,List.of(),0);
    private static final Source COMP_80C3BA51=new Source(0x80C3BA51,0,0x42A00000,0x42A00000,List.of(),0);
    private static final Source COMP_80C3BA52=new Source(0x80C3BA52,0,0x42B40000,0x42B40000,List.of(),0);
    private static final Source COMP_80C3BA53=new Source(0x80C3BA53,0,0x3F800000,0x3F800000,List.of(),0);
    private static final Source COMP_80C3BA7C=new Source(0x80C3BA7C,0,0x40400000,0x40400000,List.of(0x80C3A6CF),0);
    private static final Source COMP_80C3BA7D=new Source(0x80C3BA7D,0,0x40400000,0x40400000,List.of(0x80C3A6CF),0);
    private static final Source COMP_80A5A782=new Source(0x80A5A782,0,0x00000000,0x41A00000,List.of(0x80C3A71D),3);
    private static final Source COMP_80C32939=new Source(0x80C32939,0,0x42480000,0x42480000,List.of(),3);
    private static final Source COMP_80C3293A=new Source(0x80C3293A,0,0x42200000,0x42200000,List.of(),3);
    private static final Source COMP_80C3BA3D=new Source(0x80C3BA3D,0,0x437A0000,0x437A0000,List.of(0x80C3A4E8),4);
    private static final Source COMP_80C3BA3E=new Source(0x80C3BA3E,0,0x42700000,0x42F00000,List.of(0x80C3A4E8),4);
}
