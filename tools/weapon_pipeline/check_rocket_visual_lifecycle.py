"""Execute the production client feedback cache with minimal game/packet ports.

The ports supply equipment, entity liveness and time. They do not implement the
cache, expiry, target filtering or missile pulse behavior under test.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse
import json
import subprocess

ROOT = _project_path(Path(__file__)).resolve().parents[2]
PACKAGE = 'com.atlanticpho.destiny2mod'


def run(out, java):
    out = _project_path(Path(out)); ports = out / 'ports'; classes = out / 'classes'
    def source(name, text):
        path = ports / (name.replace('.', '/') + '.java')
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(text, encoding='utf-8')
    source('net.minecraft.world.item.ItemStack', '''package net.minecraft.world.item;
public final class ItemStack { public final String id; public boolean tracking=true;
 public ItemStack(String id){this.id=id;} }''')
    source('net.minecraft.world.entity.LivingEntity', '''package net.minecraft.world.entity;
import net.minecraft.world.item.ItemStack; import net.minecraft.client.Minecraft.Level;
public class LivingEntity {public java.util.UUID uuid=java.util.UUID.randomUUID(); public java.util.UUID getUUID(){return uuid;} public int id,slot; public boolean alive=true,removed; public ItemStack held; public Level world;
 public int getId(){return id;} public boolean isAlive(){return alive;} public boolean isRemoved(){return removed;}
 public ItemStack getMainHandItem(){return held;} public Level level(){return world;} }''')
    source('net.minecraft.client.Minecraft', '''package net.minecraft.client;
import java.util.*; import net.minecraft.world.entity.LivingEntity;
public final class Minecraft { private static final Minecraft INSTANCE=new Minecraft(); public Level level;
 public static Minecraft getInstance(){return INSTANCE;}
 public static final class Level {public long time;public Map<Integer,LivingEntity> entities=new HashMap<>();
  public LivingEntity getEntity(int id){return entities.get(id);} public long getGameTime(){return time;}} }''')
    source(PACKAGE + '.combat.ShotContext', f'''package {PACKAGE}.combat;
import net.minecraft.world.item.ItemStack; public final class ShotContext {{public static String weaponId(ItemStack stack){{return stack.id;}}}}''')
    source(PACKAGE + '.combat.SourceRocketTrackingProfile', f'''package {PACKAGE}.combat;
import net.minecraft.world.item.ItemStack; public final class SourceRocketTrackingProfile {{
 public static class Encoding {{public float inactive=0,acquiring=.5f,acquired=1;}}
 public Encoding targetingEncoding=new Encoding();
 public static SourceRocketTrackingProfile of(ItemStack stack){{return stack.tracking?new SourceRocketTrackingProfile():null;}}}}''')
    source(PACKAGE + '.network.SourceRocketPackets', f'''package {PACKAGE}.network;
import java.util.*; public final class SourceRocketPackets {{
 public record Target(int entityId,UUID uuid,float progress,boolean acquired){{}}
 public record State(int entityId,String instance,long tick,float progress,List<Integer> targets,boolean fired,List<Target> markers){{public State(int id,String instance,long tick,float progress,List<Integer> targets,boolean fired){{this(id,instance,tick,progress,targets,fired,List.of());}}}}}}''')
    source(PACKAGE + '.client.render.NativeWeaponInstance', f'''package {PACKAGE}.client.render;
import net.minecraft.world.item.ItemStack; import net.minecraft.world.entity.LivingEntity;
public final class NativeWeaponInstance {{public static boolean same(ItemStack a,ItemStack b){{return a.id.equals(b.id);}}
 public static int slot(LivingEntity e){{return e.slot;}}}}''')
    source(PACKAGE + '.client.render.NativeObjectChannels', f'''package {PACKAGE}.client.render;
import net.minecraft.world.item.ItemStack; import net.minecraft.world.entity.LivingEntity;
public final class NativeObjectChannels {{public static int shots;public static void rocketShot(LivingEntity e,ItemStack s){{shots++;}}}}''')
    source(PACKAGE + '.client.render.NativeMaterialFiringInput', f'''package {PACKAGE}.client.render;
import net.minecraft.world.item.ItemStack;import net.minecraft.world.entity.LivingEntity;
public final class NativeMaterialFiringInput {{public record Snapshot(){{}}
 public static Snapshot snapshot(LivingEntity e){{return null;}}
 public static void acceptedVolleyBolt(LivingEntity e,ItemStack s){{}}}}''')
    source(PACKAGE + '.client.gameplay.SourceRocketShotPresentation', f'''package {PACKAGE}.client.gameplay;
import net.minecraft.world.item.ItemStack;import net.minecraft.world.entity.LivingEntity;
public final class SourceRocketShotPresentation {{public static int shots;
 public static void acceptedLaunch(LivingEntity e,ItemStack s){{shots++;}}}}''')
    source('net.neoforged.api.distmarker.Dist', 'package net.neoforged.api.distmarker; public enum Dist {CLIENT}')
    source('net.neoforged.bus.api.SubscribeEvent', 'package net.neoforged.bus.api; public @interface SubscribeEvent {}')
    source('net.neoforged.fml.common.EventBusSubscriber', '''package net.neoforged.fml.common;
import net.neoforged.api.distmarker.Dist; public @interface EventBusSubscriber {String modid();Dist value();}''')
    source('net.neoforged.neoforge.client.event.ClientTickEvent', '''package net.neoforged.neoforge.client.event;
public class ClientTickEvent {public static class Post {}}''')
    source('RocketVisualLifecycleCheck', f'''import java.util.*;
import net.minecraft.client.Minecraft; import net.minecraft.world.entity.LivingEntity; import net.minecraft.world.item.ItemStack;
import {PACKAGE}.network.SourceRocketPackets; import {PACKAGE}.client.render.*;
public class RocketVisualLifecycleCheck {{
 static int checks; static LivingEntity owner,target; static Minecraft.Level level; static ItemStack stack;
 static void check(boolean value,String message){{checks++;if(!value)throw new AssertionError(message);}}
 static void reset(){{SourceRocketVisualState.clear();level=new Minecraft.Level();level.time=100;
  Minecraft.getInstance().level=level;stack=new ItemStack("eyes-A");owner=new LivingEntity();owner.id=1;owner.world=level;owner.held=stack;
  target=new LivingEntity();target.id=2;target.world=level;level.entities.put(1,owner);level.entities.put(2,target);}}
 static void send(long tick,float progress,boolean fired){{SourceRocketVisualState.receive(new SourceRocketPackets.State(1,"eyes-A",tick,progress,List.of(2),fired,List.of(new SourceRocketPackets.Target(2,target.uuid,1,true))));}}
 public static void main(String[] args){{
  reset();SourceRocketVisualState.receive(new SourceRocketPackets.State(1,"eyes-A",100,.2f,List.of(),false));
  check(SourceRocketVisualState.targetingState(owner,stack)==.5f&&SourceRocketVisualState.progress(owner,stack)==.2f,"native acquiring .5 preserves separate continuous MC dwell");
  send(101,1,false);check(SourceRocketVisualState.targetingState(owner,stack)==1,"native acquired state one");
  target.alive=false;check(SourceRocketVisualState.targetingState(owner,stack)==0,"invalid original target clears material state");
  reset();send(100,.5f,false);check(SourceRocketVisualState.progress(owner,stack)==.5f,"server acquisition consumed");
  send(99,1,false);check(SourceRocketVisualState.progress(owner,stack)==.5f,"out-of-order progress rejected");
  send(101,1,false);check(SourceRocketVisualState.targets(owner,stack).equals(List.of(2)),"locked target consumed");
  target.alive=false;check(SourceRocketVisualState.targets(owner,stack).isEmpty(),"dead target disappears before next server packet");
  reset();send(100,1,false);owner.slot=1;SourceRocketVisualState.tick(null);owner.slot=0;
  check(SourceRocketVisualState.progress(owner,stack)==0,"unrendered slot switch cannot revive cached lock");
  reset();send(100,1,false);owner.held=new ItemStack("eyes-B");SourceRocketVisualState.tick(null);owner.held=stack;
  check(SourceRocketVisualState.progress(owner,stack)==0,"unrendered instance switch cannot revive cached lock");
  reset();send(100,1,false);owner.alive=false;SourceRocketVisualState.tick(null);owner.alive=true;
  check(SourceRocketVisualState.progress(owner,stack)==0,"death invalidates acquisition");
  reset();send(100,1,false);level.time=131;SourceRocketVisualState.tick(null);level.time=100;
  check(SourceRocketVisualState.progress(owner,stack)==0,"expired acquisition stays cleared");
  reset();send(100,1,false);Minecraft.getInstance().level=new Minecraft.Level();
  check(SourceRocketVisualState.progress(owner,stack)==0,"world replacement invalidates cache");
  reset();send(100,1,false);level.entities.remove(1);SourceRocketVisualState.tick(null);level.entities.put(1,owner);
  check(SourceRocketVisualState.progress(owner,stack)==0,"removed owner cannot revive cache");
  reset();NativeObjectChannels.shots=0;{PACKAGE}.client.gameplay.SourceRocketShotPresentation.shots=0;for(int i=0;i<6;i++)send(100+i,1,true);
  check(NativeObjectChannels.shots==6,"six actual launches produce six native graph pulses");
  check({PACKAGE}.client.gameplay.SourceRocketShotPresentation.shots==6,"six actual launches forward six independent presentations");
  send(104,1,true);check(NativeObjectChannels.shots==6,"older launch cannot add a stale pulse");
  check({PACKAGE}.client.gameplay.SourceRocketShotPresentation.shots==6,"older launch cannot add a stale presentation");
  send(106,0,false);check(SourceRocketVisualState.progress(owner,stack)==0&&SourceRocketVisualState.targets(owner,stack).isEmpty(),"authoritative loss clears progress and markers");
  reset();SourceRocketVisualState.receive(new SourceRocketPackets.State(1,"eyes-A",100,1,List.of(2),false,List.of(new SourceRocketPackets.Target(2,target.uuid,1,true))));
  check(SourceRocketVisualState.markers(owner,stack).size()==1,"authoritative UUID marker consumed");
  target.uuid=UUID.randomUUID();check(SourceRocketVisualState.markers(owner,stack).isEmpty(),"entity ID reuse cannot revive stale marker");
  check(SourceRocketVisualState.targets(owner,stack).isEmpty()&&SourceRocketVisualState.targetingState(owner,stack)==0,"material count and targeting getter reject the same reused ID");
  reset();SourceRocketVisualState.receive(new SourceRocketPackets.State(1,"eyes-A",100,.25f,List.of(),false,List.of(new SourceRocketPackets.Target(2,target.uuid,.25f,false))));
  check(SourceRocketVisualState.markers(owner,stack).getFirst().progress()==.25f,"independent acquisition progress is not global material state");
  reset();stack.tracking=false;send(100,1,true);check(SourceRocketVisualState.snapshot(owner,stack)==null,"nontracking equipment rejects stale feedback");
  System.out.println("{{\\\"passed\\\":true,\\\"checks\\\":"+checks+",\\\"actual_client\\\":false}}");
 }} }}''')
    production = _project_path(ROOT / 'src/main/java/com/atlanticpho/destiny2mod/client/render/SourceRocketVisualState.java')
    classes.mkdir(parents=True, exist_ok=True)
    subprocess.run([str(java / 'bin/javac.exe'), '-proc:none', '-d', str(classes),
                    *map(str, ports.rglob('*.java')), str(production)], check=True)
    result = subprocess.run([str(java / 'bin/java.exe'), '-cp', str(classes), 'RocketVisualLifecycleCheck'],
                            check=True, capture_output=True, text=True)
    report = json.loads(result.stdout)
    report['production_source'] = str(production)
    report['ports'] = 'equipment identity, entity liveness, world/tick and packet transport only'
    (out / 'report.json').write_text(json.dumps(report, indent=2) + '\n', encoding='utf-8')
    print(report)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, default=_project_path(ROOT / 'build/eyes-lock-20261010/lifecycle'))
    parser.add_argument('--java', type=Path, default=_project_path(Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot')))
    args = parser.parse_args(); run(args.out, args.java)
