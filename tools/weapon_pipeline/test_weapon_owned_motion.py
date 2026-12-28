"""CPU-only verification against the actual loaded Photon + Clrwl and Iris sources."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path, PurePosixPath
import argparse, hashlib, json, re, subprocess, zipfile

ROOT=_project_path(Path(__file__)).resolve().parents[2]
JAVA=_project_path(Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin'))
IRIS=_project_path(ROOT/'build/fallen-client-smoke/mods/iris-neoforge-1.8.14-beta.1+mc1.21.1.jar')
PACK=_project_path(ROOT/'build/fallen-client-smoke/shaderpacks/photon_v1.3a + Clrwl_1.0.5.zip')

def main():
    ap=argparse.ArgumentParser();ap.add_argument('--output',type=Path,default=_project_path(ROOT/'build/weapon-repair-20261011/owned-motion-preparation'));out=ap.parse_args().output.resolve();out.mkdir(parents=True,exist_ok=True)
    args=(_project_path(ROOT/'build/weapon-layer-frame-20261009/static-emission/javac.args')).read_text(encoding='utf-8').splitlines()
    args=[s[1:-1] if s.startswith('"') and s.endswith('"') else s for s in args];cp=args[args.index('-classpath')+1]
    nested=[]
    with zipfile.ZipFile(IRIS) as z:
        for name in z.namelist():
            if name.startswith('META-INF/jarjar/') and name.endswith('.jar'):
                p=out/PurePosixPath(name).name;p.write_bytes(z.read(name));nested.append(p)
    for sodium in sorted((_project_path(ROOT/'build/fallen-client-smoke/mods')).glob('*sodium*.jar')):
        with zipfile.ZipFile(sodium) as z:
            for name in z.namelist():
                if name.startswith('META-INF/jarjar/net.caffeinemc.') and name.endswith('.jar'):
                    p=out/PurePosixPath(name).name;p.write_bytes(z.read(name));nested.append(p)
    cp=';'.join([str(out/'classes'),str(IRIS),*map(str,sorted((_project_path(ROOT/'build/fallen-client-smoke/mods')).glob('*sodium*.jar'))),*map(str,nested),cp])
    names=['client/render/WeaponHandTemporalState.java','client/render/WeaponMeshTemporalHistory.java','client/render/WeaponSkinTemporalHistory.java','client/render/WeaponMotionFrameGate.java','client/render/PhotonWeaponMotionPatch.java','client/render/PhotonShaderSource.java','client/render/PhotonHandTemporalPatch.java']
    sources=[_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod'/n) for n in names]+[_project_path(ROOT/'tools/weapon_pipeline/tests/WeaponOwnedMotionChecks.java')]
    javac=['--release','21','-proc:none','-sourcepath','','-classpath',cp,'-d',str(out/'classes'),*map(str,sources)]
    arg=out/'checks-javac.args';arg.write_text('\n'.join('"'+a.replace('\\','/')+'"' for a in javac),encoding='utf-8')
    subprocess.run([str(JAVA/'javac.exe'),'@'+str(arg)],check=True,cwd=ROOT)
    with zipfile.ZipFile(PACK) as z:
        def expand(name,parents=()):
            if name in parents:raise AssertionError('recursive include '+name)
            source=z.read(name).decode()
            def inc(m):
                part=m.group(1);target='shaders'+part if part.startswith('/') else str(PurePosixPath(name).parent/part)
                return expand(target,(*parents,name))
            return re.sub(r'^\s*#include\s+"([^"]+)".*$',inc,source,flags=re.M)
        for name in ['gbuffers_hand.vsh','gbuffers_hand.fsh','gbuffers_entities.vsh','gbuffers_entities.fsh','composite4.fsh']:
            (out/name).write_text(expand('shaders/world0/'+name),encoding='utf-8')
    (out/'source_skin.comp').write_bytes((_project_path(ROOT/'src/main/resources/assets/destiny2mod/shaders/source_skin.comp')).read_bytes())
    result=subprocess.run([str(JAVA/'java.exe'),'-cp',cp,'WeaponOwnedMotionChecks',str(out)],cwd=ROOT,capture_output=True,text=True)
    run=1
    while (out/f'checks-{run}.log').exists():run+=1
    (out/f'checks-{run}.log').write_text(result.stdout+result.stderr,encoding='utf-8')
    (out/'checks.log').write_text(result.stdout+result.stderr,encoding='utf-8');print(result.stdout+result.stderr)
    def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
    receipt={'status':'PASS' if result.returncode==0 else 'FAIL','scope':'CPU actual Iris JCPP/bundled GLSL parser and per-owner per-mesh math; full Iris transform, GL/FBO and visuals require actual client','iris':{'path':str(IRIS),'sha256':sha(IRIS)},'pack':{'path':str(PACK),'sha256':sha(PACK)},'sources':{str(p.relative_to(ROOT)):sha(p) for p in sources},'output':result.stdout+result.stderr}
    receipt['run']=run
    (out/f'checks-receipt-{run}.json').write_text(json.dumps(receipt,ensure_ascii=False,indent=2),encoding='utf-8')
    (out/'checks-receipt.json').write_text(json.dumps(receipt,ensure_ascii=False,indent=2),encoding='utf-8')
    if result.returncode:raise SystemExit(result.returncode)

if __name__=='__main__':main()
