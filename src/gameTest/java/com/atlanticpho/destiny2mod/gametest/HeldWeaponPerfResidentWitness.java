package com.atlanticpho.destiny2mod.gametest;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexBuffer;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import net.minecraft.client.renderer.ShaderInstance;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** Observes actual local bone -> captured MV -> drawWithShader arguments.
 * Does not upload, query GL state, replace geometry, or alter production matrices. */
public final class HeldWeaponPerfResidentWitness {
    private static final class Bone {
        final String name;final Matrix4f pose;final Matrix3f normal;boolean submitted;
        Bone(String name,Matrix4f pose,Matrix3f normal){this.name=name;this.pose=pose;this.normal=normal;}
    }
    private record Expected(VertexBuffer buffer,Matrix4f modelView,Matrix4f projection,String bone,Matrix4f meshPose,Matrix3f meshNormal){}
    private static final class MatrixSample {
        final Matrix4f firstLocal,firstMV,lastLocal,lastMV;
        MatrixSample(Matrix4f local,Matrix4f mv){firstLocal=new Matrix4f(local);firstMV=new Matrix4f(mv);lastLocal=new Matrix4f(local);lastMV=new Matrix4f(mv);}
    }
    private static final ArrayDeque<Bone> BONES=new ArrayDeque<>();
    private static final IdentityHashMap<Object,ArrayList<Expected>> QUEUED=new IdentityHashMap<>();
    private static final IdentityHashMap<VertexBuffer,Matrix4f> PREVIOUS=new IdentityHashMap<>();
    private static final LinkedHashSet<String> BONE_NAMES=new LinkedHashSet<>(),SHADERS=new LinkedHashSet<>();
    private static final LinkedHashMap<String,MatrixSample> SAMPLES=new LinkedHashMap<>();
    private static final LinkedHashMap<String,JsonObject> DIAGNOSTICS=new LinkedHashMap<>();
    private static final JsonArray ERRORS=new JsonArray();
    private static long enqueued,drawn,poseChanges,missingBones,unmatchedDraws,unconsumed,nonfinite,mismatches;
    private static long visibleWeighted,hiddenWeighted;
    private static long streamedMeshes,streamedVertices;
    private static long modelCalls,modelStreams,modelVertices;
    private static long thirdPersonStreamedMeshes,thirdPersonStreamedVertices;
    private static long capturedRecords,nativeRecords,irisRecords;
    private static double maximumLocalError,maximumModelViewError,maximumProjectionError;
    private HeldWeaponPerfResidentWitness(){}
    private static boolean observing(){return HeldWeaponPerfWitness.measuring();}
    public static void reset(){
        BONES.clear();QUEUED.clear();PREVIOUS.clear();BONE_NAMES.clear();SHADERS.clear();SAMPLES.clear();DIAGNOSTICS.clear();
        while(ERRORS.size()>0)ERRORS.remove(ERRORS.size()-1);
        enqueued=drawn=poseChanges=missingBones=unmatchedDraws=unconsumed=nonfinite=mismatches=0;
        visibleWeighted=hiddenWeighted=0;
        streamedMeshes=streamedVertices=0;
        modelCalls=modelStreams=modelVertices=0;
        thirdPersonStreamedMeshes=thirdPersonStreamedVertices=0;
        capturedRecords=nativeRecords=irisRecords=0;
        maximumLocalError=maximumModelViewError=maximumProjectionError=0;
    }
    public static void boneBegin(String name,Matrix4f pose,Matrix3f normal,boolean deformed,Integer sourceFlags){
        if(!observing())return;name=name==null?"<unnamed>":name;BONES.push(new Bone(name,pose,normal));
        boolean visible=com.atlanticpho.destiny2mod.client.render.NativePartVisibility.visible(sourceFlags,
            com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.firstPerson,
            com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.aiming());
        if(deformed){if(visible)visibleWeighted++;else hiddenWeighted++;}
        if(!DIAGNOSTICS.containsKey(name)&&DIAGNOSTICS.size()<64){
            var row=new JsonObject();var surface=com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.current;
            row.addProperty("has_deformed_vertices",deformed);row.addProperty("surface_translucent",surface!=null&&surface.translucent());
            row.addProperty("original_source_part_flags",sourceFlags);row.addProperty("original_source_view_visible",visible);
            row.addProperty("surface_color",surface==null?null:String.valueOf(surface.color()));
            row.addProperty("native_gear_owns_mesh_type",com.atlanticpho.destiny2mod.client.render.NativeGearRenderer.owns(com.atlanticpho.destiny2mod.Destiny2Mod.MESH_RENDER_TYPE));
            row.addProperty("resident_scope_active",com.atlanticpho.destiny2mod.client.render.SourceSwordMeshRender.active());
            row.addProperty("local_pose_supported",com.atlanticpho.destiny2mod.client.render.SourceSwordMeshRender.localPoseSupported(pose));
            row.addProperty("local_shader_supported",com.atlanticpho.destiny2mod.client.render.SourceSwordMeshRender.localVerticesSupported(com.atlanticpho.destiny2mod.Destiny2Mod.MESH_RENDER_TYPE,false));
            row.add("determinant",finiteNumber(pose.determinant3x3()));
            for(int c=0;c<3;c++){double scale=0;for(int r=0;r<3;r++)scale+=(double)pose.get(c,r)*pose.get(c,r);row.add("scale_"+"xyz".charAt(c),finiteNumber(Math.sqrt(scale)));}
            row.add("source_local_pose",matrix(pose));DIAGNOSTICS.put(name,row);
        }
    }
    public static void boneEnd(){if(observing()){if(BONES.isEmpty())error("bone_scope_underflow",null,null,null);else BONES.pop();}}
    public static void modelDraw(boolean streamed,int vertices){
        if(!observing())return;
        modelCalls++;
        if(streamed){modelStreams++;modelVertices+=vertices;}
    }
    public static void vertexSubmitted(){if(observing()){streamedVertices++;boolean thirdPerson=HeldWeaponPerfWitness.thirdPersonScopeActive();if(thirdPerson)thirdPersonStreamedVertices++;var bone=BONES.peek();if(bone!=null&&!bone.submitted){bone.submitted=true;streamedMeshes++;if(thirdPerson)thirdPersonStreamedMeshes++;}}}
    public static void enqueue(Object owner,VertexBuffer buffer,net.minecraft.client.renderer.RenderType type,Matrix4f local,Matrix3f normal,boolean preparedSkin){
        if(!observing())return;
        var bone=BONES.peek();String name=bone==null?"<missing>":bone.name;
        if(bone==null){missingBones++;error("resident_enqueue_without_source_bone",name,local,null);}
        else{
            BONE_NAMES.add(name);
            if(!finite(bone.normal)){nonfinite++;error("nonfinite_source_normal_matrix",name,local,null);}
            var expectedNormal=preparedSkin?new Matrix3f():bone.normal;
            var expectedLocal=preparedSkin?new Matrix4f():bone.pose;
            if(difference(normal,expectedNormal)>1e-6){mismatches++;error("source_normal_matrix_changed_before_enqueue",name,local,null);}
            double difference=difference(local,expectedLocal);maximumLocalError=Math.max(maximumLocalError,difference);
            if(difference>1e-6){mismatches++;error("local_bone_pose_changed_before_enqueue",name,bone.pose,local);}
        }
        boolean nativeSpace=!com.atlanticpho.destiny2mod.client.render.MeshShaders.isIrisShaderPackInUse()
            &&(com.atlanticpho.destiny2mod.client.render.NativeGearRenderer.owns(type)
                ||com.atlanticpho.destiny2mod.client.render.MeshRenderTypes.residentSupported(type,false)
                ||com.atlanticpho.destiny2mod.client.render.MeshRenderTypes.residentSupported(type,true));
        var mv=new Matrix4f(RenderSystem.getModelViewMatrix());if(!nativeSpace)mv.mul(local);
        var projection=new Matrix4f(RenderSystem.getProjectionMatrix());
        if(!local.isFinite()||!mv.isFinite()||!projection.isFinite()){nonfinite++;error("nonfinite_captured_matrix",name,mv,projection);}
        QUEUED.computeIfAbsent(owner,key->new ArrayList<>()).add(new Expected(buffer,mv,projection,name,nativeSpace?new Matrix4f(local):null,nativeSpace?new Matrix3f(normal):null));enqueued++;
        var previous=PREVIOUS.get(buffer);if(previous==null)PREVIOUS.put(buffer,new Matrix4f(local));else{if(difference(previous,local)>1e-6)poseChanges++;previous.set(local);}
        if(SAMPLES.containsKey(name)||SAMPLES.size()<24){
            var sample=SAMPLES.computeIfAbsent(name,key->new MatrixSample(local,mv));sample.lastLocal.set(local);sample.lastMV.set(mv);
        }
    }
    public static void capturedFields(Object owner,VertexBuffer buffer,Matrix4f modelView,Matrix4f projection,Matrix4f meshPose,Matrix3f meshNormal){
        if(!observing())return;capturedRecords++;
        Expected chosen=null;double best=Double.POSITIVE_INFINITY;var queue=QUEUED.get(owner);
        if(queue!=null)for(var candidate:queue)if(candidate.buffer==buffer){double delta=difference(candidate.modelView,modelView)+difference(candidate.projection,projection);if(chosen==null||delta<best){chosen=candidate;best=delta;}}
        if(chosen==null){mismatches++;error("captured_record_has_no_enqueue_in_item_scope",null,modelView,projection);return;}
        if(chosen.meshPose!=null){
            nativeRecords++;
            if(meshPose==null||meshNormal==null||difference(chosen.meshPose,meshPose)>1e-6||difference(chosen.meshNormal,meshNormal)>1e-6){mismatches++;error("native_mesh_pose_or_normal_lost_in_captured_record",chosen.bone,chosen.meshPose,meshPose);}
        }else{
            irisRecords++;
            if(meshPose!=null||meshNormal!=null){mismatches++;error("iris_pose_would_be_applied_twice",chosen.bone,chosen.modelView,modelView);}
        }
    }
    public static void draw(Object owner,VertexBuffer buffer,Matrix4f modelView,Matrix4f projection,ShaderInstance shader){
        if(!observing())return;drawn++;
        if(shader!=null)SHADERS.add(shader.getClass().getName());
        if(!modelView.isFinite()||!projection.isFinite()){nonfinite++;error("nonfinite_actual_draw_matrix",null,modelView,projection);}
        var queue=QUEUED.get(owner);Expected chosen=null;int chosenIndex=-1;double best=Double.POSITIVE_INFINITY;
        if(queue!=null)for(int i=0;i<queue.size();i++){
            var candidate=queue.get(i);if(candidate.buffer!=buffer)continue;
            double distance=difference(candidate.modelView,modelView)+difference(candidate.projection,projection);
            if(chosen==null||distance<best){chosen=candidate;chosenIndex=i;best=distance;}
        }
        if(chosen==null){unmatchedDraws++;error("draw_without_matching_enqueue_in_same_item_scope",null,modelView,projection);return;}
        queue.remove(chosenIndex);if(queue.isEmpty())QUEUED.remove(owner);
        double mv=difference(chosen.modelView,modelView),pr=difference(chosen.projection,projection);
        maximumModelViewError=Math.max(maximumModelViewError,mv);maximumProjectionError=Math.max(maximumProjectionError,pr);
        if(mv>1e-6){mismatches++;error("captured_model_view_lost_before_actual_draw",chosen.bone,chosen.modelView,modelView);}
        if(pr>1e-6){mismatches++;error("captured_projection_lost_before_actual_draw",chosen.bone,chosen.projection,projection);}
        if(shader==null||shader.getUniform("ModelViewMat")==null){mismatches++;error("actual_draw_has_no_model_view_uniform",chosen.bone,chosen.modelView,modelView);}
    }
    public static void frameEnd(){
        if(!observing())return;
        for(var queue:QUEUED.values())for(var value:queue){unconsumed++;error("captured_draw_not_consumed_before_frame_end",value.bone,value.modelView,null);}
        QUEUED.clear();if(!BONES.isEmpty()){error("unclosed_source_bone_scope",BONES.peek().name,null,null);BONES.clear();}
    }
    private static boolean finite(Matrix3f matrix){for(int c=0;c<3;c++)for(int r=0;r<3;r++)if(!Float.isFinite(matrix.get(c,r)))return false;return true;}
    private static double difference(Matrix4f first,Matrix4f second){double maximum=0;for(int c=0;c<4;c++)for(int r=0;r<4;r++){double delta=Math.abs((double)first.get(c,r)-second.get(c,r));if(!Double.isFinite(delta))return Double.POSITIVE_INFINITY;maximum=Math.max(maximum,delta);}return maximum;}
    private static double difference(Matrix3f first,Matrix3f second){double maximum=0;for(int c=0;c<3;c++)for(int r=0;r<3;r++){double delta=Math.abs((double)first.get(c,r)-second.get(c,r));if(!Double.isFinite(delta))return Double.POSITIVE_INFINITY;maximum=Math.max(maximum,delta);}return maximum;}
    private static JsonArray matrix(Matrix4f matrix){var values=new JsonArray();for(int c=0;c<4;c++)for(int r=0;r<4;r++){float value=matrix.get(c,r);if(Float.isFinite(value))values.add(value);else values.add(Float.toString(value));}return values;}
    private static void error(String reason,String bone,Matrix4f expected,Matrix4f actual){if(ERRORS.size()>=24)return;var row=new JsonObject();row.addProperty("reason",reason);row.addProperty("bone",bone);if(expected!=null)row.add("expected",matrix(expected));if(actual!=null)row.add("actual",matrix(actual));ERRORS.add(row);}
    public static JsonObject result(){
        var result=new JsonObject();result.addProperty("enqueued",enqueued);result.addProperty("actual_draws",drawn);result.addProperty("local_pose_changes_for_same_vbo",poseChanges);
        result.addProperty("actual_visible_weighted_mesh_compiles",visibleWeighted);result.addProperty("actual_source_hidden_weighted_mesh_compiles",hiddenWeighted);
        result.addProperty("actual_model_draws",modelCalls);
        result.addProperty("actual_model_stream_uploads",modelStreams);
        result.addProperty("actual_model_stream_vertices",modelVertices);
        result.addProperty("actual_streamed_mesh_submissions",streamedMeshes);result.addProperty("actual_streamed_vertex_submissions",streamedVertices);
        result.addProperty("actual_third_person_streamed_mesh_submissions",thirdPersonStreamedMeshes);result.addProperty("actual_third_person_streamed_vertex_submissions",thirdPersonStreamedVertices);
        result.addProperty("captured_records_validated",capturedRecords);result.addProperty("native_space_records",nativeRecords);result.addProperty("iris_local_space_records",irisRecords);
        result.addProperty("missing_source_bones",missingBones);result.addProperty("unmatched_draws",unmatchedDraws);result.addProperty("unconsumed_captures",unconsumed);result.addProperty("nonfinite_matrices",nonfinite);result.addProperty("matrix_mismatches",mismatches);
        result.add("maximum_local_pose_absolute_error",finiteNumber(maximumLocalError));result.add("maximum_captured_model_view_absolute_error",finiteNumber(maximumModelViewError));result.add("maximum_captured_projection_absolute_error",finiteNumber(maximumProjectionError));
        result.addProperty("valid",ERRORS.isEmpty()&&enqueued==drawn&&capturedRecords==drawn);var names=new JsonArray();BONE_NAMES.forEach(names::add);result.add("source_bones",names);
        var shaders=new JsonArray();SHADERS.forEach(shaders::add);result.add("actual_shader_classes",shaders);var samples=new JsonObject();SAMPLES.forEach((name,sample)->{var value=new JsonObject();value.add("first_local",matrix(sample.firstLocal));value.add("first_captured_model_view",matrix(sample.firstMV));value.add("last_local",matrix(sample.lastLocal));value.add("last_captured_model_view",matrix(sample.lastMV));samples.add(name,value);});result.add("bounded_bone_matrix_samples",samples);result.add("errors",ERRORS.deepCopy());
        var diagnostics=new JsonObject();DIAGNOSTICS.forEach(diagnostics::add);result.add("bounded_source_mesh_resident_diagnostics",diagnostics);
        result.addProperty("boundary","Actual CPU bone pose and drawWithShader arguments, same item scope; does not claim GPU fragment or final-image equivalence. Observer copies a bounded set of matrices and makes no GL queries.");return result;
    }
    private static com.google.gson.JsonElement finiteNumber(double value){return Double.isFinite(value)?new com.google.gson.JsonPrimitive(value):com.google.gson.JsonNull.INSTANCE;}
}
