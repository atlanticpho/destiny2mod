"""Verbatim production object/time expressions against current native VM bits."""
import argparse
import os
import shutil
import subprocess
from pathlib import Path
from source_motion import write,sha
ROOT=Path(__file__).resolve().parents[2]


def run(fixtures,out):
    out=Path(out);out.mkdir(parents=True,exist_ok=True)
    objects=ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeObjectChannels.java'
    source=objects.read_text();expression=source.split('    public static final class Expression {',1)[1].split('    public static final class Interpolation',1)[0]
    (out/'NativeObjectChannels.java').write_text('import java.util.*;class NativeObjectChannels{public static final class Expression{'+expression+'private static void vector(float[]v){if(v==null||v.length!=4)throw new IllegalArgumentException();for(float f:v)if(!Float.isFinite(f))throw new IllegalArgumentException();}}')
    material=ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeMaterialTime.java'
    (out/'NativeMaterialTime.java').write_text(material.read_text().replace('package com.atlanticpho.destiny2mod.client.render;',''))
    (out/'Probe.java').write_text('''import com.google.gson.*;import java.util.*;import java.nio.file.*;public class Probe{
public static void main(String[]a)throws Exception{var gson=new Gson();var root=JsonParser.parseString(Files.readString(Path.of(a[0]))).getAsJsonObject();int n=0;
for(var item:root.getAsJsonArray("cases")){var row=item.getAsJsonObject();var expression=row.get("expression");Map<String,float[]>inputs=new HashMap<>();for(var e:row.getAsJsonObject("inputs").entrySet())inputs.put(e.getKey(),gson.fromJson(e.getValue(),float[].class));
var obj=gson.fromJson(expression,NativeObjectChannels.Expression.class);obj.validate(inputs.keySet(),0);var ov=obj.evaluate(inputs);
var mat=gson.fromJson(expression,NativeMaterialTime.Expression.class);mat.validate(0,inputs.keySet());var mv=mat.evaluate(0,0,inputs);
var bits=row.getAsJsonArray("expected_bits");for(int i=0;i<4;i++)for(float[]v:new float[][]{ov,mv})if(Integer.toUnsignedLong(Float.floatToRawIntBits(v[i]))!=bits.get(i).getAsLong())throw new AssertionError("fixture "+n+" lane "+i+": "+v[i]+" expectedBits "+bits.get(i));n++;}
System.out.println("BOW_CURRENT_PRODUCTION_EXPRESSION passed "+n+" cases x object/time x 4 f32 lanes");}}
''')
    gson=next(Path('C:/Users/Administrator/.gradle/caches/modules-2/files-2.1/com.google.code.gson/gson').rglob('gson-*.jar'))
    classes=out/'classes';classes.mkdir(exist_ok=True)
    result=subprocess.run([shutil.which('javac'),'-cp',str(gson),'-d',str(classes),*[str(p)for p in out.glob('*.java')]],capture_output=True,text=True)
    if result.returncode:raise RuntimeError(result.stderr)
    result=subprocess.run([shutil.which('java'),'-cp',str(classes)+os.pathsep+str(gson),'Probe',str(fixtures)],capture_output=True,text=True)
    if result.returncode:raise RuntimeError(result.stderr)
    report=dict(status='passed',fixtures_sha256=sha(Path(fixtures).read_bytes()),production_object_expression_sha256=sha(expression.encode()),production_material_time_sha256=sha(material.read_bytes()),stdout=result.stdout)
    write(out/'report.json',report);print(result.stdout.strip());return report


if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('fixtures');p.add_argument('--out',required=True);a=p.parse_args();run(a.fixtures,a.out)
