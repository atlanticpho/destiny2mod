package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.*;
import java.nio.*;
import java.nio.file.*;
import java.util.*;

/** Exercise production parsers on the complete staged source, without a GL context. */
public final class ThundercrashEffectsCheck {
    private static final class FeedbackScene implements NativeFistsWork13.Scene {
        final float input;NativeFistsWork13.Request request;int cancelled;
        FeedbackScene(float input){this.input=input;}
        public long actualSourceOwner(){return 17;}
        public long actualPaidCast(){return 29;}
        public List<NativeFistsWork13.Recipient> actualRecipients(NativeFistsWork13.Definition source){
            return List.of(new NativeFistsWork13.Recipient(4,4,4,new float[]{1,2,3,1},new float[]{1,0,0,0}));
        }
        public float[] currentBoundInput(int index){if(index!=2)throw new AssertionError("Wrong Thundercrash feedback bound input");return new float[]{input,input,input,input};}
        public void enqueue(NativeFistsWork13.Request value){request=value;}
        public void cancel(long owner,int work){if(owner!=17)throw new AssertionError("Foreign feedback cancellation");cancelled++;}
    }
    private static int checks;
    private static void check(boolean value,String why){checks++;if(!value)throw new AssertionError(why);}
    private static JsonObject read(Path p)throws Exception{return JsonParser.parseString(Files.readString(p)).getAsJsonObject();}
    private static JsonObject parameter(Path root,JsonObject catalog,String name)throws Exception{
        String location=catalog.getAsJsonObject("parameters").getAsJsonObject(name).get("resource").getAsString();
        return read(root.resolve("destiny2mod").resolve(location.substring(location.indexOf(':')+1)));
    }
    public static void main(String[] args)throws Exception{
        if(args.length!=2)throw new IllegalArgumentException("Staged assets and current native math library required");
        Path root=Path.of(args[0]);var catalog=read(root.resolve("destiny2mod/native_skills/arc/thundercrash_complete/catalog.json"));
        var timeline=parameter(root,catalog,"arc_thundercrash_timeline");
        for(var v:timeline.getAsJsonArray("sequences")){
            var source=v.getAsJsonObject();var plan=new NativeThermiteSourceTimeline.Plan(source);
            var declaredKinds=new LinkedHashSet<Integer>();
            for(var work:source.getAsJsonArray("works"))declaredKinds.add(work.getAsJsonObject().get("kind").getAsInt());
            check(plan.workKinds().equals(declaredKinds),"Prepared timeline changed declared Work kinds");
        }
        var graph=parameter(root,catalog,"arc_thundercrash_graph").getAsJsonObject("graph");
        new NativeFistsVisualChannels.Graph(graph);checks++;
        var auxiliary=parameter(root,catalog,"arc_thundercrash_auxiliary");
        int lights=0,screens=0,flares=0;
        for(var value:auxiliary.getAsJsonArray("works")){
            var row=value.getAsJsonObject();int sequence=Integer.parseUnsignedInt(row.get("sequence").getAsString(),16);
            int work=row.get("work").getAsInt(),offset=row.get("offset").getAsInt(),tag=Integer.parseUnsignedInt(row.get("tag").getAsString(),16);
            switch(row.get("kind").getAsInt()){
                case 33->{new NativeSolarWork33.Definition(sequence,work,offset,tag,
                        HexFormat.of().parseHex(row.get("original_work").getAsString()),
                        HexFormat.of().parseHex(row.get("original_resource").getAsString()));lights++;}
                case 23->{NativeSolarWork23.Definition.read(sequence,work,offset,tag,row);screens++;}
                case 39->{
                    var prepared=new NativeSolarWork39Lifecycle.Prepared(sequence,work,offset,row.get("tag").getAsString(),tag,
                            HexFormat.of().parseHex(row.get("original_work").getAsString()),row.get("original_runtime").getAsString(),row.getAsJsonObject("owned_frame_opacity_contract").get("value").getAsFloat());
                    check(prepared.opacity==1,"Original constant opacity differs");
                    check(prepared.definition.resource()==tag&&prepared.definition.workIndex()==work,
                            "Prepared flare must retain its actual resource and work identity");
                    flares++;
                }
                default->throw new AssertionError("Unexpected auxiliary source");
            }
        }
        // Resolve reuse against the actual loaded production generation.
        // Merely finding a similar catalog elsewhere on disk is insufficient.
        net.minecraft.server.packs.resources.ResourceProvider provider=location->{
            Path staged=root.resolve(location.getNamespace()).resolve(location.getPath());
            Path production=Path.of("src/main/resources/assets").resolve(location.getNamespace()).resolve(location.getPath());
            Path file=Files.isRegularFile(staged)?staged:production;
            return Files.isRegularFile(file)?Optional.of(new net.minecraft.server.packs.resources.Resource(null,()->Files.newInputStream(file))):Optional.empty();
        };
        var loaded=NativeSolarSourceAssets.read(provider);
        var stages=catalog.getAsJsonArray("stages");
        for(var value:stages){
            var r=value.getAsJsonObject();
            var stage=loaded.stage(r.get("material").getAsString(),r.get("stage").getAsString());
            check(stage.prepared()!=null,"Thundercrash stage not prepared by the current generation");
        }
        var selected=new LinkedHashMap<String,Object>();
        for(var value:parameter(root,catalog,"arc_thundercrash_body_materials").getAsJsonArray("works")){
            var row=value.getAsJsonObject();var b=ByteBuffer.wrap(HexFormat.of().parseHex(row.get("original_resource").getAsString())).order(ByteOrder.LITTLE_ENDIAN);
            int base=Math.toIntExact(0x88+b.getLong(0x78));
            for(int stage:new int[]{0,7,8}){
                if((b.getInt(8)&(1<<stage))==0)continue;
                int first=b.getShort((stage==0?0x40:0x10)+stage*2);
                if(first==-1)continue;
                check(first>=0&&first+5<=b.getInt(0x70),"Source bundle leaves its material array");
                var bundle=new int[5];
                for(int i=0;i<bundle.length;i++)bundle[i]=b.getInt(base+(first+i)*4);
                String material=NativeSolarMcMeshRenderer.selectMcPosedMaterial(loaded,bundle,stage);
                check(material!=null,"Actual body source capability selection "+row.get("tag")+" stage "+stage);
                selected.put(row.get("tag").getAsString()+":"+stage,material);
            }
        }
        for(var value:parameter(root,catalog,"arc_thundercrash_body_materials").getAsJsonArray("works")){
            var prepared=NativeFistsBodyMaterialStack.prepare(value.getAsJsonObject(),loaded);
            check(!prepared.posedMaterials().isEmpty(),"Body material has no actual main-view consumer");
            for(var dependency:prepared.posedMaterials().entrySet())
                check(loaded.posedSurfaceMaterials().getOrDefault(dependency.getKey(),Set.of()).contains(dependency.getValue()),"Actual selected body material absent from generation GPU preparation");
        }
        var effects=new NativeThundercrashEffects(loaded);
        check(effects.activationRequests.equals(Set.of(new NativeThundercrashEffects.Key(0x80C3DEB0,28),new NativeThundercrashEffects.Key(0x80C3DEB1,28))),"Actual two Work19 declarations must bind to their paid ability");
        check(Collections.disjoint(effects.activationRequests,effects.equipmentWorks.keySet()),"Ability activation remained in inert equipment diagnostics");
        for(var request:effects.activationRequests){
            double expected=effects.activationTimes.get(request.sequence());
            check(Math.abs(expected-47./60)<1e-12,"Prepared source activation timestamp differs from live Work19 receipts");
            var source=effects.scenes.sequences().get(request.sequence());
            for(int seed:new int[]{0,1,-1,123456}){
                double[] age={0},actual={-1};int[] count={0};
                var runtime=new NativeThermiteSourceTimeline(effects.timelines.get(request.sequence()),seed,new NativeThermiteSourceTimeline.Host(){
                    public float scalar(int key){return 0;}
                    public boolean sourcePredicate(int group,NativeSolarSourceGroup.Predicate p,boolean finish){return false;}
                    public float selectDuration(NativeThermiteSourceTimeline.Work w,float d){return d;}
                    public void start(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s,float elapsed){if(w.index()==request.work()){actual[0]=age[0];count[0]++;}}
                    public void end(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s){}
                    public void stop(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s){}
                    public void update(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s,float d){}
                    public void visibility(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State s,boolean hidden){}
                    public void completed(){}
                });
                runtime.start(0);
                for(int frame=0;frame<60;frame++){age[0]+=NativeThundercrashEffects.STEP_SECONDS;runtime.advance(com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks((float)NativeThundercrashEffects.STEP_SECONDS));}
                check(count[0]==1&&actual[0]==expected,"Prepared origin differs from actual source timeline execution");runtime.stopAll();
            }
            var changed=source.deepCopy();changed.getAsJsonArray("works").get(request.work()).getAsJsonObject().getAsJsonArray("configured_delay_range").set(1,new JsonPrimitive(1f));
            try{new NativeThermiteSourceTimeline.Plan(changed).fixedWorkStartSeconds(request.work(),NativeThundercrashEffects.STEP_SECONDS);throw new AssertionError("Random activation was fabricated");}
            catch(IllegalArgumentException expectedFailure){checks++;}
        }
        check(effects.flares.size()==3,"Three distinct actual Thundercrash flare resources, not the Fists declaration");
        check(effects.flares.get(0x80C2FF10).elements().size()==2&&effects.flares.get(0x80C2FF97).elements().size()==3
            &&effects.flares.get(0x80C3DEF0).elements().isEmpty(),"Original flare row counts include the zero-normal-element impact resource");
        for(int camera:new int[]{0,2,1,4}){
            check(NativeSolarWork39Render.cameraAdmitted(camera,effects.flares.get(0x80C2FF10).resourceFlags()),"Start flare source admits both original camera branches");
            check(NativeSolarWork39Render.cameraAdmitted(camera,effects.flares.get(0x80C2FF97).resourceFlags())==(camera!=0&&camera!=2),"Flight flare preserves resource+9 disabled and +A enabled");
        }
        allocations(effects,Path.of(args[1]));
        effects.install(loaded);
        screenFrames(loaded,Path.of(args[1]));
        screenLifetimes(loaded,Path.of(args[1]));
        check(effects.timelines.size()==30,"Selected non-water source sequence closure including actual surface-contact children");
        check(effects.cameras.size()==6&&effects.hudWorks.size()==4,"Only actual selected Work21 and Work14 requests");
        var reticles=new HashSet<Integer>();
        for(var settings:effects.hudWorks.values()){
            if(settings.program()==-1){
                check(settings.preparedProgram()==null,"Settings-only HUD work unexpectedly overrides the reticle");
                continue;
            }
            reticles.add(settings.program());
            var program=settings.preparedProgram();
            check(program!=null&&"80C37842".equals(program.sourceTag)&&program.primitives.size()==4,
                    "All four original Thundercrash reticle segments, no common HUD substituted");
        }
        check(reticles.equals(Set.of(0x80C37842)),"Thundercrash reticle must be selected by an actual HUD work");
        for(var request:effects.cameras.values()){
            for(float pitch:new float[]{-90,-20,0,45,90})check(request.track().sample(pitch)!=null,"Actual referenced camera track sample");
            for(float time:new float[]{0,.4f,1})check(Float.isFinite(request.fov().sample(time,index->new float[]{.5f,.5f,.5f,.5f})),"Actual camera FOV bytecode and declared input bindings");
        }
        check(effects.setters.size()==4&&effects.children.size()==12,"Actual phase setters and child creators");
        check(effects.surfaces.size()==3&&effects.projections.works().size()==12,"Actual surface requests and projection declarations");
        check(effects.dynamicParticles.size()==4&&effects.conditions.size()==4&&effects.sequenceSettings.size()==7,"Actual dynamic/root/projection initialization owners");
        for(var source:effects.dynamicParticles.values()){
            var condition=new NativeFistsTopRootConditionStorage.State(new Object(),effects.conditions.get(source.sequence()));
            var selector=new NativeSolarDynamicParticles(source);selector.initializeOriginal18F69F0(condition);
            for(int i=0;i<source.entries().size();i++){
                int selectedParticle=selector.originalParticle198(i);
                check(selectedParticle==-1||source.entries().get(i).candidates().stream().anyMatch(c->c.particle()==selectedParticle),"Selection leaves original source candidates");
            }
        }
        for(var setting:effects.sequenceSettings.values()){
            // The live 9479 flag is derived from the source 8172 flag. Exercise two
            // independent sources without mutating the installed generation.
            int initial=Byte.toUnsignedInt(setting.body()[0x13]);
            var otherBody=setting.body().clone();otherBody[0x13]^=1;
            var first=new NativeFistsSurfaceSequenceSettings.State(new Object(),
                    new NativeFistsSurfaceSequenceSettings.Source(setting.sequence(),otherBody,setting.runtime()));
            var second=new NativeFistsSurfaceSequenceSettings.State(new Object(),setting);
            check(first.actual9479Byte380()==(initial^1)&&second.actual9479Byte380()==initial,
                    "Projection instances did not follow their respective 8172 inputs");
        }
        check(effects.audioWorks.size()==10,"All selected Work6 caller contracts");
        check(effects.feedbackWorks.size()==9&&effects.feedbackDefinitions.size()==15,"Only feedback reached by actual Thundercrash Work13/29 callers");
        check(effects.contacts.size()==10,"Every declared contact request has its actual shape/actor/curve source");
        check(effects.contacts.values().stream().filter(c->c.shape()==3).count()==8,"Eight cylinder queries retain their actual target-selector children");
        check(effects.contacts.values().stream().filter(c->c.shape()==2).allMatch(c->c.actors().size()==1&&c.actors().getFirst().schema()==0x80803f32&&c.actors().getFirst().selector()==-1),"Surface query children must not acquire the enemy selector145");
        for(var source:effects.contacts.values()){
            check(source.feedback()==-1||effects.feedbackDefinitions.containsKey(source.feedback()),"Actual contact feedback definition missing");
            var curves=new ArrayList<>(List.of(source.sizeCurve(),source.weightCurve()));
            if(source.feedback()!=-1)curves.add(Objects.requireNonNull(source.feedbackWeight()));
            if(source.angle()!=null)curves.add(source.angle());
            for(var curve:curves)for(float input:new float[]{0,.5f,1,5})
                check(Float.isFinite(curve.sample(input,index->new float[]{.5f,.5f,.5f,.5f})),"Selected contact expression must execute with explicit test inputs");
        }
        for(var source:effects.feedbackWorks.values())for(float input:new float[]{-2,0,.3f,.6f,2}){
            var host=new FeedbackScene(input);var work=new NativeFistsWork13(source,host);var cb=work.callbacks();
            cb.start08(source.work(),null,0);float[] values=host.request.original4Through34();
            check(values[0]==1&&values[9]==1&&values[10]==1,"Unwritten original feedback scalars changed");
            check(values[11]==1&&values[12]==1,"Original 270/2B0 curves must write output30/34");
            if(source.work()==25||source.work()==61){
                float gain=Math.clamp(input*1.6666669845581055f,0,1);
                check(values[1]==gain&&values[2]==gain,"Actual bound input2 must drive startup feedback gain");
                check(Math.abs(values[6]-(.1f+(.8f-.1f)*gain))<1e-6,"Original startup feedback amplitude curve");
            }
            cb.end10(source.work(),null);
            check(host.cancelled==(source.preserveTail31D()?0:1),"Source Work13 END tail policy");
            work.hardStop();check(host.cancelled==(source.preserveTail31D()?1:2),"Actual owner STOP must cancel preserved feedback");
        }
        var soundEvents=read(root.resolve("destiny2mod/sounds.json"));
        for(var profile:effects.audioProfiles)for(var value:profile.getAsJsonArray("media")){
            var media=value.getAsJsonObject();String event=profile.get("sound_event_prefix").getAsString()+media.get("id").getAsString().toLowerCase(Locale.ROOT);
            check(soundEvents.has(event),"Actual source PCM voice is absent from the MC sound event inventory: "+event);
            var sound=soundEvents.getAsJsonObject(event).getAsJsonArray("sounds").get(0).getAsJsonObject();
            String name=sound.get("name").getAsString();int colon=name.indexOf(':');
            check(media.get("resource").getAsString().equals(name.substring(0,colon+1)+"sounds/"+name.substring(colon+1)+".ogg"),"MC event and prepared PCM resolve different source media");
            check(sound.get("stream").getAsBoolean(),"Original PCM provider requires the MC stream path");
        }
        for(var camera:effects.cameras.values())check(camera.inventory()==119041298L,"Selected source camera lost its skill identity");
        var audio=NativeFistsMcAudioPlayback.prepareProfiles(provider,effects.audioProfiles);
        check(audio.work6MediaCount()==57&&audio.surfaceMediaCount()==20,"Actual selected native Work6 and surface media decoded before instances");
        check(effects.wrapperSequences.containsKey(0x80D86B42)&&effects.wrapperSequences.containsKey(0x80D91D1E),"Main impact and projection child are included");
        check(effects.wrapperSequences.get(0x80D8A06A).equals(List.of(0x80D8E6AB)),"Actual Work29 surface-contact child is retained");
        check(!effects.wrapperSequences.containsKey(0x80D8DF2B)&&!effects.wrapperSequences.containsKey(0x80D8A0C4),"Water-only children are outside requested scope");
        System.out.println("PASS "+checks+" source checks; lights="+lights+", screens="+screens+", flares="+flares+", stages="+stages.size()+", body_materials="+selected+"; no client/visual acceptance");
    }
    private static void screenFrames(NativeSolarSourceAssets assets,Path library)throws Exception {
        var math=new NativeSolarOriginalMath(new com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath(library.toAbsolutePath()));
        var collector=new NativeSolarMcScreenFrame(assets,math);
        var origin=net.minecraft.world.phys.Vec3.ZERO;
        var camera=NativeSolarMcFrame.capture(new NativeSolarMcFrame.WorldSnapshot(new org.joml.Matrix4f(),
            new org.joml.Matrix4f().perspective(1,1,.1f,100),origin),new NativeSolarMcSpace(origin,1),100,100);
        var channels=NativeSolarObjectChannels.strictLazy(key->com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4.broadcastBits(Float.floatToRawIntBits(.5f)));
        var pose=new NativeSolarWork33.Pose(new float[]{0,0,0,1},new float[]{0,0,0,1});
        for(var source:NativeSolarScreenPreparationChecks.definitions(assets)) {
            var scene=new NativeSolarWork23.Scene(){
                public boolean originalScreenType(int tag){return true;}
                public float[] cameraPoint(){return new float[]{0,0,0,1};}
                public float[] routePoint(int route){return new float[]{0,0,0,1};}
                public int allocate(NativeSolarWork23.Definition d,float duration,int owner,int work){return 1;}
                public void release(int handle){}
                public int sequenceOwner(){return 1;}
            };
            var work=new NativeSolarWork23(source,scene,new NativeSolarWork23.OwnerReferences(0,()->false,()->{},()->{}),math);
            var clock=new NativeSolarWorkClock.State(1);clock.remainingTicks=0;
            for(float seconds:new float[]{0,.25f,3.75f}) {
                var values=Map.of("1:0:float",new float[]{seconds,seconds,seconds,seconds});
                var environment=new NativeSolarMcFrameBindings.Environment(seconds,.05f,1,0,100,new float[4],new float[4],new float[4],1,new float[4]);
                var frame=new NativeSolarMcFrameBindings.Frame(camera,environment,values,Map.of(),Map.of(),Map.of());
                var input=new NativeSolarMcScreenFrame.Input(1,source,1,work,clock,channels,1,(r,m)->new NativeSolarLightView.RoutedPose(1,0,pose));
                var actual=collector.collect(List.of(new NativeSolarMcScreenFrame.View(List.of(),frame,1,new float[3],List.of(input),1)));
                for(var effect:actual.effects()) {
                    check(effect.scope77().get("1:0:float")[0]==seconds,"Screen lost its owning frame clock");
                    for(float value:effect.sourceParameters())check(Float.isFinite(value),"Non-finite original screen output");
                }
                check(values.size()==1,"Work-local inputs mutated the shared frame");
            }
        }
    }
    private static void screenLifetimes(NativeSolarSourceAssets assets,Path library)throws Exception {
        var math=new NativeSolarOriginalMath(new com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath(library.toAbsolutePath()));
        var collector=new NativeSolarMcScreenFrame(assets,math);
        var origin=net.minecraft.world.phys.Vec3.ZERO;
        var camera=NativeSolarMcFrame.capture(new NativeSolarMcFrame.WorldSnapshot(new org.joml.Matrix4f(),new org.joml.Matrix4f().perspective(1,1,.1f,100),origin),new NativeSolarMcSpace(origin,1),100,100);
        var channels=NativeSolarObjectChannels.strictLazy(key->com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4.broadcastBits(Float.floatToRawIntBits(.5f)));
        var pose=new NativeSolarWork33.Pose(new float[]{0,0,0,1},new float[]{0,0,0,1});
        var rows=new ArrayList<Map<String,Object>>();
        for(var item:assets.parameter("arc_thundercrash_auxiliary").getAsJsonArray("works")){
            var row=item.getAsJsonObject();if(row.get("kind").getAsInt()!=23)continue;
            int sequence=Integer.parseUnsignedInt(row.get("sequence").getAsString(),16),index=row.get("work").getAsInt(),tag=Integer.parseUnsignedInt(row.get("tag").getAsString(),16);
            byte[] raw=HexFormat.of().parseHex(row.get("original_work").getAsString());var data=ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN);
            var source=NativeSolarWork23.Definition.read(sequence,index,row.get("offset").getAsInt(),tag,row);
            var scene=new NativeSolarWork23.Scene(){
                int active;double seconds;
                public boolean originalScreenType(int t){return t==tag;}
                public float[] cameraPoint(){return new float[]{0,0,0,1};}public float[] routePoint(int route){return cameraPoint();}
                public int allocate(NativeSolarWork23.Definition d,float duration,int owner,int work){active++;return 1;}
                public void release(int handle){active--;}public int sequenceOwner(){return 1;}public double currentSeconds(){return seconds;}
            };
            var work=new NativeSolarWork23(source,scene,new NativeSolarWork23.OwnerReferences(0,()->false,()->{},()->{}),math);
            float duration=data.getFloat(0x14);var clock=new NativeSolarWorkClock.State(duration);
            clock.remainingTicks=com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(duration);clock.clockState=1;
            work.start08(index,clock,0);check(scene.active==1,"Actual selected screen did not allocate");
            var samples=new ArrayList<Map<String,Object>>();
            for(float fraction:new float[]{0,.25f,.5f,.75f,1}){
                float elapsed=duration*fraction;clock.remainingTicks=com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock.toSourceTicks(duration-elapsed);
                check(Math.abs(work.originalElapsed(clock)-elapsed)<1e-5,"Screen age must follow its own work start, not paid age");
                var environment=new NativeSolarMcFrameBindings.Environment(12+elapsed,.05f,1,0,100,new float[4],new float[4],new float[4],1,new float[4]);
                var frame=new NativeSolarMcFrameBindings.Frame(camera,environment,Map.of("1:0:float",new float[]{12+elapsed,12+elapsed,12+elapsed,12+elapsed}),Map.of(),Map.of(),Map.of());
                var input=new NativeSolarMcScreenFrame.Input(1,source,duration,work,clock,channels,1,(r,m)->new NativeSolarLightView.RoutedPose(1,0,pose));
                var sampled=collector.collect(List.of(new NativeSolarMcScreenFrame.View(List.of(),frame,1,new float[3],List.of(input),1)));
                for(var effect:sampled.effects()){
                    check(Math.abs(effect.normalizedAge()-fraction)<1e-4,"Screen normalization used another phase's clock");
                    samples.add(Map.of("age",effect.age(),"weight",effect.weight(),"colour",effect.colourStrength(),"radial",effect.radialStrength()));
                }
            }
            work.end10(index,clock);work.stop18(index,clock);check(scene.active==0&&work.originalHandle()==-1,"Screen END/STOP leaked or released twice");
            rows.add(Map.of("sequence",row.get("sequence").getAsString(),"work",index,"source",row.get("tag").getAsString(),"duration",duration,"controlled_view_samples",samples));
        }
        System.out.println("THUNDER_SCREEN_LIFETIMES "+new Gson().toJson(rows));
    }
    private static void allocations(NativeThundercrashEffects source,Path library){
        var math=new com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath(library.toAbsolutePath());
        var owners=new NativeThundercrashAllocations(43,source,math,new NativeThundercrashAllocations.Inputs(){
            public NativeFistsVisualChannels.Context playerNamespace(Object actor){return null;}
            public float[] read(NativeThundercrashAllocations.Allocation allocation,String key){
                // Controlled actor/world fixture inputs. Serialized cells and
                // graph programs must resolve without a catch-all leaf reader.
                return switch(key){
                    case "A7A7FE43","98553192","D3583E54","8B399753","1161C1AC","5033FF29","4CCB1AAA",
                         "B2EBA402","DC44E70B","8A4DE2D7","BBE0B10F","6A68789F","5C6FEDF6","23BADD53","E729F6E8" -> new float[4];
                    default -> null;
                };
            }
        });
        Object actor=new Object(),target=new Object();
        // Exercise construction imports for every admitted child, including
        // source graphs with FFFF/FFFF and graphless wrappers. No client loop.
        for(var child:source.wrapperSequences.entrySet())if(!child.getValue().isEmpty()){
            var allocation=owners.create(child.getKey(),actor,null,null,Map.of(),false,
                Map.of("111165E4",new float[]{.25f,.25f,.25f,.25f}),100,1);
            check(allocation.snapshot().get("wrapper").equals(String.format("%08X",child.getKey())),"Actual child allocation identity changed");
            for(int sequence:child.getValue())for(var key:source.scenes.sequences().get(sequence).getAsJsonArray("bound_keys"))
                for(float value:allocation.value(key.getAsString()))check(Float.isFinite(value),"Nonfinite selected sequence input");
            if(child.getKey()==0x80C30045)check(allocation.value("6A44CC21")[0]==0,"Owned scalar must use serialized default, not an absent-input substitute");
            owners.retire(allocation);
        }

        var root=owners.create(0x80C2FFFC,actor,null,null,Map.of(),false,Map.of(),100,1);
        var other=owners.create(0x80C2FFFC,new Object(),null,null,Map.of(),false,Map.of(),100,1);
        check(root.value("111165E4")[0]==0&&other.value("111165E4")[0]==0,"Each actual root starts at serialized impact state");
        var row=source.scenes.sequences().get(0x80C3DEC7).getAsJsonArray("works").get(21).getAsJsonObject();
        var work=new NativeThermiteSourceTimeline.Work(21,3,List.of(),row);
        var cb=root.setter(0x80C3DEC7,work);cb.start08(21,null,0);cb.tick30(21,null,1f/60);cb.end10(21,null);
        check(root.value("111165E4")[0]==1&&other.value("111165E4")[0]==0,"Contact writes the same paid root cell without modifying another allocation");
        var hit=owners.create(0x80C3A390,target,root,null,Map.of(),true,Map.of(),100,1);
        var later=owners.create(0x80C3A390,target,root,null,Map.of(),true,Map.of(),105,2);
        owners.frame(2,105);
        check(hit.value("414428AF")[0]==1&&later.value("414428AF")[0]==1.25f,"Every actual hit owns its own source 1.25 second timer");
        owners.retire(root);owners.frame(3,120);
        check(!hit.expired()&&hit.value("414428AF")[0]==.25f,"Parent retirement must not erase independent hit tail");
        owners.frame(4,125);
        check(hit.expired()&&!later.expired()&&later.value("414428AF")[0]==.25f,"Expiry follows each allocation birth, not paid start");
        owners.close();check(owners.snapshot().isEmpty(),"World retirement clears only this paid allocation owner");
    }
}
