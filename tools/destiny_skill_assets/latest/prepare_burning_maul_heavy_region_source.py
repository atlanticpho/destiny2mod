"""Fresh selected C3B4AC W1 curve/shape verification; never derive values from output JSON."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,json,struct,sys
from pathlib import Path
ROOT=_project_path(Path('E:/destiny2mod-template-1.21.10'))
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/p))for p in('tools/weapon_pipeline','tools/destiny_skill_assets/latest','build/weapon-tools/python')]
from close_solar_work29_curves import typed,ast,emit,JAVA_PREFIX,JAVA_SUFFIX
from trace_player import resource
from hud_transition import decode_scalar_curve
S=_project_path(Path('E:/A2/solar_burning_maul_20261018_run1/melee_damage_followup'))
JAVA=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeBurningMaulHeavyRegionCurves.java')
DATA=_project_path(ROOT/'src/main/resources/data/destiny2mod/native_burning_maul_heavy.json')
SHA='c597ca6ffa19cc482cebd88fe06fb7f402633385ceb11429462b0846d376cc65'
def build():
 p=S/'heavy_hit_child_components/raw/80C3B4AC.bin';b=p.read_bytes();a=5232
 assert hashlib.sha256(b).hexdigest()=='33dc738e81e33ea89542bd409312bd4015412ea392e5f042f681e2489ec9b8fe'
 assert resource(b,a+0x28)==(0x80809135,6552)
 assert struct.unpack_from('<I3f',b,6552)==(3,6.,9.,struct.unpack('<f',bytes.fromhex('cdcccc3d'))[0])
 assert b[6552+16:6552+24]==bytes(8)
 assert struct.unpack_from('<4f',b,a+0x70)==(struct.unpack('<f',bytes.fromhex('cdcc4c3f'))[0],0.,struct.unpack('<f',bytes.fromhex('cdcccc3d'))[0],0.)
 assert b[a+0x4ca]==1 and resource(b,a+0x148)is None
 for offset in(0xc8,0x108):assert decode_scalar_curve(b,a+offset,'latest')['expression']==dict(op='constant',value=[1.]*4)
 code=bytes(b[x]for x in typed(b,a+0x98,1,0x80800009));constants=[list(struct.unpack_from('<4I',b,x))for x in typed(b,a+0xa8,16,0x80800090)]
 tree,_=ast(code,constants)
 rows=[]
 from prepare_solar_grenade_field_owner import array
 for row in array(b,a+0x160,96):
  cls,at=resource(b,row+0x58);rows.append((cls,at))
 assert rows==[(0x80803F34,7464),(0x80803F30,7928),(0x80803F31,7968)]
 assert struct.unpack_from('<I',b,7464+8)[0]==0x80C2F314
 assert b[7928]==5 and struct.unpack_from('<I',b,7928+16)[0]==0x80C2F300
 d=(S/'heavy_damage_and_advancing/raw/80C2F314.bin').read_bytes();assert resource(d,24)==(0x80803F70,224)
 assert struct.unpack_from('<4f',d,224+16)==(0.,250.,250.,0.)
 # Frozen full source descriptor is checked only; never used as the generator template.
 actual=DATA.read_bytes();assert hashlib.sha256(actual).hexdigest()==SHA
 current=json.loads(actual)['heavy_direct'];assert current['falloff']['bytecode']==code.hex() and current['falloff']['constant_bits']==constants and current['falloff']['ast']==tree
 assert current['shape']['raw32']==b[6552:6552+32].hex() and current['source_offset']==a
 prefix=JAVA_PREFIX.replace('NativeSolarFeedbackCurves','NativeBurningMaulHeavyRegionCurves').replace("A752's 33 feedback curves",'selected Maul185 C3B4AC Work1 falloff98').replace('audit_solar_a752_feedback_curves.py','prepare_burning_maul_heavy_region_source.py')
 return (prefix+'            case "80c3b4ac:1" -> '+emit(tree)+';\n'+JAVA_SUFFIX).encode()
def main():
 p=argparse.ArgumentParser();p.add_argument('--verify',action='store_true');a=p.parse_args();content=build()
 if a.verify:assert JAVA.read_bytes()==content,('Changed generated own heavy curve',JAVA)
 else:
  tmp=JAVA.with_suffix('.java.tmp');tmp.write_bytes(content);tmp.replace(JAVA)
 print(json.dumps(dict(verify=a.verify,source_contract_sha256=SHA,curve_sha256=hashlib.sha256(content).hexdigest(),own_damage='80C2F314',event5='80C2F300',original_values_are_MC_HP=False)))
if __name__=='__main__':main()
