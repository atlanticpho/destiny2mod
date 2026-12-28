package com.atlanticpho.destiny2mod.client.render;

import java.io.IOException;
import java.util.*;

/** The two original held Work33 lights, with cast-local MC allocation IDs. */
final class NativeHunterGoldenFxAuxiliary implements NativeSolarLightView.Routes {
    private static NativeSolarSourceAssets catalog;
    private static final Map<Integer,NativeSolarWork33.Definition> SOURCES=new LinkedHashMap<>();
    private static int nextHandle=1;
    static java.util.Collection<NativeSolarWork33.Definition> lightDefinitions(NativeSolarSourceAssets assets)throws IOException {
        if(catalog!=assets){SOURCES.clear();catalog=null;nextHandle=1;
            for(var value:assets.parameter("hunter_golden_fx_auxiliary").getAsJsonArray("works")){
                var r=value.getAsJsonObject();int index=r.get("work").getAsInt();
                if(r.get("kind").getAsInt()!=33||!r.get("sequence").getAsString().equals("80C38CCC"))throw new IOException("Changed Golden held light ownership");
                SOURCES.put(index,new NativeSolarWork33.Definition(0x80C38CCC,index,r.get("offset").getAsInt(),
                    Integer.parseUnsignedInt(r.get("tag").getAsString(),16),HexFormat.of().parseHex(r.get("original_work").getAsString()),HexFormat.of().parseHex(r.get("original_resource").getAsString())));
            }
            catalog=assets;
        }return SOURCES.values();
    }
    private static final class Light {
        final int handle;final NativeSolarWork33.Definition source;NativeSolarWork33 state;boolean allocated,visible;
        Light(NativeSolarWork33.Definition source){if(nextHandle==Integer.MAX_VALUE)throw new IllegalStateException("Golden light identities exhausted");handle=nextHandle++;this.source=source;}
    }
    private final NativeHunterGoldenFxPresentation.Phase phase;
    private final Map<Integer,Light> lights=new LinkedHashMap<>();
    NativeHunterGoldenFxAuxiliary(NativeHunterGoldenFxPresentation.Phase phase){this.phase=phase;}
    boolean released(){return lights.values().stream().noneMatch(l->l.allocated);}
    NativeSolarSequenceOwner.Callbacks create(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){
        var source=Objects.requireNonNull(SOURCES.get(work.index()),"Original Golden held light missing");
        var light=new Light(source);lights.put(work.index(),light);
        light.state=new NativeSolarWork33(source,new NativeSolarWork33.Scene(){
            @Override public NativeSolarWork33.Pose route(int selector){return phase.poses(selector).getFirst();}
            @Override public boolean resourceReload(){return false;}
            @Override public boolean selectedActorPresent(){return true;}
            @Override public boolean actor644930(){return false;}
            @Override public int createLightResource(NativeSolarWork33.Definition d,NativeSolarWork33 state){light.allocated=true;return light.handle;}
            @Override public void reloadLightResource(int h,NativeSolarWork33.Definition d,NativeSolarWork33 state){throw new IllegalStateException("Golden session reload recreates its cast");}
            @Override public int createVisibility(int h){light.visible=true;return light.handle;}
            @Override public void reloadVisibility(int v,int h){throw new IllegalStateException("Golden session reload recreates its cast");}
            @Override public void bindToSequence(int v){}
            @Override public void removeVisibility(int v){light.visible=false;}
            @Override public void release(int h,int v){light.allocated=false;light.visible=false;}
            @Override public void setOwnerViewFlags(int v,int value,int mask){}
        },phase.cast.resource().math());
        return light.state.callbacks();
    }
    @Override public NativeSolarLightView.RoutedPose resolve(int selector,int mode){
        var poses=phase.poses(selector);
        return poses.isEmpty()?new NativeSolarLightView.RoutedPose(0,0,null):new NativeSolarLightView.RoutedPose(1,0,poses.getFirst());
    }
    List<NativeSolarMcLightFrame.Input> lights(){
        if(lights.isEmpty()||phase.mcPose().isEmpty())return List.of();var channels=phase.channels();var result=new ArrayList<NativeSolarMcLightFrame.Input>(lights.size());
        for(var l:lights.values())if(l.allocated&&l.visible)result.add(new NativeSolarMcLightFrame.Input(l.handle,l.source,l.state,true,phase.actorId,channels,this));
        return result;
    }
}
