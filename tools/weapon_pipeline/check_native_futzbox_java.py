"""Current original FutzBox DSP to production Java bit-for-bit comparison."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import os
import struct
import subprocess
from pathlib import Path
import numpy as np
from source_motion import read,write,sha
from source_tail_dsp import CurrentFutzBoxOracle
from divinity_current_native_index import CurrentNativeIndex


def run():
    repo=Path.cwd().resolve();out=_project_path(repo/'build/business-native-audio-20261009/tail-dsp-next')
    out.mkdir(parents=True,exist_ok=True);idx=CurrentNativeIndex()
    raw=bytes.fromhex(read(_project_path(repo/'build/business-native-audio-20261009/remaining-input-current/actual-tail-dsp-params.json'))['raw_hex'])
    rng=np.random.default_rng(245048110);cases=[];whole_cases=0
    for rate in (44100,48000):
        oracle=CurrentFutzBoxOracle(raw,rate,idx);config=oracle.coefficients()
        for name,data in [('impulse',np.r_[.5,np.zeros(2047)]),('silence',np.zeros(1024)),
                          ('dc',np.full(2048,.125)),('sine',.4*np.sin(np.arange(2048)*np.pi*2*317/rate)),
                          ('random_low',rng.uniform(-.02,.02,2048)),('random_high',rng.uniform(-.95,.95,2048)),
                          ('alternating',np.tile([.9,-.9],1024))]:
            source=np.asarray(data,'<f4').tobytes();oracle.reset()
            expected=oracle.process(source,whole_plugin=True)
            whole_cases+=1
            for blocks in [[len(data)],[1,3,17,63,128,len(data)-212],[128]*(len(data)//128)]:
                oracle.reset();actual=b'';at=0
                for n in blocks:
                    actual+=oracle.process(source[at*4:(at+n)*4]);at+=n
                if actual!=expected:raise AssertionError('Original kernel block behavior differs from original whole plugin')
                cases.append(dict(name=f'{rate}-{name}-{blocks[:3]}',configuration=config,blocks=blocks,
                                  input_bits=list(struct.unpack('<'+str(len(data))+'I',source)),
                                  expected_bits=list(struct.unpack('<'+str(len(data))+'I',expected))))
    fixture=out/'native-java-fixtures.json';write(fixture,dict(cases=cases))
    for address in [0x1f03a50,0x1f040f0,0x1f02650,0x1f01f50]:idx.dump(address,out/f'current-{address:08X}.asm')
    java=_project_path(Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin'))
    gson=next(_project_path(Path('C:/Users/Administrator/.gradle/caches/modules-2/files-2.1/com.google.code.gson/gson')).rglob('gson-*.jar'))
    sources=[_project_path(repo/'src/main/java/com/atlanticpho/destiny2mod/client/sound/NativeFutzBoxKernel.java'),_project_path(repo/'tools/weapon_pipeline/fixtures/NativeFutzBoxCheck.java')]
    classes=out/'java';classes.mkdir(exist_ok=True)
    subprocess.run([str(java/'javac.exe'),'-encoding','UTF-8','-cp',str(gson),'-d',str(classes),*map(str,sources)],check=True)
    result=subprocess.run([str(java/'java.exe'),'-cp',str(classes)+os.pathsep+str(gson),'NativeFutzBoxCheck',str(fixture)],capture_output=True,text=True,check=True)
    report=dict(status='passed',source_image_sha256=idx.sha256,current_native_plugin_executed=True,
                native_whole_plugin_cases=whole_cases,java_streaming_cases=len(cases),all_float32_bits_equal=True,
                fixture_sha256=sha(fixture.read_bytes()),sources={str(p.relative_to(repo)):sha(p.read_bytes())for p in sources},
                actual_client=False,boundaries=['bounded allocator/free and memory operations','security cookie',
                                              'original verified ucrtbase pow/powf/tan/log10/sin imports executed on host'],
                output=result.stdout.strip())
    write(out/'native-java-acceptance.json',report);print(result.stdout.strip());return report


if __name__=='__main__':run()
