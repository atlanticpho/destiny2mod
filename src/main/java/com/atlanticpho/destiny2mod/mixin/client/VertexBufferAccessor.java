package com.atlanticpho.destiny2mod.mixin.client;

import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** GPU preparation writes the existing retained buffer without replacing its VAO. */
@Mixin(VertexBuffer.class)
public interface VertexBufferAccessor {
    @Accessor("vertexBufferId") int destiny2mod$vertexBufferId();
    @Accessor("mode") VertexFormat.Mode destiny2mod$mode();
    @Accessor("sequentialIndices") com.mojang.blaze3d.systems.RenderSystem.AutoStorageIndexBuffer destiny2mod$sequentialIndices();
    @Accessor("indexCount") int destiny2mod$indexCount();
}
