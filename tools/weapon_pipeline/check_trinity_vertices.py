"""Execute unmodified 91B VS with original G/B colours, then production Java.

Source rigid-bone transforms, per-vertex G/B selection, live original equipped
and ADS expressions, unknown-D9ED neutral policy, model scale and isolation are
checked. Synthetic D9ED cases test algebra only; they do not bind its producer.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import copy
import ctypes as c
import os
from pathlib import Path
import shutil
import struct
import subprocess
import sys
import numpy as np
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path[:0]=[str(_project_path(ROOT/'tools/tests')),str(_project_path(ROOT/'build/native-screen-python'))]
from native_d3d_oracle import Oracle,call,check,P,U,L,Element,Mapped
from check_trace_muzzle_vertices import SOEntry
from source_motion import read,write,sha
from reticle_material import evaluate
from source_trinity_vertices import displacement,profile_sha,gpu_acceptance


class BowVertexOracle(Oracle):
    def view_format(self,data,format,count):
        buffer=self.buffer(np.ascontiguousarray(data),bind=8)
        desc=(U*6)(format,1,0,count,0,0);view=P()
        check(call(self.device,7,L,P,P,c.POINTER(P))(buffer,desc,c.byref(view)));self.objects.append(view)
        return view

    def vertices(self,source,records,colours,constants):
        mark=len(self.objects);raw=c.create_string_buffer(source);shader=P()
        check(call(self.device,12,L,P,c.c_size_t,P,c.POINTER(P))(raw,len(source),None,c.byref(shader)));self.objects.append(shader)
        call(self.context,11,None,P,P,U)(shader,None,0)
        entry=SOEntry(0,b'SV_POSITION',0,0,4,0);stride=U(16);gs=P()
        check(call(self.device,14,L,P,c.c_size_t,P,U,c.POINTER(U),U,U,P,c.POINTER(P))(raw,len(source),c.byref(entry),1,c.byref(stride),1,0xffffffff,None,c.byref(gs)));self.objects.append(gs)
        call(self.context,23,None,P,P,U)(gs,None,0)
        for slot,values in constants.items():
            buffer=self.buffer(np.asarray(values,'f4'),bind=4);call(self.context,7,None,U,U,c.POINTER(P))(slot,1,c.byref(buffer))
        srv0=self.view_format(np.rint(np.asarray(colours)*255).astype('u1'),28,len(colours))
        # Original VS auxiliary half2 scale is exactly (1,1), as established
        # by this part's native UV1 proof; all admitted rigid records use slot0.
        srv1=self.view_format(np.asarray([[0,0x3c,0,0x3c]],'u4'),3,1)
        views=(P*2)(srv0,srv1);call(self.context,25,None,U,U,c.POINTER(P))(0,2,views)
        elements=(Element*4)(*[Element(name,0,2,0,i*16,0,0) for i,name in enumerate((b'POSITION',b'NORMAL',b'TANGENT',b'TEXCOORD'))])
        layout=P();check(call(self.device,11,L,P,U,P,c.c_size_t,c.POINTER(P))(elements,4,raw,len(source),c.byref(layout)));self.objects.append(layout);call(self.context,17,None,P)(layout)
        records=np.ascontiguousarray(records,'f4');count=len(records)
        vb=self.buffer(records,bind=1);step=U(64);offset=U(0)
        call(self.context,18,None,U,U,c.POINTER(P),c.POINTER(U),c.POINTER(U))(0,1,c.byref(vb),c.byref(step),c.byref(offset));call(self.context,24,None,U)(1)
        output=self.buffer(size=count*16,bind=16);call(self.context,37,None,U,c.POINTER(P),c.POINTER(U))(1,c.byref(output),c.byref(offset))
        call(self.context,21,None,U,U,U,U)(count,1,0,0)
        null=P();call(self.context,37,None,U,c.POINTER(P),c.POINTER(U))(1,c.byref(null),c.byref(offset))
        staging=self.buffer(size=count*16,staging=True);call(self.context,47,None,P,P)(staging,output)
        mapped=Mapped();check(call(self.context,14,L,P,U,U,U,c.POINTER(Mapped))(staging,0,1,0,c.byref(mapped)))
        result=np.frombuffer(c.string_at(mapped.data,count*16),'f4').reshape(count,4).copy();call(self.context,15,None,P,U)(staging,0)
        call(self.context,110,None)()
        for obj in self.objects[mark:]:call(obj,2,U)()
        del self.objects[mark:];return result


def java_fixture(profile,cases,out):
    """Compile the actual geometry class and verbatim production Expression."""
    out=_project_path(Path(out));src=out/'java';src.mkdir(parents=True,exist_ok=True)
    package='com/atlanticpho/destiny2mod/client/render';folder=src/package;folder.mkdir(parents=True,exist_ok=True)
    production=_project_path(ROOT/'src/main/java'/package/'NativeVertexDeformation.java')
    (folder/production.name).write_bytes(production.read_bytes())
    object_path=_project_path(ROOT/'src/main/java'/package/'NativeObjectChannels.java');original=object_path.read_text()
    expression=original.split('    public static final class Expression {',1)[1].split('    public static final class Interpolation',1)[0]
    support='''package com.atlanticpho.destiny2mod.client.render; import java.util.*;
public final class NativeObjectChannels { public static final class Expression {'''+expression+'''
private static void vector(float[] v){if(v==null||v.length!=4)throw new IllegalArgumentException("Object vector");for(float f:v)if(!Float.isFinite(f))throw new IllegalArgumentException("Object nonfinite");}}
'''
    (folder/'NativeObjectChannels.java').write_text(support,encoding='utf8')
    fixtures=dict(profile=profile,cases=cases);write(out/'java-fixture.json',fixtures)
    (src/'BowVertexProbe.java').write_text('''import com.google.gson.*;import java.nio.file.*;import java.util.*;
import com.atlanticpho.destiny2mod.client.render.NativeVertexDeformation;
public class BowVertexProbe{
public static void main(String[] args)throws Exception{
JsonObject fixture=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();Gson gson=new Gson();
NativeVertexDeformation p=gson.fromJson(fixture.get("profile"),NativeVertexDeformation.class);
p.validate(Set.of("79FD498A","1C433B39"),p.meshes.keySet());float maximum=0;int samples=0;
for(JsonElement element:fixture.getAsJsonArray("cases")){
 JsonObject sample=element.getAsJsonObject();Map<String,float[]> inputs=new HashMap<>();
 for(var e:sample.getAsJsonObject("inputs").entrySet())inputs.put(e.getKey(),gson.fromJson(e.getValue(),float[].class));
 for(var e:p.meshes.entrySet()){
  float[] vertices=new float[e.getValue().positions.length*8];for(int i=0;i<e.getValue().positions.length;i++)for(int k=0;k<3;k++)vertices[i*8+k]=e.getValue().positions[i][k];
  float[] before=vertices.clone();float[] result=p.apply(e.getKey(),vertices,inputs);
  float[][] expected=gson.fromJson(sample.getAsJsonObject("meshes").get(e.getKey()),float[][].class);
  for(int i=0;i<expected.length;i++)for(int k=0;k<3;k++)maximum=Math.max(maximum,Math.abs(result[i*8+k]-expected[i][k]));
  if(!Arrays.equals(vertices,before))throw new AssertionError("Shared mesh was mutated");
  Map<String,float[]> zero=new HashMap<>(inputs);zero.put("1C433B39",new float[4]);
  if(p.apply(e.getKey(),vertices,zero)!=vertices)throw new AssertionError("Second instance retained other equipped state");
  float[] again=p.apply(e.getKey(),vertices,inputs);if(!Arrays.equals(again,result))throw new AssertionError("Instance evaluation changed");samples+=expected.length;
 }
}
if(maximum>0.00001f)throw new AssertionError("Native VS / Java model error "+maximum);
System.out.println("{\\"status\\":\\"passed\\",\\"samples\\":"+samples+",\\"maximum_model_error\\":"+maximum+"}");
}}
''',encoding='utf8')
    gson=next(_project_path(Path('C:/Users/Administrator/.gradle/caches/modules-2/files-2.1/com.google.code.gson/gson')).rglob('gson-*.jar'))
    javac=shutil.which('javac');java=shutil.which('java');classes=out/'classes';classes.mkdir(exist_ok=True)
    compiled=subprocess.run([javac,'-cp',str(gson),'-d',str(classes),*[str(p) for p in src.rglob('*.java')]],capture_output=True,text=True)
    if compiled.returncode:raise RuntimeError(compiled.stderr)
    ran=subprocess.run([java,'-cp',str(classes)+os.pathsep+str(gson),'BowVertexProbe',str(out/'java-fixture.json')],capture_output=True,text=True)
    if ran.returncode:raise RuntimeError(ran.stderr)
    import json
    result=json.loads(ran.stdout);result.update(actual_production_vertex_class_sha256=sha(production.read_bytes()),
        verbatim_production_expression_sha256=sha(expression.encode()),shared_mesh_mutation=False,per_instance_isolation=True)
    return result


def run(root,staged,out):
    root=_project_path(Path(root));staged=_project_path(Path(staged));out=_project_path(Path(out));out.mkdir(parents=True,exist_ok=True)
    p=read(staged/'profile.json');layer=next(l for l in p['layers'] if l.get('gear_variant')==55);deform=layer['vertex_deformation']
    runtime=read(staged/'source_lens_runtime.json');proof=next(q['source_vs_deformation']['runtime_proof'] for q in runtime['proof'] if q['material']==layer['material'])
    part=next(r for r in read(_project_path(root/'source/models'/f"{proof['entity']}.json")) if r['index']==proof['part'])
    ids=np.asarray(part['vertex_indices'],int);count=int(ids.max()+1);records=np.zeros((count,4,4),'f4');colours=np.zeros((count,4),'f4')
    records[:,1,0]=-1;records[:,2,1]=1;records[:,2,3]=-1
    records[ids,0,:3]=part['positions'];records[ids,1,:3]=part['normals'];records[ids,2]=part['tangents'];records[ids,3,:2]=part['uv'];colours[ids]=part['colours']
    geo=read(next((_project_path(root/'converted/first_person/geo_models/gun')).glob('*_geo.json')))['minecraft:geometry'][0]
    bones={b['name']:b for b in geo['bones']};source=(_project_path(root/f"source/lens_effects/materials/{layer['material']}_Vertex.bin")).read_bytes()
    oracle=BowVertexOracle();cases=[];fixtures=[]
    try:
      for equipped in (0,.25,.5,.88333,.94,.97,1):
       for aim in (0,.25,.5,.75,1):
        for unknown in (0,.5,1):
         inputs={'1C433B39':[equipped]*4,'79FD498A':[aim]*4,'D9ED22AC':[unknown]*4}
         cb=np.asarray(deform['constants'],'f4').copy()
         for key,expression in deform['expressions'].items():cb[int(key)]=evaluate(expression,inputs)
         native_inputs=dict(inputs,D9C46BC4=[aim]*4);original_cb=np.asarray(deform['constants'],'f4').copy()
         for key,output in proof['vertex_tfx']['outputs'].items():original_cb[int(key)]=evaluate(output['expression'],native_inputs)
         if not np.array_equal(cb,original_cb):raise AssertionError('Original/runtime G/B TFX constants differ')
         delta=np.asarray([displacement(v,cb) for v in part['colours']],'f4')
         for angle,scale in ((0,(1,1,1)),(.37,(1.7,.6,2.3)),(-1.1,(.4,.4,.4))):
          co,si=np.cos(angle),np.sin(angle);matrix=np.eye(4,dtype='f4');matrix[:3,:3]=np.asarray([[co,-si,0],[si,co,0],[0,0,1]])@np.diag(scale);matrix[:3,3]=[.1,-.3,.4]
          cb1=np.zeros((24,4),'f4');cb1[4,3]=np.uint32(count-1).view(np.float32);cb1[5,3]=1;cb1[6]=[1,1,0,0];cb1[8:11]=matrix[:3]
          cb12=np.zeros((16,4),'f4');cb12[0:3,:3]=np.eye(3);cb12[14,3]=1;cb12[15,:3]=[.02,.03,-.04]
          native=oracle.vertices(source,records,colours,{0:original_cb,1:cb1,12:cb12})[ids,:3]
          expected=(np.asarray(part['positions'],'f4')+delta)@matrix[:3,:3].T+matrix[:3,3]+cb12[15,:3]
          error=float(abs(expected-native).max())
          if not np.isfinite(native).all() or error>1e-6:raise AssertionError(('Original G/B VS',equipped,aim,unknown,angle,error))
          case=dict(equipped=equipped,aim=aim,synthetic_unknown=unknown,angle=angle,scale=scale,vertices=len(ids),maximum_native_error=error)
          cases.append(case)
          # Reconstruct the source point from original world output, then use
          # the exact model basis/pivot for the actual production Java helper.
          unskinned=(native-matrix[:3,3]-cb12[15,:3])@np.linalg.inv(matrix[:3,:3]).T
          meshes={};units=deform['units_per_metre']
          for bone,mesh in deform['meshes'].items():
           pivot=np.asarray(bones[bone].get('pivot',[0,0,0]));original_model=np.asarray(mesh['positions'])*[1,-1,1]+pivot
           source_points=np.column_stack((-original_model[:,2],original_model[:,0],original_model[:,1]))/units
           matches=[int(np.argmin(np.max(abs(np.asarray(part['positions'])-v),axis=1))) for v in source_points]
           converted=np.column_stack((unskinned[:,1],unskinned[:,2],-unskinned[:,0]))*units
           meshes[bone]=((converted[matches]-pivot)*[1,-1,1]).tolist()
          fixtures.append(dict(inputs=inputs,meshes=meshes))
    finally:oracle.close()
    java=java_fixture(deform,fixtures,out)
    result=dict(status='passed',source_vertex_sha256=sha(source),source_mesh_sha256=sha((_project_path(root/f"source/models/{proof['entity']}.json")).read_bytes()),
        unmodified_original_vertex_program_executed=True,original_r8g8b8a8_unorm_colour_buffer=True,
        cases=cases,original_vs_vertices=sum(v['vertices'] for v in cases),maximum_native_error=max(v['maximum_native_error'] for v in cases),
        actual_java=java,staged_profile_sha256=sha((staged/'profile.json').read_bytes()),
        vertex_profile_sha256=profile_sha(deform),
        unknown_D9ED_producer_recovered=False,synthetic_unknown_tests_are_arithmetic_only=True,scope=__doc__)
    report_path=out/'original-vs-java.json';write(report_path,result)
    accepted=gpu_acceptance(root,deform,proof,report_path)
    if not accepted['original_dynamic_vertex_execution_verified']:raise AssertionError(accepted)
    negative=[]
    changed=copy.deepcopy(deform);changed['constants'][3][0]+=.001
    negative.append(dict(name='changed runtime vertex payload',receipt=gpu_acceptance(root,changed,proof,report_path)))
    for name,alter in (('incomplete native sweep',lambda r:r['cases'].pop()),
                       ('changed production Java',lambda r:r['actual_java'].__setitem__('actual_production_vertex_class_sha256','0'*64)),
                       ('changed production Expression',lambda r:r['actual_java'].__setitem__('verbatim_production_expression_sha256','0'*64)),
                       ('changed original VS',lambda r:r.__setitem__('source_vertex_sha256','0'*64))):
        bad=copy.deepcopy(result);alter(bad);path=out/(name.replace(' ','-')+'.json');write(path,bad)
        negative.append(dict(name=name,receipt=gpu_acceptance(root,deform,proof,path)))
    if any(n['receipt']['original_dynamic_vertex_execution_verified'] or not n['receipt'].get('validation_errors') for n in negative):
        raise AssertionError('Changed vertex proof was admitted')
    result['negative_receipt_fixtures']=negative;write(report_path,result)
    print(result['status'],len(cases),result['original_vs_vertices'],java)
    return result


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root');p.add_argument('--staged',required=True);p.add_argument('--output',required=True)
    a=p.parse_args();run(a.root,a.staged,a.output)
