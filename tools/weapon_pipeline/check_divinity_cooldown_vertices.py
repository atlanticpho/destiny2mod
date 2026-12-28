"""Unmodified 80CFFE7E VS stream output for its actual rigid bone-0 source part.

This verifies the full original material vertex output against its decoded part
contract. It does not assert art-object connection/ordering or MC camera parity.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import ctypes as c,sys
from pathlib import Path
import numpy as np
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path[:0]=[str(_project_path(ROOT/'tools/tests')),str(_project_path(ROOT/'build/native-screen-python'))]
from native_d3d_oracle import Oracle,call,check,P,U,L,Element,Mapped
from check_trace_muzzle_vertices import SOEntry
from source_motion import read,write,sha

class SkinOracle(Oracle):
    def vertices(self,source,records,constants):
        mark=len(self.objects);raw=c.create_string_buffer(source);shader=P()
        check(call(self.device,12,L,P,c.c_size_t,P,c.POINTER(P))(raw,len(source),None,c.byref(shader)));self.objects.append(shader)
        call(self.context,11,None,P,P,U)(shader,None,0)
        fields=[(b'SV_POSITION',0,4),(b'TEXCOORD',3,4),(b'TEXCOORD',4,3),(b'TEXCOORD',0,4),(b'TEXCOORD',1,4),(b'TEXCOORD',2,3)]
        declarations=(SOEntry*len(fields))(*[SOEntry(0,name,index,0,count,0) for name,index,count in fields]);stride=U(88);gs=P()
        check(call(self.device,14,L,P,c.c_size_t,P,U,c.POINTER(U),U,U,P,c.POINTER(P))(raw,len(source),declarations,len(fields),c.byref(stride),1,0xffffffff,None,c.byref(gs)));self.objects.append(gs)
        call(self.context,23,None,P,P,U)(gs,None,0)
        for slot,values in constants.items():
            buffer=self.buffer(np.asarray(values,'f4'),bind=4);call(self.context,7,None,U,U,c.POINTER(P))(slot,1,c.byref(buffer))
        records=np.asarray(records,'f4');count=len(records)
        elements=(Element*4)(*[Element(name,0,2,0,i*16,1,1) for i,name in enumerate((b'POSITION',b'NORMAL',b'TANGENT',b'TEXCOORD'))])
        layout=P();check(call(self.device,11,L,P,U,P,c.c_size_t,c.POINTER(P))(elements,4,raw,len(source),c.byref(layout)));self.objects.append(layout);call(self.context,17,None,P)(layout)
        vertex=self.buffer(records,bind=1);step=U(64);offset=U(0);call(self.context,18,None,U,U,c.POINTER(P),c.POINTER(U),c.POINTER(U))(0,1,c.byref(vertex),c.byref(step),c.byref(offset));call(self.context,24,None,U)(1)
        output=self.buffer(size=count*88,bind=16);call(self.context,37,None,U,c.POINTER(P),c.POINTER(U))(1,c.byref(output),c.byref(offset))
        call(self.context,21,None,U,U,U,U)(1,count,0,0)
        null=P();call(self.context,37,None,U,c.POINTER(P),c.POINTER(U))(1,c.byref(null),c.byref(offset))
        staging=self.buffer(size=count*88,staging=True);call(self.context,47,None,P,P)(staging,output)
        mapped=Mapped();check(call(self.context,14,L,P,U,U,U,c.POINTER(Mapped))(staging,0,1,0,c.byref(mapped)))
        result=np.frombuffer(c.string_at(mapped.data,count*88),'f4').reshape(count,22).copy();call(self.context,15,None,P,U)(staging,0)
        call(self.context,110,None)()
        for obj in self.objects[mark:]:call(obj,2,U)()
        del self.objects[mark:];return result

def main():
    root=_project_path(Path('E:/A1/weapons/workbench/4103414242/runs/latest_20261007_4103414242'));folder=_project_path(root/'source/lens_effects/materials')
    mesh_path=_project_path(root/'source/models/80CFFE88.json');part=next(x for x in read(mesh_path) if x['index']==8)
    if part['material']!='80CFFE7E' or not part['weights'] or any(w['indices']!=[0]*4 or w['values']!=[255,0,0,0] for w in part['weights']):
        raise ValueError('Source transparent part is not the admitted rigid bone-0 contract')
    ids=np.linspace(0,len(part['positions'])-1,32,dtype=int);records=np.zeros((len(ids),4,4),'f4')
    records[:,0,:3]=np.asarray(part['positions'])[ids];records[:,1,:3]=np.asarray(part['normals'])[ids]
    records[:,2]=np.asarray(part['tangents'])[ids];records[:,3,:2]=np.asarray(part['uv'])[ids]
    fixtures=[];oracle=SkinOracle();source=(folder/'80CFFE7E_Vertex.bin').read_bytes()
    try:
        for angle in (0,.37,-1.1):
          for scale in ((1,1,1),(1.7,.6,2.3),(.4,.4,.4)):
            co,si=np.cos(angle),np.sin(angle);matrix=np.eye(4,dtype='f4');matrix[:3,:3]=np.array([[co,-si,0],[si,co,0],[0,0,1]])@np.diag(scale);matrix[:3,3]=[.1,-.3,.4]
            cb1=np.zeros((24,4),'f4');cb1[5,3]=1;cb1[6]=[1,1,0,0];cb1[7]=[0,0,.2,.7];cb1[8:11]=matrix[:3]
            cb12=np.zeros((16,4),'f4');cb12[0:3,:3]=np.eye(3);cb12[14,3]=1;cb12[15,:3]=[.02,.03,-.04];cb12[10,:3]=[.07,-.08,.09]
            output=oracle.vertices(source,records,{1:cb1,12:cb12})
            p=records[:,0,:3]@matrix[:3,:3].T+matrix[:3,3]+cb12[15,:3]
            n=records[:,1,:3];n/=np.linalg.norm(n,axis=1)[:,None];n=n@matrix[:3,:3].T
            t=records[:,2,:3];t/=np.linalg.norm(t,axis=1)[:,None];t=t@matrix[:3,:3].T
            b=np.cross(n,t)*records[:,2,3,None]
            expected=np.concatenate((np.column_stack((p,np.ones(len(p)))),np.tile(records[:,3,:2],(1,2)),p+cb12[10,:3],
                np.column_stack((n,np.clip(.7+np.clip(.2*n[:,2],0,1),0,1))),np.column_stack((t,t[:,2])),b),axis=1)
            error=float(abs(output-expected).max())
            fixtures.append(dict(angle=angle,scale=scale,vertices=len(ids),max_error=error,output=output.tolist(),expected=expected.tolist()))
    finally:oracle.close()
    maximum=max(x['max_error'] for x in fixtures)
    result=dict(status='passed' if maximum<1e-6 else 'failed',scope=__doc__,cases=fixtures,max_error=maximum,
        source_vertex_sha256=sha(source),source_mesh_sha256=sha(mesh_path.read_bytes()),vertices=sum(x['vertices'] for x in fixtures),
        original_skin_program_executed=True,source_part_all_rigid_bone_zero=True,source_object_registration_proved=False,runtime_enabled=False)
    write(_project_path(ROOT/'build/weapon-visual-repair-20261008/divinity-scope-native/80CFFE7E-original-vs-gpu.json'),result);print(result['status'],result['vertices'],maximum)
    if result['status']!='passed':raise SystemExit(1)

if __name__=='__main__':main()
