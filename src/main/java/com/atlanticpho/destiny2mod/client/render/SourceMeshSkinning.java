package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.bedrock.BedrockPart;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.PolyMeshItem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.*;
import java.util.function.Function;
import org.joml.Matrix4f;
import org.joml.Matrix3f;
import org.joml.Vector3f;

/** Linear blend skinning of exported source weights, in the existing runtime rig axes. */
public final class SourceMeshSkinning {
    public static long cpuDeformations,cpuDeformedVertices;
    public static final class Definition {
        final List<String> bones;
        final Matrix4f[] inverseBind;
        // Offsets are in pairs. The same packed pair table feeds both CPU and SSBO.
        final int[] offsets,pairs;
        final int[] sourcePosition;

        public Definition(PolyMeshItem.Skinning source,int positions,List<Integer> positionIndices) {
            if(source.schema!=1 || !"json_model_pixels".equals(source.space)
                || !"flat_object_bind_axes".equals(source.bind_axes) || source.bones==null
                || source.inverse_bind==null || source.inverse_bind.size()!=source.bones.size()
                || source.weights==null || source.weights.size()!=positions)
                throw new IllegalArgumentException("Invalid source mesh skinning contract");
            if(new HashSet<>(source.bones).size()!=source.bones.size())throw new IllegalArgumentException("Duplicate skin bones");
            bones=List.copyOf(source.bones);
            inverseBind=new Matrix4f[bones.size()];
            Matrix4f basis=new Matrix4f().scaling(1f/16,-1f/16,1f/16);
            Matrix4f inverseBasis=new Matrix4f(basis).invert();
            float[] data=new float[16];var bind=new Matrix4f();
            for(int i=0;i<inverseBind.length;i++) {
                var row=source.inverse_bind.get(i);
                if(row==null || row.size()!=16)throw new IllegalArgumentException("Invalid inverse bind matrix");
                for(int j=0;j<16;j++){data[j]=row.get(j);if(!Float.isFinite(data[j]))throw new IllegalArgumentException("Nonfinite skin matrix");}
                inverseBind[i]=new Matrix4f(basis).mul(bind.set(data)).mul(inverseBasis);
            }
            offsets=new int[positions+1];
            for(int i=0;i<positions;i++){
                var row=source.weights.get(i);
                if(row==null||row.isEmpty()||row.size()>16)throw new IllegalArgumentException("Invalid skin influences");
                offsets[i+1]=Math.addExact(offsets[i],row.size());
            }
            pairs=new int[Math.multiplyExact(offsets[positions],2)];
            for(int i=0;i<positions;i++) {
                var row=source.weights.get(i);
                float total=0;
                for(int j=0;j<row.size();j++) {
                    var pair=row.get(j);
                    if(pair==null||pair.size()!=2)throw new IllegalArgumentException("Invalid skin pair");
                    float id=pair.get(0),w=pair.get(1);
                    if(!Float.isFinite(id)||id!=(int)id||id<0||id>=inverseBind.length||!Float.isFinite(w)||w<0)
                        throw new IllegalArgumentException("Invalid source skin weight");
                    int at=2*(offsets[i]+j);
                    pairs[at]=(int)id;pairs[at+1]=Float.floatToRawIntBits(w);total+=w;
                }
                if(Math.abs(total-1)>1e-4f)throw new IllegalArgumentException("Unnormalized source skin weights");
            }
            sourcePosition=positionIndices.stream().mapToInt(Integer::intValue).toArray();
            for(int index:sourcePosition)Objects.checkIndex(index,positions);
        }
    }

    private final Definition definition;
    private Function<String,BedrockPart> lookup;
    private String host;

    public SourceMeshSkinning(PolyMeshItem.Skinning source,int positions,List<Integer> positionIndices) {
        this(new Definition(source,positions,positionIndices));
    }

    SourceMeshSkinning(Definition definition) {
        this.definition=definition;
    }

    SourceMeshSkinning nested(){
        var copy=new SourceMeshSkinning(definition);
        copy.bind(host,lookup);
        return copy;
    }
    public void bind(String host,Function<String,BedrockPart> lookup){this.host=host;this.lookup=lookup;this.rig=new Rig();}

    /** Immutable source arrays are consumed once when the GPU mesh is created. */
    int paletteFloats(){return Math.multiplyExact(definition.inverseBind.length,32);}
    public SourceSkinGpu createGpu(float[] vertices,int[] indices) {
        return new SourceSkinGpu(vertices,indices,definition);
    }

    // Only the topology is cached. Re-evaluate each unique ancestor once per
    // sample, in the same root-to-leaf operation order as BedrockPart.
    private Rig rig;
    private static final class Node {
        final BedrockPart bone;
        final Node parent;
        final Matrix4f world=new Matrix4f();
        Node(BedrockPart bone,Node parent){this.bone=bone;this.parent=parent;}
    }
    private static Node resolve(BedrockPart bone,IdentityHashMap<BedrockPart,Node> known,List<Node> order) {
        if(bone==null)return null;
        if(known.containsKey(bone)){
            Node node=known.get(bone);
            if(node==null)throw new IllegalStateException("Skin hierarchy cycle");
            return node;
        }
        known.put(bone,null);
        Node node=new Node(bone,resolve(bone.getParent(),known,order));
        known.put(bone,node);
        order.add(node);
        return node;
    }
    private BedrockPart required(String name){
        if(lookup==null)throw new IllegalStateException("Skin rig was not bound");
        var bone=lookup.apply(name);
        if(bone==null)throw new IllegalArgumentException("Missing source skin bone: "+name);
        return bone;
    }
    final class Rig {
        final PoseStack scratch=new PoseStack();
        final Matrix4f inverse=new Matrix4f(), padded=new Matrix4f();
        final Node root;
        final Node[] order, joints=new Node[definition.inverseBind.length];
        final Matrix4f[] positions=new Matrix4f[joints.length];
        final Matrix3f[] normals=new Matrix3f[joints.length];
        Rig(){
            var known=new IdentityHashMap<BedrockPart,Node>();
            var nodes=new ArrayList<Node>();
            root=resolve(required(host),known,nodes);
            for(int i=0;i<joints.length;i++){
                joints[i]=resolve(required(definition.bones.get(i)),known,nodes);
                positions[i]=new Matrix4f();
                normals[i]=new Matrix3f();
            }
            order=nodes.toArray(Node[]::new);
        }
        void sample(){
            for(var node:order){
                scratch.setIdentity();
                if(node.parent!=null)scratch.last().pose().set(node.parent.world);
                node.bone.translateAndRotateAndScale(scratch);
                node.world.set(scratch.last().pose());
            }
            inverse.set(root.world).invert();
            // A hidden (zero-scale) host has no local inverse. Do not leak the previous pose.
            if(!inverse.isFinite()){
                for(int i=0;i<positions.length;i++){
                    positions[i].identity();
                    normals[i].identity();
                }
                return;
            }
            for(int i=0;i<positions.length;i++){
                positions[i].set(inverse).mul(joints[i].world).mul(definition.inverseBind[i]);
                normals[i].set(positions[i]).invert().transpose();
                if(!normals[i].isFinite())normals[i].identity();
            }
        }
    }

    Rig palette() {
        rig.sample();
        return rig;
    }

    /** A separate captured palette for every draw, including shadows and repeated owners.
     * Column-major position mat4 followed by a padded inverse-transpose normal mat4. */
    public float[] captureGpuPalette() {
        return capture(palette());
    }
    float[] capture(Rig palette){
        float[] data=new float[palette.positions.length*32];
        for(int i=0;i<palette.positions.length;i++) {
            palette.positions[i].get(data,i*32);
            palette.padded.identity().set(palette.normals[i]).get(data,i*32+16);
        }
        return data;
    }

    /** Deform only when a CPU geometry consumer or unsupported GPU path needs it. */
    public void deform(float[] input,float[] output) {
        deform(palette(),input,output);
    }
    void deform(Rig captured,float[] input,float[] output){
        var palette=captured.positions;var normals=captured.normals;
        cpuDeformations++;cpuDeformedVertices+=definition.sourcePosition.length;
        Vector3f p=new Vector3f(),n=new Vector3f(),sumP=new Vector3f(),sumN=new Vector3f();
        for(int vertex=0;vertex<definition.sourcePosition.length;vertex++) {
            int offset=vertex*8,index=definition.sourcePosition[vertex];sumP.zero();sumN.zero();
            output[offset+3]=input[offset+3];output[offset+4]=input[offset+4];
            int limit=2*definition.offsets[index+1];
            for(int j=2*definition.offsets[index];j<limit;j+=2) {
                int bone=definition.pairs[j];float weight=Float.intBitsToFloat(definition.pairs[j+1]);
                p.set(input[offset]/16,input[offset+1]/16,input[offset+2]/16);palette[bone].transformPosition(p);sumP.fma(weight,p);
                n.set(input[offset+5],input[offset+6],input[offset+7]);normals[bone].transform(n);sumN.fma(weight,n);
            }
            output[offset]=sumP.x*16;output[offset+1]=sumP.y*16;output[offset+2]=sumP.z*16;
            if(sumN.lengthSquared()>1e-12f)sumN.normalize();
            output[offset+5]=sumN.x;output[offset+6]=sumN.y;output[offset+7]=sumN.z;
        }
    }
}
