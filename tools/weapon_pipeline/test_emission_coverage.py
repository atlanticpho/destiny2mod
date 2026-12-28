"""Verify actual production pixel conversion and read-only source alpha-discard contract."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib,json,subprocess,zipfile
from pathlib import Path

ROOT=_project_path(Path(__file__)).resolve().parents[2]
OUT=_project_path(ROOT/'build/weapon-hand-temporal-20261009/coverage')
JAVA=_project_path(Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin'))
PACK=_project_path(Path('E:/minecraft/.minecraft/versions/1.21.1-NeoForge_21.1.233/shaderpacks/photon_v1.3a + Clrwl_1.0.5.zip'))
EMISSION=_project_path(ROOT/'src/main/resources/assets/destiny2_gunpack/textures/gun/uv/mountaintop_emission.png')

def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def main():
    OUT.mkdir(parents=True,exist_ok=True)
    before={str(p):sha(p) for p in [EMISSION,PACK]}
    args=(_project_path(ROOT/'build/weapon-layer-frame-20261009/static-emission/javac.args')).read_text().splitlines()
    args=[x[1:-1] if x.startswith('"') and x.endswith('"') else x for x in args]
    cp=args[args.index('-classpath')+1]
    sources=[_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/EmissionCoverageTextures.java'),_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/MeshRenderTypes.java'),_project_path(ROOT/'tools/weapon_pipeline/tests/EmissionCoverageChecks.java')]
    args=args[:args.index('-d')]+['-d',str(OUT/'classes'),*(str(p) for p in sources)]
    a=OUT/'checks-javac.args';a.write_text('\n'.join('"'+s.replace('\\','/')+'"' for s in args),encoding='utf-8')
    r=subprocess.run([str(JAVA/'javac.exe'),'@'+str(a)],capture_output=True,text=True);(OUT/'compile.log').write_text(r.stdout+r.stderr,encoding='utf-8');r.check_returncode()
    r=subprocess.run([str(JAVA/'java.exe'),'-cp',str(OUT/'classes')+';'+cp,'EmissionCoverageChecks',str(EMISSION)],capture_output=True,text=True);(OUT/'checks.log').write_text(r.stdout+r.stderr,encoding='utf-8');print(r.stdout+r.stderr);r.check_returncode()
    with zipfile.ZipFile(PACK) as z:
        eyes=z.read('shaders/world0/gbuffers_spidereyes.fsh').decode()
        solid=z.read('shaders/program/gbuffers_all_solid.fsh').decode()
        translucent=z.read('shaders/program/gbuffers_all_translucent.fsh').decode()
        properties=z.read('shaders/shaders.properties').decode()
    assert 'PROGRAM_GBUFFERS_SPIDEREYES' in eyes and '#include "/program/gbuffers_all_solid.fsh"' in eyes
    assert '#elif !defined PROGRAM_GBUFFERS_TERRAIN_SOLID' in solid
    assert 'if (base_color.a < 0.1) {\n        discard;' in solid
    assert '#include "/program/gbuffers_all_translucent.fsh"' in eyes
    assert 'if (fragment_color.a < 0.1) {\n            discard;' in translucent
    assert 'blend.gbuffers_spidereyes            = off' in properties
    after={str(p):sha(p) for p in [EMISSION,PACK]};assert before==after
    receipt={'status':'PASS','scope':'production pixel conversion + actual Photon source alpha discard; no GPU/visual claim',
        'result':r.stdout.strip(),'source_and_pack_unchanged':before==after,'inputs_sha256':before,
        'production_sha256':{str(p.relative_to(ROOT)):sha(p) for p in sources[:2]},
        'route_scope':'IrisGunHandCompat.isSolidPass && GunHandRenderContext.active; world/third-person swords/late hand unchanged',
        'shader_contract':'actual Photon all_solid discards base_color.a < 0.1; separate-entity all_translucent discards fragment_color.a < 0.1; neither relies on blending'}
    (OUT/'checks-receipt.json').write_text(json.dumps(receipt,ensure_ascii=False,indent=2),encoding='utf-8')
    print(OUT/'checks-receipt.json')
if __name__=='__main__':main()
