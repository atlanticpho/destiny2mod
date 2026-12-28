package com.atlanticpho.destiny2mod.client.sanctuary;
import com.atlanticpho.destiny2mod.client.render.FixedMesh;
import software.bernie.geckolib.loading.object.*;
import software.bernie.geckolib.loading.json.raw.*;
import software.bernie.geckolib.cache.object.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Direction;
import org.joml.Vector3f;
import com.atlanticpho.destiny2mod.Destiny2Mod;
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
public final class NpcMeshFactory implements BakedModelFactory {
 private final BakedModelFactory original;
 NpcMeshFactory(BakedModelFactory old){original=old;}
 @SubscribeEvent public static void register(RegisterClientReloadListenersEvent ev){
  ev.registerReloadListener(new NpcTextures());
  ev.registerReloadListener(new NpcEmissionLayer.Assets());
  String namespace=Destiny2Mod.MODID;
  var current=BakedModelFactory.getForNamespace(namespace);
  if(!(current instanceof NpcMeshFactory)) BakedModelFactory.register(namespace,new NpcMeshFactory(current));
 }
 public GeoCube constructCube(Cube c,ModelProperties p,GeoBone b){return original.constructCube(c,p,b);}
 public GeoBone constructBone(BoneStructure s,ModelProperties m,GeoBone b){return original.constructBone(s,m,b);}
 public BakedGeoModel constructGeoModel(GeometryTree t){
  var baked=original.constructGeoModel(t);
  if(String.valueOf(t.properties().identifier()).startsWith("geometry.npc.")){
   int count=0;
   for(var root:t.topLevelBones().values())count+=attach(root,baked);
   Destiny2Mod.LOGGER.debug("Baked {} NPC quads for {}",count,t.properties().identifier());
  }
  return baked;
 }
 // GeoCube is a final record. Its first real corner carries the mesh for the
 // bone callback. Keep complete topology available to other Gecko layers.
 static final class Surface extends Vector3f {
  final FixedMesh mesh;
  // Keep the immutable definition alive for exactly the model's lifetime.
  private final transient NpcGeometry definition;
  Surface(NpcGeometry definition,FixedMesh mesh,float[] points,int p){
   super(points[3*p],points[3*p+1],points[3*p+2]);
   this.definition=definition;this.mesh=mesh;
  }
 }
 private static float[] vectors(double[] source){
  if(source.length%3!=0)throw new IllegalArgumentException("Invalid NPC vectors");
  var data=new float[source.length];
  for(int i=0;i<data.length;i++){
   data[i]=(float)source[i];
   if(!Float.isFinite(data[i]))throw new IllegalArgumentException("Nonfinite NPC vector");
  }
  return data;
 }
 static GeoCube bake(double[] positions,double[] directions,double[] sourceUV,double[][][] fs){
    var points=vectors(positions);
    var normals=vectors(directions);
    var p=new int[fs.length*4];var n=new int[p.length];var uv=new float[p.length*2];
    for(int i=0;i<p.length;i++){
     var face=fs[i/4];
            var corner=face[face.length==3&&i%4==3?2:i%4];
     p[i]=(int)corner[0];n[i]=(int)corner[1];
     int t=(int)corner[2]*2;
     uv[2*i]=(float)sourceUV[t];uv[2*i+1]=(float)sourceUV[t+1];
    }
    return topology(points,normals,p,n,uv).cube(null);
 }
 static Topology topology(float[] points,float[] normals,int[] p,int[] n,float[] uv){
    boolean smooth=false;
    for(int i=0;i<n.length;i+=4)
     if(n[i]!=n[i+1]||n[i]!=n[i+2]||n[i]!=n[i+3]){smooth=true;break;}
    if(smooth)for(int i=0;i<normals.length;i+=3)
     if(Math.abs(Vector3f.lengthSquared(normals[i],normals[i+1],normals[i+2])-1)>.001f)
      throw new IllegalArgumentException("Non-unit NPC normal");
    var mesh=FixedMesh.indexed(points,normals,p,n,uv,smooth);
    return new Topology(points,normals,p,n,uv,mesh);
 }
 record Topology(float[] points,float[] normals,int[] p,int[] n,float[] uv,FixedMesh mesh){
  GeoCube cube(NpcGeometry definition){
    // Share coordinates across UV seams, but keep each corner's own UV.
    // The renderer consumes only the indexed mesh, never a second face loop.
    var coords=new Vector3f[points.length/3];
    var axes=new Vector3f[normals.length/3];
    var faces=new GeoQuad[p.length/4];
    for(int i=0;i<faces.length;i++){
     var vertices=new GeoVertex[4];
     for(int j=0;j<4;j++){
      int k=i*4+j,index=p[k],a=3*index;
      if(coords[index]==null)coords[index]=k==0?new Surface(definition,mesh,points,index)
        :new Vector3f(points[a],points[a+1],points[a+2]);
      vertices[j]=new GeoVertex(coords[index],uv[2*k],uv[2*k+1]);
     }
     int index=n[4*i],q=3*index;
     if(axes[index]==null)axes[index]=new Vector3f(normals[q],normals[q+1],normals[q+2]);
     var normal=axes[index];
     faces[i]=new GeoQuad(vertices,normal,Direction.getNearest(normal.x,normal.y,normal.z));
    }
    return new GeoCube(faces,Vec3.ZERO,Vec3.ZERO,new Vec3(1,1,1),0,false);
  }
 }
 static int attach(BoneStructure tree,BakedGeoModel model){
  int total=0;var b=tree.self();var m=b.polyMesh();
  if(m!=null){
   var dst=model.getBone(b.name()).orElseThrow();
   var fs=m.polysUnion().union();
   if(fs.length>0){
    dst.getCubes().add(bake(m.positions(),m.normals(),m.uvs(),fs));
    total+=fs.length;
   }
  }
  for(var kid:tree.children().values())total+=attach(kid,model);
  return total;
 }
}
