package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import static com.atlanticpho.destiny2mod.perk.RollWorld.POOL_RADIUS;

/** World-owned projection. The UV origin stays at impact across steps and slabs.
 * Stop at the first collision, including shapes driven by neighboring blocks. */
final class BlightSurface {
    private static final float R=(float)POOL_RADIUS;
    private final Vec3 at;
    private final int x0,z0,y0,nx;

    private final float[] tops;
    private final BlockPos.MutableBlockPos cursor=new BlockPos.MutableBlockPos();
    private int occupied;
    BlightSurface(Vec3 at){
        this.at=at;
        x0=Mth.floor(at.x-R);z0=Mth.floor(at.z-R);y0=Mth.floor(at.y);
        nx=Mth.ceil(at.x+R)-x0;int nz=Mth.ceil(at.z+R)-z0;
        tops=new float[nx*nz];
        java.util.Arrays.fill(tops,Float.NaN);
    }
    boolean empty(){return occupied==0;}
    void update(ClientLevel world){
        occupied=0;
        for(int i=0;i<tops.length;i++){
            int x=x0+i%nx,z=z0+i/nx;
            cursor.set(x,y0,z);
            if(!world.hasChunkAt(cursor)){
                tops[i]=Float.NaN;

                continue;
            }
            tops[i]=Float.NaN;
            for(int j=0;j<4;j++){
                var state=world.getBlockState(cursor.setY(y0+1-j));
                    if(state.isAir())continue;
                    var shape=state.getCollisionShape(world,cursor);
                    if(shape.isEmpty())continue;
                    double height=cursor.getY()+shape.max(net.minecraft.core.Direction.Axis.Y)-at.y;
                    if(Math.abs(height)<=1)tops[i]=(float)(height+.025);
                    break;
                }

            if(Float.isFinite(tops[i]))occupied++;
        }
    }
    void draw(VertexConsumer out,Matrix4f matrix,float[] tint,float alpha){
        for(int i=0;i<tops.length;i++){
            if(!Float.isFinite(tops[i]))continue;
            float x=(float)(x0+i%nx-at.x),z=(float)(z0+i/nx-at.z);
            for(int k=0;k<4;k++){
                float u=Math.clamp(x+(k==1||k==2?1:0),-R,R);
                float v=Math.clamp(z+(k<2?1:0),-R,R);
                out.addVertex(matrix,u,tops[i],v).setUv(.5f+u/(2*R),.5f-v/(2*R))
                        .setColor(tint[0]*.5f,tint[1]*.5f,tint[2]*.5f,alpha);
            }
        }
    }
}
