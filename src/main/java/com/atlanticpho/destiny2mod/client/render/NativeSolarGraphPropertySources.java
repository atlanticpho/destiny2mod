package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Preserve getter order within each wrapper. Only actors own mutable parameter values. */
final class NativeSolarGraphPropertySources {
    record Row(int wrapper,int graph,int channel,NativeSolarMcActorGraphBridge.SourcePort port,
               int runtimeSchema,int originalGetter,Vec4 defaultValue,Integer teamCached50Bits) {
        boolean hasDefault(){return defaultValue!=null;}
    }
    private static final Map<NativeSolarMcActorGraphBridge.SourcePort,Row> PORTS_80A5A74D;
    static {
        var ports=new LinkedHashMap<NativeSolarMcActorGraphBridge.SourcePort,Row>(34);
        Row row;
        row=new Row(0x80A5A74D,0x80C34750,0,new NativeSolarMcActorGraphBridge.SourcePort(0x80A5A672,672,2032,0x80C3A6A3,1,0x01103DEB),0x8080875C,0x016CADA0,new Vec4(0x3F800000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80A5A74D,0x80C34750,1,new NativeSolarMcActorGraphBridge.SourcePort(0x80A5A672,720,2112,0x80C3A6A3,1,0x504C5891),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80A5A74D,0x80C34750,2,new NativeSolarMcActorGraphBridge.SourcePort(0x80A5A672,1488,3392,0x80C3A6A3,1,0xAF204D49),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80A5A74D,0x80C34750,3,new NativeSolarMcActorGraphBridge.SourcePort(0x80A5A672,1440,3312,0x80C3A6A3,1,0xD0E2763D),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80A5A74D,0x80C34750,4,new NativeSolarMcActorGraphBridge.SourcePort(0x80C3474B,192,8768,0x80C3A59B,8,0x5033FF29),0x80803648,0x00B049B0,null,null);
        ports.put(row.port(),row);
        row=new Row(0x80A5A74D,0x80C34750,5,new NativeSolarMcActorGraphBridge.SourcePort(0x80A5A672,1344,3152,0x80C3A6A3,1,0xF47494CE),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80A5A74D,0x80C34750,6,new NativeSolarMcActorGraphBridge.SourcePort(0x80A5A672,1296,3072,0x80C3A6A3,1,0x9F0EB671),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80A5A74D,0x80C34750,7,new NativeSolarMcActorGraphBridge.SourcePort(0x80A5A672,1392,3232,0x80C3A6A3,1,0xFFE4EE9A),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80A5A74D,0x80C34750,8,new NativeSolarMcActorGraphBridge.SourcePort(0x80A5A672,1200,2912,0x80C3A6A3,1,0x42771EB3),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80A5A74D,0x80C34750,9,new NativeSolarMcActorGraphBridge.SourcePort(0x80A5A672,1152,2832,0x80C3A6A3,1,0xFC10D6C8),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80A5A74D,0x80C34750,10,new NativeSolarMcActorGraphBridge.SourcePort(0x80C3474B,2656,9400,0x80C36ABF,41,0xD2163A00),0x8080364D,0x006646F0,null,null);
        ports.put(row.port(),row);
        row=new Row(0x80A5A74D,0x80C34750,11,new NativeSolarMcActorGraphBridge.SourcePort(0x80C3474B,192,8648,0x80C3A598,5,0x8B399753),0x80803648,0x00B05580,null,null);
        ports.put(row.port(),row);
        row=new Row(0x80A5A74D,0x80C34750,12,new NativeSolarMcActorGraphBridge.SourcePort(0x80C3A8C9,192,408,0x80C3A8C5,5,0xE729F6E8),0x808032A9,0x00082BD0,null,0xBF800000);
        ports.put(row.port(),row);
        row=new Row(0x80A5A74D,0x80C34750,13,new NativeSolarMcActorGraphBridge.SourcePort(0x80A5A672,1248,2992,0x80C3A6A3,1,0x30643189),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80A5A74D,0x80C34750,14,new NativeSolarMcActorGraphBridge.SourcePort(0x80A5A672,1104,2752,0x80C3A6A3,1,0x57408D9E),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80A5A74D,0x80C34750,15,new NativeSolarMcActorGraphBridge.SourcePort(0x80A5A672,1056,2672,0x80C3A6A3,1,0xDCF6345E),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80A5A74D,0x80C34750,16,new NativeSolarMcActorGraphBridge.SourcePort(0x80A5A672,1008,2592,0x80C3A6A3,1,0xA8564A3C),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80A5A74D,0x80C34750,17,new NativeSolarMcActorGraphBridge.SourcePort(0x80A5A672,960,2512,0x80C3A6A3,1,0x25A3FBC0),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80A5A74D,0x80C34750,18,new NativeSolarMcActorGraphBridge.SourcePort(0x80A5A672,912,2432,0x80C3A6A3,1,0x94A4817B),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80A5A74D,0x80C34750,19,new NativeSolarMcActorGraphBridge.SourcePort(0x80A5A672,864,2352,0x80C3A6A3,1,0xB5C4E5C9),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80A5A74D,0x80C34750,20,new NativeSolarMcActorGraphBridge.SourcePort(0x80A5A672,816,2272,0x80C3A6A3,1,0x9C788300),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80A5A74D,0x80C34750,21,new NativeSolarMcActorGraphBridge.SourcePort(0x80A5A672,576,1872,0x80C3A6A3,1,0xF6F1C6C2),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80A5A74D,0x80C34750,22,new NativeSolarMcActorGraphBridge.SourcePort(0x80A5A672,528,1792,0x80C3A6A3,1,0xB7090D60),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80A5A74D,0x80C34750,23,new NativeSolarMcActorGraphBridge.SourcePort(0x80A5A672,768,2192,0x80C3A6A3,1,0xB0A4D3F0),0x8080875C,0x016CADA0,new Vec4(0x3F800000,0x3F800000,0x3F800000,0x3F800000),null);
        ports.put(row.port(),row);
        row=new Row(0x80A5A74D,0x80C34750,24,new NativeSolarMcActorGraphBridge.SourcePort(0x80A5A672,624,1952,0x80C3A6A3,1,0xEFB7A789),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        PORTS_80A5A74D=Collections.unmodifiableMap(ports);
    }
    private static final Map<NativeSolarMcActorGraphBridge.SourcePort,Row> PORTS_80A5A77F;
    static {
        var ports=new LinkedHashMap<NativeSolarMcActorGraphBridge.SourcePort,Row>(11);
        Row row;
        row=new Row(0x80A5A77F,0x80C35726,0,new NativeSolarMcActorGraphBridge.SourcePort(0x80A5A755,352,688,0x80C3A659,1,0x8FB45D39),0x80808768,0x016CAD70,Vec4.broadcastBits(0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80A5A77F,0x80C35726,1,new NativeSolarMcActorGraphBridge.SourcePort(0x80A5A754,368,4728,0x80C3A895,24,0x1AACA139),0x80802DCC,0x00BDE350,null,null);
        ports.put(row.port(),row);
        row=new Row(0x80A5A77F,0x80C35726,2,new NativeSolarMcActorGraphBridge.SourcePort(0x80C3727A,528,880,0x80C3A6A3,1,0x25A3FBC0),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80A5A77F,0x80C35726,3,new NativeSolarMcActorGraphBridge.SourcePort(0x80C3727A,576,960,0x80C3A6A3,1,0xDCF6345E),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80A5A77F,0x80C35726,4,new NativeSolarMcActorGraphBridge.SourcePort(0x80A5A755,304,608,0x80C3A659,1,0x99B1D826),0x80808768,0x016CAD70,Vec4.broadcastBits(0x3F800000),null);
        ports.put(row.port(),row);
        row=new Row(0x80A5A77F,0x80C35726,5,new NativeSolarMcActorGraphBridge.SourcePort(0x80C30946,256,1976,0x80C3A771,25,0x6A1BA590),0x8080916A,0x0026EE10,null,null);
        ports.put(row.port(),row);
        row=new Row(0x80A5A77F,0x80C35726,6,new NativeSolarMcActorGraphBridge.SourcePort(0x80C3A8C9,192,408,0x80C3A8C5,5,0xE729F6E8),0x808032A9,0x00082BD0,null,0xBF800000);
        ports.put(row.port(),row);
        row=new Row(0x80A5A77F,0x80C35726,7,new NativeSolarMcActorGraphBridge.SourcePort(0x80A5B72D,208,832,0x80A5B72C,15,0xDC44E70B),0x808040FF,0x00851E80,null,null);
        ports.put(row.port(),row);
        PORTS_80A5A77F=Collections.unmodifiableMap(ports);
    }
    private static final Map<NativeSolarMcActorGraphBridge.SourcePort,Row> PORTS_80A5A7BD;
    static {
        var ports=new LinkedHashMap<NativeSolarMcActorGraphBridge.SourcePort,Row>(6);
        Row row;
        row=new Row(0x80A5A7BD,0x80C3576B,0,new NativeSolarMcActorGraphBridge.SourcePort(0x80C3727A,576,960,0x80C3A6A3,1,0xDCF6345E),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80A5A7BD,0x80C3576B,1,new NativeSolarMcActorGraphBridge.SourcePort(0x80A5A755,304,608,0x80C3A659,1,0x99B1D826),0x80808768,0x016CAD70,Vec4.broadcastBits(0x3F800000),null);
        ports.put(row.port(),row);
        row=new Row(0x80A5A7BD,0x80C3576B,2,new NativeSolarMcActorGraphBridge.SourcePort(0x80A5A755,352,688,0x80C3A659,1,0x8FB45D39),0x80808768,0x016CAD70,Vec4.broadcastBits(0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80A5A7BD,0x80C3576B,3,new NativeSolarMcActorGraphBridge.SourcePort(0x80C3727A,528,880,0x80C3A6A3,1,0x25A3FBC0),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        PORTS_80A5A7BD=Collections.unmodifiableMap(ports);
    }
    private static final Map<NativeSolarMcActorGraphBridge.SourcePort,Row> PORTS_80C3293C;
    static {
        var ports=new LinkedHashMap<NativeSolarMcActorGraphBridge.SourcePort,Row>(2);
        Row row;
        row=new Row(0x80C3293C,0x80C30E65,0,new NativeSolarMcActorGraphBridge.SourcePort(0x80A5B72D,208,832,0x80A5B72C,15,0xDC44E70B),0x808040FF,0x00851E80,null,null);
        ports.put(row.port(),row);
        PORTS_80C3293C=Collections.unmodifiableMap(ports);
    }
    private static final Map<NativeSolarMcActorGraphBridge.SourcePort,Row> PORTS_80C3BA57;
    static {
        var ports=new LinkedHashMap<NativeSolarMcActorGraphBridge.SourcePort,Row>(9);
        Row row;
        row=new Row(0x80C3BA57,0x80C31067,0,new NativeSolarMcActorGraphBridge.SourcePort(0x80C3BA55,768,1472,0x80C3A6A3,1,0x00BA7CA5),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80C3BA57,0x80C31067,1,new NativeSolarMcActorGraphBridge.SourcePort(0x80C3BA55,528,1072,0x80C3A6A3,1,0xAC0E1403),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80C3BA57,0x80C31067,2,new NativeSolarMcActorGraphBridge.SourcePort(0x80C3BA55,576,1152,0x80C3A6A3,1,0x0EFDDEBB),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80C3BA57,0x80C31067,3,new NativeSolarMcActorGraphBridge.SourcePort(0x80C3BA55,624,1232,0x80C3A6A3,1,0x25A3FBC0),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80C3BA57,0x80C31067,4,new NativeSolarMcActorGraphBridge.SourcePort(0x80C3BA55,672,1312,0x80C3A6A3,1,0xDCF6345E),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80C3BA57,0x80C31067,5,new NativeSolarMcActorGraphBridge.SourcePort(0x80C3BA55,720,1392,0x80C3A6A3,1,0xCCC92960),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        PORTS_80C3BA57=Collections.unmodifiableMap(ports);
    }
    private static final Map<NativeSolarMcActorGraphBridge.SourcePort,Row> PORTS_80A5AD9E;
    static {
        var ports=new LinkedHashMap<NativeSolarMcActorGraphBridge.SourcePort,Row>(13);
        Row row;
        row=new Row(0x80A5AD9E,0x80C357D9,0,new NativeSolarMcActorGraphBridge.SourcePort(0x80A5A755,304,608,0x80C3A659,1,0x99B1D826),0x80808768,0x016CAD70,Vec4.broadcastBits(0x3F800000),null);
        ports.put(row.port(),row);
        row=new Row(0x80A5AD9E,0x80C357D9,1,new NativeSolarMcActorGraphBridge.SourcePort(0x80C357D6,11040,45008,0x80C3A7E8,0,0xEE8493A1),0x8080816E,0x016473E0,null,null);
        ports.put(row.port(),row);
        row=new Row(0x80A5AD9E,0x80C357D9,2,new NativeSolarMcActorGraphBridge.SourcePort(0x80C357D6,11104,45064,0x80C3A7E8,0,0xFD7DE602),0x8080816E,0x016473E0,null,null);
        ports.put(row.port(),row);
        row=new Row(0x80A5AD9E,0x80C357D9,3,new NativeSolarMcActorGraphBridge.SourcePort(0x80C3727A,528,880,0x80C3A6A3,1,0x25A3FBC0),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80A5AD9E,0x80C357D9,4,new NativeSolarMcActorGraphBridge.SourcePort(0x80C3727A,576,960,0x80C3A6A3,1,0xDCF6345E),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80A5AD9E,0x80C357D9,5,new NativeSolarMcActorGraphBridge.SourcePort(0x80C3A8C9,192,408,0x80C3A8C5,5,0xE729F6E8),0x808032A9,0x00082BD0,null,0xBF800000);
        ports.put(row.port(),row);
        row=new Row(0x80A5AD9E,0x80C357D9,6,new NativeSolarMcActorGraphBridge.SourcePort(0x80C3576D,592,3120,0x80C3A792,10,0x414428AF),0x80802EA3,0x00B80960,null,null);
        ports.put(row.port(),row);
        row=new Row(0x80A5AD9E,0x80C357D9,7,new NativeSolarMcActorGraphBridge.SourcePort(0x80A5A755,352,688,0x80C3A659,1,0x8FB45D39),0x80808768,0x016CAD70,Vec4.broadcastBits(0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80A5AD9E,0x80C357D9,8,new NativeSolarMcActorGraphBridge.SourcePort(0x80A5B72D,208,832,0x80A5B72C,15,0xDC44E70B),0x808040FF,0x00851E80,null,null);
        ports.put(row.port(),row);
        PORTS_80A5AD9E=Collections.unmodifiableMap(ports);
    }
    private static final Map<NativeSolarMcActorGraphBridge.SourcePort,Row> PORTS_80C3A65F;
    static {
        var ports=new LinkedHashMap<NativeSolarMcActorGraphBridge.SourcePort,Row>(2);
        Row row;
        row=new Row(0x80C3A65F,0x80A5B716,0,new NativeSolarMcActorGraphBridge.SourcePort(0x80A5B712,400,2368,0x80C3A792,10,0x414428AF),0x80802EA3,0x00B80960,null,null);
        ports.put(row.port(),row);
        PORTS_80C3A65F=Collections.unmodifiableMap(ports);
    }
    private static final Map<NativeSolarMcActorGraphBridge.SourcePort,Row> PORTS_80C3BA81;
    static {
        var ports=new LinkedHashMap<NativeSolarMcActorGraphBridge.SourcePort,Row>(11);
        Row row;
        row=new Row(0x80C3BA81,0x80C310A4,0,new NativeSolarMcActorGraphBridge.SourcePort(0x80C31069,3056,7920,0x80C3A668,0,0x030450A1),0x80804003,0x01724420,null,null);
        ports.put(row.port(),row);
        row=new Row(0x80C3BA81,0x80C310A4,1,new NativeSolarMcActorGraphBridge.SourcePort(0x80C31069,3088,7984,0x80C3A668,0,0x678DA515),0x80804003,0x01724420,null,null);
        ports.put(row.port(),row);
        row=new Row(0x80C3BA81,0x80C310A4,2,new NativeSolarMcActorGraphBridge.SourcePort(0x80C31069,3024,7856,0x80C3A668,0,0x066031AE),0x80804003,0x01724420,null,null);
        ports.put(row.port(),row);
        row=new Row(0x80C3BA81,0x80C310A4,3,new NativeSolarMcActorGraphBridge.SourcePort(0x80C3BA7F,576,1104,0x80C3A6A3,1,0x0EFDDEBB),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80C3BA81,0x80C310A4,4,new NativeSolarMcActorGraphBridge.SourcePort(0x80C3BA7F,720,1344,0x80C3A6A3,1,0xCCC92960),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80C3BA81,0x80C310A4,5,new NativeSolarMcActorGraphBridge.SourcePort(0x80C3BA7F,624,1184,0x80C3A6A3,1,0x25A3FBC0),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80C3BA81,0x80C310A4,6,new NativeSolarMcActorGraphBridge.SourcePort(0x80C3BA7F,528,1024,0x80C3A6A3,1,0xAC0E1403),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80C3BA81,0x80C310A4,7,new NativeSolarMcActorGraphBridge.SourcePort(0x80C3BA7F,672,1264,0x80C3A6A3,1,0xDCF6345E),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        PORTS_80C3BA81=Collections.unmodifiableMap(ports);
    }
    private static final Map<NativeSolarMcActorGraphBridge.SourcePort,Row> PORTS_80C3BA83;
    static {
        var ports=new LinkedHashMap<NativeSolarMcActorGraphBridge.SourcePort,Row>(11);
        Row row;
        row=new Row(0x80C3BA83,0x80C310A4,0,new NativeSolarMcActorGraphBridge.SourcePort(0x80C31163,3056,7920,0x80C3A668,0,0x030450A1),0x80804003,0x01724420,null,null);
        ports.put(row.port(),row);
        row=new Row(0x80C3BA83,0x80C310A4,1,new NativeSolarMcActorGraphBridge.SourcePort(0x80C31163,3088,7984,0x80C3A668,0,0x678DA515),0x80804003,0x01724420,null,null);
        ports.put(row.port(),row);
        row=new Row(0x80C3BA83,0x80C310A4,2,new NativeSolarMcActorGraphBridge.SourcePort(0x80C31163,3024,7856,0x80C3A668,0,0x066031AE),0x80804003,0x01724420,null,null);
        ports.put(row.port(),row);
        row=new Row(0x80C3BA83,0x80C310A4,3,new NativeSolarMcActorGraphBridge.SourcePort(0x80C3BA7F,576,1104,0x80C3A6A3,1,0x0EFDDEBB),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80C3BA83,0x80C310A4,4,new NativeSolarMcActorGraphBridge.SourcePort(0x80C3BA7F,720,1344,0x80C3A6A3,1,0xCCC92960),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80C3BA83,0x80C310A4,5,new NativeSolarMcActorGraphBridge.SourcePort(0x80C3BA7F,624,1184,0x80C3A6A3,1,0x25A3FBC0),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80C3BA83,0x80C310A4,6,new NativeSolarMcActorGraphBridge.SourcePort(0x80C3BA7F,528,1024,0x80C3A6A3,1,0xAC0E1403),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80C3BA83,0x80C310A4,7,new NativeSolarMcActorGraphBridge.SourcePort(0x80C3BA7F,672,1264,0x80C3A6A3,1,0xDCF6345E),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        PORTS_80C3BA83=Collections.unmodifiableMap(ports);
    }
    private static final Map<NativeSolarMcActorGraphBridge.SourcePort,Row> PORTS_80C304C9;
    static {
        var ports=new LinkedHashMap<NativeSolarMcActorGraphBridge.SourcePort,Row>(2);
        Row row;
        row=new Row(0x80C304C9,0x80C33ECE,0,new NativeSolarMcActorGraphBridge.SourcePort(0x80A5B72D,208,832,0x80A5B72C,15,0xDC44E70B),0x808040FF,0x00851E80,null,null);
        ports.put(row.port(),row);
        PORTS_80C304C9=Collections.unmodifiableMap(ports);
    }
    private static final Map<NativeSolarMcActorGraphBridge.SourcePort,Row> PORTS_80C3BA42;
    static {
        var ports=new LinkedHashMap<NativeSolarMcActorGraphBridge.SourcePort,Row>(11);
        Row row;
        row=new Row(0x80C3BA42,0x80C31161,0,new NativeSolarMcActorGraphBridge.SourcePort(0x80C31160,576,1104,0x80C3A6A3,1,0xDCF6345E),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80C3BA42,0x80C31161,1,new NativeSolarMcActorGraphBridge.SourcePort(0x80C31160,624,1184,0x80C3A6A3,1,0xCCC92960),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80C3BA42,0x80C31161,2,new NativeSolarMcActorGraphBridge.SourcePort(0x80A5B72D,208,832,0x80A5B72C,15,0xDC44E70B),0x808040FF,0x00851E80,null,null);
        ports.put(row.port(),row);
        row=new Row(0x80C3BA42,0x80C31161,3,new NativeSolarMcActorGraphBridge.SourcePort(0x80C3115E,6736,40240,0x80C3A7E8,0,0xA8A38D1E),0x8080816E,0x016473E0,null,null);
        ports.put(row.port(),row);
        row=new Row(0x80C3BA42,0x80C31161,4,new NativeSolarMcActorGraphBridge.SourcePort(0x80C31160,528,1024,0x80C3A6A3,1,0x0EFDDEBB),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80C3BA42,0x80C31161,5,new NativeSolarMcActorGraphBridge.SourcePort(0x80C310A6,400,2368,0x80C3A792,10,0x414428AF),0x80802EA3,0x00B80960,null,null);
        ports.put(row.port(),row);
        row=new Row(0x80C3BA42,0x80C31161,6,new NativeSolarMcActorGraphBridge.SourcePort(0x80C31160,672,1264,0x80C3A6A3,1,0x76FA53B8),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        row=new Row(0x80C3BA42,0x80C31161,7,new NativeSolarMcActorGraphBridge.SourcePort(0x80C31160,720,1344,0x80C3A6A3,1,0x140C7177),0x8080875C,0x016CADA0,new Vec4(0x00000000,0x00000000,0x00000000,0x00000000),null);
        ports.put(row.port(),row);
        PORTS_80C3BA42=Collections.unmodifiableMap(ports);
    }
    static Map<NativeSolarMcActorGraphBridge.SourcePort,Row> ports(int wrapper){
        return switch(wrapper){
            case 0x80A5A74D -> PORTS_80A5A74D;
            case 0x80A5A77F -> PORTS_80A5A77F;
            case 0x80A5A7BD -> PORTS_80A5A7BD;
            case 0x80C3293C -> PORTS_80C3293C;
            case 0x80C3BA57 -> PORTS_80C3BA57;
            case 0x80A5AD9E -> PORTS_80A5AD9E;
            case 0x80C3A65F -> PORTS_80C3A65F;
            case 0x80C3BA81 -> PORTS_80C3BA81;
            case 0x80C3BA83 -> PORTS_80C3BA83;
            case 0x80C304C9 -> PORTS_80C304C9;
            case 0x80C3BA42 -> PORTS_80C3BA42;
            default -> Map.of();
        };
    }
    private NativeSolarGraphPropertySources() {}
}
