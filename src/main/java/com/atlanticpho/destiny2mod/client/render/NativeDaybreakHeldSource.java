package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;

/** Daybreak's original sword, material and normal/emission programs use the
 * current accepted held transform. The retained rigid mesh and actions stay
 * unchanged; source WeaponInput math receives an explicit MC input adapter. */
final class NativeDaybreakHeldSource {
    private static NativeSolarGrenadeFactory.Resources resources;
    static boolean supports(long inventory){return inventory==2274196886L;}
    static void install(NativeSolarGrenadeFactory.Resources actual,NativeSolarMcMeshRenderer meshes)throws IOException {
        clear();var proof=actual.assets().parameter("daybreak_held_model");
        meshes.bindHeld(proof);
        resources=actual;
    }
    static void clear(){resources=null;}
    static boolean ready(int owner,long cast){
        var mc=Minecraft.getInstance();if(resources==null||mc.level==null)return false;
        if(!(mc.level.getEntity(owner) instanceof LivingEntity living)||!living.isAlive()||living.isRemoved())return false;
        var state=NativeRoamingSuperClient.state(living);
        if(state!=null)return supports(state.inventoryHash())&&state.castId()==cast;
        // The accepted262 owns its actual action identity after paid cleanup.
        // Its metadata retains the real parent without reviving that super.
        return living instanceof net.minecraft.client.player.AbstractClientPlayer player
            &&NativeDaybreakHeldOwner.materialParent(player,cast,mc.getTimer().getGameTimeDeltaPartialTick(false))>0;
    }
    static boolean certified(JsonObject model,JsonObject mesh,JsonObject part,String material){
        return resources!=null&&"80C34CE1".equals(model.get("model").getAsString())&&mesh.get("mesh").getAsInt()==0
            &&"80C34CDD".equals(material)&&"MainGeom0".equals(part.get("lod").getAsString())
            &&part.get("part").getAsInt()==0&&part.get("render_stage").getAsInt()==0
            &&part.get("index_offset").getAsInt()==0&&part.get("index_count").getAsInt()==13904;
    }
    static boolean needsFrame(){return NativeSkillHeldSourceCapture.current(NativeSkillMeshAssets.View.TP).stream()
        .anyMatch(h->supports(h.inventoryHash())&&ready(h.ownerId(),h.cast()));}
    static void render(NativeSkillHeldSourceCapture.Held held,NativeSolarMcSpace space,NativeSolarMcMeshRenderer meshes,
            NativeSolarMcSharedBindings.Frame shared,NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,
            boolean transparent)throws IOException {
        if(transparent||!supports(held.inventoryHash())||held.view()!=NativeSkillMeshAssets.View.TP||!ready(held.ownerId(),held.cast()))return;
        var mc=Minecraft.getInstance();if(held.frame()!=GuardianPoseSockets.frame()||held.level()!=mc.level)return;
        float partial=mc.getTimer().getGameTimeDeltaPartialTick(false);
        var inputs=NativeDaybreakMaterialInputs.current(held.ownerId(),held.cast(),partial);
        if(!inputs.containsKey("A98CE5CA"))return;
        var pose=NativeSolarWork33.Pose.IDENTITY;
        // All converted props share R*source/U. Reuse that exact current-frame
        // bridge; it changes neither sword geometry nor the accepted grip.
        int submitted=meshes.heldSource("80C34CE1",pose,inputs,Map.of(),shared,targets,scene,false,NativeHammerOfSolHeldSource.sourceModelToSourceWorld(held,space),false);

    }
    private NativeDaybreakHeldSource(){}
}
