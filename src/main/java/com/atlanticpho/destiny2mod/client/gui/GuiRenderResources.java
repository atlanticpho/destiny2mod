package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.client.PreparedJson;
import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.HashMap;
import java.util.Map;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;

/** Shared GUI inputs prepared once for each resource-pack generation. */
public final class GuiRenderResources extends com.atlanticpho.destiny2mod.client.BulkAssetReloadListener<GuiRenderResources.Data> {
    public static final GuiRenderResources INSTANCE = new GuiRenderResources();
    // Model geometry is measured offline by measure_inspect_views.py. Resolve
    // the default framing once. Screen-owned orbit input leaves it immutable.
    record PreviewFrame(float x,float y,float z,float scale,Matrix4f rotation) {
        void applyInspection(com.mojang.blaze3d.vertex.PoseStack pose){
            pose.translate(x,y,z);
            pose.scale(scale,scale,scale);
            pose.mulPose(rotation.getNormalizedRotation(new org.joml.Quaternionf()));
            pose.translate(-.5f,-.5f,-.5f);
        }
        void apply(com.mojang.blaze3d.vertex.PoseStack pose){
            // BedrockPolyMesh consumes Pose.normal() directly. Keep the GUI
            // magnification out of that matrix; retain only the Y reflection.
            pose.translate(x,y,z);
            pose.scale(scale,-scale,scale);
            pose.mulPose(rotation);
            pose.translate(-.5f,-.5f,-.5f);
        }
    }
    record View(String type,float roll,float yaw,Vector3f min,Vector3f max,PreviewFrame detail,EquipmentInspection.Layout layout) {
        private static float angle(JsonObject data,String name){
            return data.has(name)?(float)Math.toRadians(data.get(name).getAsFloat()):0;
        }
        static View prepare(JsonObject data,EquipmentInspection.Layout layout){
            var bounds=data.getAsJsonArray("fitBounds");
            if(bounds==null||bounds.size()!=6)throw new IllegalArgumentException("Expected FIXED mesh bounds");
            var lo=new Vector3f(bounds.get(0).getAsFloat(),bounds.get(1).getAsFloat(),bounds.get(2).getAsFloat());
            var hi=new Vector3f(bounds.get(3).getAsFloat(),bounds.get(4).getAsFloat(),bounds.get(5).getAsFloat());
            float z=angle(data,"roll"),y=angle(data,"yawOffset");
            if(!lo.isFinite()||!hi.isFinite()||lo.x>=hi.x||lo.y>=hi.y||lo.z>=hi.z||!Float.isFinite(z+y))
                throw new IllegalArgumentException("Invalid FIXED mesh extent");
            var fixed=inspection(lo,hi,z,y,layout);
            return new View(data.has("type")?data.get("type").getAsString():"武器整备",z,y,lo,hi,fixed,layout);
        }
        private static Matrix4f orientation(EquipmentInspection.Layout layout,float roll,float yaw,float azimuth,float elevation){
            var lens=layout.optics().camera();
            // D88F8578 is Z-up. Align the FIXED preview's Y-up local
            // coordinates once, then orbit about the displayed item's center.
            return new Matrix4f().rotateX(elevation).mul(lens.view().setTranslation(0,0,0))
                    .rotateZ((float)Math.PI+azimuth).rotateX((float)Math.PI/2).rotateZ(roll).rotateY(yaw);
        }
        static PreviewFrame inspection(Vector3f lo,Vector3f hi,float roll,float yaw,EquipmentInspection.Layout layout){
            var lens=layout.optics().camera();
            var rotation=orientation(layout,roll,yaw,0,0);
            var center=rotation.transformPosition(new Vector3f(lo).add(hi).mul(.5f));
            float distance=lens.actorFromCamera().getTranslation(new Vector3f()).length();
            float focal=640*lens.focalLength()/lens.filmWidth();
            // MC FIXED adapter. The original 1188-wide film gate overscans the
            // right edge of a 1920 page. Solve the two *visible* tangent planes
            // independently, without changing the lens or the orbit radius.
            double left=Math.atan2(layout.centerX()-layout.x0(),focal);
            double right=Math.atan2(layout.x1()-layout.centerX(),focal);
            double top=Math.atan2(layout.centerY()-layout.y0(),focal);
            double bottom=Math.atan2(layout.y1()-layout.centerY(),focal);
            double x=Math.tan((right-left)*.5),y=Math.tan((top-bottom)*.5);
            double horizontal=Math.sin((left+right)*.5)*Math.hypot(1,x);
            double vertical=Math.sin((top+bottom)*.5)*Math.hypot(1,y);
            double clearance=Math.min(distance-lens.near(),lens.far()-distance);
            float radius=(float)Math.min(clearance,distance*Math.min(horizontal,vertical));
            float units=2*radius/lo.distance(hi);
            return new PreviewFrame((float)(distance*x)-units*center.x,(float)(distance*y)-units*center.y,
                    -distance-units*center.z,units,rotation);
        }
        PreviewFrame orbit(float azimuth,float elevation){
            if(azimuth==0&&elevation==0)return detail;
            // The initial fit belongs to the resource generation. Orbit changes
            // the orientation about the same local pivot, never the magnification.
            var rotation=orientation(layout,roll,yaw,azimuth,elevation);
            var pivot=new Vector3f(min).add(max).mul(.5f);
            var offset=detail.rotation.transformDirection(pivot,new Vector3f())
                    .sub(rotation.transformDirection(pivot)).mul(detail.scale);
            return new PreviewFrame(detail.x+offset.x,detail.y+offset.y,detail.z+offset.z,detail.scale,rotation);
        }
        PreviewFrame workshop(float degrees){
            var rotation=new Matrix4f().rotateZ(roll).rotateX((float)Math.toRadians(12))
                    .rotateY((float)Math.toRadians(degrees)+yaw);
            return fit(min,max,rotation,294,112,465,150);
        }
        private static PreviewFrame fit(Vector3f min,Vector3f max,Matrix4f rotation,float width,float height,float x,float y){
            var lo=new Vector3f();var hi=new Vector3f();
            rotation.transformAab(min,max,lo,hi);
            float s=Math.min(width/(hi.x-lo.x),height/(hi.y-lo.y));
            return new PreviewFrame(x-s*(lo.x+hi.x)*.5f,y+s*(lo.y+hi.y)*.5f,150,s,rotation);
        }
    }
    private static volatile Data current = new Data(Map.of(), Map.of(), Map.of(), Map.of(), null, null, null, null, null);

    record Data(Map<String, View> views, Map<String, ResourceLocation> icons,
                Map<ResourceLocation, float[]> previewMeshes, Map<String,ResourceLocation> gearSprites,
                NativeCharacterOptions.Prepared characterOptions,NativeItemTooltip.Prepared itemTooltips,
                NativeCharacterSelection.Prepared characterSelection,EquipmentInspection.Layout inspection,InspectionOrnament.Source ornaments) {}

    // MC 1.21.1 inventory lights are specified for a Y-down GUI. Here both
    // the perspective view and the normals consumed by materials are Y-up.
    private static final org.joml.Vector3f KEY=new org.joml.Vector3f(.2f,1,1).normalize();
    private static final org.joml.Vector3f FILL=new org.joml.Vector3f(-.2f,1,0).normalize();
    static void perspectiveLights(){
        com.mojang.blaze3d.systems.RenderSystem.setShaderLights(KEY,FILL);
    }
    static void perspectiveLights(int program){
        org.lwjgl.opengl.GL20.glUniform3f(org.lwjgl.opengl.GL20.glGetUniformLocation(program,"light0"),KEY.x,KEY.y,KEY.z);
        org.lwjgl.opengl.GL20.glUniform3f(org.lwjgl.opengl.GL20.glGetUniformLocation(program,"light1"),FILL.x,FILL.y,FILL.z);
    }
    private GuiRenderResources() {}

    static EquipmentInspection.Layout inspection(){return current.inspection();}
    static View view(String weapon) {
        return current.views().get(weapon);
    }

    static ResourceLocation icon(String key) {
        return current.icons().get(key);
    }

    record PerkImage(ResourceLocation id,int width,int height,boolean atlas){
        // An uninstalled optional layer has no image. Keep the socket and its metadata.
        static PerkImage sprite(ResourceLocation id){
            return id==null?null:new PerkImage(id,0,0,true);
        }
        void draw(net.minecraft.client.gui.GuiGraphics graphics,int x,int y,int size){
            // GuiGraphics.blit* submits immediately. A preceding text flush can
            // disable blending, even when the enclosing panel started with it.
            graphics.flush();
            boolean blending=org.lwjgl.opengl.GL11.glIsEnabled(org.lwjgl.opengl.GL11.GL_BLEND);
            com.mojang.blaze3d.systems.RenderSystem.enableBlend();
            com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
            try{
                if(atlas)graphics.blitSprite(id,x,y,size,size);
                else graphics.blit(id,x,y,size,size,0,0,width,height,width,height);
            }finally{
                if(!blending)com.mojang.blaze3d.systems.RenderSystem.disableBlend();
            }
        }
    }
    static PerkImage perkImage(ResourceLocation id,boolean mod,com.atlanticpho.destiny2mod.perk.WeaponPerk definition){
        if(definition!=null){
            if(definition.source_icon_url()!=null){
                var sprite=current.gearSprites().get(definition.source_icon_url());
                if(sprite!=null)return new PerkImage(sprite,0,0,true);
            }
            if(definition.icon()!=null)
                return new PerkImage(ResourceLocation.parse(definition.icon()),definition.icon_width(),definition.icon_height(),false);
        }
        var icon=icon((mod?"mod/":"perk/")+id.getPath());
        return icon==null?null:new PerkImage(icon,96,96,false);
    }

    static ResourceLocation gearSprite(String key) { return current.gearSprites().get(key); }
    static NativeCharacterOptions.Prepared characterOptions() { return current.characterOptions(); }
    static NativeItemTooltip.Prepared itemTooltips() { return current.itemTooltips(); }
    static NativeCharacterSelection.Prepared characterSelection() { return current.characterSelection(); }

    // Keep only the final XYZ / UV / normal stream. A page is small enough
    // to stay out of G1 humongous regions, even for a large resource pack.
    private static float[] readPreview(java.io.Reader source,boolean bundled)throws java.io.IOException{
        com.google.gson.stream.JsonReader in=bundled
                ?new com.atlanticpho.destiny2mod.resource.manager.GeometryReader(source)
                :new com.google.gson.stream.JsonReader(source);
        if(!bundled)in.setLenient(true);
        float[] result=null;
        in.beginObject();
        while(in.hasNext()){
            if(!in.nextName().equals("vertices")){in.skipValue();continue;}
            var pages=new java.util.ArrayList<float[]>();
            final int pageSize=16384;
            float[] page=null;
            int size=0;
            in.beginArray();
            while(in.hasNext()){
                int index=size%pageSize;
                if(index==0){page=new float[pageSize];pages.add(page);}
                page[index]=in instanceof com.atlanticpho.destiny2mod.resource.manager.GeometryReader g
                        ?g.nextFloat(false):Float.parseFloat(in.nextString());
                size++;
            }
            in.endArray();
            if(size%24!=0)throw new IllegalArgumentException("Incomplete preview triangle");
            result=new float[size];
            int offset=0;
            for(var a:pages){
                int count=Math.min(pageSize,size-offset);
                System.arraycopy(a,0,result,offset,count);
                offset+=count;
            }
        }
        in.endObject();
        if(in.peek()!=com.google.gson.stream.JsonToken.END_DOCUMENT)throw new java.io.IOException("Trailing preview data");
        return result;
    }
    private final PreparedJson<float[]> previewGeometry=new PreparedJson<>(reader->readPreview(reader,true));
    private final PreparedJson<float[]> packPreviewGeometry=new PreparedJson<>(reader->readPreview(reader,false));
    static float[] previewMesh(ResourceLocation model) {
        return current.previewMeshes().get(model);
    }

    @Override
    protected Data prepare(ResourceManager resources, ProfilerFiller profiler) {
        var inspectionData=readObject(resources,"native_skills/character_scene/inspection_layout.json");
        var inspection=new com.google.gson.Gson().fromJson(inspectionData,EquipmentInspection.Layout.class);
        var views = new HashMap<String, View>();
        readObject(resources, "inspect_views.json").entrySet().forEach(entry -> {
            views.put(entry.getKey(), View.prepare(entry.getValue().getAsJsonObject(),inspection));
        });
        var icons = new HashMap<String, ResourceLocation>();
        readObject(resources, "inspect_icons.json").entrySet().forEach(entry -> {
            if (entry.getValue().isJsonPrimitive() && entry.getValue().getAsJsonPrimitive().isString()) {
                var texture = ResourceLocation.tryParse(entry.getValue().getAsString());
                if (texture != null) icons.put(entry.getKey(), texture);
            }
        });
        var edge=ResourceLocation.parse(inspection.edge());
        if(resources.getResource(edge.withPath("textures/gui/sprites/"+edge.getPath()+".png")).isPresent())
            icons.put(inspection.edge(),edge);
        var meshes = new HashMap<ResourceLocation, float[]>();
        resources.listResources("class_weapons", id -> id.getPath().endsWith(".json")).forEach((id, resource) -> {
            try {
                boolean bundled="mod/destiny2mod".equals(resource.sourcePackId());
                if(bundled && id.getPath().endsWith(".surface.json"))return;
                var vertices=(bundled?previewGeometry:packPreviewGeometry).read(resource,id.toString());
                if(vertices!=null)meshes.put(id,vertices);
            } catch (java.io.IOException | RuntimeException error) {
                Destiny2Mod.LOGGER.error("Unable to load class preview {}", id, error);
            }
        });
        var sprites=new HashMap<>(gearSprites(icons));
        // The vanilla GUI atlas owns the pixels. Index only present namecard layers on reload.
        resources.listResources("textures/gui/sprites/namecards",id->id.getNamespace().equals(Destiny2Mod.MODID)
                &&id.getPath().endsWith(".png")).forEach((id,resource)->{
            String key=id.getPath().substring("textures/gui/sprites/".length(),id.getPath().length()-4);
            sprites.put(key,id.withPath(key));
        });
        String layers=PerkIconPack.LAYERS;
        resources.listResources(layers.substring(0,layers.length()-1),id->id.getNamespace().equals(Destiny2Mod.MODID)
                &&id.getPath().endsWith(".png")).forEach((id,resource)->{
            String path=id.getPath();
            sprites.put("layer/"+path.substring(layers.length(),path.length()-4),
                    id.withPath(path.substring("textures/gui/sprites/".length(),path.length()-4)));
        });
        String prefix=PerkIconPack.DIRECTORY;
        resources.listResources(prefix.substring(0,prefix.length()-1),id->id.getNamespace().equals(Destiny2Mod.MODID)
                &&id.getPath().endsWith(".png")).forEach((id,resource)->{
            String path=id.getPath();
            sprites.put(PerkIconPack.URL+path.substring(prefix.length()),
                    id.withPath(path.substring("textures/gui/sprites/".length(),path.length()-4)));
        });
        try{
            var options=NativeCharacterOptions.prepare(resources);
            var tooltips=NativeItemTooltip.prepare(resources,inspectionData.getAsJsonObject("armorText"),inspectionData.getAsJsonObject("transitions"));
            var selection=NativeCharacterSelection.prepare(resources,options,tooltips,sprites);
            return new Data(Map.copyOf(views), Map.copyOf(icons), Map.copyOf(meshes), Map.copyOf(sprites),options,tooltips,selection,inspection,InspectionOrnament.prepare(resources,inspection.appearance()));
        }catch(java.io.IOException error){throw new java.io.UncheckedIOException("Preparing native character options",error);}
    }

    static Map<String,ResourceLocation> gearSprites(Map<String,ResourceLocation> icons){
        var sprites=new HashMap<String,ResourceLocation>();
        for(var entry:icons.entrySet()){
            var texture=entry.getValue();String path=texture.getPath();
            if(path.startsWith("textures/gui/inspect/icons/weapon/")||path.startsWith("textures/gui/inspect/icons/armor/"))
                sprites.put(entry.getKey(),ResourceLocation.fromNamespaceAndPath(texture.getNamespace(),"inspect/"+path.substring("textures/gui/inspect/icons/".length(),path.length()-4)));
            // Single sources keep their original namespace and resource ID.
            else if(path.startsWith("textures/gun/slot/")&&path.endsWith(".png"))
                sprites.put(entry.getKey(),texture.withPath(path.substring("textures/".length(),path.length()-4)));
        }
        return Map.copyOf(sprites);
    }

    private static JsonObject readObject(ResourceManager resources, String path) {
        var resource = resources.getResource(ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID, path));
        if (resource.isEmpty()) return new JsonObject();
        try (var reader = resource.get().openAsReader()) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (java.io.IOException | RuntimeException error) {
            Destiny2Mod.LOGGER.warn("Unable to load inspection resource {}", path, error);
            return new JsonObject();
        }
    }

    @Override
    protected void apply(Data data, ResourceManager resources, ProfilerFiller profiler) {
        GuardianCreativeInventoryScreen.Captions.clearCaptions();
        InspectionOrnament.install(data.ornaments());
        current = data;
    }
}
