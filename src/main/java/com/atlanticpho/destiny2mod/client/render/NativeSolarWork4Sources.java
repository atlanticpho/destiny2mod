package com.atlanticpho.destiny2mod.client.render;

import java.util.List;
import java.util.Map;

/** Original Work4 fields consumed by the fixed timeline and its particle installer. */
final class NativeSolarWork4Sources {
    static final Map<Integer,List<NativeSolarWork4.Definition>> SOURCES=prepareSources();
    static NativeSolarWork4.Definition require(int sequence,int work) {
        var rows=SOURCES.get(sequence);
        if(rows==null)throw new IllegalArgumentException("Unowned source particle sequence");
        for(int i=0;i<rows.size();i++){
            var row=rows.get(i);
            if(row.workIndex()==work)return row;
        }
        throw new IllegalArgumentException("Unowned original particle Work");
    }
    private static Map<Integer,List<NativeSolarWork4.Definition>> prepareSources(){
        var result=java.util.LinkedHashMap.<Integer,List<NativeSolarWork4.Definition>>newLinkedHashMap(13);
        result.put(0x80C3474F,source80C3474F());
        result.put(0x80C35721,source80C35721());
        result.put(0x80C3576A,source80C3576A());
        result.put(0x80C333C1,source80C333C1());
        result.put(0x80C359DC,source80C359DC());
        result.put(0x80C357D6,source80C357D6());
        result.put(0x80A5B717,source80A5B717());
        result.put(0x80C3106B,source80C3106B());
        result.put(0x80C3109E,source80C3109E());
        result.put(0x80C33EC1,source80C33EC1());
        result.put(0x80C310A7,source80C310A7());
        result.put(0x80C3115E,source80C3115E());
        result.put(0x80D8D8FC,source80D8D8FC());
        return java.util.Collections.unmodifiableMap(result);
    }
    private static List<NativeSolarWork4.Definition> source80C3474F() {
        return List.of(
            new NativeSolarWork4.Definition(0x80C3474F,0,6952,List.of(new NativeSolarWork4.ParticleRow(0,7248,3,7288,0x80C3212A,-1))),
            new NativeSolarWork4.Definition(0x80C3474F,1,7544,List.of(new NativeSolarWork4.ParticleRow(0,7840,3,7880,0x80C3212C,-1))),
            new NativeSolarWork4.Definition(0x80C3474F,3,8696,List.of(new NativeSolarWork4.ParticleRow(0,8992,1,9032,0x80C32132,-1))),
            new NativeSolarWork4.Definition(0x80C3474F,4,9288,List.of(new NativeSolarWork4.ParticleRow(0,9584,1,9624,0x80C3213A,-1))),
            new NativeSolarWork4.Definition(0x80C3474F,5,9880,List.of(new NativeSolarWork4.ParticleRow(0,10176,1,10216,0x80C3213F,-1))),
            new NativeSolarWork4.Definition(0x80C3474F,6,10472,List.of(new NativeSolarWork4.ParticleRow(0,10768,1,10808,0x80C32145,-1))),
            new NativeSolarWork4.Definition(0x80C3474F,7,11064,List.of(new NativeSolarWork4.ParticleRow(0,11360,1,11400,0x80C3214B,-1))),
            new NativeSolarWork4.Definition(0x80C3474F,8,11656,List.of(new NativeSolarWork4.ParticleRow(0,11952,1,11992,0x80C32151,-1))),
            new NativeSolarWork4.Definition(0x80C3474F,9,12248,List.of(new NativeSolarWork4.ParticleRow(0,12544,1,12584,0x80C32158,-1))),
            new NativeSolarWork4.Definition(0x80C3474F,11,13336,List.of(new NativeSolarWork4.ParticleRow(0,13632,1,13672,0x80C32160,-1))),
            new NativeSolarWork4.Definition(0x80C3474F,13,14488,List.of(new NativeSolarWork4.ParticleRow(0,14784,2,14824,0x80C3216C,-1)))
        );
    }

    private static List<NativeSolarWork4.Definition> source80C35721() {
        return List.of(
            new NativeSolarWork4.Definition(0x80C35721,2,6312,List.of(new NativeSolarWork4.ParticleRow(0,6608,2,6648,0x80C356FB,-1))),
            new NativeSolarWork4.Definition(0x80C35721,3,6904,List.of(new NativeSolarWork4.ParticleRow(0,7200,1,7240,0x80C35700,-1))),
            new NativeSolarWork4.Definition(0x80C35721,4,7496,List.of(new NativeSolarWork4.ParticleRow(0,7792,1,7832,0x80C35703,-1))),
            new NativeSolarWork4.Definition(0x80C35721,5,8088,List.of(new NativeSolarWork4.ParticleRow(0,8384,2,8424,0x80C35709,-1))),
            new NativeSolarWork4.Definition(0x80C35721,6,8680,List.of(new NativeSolarWork4.ParticleRow(0,8976,1,9016,0x80C35710,-1))),
            new NativeSolarWork4.Definition(0x80C35721,7,9272,List.of(new NativeSolarWork4.ParticleRow(0,9568,2,9608,0x80C3571B,-1))),
            new NativeSolarWork4.Definition(0x80C35721,8,9864,List.of(new NativeSolarWork4.ParticleRow(0,10160,1,10200,0x80C3571F,-1)))
        );
    }

    private static List<NativeSolarWork4.Definition> source80C3576A() {
        return List.of(
            new NativeSolarWork4.Definition(0x80C3576A,3,11672,List.of(new NativeSolarWork4.ParticleRow(0,11968,2,12008,0x80C35731,-1))),
            new NativeSolarWork4.Definition(0x80C3576A,4,12264,List.of(new NativeSolarWork4.ParticleRow(0,12560,2,12600,0x80C3573C,-1))),
            new NativeSolarWork4.Definition(0x80C3576A,5,12856,List.of(new NativeSolarWork4.ParticleRow(0,13152,2,13192,0x80C35743,-1))),
            new NativeSolarWork4.Definition(0x80C3576A,6,13448,List.of(new NativeSolarWork4.ParticleRow(0,13744,2,13784,0x80C3574A,-1))),
            new NativeSolarWork4.Definition(0x80C3576A,7,14040,List.of(new NativeSolarWork4.ParticleRow(0,14336,2,14376,0x80C3574C,-1))),
            new NativeSolarWork4.Definition(0x80C3576A,8,14632,List.of(new NativeSolarWork4.ParticleRow(0,14928,1,14968,0x80C3574E,-1))),
            new NativeSolarWork4.Definition(0x80C3576A,9,15224,List.of(new NativeSolarWork4.ParticleRow(0,15520,3,15560,0x80C3575D,-1))),
            new NativeSolarWork4.Definition(0x80C3576A,10,15816,List.of(new NativeSolarWork4.ParticleRow(0,16112,2,16152,0x80C35762,-1))),
            new NativeSolarWork4.Definition(0x80C3576A,11,16408,List.of(new NativeSolarWork4.ParticleRow(0,16704,2,16744,0x80C35769,-1)))
        );
    }

    private static List<NativeSolarWork4.Definition> source80C333C1() {
        return List.of(
            new NativeSolarWork4.Definition(0x80C333C1,0,5008,List.of(new NativeSolarWork4.ParticleRow(0,5312,1,5352,0x80C333A7,-1))),
            new NativeSolarWork4.Definition(0x80C333C1,1,5608,List.of(new NativeSolarWork4.ParticleRow(0,5904,1,5944,0x80C333A9,-1))),
            new NativeSolarWork4.Definition(0x80C333C1,2,6200,List.of(new NativeSolarWork4.ParticleRow(0,6496,1,6536,0x80C333B1,-1))),
            new NativeSolarWork4.Definition(0x80C333C1,4,7352,List.of(new NativeSolarWork4.ParticleRow(0,7648,1,7688,0x80C333BA,-1))),
            new NativeSolarWork4.Definition(0x80C333C1,5,7944,List.of(new NativeSolarWork4.ParticleRow(0,8240,1,8280,0x80C333C0,-1)))
        );
    }

    private static List<NativeSolarWork4.Definition> source80C359DC() {
        return List.of(
            new NativeSolarWork4.Definition(0x80C359DC,2,15416,List.of(new NativeSolarWork4.ParticleRow(0,15712,2,15752,0x80C30E2B,-1))),
            new NativeSolarWork4.Definition(0x80C359DC,3,16008,List.of(new NativeSolarWork4.ParticleRow(0,16304,2,16344,0x80C33EDB,-1))),
            new NativeSolarWork4.Definition(0x80C359DC,4,16600,List.of(new NativeSolarWork4.ParticleRow(0,16896,2,16984,0x80C33EFD,-1),new NativeSolarWork4.ParticleRow(1,16920,2,17016,0x80C33F01,-1),new NativeSolarWork4.ParticleRow(2,16944,2,17048,0xFFFFFFFF,0))),
            new NativeSolarWork4.Definition(0x80C359DC,5,17304,List.of(new NativeSolarWork4.ParticleRow(0,17600,3,17640,0x80C33F09,-1))),
            new NativeSolarWork4.Definition(0x80C359DC,6,17896,List.of(new NativeSolarWork4.ParticleRow(0,18192,2,18232,0x80C33F0E,-1))),
            new NativeSolarWork4.Definition(0x80C359DC,7,18488,List.of(new NativeSolarWork4.ParticleRow(0,18784,2,18824,0x80C33966,-1))),
            new NativeSolarWork4.Definition(0x80C359DC,8,19080,List.of(new NativeSolarWork4.ParticleRow(0,19376,1,19416,0x80C33F0F,-1))),
            new NativeSolarWork4.Definition(0x80C359DC,9,19672,List.of(new NativeSolarWork4.ParticleRow(0,19968,2,20008,0x80C33F1D,-1))),
            new NativeSolarWork4.Definition(0x80C359DC,10,20264,List.of(new NativeSolarWork4.ParticleRow(0,20560,2,20600,0x80C33F21,-1))),
            new NativeSolarWork4.Definition(0x80C359DC,11,20856,List.of(new NativeSolarWork4.ParticleRow(0,21152,2,21192,0x80A5B510,-1))),
            new NativeSolarWork4.Definition(0x80C359DC,12,21448,List.of(new NativeSolarWork4.ParticleRow(0,21744,2,21784,0x80A5B519,-1))),
            new NativeSolarWork4.Definition(0x80C359DC,13,22040,List.of(new NativeSolarWork4.ParticleRow(0,22336,2,22376,0x80A5B51E,-1))),
            new NativeSolarWork4.Definition(0x80C359DC,14,22632,List.of(new NativeSolarWork4.ParticleRow(0,22928,2,22968,0x80A5B524,-1))),
            new NativeSolarWork4.Definition(0x80C359DC,15,23224,List.of(new NativeSolarWork4.ParticleRow(0,23520,2,23560,0x80A5B52A,-1)))
        );
    }

    private static List<NativeSolarWork4.Definition> source80C357D6() {
        return List.of(
            new NativeSolarWork4.Definition(0x80C357D6,3,20296,List.of(new NativeSolarWork4.ParticleRow(0,20592,2,20632,0x80C35776,-1))),
            new NativeSolarWork4.Definition(0x80C357D6,4,20888,List.of(new NativeSolarWork4.ParticleRow(0,21184,2,21224,0x80C3577D,-1))),
            new NativeSolarWork4.Definition(0x80C357D6,5,21480,List.of(new NativeSolarWork4.ParticleRow(0,21776,2,21816,0x80C35784,-1))),
            new NativeSolarWork4.Definition(0x80C357D6,6,22072,List.of(new NativeSolarWork4.ParticleRow(0,22368,2,22408,0x80C3578E,-1))),
            new NativeSolarWork4.Definition(0x80C357D6,7,22664,List.of(new NativeSolarWork4.ParticleRow(0,22960,2,23000,0x80C3579C,-1))),
            new NativeSolarWork4.Definition(0x80C357D6,8,23256,List.of(new NativeSolarWork4.ParticleRow(0,23552,2,23592,0x80C357A5,-1))),
            new NativeSolarWork4.Definition(0x80C357D6,9,23848,List.of(new NativeSolarWork4.ParticleRow(0,24144,1,24184,0x80C357AC,-1))),
            new NativeSolarWork4.Definition(0x80C357D6,12,25496,List.of(new NativeSolarWork4.ParticleRow(0,25792,2,25832,0x80C357B3,-1))),
            new NativeSolarWork4.Definition(0x80C357D6,14,26584,List.of(new NativeSolarWork4.ParticleRow(0,26880,2,26920,0x80C357BA,-1))),
            new NativeSolarWork4.Definition(0x80C357D6,15,27176,List.of(new NativeSolarWork4.ParticleRow(0,27472,2,27512,0x80C357C2,-1))),
            new NativeSolarWork4.Definition(0x80C357D6,16,27768,List.of(new NativeSolarWork4.ParticleRow(0,28064,1,28104,0x80C357C5,-1))),
            new NativeSolarWork4.Definition(0x80C357D6,17,28360,List.of(new NativeSolarWork4.ParticleRow(0,28656,2,28696,0x80C357C7,-1))),
            new NativeSolarWork4.Definition(0x80C357D6,18,28952,List.of(new NativeSolarWork4.ParticleRow(0,29248,2,29288,0x80C357CB,-1))),
            new NativeSolarWork4.Definition(0x80C357D6,19,29544,List.of(new NativeSolarWork4.ParticleRow(0,29840,2,29880,0x80C357D2,-1))),
            new NativeSolarWork4.Definition(0x80C357D6,20,30136,List.of(new NativeSolarWork4.ParticleRow(0,30432,2,30472,0x80C357D5,-1)))
        );
    }

    private static List<NativeSolarWork4.Definition> source80A5B717() {
        return List.of(
            new NativeSolarWork4.Definition(0x80A5B717,1,4528,List.of(new NativeSolarWork4.ParticleRow(0,4832,2,4872,0x80A5B75A,-1))),
            new NativeSolarWork4.Definition(0x80A5B717,4,6216,List.of(new NativeSolarWork4.ParticleRow(0,6512,2,6552,0x80A5B774,-1)))
        );
    }

    private static List<NativeSolarWork4.Definition> source80C3106B() {
        return List.of(
            new NativeSolarWork4.Definition(0x80C3106B,1,4736,List.of(new NativeSolarWork4.ParticleRow(0,5040,2,5080,0x80A5B75A,-1))),
            new NativeSolarWork4.Definition(0x80C3106B,4,6424,List.of(new NativeSolarWork4.ParticleRow(0,6720,2,6760,0x80A5B774,-1)))
        );
    }

    private static List<NativeSolarWork4.Definition> source80C3109E() {
        return List.of(
            new NativeSolarWork4.Definition(0x80C3109E,0,11864,List.of(new NativeSolarWork4.ParticleRow(0,12160,1,12200,0x80C31073,-1))),
            new NativeSolarWork4.Definition(0x80C3109E,1,12456,List.of(new NativeSolarWork4.ParticleRow(0,12752,1,12792,0x80C31078,-1))),
            new NativeSolarWork4.Definition(0x80C3109E,2,13048,List.of(new NativeSolarWork4.ParticleRow(0,13344,1,13384,0x80C3107F,-1))),
            new NativeSolarWork4.Definition(0x80C3109E,3,13640,List.of(new NativeSolarWork4.ParticleRow(0,13936,1,13976,0x80C31087,-1))),
            new NativeSolarWork4.Definition(0x80C3109E,4,14232,List.of(new NativeSolarWork4.ParticleRow(0,14528,1,14568,0x80C3109A,-1))),
            new NativeSolarWork4.Definition(0x80C3109E,5,14824,List.of(new NativeSolarWork4.ParticleRow(0,15120,1,15160,0x80C3109C,-1)))
        );
    }

    private static List<NativeSolarWork4.Definition> source80C33EC1() {
        return List.of(
            new NativeSolarWork4.Definition(0x80C33EC1,0,4416,List.of(new NativeSolarWork4.ParticleRow(0,4720,2,4760,0x80C33EBE,-1))),
            new NativeSolarWork4.Definition(0x80C33EC1,2,5576,List.of(new NativeSolarWork4.ParticleRow(0,5872,2,5912,0x80C33EAC,-1))),
            new NativeSolarWork4.Definition(0x80C33EC1,3,6168,List.of(new NativeSolarWork4.ParticleRow(0,6464,1,6504,0x80C33EB3,-1))),
            new NativeSolarWork4.Definition(0x80C33EC1,4,6760,List.of(new NativeSolarWork4.ParticleRow(0,7056,1,7096,0x80C33EBC,-1)))
        );
    }

    private static List<NativeSolarWork4.Definition> source80C310A7() {
        return List.of(
            new NativeSolarWork4.Definition(0x80C310A7,1,4528,List.of(new NativeSolarWork4.ParticleRow(0,4832,2,4872,0x80A5B75A,-1))),
            new NativeSolarWork4.Definition(0x80C310A7,4,6216,List.of(new NativeSolarWork4.ParticleRow(0,6512,2,6552,0x80A5B774,-1)))
        );
    }

    private static List<NativeSolarWork4.Definition> source80C3115E() {
        return List.of(
            new NativeSolarWork4.Definition(0x80C3115E,0,12224,List.of(new NativeSolarWork4.ParticleRow(0,12528,1,12568,0x80C310B9,-1))),
            new NativeSolarWork4.Definition(0x80C3115E,2,13384,List.of(new NativeSolarWork4.ParticleRow(0,13680,1,13720,0x80C310C4,-1))),
            new NativeSolarWork4.Definition(0x80C3115E,3,13976,List.of(new NativeSolarWork4.ParticleRow(0,14272,1,14312,0x80C310C7,-1))),
            new NativeSolarWork4.Definition(0x80C3115E,5,14776,List.of(new NativeSolarWork4.ParticleRow(0,15072,2,15112,0x80C310D3,-1))),
            new NativeSolarWork4.Definition(0x80C3115E,6,15368,List.of(new NativeSolarWork4.ParticleRow(0,15664,2,15704,0x80C310DE,-1))),
            new NativeSolarWork4.Definition(0x80C3115E,7,15960,List.of(new NativeSolarWork4.ParticleRow(0,16256,1,16296,0x80C310E4,-1))),
            new NativeSolarWork4.Definition(0x80C3115E,8,16552,List.of(new NativeSolarWork4.ParticleRow(0,16848,1,16888,0x80C310E9,-1))),
            new NativeSolarWork4.Definition(0x80C3115E,11,17544,List.of(new NativeSolarWork4.ParticleRow(0,17840,2,17880,0x80C310F1,-1))),
            new NativeSolarWork4.Definition(0x80C3115E,12,18136,List.of(new NativeSolarWork4.ParticleRow(0,18432,2,18472,0x80C310FA,-1))),
            new NativeSolarWork4.Definition(0x80C3115E,13,18728,List.of(new NativeSolarWork4.ParticleRow(0,19024,2,19064,0x80C31102,-1))),
            new NativeSolarWork4.Definition(0x80C3115E,14,19320,List.of(new NativeSolarWork4.ParticleRow(0,19616,2,19704,0x80C31111,-1),new NativeSolarWork4.ParticleRow(1,19640,2,19736,0x80C31121,-1),new NativeSolarWork4.ParticleRow(2,19664,2,19768,0xFFFFFFFF,0))),
            new NativeSolarWork4.Definition(0x80C3115E,15,20024,List.of(new NativeSolarWork4.ParticleRow(0,20320,2,20360,0x80C3113F,-1))),
            new NativeSolarWork4.Definition(0x80C3115E,16,20616,List.of(new NativeSolarWork4.ParticleRow(0,20912,2,20952,0x80C3114E,-1))),
            new NativeSolarWork4.Definition(0x80C3115E,17,21208,List.of(new NativeSolarWork4.ParticleRow(0,21504,2,21544,0x80C31154,-1))),
            new NativeSolarWork4.Definition(0x80C3115E,18,21800,List.of(new NativeSolarWork4.ParticleRow(0,22096,2,22136,0x80C3115D,-1))),
            new NativeSolarWork4.Definition(0x80C3115E,23,28704,List.of(new NativeSolarWork4.ParticleRow(0,29008,2,29048,0x80C310F1,-1))),
            new NativeSolarWork4.Definition(0x80C3115E,24,29304,List.of(new NativeSolarWork4.ParticleRow(0,29600,2,29640,0x80C310FA,-1))),
            new NativeSolarWork4.Definition(0x80C3115E,25,29896,List.of(new NativeSolarWork4.ParticleRow(0,30192,2,30232,0x80C31102,-1))),
            new NativeSolarWork4.Definition(0x80C3115E,26,30488,List.of(new NativeSolarWork4.ParticleRow(0,30784,2,30872,0x80C31111,-1),new NativeSolarWork4.ParticleRow(1,30808,2,30904,0x80C31121,-1),new NativeSolarWork4.ParticleRow(2,30832,2,30936,0xFFFFFFFF,1))),
            new NativeSolarWork4.Definition(0x80C3115E,27,31192,List.of(new NativeSolarWork4.ParticleRow(0,31488,2,31528,0x80C3113F,-1))),
            new NativeSolarWork4.Definition(0x80C3115E,28,31784,List.of(new NativeSolarWork4.ParticleRow(0,32080,2,32120,0x80C3114E,-1))),
            new NativeSolarWork4.Definition(0x80C3115E,29,32376,List.of(new NativeSolarWork4.ParticleRow(0,32672,2,32712,0x80C31154,-1))),
            new NativeSolarWork4.Definition(0x80C3115E,30,32968,List.of(new NativeSolarWork4.ParticleRow(0,33264,2,33304,0x80C3115D,-1)))
        );
    }

    private static List<NativeSolarWork4.Definition> source80D8D8FC() {
        return List.of(
            new NativeSolarWork4.Definition(0x80D8D8FC,0,6560,List.of(new NativeSolarWork4.ParticleRow(0,6864,2,6904,0x80D8E039,-1))),
            new NativeSolarWork4.Definition(0x80D8D8FC,1,7160,List.of(new NativeSolarWork4.ParticleRow(0,7456,2,7496,0x80D8E03D,-1))),
            new NativeSolarWork4.Definition(0x80D8D8FC,2,7752,List.of(new NativeSolarWork4.ParticleRow(0,8048,1,8088,0x80D8E03E,-1))),
            new NativeSolarWork4.Definition(0x80D8D8FC,3,8344,List.of(new NativeSolarWork4.ParticleRow(0,8640,2,8680,0x80D8E041,-1))),
            new NativeSolarWork4.Definition(0x80D8D8FC,4,8936,List.of(new NativeSolarWork4.ParticleRow(0,9232,1,9272,0x80D8ED79,-1))),
            new NativeSolarWork4.Definition(0x80D8D8FC,5,9528,List.of(new NativeSolarWork4.ParticleRow(0,9824,1,9864,0x80D8ED7B,-1))),
            new NativeSolarWork4.Definition(0x80D8D8FC,6,10120,List.of(new NativeSolarWork4.ParticleRow(0,10416,3,10456,0x80D8E044,-1))),
            new NativeSolarWork4.Definition(0x80D8D8FC,7,10712,List.of(new NativeSolarWork4.ParticleRow(0,11008,2,11048,0x80D8E049,-1))),
            new NativeSolarWork4.Definition(0x80D8D8FC,8,11304,List.of(new NativeSolarWork4.ParticleRow(0,11600,2,11640,0x80D8E04B,-1))),
            new NativeSolarWork4.Definition(0x80D8D8FC,9,11896,List.of(new NativeSolarWork4.ParticleRow(0,12192,2,12232,0x80D8EA5D,-1))),
            new NativeSolarWork4.Definition(0x80D8D8FC,10,12488,List.of(new NativeSolarWork4.ParticleRow(0,12784,2,12824,0x80D8EA64,-1))),
            new NativeSolarWork4.Definition(0x80D8D8FC,11,13080,List.of(new NativeSolarWork4.ParticleRow(0,13376,2,13416,0x80D8EA69,-1))),
            new NativeSolarWork4.Definition(0x80D8D8FC,12,13672,List.of(new NativeSolarWork4.ParticleRow(0,13968,2,14008,0x80D8EA6B,-1))),
            new NativeSolarWork4.Definition(0x80D8D8FC,13,14264,List.of(new NativeSolarWork4.ParticleRow(0,14560,2,14600,0x80D8EA6D,-1)))
        );
    }
    private NativeSolarWork4Sources() {}
}
