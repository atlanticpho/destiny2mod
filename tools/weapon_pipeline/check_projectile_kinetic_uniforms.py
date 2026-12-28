"""Compile only the pure production AST evaluator; no Gradle/client required."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,subprocess
from pathlib import Path
import numpy as np
from source_motion import read,write
from particle_curves import decode
from source_projectile_kinetic import machine,UNIFORM_REGISTERS

ROOT=_project_path(Path(__file__)).resolve().parents[2]


def main():
    ap=argparse.ArgumentParser();ap.add_argument('--folder',required=True);ap.add_argument('--profile',required=True)
    ap.add_argument('--jdk',default='C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin')
    a=ap.parse_args();profile=_project_path(Path(a.profile)).resolve();layer=read(profile)
    program=decode((_project_path(Path(a.folder))/'raw'/f"{layer['program']}.bin").read_bytes())
    checks=[]
    for index,track in enumerate(layer['variants']):
        for seconds in (0,.25,3.5,51.25,28799.5,28800,28800.25):
            vm=machine(program,track['seed'],1,float(np.float32(seconds%28800)))
            for stage in (7,0,1):vm.stage(stage)
            checks.append(dict(variant=index,seconds=seconds,expected=[vm.banks[5,i].tolist() for i in UNIFORM_REGISTERS]))
    fixture=profile.parent/'kinetic-uniform-expected.json';write(fixture,checks)
    classes=profile.parent/'kinetic-uniform-classes';classes.mkdir(exist_ok=True)
    cp=(_project_path(ROOT/'build/animation-system-checks/classpath.txt')).read_text().strip()
    javac=subprocess.run([str(_project_path(Path(a.jdk))/'javac.exe'),'-cp',cp,'-d',str(classes),
        str(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeParticleUniforms.java')),
        str(_project_path(ROOT/'tools/weapon_pipeline/fixtures/KineticUniformCheck.java'))],capture_output=True,text=True)
    if javac.returncode:raise RuntimeError(javac.stdout+javac.stderr)
    java=subprocess.run([str(_project_path(Path(a.jdk))/'java.exe'),'-cp',str(classes)+';'+cp,
        'com.atlanticpho.destiny2mod.client.render.KineticUniformCheck',str(profile),str(fixture)],capture_output=True,text=True)
    out=dict(status='passed' if java.returncode==0 else 'failed',cases=len(checks),float4_rows=len(checks)*3,
        output=java.stdout.strip(),errors=java.stderr.strip(),
        tolerance=.001,scope='production Java float32 AST vs source Python VM float64 arithmetic; includes wrapped clock; original native clock precision differs near period boundary; no runtime mutation')
    write(profile.parent/'kinetic-uniform-java.json',out);print(out['status'],out['output'])
    if java.returncode:raise RuntimeError(java.stdout+java.stderr)


if __name__=='__main__':main()
