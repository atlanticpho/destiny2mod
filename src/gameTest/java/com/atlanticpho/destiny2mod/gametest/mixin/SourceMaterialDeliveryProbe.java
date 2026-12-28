package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.client.render.NativeLensRenderer;
import com.atlanticpho.destiny2mod.gametest.SourceMaterialDeliveryWitness;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.MeshData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value=NativeLensRenderer.class,remap=false)
public abstract class SourceMaterialDeliveryProbe {
    @Redirect(method="finishLenses",at=@At(value="INVOKE",target="Lcom/mojang/blaze3d/vertex/BufferUploader;drawWithShader(Lcom/mojang/blaze3d/vertex/MeshData;)V"),require=1)
    private static void submitted(MeshData mesh){
        SourceMaterialDeliveryWitness.before(mesh);
        com.atlanticpho.destiny2mod.gametest.SourceMaterial14DrawWitness.before(mesh);
        BufferUploader.drawWithShader(mesh);
        com.atlanticpho.destiny2mod.gametest.SourceMaterial14DrawWitness.after();
        SourceMaterialDeliveryWitness.after();
    }
}
