package com.atlanticpho.destiny2mod.client.gui;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.client.render.MeshRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
/** Static display assets from the supplied weapon files, kept separate from playable gun definitions. */
final class ClassWeaponPreview {
    private record Asset(ResourceLocation geometry,ResourceLocation color){
        Asset(String name){this(ResourceLocation.parse("destiny2mod:class_weapons/"+name+".json"),
                ResourceLocation.parse("destiny2mod:class_weapons/"+name+"_color.png"));}
    }
    private static final Asset TITAN=new Asset("sweetbusiness"),HUNTER=new Asset("sunshot"),WARLOCK=new Asset("riskrunner");
    static void draw(PoseStack pose,MultiBufferSource buffers,GuardianClass kind,float effectAge,boolean powered){
        var asset=switch(kind){case TITAN->TITAN;case HUNTER->HUNTER;case WARLOCK->WARLOCK;};
        float[] v=GuiRenderResources.previewMesh(asset.geometry());
  if(v==null)return;
  var buffer=buffers.getBuffer(MeshRenderTypes.entityTranslucentTriangles(asset.color()));
  for(int i=0;i<v.length;i+=8)buffer.addVertex(pose.last(),v[i],v[i+1],v[i+2]).setColor(-1).setUv(v[i+3],v[i+4]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose.last(),v[i+5],v[i+6],v[i+7]);
  if(kind==GuardianClass.TITAN)return;
  var surface=com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.preview(asset.color(),(long)Math.floor(effectAge),powered);
  if(surface==null||surface.emission()==null)return;
  var glow=buffers.getBuffer(MeshRenderTypes.emissiveTriangles(surface.emission()));
  for(int i=0;i<v.length;i+=8)glow.addVertex(pose.last(),v[i],v[i+1],v[i+2]).setColor(-1).setUv(v[i+3],v[i+4]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose.last(),v[i+5],v[i+6],v[i+7]);
  com.atlanticpho.destiny2mod.client.render.WeaponPreviewEffects.draw(pose,buffers,kind==GuardianClass.WARLOCK,effectAge,powered,System.nanoTime()/50_000_000L);
 }
 private ClassWeaponPreview(){}
}
