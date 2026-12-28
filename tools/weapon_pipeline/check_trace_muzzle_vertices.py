"""Unmodified original vertex DXBC captured with D3D11 stream output.

The exported fixtures are consumed by the actual production Java geometry
helper; identity and rotated/scaled source-to-world matrices are covered.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import ctypes as c,sys,re
from pathlib import Path
import numpy as np
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path[:0]=[str(_project_path(ROOT/'tools/tests')),str(_project_path(ROOT/'build/native-screen-python'))]
from native_d3d_oracle import Oracle,call,check,P,U,L,Element,Mapped
from source_motion import read,write,sha
from particle_curves import decode,Machine

class SOEntry(c.Structure):
    _fields_=[('stream',U),('semantic',c.c_char_p),('index',U),('start',c.c_ubyte),('count',c.c_ubyte),('slot',c.c_ubyte)]

class VertexOracle(Oracle):
    def vertices(self,source,records,constants):
        mark=len(self.objects);raw=c.create_string_buffer(source);shader=P()
        check(call(self.device,12,L,P,c.c_size_t,P,c.POINTER(P))(raw,len(source),None,c.byref(shader)));self.objects.append(shader)
        call(self.context,11,None,P,P,U)(shader,None,0)
        decl=SOEntry(0,b'SV_POSITION',0,0,4,0);stride=U(16);gs=P()
        check(call(self.device,14,L,P,c.c_size_t,P,U,c.POINTER(U),U,U,P,c.POINTER(P))(raw,len(source),c.byref(decl),1,c.byref(stride),1,0xffffffff,None,c.byref(gs)));self.objects.append(gs)
        call(self.context,23,None,P,P,U)(gs,None,0)
        for slot,values in constants.items():
            buffer=self.buffer(np.array(values,'f4'),bind=4);call(self.context,7,None,U,U,c.POINTER(P))(slot,1,c.byref(buffer))
        records=np.asarray(records,'f4');count=len(records);elements=(Element*count)(*[Element(b'TEXCOORD',i,2,0,i*16,1,1) for i in range(count)])
        layout=P();check(call(self.device,11,L,P,U,P,c.c_size_t,c.POINTER(P))(elements,count,raw,len(source),c.byref(layout)));self.objects.append(layout);call(self.context,17,None,P)(layout)
        vertex=self.buffer(records,bind=1);step=U(count*16);offset=U(0);call(self.context,18,None,U,U,c.POINTER(P),c.POINTER(U),c.POINTER(U))(0,1,c.byref(vertex),c.byref(step),c.byref(offset));call(self.context,24,None,U)(1)
        output=self.buffer(size=64,bind=16);call(self.context,37,None,U,c.POINTER(P),c.POINTER(U))(1,c.byref(output),c.byref(offset))
        call(self.context,21,None,U,U,U,U)(4,1,0,0)
        null=P();call(self.context,37,None,U,c.POINTER(P),c.POINTER(U))(1,c.byref(null),c.byref(offset))
        staging=self.buffer(size=64,staging=True);call(self.context,47,None,P,P)(staging,output)
        mapped=Mapped();check(call(self.context,14,L,P,U,U,U,c.POINTER(Mapped))(staging,0,1,0,c.byref(mapped)))
        result=np.frombuffer(c.string_at(mapped.data,64),'f4').reshape(4,4).copy();call(self.context,15,None,P,U)(staging,0)
        call(self.context,110,None)()
        for obj in self.objects[mark:]:call(obj,2,U)()
        del self.objects[mark:]
        return result

def main():
    ident='1363238943';run=_project_path(Path(f'E:/A1/weapons/workbench/{ident}/runs/latest_20261007_{ident}'));profile=read(run/f'converted/first_person/native/weapon_{ident}_muzzle_flash.json');mats={m['material']:m for m in read(run/'source/fire_effects/materials/materials.json')};fixtures=[];oracle=VertexOracle()
    try:
        for layer in profile['layers']:
            mode=layer['trace_flash_mode']
            if mode not in (2,7,8):continue
            p=decode((run/f'source/fire_effects/raw/{layer["program"]}.bin').read_bytes());vs=run/f'source/fire_effects/materials/{layer["material"]}_Vertex.bin';text=vs.with_suffix('.hlsl').read_text();signature=text.split('out float4 o0',1)[0];extent=max(map(int,re.findall(r'float4 v\d+ : TEXCOORD(\d+)',signature)))+1
            for ageIndex in (0,10,32,55):
                m=Machine(p,{'D9C46BC4':.5,'59E4FF8D':1},789,{0:0,1:0})
                for bank,n in [(5,16),(2,16),(1,16)]:
                    for i in range(n):m.banks[bank,i]=np.zeros(4)
                m.banks[2,2][:3]=[1,0,0];visibility=1 if mode==7 and layer['view']=='first' else 0;m.banks[5,visibility][1]=1
                for stage in (7,0,1,6,2,3):m.stage(stage)
                if mode==2:
                    bank,index=p['descriptors'][35];m.banks[bank,index//4][index%4]=0;m.banks[1,1][:3]=0
                for age in np.linspace(0,.999,64)[:ageIndex+1]:
                    bank,index=p['descriptors'][0];m.banks[bank,index//4][index%4]=age;m.stage(4);m.stage(5)
                records=np.array([m.banks[1,i] for i in range(extent)],'f4');sample=layer['aim_steps'][5][2]['samples'][ageIndex]
                for kind in (0,1):
                    angle=.37;co,si=np.cos(angle),np.sin(angle);matrix=np.eye(4,dtype='f4')
                    if kind:matrix[:3,:3]=np.array([[co,-si,0],[si,co,0],[0,0,1]],'f4')@np.diag([1.7,.6,2.3]);matrix[:3,3]=[.1,-.3,.4]
                    origin=matrix[:3,:3]@records[1,:3]+matrix[:3,3];axis=matrix[:3,:3]@records[0,:3];axis/=np.linalg.norm(axis)
                    for cameraDelta in ([1.2,.8,2],[-2,.1,.7],[.7,-1.8,-.4]):
                        camera=origin+cameraDelta;cb=np.array(mats[layer['material']]['stages']['Vertex']['cbuffer'],'f4');cb[9 if visibility==0 else 10,1]=1;cb[114 if mode==2 else 116 if mode==8 else 108,0]=1
                        cb12=np.zeros((8,4),'f4');cb12[:4]=np.eye(4);cb12[7,:3]=camera
                        native=oracle.vertices(vs.read_bytes(),records,{0:cb,1:matrix.T,12:cb12})
                        if not np.isfinite(native).all() or not np.all(native[:,3]==1):raise AssertionError(('Original VS rejected geometry',layer['node'],ageIndex,native))
                        fixtures.append(dict(node=layer['node'],mode=mode,age=ageIndex,transform=kind,source_vertex_sha256=sha(vs.read_bytes()),sample=sample,origin=origin.tolist(),axis=axis.tolist(),camera=camera.tolist(),expected=native[[0,1,3,2],:3].tolist()))
    finally:oracle.close()
    out=_project_path(ROOT/'build/weapon-visual-repair-20261008/beam/trace-muzzle-original-vertex-fixtures.json');write(out,dict(scope=__doc__,cases=fixtures));print('ORIGINAL_TRACE_VERTEX_FIXTURES',len(fixtures),out)

if __name__=='__main__':main()
