package com.atlanticpho.destiny2mod.client.render;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.List;
import net.minecraft.world.phys.Vec3;

/** The two triangles at a bent skin seam share positions and retain their rest UVs. */
public final class NativeSolarJointTriangleChecks {
    private static ByteBuffer buffer(){return ByteBuffer.allocateDirect(3*64).order(ByteOrder.LITTLE_ENDIAN);}

    // Reconstruct independently from the actual bytes consumed by the shader.
    private static void checkPose(NativeSolarMcSpace space, NativeSolarMcBindSurface.Batch part,
                                  NativeSolarMcMeshCapture.Vertex... corners) {
        var data = part.vertices().duplicate().order(ByteOrder.LITTLE_ENDIAN);
        var rows = part.objectRows();
        for (int i = 0; i < corners.length; i++) {
            int base = data.position() + i * part.stride();
            float x = data.getFloat(base), y = data.getFloat(base + 4), z = data.getFloat(base + 8);
            var expected = space.positionFromMc(corners[i].world());
            var actual = new Vec3(rows[0]*x + rows[4]*y + rows[8]*z + rows[12],
                    rows[1]*x + rows[5]*y + rows[9]*z + rows[13],
                    rows[2]*x + rows[6]*y + rows[10]*z + rows[14]);
            if (!(actual.distanceToSqr(expected) <= 1e-10))
                throw new AssertionError("Corner " + i + " moved in " + part.stride() + "-byte material path");
            if (data.getFloat(base+48) != corners[i].u() || data.getFloat(base+52) != corners[i].v())
                throw new AssertionError("UV changed at corner " + i);
        }
    }

    public static void main(String[] args){
        var space=new NativeSolarMcSpace(new Vec3(10,22,-3),2);
        var a=new NativeSolarMcMeshCapture.Vertex(new Vec3(10,22,-3),0,0,0,1,0);
        var b=new NativeSolarMcMeshCapture.Vertex(new Vec3(11,22,-3),1,0,0,1,0);
        var c=new NativeSolarMcMeshCapture.Vertex(new Vec3(11.2,22.9,-2.65),1,1,0,1,0);
        var d=new NativeSolarMcMeshCapture.Vertex(new Vec3(10.05,22.8,-2.9),0,1,0,1,0);
        Vec3 p=Vec3.ZERO,q=new Vec3(2,0,0),s=new Vec3(2,0,2),t=new Vec3(0,0,2);
        var first=NativeSolarMcBindSurface.jointTriangle(space,List.of(a,b,c),p,q,s,buffer());
        var second=NativeSolarMcBindSurface.jointTriangle(space,List.of(a,c,d),p,s,t,buffer());
        checkPose(space,first,a,b,c);
        checkPose(space,second,a,c,d);
        var charted=NativeSolarMcBindSurface.surfaceBatches(List.of(first,second));
        if(charted.size()!=2)throw new AssertionError("One triangle vanished");
        checkPose(space,charted.get(0),a,b,c);
        checkPose(space,charted.get(1),a,c,d);
        for(var part:charted){
            if(part.vertexCount()!=3||!part.surfaceTransport())
                throw new AssertionError("UV material branch changed posed geometry");
            var floats=part.vertices().duplicate().order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer();
            while(floats.hasRemaining())if(!Float.isFinite(floats.get()))throw new AssertionError("Non-finite interpolant");
        }
        if(NativeSolarMcBindSurface.jointTriangle(space,List.of(a,b,b),p,q,q,buffer())!=null)
            throw new AssertionError("Repeated corner emitted a zero-area triangle");
        System.out.println("PASS: both skinned triangles, native 64/80-byte material paths and clipped degenerate corner");
    }
}
