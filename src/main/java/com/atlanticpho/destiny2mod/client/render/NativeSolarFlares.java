package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.render.NativeSolarMcFlareRenderer.Definition;
import com.atlanticpho.destiny2mod.client.render.NativeSolarWork39Render.Collected;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** One MC world. Geometry and programs belong to the generation. The owner
 * and source group together identify one independent visibility history. */
final class NativeSolarFlares implements AutoCloseable {
    interface Owner {
        Object identity();
        NativeSolarMcSpace space();
        int nextOriginalRandom();
        List<Collected> flareRecords();
        default Map<Integer,List<Collected>> flareGroups(){return Map.of(0,flareRecords());}
    }

    private final NativeSolarResourceGeneration generation;
    private final NativeSolarGlRenderStates.Prepared states;
    final NativeSolarFlareSources sources;
    private final NativeSolarOcclusionGl.Pool conditional=new NativeSolarOcclusionGl.Pool(true);
    private final NativeSolarOcclusionGl.Pool arc=new NativeSolarOcclusionGl.Pool(false);
    private final NativeSolarOcclusionGl.Pool grenades=new NativeSolarOcclusionGl.Pool(false);
    private final NativeSolarOcclusionGl.Pool rifts=new NativeSolarOcclusionGl.Pool(false);
    private final Groups<Integer> arcGroups=new Groups<>(arc);
    private final Groups<Integer> grenadeGroups=new Groups<>(grenades);
    private final Groups<String> phases=new Groups<>(conditional);
    private final Singles<Object> casts=new Singles<>(conditional);
    private final Singles<NativeDaybreakFxPresentation.Phase> daybreak=new Singles<>(conditional);
    private final Singles<NativeHunterGoldenActivationPresentation.Cast> golden=new Singles<>(conditional);
    private final Singles<NativeWellOfRadianceParticles.FieldCast> wells=new Singles<>(conditional);
    private final Singles<NativeSolarRiftPresentation.FieldCast> fields=new Singles<>(rifts);
    private final ArrayList<Collected> combined=new ArrayList<>();
    private final java.util.Set<Object> present=java.util.Collections.newSetFromMap(new IdentityHashMap<>());

    NativeSolarFlares(NativeSolarResourceGeneration generation,NativeSolarGlRenderStates.Prepared states){
        this.generation=generation;
        this.states=states;
        sources=generation.assets.flareSources;
    }

    private NativeSolarMcFlareRenderer create(Definition source,NativeSolarOcclusionGl.Pool pool,
            NativeSolarWorkClock.SharedRandom random){
        return new NativeSolarMcFlareRenderer(generation,generation.assets.flare(source),
            ()->{random.originalNextUpper16();return random.state();},pool);
    }

    NativeSolarMcFlareRenderer base(NativeSolarWorkClock.SharedRandom random){
        return create(sources.base,conditional,random);
    }

    private final class Singles<O> {
        final Map<O,NativeSolarMcFlareRenderer> live=new IdentityHashMap<>();
        final NativeSolarOcclusionGl.Pool pool;
        Singles(NativeSolarOcclusionGl.Pool pool){this.pool=pool;}
        NativeSolarMcFlareRenderer get(O owner,Definition source,NativeSolarWorkClock.SharedRandom random){
            var renderer=live.get(owner);
            if(renderer==null){
                renderer=create(source,pool,random);
                live.put(owner,renderer);
            }
            return renderer;
        }
        void retain(Predicate<O> active){
            if(live.isEmpty())return;
            for(var it=live.entrySet().iterator();it.hasNext();){
                var entry=it.next();
                if(!active.test(entry.getKey())){entry.getValue().close();it.remove();}
            }
        }
        void clear(){live.values().forEach(NativeSolarMcFlareRenderer::close);live.clear();}
    }

    private static final class Batch<K> {
        final Map<K,NativeSolarMcFlareRenderer> live=new HashMap<>();
        boolean submitted;
        void close(){live.values().forEach(NativeSolarMcFlareRenderer::close);}
    }

    private final class Groups<K> {
        final Map<Object,Batch<K>> batches=new IdentityHashMap<>();
        final NativeSolarOcclusionGl.Pool pool;
        Groups(NativeSolarOcclusionGl.Pool pool){this.pool=pool;}
        void submit(Object owner,Map<K,List<Collected>> groups,Map<K,Definition> definitions,
                NativeSolarWorkClock.SharedRandom random,Owner arcOwner,NativeSolarMcActorGraphBridge.Space space,
                Frame frame,float seconds){
            var batch=batches.get(owner);
            if(batch!=null){
                for(var it=batch.live.entrySet().iterator();it.hasNext();){
                    var entry=it.next();
                    var records=groups.get(entry.getKey());
                    if(records==null||records.isEmpty()){entry.getValue().close();it.remove();}
                }
            }
            NativeSolarMcFrame camera=null;
            for(var group:groups.entrySet()){
                if(group.getValue().isEmpty())continue;
                if(batch==null){batch=new Batch<>();batches.put(owner,batch);}
                batch.submitted=true;
                var renderer=batch.live.get(group.getKey());
                if(renderer==null){
                    var source=Objects.requireNonNull(definitions.get(group.getKey()),"Missing prepared flare source");
                    renderer=arcOwner==null?create(source,pool,random)
                        :new NativeSolarMcFlareRenderer(generation,generation.assets.flare(source),arcOwner::nextOriginalRandom,pool);
                    batch.live.put(group.getKey(),renderer);
                }
                if(camera==null)camera=frame.capture(space);
                frame.draw(renderer,camera,seconds,group.getValue());
            }
        }
        void retireMissing(){
            if(batches.isEmpty())return;
            for(var it=batches.entrySet().iterator();it.hasNext();){
                var entry=it.next();
                var batch=entry.getValue();
                if(!batch.submitted){
                    batch.close();it.remove();
                }
                batch.submitted=false;
            }
        }
        void clear(){batches.values().forEach(Batch::close);batches.clear();}
    }

    private NativeSolarWork39Pass.Inputs inputs(NativeSolarMcSharedBindings.Frame shared,
            NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene){
        var target=targets.framebuffer(List.of(scene),true);
        var values=shared.values();
        return new NativeSolarWork39Pass.Inputs(values.scalarProviders(),values.vertexBuffers(),values.pixelBuffers(),
            shared.resources(),states,0x81818181,NativeSolarMcSourcePass.dynamic(target,targets.depthFormat()),
            target,generation.math);
    }

    /** Stack-scoped bindings. No scene target or camera survives this pass. */
    final class Frame {
        private final RenderLevelStageEvent event;
        private final NativeSolarMcSharedBindings.Frame shared;
        private final NativeSolarMcFrameTargets targets;
        private final NativeSolarMcFrameTargets.Target scene;
        private final float exposure;
        private final int width,height;
        private NativeSolarWork39Pass.Inputs inputs;
        Frame(RenderLevelStageEvent event,NativeSolarMcSharedBindings.Frame shared,NativeSolarMcFrameTargets targets,
                NativeSolarMcFrameTargets.Target scene,float exposure,int width,int height){
            this.event=event;this.shared=shared;this.targets=targets;this.scene=scene;
            this.exposure=exposure;this.width=width;this.height=height;
        }
        NativeSolarWork39Pass.Inputs inputs(){
            if(inputs==null)inputs=NativeSolarFlares.this.inputs(shared,targets,scene);
            return inputs;
        }
        private NativeSolarMcFrame capture(NativeSolarMcActorGraphBridge.Space space){
            return NativeSolarMcFrame.capture(event,space,width,height);
        }
        private void draw(NativeSolarMcFlareRenderer renderer,NativeSolarMcFrame camera,float seconds,List<Collected> records){
            var input=inputs();
            renderer.frameRecords(camera,seconds,exposure,input,input,null,records);
        }
        void arc(List<Owner> owners,float seconds){
            for(var owner:owners)arcGroups.submit(owner.identity(),owner.flareGroups(),generation.arcFlares,null,owner,owner.space(),this,seconds);
            arcGroups.retireMissing();
        }
        void grenade(NativeGrenadeAuxiliary phase,NativeSolarWorkClock.SharedRandom random,float seconds){
            var groups=phase.flaresByResource();
            if(!groups.isEmpty())grenadeGroups.submit(phase,groups,generation.grenadeFlares,random,null,phase.space(),this,seconds);
        }
        void phase(Object owner,Map<String,List<Collected>> groups,Map<String,Definition> definitions,
                NativeSolarWorkClock.SharedRandom random,NativeSolarMcActorGraphBridge.Space space,float seconds){
            if(!groups.isEmpty())phases.submit(owner,groups,definitions,random,null,space,this,seconds);
        }
        void collect(List<Collected> records){if(!records.isEmpty())combined.addAll(records);}
        void cast(Object cast,Definition definition,NativeSolarWorkClock.SharedRandom random,
                NativeSolarMcActorGraphBridge.Space space,float seconds){
            if(combined.isEmpty())return;
            present.add(cast);
            try{draw(casts.get(cast,definition,random),capture(space),seconds,combined);}
            finally{combined.clear();}
        }
        @NativeRenderLayout.FrameEntry
        void finishGroups(){
            grenadeGroups.retireMissing();
            phases.retireMissing();
            if(!casts.live.isEmpty())casts.retain(present::contains);
            present.clear();
        }

        @NativeRenderLayout.FrameEntry
        void activations(List<NativeDaybreakFxPresentation.Cast> solar,List<NativeHunterGoldenActivationPresentation.Cast> guns,double seconds){
            if(!daybreak.live.isEmpty())daybreak.retain(phase->solar.contains(phase.cast));
            for(var cast:solar)for(var phase:cast.phases){
                var records=phase.auxiliary.flares();
                if(!records.isEmpty())draw(daybreak.get(phase,NativeDaybreakFxPresentation.flareDefinition(phase.sequence),cast.random),
                    capture(cast.space()),(float)cast.frameSeconds(seconds),records);
            }
            if(!golden.live.isEmpty()){
                var hands=NativeHunterGoldenActivationPresentation.firstPersonIds();
                golden.retain(cast->guns.contains(cast)||hands.contains(cast.identity()));
            }
            for(var cast:guns){
                var records=cast.flares();
                if(!records.isEmpty())draw(golden.get(cast,NativeHunterGoldenActivationPresentation.flareDefinition(),cast.random),
                    capture(cast.space()),(float)cast.frameSeconds(seconds),records);
            }
        }

        private void field(NativeSolarMcFlareRenderer renderer,NativeSolarMcSharedBindings.Frame binding,
                float seconds,List<Collected> records){
            var input=NativeSolarFlares.this.inputs(binding,targets,scene);
            renderer.frameRecords(binding.values().camera(),seconds,binding.values().environment().exposure(),input,input,null,records);
        }
        void fields(Map<NativeWellOfRadianceParticles.FieldCast,NativeSolarMcSharedBindings.Frame> wellFrames,
                Map<NativeSolarRiftPresentation.FieldCast,NativeSolarMcSharedBindings.Frame> riftFrames,float seconds){
            if(!wellFrames.isEmpty()||!wells.live.isEmpty()){

                wells.retain(c->wellFrames.containsKey(c)&&c.persistent!=null&&c.persistent.fieldFlare!=null&&c.persistent.fieldFlare.allocated);
                for(var entry:wellFrames.entrySet()){
                    var cast=entry.getKey();
                    if(cast.persistent==null||cast.persistent.fieldFlare==null)continue;
                    var records=cast.persistent.fieldFlare.records();
                    if(!records.isEmpty())field(wells.get(cast,sources.well,cast.random),entry.getValue(),(float)cast.frameSeconds(seconds),records);
                }
            }
            if(!riftFrames.isEmpty()||!fields.live.isEmpty()){

                fields.retain(riftFrames::containsKey);
                for(var entry:riftFrames.entrySet()){
                    var cast=entry.getKey();
                    var records=cast.flares();
                    if(!records.isEmpty())field(fields.get(cast,sources.rifts.get(cast.scene.field.sequence),cast.random),
                        entry.getValue(),(float)cast.frameSeconds(seconds),records);
                }
            }
        }
    }

    void hands(List<NativeHunterGoldenActivationPresentation.Cast> guns,NativeSolarMcFrame.WorldSnapshot world,
            NativeSolarMcSharedBindings.Frame shared,NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,
            double seconds,float exposure){
        NativeSolarWork39Pass.Inputs input=null;
        for(var cast:guns){
            var records=cast.flares();
            if(records.isEmpty())continue;
            if(input==null)input=inputs(shared,targets,scene);
            var renderer=golden.get(cast,NativeHunterGoldenActivationPresentation.flareDefinition(),cast.random);
            renderer.frameRecords(NativeSolarMcFrame.capture(world,cast.space(),targets.width(),targets.height()),
                (float)cast.frameSeconds(seconds),exposure,input,input,null,records);
        }
    }

    void retireInstances(){
        arcGroups.clear();grenadeGroups.clear();phases.clear();
        casts.clear();daybreak.clear();golden.clear();wells.clear();fields.clear();
        combined.clear();present.clear();
    }
    @Override public void close(){
        retireInstances();
        arc.close();grenades.close();rifts.close();conditional.close();
    }
}
