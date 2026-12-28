"""Compile unchanged production Mapper against independent source-pose fixtures."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import subprocess,argparse
from source_motion import read,write,sha

HARNESS=r'''
import java.nio.file.*;
import com.google.gson.*;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeObjectPoseMapper;
public class NativeHandAxisCheck {
 static JsonObject read(String p)throws Exception{return JsonParser.parseString(Files.readString(Path.of(p))).getAsJsonObject();}
 public static void main(String[] args)throws Exception{
  int poses=0,hands=0;double maxPosition=0,maxAngle=0;
  for(String path:args){var f=read(path);var mapper=NativeObjectPoseMapper.fromJson(f);
   for(var value:f.getAsJsonArray("cases")){var c=value.getAsJsonObject();var source=c.getAsJsonArray("object_poses");double[][] rows=new double[source.size()][8];
    for(int i=0;i<rows.length;i++)for(int k=0;k<8;k++)rows[i][k]=source.get(i).getAsJsonArray().get(k).getAsDouble();
    var actual=mapper.map(rows);
    for(var entry:c.getAsJsonObject("hands").entrySet()){var expected=entry.getValue().getAsJsonObject();var a=actual.get(entry.getKey());
     for(int k=0;k<3;k++)maxPosition=Math.max(maxPosition,Math.abs(a.positionPixels()[k]-expected.getAsJsonArray("position_pixels").get(k).getAsDouble()));
     double d=0,la=0,lb=0;for(int k=0;k<4;k++){double q=expected.getAsJsonArray("rotation_xyzw").get(k).getAsDouble();d+=a.rotationXyzw()[k]*q;la+=a.rotationXyzw()[k]*a.rotationXyzw()[k];lb+=q*q;}
     double angle=Math.toDegrees(2*Math.acos(Math.clamp(Math.abs(d)/Math.sqrt(la*lb),0d,1d)));maxAngle=Math.max(maxAngle,angle);hands++;
    }poses++;
   }
  }
  if(maxPosition>1e-5||maxAngle>1e-4||poses==0)throw new AssertionError("MC hand mapping mismatch "+maxPosition+" "+maxAngle);
  System.out.println(new Gson().toJson(java.util.Map.of("passed",true,"poses",poses,"hands",hands,"max_position_mc38",maxPosition,"max_rotation_degrees",maxAngle)));
 }
}
'''

def check(fixtures,output):
    repo=_project_path(Path(__file__)).resolve().parents[2];output=_project_path(Path(output));output.mkdir(parents=True,exist_ok=True)
    java=_project_path(Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin'))
    source=_project_path(repo/'src/main/java/com/atlanticpho/destiny2mod/client/animation/statemachine/NativeObjectPoseMapper.java')
    cp=(_project_path(repo/'build/animation-system-checks/classpath.txt')).read_text().strip()
    harness=output/'NativeHandAxisCheck.java';harness.write_text(HARNESS,encoding='utf-8')
    subprocess.run([str(java/'javac.exe'),'-encoding','UTF-8','-cp',cp,'-d',str(output),str(source),str(harness)],check=True,capture_output=True,text=True)
    result=subprocess.run([str(java/'java.exe'),'-cp',str(output)+';'+cp,'NativeHandAxisCheck',*[str(p)for p in fixtures]],check=True,capture_output=True,text=True)
    report=__import__('json').loads(result.stdout);report.update(production_mapper_sha256=sha(source.read_bytes()),actual_client_test=False,fixtures=[dict(path=str(p),sha256=sha(_project_path(Path(p)).read_bytes()))for p in fixtures])
    write(output/'result.json',report);print(result.stdout.strip());return report

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('fixtures',nargs='+',type=Path);p.add_argument('--out',required=True,type=Path);a=p.parse_args();check(a.fixtures,a.out)
