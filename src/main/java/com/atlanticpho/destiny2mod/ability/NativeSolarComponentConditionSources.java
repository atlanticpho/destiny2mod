package com.atlanticpho.destiny2mod.ability;

import java.util.List;
import com.atlanticpho.destiny2mod.ability.NativeSolarComponentRoot.*;

/** Original owned/player/conditional-target component condition tables. Source-only. */
public final class NativeSolarComponentConditionSources {
    private NativeSolarComponentConditionSources() {}
    private static final java.util.Map<Integer,Definition> TABLE=build();
    public static int prepare() { return TABLE.size(); }
    public static Definition require(int component) {
        Definition result=TABLE.get(component);
        if(result==null)throw new IllegalArgumentException("Original component condition table is absent");
        return result;
    }
    private static java.util.Map<Integer,Definition> build() {
        var rows=new java.util.HashMap<Integer,Definition>();
        rows.put(0x80C3474B,new Definition(0x80C3474B,List.of()));
        rows.put(0x80C3474C,new Definition(0x80C3474C,List.of()));
        rows.put(0x80C3474F,new Definition(0x80C3474F,List.of()));
        rows.put(0x80A5A74B,new Definition(0x80A5A74B,List.of()));
        rows.put(0x80C3A64F,new Definition(0x80C3A64F,List.of()));
        rows.put(0x80C3A8C9,new Definition(0x80C3A8C9,List.of()));
        rows.put(0x80C3A2E6,new Definition(0x80C3A2E6,List.of()));
        rows.put(0x80A5A672,new Definition(0x80A5A672,List.of()));
        rows.put(0x80C34750,new Definition(0x80C34750,List.of()));
        rows.put(0x80C30922,new Definition(0x80C30922,List.of(new Condition(List.of()))));
        rows.put(0x80C30946,new Definition(0x80C30946,List.of(new Condition(List.of()))));
        rows.put(0x80C356F5,new Definition(0x80C356F5,List.of()));
        rows.put(0x80A5A754,new Definition(0x80A5A754,List.of()));
        rows.put(0x80A5A755,new Definition(0x80A5A755,List.of()));
        rows.put(0x80C3A1A0,new Definition(0x80C3A1A0,List.of()));
        rows.put(0x80C3A1B3,new Definition(0x80C3A1B3,List.of()));
        rows.put(0x80C35721,new Definition(0x80C35721,List.of()));
        rows.put(0x80C3D36E,new Definition(0x80C3D36E,List.of(new Condition(List.of()))));
        rows.put(0x80C311B2,new Definition(0x80C311B2,List.of()));
        rows.put(0x80C35723,new Definition(0x80C35723,List.of()));
        rows.put(0x80C3727A,new Definition(0x80C3727A,List.of()));
        rows.put(0x80A5B72D,new Definition(0x80A5B72D,List.of()));
        rows.put(0x80C35726,new Definition(0x80C35726,List.of()));
        rows.put(0x80C3A7CA,new Definition(0x80C3A7CA,List.of()));
        rows.put(0x80C3576A,new Definition(0x80C3576A,List.of()));
        rows.put(0x80C3576B,new Definition(0x80C3576B,List.of()));
        rows.put(0x80C3727E,new Definition(0x80C3727E,List.of()));
        rows.put(0x80C3339C,new Definition(0x80C3339C,List.of(new Condition(List.of()))));
        rows.put(0x80C3339D,new Definition(0x80C3339D,List.of(new Condition(List.of()))));
        rows.put(0x80C333C1,new Definition(0x80C333C1,List.of()));
        rows.put(0x80C372BE,new Definition(0x80C372BE,List.of(new Condition(List.of()))));
        rows.put(0x80C333C5,new Definition(0x80C333C5,List.of()));
        rows.put(0x80C2FEB2,new Definition(0x80C2FEB2,List.of()));
        rows.put(0x80C359DC,new Definition(0x80C359DC,List.of(new Condition(List.of(new Pair(0x6ED9E9EF,0xE6BBD7C8))),new Condition(List.of(new Pair(0x6ED9E9EF,0x871AC0EA))),new Condition(List.of(new Pair(0x6ED9E9EF,0xBA7B60B2))),new Condition(List.of(new Pair(0x6ED9E9EF,0xA776C5B6))))));
        rows.put(0x80C30E65,new Definition(0x80C30E65,List.of()));
        rows.put(0x80C3A8AD,new Definition(0x80C3A8AD,List.of()));
        rows.put(0x80C3A79B,new Definition(0x80C3A79B,List.of()));
        rows.put(0x80C31065,new Definition(0x80C31065,List.of()));
        rows.put(0x80C31066,new Definition(0x80C31066,List.of()));
        rows.put(0x80C3BA55,new Definition(0x80C3BA55,List.of()));
        rows.put(0x80C31067,new Definition(0x80C31067,List.of()));
        rows.put(0x80C3564A,new Definition(0x80C3564A,List.of(new Condition(List.of()))));
        rows.put(0x80C3576C,new Definition(0x80C3576C,List.of()));
        rows.put(0x80C3576D,new Definition(0x80C3576D,List.of()));
        rows.put(0x80C357D6,new Definition(0x80C357D6,List.of()));
        rows.put(0x80C357D9,new Definition(0x80C357D9,List.of()));
        rows.put(0x80A5B712,new Definition(0x80A5B712,List.of()));
        rows.put(0x80A5B717,new Definition(0x80A5B717,List.of()));
        rows.put(0x80A5B715,new Definition(0x80A5B715,List.of()));
        rows.put(0x80A5B716,new Definition(0x80A5B716,List.of()));
        rows.put(0x80C31069,new Definition(0x80C31069,List.of()));
        rows.put(0x80C3106A,new Definition(0x80C3106A,List.of()));
        rows.put(0x80C3106B,new Definition(0x80C3106B,List.of()));
        rows.put(0x80C3BA5E,new Definition(0x80C3BA5E,List.of()));
        rows.put(0x80C3109E,new Definition(0x80C3109E,List.of()));
        rows.put(0x80C3BA7F,new Definition(0x80C3BA7F,List.of()));
        rows.put(0x80C310A4,new Definition(0x80C310A4,List.of()));
        rows.put(0x80C31163,new Definition(0x80C31163,List.of()));
        rows.put(0x80C304C0,new Definition(0x80C304C0,List.of()));
        rows.put(0x80C304C1,new Definition(0x80C304C1,List.of()));
        rows.put(0x80C359CD,new Definition(0x80C359CD,List.of()));
        rows.put(0x80C359D1,new Definition(0x80C359D1,List.of()));
        rows.put(0x80C33EC1,new Definition(0x80C33EC1,List.of()));
        rows.put(0x80C33EC2,new Definition(0x80C33EC2,List.of()));
        rows.put(0x80C33ECD,new Definition(0x80C33ECD,List.of()));
        rows.put(0x80C33ECE,new Definition(0x80C33ECE,List.of()));
        rows.put(0x80C310A6,new Definition(0x80C310A6,List.of()));
        rows.put(0x80C310A7,new Definition(0x80C310A7,List.of()));
        rows.put(0x80C3115E,new Definition(0x80C3115E,List.of(new Condition(List.of(new Pair(0x6ED9E9EF,0xE6BBD7C8))),new Condition(List.of(new Pair(0x6ED9E9EF,0x871AC0EA))),new Condition(List.of(new Pair(0x6ED9E9EF,0xBA7B60B2))),new Condition(List.of(new Pair(0x6ED9E9EF,0xA776C5B6))))));
        rows.put(0x80C31160,new Definition(0x80C31160,List.of()));
        rows.put(0x80C31161,new Definition(0x80C31161,List.of()));
        rows.put(0x80D8A466,new Definition(0x80D8A466,List.of()));
        rows.put(0x80D8D8FC,new Definition(0x80D8D8FC,List.of()));
        rows.put(0x80D8E5E7,new Definition(0x80D8E5E7,List.of()));
        rows.put(0x80C3BA84,new Definition(0x80C3BA84,List.of()));
        rows.put(0x80C31166,new Definition(0x80C31166,List.of()));
        rows.put(0x80A5B4A9,new Definition(0x80A5B4A9,List.of()));
        rows.put(0x80C3ACBF,new Definition(0x80C3ACBF,List.of(new Condition(List.of()),new Condition(List.of(new Pair(0x69EA00AA,0xB976E27E))),new Condition(List.of(new Pair(0x69EA00AA,0x83651CD5))))));
        rows.put(0x80E2549E,new Definition(0x80E2549E,List.of(new Condition(List.of(new Pair(0x6A807A1A,0x2CA33BDB),new Pair(0x51E7A18D,0x4B21A032))),new Condition(List.of()),new Condition(List.of(new Pair(0x6A807A1A,0x2CA33BDB),new Pair(0x51E7A18D,0x5CF9CF48))),new Condition(List.of(new Pair(0x6A807A1A,0x2CA33BDB),new Pair(0x51E7A18D,0x003EB432))),new Condition(List.of(new Pair(0x6A807A1A,0x2CA33BDB),new Pair(0x51E7A18D,0xCB224C8D))),new Condition(List.of(new Pair(0x6A807A1A,0x2CA33BDB),new Pair(0x51E7A18D,0x647319EC))),new Condition(List.of(new Pair(0x6A807A1A,0x2CA33BDB),new Pair(0x51E7A18D,0xE816F049))))));
        return java.util.Map.copyOf(rows);
    }
}
