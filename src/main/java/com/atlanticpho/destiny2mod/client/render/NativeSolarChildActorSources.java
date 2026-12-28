package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarPhysicsCreation;
import java.util.List;

/** Original14 wrappers and77 reciprocal component definitions; generated from frozen run20. */
final class NativeSolarChildActorSources {
    record Component(int tag,int definitionSchema,int definitionOffset,int runtimeSchema,int runtimeOffset) {}
    record Wrapper(int tag,int definitionByte92,int definitionFlags94,List<Component> components,
                   java.util.Map<Integer,com.atlanticpho.destiny2mod.client.animation.statemachine.NativeParameterInterpolation.Spec> interpolators) {
        Wrapper(int tag,int definitionByte92,int definitionFlags94,List<Component> components){
            this(tag,definitionByte92,definitionFlags94,components,NativeSolarGraphOwner.interpolators(tag));
        }
        Component component(int tag) {
            for(int i=0;i<components.size();i++){
                var current=components.get(i);
                if(current.tag()==tag)return current;
            }
            throw new java.util.NoSuchElementException();
        }
        boolean ownsSchema(int schema) {
            for(int i=0;i<components.size();i++)if(components.get(i).definitionSchema()==schema)return true;
            return false;
        }
    }
    private static final Component C_80C3A64F=new Component(0x80C3A64F,0x80808EDD,296,0x80808EDB,192);
    private static final Component C_80C3A8C9=new Component(0x80C3A8C9,0x808032AA,296,0x808032A9,192);
    private static final Component C_80C30922=new Component(0x80C30922,0x80806D8F,1200,0x80806D8A,192);
    private static final Component C_80C30946=new Component(0x80C30946,0x80808646,1032,0x8080916A,256);
    private static final Component C_80A5A755=new Component(0x80A5A755,0x80808766,408,0x80808764,208);
    private static final Component C_80C3A1A0=new Component(0x80C3A1A0,0x8080921A,328,0x80809219,192);
    private static final Component C_80C3D36E=new Component(0x80C3D36E,0x8080819D,424,0x8080819C,192);
    private static final Component C_80C3727A=new Component(0x80C3727A,0x80808757,632,0x80808760,208);
    private static final Component C_80A5B72D=new Component(0x80A5B72D,0x80803F64,440,0x808040FF,208);
    private static final Component C_80C3A7CA=new Component(0x80C3A7CA,0x80808159,296,0x80808158,192);
    private static final Component C_80C3A8AD=new Component(0x80C3A8AD,0x80802AB8,376,0x80802AB4,256);
    private static final Component C_80C3A79B=new Component(0x80C3A79B,0x80808EDD,296,0x80808EDB,192);
    private static final Component C_80C3106A=new Component(0x80C3106A,0x8080B11F,1352,0x80803564,192);
    private static final Component C_80C3106B=new Component(0x80C3106B,0x80808179,2952,0x80809479,208);
    private static final Component C_80C3BA5E=new Component(0x80C3BA5E,0x808032E5,632,0x808032E4,192);
    private static final Component C_80C3109E=new Component(0x80C3109E,0x80808179,6776,0x80809479,208);
    private static final Component C_80C3BA7F=new Component(0x80C3BA7F,0x80808757,776,0x80808760,208);
    private static final Component C_80C310A4=new Component(0x80C310A4,0x80809597,3496,0x808095B1,1376);
    private static final java.util.Map<Integer,Wrapper> WRAPPERS=
            com.atlanticpho.destiny2mod.ability.NativeSolarNamedInputSources.originalWrappers().stream().collect(
                java.util.stream.Collectors.toUnmodifiableMap(tag->tag,NativeSolarChildActorSources::decode));
    static java.util.Collection<Wrapper> wrappers(){return WRAPPERS.values();}
    static Wrapper source(int tag) {
        var wrapper=WRAPPERS.get(tag);
        if(wrapper==null)throw new IllegalArgumentException("Unowned Solar actor wrapper");
        return wrapper;
    }
    private static Wrapper decode(int tag) {
        return switch(tag) {
            case 0x80A5A74D -> new Wrapper(tag,23,0x0115,List.of(
                new Component(0x80C3474B,0x80803647,7472,0x80803648,192),
                new Component(0x80C3474C,0x80808179,2032,0x80809479,208),
                new Component(0x80C3474F,0x80808179,4352,0x80809479,208),
                new Component(0x80A5A74B,0x8080366E,7192,0x8080366D,192),
                C_80C3A64F,
                C_80C3A8C9,
                new Component(0x80C3A2E6,0x80809775,360,0x80809779,192),
                new Component(0x80A5A672,0x80808757,1544,0x80808760,208),
                new Component(0x80C34750,0x80809597,5608,0x808095B1,1376)));
            case 0x80A5A77F -> new Wrapper(tag,18,0x011D,List.of(
                C_80C30922,
                C_80C30946,
                new Component(0x80C356F5,0x80803FFC,3096,0x80804020,224),
                new Component(0x80A5A754,0x80802AA1,3312,0x80802DCC,368),
                C_80C3A64F,
                C_80A5A755,
                C_80C3A1A0,
                new Component(0x80C3A1B3,0x80803265,520,0x80803264,192),
                C_80C3A8C9,
                new Component(0x80C35721,0x80808179,3496,0x80809479,208),
                C_80C3D36E,
                new Component(0x80C311B2,0x80807CA9,1080,0x80807CDF,192),
                new Component(0x80C35723,0x80809775,360,0x80809779,192),
                C_80C3727A,
                C_80A5B72D,
                new Component(0x80C35726,0x80809597,2936,0x808095B1,1376)));
            case 0x80A5A7BD -> new Wrapper(tag,17,0x0115,List.of(
                C_80C3A64F,
                C_80A5A755,
                C_80C3A7CA,
                new Component(0x80C3576A,0x80808179,4024,0x80809479,208),
                C_80C3727A,
                C_80A5B72D,
                new Component(0x80C3576B,0x80809597,2440,0x808095B1,1376)));
            case 0x80C372C1 -> new Wrapper(tag,23,0x000D,List.of(
                new Component(0x80C3727E,0x808081DE,616,0x808081DD,192),
                new Component(0x80C3339C,0x80806D8F,1200,0x80806D8A,192),
                new Component(0x80C3339D,0x80808646,1032,0x8080916A,256),
                new Component(0x80C333C1,0x80808179,3080,0x80809479,208),
                new Component(0x80C372BE,0x8080819D,424,0x8080819C,192),
                new Component(0x80C333C5,0x80809597,2248,0x808095B1,1376)));
            case 0x80C3293C -> new Wrapper(tag,17,0x0105,List.of(
                new Component(0x80C2FEB2,0x8080921A,328,0x80809219,192),
                C_80C3A7CA,
                new Component(0x80C359DC,0x80808179,4536,0x80809479,208),
                C_80A5B72D,
                new Component(0x80C30E65,0x80809597,2008,0x808095B1,1376),
                C_80C3A8AD));
            case 0x80C3BA57 -> new Wrapper(tag,23,0x0115,List.of(
                C_80A5B72D,
                C_80C3A79B,
                new Component(0x80C31065,0x8080B11F,1272,0x80803564,192),
                new Component(0x80C31066,0x80808179,10176,0x80809479,208),
                new Component(0x80C3BA55,0x80808757,824,0x80808760,208),
                new Component(0x80C31067,0x80809597,2808,0x808095B1,1376)));
            case 0x80A5AD9E -> new Wrapper(tag,17,0x011D,List.of(
                new Component(0x80C3564A,0x80806D8F,1200,0x80806D8A,192),
                C_80A5B72D,
                new Component(0x80C3576C,0x80C3A250,3216,0x80C3A24F,192),
                new Component(0x80C3576D,0x80C3A250,2048,0x80C3A24F,192),
                C_80A5A755,
                C_80C3A64F,
                C_80C3A8C9,
                C_80C3A1A0,
                C_80C3A7CA,
                new Component(0x80C357D6,0x80808179,12280,0x80809479,208),
                C_80C3727A,
                new Component(0x80C357D9,0x80809597,2936,0x808095B1,1376)));
            case 0x80C3A65F -> new Wrapper(tag,23,0x0115,List.of(
                new Component(0x80A5B712,0x8080B11F,1272,0x80803564,192),
                new Component(0x80A5B717,0x80808179,2856,0x80809479,208),
                C_80C3A79B,
                new Component(0x80A5B715,0x80808179,1840,0x80809479,208),
                new Component(0x80A5B716,0x80809597,2184,0x808095B1,1376)));
            case 0x80C3BA81 -> new Wrapper(tag,23,0x0115,List.of(
                new Component(0x80C31069,0x80803FFC,3224,0x80804020,224),
                C_80A5B72D,
                C_80C3106A,
                C_80C3106B,
                C_80C3A79B,
                C_80C3BA5E,
                C_80C3109E,
                C_80C3BA7F,
                C_80C310A4));
            case 0x80C3BA83 -> new Wrapper(tag,23,0x0115,List.of(
                new Component(0x80C31163,0x80803FFC,3224,0x80804020,224),
                C_80A5B72D,
                C_80C3106A,
                C_80C3106B,
                C_80C3A79B,
                C_80C3BA5E,
                C_80C3109E,
                C_80C3BA7F,
                C_80C310A4));
            case 0x80C304C9 -> new Wrapper(tag,18,0x011D,List.of(
                C_80C30922,
                C_80C30946,
                C_80C3A64F,
                new Component(0x80C304C0,0x80802AA1,3760,0x80802DCC,368),
                new Component(0x80C304C1,0x80802960,776,0x80802D47,288),
                new Component(0x80C359CD,0x80802040,1016,0x80802D49,192),
                new Component(0x80C359D1,0x80802A17,552,0x80802D4B,192),
                new Component(0x80C33EC1,0x80808179,2664,0x80809479,208),
                new Component(0x80C33EC2,0x80808179,1792,0x80809479,208),
                C_80C3D36E,
                new Component(0x80C33ECD,0x80807CA9,616,0x80807CDF,192),
                C_80A5B72D,
                new Component(0x80C33ECE,0x80809597,2168,0x808095B1,1376)));
            case 0x80C3BA42 -> new Wrapper(tag,23,0x0115,List.of(
                C_80A5B72D,
                C_80C3A79B,
                new Component(0x80C310A6,0x8080B11F,1272,0x80803564,192),
                new Component(0x80C310A7,0x80808179,2856,0x80809479,208),
                new Component(0x80C3115E,0x80808179,7936,0x80809479,208),
                new Component(0x80C31160,0x80808757,776,0x80808760,208),
                new Component(0x80C31161,0x80809597,3288,0x808095B1,1376),
                C_80C3A8AD));
            case 0x80D93275 -> new Wrapper(tag,17,0x0105,List.of(
                new Component(0x80D8A466,0x80808159,296,0x80808158,192),
                new Component(0x80D8D8FC,0x80808179,4208,0x80809479,208),
                new Component(0x80D8E5E7,0x80809597,1976,0x808095B1,1376)));
            case 0x80C3BA86 -> new Wrapper(tag,23,0x0115,List.of(
                new Component(0x80C3BA84,0x808032E5,552,0x808032E4,192),
                new Component(0x80C31166,0x8080B11F,1272,0x80803564,192),
                C_80C3A79B,
                new Component(0x80A5B4A9,0x80809597,1816,0x808095B1,1376)));
            default -> throw new IllegalArgumentException("Unknown source Solar actor wrapper");
        };
    }
    static NativeSolarPhysicsCreation.State originalPhysics(int componentTag) {
        return switch(componentTag) {
            case 0x80C30946 -> new NativeSolarPhysicsCreation.State(new float[]{Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000)},new float[]{Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000)},0,false,0);
            case 0x80C3339D -> new NativeSolarPhysicsCreation.State(new float[]{Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000)},new float[]{Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000)},0,false,0);
            default -> throw new IllegalArgumentException("Unknown source916A physics component");
        };
    }
    static NativeSolarPhysicsCreation.Payload originalPhysicsPayload(int componentTag) {
        return switch(componentTag) {
            case 0x80C30946 -> new NativeSolarPhysicsCreation.Payload(false,false,false,(byte)0,new float[]{Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000)},new float[]{Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000)});
            case 0x80C3339D -> new NativeSolarPhysicsCreation.Payload(false,false,false,(byte)0,new float[]{Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000)},new float[]{Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000),Float.intBitsToFloat(0x00000000)});
            default -> throw new IllegalArgumentException("Unknown actual8621 template");
        };
    }
}
