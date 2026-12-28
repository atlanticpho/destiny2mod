package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.*;
import java.util.*;
import net.minecraft.client.Minecraft;

/** Source Work23/33 with MC phase routes and local allocation identities.
 * No actor pool, native handle or native scene scheduler is reproduced. */
final class NativeSolarWarlockMeleeAuxiliary implements NativeSolarLightView.Routes {
    static final String SOURCE="solar_warlock_melee_auxiliary";
    interface Host extends NativeSolarLightView.Routes {
        @Override default NativeSolarLightView.RoutedPose resolve(int selector,int mode){return screenPlacement(selector,mode);}
        NativeSolarGrenadeFactory.Resources resource();
        int sequence();
        int actorId();
        default int lightActorId(){return actorId();}
        /** Owning scene's actual source clock, in673200 ticks per second. */
        long sourceNow();
        List<NativeSolarWork33.Pose> poses(int selector);
        default NativeSolarLightView.RoutedPose screenPlacement(int selector,int mode){
            var poses=poses(selector);
            return poses.isEmpty()?new NativeSolarLightView.RoutedPose(0,0,null):new NativeSolarLightView.RoutedPose(1,0,poses.getFirst());
        }
        NativeSolarObjectChannels.Snapshot channels();
        NativeSolarMcSpace space();
        int ownerViewClass();
        int ownerViewMask();
        int sourceWrapper();
        default NativeSolarOriginalMath originalMath(){return resource().originalMath();}
        default com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath math(){return resource().math();}
        default float[] cameraPoint(){var p=space().positionFromMc(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());return new float[]{(float)p.x,(float)p.y,(float)p.z,1};}
    }
    private static NativeSolarSourceAssets catalog;
    private static Map<Long,NativeSolarWork33.Definition> LIGHTS=new LinkedHashMap<>();
    private static Map<Long,NativeSolarWork23.Definition> SCREENS=new LinkedHashMap<>();
    private static Map<Long,NativeSolarWork39Lifecycle.Prepared> FLARES=new LinkedHashMap<>();
    private static int nextHandle=1;
    static void retireResources(){catalog=null;LIGHTS.clear();SCREENS.clear();FLARES.clear();}
    private static long key(int seq,int work){return Integer.toUnsignedLong(seq)<<32|Integer.toUnsignedLong(work);}
    private static void ensure(NativeSolarSourceAssets assets)throws IOException {
        if(catalog==assets)return;
        var nextLights=new LinkedHashMap<Long,NativeSolarWork33.Definition>();
        var nextScreens=new LinkedHashMap<Long,NativeSolarWork23.Definition>();
        var nextFlares=new LinkedHashMap<Long,NativeSolarWork39Lifecycle.Prepared>();
        if(NativeSolarWarlockMeleePresentation.enabled())
        loadDefinitions(assets.parameter(SOURCE),nextLights,nextScreens,nextFlares);
        LIGHTS=nextLights;SCREENS=nextScreens;FLARES=nextFlares;nextHandle=1;catalog=assets;
    }
    /** Additional skills register their own original rows before the shared
     * light/screen renderer captures its source-definition inventory. */
    static void installAdditional(NativeSolarSourceAssets assets,String parameter)throws IOException {
        ensure(assets);loadDefinitions(assets.parameter(parameter),LIGHTS,SCREENS,FLARES);
    }
    private static void loadDefinitions(JsonObject manifest,Map<Long,NativeSolarWork33.Definition> LIGHTS,Map<Long,NativeSolarWork23.Definition> SCREENS,Map<Long,NativeSolarWork39Lifecycle.Prepared> FLARES)throws IOException {
        for(var item:manifest.getAsJsonArray("works")) {
            var row=item.getAsJsonObject();int seq=hex(row.get("sequence").getAsString()),index=row.get("work").getAsInt(),offset=row.get("offset").getAsInt(),tag=hex(row.get("tag").getAsString());
            switch(row.get("kind").getAsInt()) {
                case 33->LIGHTS.put(key(seq,index),new NativeSolarWork33.Definition(seq,index,offset,tag,HexFormat.of().parseHex(row.get("original_work").getAsString()),HexFormat.of().parseHex(row.get("original_resource").getAsString())));
                case 23->SCREENS.put(key(seq,index),NativeSolarWork23.Definition.read(seq,index,offset,tag,row));
                case 39->FLARES.put(key(seq,index),new NativeSolarWork39Lifecycle.Prepared(seq,index,offset,row.get("tag").getAsString(),tag,HexFormat.of().parseHex(row.get("original_work").getAsString()),row.get("original_runtime").getAsString(),row.getAsJsonObject("owned_frame_opacity_contract").get("value").getAsFloat()));
                default->throw new IOException("Unrecognized Warlock melee auxiliary source");
            }
        }
    }
    static java.util.Collection<NativeSolarWork33.Definition> lightDefinitions(NativeSolarSourceAssets assets)throws IOException {
        ensure(assets);return LIGHTS.values();
    }
    static java.util.Collection<NativeSolarWork23.Definition> screenDefinitions(NativeSolarSourceAssets assets)throws IOException {
        ensure(assets);return SCREENS.values();
    }
    private static int handle(){if(nextHandle==Integer.MAX_VALUE)throw new IllegalStateException("MC auxiliary identities exhausted");return nextHandle++;}
    private static final class Light {
        final int handle=handle();final NativeSolarWork33.Definition source;NativeSolarWork33 state;boolean allocated,visible;
        Light(NativeSolarWork33.Definition source){this.source=source;}
    }
    private static final class Screen {
        final int handle=handle();final NativeSolarWork23.Definition source;final NativeSolarWorkClock.State clock;
        NativeSolarWork23 state;boolean allocated;
        Screen(NativeSolarWork23.Definition source,NativeSolarWorkClock.State clock){this.source=source;this.clock=clock;}
    }
    private final Host phase;
    private final Map<Integer,Light> lights=new LinkedHashMap<>();
    private final Map<Integer,Screen> screens=new LinkedHashMap<>();
    private final Map<Integer,Flare> flares=new LinkedHashMap<>();
    private final NativeSolarWork39Frame flareFrame;
    final class Flare implements NativeSolarWork39Lifecycle.Scene,NativeSolarWork39Frame.Sequence {
        final int handle=handle();final NativeSolarWork39Lifecycle.Prepared source;final NativeSolarWork39Lifecycle state;final float opacity;
        NativeSolarWork39Lifecycle.RenderRequest request;boolean allocated;
        Flare(NativeSolarWork39Lifecycle.Prepared source,NativeSolarWorkClock.State clock) {
            this.source=source;
            opacity=source.opacity;
            state=new NativeSolarWork39Lifecycle(source,clock,references,this);
        }
        @Override public boolean originalUpdateMode1652E30(){return false;}
        @Override public int originalComponentOwnerEda6f0(){return phase.actorId();}
        @Override public NativeSolarWork33.Pose originalRoute10Ec450(int selector,int count){return phase.poses(selector).getFirst();}
        @Override public int originalAllocateF6d340(NativeSolarWork39Lifecycle.RenderRequest value){request=value;allocated=true;return handle;}
        @Override public void originalUpdateF6c290(int h,NativeSolarWork39Lifecycle.RenderRequest value){request=value;}
        @Override public void originalRenderReleaseF6c970(int h){allocated=false;}
        @Override public NativeSolarWork39Lifecycle originalWork39(int index){return state;}
        @Override public NativeSolarObjectChannels.Snapshot originalObjectChannels19107B0(){return phase.channels();}
    }
    private final NativeSolarWork23.OwnerReferences references=new NativeSolarWork23.OwnerReferences(0,()->false,()->{},()->{});
    NativeSolarWarlockMeleeAuxiliary(NativeSolarWarlockMeleePresentation.Phase actual){this(new Host(){
        @Override public NativeSolarGrenadeFactory.Resources resource(){return actual.cast.resource();}
        @Override public int sequence(){return actual.sequence;}
        @Override public int actorId(){return actual.actorId;}
        @Override public long sourceNow(){return actual.cast.sourceNow();}
        @Override public List<NativeSolarWork33.Pose> poses(int selector){return actual.poses(selector);}
        @Override public NativeSolarObjectChannels.Snapshot channels(){return actual.channels();}
        @Override public NativeSolarMcSpace space(){return actual.cast.space;}
        @Override public int ownerViewClass(){return actual.cast.inputs.ownerViewClass();}
        @Override public int ownerViewMask(){return actual.cast.inputs.ownerViewMask();}
        @Override public int sourceWrapper(){return 0x80D8CC43;}
    });}
    NativeSolarWarlockMeleeAuxiliary(Host actual){
        phase=Objects.requireNonNull(actual);
        boolean hasFlare=false;
        for(long key:FLARES.keySet())if((int)(key>>>32)==phase.sequence()){hasFlare=true;break;}
        flareFrame=hasFlare?new NativeSolarWork39Frame():null;
    }
    @Override public NativeSolarLightView.RoutedPose resolve(int selector,int mode){var p=phase.poses(selector);return p.isEmpty()?new NativeSolarLightView.RoutedPose(0,0,null):new NativeSolarLightView.RoutedPose(1,0,p.getFirst());}
    NativeSolarSequenceOwner.Callbacks create(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock) {
        if(work.kind()==39) {
            var entry=new Flare(Objects.requireNonNull(FLARES.get(key(phase.sequence(),work.index())),"Selected Warlock melee flare missing"),clock);
            flares.put(work.index(),entry);return awaitActualPose(entry.state.callbacks(),entry.source.definition.route());
        }
        if(work.kind()==33) {
            var source=Objects.requireNonNull(LIGHTS.get(key(phase.sequence(),work.index())),"Actual Warlock melee light definition missing");
            var entry=new Light(source);lights.put(work.index(),entry);
            var scene=new NativeSolarWork33.Scene() {
                @Override public NativeSolarWork33.Pose route(int selector){return phase.poses(selector).getFirst();}
                @Override public boolean resourceReload(){return false;}
                @Override public boolean selectedActorPresent(){return true;}
                @Override public boolean actor644930(){return false;}
                @Override public int createLightResource(NativeSolarWork33.Definition d,NativeSolarWork33 state){entry.allocated=true;return entry.handle;}
                @Override public void reloadLightResource(int h,NativeSolarWork33.Definition d,NativeSolarWork33 state){throw new IllegalStateException("MC phases recreate on resource reload");}
                @Override public int createVisibility(int h){entry.visible=true;return entry.handle;}
                @Override public void reloadVisibility(int v,int h){throw new IllegalStateException("MC phases recreate on resource reload");}
                @Override public void bindToSequence(int v){}
                @Override public void removeVisibility(int v){entry.visible=false;}
                @Override public void release(int h,int v){entry.allocated=false;entry.visible=false;}
                @Override public void setOwnerViewFlags(int v,int value,int mask){}
            };
            entry.state=new NativeSolarWork33(source,scene,phase.math());return awaitActualPose(entry.state.callbacks(),entry.state.routeSelector());
        }
        if(work.kind()==23) {
            var source=Objects.requireNonNull(SCREENS.get(key(phase.sequence(),work.index())),"Actual Warlock melee screen definition missing");
            var entry=new Screen(source,clock);screens.put(work.index(),entry);
            var scene=new NativeSolarWork23.Scene() {
                @Override public boolean originalScreenType(int tag){return tag==source.sourceScreen();}
                @Override public float[] cameraPoint(){return phase.cameraPoint();}
                @Override public float[] routePoint(int selector){return phase.screenPlacement(selector,0).pose().positionScale();}
                @Override public int allocate(NativeSolarWork23.Definition d,float duration,int owner,int work){entry.allocated=true;return entry.handle;}
                @Override public void release(int h){entry.allocated=false;}
                @Override public int sequenceOwner(){return phase.actorId();}
                @Override public double currentSeconds(){return NativeSolarWorkClock.ticksToSeconds(phase.sourceNow());}
            };
            entry.state=new NativeSolarWork23(source,scene,references,phase.originalMath());
            return NativeSolarSequenceOwner.awaitPose(entry.state.callbacks(),
                    selector->phase.screenPlacement(selector,0).pose()!=null,source.originalRoute());
        }
        throw new IllegalArgumentException("No visible auxiliary callback for this kind");
    }
    /**MC draw ordering can publish the first wrist after the phase arrives.
     * Wait within that actual Work lifetime, preserving its clock and never
     * supplying a stand-in pose. A missing view also suspends pose refresh. */
    NativeSolarSequenceOwner.Callbacks awaitActualPose(NativeSolarSequenceOwner.Callbacks source) {
        return awaitActualPose(source,0);
    }
    NativeSolarSequenceOwner.Callbacks awaitActualPose(NativeSolarSequenceOwner.Callbacks source,int readinessSelector) {
        return NativeSolarSequenceOwner.awaitPose(source, route -> !phase.poses(route).isEmpty(),readinessSelector);
    }
    List<NativeSolarMcLightFrame.Input> lights() {
        if(lights.isEmpty())return List.of();var result=new ArrayList<NativeSolarMcLightFrame.Input>(lights.size());
        for(var e:lights.values())if(e.allocated&&e.visible&&!phase.poses(e.state.routeSelector()).isEmpty())result.add(new NativeSolarMcLightFrame.Input(e.handle,e.source,e.state,true,phase.lightActorId(),phase.channels(),this));return result;
    }
    List<NativeSolarMcScreenFrame.Input> screens() {
        if(screens.isEmpty())return List.of();
        var result=new ArrayList<NativeSolarMcScreenFrame.Input>(screens.size());
        screens(result);
        return result;
    }
    void screens(List<NativeSolarMcScreenFrame.Input> result) {
        for(var e:screens.values())if(e.allocated)result.add(new NativeSolarMcScreenFrame.Input(e.handle,e.source,e.clock.selectedDuration,e.state,e.clock,phase.channels(),phase.actorId(),phase));
    }
    List<NativeSolarWork39Render.Collected> flares() {
        if(flares.isEmpty())return List.of();
        flareFrame.beginOriginalFrame1F0920();
        var result=new ArrayList<NativeSolarWork39Render.Collected>(flares.size());
        for(var entry:flares.values())if(entry.allocated&&!phase.poses(entry.request.route()).isEmpty()) {
            var frame=flareFrame.sampleOriginal1F0080(entry.handle,entry.request,entry,true,entry.source.definition.resource(),entry.opacity);
            result.add(new NativeSolarWork39Render.Collected(result.size(),frame));
        }
        return result;
    }
    Map<Integer,List<NativeSolarWork39Render.Collected>> flaresByResource() {
        if(flares.isEmpty())return Map.of();
        flareFrame.beginOriginalFrame1F0920();var result=new LinkedHashMap<Integer,List<NativeSolarWork39Render.Collected>>();
        for(var entry:flares.values())if(entry.allocated&&!phase.poses(entry.request.route()).isEmpty()) {
            int resource=entry.source.definition.resource();
            var frame=flareFrame.sampleOriginal1F0080(entry.handle,entry.request,entry,true,resource,entry.opacity);
            var rows=result.computeIfAbsent(resource,unused->new ArrayList<>());
            rows.add(new NativeSolarWork39Render.Collected(rows.size(),frame));
        }
        return result;
    }
    boolean released(){return lights.values().stream().noneMatch(e->e.allocated)&&screens.values().stream().noneMatch(e->e.allocated)&&flares.values().stream().noneMatch(e->e.allocated);}
    private static int hex(String s){return Integer.parseUnsignedInt(s,16);}
}
