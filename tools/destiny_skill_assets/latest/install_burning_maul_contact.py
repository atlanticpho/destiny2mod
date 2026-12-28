"""Freeze the two original event5 particles; admit only their exact source scene."""
from pathlib import Path
import argparse,hashlib,json,subprocess,sys
ROOT=Path(__file__).resolve().parents[3]
CANDIDATE=Path('E:/A2/solar_burning_maul_20261018_run1/heavy_contact_particle_candidate')
PREFIX='destiny2mod:native_skills/burning_maul_contact/source_run1/'
CATALOG_SHA='de670bad8b06307c59570e3ad18b34193e37d152351b97c039a3ad44153f6383'
def sha(b):return hashlib.sha256(b).hexdigest()
def main():
    ap=argparse.ArgumentParser();ap.add_argument('--install',action='store_true');a=ap.parse_args()
    subprocess.run([sys.executable,str(CANDIDATE/'prepare_contact_candidate.py'),'--check'],cwd=ROOT,check=True)
    base=CANDIDATE/'runtime_assets/assets/destiny2mod/native_skills/burning_maul_contact/source_run1'
    raw=(base/'catalog.json').read_bytes();assert sha(raw)==CATALOG_SHA
    source=json.loads(raw);assert not source['runtime_admitted'] and source['source_only']
    for path in base.rglob('*'):
        if not path.is_file():continue
        target=ROOT/'src/main/resources/assets/destiny2mod/native_skills/burning_maul_contact/source_run1'/path.relative_to(base)
        data=path.read_bytes()
        if a.install:target.parent.mkdir(parents=True,exist_ok=True);target.write_bytes(data)
        assert target.read_bytes()==data,('Changed original contact resource',target)
    current=dict(source)
    current.update(source_only=False,runtime_admitted=True,whole_skill_test_allowed=False,
        frozen_source_catalog={'resource':PREFIX+'catalog.json','bytes':len(raw),'sha256':CATALOG_SHA},
        scope='Only original C2F284 event5 zero-query contact D9087A/D918A8. Explicit MC settings and world pose host; no native damage, forwarding or whole-skill claim.')
    data=(json.dumps(current,indent=2,ensure_ascii=False)+'\n').encode()
    target=ROOT/'src/main/resources/assets/destiny2mod/native_skills/burning_maul_contact/source_run2/catalog.json'
    pin=ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeBurningMaulContactSourceAssetPins.java'
    java=('package com.atlanticpho.destiny2mod.client.render;\n'
          '/** Exact contact-only scene; the whole skill remains separately incomplete. */\n'
          'final class NativeBurningMaulContactSourceAssetPins {\n'
          ' static final boolean RUNTIME_ADMITTED=true;\n'
          ' static final String CATALOG="destiny2mod:native_skills/burning_maul_contact/source_run2/catalog.json";\n'
          f' static final String SHA256="{sha(data)}";\n'
          ' private NativeBurningMaulContactSourceAssetPins(){}\n}\n').encode()
    for path,b in [(target,data),(pin,java)]:
        if a.install:path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(b)
        assert path.read_bytes()==b,('Contact admission differs',path)
    print('PASS 19 frozen original contact files and source_run2 scene admission',sha(data))
if __name__=='__main__':main()
