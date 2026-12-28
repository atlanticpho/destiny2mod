import com.atlanticpho.destiny2mod.client.bedrock.tacz.*;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.*;
import com.google.gson.Gson;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import java.util.*;

/** Compare actual vertex attributes against the previous cube renderer. */
public class WalkerCubeRenderChecks {
 static final class Capture implements VertexConsumer {
  List<float[]> vertices=new ArrayList<>();float[] v;
  public VertexConsumer addVertex(float x,float y,float z){v=new float[14];v[0]=x;v[1]=y;v[2]=z;vertices.add(v);return this;}
  public VertexConsumer setColor(int r,int g,int b,int a){v[3]=r;v[4]=g;v[5]=b;v[6]=a;return this;}
  public VertexConsumer setUv(float u,float w){v[7]=u;v[8]=w;return this;}
  public VertexConsumer setUv1(int u,int w){v[9]=u;return this;}
  public VertexConsumer setUv2(int u,int w){v[10]=u;return this;}
  public VertexConsumer setNormal(float x,float y,float z){v[11]=x;v[12]=y;v[13]=z;return this;}
 }
 public static void main(String[] args){int cases=0;
  var random=new Random(5887);
  for(int mask=0;mask<64;mask++)for(boolean up:new boolean[]{false,true}){
   String[] keys={"north","south","east","west","up","down"};StringJoiner j=new StringJoiner(",","{","}");
   for(int k=0;k<6;k++)if((mask&(1<<k))!=0)j.add("\""+keys[k]+"\":{\"uv\":["+(k*20)+",16],\"uv_size\":[-13,19]}");
   var faces=new Gson().fromJson(j.toString(),FaceUVsItem.class);
   var old=new LegacyWalkerCube(1,2,3,7,11,13,.03f,2048,2048,faces);
   var current=new BedrockCubePerFace(1,2,3,7,11,13,.03f,2048,2048,faces);old.forceUpNormal=up;current.forceUpNormal=up;
   PoseStack pose=new PoseStack();pose.translate(2.7,-9.1,4.3);pose.mulPose(Axis.YP.rotation(random.nextFloat()*5));pose.mulPose(Axis.XP.rotation(random.nextFloat()*5));pose.scale(-1.2f,.7f,2.3f);
   Capture a=new Capture(),b=new Capture();old.compile(pose.last(),a,0x12345678,0x12340032,.7f,.3f,.5f,.8f);current.compile(pose.last(),b,0x12345678,0x12340032,.7f,.3f,.5f,.8f);
   var expected=new ArrayList<float[]>();
   for(int i=0;i<a.vertices.size();i+=4){boolean degenerate=true;for(int k=1;k<4;k++)for(int n=0;n<3;n++)if(a.vertices.get(i+k)[n]!=a.vertices.get(i)[n])degenerate=false;if(!degenerate)expected.addAll(a.vertices.subList(i,i+4));}
   if(b.vertices.size()!=Integer.bitCount(mask)*4||b.vertices.size()!=expected.size())throw new AssertionError("face count "+mask);
   for(int i=0;i<b.vertices.size();i++)for(int k=0;k<14;k++)if(Math.abs(expected.get(i)[k]-b.vertices.get(i)[k])>0.00001)throw new AssertionError("attribute changed "+mask+":"+i+":"+k);
   cases++;
  }
  System.out.println("PASS "+cases+" face-mask/normal cases; transforms, UV, tint, alpha, overlay/light unchanged; missing faces emit zero vertices.");
 }
}
