package com.atlanticpho.destiny2mod.client.render;
import com.atlanticpho.destiny2mod.entity.NativeHammerOfSolFragmentEntity;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
/** The actual entity has no invented model. Its own C3D666 source particles
 * are drawn by the ordinary native skill pass at the actual carrier pose. */
public final class NativeHammerOfSolFragmentRenderer extends EntityRenderer<NativeHammerOfSolFragmentEntity>{
 public NativeHammerOfSolFragmentRenderer(EntityRendererProvider.Context context){super(context);shadowRadius=0;}
 @Override public ResourceLocation getTextureLocation(NativeHammerOfSolFragmentEntity e){return ResourceLocation.parse("minecraft:textures/misc/white.png");}
}
