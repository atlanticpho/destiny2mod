package com.atlanticpho.destiny2mod.client.render;

import java.util.List;
import java.util.Objects;

/** Original190D4D0/190D620 constant-buffer payloads. The MC collector supplies
 * the actual render-transform array and location offsets and counts.
 * Runtime2AC is a separate field and is not inferred from either count here. */
final class NativeSolarParticleTransformPack {
    /** Owns pack()'s freshly written arrays for the frame. Consumers borrow
     * them read-only; the material assembler captures the final upload prefix. */
    record Packed(float[] transformsCb9,float[] locationCb10,
                  int writtenTransformRows,int writtenLocationRows) {}
    private NativeSolarParticleTransformPack() {}

    static Packed pack(List<NativeSolarWork33.Pose> actualTransforms,int runtimeCount222,
                       short[] offsetsAndCounts,int sourceCount49,java.util.Set<Integer> sourceUnreadOffsets) {
        Objects.requireNonNull(actualTransforms);Objects.requireNonNull(offsetsAndCounts);
        if(runtimeCount222<0||runtimeCount222>0xffff||sourceCount49<0||sourceCount49>255)
            throw new IllegalArgumentException("Actual original transform and location counts required");
        int transforms=Math.min(runtimeCount222,32),locations=Math.min(sourceCount49,32);
        if(actualTransforms.size()<transforms||offsetsAndCounts.length<locations*2)
            throw new IllegalArgumentException("Original payload is shorter than its declared count");
        //Unwritten tails are transport padding. Shader indexing must remain
        //within actual counts; no omitted transform is supplied as identity.
        float[] cb9=new float[64*4],cb10=new float[32*4];
        for(int index=0;index<transforms;index++) {
            var pose=actualTransforms.get(index);
            if(pose==null) {
                if(!sourceUnreadOffsets.contains(index))throw new IllegalArgumentException("Consumed original pose is missing: "+index);
                continue;
            }
            float[] position=pose.positionScale(),quaternion=pose.rotation();
            System.arraycopy(position,0,cb9,index*4,3);cb9[index*4+3]=1.0f;
            System.arraycopy(quaternion,0,cb9,(32+index)*4,4);
        }
        for(int index=0;index<locations;index++)cb10[index*4]=offsetsAndCounts[index*2];
        return new Packed(cb9,cb10,transforms,locations);
    }
}
