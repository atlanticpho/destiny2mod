package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.google.gson.*;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Target-palm adaptation is separate from immutable native locator curves.
 * Source meshes without a grip require an explicit, same-mesh geometric point. */
final class NativeSkillGripAdapters {
    static String key(String view,String clip,long inventory,String hand){return view+"/"+clip+"/"+inventory+"/"+hand;}
    static Map<String,JsonObject> load(ResourceManager resources){
        var id=ResourceLocation.parse("destiny2mod:guardian_skill_grip_adapters.json");
        var resource=resources.getResource(id);if(resource.isEmpty())return Map.of();
        try(var reader=resource.get().openAsReader()){
            var root=JsonParser.parseReader(reader).getAsJsonObject();
            var result=new HashMap<String,JsonObject>();
            for(var value:root.getAsJsonArray("bindings"))try{
                var row=value.getAsJsonObject();var identity=row.getAsJsonObject("key");
                String view=identity.get("view").getAsString(),hand=identity.get("hand").getAsString(),clip=identity.get("body_clip").getAsString();long hash=identity.get("inventory_hash").getAsLong();
                result.put(key(view,clip,hash,hand),row);
            }catch(RuntimeException badRow){Destiny2Mod.LOGGER.warn("Skipping unreadable grip entry in {}",id,badRow);}
            return Map.copyOf(result);
        }catch(Exception e){Destiny2Mod.LOGGER.error("Could not load MC skill palm adapters; preserving source locator rendering",e);return Map.of();}
    }
    static Vector3f resolve(JsonObject row,Matrix4f meshToLocator){
        if(row==null)return null;
        try{
            var v=row.getAsJsonArray("mesh_grip_point_blocks");if(v.size()!=3)throw new IllegalArgumentException("Invalid grip point");
            var point=new Vector3f(v.get(0).getAsFloat(),v.get(1).getAsFloat(),v.get(2).getAsFloat());
            if(!point.isFinite()||point.length()>16)throw new IllegalArgumentException("Invalid geometric grip");
            // This point was measured on the pinned source mesh, not on the MC palm.
            return meshToLocator.transformPosition(NativeSkillMeshAssets.sourceMetric(point));
        }catch(Exception e){Destiny2Mod.LOGGER.error("Could not admit MC palm adapter {}; preserving source locator rendering",row,e);return null;}
    }
    static Map<String,JsonObject> loadShields(ResourceManager resources){
        var id=ResourceLocation.parse("destiny2mod:guardian_skill_shield_mounts.json");var resource=resources.getResource(id);if(resource.isEmpty())return Map.of();
        try(var reader=resource.get().openAsReader()){
            var root=JsonParser.parseReader(reader).getAsJsonObject();
            var result=new HashMap<String,JsonObject>();
            for(var value:root.getAsJsonArray("bindings"))try{
                var row=value.getAsJsonObject();var identity=row.getAsJsonObject("key");String view=identity.get("view").getAsString(),clip=identity.get("body_clip").getAsString(),hand=identity.get("hand").getAsString();long hash=identity.get("inventory_hash").getAsLong();
                result.put(key(view,clip,hash,hand),row);
            }catch(RuntimeException badRow){Destiny2Mod.LOGGER.warn("Skipping unreadable grip entry in {}",id,badRow);}
            return Map.copyOf(result);
        }catch(Exception e){Destiny2Mod.LOGGER.error("Could not load MC shield mounts; preserving source locator rendering",e);return Map.of();}
    }
    static NativeSkillMeshAssets.ShieldMount resolveShield(JsonObject row){
        if(row==null)return null;
        try{
            var p=row.getAsJsonArray("disk_center_blocks");var q=row.getAsJsonArray("mesh_to_forearm_rotation_xyzw");if(p.size()!=3||q.size()!=4)throw new IllegalArgumentException("Unknown shield disk frame");
            var center=new Vector3f(p.get(0).getAsFloat(),p.get(1).getAsFloat(),p.get(2).getAsFloat());var rotation=new Quaternionf(q.get(0).getAsFloat(),q.get(1).getAsFloat(),q.get(2).getAsFloat(),q.get(3).getAsFloat());
            float support=row.get("min_support_x_blocks").getAsFloat(),clearance=row.get("clearance_blocks").getAsFloat();
            if(!center.isFinite()||center.length()>16||!rotation.isFinite()||Math.abs(rotation.lengthSquared()-1)>.001f||!Float.isFinite(support)||support>0||support< -2||!Float.isFinite(clearance)||clearance<0||clearance>.125f)throw new IllegalArgumentException("Invalid MC shield disk mount");
            // Center/support belong to source mesh geometry; clearance is an explicit
            // MC forearm gap and remains in actual MC blocks.
            return new NativeSkillMeshAssets.ShieldMount(NativeSkillMeshAssets.sourceMetric(center),rotation.normalize(),NativeSkillMetric.blocks(support),clearance);
        }catch(Exception e){Destiny2Mod.LOGGER.error("Could not admit MC shield mount {}; preserving source locator rendering",row,e);return null;}
    }
    private NativeSkillGripAdapters(){}
}
