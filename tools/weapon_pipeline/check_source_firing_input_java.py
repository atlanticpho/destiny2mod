"""Compare the Java firing adapter to recorded original-instruction results.

Private-state fixtures position Java at the same post-shot counter as the
bounded native oracle. No native full-scheduler or Minecraft run is claimed.
"""
import argparse
import json
from pathlib import Path
import subprocess


def check(report_path, java_home, output, random_source=None):
    report = json.loads(Path(report_path).read_text())
    if not report.get('original_instructions_executed'):
        raise ValueError('Expected a native-instruction oracle report')
    output = Path(output); output.mkdir(parents=True, exist_ok=True)
    rows=[]
    for r in report['gates']:
        rows.append(['gate', r['minimum'], r['maximum'], r['count'], r['forced'], *r['result']])
    for r in report['intervals']:
        rows.append(['interval',r['rate'],r['seconds']])
    for r in report['after_success']:
        rows.append(['shot',r['minimum'],r['maximum'],r['count'],r['trigger'],r['forced'],r['mode'],
                     r['rate'],r['result']['exit'],r['result']['trigger'],r['result']['remaining']])
    native_count=len(rows)
    if random_source:
        choices=json.loads(Path(random_source).read_text())['latest']['choices']
        values=','.join(str(c['value']) for c in choices);weights=','.join(str(c['weight']) for c in choices)
        total=sum(c['weight'] for c in choices);before=0
        for c in choices:
            if c['weight']>0:rows.append(['random',values,weights,(before+c['weight']/2)/total,c['value']])
            before+=c['weight']
        rows.extend([['random','100,20,30','0,1,3',0,20],['random','100,20,30','0,1,3',.25,30]])
    table=output/'native.tsv'
    table.write_text('\n'.join('\t'.join(str(v).lower() for v in row) for row in rows)+'\n')
    harness=output/'CheckFiringInput.java'
    harness.write_text('''import java.nio.file.*;
import java.lang.reflect.*;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationFiringInput;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeAnimationRandomInput;
public class CheckFiringInput {
 static float f(String x) { return Float.parseFloat(x); }
 static boolean b(String x) { return Boolean.parseBoolean(x); }
 static void set(Object o,String name,Object value)throws Exception { Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);f.set(o,value); }
 static void same(float a,float b) { if(Float.floatToIntBits(a)!=Float.floatToIntBits(b))throw new AssertionError(a+" != "+b); }
 static float[] floats(String text) { String[] s=text.split(",");float[] r=new float[s.length];for(int i=0;i<r.length;i++)r[i]=f(s[i]);return r; }
 public static void main(String[] args)throws Exception {
  int n=0;
  for(String line:Files.readAllLines(Path.of(args[0]))) {
   String[] r=line.split("\\t");
   switch(r[0]) {
    case "gate" -> { var g=NativeAnimationFiringInput.gate(f(r[1]),f(r[2]),Integer.parseInt(r[3]),b(r[4]));if(g.releaseAllowed()!=b(r[5])||g.stop()!=b(r[6]))throw new AssertionError(line); }
    case "interval" -> same(NativeAnimationFiringInput.interval(f(r[1])),f(r[2]));
    case "random" -> { var x=new NativeAnimationRandomInput(floats(r[1]),floats(r[2]));same(x.onEvent(()->Double.parseDouble(r[3])),f(r[4]));same(x.value(),f(r[4]));same(x.value(),f(r[4])); }
    case "shot" -> {
     var p=new NativeAnimationFiringInput.Providers(f(r[1]),f(r[2]),f(r[7]),.1f,0f);
     var x=new NativeAnimationFiringInput();x.beginUpdate(0,b(r[4]),false,p);
     set(x,"phase",1);set(x,"successfulShots",Integer.parseInt(r[3])-1);
     x.confirmedShot(Integer.parseInt(r[6]),b(r[5]),p);
     if((x.phase()!=1)!=b(r[8])||x.effectiveTrigger()!=b(r[9]))throw new AssertionError(line);
     if(!b(r[8]))same(x.remainingSeconds(),f(r[10]));
     same(x.value(),1f);same(x.value(),1f);x.endUpdate();
     if(b(r[8]))same(x.value(),0f);
    }
    default -> throw new AssertionError(line);
   }
   n++;
  }
  // MC scheduling boundary: no finite guessed ON interval for automatic fire.
  var p=new NativeAnimationFiringInput.Providers(0,0,10,.2f,.05f);
  var x=new NativeAnimationFiringInput();x.beginUpdate(0,true,false,p);x.confirmedShot(0,false,p);x.endUpdate();
  x.beginUpdate(10,true,false,p);same(x.value(),1);x.endUpdate();
  x.beginUpdate(0,false,false,p);same(x.value(),0);if(x.phase()!=2)throw new AssertionError();x.endUpdate();
  x.beginUpdate(.25f,false,false,p);if(x.phase()!=0||x.successfulShots()!=0)throw new AssertionError();x.endUpdate();
  System.out.println("PASS "+n+" native/source fixtures and MC boundary lifecycle");
 }
}
''')
    source=Path(__file__).resolve().parents[2]/'src/main/java/com/atlanticpho/destiny2mod/client/animation/statemachine/NativeAnimationFiringInput.java'
    random_java=source.with_name('NativeAnimationRandomInput.java')
    subprocess.run([str(Path(java_home)/'bin/javac.exe'),'-d',str(output),str(source),str(random_java),str(harness)],check=True)
    result=subprocess.run([str(Path(java_home)/'bin/java.exe'),'-cp',str(output),'CheckFiringInput',str(table)],check=True,capture_output=True,text=True)
    print(result.stdout.strip())
    (output/'result.json').write_text(json.dumps(dict(native_fixture_count=native_count,random_source_fixture_count=len(rows)-native_count,passed=True,
        native_image_sha256=report['image_sha256'],full_native_scheduler=False,mc_in_game_verified=False),indent=2)+'\n')


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--native',required=True);p.add_argument('--java-home',required=True);p.add_argument('--output',required=True)
    p.add_argument('--random-source')
    a=p.parse_args();check(a.native,a.java_home,a.output,a.random_source)
