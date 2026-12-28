package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL31;
import org.lwjgl.opengl.GL43;

/** Original owned model streams/materials and Work5 four-slot consumer. The
 * MC adapter selects the authored highest-detail LOD and supplies actual actor
 * frames. It never flattens stage0 G-buffer or stage3 mask output into scene RGB.
 * Device creation is still blocked by whole-skill admission. */
final class NativeSolarMcMeshRenderer implements AutoCloseable {
    record Result(NativeSolarMcFrameTargets.Target sceneTarget,boolean depthChanged) {}
    record Opaque(NativeSolarMcFrameTargets.Target colour,NativeSolarMcFrameTargets.Target normal,
                  NativeSolarMcFrameTargets.Target surface,NativeSolarMcFrameTargets.Target mask) {}
    private record Material(NativeSolarSourceAssets.Stage vertex,NativeSolarSourceAssets.Stage pixel,
                            NativeSolarMaterialGl.RasterPipeline pipeline,Map<String,Object> textures) {}
    private record Mesh(JsonObject source,int rigidJoint,int vb0,int vb1,int indices,int indexBytes,
                        NativeSolarMaterialGl.TextureView skin,NativeSolarMaterialGl.TextureView colour,Map<String,Integer> vaos) {}
    private record Model(JsonObject source,List<Mesh> meshes) {}
    private record PassStates(int defaults,int override) {}
    private static final PassStates BODY_FP=new PassStates(0x81828F82,0x00818F00);
    private static final PassStates BODY_TP=new PassStates(0x8182C082,0x00818F00);
    private static final java.util.HexFormat TAGS=java.util.HexFormat.of().withUpperCase();
    /** The same source contract is checked offline before a client launch. */
    record SourceRoute(int rigidRows,int colourTargets,boolean rigidClipOffset,int radialDepthSlot,boolean noColourWrites) {}
    static SourceRoute sourceRoute(NativeSolarSourceAssets assets,String tag,int sourceStage,boolean posed)throws IOException {
        return sourceRoute(assets.stage(tag,"Vertex"),assets.stage(tag,"Pixel"),sourceStage,posed);
    }
    /** Explicit MC baked-geometry capability selection. Preserve the complete
     * original bundle; source variant semantics are not inferred from its slot. */
    static String selectMcPosedMaterial(NativeSolarSourceAssets assets,int[] originalBundle5,int sourceStage)throws IOException {
        if(originalBundle5.length!=5)throw new IllegalArgumentException("Complete original five-material bundle required");
        var compatible=new java.util.LinkedHashSet<String>();var rejected=new LinkedHashMap<String,String>();
        for(int resource:originalBundle5){
            String tag=TAGS.toHexDigits(resource);
            if(!assets.hasStage(tag,"Vertex")||!assets.hasStage(tag,"Pixel")){rejected.put(tag,"No source raster pair");continue;}
            try{sourceRoute(assets,tag,sourceStage,true);compatible.add(tag);}
            catch(IOException unsupported){rejected.put(tag,unsupported.getMessage());}
        }
        if(compatible.size()!=1)throw new IOException("MC posed geometry requires one compatible source material: "+compatible+"; rejected="+rejected);
        return compatible.iterator().next();
    }
    private static SourceRoute sourceRoute(NativeSolarSourceAssets.Stage vertex,NativeSolarSourceAssets.Stage pixel,int sourceStage,boolean posed)throws IOException {
        String tag=vertex.material();var outputs=new java.util.TreeSet<Integer>();
        for(var value:pixel.source().layout().signature()){var row=value.getAsJsonObject();if(!row.get("output").getAsBoolean())continue;
            String semantic=row.get("semantic").getAsString();if(!semantic.startsWith("SV_TARGET"))throw new IOException("Unbound source mesh output: "+tag+":"+semantic);
            outputs.add(Integer.parseInt(semantic.substring(9)));}
        int count=outputs.size();for(int i=0;i<count;i++)if(!outputs.contains(i))throw new IOException("Noncontiguous source mesh MRT: "+tag);
        boolean noWrites=pixel.noColorWrites(count);
        if(sourceStage==0&&count!=3||sourceStage==7&&count!=1&&!(count==3&&noWrites)||sourceStage==8&&count!=1)
            throw new IOException("Source mesh output does not match pass "+sourceStage+": "+tag+" targets="+count);
        if(sourceStage!=0&&sourceStage!=7&&sourceStage!=8)throw new IOException("Unbound source mesh pass: "+sourceStage);
        var abi=vertex.source().layout();
        int rows=abi.rows("C_cb1"), viewRows=abi.rows("C_cb12");
        if(rows<0||viewRows<0)throw new IOException("Source mesh object/view buffers are not supplied: "+tag);
        boolean clip=viewRows==15&&abi.hasOperand("add","cb12[14].xyzw")&&abi.hasOperand("add","-cb12[7].xyxz");
        if(posed){
            if((rows!=7&&rows!=8)||!clip||abi.hasResources())throw new IOException("Selected posed-surface source ABI is not supplied: "+tag);
            for(var value:abi.signature()){var row=value.getAsJsonObject();if(row.get("output").getAsBoolean())continue;
                String semantic=row.get("semantic").getAsString();if(!java.util.Set.of("POSITION0","NORMAL0","TANGENT0","TEXCOORD0","SV_VERTEXID0").contains(semantic))throw new IOException("Unbound posed vertex semantic: "+tag+":"+semantic);}
        }
        int radial=-1;
        if(sourceStage==8){
            var bindings=pixel.tfx().getAsJsonArray("bindings");if(bindings!=null)for(var value:bindings){var row=value.getAsJsonObject();var expression=row.getAsJsonObject("expression");
                if(expression!=null&&expression.has("op")&&expression.get("op").getAsString().equals("input")&&expression.has("kind")&&expression.get("kind").getAsString().equals("texture")
                        &&expression.has("extern")&&expression.get("extern").getAsInt()==3&&expression.get("index").getAsInt()==15){
                    int slot=row.get("encoded_target").getAsInt()-32;if(slot<0||slot>31||radial>=0)throw new IOException("Ambiguous source radial depth binding: "+tag);radial=slot;}}
            var layout=pixel.source().layout();
            if(radial<0||!layout.hasResource("t"+radial)||!layout.signedDistortionPair())throw new IOException("Source distortion requires its signed XY pairs and radial-depth consumer: "+tag);
            if(!pixel.writesMaxRgba())
                throw new IOException("Source signed distortion requires original MAX RGBA writes: "+tag);
        }
        return new SourceRoute(rows,count,clip,radial,noWrites);
    }
    /** Native pass bytes are selected before material bytes. Only the host's
     * unavailable Destiny stencil classification is replaced: indices8/64
     * become2/15, retaining their exact depth comparison/write behaviour.
     * Evidence: solar_mc_mesh_pass_defaults_20261014_run1/report.json. */
    private static PassStates mainViewStates(int stage) {
        return switch(stage) {
            //97E170: primary category0 at97E563, depth byte88 at97E529.
            case 0 -> new PassStates(0x81828881,0x00008200);
            //Explicit MC coverage pass for the source33394 G-buffer. Native
            //category3 also serves shadow/auxiliary views; their bias and
            //stencil policy do not describe this main-camera mask target.
            //Use opaque colour, LEQUAL and no depth writes after stage0.
            case 3 -> new PassStates(0x81828281,0x00008F81);
            //981C80@981E56 ->981F05: primary category7, override initially0.
            case 7 -> new PassStates(0x8182C082,0x00008F00);
            //97EBB0@97EC4D/97EDB5: real geometry category8. Its raw
            //signed XY-pair output uses the same half-size target as particles.
            case 8 -> new PassStates(0x81828F81,0x00000082);
            //975030 uses view kind0xB;18DB930 is a separate scene target
            //consumer under5F87F0. Neither admits a second main-view draw.
            case 9 -> throw new IllegalArgumentException("Stage9 requires its original auxiliary-view provider");
            default -> throw new IllegalArgumentException("Unclosed owned mesh stage: "+stage);
        };
    }
    private final NativeSolarSourceAssets assets;
    private final NativeSolarMaterialGl device;
    private final NativeSolarOriginalMath math;
    private final NativeSolarFloatMath scalarMath;
    private final NativeSolarMcSourcePass binder;
    private final NativeSolarMcFrameBindings frameBindings;
    private final NativeSolarMcParticleDepth distortionDepth;
    private final NativeSolarGlRenderStates.Prepared states;
    private final Map<String,Material> materials=new LinkedHashMap<>();
    private final Map<String,SourceRoute> sourceRoutes=new HashMap<>();

    private Material songSurfaceMaterial;
    private SourceRoute route(String tag,int stage,boolean posed)throws IOException {
        String key=tag+":"+stage+":"+posed;var previous=sourceRoutes.get(key);if(previous!=null)return previous;
        var result=sourceRoute(assets,tag,stage,posed);sourceRoutes.put(key,result);return result;
    }
    private final Map<String,Model> models=new LinkedHashMap<>();
    private final Map<Integer,JsonObject> entities=new LinkedHashMap<>();
    private final Map<Integer,String> tripmineAdditionalMaterials;
    private final List<Integer> ownedVaos=new ArrayList<>(),ownedBuffers=new ArrayList<>();
    private final MeshStream captured=new MeshStream(NativeSolarMcMeshRenderer::capturedLayout);
    private static final int[] QUAD_ORDER={0,1,2,0,2,3};
    private SurfaceProgram surfaceProgram;

    /** Source-owned rigid parts for additional basic skills. An optional
     * 16-float affine matrix is an explicit MC fit; source decompression/UV
     * rows stay intact. Source Work5 additions are separate draws, not a
     * recolouring or a replacement mesh. Stage8 has its own distortion pass. */
    int rigidSource(String modelTag,NativeSolarWork33.Pose pose,Map<String,float[]> actualInputs,
            Map<Integer,String> additionalMaterials,NativeSolarMcSharedBindings.Frame shared,
            NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,
            boolean transparent,float[] mcModelToWorld)throws IOException {
        return sourceModel(modelTag,pose,actualInputs,additionalMaterials,shared,targets,scene,transparent,mcModelToWorld,false);
    }
    int heldSource(String modelTag,NativeSolarWork33.Pose pose,Map<String,float[]> actualInputs,
            Map<Integer,String> additionalMaterials,NativeSolarMcSharedBindings.Frame shared,
            NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,
            boolean transparent,float[] sourceModelToWorld,boolean firstPerson)throws IOException {
        // This is an explicit MC display of the ability's own WORLD model.
        // Its stage7 parts are not selected by the local-gun first-person
        // visibility reader. Keep the same original LOD0 pass0/7 in both views.
        return sourceModel(modelTag,pose,actualInputs,additionalMaterials,shared,targets,scene,transparent,sourceModelToWorld,firstPerson);
    }
    /** Additional stage 7 on the same posed opaque parts. Do not submit the
     * prop's own transparent passes again when multiple Work5 clocks overlap. */
    int heldSurface(String modelTag,NativeSolarWork33.Pose pose,Map<String,float[]> inputs,
            String material,NativeSolarMcSharedBindings.Frame shared,NativeSolarMcFrameTargets targets,
            NativeSolarMcFrameTargets.Target scene,float[] transform)throws IOException {
        var model=models.get(modelTag);
        var viewport=targets.createTarget("twilight_held_viewport",1,1,GL30.GL_RGBA32F);
        var output=sourceOutput(material,7,targets,scene,null);
        int count=0;
        for(var mesh:model.meshes())for(var item:mesh.source().getAsJsonArray("parts")){
            var part=item.getAsJsonObject();
            if(part.get("render_stage").getAsInt()!=0||!part.get("lod").getAsString().endsWith("0"))continue;
            drawRigidPart(model,mesh,part,material,pose,shared,targets,output,viewport,inputs,transform,7,null,0);
            count++;
        }
        return count;
    }
    int heldSourceOverrides(String modelTag,NativeSolarWork33.Pose pose,Map<String,float[]> actualInputs,
            Map<Integer,String> replacements,Map<Integer,String> additions,NativeSolarMcSharedBindings.Frame shared,
            NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,
            boolean transparent,float[] sourceModelToWorld,boolean firstPerson)throws IOException {
        return sourceModel(modelTag,pose,actualInputs,additions,shared,targets,scene,transparent,sourceModelToWorld,firstPerson,null,null,0,replacements);
    }
    /** Golden retains its actual eight source bones and selected material programs.
     * The32-row palette extent is the explicit Golden MC binding adaptation. */
    int heldGoldenSource(NativeHunterGoldenPalette.Skin palette,float sourceTime,NativeSolarWork33.Pose pose,
            Map<String,float[]> inputs,NativeSolarMcSharedBindings.Frame shared,NativeSolarMcFrameTargets targets,
            NativeSolarMcFrameTargets.Target scene,boolean transparent,float[] modelToWorld,boolean firstPerson)throws IOException {
        Objects.requireNonNull(palette);
        //33426 alone consumes four held-object publishers. Retain its explicit
        //missing-input boundary while independently admitting the other original passes.
        Set<String> admitted=inputs.keySet().containsAll(Set.of("F273304A","DC44E70B","603090C4","C12DB596"))
            ?Set.of("80C33417","80C3341F","80C33424","80C33426"):Set.of("80C33417","80C3341F","80C33424");
        return sourceModel("80C3342C",pose,inputs,Map.of(),shared,targets,scene,transparent,modelToWorld,firstPerson,admitted,palette,sourceTime);
    }
    /** Explicit admission for a new source whose remaining named-input producer
     * is unresolved. The caller records the omitted mandatory material; this
     * cannot silently supply a scalar or claim whole-skill completion. */
    int heldSourceSelectedMaterials(String modelTag,NativeSolarWork33.Pose pose,Map<String,float[]> actualInputs,
            Set<String> admitted,NativeSolarMcSharedBindings.Frame shared,NativeSolarMcFrameTargets targets,
            NativeSolarMcFrameTargets.Target scene,boolean transparent,float[] sourceModelToWorld)throws IOException {
        if(!"80C3B392".equals(modelTag)||!Set.of("80C3B38E","80C3B38B","80C3B38F").containsAll(admitted)
                ||!admitted.contains("80C3B38E"))throw new IllegalArgumentException("Unproved selected Maul main-view material");
        return sourceModel(modelTag,pose,actualInputs,Map.of(),shared,targets,scene,transparent,sourceModelToWorld,false,admitted);
    }
    private int sourceModel(String modelTag,NativeSolarWork33.Pose pose,Map<String,float[]> actualInputs,
            Map<Integer,String> additionalMaterials,NativeSolarMcSharedBindings.Frame shared,
            NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,
            boolean transparent,float[] mcModelToWorld,boolean firstPerson)throws IOException {
        return sourceModel(modelTag,pose,actualInputs,additionalMaterials,shared,targets,scene,transparent,mcModelToWorld,firstPerson,null);
    }
    private int sourceModel(String modelTag,NativeSolarWork33.Pose pose,Map<String,float[]> actualInputs,
            Map<Integer,String> additionalMaterials,NativeSolarMcSharedBindings.Frame shared,
            NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,
            boolean transparent,float[] mcModelToWorld,boolean firstPerson,Set<String> admitted)throws IOException {
        return sourceModel(modelTag,pose,actualInputs,additionalMaterials,shared,targets,scene,transparent,mcModelToWorld,firstPerson,admitted,null,0);
    }
    private int sourceModel(String modelTag,NativeSolarWork33.Pose pose,Map<String,float[]> actualInputs,
            Map<Integer,String> additionalMaterials,NativeSolarMcSharedBindings.Frame shared,
            NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,
            boolean transparent,float[] mcModelToWorld,boolean firstPerson,Set<String> admitted,
            NativeHunterGoldenPalette.Skin golden,float sourceTime)throws IOException {
        return sourceModel(modelTag,pose,actualInputs,additionalMaterials,shared,targets,scene,transparent,mcModelToWorld,firstPerson,admitted,golden,sourceTime,Map.of());
    }
    private int sourceModel(String modelTag,NativeSolarWork33.Pose pose,Map<String,float[]> actualInputs,
            Map<Integer,String> additionalMaterials,NativeSolarMcSharedBindings.Frame shared,
            NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,
            boolean transparent,float[] mcModelToWorld,boolean firstPerson,Set<String> admitted,
            NativeHunterGoldenPalette.Skin golden,float sourceTime,Map<Integer,String> replacements)throws IOException {
        if(mcModelToWorld!=null){
            if(mcModelToWorld.length!=16)throw new IllegalArgumentException("Explicit rigid affine matrix requires16 floats");
            for(float value:mcModelToWorld)if(!Float.isFinite(value))throw new IllegalArgumentException("Nonfinite MC rigid fit");
        }
        var model=preparedModel(modelTag);
        var viewport=targets.createTarget("rigid_viewport",1,1,GL30.GL_RGBA32F);targets.clear(viewport,VIEWPORT_CLEAR);
        // Composited synchronously. A frame attachment is never keyed by cast or owner.
        Opaque opaque=transparent?null:clearRigidTargets(targets);
        boolean drewOpaque=false;int submitted=0;
        for(var mesh:model.meshes())for(var item:mesh.source().getAsJsonArray("parts")){
            var part=item.getAsJsonObject();int stage=part.get("render_stage").getAsInt();
            if(!part.get("lod").getAsString().endsWith("0"))continue;
            if(admitted!=null&&!admitted.contains(part.get("material").getAsString()))continue;
            int submittedStage=transparent?7:0;
            boolean originalPass=stage==submittedStage;
            // Work5 adds a material pass to the visible base geometry. A
            // model need not already own a transparent part to receive it.
            boolean additionalPass=stage==0&&additionalMaterials.containsKey(submittedStage);
            if(!originalPass&&!additionalPass)continue;
            if(originalPass){String original=replacements.getOrDefault(submittedStage,part.get("material").getAsString());
                var output=sourceOutput(original,submittedStage,targets,scene,opaque);
                drawRigidPart(model,mesh,part,original,pose,shared,targets,output,viewport,actualInputs,mcModelToWorld,submittedStage,golden,sourceTime);submitted++;}
            String additional=additionalPass?additionalMaterials.get(submittedStage):null;
            if(additional!=null){var output=sourceOutput(additional,submittedStage,targets,scene,opaque);drawRigidPart(model,mesh,part,additional,pose,shared,targets,output,viewport,actualInputs,mcModelToWorld,submittedStage,golden,sourceTime);submitted++;}
            if(!transparent)drewOpaque=true;
        }
        if(drewOpaque){
            // A first-person prop shares the real hand raster depth, but its
            // projection must not overwrite world depth/normals later sampled
            // by screen effects and post particles in this same frame.
            if(!firstPerson)targets.refreshRasterDepth(shared.values().camera());
            composeSurface(surfaceProgram,targets,scene,opaque,true,!firstPerson,modelTag.equals("80C3599E")||modelTag.equals(twilightPickup));
        }
        return submitted;
    }
    private NativeSolarMaterialGl.Framebuffer sourceOutput(String tag,int stage,NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,Opaque opaque)throws IOException {
        var route=route(tag,stage,false);
        if(stage==0)return targets.framebuffer(List.of(opaque.colour(),opaque.normal(),opaque.surface()),true);
        // GL discards unmapped outputs. The source depth/state-only material
        // declares three PS outputs but all original colour masks are zero;
        // its real depth/state draw needs no extra colour allocation/resolve.
        if(route.colourTargets()==1||route.noColourWrites())return targets.framebuffer(List.of(scene),true);
        throw new IOException("Unbound active source MRT outputs: "+tag);
    }

    /** Append the original model pass8 into the raw signed distortion target.
     * The scene compositor consumes this target once, after all model and
     * particle submissions. 96D371 publishes half-resolution radial min/max
     * at scope3:15; using the full hardware-depth texture changes this PS. */
    NativeSolarMcFrameTargets.Target rigidSourceDistortion(String modelTag,NativeSolarWork33.Pose pose,
            Map<String,float[]> actualInputs,NativeSolarMcSharedBindings.Frame shared,
            NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target accumulated,
            float[] mcModelToWorld)throws IOException {
        if(mcModelToWorld!=null){
            if(mcModelToWorld.length!=16)throw new IllegalArgumentException("Explicit rigid affine matrix requires16 floats");
            for(float value:mcModelToWorld)if(!Float.isFinite(value))throw new IllegalArgumentException("Nonfinite MC rigid fit");
        }
        var model=preparedModel(modelTag);
        int width=Math.max(1,(targets.width()&0xffff)>>>1),height=Math.max(1,(targets.height()&0xffff)>>>1);
        NativeSolarMcFrameTargets.Target result=accumulated;
        var viewport=targets.createTarget("rigid_distortion_viewport",1,1,GL30.GL_RGBA32F);
        targets.clear(viewport,VIEWPORT_CLEAR);
        for(var mesh:model.meshes())for(var item:mesh.source().getAsJsonArray("parts")){
            var part=item.getAsJsonObject();
            if(part.get("render_stage").getAsInt()!=8||!part.get("lod").getAsString().endsWith("0"))continue;
            if(result==null){result=targets.createTarget("mesh_signed_distortion",width,height,GL11.GL_RGBA8);targets.clear(result,ZERO);}
            if(result.width()!=width||result.height()!=height||result.format()!=GL11.GL_RGBA8)
                throw new IllegalArgumentException("Raw source distortion must retain its half-resolution RGBA8 contract");
            String tag=part.get("material").getAsString();var material=preparedMaterial(tag);
            var current=frameBindings.viewport(shared.values(),width,height);
            Map<String,float[]> scalars=NativeRenderBindings.duringBind(current.scalarProviders(),actualInputs);
            // MC adapter for 80C3507E PS output 4: length of the object centre in camera space.
            if("80C3507E".equals(tag))scalars=NativeRenderBindings.duringBind(scalars,Map.of("2:4:mat4",current.camera().sourceView()));
            Map<String,Object> resources=new HashMap<>(material.textures());
            resources.put("frame:Vertex:t2",view(viewport.view()));
            var halfDepth=distortionDepth.halfMinMax(targets);
            NativeSolarMcFrameTargets.put(resources,"3:15:texture",halfDepth);
            NativeSolarMcFrameTargets.put(resources,"frame:Pixel:t10",halfDepth);
            Map<String,float[]> vertex=new HashMap<>(4);
            boolean joint=mesh.rigidJoint()>=0;
            var rigidRows=modelRows(model.source(),pose,joint,current);
            if(mcModelToWorld!=null)System.arraycopy(mcModelToWorld,0,rigidRows,0,16);
            if(joint){
                resources.put("frame:Vertex:t1",view(mesh.skin()));
                placeRigidJoint(rigidRows,mesh.rigidJoint(),current);
            }
            vertex.put("C_cb1",rigidRows);vertex.put("C_cb12",NativeSolarMcFrameBindings.rigidModelVertexRows(current));
            var depth=distortionDepth.halfRaster(targets);
            draw(material,mainViewStates(8),scalars,NativeRenderBindings.duringBind(current.vertexBuffers(),vertex),current.pixelBuffers(),NativeRenderBindings.duringBind(shared.resources(),resources),targets,
                targets.framebuffer(List.of(result),depth),vao(mesh,material),part.get("primitive_type").getAsInt(),
                part.get("index_count").getAsInt(),2L*part.get("index_offset").getAsInt(),false,depth.format());
        }
        return result;
    }

    /** Reuse the original rigid model streams and source stage consumers. MC
     * supplies its real projectile/contact frame; no static preview transform. */
    void rigidTripmine(NativeTripmineGrenadePresentation.Cast cast,NativeSolarMcSharedBindings.Frame shared,
            NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,boolean transparent)throws IOException {
        var phase=cast.phases.stream().filter(p->p.scope==1&&!p.stopped).findFirst().orElse(null);
        if(phase==null)return;
        var poses=phase.mcPose();if(poses.isEmpty())return;
        var model=preparedModel("80C44B17");
        var modelPose=poses.getFirst();
        Map<String,float[]> objectInputs=new HashMap<>();
        for(var row:phase.channels().rows())objectInputs.put(TAGS.toHexDigits(row.name()),new float[]{Float.intBitsToFloat(row.value().xBits()),Float.intBitsToFloat(row.value().yBits()),Float.intBitsToFloat(row.value().zBits()),Float.intBitsToFloat(row.value().wBits())});
        var viewport=targets.createTarget("tripmine_model_viewport",1,1,GL30.GL_RGBA32F);
        targets.clear(viewport,VIEWPORT_CLEAR);
        Opaque opaque=null;
        if(!transparent)opaque=clearRigidTargets(targets);
        // C3A560's source stage3 has no PS: an auxiliary depth pass, not
        // the Solar3339A colour coverage material. Its original Vertex is
        // retained. MC coverage comes from C32C7E's encoded normal output.
        for(int stage:transparent?new int[]{7}:new int[]{0})for(var mesh:model.meshes())for(var item:mesh.source().getAsJsonArray("parts")){
            var part=item.getAsJsonObject();if(part.get("render_stage").getAsInt()!=stage||!part.get("lod").getAsString().endsWith("0"))continue;
            var output=stage==0?targets.framebuffer(List.of(opaque.colour(),opaque.normal(),opaque.surface()),true):targets.framebuffer(List.of(scene),true);
            drawRigidPart(model,mesh,part,part.get("material").getAsString(),modelPose,shared,targets,output,viewport,objectInputs);
            if(stage==7&&phase.materialActive){
                // Actual6CEF additional10[7] is the selected material index.
                String tag=tripmineAdditionalMaterials.get(stage);
                if(tag!=null){
                    float age=phase.materialClock.selectedDuration>0?Math.clamp(1-NativeSolarWorkClock.ticksToSeconds(phase.materialClock.remainingTicks)/phase.materialClock.selectedDuration,0,1):0;
                    Map<String,float[]> scalars=new HashMap<>();
                    NativeSolarMcFrameBindings.scalar(scalars,"44:0:float",age);NativeSolarMcFrameBindings.scalar(scalars,"44:1:float",1);
                    for(var row:phase.channels().rows())scalars.put(TAGS.toHexDigits(row.name()),new float[]{Float.intBitsToFloat(row.value().xBits()),Float.intBitsToFloat(row.value().yBits()),Float.intBitsToFloat(row.value().zBits()),Float.intBitsToFloat(row.value().wBits())});
                    drawRigidPart(model,mesh,part,tag,modelPose,shared,targets,output,viewport,scalars);
                }
            }
        }
        if(!transparent){
            targets.refreshRasterDepth(shared.values().camera());composeSurface(targets,scene,opaque,true);}
    }

    /** Distinct source main/drone model streams follow their own real entities. */
    void rigidSwarm(NativeSwarmGrenadePresentation.Cast cast,NativeSolarMcSharedBindings.Frame shared,
            NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,boolean transparent)throws IOException {
        var viewport=targets.createTarget("swarm_model_viewport",1,1,GL30.GL_RGBA32F);targets.clear(viewport,VIEWPORT_CLEAR);
        Opaque opaque=transparent?null:clearRigidTargets(targets);
        boolean drewOpaque=false;
        for(var phase:cast.phases){
            if(phase.stopped||phase.scope!=1&&!phase.targetBolt())continue;
            var poses=phase.mcPose();if(poses.isEmpty())continue;
            var model=models.get(phase.scope==1?"80C3659F":"80C3B0D8");
            Map<String,float[]> inputs=new HashMap<>();for(var row:phase.channels().rows())inputs.put(TAGS.toHexDigits(row.name()),new float[]{Float.intBitsToFloat(row.value().xBits()),Float.intBitsToFloat(row.value().yBits()),Float.intBitsToFloat(row.value().zBits()),Float.intBitsToFloat(row.value().wBits())});
            for(var mesh:model.meshes())for(var item:mesh.source().getAsJsonArray("parts")){
                var part=item.getAsJsonObject();int stage=part.get("render_stage").getAsInt();
                if(stage!=(transparent?7:0)||!part.get("lod").getAsString().endsWith("0"))continue;
                var output=transparent?targets.framebuffer(List.of(scene),true):targets.framebuffer(List.of(opaque.colour(),opaque.normal(),opaque.surface()),true);
                drawRigidPart(model,mesh,part,part.get("material").getAsString(),poses.getFirst(),shared,targets,output,viewport,inputs);if(!transparent)drewOpaque=true;
            }
        }
        if(drewOpaque){targets.refreshRasterDepth(shared.values().camera());composeSurface(targets,scene,opaque,true);}
    }
    private void drawRigidPart(Model model,Mesh mesh,JsonObject part,String tag,NativeSolarWork33.Pose pose,
            NativeSolarMcSharedBindings.Frame shared,NativeSolarMcFrameTargets targets,NativeSolarMaterialGl.Framebuffer output,
            NativeSolarMcFrameTargets.Target viewport,Map<String,float[]> actualInputs){
        drawRigidPart(model,mesh,part,tag,pose,shared,targets,output,viewport,actualInputs,null);
    }
    private void drawRigidPart(Model model,Mesh mesh,JsonObject part,String tag,NativeSolarWork33.Pose pose,
            NativeSolarMcSharedBindings.Frame shared,NativeSolarMcFrameTargets targets,NativeSolarMaterialGl.Framebuffer output,
            NativeSolarMcFrameTargets.Target viewport,Map<String,float[]> actualInputs,float[] mcModelToWorld){
        drawRigidPart(model,mesh,part,tag,pose,shared,targets,output,viewport,actualInputs,mcModelToWorld,part.get("render_stage").getAsInt());
    }
    private void drawRigidPart(Model model,Mesh mesh,JsonObject part,String tag,NativeSolarWork33.Pose pose,
            NativeSolarMcSharedBindings.Frame shared,NativeSolarMcFrameTargets targets,NativeSolarMaterialGl.Framebuffer output,
            NativeSolarMcFrameTargets.Target viewport,Map<String,float[]> actualInputs,float[] mcModelToWorld,int submittedStage){
        drawRigidPart(model,mesh,part,tag,pose,shared,targets,output,viewport,actualInputs,mcModelToWorld,submittedStage,null,0);
    }
    private void drawRigidPart(Model model,Mesh mesh,JsonObject part,String tag,NativeSolarWork33.Pose pose,
            NativeSolarMcSharedBindings.Frame shared,NativeSolarMcFrameTargets targets,NativeSolarMaterialGl.Framebuffer output,
            NativeSolarMcFrameTargets.Target viewport,Map<String,float[]> actualInputs,float[] mcModelToWorld,int submittedStage,
            NativeHunterGoldenPalette.Skin golden,float sourceTime){
        var material=Objects.requireNonNull(materials.get(tag));Map<String,float[]> scalars=new HashMap<>(shared.values().scalarProviders());scalars.putAll(actualInputs);
        Map<String,Object> resources=new HashMap<>(shared.resources());resources.putAll(material.textures());resources.put("frame:Vertex:t2",view(viewport.view()));
        Map<String,float[]> vb=new HashMap<>(shared.values().vertexBuffers());
        if(mesh.colour()!=null)resources.put("frame:Vertex:t0",view(mesh.colour()));
        boolean goldenSkin=golden!=null;
        if(goldenSkin&&!goldenParts.getOrDefault(part,Set.of()).contains(tag))
            throw new IllegalArgumentException("Foreign source cannot enter the Golden palette adapter");
        // An added material can use the rigid vertex ABI even when the base
        // model has a skin stream. Select the palette by the shader consumer,
        // not by the mere presence of that stream on the shared geometry.
        boolean ownSingleBone=mesh.skin()!=null&&"uint".equals(material.vertex().source().layout().resourceType("t1"));
        if(goldenSkin&&mesh.skin()!=null)resources.put("frame:Vertex:t1",view(mesh.skin()));
        if(ownSingleBone&&mesh.rigidJoint()>=0)resources.put("frame:Vertex:t1",view(mesh.skin()));
        else if(ownSingleBone&&!goldenSkin){
            if(!skinnedParts.getOrDefault(part,Set.of()).contains(tag))
                throw new IllegalStateException("Unprepared rigid palette "+tag);
            resources.put("frame:Vertex:t1",view(mesh.skin()));
        }
        var rigidRows=modelRows(model.source(),pose,ownSingleBone,shared.values());
        if(mcModelToWorld!=null)System.arraycopy(mcModelToWorld,0,rigidRows,0,16);
        if(goldenSkin){
            rigidRows=golden.heldRows(sourceTime,rigidRows,Objects.requireNonNull(shared.values().vertexBuffers().get("C_cb12")));
        }else if(ownSingleBone&&mesh.rigidJoint()>=0){
            placeRigidJoint(rigidRows,mesh.rigidJoint(),shared.values());
        }else if(ownSingleBone){
            // C34226's actual selected vertices all consume bone0. Its VS
            // reads rows8..10; publish the actual final held affine after any
            // MC attachment override, retaining original decode/UV/ambient rows.
            for(int row=0;row<3;row++)for(int column=0;column<4;column++)
                rigidRows[32+row*4+column]=rigidRows[column*4+row];
            // The three certified C34226 VS consumers project bone0 output
            // before adding camera7/10 back to world varyings. They require
            // camera-relative palette translation, unlike the first16 world
            // affine kept above. Source view15 is added by the original VS.
            float[] view=Objects.requireNonNull(shared.values().vertexBuffers().get("C_cb12"));
            if(view.length<64)throw new IllegalStateException("Actual sixteen-row own skinned source view required");
            for(int axis=0;axis<3;axis++)rigidRows[35+axis*4]=rigidRows[12+axis]-view[28+axis]-view[60+axis];
        }
        vb.put("C_cb1",rigidRows);
        vb.put("C_cb12",NativeSolarMcFrameBindings.rigidModelVertexRows(shared.values()));
        var pixelRows=shared.values().pixelBuffers();
        // The pickup VS passes the packed position through TEXCOORD5. Its
        // PS multiplies the Z lane by the same model decode scale cb1[5].w.
        if(model.source().get("model").getAsString().equals(twilightPickup)){
            pixelRows=new HashMap<>(pixelRows);
            pixelRows.put("C_cb1",rigidRows);
        }
        draw(material,mainViewStates(submittedStage),scalars,vb,pixelRows,resources,targets,output,vao(mesh,material),part.get("primitive_type").getAsInt(),part.get("index_count").getAsInt(),2L*part.get("index_offset").getAsInt(),false,targets.depthFormat() );
    }

    NativeSolarMcMeshRenderer(NativeSolarSourceAssets assets,NativeSolarMaterialGl device,
                             NativeSolarOriginalMath math,NativeSolarFloatMath scalarMath) throws IOException {
        this(assets,device,math,scalarMath,true);
    }
    /** Menu scenes discover their own model dependencies. They do not install
     * the gameplay material/factory families into a second renderer. */
    NativeSolarMcMeshRenderer(NativeSolarSourceAssets assets,NativeSolarMaterialGl device,
                             NativeSolarOriginalMath math,NativeSolarFloatMath scalarMath,boolean gameplay) throws IOException {
        this.assets=Objects.requireNonNull(assets);this.device=Objects.requireNonNull(device);
        this.math=Objects.requireNonNull(math);this.scalarMath=Objects.requireNonNull(scalarMath);
        distortionDepth=new NativeSolarMcParticleDepth(device);surfaceProgram=prepareSurfaceProgram(device);
        binder=new NativeSolarMcSourcePass(assets,device,math);states=assets.renderStates();
        frameBindings=assets.frameBindings(math);
        if(!gameplay){tripmineAdditionalMaterials=Map.of();return;}
        for(var entry:assets.posedSurfaceMaterials().entrySet())for(String material:entry.getValue()){
            loadMaterial(material);route(material,entry.getKey(),true);
        }
        tripmineAdditionalMaterials=NativeTripmineGrenadePresentation.enabled()
            ?modelAdditionalMaterials(assets.parameter("tripmine_model_override")):Map.of();
        for(var entity:assets.modelEntities()) {
            entities.put((int)Long.parseLong(entity.get("entity").getAsString(),16),entity);
            loadModel(entity.get("model").getAsString());
        }
        for(String material:new String[]{"80C3A6F1","80C3A6F2","80C3A6F3","80C3A6F4","80C3A6F5"}){
            for(var entity:entities.values())bindMaterial(entity.get("model").getAsString(),material);
        }
        if(NativeTripmineGrenadePresentation.enabled()){
            loadModel("80C44B17");
            for(var material:new java.util.LinkedHashSet<>(tripmineAdditionalMaterials.values()))bindMaterial("80C44B17",material);
        }
        if(NativeSwarmGrenadePresentation.enabled()){loadModel("80C3659F");loadModel("80C3B0D8");}
        if(NativeThrowingHammerPresentation.enabled()){loadModel("80C34258");bindMaterial("80C34258","80C38BB9");}
        if(NativeStormsEdgeParticleSourceAssetPins.RUNTIME_ADMITTED)
            // Use the pinned source selection, including its original model
            // buffers and stage0 textures, before a normal paid F can start.
            loadModel(assets.parameter("storms_edge_held_model").get("model").getAsString());
        if(NativeHammerOfSolPresentation.enabled())loadModel(assets.parameter("hammer_of_sol_cast_held_held_model").get("model").getAsString());
        if(NativeBurningMaulHeldSourceAssetPins.RUNTIME_ADMITTED)loadModel(assets.parameter("burning_maul_held_model").get("model").getAsString());
        if(NativeHunterDefaultHeldFactorySourceAssetPins.RUNTIME_ADMITTED)loadModel(assets.parameter("hunter_default_held_factory").get("model").getAsString());
        if(NativeBurningMaulPresentation.enabled()){loadMaterial("80A5A8D3");loadMaterial("80C36A7B");}
        if(NativeHunterGoldenSourceAssetPins.RUNTIME_ADMITTED)
            // Program upload does not admit33426 without its four real inputs.
            loadModel("80C3342C",Set.of("80C33417","80C3341F","80C33424","80C33426"));
        if(NativeProximityKnifePresentation.enabled()){loadModel("80C3E523");bindMaterial("80C3E523","80C3722D");}
        if(NativeHunterSolarKnifePresentation.enabled()){loadModel("80C33F25");loadModel("80C3DCEE");
            for(var material:NativeHunterSolarKnifeModelSources.prepare(assets)){bindMaterial("80C33F25",material);bindMaterial("80C3DCEE",material);}}
        if(NativeBarricadePresentation.enabled())for(String model:List.of("80C33336","80C32F12","80A5AE59","80C339B1"))loadModel(model);
        // Compile the admitted surface transport beside the other programs,
        // before a paid cast can start its clock on the first rendered frame.
        if(NativeSongOfFlamePaidBodySourceAssetPins.RUNTIME_ADMITTED)songSurfaceMaterial(loadMaterial("80A5A64E"));
    }
    private String twilightPickup;
    void preparePhaseModels()throws IOException {
        for(var definition:NativeArcGrenadePhases.currentDefinitions().values.values()){
            if(definition.rigidModel()==null)continue;
            loadModel(definition.rigidModel(),definition.rigidMaterials());
            for(String material:definition.rigidMaterials())bindMaterial(definition.rigidModel(),material);
            if(definition.rigidOverlay()!=null)for(var material:definition.rigidOverlay().stages().values())
                bindMaterial(definition.rigidModel(),material);
        }
        var axe=NativeArcGrenadePhases.twilightModel();
        var relic=axe.relic();

        twilightPickup=relic.tag();
        loadModel(relic.tag(),relic.materials());
        for(String material:relic.materials())bindMaterial(relic.tag(),material);
        for(var layer:NativeArcGrenadePhases.currentDefinitions().relicSurfaces.values()){
            bindMaterial(relic.tag(),layer.material());
            bindMaterial(axe.tag(),layer.material());
        }
    }
    /** Only the certified base parts and their authored Work5 passes. The
     * render session owns the model buffers, the resource device its programs. */
    void prepareHeldModel(String model,Set<String> base,Map<Integer,String> replacements,Map<Integer,String> additions)throws IOException {
        loadModel(model,base);
        for(var tag:replacements.values())bindMaterial(model,tag);
        for(var tag:additions.values())bindMaterial(model,tag);
    }
    void prepareBodyPass(String material,int stage)throws IOException {
        loadMaterial(material);
        route(material,stage,true);
    }
    void prepareSourceMaterial(String actualSourceTag)throws IOException {loadMaterial(actualSourceTag);}
    /** Decode the static source Work5 additional-material table once. Draws
     * still supply their actual age and object-channel values independently. */
    static Map<Integer,String> modelAdditionalMaterials(JsonObject source) {
        Map<Integer,String> selected=new LinkedHashMap<>();var additional=source.getAsJsonArray("additional");
        var materials=source.getAsJsonArray("materials");
        for(int stage=0;stage<additional.size();stage++){
            int index=additional.get(stage).getAsInt();if(index>=0)selected.put(stage,materials.get(index).getAsString());
        }
        return Map.copyOf(selected);
    }
    private final Map<JsonObject,Set<String>> skinnedParts=new java.util.IdentityHashMap<>(),goldenParts=new java.util.IdentityHashMap<>();
    // Static predicates run after the owner proofs and override passes have been installed.
    // At draw time only the actual part/material pairing can change.
    void preparePalettes(){
        for(var model:models.values())for(var mesh:model.meshes()){
            if(mesh.skin()==null||mesh.rigidJoint()>=0)continue;
            String id=model.source().get("model").getAsString();
            for(var value:mesh.source().getAsJsonArray("parts")){
                var part=value.getAsJsonObject();
                // GripStock0, MainGeom0 and other authored LOD0 streams must match the draw selector.
                String lod=part.get("lod").getAsString();
                if(!lod.endsWith("0")||part.get("material").isJsonNull())continue;
                for(String tag:mesh.vaos().keySet()){
                    if("80C3342C".equals(id)){
                        if(NativeHunterGoldenSourceAssetPins.RUNTIME_ADMITTED&&"MainGeom0".equals(lod)&&tag.equals(part.get("material").getAsString()))
                            goldenParts.computeIfAbsent(part,k->new java.util.HashSet<>()).add(tag);
                        continue;
                    }
                    if(!"uint".equals(preparedMaterial(tag).vertex().source().layout().resourceType("t1")))continue;
                    if(("80C34226".equals(id)&&Set.of("80C3421A","80C3421E","80C34220").contains(tag))
                        ||NativeBurningMaulHeldSource.certified(model.source(),mesh.source(),part,tag)
                        ||NativeHunterDefaultHeldFactory.certified(model.source(),mesh.source(),part,tag)
                        ||NativeBladeBarrageHeldSource.certified(model.source(),mesh.source(),part,tag)
                        ||NativeDaybreakHeldSource.certified(model.source(),mesh.source(),part,tag)
                        ||NativeStormsEdgeHeldSource.certified(model.source(),mesh.source(),part,tag)
                        ||NativeArcStaffHeldSource.certified(model.source(),mesh.source(),part,tag)
                        ||NativeWellOfRadiancePresentation.certified(model.source(),mesh.source(),part,tag))
                        skinnedParts.computeIfAbsent(part,k->new java.util.HashSet<>()).add(tag);
                }
            }
        }
    }
    private Model preparedModel(String tag){
        var model=models.get(tag);
        if(model==null)throw new IllegalStateException("Unregistered skill model "+tag);
        return model;
    }
    private Material preparedMaterial(String tag){
        var material=materials.get(tag);
        if(material==null)throw new IllegalStateException("Unregistered skill material "+tag);
        return material;
    }
    void bindMaterial(String model,String material)throws IOException {
        var pass=loadMaterial(material);
        for(var mesh:preparedModel(model).meshes())prepareVao(mesh,pass);
    }
    void bindHeld(JsonObject proof)throws IOException {
        var tag=proof.get("model").getAsString();
        var selected=proof.get("material").getAsString();
        loadModel(tag,Set.of(selected));
        bindMaterial(tag,selected);
    }
    private Material loadMaterial(String tag) throws IOException {
        Material old=materials.get(tag);if(old!=null)return old;
        var vertex=assets.stage(tag,"Vertex");var pixel=assets.stage(tag,"Pixel");
        Map<String,Object> textures=new HashMap<>(assets.materialTextureProviders(device,vertex));
        textures.putAll(assets.materialTextureProviders(device,pixel));
        var value=new Material(vertex,pixel,device.createRaster(assets.stageText(tag,"Vertex"),assets.stageText(tag,"Pixel")),Map.copyOf(textures));
        materials.put(tag,value);return value;
    }
    private Material songSurfaceMaterial(Material original)throws IOException {
        if(songSurfaceMaterial==null){String tag=original.vertex().material();
            songSurfaceMaterial=new Material(original.vertex(),original.pixel(),
                    device.createSongSurfaceRaster(assets.stageText(tag,"Vertex"),assets.stageText(tag,"Pixel")),original.textures());}
        return songSurfaceMaterial;
    }
    private static boolean goldenPrewarmPart(JsonObject row,Set<String> admitted) {
        int stage=row.get("render_stage").getAsInt();String material=row.get("material").getAsString();
        return (stage==0||stage==7)&&Set.of("80C33417","80C3341F","80C33424","80C33426").contains(material)
            &&admitted.contains(material);
    }
    private void loadModel(String tag) throws IOException {loadModel(tag,null);}
    private void loadModel(String tag,Set<String> admitted) throws IOException {
        if(models.containsKey(tag))return;
        var source=assets.modelDefinition(tag);List<Mesh> meshes=new ArrayList<>();
        for(JsonElement item:source.getAsJsonArray("meshes")) {
            var mesh=item.getAsJsonObject();
            Mesh binding=null;
            for(JsonElement part:mesh.getAsJsonArray("parts")) {
                var row=part.getAsJsonObject();
                // Every MC model draw below selects the authored LOD0. Other
                // retained LODs must not demand unselected shaders at startup.
                if(!row.get("lod").getAsString().endsWith("0")||row.get("render_stage").getAsInt()==23)continue;
                // Only Golden's actual main-view passes are selected by its
                // caller. Preserve all parts and the full geometry tag cache;
                // alternate passes are installed by their owning selectors.
                if(admitted!=null&&!tag.equals("80C3342C")&&(row.get("material").isJsonNull()||!admitted.contains(row.get("material").getAsString())))continue;
                if(tag.equals("80C3342C")&&admitted!=null&&!goldenPrewarmPart(row,admitted))continue;
                // The current Maul held bridge submits only its certified
                // original pass0/7. Other retained source passes remain an
                // unimplemented boundary, not depth-only or missing shaders
                // of the current draw. Do not prewarm them as selected.
                if(tag.equals("80C3B392")&&row.get("render_stage").getAsInt()!=0&&row.get("render_stage").getAsInt()!=7)continue;
                if(tag.equals("80C35066")&&row.get("render_stage").getAsInt()!=0)continue;
                if(tag.equals("80C33608")&&row.get("render_stage").getAsInt()!=0)continue;
                String material=row.get("material").getAsString();
                // Source category9 is an auxiliary scene view (see mainViewStates).
                // Swarm's C3671B is not selected by this MC main-view consumer.
                boolean pixel=assets.hasStage(material,"Pixel");
                if(row.get("render_stage").getAsInt()==9&&!pixel)continue;
                if(binding==null)binding=uploadMesh(mesh);
                if(pixel)prepareVao(binding,loadMaterial(material));
            }
            if(binding!=null)meshes.add(binding);
        }
        models.put(tag,new Model(source,List.copyOf(meshes)));
    }
    private Mesh uploadMesh(JsonObject mesh)throws IOException {
        int joint=mesh.has("rigid_joint")?mesh.get("rigid_joint").getAsInt():-1;
        int vb0=0,vb1=0,index=0,indexBytes=0;
        NativeSolarMaterialGl.TextureView skin=null,colour=null;
        for(var buffer:mesh.getAsJsonArray("buffers")){
            var row=buffer.getAsJsonObject();
            String resource=row.get("tag").getAsString();
            int uploaded=assets.uploadModelBuffer(device,resource);
            switch(row.get("role").getAsString()){
                case "vertex0" -> vb0=uploaded;
                case "vertex1" -> vb1=uploaded;
                case "indices" -> {index=uploaded;indexBytes=assets.modelBufferBytes(resource);}
                case "single_pass_skinning" -> skin=device.createBufferSrv(uploaded,GL30.GL_R32UI,0,assets.modelBufferBytes(resource),"uint",new int[4]);
                case "colour" -> colour=device.createBufferSrv(uploaded,GL11.GL_RGBA8,0,assets.modelBufferBytes(resource),"float",new int[4]);
            }
        }
        return new Mesh(mesh,joint,vb0,vb1,index,indexBytes,skin,colour,new HashMap<>());
    }
    /** Static menu geometry and shader preparation. The source export proves
     * the selected vertex indices, one original skin word and palette bone0;
     * each actor supplies its decoded bone pose multiplied by inverse bind. */
    void prepareMenuModel(String tag,Set<String> admitted,Set<String> additional)throws IOException {
        var source=assets.modelDefinition(tag);var selected=new LinkedHashSet<String>();
        for(var m:source.getAsJsonArray("meshes"))for(var p:m.getAsJsonObject().getAsJsonArray("parts")){
            var part=p.getAsJsonObject();int stage=part.get("render_stage").getAsInt();
            if(part.get("lod").getAsString().endsWith("0")&&(stage==0||stage==7)&&admitted.contains(part.get("material").getAsString())){
                String material=part.get("material").getAsString();
                selected.add(material);route(material,stage,false);
            }
        }
        loadModel(tag,selected);selected.addAll(additional);
        for(String material:additional)route(material,7,false);
        for(String material:selected){loadMaterial(material);var v=materials.get(material).vertex();
            var layout=v.source().layout();
            if(layout.rows("C_cb1")!=24||layout.rows("C_cb12")!=16)
                throw new IOException("Menu affine skin ABI changed: "+material);
            for(var mesh:models.get(tag).meshes()){
                if(!mesh.source().has("menu_matrix_skin_proof")||mesh.skin()==null)throw new IOException("Menu source skin proof absent");
                if(layout.hasResource("t0")&&mesh.colour()==null)throw new IOException("Menu vertex colour consumer has no original stream");
                prepareVao(mesh,materials.get(material));
            }
        }
    }
    void prepareMenuTargets(NativeSolarMcFrameTargets targets){
        var prepared=rigidTargets(targets);targets.framebuffer(List.of(prepared.colour(),prepared.normal(),prepared.surface()),true);var viewport=targets.createTarget("menu_model_viewport",1,1,GL30.GL_RGBA32F);
        targets.clear(viewport,VIEWPORT_CLEAR);
        targets.framebuffer(List.of(targets.scene(),targets.normals(),targets.surface(),targets.roughWorldNormals(),targets.diffuseFractionForWrite()),false);
    }
    private static Opaque rigidTargets(NativeSolarMcFrameTargets targets){
        int w=targets.width(),h=targets.height();
        var colour=targets.createTarget("rigid_colour",w,h,GL30.GL_RGBA16F);
        var normal=targets.createTarget("rigid_normal",w,h,GL30.GL_RGBA16F);
        var surface=targets.createTarget("rigid_surface",w,h,GL30.GL_RGBA16F);
        return new Opaque(colour,normal,surface,normal);
    }
    private static final float[] VIEWPORT_CLEAR={0,0,1,1};
    private static final float[] ZERO=new float[4];
    private static Opaque clearRigidTargets(NativeSolarMcFrameTargets targets){
        var t=rigidTargets(targets);
        targets.clear(t.colour(),ZERO);targets.clear(t.normal(),ZERO);targets.clear(t.surface(),ZERO);
        return t;
    }
    void menuModel(String tag,Set<String> admitted,NativeSolarWork33.Pose palette,Map<String,float[]> actualInputs,List<String> additions,
                   NativeSolarMcSharedBindings.Frame shared,NativeSolarMcFrameTargets targets,boolean transparent)throws IOException {
        var model=Objects.requireNonNull(models.get(tag));int stage=transparent?7:0;Opaque opaque=null;
        for(var mesh:model.meshes())for(var value:mesh.source().getAsJsonArray("parts")){
            var part=value.getAsJsonObject();if(!part.get("lod").getAsString().endsWith("0"))continue;
            int original=part.get("render_stage").getAsInt();
            if(original==stage&&admitted.contains(part.get("material").getAsString())){
                if(!transparent&&opaque==null)opaque=clearRigidTargets(targets);
                menuPart(model,mesh,part,part.get("material").getAsString(),palette,actualInputs,shared,targets,opaque,stage);}
            if(transparent&&original==0)for(String addition:additions)menuPart(model,mesh,part,addition,palette,actualInputs,shared,targets,null,7);
        }
        if(opaque!=null){targets.refreshRasterDepth(shared.values().camera());composeSurface(targets,targets.scene(),opaque,true,true);}
    }
    private void menuPart(Model model,Mesh mesh,JsonObject part,String tag,NativeSolarWork33.Pose palette,
                          Map<String,float[]> inputs,NativeSolarMcSharedBindings.Frame shared,NativeSolarMcFrameTargets targets,Opaque opaque,int stage)throws IOException {
        var material=Objects.requireNonNull(materials.get(tag));var values=shared.values();
        var rows=modelRows(model.source(),palette,true,values);var camera=values.vertexBuffers().get("C_cb12");
        for(int axis=0;axis<3;axis++)rows[35+axis*4]=rows[12+axis]-camera[28+axis]-camera[60+axis];
        var vertex=new HashMap<>(values.vertexBuffers());vertex.put("C_cb1",rows);vertex.put("C_cb12",NativeSolarMcFrameBindings.rigidModelVertexRows(values));
        var providers=new HashMap<>(shared.resources());providers.putAll(material.textures());providers.put("frame:Vertex:t1",view(mesh.skin()));
        if(mesh.colour()!=null)providers.put("frame:Vertex:t0",view(mesh.colour()));
        var scalars=new HashMap<>(values.scalarProviders());scalars.putAll(inputs);
        draw(material,mainViewStates(stage),scalars,vertex,values.pixelBuffers(),providers,targets,
                sourceOutput(tag,stage,targets,targets.scene(),opaque),vao(mesh,material),part.get("primitive_type").getAsInt(),part.get("index_count").getAsInt(),2L*part.get("index_offset").getAsInt(),false);
    }
    Result frame(NativeSolarGrenadeFactory.Cast cast,NativeSolarMcSharedBindings.Frame shared,
                 NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene) {
        var result=opaque(cast,shared,targets,scene);translucent(cast,shared,targets,scene);return result;
    }
    Result opaque(NativeSolarGrenadeFactory.Cast cast,NativeSolarMcSharedBindings.Frame shared,
                  NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene) {
        boolean drawn=drawOwned(cast,shared,targets,scene,OPAQUE_STAGES);
        return new Result(scene,drawn);
    }
    void translucent(NativeSolarGrenadeFactory.Cast cast,NativeSolarMcSharedBindings.Frame shared,
                     NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene) {
        //Stage9 is retained in the source asset but the MC scene has no
        //original auxiliary/reflection-view provider. Drawing its duplicate
        //parts here would add the same emissive surface a second time.
        drawOwned(cast,shared,targets,scene,TRANSPARENT_STAGES);drawMcSurfaces(cast,shared,targets,scene,false);
    }
    void firstPersonSurface(NativeSolarGrenadeFactory.Cast cast,NativeSolarMcSharedBindings.Frame shared,
                            NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene) {
        var camera=NativeSolarMcFrame.captureHand(cast.space(),targets.width(),targets.height());
        var actual=frameBindings.capture(camera,shared.values().environment());
        Map<String,float[]> scalars=new HashMap<>(shared.values().scalarProviders());scalars.putAll(actual.scalarProviders());
        Map<String,float[]> vertex=new HashMap<>(shared.values().vertexBuffers());vertex.putAll(actual.vertexBuffers());
        Map<String,float[]> pixel=new HashMap<>(shared.values().pixelBuffers());pixel.putAll(actual.pixelBuffers());
        var hand=new NativeSolarMcFrameBindings.Frame(camera,actual.environment(),scalars,vertex,pixel,shared.values().computeBuffers());
        drawMcSurfaces(cast,shared.withValues(hand),targets,scene,true);
    }
    private static final int[] OPAQUE_STAGES={0,3},TRANSPARENT_STAGES={7};
    private boolean drawOwned(NativeSolarGrenadeFactory.Cast cast,NativeSolarMcSharedBindings.Frame shared,
                              NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,int[] stages) {
        Opaque opaque=null;
        NativeSolarMcFrameTargets.Target viewport=null;
        for(int stage:stages)for(var node:cast.originalNodes()) {
            if(node.actor().retired())continue;
            JsonObject entity=entities.get(node.actor().wrapperTag());if(entity==null)continue;
            var model=models.get(entity.get("model").getAsString());
            NativeSolarMcModelOverrides.Model instance=null;
            NativeSolarMaterialGl.Framebuffer output=null;
            int drawMask=0,passes=0;
            for(var mesh:model.meshes())for(JsonElement item:mesh.source().getAsJsonArray("parts")) {
                var part=item.getAsJsonObject();
                if(part.get("render_stage").getAsInt()!=stage||!part.get("lod").getAsString().endsWith("0"))continue;
                if(output==null){
                    if(viewport==null){
                        viewport=targets.createTarget("solar_mesh_full_viewport",1,1,GL30.GL_RGBA32F);
                        targets.clear(viewport,VIEWPORT_CLEAR);
                        if(stage!=7){
                            int w=targets.width(),h=targets.height();
                            opaque=new Opaque(targets.createTarget("solar_mesh_colour",w,h,GL30.GL_RGBA16F),
                                    targets.createTarget("solar_mesh_normal",w,h,GL30.GL_RGBA16F),
                                    targets.createTarget("solar_mesh_surface",w,h,GL30.GL_RGBA16F),
                                    targets.createTarget("solar_mesh_mask",w,h,GL30.GL_RGBA16F));
                            targets.clear(opaque.colour(),ZERO);targets.clear(opaque.normal(),ZERO);
                            targets.clear(opaque.surface(),ZERO);targets.clear(opaque.mask(),ZERO);
                        }
                    }
                    output=stage==0?targets.framebuffer(List.of(opaque.colour(),opaque.normal(),opaque.surface()),true)
                            :targets.framebuffer(List.of(stage==3?opaque.mask():scene),true);
                    for(var row:cast.modelOverrides().models(node.originalEntity2C(),false))
                        if(row.componentOwner()==node.actor().sourceId()){instance=row;break;}
                    drawMask=mask(instance,stage,cast.modelOverrides());
                    passes=1+Integer.bitCount((drawMask>>>5)&15);
                }
                for(int pass=0;pass<passes;pass++) {
                    var selected=instance.state().selectOriginal(stage,pass,drawMask,cast.modelOverrides());
                    if(pass==0||selected!=null)drawPart(cast,node,model,mesh,part,selected,shared,targets,output,viewport);
                }
            }
        }
        if(opaque!=null){
            targets.refreshRasterDepth(shared.values().camera());
            composeSurface(targets,scene,opaque);
        }
        return viewport!=null;
    }
    private void composeSurface(NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,Opaque source) {
        composeSurface(targets,scene,source,false);
    }
    private void composeSurface(NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,Opaque source,boolean encodedNormalCoverage) {
        composeSurface(targets,scene,source,encodedNormalCoverage,true);
    }
    private void composeSurface(NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,Opaque source,boolean encodedNormalCoverage,boolean publishWorldGeometry) {
        composeSurface(surfaceProgram,targets,scene,source,encodedNormalCoverage,publishWorldGeometry);
    }
    record SurfaceProgram(int id,int coverage,int twilight) {}
    static SurfaceProgram prepareSurfaceProgram(NativeSolarMaterialGl device){
        int id=device.hostRasterProgram(SURFACE_VERTEX,SURFACE_PIXEL);
        int unit=0;
        for(var name:List.of("SourceColour","SourceNormal","SourceSurface","SourceMask"))
            org.lwjgl.opengl.GL41.glProgramUniform1i(id,GL20.glGetUniformLocation(id,name),unit++);
        return new SurfaceProgram(id,GL20.glGetUniformLocation(id,"EncodedNormalCoverage"),GL20.glGetUniformLocation(id,"TwilightDiffuse"));
    }
    /** Shared MC transport for original category0 colour/normal/surface output.
     * Geometry and particles retain the same material packing and depth owner. */
    static void composeSurface(SurfaceProgram surfaceProgram,NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,Opaque source,boolean encodedNormalCoverage,boolean publishWorldGeometry) {
        composeSurface(surfaceProgram,targets,scene,source,encodedNormalCoverage,publishWorldGeometry,false);
    }
    private static void composeSurface(SurfaceProgram surfaceProgram,NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,Opaque source,boolean encodedNormalCoverage,boolean publishWorldGeometry,boolean twilight) {
        var attachments=List.of(scene,targets.normals(),targets.surface(),targets.roughWorldNormals(),targets.diffuseFractionForWrite());
        var output=targets.framebuffer(attachments,false);
        GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,output.framebuffer());GL11.glViewport(0,0,targets.width(),targets.height());
        GL11.glDisable(GL11.GL_DEPTH_TEST);GL11.glDepthMask(false);GL11.glDisable(GL11.GL_STENCIL_TEST);GL11.glDisable(GL11.GL_CULL_FACE);GL11.glDisable(GL11.GL_SCISSOR_TEST);GL11.glDisable(GL30.GL_FRAMEBUFFER_SRGB);
        GL20.glDrawBuffers(new int[]{GL30.GL_COLOR_ATTACHMENT0,GL30.GL_COLOR_ATTACHMENT1,
            GL30.GL_COLOR_ATTACHMENT2,GL30.GL_COLOR_ATTACHMENT3,GL30.GL_COLOR_ATTACHMENT4});
        for(int i=0;i<attachments.size();i++){
            GL30.glDisablei(GL11.GL_BLEND,i);
            boolean write=i==0||i==4||publishWorldGeometry;
            GL30.glColorMaski(i,write,write,write,write);
        }
        org.lwjgl.opengl.GL41.glBindProgramPipeline(0);GL20.glUseProgram(surfaceProgram.id());GL30.glBindVertexArray(targets.fullscreenVao());
        GL20.glUniform1i(surfaceProgram.coverage(),encodedNormalCoverage?1:0);
        GL20.glUniform1i(surfaceProgram.twilight(),twilight?1:0);
        var views=List.of(source.colour(),source.normal(),source.surface(),source.mask());
        for(int i=0;i<views.size();i++) {org.lwjgl.opengl.GL13.glActiveTexture(org.lwjgl.opengl.GL13.GL_TEXTURE0+i);org.lwjgl.opengl.GL33.glBindSampler(i,0);GL11.glBindTexture(GL11.GL_TEXTURE_2D,views.get(i).view().texture());}
        GL11.glDrawArrays(GL11.GL_TRIANGLES,0,3);GL20.glUseProgram(0);
    }
    private int mask(NativeSolarMcModelOverrides.Model model,int stage,NativeSolarMcModelOverrides pool) {
        int mask=1;var slots=model.state();
        for(int slot=0;slot<4;slot++)if(slots.handle(slot)!=-1) {
            var def=pool.originalEntry(slots.handle(slot)).definition();
            if((def.maskC()&(1<<stage))!=0)mask|=1<<(slot+1);
            if((def.mask8()&(1<<stage))!=0)mask|=1<<(slot+5);
        }return mask;
    }
    private void drawPart(NativeSolarGrenadeFactory.Cast cast,NativeSolarChildActors.Node node,Model model,Mesh mesh,
            JsonObject part,NativeSolarModelOverrides.Selection selected,NativeSolarMcSharedBindings.Frame shared,
            NativeSolarMcFrameTargets targets,NativeSolarMaterialGl.Framebuffer output,NativeSolarMcFrameTargets.Target viewport) {
        String tag=selected==null?part.get("material").getAsString():TAGS.toHexDigits(selected.actualMaterialResource());
        var material=Objects.requireNonNull(materials.get(tag));Map<String,float[]> scalars=new HashMap<>(shared.values().scalarProviders());
        if(selected!=null)overrideInputs(cast,selected,scalars);
        Map<String,Object> resources=new HashMap<>(shared.resources());resources.putAll(material.textures());
        if(mesh.skin()!=null)resources.put("frame:Vertex:t1",view(mesh.skin()));
        resources.put("frame:Vertex:t2",view(viewport.view()));
        var pose=cast.actors().originalEntityPose(node.originalEntity2C());
        Map<String,float[]> vb=new HashMap<>(shared.values().vertexBuffers());vb.put("C_cb1",modelRows(model.source(),pose,mesh.skin()!=null,shared.values()));
        draw(material,mainViewStates(part.get("render_stage").getAsInt()),scalars,vb,shared.values().pixelBuffers(),resources,targets,output,
                vao(mesh,material),part.get("primitive_type").getAsInt(),part.get("index_count").getAsInt(),2L*part.get("index_offset").getAsInt(),false);
    }
    private void overrideInputs(NativeSolarGrenadeFactory.Cast cast,NativeSolarModelOverrides.Selection selected,Map<String,float[]> scalars) {
        var owner=cast.actors().children().require(selected.entry().componentOwner24());
        NativeSolarSequenceExecution found=null;
        for(var sequence:cast.originalAssembly(owner).originalSequences())
            if(sequence.works().originalOwnedWorks().hasOriginal5(selected.entry().originalWorkIndex())){if(found!=null)throw new IllegalStateException("Ambiguous original Work5");found=sequence;}
        found=Objects.requireNonNull(found,"Work5 pool owner does not identify an actual assembled Work");
        var values=found.works().originalOwnedWorks().original3434e0(selected.entry().originalWorkIndex());
        NativeSolarMcFrameBindings.scalar(scalars,"44:0:float",values.age());
        NativeSolarMcFrameBindings.scalar(scalars,"44:1:float",values.strength());
        var channels=found.routes().originalObjectChannels19107B0();
        for(String hash:new String[]{"414428AF","9EAFCBCF","23F78DB7","D3583E54"}) {
            var v=channels.originalOp92((int)Long.parseLong(hash,16));
            scalars.put(hash,new float[]{Float.intBitsToFloat(v.xBits()),Float.intBitsToFloat(v.yBits()),Float.intBitsToFloat(v.zBits()),Float.intBitsToFloat(v.wBits())});
        }
    }
    private void drawMcSurfaces(NativeSolarGrenadeFactory.Cast cast,NativeSolarMcSharedBindings.Frame shared,
            NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,boolean firstPerson) {
        for(var group:cast.modelOverrides().modelGroups())for(var model:group)if(model.componentTag()==0) {
            var carrier=cast.actors().originalMcColliderForEntity(model.entity());
            if(!(carrier instanceof AbstractClientPlayer player))continue;
            var view=player==Minecraft.getInstance().getCameraEntity()&&Minecraft.getInstance().options.getCameraType().isFirstPerson()
                    ?GuardianPoseSockets.View.FIRST_PERSON:GuardianPoseSockets.View.THIRD_PERSON;
            if((view==GuardianPoseSockets.View.FIRST_PERSON)!=firstPerson)continue;
            var surface=NativeSolarMcMeshCapture.current(player,view);if(surface==null)continue; //Actual model was not drawn this frame.
            int mask=mask(model,7,cast.modelOverrides());int count=Integer.bitCount((mask>>>5)&15);
            for(int pass=1;pass<=count;pass++) {
                var selected=model.state().selectOriginal(7,pass,mask,cast.modelOverrides());if(selected==null)continue;
                //All three owned6CEF profiles choose additional10[7]=0.
                //Other declared variants require their actual skin-provider
                //ABI; they are not interchangeable MC surface shaders.
                if(selected.actualMaterialResource()!=0x80C3A6F1)throw new IllegalArgumentException("New MC surface material requires its actual ABI adapter");
                var material=materials.get("80C3A6F1");
                var vertices=capturedVertices(cast,surface);
                Map<String,float[]> overrides=new HashMap<>(8);
                overrideInputs(cast,selected,overrides);
                var scalars=NativeRenderBindings.duringBind(shared.values().scalarProviders(),overrides);
                var vb=NativeRenderBindings.duringBind(shared.values().vertexBuffers(),Map.of("C_cb1",SURFACE_ROWS));
                var resources=NativeRenderBindings.duringBind(shared.resources(),material.textures());
                int vao=uploadCaptured(vertices,material);
                //At finishFrame, captureCompletedColour stores the actual hand
                //depth in depthRaster while retaining the world's sample depth
                //for screen history. The hand projection above matches it.
                //981F0E supplies the secondary-view category7 defaults. The
                //MC hand uses its captured hand depth/projection; world
                //players use the primary view. Captured MC quads do not have
                //the native model winding ABI, so this provider explicitly
                //uses no culling and no Destiny stencil classification.
                var passStates=firstPerson?BODY_FP:BODY_TP;
                draw(material,passStates,scalars,vb,shared.values().pixelBuffers(),resources,targets,targets.framebuffer(List.of(scene),true),vao,3,vertices.remaining()/64,0,true);
            }
        }
    }
    /** Original additional material on the player's actual posed MC quads.
     * Callers provide that Work5's selected material, age, strength and named
     * inputs. The hand uses the captured hand projection and actual hand depth. */
    int posedSurfaceSource(AbstractClientPlayer player,NativeSolarMcSpace space,String tag,
            Map<String,float[]> actualInputs,NativeSolarMcSharedBindings.Frame shared,
            NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,boolean firstPerson)throws IOException {
        return posedSurfaceSource((net.minecraft.world.entity.LivingEntity)player,space,tag,actualInputs,shared,targets,scene,firstPerson);
    }
    /** The exact same material/depth path on a captured Living body. It does
     * not manufacture a native9436 provider or a replacement character mesh. */
    int posedSurfaceSource(net.minecraft.world.entity.LivingEntity player,NativeSolarMcSpace space,String tag,
            Map<String,float[]> actualInputs,NativeSolarMcSharedBindings.Frame shared,
            NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,boolean firstPerson)throws IOException {
        return posedSurfaceSource(player,space,tag,actualInputs,shared,targets,scene,firstPerson,null);
    }
    /** Optional caller-owned MC object rows for source pixel programs which
     * also read their surface position scale. Existing materials keep their ABI. */
    int posedSurfaceSource(net.minecraft.world.entity.LivingEntity player,NativeSolarMcSpace space,String tag,
            Map<String,float[]> actualInputs,NativeSolarMcSharedBindings.Frame shared,
            NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,boolean firstPerson,
            float[] actualMcObjectRows)throws IOException {
        return posedSurfaceSource(player,space,tag,actualInputs,shared,targets,scene,firstPerson,actualMcObjectRows,null);
    }
    /** Song's position noise and object translation use one actual owner root. */
    int posedSongPaidSurfaceSource(net.minecraft.world.entity.LivingEntity player,NativeSolarMcSpace space,String tag,
            Map<String,float[]> actualInputs,NativeSolarMcSharedBindings.Frame shared,
            NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,boolean firstPerson,
            NativeSongOfFlamePaidBodySurface.McSurfaceFrame actualSurfaceFrame)throws IOException {
        return posedSurfaceSource(player,space,tag,actualInputs,shared,targets,scene,firstPerson,
                actualSurfaceFrame.objectRows(),actualSurfaceFrame);
    }
    private int posedSurfaceSource(net.minecraft.world.entity.LivingEntity player,NativeSolarMcSpace space,String tag,
            Map<String,float[]> actualInputs,NativeSolarMcSharedBindings.Frame shared,
            NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,boolean firstPerson,
            float[] actualMcObjectRows,NativeSongOfFlamePaidBodySurface.McSurfaceFrame actualSurfaceFrame)throws IOException {
        var view=player==Minecraft.getInstance().getCameraEntity()&&Minecraft.getInstance().options.getCameraType().isFirstPerson()
                ?GuardianPoseSockets.View.FIRST_PERSON:GuardianPoseSockets.View.THIRD_PERSON;
        if((view==GuardianPoseSockets.View.FIRST_PERSON)!=firstPerson)return 0;
        var surface=NativeSolarMcMeshCapture.current(player,view);if(surface==null)return 0;
        var material=preparedMaterial(tag);
        var current=posedSurfaceFrame(shared,space,targets,firstPerson);
        if(actualSurfaceFrame!=null)return drawSongBindSurface(player,space,tag,actualInputs,current,shared.resources(),targets,scene,
                firstPerson,surface,actualSurfaceFrame,material);
        // MC attachment of Sentinel's active Work 40 to its mounted shield.
        var shield=!firstPerson&&tag.equals("80A5BABC")?NativeVoidShieldMaterial.current(player):null;
        var vertices=capturedVertices(space,surface,actualSurfaceFrame,shield);
        var scalars=NativeRenderBindings.duringBind(current.scalarProviders(),actualInputs);
        var vertex=new HashMap<>(current.vertexBuffers());
        var sourceRoute=route(tag,7,true);int rigidRows=sourceRoute.rigidRows();
        var objectRows=actualMcObjectRows==null?mcSurfaceRows():actualMcObjectRows;
        // Ascension passes the packed POSITION.z through TEXCOORD5, independently
        // of cb1[4..5] decompression. Restore its signed mesh-local range so the
        // ramp does not slide as the guardian rises above the cast origin.
        if(tag.equals("80C37D74")&&actualMcObjectRows==null&&vertices.hasRemaining()){
            float low=Float.POSITIVE_INFINITY,high=Float.NEGATIVE_INFINITY;
            for(int i=8;i<vertices.limit();i+=64){
                float z=vertices.getFloat(i);
                low=Math.min(low,z);high=Math.max(high,z);
            }
            float radius=(high-low)*.5f,center=(low+high)*.5f;
            if(radius>0){
                objectRows[18]=radius;objectRows[22]=center;
                for(int i=8;i<vertices.limit();i+=64)vertices.putFloat(i,(vertices.getFloat(i)-center)/radius);
            }
        }
        if(objectRows.length<rigidRows*4)throw new IOException("Incomplete MC surface object rows");
        vertex.put("C_cb1",java.util.Arrays.copyOf(objectRows,rigidRows*4));
        var pixel=new HashMap<>(current.pixelBuffers());
        if(actualMcObjectRows!=null)pixel.put("C_cb1",objectRows.clone());
        // C3A6F1 and301C6 subtract cb12[7], multiply only VP columns0..2 and
        // adds cb12[14]. Its actual consumer needs the rigid clip offset;
        // the ordinary View row14 contains a different translation. Captured
        // MC vertices already include the target's complete world pose.
        // Keep this selected material bridge valid for Living/Player targets.
        if(sourceRoute.rigidClipOffset())vertex.put("C_cb12",NativeSolarMcFrameBindings.rigidModelVertexRows(current));
        var resources=new HashMap<>(shared.resources());resources.putAll(material.textures());
        var passStates=firstPerson?BODY_FP:BODY_TP;
            draw(material,passStates,scalars,vertex,pixel,resources,targets,targets.framebuffer(List.of(scene),true),
                    uploadCaptured(vertices,material),3,vertices.remaining()/64,0,true,targets.depthFormat());
        return vertices.remaining()/64;
    }
    /** Main-view source G-buffer material on the same captured body used by
     * emission and distortion. No native shadow/reflection pass is replayed
     * into the colour view. Resource preparation owns the selected material. */
    int posedSurfaceSourceOpaque(net.minecraft.world.entity.LivingEntity player,NativeSolarMcSpace space,String tag,
            Map<String,float[]> actualInputs,NativeSolarMcSharedBindings.Frame shared,
            NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,boolean firstPerson)throws IOException {
        var view=player==Minecraft.getInstance().getCameraEntity()&&Minecraft.getInstance().options.getCameraType().isFirstPerson()
            ?GuardianPoseSockets.View.FIRST_PERSON:GuardianPoseSockets.View.THIRD_PERSON;
        if((view==GuardianPoseSockets.View.FIRST_PERSON)!=firstPerson)return 0;
        var surface=NativeSolarMcMeshCapture.current(player,view);if(surface==null)return 0;
        var material=Objects.requireNonNull(materials.get(tag),"Source body material must be prepared before draw");
        var current=posedSurfaceFrame(shared,space,targets,firstPerson);
        var vertices=capturedVertices(space,surface,null,null);
        var sourceRoute=route(tag,0,true);
        var scalars=NativeRenderBindings.duringBind(current.scalarProviders(),actualInputs);
        var vertex=new HashMap<>(current.vertexBuffers());
        vertex.put("C_cb1",java.util.Arrays.copyOf(SURFACE_ROWS,sourceRoute.rigidRows()*4));
        if(sourceRoute.rigidClipOffset())vertex.put("C_cb12",NativeSolarMcFrameBindings.rigidModelVertexRows(current));
        var bindings=new HashMap<>(shared.resources());bindings.putAll(material.textures());
        int w=targets.width(),h=targets.height();
        var colour=targets.createTarget("solar_posed_colour",w,h,GL30.GL_RGBA16F);
        var normal=targets.createTarget("solar_posed_normal",w,h,GL30.GL_RGBA16F);
        var properties=targets.createTarget("solar_posed_surface",w,h,GL30.GL_RGBA16F);
        targets.clear(colour,ZERO);targets.clear(normal,ZERO);targets.clear(properties,ZERO);
        draw(material,mainViewStates(0),scalars,vertex,current.pixelBuffers(),bindings,targets,
            targets.framebuffer(List.of(colour,normal,properties),true),uploadCaptured(vertices,material),
            3,vertices.remaining()/64,0,true);
        targets.refreshRasterDepth(current.camera());
        composeSurface(targets,scene,new Opaque(colour,normal,properties,normal),true,!firstPerson);
        return vertices.remaining()/64;
    }
    private NativeSolarMcFrameBindings.Frame posedSurfaceFrame(NativeSolarMcSharedBindings.Frame shared,
            NativeSolarMcSpace space,NativeSolarMcFrameTargets targets,boolean firstPerson){
        var current=shared.values();if(!firstPerson)return current;
        var camera=NativeSolarMcFrame.captureHand(space,targets.width(),targets.height());
        var actual=frameBindings.capture(camera,current.environment());
        var scalars=new HashMap<>(current.scalarProviders());scalars.putAll(actual.scalarProviders());
        var vertex=new HashMap<>(current.vertexBuffers());vertex.putAll(actual.vertexBuffers());
        var pixel=new HashMap<>(current.pixelBuffers());pixel.putAll(actual.pixelBuffers());
        return new NativeSolarMcFrameBindings.Frame(camera,actual.environment(),scalars,vertex,pixel,current.computeBuffers());
    }
    /** Each actual ModelPart supplies one rigid affine transform from its
     * common rest geometry. Reuse the original rigid VS/PS for that geometry;
     * treating fully posed positions as model input loses the native noise
     * coordinates. Emission without a ModelPart scope retains its explicit
     * posed MC bridge, rather than inventing a bind pose. */
    private int drawSongBindSurface(net.minecraft.world.entity.LivingEntity player,NativeSolarMcSpace space,String tag,
            Map<String,float[]> actualInputs,NativeSolarMcFrameBindings.Frame current,Map<String,Object> sharedResources,NativeSolarMcFrameTargets targets,
            NativeSolarMcFrameTargets.Target scene,boolean firstPerson,NativeSolarMcMeshCapture.Surface surface,
            NativeSongOfFlamePaidBodySurface.McSurfaceFrame owner,Material material)throws IOException {
        var batches=NativeSolarMcBindSurface.batches(space,surface,owner);if(batches.isEmpty())return 0;
        // Only the pinned source's actual g1 branch selects XY. Its g0/YZ
        // branch retains the original bind coordinates and 64-byte pipeline.
        float[] local=actualInputs.get("DC44E70B"),view=current.pixelBuffers().get("C_cb12");
        if(local!=null&&local.length==4&&local[0]==1f&&view!=null&&view.length>53&&view[53]==1f)
            batches=NativeSolarMcBindSurface.surfaceBatches(batches);
        var route=route(tag,7,true);var scalars=NativeRenderBindings.duringBind(current.scalarProviders(),actualInputs);
        var resources=new HashMap<>(sharedResources);resources.putAll(material.textures());
        int total=0;
        var passStates=firstPerson?BODY_FP:BODY_TP;
        var instances=binder.instances(scalars,resources);
        var clip=route.rigidClipOffset()?NativeSolarMcFrameBindings.rigidModelVertexRows(current):null;
        for(var batch:batches){
            float[] rows=batch.objectRows();
            float[] rigid=java.util.Arrays.copyOf(rows,route.rigidRows()*4);
            var vertex=NativeRenderBindings.duringBind(current.vertexBuffers(),clip==null
                    ?Map.of("C_cb1",rigid):Map.of("C_cb1",rigid,"C_cb12",clip));
            var pixel=NativeRenderBindings.duringBind(current.pixelBuffers(),Map.of("C_cb1",rows));
            var selected=batch.surfaceTransport()?Objects.requireNonNull(songSurfaceMaterial):material;
            draw(selected,passStates,scalars,vertex,pixel,resources,targets,targets.framebuffer(List.of(scene),true),
                    uploadCaptured(batch.vertices(),selected,batch.stride()),3,batch.vertexCount(),0,true,targets.depthFormat(),instances);
            total+=batch.vertexCount();
        }
        return total;
    }
    /** Own Maul Work30/stage8 on the same current posed MC body. The PS
     * encodes +/- displacement pairs and reads the actual half-resolution
     * radial depth view at extern3:15/t4. It must enter the distortion resolve. */
    NativeSolarMcFrameTargets.Target posedSurfaceSourceDistortion(net.minecraft.world.entity.LivingEntity player,NativeSolarMcSpace space,String tag,
            Map<String,float[]> actualInputs,NativeSolarMcSharedBindings.Frame shared,NativeSolarMcFrameTargets targets,
            NativeSolarMcFrameTargets.Target accumulated)throws IOException {
        return posedSurfaceSourceDistortion(player,space,tag,actualInputs,shared,targets,accumulated,false);
    }
    NativeSolarMcFrameTargets.Target posedSurfaceSourceDistortion(net.minecraft.world.entity.LivingEntity player,NativeSolarMcSpace space,String tag,
            Map<String,float[]> actualInputs,NativeSolarMcSharedBindings.Frame shared,NativeSolarMcFrameTargets targets,
            NativeSolarMcFrameTargets.Target accumulated,boolean firstPerson)throws IOException {
        var sourceRoute=route(tag,8,true);
        boolean actualFirst=player==Minecraft.getInstance().getCameraEntity()&&Minecraft.getInstance().options.getCameraType().isFirstPerson();
        if(actualFirst!=firstPerson)return accumulated;
        var surface=NativeSolarMcMeshCapture.current(player,firstPerson?GuardianPoseSockets.View.FIRST_PERSON:GuardianPoseSockets.View.THIRD_PERSON);if(surface==null)return accumulated;
        var material=preparedMaterial(tag);
        int width=Math.max(1,(targets.width()&0xffff)>>>1),height=Math.max(1,(targets.height()&0xffff)>>>1);
        var result=accumulated;
        if(result==null){result=targets.createTarget("mesh_signed_distortion",width,height,GL11.GL_RGBA8);targets.clear(result,ZERO);}
        if(result.width()!=width||result.height()!=height||result.format()!=GL11.GL_RGBA8)throw new IllegalArgumentException("Source signed RGBA8 half-resolution target required");
        var current=frameBindings.viewport(posedSurfaceFrame(shared,space,targets,firstPerson),width,height);var vertices=capturedVertices(space,surface);
        var scalars=NativeRenderBindings.duringBind(current.scalarProviders(),actualInputs);
        var vertex=new HashMap<>(current.vertexBuffers());
        vertex.put("C_cb1",java.util.Arrays.copyOf(SURFACE_ROWS,sourceRoute.rigidRows()*4));
        vertex.put("C_cb12",NativeSolarMcFrameBindings.rigidModelVertexRows(current));
        var resources=new HashMap<>(shared.resources());resources.putAll(material.textures());
        var depthView=distortionDepth.halfMinMax(targets);
        NativeSolarMcFrameTargets.put(resources,"3:15:texture",depthView);
        NativeSolarMcFrameTargets.put(resources,"frame:Pixel:t"+sourceRoute.radialDepthSlot(),depthView);
        var depth=firstPerson?distortionDepth.handHalfRaster(targets):distortionDepth.halfRaster(targets);
            draw(material,mainViewStates(8),scalars,vertex,current.pixelBuffers(),resources,targets,targets.framebuffer(List.of(result),depth),
                uploadCaptured(vertices,material),3,vertices.remaining()/64,0,true,depth.format());
        return result;
    }
    private void draw(Material material,PassStates passStates,Map<String,float[]> scalars,Map<String,float[]> vertex,Map<String,float[]> pixel,
            Map<String,Object> resources,NativeSolarMcFrameTargets targets,NativeSolarMaterialGl.Framebuffer output,
            int vao,int primitive,int count,long offset,boolean arrays) {
        draw(material,passStates,scalars,vertex,pixel,resources,targets,output,vao,primitive,count,offset,arrays,targets.depthFormat());
    }
    private void draw(Material material,PassStates passStates,Map<String,float[]> scalars,Map<String,float[]> vertex,Map<String,float[]> pixel,
            Map<String,Object> resources,NativeSolarMcFrameTargets targets,NativeSolarMaterialGl.Framebuffer output,
            int vao,int primitive,int count,long offset,boolean arrays,int depthFormat) {
        draw(material,passStates,scalars,vertex,pixel,resources,targets,output,vao,primitive,count,offset,arrays,depthFormat,null);
    }
    private void draw(Material material,PassStates passStates,Map<String,float[]> scalars,Map<String,float[]> vertex,Map<String,float[]> pixel,
            Map<String,Object> resources,NativeSolarMcFrameTargets targets,NativeSolarMaterialGl.Framebuffer output,
            int vao,int primitive,int count,long offset,boolean arrays,int depthFormat,
            NativeSolarMcSourcePass.Instances instances) {
        var vs=instances==null?binder.bind(material.vertex(),scalars,vertex,resources):instances.bind(material.vertex(),vertex);
        var ps=instances==null?binder.bind(material.pixel(),scalars,pixel,resources):instances.bind(material.pixel(),pixel);
        int selectors=material.pixel().renderStateSelectors();
        device.applyOriginalRenderStates(states,NativeSolarRenderStates.resolve(passStates.defaults(),selectors,passStates.override()),NativeSolarMcSourcePass.dynamic(output,depthFormat));
        device.bindRaster(material.pipeline(),vs,ps);
        int topology=switch(primitive){case 3->GL11.GL_TRIANGLES;case 5->GL11.GL_TRIANGLE_STRIP;default->throw new IllegalArgumentException("Unclosed owned topology");};
        boolean restart=GL11.glIsEnabled(GL43.GL_PRIMITIVE_RESTART_FIXED_INDEX);
        try {if(primitive==5)GL11.glEnable(GL43.GL_PRIMITIVE_RESTART_FIXED_INDEX);else GL11.glDisable(GL43.GL_PRIMITIVE_RESTART_FIXED_INDEX);
            if(arrays)device.drawArrays(vao,output,topology,0,count,1);else device.drawOriginalIndexed(vao,output,topology,count,GL11.GL_UNSIGNED_SHORT,offset,0,1);
        }finally{if(restart)GL11.glEnable(GL43.GL_PRIMITIVE_RESTART_FIXED_INDEX);else GL11.glDisable(GL43.GL_PRIMITIVE_RESTART_FIXED_INDEX);}
    }
    private static int vao(Mesh mesh,Material material) {
        String tag=material.vertex().material();
        Integer binding=mesh.vaos().get(tag);
        if(binding==null)throw new IllegalStateException("Missing prepared model binding "+tag);
        return binding;
    }
    private int prepareVao(Mesh mesh,Material material) {
        return mesh.vaos().computeIfAbsent(material.vertex().material(),x->{
            int old=GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING),oldArray=GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING),vao=GL30.glGenVertexArrays();ownedVaos.add(vao);
            try{GL30.glBindVertexArray(vao);GL15.glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER,mesh.indices());
                GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER,mesh.vb0());attribute(material,"POSITION0",4,GL11.GL_SHORT,true,24,0);attribute(material,"NORMAL0",4,GL11.GL_SHORT,true,24,8);attribute(material,"TANGENT0",4,GL11.GL_SHORT,true,24,16);
                GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER,mesh.vb1());attribute(material,"TEXCOORD0",2,GL11.GL_SHORT,true,4,0);
            }finally{GL30.glBindVertexArray(old);GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER,oldArray);}return vao;
        });
    }
    private static void attribute(Material material,String name,int lanes,int type,boolean normalized,int stride,long offset) {
        attribute(material.pipeline().vertex().program(),name,lanes,type,normalized,stride,offset);
    }
    private static void attribute(int program,String name,int lanes,int type,boolean normalized,int stride,long offset){
        int location=GL20.glGetAttribLocation(program,"Attribute_"+name);
        if(location<0)return;GL20.glEnableVertexAttribArray(location);GL20.glVertexAttribPointer(location,lanes,type,normalized,stride,offset);
    }
    private int uploadCaptured(ByteBuffer vertices,Material material) {
        return uploadCaptured(vertices,material,64);
    }
    private int uploadCaptured(ByteBuffer vertices,Material material,int stride) {
        if((stride!=64&&stride!=80)||vertices.remaining()%stride!=0)throw new IllegalArgumentException("Captured vertex ABI stride differs");
        return captured.upload(vertices,material.pipeline().vertex().program(),stride);
    }
    private static void capturedLayout(int program,int stride){
        attribute(program,"POSITION0",4,GL11.GL_FLOAT,false,stride,0);
        attribute(program,"NORMAL0",4,GL11.GL_FLOAT,false,stride,16);
        attribute(program,"TANGENT0",4,GL11.GL_FLOAT,false,stride,32);
        attribute(program,"TEXCOORD0",4,GL11.GL_FLOAT,false,stride,48);
        if(stride==80)attribute(program,NativeSongOfFlameSurfaceVertexAdapter.ATTRIBUTE,4,GL11.GL_FLOAT,false,stride,64);
    }
    private ByteBuffer capturedVertices(NativeSolarGrenadeFactory.Cast cast,NativeSolarMcMeshCapture.Surface surface) {
        return capturedVertices(cast.space(),surface);
    }
    private ByteBuffer capturedVertices(NativeSolarMcSpace space,NativeSolarMcMeshCapture.Surface surface) {
        return capturedVertices(space,surface,null,null);
    }
    private ByteBuffer capturedVertices(NativeSolarMcSpace space,NativeSolarMcMeshCapture.Surface surface,
            NativeSongOfFlamePaidBodySurface.McSurfaceFrame actualSurfaceFrame,
            NativeVoidShieldMaterial.Mounted shield) {
        int quads=surface.vertices().size()/4;
        ByteBuffer result=captured.begin(Math.addExact(Math.multiplyExact(quads,6*64),shield==null?0:shield.bytes()));
        for(int q=0;q<quads;q++) {
            var a=surface.vertices().get(q*4);var b=surface.vertices().get(q*4+1);var c=surface.vertices().get(q*4+2);
            Vec3 edge1=b.world().subtract(a.world()),edge2=c.world().subtract(a.world());
            float du1=b.u()-a.u(),dv1=b.v()-a.v(),du2=c.u()-a.u(),dv2=c.v()-a.v(),det=du1*dv2-du2*dv1;
            Vec3 tangent=det!=0?edge1.scale(dv2/det).subtract(edge2.scale(dv1/det)):edge1;
            tangent=space.directionFromMc(tangent.normalize());
            for(int corner:QUAD_ORDER) {
                var v=surface.vertices().get(q*4+corner);
                Vec3 p=actualSurfaceFrame==null?space.positionFromMc(v.world()):actualSurfaceFrame.vertexFromWorld(v.world());
                result.putFloat((float)p.x).putFloat((float)p.y).putFloat((float)p.z).putFloat(1);
                result.putFloat(v.nx()).putFloat(v.nz()).putFloat(-v.ny()).putFloat(0);
                result.putFloat((float)tangent.x).putFloat((float)tangent.y).putFloat((float)tangent.z).putFloat(det<0?-1:1);
                result.putFloat(v.u()).putFloat(v.v()).putFloat(0).putFloat(0);
            }
        }
        if(shield!=null)shield.append(result,space);
        return result.flip();
    }
    private static final float[] SURFACE_ROWS=mcSurfaceRows();
    private static float[] mcSurfaceRows(){float[] r=new float[32];r[0]=r[5]=r[10]=r[15]=r[16]=r[17]=r[18]=1;r[24]=r[25]=1;r[31]=1;return r;}
    private static void placeRigidJoint(float[] rows,int joint,NativeSolarMcFrameBindings.Frame frame){
        // Source VS reads cb1[8+3*joint] and adds floating-origin row cb12[15].
        float[] view=frame.vertexBuffers().get("C_cb12");
        for(int axis=0;axis<3;axis++){
            int offset=32+joint*12+axis*4;
            for(int col=0;col<3;col++)rows[offset+col]=rows[col*4+axis];
            rows[offset+3]=rows[12+axis]-view[28+axis]-view[60+axis];
        }
    }
    private static float[] modelRows(JsonObject model,NativeSolarWork33.Pose pose,boolean skin,NativeSolarMcFrameBindings.Frame frame) {
        float[] rows=new float[skin?96:32],q=pose.rotation(),p=pose.positionScale();var m=new Matrix3f().set(new Quaternionf(q[0],q[1],q[2],q[3]));
        rows[0]=m.m00()*p[3];rows[1]=m.m01()*p[3];rows[2]=m.m02()*p[3];rows[4]=m.m10()*p[3];rows[5]=m.m11()*p[3];rows[6]=m.m12()*p[3];rows[8]=m.m20()*p[3];rows[9]=m.m21()*p[3];rows[10]=m.m22()*p[3];
        rows[12]=p[0];rows[13]=p[1];rows[14]=p[2];rows[15]=1;
        copy(model,"source_model_scale",rows,16);copy(model,"source_model_translation",rows,20);copy(model,"source_UV_transform",rows,24);
        rows[31]=1; // Explicit MC model ambient coefficient, not an original scene global/default.
        if(skin) {
            // Source one-bone affine rows include translation in W. SourceVS
            // separately adds cb12[15], the host's floating-origin displacement.
            rows[32]=rows[0];rows[33]=rows[4];rows[34]=rows[8];rows[35]=p[0];
            rows[36]=rows[1];rows[37]=rows[5];rows[38]=rows[9];rows[39]=p[1];
            rows[40]=rows[2];rows[41]=rows[6];rows[42]=rows[10];rows[43]=p[2];
        }return rows;
    }
    private static void copy(JsonObject source,String name,float[] to,int offset){var rows=source.getAsJsonArray(name);for(int lane=0;lane<4;lane++)to[offset+lane]=rows.get(lane).getAsFloat();}
    private static NativeSolarOwnedMaterialBindings.SourceResourceView view(NativeSolarMaterialGl.TextureView view){return new NativeSolarOwnedMaterialBindings.SourceResourceView(view.dimension(),view.scalarKind(),view);}

    @Override public void close(){captured.close();distortionDepth.close();for(int vao:ownedVaos)GL30.glDeleteVertexArrays(vao);for(int buffer:ownedBuffers)GL15.glDeleteBuffers(buffer);surfaceProgram=null;songSurfaceMaterial=null;ownedVaos.clear();ownedBuffers.clear();models.clear();skinnedParts.clear();goldenParts.clear();materials.clear();sourceRoutes.clear();}
    private static final String SURFACE_VERTEX="""
        #version 430 core
        void main(){vec2 p=vec2((gl_VertexID<<1)&2,gl_VertexID&2);gl_Position=vec4(p*2.0-1.0,0.0,1.0);}
        """;
    private static final String SURFACE_PIXEL="""
        #version 430 core
        uniform sampler2D SourceColour,SourceNormal,SourceSurface,SourceMask;
        uniform int EncodedNormalCoverage;
        uniform int TwilightDiffuse;
        layout(location=0)out vec4 Scene;
        layout(location=1)out vec4 Normal;
        layout(location=2)out vec4 Surface;
        layout(location=3)out vec4 AuthoredNormal;
        layout(location=4)out float DiffuseFraction;
        void main(){ivec2 p=ivec2(gl_FragCoord.xy);
          // C32C7E: sourceSat(normal*.375+.5), hence a real fragment
          // cannot equal the cleared RGB(0). This is MC transport coverage.
          if(EncodedNormalCoverage!=0?all(equal(texelFetch(SourceNormal,p,0).rgb,vec3(0))):texelFetch(SourceMask,p,0).x<=0.5)discard;
          // Same packed surface consumer as NativeDyeSynth.emissionScalar.
          // Colour is normalized chroma. Material.g carries AO and log radiance.
          vec3 colour=texelFetch(SourceColour,p,0).rgb;
          vec3 material=texelFetch(SourceSurface,p,0).xyz;
          float emission=exp2(clamp(material.g*2.0-1.00784314,0.0,1.0)*13.0-7.0)-0.0078125;
          // The original axe still has an opaque core (part 0). Keep its
          // authored cube reflection/emission separate from the MC diffuse
          // light supplied here from the 80A5B052 super colour.
          vec3 light=TwilightDiffuse!=0?vec3(.719,.496,4.98)/4.98:vec3(1);
          Scene=vec4(colour*(light+emission),1.0);
          DiffuseFraction=1.0/(1.0+emission);
          Normal=vec4(texelFetch(SourceNormal,p,0).rgb,1.0);
          // A native model already carries its authored normal magnitude;
          // never apply the MC world-surface encoding to that payload.
          AuthoredNormal=Normal;
          Surface=vec4(material,1.0);}
        """;
}
