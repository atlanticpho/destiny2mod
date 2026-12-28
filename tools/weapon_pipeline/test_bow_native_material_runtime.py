"""Compile production State verbatim and verify shared-DAG render refresh.

Minecraft ownership/events are checked separately in the client fixture. This
test catches a stable shared predecessor being mistaken for a feedback cycle.
"""
import argparse
import os
import shutil
import subprocess
from pathlib import Path
from source_motion import write,sha

ROOT=Path(__file__).resolve().parents[2]


def run(out):
    out=Path(out);out.mkdir(parents=True,exist_ok=True)
    original=(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeObjectChannels.java').read_text()
    expression=original.split('    public static final class Expression {',1)[1].split('    public static final class Interpolation',1)[0]
    state=original.split('    public static final class State {',1)[1].split('    private static ItemStack owner',1)[0]
    support='''import java.util.*;class NativeObjectChannels {
public static final class Expression {'''+expression+'''
public static final class Channel {int index;String hash;Expression expression;Interpolation interpolation;}
public static final class Interpolation {float[] initial;float rise,fall;com.google.gson.JsonObject spec;}
public static final class Graph {Channel[] channels;NativeBowMaterialInputs.Profile bow_charge;Object spin_input;NativeActorMaterialInputs.Profile actor_direction;NativeScalarMaterialInputs.Profile scalar_initialization;}
public static final class State {'''+state+'''
public static float[] splat(float f){return new float[]{f,f,f,f};}
private static void vector(float[]v){for(float f:v)if(!Float.isFinite(f))throw new IllegalArgumentException();}}
'''
    (out/'NativeObjectChannels.java').write_text(support)
    bow=(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeBowMaterialInputs.java').read_text().replace('package com.atlanticpho.destiny2mod.client.render;','')
    (out/'NativeBowMaterialInputs.java').write_text(bow)
    actor=(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeActorMaterialInputs.java').read_text().replace('package com.atlanticpho.destiny2mod.client.render;','')
    (out/'NativeActorMaterialInputs.java').write_text(actor)
    scalar=(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeScalarMaterialInputs.java').read_text().replace('package com.atlanticpho.destiny2mod.client.render;','')
    (out/'NativeScalarMaterialInputs.java').write_text(scalar)
    (out/'NativeParameterInterpolation.java').write_text('''package com.atlanticpho.destiny2mod.client.animation.statemachine;
public class NativeParameterInterpolation {public static class Spec{public Spec(com.google.gson.JsonObject o){}}public record Result(float[] value,float[] velocity){}public static Result step(Spec s,float[]a,float[]b,float d,float[]v){return new Result(b,v);}}''')
    (out/'Probe.java').write_text('''import java.util.*;public class Probe{
static NativeObjectChannels.Expression input(String k){var e=new NativeObjectChannels.Expression();e.op="input";e.kind="object_channel";e.key=k;return e;}
static NativeObjectChannels.Expression add(String a,String b){var e=new NativeObjectChannels.Expression();e.op="add";e.args=new NativeObjectChannels.Expression[]{input(a),input(b)};return e;}
static NativeObjectChannels.Channel row(String k,NativeObjectChannels.Expression e){var c=new NativeObjectChannels.Channel();c.hash=k;c.expression=e;return c;}
static void eq(float a,float b){if(a!=b)throw new AssertionError(a+" != "+b);}
public static void main(String[]args){var p=new NativeBowMaterialInputs.Profile();p.hold_seconds=7;p.charge_default_seconds=1;
var constant=new NativeObjectChannels.Expression();constant.op="constant";constant.value=new float[]{1,1,1,1};
var stableA=row("STABLE_A",constant);var stableB=row("STABLE_B",input("STABLE_A"));var liveA=row("LIVE_A",add("STABLE_B","7AA347DD"));var liveB=row("LIVE_B",add("STABLE_B","LIVE_A"));
var feedback=row("FEEDBACK",add("FEEDBACK","7AA347DD"));var interpolated=row("INTERPOLATED",input("7AA347DD"));interpolated.interpolation=new NativeObjectChannels.Interpolation();interpolated.interpolation.initial=new float[4];interpolated.interpolation.rise=1;interpolated.interpolation.fall=1;
var graph=new NativeObjectChannels.Graph();graph.bow_charge=p;graph.channels=new NativeObjectChannels.Channel[]{stableA,stableB,liveA,liveB,feedback,interpolated};var state=new NativeObjectChannels.State(graph);
state.step(0,0f,.1f,.1f,0,0,0,new NativeBowMaterialInputs.Sample(3,.1f,1));
for(float elapsed:new float[]{.25f,.5f,.75f,1}){var v=state.renderBow(new NativeBowMaterialInputs.Sample(3,elapsed,1));eq(v.get("LIVE_A")[0],1+elapsed);eq(v.get("LIVE_B")[0],2+elapsed);eq(v.get("FEEDBACK")[0],.1f);eq(v.get("INTERPOLATED")[0],.1f);}
var hold=state.renderBow(NativeBowMaterialInputs.held(p,4.5f,1));eq(hold.get("8C2B3422")[0],.5f);eq(hold.get("F7B1BF03")[0],0);
var over=state.renderBow(NativeBowMaterialInputs.held(p,8.01f,1));eq(over.get("8C2B3422")[0],0);eq(over.get("F7B1BF03")[0],1);
var cancel=state.renderBow(new NativeBowMaterialInputs.Sample(8,.2f,1));eq(cancel.get("E0DE5647")[0],1);eq(cancel.get("8C2B3422")[0],0);eq(cancel.get("F7B1BF03")[0],0);
var cleared=state.renderBow(null);eq(cleared.get("E0DE5647")[0],0);eq(cleared.get("7AA347DD")[0],0);
// An actor-only graph also refreshes the original stateless aliases between
// ticks. The direction remains a vector; neither pitch nor its zero upper
// lanes may be replaced with a scalar splat.
var actorGraph=new NativeObjectChannels.Graph();actorGraph.actor_direction=new NativeActorMaterialInputs.Profile();
var look=row("LOOK",input("50BC8D0A"));var lookA=row("LOOK_A",add("STABLE_B","LOOK"));var lookB=row("LOOK_B",add("STABLE_B","LOOK_A"));
var lookFeedback=row("LOOK_FEEDBACK",add("LOOK_FEEDBACK","50BC8D0A"));
var lookInterpolated=row("LOOK_INTERPOLATED",input("50BC8D0A"));lookInterpolated.interpolation=new NativeObjectChannels.Interpolation();lookInterpolated.interpolation.initial=new float[4];lookInterpolated.interpolation.rise=1;lookInterpolated.interpolation.fall=1;
actorGraph.channels=new NativeObjectChannels.Channel[]{stableA,stableB,look,lookA,lookB,lookFeedback,lookInterpolated};var actorState=new NativeObjectChannels.State(actorGraph);
actorState.actorDirection(new float[4]);actorState.step(0,false,.1f);
for(double yaw:new double[]{-.8,-.4,0,.4,.8}){var direction=NativeActorMaterialInputs.fromMinecraft(Math.sin(yaw),.25,-Math.cos(yaw));actorState.actorDirection(direction);var v=actorState.renderBow(null);for(int lane=0;lane<4;lane++){eq(v.get("50BC8D0A")[lane],direction[lane]);eq(v.get("LOOK")[lane],direction[lane]);eq(v.get("LOOK_A")[lane],1+direction[lane]);eq(v.get("LOOK_B")[lane],2+direction[lane]);eq(v.get("LOOK_FEEDBACK")[lane],0);eq(v.get("LOOK_INTERPOLATED")[lane],0);}}
// Authored defaults initialize exactly once. Publishing a same-instance
// source scalar persists across both render-only and fixed-clock updates.
var scalarGraph=new NativeObjectChannels.Graph();var scalarProfile=new NativeScalarMaterialInputs.Profile();scalarProfile.minimum=-100;scalarProfile.maximum=100;
var property=new NativeScalarMaterialInputs.Property();property.hash="8B1CAF28";property.initial_value=.25f;scalarProfile.properties=new NativeScalarMaterialInputs.Property[]{property};scalarGraph.scalar_initialization=scalarProfile;
scalarGraph.channels=new NativeObjectChannels.Channel[]{row("8B1CAF28",null),row("SCALAR_CHILD",input("8B1CAF28"))};var scalarState=new NativeObjectChannels.State(scalarGraph);
eq(scalarState.step(0,false,.1f).get("SCALAR_CHILD")[0],.25f);
if(scalarState.publishScalar("NOT_OWNED",1))throw new AssertionError("Unknown scalar accepted");
if(!scalarState.publishScalar("8B1CAF28",.75f))throw new AssertionError("Owned scalar rejected");eq(scalarState.renderBow(null).get("SCALAR_CHILD")[0],.75f);
for(int frame=0;frame<5;frame++){eq(scalarState.step(0,false,.1f).get("SCALAR_CHILD")[0],.75f);eq(scalarState.renderBow(null).get("8B1CAF28")[0],.75f);}
scalarState.publishScalar("8B1CAF28",200);eq(scalarState.renderBow(null).get("SCALAR_CHILD")[0],100);scalarState.publishScalar("8B1CAF28",-200);eq(scalarState.step(0,false,.1f).get("SCALAR_CHILD")[0],-100);
eq(new NativeObjectChannels.State(scalarGraph).step(0,false,.1f).get("SCALAR_CHILD")[0],.25f);
System.out.println("BOW_NATIVE_RENDER_DAG passed shared DAG, actor vector, hold/cancel, authored scalar initialization and persistent bounded publication");}}
''')
    gson=next(Path('C:/Users/Administrator/.gradle/caches/modules-2/files-2.1/com.google.code.gson/gson').rglob('gson-*.jar'))
    classes=out/'classes';classes.mkdir(exist_ok=True)
    compiled=subprocess.run([shutil.which('javac'),'-cp',str(gson),'-d',str(classes),*[str(p) for p in out.glob('*.java')]],capture_output=True,text=True)
    if compiled.returncode:raise RuntimeError(compiled.stderr)
    result=subprocess.run([shutil.which('java'),'-cp',str(classes)+os.pathsep+str(gson),'Probe'],capture_output=True,text=True)
    if result.returncode:raise RuntimeError(result.stderr)
    report=dict(status='passed',production_expression_sha256=sha(expression.encode()),production_state_sha256=sha(state.encode()),stdout=result.stdout,
        shared_dag_refreshed_each_render=True,feedback_not_advanced=True,interpolation_not_advanced=True,
        hold_overdraw_cancel_clear=True,actor_direction_shared_dag_refreshed=True,actor_direction_vector_preserved=True,
        scalar_initialization_once_and_persistent_publication=True,scalar_reset_owned_by_state_instance=True,
        interpolation_spec_stub_unused=True,minecraft_lifecycle_execution_verified=False)
    write(out/'report.json',report);print(result.stdout.strip());return report


if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('--out',required=True);a=p.parse_args();run(a.out)
