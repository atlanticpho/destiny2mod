package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.*;
import java.util.*;
import net.minecraft.client.Minecraft;

/** Source Work23/33 with MC phase routes and local allocation identities.
 * No actor pool, native handle or native scene scheduler is reproduced. */
final class NativeBurningMaulAuxiliary implements NativeSolarLightView.Routes {
    static final List<String> SOURCES=List.of("burning_maul_auxiliary","burning_maul_windup_auxiliary","burning_maul_attack_fx_auxiliary");
    private static NativeSolarSourceAssets catalog;
    private static Map<Long,NativeSolarWork33.Definition> LIGHTS;
    private static Map<Long,NativeSolarWork23.Definition> SCREENS;
    private static Map<Long,NativeSolarWork39Lifecycle.Prepared> FLARES;
    private static int nextHandle=1;
    private static long key(int seq,int work){return Integer.toUnsignedLong(seq)<<32|Integer.toUnsignedLong(work);}
    private static void ensure(NativeSolarSourceAssets assets)throws IOException {
        if(catalog==assets)return;
        var lights=new LinkedHashMap<Long,NativeSolarWork33.Definition>();
        var screens=new LinkedHashMap<Long,NativeSolarWork23.Definition>();
        var flares=new LinkedHashMap<Long,NativeSolarWork39Lifecycle.Prepared>();
        if(NativeBurningMaulPresentation.enabled())for(String source:SOURCES)
            readDefinitions(assets.parameter(source),lights,screens,flares);
        LIGHTS=lights;SCREENS=screens;FLARES=flares;
        nextHandle=1;catalog=assets;
    }
    private static void readDefinitions(JsonObject table,Map<Long,NativeSolarWork33.Definition> lights,
            Map<Long,NativeSolarWork23.Definition> screens,Map<Long,NativeSolarWork39Lifecycle.Prepared> flares)throws IOException {
        for(var item:table.getAsJsonArray("works")){
            var row=item.getAsJsonObject();int seq=hex(row.get("sequence").getAsString()),index=row.get("work").getAsInt(),offset=row.get("offset").getAsInt(),tag=hex(row.get("tag").getAsString()),kind=row.get("kind").getAsInt();
            long id=key(seq,index);
            switch(kind){
                case 33->lights.put(id,new NativeSolarWork33.Definition(seq,index,offset,tag,HexFormat.of().parseHex(row.get("original_work").getAsString()),HexFormat.of().parseHex(row.get("original_resource").getAsString())));
                case 23->screens.put(id,NativeSolarWork23.Definition.read(seq,index,offset,tag,row));
                case 39->flares.put(id,new NativeSolarWork39Lifecycle.Prepared(seq,index,offset,row.get("tag").getAsString(),tag,HexFormat.of().parseHex(row.get("original_work").getAsString()),row.get("original_runtime").getAsString(),row.getAsJsonObject("owned_frame_opacity_contract").get("value").getAsFloat()));
                default->throw new IOException("Unrecognized Burning Maul auxiliary source kind "+kind);
            }
        }
    }
    // Original1F04B1 ->1646F80 reads Work80/C8 fade and88/D0 curves;
    //1F0509/1F0535 consumes Work40 then multiplies. This opacity path never
    //reads Work+8. Preserve the wave's original20 bits without naming their
    //unrecovered generic meaning or treating them as an opacity selector.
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
    private final NativeBurningMaulPresentation.Phase phase;
    private final Map<Integer,Light> lights=new LinkedHashMap<>();
    private final Map<Integer,Screen> screens=new LinkedHashMap<>();
    private final Map<Integer,Flare> flares=new LinkedHashMap<>();
    private final NativeSolarWork39Frame flareFrame=new NativeSolarWork39Frame();
    final class Flare implements NativeSolarWork39Lifecycle.Scene,NativeSolarWork39Frame.Sequence {
        final int handle=handle();final NativeSolarWork39Lifecycle.Prepared source;final NativeSolarWork39Lifecycle state;
        NativeSolarWork39Lifecycle.RenderRequest request;boolean allocated;
        Flare(NativeSolarWork39Lifecycle.Prepared source,NativeSolarWorkClock.State clock) {
            this.source=source;
            state=new NativeSolarWork39Lifecycle(source,clock,references,this);
        }
        @Override public boolean originalUpdateMode1652E30(){return false;}
        @Override public int originalComponentOwnerEda6f0(){return phase.actorId;}
        @Override public NativeSolarWork33.Pose originalRoute10Ec450(int selector,int count){return phase.poses(selector).getFirst();}
        @Override public int originalAllocateF6d340(NativeSolarWork39Lifecycle.RenderRequest value){request=value;allocated=true;return handle;}
        @Override public void originalUpdateF6c290(int h,NativeSolarWork39Lifecycle.RenderRequest value){request=value;}
        @Override public void originalRenderReleaseF6c970(int h){allocated=false;}
        @Override public NativeSolarWork39Lifecycle originalWork39(int index){return state;}
        @Override public NativeSolarObjectChannels.Snapshot originalObjectChannels19107B0(){return phase.channels();}
    }
    private final NativeSolarWork23.OwnerReferences references=new NativeSolarWork23.OwnerReferences(0,()->false,()->{},()->{});
    NativeBurningMaulAuxiliary(NativeBurningMaulPresentation.Phase phase){
        this.phase=Objects.requireNonNull(phase);
    }
    /** Pure lifecycle query: do not sample flare placement/random state twice. */
    boolean released(){return lights.values().stream().noneMatch(e->e.allocated)
            &&screens.values().stream().noneMatch(e->e.allocated)&&flares.values().stream().noneMatch(e->e.allocated);}
    private NativeSolarWork33.Pose pose(){return phase.poses(0).getFirst();}
    @Override public NativeSolarLightView.RoutedPose resolve(int selector,int mode){var p=phase.poses(selector);return p.isEmpty()?new NativeSolarLightView.RoutedPose(0,0,null):new NativeSolarLightView.RoutedPose(1,0,p.getFirst());}
    NativeSolarSequenceOwner.Callbacks create(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock) {
        if(work.kind()==39) {
            var entry=new Flare(FLARES.get(key(phase.sequence,work.index())),clock);
            flares.put(work.index(),entry);return awaitActualPose(entry.state.callbacks(),entry.source.definition.route());
        }
        if(work.kind()==33) {
            var source=LIGHTS.get(key(phase.sequence,work.index()));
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
            entry.state=new NativeSolarWork33(source,scene,phase.cast.resource().math());return awaitActualPose(entry.state.callbacks(),ByteBuffer.wrap(source.originalWork()).order(ByteOrder.LITTLE_ENDIAN).getInt(0x28));
        }
        if(work.kind()==23) {
            var source=SCREENS.get(key(phase.sequence,work.index()));
            var entry=new Screen(source,clock);screens.put(work.index(),entry);
            var scene=new NativeSolarWork23.Scene() {
                @Override public boolean originalScreenType(int tag){return tag==source.sourceScreen();}
                @Override public float[] cameraPoint(){var p=phase.cast.space.positionFromMc(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());return new float[]{(float)p.x,(float)p.y,(float)p.z,1};}
                @Override public float[] routePoint(int selector){return phase.poses(selector).getFirst().positionScale();}
                @Override public int allocate(NativeSolarWork23.Definition d,float duration,int owner,int work){entry.allocated=true;return entry.handle;}
                @Override public void release(int h){entry.allocated=false;}
                @Override public int sequenceOwner(){return phase.actorId;}
            };
            entry.state=new NativeSolarWork23(source,scene,references,phase.cast.resource().originalMath());return awaitActualPose(entry.state.callbacks(),source.originalRoute());
        }
        throw new IllegalArgumentException("No visible auxiliary callback for this kind");
    }
    /**MC draw ordering can publish the first wrist after the phase arrives.
     * Wait within that actual Work lifetime, preserving its clock and never
     * supplying a stand-in pose. A missing view also suspends pose refresh. */
    NativeSolarSequenceOwner.Callbacks awaitActualPose(NativeSolarSequenceOwner.Callbacks source,int selector) {
        return NativeSolarSequenceOwner.awaitPose(source, route -> !phase.poses(route).isEmpty(),selector);
    }
    void lights(List<NativeSolarMcLightFrame.Input> result) {
        if(lights.isEmpty())return;
        for(var e:lights.values())if(e.allocated&&e.visible&&!phase.poses(e.state.routeSelector()).isEmpty())result.add(new NativeSolarMcLightFrame.Input(e.handle,e.source,e.state,true,phase.actorId,phase.channels(),this));
    }
    void screens(List<NativeSolarMcScreenFrame.Input> result) {
        if(screens.isEmpty())return;
        for(var e:screens.values())if(e.allocated&&!phase.poses(e.source.originalRoute()).isEmpty())result.add(new NativeSolarMcScreenFrame.Input(e.handle,e.source,e.clock.selectedDuration,e.state,e.clock,phase.channels(),phase.actorId,this));
    }
    Map<String,List<NativeSolarWork39Render.Collected>> flaresBySource() {
        flareFrame.beginOriginalFrame1F0920();if(flares.isEmpty())return Map.of();
        var result=new LinkedHashMap<String,List<NativeSolarWork39Render.Collected>>();
        for(var entry:flares.values())if(entry.allocated&&!phase.poses(entry.request.route()).isEmpty()) {
            String tag=entry.source.tag;
            var frame=flareFrame.sampleOriginal1F0080(entry.handle,entry.request,entry,true,entry.source.tagId,entry.source.opacity);
            var rows=result.computeIfAbsent(tag,k->new ArrayList<>());rows.add(new NativeSolarWork39Render.Collected(rows.size(),frame));
        }
        return result;
    }
    private static int hex(String s){return Integer.parseUnsignedInt(s,16);}
}
