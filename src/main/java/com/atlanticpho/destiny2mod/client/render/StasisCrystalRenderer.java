package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.entity.StasisCrystalEntity;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;

import net.neoforged.bus.api.SubscribeEvent;

@net.neoforged.fml.common.EventBusSubscriber(modid="destiny2mod",value=net.neoforged.api.distmarker.Dist.CLIENT)
public final class StasisCrystalRenderer extends EntityRenderer<StasisCrystalEntity> {
    private static final java.util.Map<StasisCrystalEntity,Float> damage=new java.util.WeakHashMap<>();
    private static final java.util.Set<StasisCrystalEntity> linked=java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
    private static final java.util.Set<StasisCrystalEntity> started=java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
    @SubscribeEvent public static void update(net.neoforged.neoforge.event.tick.EntityTickEvent.Post event){
        if(!(event.getEntity() instanceof StasisCrystalEntity block)||!block.level().isClientSide
            ||block.planter()<0)return;
        var owner=block.level().getEntity(block.planter());
        if(owner==null)return;
        var previous=damage.put(block,block.damaged());
        if(previous!=null&&block.damaged()>previous&&block.health()>0)
            NativeArcSkillAudio.crystal(owner,Integer.toUnsignedLong(block.getId()),
                block.wall()?0x80A5B11E:block.quake()?0x80C30E64:0x80A5B262,2,block.position());
        int travel=Math.abs(block.travel());
        if(travel!=0&&block.age()>=-travel&&block.age()<0&&linked.add(block)){
            NativeArcGrenadePhases.crystalLink(block);
            if(block.bloom())NativeTraitActors.bloom(block,travel);
        }
        if(block.formed()&&started.add(block))NativeArcGrenadePhases.crystal(block,false);
    }
    @SubscribeEvent public static void leaving(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent event){
        if(event.getEntity() instanceof StasisCrystalEntity block&&event.getLevel().isClientSide()){
            visibleWorld.remove(block);
            damage.remove(block);
            linked.remove(block);
            started.remove(block);
            NativeArcGrenadePhases.crystal(block,true);
        }
    }
    public StasisCrystalRenderer(EntityRendererProvider.Context context){super(context);}
    // Submit the custom VBO in the same world pass as the fracture meshes,
    // outside the buffered entity render types. Retain only live client entities.
    private static final java.util.Set<StasisCrystalEntity> visibleWorld=new java.util.LinkedHashSet<>();
    @SubscribeEvent public static void joined(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e){
        if(e.getLevel().isClientSide()&&e.getEntity() instanceof StasisCrystalEntity block)visibleWorld.add(block);
    }
    @SubscribeEvent public static void unload(net.neoforged.neoforge.event.level.LevelEvent.Unload e){
        if(e.getLevel().isClientSide())visibleWorld.removeIf(block->block.level()==e.getLevel());
    }
    static boolean hasBodies(){return !visibleWorld.isEmpty();}
    static void bodies(net.neoforged.neoforge.client.event.RenderLevelStageEvent e,org.joml.Matrix4f view,float partial){
        var mc=net.minecraft.client.Minecraft.getInstance();
        var eye=e.getCamera().getPosition();
        var transform=new org.joml.Matrix4f();
        for(var block:visibleWorld){
            if(block.level()!=mc.level||block.isInvisible()||block.isRemoved()||!block.shouldRenderAtSqrDistance(block.distanceToSqr(eye))
                ||!e.getFrustum().isVisible(block.footprint().inflate(.75)))continue;
            var center=block.position().subtract(eye);
            StasisBlockMesh.draw(transform.set(view).translate((float)center.x,(float)center.y,(float)center.z)
                .rotateY((float)Math.toRadians(block.getYRot())),e.getProjectionMatrix(),block,partial);
        }
    }
    @Override public ResourceLocation getTextureLocation(StasisCrystalEntity entity){return StasisBlockMesh.MATERIAL;}
}
