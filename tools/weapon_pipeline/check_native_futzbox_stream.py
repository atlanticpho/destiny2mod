"""PCM16 streaming adapter versus current original plugin float32 processing."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import os
import subprocess
from pathlib import Path
import numpy as np
from source_motion import read,write,sha
from source_tail_dsp import CurrentFutzBoxOracle
from divinity_current_native_index import CurrentNativeIndex


def run():
    repo=Path.cwd().resolve();out=_project_path(repo/'build/business-native-audio-20261009/tail-dsp-next')
    profile=read(out/'tail-profile.json');idx=CurrentNativeIndex()
    raw=bytes.fromhex(read(_project_path(repo/'build/business-native-audio-20261009/remaining-input-current/actual-tail-dsp-params.json'))['raw_hex'])
    rng=np.random.default_rng(1345867570);cases=[];transport_cases=[];stereo_whole_cases=0;native_resets=[]
    for rate in (44100,48000):
        for channels in (1,2):
            reset_oracle=CurrentFutzBoxOracle(raw,rate,idx,channels=channels)
            reset_oracle.bypass_reset()
            if bytes(reset_oracle.u.mem_read(reset_oracle.stage1,len(reset_oracle.initial1)))!=reset_oracle.initial1:
                raise AssertionError('Original Reset changed first-stage history')
            expected_reset=bytearray(reset_oracle.initial2)
            for channel in range(channels):
                start=channel*0x8b8;expected_reset[start+0x8b4:start+0x8b8]=expected_reset[start+0x58:start+0x5c]
            if bytes(reset_oracle.u.mem_read(reset_oracle.stage2,len(reset_oracle.initial2)))!=bytes(expected_reset):
                raise AssertionError('Original Reset differs from its exact diagnostic copy')
            native_resets.append(dict(rate=rate,channels=channels,filter_envelope_output_history_preserved=True,only_copy='channel+58 -> channel+8B4'))
            original=np.asarray(rng.integers(-32768,32768,(1024,channels)),np.int16)
            tail=next(q['tail_frames']for q in profile['formats']if q['sample_rate']==rate)
            full=np.concatenate((original.astype('<f4')/32768,np.zeros((tail,channels),'<f4')))
            expected=np.empty_like(full)
            for channel in range(channels):
                oracle=CurrentFutzBoxOracle(raw,rate,idx)
                expected[:,channel]=np.frombuffer(oracle.process(full[:,channel].astype('<f4').tobytes()),'<f4')
            if channels==2:
                oracle=CurrentFutzBoxOracle(raw,rate,idx,channels=2)
                planar=(original.astype('<f4')/32768).T.copy().tobytes()
                native=np.frombuffer(oracle.process(planar,whole_plugin=True),'<f4').reshape(2,-1).T
                if native.tobytes()!=expected[:1024].tobytes():raise AssertionError('Original stereo effect differs from independent channel kernels')
                stereo_whole_cases+=1
            pcm=np.clip(np.floor(expected.astype(np.float64)*32768+.5),-32768,32767).astype(np.int16).ravel().tolist()
            resumed=np.empty((16,channels),'<f4')
            for channel in range(channels):
                oracle=CurrentFutzBoxOracle(raw,rate,idx)
                samples=original[:,channel].astype('<f4')/32768
                oracle.process(samples[:16].tobytes());oracle.bypass_reset()
                resumed[:,channel]=np.frombuffer(oracle.process(samples[32:48].tobytes()),'<f4')
            resumed_pcm=np.clip(np.floor(resumed.astype(np.float64)*32768+.5),-32768,32767).astype(np.int16).ravel().tolist()
            for blocks in [[1024],[1,3,17,63,128,812],[128]*8]:
                cases.append(dict(rate=rate,channels=channels,input=original.ravel().tolist(),expected=pcm,blocks=blocks,resume_expected=resumed_pcm))
            long_source=np.asarray(rng.integers(-32768,32768,(8192,channels)),np.int16)
            full=np.concatenate((long_source.astype('<f4')/32768,np.zeros((tail,channels),'<f4')))
            long_expected=np.empty_like(full)
            for channel in range(channels):
                oracle=CurrentFutzBoxOracle(raw,rate,idx)
                long_expected[:,channel]=np.frombuffer(oracle.process(full[:,channel].astype('<f4').tobytes()),'<f4')
            long_pcm=np.clip(np.floor(long_expected.astype(np.float64)*32768+.5),-32768,32767).astype(np.int16).ravel().tolist()
            transport_cases.append(dict(rate=rate,channels=channels,input=long_source.ravel().tolist(),expected=long_pcm))
    fixture=out/'native-stream-fixtures.json';write(fixture,dict(profile=profile,cases=cases,transport_cases=transport_cases))
    stub=out/'stream-stub/net/minecraft/client/sounds/AudioStream.java';stub.parent.mkdir(parents=True,exist_ok=True)
    stub.write_text('package net.minecraft.client.sounds; public interface AudioStream extends java.io.Closeable {javax.sound.sampled.AudioFormat getFormat();java.nio.ByteBuffer read(int n)throws java.io.IOException;}')
    java=_project_path(Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin'))
    gson=next(_project_path(Path('C:/Users/Administrator/.gradle/caches/modules-2/files-2.1/com.google.code.gson/gson')).rglob('gson-*.jar'))
    classes=out/'stream-java';classes.mkdir(exist_ok=True)
    sources=[_project_path(repo/'src/main/java/com/atlanticpho/destiny2mod/client/sound'/f'NativeFutzBox{name}.java')for name in ['Kernel','Profile','Stream']]
    sources+=[_project_path(repo/'tools/weapon_pipeline/fixtures/NativeFutzBoxStreamCheck.java'),stub]
    subprocess.run([str(java/'javac.exe'),'-encoding','UTF-8','-cp',str(gson),'-d',str(classes),*map(str,sources)],check=True)
    result=subprocess.run([str(java/'java.exe'),'-cp',str(classes)+os.pathsep+str(gson),'NativeFutzBoxStreamCheck',str(fixture)],capture_output=True,text=True,check=True)
    report=dict(status='passed',source_image_sha256=idx.sha256,current_native_dsp_executed=True,
                source_pcm_signed16=True,channels=[1,2],rates=[44100,48000],cases=len(cases),
                original_whole_plugin_stereo_cases=stereo_whole_cases,
                original_bypass_reset_executed=True,
                original_reset_cases=native_resets,
                host_transport_max_frames=2048,host_transport_native_quantum_claimed=False,
                oversized_request_cases=len(transport_cases)*2,
                output=result.stdout.strip(),actual_client=False,original_actor_audio_engine_executed=False,
                sources={str(p.relative_to(repo)):sha(p.read_bytes())for p in sources},fixture_sha256=sha(fixture.read_bytes()))
    write(out/'native-stream-acceptance.json',report);print(result.stdout.strip());return report


if __name__=='__main__':run()
