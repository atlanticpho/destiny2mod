"""Compare production Java clocks with previously executed native 104C9D0 cases."""
import argparse
import json
import os
from pathlib import Path
import subprocess
from source_motion import read,write
from source_layer_driver import advance


def check(native_fixture,output,jdk,gson):
    report=read(native_fixture);output=Path(output);output.mkdir(parents=True,exist_ok=True)
    if report['original_function']!='0104C9D0' or len(report['cases'])!=504:
        raise ValueError('Unexpected original clock fixture')
    for row in report['cases']:
        if row['error']!=0:raise ValueError('Native/Python case was not exact')
        row['expected']=advance(dict(mode=row['mode'],speed=1.1,clock_executable=True),.37,
            row['duration'],row['dt'],new=row['new'],parameter=row['input'])
    write(output/'fixtures.json',report)
    repo=Path(__file__).resolve().parents[2]
    package=repo/'src/main/java/com/atlanticpho/destiny2mod/client/animation/statemachine'
    sources=[package/(name+'.java') for name in ('NativeParameterInterpolation','NativeAnimationParameters','NativeAnimationLayerClock')]
    sources.append(Path(__file__).with_name('NativeLayerClockParity.java'))
    classes=output/'classes';classes.mkdir(exist_ok=True)
    subprocess.run([str(Path(jdk)/'bin/javac.exe'),'-encoding','UTF-8','-cp',str(gson),'-d',str(classes),*[str(p)for p in sources]],check=True)
    result=subprocess.run([str(Path(jdk)/'bin/java.exe'),'-cp',str(classes)+os.pathsep+str(gson),
        'NativeLayerClockParity',str(output/'fixtures.json')],capture_output=True,text=True)
    if result.returncode:raise ValueError(result.stdout+result.stderr)
    evidence=json.loads(result.stdout);evidence['native_image_sha256']=report['native_image_sha256']
    write(output/'result.json',evidence);return evidence


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('native_fixture');p.add_argument('--output',required=True)
    p.add_argument('--jdk',required=True);p.add_argument('--gson',required=True);a=p.parse_args()
    print(check(a.native_fixture,a.output,a.jdk,a.gson))
