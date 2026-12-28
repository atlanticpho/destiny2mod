package com.atlanticpho.destiny2mod.client.render;

import java.util.HexFormat;

/** Actual17 owned9479 templates, creation/view/time fields and complete owned stop predicates. */
final class NativeSolarSequenceActivationSources {
    static NativeSolarSequenceActivation.Source source(int sequence) {
        return NativeSolarSequenceSources.definition(sequence).activation();
    }
    static NativeSolarSequenceActivation.Source decode(int sequence) {
        return switch(sequence) {
            case 0x80C3474F -> new NativeSolarSequenceActivation.Source(0x80C3474F,0x00000000,8,0,0,0x0000000000000000L,4456,0,0,0,0,32,37,0x00000000,0x00000000,-1,hex(""));
            case 0x80C35721 -> new NativeSolarSequenceActivation.Source(0x80C35721,0x00000000,8,0,0,0x0000000000000000L,3600,0,0,0,0,32,37,0x00000000,0x00000000,-1,hex(""));
            case 0x80C3576A -> new NativeSolarSequenceActivation.Source(0x80C3576A,0x00000000,15,0,0,0x0000000000000000L,4128,0,0,0,0,255,255,0x00000000,0x00000000,-1,hex(""));
            case 0x80C333C1 -> new NativeSolarSequenceActivation.Source(0x80C333C1,0x00000000,9,0,0,0x0000000000000000L,3184,0,0,0,0,32,37,0x00000000,0x00000000,-1,hex(""));
            case 0x80C3474C -> new NativeSolarSequenceActivation.Source(0x80C3474C,0x00000000,8,0,0,0x0000000000000000L,2136,0,0,0,0,32,37,0x00000000,0x00000000,-1,hex(""));
            case 0x80C359DC -> new NativeSolarSequenceActivation.Source(0x80C359DC,0x00000000,11,0,0,0x0000000000000000L,4640,0,0,0,0,255,255,0x00000000,0x00000000,-1,hex(""));
            case 0x80C31066 -> new NativeSolarSequenceActivation.Source(0x80C31066,0x00000000,9,0,0,0x0000000000000000L,10280,0,0,0,0,255,255,0x00000000,0x00000000,-1,hex(""));
            case 0x80C357D6 -> new NativeSolarSequenceActivation.Source(0x80C357D6,0x00000000,9,0,0,0x0000000000000000L,12384,0,0,0,0,255,255,0x00000000,0x00000000,-1,hex(""));
            case 0x80A5B717 -> new NativeSolarSequenceActivation.Source(0x80A5B717,0x00000000,11,0,0,0x0000000000000000L,2960,0,0,0,0,255,255,0x00000000,0x00000000,-1,hex(""));
            case 0x80A5B715 -> new NativeSolarSequenceActivation.Source(0x80A5B715,0x00000000,9,0,0,0x0000000000000000L,1944,0,0,0,0,32,37,0x00000000,0x00000000,-1,hex(""));
            case 0x80C3106B -> new NativeSolarSequenceActivation.Source(0x80C3106B,0x00000000,9,0,0,0x0000000000000000L,3056,0,0,0,0,255,255,0x00000000,0x00000000,-1,hex(""));
            case 0x80C3109E -> new NativeSolarSequenceActivation.Source(0x80C3109E,0x00000000,9,0,0,0x0000000000000000L,6880,0,0,0,0,255,255,0x00000000,0x00000000,-1,hex(""));
            case 0x80C33EC1 -> new NativeSolarSequenceActivation.Source(0x80C33EC1,0x00000000,9,0,0,0x0000000000000000L,2768,0,0,0,0,32,37,0x00000000,0x00000000,-1,hex(""));
            case 0x80C33EC2 -> new NativeSolarSequenceActivation.Source(0x80C33EC2,0x00000000,9,0,0,0x0000000000000000L,1896,0,0,0,0,32,37,0x00000000,0x00000000,-1,hex(""));
            case 0x80C310A7 -> new NativeSolarSequenceActivation.Source(0x80C310A7,0x00000000,9,0,0,0x0000000000000000L,2960,0,0,0,0,255,255,0x00000000,0x00000000,-1,hex(""));
            case 0x80C3115E -> new NativeSolarSequenceActivation.Source(0x80C3115E,0x00000000,9,0,0,0x0000000000000000L,8040,0,0,0,0,255,255,0x00000000,0x00000000,41004,hex("02000000000000000000000000000000"));
            case 0x80D8D8FC -> new NativeSolarSequenceActivation.Source(0x80D8D8FC,0x00000000,11,0,0,0x0000000000000000L,4312,0,0,0,0,32,37,0x00000000,0x00000000,-1,hex(""));
            default -> throw new IllegalArgumentException("Unowned original sequence");
        };
    }
    private static byte[] hex(String value) { return HexFormat.of().parseHex(value); }
    private NativeSolarSequenceActivationSources() {}
}
