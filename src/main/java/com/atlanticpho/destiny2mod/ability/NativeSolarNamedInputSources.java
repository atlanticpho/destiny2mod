package com.atlanticpho.destiny2mod.ability;

import java.util.HexFormat;
import java.util.List;

import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Alias;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Channel;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Interpolator;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Source;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.CreationContext;


/**
 * Unregistered original245048 graph definitions, generated from locked BINs.
 * Keeps original initial float bits, namespace rows, dependencies, bytecode,
 * constants, forwarding fields and interpolation descriptors. No VM is run.
 * Source actor allocations always receive separate NativeSolarNamedGraph state.
 */
public final class NativeSolarNamedInputSources {
    private NativeSolarNamedInputSources() {}
    private static final Vec4 ZERO = Vec4.broadcastBits(0);
    private static final byte[] NO_PROGRAM = {};
    private static final int[] NO_INPUTS = {};
    // Compiled wrapper bindings are also the discovery index for the
    // immutable graph definitions. Graph owners, channels and clocks are
    // still instantiated separately by createAtOriginalE2680.
    private static final java.util.Map<Integer,Integer> WRAPPERS=java.util.Map.ofEntries(
            java.util.Map.entry(0x80A5A74D,0x80C34750),
            java.util.Map.entry(0x80A5A77F,0x80C35726),
            java.util.Map.entry(0x80A5A7BD,0x80C3576B),
            java.util.Map.entry(0x80A5AD9E,0x80C357D9),
            java.util.Map.entry(0x80C372C1,0x80C333C5),
            java.util.Map.entry(0x80C3293C,0x80C30E65),
            java.util.Map.entry(0x80C3BA57,0x80C31067),
            java.util.Map.entry(0x80C3A65F,0x80A5B716),
            java.util.Map.entry(0x80C3BA81,0x80C310A4),
            java.util.Map.entry(0x80C3BA83,0x80C310A4),
            java.util.Map.entry(0x80C304C9,0x80C33ECE),
            java.util.Map.entry(0x80C3BA42,0x80C31161),
            java.util.Map.entry(0x80D93275,0x80D8E5E7),
            java.util.Map.entry(0x80C3BA86,0x80A5B4A9));
    public static java.util.Set<Integer> originalWrappers(){return WRAPPERS.keySet();}
    public static int graphForOriginalWrapper(int originalWrapper) {
        var tag=WRAPPERS.get(originalWrapper);
        if(tag==null)throw new IllegalArgumentException("Unknown actual-owned Solar graph wrapper");
        return tag;
    }
    private static final class Definitions {
        static final Source GRAPH_80C34750 = source80C34750();
        static final Source GRAPH_80C35726 = source80C35726();
        static final Source GRAPH_80C3576B = source80C3576B();
        static final Source GRAPH_80C357D9 = source80C357D9();
        static final Source GRAPH_80C333C5 = source80C333C5();
        static final Source GRAPH_80C30E65 = source80C30E65();
        static final Source GRAPH_80C31067 = source80C31067();
        static final Source GRAPH_80A5B716 = source80A5B716();
        static final Source GRAPH_80C310A4 = source80C310A4();
        static final Source GRAPH_80C33ECE = source80C33ECE();
        static final Source GRAPH_80C31161 = source80C31161();
        static final Source GRAPH_80D8E5E7 = source80D8E5E7();
        static final Source GRAPH_80A5B4A9 = source80A5B4A9();
        static final Channel[] PRIMARY = {
                GRAPH_80C34750.channels().get(55),
                GRAPH_80C34750.channels().get(56),
                GRAPH_80C34750.channels().get(57),
                GRAPH_80C34750.channels().get(58),
                GRAPH_80C34750.channels().get(8),
                GRAPH_80C34750.channels().get(17),
                GRAPH_80C34750.channels().get(15),
                GRAPH_80C34750.channels().get(59)};
        static final Channel[] PENDING = {
                GRAPH_80C35726.channels().get(4),
                GRAPH_80C35726.channels().get(0),
                GRAPH_80C35726.channels().get(11),
                GRAPH_80C35726.channels().get(2),
                GRAPH_80C35726.channels().get(3)};
        static final Channel[] AD9E = {
                GRAPH_80C3576B.channels().get(1),
                GRAPH_80C3576B.channels().get(2),
                GRAPH_80C3576B.channels().get(4),
                GRAPH_80C3576B.channels().get(3),
                GRAPH_80C3576B.channels().get(0)};
    }

    public static Source source(int originalResourceTag) {
        return switch (originalResourceTag) {
            case 0x80C34750 -> Definitions.GRAPH_80C34750;
            case 0x80C35726 -> Definitions.GRAPH_80C35726;
            case 0x80C3576B -> Definitions.GRAPH_80C3576B;
            case 0x80C357D9 -> Definitions.GRAPH_80C357D9;
            case 0x80C333C5 -> Definitions.GRAPH_80C333C5;
            case 0x80C30E65 -> Definitions.GRAPH_80C30E65;
            case 0x80C31067 -> Definitions.GRAPH_80C31067;
            case 0x80A5B716 -> Definitions.GRAPH_80A5B716;
            case 0x80C310A4 -> Definitions.GRAPH_80C310A4;
            case 0x80C33ECE -> Definitions.GRAPH_80C33ECE;
            case 0x80C31161 -> Definitions.GRAPH_80C31161;
            case 0x80D8E5E7 -> Definitions.GRAPH_80D8E5E7;
            case 0x80A5B4A9 -> Definitions.GRAPH_80A5B4A9;
            default -> throw new IllegalArgumentException("Not a locked owned Solar input graph");
        };
    }

    /** Original graph allocation followed byE2680 at this actual actor creation request. */
    public static NativeSolarNamedGraph createAtOriginalE2680(long actualActorAllocation,
            int originalGraphTag, CreationContext actualCreationSnapshot) {
        NativeSolarNamedGraph graph = new NativeSolarNamedGraph(
                new NativeSolarNamedGraph.Owner(actualActorAllocation, originalGraphTag),
                source(originalGraphTag));
        graph.initializeOriginalE03C0();
        graph.applyOriginalCreationContext(java.util.Objects.requireNonNull(actualCreationSnapshot));
        // A77F72AC/D216/FF retain their locked source template unless an actual
        // creation import or admitted namespace provider writes them later.
        return graph;
    }

    /** 661FA0@662610: original root8 pass-through rows, at the actual request. */
    public static boolean appendOriginalPrimaryCreation(CreationContext context,
            NativeSolarNamedGraph originalRoot) {
        return appendPassThrough(context, originalRoot, 0x80C34750,
                Definitions.PRIMARY);
    }

    /** BE4500@BE4BFE after the original pending1/owner/authority gates. */
    public static boolean appendOriginalPendingCreation(CreationContext context,
            NativeSolarNamedGraph originalPrimary) {
        return appendPassThrough(context, originalPrimary, 0x80C35726,
                Definitions.PENDING);
    }

    /** 3576A Work13, after original Work admission and transform count selection. */
    public static boolean appendOriginalAd9eCreation(CreationContext context,
            NativeSolarNamedGraph originalPending) {
        return appendPassThrough(context, originalPending, 0x80C3576B, Definitions.AD9E);
    }

    private static boolean appendPassThrough(CreationContext context,NativeSolarNamedGraph graph,int tag,Channel[] channels){
        if(graph.source().resourceTag()!=tag)throw new IllegalArgumentException("Original creation graph owner mismatch");
        return context.appendChannels(graph,channels);
    }

    private static byte[] hex(String value) { return HexFormat.of().parseHex(value); }

    // Locked original80C34750 SHA256 83dc8fb9b3d38a573459692027edfb2f5e38d236d138770eba716c11c8de04eb
    private static Source source80C34750() {
        return new Source(0x80C34750, List.of(
            new Channel(0,0x01103DEB,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000001L,0,255,254,0,null),
            new Channel(1,0x504C5891,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000002L,0,255,254,14,null),
            new Channel(2,0xAF204D49,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000004L,0,255,254,32,null),
            new Channel(3,0xD0E2763D,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000008L,0,255,254,38,null),
            new Channel(4,0x5033FF29,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000040000010L,0,255,254,65535,null),
            new Channel(5,0xF47494CE,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000020L,0,255,254,43,null),
            new Channel(6,0x9F0EB671,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000040L,0,255,254,28,null),
            new Channel(7,0xFFE4EE9A,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000080L,0,255,254,47,null),
            new Channel(8,0x42771EB3,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000100L,0,255,254,13,null),
            new Channel(9,0xFC10D6C8,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000200L,0,255,254,46,null),
            new Channel(10,0xD2163A00,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0001280080000400L,0,255,254,39,null),
            new Channel(11,0x8B399753,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000280084000800L,0,255,254,24,null),
            new Channel(12,0xE729F6E8,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000001000L,0,255,254,41,null),
            new Channel(13,0x30643189,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000002000L,0,255,254,9,null),
            new Channel(14,0x57408D9E,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000004000L,0,255,254,16,null),
            new Channel(15,0xDCF6345E,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000008000L,0,255,254,40,null),
            new Channel(16,0xA8564A3C,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000010000L,0,255,254,31,null),
            new Channel(17,0x25A3FBC0,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000020000L,0,255,254,7,null),
            new Channel(18,0x94A4817B,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000040000L,0,255,254,26,null),
            new Channel(19,0xB5C4E5C9,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000080000L,0,255,254,34,null),
            new Channel(20,0x9C788300,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000100000L,0,255,254,27,null),
            new Channel(21,0xF6F1C6C2,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000200000L,0,255,254,45,null),
            new Channel(22,0xB7090D60,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000400000L,0,255,254,36,null),
            new Channel(23,0xB0A4D3F0,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0001000080800000L,0,255,254,33,null),
            new Channel(24,0xEFB7A789,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000001000000L,0,255,254,42,null),
            new Channel(25,0x1374155B,ZERO,hex("42004a004201154c00"),List.of(new Vec4(0x39C6F7A1,0x39C6F7A1,0x39C6F7A1,0x39C6F7A1),new Vec4(0x3B78B589,0x3B78B589,0x3B78B589,0x3B78B589)),new int[]{0x00000032},0x0000000000000000L,1,255,254,4,null),
            new Channel(26,0x136A3254,ZERO,hex("4a004c00"),List.of(),new int[]{0x0000000B},0x0000000000000000L,1,255,254,3,null),
            new Channel(27,0x6E6D7F08,ZERO,hex("4a0029004200032a2a290045012a290043064c00"),List.of(new Vec4(0x3C23D70A,0x00000000,0x00000000,0x00000000),new Vec4(0xBF861ACE,0xC0189FD3,0xBF7E2899,0x00000000),new Vec4(0x402523C0,0x4065CF5B,0x3EDE490A,0x00000000),new Vec4(0x00000000,0xBE6FF089,0x40070C41,0x00000000),new Vec4(0x00000000,0x3C82107B,0xBF0D2D02,0x3F800000),new Vec4(0x00000000,0x3E8B60AF,0x3F527D24,0x3F800000),new Vec4(0x3ECCCCCD,0x3ECCCCCD,0x3ECCCCCD,0x3ECCCCCD),new Vec4(0x3F666666,0x3F666666,0x3F666666,0x3F666666)),new int[]{0x00000033},0x0000000000000000L,1,255,254,19,null),
            new Channel(28,0x3F799387,ZERO,hex("42004c00"),List.of(new Vec4(0x3E19999A,0x3E19999A,0x3E19999A,0x3E19999A)),NO_INPUTS,0x0000000000000000L,1,255,254,12,null),
            new Channel(29,0x7FDAF08F,ZERO,hex("42004a004201154c00"),List.of(new Vec4(0x39EEC2C2,0x39EEC2C2,0x39EEC2C2,0x39EEC2C2),new Vec4(0x3B9539B9,0x3B9539B9,0x3B9539B9,0x3B9539B9)),new int[]{0x00000032},0x0000000000000000L,1,255,254,23,null),
            new Channel(30,0x3B9AD35C,ZERO,hex("4a004c00"),List.of(),new int[]{0x00000004},0x0000000000000000L,1,255,254,11,null),
            new Channel(31,0x50E1F7BE,ZERO,hex("4a0042000a4a01034a020442014202164c00"),List.of(new Vec4(0x3F800000,0x3F800000,0x3F800000,0x3F800000),ZERO,new Vec4(0x3F800000,0x3F800000,0x3F800000,0x3F800000)),new int[]{0x0000000B,0x0000000A,0x00000017},0x0000000000000000L,1,255,254,15,null),
            new Channel(32,0x16DD519E,ZERO,hex("42004a004201154c00"),List.of(new Vec4(0x3A1539B9,0x3A1539B9,0x3A1539B9,0x3A1539B9),new Vec4(0x3BBA8827,0x3BBA8827,0x3BBA8827,0x3BBA8827)),new int[]{0x00000032},0x0000000000000000L,1,255,254,5,null),
            new Channel(33,0x2EF1C4B8,ZERO,hex("42004a004201154c00"),List.of(new Vec4(0x3A2D03D8,0x3A2D03D8,0x3A2D03D8,0x3A2D03D8),new Vec4(0x3BD844CE,0x3BD844CE,0x3BD844CE,0x3BD844CE)),new int[]{0x00000032},0x0000000000000000L,1,255,254,8,null),
            new Channel(34,0x24D8AA83,ZERO,hex("42004a004201154c00"),List.of(new Vec4(0x3A46F7A1,0x3A46F7A1,0x3A46F7A1,0x3A46F7A1),new Vec4(0x3BF8B589,0x3BF8B589,0x3BF8B589,0x3BF8B589)),new int[]{0x00000032},0x0000000000000000L,1,255,254,6,null),
            new Channel(35,0x06C83796,ZERO,hex("42004a004201154c00"),List.of(new Vec4(0x3A5D1322,0x3A5D1322,0x3A5D1322,0x3A5D1322),new Vec4(0x3C0A2BF5,0x3C0A2BF5,0x3C0A2BF5,0x3C0A2BF5)),new int[]{0x00000032},0x0000000000000000L,1,255,254,1,null),
            new Channel(36,0xF57B7558,ZERO,hex("42004a004201154c00"),List.of(new Vec4(0x3A78B58A,0x3A78B58A,0x3A78B58A,0x3A78B58A),new Vec4(0x3C1B7176,0x3C1B7176,0x3C1B7176,0x3C1B7176)),new int[]{0x00000032},0x0000000000000000L,1,255,254,44,null),
            new Channel(37,0x7B308463,ZERO,hex("42004a004201154c00"),List.of(new Vec4(0x3A8E1E92,0x3A8E1E92,0x3A8E1E92,0x3A8E1E92),new Vec4(0x3C31A636,0x3C31A636,0x3C31A636,0x3C31A636)),new int[]{0x00000032},0x0000000000000000L,1,255,254,22,null),
            new Channel(38,0xB6D1D107,ZERO,hex("42004a004201154c00"),List.of(new Vec4(0x3AA5CE5B,0x3AA5CE5B,0x3AA5CE5B,0x3AA5CE5B),new Vec4(0x3C4F41F2,0x3C4F41F2,0x3C4F41F2,0x3C4F41F2)),new int[]{0x00000032},0x0000000000000000L,1,255,254,35,null),
            new Channel(39,0x57E497AE,ZERO,hex("42004c00"),List.of(new Vec4(0x3F800000,0x3F800000,0x3F800000,0x3F800000)),NO_INPUTS,0x0000000000000000L,1,255,254,17,null),
            new Channel(40,0x90F786DE,ZERO,hex("42004c00"),List.of(new Vec4(0x3F99999A,0x3F99999A,0x3F99999A,0x3F99999A)),NO_INPUTS,0x0000000000000000L,1,255,254,25,null),
            new Channel(41,0x3164E53F,ZERO,hex("4a004c00"),List.of(),new int[]{0x00000031},0x0000000000000000L,1,255,254,10,new Interpolator(0x808095B9,2,-1,ZERO,ZERO,hex("02000000ffffffff0000000000000000000000000000000000401c46cdcccc3d"))),
            new Channel(42,0xA4C81B63,ZERO,hex("42004c00"),List.of(new Vec4(0x3F800000,0x3F800000,0x3F800000,0x3F800000)),NO_INPUTS,0x0000000000000000L,1,255,254,30,null),
            new Channel(43,0xA232CAA5,ZERO,hex("4a0042000a4a010342014202164c00"),List.of(new Vec4(0x3F800000,0x3F800000,0x3F800000,0x3F800000),ZERO,new Vec4(0x3F800000,0x3F800000,0x3F800000,0x3F800000)),new int[]{0x0000000B,0x0000000A},0x0000000000000000L,1,255,254,29,new Interpolator(0x808095B7,4,0,ZERO,ZERO,hex("0400000000000000000000000000000000000000000000000000000000000000398ee33e"))),
            new Channel(44,0x11AD875A,ZERO,hex("42004c00"),List.of(new Vec4(0x42140000,0x42140000,0x42140000,0x42140000)),NO_INPUTS,0x0000000000000000L,1,255,254,2,null),
            new Channel(45,0xC4C0E0DE,ZERO,hex("4a0042000a4a014201024202040342034204164c00"),List.of(new Vec4(0x3F800000,0x3F800000,0x3F800000,0x3F800000),new Vec4(0x3F800000,0x3F800000,0x3F800000,0x3F800000),new Vec4(0x3FD9999A,0x3FD9999A,0x3FD9999A,0x3FD9999A),ZERO,new Vec4(0x3F800000,0x3F800000,0x3F800000,0x3F800000)),new int[]{0x0000000B,0x0000000A},0x0000000000000000L,1,255,254,37,null),
            new Channel(46,0x5C1C2CE8,ZERO,hex("4a004c00"),List.of(),new int[]{0x0000001B},0x0000000000000000L,1,255,254,18,null),
            new Channel(47,0x72677612,ZERO,hex("42004c00"),List.of(new Vec4(0x40A00000,0x40A00000,0x40A00000,0x40A00000)),NO_INPUTS,0x0000000000000000L,1,255,254,20,null),
            new Channel(48,0x72AC5D68,ZERO,hex("4a004a010429002a2a290045002a29004c00"),List.of(ZERO,ZERO,new Vec4(0x00000000,0x4970F0F1,0x00000000,0x00000000),new Vec4(0x00000000,0xC970F0E1,0x3F800000,0x3F800000),new Vec4(0x00000000,0x3F7FFFEF,0x3F800000,0x3F800000)),new int[]{0x0000000A,0x00000017},0x0000000000000000L,1,255,254,21,null),
            new Channel(49,0x98377E21,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0002020000000000L,0,255,254,65535,null),
            new Channel(50,0xEFC56B13,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0004007F22000000L,0,255,254,65535,null),
            new Channel(51,0x49CA2D73,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0008400008000000L,0,255,254,65535,null),
            new Channel(52,0x5F7590A3,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0010000000000000L,0,255,254,65535,null),
            new Channel(53,0x48E16077,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0020000000000000L,0,255,254,65535,null),
            new Channel(54,0x4D3AD753,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0040000000000000L,0,255,254,65535,null),
            new Channel(55,0x99B1D826,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0080000000000000L,0,255,254,65535,null),
            new Channel(56,0x8FB45D39,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0100000000000000L,0,255,254,65535,null),
            new Channel(57,0xFF7B8505,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0200000000000000L,0,255,254,65535,null),
            new Channel(58,0x9686D294,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0400000000000000L,0,255,254,65535,null),
            new Channel(59,0x8B7D8062,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0800000000000000L,0,255,254,65535,null),
            new Channel(60,0x3C7695DB,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x1000000000000000L,0,255,254,65535,null)
        ),
                List.of(new Alias(0x811C9DC5,0x01103DEB,0),new Alias(0x811C9DC5,0x06C83796,35),new Alias(0x811C9DC5,0x11AD875A,44),new Alias(0x811C9DC5,0x136A3254,26),new Alias(0x811C9DC5,0x1374155B,25),new Alias(0x811C9DC5,0x16DD519E,32),new Alias(0x811C9DC5,0x24D8AA83,34),new Alias(0x811C9DC5,0x25A3FBC0,17),new Alias(0x811C9DC5,0x2EF1C4B8,33),new Alias(0x811C9DC5,0x30643189,13),new Alias(0x811C9DC5,0x3164E53F,41),new Alias(0x811C9DC5,0x3B9AD35C,30),new Alias(0x811C9DC5,0x3F799387,28),new Alias(0x811C9DC5,0x42771EB3,8),new Alias(0x811C9DC5,0x504C5891,1),new Alias(0x811C9DC5,0x50E1F7BE,31),new Alias(0x811C9DC5,0x57408D9E,14),new Alias(0x811C9DC5,0x57E497AE,39),new Alias(0x811C9DC5,0x5C1C2CE8,46),new Alias(0x811C9DC5,0x6E6D7F08,27),new Alias(0x811C9DC5,0x72677612,47),new Alias(0x811C9DC5,0x72AC5D68,48),new Alias(0x811C9DC5,0x7B308463,37),new Alias(0x811C9DC5,0x7FDAF08F,29),new Alias(0x811C9DC5,0x8B399753,11),new Alias(0x811C9DC5,0x90F786DE,40),new Alias(0x811C9DC5,0x94A4817B,18),new Alias(0x811C9DC5,0x9C788300,20),new Alias(0x811C9DC5,0x9F0EB671,6),new Alias(0x811C9DC5,0xA232CAA5,43),new Alias(0x811C9DC5,0xA4C81B63,42),new Alias(0x811C9DC5,0xA8564A3C,16),new Alias(0x811C9DC5,0xAF204D49,2),new Alias(0x811C9DC5,0xB0A4D3F0,23),new Alias(0x811C9DC5,0xB5C4E5C9,19),new Alias(0x811C9DC5,0xB6D1D107,38),new Alias(0x811C9DC5,0xB7090D60,22),new Alias(0x811C9DC5,0xC4C0E0DE,45),new Alias(0x811C9DC5,0xD0E2763D,3),new Alias(0x811C9DC5,0xD2163A00,10),new Alias(0x811C9DC5,0xDCF6345E,15),new Alias(0x811C9DC5,0xE729F6E8,12),new Alias(0x811C9DC5,0xEFB7A789,24),new Alias(0x811C9DC5,0xF47494CE,5),new Alias(0x811C9DC5,0xF57B7558,36),new Alias(0x811C9DC5,0xF6F1C6C2,21),new Alias(0x811C9DC5,0xFC10D6C8,9),new Alias(0x811C9DC5,0xFFE4EE9A,7)),
                List.of(new Alias(0x811C9DC5,0x3C7695DB,60),new Alias(0x811C9DC5,0x48E16077,53),new Alias(0x811C9DC5,0x49CA2D73,51),new Alias(0x811C9DC5,0x4D3AD753,54),new Alias(0x811C9DC5,0x5F7590A3,52),new Alias(0x811C9DC5,0x8B7D8062,59),new Alias(0x811C9DC5,0x8FB45D39,56),new Alias(0x811C9DC5,0x9686D294,58),new Alias(0x811C9DC5,0x98377E21,49),new Alias(0x811C9DC5,0x99B1D826,55),new Alias(0x811C9DC5,0xEFC56B13,50),new Alias(0x811C9DC5,0xFF7B8505,57)),
                List.of(new Alias(0x811C9DC5,0x01103DEB,0),new Alias(0x811C9DC5,0x25A3FBC0,17),new Alias(0x811C9DC5,0x30643189,13),new Alias(0x811C9DC5,0x42771EB3,8),new Alias(0x811C9DC5,0x5033FF29,4),new Alias(0x811C9DC5,0x504C5891,1),new Alias(0x811C9DC5,0x57408D9E,14),new Alias(0x811C9DC5,0x8B399753,11),new Alias(0x811C9DC5,0x94A4817B,18),new Alias(0x811C9DC5,0x9C788300,20),new Alias(0x811C9DC5,0x9F0EB671,6),new Alias(0x811C9DC5,0xA8564A3C,16),new Alias(0x811C9DC5,0xAF204D49,2),new Alias(0x811C9DC5,0xB0A4D3F0,23),new Alias(0x811C9DC5,0xB5C4E5C9,19),new Alias(0x811C9DC5,0xB7090D60,22),new Alias(0x811C9DC5,0xD0E2763D,3),new Alias(0x811C9DC5,0xD2163A00,10),new Alias(0x811C9DC5,0xDCF6345E,15),new Alias(0x811C9DC5,0xE729F6E8,12),new Alias(0x811C9DC5,0xEFB7A789,24),new Alias(0x811C9DC5,0xF47494CE,5),new Alias(0x811C9DC5,0xF6F1C6C2,21),new Alias(0x811C9DC5,0xFC10D6C8,9),new Alias(0x811C9DC5,0xFFE4EE9A,7)),
                0, 11, 8,25,-1,-1,-1,1);
    }

    // Locked original80C35726 SHA256 310004a81414eae02132ec331fd05403837a4248855ce59d6a01f19a5f0058b3
    private static Source source80C35726() {
        return new Source(0x80C35726, List.of(
            new Channel(0,0x8FB45D39,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000001L,0,255,254,65535,null),
            new Channel(1,0x1AACA139,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000002L,0,255,254,0,null),
            new Channel(2,0x25A3FBC0,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000004L,0,255,254,1,null),
            new Channel(3,0xDCF6345E,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000008L,0,255,254,2,null),
            new Channel(4,0x99B1D826,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000010L,0,255,254,65535,null),
            new Channel(5,0x6A1BA590,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000020L,0,255,254,65535,null),
            new Channel(6,0xE729F6E8,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000040L,0,255,254,3,null),
            new Channel(7,0xDC44E70B,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000080L,0,255,254,65535,null),
            new Channel(8,0xD2163A00,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000100L,0,255,254,65535,null),
            new Channel(9,0xFF04497C,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000200L,0,255,254,65535,null),
            new Channel(10,0x72AC5D68,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000400L,0,255,254,65535,null),
            new Channel(11,0x42771EB3,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000800L,0,255,254,65535,null)
        ),
                List.of(new Alias(0x811C9DC5,0x1AACA139,1),new Alias(0x811C9DC5,0x25A3FBC0,2),new Alias(0x811C9DC5,0xDCF6345E,3),new Alias(0x811C9DC5,0xE729F6E8,6)),
                List.of(new Alias(0x811C9DC5,0x42771EB3,11),new Alias(0x811C9DC5,0x72AC5D68,10),new Alias(0x811C9DC5,0xD2163A00,8),new Alias(0x811C9DC5,0xFF04497C,9)),
                List.of(new Alias(0x811C9DC5,0x1AACA139,1),new Alias(0x811C9DC5,0x25A3FBC0,2),new Alias(0x811C9DC5,0x6A1BA590,5),new Alias(0x811C9DC5,0x8FB45D39,0),new Alias(0x811C9DC5,0x99B1D826,4),new Alias(0x811C9DC5,0xDC44E70B,7),new Alias(0x811C9DC5,0xDCF6345E,3),new Alias(0x811C9DC5,0xE729F6E8,6)),
                0, 3, 8,8,-1,-1,-1,0);
    }

    // Locked original80C3576B SHA256 5c0e853af1494a8dc94c709d3ab04ac0cb498d2c27b2750d78a03035cf3c318f
    private static Source source80C3576B() {
        return new Source(0x80C3576B, List.of(
            new Channel(0,0xDCF6345E,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000001L,0,255,254,1,null),
            new Channel(1,0x99B1D826,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000002L,0,255,254,65535,null),
            new Channel(2,0x8FB45D39,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000004L,0,255,254,65535,null),
            new Channel(3,0x25A3FBC0,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000008L,0,255,254,0,null),
            new Channel(4,0x42771EB3,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000010L,0,255,254,65535,null)
        ),
                List.of(new Alias(0x811C9DC5,0x25A3FBC0,3),new Alias(0x811C9DC5,0xDCF6345E,0)),
                List.of(new Alias(0x811C9DC5,0x42771EB3,4)),
                List.of(new Alias(0x811C9DC5,0x25A3FBC0,3),new Alias(0x811C9DC5,0x8FB45D39,2),new Alias(0x811C9DC5,0x99B1D826,1),new Alias(0x811C9DC5,0xDCF6345E,0)),
                0, 0, 8,4,-1,-1,-1,0);
    }

    // Locked original80C357D9 SHA256 8c4f2242aade565a1ea03bba5dfcf1ff84d0af92b9b4efd8884de7c3b30893ca
    private static Source source80C357D9() {
        return new Source(0x80C357D9, List.of(
            new Channel(0,0x99B1D826,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000001L,0,255,254,65535,null),
            new Channel(1,0xEE8493A1,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000002L,0,255,254,3,null),
            new Channel(2,0xFD7DE602,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000004L,0,255,254,4,null),
            new Channel(3,0x25A3FBC0,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000008L,0,255,254,0,null),
            new Channel(4,0xDCF6345E,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000010L,0,255,254,1,null),
            new Channel(5,0xE729F6E8,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000020L,0,255,254,2,null),
            new Channel(6,0x414428AF,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000040L,0,255,254,65535,null),
            new Channel(7,0x8FB45D39,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000080L,0,255,254,65535,null),
            new Channel(8,0xDC44E70B,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000100L,0,255,254,65535,null),
            new Channel(9,0x42771EB3,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000200L,0,255,254,65535,null)
        ),
                List.of(new Alias(0x811C9DC5,0x25A3FBC0,3),new Alias(0x811C9DC5,0xDCF6345E,4),new Alias(0x811C9DC5,0xE729F6E8,5),new Alias(0x811C9DC5,0xEE8493A1,1),new Alias(0x811C9DC5,0xFD7DE602,2)),
                List.of(new Alias(0x811C9DC5,0x42771EB3,9)),
                List.of(new Alias(0x811C9DC5,0x25A3FBC0,3),new Alias(0x811C9DC5,0x414428AF,6),new Alias(0x811C9DC5,0x8FB45D39,7),new Alias(0x811C9DC5,0x99B1D826,0),new Alias(0x811C9DC5,0xDC44E70B,8),new Alias(0x811C9DC5,0xDCF6345E,4),new Alias(0x811C9DC5,0xE729F6E8,5),new Alias(0x811C9DC5,0xEE8493A1,1),new Alias(0x811C9DC5,0xFD7DE602,2)),
                0, 0, 8,9,-1,-1,-1,0);
    }

    // Locked original80C333C5 SHA256 3c36b217482f23d19cf799968063ee0e4d2f8cc3a42fd6ee744907f1edbf2a4b
    private static Source source80C333C5() {
        return new Source(0x80C333C5, List.of(
            new Channel(0,0xC4173DA8,ZERO,hex("42004c00"),List.of(new Vec4(0x3F800000,0x3F800000,0x3F800000,0x3F800000)),NO_INPUTS,0x0000000000000000L,1,255,254,1,new Interpolator(0x808095B8,3,0,ZERO,ZERO,hex("0300000000000000000000000000000000000000000000000000000000008040"))),
            new Channel(1,0xFF04497C,ZERO,hex("42004c00"),List.of(new Vec4(0x3F800000,0x3F800000,0x3F800000,0x3F800000)),NO_INPUTS,0x0000000000000000L,1,255,254,4,new Interpolator(0x808095B8,3,1,ZERO,ZERO,hex("0300000001000000000000000000000000000000000000000000000000008040"))),
            new Channel(2,0x2D8F0944,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x000000000000000CL,0,255,254,65535,null),
            new Channel(3,0x72AC5D68,ZERO,hex("4a004c00"),List.of(),new int[]{0x00000002},0x0000000000000000L,1,255,254,0,null),
            new Channel(4,0x538CF054,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000090L,0,255,254,65535,null),
            new Channel(5,0xD6FA8024,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000060L,0,255,254,65535,null),
            new Channel(6,0xE729F6E8,ZERO,hex("4a004c00"),List.of(),new int[]{0x00000005},0x0000000000000000L,1,255,254,3,null),
            new Channel(7,0xD2163A00,ZERO,hex("4a004c00"),List.of(),new int[]{0x00000004},0x0000000000000000L,1,255,254,2,null)
        ),
                List.of(new Alias(0x811C9DC5,0x72AC5D68,3),new Alias(0x811C9DC5,0xC4173DA8,0),new Alias(0x811C9DC5,0xD2163A00,7),new Alias(0x811C9DC5,0xE729F6E8,6),new Alias(0x811C9DC5,0xFF04497C,1)),
                List.of(new Alias(0x5F6317D5,0x72AC5D68,2),new Alias(0x5F6317D5,0xD2163A00,4),new Alias(0x5F6317D5,0xE729F6E8,5)),
                List.of(),
                -1, -1, 8,0,-1,-1,-1,2);
    }

    // Locked original80C30E65 SHA256 00398ce24dcf6f80148743b5c920308ad21db09d334130d881d9aa2680ea310f
    private static Source source80C30E65() {
        return new Source(0x80C30E65, List.of(
            new Channel(0,0xDC44E70B,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000001L,0,255,254,65535,null)
        ),
                List.of(),
                List.of(),
                List.of(new Alias(0x811C9DC5,0xDC44E70B,0)),
                -1, -1, 8,1,-1,-1,-1,0);
    }

    // Locked original80C31067 SHA256 9908a90e18f179a03b1dc3f601dff2a1e252fa3f5c555a1205a0ecafcdbcd369
    private static Source source80C31067() {
        return new Source(0x80C31067, List.of(
            new Channel(0,0x00BA7CA5,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000801L,0,255,254,0,null),
            new Channel(1,0xAC0E1403,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000802L,0,255,254,4,null),
            new Channel(2,0x0EFDDEBB,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000004L,0,255,254,1,null),
            new Channel(3,0x25A3FBC0,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000008L,0,255,254,2,null),
            new Channel(4,0xDCF6345E,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000010L,0,255,254,6,null),
            new Channel(5,0xCCC92960,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000020L,0,255,254,5,null),
            new Channel(6,0xD9BCCAC7,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000040L,0,255,254,65535,null),
            new Channel(7,0x785EC41D,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000080L,0,255,254,65535,null),
            new Channel(8,0x520E036D,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000100L,0,255,254,65535,null),
            new Channel(9,0x9757632B,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000200L,0,255,254,65535,null),
            new Channel(10,0x23F78DB7,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000400L,0,255,254,65535,null),
            new Channel(11,0x559A5DC4,ZERO,hex("4a004a014a0129002a2a290045002a2900134c00"),List.of(ZERO,ZERO,new Vec4(0x00000000,0x4970F0F1,0x00000000,0x00000000),new Vec4(0x00000000,0xC970F0E1,0x3F800000,0x3F800000),new Vec4(0x00000000,0x3F7FFFEF,0x3F800000,0x3F800000)),new int[]{0x00000001,0x00000000},0x0000000000000000L,1,255,254,3,null)
        ),
                List.of(new Alias(0x811C9DC5,0x00BA7CA5,0),new Alias(0x811C9DC5,0x0EFDDEBB,2),new Alias(0x811C9DC5,0x25A3FBC0,3),new Alias(0x811C9DC5,0x559A5DC4,11),new Alias(0x811C9DC5,0xAC0E1403,1),new Alias(0x811C9DC5,0xCCC92960,5),new Alias(0x811C9DC5,0xDCF6345E,4)),
                List.of(new Alias(0x811C9DC5,0x23F78DB7,10),new Alias(0x811C9DC5,0x520E036D,8),new Alias(0x811C9DC5,0x785EC41D,7),new Alias(0x811C9DC5,0x9757632B,9),new Alias(0x811C9DC5,0xD9BCCAC7,6)),
                List.of(new Alias(0x811C9DC5,0x00BA7CA5,0),new Alias(0x811C9DC5,0x0EFDDEBB,2),new Alias(0x811C9DC5,0x25A3FBC0,3),new Alias(0x811C9DC5,0xAC0E1403,1),new Alias(0x811C9DC5,0xCCC92960,5),new Alias(0x811C9DC5,0xDCF6345E,4)),
                0, 4, 8,6,-1,-1,-1,0);
    }

    // Locked original80A5B716 SHA256 446c285279c49272bbad2cd10eb4b4d50bbee5d4ea98e279b97f8405eb1e8ef2
    private static Source source80A5B716() {
        return new Source(0x80A5B716, List.of(
            new Channel(0,0x414428AF,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000001L,0,255,254,65535,null),
            new Channel(1,0xD3583E54,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000000L,0,255,254,65535,null),
            new Channel(2,0x9EAFCBCF,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000004L,0,255,254,65535,null),
            new Channel(3,0x8A4DE2D7,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000008L,0,255,254,65535,null),
            new Channel(4,0x23F78DB7,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000010L,0,255,254,65535,null)
        ),
                List.of(),
                List.of(new Alias(0x811C9DC5,0x23F78DB7,4),new Alias(0x811C9DC5,0x8A4DE2D7,3),new Alias(0x811C9DC5,0x9EAFCBCF,2)),
                List.of(new Alias(0x811C9DC5,0x414428AF,0)),
                0, 2, 8,1,-1,1,-1,0);
    }

    // Locked original80C310A4 SHA256 9bd718ce141d5f675a5661feacb15b8da78dedd05480cc3ff51ca2243ab4f154
    private static Source source80C310A4() {
        return new Source(0x80C310A4, List.of(
            new Channel(0,0x030450A1,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000001L,0,255,254,0,null),
            new Channel(1,0x678DA515,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000002L,0,255,254,6,null),
            new Channel(2,0x066031AE,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000204L,0,255,254,1,null),
            new Channel(3,0x0EFDDEBB,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000008L,0,255,254,2,null),
            new Channel(4,0xCCC92960,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000010L,0,255,254,8,null),
            new Channel(5,0x25A3FBC0,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000020L,0,255,254,4,null),
            new Channel(6,0xAC0E1403,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000040L,0,255,254,7,null),
            new Channel(7,0xDCF6345E,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000080L,0,255,254,9,null),
            new Channel(8,0xD3583E54,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000000L,0,255,254,65535,null),
            new Channel(9,0x414428AF,ZERO,hex("420042014a000203420242034a010302034c00"),List.of(new Vec4(0x41600000,0x41600000,0x41600000,0x41600000),new Vec4(0x3F800000,0x3F800000,0x3F800000,0x3F800000),new Vec4(0x3F800000,0x3F800000,0x3F800000,0x3F800000),new Vec4(0x3F0CCCCD,0x3F0CCCCD,0x3F0CCCCD,0x3F0CCCCD)),new int[]{0x00000002,0x0000000C},0x0000000000000000L,1,255,254,5,null),
            new Channel(10,0xFADC123B,ZERO,hex("42004c00"),List.of(new Vec4(0x3F800000,0x3F800000,0x3F800000,0x3F800000)),NO_INPUTS,0x0000000000000000L,1,255,254,11,null),
            new Channel(11,0x785EC41D,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000020000800L,0,255,254,65535,null),
            new Channel(12,0xE0862153,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000001200L,0,255,254,65535,null),
            new Channel(13,0xB17753D2,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000020002000L,0,255,254,65535,null),
            new Channel(14,0xC899BFA3,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000020004000L,0,255,254,65535,null),
            new Channel(15,0x23F78DB7,ZERO,hex("42004c00"),List.of(new Vec4(0x3F800000,0x3F800000,0x3F800000,0x3F800000)),NO_INPUTS,0x0000000000000000L,1,255,254,3,null),
            new Channel(16,0x5FD02203,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000020010000L,0,255,254,65535,null),
            new Channel(17,0x43DACDB4,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000020020000L,0,255,254,65535,null),
            new Channel(18,0x4F414548,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000020040000L,0,255,254,65535,null),
            new Channel(19,0xC3C637E8,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000020080000L,0,255,254,65535,null),
            new Channel(20,0x0A74B64A,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000020100000L,0,255,254,65535,null),
            new Channel(21,0x76AFAEF2,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000020200000L,0,255,254,65535,null),
            new Channel(22,0x658992DF,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000020400000L,0,255,254,65535,null),
            new Channel(23,0xC8E425F8,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000020800000L,0,255,254,65535,null),
            new Channel(24,0x9EAFCBCF,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000001000000L,0,255,254,65535,null),
            new Channel(25,0x8A4DE2D7,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000002000000L,0,255,254,65535,null),
            new Channel(26,0x520E036D,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000004000000L,0,255,254,65535,null),
            new Channel(27,0x270E8F60,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000008000000L,0,255,254,65535,null),
            new Channel(28,0xFF04497C,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000010000000L,0,255,254,65535,null),
            new Channel(29,0xEC4E3CE0,ZERO,hex("4a004a01014a024a0306014a04014a05014a06014a07014a08014a09014a0a4a0b06014c00"),List.of(),new int[]{0x0000000D,0x0000000E,0x0000000F,0x0000000B,0x00000010,0x00000011,0x00000012,0x00000013,0x00000014,0x00000015,0x00000016,0x00000017},0x0000000000000000L,1,255,254,10,null)
        ),
                List.of(new Alias(0x811C9DC5,0x030450A1,0),new Alias(0x811C9DC5,0x066031AE,2),new Alias(0x811C9DC5,0x0EFDDEBB,3),new Alias(0x811C9DC5,0x23F78DB7,15),new Alias(0x811C9DC5,0x25A3FBC0,5),new Alias(0x811C9DC5,0x414428AF,9),new Alias(0x811C9DC5,0x678DA515,1),new Alias(0x811C9DC5,0xAC0E1403,6),new Alias(0x811C9DC5,0xCCC92960,4),new Alias(0x811C9DC5,0xDCF6345E,7),new Alias(0x811C9DC5,0xEC4E3CE0,29),new Alias(0x811C9DC5,0xFADC123B,10)),
                List.of(new Alias(0x811C9DC5,0x0A74B64A,20),new Alias(0x811C9DC5,0x270E8F60,27),new Alias(0x811C9DC5,0x43DACDB4,17),new Alias(0x811C9DC5,0x4F414548,18),new Alias(0x811C9DC5,0x520E036D,26),new Alias(0x811C9DC5,0x5FD02203,16),new Alias(0x811C9DC5,0x658992DF,22),new Alias(0x811C9DC5,0x76AFAEF2,21),new Alias(0x811C9DC5,0x785EC41D,11),new Alias(0x811C9DC5,0x8A4DE2D7,25),new Alias(0x811C9DC5,0x9EAFCBCF,24),new Alias(0x811C9DC5,0xB17753D2,13),new Alias(0x811C9DC5,0xC3C637E8,19),new Alias(0x811C9DC5,0xC899BFA3,14),new Alias(0x811C9DC5,0xC8E425F8,23),new Alias(0x811C9DC5,0xE0862153,12),new Alias(0x811C9DC5,0xFF04497C,28)),
                List.of(new Alias(0x811C9DC5,0x030450A1,0),new Alias(0x811C9DC5,0x066031AE,2),new Alias(0x811C9DC5,0x0EFDDEBB,3),new Alias(0x811C9DC5,0x25A3FBC0,5),new Alias(0x811C9DC5,0x678DA515,1),new Alias(0x811C9DC5,0xAC0E1403,6),new Alias(0x811C9DC5,0xCCC92960,4),new Alias(0x811C9DC5,0xDCF6345E,7)),
                0, 16, 8,8,-1,8,-1,0);
    }

    // Locked original80C33ECE SHA256 e94c47fba092b03802868f992c4b30c30cc1f1c284023d680200d37df902cf38
    private static Source source80C33ECE() {
        return new Source(0x80C33ECE, List.of(
            new Channel(0,0xDC44E70B,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000001L,0,255,254,65535,null),
            new Channel(1,0x790D7C72,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000002L,0,255,254,65535,null),
            new Channel(2,0x4DB89B6E,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000004L,0,255,254,65535,null),
            new Channel(3,0xE729F6E8,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000008L,0,255,254,65535,null)
        ),
                List.of(),
                List.of(new Alias(0x811C9DC5,0x4DB89B6E,2),new Alias(0x811C9DC5,0x790D7C72,1),new Alias(0x811C9DC5,0xE729F6E8,3)),
                List.of(new Alias(0x811C9DC5,0xDC44E70B,0)),
                0, 2, 8,1,-1,-1,-1,0);
    }

    // Locked original80C31161 SHA256 c35c0145ac7609b628678ca7ec203a02b582961b076f851d127a83ac7f3e6523
    private static Source source80C31161() {
        return new Source(0x80C31161, List.of(
            new Channel(0,0xDCF6345E,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000001L,0,255,254,6,null),
            new Channel(1,0xCCC92960,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000002L,0,255,254,5,null),
            new Channel(2,0xDC44E70B,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000004L,0,255,254,65535,null),
            new Channel(3,0xA8A38D1E,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000008L,0,255,254,4,null),
            new Channel(4,0x0EFDDEBB,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000010L,0,255,254,0,null),
            new Channel(5,0x414428AF,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000020L,0,255,254,65535,null),
            new Channel(6,0x76FA53B8,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000040L,0,255,254,2,null),
            new Channel(7,0x140C7177,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000080L,0,255,254,1,null),
            new Channel(8,0xD3583E54,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000000L,0,255,254,65535,null),
            new Channel(9,0xB17753D2,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000800200L,0,255,254,65535,null),
            new Channel(10,0xFADC123B,ZERO,hex("42004c00"),List.of(new Vec4(0x3F800000,0x3F800000,0x3F800000,0x3F800000)),NO_INPUTS,0x0000000000000000L,1,255,254,8,null),
            new Channel(11,0xC899BFA3,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000800800L,0,255,254,65535,null),
            new Channel(12,0x785EC41D,ZERO,hex("42004c00"),List.of(new Vec4(0x3F800000,0x3F800000,0x3F800000,0x3F800000)),NO_INPUTS,0x0000000000000000L,1,255,254,3,null),
            new Channel(13,0x43DACDB4,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000802000L,0,255,254,65535,null),
            new Channel(14,0x4F414548,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000804000L,0,255,254,65535,null),
            new Channel(15,0xC3C637E8,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000808000L,0,255,254,65535,null),
            new Channel(16,0x0A74B64A,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000810000L,0,255,254,65535,null),
            new Channel(17,0x76AFAEF2,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000820000L,0,255,254,65535,null),
            new Channel(18,0x658992DF,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000840000L,0,255,254,65535,null),
            new Channel(19,0xC8E425F8,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000880000L,0,255,254,65535,null),
            new Channel(20,0x23F78DB7,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000900000L,0,255,254,65535,null),
            new Channel(21,0x9EAFCBCF,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000200000L,0,255,254,65535,null),
            new Channel(22,0x5FD02203,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000C00000L,0,255,254,65535,null),
            new Channel(23,0xEC4E3CE0,ZERO,hex("4a004a01014a024a0306014a04014a05014a06014a07014a08014a09014a0a4a0b06014c00"),List.of(),new int[]{0x00000009,0x0000000B,0x00000014,0x0000000C,0x00000016,0x0000000D,0x0000000E,0x0000000F,0x00000010,0x00000011,0x00000012,0x00000013},0x0000000000000000L,1,255,254,7,null)
        ),
                List.of(new Alias(0x811C9DC5,0x0EFDDEBB,4),new Alias(0x811C9DC5,0x140C7177,7),new Alias(0x811C9DC5,0x76FA53B8,6),new Alias(0x811C9DC5,0x785EC41D,12),new Alias(0x811C9DC5,0xA8A38D1E,3),new Alias(0x811C9DC5,0xCCC92960,1),new Alias(0x811C9DC5,0xDCF6345E,0),new Alias(0x811C9DC5,0xEC4E3CE0,23),new Alias(0x811C9DC5,0xFADC123B,10)),
                List.of(new Alias(0x811C9DC5,0x0A74B64A,16),new Alias(0x811C9DC5,0x23F78DB7,20),new Alias(0x811C9DC5,0x43DACDB4,13),new Alias(0x811C9DC5,0x4F414548,14),new Alias(0x811C9DC5,0x5FD02203,22),new Alias(0x811C9DC5,0x658992DF,18),new Alias(0x811C9DC5,0x76AFAEF2,17),new Alias(0x811C9DC5,0x9EAFCBCF,21),new Alias(0x811C9DC5,0xB17753D2,9),new Alias(0x811C9DC5,0xC3C637E8,15),new Alias(0x811C9DC5,0xC899BFA3,11),new Alias(0x811C9DC5,0xC8E425F8,19)),
                List.of(new Alias(0x811C9DC5,0x0EFDDEBB,4),new Alias(0x811C9DC5,0x140C7177,7),new Alias(0x811C9DC5,0x414428AF,5),new Alias(0x811C9DC5,0x76FA53B8,6),new Alias(0x811C9DC5,0xA8A38D1E,3),new Alias(0x811C9DC5,0xCCC92960,1),new Alias(0x811C9DC5,0xDC44E70B,2),new Alias(0x811C9DC5,0xDCF6345E,0)),
                0, 11, 8,8,-1,8,-1,0);
    }

    // Locked original80D8E5E7 SHA256 0505a95885325c2d6f784130fead8349bbb9333a18ef6dcbb327cfcdefc0b122
    private static Source source80D8E5E7() {
        return new Source(0x80D8E5E7, List.of(
            new Channel(0,0xDC44E70B,ZERO,NO_PROGRAM,List.of(),NO_INPUTS,0x0000000000000001L,0,255,254,65535,null)
        ),
                List.of(),
                List.of(new Alias(0x811C9DC5,0xDC44E70B,0)),
                List.of(),
                0, 0, 8,0,-1,-1,-1,0);
    }

    // Locked original80A5B4A9 SHA256 8524638edfed3d3b96132957cdd25fcc647ec6d1dabdd2e28634d44ea87b8c60
    private static Source source80A5B4A9() {
        return new Source(0x80A5B4A9, List.of(

        ),
                List.of(),
                List.of(),
                List.of(),
                -1, -1, 8,0,-1,-1,-1,0);
    }
}
