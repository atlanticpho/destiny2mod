package com.atlanticpho.destiny2mod.client.render;
import java.util.List;
/** Actual17 source6D92 tables, including all three dynamic particle rows. Unregistered. */
final class NativeSolarDynamicParticleSources {
    static NativeSolarDynamicParticles.Source require(int sequence) {
        return NativeSolarSequenceSources.definition(sequence).particles();
    }
    static NativeSolarDynamicParticles.Source decode(int sequence) {
        return switch(sequence) {
            case 0x80C3474F -> new NativeSolarDynamicParticles.Source(0x80C3474F,560,4976,List.of());
            case 0x80C35721 -> new NativeSolarDynamicParticles.Source(0x80C35721,560,4120,List.of());
            case 0x80C3576A -> new NativeSolarDynamicParticles.Source(0x80C3576A,560,4648,List.of());
            case 0x80C333C1 -> new NativeSolarDynamicParticles.Source(0x80C333C1,560,3704,List.of());
            case 0x80C3474C -> new NativeSolarDynamicParticles.Source(0x80C3474C,560,2656,List.of());
            case 0x80C359DC -> new NativeSolarDynamicParticles.Source(0x80C359DC,560,5160,List.of(new NativeSolarDynamicParticles.Entry(25632,List.of(new NativeSolarDynamicParticles.Candidate(new int[]{},new int[]{},0x80C33ED4)))));
            case 0x80C31066 -> new NativeSolarDynamicParticles.Source(0x80C31066,560,10800,List.of());
            case 0x80C357D6 -> new NativeSolarDynamicParticles.Source(0x80C357D6,560,12904,List.of());
            case 0x80A5B717 -> new NativeSolarDynamicParticles.Source(0x80A5B717,560,3480,List.of());
            case 0x80A5B715 -> new NativeSolarDynamicParticles.Source(0x80A5B715,560,2464,List.of());
            case 0x80C3106B -> new NativeSolarDynamicParticles.Source(0x80C3106B,560,3576,List.of());
            case 0x80C3109E -> new NativeSolarDynamicParticles.Source(0x80C3109E,560,7400,List.of());
            case 0x80C33EC1 -> new NativeSolarDynamicParticles.Source(0x80C33EC1,560,3288,List.of());
            case 0x80C33EC2 -> new NativeSolarDynamicParticles.Source(0x80C33EC2,560,2416,List.of());
            case 0x80C310A7 -> new NativeSolarDynamicParticles.Source(0x80C310A7,560,3480,List.of());
            case 0x80C3115E -> new NativeSolarDynamicParticles.Source(0x80C3115E,560,8560,List.of(new NativeSolarDynamicParticles.Entry(40704,List.of(new NativeSolarDynamicParticles.Candidate(new int[]{},new int[]{},0x80C310B6))),new NativeSolarDynamicParticles.Entry(40716,List.of(new NativeSolarDynamicParticles.Candidate(new int[]{},new int[]{},0x80C310B6)))));
            case 0x80D8D8FC -> new NativeSolarDynamicParticles.Source(0x80D8D8FC,560,4832,List.of());
            default -> throw new IllegalArgumentException("Unowned original dynamic particle source");
        };
    }
    private NativeSolarDynamicParticleSources() {}
}
