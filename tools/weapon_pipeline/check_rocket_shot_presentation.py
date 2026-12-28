"""Compile the production authoritative-bolt presentation dispatcher.

MC/effect/audio ports record calls, not dispatch decisions. The actual client
scope separately verifies the local shared consumers and fresh source runners.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import json
import subprocess

ROOT = _project_path(Path(__file__)).resolve().parents[2]
JAVA = _project_path(Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot'))
P = 'com.atlanticpho.destiny2mod'


def run():
    out = _project_path(ROOT / 'build/eyes-lock-20261010/shot-presentation')
    ports = out / 'ports'; classes = out / 'classes'
    def source(name, text):
        path = ports / (name.replace('.', '/') + '.java')
        path.parent.mkdir(parents=True, exist_ok=True); path.write_text(text, encoding='utf8')
    source('net.minecraft.world.item.ItemStack', '''package net.minecraft.world.item;
public class ItemStack {public boolean tracking=true,owned=true;public String instance="eyes-A";}''')
    source('net.minecraft.world.entity.LivingEntity', '''package net.minecraft.world.entity;
public class LivingEntity {public int id;public static class Level {public long getGameTime(){return 77;}}
 public int getId(){return id;}public Level level(){return new Level();}}''')
    source('net.minecraft.client.player.LocalPlayer', '''package net.minecraft.client.player;
public class LocalPlayer extends net.minecraft.world.entity.LivingEntity {}''')
    source('net.minecraft.client.Minecraft', '''package net.minecraft.client;
public class Minecraft {private static final Minecraft M=new Minecraft();public net.minecraft.client.player.LocalPlayer player;
 public static Minecraft getInstance(){return M;}}''')
    source(P+'.combat.SourceRocketTrackingProfile', f'''package {P}.combat;
public class SourceRocketTrackingProfile {{public static SourceRocketTrackingProfile of(net.minecraft.world.item.ItemStack s){{return s.tracking?new SourceRocketTrackingProfile():null;}}}}''')
    source(P+'.combat.ShotContext', f'''package {P}.combat;
public class ShotContext {{public static String weaponId(net.minecraft.world.item.ItemStack s){{return s.instance;}}}}''')
    source(P+'.item.GunDataAccess', f'''package {P}.item;import java.util.*;
public class GunDataAccess {{public static class Volley {{public double intervalMillis=166.66666666666666;}}
 public static class Data {{public net.minecraft.world.item.ItemStack stack;public Volley getSourceRocketVolley(){{return stack.owned?new Volley():null;}}}}
 public static Optional<Data> gunData(net.minecraft.world.item.ItemStack s){{var d=new Data();d.stack=s;return Optional.of(d);}}}}''')
    source(P+'.api.TimelessAPI', f'''package {P}.api;import java.util.*;
public class TimelessAPI {{public static Optional<Object> getGunDisplay(net.minecraft.world.item.ItemStack s){{return Optional.of(new Object());}}}}''')
    source('net.neoforged.fml.LogicalSide', 'package net.neoforged.fml;public enum LogicalSide {CLIENT}')
    source(P+'.api.event.common.GunFireEvent', f'''package {P}.api.event.common;
public class GunFireEvent {{public boolean cancelled;public GunFireEvent(net.minecraft.world.entity.LivingEntity e,net.minecraft.world.item.ItemStack s,net.neoforged.fml.LogicalSide side){{}}
 public boolean isCanceled(){{return cancelled;}}}}''')
    source('net.neoforged.neoforge.common.NeoForge', f'''package net.neoforged.neoforge.common;
public class NeoForge {{public static final Bus EVENT_BUS=new Bus();public static class Bus {{public int calls;public boolean cancel;
 public {P}.api.event.common.GunFireEvent post({P}.api.event.common.GunFireEvent e){{calls++;e.cancelled=cancel;return e;}}}}}}''')
    source(P+'.client.gameplay.LocalPlayerRecoil', f'''package {P}.client.gameplay;
public class LocalPlayerRecoil {{public static int calls;public static void beforeShot(net.minecraft.client.player.LocalPlayer p){{calls++;}}}}''')
    source(P+'.client.gameplay.LocalPlayerShoot', f'''package {P}.client.gameplay;
public class LocalPlayerShoot {{public static int calls;public static long interval;
 public static boolean presentLocalShot(net.minecraft.client.player.LocalPlayer p,net.minecraft.world.item.ItemStack s,{P}.item.GunDataAccess.Data d,Object display,long cadence){{calls++;interval=cadence;return true;}}}}''')
    source(P+'.client.render.NativeWeaponEffects', f'''package {P}.client.render;
public class NativeWeaponEffects {{public static long shotsQueued;public static void onShot(net.minecraft.world.entity.LivingEntity e,net.minecraft.world.item.ItemStack s){{shotsQueued++;}}}}''')
    source(P+'.client.render.GunSurfaceProfiles', f'''package {P}.client.render;
public class GunSurfaceProfiles {{public static int calls;public static void fired(net.minecraft.world.item.ItemStack s){{calls++;}}}}''')
    source(P+'.client.sound.NativeWeaponAudio', f'''package {P}.client.sound;
public class NativeWeaponAudio {{public static long shotAnnouncements;}}''')
    source(P+'.client.sound.SoundPlayManager', f'''package {P}.client.sound;
public class SoundPlayManager {{public static void playShootSound(net.minecraft.world.entity.LivingEntity e,Object display,net.minecraft.world.item.ItemStack s){{NativeWeaponAudio.shotAnnouncements++;}}}}''')
    source('RocketPresentationCheck', f'''import {P}.client.gameplay.*;import {P}.client.render.*;import {P}.client.sound.*;
import net.minecraft.world.item.ItemStack;import net.minecraft.world.entity.LivingEntity;import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;import net.neoforged.neoforge.common.NeoForge;
public class RocketPresentationCheck {{static int checks;static void check(boolean v,String why){{checks++;if(!v)throw new AssertionError(why);}}
 public static void main(String[] args){{var stack=new ItemStack();var local=new LocalPlayer();local.id=1;Minecraft.getInstance().player=local;
  for(int i=0;i<6;i++)SourceRocketShotPresentation.acceptedLaunch(local,stack);
  check(LocalPlayerShoot.calls==6&&LocalPlayerShoot.interval==167,"six owned local cadence dispatches");
  check(LocalPlayerRecoil.calls==6,"each actual local bolt flushes prior recoil");
  check(NativeWeaponEffects.shotsQueued==0&&NativeWeaponAudio.shotAnnouncements==0,"local shared path owns effects without remote duplication");
  var remote=new LivingEntity();remote.id=2;for(int i=0;i<6;i++)SourceRocketShotPresentation.acceptedLaunch(remote,stack);
  check(LocalPlayerShoot.calls==6,"remote bolts cannot replay owner presentation");
  check(NativeWeaponEffects.shotsQueued==6&&NativeWeaponAudio.shotAnnouncements==6&&GunSurfaceProfiles.calls==6,"six remote muzzle/surface/audio dispatches");
  check(NeoForge.EVENT_BUS.calls==6,"six remote shot events, no trigger echo");
  NeoForge.EVENT_BUS.cancel=true;SourceRocketShotPresentation.acceptedLaunch(remote,stack);
  check(NativeWeaponEffects.shotsQueued==6&&NativeWeaponAudio.shotAnnouncements==6,"cancelled presentation cannot emit remote visuals/audio");
  stack.owned=false;boolean failed=false;try{{SourceRocketShotPresentation.acceptedLaunch(local,stack);}}catch(IllegalStateException good){{failed=true;}}
  check(failed&&LocalPlayerShoot.calls==6,"missing owned source cadence rejected before presentation");
  stack.tracking=false;failed=false;try{{SourceRocketShotPresentation.acceptedLaunch(local,stack);}}catch(IllegalArgumentException good){{failed=true;}}
  check(failed&&LocalPlayerShoot.calls==6,"ordinary weapon cannot enter source rocket route");
  var events=SourceRocketShotPresentation.eventsForTest();
  if(SourceRocketShotPresentation.observing()){{check(events.size()==44,"actual consumer timeline observes local/remote and cancellation");
   long previous=0;for(var e:events){{check(e.nanos()>=previous,"consumer times monotonic");previous=e.nanos();check(e.instance().equals("eyes-A"),"consumer instance preserved");}}
  }}else check(events.isEmpty(),"ordinary run allocates no per-consumer observer records");
  System.out.println("{{\\\"passed\\\":true,\\\"checks\\\":"+checks+",\\\"observing\\\":"+SourceRocketShotPresentation.observing()+"}}");
 }} }}''')
    classes.mkdir(parents=True,exist_ok=True)
    production = _project_path(ROOT / 'src/main/java/com/atlanticpho/destiny2mod/client/gameplay/SourceRocketShotPresentation.java')
    subprocess.run([str(JAVA/'bin/javac.exe'),'-proc:none','-d',str(classes),*map(str,ports.rglob('*.java')),str(production)],check=True)
    results=[]
    for observing in (False,True):
        command=[str(JAVA/'bin/java.exe')]
        if observing:command+=['-Ddestiny2mod.sourceWeaponClientSmoke=true']
        result=subprocess.run([*command,'-cp',str(classes),'RocketPresentationCheck'],check=True,capture_output=True,text=True)
        results.append(json.loads(result.stdout))
    report=dict(passed=True,actual_client=False,production_source=str(production),cases=results,
        boundary='real dispatcher; recording ports for local shared presentation and remote effects/audio; local actual consumers require MC fixture')
    (out/'report.json').write_text(json.dumps(report,indent=2)+'\n',encoding='utf8');print(json.dumps(report,indent=2))


if __name__=='__main__':run()
