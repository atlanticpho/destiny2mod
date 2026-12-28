"""Current object-VM comparison, source-owner audit and explicit admission guards.

The TFX opcode table is deliberately unchanged. No runtime producer is supplied.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,importlib.util,json,sys
from pathlib import Path
import struct

ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(ROOT/'build/weapon-tools/python'))]
import numpy as np
from divinity_current_native_index import CurrentNativeIndex,BASE
from check_bow_current_object_vm import ObjectOracle,TABLE
from check_bow_arrow_lifecycle_gpu import f32

def sha(p):return hashlib.sha256(_project_path(Path(p)).read_bytes()).hexdigest()
def module(name,path):
 spec=importlib.util.spec_from_file_location(name,path);m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m);return m
def walk(n):
 yield n
 for x in n.get('args',[]):yield from walk(x)
 if 'arg'in n:yield from walk(n['arg'])
def main():
 p=argparse.ArgumentParser();p.add_argument('--implementation-root',type=Path,default=ROOT);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
 before=_project_path(ROOT/'build/weapon-six-items-20261013/material14/object-compare-before/source_object_channels.py')
 assert sha(before)=='c57cee27bdaecae4fd426fef69808a63e10a7b9bf8c2907189f1d745f2c40187'
 baseline=module('object_comparison_negative_baseline',before)
 evaluator=module('reticle_material',a.implementation_root/'tools/weapon_pipeline/reticle_material.py');sys.modules['reticle_material']=evaluator
 impl=module('object_comparison_candidate',a.implementation_root/'tools/weapon_pipeline/source_object_channels.py')
 n=CurrentNativeIndex(path=_project_path(ROOT/'build/weapon-repair-20261011/divinity-preparation/bootstrap/synthetic-image.bin'),expected_sha='215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064');oracle=ObjectOracle(n)
 assert struct.unpack_from('<I',n.image,TABLE+10*4)[0]==0x443BEA
 assert n.image[0x443C00:0x443C09].hex()=='440fc23b01440f55f8'
 def exact(ast,inputs):
  node=dict(ast)
  if 'arg'in node:node['arg']=dict(op='constant',value=exact(node['arg'],inputs).tolist())
  if 'args'in node:node['args']=[dict(op='constant',value=exact(v,inputs).tolist())for v in node['args']]
  if node['op']=='not_less_than':return np.array(evaluator.evaluate(node,inputs),'f4')
  return f32(node,inputs)
 code=bytes.fromhex('4a004a010a4c00');ast=impl.decode(code,[],['previous','top']);cases=[];fixtures=[];wrong_tfx=0;wrong_stack=0
 assert ast['op']=='not_less_than' and [v['key']for v in ast['args']]==['top','previous']
 threshold=np.float32(.01);values=np.array([-np.finfo('f4').max,-1,-0.,0.,np.nextafter(np.float32(0),np.float32(1)),np.nextafter(threshold,np.float32(-np.inf)),threshold,np.nextafter(threshold,np.float32(np.inf)),.5,1,np.finfo('f4').max],'f4')
 vectors=[(np.full(4,x,'f4'),np.full(4,y,'f4'))for x in values for y in values]
 rng=np.random.default_rng(24504810);vectors += [(x,y)for x,y in rng.uniform(-5,5,(128,2,4)).astype('f4')]
 vectors += [(x,x.copy())for x in rng.uniform(-5,5,(32,4)).astype('f4')]
 for previous,top in vectors:
  inputs={'previous':previous,'top':top};native=oracle.program(code,[],[previous,top]);actual=exact(ast,inputs)
  np.testing.assert_array_equal(actual.view('u4'),native.view('u4'))
  wrong_tfx+=int(not np.array_equal((previous<top).astype('f4'),native));wrong_stack+=int(not np.array_equal((previous>=top).astype('f4'),native))
  fixture=dict(expression=ast,inputs={k:v.tolist()for k,v in inputs.items()},expected_bits=native.view('u4').tolist());fixtures.append(fixture);cases.append(dict(input_bits=[previous.view('u4').tolist(),top.view('u4').tolist()],native_bits=native.view('u4').tolist()))
 assert wrong_tfx>0 and wrong_stack>0
 source=_project_path(ROOT/'build/weapon-six-items-20261013/material14/current-source');profile_map=json.loads((source/'active-profile-graphs.json').read_text())['graphs'];owners=[];source_cases=0
 installed_operators=set()
 for owner,profiles in profile_map.items():
  raw=source/'active-graphs/raw'/(owner+'.bin');data=raw.read_bytes();sidecar=json.loads(raw.with_suffix('.json').read_text(encoding='utf-8-sig'));assert sha(raw)==sidecar['sha256'].lower()
  old=baseline.component(data,owner);new=impl.component(data,owner);changed=[]
  for key,c in new['channels'].items():
   if c['status']!='decoded' or not any(x['op']=='not_less_than'for x in walk(c['expression'])):continue
   assert old['channels'][key]['status']=='unsupported' and old['channels'][key]['reason']=='Unsupported object opcode 0xa'
   used=set(c['inputs']);missing=sorted(k for k in used if new['channels'][k]['status']=='engine_leaf' and k not in impl.RUNTIME_BINDINGS|impl.RENDER_BINDINGS)
   changed.append(dict(channel=key,index=c['index'],bytecode=c['bytecode'],inputs=c['inputs'],direct_unknown_leaves=missing,production_admitted=False))
   for value in [-1,0,.009,.01,.011,.5,1,10]:
    inputs={k:np.full(4,value,'f4')for k in c['inputs']};native=oracle.program(bytes.fromhex(c['bytecode']),c['constants'],list(inputs.values()));actual=exact(c['expression'],inputs)
    np.testing.assert_array_equal(actual.view('u4'),native.view('u4'),err_msg=owner+'/'+key)
    fixtures.append(dict(expression=c['expression'],inputs={k:v.tolist()for k,v in inputs.items()},expected_bits=native.view('u4').tolist()));source_cases+=1
  installed=[]
  for profile in profiles:
   path=_project_path(ROOT/'src/main/resources/assets/destiny2_gunpack/native'/(profile+'.json'));doc=json.loads(path.read_text());assert doc['object_graph']['sha256']==sha(raw)
   for channel in doc['object_graph']['channels']:
    if 'expression'in channel:installed_operators.update(v['op']for v in walk(channel['expression']))
   installed.append(dict(path=str(path),sha256=sha(path),installed_channels=[v['hash']for v in doc['object_graph']['channels']]))
  owners.append(dict(component=owner,current_raw=str(raw),current_sha256=sha(raw),newly_decodable_channels=changed,profiles=installed))
 assert 'not_less_than'not in installed_operators
 # Unknown C33 remains rejected even though its threshold math now decodes.
 bequest=impl.component((source/'active-graphs/raw/80CED329.bin').read_bytes(),'80CED329')
 try:impl.lower(bequest,'90DE3A24',{})
 except ValueError as e:assert str(e)=='Unbound engine leaf C33EAB31';unbound=str(e)
 else:raise AssertionError('Decoded comparison silently supplied a missing producer')
 for bad in ['0a4c00','4a000a4c00','4a004a010a4c01']:
  try:impl.decode(bytes.fromhex(bad),[],['previous','top'])
  except ValueError:pass
  else:raise AssertionError('Malformed comparison accepted '+bad)
 a.out.mkdir(parents=True,exist_ok=True)
 report=dict(status='PASS_CURRENT_OBJECT_COMPARISON',image_sha256=n.sha256,vm='443750',handler='443BEA',native_instructions_unmodified=True,stubs=['1AAE150 security cookie only'],controlled_comparison_cases=len(cases),actual_source_channel_cases=source_cases,wrong_tfx_semantics_rejected_cases=wrong_tfx,wrong_stack_order_rejected_cases=wrong_stack,malformed_negative_cases=3,unknown_provider_negative=unbound,all_four_f32_bits_equal=True,installed_graphs_changed=False,original_live_provider_recovered=False,shader_or_pixel_visual_claim=False,owners=owners,cases=cases,implementation=[dict(path=str(a.implementation_root/r),sha256=sha(a.implementation_root/r))for r in ['tools/weapon_pipeline/source_object_channels.py','tools/weapon_pipeline/reticle_material.py']],tool_sha256=sha(__file__))
 report['negative_baseline']=dict(path=str(before),sha256=sha(before),role='Unsupported-opcode regression negative; current unmodified native instructions are the correctness oracle')
 (a.out/'receipt.json').write_text(json.dumps(report,indent=2));(a.out/'production-fixtures.json').write_text(json.dumps(dict(cases=fixtures),indent=2))
 print(json.dumps({k:v for k,v in report.items()if k not in ('owners','cases','implementation')},indent=2))
if __name__=='__main__':main()
