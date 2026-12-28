package com.atlanticpho.destiny2mod.client.render;
import java.util.List;
import static com.atlanticpho.destiny2mod.client.render.NativeSolarWork29PresentationConditions.*;
/** Generated from the six original Work29 source groups. Unregistered. */
final class NativeSolarWork29PresentationConditionSources {
    private NativeSolarWork29PresentationConditionSources() {}
    // Constant authored trees. Entity, parent and tag reads stay in Queries at evaluation time.
    private static final List<Source> SOURCES = List.of(
            new Source(0x80C3576A,0,new Group(6224,0,List.of(new Row(7680,false,new Reference(7704,0x80C3A589,new Group(8,0,List.of(new Row(64,false,new Group(88,1,List.of(new Row(144,false,new Group(184,0,List.of(new Row(240,false,new TypeMask(276,0x0005B9FC)),new Row(256,true,new HasParent(284))))),new Row(160,false,new Group(296,0,List.of(new Row(352,false,new TypeMask(388,0x0001B000)),new Row(368,false,new HasParent(396))))))))))))))),
            new Source(0x80C359DC,0,new Group(7248,0,List.of(new Row(8704,false,new Reference(8744,0x80C3A589,new Group(8,0,List.of(new Row(64,false,new Group(88,1,List.of(new Row(144,false,new Group(184,0,List.of(new Row(240,false,new TypeMask(276,0x0005B9FC)),new Row(256,true,new HasParent(284))))),new Row(160,false,new Group(296,0,List.of(new Row(352,false,new TypeMask(388,0x0001B000)),new Row(368,false,new HasParent(396)))))))))))),new Row(8720,false,new Tags(8776,9012,new int[]{0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x80000002,0x00000200,0x00000000,0x00000000,0x00000000},new int[]{0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x5FFFF000,0x6D6FEFFD,0x00001D5F,0x00000000,0x00000000,0x00000000},false,false))))),
            new Source(0x80C359DC,1,new Group(11360,0,List.of(new Row(12816,false,new Reference(12856,0x80C3A589,new Group(8,0,List.of(new Row(64,false,new Group(88,1,List.of(new Row(144,false,new Group(184,0,List.of(new Row(240,false,new TypeMask(276,0x0005B9FC)),new Row(256,true,new HasParent(284))))),new Row(160,false,new Group(296,0,List.of(new Row(352,false,new TypeMask(388,0x0001B000)),new Row(368,false,new HasParent(396)))))))))))),new Row(12832,false,new Tags(12888,13124,new int[]{0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x5FFFF000,0x6D6FEFFD,0x00001D5F,0x00000000,0x00000000,0x00000000},new int[]{0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x00000000,0x80000002,0x00000200,0x00000000,0x00000000,0x00000000},false,false))))),
            new Source(0x80C357D6,22,new Group(30992,0,List.of(new Row(32304,false,new Reference(32328,0x80C3C554,new Group(8,0,List.of(new Row(64,false,new Group(88,1,List.of(new Row(144,false,new Group(184,0,List.of(new Row(240,false,new TypeMask(276,0x0001B000)),new Row(256,false,new HasParent(284))))),new Row(160,true,new HasParent(292)))))))))))),
            new Source(0x80C3115E,21,new Group(23120,0,List.of(new Row(24576,false,new Reference(24600,0x80C3B986,new Group(8,0,List.of(new Row(64,false,new Group(88,1,List.of(new Row(144,false,new Group(184,0,List.of(new Row(240,false,new TypeMask(276,0x00018000)),new Row(256,false,new HasParent(284))))),new Row(160,true,new HasParent(292)))))))))))),
            new Source(0x80C3115E,34,new Group(34576,0,List.of(new Row(36032,false,new Reference(36056,0x80C3B986,new Group(8,0,List.of(new Row(64,false,new Group(88,1,List.of(new Row(144,false,new Group(184,0,List.of(new Row(240,false,new TypeMask(276,0x00018000)),new Row(256,false,new HasParent(284))))),new Row(160,true,new HasParent(292)))))))))))));

    static int prepare() { return SOURCES.size(); }

    static Source require(int sequence, int work) {
        for (int i = 0; i < SOURCES.size(); i++) {
            Source source = SOURCES.get(i);
            if (source.sequence() == sequence && source.work() == work) return source;
        }
        throw new IllegalArgumentException("Unowned presentation predicate");
    }
}
