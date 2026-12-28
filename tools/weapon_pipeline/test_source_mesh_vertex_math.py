"""Execute the current production emit method against original JOML transforms.

The method is extracted verbatim, not reimplemented in the test. API doubles
record emitted vertex fields; no Minecraft/GL context or old export is used.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import hashlib
import json
import subprocess

ROOT = _project_path(Path(__file__)).resolve().parents[2]
OUT = _project_path(ROOT / "build/sword-render-repair-20261009/vertex-math")
JDK = _project_path(Path("C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin"))


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    production = _project_path(ROOT / "src/main/java/com/atlanticpho/destiny2mod/client/bedrock/tacz/BedrockPolyMesh.java")
    source = production.read_text(encoding="utf-8")
    start = source.index("    private void emit(")
    end = source.index("    /** 三角形数量", start)
    method = source[start:end]
    assert "new Vector" not in method
    probe = r'''
import org.joml.*;
class VertexConsumer {
 float[] value=new float[14];
 VertexConsumer addVertex(float x,float y,float z){value[0]=x;value[1]=y;value[2]=z;return this;}
 VertexConsumer setColor(float r,float g,float b,float a){value[3]=r;value[4]=g;value[5]=b;value[6]=a;return this;}
 VertexConsumer setUv(float u,float v){value[7]=u;value[8]=v;return this;}
 VertexConsumer setOverlay(int i){value[9]=i;return this;}
 VertexConsumer setLight(int i){value[10]=i;return this;}
 VertexConsumer setNormal(float x,float y,float z){value[11]=x;value[12]=y;value[13]=z;return this;}
}
public class MeshMathProbe {
 static final int STRIDE=8;
 float[] vertexData=new float[8],deformed;
 float minX=-1,minY=-2,minZ=-3,sizeX=3,sizeY=4,sizeZ=5;
 METHOD
 static int count;static float max;
 static void eq(float a,float b){count++;float delta=java.lang.Math.abs(a-b);max=java.lang.Math.max(max,delta);
  if(delta>java.lang.Math.max(1e-5f,java.lang.Math.ulp(a)*3))throw new AssertionError(a+" != "+b+" delta="+delta);}
 public static void main(String[] args){
  var random=new java.util.Random(3487253372L);var probe=new MeshMathProbe();var consumer=new VertexConsumer();
  for(int sample=0;sample<100000;sample++){
   var matrix=new Matrix4f().translation(random.nextFloat()*20-10,random.nextFloat()*20-10,random.nextFloat()*20-10)
    .rotateXYZ(random.nextFloat()*6,random.nextFloat()*6,random.nextFloat()*6)
    .scale(random.nextFloat()*3+.1f,random.nextFloat()*3+.1f,random.nextFloat()*3+.1f);
   if(sample%3==0)matrix.scale(-1,-1,1);
   var normal=matrix.normal(new Matrix3f());
   for(int i=0;i<8;i++)probe.vertexData[i]=random.nextFloat()*50-25;
   probe.deformed=sample%2==0?probe.vertexData.clone():null;
   if(probe.deformed!=null)probe.deformed[1]+=3;
   float[] geometry=probe.deformed==null?probe.vertexData:probe.deformed;
   var expectedPosition=new Vector4f(geometry[0]/16f,geometry[1]/16f,geometry[2]/16f,1).mul(matrix);
   var expectedNormal=new Vector3f(geometry[5],geometry[6],geometry[7]).mul(normal);
   com.atlanticpho.destiny2mod.Destiny2Mod.DEBUG_MESH_MODE=sample%3;
   com.atlanticpho.destiny2mod.Destiny2Mod.INVERT_MESH_V=sample%2==0;
   probe.emit(0,matrix,normal,consumer,7,2,.4f,.5f,.6f,.7f);var actual=consumer.value;
   eq(expectedPosition.x,actual[0]);eq(expectedPosition.y,actual[1]);eq(expectedPosition.z,actual[2]);
   eq(expectedNormal.x,actual[11]);eq(expectedNormal.y,actual[12]);eq(expectedNormal.z,actual[13]);
   eq(probe.vertexData[3],actual[7]);eq(sample%2==0?1-probe.vertexData[4]:probe.vertexData[4],actual[8]);
   eq(2,actual[9]);eq(7,actual[10]);eq(.7f,actual[6]);
   if(sample%3==0){eq(.4f,actual[3]);eq(.5f,actual[4]);eq(.6f,actual[5]);}
   else if(sample%3==1){eq(probe.vertexData[3],actual[3]);eq(probe.vertexData[4],actual[4]);eq(.5f,actual[5]);}
   else {eq((probe.vertexData[0]-probe.minX)/probe.sizeX,actual[3]);eq((probe.vertexData[1]-probe.minY)/probe.sizeY,actual[4]);eq((probe.vertexData[2]-probe.minZ)/probe.sizeZ,actual[5]);}
  }
  System.out.println("PASS assertions="+count+" affine_poses=100000 max_abs_difference="+max+" per_vertex_vectors=0");
 }
}
'''.replace("METHOD", method)
    (OUT / "MeshMathProbe.java").write_text(probe, encoding="utf-8")
    stub = OUT / "com/atlanticpho/destiny2mod/Destiny2Mod.java"
    stub.parent.mkdir(parents=True, exist_ok=True)
    stub.write_text("package com.atlanticpho.destiny2mod; public class Destiny2Mod {public static int DEBUG_MESH_MODE; public static boolean INVERT_MESH_V;}")
    args = (_project_path(ROOT / "build/weapon-layer-frame-20261009/static-emission/javac.args")).read_text().splitlines()
    cp = json.loads(args[args.index('"-classpath"') + 1])
    joml = next(p for p in cp.split(";") if p.endswith("joml-1.10.5.jar"))
    compiled = subprocess.run([str(JDK / "javac.exe"), "--release", "21", "-encoding", "UTF-8", "-cp", joml,
                               "-d", str(OUT / "classes"), str(OUT / "MeshMathProbe.java"), str(stub)], capture_output=True, text=True)
    (OUT / "javac.log").write_text(compiled.stdout + compiled.stderr)
    assert compiled.returncode == 0, compiled.stderr
    ran = subprocess.run([str(JDK / "java.exe"), "-cp", str(OUT / "classes") + ";" + joml, "MeshMathProbe"], capture_output=True, text=True)
    (OUT / "probe.log").write_text(ran.stdout + ran.stderr)
    assert ran.returncode == 0, ran.stderr
    receipt = {"status": "PASS_PRODUCTION_EMIT_VS_ORIGINAL_JOML", "stdout": ran.stdout.strip(),
               "production_method_sha256": hashlib.sha256(method.encode()).hexdigest(), "source": str(production),
               "real_gpu_or_fps_verified": False}
    (OUT / "receipt.json").write_text(json.dumps(receipt, indent=2))
    print(json.dumps(receipt, indent=2))


if __name__ == "__main__":
    main()
