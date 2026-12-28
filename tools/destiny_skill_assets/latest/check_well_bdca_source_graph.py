"""Compile/run only the staging BDCA reader on a flat offline classpath."""
from __future__ import annotations
import argparse
import hashlib
import json
import subprocess
from pathlib import Path

ROOT=Path(__file__).resolve().parents[3]
TOOLS=Path(__file__).resolve().parent


def ref(path):
    data=path.read_bytes()
    return dict(path=str(path.resolve()),bytes=len(data),sha256=hashlib.sha256(data).hexdigest())


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--stage',type=Path,required=True)
    parser.add_argument('--dependency-args',type=Path,required=True)
    parser.add_argument('--full-reader',action='store_true')
    parser.add_argument('--validation-name',default='validation')
    parser.add_argument('--jdk',type=Path,default=Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot'))
    args=parser.parse_args()
    if Path(args.validation_name).name!=args.validation_name:raise ValueError('Validation must be a child of this registered stage')
    out=args.stage/args.validation_name
    out.mkdir(parents=True,exist_ok=True)
    if (out/'receipt.json').exists():
        raise FileExistsError('Preserve completed bounded check; choose/review an explicit new validation root before rerunning')
    lines=[line.strip().strip('"') for line in args.dependency_args.read_text('utf-8-sig').splitlines()]
    deps=lines[lines.index('-classpath')+1]
    java=ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render'
    names=['WellBdcaSourceGraphCheck.java','SolarSuperParticleBirthCheck.java','SolarSuperParticleGeometryCheck.java']
    if args.full_reader:names+=['SolarSuperResourceCheck.java','SolarSuperAuxiliaryCheck.java','SolarSuperMaterialRouteCheck.java']
    sources=[TOOLS/name for name in names]
    sources+=[java/'NativeSolarSourceAssets.java',*sorted(java.glob('*SourceAssetPins.java'))]
    sources+=[java/'NativeWellBdcaScene.java',java/'NativeWellOfRadianceParticles.java',ROOT/'src/main/java/com/atlanticpho/destiny2mod/network/WellOfRadianceFxPacket.java']
    classes=out/'classes';classes.mkdir(exist_ok=True)
    classpath=str(ROOT/'build/classes/java/main')+';'+deps
    compiler=['--release','21','-proc:none','-implicit:none','-sourcepath',str(out/'no-extra-sources'),
              '-classpath',classpath,'-d',str(classes),*[str(source) for source in sources]]
    argfile=out/'javac.args'
    argfile.write_text('\n'.join('"'+value.replace('\\','/')+'"' for value in compiler)+'\n','utf8')
    actual_catalog=(ROOT/'src/main/resources/assets/destiny2mod/native_skills/well/bdca_source/catalog.json') if args.full_reader else (args.stage/'resources/assets/destiny2mod/native_skills/well/bdca_source/catalog.json')
    receipt=dict(schema=1,tool=ref(Path(__file__)),catalog=ref(actual_catalog),
        source_inputs=[ref(source) for source in sources],dependency_args=ref(args.dependency_args),
        source_only=True,production_modified=False,Gradle_run=False,MC_run=False,GL_run=False,
        GPU_output_executed=False,visual_acceptance=False)
    with (out/'compile.log').open('w',encoding='utf8') as stream:
        compile_result=subprocess.run([str(args.jdk/'bin/javac.exe'),'@'+str(argfile)],stdout=stream,stderr=subprocess.STDOUT)
    receipt['compile_exit']=compile_result.returncode
    if compile_result.returncode:
        (out/'receipt.json').write_text(json.dumps(receipt,indent=2)+'\n','utf8')
        raise SystemExit('BDCA staging checker compilation failed; see '+str(out/'compile.log'))
    library=str(ROOT/'build/resources/main/assets/destiny2mod/native_skills/solar_math/windows-x86_64/destiny2_solar_math.dll')
    command=[str(args.jdk/'bin/java.exe'),'-cp',str(classes)+';'+classpath,
        'com.atlanticpho.destiny2mod.client.render.'+('SolarSuperResourceCheck' if args.full_reader else 'WellBdcaSourceGraphCheck'),
        str(ROOT/'src/main/resources'),*([library] if args.full_reader else [str(args.stage),library])]
    with (out/'check.log').open('w',encoding='utf8') as stream:
        result=subprocess.run(command,stdout=stream,stderr=subprocess.STDOUT)
    receipt.update(check_exit=result.returncode,command=command,check_log=ref(out/'check.log'),compile_log=ref(out/'compile.log'))
    (out/'receipt.json').write_text(json.dumps(receipt,indent=2)+'\n','utf8')
    print(json.dumps(dict(compile_exit=0,check_exit=result.returncode,receipt=str(out/'receipt.json'))))
    if result.returncode:
        raise SystemExit(result.returncode)


if __name__=='__main__':main()
