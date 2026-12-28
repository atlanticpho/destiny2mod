"""Check the production MC bow cancellation clock against elapsed time.

Uses current installed source coefficients, not compatibility pose samples.
The independent analytic clock and frame partitions cover the zero crossing;
actual Minecraft input, ownership and material rendering remain client checks.
"""
import argparse
import hashlib
import json
import os
from pathlib import Path
import shutil
import subprocess

ROOT=Path(__file__).resolve().parents[2]

PROBE=r'''import java.util.*;
public class Probe {
 static int cases;
 static void near(double got,double expected,String why){if(Math.abs(got-expected)>2e-6*Math.max(1,Math.abs(expected)))throw new AssertionError(why+": "+got+" != "+expected);}
 static NativeBowMaterialInputs.Profile profile(float rate,float recovery){var p=new NativeBowMaterialInputs.Profile();p.cancel_decay_rate=rate;p.cancel_recovery_seconds=recovery;return p;}
 static NativeBowMaterialInputs.CancelledSample advance(NativeBowMaterialInputs.Profile p,float remaining,float duration,float total,int frames){var s=new NativeBowMaterialInputs.CancelledSample(remaining,0);for(int f=0;f<frames;f++)s=NativeBowMaterialInputs.advanceCancellation(p,s.remainingSeconds(),s.recoveredSeconds(),duration,total/frames);return s;}
 public static void main(String[] args){
  for(var p:List.of(__SOURCE_PROFILES__))
   for(float duration:new float[]{.01f,.25f,.5f,1,1.5f,2})
    for(float emptyAt:new float[]{0,.000001f,.002f,.0125f,.05f,.125f,.3f})
     for(float total:new float[]{.01f,.05f,.1f,.25f})
      for(int frames:new int[]{1,2,5,10}){
       float remaining=duration*p.cancel_decay_rate*emptyAt;var actual=advance(p,remaining,duration,total,frames);
       double zeroTime=remaining/(double)(duration*p.cancel_decay_rate);
       near(actual.remainingSeconds(),Math.max(0,remaining-duration*(double)p.cancel_decay_rate*total),"remaining source-rate duration");
       near(actual.recoveredSeconds(),Math.max(0,total-zeroTime),"elapsed after zero-crossing");
       if(actual.recoveredSeconds()>total+2e-6)throw new AssertionError("frame cannot create extra recovery time");
       cases++;
      }
  var p=profile(2,.25f);var almost=advance(p,1e-7f,1,1f/60,1);
  if(almost.recoveredSeconds()>=p.cancel_recovery_seconds)throw new AssertionError("tiny remainder must not skip original recovery window");
  var paused=NativeBowMaterialInputs.advanceCancellation(p,.1f,.02f,1,0);near(paused.remainingSeconds(),.1,"pause remaining");near(paused.recoveredSeconds(),.02,"pause recovery");
  var before=advance(p,.1f,1,.05f,1);near(before.remainingSeconds(),0,"exact zero");near(before.recoveredSeconds(),0,"no recovery before exact crossing");
  var after=NativeBowMaterialInputs.advanceCancellation(p,before.remainingSeconds(),before.recoveredSeconds(),1,.249f);if(after.recoveredSeconds()>=.25f)throw new AssertionError("still recovering before source deadline");
  after=NativeBowMaterialInputs.advanceCancellation(p,after.remainingSeconds(),after.recoveredSeconds(),1,.002f);if(after.recoveredSeconds()<.25f)throw new AssertionError("natural source recovery completes");
  float dt=1f/60,bad=((2*dt)/1e-7f-1)*dt;if(bad<100)throw new AssertionError("old production formula reproduction did not fail");
  System.out.println("PASS cancellation clock "+cases+" source-profile/time-partition cases; old overshoot="+bad+"s vs corrected="+almost.recoveredSeconds()+"s");
 }
}'''


def digest(data):
    return hashlib.sha256(data).hexdigest()


def run(out):
    out=Path(out)
    if out.exists() and any(out.iterdir()):
        raise ValueError('Use a fresh output directory to preserve previous receipts')
    out.mkdir(parents=True,exist_ok=True)
    source=ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeBowMaterialInputs.java'
    raw=source.read_bytes()
    profiles=[]
    for item in ('814876685','720351794','3260753130'):
        path=ROOT/f'src/main/resources/assets/destiny2_gunpack/native/weapon_{item}_lens.json'
        data=path.read_bytes();p=json.loads(data)['object_graph']['bow_charge']
        profiles.append(dict(weapon='weapon_'+item,path=str(path),sha256=digest(data),
            cancel_decay_rate=p['cancel_decay_rate'],cancel_recovery_seconds=p['cancel_recovery_seconds']))
    literals=','.join('profile('+repr(p['cancel_decay_rate'])+'f,'+repr(p['cancel_recovery_seconds'])+'f)' for p in profiles)
    (out/'Probe.java').write_text(PROBE.replace('__SOURCE_PROFILES__',literals),encoding='utf8')
    (out/'NativeBowMaterialInputs.java').write_text(raw.decode('utf8').replace('package com.atlanticpho.destiny2mod.client.render;',''),encoding='utf8')
    (out/'NativeObjectChannels.java').write_text('class NativeObjectChannels { static float[] splat(float value) {return new float[]{value,value,value,value};}}',encoding='utf8')
    jdk=Path(os.environ.get('JAVA_HOME','C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot'))/'bin'
    javac=jdk/'javac.exe';java=jdk/'java.exe'
    if not javac.is_file():
        javac=Path(shutil.which('javac') or 'javac');java=Path(shutil.which('java') or 'java')
    sources=[str(out/name) for name in ('NativeObjectChannels.java','NativeBowMaterialInputs.java','Probe.java')]
    report=dict(status='RUNNING',production_source=str(source),production_source_sha256=digest(raw),
        profiles=profiles,actual_client_verified=False,scope='Production helper verbatim; analytic elapsed-time and frame partition invariants; no source pose sampling')
    try:
        compile_result=subprocess.run([str(javac),'--release','21','-d',str(out/'classes'),*sources],capture_output=True,text=True)
        (out/'compile.log').write_text(compile_result.stdout+compile_result.stderr,encoding='utf8');compile_result.check_returncode()
        result=subprocess.run([str(java),'-cp',str(out/'classes'),'Probe'],capture_output=True,text=True)
        (out/'runtime.log').write_text(result.stdout+result.stderr,encoding='utf8');result.check_returncode()
        report.update(status='PASS',cases=2016,output=result.stdout.strip())
    except BaseException as error:
        report.update(status='FAIL',failure=repr(error));raise
    finally:
        (out/'report.json').write_text(json.dumps(report,indent=2)+'\n',encoding='utf8')
    print(report['output']);return report


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--out',required=True)
    run(parser.parse_args().out)
