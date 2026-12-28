package com.atlanticpho.destiny2mod.client.render;

import java.io.IOException;
import java.util.*;

/** BFE2 Work8's original continuous type24 source. The real deployed field
 * owns its native clock/route and retirement; this never replays a cast FX. */
final class NativeWellFieldFlare implements NativeSolarWork39Lifecycle.Scene,NativeSolarWork39Frame.Sequence {
    private static NativeSolarWork39Lifecycle.Definition definition;
    private static byte[] runtime;
    static void loadSource(NativeSolarSourceAssets assets)throws IOException {
        var row=assets.installationParameter("well_field_flare");
        runtime=HexFormat.of().parseHex(row.get("original_runtime").getAsString());
        definition=new NativeSolarWork39Lifecycle.Definition(0x80C3BFE2,8,row.get("offset").getAsInt(),0x80C2F793,3,new float[4]);
    }
    static void clearSource(){runtime=null;definition=null;}
    static String[] parameterTags(){return new String[]{"80C37117","80C2F792"};}
    static NativeSolarWork39.Element[] elements(){return new NativeSolarWork39.Element[]{new NativeSolarWork39.Element(0x80C2F791,0x80C2F792,1)};}
    final NativeWellPersistentScene owner;
    final int sequence=0x80C3BFE2,work=8,resource=0x80C2F793,material=0x80C2F791;
    final NativeSolarWork39Lifecycle state;
    private final NativeSolarWork39Frame frame=new NativeSolarWork39Frame();
    private NativeSolarWork39Lifecycle.RenderRequest request;
    boolean allocated,destroyed;
    int allocations;
    private final NativeSolarWork23.OwnerReferences references=new NativeSolarWork23.OwnerReferences(0,()->false,()->{},()->{});
    NativeWellFieldFlare(NativeWellPersistentScene owner,NativeSolarWorkClock.State clock){
        this.owner=Objects.requireNonNull(owner);
        state=new NativeSolarWork39Lifecycle(Objects.requireNonNull(definition),runtime,clock,references,this);
    }
    NativeSolarSequenceOwner.Callbacks callbacks(){return state.callbacks();}
    List<NativeSolarWork39Render.Collected> records(){
        if(!allocated||destroyed)return List.of();
        frame.beginOriginalFrame1F0920();var data=frame.sampleOriginal1F0080(1,request,this,true,resource,1);
        return List.of(new NativeSolarWork39Render.Collected(0,data));
    }
    void close(){state.stopOriginalSlot28();destroyed=true;}
    @Override public boolean originalUpdateMode1652E30(){return false;}
    @Override public int originalComponentOwnerEda6f0(){return owner.actorId();}
    @Override public NativeSolarWork33.Pose originalRoute10Ec450(int selector,int count){return owner.poses(selector).getFirst();}
    @Override public int originalAllocateF6d340(NativeSolarWork39Lifecycle.RenderRequest value){request=value;allocated=true;destroyed=false;allocations++;return 1;}
    @Override public void originalUpdateF6c290(int handle,NativeSolarWork39Lifecycle.RenderRequest value){request=value;}
    @Override public void originalRenderReleaseF6c970(int handle){allocated=false;destroyed=true;}
    @Override public NativeSolarWork39Lifecycle originalWork39(int index){if(index!=work)throw new IllegalArgumentException("Unowned Well flare work");return state;}
    @Override public NativeSolarObjectChannels.Snapshot originalObjectChannels19107B0(){return owner.channels();}
}
