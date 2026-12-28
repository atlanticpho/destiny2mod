package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.google.gson.*;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.*;
import org.joml.*;
import org.lwjgl.opengl.GL30;

/** A menu display owns its source sequence, animation clock and particle records.
 * Immutable definitions, shader programs and framebuffer storage belong to the
 * resource generation. No gameplay cast, player velocity or world clock is used. */
public final class NativeSubclassEffects {
    record PoseTrack(double[] times,float[][] values) {
        static Map<Integer,PoseTrack> read(JsonObject source) throws IOException {
            var result=new LinkedHashMap<Integer,PoseTrack>();
            for(var value:source.getAsJsonArray("tracks")){
                var row=value.getAsJsonObject();
                var track=readSamples(row.getAsJsonArray("samples"));
                int name=hex(row,"name");
                result.put(name,track);
            }
            return result;
        }
        private static PoseTrack readSamples(JsonArray samples)throws IOException{
            double[] times=new double[samples.size()];float[][] poses=new float[times.length][8];
            for(int i=0;i<times.length;i++){
                var sample=samples.get(i).getAsJsonObject();times[i]=sample.get("seconds").getAsDouble();
                if(i>0&&times[i]<=times[i-1])throw new IOException("Unordered menu pose samples");
                var p=sample.getAsJsonArray("pose");for(int j=0;j<8;j++)poses[i][j]=p.get(j).getAsFloat();
            }
            if(times.length<2||times[0]!=0)throw new IOException("Incomplete menu loop");
            return new PoseTrack(times,poses);
        }
        NativeSolarWork33.Pose sample(double seconds,Vector3fc displacement){
            double time=seconds%times[times.length-1];int right=Arrays.binarySearch(times,time);
            if(right<0)right=-right-1;int left=java.lang.Math.max(0,right-1);
            float blend=right==left?0:(float)((time-times[left])/(times[right]-times[left]));
            var a=values[left];var b=values[right];
            var q=new Quaternionf(a[0],a[1],a[2],a[3]).slerp(new Quaternionf(b[0],b[1],b[2],b[3]),blend);
            float[] p=new float[4];for(int j=0;j<4;j++)p[j]=a[j+4]+(b[j+4]-a[j+4])*blend;
            if(displacement!=null){p[0]+=displacement.x();p[1]+=displacement.y();p[2]+=displacement.z();}
            return new NativeSolarWork33.Pose(new float[]{q.x,q.y,q.z,q.w},p);
        }
    }
    record ChannelSource(int key,float[] initial,int references,String materialName) {
        ChannelSource(int key,float[] initial,int references){this(key,initial,references,HexFormat.of().withUpperCase().toHexDigits(key));}
    }
    record ChannelImport(int key,int actor,int sequence,int sourceKey,String materialName){
        ChannelImport(int key,int actor,int sequence,int sourceKey){this(key,actor,sequence,sourceKey,HexFormat.of().withUpperCase().toHexDigits(key));}
    }
    record ControlSource(int work,NativeSolarWork2.Definition definition,byte[] code,List<NativeSolarNamedGraph.Vec4> constants) {}
    record ModelScene(String scene,int actor,String model,PoseTrack palette,Set<String> admitted,String randomKey){}
    record MaterialSource(int sequence,int work,String matrixMaterial,String posedMaterial,List<String> objectKeys){}
    record ModelDefinitions(List<ModelScene> models,Map<Long,MaterialSource> materials){}
    static ModelDefinitions prepareModels(NativeSolarSourceAssets assets)throws IOException{
        var source=assets.installationParameter("menu_models");var models=new ArrayList<ModelScene>();var materials=new LinkedHashMap<Long,MaterialSource>();
        for(var item:source.getAsJsonArray("entries")){
            var row=item.getAsJsonObject();var selected=new LinkedHashSet<String>();for(var tag:row.getAsJsonArray("admitted_materials"))selected.add(tag.getAsString());
            var palette=PoseTrack.read(assets.installationParameter(row.get("pose").getAsString())).get(0);
            if(palette==null)throw new IOException("Missing actual menu bone0 palette");
            models.add(new ModelScene(row.get("scene").getAsString(),hex(row,"actor"),row.get("model").getAsString(),palette,selected,row.has("actor_random_key")?row.get("actor_random_key").getAsString():null));
        }
        for(var item:source.getAsJsonArray("overrides")){
            var row=item.getAsJsonObject();
            var keys=new ArrayList<String>();for(var key:row.getAsJsonArray("object_keys"))keys.add(key.getAsString());
            var value=new MaterialSource(hex(row,"sequence"),row.get("work").getAsInt(),row.get("matrix_material").getAsString(),row.get("posed_material").getAsString(),keys);
            materials.put(materialKey(value.sequence,value.work),value);
        }
        return new ModelDefinitions(models,materials);
    }
    private static long materialKey(int sequence,int work){return ((long)sequence<<32)|Integer.toUnsignedLong(work);}
    record Definition(String scene,int sequence,int actor,Map<Integer,PoseTrack> poses,PoseTrack root,
                      NativeSolarRoutes.Definition routes,NativeThermiteSourceTimeline.Plan timeline,
                      Map<Integer,NativeSolarWork4.Definition> emitters,List<ChannelSource> channels,List<ControlSource> controls,List<ChannelImport> imports) {}
    static Map<String,Definition> prepare(NativeSolarSourceAssets assets)throws IOException {
        var result=new LinkedHashMap<String,Definition>();
        for(var raw:assets.installationParameter("menu_scenes").getAsJsonArray("entries")){
            var row=raw.getAsJsonObject();int sequence=hex(row,"sequence");
            var emitters=new LinkedHashMap<Integer,NativeSolarWork4.Definition>();
            for(var emitter:assets.emitterDefinitions(row.get("emitters").getAsString()))
                emitters.put(emitter.workIndex(),emitter);
            var timeline=assets.installationParameter(row.get("timeline").getAsString());
            var pose=assets.installationParameter(row.get("poses").getAsString());
            PoseTrack root=null;
            if(pose.has("root_samples")&&!pose.getAsJsonArray("root_samples").isEmpty()){
                root=PoseTrack.readSamples(pose.getAsJsonArray("root_samples"));
            }
            var local=assets.installationParameter(row.get("channels").getAsString());
            var channels=new ArrayList<ChannelSource>();
            for(var value:local.getAsJsonArray("channels")){
                var channel=value.getAsJsonObject();
                var bytes=ByteBuffer.wrap(HexFormat.of().parseHex(channel.get("runtime").getAsString())).order(ByteOrder.LITTLE_ENDIAN);
                channels.add(new ChannelSource(hex(channel,"key"),new float[]{bytes.getFloat(32),bytes.getFloat(36),bytes.getFloat(40),bytes.getFloat(44)},bytes.getInt(48)));
            }
            var controls=new ArrayList<ControlSource>();
            for(var value:local.getAsJsonArray("works")){
                var control=value.getAsJsonObject();var work=NativeSolarWork2.Definition.read(HexFormat.of().parseHex(control.get("record").getAsString()));
                if(work.targetIndex28()<0||work.targetIndex28()>=channels.size())throw new IOException("Menu control leaves owner");
                var constants=new ArrayList<NativeSolarNamedGraph.Vec4>();
                for(var v:control.getAsJsonArray("constants")){var a=v.getAsJsonArray();constants.add(new NativeSolarNamedGraph.Vec4(a.get(0).getAsInt(),a.get(1).getAsInt(),a.get(2).getAsInt(),a.get(3).getAsInt()));}
                controls.add(new ControlSource(control.get("work").getAsInt(),work,HexFormat.of().parseHex(control.get("bytecode").getAsString()),List.copyOf(constants)));
            }
            var imports=new ArrayList<ChannelImport>();
            for(var value:local.getAsJsonArray("imports")){var link=value.getAsJsonObject();imports.add(new ChannelImport(hex(link,"key"),hex(link,"actor"),hex(link,"sequence"),hex(link,"source_key")));}
            // These are graph import cells for a closed menu namespace. They
            // have no Work2 writer. Resolve only documented export misses, after
            // validating all Work2 indices against the actual sequence table.
            if(local.has("retained_inputs"))for(var value:local.getAsJsonArray("retained_inputs")){
                var cell=value.getAsJsonObject();
                int key=hex(cell,"key");
                boolean ambiguous=!cell.get("scene").equals(row.get("scene"))||hex(cell,"actor")!=hex(row,"actor");
                for(var channel:channels)if(channel.key==key){ambiguous=true;break;}
                for(var link:imports)if(link.key==key){ambiguous=true;break;}
                if(ambiguous)
                    throw new IOException("Ambiguous menu actor input "+Integer.toHexString(key));
                var bits=cell.getAsJsonArray("runtime_initial_bits");
                if(bits.size()!=4)throw new IOException("Menu source cell extent");
                var initial=new float[4];
                for(int i=0;i<4;i++)initial[i]=Float.intBitsToFloat(Integer.parseUnsignedInt(bits.get(i).getAsString(),16));
                channels.add(new ChannelSource(key,initial,0));
            }
            var definition=new Definition(row.get("scene").getAsString(),sequence,hex(row,"actor"),
                    PoseTrack.read(pose),root,
                    NativeSolarRoutes.read(assets.installationParameter(row.get("routes").getAsString())),
                    new NativeThermiteSourceTimeline.Plan(timeline),emitters,channels,controls,imports);
            result.put(row.get("id").getAsString(),definition);
        }
        return Map.copyOf(result);
    }
    /** Framebuffer size is a display resource; closing a page does not evict it.
     * The MC menu has no world atmosphere/light-grid producers. Their absence
     * is explicit here; it must not inherit the world behind the open menu. */
    static final class Resources implements AutoCloseable {
        final Map<String,Definition> definitions;
        final Map<String,List<Definition>> scenes;
        final NativeSolarResourceGeneration generation;
        final ModelDefinitions modelDefinitions;
        final NativeSolarMcMeshRenderer meshes;
        final Map<Viewport,NativeSolarMcFrameTargets> viewports=new HashMap<>();
        final Set<String> particles;
        final int ownerCount;
        final boolean distortion;
        final NativeSolarMcFrameBindings bindings;
        final NativeSolarMcAtmosphere atmosphere;
        final NativeSolarMcLightRenderer characterRenderer;
        final List<NativeSolarMaterialGl.TextureView> absentLightGrids;
        final Set<Display> displays=Collections.newSetFromMap(new IdentityHashMap<>());
        Resources(NativeSolarResourceGeneration generation,Map<String,Definition> definitions)throws IOException{
            this.generation=generation;this.definitions=definitions;
            modelDefinitions=prepareModels(generation.assets);
            meshes=new NativeSolarMcMeshRenderer(generation.assets,generation.device,generation.math,generation.sourceMath,false);
            for(var model:modelDefinitions.models){
                var extra=new LinkedHashSet<String>();
                for(var owner:definitions.values())if(owner.scene.equals(model.scene)&&owner.actor==model.actor)
                    for(var source:modelDefinitions.materials.values())if(source.sequence==owner.sequence&&source.objectKeys.isEmpty())extra.add(source.matrixMaterial);
                meshes.prepareMenuModel(model.model,model.admitted,extra);
            }
            var grouped=new LinkedHashMap<String,List<Definition>>();
            for(var definition:definitions.values())grouped.computeIfAbsent(definition.scene,ignored->new ArrayList<>()).add(definition);
            scenes=grouped;
            var dependencies=new LinkedHashSet<String>();boolean hasDistortion=false;
            for(var definition:definitions.values())for(var emitter:definition.emitters.values())for(var value:emitter.particles())
                dependencies.add(value.particleTag());
            for(String tag:dependencies)if(Byte.toUnsignedInt(generation.assets.cpu(generation.assets.particle(tag).requireSlot(0)).sourceByte(0x14E))==8)hasDistortion=true;
            particles=dependencies;distortion=hasDistortion;ownerCount=scenes.values().stream().mapToInt(List::size).max().orElse(0);
            bindings=generation.assets.frameBindings(generation.math);
            atmosphere=new NativeSolarMcAtmosphere(generation.device);
            var empty=generation.device.allocateOriginalTarget(new NativeSolarSceneTargets.Shape(2,2,2,1),NativeSolarSceneTargets.POST_LEVEL_2,new int[4]).shaderView();
            NativeSolarMaterialGl.uploadHostFloatTexture(empty,2,2,2,new float[32]);
            absentLightGrids=List.of(empty,empty,empty);
            characterRenderer=new NativeSolarMcLightRenderer(generation.assets,generation.device,generation.math,
                    generation.sourceMath,generation.definitions.characterLights().definitions(),false);
            prepareViewports(requestedViewports);
        }
        void prepareViewports(Set<Viewport> requested)throws IOException{
            for(var it=viewports.entrySet().iterator();it.hasNext();){var entry=it.next();if(!requested.contains(entry.getKey())){entry.getValue().close();it.remove();}}
            for(var viewport:requested)if(!viewports.containsKey(viewport)){
                var targets=new NativeSolarMcFrameTargets(generation.device);
                try{
                    targets.prepareViewport(viewport.width,viewport.height,viewport.depthFormat);
                    generation.particleMrt.prepareTargets(targets,particles,ownerCount);
                    meshes.prepareMenuTargets(targets);
                    if(viewport.character){
                        targets.prepareCharacterSurface();
                        targets.createTarget("solar_light_surface_probe",32,32,GL30.GL_RGBA32F);
                        var diffuse=targets.createTarget("solar_light_diffuse",viewport.width,viewport.height,GL30.GL_RGBA16F);
                        var specular=targets.createTarget("solar_light_specular",viewport.width,viewport.height,GL30.GL_RGBA16F);
                        targets.framebuffer(List.of(diffuse,specular),false);
                        var lit=targets.createTarget("menu_lit_scene",viewport.width,viewport.height,GL30.GL_RGBA16F);
                        targets.framebuffer(List.of(lit),false);
                    }
                    if(distortion){var warped=targets.createTarget("menu_distorted",viewport.width,viewport.height,GL30.GL_RGBA16F);targets.framebuffer(List.of(warped),false);}
                    viewports.put(viewport,targets);
                }catch(IOException|RuntimeException|Error error){targets.close();throw error;}
            }
        }
        @Override public void close(){for(var display:List.copyOf(displays))display.close();for(var targets:viewports.values())targets.close();viewports.clear();characterRenderer.close();meshes.close();}
    }
    public record Viewport(int width,int height,int depthFormat,boolean character){}
    private static Set<Viewport> requestedViewports=Set.of();
    /** The page owns dimensions; the resource generation owns GPU storage.
     * Reload can arrive before or after the UI definitions, in either order. */
    public static void prepareViewports(Collection<Viewport> viewports){
        requestedViewports=Set.copyOf(viewports);
        var generation=NativeSolarMcRenderer.menuResourceGeneration();if(generation==null)return;
        try(var state=generation.device.beginCompleteSourceScope()){generation.menuScenes.prepareViewports(requestedViewports);}
        catch(IOException error){throw new UncheckedIOException("Prepare menu viewport",error);}
    }
    private static long nextDisplay;
    /** One light graph per character. Both page cameras sample the same actor clock. */
    public static final class CharacterLighting {
        private final com.atlanticpho.destiny2mod.armor.GuardianClass kind;
        private NativeCharacterSceneLights.Prepared source;
        private NativeCharacterSceneLights.Display actors;
        public CharacterLighting(com.atlanticpho.destiny2mod.armor.GuardianClass kind){this.kind=kind;}
        private void attach(NativeCharacterSceneLights.Prepared prepared){
            if(source!=prepared){actors=new NativeCharacterSceneLights.Display(prepared);source=prepared;}
        }
    }
    public static Display open(String id){return open(id,null);}
    public static Display open(String id,CharacterLighting lighting){
        var generation=NativeSolarMcRenderer.menuResourceGeneration();
        if(generation==null)return null; // Shader renderer was not installed for this resource version.
        var resources=generation.menuScenes;
        var definition=resources.scenes.get(id);
        if(definition==null)throw new IllegalArgumentException("Unprepared menu scene "+id);
        if(lighting!=null)lighting.attach(generation.definitions.characterLights());
        var display=new Display(resources,definition,lighting);resources.displays.add(display);return display;
    }
    /** One page scene captures colour/depth once. Its actual actors retain
     * separate sequences, RNG, local channels and attachment history. */
    public static final class Display implements AutoCloseable {
        private final Resources resources;
        private final List<Owner> owners;
        private final Vector3f leftShift=new Vector3f(),rightShift=new Vector3f();
        private int bodyActor,heldActor;
        private boolean mannequin;
        public void bindMannequin(int body,int held){
            bodyActor=body;heldActor=held;mannequin=true;
        }
        public void handOffsets(Vector3fc left,Vector3fc right){
            leftShift.set(left);rightShift.set(right);
        }
        // The held scene is authored on the left hand. For the body actor
        // only the two wrist tracks of locator 80A5E17D move. The head,
        // torso, scene lighting and inventory actors keep their own origins.
        private Vector3fc offset(int actor,int locator){
            if(!mannequin)return null;
            if(actor==heldActor)return leftShift;
            if(actor!=bodyActor)return null;
            return switch(locator){
                case 0xAA0A7F16->leftShift;
                case 0x95E27DAF->rightShift;
                default->null;
            };
        }
        private final List<ModelScene> models;
        private final Map<Integer,float[]> actorRandom=new HashMap<>();
        private final NativeSolarMcParticleCollector collector;
        private NativeSolarMcFrame camera;
        private double seconds;
        private boolean hasCameraFrame;
        private long clock;
        private boolean closed;
        private final CharacterLighting lighting;
        private final NativeSolarMcLightFrame gridLayout;
        private Display(Resources resources,List<Definition> definitions,CharacterLighting lighting){
            this.lighting=lighting;
            var generation=resources.generation;
            gridLayout=new NativeSolarMcLightFrame(generation.assets,generation.math,generation.sourceMath,Map.of());
            this.resources=resources;collector=new NativeSolarMcParticleCollector(resources.generation);
            owners=new ArrayList<>(definitions.size());
            for(var definition:definitions)owners.add(new Owner(this,definition,++nextDisplay));
            models=resources.modelDefinitions.models.stream().filter(m->m.scene.equals(definitions.getFirst().scene)).toList();
            for(var model:models)if(model.randomKey!=null)actorRandom.computeIfAbsent(model.actor,key->{
                // E2A60 initializes this source graph's selected random slot
                // once per actor. MC maps entity2C to the page actor allocation.
                int value=(int)++nextDisplay*0x19660D+0x3C6EF35F;float f=(float)(value>>>16)*Float.intBitsToFloat(0x37800080);
                return new float[]{f,f,f,f};
            });
            for(var owner:owners)for(var link:owner.definition.imports){
                Owner provider=null;
                for(var candidate:owners)if(candidate.definition.actor==link.actor&&candidate.definition.sequence==link.sequence){
                    provider=candidate;break;
                }
                if(provider==null)throw new java.util.NoSuchElementException("No value present");
                owner.importedChannels.put(link.key,provider.localChannels[provider.channelIndices.get(link.sourceKey)]);
            }
            for(var owner:owners)owner.snapshotChannels();
        }
        public boolean closed(){return closed;}
        /** Called after body depth, before the parent CUI transform/overlays. */
        public void draw(Matrix4f view,Matrix4f projection,int width,int height,double elapsed){
            if(closed)throw new IllegalStateException("Closed menu scene");
            camera=NativeSolarMcFrame.sourceView(view,projection,width,height);
            // A camera opened during a page change joins the existing actor
            // clock. Its initial age is consumed by timeline.start; its local
            // particle simulation has no previous view to advance from.
            boolean first=lighting!=null&&!hasCameraFrame;hasCameraFrame=true;
            float dt=first?0:(float)(elapsed-seconds);seconds=elapsed;
            long now=NativeSolarGrenadePhaseClock.toSourceTicks((float)elapsed),delta=first?0:now-clock;clock=now;
            for(var owner:owners)owner.advance(delta,dt);
            for(var owner:owners)owner.snapshotChannels();
            var g=resources.generation;
            var environment=new NativeSolarMcFrameBindings.Environment((float)seconds,dt,1,Float.MAX_VALUE/4,1,new float[4],new float[]{0,0,1,0},new float[4],0,new float[]{0,0,1,1});
            var frame=resources.bindings.capture(camera,environment,clock);
            try(var state=g.device.beginCompleteSourceScope()){
                var viewport=requestedViewports.stream().filter(v->v.width==width&&v.height==height).findFirst().orElseThrow();
                var targets=resources.viewports.get(viewport);targets.capture(camera,lighting!=null);
                var settings=new NativeSolarMcLightFrame.GridSettings(1,null);
                NativeSolarMcLightRenderer.GridView grids;
                if(lighting!=null){
                    var loadout=com.atlanticpho.destiny2mod.client.GuardianSkillClient.elementalLoadout;
                    var element=loadout!=null&&loadout.guardianClass()==lighting.kind?loadout.element():null;
                    var actors=lighting.actors.sample(element,seconds,frame,g.math);
                    grids=resources.characterRenderer.prepareGrid(gridLayout.layout(actors,frame,settings),frame,targets,settings);
                }else{
                    var layout=gridLayout.layout(List.of(),frame,settings);
                    grids=new NativeSolarMcLightRenderer.GridView(){
                        @Override public List<NativeSolarMaterialGl.TextureView> grids(){return resources.absentLightGrids;}
                        @Override public float[] gridConstantBuffer(){return layout.gridConstantBuffer();}
                        @Override public ByteBuffer probe96(){return layout.probe96();}
                    };
                }
                var atmosphere=resources.atmosphere.withoutWorldAtmosphere(targets);
                var origin=new float[3];
            var shared=g.sharedBindings.bind(frame,atmosphere.resources(),grids,origin,atmosphere.advancedRows(),atmosphere.transparentScalars());
                record Submission(ModelScene model,NativeSolarWork33.Pose palette,Map<String,float[]> inputs,List<String> additions){}
                var submissions=new ArrayList<Submission>(models.size());
                for(var model:models){
                    var inputs=new LinkedHashMap<String,float[]>();var additions=new ArrayList<String>();
                    if(model.randomKey!=null)inputs.put(model.randomKey,actorRandom.get(model.actor));
                    for(var owner:owners)if(owner.definition.actor==model.actor){
                        owner.materialInputs(inputs);
                        for(var entry:owner.activeMaterials.entrySet()){
                            var source=resources.modelDefinitions.materials.get(materialKey(owner.definition.sequence,entry.getKey()));
                            if(source.objectKeys.isEmpty())additions.add(source.matrixMaterial);
                        }
                    }
                    submissions.add(new Submission(model,model.palette.sample(seconds,offset(model.actor,0)),inputs,additions));
                }
                for(int pass=0;pass<2;pass++)for(var part:submissions)
                    resources.meshes.menuModel(part.model().model,part.model().admitted,part.palette(),part.inputs(),part.additions(),shared,targets,pass==1);
                var views=new ArrayList<NativeSolarMcParticleCollector.View>(owners.size());
                for(var owner:owners)views.add(new NativeSolarMcParticleCollector.View(owner.source,shared,origin));
                var scene=targets.scene();
                if(grids instanceof NativeSolarMcLightRenderer.GridResult grid&&grid.hasLights()){
                    var direct=resources.characterRenderer.raster(grid,shared,targets);
                    var lit=targets.createTarget("menu_lit_scene",width,height,GL30.GL_RGBA16F);
                    targets.compose(NativeSolarMcFrameTargets.Composition.LIGHT,scene,direct.diffuse(),direct.specular(),lit);
                    scene=lit;
                }
                var result=collector.frame(views,shared,targets,scene,dt);
                var colour=result.scene();
                if(result.distortion()!=null){var warped=targets.createTarget("menu_distorted",width,height,GL30.GL_RGBA16F);targets.compose(NativeSolarMcFrameTargets.Composition.DISTORTION,colour,result.distortion(),null,warped);colour=warped;}
                collector.renderPost(result.post(),targets,colour);
                if(lighting!=null)targets.presentCharacter(colour);
                else targets.present(colour);
            }catch(IOException error){throw new UncheckedIOException("Menu particle frame",error);}
        }
        @Override public void close(){if(closed)return;closed=true;for(var owner:owners)owner.close();collector.close();resources.displays.remove(this);}
    }
    private static final class Owner implements NativeThermiteSourceTimeline.Host,NativeSolarWarlockMeleeParticleScene.Host {
        private final Display display;
        private final Resources resources;
        private final Definition definition;
        private final NativeSolarGrenadeOwner.Identity identity;
        private final NativeSolarWarlockMeleeParticleScene.Batch batch;
        private final NativeSolarWarlockMeleeParticleScene scene;
        private final NativeSolarRoutes routes;
        private final NativeThermiteSourceTimeline timeline;
        private final Map<Integer,NativeSolarSequenceOwner.Callbacks> callbacks=new HashMap<>();
        private final Map<Integer,NativeSolarSequenceOwner.Callbacks> controls=new HashMap<>();
        private final Map<Integer,NativeSolarWorkClock.State> activeMaterials=new LinkedHashMap<>();
        private final NativeSolarWork2.Channel[] localChannels;
        private final Map<Integer,Integer> channelIndices;
        private final Map<Integer,NativeSolarWork2.Channel> importedChannels=new LinkedHashMap<>();
        private final boolean[] channelEnabled;
        private NativeSolarObjectChannels.Snapshot channels;
        private NativeSolarWork33.Pose root=ROOT;
        private float motionX,motionY,motionZ;
        private int revision,seed;
        private boolean started;
        private final NativeSolarMcParticleCollector.Source source=new NativeSolarMcParticleCollector.Source(){
            @Override public NativeSolarGrenadeOwner.Identity identity(){return identity;}
            @Override public NativeSkillParticleBatch particles(){return batch;}
            @Override public void refreshParticlePlacements(){batch.refreshPlacements();}
        };
        private Owner(Display display,Definition definition,long identity){
            this.display=display;resources=display.resources;this.definition=definition;
            this.identity=new NativeSolarGrenadeOwner.Identity(definition.actor,identity);seed=(int)identity;
            localChannels=new NativeSolarWork2.Channel[definition.channels.size()];channelEnabled=new boolean[localChannels.length];
            var indices=new HashMap<Integer,Integer>();
            for(int i=0;i<localChannels.length;i++){
                var source=definition.channels.get(i);localChannels[i]=new NativeSolarWork2.Channel(source.initial,source.references);indices.put(source.key,i);
            }
            channelIndices=indices;
            for(var control:definition.controls)controls.put(control.work,NativeSolarWork2.callbacks(control.definition,new NativeSolarWork2.Inputs(){
                public void activateOriginalSourceChannel(int index,boolean enabled){channelEnabled[index]=enabled;}
                public NativeSolarWork2.Channel originalOwnerChannel(int index){return localChannels[index];}
                public float[] evaluateOriginal9205(float[] progress){return NativeSolarGraphExpressions.evaluate(control.code,control.constants,index->{if(index!=0)throw new IllegalArgumentException("Unbound menu Work2 expression input");return progress;});}
            }));
            snapshotChannels();
            batch=new NativeSolarWarlockMeleeParticleScene.Batch(resources.generation.assets,()->{seed=seed*1664525+1013904223;return seed;},this.identity);
            scene=new NativeSolarWarlockMeleeParticleScene(this,batch);
            routes=new NativeSolarRoutes(definition.routes,new NativeSolarRoutes.Inputs(){
                @Override public NativeSolarWork33.Pose ownerPose(){return root;}
                @Override public int entityPoseRevision48(){return revision;}
                @Override public float[] actorAttachmentPosition(){return root.positionScale();}
                @Override public NativeSolarRoutes.Socket bindSocket(int name,int selector){
                    var track=definition.poses.get(name);
                    if(track==null)throw new IllegalArgumentException("Unbound menu locator "+Integer.toHexString(name));
                    return new NativeSolarRoutes.Socket(){
                        @Override public boolean componentPresent(){return true;}
                        @Override public boolean descriptorPresent(){return true;}
                        @Override public NativeSolarRoutes.SocketSample sample(int capacity,int mode){return new NativeSolarRoutes.SocketSample(List.of(track.sample(display.seconds,display.offset(definition.actor,name))),null);}
                    };
                }
            },resources.generation.sourceMath);
            timeline=new NativeThermiteSourceTimeline(definition.timeline,seed,this);
        }
        private void snapshotChannels(){
            var rows=new ArrayList<NativeSolarObjectChannels.Row>(localChannels.length+importedChannels.size());
            for(int i=0;i<localChannels.length;i++){
                var v=localChannels[i].value;
                rows.add(new NativeSolarObjectChannels.Row(definition.channels.get(i).key,new NativeSolarNamedGraph.Vec4(Float.floatToRawIntBits(v[0]),Float.floatToRawIntBits(v[1]),Float.floatToRawIntBits(v[2]),Float.floatToRawIntBits(v[3]))));
            }
            for(var entry:importedChannels.entrySet()){
                var v=entry.getValue().value;
                rows.add(new NativeSolarObjectChannels.Row(entry.getKey(),new NativeSolarNamedGraph.Vec4(Float.floatToRawIntBits(v[0]),Float.floatToRawIntBits(v[1]),Float.floatToRawIntBits(v[2]),Float.floatToRawIntBits(v[3]))));
            }
            channels=NativeSolarObjectChannels.writeOriginal(rows);
        }
        private void materialInputs(Map<String,float[]> inputs){
            for(int i=0;i<localChannels.length;i++)inputs.put(definition.channels.get(i).materialName,localChannels[i].value);
            for(var link:definition.imports)inputs.put(link.materialName,importedChannels.get(link.key).value);
            if(!activeMaterials.isEmpty())NativeSolarMcFrameBindings.scalar(inputs,"44:1:float",1);
        }
        private void advance(long delta,float dt){
            var previous=root;root=definition.root==null?ROOT:definition.root.sample(display.seconds,display.offset(definition.actor,0));revision++;
            var a=previous.positionScale();var b=root.positionScale();
            if(started&&dt>0){
                motionX=(b[0]-a[0])/dt;motionY=(b[1]-a[1])/dt;motionZ=(b[2]-a[2])/dt;
            }else motionX=motionY=motionZ=0;
            if(!started){started=true;timeline.start((float)display.seconds);}else timeline.advance(delta);
            batch.expireStoppedTails(display.clock);
        }
        private void close(){timeline.stopAll();activeMaterials.clear();batch.clearMcWorld();}
        @Override public Object identity(){return this;}
        @Override public int scope(){return 0;}
        @Override public int sequence(){return definition.sequence;}
        @Override public int actorId(){return definition.actor;}
        @Override public long sourceNow(){return display.clock;}
        @Override public NativeSolarMcParticleScene.Inputs inputs(){return inputs;}
        @Override public NativeSolarObjectChannels.Snapshot channels(){return channels;}
        @Override public List<NativeSolarWork33.Pose> particlePoses(int selector,String particle){return routes.refreshed(selector,0,25).stream().filter(row->(row.flags0()&1)!=0).map(NativeSolarLightView.RoutedPose::pose).toList();}
        @Override public float[] motion(){return new float[]{motionX,motionY,motionZ,0};}
        private final NativeSolarMcParticleScene.Inputs inputs=new NativeSolarMcParticleScene.Inputs(){
            @Override public NativeSolarParticleCpu.Inputs cpuInputs(NativeSolarSourceAssets.Cpu cpu,NativeSolarObjectChannels.Snapshot snapshot,float dt){
                var values=new HashMap<String,Float>();
                for(String key:cpu.channelKeys())values.put(key,scalar(Integer.parseUnsignedInt(key,16)));
                return new NativeSolarParticleCpu.Inputs(Map.of(0,(float)display.seconds,1,(float)display.seconds),values,Map.of(135,NativeSolarMcFrameBindings.sceneVector135()),resources.generation.sourceMath);
            }
            @Override public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu cpu,List<NativeSolarWork33.Pose> poses){var p=poses.getFirst().positionScale();return new NativeSolarSourceInputs.Bounds(p[0],p[1],p[2],0);}
            @Override public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu cpu,NativeSolarParticleLocations.Bound actual){return NativeFistsSourceBounds.current(cpu,actual,resources.generation.sourceMath);}
            @Override public NativeSolarSourceInputs.Bounds bounds(NativeSolarSourceAssets.Cpu cpu,NativeSolarParticleLocations.Bound actual,NativeSolarParticleCpu.State state){return NativeFistsSourceBounds.current(cpu,actual,state,resources.generation.sourceMath);}
            @Override public NativeSolarSourceInputs.View camera(){var p=display.camera.cameraSource();return new NativeSolarSourceInputs.View(p[0],p[1],p[2],1);}
            @Override public NativeSolarSourceInputs.OriginalLength originalLength(){return (x,y,z)->resources.generation.sourceMath.squareRoot(x*x+y*y+z*z);}
            @Override public float initialSceneScalar(NativeSolarSourceInputs.Bounds b){return NativeSolarSourceInputs.initialSceneScalar(false,null);}
            @Override public int creationFlags(NativeSolarSourceAssets.Cpu cpu,NativeSolarChildActors.Node node){return NativeFistsSourceBounds.creationFlags(cpu);}
            @Override public int ownerViewClass(){return 0;}
            @Override public int ownerViewMask(){return 255;}
            @Override public boolean forceVisible(int view,int mask){return (view&mask&0x78)!=0;}
        };
        @Override public float scalar(int key){
            var index=channelIndices.get(key);
            if(index==null&&importedChannels.containsKey(key))return importedChannels.get(key).value[0];
            if(index==null)throw new IllegalArgumentException("Unbound menu sequence input "+Integer.toHexString(key));
            return localChannels[index].value[0];
        }
        @Override public float selectDuration(NativeThermiteSourceTimeline.Work work,float authored){return authored;}
        @Override public void start(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock,float elapsed){
            if(work.kind()==5&&resources.modelDefinitions.materials.containsKey(materialKey(definition.sequence,work.index()))){activeMaterials.put(work.index(),clock);return;}
            // Keep the complete authored group/clock graph even for a source
            // consumer whose input provenance has not yet been established.
            if(work.kind()!=2&&!definition.emitters.containsKey(work.index()))return;
            var callback=work.kind()==2?Objects.requireNonNull(controls.get(work.index())):batch.createWork(batch.sourceDefinition(definition.sequence,work.index()),clock,scene).callbacks();
            callbacks.put(work.index(),callback);if(callback.hasStart08())callback.start08(work.index(),clock,elapsed);
            if(work.kind()==2)snapshotChannels();
        }
        @Override public void end(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State c){activeMaterials.remove(w.index());var cb=callbacks.remove(w.index());if(cb!=null&&cb.hasEnd10())cb.end10(w.index(),c);if(w.kind()==4)batch.stopMcWork(this,w.index());}
        @Override public void stop(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State c){activeMaterials.remove(w.index());var cb=callbacks.remove(w.index());if(cb!=null&&cb.hasStop18())cb.stop18(w.index(),c);if(w.kind()==4)batch.stopMcWork(this,w.index());}
        @Override public void update(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State c,float dt){var cb=callbacks.get(w.index());if(cb!=null&&cb.hasTick30())cb.tick30(w.index(),c,dt);}
        @Override public void visibility(NativeThermiteSourceTimeline.Work w,NativeSolarWorkClock.State c,boolean hidden){var cb=callbacks.get(w.index());if(cb!=null&&cb.hasVisibility48())cb.visibility48(w.index(),c,hidden);}
        @Override public void completed(){}
    }
    private static final NativeSolarWork33.Pose ROOT=new NativeSolarWork33.Pose(new float[]{0,0,0,1},new float[]{0,0,0,1});
    private static int hex(JsonObject object,String name){return Integer.parseUnsignedInt(object.get(name).getAsString(),16);}
    private NativeSubclassEffects(){}
}
