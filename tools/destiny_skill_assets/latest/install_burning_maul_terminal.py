"""Install/check the original Maul C30557 terminal G15 particles.

Frozen source1 remains immutable. Source2 adds an explicit runtime selection;
it does not rewrite the original 49-Work timeline or any visual payload.
The declared private extraction directory is an input, not a live family pin.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse,hashlib,json,re,struct,sys
ROOT=_project_path(Path(__file__)).resolve().parents[3]
SOURCE=_project_path(Path('E:/A2/solar_burning_maul_20261018_run1/melee_damage_followup'))
ASSETS=_project_path(ROOT/'src/main/resources/assets/destiny2mod')
PREFIX='native_skills/burning_maul_terminal/'
BASE=SOURCE/'terminal_runtime_assets/assets/destiny2mod'/PREFIX/'source_run1'
ORIGINAL='dc0a7cae4001f0f0b9286d4d0016825c1402030076cc8e864114a58373cbb541'

def sha(data):return hashlib.sha256(data).hexdigest()
def enc(value):return(json.dumps(value,ensure_ascii=False,indent=2,allow_nan=False)+'\n').encode()
def build():
 raw=(_project_path(BASE/'catalog.json')).read_bytes();assert sha(raw)==ORIGINAL
 catalog=json.loads(raw);pending={}
 def put(path,data):pending[_project_path(Path(path))]=data
 def payload(ref):
  relative=ref['resource'].split(':',1)[1]
  source=(_project_path(BASE/relative.split('/source_run1/',1)[1]))if relative.startswith(PREFIX+'source_run1/')else ASSETS/relative
  data=source.read_bytes();assert len(data)==ref['bytes']and sha(data)==ref['sha256'],source
  return data
 for path in BASE.rglob('*'):
  if path.is_file():put(_project_path(ASSETS/PREFIX/'source_run1'/path.relative_to(BASE)),path.read_bytes())
 # Source1 provenance is frozen; do not require an unrelated current live pin
 # to remain at its generation-time SHA. Read the exact referenced catalog.
 for cls,location in catalog['dependency_catalogs'].items():
  data=(ASSETS/location.split(':',1)[1]).read_bytes()
  pin=(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render'/(cls+'.java')).read_text()
  digest=re.search(r'SHA256\s*=\s*"([0-9a-f]{64})"',pin)[1]
  assert sha(data)==digest,(cls,location)
  catalog['dependencies'][cls]=digest
 contract=json.loads(payload(catalog['parameters']['burning_maul_terminal_contract']))
 for field in ('source_actor','source_sequence'):
  pin=contract[field];data=_project_path(Path(pin['path'])).read_bytes()
  assert len(data)==pin['bytes']and sha(data)==pin['sha256']
 sequence=_project_path(Path(contract['source_sequence']['path'])).read_bytes()
 sys.path[:0]=[str(_project_path(ROOT/p))for p in ('tools/destiny_skill_assets/latest','tools/weapon_pipeline','build/weapon-tools/python')]
 import prepare_solar_grenade_field_owner as original
 nodes=original.sequence_nodes(sequence)
 assert sum(row['group']=='work'for row in nodes)==49
 at=37816;assert sequence[at+28]==4 and struct.unpack_from('<4f',sequence,at+12)==(0.,0.,.33000001311302185,.33000001311302185)
 original_timeline=json.loads(payload(catalog['parameters']['burning_maul_terminal_timeline']))
 timeline=original_timeline['sequences'][0];assert timeline['sequence']=='80C3B48B'and len(timeline['works'])==49
 assert timeline['works'][29]['offset']==at and timeline['works'][29]['particles']==['80C32090']
 for index,parent in ((0,-1),(14,0),(15,14)):
  g=timeline['groups'][index]
  assert g['index']==index and g['parent']==parent and not g['repeat_forever']
  assert all(g[k]is None for k in ('start_predicate','finish_predicate','channel_gate'))
 provider=contract['particle_provider'];cpu=provider['CPU'];cpu_raw=payload(cpu['source']);ast=json.loads(payload(cpu['AST']))
 assert ast['source_sha256']==sha(cpu_raw)
 def walk(value):
  if isinstance(value,dict):
   yield value
   for child in value.values():yield from walk(child)
  elif isinstance(value,list):
   for child in value:yield from walk(child)
 assert not[row for row in walk(ast)if row.get('op')=='channel']
 assert ast['geometry_mode']==0 and ast['birth_transform']==2 and ast['render_transform']==1
 tail=struct.unpack_from('<f',cpu_raw,0x128)[0];assert tail==5.050000190734863 and cpu_raw[0x14E]==7
 for stage in contract['stages']:
  payload(stage['wrapper'])
  cat=json.loads((ASSETS/catalog['dependency_catalogs'][stage['provider']].split(':',1)[1]).read_bytes())
  row=next(row for row in cat['stages']if row['material']==stage['material']and row['stage']==stage['stage'])
  assert not[x for x in row['TFX']['inputs']if x.get('name')is not None]
 selection=dict(schema=1,item=2747500760,source_actor='80C30557',source_sequence='80C3B48B',
  admitted_groups=[0,14,15],admitted_works=[29],source_work_offset=at,source_kind=4,
  source_particle='80C32090',source_cpu='80C3208E',source_delay_seconds=0.,source_duration_seconds=.33000001311302185,
  source_CPU_tail_seconds=tail,source_category=7,source_geometry=0,birth_transform=2,render_transform=1,
  source_named_CPU_inputs=[],source_named_TFX_inputs=[],original_work_count=49,original_timeline_unchanged=True,
  actual_actor_source='DISTANCE ordinal5 actual C30557 spawn q/p and server source time, or independently certified native failure endpoint; no generic impact/eye/age0 replay.',
  retirement='Stop original emitter head at .330000013 seconds and retain CPU/auxiliary source tails until naturally empty; 5.05 is the original CPU tail bound, not an artificial emitter extension.',
  filter='Runtime host admits only W29 and ancestors G0/G14/G15. All 49 original Works and other predicates remain in the immutable timeline. This subset does not claim the other required terminal layers completed.',
  source_contract=catalog['parameters']['burning_maul_terminal_contract'],source_timeline=catalog['parameters']['burning_maul_terminal_timeline'])
 selection['admitted_works']=[28,29,30,31]
 selection['filter']='Original C30557 creation starts the four parallel particles of G15 at the terminal actor transform; independent conditional siblings retain their native schedules and are outside this selection.'
 selection['additional_particle_inputs']={'DC44E70B':{'works':[28,30],'provider':'Actual terminal damage source owner compared with the local viewer'}}
 decoded=json.loads((SOURCE/'terminal_selected_plan/native_emitters.json').read_bytes())
 own=[w for w in decoded['works'] if w['sequence']=='80C3B48B' and w['work_index'] in (28,30,31)]
 assert [w['work_index'] for w in own]==[28,30,31]
 fusion=json.loads((ASSETS/catalog['dependency_catalogs']['NativeFusionSourceAssetPins'].split(':',1)[1]).read_bytes())
 for work in own:
  offset=work['source_offset'];assert sequence[offset:offset+56].hex()==work['original56']
  assert timeline['works'][work['work_index']]['parent']==15
  for particle in work['particles']:
   row=next(r for r in fusion['particles'] if r['tag']==particle['particle'])
   payload(row['source']);payload(fusion['CPU'][row['slots']['0']]['source'])
 extra=enc(dict(format=1,item=2747500760,works=own))
 extra_name=PREFIX+'source_run2/parameter/group_emitters.json'
 put(ASSETS/extra_name,extra)
 extra_ref=dict(resource='destiny2mod:'+extra_name,bytes=len(extra),sha256=sha(extra))
 selected=enc(selection);selected_ref=dict(resource='destiny2mod:'+PREFIX+'source_run2/parameter/selection.json',bytes=len(selected),sha256=sha(selected))
 put(ASSETS/PREFIX/'source_run2/parameter/selection.json',selected)
 catalog['parameters']['burning_maul_terminal_selection']=selected_ref
 catalog['parameters']['burning_maul_terminal_group_emitters']=extra_ref
 catalog.update(source_only=False,runtime_admitted=True,whole_skill_test_allowed=False,
  frozen_source_catalog=dict(resource='destiny2mod:'+PREFIX+'source_run1/catalog.json',bytes=len(raw),sha256=ORIGINAL),
  scope='Actual C30557 terminal actor G14/G15 original four particle Works and reference poses.')
 current=enc(catalog);put(ASSETS/PREFIX/'source_run2/catalog.json',current)
 package=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render')
 pins=('package com.atlanticpho.destiny2mod.client.render;\nfinal class NativeBurningMaulTerminalSourceAssetPins {\n'
  ' static final boolean RUNTIME_ADMITTED=true;\n'
  f' static final String CATALOG="destiny2mod:{PREFIX}source_run2/catalog.json";\n'
  f' static final String SHA256="{sha(current)}";\n'
  ' private NativeBurningMaulTerminalSourceAssetPins(){}\n}\n').encode()
 put(package/'NativeBurningMaulTerminalSourceAssetPins.java',pins)
 return pending,sha(current),sha(selected)
def main():
 parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--install',action='store_true');args=parser.parse_args()
 pending,pin,selection=build()
 for path,data in pending.items():
  if args.install:
   if '/source_run1/'in path.as_posix()and path.exists()and path.read_bytes()!=data:raise FileExistsError('Immutable original terminal '+str(path))
   path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(data)
  actual=path.read_bytes()
  assert (actual.replace(b'\r\n',b'\n') if path.suffix=='.java' else actual)==data,path
 print(json.dumps(dict(status='PASS',files=len(pending),catalog_sha256=pin,selection_sha256=selection,source_run1_immutable=True,shared_files_modified=False)))
if __name__=='__main__':main()
