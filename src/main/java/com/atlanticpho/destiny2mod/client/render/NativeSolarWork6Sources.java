package com.atlanticpho.destiny2mod.client.render;

import java.util.List;

/** Typed original13-work audio inventory; source-only and unregistered. */
final class NativeSolarWork6Sources {
    private NativeSolarWork6Sources() {}
    static final List<NativeSolarWork6.Definition> ALL = List.of(
        new NativeSolarWork6.Definition(0x80C35721,0,5392,0x80D4B159,0xA4367BC2,0x04C1553A,List.of(new NativeSolarWork6.Route(10672,0,0x811C9DC5)),List.of(new NativeSolarWork6.Parameter(5536,0xE729F6E8,1), new NativeSolarWork6.Parameter(5608,0xDC44E70B,2))),
        new NativeSolarWork6.Definition(0x80C3474C,0,3488,0x80D4AD48,0xC063301A,0x811C9DC5,List.of(new NativeSolarWork6.Route(3936,0,0x811C9DC5)),List.of(new NativeSolarWork6.Parameter(3632,0xE729F6E8,2))),
        new NativeSolarWork6.Definition(0x80C357D6,0,19376,0x80D4B215,0x14C7CB8F,0xE91B2915,List.of(new NativeSolarWork6.Route(45456,0,0x811C9DC5)),List.of(new NativeSolarWork6.Parameter(19520,0xE729F6E8,0), new NativeSolarWork6.Parameter(19592,0xDC44E70B,1))),
        new NativeSolarWork6.Definition(0x80C357D6,48,44616,0x80D4B206,0xF4227C96,0x811C9DC5,List.of(new NativeSolarWork6.Route(45456,0,0x811C9DC5)),List.of(new NativeSolarWork6.Parameter(44752,0xE729F6E8,0), new NativeSolarWork6.Parameter(44824,0xDC44E70B,1))),
        new NativeSolarWork6.Definition(0x80A5B717,0,4408,0x80A61C52,0x9BEA1F96,0xC4F14596,List.of(new NativeSolarWork6.Route(7376,2,0x6DFE676D)),List.of()),
        new NativeSolarWork6.Definition(0x80A5B715,0,3136,0x80A61C4F,0x4E72CF73,0x9FC53EB1,List.of(new NativeSolarWork6.Route(3376,9,0x811C9DC5)),List.of()),
        new NativeSolarWork6.Definition(0x80C3106B,0,4616,0x80A61C52,0x9BEA1F96,0xC4F14596,List.of(new NativeSolarWork6.Route(7584,2,0x6DFE676D)),List.of()),
        new NativeSolarWork6.Definition(0x80C3109E,6,15416,0x80D48625,0xB8B624DB,0xC3AAA1B9,List.of(new NativeSolarWork6.Route(20096,9,0x811C9DC5)),List.of()),
        new NativeSolarWork6.Definition(0x80C33EC2,0,2960,0x80D4B529,0xD603CDBC,0x56D6A210,List.of(new NativeSolarWork6.Route(3488,0,0x811C9DC5)),List.of(new NativeSolarWork6.Parameter(3104,0xE729F6E8,0), new NativeSolarWork6.Parameter(3176,0xDC44E70B,1))),
        new NativeSolarWork6.Definition(0x80C310A7,0,4408,0x80A61C52,0x9BEA1F96,0xC4F14596,List.of(new NativeSolarWork6.Route(7376,2,0x6DFE676D)),List.of()),
        new NativeSolarWork6.Definition(0x80C3115E,9,17144,0x80D48622,0xD25BE6C1,0x811C9DC5,List.of(new NativeSolarWork6.Route(40560,9,0x811C9DC5)),List.of()),
        new NativeSolarWork6.Definition(0x80C3115E,20,22952,0x80D4861F,0x5355CB33,0x811C9DC5,List.of(new NativeSolarWork6.Route(40528,0,0x811C9DC5)),List.of()),
        new NativeSolarWork6.Definition(0x80C3115E,33,34408,0x80D4861F,0x5355CB33,0x811C9DC5,List.of(new NativeSolarWork6.Route(40528,0,0x811C9DC5)),List.of()));
    static NativeSolarWork6.Definition require(int sequence, int work) {
        for(int i=0;i<ALL.size();i++){
            var x=ALL.get(i);
            if(x.sequence() == sequence && x.workIndex() == work)return x;
        }
        throw new IllegalArgumentException("Unknown original sound work");
    }
}
