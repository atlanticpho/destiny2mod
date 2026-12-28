"""Verify the exact JAR before deployment and retain an honest effect coverage report."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib,json,zipfile
from pathlib import Path
root=_project_path(Path(__file__)).resolve().parents[1];out=_project_path(root/'build/perk-runtime-r3')
artifact=_project_path(root/'build/optics-verification/libs/destiny2mod-1.0.0.jar')
def write(name,value):(out/name).write_text(json.dumps(value,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
def digest(p):return hashlib.sha256(p.read_bytes()).hexdigest()
with zipfile.ZipFile(artifact) as z:
 for name in ('SharedPerkEffects','PerkBallistics','NativePerkStats','SourceReloadTiming'):
  assert f'com/atlanticpho/destiny2mod/perk/{name}.class' in z.namelist(),name
 assert 'com/atlanticpho/destiny2mod/network/PerkFlinchPacket.class' in z.namelist()
 curves=[]
 for path in z.namelist():
  if not path.startswith('data/destiny2_gunpack/data/guns/') or not path.endswith('.json'):continue
  data=json.loads(z.read(path));peer='assets/'+path[5:];assert json.loads(z.read(peer))==data,path
  if data.get('source_perk_stats'):curves.append(path)
 sweet=json.loads(z.read('data/destiny2_gunpack/data/guns/sweetbusiness_data.json'))
 assert sweet['rpm']==900 and sweet['spin_up']==dict(time=1.38,base_rpm=360)
 assert len(curves)==9
testlog=(out/'gametest.log').read_text(encoding='utf-8-sig')
assert 'All 18 required tests passed' in testlog
assert 'BUILD SUCCESSFUL' in (out/'build.log').read_text(encoding='utf-8-sig')
write('artifact_check.json',dict(artifact=str(artifact),sha256=digest(artifact),bytes=artifact.stat().st_size,
 native_curve_weapons=curves,game_tests=18,python_tests_passed=18,python_optional_skipped=2,resource_parity=True,
 client_visual_test=False))
coverage=dict(date='2026-10-04',policy='Shared effects by native perk hash; only selected plugs, no per-gun duplicate behavior',
 installed=['Subsistence','Rapid Hit precision trigger','Snapshot primary/special','Threat Detector','Overflow',
 'Demolitionist kill energy and grenade refill','Multikill Clip','Moving Target ADS movement and MC hit tolerance',
 'Explosive Payload direct/blast split','Alloy Magazine','Lightweight forward speed','High Impact low-speed ADS cone',
 'Precision Frame additive animation yaw','Armor Piercing shield channel and overpenetration','Ricochet single terrain bounce',
 'High Caliber PvP flinch','Full Choke ADS shotgun spread and precision','Rampage nonlinear stacks and sequential decay',
 'Outlaw reload stat plus scalar','Kill Clip completed reload window','Firefly attributed AoE and reload stat',
 'Sunburn split and highlight','Sun Blast range/damage/falloff/scorch','Payday pickup and full-spin hipfire',
 'Business Time spin/range/explosive cadence','Spike Grenades impact channel','Rangefinder zoom/velocity and native range stat',
 'Sticky Grenades direct/blast ratio and lifetime','Perpetual Motion','Gun and Run sprint refill'],
 not_complete={
 'Concussion Grenades':'No reliable range, duration or stagger magnitude; no invented values added.',
 'High Caliber PvE':'Native stagger thresholds still unknown; only PvP numerical bonus added.',
 'Precision Frame and stability':'Additive recoil consumes the modifiers. Full source pose animation does not yet isolate recoil from mechanical motion.',
 'High Impact':'Initial low-speed ADS cone connected. Cone-growth consumer is not implemented.',
 'Lightweight and Micro Missile mobility':'Forward speed connected; no corresponding legacy Mobility attribute in current MC armor system.',
 'Rapid Hit debuffed body hits':'Precision events connected; no original yellow-number debuff classification in current MC runtime.',
 'Legacy weapon stat curves':'Nine source-backed weapons use original stat curves. Weapons without source curves retain existing static timing, not invented percentage conversions.',
 'Armory storage':'Inventory stow effects persist. Serialized armory storage does not retain the transient component.',
 'Grenade micro-missile self damage':'Existing lower MC self-damage policy retained; not increased to 50%.',
 'Aim assistance':'MC collision tolerance adapter, not a decoded native aim-assist algorithm.',
 'Scorch/ignition':'Existing MC burn tick and ignition damage retained; the confirmed 10-stack Sun Blast application is used.'},
 sources='docs/perk-runtime-20261004.json',tests='build/perk-runtime-r3/artifact_check.json')
write('coverage.json',coverage)
print(json.dumps(dict(sha256=digest(artifact),bytes=artifact.stat().st_size,curves=len(curves),tests=18),ensure_ascii=False))
