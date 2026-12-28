package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.*;
import java.util.*;
import net.minecraft.client.Minecraft;

/** Source Work23/33 with MC phase routes and local allocation identities.
 * No actor pool, native handle or native scene scheduler is reproduced. */
final class NativeGrenadeAuxiliary implements NativeSolarLightView.Routes {
    interface Host extends NativeSolarLightView.Routes {
        int sequence();
        int actorId();
        double currentSeconds();
        NativeSolarGrenadeFactory.Resources resource();
        NativeSolarMcSpace space();
        int ownerViewClass();
        int ownerViewMask();
        NativeSolarObjectChannels.Snapshot channels();
        List<NativeSolarWork33.Pose> poses(int selector);
        @Override default NativeSolarLightView.RoutedPose resolve(int selector,int mode){
            var rows=poses(selector);
            return rows.isEmpty()?new NativeSolarLightView.RoutedPose(0,0,null):new NativeSolarLightView.RoutedPose(1,0,rows.getFirst());
        }
    }
    private static NativeSolarSourceAssets catalog;
    private static final Map<Long,NativeSolarWork33.Definition> LIGHTS=new LinkedHashMap<>();
    private static final Map<Long,NativeSolarWork23.Definition> SCREENS=new LinkedHashMap<>();
    private record FlareSource(NativeSolarWork39Lifecycle.Definition definition,byte[] runtime,boolean hasElements) {}
    private static final Map<Long,FlareSource> FLARES=new LinkedHashMap<>();
    private static final Map<Integer,NativeSolarMcFlareRenderer.Definition> flareMaterials=new LinkedHashMap<>();
    private static int nextHandle=1;
    private static long key(int seq,int work){return Integer.toUnsignedLong(seq)<<32|Integer.toUnsignedLong(work);}
    private static void ensure(NativeSolarSourceAssets assets)throws IOException {
        if(catalog==assets)return;
        catalog=null;LIGHTS.clear();SCREENS.clear();FLARES.clear();flareMaterials.clear();nextHandle=1;
        if(NativeFireboltGrenadePresentation.enabled())read(assets.parameter("firebolt_auxiliary"));
        read(assets.parameter("arc_grenade_auxiliary"));
        read(assets.parameter("void_grenade_auxiliary"));
        read(assets.parameter("void_super_auxiliary"));
        read(assets.parameter("void_actor_auxiliary"));
        read(assets.parameter("arc_minor_auxiliary"));
        read(assets.parameter("arc_aspect_auxiliary"));
        read(assets.parameter("solar_sprite_auxiliary"));
        read(assets.parameter("solar_hellion_auxiliary"));
        read(assets.parameter("solar_hunter_auxiliary"));
        read(assets.parameter("solar_action_auxiliary"));
        read(assets.parameter("stasis_flight_auxiliary"));
        read(assets.parameter("stasis_crystal_auxiliary"));
        read(assets.parameter("arc_warlock_cast_screen"));
        read(assets.parameter("arc_movement_auxiliary"));
        read(assets.parameter("arc_air_auxiliary"));
        read(assets.parameter("arc_chaos_release_lights"));
        read(assets.parameter("arc_storm_sustain_lights"));
        read(assets.parameter("arc_gathering_storm_auxiliary"));
        catalog=assets;
    }
    static Map<Integer,NativeSolarMcFlareRenderer.Definition> flareDefinitions(NativeSolarSourceAssets assets)throws IOException{
        ensure(assets);
        return Map.copyOf(flareMaterials);
    }
    private static void read(JsonObject catalog)throws IOException{
        for(var item:catalog.getAsJsonArray("works")) {
            var row=item.getAsJsonObject();int seq=hex(row.get("sequence").getAsString()),index=row.get("work").getAsInt(),offset=row.get("offset").getAsInt(),tag=hex(row.get("tag").getAsString());
            switch(row.get("kind").getAsInt()) {
                case 33->LIGHTS.put(key(seq,index),new NativeSolarWork33.Definition(seq,index,offset,tag,HexFormat.of().parseHex(row.get("original_work").getAsString()),HexFormat.of().parseHex(row.get("original_resource").getAsString())));
                case 23->SCREENS.put(key(seq,index),NativeSolarWork23.Definition.read(seq,index,offset,tag,row));
                case 39->{
                    byte[] resource=HexFormat.of().parseHex(row.get("original_resource").getAsString());
                    var fields=ByteBuffer.wrap(HexFormat.of().parseHex(row.get("original_work").getAsString())).order(ByteOrder.LITTLE_ENDIAN);
                    float[] placement=new float[4];
                    for(int i=0;i<placement.length;i++)placement[i]=fields.getFloat(0x30+4*i);
                    var optical=new NativeSolarWork39Lifecycle.Definition(seq,index,offset,fields.getInt(0x24),fields.getInt(0x28),placement);
                    var elements=row.getAsJsonArray("elements");
                    FLARES.put(key(seq,index),new FlareSource(optical,HexFormat.of().parseHex(row.get("original_runtime").getAsString()),!elements.isEmpty()));
                    if(!elements.isEmpty()&&!flareMaterials.containsKey(tag)){
                        int flags=0;
                        for(int i=0;i<4;i++)if(resource[9+i]!=0)flags|=1<<i;
                        flareMaterials.put(tag,NativeSolarFlareSources.definition(row,false,flags));
                    }
                }
                default->throw new IOException("Unrecognized Firebolt auxiliary source");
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
    private final class Light implements NativeSolarWork33.Scene {
        final int handle=handle();final NativeSolarWork33.Definition source;NativeSolarWork33 state;boolean allocated,visible;
        Light(NativeSolarWork33.Definition source){this.source=source;}
        @Override public NativeSolarWork33.Pose route(int selector){return phase.poses(selector).getFirst();}
        @Override public boolean resourceReload(){return false;}
        @Override public boolean selectedActorPresent(){return true;}
        @Override public boolean actor644930(){return false;}
        @Override public int createLightResource(NativeSolarWork33.Definition d,NativeSolarWork33 state){allocated=true;return handle;}
        @Override public void reloadLightResource(int h,NativeSolarWork33.Definition d,NativeSolarWork33 state){throw new IllegalStateException("MC phases recreate on resource reload");}
        @Override public int createVisibility(int h){visible=true;return handle;}
        @Override public void reloadVisibility(int v,int h){throw new IllegalStateException("MC phases recreate on resource reload");}
        @Override public void bindToSequence(int v){}
        @Override public void removeVisibility(int v){visible=false;}
        @Override public void release(int h,int v){allocated=false;visible=false;}
        @Override public void setOwnerViewFlags(int v,int value,int mask){}
    }
    private final class Screen implements NativeSolarWork23.Scene {
        final int handle=handle();final NativeSolarWork23.Definition source;final NativeSolarWorkClock.State clock;
        NativeSolarWork23 state;boolean allocated;
        Screen(NativeSolarWork23.Definition source,NativeSolarWorkClock.State clock){this.source=source;this.clock=clock;}
        @Override public double currentSeconds(){return phase.currentSeconds();}
        @Override public boolean originalScreenType(int tag){return tag==source.sourceScreen();}
        @Override public float[] cameraPoint(){var p=phase.space().positionFromMc(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());return new float[]{(float)p.x,(float)p.y,(float)p.z,1};}
        @Override public float[] routePoint(int selector){return phase.resolve(selector,0).pose().positionScale();}
        @Override public int allocate(NativeSolarWork23.Definition d,float duration,int owner,int work){allocated=true;return handle;}
        @Override public void release(int h){allocated=false;}
        @Override public int sequenceOwner(){return phase.actorId();}
    }
    private final Host phase;
    NativeSolarMcSpace space(){return phase.space();}
    int sequence(){return phase.sequence();}
    private final Map<Integer,Light> lights=new LinkedHashMap<>();
    private final Map<Integer,Screen> screens=new LinkedHashMap<>();
    private final Map<Integer,Flare> flares=new LinkedHashMap<>();
    private final NativeSolarWork39Frame flareFrame=new NativeSolarWork39Frame();
    final class Flare implements NativeSolarWork39Lifecycle.Scene,NativeSolarWork39Frame.Sequence {
        final int handle=handle();final NativeSolarWork39Lifecycle state;final boolean hasElements;
        NativeSolarWork39Lifecycle.RenderRequest request;boolean allocated;
        Flare(FlareSource source,NativeSolarWorkClock.State clock) {
            hasElements=source.hasElements();
            state=new NativeSolarWork39Lifecycle(source.definition(),source.runtime(),clock,references,this);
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
    NativeGrenadeAuxiliary(Host phase){this.phase=phase;}
    @Override public NativeSolarLightView.RoutedPose resolve(int selector,int mode){var p=phase.poses(selector);return p.isEmpty()?new NativeSolarLightView.RoutedPose(0,0,null):new NativeSolarLightView.RoutedPose(1,0,p.getFirst());}
    NativeSolarSequenceOwner.Callbacks create(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock) {
        if(work.kind()==39) {
            var source=Objects.requireNonNull(FLARES.get(key(phase.sequence(),work.index())),"Missing selected grenade flare");
            var entry=new Flare(source,clock);
            flares.put(work.index(),entry);return awaitPose(entry.state.callbacks(),source.definition().route());
        }
        if(work.kind()==33) {
            var source=Objects.requireNonNull(LIGHTS.get(key(phase.sequence(),work.index())),"Actual Firebolt light definition missing");
            var entry=new Light(source);lights.put(work.index(),entry);
            entry.state=new NativeSolarWork33(source,entry,phase.resource().math());return awaitPose(entry.state.callbacks(),entry.state.routeSelector());
        }
        if(work.kind()==23) {
            var source=Objects.requireNonNull(SCREENS.get(key(phase.sequence(),work.index())),"Actual Firebolt screen definition missing");
            var entry=new Screen(source,clock);screens.put(work.index(),entry);
            entry.state=new NativeSolarWork23(source,entry,references,phase.resource().originalMath());return NativeSolarSequenceOwner.awaitPose(entry.state.callbacks(),selector->phase.resolve(selector,0).pose()!=null,source.originalRoute());
        }
        throw new IllegalArgumentException("No visible auxiliary callback for this kind");
    }
    /**MC draw ordering can publish the first wrist after the phase arrives.
     * Wait within that actual Work lifetime, preserving its clock and never
     * supplying a stand-in pose. A missing view also suspends pose refresh. */
    NativeSolarSequenceOwner.Callbacks awaitActualPose(NativeSolarSequenceOwner.Callbacks source) {
        return awaitPose(source,0);
    }
    private NativeSolarSequenceOwner.Callbacks awaitPose(NativeSolarSequenceOwner.Callbacks source,int selector){
        return NativeSolarSequenceOwner.awaitPose(source,route->!phase.poses(route).isEmpty(),selector);
    }
    boolean hasLive(){
        return lights.values().stream().anyMatch(e->e.allocated)||screens.values().stream().anyMatch(e->e.allocated)||flares.values().stream().anyMatch(e->e.allocated);
    }
    List<NativeSolarMcLightFrame.Input> lights() {
        if(lights.isEmpty())return List.of();var result=new ArrayList<NativeSolarMcLightFrame.Input>(lights.size());
        for(var e:lights.values())if(e.allocated&&e.visible)result.add(new NativeSolarMcLightFrame.Input(e.handle,e.source,e.state,true,phase.actorId(),phase.channels(),this));return result;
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
        flareFrame.beginOriginalFrame1F0920();if(flares.isEmpty())return List.of();
        var result=new ArrayList<NativeSolarWork39Render.Collected>(flares.size());
        // Zero-element lens resources still own a Work clock, but have no raster layers.
        for(var entry:flares.values())if(entry.allocated&&entry.hasElements&&!phase.poses(entry.request.route()).isEmpty()) {
            var frame=flareFrame.sampleOriginal1F0080(entry.handle,entry.request,entry,true,entry.request.sourceResource(),1f);
            result.add(new NativeSolarWork39Render.Collected(result.size(),frame));
        }
        return result;
    }
    /** A sequence may own different optical resources. Their material and
     * query state belong to the selected resource, not the sequence index. */
    Map<Integer,List<NativeSolarWork39Render.Collected>> flaresByResource() {
        flareFrame.beginOriginalFrame1F0920();
        var result=new LinkedHashMap<Integer,List<NativeSolarWork39Render.Collected>>();
        // Zero-element lens resources still own a Work clock, but have no raster layers.
        for(var entry:flares.values())if(entry.allocated&&entry.hasElements&&!phase.poses(entry.request.route()).isEmpty()){
            int resource=entry.request.sourceResource();
            var frame=flareFrame.sampleOriginal1F0080(entry.handle,entry.request,entry,true,resource,1f);
            var records=result.computeIfAbsent(resource,key->new ArrayList<>());
            records.add(new NativeSolarWork39Render.Collected(records.size(),frame));
        }
        return result;
    }
    private static int hex(String s){return Integer.parseUnsignedInt(s,16);}
}
