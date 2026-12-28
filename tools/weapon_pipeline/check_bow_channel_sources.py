"""Original bow channel Floor/Spline4/Spline8 arithmetic versus original VM.

This recovers expressions, not native getter meanings. It does not enable the
arrow material or substitute a value for selectors7/8/9 of owner80802CE8.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import argparse
import itertools
import random
import sys
import os
import json
import shutil
import subprocess
from pathlib import Path
import numpy as np
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0,'E:/A1/fallen/blockbench_native_animation/recipe')
from check_hud_graphics_native import NativeVm,ADAPTER,IMAGE_SHA
from source_object_channels import load
from source_material_object_scope import source_objects
from source_motion import write,sha
from reticle_material import evaluate


def float32(node,inputs):
    """Original SIMD operation boundaries; do not promote steep curves to f64."""
    op=node['op']
    if op=='constant':return np.asarray(node['value'],'f4')
    if op=='input':return np.asarray(inputs[node['key']],'f4')
    if op in ('add','subtract','multiply'):
        a,b=[float32(x,inputs) for x in node['args']]
        return {'add':np.add,'subtract':np.subtract,'multiply':np.multiply}[op](a,b,dtype=np.float32)
    a=float32(node['arg'],inputs)
    if op=='swizzle':return a[node['components']]
    if op=='floor':return np.floor(a).astype('f4')
    if op=='saturate':return np.clip(a,0,1)
    if op=='spline8':
        rows=node['constants'];offset=4 if a[0]>=rows[9][0] else 0
        return float32(dict(op='spline4',constants=rows[offset:offset+4]+[rows[9 if offset else 8]],
                            arg=dict(op='constant',value=a.tolist())),inputs)
    if op=='spline4':
        c3,c2,c1,c0,thresholds=np.asarray(node['constants'],'f4');step=a>=thresholds
        active=np.concatenate((np.logical_xor(step[:-1],step[1:]),step[-1:]))
        # Original 3B9A97 handler forms x*x separately, then folds the
        # selected SIMD lanes with XOR. Horner reassociation changes f32
        # rounding on the steep 07AA2D14 source curves.
        polynomial=(c3*a+c2)*(a*a)+(c1*a+c0)
        selected=np.where(active,polynomial,np.float32(0))
        total=np.bitwise_xor.reduce(selected.view('u4')).view('f4')
        return np.full(4,total,dtype='f4')
    raise ValueError('Unsupported original float32 arithmetic '+op)


def program(channel):
    code=bytes.fromhex(channel['bytecode']);instructions=[];at=0
    while at<len(code):
        op=code[at];instructions.append(dict(offset=at,opcode=op))
        at+=2 if op in (0x42,0x4a,0x4c,0x29,0x45,0x46) else 1
    if at!=len(code):raise ValueError('Truncated source channel program')
    return dict(bytecode=list(code),instructions=instructions,constants=channel['constants'],inputs=[dict(hash=k) for k in channel['inputs']])


def java_fixture(cases,out):
    """Compile the current production Expression verbatim, without Minecraft."""
    out=_project_path(Path(out));src=out/'source';src.mkdir(parents=True,exist_ok=True)
    original=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeObjectChannels.java')
    expression=original.read_text().split('    public static final class Expression {',1)[1].split('    public static final class Interpolation',1)[0]
    support='''import java.util.*;
class NativeObjectChannels { public static final class Expression {'''+expression+'''
private static void vector(float[] v){if(v==null||v.length!=4)throw new IllegalArgumentException("Object vector");for(float f:v)if(!Float.isFinite(f))throw new IllegalArgumentException("Object nonfinite");}}
'''
    (src/'NativeObjectChannels.java').write_text(support,encoding='utf8')
    write(out/'fixture.json',cases)
    (src/'NativeChannelProbe.java').write_text('''import com.google.gson.*;import java.nio.file.*;import java.util.*;
public class NativeChannelProbe{
public static void main(String[] args)throws Exception{
Gson gson=new Gson();JsonArray cases=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonArray();int count=0,rejected=0;
for(var element:cases){JsonObject sample=element.getAsJsonObject();
 NativeObjectChannels.Expression e=gson.fromJson(sample.get("expression"),NativeObjectChannels.Expression.class);Map<String,float[]> inputs=new HashMap<>();
 for(var row:sample.getAsJsonObject("inputs").entrySet())inputs.put(row.getKey(),gson.fromJson(row.getValue(),float[].class));e.validate(inputs.keySet(),0);
 try{float[] actual=e.evaluate(inputs);if(sample.get("reject_nonfinite").getAsBoolean())throw new AssertionError("Nonfinite original XOR result was admitted");
  float[] expected=gson.fromJson(sample.get("expected"),float[].class);for(int i=0;i<4;i++)if(Float.floatToRawIntBits(actual[i])!=Float.floatToRawIntBits(expected[i]))throw new AssertionError("Original VM / production Expression differs at case "+count+" lane "+i+": "+actual[i]+" / "+expected[i]);
 }catch(IllegalArgumentException error){if(!sample.get("reject_nonfinite").getAsBoolean())throw error;rejected++;}count++;
}
System.out.println("{\\"status\\":\\"passed\\",\\"cases\\":"+count+",\\"nonfinite_source_vectors_rejected\\":"+rejected+",\\"maximum_error\\":0}");
}}
''',encoding='utf8')
    gson=next(_project_path(Path('C:/Users/Administrator/.gradle/caches/modules-2/files-2.1/com.google.code.gson/gson')).rglob('gson-*.jar'))
    classes=out/'classes';classes.mkdir(exist_ok=True)
    compiled=subprocess.run([shutil.which('javac'),'-cp',str(gson),'-d',str(classes),*[str(p) for p in src.glob('*.java')]],capture_output=True,text=True)
    if compiled.returncode:raise RuntimeError(compiled.stderr)
    ran=subprocess.run([shutil.which('java'),'-cp',str(classes)+os.pathsep+str(gson),'NativeChannelProbe',str(out/'fixture.json')],capture_output=True,text=True)
    if ran.returncode:raise RuntimeError(ran.stderr)
    result=json.loads(ran.stdout);result['verbatim_production_expression_sha256']=sha(expression.encode());return result


def run(root,out,image):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    root=_project_path(Path(root));graph=next(g for g in load(root) if '07AA2D14' in g['channels']);vm=NativeVm(image)
    # Latest Floor0x1a has the audited old layout's Floor0x17. Direct signed
    # input probes below execute its unmodified original handler.
    ADAPTER[0x1a]=0x17;rng=random.Random(20261008);floors=[];fixtures=[]
    row=dict(bytecode=[0x4a,0,0x1a,0x4c,0],instructions=[dict(offset=0,opcode=0x4a),dict(offset=2,opcode=0x1a),dict(offset=3,opcode=0x4c)],constants=[],inputs=[dict(hash='value')])
    for value in [[-1.25,.3,.999,1.2]]+[[rng.uniform(-100,100) for _ in range(4)] for _ in range(128)]:
        actual=vm.run(row,{'value':value});expected=np.floor(np.asarray(value,'f4'))
        if not np.array_equal(actual,expected):raise AssertionError('Original Floor handler mismatch')
        floors.append(dict(value=value,original=list(actual)))
        fixtures.append(dict(expression=dict(op='floor',arg=dict(op='input',kind='object_channel',key='value')),inputs={'value':value},expected=list(actual),reject_nonfinite=False))
    # Probe the actual handlers with non-uniform lanes too: a uniform charge
    # sweep cannot establish vector lane selection or XOR folding behavior.
    def curve_nodes(node):
        if node['op'] in ('spline4','spline8'):yield node
        if 'arg' in node:yield from curve_nodes(node['arg'])
        for child in node.get('args',[]):yield from curve_nodes(child)
    curve_cases=[]
    for key in ('D9ED22AC','07AA2D14'):
        for curve in curve_nodes(graph['channels'][key]['expression']):
            op=0x45 if curve['op']=='spline4' else 0x46
            direct=dict(bytecode=[0x4a,0,op,0,0x4c,0],instructions=[dict(offset=0,opcode=0x4a),dict(offset=2,opcode=op),dict(offset=4,opcode=0x4c)],constants=curve['constants'],inputs=[dict(hash='value')])
            expression=dict(curve,arg=dict(op='input',kind='object_channel',key='value'))
            values=[[rng.uniform(-1,2) for _ in range(4)] for _ in range(129)]
            for value in values:
                expected=vm.run(direct,{'value':value});actual=float32(expression,{'value':value})
                original_bits=np.asarray(expected,'f4').view('u4');actual_bits=actual.view('u4')
                # NativeVm marshals its float return through Python doubles,
                # which quiets a signalling NaN. Only finite result bits and
                # NaN classification can be compared through that boundary.
                comparable=np.isfinite(actual)
                if not (np.array_equal(original_bits[comparable],actual_bits[comparable]) and
                        np.array_equal(np.isnan(expected),np.isnan(actual)) and
                        np.array_equal(np.isinf(expected),np.isinf(actual))):
                    raise AssertionError(('Native non-uniform curve mismatch',key,curve['op'],value,original_bits,actual_bits))
                # Non-uniform lanes can form nonfinite raw XOR results. They
                # prove instruction bits only and are never runtime inputs.
                curve_cases.append(dict(channel=key,operator=curve['op'],value=value,original_python_float_bits=original_bits.tolist(),all_finite=bool(np.isfinite(actual).all()),maximum_error=0))
                fixtures.append(dict(expression=expression,inputs={'value':value},expected=list(expected) if np.isfinite(expected).all() else [],reject_nonfinite=not bool(np.isfinite(expected).all())))
    cases=[]
    for key in ('D9ED22AC','07AA2D14'):
        channel=graph['channels'][key]
        if channel['status']!='decoded':raise AssertionError('Original bow expression remains undecoded')
        row=program(channel);inputs=channel['inputs']
        points=([0,.01,.25,.5,.75,.88333,.94,.999,1] if key=='D9ED22AC' else [0,.25,.5,.75,1])
        for values in itertools.product(points,repeat=len(inputs)):
            supplied={k:[float(np.float32(v))]*4 for k,v in zip(inputs,values)}
            expected=vm.run(row,supplied);promoted=evaluate(channel['expression'],supplied);actual=float32(channel['expression'],supplied)
            error=float(abs(np.asarray(expected)-actual).max())
            cases.append(dict(channel=key,inputs=supplied,source_expression=actual.tolist(),original_vm=list(expected),maximum_error=error,
                unrounded_float64_maximum_error=float(abs(np.asarray(expected)-promoted).max())))
            fixtures.append(dict(expression=channel['expression'],inputs=supplied,expected=list(expected),reject_nonfinite=False))
    maximum=max(c['maximum_error'] for c in cases);objects,selection=source_objects(root)
    leaf_inventory=[]
    for key in ('8C2B3422','F7B1BF03','E0DE5647'):
        occurrences=[]
        for obj in objects:
            if key in obj['channels']:
                c=obj['channels'][key]
                occurrences.append(dict(owner=obj['owner'],component=obj['component'],sha256=obj['sha256'],status=c['status'],inputs=c.get('inputs',[])))
        leaf_inventory.append(dict(channel=key,occurrences=occurrences))
    result=dict(status='passed' if maximum<1e-5 else 'failed',cases=cases,maximum_error=maximum,absolute_tolerance=1e-5,
        direct_original_floor_cases=len(floors),floor_cases=floors,direct_original_vector_curve_cases=len(curve_cases),vector_curve_cases=curve_cases,
        source_graph_component=graph['component'],source_graph_sha256=graph['sha256'],
        original_native_vm_sha256=IMAGE_SHA,native_vm_build='SK2999',latest_native_executable_verified=False,
        source_expressions={k:graph['channels'][k] for k in ('D9ED22AC','07AA2D14')},selected_art_selection=selection,
        native_leaf_inventory=leaf_inventory,native_getters_recovered=False,arrow_material_enabled=False,scope=__doc__)
    result['unrounded_float64_maximum_error']=max(c['unrounded_float64_maximum_error'] for c in cases)
    result['numeric_adapter']='Original float32 SIMD arithmetic boundaries retained; float64 steep-curve error is reported, not admitted as native precision'
    result['actual_java']=java_fixture(fixtures,_project_path(Path(out)).with_suffix('')/'java')
    write(out,result);print(result['status'],len(cases),maximum)
    if maximum>=1e-5:raise AssertionError('Native bow channel arithmetic differs')
    return result


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root');p.add_argument('--out',required=True)
    p.add_argument('--image',default='E:/A1/fallen/blockbench_native_animation/research/old_executable_synthetic_image.bin')
    a=p.parse_args();run(a.root,a.out,a.image)
