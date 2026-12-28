package com.atlanticpho.destiny2mod.client.effects;

import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import java.util.function.UnaryOperator;

/** Mesh carriers for existing skill events; small accents still use Snowstorm. */
public final class VolumetricEffects {
    static final RenderType MATERIAL=RenderType.create("destiny2mod_effect_geometry",DefaultVertexFormat.PARTICLE,VertexFormat.Mode.QUADS,262144,false,true,
        RenderType.CompositeState.builder().setShaderState(new RenderStateShard.ShaderStateShard(GameRenderer::getParticleShader))
            .setTextureState(new RenderStateShard.TextureStateShard(ResourceLocation.fromNamespaceAndPath("destiny2mod","textures/effects/geometry_white.png"),false,false))
            .setTransparencyState(RenderStateShard.LIGHTNING_TRANSPARENCY).setCullState(RenderStateShard.NO_CULL)
            .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST).setWriteMaskState(RenderStateShard.COLOR_WRITE)
            .setLightmapState(RenderStateShard.LIGHTMAP).setOutputState(RenderStateShard.PARTICLES_TARGET).createCompositeState(false));
    public static boolean draw(String name,SnowstormDefinition definition,float ticks,boolean repeat,long seed,PoseStack pose,MultiBufferSource buffers,Vec3 view,UnaryOperator<Vec3> attachment){
        if(!SnowstormEffects.admitted(name))return true;
        var shape=EffectGeometry.shape(name);if(shape==null)return false;
        if(ticks<0||!Float.isFinite(ticks)||view.lengthSqr()>128*128)return true;
        double seconds=ticks/20.;long cycle=repeat?(long)(seconds/definition.period):0;
        int count=repeat?Math.min(4,(int)Math.ceil(definition.lifetime/definition.period)):1;
        int detail=view.lengthSqr()>32*32?12:view.lengthSqr()>16*16?20:32;
        var out=buffers.getBuffer(MATERIAL);
        for(int previous=0;previous<count&&cycle-previous>=0;previous++){
            double age=seconds-(cycle-previous)*definition.period;
            EffectGeometry.emit(shape,age,definition.lifetime,seed+(cycle-previous)*104729,EffectGeometry.radius(name),detail,(a,b,c,d,color)->{
                vertex(out,pose,a,color,0,0,attachment);vertex(out,pose,b,color,1,0,attachment);
                vertex(out,pose,c,color,1,1,attachment);vertex(out,pose,d,color,0,1,attachment);
            });
        }
        return true;
    }
    private static void vertex(VertexConsumer out,PoseStack pose,EffectGeometry.Point p,EffectGeometry.Tint tint,float u,float v,UnaryOperator<Vec3> attachment){
        var q=attachment.apply(new Vec3(p.x(),p.y(),p.z()));out.addVertex(pose.last(),(float)q.x,(float)q.y,(float)q.z)
            .setColor(tint.r(),tint.g(),tint.b(),tint.alpha()).setUv(u,v).setLight(LightTexture.FULL_BRIGHT);
    }
    private VolumetricEffects(){}
}
