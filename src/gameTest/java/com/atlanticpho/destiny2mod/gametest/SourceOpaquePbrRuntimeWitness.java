package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.compat.IrisDynamicPbrBridge;
import com.atlanticpho.destiny2mod.client.event.ClientEvent;
import com.atlanticpho.destiny2mod.client.render.MeshShaders;
import com.atlanticpho.destiny2mod.client.render.SourceOpaquePbrAtlas;
import com.atlanticpho.destiny2mod.client.render.SourceSwordMeshRender;
import com.atlanticpho.destiny2mod.client.skin.ClientSkinManager;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.google.gson.*;
import com.mojang.blaze3d.systems.RenderSystem;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import org.lwjgl.opengl.GL11;

/** Test-only real resident-draw counters and exact borrowed Iris companions.
 * Uses production counter deltas, never a claimed constant draw count. Reflection
 * observes owner resources without adding a production lifecycle/test API. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class SourceOpaquePbrRuntimeWitness {
    private record Counters(long draws,long uploads,long vertices,long hits){}
    private record OldMesh(Object mesh,int vao,int vbo,int ebo){}
    private record OldOwner(Object entry,ClientSkinManager.MaterialSet material,List<AbstractTexture> textures,int fbo,List<OldMesh> meshes){}
    private static final Gson GSON=new Gson();
    private static Counters began,last;
    private static JsonObject start;
    private static String instance;
    private static String window;
    private static Set<String> expectedActive=Set.of();
    private static long beginFrame,lastFrame;
    private static boolean armed;
    private static boolean stateAuditStarted;
    private static final List<Counters> FRAMES=new ArrayList<>();
    private static List<OldOwner> oldOwners=List.of();
    private static long oldGeneration;
    private static JsonObject reload;
    private static JsonObject clearedAtReturn;
    private static boolean observeReloadClear;
    private static CompletableFuture<Void> queuedTextureRelease;
    private SourceOpaquePbrRuntimeWitness(){}
    private static void require(boolean yes,String message){if(!yes)throw new AssertionError("Opaque PBR runtime: "+message);}
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.sourceWeaponClientSmoke");}
    private static Counters counters(){return new Counters(SourceSwordMeshRender.drawnMeshes,SourceSwordMeshRender.uploadedMeshes,
        SourceSwordMeshRender.uploadedVertices,SourceSwordMeshRender.cacheHits);}
    private static Counters difference(Counters a,Counters b){return new Counters(a.draws-b.draws,a.uploads-b.uploads,a.vertices-b.vertices,a.hits-b.hits);}
    private static JsonObject producer(){return GSON.toJsonTree(SourceOpaquePbrAtlas.snapshotForTest()).getAsJsonObject();}
    public static void beginWarm(ItemStack stack){
        beginWarm(stack,"all_source_opaque",Set.of("80CFB2D2","80CFB974","80CFB975"));
    }
    public static void beginWarm(ItemStack stack,String viewWindow,Set<String> requiredActive){
        require(enabled(),"fixture must be enabled");RenderSystem.assertOnRenderThread();require(!armed,"measurement already active");
        window=Objects.requireNonNull(viewWindow);expectedActive=Set.copyOf(requiredActive);require(!expectedActive.isEmpty(),"explicit active materials for this actual view window");
        instance=ShotContext.weaponId(stack);require(!instance.isEmpty(),"stable original weapon instance");
        began=last=counters();start=producer();beginFrame=lastFrame=ClientEvent.frameSeq();FRAMES.clear();armed=true;
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post event){
        if(!armed)return;long frame=ClientEvent.frameSeq();if(frame==lastFrame)return;
        var now=counters();var d=difference(now,last);require(d.draws>=0&&d.uploads>=0&&d.vertices>=0&&d.hits>=0,"resident counters did not reset");
        FRAMES.add(d);require(FRAMES.size()<4000,"bounded measured frame window");last=now;lastFrame=frame;
    }
    public static JsonObject finishWarm(ItemStack stack){
        RenderSystem.assertOnRenderThread();require(armed,"measurement began");armed=false;
        require(instance.equals(ShotContext.weaponId(stack)),"six missiles retained one weapon UUID");
        var end=producer();var d=difference(counters(),began);require(d.draws>0,"actual resident base VertexBuffer.drawWithShader calls");
        var out=new JsonObject();out.addProperty("actual_client",true);out.addProperty("weapon_instance",instance);
        out.addProperty("actual_view_window",window);out.add("expected_active_materials",GSON.toJsonTree(expectedActive));
        out.addProperty("iris",MeshShaders.isIrisShaderPackInUse());out.addProperty("begin_frame",beginFrame);out.addProperty("end_frame",ClientEvent.frameSeq());
        out.addProperty("observed_displayed_frames",FRAMES.size());out.addProperty("actual_resident_counter_owner","SourceSwordMeshRender");
        out.addProperty("draw_counter_boundary","Actual completed resident base drawWithShader calls, including any world/shadow owner in this isolated fixture; not the private UV draw.");
        out.add("actual_base_vbo_delta",counterJson(d));out.add("producer_before",start);out.add("producer_after",end);
        // Persist both raw snapshots before asserting derived timing. A failing
        // fixture must retain the actual producer counters that explain it.
        writeDiagnostic(out);
        var steady=new Counters(0,0,0,0);int from=Math.max(0,FRAMES.size()-15);
        var frames=new JsonArray();for(var row:FRAMES)frames.add(counterJson(row));out.add("actual_per_frame_resident_deltas",frames);
        for(int i=from;i<FRAMES.size();i++){var row=FRAMES.get(i);steady=new Counters(steady.draws+row.draws,steady.uploads+row.uploads,steady.vertices+row.vertices,steady.hits+row.hits);}
        out.addProperty("late_window_displayed_frames",FRAMES.size()-from);out.add("actual_late_window_base_vbo_delta",counterJson(steady));
        long allocations=number(end,"created_owners")-number(start,"created_owners");out.addProperty("actual_owner_allocations_in_window",allocations);
        require(allocations==0,"no atlas allocation on synchronized ammo replacement");
        if(MeshShaders.isIrisShaderPackInUse()){
            require(!end.get("failed").getAsBoolean(),"producer succeeded");var measured=new JsonObject();
            var a=start.getAsJsonObject("materials");var b=end.getAsJsonObject("materials");require(!a.isEmpty(),"source opaque charts prewarmed");
            require(a.keySet().containsAll(expectedActive),"expected active source charts were genuinely prewarmed");
            for(var entry:a.entrySet()){
                String tag=entry.getKey();var before=entry.getValue().getAsJsonObject();var after=b.getAsJsonObject(tag);require(after!=null,"material remained selected "+tag);
                long updates=number(after,"hot_updates")-number(before,"hot_updates");long cpu=number(after,"hot_cpu_ns")-number(before,"hot_cpu_ns");
                long samples=number(after,"hot_gpu_samples")-number(before,"hot_gpu_samples"),gpu=number(after,"hot_gpu_ns")-number(before,"hot_gpu_ns");
                long uploads=number(after,"geometry_uploads")-number(before,"geometry_uploads");
                require(updates>=0&&cpu>=0&&samples>=0&&gpu>=0,"monotonic actual source counters "+tag);
                if(expectedActive.contains(tag)||updates>0)
                    require(updates>0&&cpu>0&&samples>0&&gpu>0,"actual warm CPU/GPU samples "+tag+" window="+window+" updates="+updates+" cpu_ns="+cpu+" gpu_samples="+samples+" gpu_ns="+gpu+" before="+before+" after="+after);
                else require(cpu==0,"unconsumed source layer has no producer CPU work "+tag);
                require(uploads==0,"retained UV geometry hot upload delta "+tag);require(number(after,"maximum_updates_per_frame")==1,"one admitted update per owner/view/material/frame "+tag);
                var row=new JsonObject();row.addProperty("hot_updates",updates);row.addProperty("geometry_upload_delta",uploads);
                row.addProperty("consumer_status",updates>0?"ACTUAL_ACTIVE_PASS":"INACTIVE_NO_UPDATE");
                row.addProperty("expected_active",expectedActive.contains(tag));
                if(updates>0)row.addProperty("actual_hot_cpu_mean_ns",cpu/(double)updates);else row.add("actual_hot_cpu_mean_ns",JsonNull.INSTANCE);
                row.addProperty("actual_available_gpu_samples",samples);if(samples>0)row.addProperty("actual_hot_gpu_mean_ns",gpu/(double)samples);else row.add("actual_hot_gpu_mean_ns",JsonNull.INSTANCE);
                row.addProperty("gpu_window_boundary","Asynchronously available timer results between snapshots; no blocking query reads.");measured.add(tag,row);
            }
            out.add("actual_material_hot_window",measured);out.add("iris_companion_owners",companions(true));
        }else require(number(end,"owners")==0,"vanilla retains original source programs without private atlas owners");
        if(MeshShaders.isIrisShaderPackInUse()&&!stateAuditStarted){SourceOpaquePbrStateWitness.start();stateAuditStarted=true;}
        writeDiagnostic(out);
        out.addProperty("status","PASS");return out;
    }
    private static void writeDiagnostic(JsonObject data){
        var path=Minecraft.getInstance().gameDirectory.toPath().resolve("source-opaque-pbr-warm-diagnostic.json");
        try{Files.writeString(path,new GsonBuilder().setPrettyPrinting().create().toJson(data));}
        catch(java.io.IOException error){throw new IllegalStateException("Cannot retain actual opaque PBR witness diagnostic",error);}
    }
    private static JsonObject counterJson(Counters c){var row=new JsonObject();row.addProperty("drawn_meshes",c.draws);row.addProperty("uploaded_meshes",c.uploads);row.addProperty("uploaded_vertices",c.vertices);row.addProperty("cache_hits",c.hits);return row;}
    private static long number(JsonObject row,String name){return row.get(name).getAsLong();}
    private static Object field(Object owner,String name){
        try{Field f=owner instanceof Class<?> type?type.getDeclaredField(name):owner.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(owner instanceof Class<?>?null:owner);}
        catch(ReflectiveOperationException e){throw new IllegalStateException("Cannot observe production owner "+name,e);}
    }
    private static int existingId(AbstractTexture texture){
        if(texture==null)return -1;
        try{var f=AbstractTexture.class.getDeclaredField("id");f.setAccessible(true);return f.getInt(texture);}
        catch(ReflectiveOperationException e){throw new IllegalStateException("Cannot observe nonallocating texture ID",e);}
    }
    private static List<OldOwner> owners(){
        var out=new ArrayList<OldOwner>();var tm=Minecraft.getInstance().getTextureManager();
        for(var entry:(Set<?>)field(SourceOpaquePbrAtlas.class,"OWNED")){
            var material=(ClientSkinManager.MaterialSet)field(entry,"material");var textures=new ArrayList<AbstractTexture>();
            for(var id:List.of(material.color(),material.normal(),material.specular()))textures.add(tm.getTexture(id,null));
            var meshes=new ArrayList<OldMesh>();for(var mesh:((Map<?,?>)field(entry,"meshes")).values())
                meshes.add(new OldMesh(mesh,(Integer)field(mesh,"vao"),(Integer)field(mesh,"vbo"),(Integer)field(mesh,"ebo")));
            out.add(new OldOwner(entry,material,textures,(Integer)field(entry,"fbo"),meshes));
        }return out;
    }
    private static JsonArray companions(boolean validate){
        var out=new JsonArray();for(var owner:owners()){
            var row=new JsonObject();var m=owner.material;row.addProperty("color",m.color().toString());
            var ids=new JsonArray();var unique=new HashSet<Integer>();
            for(var texture:owner.textures){int id=existingId(texture);ids.add(id);if(validate)require(id>0&&GL11.glIsTexture(id)&&unique.add(id),"three live distinct retained GL IDs");}
            row.add("actual_nonallocating_companion_ids",ids);boolean exact=IrisDynamicPbrBridge.hasExistingCompanions(owner.textures.getFirst());
            row.addProperty("iris_existing_holder_borrows_exact_uploaded_n_s",exact);row.addProperty("same_registered_material",ClientSkinManager.forColor(m.color())==m);
            if(validate){require(exact,"Iris borrowed companions belong to this exact owner");require(ClientSkinManager.forColor(m.color())==m,"registered current material owner");}
            out.add(row);
        }if(validate)require(!out.isEmpty(),"actual private atlas owner");return out;
    }
    /** Call after the missile/instance assertions. Runs the real reload, then
     * verifies detached old owners before any new draw may reacquire them. */
    public static CompletableFuture<JsonObject> requestReload(){
        RenderSystem.assertOnRenderThread();require(enabled()&&!armed,"reload outside measured window");
        oldOwners=owners();oldGeneration=ClientSkinManager.generation();reload=new JsonObject();reload.addProperty("generation_before",oldGeneration);
        if(MeshShaders.isIrisShaderPackInUse()){reload.add("actual_producer_gl_mojang_iris_state",SourceOpaquePbrStateWitness.finish(producer().getAsJsonObject("materials").keySet()));stateAuditStarted=false;}
        reload.add("owners_before",companions(MeshShaders.isIrisShaderPackInUse()));
        clearedAtReturn=null;observeReloadClear=MeshShaders.isIrisShaderPackInUse();
        queuedTextureRelease=observeReloadClear?new CompletableFuture<>():CompletableFuture.completedFuture(null);
        var done=new CompletableFuture<JsonObject>();Minecraft.getInstance().reloadResourcePacks().whenComplete((unused,error)->Minecraft.getInstance().execute(()->{
            if(error!=null)queuedTextureRelease.completeExceptionally(error);
            queuedTextureRelease.whenComplete((released,releaseError)->Minecraft.getInstance().execute(()->{
            try{
                if(error!=null)throw new IllegalStateException("Actual resource reload failed",error);
                if(releaseError!=null)throw new IllegalStateException("Actual queued texture release boundary failed",releaseError);
                require(ClientSkinManager.generation()>oldGeneration,"actual skin reload generation advanced");
                if(MeshShaders.isIrisShaderPackInUse())require(clearedAtReturn!=null,"actual producer clear RETURN was observed before reacquisition");
                if(clearedAtReturn!=null)reload.add("actual_clear_return",clearedAtReturn.deepCopy());
                reload.add("cleared_old_owners",verifyOldCleared(true));reload.addProperty("generation_after",ClientSkinManager.generation());
                // Reload completion may be delivered after a resumed render.
                // The strict zero-owner check belongs to actual clear RETURN;
                // this boundary forbids reviving any exact old owner instead.
                var currentOwners=owners();for(var current:currentOwners)for(var old:oldOwners)
                    require(current.entry!=old.entry&&!current.material.color().equals(old.material.color()),"completion cannot resurrect old owner identity");
                reload.addProperty("new_owners_at_reload_completion",currentOwners.size());
                reload.addProperty("old_gl_name_boundary","GL names may legally be reused; exact old objects and material registrations are the lifecycle proof.");
                reload.addProperty("cleared",true);writeReloadDiagnostic();done.complete(reload.deepCopy());
            }catch(Throwable failure){done.completeExceptionally(failure);}
            }));
        }));return done;
    }
    /** Called only by the independent test mixin at real producer clear RETURN. */
    public static void afterProducerClear(){
        if(!observeReloadClear)return;observeReloadClear=false;RenderSystem.assertOnRenderThread();
        var at=new JsonObject();at.addProperty("frame",ClientEvent.frameSeq());at.addProperty("generation",ClientSkinManager.generation());
        at.addProperty("thread",Thread.currentThread().getName());at.addProperty("mc_execute_defers_nested_task",Minecraft.getInstance().scheduleExecutables());
        at.add("producer_after_actual_clear",producer());
        at.add("old_owner_snapshot_at_clear_return",snapshotOldOwners());at.addProperty("status","OBSERVED_FIRST_CLEAR_RETURN");
        clearedAtReturn=at;reload.add("actual_clear_return",at.deepCopy());writeReloadDiagnostic();
        require(number(at.getAsJsonObject("producer_after_actual_clear"),"owners")==0,"actual clear RETURN has zero producer owners");
        at.add("cleared_old_owners",verifyOldCleared(false));
        var deleted=new JsonArray();for(var owner:oldOwners){
            require(owner.fbo==0||!org.lwjgl.opengl.GL30.glIsFramebuffer(owner.fbo),"exact old FBO deleted at actual clear RETURN");
            for(var mesh:owner.meshes){
                boolean vao=mesh.vao!=0&&org.lwjgl.opengl.GL30.glIsVertexArray(mesh.vao);
                boolean vbo=mesh.vbo!=0&&org.lwjgl.opengl.GL15.glIsBuffer(mesh.vbo);
                boolean ebo=mesh.ebo!=0&&org.lwjgl.opengl.GL15.glIsBuffer(mesh.ebo);
                require(!vao&&!vbo&&!ebo,"exact old immutable UV VAO/VBO/EBO deleted at actual clear RETURN");
                var row=new JsonObject();row.addProperty("vao",mesh.vao);row.addProperty("vbo",mesh.vbo);row.addProperty("ebo",mesh.ebo);
                row.addProperty("vao_live_at_clear_return",vao);row.addProperty("vbo_live_at_clear_return",vbo);row.addProperty("ebo_live_at_clear_return",ebo);deleted.add(row);
            }
        }at.add("actual_deleted_immutable_uv_gl_objects",deleted);at.addProperty("status","OWNERS_AND_GEOMETRY_CLEARED_TEXTURE_RELEASE_QUEUED");
        reload.add("actual_clear_return",at.deepCopy());writeReloadDiagnostic();
        // ClientSkinManager.release uses Minecraft.execute. During an existing
        // MC task, ReentrantBlockableEventLoop defers even same-thread work.
        // This unique barrier follows those actual production release tasks.
        Minecraft.getInstance().execute(()->{
            try{
                var released=new JsonObject();released.addProperty("frame",ClientEvent.frameSeq());released.addProperty("generation",ClientSkinManager.generation());
                released.addProperty("thread",Thread.currentThread().getName());released.add("old_owner_snapshot",snapshotOldOwners());
                reload.add("actual_queued_texture_release_barrier",released);writeReloadDiagnostic();
                released.add("cleared_old_owners",verifyOldCleared(true));released.addProperty("status","PASS");
                at.addProperty("queued_texture_release_verified",true);at.addProperty("status","PASS");
                reload.add("actual_clear_return",at.deepCopy());writeReloadDiagnostic();queuedTextureRelease.complete(null);
            }catch(Throwable failure){queuedTextureRelease.completeExceptionally(failure);}
        });
    }
    private static JsonArray snapshotOldOwners(){
        var rows=new JsonArray();for(var owner:oldOwners){
            var row=new JsonObject();row.addProperty("old_color",owner.material.color().toString());row.addProperty("old_fbo_field",(Integer)field(owner.entry,"fbo"));
            row.addProperty("registered",ClientSkinManager.forColor(owner.material.color())==owner.material);var textures=new JsonArray();
            int channel=0;for(var texture:owner.textures){var t=new JsonObject();t.addProperty("channel",channel++);t.addProperty("object_identity",System.identityHashCode(texture));
                t.addProperty("class",texture.getClass().getName());t.addProperty("existing_nonallocating_gl_id",existingId(texture));
                if(texture instanceof DynamicTexture dynamic)t.addProperty("native_image_present",dynamic.getPixels()!=null);textures.add(t);}
            row.add("old_textures",textures);rows.add(row);
        }return rows;
    }
    private static JsonArray verifyOldCleared(boolean requireTextureRelease){
        var rows=new JsonArray();for(var owner:oldOwners){
            var row=new JsonObject();row.addProperty("old_color",owner.material.color().toString());
            require(ClientSkinManager.forColor(owner.material.color())==null,"old material removed");
            require((Integer)field(owner.entry,"fbo")==0&&((Map<?,?>)field(owner.entry,"meshes")).isEmpty(),"old FBO and immutable UV meshes cleared");
            row.addProperty("old_fbo_field_after",(Integer)field(owner.entry,"fbo"));row.addProperty("old_gl_fbo_name_live_after",owner.fbo!=0&&org.lwjgl.opengl.GL30.glIsFramebuffer(owner.fbo));
            var ids=new JsonArray();int channel=0;for(var texture:owner.textures){
                if(requireTextureRelease){require(existingId(texture)<=0,"exact old texture object released its GL ID color="+owner.material.color()+" channel="+channel+" id="+existingId(texture)+" frame="+ClientEvent.frameSeq());
                    if(texture instanceof DynamicTexture dynamic)require(dynamic.getPixels()==null,"exact old CPU NativeImage released color="+owner.material.color()+" channel="+channel);}
                ids.add(existingId(texture));channel++;}
            row.add("old_texture_object_ids_after",ids);rows.add(row);
        }return rows;
    }
    private static void writeReloadDiagnostic(){
        var path=Minecraft.getInstance().gameDirectory.toPath().resolve("source-opaque-pbr-reload-diagnostic.json");
        try{Files.writeString(path,new GsonBuilder().setPrettyPrinting().create().toJson(reload));}
        catch(java.io.IOException error){throw new IllegalStateException("Cannot retain actual opaque PBR reload diagnostic",error);}
    }
    /** Call after resumed actual weapon drawing has created and consumed its
     * replacement owner. No material or texture ID is injected by this helper. */
    public static JsonObject verifyRebuilt(ItemStack stack){
        RenderSystem.assertOnRenderThread();require(reload!=null&&reload.has("cleared"),"actual reload clearing receipt");
        var current=owners();if(MeshShaders.isIrisShaderPackInUse()){
            require(!current.isEmpty(),"actual draw rebuilt the private atlas");
            for(var owner:current)for(var old:oldOwners)require(!owner.material.color().equals(old.material.color()),"new owner resource identity after reload");
        }else require(current.isEmpty(),"vanilla reload keeps original material path");
        var out=reload.deepCopy();out.add("rebuilt_companion_owners",companions(MeshShaders.isIrisShaderPackInUse()));out.add("rebuilt_producer",producer());
        out.addProperty("weapon_instance_after",ShotContext.weaponId(stack));out.addProperty("status","PASS");oldOwners=List.of();return out;
    }
}
