package com.atlanticpho.destiny2mod.client.render;

import java.nio.file.*;
import java.util.*;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Prepared generation reuse and actual Pulse source scheduling, without GL. */
public final class NativeArcGrenadePreparationChecks {
    private static int checks;
    private static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    private static class Host implements NativeThermiteSourceTimeline.Host {
        final Map<Integer,Integer> starts=new LinkedHashMap<>(),ends=new LinkedHashMap<>();
        int frame;final Map<Integer,Integer> firstFrame=new HashMap<>();
        final Map<Integer,Float> durations=new LinkedHashMap<>();
        public float scalar(int key){throw new AssertionError("Unexpected named input");}
        public float selectDuration(NativeThermiteSourceTimeline.Work w,float duration){durations.put(w.index(),duration);return duration;}
        public void start(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State c,float elapsed){check(w.kind()==4||w.index()==0&&w.kind()==16,"Only the original creation request and direct particle Works admitted");firstFrame.putIfAbsent(w.index(),frame);starts.merge(w.index(),1,Integer::sum);}
        public void end(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State c){ends.merge(w.index(),1,Integer::sum);}
        public void stop(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State c){}
        public void update(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State c,float dt){}
        public void visibility(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State c,boolean hidden){}
        public void completed(){}
    }
    private static final class ChargeWriter {
        final NativeArcGrenadePhases.ChargeResponse response;
        int frameOfFirstWrite=-1;
        ChargeWriter(NativeArcGrenadePhases.ChargeResponse response){this.response=response;}
        float read(int key,int frame,Map<String,Float> initial){
            return switch(key){
                case 0x68B203A3 -> frameOfFirstWrite<0?0:response.sample((long)(frame-frameOfFirstWrite)*response.sourceFrameTicks());
                case 0xA069DD59 -> frame/60f;
                default -> initial.get(String.format(Locale.ROOT,"%08X",key));
            };
        }
        void start(int index,int frame){if(index==response.writer()&&frameOfFirstWrite<0)frameOfFirstWrite=frame;}
    }
    private static void checkGatheringFlight(NativeArcGrenadePhases.Definitions phases,NativeSolarSourceAssets assets,
                                            ResourceProvider provider)throws Exception{
        var flight=phases.values.values().stream().filter(d->d.sequence()==0x80C3CD38).findFirst().orElseThrow();
        check(flight.sourceOpaqueModel()&&"80C3CCD1".equals(flight.rigidModel()),"Primary source projectile owns the airborne mesh");
        check(flight.ownsRigidOverlay(9)&&flight.rigidOverlay().stages().equals(Map.of(7,"80C33D39")),"Projectile Work9 adds its original stage7 pass");
        check(flight.rootSockets().keySet().containsAll(Set.of(0xC0F9C8C5,0xC0F9C8C6)),"Both source locators belong to the primary projectile");
        var effects=assets.arcGrenadeEmitters(flight.sequence());
        check(effects.keySet().equals(Set.of(0,1,2,4,5,6,7,8,12,13)),"All ten projectile Work4 rows");
        check(flight.timingOnly().isEmpty()&&Arrays.equals(flight.constantParticleSlots(),new int[]{0x80C3CCF7}),"The four authored slot-zero candidates select the same flight particle");
        check(assets.registeredParticleTags().contains("80C3CCF7"),"Device preparation discovers Work4's dynamic flight particle from its declaration");
        check(assets.stage(assets.particle("80C3CCF7").requireSlot(24),"Pixel")!=null,"Dynamic flight particle has its actual raster material");
        var source=net.minecraft.resources.ResourceLocation.parse("destiny2mod:native_skills/arc/gathering_storm/deploy_audio.json");
        try(var stream=provider.getResourceOrThrow(source).open()){
            byte[] bytes=stream.readAllBytes();
            var parsed=com.google.gson.JsonParser.parseString(new String(bytes,java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            var sounds=NativeSolarGrenadeAudio.prepare(source,parsed);
            check(sounds.size()==1&&parsed.getAsJsonArray("media").size()==3,"Primary flight Work14 resolves its own source profile and media");
        }
        var host=new Host(){
            public float scalar(int key){return key==0xE729F6E8?1:flight.named().get(String.format(Locale.ROOT,"%08X",key));}
            public void start(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State c,float age){starts.merge(w.index(),1,Integer::sum);}
        };
        var timeline=new NativeThermiteSourceTimeline(flight.plan(),27,host);
        timeline.start(0);
        long step=com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(1f/60);
        for(int frame=0;frame<120;frame++)timeline.advance(step);
        System.out.println("Gathering Storm empty-contact flight works "+host.starts);
        check(host.starts.containsKey(9)&&host.starts.containsKey(14)&&host.starts.keySet().containsAll(effects.keySet()),"Reachable primary projectile timeline");
    }
    private static void checkGatheringGroundMaterials(NativeSolarSourceAssets assets,Path mod)throws Exception{
        var child=assets.arcGrenadeEmitters(0x80D8D340);
        var ownCatalog=mod.resolve("native_skills/arc/gathering_storm/catalog.json");
        var baseCatalog=mod.resolve(net.minecraft.resources.ResourceLocation.parse(NativeSolarSourceAssetPins.CATALOG).getPath());
        var ownStages=com.google.gson.JsonParser.parseString(Files.readString(ownCatalog)).getAsJsonObject().getAsJsonArray("stages");
        var baseStages=com.google.gson.JsonParser.parseString(Files.readString(baseCatalog)).getAsJsonObject().getAsJsonArray("stages");
        var localRaster=new HashSet<String>();
        for(var value:ownStages){
            var row=value.getAsJsonObject();
            if(Set.of("Vertex","Pixel").contains(row.get("stage").getAsString()))localRaster.add(row.get("material").getAsString());
        }
        for(var entry:Map.of(8,"80D8EA8A",9,"80D8ED7E").entrySet()){
            var particles=child.get(entry.getKey()).particles();
            check(particles.size()==1,"Ground child Work "+entry.getKey()+" owns one particle");
            var tag=particles.get(0).particleTag();
            var material=assets.particle(tag).requireSlot(24);
            check(material.equals(entry.getValue()),"Ground child Work "+entry.getKey()+" selects its raster material");
            check(!localRaster.contains(material),"Ground catalog inherits both raster stages for "+material);
            var stages=new HashSet<String>();
            for(var value:baseStages){
                var row=value.getAsJsonObject();
                if(!material.equals(row.get("material").getAsString()))continue;
                var stage=row.get("stage").getAsString();
                var bound=assets.stage(material,stage);
                check(stages.add(stage)&&row.get("wrapper").equals(bound.wrapper())&&material.equals(bound.material()),
                        "Ground child resolves the shared "+material+"/"+stage);
            }
            check(stages.equals(Set.of("Vertex","Pixel")),"Both shared stages resolve for "+material);
        }
        var authored=com.google.gson.JsonParser.parseString(Files.readString(mod.resolve("native_skills/arc/gathering_storm/emitters.json"))).getAsJsonObject();
        var source=authored.getAsJsonArray("works").asList().stream().map(v->v.getAsJsonObject())
                .filter(v->"80D8D340".equals(v.get("sequence").getAsString())&&v.get("work_index").getAsInt()==14).findFirst().orElseThrow();
        var rows=source.getAsJsonArray("particles");
        check(rows.size()==4&&source.getAsJsonArray("pending_particle_assets").get(0).getAsString().equals("80D8E9F7"),
                "Ground child Work14 preserves all four source rows and records the unavailable particle asset");
        var proof=rows.get(2).getAsJsonObject().getAsJsonObject("dynamic_selection_proof").getAsJsonArray("candidates");
        check(proof.size()==4&&proof.asList().stream().allMatch(row->row.getAsJsonObject().get("particle").getAsString().equals("80D8E9F7")),
                "All four choices of source slot zero refer to the same pending particle");
        var published=assets.particleWorkDefinition(0x80D8D340,14).particles();
        check(published.stream().map(NativeSolarWork4.ParticleRow::ordinal).toList().equals(List.of(0,1,3)),
                "Ground child Work14 presents its three prepared rows in their original order");
        check(published.stream().map(NativeSolarWork4.ParticleRow::directParticle).toList().equals(List.of(0x80D8E9E1,0x80D8E9F1,0x80D8EA35)),
                "All three original direct particles resolve");
        for(var row:published)check(rows.get(row.ordinal()).getAsJsonObject().get("source_offset").getAsInt()==row.sourceOffset(),
                "Presentation still addresses the original Work14 selector row "+row.ordinal());
    }
    private static void checkGatheringObservationClock(NativeArcGrenadePhases.Definitions phases){
        long step=com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(1f/60);
        var ground=phases.values.values().stream().filter(d->d.sequence()==0x80C3CD6D).findFirst().orElseThrow();
        for(int observationFrame:new int[]{0,60,180,480}){
            var births=new LinkedHashMap<Integer,Integer>();
            var host=new Host(){
                public float scalar(int key){return ground.named().get(String.format(Locale.ROOT,"%08X",key));}
                public void start(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State clock,float elapsed){
                    if(ground.startTimingWork(w,clock)||w.kind()!=16)return;
                    check(phases.creations.containsKey((Integer.toUnsignedLong(ground.sequence())<<32)|w.index()),"Actual deployed child binding");
                    check(births.put(w.index(),frame)==null,"Each deployed child is born once");
                }
            };
            var timeline=new NativeThermiteSourceTimeline(ground.plan(),27,host);
            timeline.start(0);
            java.util.function.LongConsumer advance=delta->{host.frame++;timeline.advance(delta);};
            NativeArcGrenadePhases.Phase.restoreToObservation(step*observationFrame,()->!timeline.active(),advance);
            var expected=Map.of(2,0,7,92,6,101);
            for(var entry:expected.entrySet()){
                if(entry.getValue()>observationFrame)check(!births.containsKey(entry.getKey()),"No future child before observation");
                else check(entry.getValue().equals(births.get(entry.getKey())),"Late tracking restores original child birth at "+observationFrame);
            }
            System.out.println("Gathering ground observation frame "+observationFrame+"; child birth frames "+births);
            while(host.frame<Math.max(observationFrame,120))advance.accept(step);
            check(expected.equals(births),"No delayed or duplicate child on the first live updates");
        }
    }
    private static void checkWarlockPaidCast(NativeArcGrenadePhases.Definition phase,NativeSolarSourceAssets assets){
        boolean storm=phase.sequence()==0x80D82D34;
        var emitters=assets.arcGrenadeEmitters(phase.sequence());
        var surfaces=storm?Set.of(0,26):Set.of(5,29);
        var auxiliary=storm?Set.of(1,6,11,12):Set.of(0,6,11,12,22);
        check(emitters.size()==(storm?22:24),"Visible paid emitters use their own sequence");
        check(phase.auxiliaryWorks().equals(auxiliary),"Original light, flare and both screen Works");
        for(int index:surfaces){
            var source=assets.arcRecipientMaterial(phase.sequence(),index);
            check(source!=null&&!source.posedMaterials().isEmpty(),"Paid surface has a compatible posed material");
        }
        var expected=new HashSet<>(emitters.keySet());expected.addAll(surfaces);expected.addAll(auxiliary);
        var host=new Host(){
            public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){
                starts.merge(work.index(),1,Integer::sum);
                firstFrame.putIfAbsent(work.index(),frame);
            }
        };
        var timeline=new NativeThermiteSourceTimeline(phase.plan(),31,host);
        timeline.start(0);
        long step=com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(1f/60);
        for(int i=1;i<=150;i++){host.frame=i;timeline.advance(step);}
        check(host.starts.keySet().equals(expected)&&host.ends.keySet().equals(expected),"Paid entry starts and ends only its admitted work");
        check(host.starts.values().stream().allMatch(n->n==1)&&!timeline.active(),"Finite original paid effects retire after one activation");
        check(host.firstFrame.get(11)==0&&host.firstFrame.get(12)==0&&host.firstFrame.get(storm?1:0)>0,"Light keeps its delay relative to the two screens");
        System.out.printf("Paid cast %08X: %d particle Works, %d lights/flares/screens, %d body surfaces, %d started and ended; light first frame %d%n",
                phase.sequence(),emitters.size(),auxiliary.size(),surfaces.size(),expected.size(),host.firstFrame.get(storm?1:0));
    }
    private static void checkWarlockLayers(NativeArcGrenadePhases.Definitions phases,NativeSolarSourceAssets assets)throws Exception{
        for(int sequence:new int[]{0x80D82D34,0x80D8300D}){
            var entry=phases.values.values().stream().filter(d->d.sequence()==sequence).findFirst().orElseThrow();
            checkWarlockPaidCast(entry,assets);
        }
        var chest=new Host(){
            public float scalar(int key){check(key==0x8B399753,"Chest uses its actual release input");return 2;}
            public void start(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State c,float elapsed){starts.merge(w.index(),1,Integer::sum);}
        };
        var chestTimeline=new NativeThermiteSourceTimeline(phases.chaosChest.plan(),27,chest);
        chestTimeline.start(0);
        for(int i=0;i<180;i++)chestTimeline.advance(com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));
        check(chest.starts.getOrDefault(13,0)>=2&&chest.starts.containsKey(37)&&chest.starts.containsKey(38),"Released chest and lights coexist with the main beam");
        check(chest.starts.getOrDefault(11,0)>=2&&chest.starts.getOrDefault(14,0)>=2,
                "The airborne-input layer and the paired-selector layer repeat during actual beam activation");
        var input=phases.beamInputs;
        check(input!=null&&input.modifierLifetime==.2f,"Main beam owns the source modifier lifetime");
        check(input.modifierInitial==0&&input.widthModifier==0,"Absent MC external producers retain the source initial values");
        check(Math.abs(input.width(1)-1)<1e-6&&Math.abs(input.width(0)-.1f)<1e-6,"Original beam curve narrows as the paid energy depletes");
        float[] current=input.initial.clone(),velocity=new float[4];
        for(int i=0;i<12;i++){
            var value=com.atlanticpho.destiny2mod.client.animation.statemachine.NativeParameterInterpolation.step(
                    input.interpolation,current,new float[]{1,1,1,1},1f/60,velocity);
            current=value.value();velocity=value.velocity();
        }
        check(current[0]>0&&current[0]<1,"Hit weight is stateful, not an immediate ray-hit toggle");
        var selected=Map.of(phases.stormPalms,Set.of(6,7,8,9),phases.chaosMain,Set.of(0,1,2,4,5,6,8,9,10,11,12,13,14,15,16,17,18,20,21,22,23,24,25,26,27));
        var particles=new HashSet<String>();
        for(var entry:selected.entrySet()){
            var definition=entry.getKey();var expected=entry.getValue();
            var emitters=assets.arcGrenadeEmitters(definition.sequence());
            for(int work:expected){
                if(definition.auxiliaryWorks().contains(work))continue;
                if(phases.surfaceRequests.getOrDefault(definition.sequence(),Map.of()).containsKey(work))continue;
                check(emitters.containsKey(work),"Original Warlock Work has a prepared emitter");
                for(var item:emitters.get(work).particles()){
                    String tag=item.particleTag();particles.add(tag);
                    var particle=assets.particle(tag);assets.cpu(particle.requireSlot(0));
                    // Follow the same source dependency slots as resource-generation
                    // preparation, including GPU update/compaction, not just raster.
                    for(int slot:new int[]{4,8,12,20}){
                        String material=particle.slots().get(slot);
                        if(material!=null&&!material.equals("FFFFFFFF"))
                            check(assets.stage(material,"Compute")!=null,"Prepared compute dependency "+tag+" slot "+slot);
                    }
                    for(String stage:List.of("Vertex","Pixel"))
                        check(assets.stage(particle.requireSlot(24),stage)!=null,"Prepared raster dependency "+tag+" "+stage);
                    for(int selector:item.selectors())
                        check(selector<definition.routes().groups().size(),"Warlock attachment selects a real source route");
                }
            }
            var host=new Host(){
                public float scalar(int key){return definition.named().get(Integer.toHexString(key).toUpperCase(Locale.ROOT));}
                public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){
                    if(definition.timingOnly().contains(work.index()))return;
                    check(expected.contains(work.index())&&(work.kind()==4||work.kind()==30||definition.auxiliaryWorks().contains(work.index())),"Only selected Warlock world Works execute");
                    starts.merge(work.index(),1,Integer::sum);firstFrame.putIfAbsent(work.index(),frame);
                }
                public void end(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){
                    if(expected.contains(work.index()))ends.merge(work.index(),1,Integer::sum);
                }
            };
            var timeline=new NativeThermiteSourceTimeline(definition.plan(),27,host);timeline.start(0);
            long step=com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(1f/60);
            // The newly included gated optical/particle branch authors ten
            // seconds; the earlier three-second beam-only fixture was shorter.
            for(int i=1;i<=720;i++){host.frame=i;timeline.advance(step);}
            check(host.starts.keySet().equals(expected),"Every selected Warlock Work actually starts");
            check(host.ends.keySet().equals(expected),"Every selected Warlock Work reaches its source end: "+host.ends.keySet()+" expected "+expected);
            if(definition==phases.stormPalms){
                check(host.starts.values().stream().allMatch(n->n==1),"Palm child is a finite burst, not a super-long repeated effect");
            }else{
                check(host.starts.get(27)==1,"Fourth main layer's one-shot birth is not repeated with the other layers");
                for(int i=0;i<3;i++)check(host.starts.get(i)>1,"Main beam recurring Work follows its original repeat group");
            }
            timeline.stopAll();
        }
        check(particles.size()==24&&particles.containsAll(Set.of("80D82D41","80D82D43","80D82D46","80C3AF96","80C3AF9D","80C3AFA1","80C3AFF5")),
                "Seven initial assets and all seventeen remaining direct particles are prepared");
        check(phases.chaosMain.named().get("B0E7CFA3")==0&&phases.chaosMain.named().get("BF8A2A4B")==0,
                "Optional parent imports retain original graph initial values");
        var request=phases.surfaceRequests.get(phases.chaosMain.sequence()).get(25);
        check(!request.includeWater()&&request.route()==8,"Chaos near-surface request uses its own route and excludes water");
        var projectionTags=phases.surfaceProjections.values().stream().flatMap(p->p.materials().stream()).collect(java.util.stream.Collectors.toSet());
        check(phases.surfaceSettings.size()==10&&phases.surfaceProjections.keySet().equals(phases.surfaceSettings.keySet())
                &&projectionTags.size()==7&&assets.arcProjectionMaterials().equals(projectionTags),
                "All ten projection settings resolve their seven source materials");
        // Other projection owners include persistent crystals, aspects and Sunspots.
        var warlockSurfaces=Set.of(0x80D8EA53,0x80D8ECD7,0x80D8ECFD,0x80D8ED13,0x80D8ED33,0x80D8ED34);
        check(phases.surfaceSettings.keySet().containsAll(warlockSurfaces),"Missing Warlock projection owner");
        for(var child:phases.values.values().stream().filter(d->warlockSurfaces.contains(d.sequence())
                ||d.sequence()==0x80D8EA54||d.sequence()==0x80D8ED3C||d.sequence()==0x80D8E759).distinct().toList()){
            var host=new Host(){
                public float scalar(int key){throw new AssertionError("Unexpected child condition: "+Integer.toHexString(key));}
                public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State state,float elapsed){
                    check(Set.of(4,16,29,34).contains(work.kind()),"Only original surface child consumers execute");
                    starts.merge(work.index(),1,Integer::sum);
                    if(work.kind()==4)check(assets.arcGrenadeEmitters(child.sequence()).containsKey(work.index()),"Child emitter prepared before use");
                    if(work.kind()==16){
                        var edge=phases.creations.get((long)child.sequence()<<32|Integer.toUnsignedLong(work.index()));
                        check(edge!=null&&edge.child().sequence()==0x80D8E759&&!edge.related(),"Exact independent source child edge retained");
                        check(edge.selector()<child.routes().groups().size(),"Child selector refers to its actual parent route");
                    }
                    if(work.kind()==29){
                        check(child.spatial()!=null&&child.spatial().radius()==8,"Powder-snow recipient uses the original query radius");
                        state.remainingTicks=0; // Same completed spatial-consumer callback as Phase.start.
                    }
                }
            };
            var clock=new NativeThermiteSourceTimeline(child.plan(),31,host);clock.start(0);
            for(int i=0;i<720;i++)clock.advance(com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));
            check(!clock.active()&&host.starts.values().stream().allMatch(n->n==1),"Surface child reaches its source end once: "+Integer.toHexString(child.sequence())+" starts="+host.starts);
            System.out.println("Surface source schedule "+Integer.toHexString(child.sequence())+": "+host.starts);
        }
    }
    private static void checkThunderclap(NativeArcGrenadePhases.Definitions phases,NativeSolarSourceAssets assets)throws Exception {
        var release=phases.values.values().stream().filter(d->d.sequence()==0x80C393AD).findFirst().orElseThrow();
        var releasedEmitters=assets.arcGrenadeEmitters(release.sequence());
        var released=new Host(){
            public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State state,float elapsed){
                if(work.kind()==4){
                    check(releasedEmitters.containsKey(work.index()),"Actual released particle Work has a prepared emitter");
                    firstFrame.putIfAbsent(work.index(),frame);
                }
            }
        };
        check(release.actionActor()==15,"Paid release scene follows the root/aim of the matching released body action");
        var charging=phases.bodies.get(2708585279L).stream().filter(d->d.sequence()==0x80C39361).findFirst().orElseThrow();
        var response=phases.chargeResponse;
        for(int ticks=0;ticks<=com.atlanticpho.destiny2mod.ability.ArcExpansionRules.THUNDER_CHARGE;ticks++){
            int lastWriterFrame=Math.max(0,3*ticks-1);
            check(response.atRelease(ticks)==response.values()[lastWriterFrame],
                    "Thunderclap release body and sound inherit the last completed charge sample");
        }
        var held=new Host(){
            final ChargeWriter writer=new ChargeWriter(response);
            public float scalar(int key){return writer.read(key,frame,charging.named());}
            public void start(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State state,float elapsed){
                writer.start(w.index(),frame);
                firstFrame.putIfAbsent(w.index(),frame);
            }
        };
        var chargeTimeline=new NativeThermiteSourceTimeline(charging.plan(),19,held);
        chargeTimeline.start(0);
        for(int i=0;i<120;i++){held.frame++;chargeTimeline.advance(response.sourceFrameTicks());}
        check(held.writer.frameOfFirstWrite==1,"Original W31 write on first charged source update: "+held.writer.frameOfFirstWrite);
        check(held.firstFrame.keySet().containsAll(Set.of(8,11,12,13,14,15,16,17,18,22,23,24)),
                "Original charge high-strength, body and active-time branches dispatched: "+held.firstFrame);
        check(held.firstFrame.get(22)>0&&held.firstFrame.get(8)>held.firstFrame.get(22)
                &&response.sample(12L*3*response.sourceFrameTicks())>0&&held.scalar(0x68B203A3)>.9,
                "Partial and fully charged release inherit the response that drove the body Works");
        var thunderTimeline=new NativeThermiteSourceTimeline(release.plan(),23,released);
        thunderTimeline.start(0);
        for(int i=0;i<30;i++){released.frame++;thunderTimeline.advance(com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));}
        check(released.firstFrame.keySet().equals(Set.of(7,8,9,10,11,16,17,18,19,20,21,22,23)),
                "All thirteen original release particle Works actually dispatched: "+released.firstFrame);
        check(charging.auxiliaryWorks().equals(Set.of(9,10,19,20,21,25))
                &&held.firstFrame.keySet().containsAll(charging.auxiliaryWorks())
                &&held.firstFrame.containsKey(28)&&held.firstFrame.containsKey(30)
                &&held.firstFrame.get(30)>held.firstFrame.get(28)&&held.firstFrame.get(8)>=held.firstFrame.get(30),
                "Actual charge lights, flare, screen and both source sounds follow the original branches: "+held.firstFrame);
        // Nine 60 Hz steps consume W6's delay. The next two start and retire W6 before its sibling starts.
        check(Set.of(7,8,9,10,11).stream().allMatch(w->released.firstFrame.get(w)==11),"Original serial delay and completion order: "+released.firstFrame);
        System.out.println("Thunderclap native 60 Hz first dispatch: charge="+new TreeMap<>(held.firstFrame)
                +", release="+new TreeMap<>(released.firstFrame));
    }
    private static void checkSeismicBankProjection(NativeArcGrenadePhases.Definitions phases){
        int contact=0x80A5B4AD,bankTag=0x80C3A319;
        var work=phases.actorFeedback.get((long)contact<<32);
        var sources=phases.feedbackSources.get(contact);
        var feedback=(NativeFistsFeedbackSourceDefinitions.RequestRows)sources.require(work.feedback(),"808031DE");
        check(work.feedback()==0x80C3A590&&feedback.rows().getFirst().bank()==0x80C3A319,"Seismic contact W0 owns the tested 31D8");
        var banks=((NativeFistsFeedbackSourceDefinitions.Banks)sources.require(bankTag,"808031D8")).banks();
        float[] direction={.5f,-.25f,.75f};
        for(int bank=0;bank<banks.length;bank++){
            var row=banks[bank];
            int mode=row.mode();
            check(mode==(bank==0?2:1),"Actual Seismic translation/rotation selectors");
            for(int channel=0;channel<3;channel++){
                var curve=row.offsets()[channel];
                for(var offset:curve)check(Float.isFinite(sources.sample(bankTag,offset,.25f,.5f)[0]),"Real 31D8 channel input");
                float signedSample=-.25f*(channel+1);
                float projected=com.atlanticpho.destiny2mod.ability.NativeSolarWork29FeedbackClock.projectBankChannel(mode,bank,channel,signedSample,direction,null);
                check(Float.floatToRawIntBits(projected)==Float.floatToRawIntBits(bank==0?signedSample*direction[channel]:signedSample),
                        "31D8 translation projects while the mode-one rotation retains its signed value");
            }
        }
    }
    public static void main(String[] args)throws Exception {
        Path input=Path.of(args[0]);
        if(Files.isRegularFile(input)){
            try(var jar=java.nio.file.FileSystems.newFileSystem(input)){
                checkPreparedAssets(jar.getPath("/assets"));
            }
        }else checkPreparedAssets(input);
    }
    private static void checkPreparedAssets(Path root)throws Exception{
        ResourceProvider provider=id->{Path p=root.resolve(id.getNamespace()).resolve(id.getPath());return Files.isRegularFile(p)?Optional.of(new Resource(null,()->Files.newInputStream(p)){@Override public String sourcePackId(){return "offline-test";}}):Optional.empty();};
        Path mod=root.resolve("destiny2mod");
        var catalogue=com.google.gson.JsonParser.parseString(Files.readString(mod.resolve("guardian_grenade_projectiles.json"))).getAsJsonObject();
        var decode=NativeSkillMeshAssets.class.getDeclaredMethod("mesh",com.google.gson.stream.JsonReader.class);
        decode.setAccessible(true);
        var geometry=new HashMap<String,NativeSkillMeshAssets.Mesh>();
        var bound=new HashMap<Long,String>();var children=new HashMap<Long,String>();
        for(var value:catalogue.getAsJsonArray("bindings")){
            var row=value.getAsJsonObject();
            String id=row.get("mesh").getAsString();
            var byRole=row.get("derived").getAsBoolean()?children:bound;
            check(byRole.put(row.get("inventory_hash").getAsLong(),id)==null,"Unique grenade and transport role");
            if(!geometry.containsKey(id)){
                var file=mod.resolve(id.substring("destiny2mod:".length()));
                NativeSkillMeshAssets.Mesh decoded;
                try(var input=new com.google.gson.stream.JsonReader(Files.newBufferedReader(file))){
                    decoded=(NativeSkillMeshAssets.Mesh)decode.invoke(null,input);
                }
                geometry.put(id,decoded);
                check(decoded.batches().stream().allMatch(batch->batch.vertices().length>0&&batch.vertices().length%24==0),"Complete triangle batches");
            }
            String texturePath=row.get("texture").getAsString().substring("destiny2mod:".length());
            java.awt.image.BufferedImage albedo;
            try(var stream=Files.newInputStream(mod.resolve(texturePath))){albedo=javax.imageio.ImageIO.read(stream);}
            check(albedo!=null,"Readable original albedo");
            java.awt.image.BufferedImage normal;
            try(var stream=Files.newInputStream(mod.resolve(texturePath.replace(".png","_n.png")))){normal=javax.imageio.ImageIO.read(stream);}
            check(normal!=null&&normal.getWidth()==albedo.getWidth()&&normal.getHeight()==albedo.getHeight(),"Matching Iris normal companion");
        }
        check(bound.size()==11&&geometry.size()==6&&new HashSet<>(bound.values()).size()==5&&bound.get(1713935764L).equals(bound.get(1582574009L)),"Eleven projectile identities share five source bodies");
        check(children.size()==2&&Objects.equals(children.get(146194908L),children.get(1514173218L))&&!Objects.equals(children.get(146194908L),bound.get(146194908L))&&children.get(146194908L).endsWith("/80c3671c.json"),"Split uses the original child mesh");
        var assets=NativeSolarSourceAssets.read(provider);NativeArcPulseScene.install(assets);
        var actorTable=NativeArcGrenadeParticles.actorRegistry(1,400,26);
        var actor=actorTable.require(1);
        check(actor.parent3C()==-1&&actor.originalEntity2C()==26,"Grenade light root has no virtual parent and resolves the actual entity");
        actor.storeOriginalEntity2C(27);
        check(actorTable.require(1).originalEntity2C()==27&&actor.parent3C()==-1,"A remote recipient uses its own entity without acquiring a virtual parent");
        var phases=NativeArcGrenadePhases.prepare(provider);
        var flares=NativeGrenadeAuxiliary.flareDefinitions(assets);
        for(var expected:Map.of(0x80C33501,2,0x80C33551,2,0x80C30FC1,2,0x80C30FF5,3).entrySet()){
            var source=flares.get(expected.getKey());
            check(source!=null&&source.elements().size()==expected.getValue(),"Every nonempty minor flare provides its original render elements");
        }
        check(!flares.containsKey(0x80A5BB89),"The empty Hunter jump flare needs no GPU material");
        checkSeismicBankProjection(phases);
        assets.prepareArcGrenadeEmitters();
        checkGatheringFlight(phases,assets,provider);
        checkGatheringGroundMaterials(assets,mod);
        checkGatheringObservationClock(phases);
        checkWarlockLayers(phases,assets);
        for(var definition:phases.values.values()){
            int tag=definition.sequence();
            boolean terminal=tag==0x80C36176||tag==0x80C3AF8E;
            if(!terminal&&tag!=0x80C36154&&tag!=0x80C3AF8C)continue;
            Set<Integer> expected=terminal?Set.of(24,25,26,27,28):tag==0x80C36154?
                    Set.of(12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27,28,29,30,31,32,33,34,35,36,37,38,39,40,41,42):
                    Set.of(8,11,13,14,31,32,33,34,37,38);
            if(!terminal){
                var bodyMaterial=assets.arcBodyMaterial(tag,tag==0x80C36154?12:8);
                check(bodyMaterial.resource()==0x80A5B485&&bodyMaterial.posedMaterials().equals(Map.of(7,"80A5B480")),
                        "The paid body Work selects the original player-compatible emissive material");
                check(bodyMaterial.requiredKeys().containsAll(List.of("5033FF29","4CB26149")),
                        "The energy adapter and the independent parent input both reach the shader");
            }
            var host=new Host(){
                public float scalar(int key){
                    if(tag==0x80C36154&&key==0xDA025F51)return 0; // sustained, with no discharge
                    check(key==0x8B399753,"Ordinary sustained and terminal bodies read their source phase");
                    return 2;
                }
                public void start(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State c,float elapsed){
                    if(definition.timingOnly().contains(w.index()))return;
                    check(expected.contains(w.index()),"No unrelated shared feedback in the world projection");
                    starts.merge(w.index(),1,Integer::sum);
                    if(w.kind()==4){var row=assets.arcGrenadeEmitters(tag).get(w.index());check(row!=null,"Body/end Work has its actual emitter");}
                }
            };
            var timeline=new NativeThermiteSourceTimeline(definition.plan(),13,host);timeline.start(0);
            for(int i=0;i<180;i++)timeline.advance(com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));
            check(host.starts.keySet().equals(expected),"Every body/end Work starts, including the previously omitted fourth body layer");
            if(terminal)check(!timeline.active()&&host.starts.values().stream().allMatch(n->n==1),"Terminal world Works complete once and do not loop");
            else check(definition.named().get("AA44923D")==0,"Parent export miss retains the original zero input, not substituted full intensity");
        }
        var audioFile=mod.resolve("native_skills/arc/grenades/phase_audio.json");
        var audioData=com.google.gson.JsonParser.parseString(Files.readString(audioFile)).getAsJsonObject();
        var sounds=NativeSolarGrenadeAudio.prepare(NativeSolarGrenadeAudio.ARC_PROFILE,audioData);
        var grenadeFile=mod.resolve("native_skills/arc/grenades/phase_sequences.json");
        var grenadeRows=com.google.gson.JsonParser.parseString(Files.readString(grenadeFile)).getAsJsonObject().getAsJsonArray("rows");
        var grenadeInventories=new HashSet<Long>();
        for(var row:grenadeRows)grenadeInventories.add(row.getAsJsonObject().get("inventory").getAsLong());
        var grenadePhases=phases.values.entrySet().stream().filter(e->grenadeInventories.contains(e.getKey().inventory())).map(Map.Entry::getValue).toList();
        check(grenadePhases.size()==42&&sounds.size()==audioData.getAsJsonArray("works").size()&&grenadeRows.asList().stream().flatMap(e->e.getAsJsonObject().getAsJsonArray("creation_works").asList().stream()).map(e->e.getAsJsonObject()).filter(e->phases.creations.containsKey(Long.parseUnsignedLong(e.get("seq").getAsString(),16)<<32|e.get("work").getAsInt())).count()==7&&phases.surfaceRequests.get(0x80C36C9E).keySet().equals(Set.of(4,5)),"Seven primary flights, two impacts and a separate tracked child");
        int modelParts=0,modelBindings=0;
        for(var def:grenadePhases)if(def.rigidModel()!=null){
            modelBindings++;
            var model=assets.model(def.rigidModel());
            if(def.sequence()==0x80C3D9E8){
                var overlay=def.rigidOverlay();
                check(overlay!=null&&overlay.work()==6&&overlay.strength()==1f
                        &&overlay.stages().equals(Map.of(7,"80C3722D")),"Lightning flight Work6 adds its original stage 7 material");
                check(def.rigidMaterials().contains(overlay.stages().get(7)),"Flight overlay is prepared with the projectile");
                NativeSolarMcMeshRenderer.sourceRoute(assets,overlay.stages().get(7),7,false);
            }
            for(var mesh:model.getAsJsonArray("meshes"))for(var item:mesh.getAsJsonObject().getAsJsonArray("parts")){
                var part=item.getAsJsonObject();
                if(part.get("render_stage").getAsInt()!=7||!part.get("lod").getAsString().endsWith("0"))continue;
                var mat=part.get("material").getAsString();check(def.rigidMaterials().contains(mat),"Unregistered transparent part");
                NativeSolarMcMeshRenderer.sourceRoute(assets,mat,7,false);
                for(var input:assets.stage(mat,"Pixel").tfx().getAsJsonArray("inputs")){
                    var row=input.getAsJsonObject();
                    if(row.get("kind").getAsString().equals("object_channel"))
                        check(def.named().containsKey(row.get("key").getAsString()),"Rigid Pixel input needs an original owner");
                }
                modelParts++;
            }
        }
        check(modelBindings==6&&modelParts==7,"Six projectile bindings submit their seven authored LOD0 transparent parts");
        var surfaceAudio=com.google.gson.JsonParser.parseString(Files.readString(mod.resolve("native_skills/arc/grenades/surface-sounds.json"))).getAsJsonObject();
        check(surfaceAudio.getAsJsonArray("media").size()==18,"Original surface bank media");
        var minorVoices=new HashMap<>(sounds);
        var banks=new ArrayList<>(List.of(audioData,surfaceAudio));
        List<Path> profiles;
        try(var files=Files.walk(mod.resolve("native_skills/arc/small_abilities"))){
            profiles=files.filter(Files::isRegularFile).filter(f->f.getFileName().toString().contains("audio")
                    &&f.getFileName().toString().endsWith(".json")).sorted().toList();
        }
        for(var profile:profiles){
            var resource=mod.relativize(profile).toString().replace('\\','/');
            var bytes=Files.readAllBytes(profile);
            var bank=com.google.gson.JsonParser.parseString(new String(bytes,java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            var works=NativeSolarGrenadeAudio.prepare(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("destiny2mod",resource),bank);
            if(works==null)continue; // Reload routes cast-action audio to a separate consumer.
            for(var entry:works.entrySet())check(minorVoices.putIfAbsent(entry.getKey(),entry.getValue())==null,"Unique prepared original sound Work");
            banks.add(bank);
        }
        for(var bank:banks)for(var media:bank.getAsJsonArray("media")){
            var m=media.getAsJsonObject();
            var clip=PreparedAudioClip.prepare(provider,net.minecraft.resources.ResourceLocation.parse(m.get("resource").getAsString()));
            var reader=new PreparedAudioClip.Reader();
            boolean audible=false;
            for(int i=0;i<clip.channels*clip.frames();i++)if(reader.sample(clip,i)!=0){audible=true;break;}
            check(audible&&clip.channels==m.get("channels").getAsInt(),"Decoded source PCM has signal and correct channels");
        }
        for(var sound:sounds.values())for(var param:sound.definition().parameters())
            check(Set.of(0xE729F6E8,0xDC44E70B,0x3414B3E4,0xFF04497C).contains(sound.boundKeys()[param.originalBoundInput()]),"Work6 parameter has a host producer");
        checkThunderclap(phases,assets);
        var blink=phases.values.values().stream().filter(d->d.sequence()==0x80C39C43).findFirst().orElseThrow();
        check(blink.guardianBody()&&phases.bodies.get(95544329L).stream().noneMatch(d->d.sequence()==blink.sequence()),"Blink displacement retains the actual owner");
        var blinkEmitters=assets.arcGrenadeEmitters(blink.sequence());
        check(blinkEmitters.keySet().equals(Set.of(2,5,7,8,9,11,12))&&blink.auxiliaryWorks().equals(Set.of(4,6,10)),"Blink displacement has seven source emitters, two lights and a flare");
        var blinkFeedback=phases.feedbackSources.get(blink.sequence());
        check(blinkFeedback.require(0x80A5B5C8,"808031DE")!=null&&blinkFeedback.programs().size()==24
            &&blinkFeedback.sample(0x80A5B5C8,40,.5f,0)[0]==.5f,"Blink actual camera and controller source curves");
        check(assets.arcRecipientMaterial(blink.sequence(),3).includeAttachments()
            &&!assets.arcRecipientMaterial(blink.sequence(),14).includeAttachments(),"Blink initial body Work requests attachments; the later Work only requests the actor");
        var blinkVoice=minorVoices.get(Integer.toUnsignedLong(blink.sequence())<<32);
        check(blinkVoice.definition().soundTag()==0x80D4B30A&&blinkVoice.inventories().equals(Set.of(95544329L)),"Displacement Work0 owns the original randomized voice");
        var blinkHost=new Host(){
            public void start(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State state,float elapsed){
                firstFrame.put(w.index(),frame);
            }
        };
        var blinkTimeline=new NativeThermiteSourceTimeline(blink.plan(),53,blinkHost);
        blinkTimeline.start(0);
        for(int i=0;i<130;i++){blinkHost.frame++;blinkTimeline.advance(com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));}
        blinkTimeline.stopAll();
        check(blinkHost.firstFrame.keySet().equals(Set.of(0,1,2,3,4,5,6,7,8,9,10,11,12,14))&&blinkHost.firstFrame.get(1)==0&&blinkHost.firstFrame.get(14)>blinkHost.firstFrame.get(3)&&blinkHost.firstFrame.get(0)==0&&blinkHost.firstFrame.get(2)>0&&blinkHost.firstFrame.keySet().containsAll(blinkEmitters.keySet())
            &&blinkHost.firstFrame.keySet().containsAll(blink.auxiliaryWorks()),"Blink contact dispatch runs source event order "+blinkHost.firstFrame);
        var contactTags=new HashSet<Integer>();
        var rawPhases=com.google.gson.JsonParser.parseString(Files.readString(mod.resolve("native_skills/arc/grenades/phase_sequences.json"))).getAsJsonObject();
        for(var row:rawPhases.getAsJsonArray("rows")){
            var item=row.getAsJsonObject();if(item.get("phase").getAsString().equals("contact"))
                contactTags.add(Integer.parseUnsignedInt(item.getAsJsonObject("sequence").get("sequence").getAsString(),16));
        }
        int ballPlans=0;
        for(var def:phases.values.values()){
            int seq=def.sequence();
            if(seq!=0x80C3B073&&seq!=0x80C3B07C&&seq!=0x80D83031)continue;
            ballPlans++;
            var declared=assets.arcGrenadeEmitters(seq);
            var calls=new LinkedHashMap<Integer,Integer>();
            var observer=new Host(){
                public float scalar(int key){return def.named().get(String.format(Locale.ROOT,"%08X",key));}
                public void start(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State state,float elapsed){
                    calls.putIfAbsent(w.index(),frame);
                    if(w.kind()==4)check(declared.containsKey(w.index()),"Dispatched Work4 has a prepared emitter");
                    if(w.kind()==16)check(phases.creations.containsKey(((long)seq<<32)|w.index()),"Original child binding exists");
                }
            };
            var source=new NativeThermiteSourceTimeline(def.plan(),23,observer);
            source.start(0);
            for(int i=0;i<120;i++){observer.frame++;source.advance(com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));}
            source.stopAll();
            if(calls.containsKey(2)&&seq==0x80C3B07C)check(calls.get(3)>calls.get(2),"First discharge preserves delayed child");
            else if(calls.containsKey(6)&&seq==0x80C3B07C)check(calls.get(7)>calls.get(6),"Repeat discharge preserves delayed child");
            else check(calls.keySet().containsAll(declared.keySet())&&calls.keySet().containsAll(def.auxiliaryWorks()),"Ball "+Integer.toHexString(seq)+" dispatched "+calls+" expected emitters "+declared.keySet()+" auxiliary "+def.auxiliaryWorks());
        }
        var disorientVictims=phases.values.entrySet().stream().filter(e->e.getKey().inventory()==2716335210L)
                .map(Map.Entry::getValue).toList();
        var disorientFlash=disorientVictims.stream().map(NativeArcGrenadePhases.Definition::flash).filter(Objects::nonNull).findFirst().orElseThrow();
        check(disorientVictims.stream().map(NativeArcGrenadePhases.Definition::sequence).collect(java.util.stream.Collectors.toSet())
                .containsAll(Set.of(0x80A5B63E,0x80A5B634,0x80A5BA87,0x80A5BA8C)),"Disorient Work29 resolves both actual target wrappers");
        check(disorientFlash.radius()==9&&disorientFlash.parentValue()==1.5f&&disorientFlash.angle()==null,"Disorient has its own sphere and creation input");
        check(disorientFlash.strength(0,1)==disorientFlash.strength(0,-1)
                &&disorientFlash.strength(0,1)>disorientFlash.strength(9,1),"Unbound angle leaves original distance response intact");
        var ballistic=phases.values.values().stream().filter(d->d.sequence()==0x80C32DF7).findFirst().orElseThrow();
        var impactTree=phases.surfaceRequests.get(ballistic.sequence()).get(4);
        var expectedWrappers=new HashSet<Integer>();
        var expectedSounds=new HashSet<Integer>();
        for(var list:impactTree.tree().getAsJsonArray("rows"))
            for(var row:list.getAsJsonObject().getAsJsonArray("surface_rows"))
                for(var item:row.getAsJsonObject().getAsJsonArray("effectrefs")){
                    var link=item.getAsJsonObject().getAsJsonObject("resolved");
                    (link.get("schema").getAsString().equals("80809AD8")?expectedWrappers:expectedSounds)
                            .add(Integer.parseUnsignedInt(link.get("target").getAsString(),16));
                }
        var groundChildren=new HashMap<Integer,NativeArcGrenadePhases.Definition>();
        for(var e:phases.values.entrySet())if(e.getKey().inventory()==2708585276L&&expectedWrappers.contains(e.getKey().wrapper()))groundChildren.put(e.getKey().wrapper(),e.getValue());
        check(expectedWrappers.size()==14&&groundChildren.keySet().equals(expectedWrappers)&&expectedSounds.equals(Set.of(0x80D4AF74)),
                "All fourteen original Ballistic material actors and their sound resolve under the paid inventory");
        var snow=groundChildren.get(0x80D8DF22).spatial();
        check(snow!=null&&snow.work()==0&&snow.selector()==0&&snow.radius()==15&&snow.wrapper()==0x80D8A06A
                &&phases.values.entrySet().stream().anyMatch(e->e.getKey().inventory()==2708585276L&&e.getKey().wrapper()==snow.wrapper()&&e.getValue().sequence()==0x80D8E6AB),
                "Snow Work29 owns a fifteen-unit query and resolves its actual selected recipient child under the slam");
        var core=groundChildren.get(0x80D906D3);
        var coreParticles=assets.arcGrenadeEmitters(core.sequence());
        check(core.sequence()==0x80D91D55&&coreParticles.size()==17&&core.auxiliaryWorks().equals(Set.of(6,13,14)),
                "Primary Ballistic child resolves seventeen emitters, its light and both screen Works");
        var coreHost=new Host(){
            public void start(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State c,float age){
                check((w.kind()==4&&coreParticles.containsKey(w.index()))||core.auxiliaryWorks().contains(w.index()),
                        "Each Ballistic source Work starts a prepared presentation consumer");
                starts.merge(w.index(),1,Integer::sum);
            }
        };
        var sourceCast=new NativeThermiteSourceTimeline(core.plan(),17,coreHost);
        sourceCast.start(0);
        for(int i=0;i<180;i++)sourceCast.advance(com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));
        check(coreHost.starts.size()==20,"All twenty original primary child Works execute");
        sourceCast.stopAll();
        var impactQueries=new ArrayList<NativeThundercrashEffects.Contact>();
        for(int work=0;work<3;work++)impactQueries.add(phases.contactFeedback.get((long)ballistic.sequence()<<32|work));
        check(impactQueries.stream().allMatch(v->v.feedback()==0x80C3A8D9&&v.shape()==3&&v.length()==4&&v.split()==.5f&&v.feedbackScale()==3&&v.feedbackCurves().size()==10)
                        &&impactQueries.get(0).radius()==7&&impactQueries.get(1).radius()==7&&impactQueries.get(2).radius()==4.5f,
                "All three Ballistic queries retain their own original camera attenuation cylinder and caller curves");
        var impactData=com.google.gson.JsonParser.parseString(Files.readString(mod.resolve("native_skills/arc/small_abilities/movement/phase_sequences.json"))).getAsJsonObject();
        for(var entry:impactData.getAsJsonArray("rows"))if(entry.getAsJsonObject().has("contact_feedback")){
            var childrenPerQuery=entry.getAsJsonObject().getAsJsonArray("contact_feedback").asList().stream().map(v->v.getAsJsonObject().get("source_child_rows").getAsInt()).toList();
            check(childrenPerQuery.equals(List.of(3,2,0)),"W2 posts feedback independently of W0 and W1 target children");
        }
        var slamRecipients=phases.values.entrySet().stream()
                .filter(e->e.getKey().inventory()==2708585276L)
                .map(Map.Entry::getValue)
                .filter(d->d.sequence()==0x80A5B634||d.sequence()==0x80A5B63E)
                .toList();
        check(slamRecipients.size()==2,"Ballistic Work29 resolves both sequences of 80C3A390");
        for(var def:slamRecipients){
            check(sounds.get((long)def.sequence()<<32).inventories().contains(2708585276L),"Ballistic victim owns source Work0 audio");
            if(def.sequence()==0x80A5B63E)check(def.lifetimeTicks()==841500&&def.auxiliaryWorks().contains(2),"Ballistic victim body and screen retain the original 1.25 second owner");
        }
        for(int mask=0;mask<4;mask++){
            final int status=mask;
            var host=new Host(){
                public float scalar(int key){
                    return switch(key){
                        case 0x76AFAEF2 -> status&1;
                        case 0xAC03928D -> (status>>1)&1;
                        default -> throw new AssertionError("Unexpected Ballistic impact input "+Integer.toHexString(key));
                    };
                }
                public void start(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State c,float elapsed){
                    check(w.index()==5&&w.kind()==23&&ballistic.auxiliaryWorks().contains(5)||w.index()==4&&w.kind()==30&&phases.surfaceRequests.get(ballistic.sequence()).containsKey(4)||w.index()<3&&w.kind()==29&&impactQueries.get(w.index())!=null||w.index()==6&&w.kind()==13&&phases.actorFeedback.containsKey((long)ballistic.sequence()<<32|6),"Impact starts its contact feedback, screen and material query");
                    starts.merge(w.index(),1,Integer::sum);
                }
            };
            var impact=new NativeThermiteSourceTimeline(ballistic.plan(),17,host);
            impact.start(0);
            for(int i=0;i<16;i++)impact.advance(com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));
            check(host.starts.keySet().equals(status==0?Set.of(0,1,2,4,5,6):Set.of()),"All six impact Works honour suppression and tether independently");
            if(status==0)check(Math.abs(host.durations.get(5)-.15f)<1e-6&&host.ends.containsKey(5),"Original 150 ms impact screen ends");
            impact.stopAll();
        }
        var beamPlan=phases.values.values().stream().filter(d->d.sequence()==0x80C33B62).findFirst().orElseThrow();
        check(phases.chainBeam.unitsPerSecond()==30&&phases.chainBeam.markers().length==2,"Original dual beam source and launch speed");
        var left=phases.chainBeam.marker(0,9);
        var right=phases.chainBeam.marker(1,9);
        check(left.distanceToSqr(right)>.01&&left.distanceToSqr(phases.chainBeam.marker(0,0))>.01,"Distinct animated caster markers");
        check(beamPlan.routes().routes().stream().map(NativeSolarRoutes.Route::kind).toList().equals(List.of(15,14,0)),
                "Projectile, marker and actor routes retain their original selectors");
        for(var axis:List.of(new net.minecraft.world.phys.Vec3(1,2,3),new net.minecraft.world.phys.Vec3(-4,-2,1),
                new net.minecraft.world.phys.Vec3(0,0,1),new net.minecraft.world.phys.Vec3(0,0,-1))){
            var q=new org.joml.Quaternionf();
            NativeChainLightningBeam.orientMarker(q,axis);
            var opposite=new org.joml.Quaternionf(q.y,-q.x,q.w,-q.z);
            var expected=new org.joml.Vector3f((float)axis.x,(float)axis.y,(float)axis.z).normalize();
            check(q.transformUnitPositiveX(new org.joml.Vector3f()).distance(expected)<1e-5,"Start faces projectile");
            check(opposite.transformUnitPositiveX(new org.joml.Vector3f()).add(expected).length()<1e-5,"End faces marker");
            check(q.transformUnitPositiveZ(new org.joml.Vector3f()).distance(opposite.transformUnitPositiveZ(new org.joml.Vector3f()))<1e-5,
                    "Endpoint frames share up");
        }
        var ray=new NativeFistsSurfaceResponse.Definition(0x80C32DF7,4,0,0x80C37EAF,1,2,
                new net.minecraft.world.phys.Vec3(1.35f,0,0),-1,2,new com.google.gson.JsonObject(),true);
        var quarter=(float)Math.sqrt(.5);
        var frame=new NativeSolarWork33.Pose(new float[]{0,0,quarter,quarter},new float[]{2,3,4,2});
        var rayStart=ray.start(frame,new float[]{0,1,0,0});
        check(Math.abs(rayStart[0]-2)<1e-5&&Math.abs(rayStart[1]-4.7)<1e-5&&rayStart[2]==4,
                "Ballistic surface ray scales and rotates its original 1.35 offset before applying axial start");
        check(frame.positionScale()[1]==3,"Surface query preserves the source attachment");
        var beamHost=new Host();
        var beamClock=new NativeThermiteSourceTimeline(beamPlan.plan(),3,beamHost);
        beamClock.start(0);
        check(beamHost.starts.isEmpty(),"Beam creation observes the original 20 ms delay");
        for(int i=0;i<3;i++)beamClock.advance(com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));
        check(beamHost.starts.keySet().equals(Set.of(0,1,2)), "All three beam works start after the source delay: "+beamHost.starts);
        // One world observation crosses the entire flight on a slow frame.
        for(float seconds:new float[]{.01f,.036f,.12f}){
            long end=com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(seconds);
            var slowHost=new Host();
            var slowTimeline=new NativeThermiteSourceTimeline(beamPlan.plan(),3,slowHost);
            slowTimeline.start(0);
            long previous=0;
            while(previous<end){
                long next=NativeChainLightningBeam.nextSourceSample(previous,end,end);
                check(next>previous&&next<=end,"Flight source clock must reach contact without overrunning it");
                slowTimeline.advance(next-previous);previous=next;
            }
            slowTimeline.stopAll();
            check(slowHost.starts.keySet().equals(seconds<.02f?Set.of():Set.of(0,1,2)),
                    "Sub-frame contact preserves the delayed source Works: "+seconds+" "+slowHost.starts);
        }
        for(var entry:assets.arcGrenadeEmitters(0x80C33B62).values()){
            for(var element:entry.particles()){
                var particle=assets.particle(element.particleTag());
                var cpu=assets.cpu(particle.requireSlot(0));
                check(NativeBladeBarrageFlightInputs.requiredCpuChannels(cpu).isEmpty(),"Check beam CPU input producers");
            }
        }
        beamClock.stopAll();
        int chainPlans=0;
        for(var def:phases.values.values()){
            if(def.recipientTimer()==null)continue;
            chainPlans++;
            for(var emitter:assets.arcGrenadeEmitters(def.sequence()).values()){
                for(var element:emitter.particles()){
                    var part=assets.particle(element.particleTag());
                    var cpu=assets.cpu(part.requireSlot(0));
                    for(int input:NativeBladeBarrageFlightInputs.requiredCpuChannels(cpu))
                        check(input==def.recipientTimerChannel()||def.named().containsKey(String.format(Locale.ROOT,"%08X",input)),
                                "Missing Chain hit particle input "+Integer.toHexString(input));
                }
            }
            for(boolean player:new boolean[]{false,true}){
                float seconds=def.recipientTimer().duration(key->{
                    float value=key.equals("E0862153")?(player?1:0):def.named().get(key);
                    return new float[]{value,value,value,value};
                });
                check(seconds>0&&Float.isFinite(seconds),"Actual per-recipient allocation timer");
                if(def.sequence()!=0x80C311F6)check(seconds==1.25f,"Secondary actor owns its 1.25-second lifetime");
                var sample=new Host(){
                    public float scalar(int key){return key==0x8A4DE2D7&&player?1f:0f;}
                    public void start(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State state,float elapsed){
                        firstFrame.putIfAbsent(w.index(),frame);
                        if(w.kind()==6)check(minorVoices.get(Integer.toUnsignedLong(def.sequence())<<32|w.index()).inventories().contains(1232050831L),"Hit Work starts its own original voice");
                        if(w.kind()==4)check(assets.arcGrenadeEmitters(def.sequence()).containsKey(w.index()),"Actual Chain hit emitter");
                    }
                };
                var timeline=new NativeThermiteSourceTimeline(def.plan(),17,sample);
                timeline.start(0);
                for(int i=0;i<Math.ceil(seconds*60);i++){
                    sample.frame++;timeline.advance(com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));
                }
                timeline.stopAll();
                if(def.sequence()==0x80C311F6){
                    check(def.recipientTimerChannel()==0x64BACEFA&&def.recipientImports().get("34C75A55").equals(List.of("34C75A55","40959FD1")),"Primary recipient timer and retained/imported parent storage");
                    check(sample.firstFrame.keySet().equals(Set.of(14,15,16,17,18,19,20,21)),"Primary starts its voice, recipient material, four emitters, light and screen");
                }
                if(def.sequence()==0x80A5B63E)check(sample.firstFrame.keySet().equals(Set.of(0,1,2)),"Secondary target starts its chest sound, body surface and screen");
                if(def.sequence()==0x80A5B634)check(sample.firstFrame.containsKey(0)==player,"Only the targeted local listener receives this second voice");
            }
        }
        check(chainPlans==3,"Three selected Chain impact schedules");
        var disorient=phases.values.values().stream().filter(d->d.sequence()==0x80C35601).findFirst().orElseThrow();
        var hits=new Host(){
            public void start(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State state,float elapsed){
                check(w.kind()==4&&assets.arcGrenadeEmitters(disorient.sequence()).containsKey(w.index()),"Disorient hit draws an original prepared emitter");
                firstFrame.putIfAbsent(w.index(),frame);
            }
        };
        var impact=new NativeThermiteSourceTimeline(disorient.plan(),19,hits);
        impact.start(0);
        for(int i=0;i<10;i++){hits.frame++;impact.advance(com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));}
        check(hits.firstFrame.keySet().equals(Set.of(2,3,4))&&hits.firstFrame.get(2).equals(hits.firstFrame.get(3))
                &&hits.firstFrame.get(4)>hits.firstFrame.get(2),"Charged disorient hit has two immediate emitters and one delayed emitter");
        check(ballPlans==5,"Flight, contact, first discharge, later discharge and delayed child schedules");
        var dodgeParent=phases.creations.get((long)0x80C32287<<32|4);
        var rollParent=phases.creations.get((long)0x80C3227B<<32|4);
        check(dodgeParent.related()&&rollParent.related()&&dodgeParent.child()==rollParent.child()
                &&dodgeParent.selector()<0&&rollParent.selector()<0,"Both dodges create a related actor directly on the selected player");
        var dodgeChild=dodgeParent.child();
        var childEmitters=assets.arcGrenadeEmitters(dodgeChild.sequence());
        check(dodgeChild.sequence()==0x80D8FC9A&&childEmitters.keySet().equals(Set.of(0,2,3,4,6,7))
                &&dodgeChild.auxiliaryWorks().equals(Set.of(1,5)),"Shared Dodge child owns six particles, a light and an optical request");
        var childProbe=new Host(){
            public void start(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State state,float elapsed){
                firstFrame.putIfAbsent(w.index(),frame);
            }
        };
        var childClock=new NativeThermiteSourceTimeline(dodgeChild.plan(),23,childProbe);
        childClock.start(0);
        for(int sampleFrame=1;sampleFrame<=125;sampleFrame++){
            childProbe.frame=sampleFrame;
            childClock.advance(com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));
        }
        check(childProbe.firstFrame.keySet().equals(Set.of(0,1,2,3,4,5,6,7))&&!childClock.active(),"Dodge child dispatches eight visual Works and completes its internal two-second Work0 timer "+childProbe.firstFrame);
        childClock.stopAll();
        var bodyDefinitions=new HashSet<NativeArcGrenadePhases.Definition>();
        // This observer drives the minor-ability charge and motion channels.
        // Other bodies include paid supers and persistent owners with separate inputs.
        var minorBodyIds=new HashSet<Integer>();
        try(var files=Files.walk(mod.resolve("native_skills/arc/small_abilities"))){
            for(var file:files.filter(p->p.getFileName().toString().equals("phase_sequences.json")).toList()){
                var rows=com.google.gson.JsonParser.parseString(Files.readString(file)).getAsJsonObject().getAsJsonArray("rows");
                for(var item:rows){
                    var row=item.getAsJsonObject();
                    if(row.get("phase").getAsString().equals("paid_body"))
                        minorBodyIds.add(Integer.parseUnsignedInt(row.getAsJsonObject("sequence").get("sequence").getAsString(),16));
                }
            }
        }
        for(var group:phases.bodies.values())for(var body:group){
            for(var entry:assets.arcGrenadeEmitters(body.sequence()).entrySet())
                check(entry.getValue().sequence()==body.sequence()&&entry.getValue().workIndex()==entry.getKey(),
                        "Body emitter assigned to the wrong owner");
            if(minorBodyIds.contains(body.sequence()))bodyDefinitions.add(body);
        }
        check(minorBodyIds.size()==13&&bodyDefinitions.stream().map(d->d.sequence()).collect(java.util.stream.Collectors.toSet()).equals(minorBodyIds),
                "Arc minor ability body coverage");
        for(var def:bodyDefinitions){
            var started=new HashSet<Integer>();
            var emitters=assets.arcGrenadeEmitters(def.sequence());
            for(var emitter:emitters.values())for(var slot:emitter.particles()){
                var part=assets.particle(slot.particleTag());
                var cpu=assets.cpu(part.requireSlot(0));
                for(int channel:NativeBladeBarrageFlightInputs.requiredCpuChannels(cpu)){
                    String hash=String.format(Locale.ROOT,"%08X",channel);
                    check(def.named().containsKey(hash)||Set.of(0xD3583E54,0xE729F6E8,0xDC44E70B,0x3557489A,0x5C6FEDF6,0x6A68789F).contains(channel),
                            "Missing body particle channel "+hash+" on "+Integer.toHexString(def.sequence())+" / "+part.tag());
                }
            }
            var observer=new Host(){
                final ChargeWriter charge=def.actionActor()==14?new ChargeWriter(phases.chargeResponse):null;
                public float scalar(int key){
                    if(charge!=null)return charge.read(key,frame,def.named());
                    if(key==0xBAEDBE79)return frame>=60&&frame<120?0.1f:0;
                    return def.named().get(String.format(Locale.ROOT,"%08X",key));
                }
                public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){
                    if(charge!=null)charge.start(work.index(),frame);
                    if(def.sequence()==0x80C3E430&&work.index()==26){
                        check(frame>=60&&frame<120,"Lift voice must use applied motion");
                        starts.merge(26,1,Integer::sum);
                    }
                    started.add(work.index());
                    if(work.kind()==4)check(emitters.containsKey(work.index()),"Original body emitter missing "+Integer.toHexString(def.sequence())+"/W"+work.index());
                    if(work.kind()==5){
                        var material=assets.arcRecipientMaterial(def.sequence(),work.index());
                        check(material!=null&&!material.posedMaterials().isEmpty(),"Missing prepared posed body layer "+Integer.toHexString(def.sequence())+"/"+work.index());
                    }
                    if(work.kind()==6&&!def.timingOnly().contains(work.index()))
                        check(minorVoices.containsKey(((long)def.sequence()<<32)|work.index()),"Missing original body audio "+Integer.toHexString(def.sequence())+"/W"+work.index());
                }
            };
            var source=new NativeThermiteSourceTimeline(def.plan(),23,observer);
            source.start(0);
            for(int i=0;i<240;i++){observer.frame=i;source.advance(com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));}
            if(def.sequence()==0x80C3E430)check(observer.starts.getOrDefault(26,0)==1,"Pressurizing lift starts the companion-controlled Work once");
            if(def.sequence()==0x80C32287||def.sequence()==0x80C3227B)
                check(started.containsAll(Set.of(4,5,6,7)),"Both dodges dispatch their related child and three additive body layers");
            if(def.sequence()==0x80C3973E)
                check(started.containsAll(Set.of(4,5,6,7)),"Thruster dispatches four body layers");
            source.stopAll();
            check(started.containsAll(emitters.keySet())&&started.containsAll(def.auxiliaryWorks()),"Unreached body effects "+Integer.toHexString(def.sequence())+" "+started);
        }
        int received=0;
        for(var definition:grenadePhases){
            int tag=definition.sequence();
            var emitters=assets.arcGrenadeEmitters(tag);
            var expected=new HashSet<>(emitters.keySet());
            for(var edge:phases.creations.keySet())if((int)(edge>>>32)==tag)expected.add(edge.intValue());
            for(var sound:sounds.values())if(sound.definition().sequence()==tag)expected.add(sound.definition().workIndex());
            if(definition.spatial()!=null)expected.add(definition.spatial().work());
            if(tag==0x80C36C9E)expected.addAll(phases.surfaceRequests.get(tag).keySet());
            if(tag==0x80D8DD06)expected.addAll(Set.of(0,1));
            if(definition.flash()!=null){
                expected.add(1);
                var query=definition.flash();
                check(query.lifetime(true)>0&&query.lifetime(false)>0,"Original flash allocation timer terminates player and ordinary recipient branches");
                check(query.radius()==9.6f&&definition.named().get("4A1485CB")==3f,"Flash parent radius and override");
                check(query.strength(0,1)>query.strength(query.radius(),1),"Source flash strength follows actual target distance");
            }
            if(tag==0x80A5B63E){expected.add(1);check(definition.lifetimeTicks()==841500,"B633 child lifetime from constant source curve");}
            expected.addAll(definition.recipientQueries());expected.addAll(definition.auxiliaryWorks());
            if(definition.rigidOverlay()!=null)expected.add(definition.rigidOverlay().work());
            var observed=new HashSet<Integer>();
            for(float modifier:new float[]{0f,1f}){
            var branchWorks=new HashSet<Integer>();
            var host=new Host(){
                public float scalar(int key){if(key==0x75BF3D18)return modifier==0?-1f:-.25f;if(key==0x27D02012)return definition.guidance().evaluate(Map.of("EDF46392",new float[]{modifier,modifier,modifier,modifier}))[0];if(key==0x42AAE780||key==0xC4103CB0||key==0x8A4DE2D7)return modifier;if(key==0xE729F6E8)return 0;var input=definition.channels().query(key);if(input.isPresent())return Float.intBitsToFloat(input.get().xBits()); if(key==0x1AACA139)return contactTags.contains(tag)?1:0;throw new AssertionError("Missing group input "+Integer.toHexString(key));}
                public void start(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State state,float elapsed){
                    if(w.kind()==0)return;
                    if(definition.recipientQueries().contains(w.index()))state.remainingTicks=0;
                    else if(definition.startTimingWork(w,state))return;
                    check(expected.contains(w.index())&&((w.kind()==4)==emitters.containsKey(w.index())),"Unbound reachable Work "+Integer.toHexString(tag)+"/"+w.index());
                    observed.add(w.index());branchWorks.add(w.index());
                }
            };
            var timeline=new NativeThermiteSourceTimeline(definition.plan(),27,host);
            timeline.start(0);
            for(int i=0;i<600&&timeline.active();i++)timeline.advance(com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(1f/60));
            timeline.stopAll();
            if(tag==0x80A5B634)check(branchWorks.equals(modifier==0?Set.of():Set.of(0)),"B634 plays only for the actual local recipient");
            }
            check(observed.equals(expected),"Actual dispatch "+Integer.toHexString(tag)+" expected="+expected+" observed="+observed);
            received+=observed.size();
        }
        System.out.println("Reachable source Works dispatched across all grenade phases: "+received);
        var field=NativeArcPulseScene.class.getDeclaredField("timelinePlan");field.setAccessible(true);
        var plan=(NativeThermiteSourceTimeline.Plan)field.get(null);
        var a=new Host();var b=new Host();var first=new NativeThermiteSourceTimeline(plan,7,a);var second=new NativeThermiteSourceTimeline(plan,19,b);
        first.start(0);second.start(0);
        check(a.starts.keySet().equals(Set.of(0))&&b.starts.keySet().equals(Set.of(0)),"The serial root dispatches the creation Work first");
        long step=com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(1f/60);
        for(int i=0;i<180;i++){a.frame=i+1;b.frame=i+2;first.advance(step);if(i%2==0)second.advance(step*2);}
        for(var host:List.of(a,b)){
            check(host.starts.equals(Map.of(0,1,1,1,2,1,3,1,4,1)),"All four source Works start once");
            check(host.ends.equals(host.starts),"Each instance drains its own four Work clocks");
            check(host.durations.get(1)==1f&&host.durations.get(2)==.0001f&&host.durations.get(3)==1f&&host.durations.get(4)==.0001f,"Source durations preserved");
        }
        check(field.get(null)==plan,"Casts must not replace/reparse generation plan");
        for(var h:List.of(a,b))check(h.firstFrame.get(1).equals(h.firstFrame.get(2))&&h.firstFrame.get(2).equals(h.firstFrame.get(3))&&h.firstFrame.get(4)-h.firstFrame.get(1)>=30&&h.firstFrame.get(4)-h.firstFrame.get(1)<=32,"Parallel body Works start together and W4 follows by the authored half-second");
        for(String tag:List.of("80C38911","80C38916","80C3891A","80C3891F")){
            var p=assets.particle(tag);var cpu=assets.cpu(p.requireSlot(0));
            check(NativeBladeBarrageFlightInputs.requiredCpuChannels(cpu).isEmpty(),"No unknown named input invented");
            check(assets.stage(p.requireSlot(24),"Vertex")!=null&&assets.stage(p.requireSlot(24),"Pixel")!=null,"Both real raster stages present");
        }
        long epoch=com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(28800f);
        check(NativeFistsSourceHostScalars.originalClockPresent(epoch)==0,"Original global wrap");
        check(NativeFistsSourceHostScalars.originalClockPresent(epoch+673200)==1,"Global clock does not use cast age");
        System.out.println("PASS Arc grenade preparation: "+checks+" checks; Pulse direct particles=4; GL=false client=false");
    }
}
