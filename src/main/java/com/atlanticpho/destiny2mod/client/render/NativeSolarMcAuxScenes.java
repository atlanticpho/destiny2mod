package com.atlanticpho.destiny2mod.client.render;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/** MC lifetimes for the grenade's source Work23 screens and Work33 lights.
 * Uses the same actor, routes, work objects and clocks as particles and flares.
 * The lists feed the complete frame compositor; allocation never draws a layer.
 */
final class NativeSolarMcAuxScenes {
    interface SequenceRoutes extends NativeSolarLightView.Routes {
        NativeSolarActorScene.Sequence sequence();
        @Override default NativeSolarLightView.RoutedPose resolve(int route,int mode){
            var rows=sequence().originalRoutes().refreshed(route,mode,1);
            if(rows.isEmpty())return new NativeSolarLightView.RoutedPose(0,0,null);
            var row=rows.getFirst();
            return new NativeSolarLightView.RoutedPose(row.flags0(),row.flags1(),row.pose());
        }
    }
    record Light(int handle,NativeSolarChildActors.Node owner,NativeSolarActorScene.Sequence sequence,
                 NativeSolarWork33.Definition source,NativeSolarWork33 state,boolean visible,int publication) implements SequenceRoutes,NativeSolarMcLightFrame.Sample {
        @Override public int selectedActor(){return sequence.originalSelectedEntity();}
        @Override public NativeSolarObjectChannels.Snapshot channels(){return sequence.originalObjectChannels19107B0();}
        @Override public NativeSolarLightView.Routes routes(){return this;}
    }
    record Screen(int handle,NativeSolarChildActors.Node owner,NativeSolarActorScene.Sequence sequence,
                  NativeSolarWork23.Definition source,float selectedDuration,
                  NativeSolarWork23 work,NativeSolarWorkClock.State clock,
                  NativeSolarObjectChannels.Snapshot channels) implements SequenceRoutes,NativeSolarMcScreenFrame.Sample {
        @Override public int selectedActor(){return sequence.originalSelectedEntity();}
        @Override public NativeSolarLightView.Routes routes(){return this;}
    }

    private static final class LightEntry {
        final NativeSolarMcAuxScenes scene;
        final NativeSolarWork33.Definition source;
        final NativeSolarWork33 work;
        boolean visible;
        int publication;
        LightEntry(NativeSolarMcAuxScenes scene,NativeSolarWork33.Definition source,NativeSolarWork33 work) {
            this.scene=scene;this.source=source;this.work=work;
        }
    }
    private record ScreenEntry(NativeSolarMcAuxScenes scene,NativeSolarWork23.Definition source,float duration) {}

    static final class Batch {
        private final Map<Integer,LightEntry> lights=new LinkedHashMap<>();
        private final Map<Integer,ScreenEntry> screens=new LinkedHashMap<>();
        private int next=1;
        private boolean rebuilding;
        private int allocate() {
            if(next==Integer.MAX_VALUE)throw new IllegalStateException("MC Solar auxiliary identity space exhausted");
            return next++;
        }
        List<Light> lights() {
            if(lights.isEmpty())return List.of();
            List<Light> result=new ArrayList<>();
            for(var row:lights.entrySet()) {
                var entry=row.getValue();if(!entry.visible)continue;
                result.add(new Light(row.getKey(),entry.scene.owner,entry.scene.sequence,entry.source,entry.work,
                        entry.visible,entry.publication));
            }
            return result;
        }
        List<Screen> screens() {
            List<Screen> result=new ArrayList<>(screens.size());
            for(var row:screens.entrySet()) {
                var entry=row.getValue();var factory=entry.scene.works.get();
                result.add(new Screen(row.getKey(),entry.scene.owner,entry.scene.sequence,entry.source,entry.duration,
                        factory.originalInstance(entry.source.workIndex(),NativeSolarWork23.class),
                        factory.originalClock(entry.source.workIndex()),entry.scene.sequence.originalObjectChannels19107B0()));
            }
            return result;
        }
        void rebuild(Runnable activeWorks) {
            if(rebuilding)throw new IllegalStateException("Nested MC Solar auxiliary reload");
            rebuilding=true;
            try { activeWorks.run(); } finally { rebuilding=false; }
        }
        void clear(){lights.clear();screens.clear();}
    }

    private final NativeSolarChildActors.Node owner;
    private final NativeSolarActorScene.Sequence sequence;
    private final NativeSolarActorScene actorScene;
    private final Supplier<NativeSolarSequenceActivation> activation;
    private final Supplier<NativeSolarTypedWorkFactory> works;
    private final BooleanSupplier mcActorHidden;
    private final Batch batch;

    NativeSolarMcAuxScenes(NativeSolarChildActors.Node owner,NativeSolarActorScene.Sequence sequence,
                          NativeSolarActorScene actorScene,Supplier<NativeSolarSequenceActivation> activation,
                          Supplier<NativeSolarTypedWorkFactory> works,BooleanSupplier mcActorHidden,Batch batch) {
        this.owner=Objects.requireNonNull(owner);this.sequence=Objects.requireNonNull(sequence);
        this.actorScene=Objects.requireNonNull(actorScene);this.activation=Objects.requireNonNull(activation);
        this.works=Objects.requireNonNull(works);this.mcActorHidden=Objects.requireNonNull(mcActorHidden);
        this.batch=Objects.requireNonNull(batch);
    }
    private NativeSolarWork33.Pose route(int selector) {
        var rows=sequence.originalRoutes().query(selector,1,1);
        if(rows.isEmpty())throw new IllegalStateException("MC Solar auxiliary route is unavailable");
        return Objects.requireNonNull(rows.getFirst().pose());
    }
    private LightEntry lightEntry(int handle) {
        var entry=Objects.requireNonNull(batch.lights.get(handle),"Retired MC Solar light");
        if(entry.scene!=this)throw new IllegalArgumentException("MC Solar light crossed sequence identity");
        return entry;
    }

    NativeSolarWork33.Scene light() {
        return new NativeSolarWork33.Scene() {
            @Override public NativeSolarWork33.Pose route(int selector){return NativeSolarMcAuxScenes.this.route(selector);}
            @Override public boolean resourceReload(){return batch.rebuilding;}
            @Override public boolean selectedActorPresent(){return true;}
            @Override public boolean actor644930(){return mcActorHidden.getAsBoolean();}
            @Override public int createLightResource(NativeSolarWork33.Definition source,NativeSolarWork33 state) {
                int handle=batch.allocate();batch.lights.put(handle,new LightEntry(NativeSolarMcAuxScenes.this,source,state));return handle;
            }
            @Override public void reloadLightResource(int handle,NativeSolarWork33.Definition source,NativeSolarWork33 state) {
                var entry=lightEntry(handle);
                if(entry.source.lightTag()!=source.lightTag()||entry.work!=state)
                    throw new IllegalArgumentException("MC light reload changed source work identity");
            }
            @Override public int createVisibility(int handle) {
                var entry=lightEntry(handle);entry.visible=true;return handle;
            }
            @Override public void reloadVisibility(int visibility,int light) {
                if(visibility!=light)throw new IllegalArgumentException("MC light visibility identity differs");
                var entry=lightEntry(light);entry.visible=true;
            }
            @Override public void bindToSequence(int handle) {
                setOwnerViewFlags(handle,activation.get().originalPublication340(),activation.get().originalPublication341());
            }
            @Override public void removeVisibility(int handle){lightEntry(handle).visible=false;}
            @Override public void release(int light,int visibility) {
                if(visibility!=-1&&visibility!=light)throw new IllegalArgumentException("MC light retirement identity differs");
                lightEntry(light);batch.lights.remove(light);
            }
            @Override public void setOwnerViewFlags(int handle,int value,int mask) {
                var entry=lightEntry(handle);entry.publication=(entry.publication&~mask)|(value&mask);
            }
        };
    }

    NativeSolarWork23.Scene screen(NativeSolarWork23.Definition expectedSource) {
        Objects.requireNonNull(expectedSource);
        return new NativeSolarWork23.Scene() {
            @Override public boolean originalScreenType(int tag) {
                return tag==expectedSource.sourceScreen()&&switch(tag) {
                    case 0x80C36B12,0x80C3162F,0x80C3D2E3,0x80A5AD70,0x80A5AD78,
                         0x80C3A710,0x80C3B98C,0x80D8DB26,0x80D8D7CE -> true;
                    default -> false;
                };
            }
            @Override public float[] cameraPoint(){return actorScene.originalCameraPoint();}
            @Override public float[] routePoint(int selector){return route(selector).positionScale();}
            @Override public int sequenceOwner(){return owner.actor().sourceId();}
            @Override public int allocate(NativeSolarWork23.Definition source,float duration,int actor,int workIndex) {
                if(actor!=sequenceOwner()||workIndex!=expectedSource.workIndex()||source!=expectedSource)
                    throw new IllegalArgumentException("MC screen allocation crossed source identity");
                int handle=batch.allocate();batch.screens.put(handle,new ScreenEntry(NativeSolarMcAuxScenes.this,source,duration));return handle;
            }
            @Override public void release(int handle) {
                var entry=Objects.requireNonNull(batch.screens.get(handle),"Retired MC Solar screen");
                if(entry.scene!=NativeSolarMcAuxScenes.this||entry.source!=expectedSource)
                    throw new IllegalArgumentException("MC screen retirement crossed source identity");
                batch.screens.remove(handle);
            }
        };
    }
}
