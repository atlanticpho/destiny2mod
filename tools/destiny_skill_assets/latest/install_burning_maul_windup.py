"""Install the selected heavy D8 source scenes without rewriting their candidate bytes."""
from pathlib import Path
import argparse,hashlib,json,subprocess,sys
ROOT=Path(__file__).resolve().parents[3]
SOURCE=Path('E:/A2/solar_burning_maul_20261018_run1/melee_damage_followup')
ORIGINAL='288fba26695d94eb527f20aeccae2956600c27778eb836835fa4811a79ef4d61'
def sha(b):return hashlib.sha256(b).hexdigest()
def main():
    ap=argparse.ArgumentParser();ap.add_argument('--install',action='store_true');a=ap.parse_args()
    subprocess.run([sys.executable,str(SOURCE/'stage_windup_candidate.py'),'--check'],cwd=ROOT,check=True)
    base=SOURCE/'windup_runtime_assets/assets/destiny2mod/native_skills/burning_maul_windup/source_run1'
    raw=(base/'catalog.json').read_bytes();assert sha(raw)==ORIGINAL
    c=json.loads(raw);assert not c['runtime_admitted'] and not c['dependencies'] and not c['CPU'] and not c['particles']
    for path in base.rglob('*'):
        if not path.is_file():continue
        p=ROOT/'src/main/resources/assets/destiny2mod/native_skills/burning_maul_windup/source_run1'/path.relative_to(base)
        b=path.read_bytes()
        if a.install:p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(b)
        assert p.read_bytes()==b,p
    c.update(source_only=False,runtime_admitted=True,whole_skill_test_allowed=False,
        frozen_source_catalog={'resource':'destiny2mod:native_skills/burning_maul_windup/source_run1/catalog.json','bytes':len(raw),'sha256':ORIGINAL},
        scope='Only selected heavy D8 actor source auxiliary clocks. MC authority supplies actual owner root/aim follow and matching paid action socket; no fake flare for zero original elements.')
    b=(json.dumps(c,ensure_ascii=False,indent=2)+'\n').encode();p=ROOT/'src/main/resources/assets/destiny2mod/native_skills/burning_maul_windup/source_run2/catalog.json'
    pin=ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeBurningMaulWindupSourceAssetPins.java'
    java=('package com.atlanticpho.destiny2mod.client.render;\nfinal class NativeBurningMaulWindupSourceAssetPins {\n'
          ' static final boolean RUNTIME_ADMITTED=true;\n'
          ' static final String CATALOG="destiny2mod:native_skills/burning_maul_windup/source_run2/catalog.json";\n'
          f' static final String SHA256="{sha(b)}";\n private NativeBurningMaulWindupSourceAssetPins(){{}}\n}}\n').encode()
    for q,data in [(p,b),(pin,java)]:
        if a.install:q.parent.mkdir(parents=True,exist_ok=True);q.write_bytes(data)
        assert q.read_bytes()==data,q
    print('PASS frozen heavy D8 source scenes',sha(b))
if __name__=='__main__':main()
