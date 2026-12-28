"""Exercise the actual request cleanup method; Minecraft/audio are inert stubs."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import json
import subprocess

STUBS = {
 'net/minecraft/world/entity/LivingEntity.java': 'package net.minecraft.world.entity; public class LivingEntity {}',
 'net/minecraft/client/player/LocalPlayer.java': 'package net.minecraft.client.player; public class LocalPlayer extends net.minecraft.world.entity.LivingEntity {public boolean alive=true;public net.minecraft.world.entity.player.Inventory inventory=new net.minecraft.world.entity.player.Inventory();public boolean isAlive(){return alive;}public net.minecraft.world.entity.player.Inventory getInventory(){return inventory;}}',
 'net/minecraft/world/entity/player/Inventory.java': 'package net.minecraft.world.entity.player; public class Inventory {public int selected;}',
 'net/minecraft/client/multiplayer/ClientLevel.java': 'package net.minecraft.client.multiplayer; public class ClientLevel {}',
 'net/minecraft/client/gui/screens/Screen.java': 'package net.minecraft.client.gui.screens; public class Screen {}',
 'net/minecraft/world/item/ItemStack.java': 'package net.minecraft.world.item; public class ItemStack {public static final ItemStack EMPTY=new ItemStack();}',
 'net/minecraft/client/Minecraft.java': 'package net.minecraft.client; public class Minecraft {public net.minecraft.client.player.LocalPlayer player=new net.minecraft.client.player.LocalPlayer();public net.minecraft.client.multiplayer.ClientLevel level=new net.minecraft.client.multiplayer.ClientLevel();public net.minecraft.client.gui.screens.Screen screen;static final Minecraft INSTANCE=new Minecraft();public static Minecraft getInstance(){return INSTANCE;} public net.minecraft.client.multiplayer.ClientPacketListener getConnection(){return null;}}',
 'com/atlanticpho/destiny2mod/client/sound/NativeChargeAudio.java': 'package com.atlanticpho.destiny2mod.client.sound; public class NativeChargeAudio {public static int stops;public static void stop(net.minecraft.world.entity.LivingEntity p,String token){stops++;}}',
 'com/atlanticpho/destiny2mod/combat/WeaponChargeProfile.java': 'package com.atlanticpho.destiny2mod.combat; public class WeaponChargeProfile {public static boolean same=true;public static boolean sameWeapon(net.minecraft.world.item.ItemStack a,net.minecraft.world.item.ItemStack b){return same;}public static WeaponChargeProfile of(net.minecraft.world.item.ItemStack s){return new WeaponChargeProfile();}}',
 'com/atlanticpho/destiny2mod/network/message/ClientMessageWeaponCharge.java': 'package com.atlanticpho.destiny2mod.network.message; public record ClientMessageWeaponCharge(String request,net.minecraft.resources.ResourceLocation gunId,int slot,String instance) {}',
 'com/atlanticpho/destiny2mod/api/item/IGun.java': 'package com.atlanticpho.destiny2mod.api.item; public interface IGun {net.minecraft.resources.ResourceLocation ID=net.minecraft.resources.ResourceLocation.parse("test:bow");net.minecraft.resources.ResourceLocation getGunId(net.minecraft.world.item.ItemStack stack);static IGun getIGunOrNull(net.minecraft.world.item.ItemStack stack){return s->ID;}}',
 'com/atlanticpho/destiny2mod/combat/ShotContext.java': 'package com.atlanticpho.destiny2mod.combat; public class ShotContext {public static String weaponId(net.minecraft.world.item.ItemStack stack){return "instance";}}',
}

HARNESS = r'''
import com.atlanticpho.destiny2mod.client.input.WeaponChargeInput;
import com.atlanticpho.destiny2mod.network.message.ClientMessageWeaponCharge;
import com.atlanticpho.destiny2mod.client.sound.NativeChargeAudio;
public class ChargeDispatchCleanupCheck {
 static void put(String name,Object v)throws Exception {var f=WeaponChargeInput.class.getDeclaredField(name);f.setAccessible(true);f.set(null,v);}
 static Object get(String name)throws Exception {var f=WeaponChargeInput.class.getDeclaredField(name);f.setAccessible(true);return f.get(null);}
 static void request(String token)throws Exception {put("pending",new ClientMessageWeaponCharge(token,com.atlanticpho.destiny2mod.api.item.IGun.ID,0,"instance"));put("chargeWorld",net.minecraft.client.Minecraft.getInstance().level);put("ready",true);put("released",true);put("releasedFraction",.8f);put("beganNanos",900L);put("durationMillis",600L);}
 static void cleared()throws Exception {if(get("pending")!=null||(boolean)get("ready")||(boolean)get("released")||(long)get("beganNanos")!=0L||(long)get("durationMillis")!=0L||(float)get("releasedFraction")!=0)throw new AssertionError("Pending charge retained");}
 public static void main(String[] args)throws Exception {
  request("old");WeaponChargeInput.discharged(null,"other");if(get("pending")==null)throw new AssertionError("Another request consumed");
  request("accepted");int before=NativeChargeAudio.stops;
  for(int burst=0;burst<3;burst++)if(burst==0)WeaponChargeInput.discharged(null,"accepted");
  cleared();if(NativeChargeAudio.stops-before!=1)throw new AssertionError("Burst consumed charge more than once");
  request("canceled-dispatch");try {try{throw new IllegalStateException("Canceled/failed dispatch");}finally{WeaponChargeInput.discharged(null,"canceled-dispatch");}}catch(IllegalStateException expected){}
  cleared();
  request("new");WeaponChargeInput.discharged(null,"retired");if(!((ClientMessageWeaponCharge)get("pending")).request().equals("new"))throw new AssertionError("Old queue consumed new request");
  WeaponChargeInput.cancel();cleared();
  var mc=net.minecraft.client.Minecraft.getInstance();request("queued");
  if(!WeaponChargeInput.permitQueuedDispatch(null,"queued"))throw new AssertionError("Valid queued request rejected");
  mc.screen=new net.minecraft.client.gui.screens.Screen();if(WeaponChargeInput.permitQueuedDispatch(null,"queued"))throw new AssertionError("GUI did not revoke dispatch");mc.screen=null;
  WeaponChargeInput.cancel();if(WeaponChargeInput.permitQueuedDispatch(null,"queued"))throw new AssertionError("Canceled request dispatched");
  request("replacement");if(WeaponChargeInput.permitQueuedDispatch(null,"queued"))throw new AssertionError("Old callback dispatched replacement request");
  mc.player.inventory.selected=1;if(WeaponChargeInput.permitQueuedDispatch(null,"replacement"))throw new AssertionError("Changed slot dispatched");mc.player.inventory.selected=0;
  mc.level=new net.minecraft.client.multiplayer.ClientLevel();if(WeaponChargeInput.permitQueuedDispatch(null,"replacement"))throw new AssertionError("Changed world dispatched");
  request("replacement");mc.player.alive=false;if(WeaponChargeInput.permitQueuedDispatch(null,"replacement"))throw new AssertionError("Dead player dispatched");mc.player.alive=true;
  com.atlanticpho.destiny2mod.combat.WeaponChargeProfile.same=false;if(WeaponChargeInput.permitQueuedDispatch(null,"replacement"))throw new AssertionError("Changed weapon dispatched");
  System.out.println("{\"passed\":true,\"actual_request_cleanup_cases\":5,\"actual_dispatch_permission_cases\":8,\"minecraft_audio_stubs\":true,\"full_gameplay_dispatch_exercised\":false}");
 }
}
'''

def main():
    repo=_project_path(Path(__file__)).resolve().parents[2];out=_project_path(repo/'build/weapon-visual-repair-20261008/bow-handoff/cleanup')
    out.mkdir(parents=True,exist_ok=True);sources=[]
    for name,text in STUBS.items():
        path=out/name;path.parent.mkdir(parents=True,exist_ok=True);path.write_text(text);sources.append(path)
    src=out/'ChargeDispatchCleanupCheck.java';src.write_text(HARNESS);sources.append(src)
    classes=out/'classes';classes.mkdir(exist_ok=True)
    java=_project_path(Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin'))
    production=_project_path(repo/'build/weapon-visual-repair-20261008/bow-handoff/classes')
    cp=str(production)+';'+(_project_path(repo/'build/animation-system-checks/classpath.txt')).read_text().strip()
    subprocess.run([str(java/'javac.exe'),'-proc:none','-cp',cp,'-d',str(classes),*map(str,sources)],check=True)
    run=subprocess.run([str(java/'java.exe'),'-cp',str(classes)+';'+cp,'ChargeDispatchCleanupCheck'],capture_output=True,text=True,check=True)
    result=json.loads(next(line for line in reversed(run.stdout.splitlines())if line.startswith('{')))
    text=(_project_path(repo/'src/main/java/com/atlanticpho/destiny2mod/client/gameplay/LocalPlayerShoot.java')).read_text(encoding='utf-8')
    trigger=text.index('stateMachine.trigger("shoot")')
    cleanup=text.index('if(shotIndex==0)com.atlanticpho.destiny2mod.client.input.WeaponChargeInput.discharged')
    assert text.index('try {',text.index('submitAsync'))<trigger<text.index('} finally {',trigger)<cleanup
    assert 'WeaponChargeInput.discharged' not in text[:text.index('private void doShoot')]
    guard=text.index('WeaponChargeInput.permitQueuedDispatch')
    assert guard<text.index('long spinNowMs')<text.index('LocalPlayerRecoil.beforeShot')<text.index('new ClientMessagePlayerShoot(packetTime')
    result['production_dispatch_order_and_first_round_guard']=True
    (out/'report.json').write_text(json.dumps(result,indent=2)+'\n');print(json.dumps(result))

if __name__=='__main__':main()
