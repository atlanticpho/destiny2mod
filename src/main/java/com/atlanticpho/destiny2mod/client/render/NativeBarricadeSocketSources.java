package com.atlanticpho.destiny2mod.client.render;
import java.util.List;
final class NativeBarricadeSocketSources {
static final List<NativeSolarSockets.Definition> ALL=List.of(new NativeSolarSockets.Definition(0x80C37465,0x808081A9,0x811C9DC5,new NativeSolarSockets.PoseRequirement(1,-1,0),List.of(new NativeSolarSockets.Row(768,0,0,0x56688A66,NativeSolarWork33.Pose.fromBits(0x3F3504EE,0xB384C063,0xA8CBA58D,0x3F3504F7,0x3F7FFFFF,0x342EEF4B,0x3FB33332,0x3F7FFFFE)),new NativeSolarSockets.Row(816,0,0,0x71E8AA17,NativeSolarWork33.Pose.fromBits(0xBF800000,0xB46FDBC8,0x34400064,0x36C9777A,0x3F634C93,0x341B5282,0x3FA9F87A,0x3F7FFFFE)),new NativeSolarSockets.Row(864,0,0,0xD477036D,NativeSolarWork33.Pose.fromBits(0xBF800000,0xB46FDBC8,0x34400064,0x36C9777A,0x3F688F65,0x341EEADA,0x4002DACF,0x3F7FFFFE)))),
new NativeSolarSockets.Definition(0x80C37404,0x808081A9,0x811C9DC5,new NativeSolarSockets.PoseRequirement(1,-1,0),List.of(new NativeSolarSockets.Row(768,0,0,0x56688A66,NativeSolarWork33.Pose.fromBits(0x3F3504F3,0x333504F3,0x333504F3,0x3F3504F2,0x3F971F52,0x3C86E54A,0x3F0A7898,0x3F7FFFFE)),new NativeSolarSockets.Row(816,0,0,0x71E8AA17,NativeSolarWork33.Pose.fromBits(0x00000000,0x00000000,0x33800000,0x3F800000,0x3F618567,0x3C86E538,0x3F19465D,0x3F7FFFFE)),new NativeSolarSockets.Row(864,0,0,0xD477036D,NativeSolarWork33.Pose.fromBits(0xBF800000,0xB46FDBDB,0x3440003E,0x367AEEF4,0x3E3307B3,0x32F33333,0x3F72A377,0x3F7FFFFE)))));
static NativeSolarSockets.Definition require(int s){
        for(int i=0;i<ALL.size();i++){
            var row=ALL.get(i);
            if(row.componentTag()==s)return row;
        }
        throw new java.util.NoSuchElementException();
    }
}
