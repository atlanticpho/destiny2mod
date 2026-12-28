"""Inspect current owned exotic particle streams with explicit MC emitter inputs."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import sys,json
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(ROOT/'tools/destiny_skill_assets/latest'))]
import numpy as np
from compile_solar_closed_cpu_streams import StrictMachine,Unbound,BIRTH_STAGES
from solar_cpu_opcode_decoder import decode
from reticle_material import evaluate as material_evaluate

class CurrentMachine(StrictMachine):
    def evaluate(self,node):
        op=node['op']
        if op=='channel':
            if node['key'] not in self.channels:raise Unbound('named_channel',key=node['key'])
            return np.full(4,self.channels[node['key']],np.float32)
        if op=='read':
            bank,reg,field=node['address'];shuffle=(0x1b,0x1a,0x11,0xbb,0,0x55,0xaa,0xff)[field]
            lanes=[(shuffle>>s)&3 for s in (6,4,2,0)]
            if any((bank,reg,l) not in self.valid for l in lanes):raise Unbound('bank_lanes',bank=bank,register=reg,lanes=lanes,phase=self.phase)
            return self.banks[bank,reg][lanes].astype(np.float32)
        if op=='lerp':
            a,b,c=[self.evaluate(n) for n in node['args']]
            return a+(b-a)*c
        if op=='gradient8':
            return np.asarray(material_evaluate(dict(op=op,constants=node['constants'],arg=dict(op='constant',value=self.evaluate(node['arg']).tolist())),{}),np.float32)
        return np.asarray(super().evaluate(node),np.float32)

def sample(path,age=0):
    p=decode(_project_path(Path(path)).read_bytes());m=CurrentMachine(p,123,(0,-1,0))
    m.channels={'1F9C48EC':0,'837E0C9C':1,'BBE0B10F':0,'9F03B41A':1}
    m.host_scalars={0:0,1:0}
    # Original scene call supplies descriptor0x28 before stage0. MC selects
    # neutral scene scalar0; it is not a recovered native scene value.
    bank,scalar=p['descriptors'][40]
    if bank!=255:m.supply(bank,scalar//4,(scalar%4,),(0,),'MC neutral initial scene scalar; descriptor0x28')
    bank,scalar=p['descriptors'][0x20]
    if bank!=255:m.supply(bank,scalar//4,(scalar%4,),(1,),'MC visible emitter distance fade; descriptor0x20')
    bank,scalar=p['descriptors'][0x25]
    if bank!=255:m.supply(bank,scalar//4,(scalar%4,scalar%4+1),(0,0),'MC identity emitter birth angles; descriptor0x25')
    bank,scalar=p['descriptors'][0x1d]
    if bank!=255:m.supply(bank,scalar//4,(scalar%4,),(3,),'MC three-metre projectile ribbon arc length; descriptor0x1d')
    for stage in BIRTH_STAGES:m.stage(stage)
    bank,scalar=p['descriptors'][0];m.supply(bank,scalar//4,(scalar%4,),(age,),'MC normalized particle age')
    m.stage(4)
    return p,m

if __name__=='__main__':
    p,m=sample(sys.argv[1],float(sys.argv[2]) if len(sys.argv)>2 else 0)
    print(json.dumps(dict(sha=p['source_sha256'],life=float(m.scalar(10)),inputs=m.adapter_inputs,banks={str(k):np.round(v,6).tolist() for k,v in m.banks.items() if k[0] in (1,5)}),indent=2))
