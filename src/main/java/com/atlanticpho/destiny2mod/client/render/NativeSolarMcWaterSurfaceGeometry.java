package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.nio.ByteBuffer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.Vec3;

/** Actual MC liquid quads inside the original twenty-source-unit water field.
 * No section buffers, invented flat plane, displaced height or world cache. */
final class NativeSolarMcWaterSurfaceGeometry {
    static ByteBuffer capture(ClientLevel level, BlockRenderDispatcher dispatcher,
                              NativeSolarMcSpace space, float[] mapping, MeshStream stream) {
        // The native view supplies the footprint; the actual loaded sections
        // supply every height. A heightmap would omit underground water.
        var first = space.positionToMc(mapping[0] - 1f / mapping[2],
                mapping[1] - 1f / mapping[3], 0);
        var last = space.positionToMc(mapping[0], mapping[1], 0);
        int minX = Mth.floor(Math.min(first.x, last.x));
        int maxX = Mth.floor(Math.max(first.x, last.x));
        int minZ = Mth.floor(Math.min(first.z, last.z));
        int maxZ = Mth.floor(Math.max(first.z, last.z));
        var capture=new Capture(space,stream);
        for (int chunkX = minX >> 4; chunkX <= maxX >> 4; chunkX++) {
            for (int chunkZ = minZ >> 4; chunkZ <= maxZ >> 4; chunkZ++) {
                var chunk = level.getChunkSource().getChunk(chunkX, chunkZ, ChunkStatus.FULL, false);
                if (chunk == null) continue; // Never request a missing world chunk.
                var sections = chunk.getSections();
                int x0 = Math.max(minX, chunkX << 4), x1 = Math.min(maxX, (chunkX << 4) + 15);
                int z0 = Math.max(minZ, chunkZ << 4), z1 = Math.min(maxZ, (chunkZ << 4) + 15);
                for (int index = 0; index < sections.length; index++) {
                    var section = sections[index];
                    if (section.hasOnlyAir() || !section.maybeHas(state -> state.getFluidState().is(FluidTags.WATER))) continue;
                    int sectionY = level.getSectionYFromSectionIndex(index) << 4;
                    for (int y = sectionY; y < sectionY + 16; y++) {
                        for (int z = z0; z <= z1; z++) {
                            for (int x = x0; x <= x1; x++) {
                                var state = section.getBlockState(x & 15, y & 15, z & 15);
                                var fluid = state.getFluidState();
                                if (!fluid.is(FluidTags.WATER)) continue;
                                
                                // This is LiquidBlockRenderer's actual top
                                // face gate. Interior lake blocks cannot
                                // contribute a surface normal; avoid invoking
                                // the full neighbour/UV tessellator for them.
                                int localY=y & 15;
                                if (localY<15 && section.getBlockState(x & 15,localY+1,z & 15)
                                        .shouldHideAdjacentFluidFace(Direction.DOWN,fluid)) continue;
                                var pos=new BlockPos(x,y,z);
                                if (localY==15 && level.getBlockState(pos.above()).shouldHideAdjacentFluidFace(Direction.DOWN,fluid)) continue;
                                capture.begin(pos);
                                // Includes the real fluid extension, neighbour
                                // culling, four corner heights and flowing UVs.
                                dispatcher.renderLiquid(pos, level, capture, state, fluid);
                                capture.finish();
                            }
                        }
                    }
                }
            }
        }
        return capture.output==null?null:capture.output.flip();
    }

    static double sectionWorld(int block, float local) { return (block & ~15) + (double)local; }

    static boolean upward(Vec3 first, Vec3 second, Vec3 third) {
        // LiquidBlockRenderer gives even side vertices the normal (0,1,0).
        // Actual winding, rather than that attribute, identifies the top face.
        return upward(first.x,first.z,second.x,second.z,third.x,third.z);
    }
    private static boolean upward(double x0,double z0,double x1,double z1,double x2,double z2){
        return (z1-z0)*(x2-x0)-(x1-x0)*(z2-z0)>0;
    }

    private static final class Capture implements VertexConsumer {
        private static final int QUAD_BYTES=6*24;
        private final NativeSolarMcSpace space;
        private final MeshStream stream;
        // Four section-space vertices. Keep doubles for the original winding test.
        private final double[] quad=new double[24];
        private int offset,baseX,baseY,baseZ;
        private ByteBuffer output;

        Capture(NativeSolarMcSpace space,MeshStream stream){this.space=space;this.stream=stream;}
        void begin(BlockPos pos){
            offset=0;
            baseX=pos.getX() & ~15;baseY=pos.getY() & ~15;baseZ=pos.getZ() & ~15;
        }
        void finish(){
            if(offset!=24)return;
            offset=0;
            if(!upward(quad[0],quad[2],quad[6],quad[8],quad[12],quad[14]))return;
            if(output==null)output=stream.begin(QUAD_BYTES).clear();
            else if(output.remaining()<QUAD_BYTES){
                int written=output.position();
                output=stream.begin(Math.max(written+QUAD_BYTES,written+written/2)).clear().position(written);
            }
            emit(0);emit(6);emit(12);emit(0);emit(12);emit(18);
        }
        private void emit(int i){
            space.putPositionFromMc(output,quad[i],quad[i+1],quad[i+2]);
            output.putFloat((float)quad[i+3]).putFloat(-(float)quad[i+5]).putFloat((float)quad[i+4]);
        }
        @Override public VertexConsumer addVertex(float x,float y,float z){
            finish();
            quad[offset]=baseX+(double)x;quad[offset+1]=baseY+(double)y;quad[offset+2]=baseZ+(double)z;
            quad[offset+3]=quad[offset+4]=quad[offset+5]=0;
            offset+=6;
            return this;
        }
        @Override public VertexConsumer setColor(int r,int g,int b,int a){return this;}
        @Override public VertexConsumer setUv(float u,float v){return this;}
        @Override public VertexConsumer setUv1(int u,int v){return this;}
        @Override public VertexConsumer setUv2(int u,int v){return this;}
        @Override public VertexConsumer setNormal(float x,float y,float z){
            quad[offset-3]=x;quad[offset-2]=y;quad[offset-1]=z;return this;
        }
    }

    private NativeSolarMcWaterSurfaceGeometry() {}
}
