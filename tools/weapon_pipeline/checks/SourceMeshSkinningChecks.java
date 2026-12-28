import com.atlanticpho.destiny2mod.client.bedrock.BedrockPart;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.PolyMeshItem;
import com.atlanticpho.destiny2mod.client.render.SourceMeshSkinning;
import com.atlanticpho.destiny2mod.network.ServerMessageTracer;
import io.netty.buffer.Unpooled;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import java.util.*;

public class SourceMeshSkinningChecks {
    static class Bone extends BedrockPart {Bone(String name,BedrockPart parent){super(name);this.parent=parent;}void parent(BedrockPart parent){this.parent=parent;}}
    static List<Float> inverse(float x,float y,float z){return List.of(1f,0f,0f,0f,0f,1f,0f,0f,0f,0f,1f,0f,-x,-y,-z,1f);}
    static void close(float a,float b){if(Math.abs(a-b)>1e-4f)throw new AssertionError(a+" != "+b);}
    public static void main(String[] args) {
        var root=new BedrockPart("root");root.setPos(0,24,0);
        var a=new Bone("a",root);a.setPos(16,0,0);
        var b=new Bone("b",root);b.setPos(0,-16,0);
        var rig=Map.of("root",root,"a",a,"b",b);
        var s=new PolyMeshItem.Skinning();s.schema=1;s.space="json_model_pixels";s.bind_axes="flat_object_bind_axes";
        s.bones=List.of("a","b");s.inverse_bind=List.of(inverse(16,0,0),inverse(0,16,0));
        s.weights=List.of(List.of(List.of(0f,.25f),List.of(1f,.75f)));
        var skin=new SourceMeshSkinning(s,1,List.of(0,0));skin.bind("root",rig::get);
        float[] input={8,-8,2,.1f,.2f,0,0,1,8,-8,2,.3f,.4f,0,0,1},out=new float[16];
        skin.deform(input,out);
        for(int i=0;i<input.length;i++)close(input[i],out[i]);
        var originalPalette=skin.captureGpuPalette();
        a.offsetX=1;
        var moved=skin.captureGpuPalette();
        close(originalPalette[12],0);close(moved[12],1);
        if(originalPalette==moved)throw new AssertionError("Aliased pose snapshots");
        skin.deform(input,out);close(out[0],12);close(out[8],12);close(out[3],.1f);close(out[11],.3f);
        root.zRot=.7f;skin.deform(input,out);close(out[0],12);close(out[1],-8);
        a.offsetX=0;root.zRot=0;b.zRot=(float)Math.PI/2;skin.deform(input,out);
        // B rotates (8,+8) about its bind pivot (0,-16); A stays at the bind vertex.
        close(out[0],-4);close(out[1],-8);close(out[7],1);
        s.weights=List.of(List.of(List.of(0f,.2f)));
        try{new SourceMeshSkinning(s,1,List.of(0));throw new AssertionError("Accepted invalid weights");}catch(IllegalArgumentException expected){}
        var packet=new ServerMessageTracer(new Vec3(18.25,72,-40),new Vec3(.2,.3,.4).normalize(),8,150,17,ResourceLocation.parse("destiny2_gunpack:weapon_1345867570"));
        var bytes=Unpooled.buffer();ServerMessageTracer.STREAM_CODEC.encode(bytes,packet);
        if(!packet.equals(ServerMessageTracer.STREAM_CODEC.decode(bytes))||bytes.readableBytes()!=0)throw new AssertionError("Tracer packet lost its accepted muzzle/owner/weapon");bytes.release();
        if(args.length>0)try {
            var pojo=new com.google.gson.Gson().fromJson(java.nio.file.Files.readString(java.nio.file.Path.of(args[0])),com.atlanticpho.destiny2mod.client.bedrock.pojo.BedrockModelPOJO.class);
            var bones=pojo.getGeometryModelNew().getBones();var actual=new HashMap<String,Bone>();var metadata=new HashMap<String,com.atlanticpho.destiny2mod.client.bedrock.pojo.BonesItem>();
            for(var row:bones){actual.put(row.getName(),new Bone(row.getName(),null));metadata.put(row.getName(),row);}
            for(var row:bones) {
                var bone=actual.get(row.getName());var pivot=row.getPivot();var parent=row.getParent()==null?null:metadata.get(row.getParent());
                bone.parent(actual.get(row.getParent()));
                bone.setPos(pivot.get(0)-(parent==null?0:parent.getPivot().get(0)),(parent==null?24:parent.getPivot().get(1))-pivot.get(1),pivot.get(2)-(parent==null?0:parent.getPivot().get(2)));
                var rotation=row.getRotation();if(rotation!=null){bone.xRot=(float)Math.toRadians(rotation.get(0));bone.yRot=(float)Math.toRadians(rotation.get(1));bone.zRot=(float)Math.toRadians(rotation.get(2));}
            }
            int count=0,mixed=0;
            for(var row:bones) {
                var mesh=row.getPolyMesh();if(mesh==null||mesh.getSkinning()==null)continue;
                int size=mesh.getPositions().size();var index=new ArrayList<Integer>();float[] original=new float[size*8],result=new float[size*8];
                for(int i=0;i<size;i++){index.add(i);var p=mesh.getPositions().get(i);original[i*8]=p.get(0);original[i*8+1]=-p.get(1);original[i*8+2]=p.get(2);original[i*8+7]=1;if(mesh.getSkinning().weights.get(i).size()>1)mixed++;}
                var tested=new SourceMeshSkinning(mesh.getSkinning(),size,index);tested.bind(row.getName(),actual::get);tested.deform(original,result);
                for(int i=0;i<size;i++)for(int axis=0;axis<3;axis++)close(original[i*8+axis],result[i*8+axis]);count+=size;
            }
            if(mixed==0)throw new AssertionError("Expected real mixed source vertices");System.out.println("PASS actual source bind vertices="+count+" mixed="+mixed);
        }catch(java.io.IOException e){throw new AssertionError(e);}
        System.out.println("PASS bind identity, mixed influence, split UV, root cancellation, source rotation, invalid weights, immutable tracer codec");
    }
}
