package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.*;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
/** Native in-flight grenade mesh. */
public final class PulseGrenadeRenderer extends EntityRenderer<PulseGrenadeEntity> {
    public static final RenderType ARC=material("destiny2mod_pulse_arc",RenderStateShard.PARTICLES_TARGET);
    private static RenderType material(String name,RenderStateShard.OutputStateShard target){return RenderType.create(name,DefaultVertexFormat.PARTICLE,VertexFormat.Mode.QUADS,65536,false,true,
        RenderType.CompositeState.builder().setShaderState(new RenderStateShard.ShaderStateShard(GameRenderer::getParticleShader))
            .setTextureState(new RenderStateShard.TextureStateShard(BarricadeRenderTypes.TEXTURE,false,false))
            .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY).setCullState(RenderStateShard.NO_CULL)
            .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST).setWriteMaskState(RenderStateShard.COLOR_WRITE)
            .setLightmapState(RenderStateShard.LIGHTMAP).setOutputState(target).createCompositeState(false));}
    public PulseGrenadeRenderer(EntityRendererProvider.Context c){super(c);}
    @Override public ResourceLocation getTextureLocation(PulseGrenadeEntity e){return BarricadeRenderTypes.TEXTURE;}
    @Override public void render(PulseGrenadeEntity e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        if(!e.detonated()&&!e.isInvisible()&&e.inventoryHash()!=0){
            var mesh=NativeSkillMeshAssets.worldMesh(e.inventoryHash(),e.isDerivedProjectile());
            if(mesh.isPresent()){
                pose.pushPose();try{
                var motion=e.getDeltaMovement();
                if(motion.lengthSqr()>1e-8)pose.mulPose(new org.joml.Quaternionf().rotationTo(mesh.get().modelForward(),motion.normalize().toVector3f()));
                NativeSkillMeshRenderer.world(pose,buffers,light,mesh.get());
                }finally{pose.popPose();}
            }
        }
        super.render(e,yaw,partial,pose,buffers,light);
    }
}
