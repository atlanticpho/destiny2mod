"""Execute production State and observation methods with equipment-only ports.

The real client fixture separately proves sample/sampleHeld, server acquisition
and material draws. Here no timing/target-count/last-consumer logic is recreated.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse
import os
import subprocess
from source_motion import read,write,sha
from test_bow_native_material_runtime import run as shared_state

ROOT=_project_path(Path(__file__)).resolve().parents[2]
JAVA=_project_path(Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot'))


def run(out):
    out=_project_path(Path(out));base=out/'shared';shared_state(base)
    for p in base.glob('*.java'):(out/p.name).write_text(p.read_text())
    original=(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeObjectChannels.java')).read_text()
    observer=original[original.index('    private record Consumed'):original.index('    @net.neoforged.fml.common.EventBusSubscriber',original.index('    private record Consumed'))]
    methods=original[original.index('    public static Map<String,float[]> renderSnapshot'):original.index('    private static float charge(',original.index('    public static Map<String,float[]> renderSnapshot'))]
    support='import net.minecraft.world.item.ItemStack;'+(out/'NativeObjectChannels.java').read_text();at=support.rfind('}')
    support=support[:at]+observer+methods+'''
    static void receipt(net.minecraft.world.entity.LivingEntity e,net.minecraft.world.item.ItemStack s,Map<String,float[]> v,State state,String route){consumed(e,s,v,state,route);}
'''+support[at:]
    (out/'NativeObjectChannels.java').write_text(support)
    def port(name,text):
        path=out/(name.replace('.','/')+'.java');path.parent.mkdir(parents=True,exist_ok=True);path.write_text(text)
    port('net.minecraft.world.item.ItemStack','''package net.minecraft.world.item;public class ItemStack{public String id;public ItemStack(String id){this.id=id;}}''')
    port('net.minecraft.world.entity.LivingEntity','''package net.minecraft.world.entity;public class LivingEntity{public Object world=new Object();public int slot;public Object level(){return world;}}''')
    (out/'NativeWeaponInstance.java').write_text('''import net.minecraft.world.entity.LivingEntity;import net.minecraft.world.item.ItemStack;
class NativeWeaponInstance{static boolean same(ItemStack a,ItemStack b){return a!=null&&b!=null&&a.id.equals(b.id);}static int slot(LivingEntity e){return e.slot;}}''')
    (out/'RocketProbe.java').write_text('''import java.util.*;import java.nio.file.*;import com.google.gson.*;
import net.minecraft.world.entity.LivingEntity;import net.minecraft.world.item.ItemStack;
public class RocketProbe{
static int checks;static void check(boolean yes,String why){checks++;if(!yes)throw new AssertionError(why);}
public static void main(String[]args)throws Exception{
 var doc=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();var graph=new Gson().fromJson(doc.get("object_graph"),NativeObjectChannels.Graph.class);
 for(int count:new int[]{0,1,6}){var state=new NativeObjectChannels.State(graph);var value=state.step(1,0f,1f/60,0,1,0,count==0?0:1,null,0,count);
  check(value.get("7B8F8685")[0]==count,"native marked target count");check(value.get("CF0637C7")[0]==(count==0?0:1+count),"original targeting+count graph");}
 var state=new NativeObjectChannels.State(graph);var shot=state.step(1,1f,1f/60,0,1,0,0,null,0,0);var end=state.step(1,0f,1f/60,0,1,0,0,null,0,0);
 check(state.steps()==2&&state.firingSteps()==1&&end.get("59E4FF8D")[0]==0,"fixed steps receipt does not extend actual raw leaf");
 var e=new LivingEntity();var stack=new ItemStack("eyes-A");
 NativeObjectChannels.receipt(e,stack,shot,state,"local");NativeObjectChannels.receipt(e,stack,end,state,"held");
 check(NativeObjectChannels.renderSnapshot(e,stack).get("59E4FF8D")[0]==0,"held after local is last actual consumer");
 check(NativeObjectChannels.renderConsumptionSnapshot(e,stack).get("route").equals("held"),"held receipt route");
 NativeObjectChannels.receipt(e,stack,shot,state,"local");check(NativeObjectChannels.renderSnapshot(e,stack).get("59E4FF8D")[0]==1,"local after held is last actual consumer");
 var copy=NativeObjectChannels.renderSnapshot(e,stack);copy.get("59E4FF8D")[0]=99;check(shot.get("59E4FF8D")[0]==1,"observer cannot mutate consumer vectors");
 check(NativeObjectChannels.renderSnapshot(e,new ItemStack("eyes-B")).isEmpty(),"other instance has no consumed values");
 e.slot=1;check(NativeObjectChannels.renderSnapshot(e,stack).isEmpty(),"slot change invalidates receipt");e.slot=0;
 e.world=new Object();check(NativeObjectChannels.renderConsumptionSnapshot(e,stack).isEmpty(),"world change invalidates receipt");
 System.out.println("ROCKET_OBJECT_RUNTIME_OK "+checks);}}
''')
    gson=next(_project_path(Path('C:/Users/Administrator/.gradle/caches/modules-2/files-2.1/com.google.code.gson/gson')).rglob('gson-*.jar'))
    classes=out/'classes'
    files=[p for p in out.rglob('*.java') if not p.is_relative_to(base)]
    subprocess.run([str(JAVA/'bin/javac.exe'),'-cp',str(gson),'-d',str(classes),*map(str,files)],check=True)
    result=subprocess.run([str(JAVA/'bin/java.exe'),'-Ddestiny2mod.sourceWeaponClientSmoke=true','-cp',str(classes)+os.pathsep+str(gson),'RocketProbe',str(_project_path(ROOT/'src/main/resources/assets/destiny2_gunpack/native/weapon_2399110176_lens.json'))],check=True,capture_output=True,text=True)
    report=dict(status='PASS',stdout=result.stdout,observer_sha256=sha((observer+methods).encode()),
        actual_client=False,ports='equipment identity, slot and world only',native_count_cases=[0,1,6],
        actual_original_graph=True,low_fps_receipt_does_not_extend_raw_firing=True)
    write(out/'rocket-report.json',report);print(result.stdout.strip());return report


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,default=_project_path(ROOT/'build/eyes-lock-20261010/object-runtime'));a=p.parse_args();run(a.out)
