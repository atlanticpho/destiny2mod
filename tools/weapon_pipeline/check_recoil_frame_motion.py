"""Compile the complete recoil runtime with inert Minecraft edges.

Source profiles, source perk curves, provider evaluation, the source angular
solver and the real LocalPlayerRecoil consumer execute in Java. The frame
clock and player/input edges are controlled fixtures, not a Minecraft client.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
from pathlib import Path
import subprocess

REPO = _project_path(Path(__file__)).resolve().parents[2]
import os
OUT = Path(os.environ['D2_RECOIL_OUT']) if 'D2_RECOIL_OUT' in os.environ else _project_path(REPO / 'build/weapon-recoil-continuity-20261008/offline')
BASE = 'com/atlanticpho/destiny2mod/'
STUBS = {
    BASE+'item/GunDataAccess.java': 'package com.atlanticpho.destiny2mod.item;public class GunDataAccess {public static java.util.Optional<com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData> gunData(net.minecraft.world.item.ItemStack stack){return java.util.Optional.empty();}}',
    BASE+'ability/VoidStatusEffects.java': 'package com.atlanticpho.destiny2mod.ability; public class VoidStatusEffects {public static final Object PROWL=new Object();}',
    BASE+'Destiny2Mod.java': 'package com.atlanticpho.destiny2mod;public class Destiny2Mod {public static final String MODID="test";public static final Logger LOGGER=new Logger();public static class Logger {public void error(String s,Throwable t){throw new AssertionError(s,t);}}}',
    'net/minecraft/resources/ResourceLocation.java': 'package net.minecraft.resources;public record ResourceLocation(String value) {public static ResourceLocation parse(String s){return new ResourceLocation(s);}public String getNamespace(){return value.split(":")[0];}public String getPath(){return value.split(":")[1];}}',
    'net/minecraft/world/item/ItemStack.java': 'package net.minecraft.world.item;public class ItemStack {public String id="test:gun",instance="one";public Object item=new Object();public ItemStack copy(){var s=new ItemStack();s.id=id;s.instance=instance;s.item=item;return s;}public Object getItem(){return item;}public <T>T get(com.atlanticpho.destiny2mod.component.ModDataComponents.Key<T> key){return null;}}',
    'net/minecraft/world/entity/player/Inventory.java': 'package net.minecraft.world.entity.player;public class Inventory {public int selected;}',
    'net/minecraft/client/player/LocalPlayer.java': 'package net.minecraft.client.player;public class LocalPlayer {public boolean hasEffect(Object e){return false;}public float xRotO,yRotO,pitch,yaw;public boolean alive=true;public java.util.Random random=new java.util.Random(7);public net.minecraft.world.item.ItemStack stack=new net.minecraft.world.item.ItemStack();public net.minecraft.world.entity.player.Inventory inventory=new net.minecraft.world.entity.player.Inventory();public float getXRot(){return pitch;}public float getYRot(){return yaw;}public void setXRot(float f){pitch=f;}public void setYRot(float f){yaw=f;}public java.util.Random getRandom(){return random;}public boolean isAlive(){return alive;}public boolean onGround(){return true;}public boolean isCrouching(){return false;}public net.minecraft.world.entity.player.Inventory getInventory(){return inventory;}public net.minecraft.world.item.ItemStack getMainHandItem(){return stack;}}',
    'net/minecraft/client/Minecraft.java': 'package net.minecraft.client;public class Minecraft {private static final Minecraft INSTANCE=new Minecraft();public static Minecraft getInstance(){return INSTANCE;}public net.minecraft.client.player.LocalPlayer player=new net.minecraft.client.player.LocalPlayer();public Options options=new Options();public boolean paused;public boolean isPaused(){return paused;}public Timer getTimer(){return new Timer();}public static class Timer {public float getGameTimeDeltaPartialTick(boolean b){return 0;}}public static class Options {public Fov fov(){return new Fov();}}public static class Fov {public int get(){return 70;}}}',
    'net/neoforged/api/distmarker/Dist.java': 'package net.neoforged.api.distmarker;public enum Dist {CLIENT}',
    'net/neoforged/bus/api/SubscribeEvent.java': 'package net.neoforged.bus.api;public @interface SubscribeEvent {}',
    'net/neoforged/fml/common/EventBusSubscriber.java': 'package net.neoforged.fml.common;public @interface EventBusSubscriber {net.neoforged.api.distmarker.Dist value();String modid();}',
    'net/neoforged/neoforge/client/event/RenderFrameEvent.java': 'package net.neoforged.neoforge.client.event;public class RenderFrameEvent {public static class Pre {}}',
    BASE+'component/ModDataComponents.java': 'package com.atlanticpho.destiny2mod.component;public class ModDataComponents {public record Key<T>(){}public static final java.util.function.Supplier<Key<Perks>> WEAPON_PERK_DATA=Key::new;public static class Perks {public net.minecraft.resources.ResourceLocation archetype(){return null;}public net.minecraft.resources.ResourceLocation barrel(){return null;}public net.minecraft.resources.ResourceLocation magazine(){return null;}public net.minecraft.resources.ResourceLocation selectedTrait1(){return null;}public net.minecraft.resources.ResourceLocation selectedTrait2(){return null;}public net.minecraft.resources.ResourceLocation selectedOrigin(){return null;}}}',
    BASE+'perk/WeaponStats.java': 'package com.atlanticpho.destiny2mod.perk;public class WeaponStats {public static double recoil(net.minecraft.world.item.ItemStack s){return 1;}}',
    BASE+'perk/SharedPerkEffects.java': 'package com.atlanticpho.destiny2mod.perk;public class SharedPerkEffects {public static double horizontalRecoil(net.minecraft.world.item.ItemStack s){return 1;}public static double stat(net.minecraft.world.item.ItemStack s,String key){return 0;}}',
    BASE+'perk/WeaponPerkRegistry.java': 'package com.atlanticpho.destiny2mod.perk;public class WeaponPerkRegistry {public static Def getPerk(String s){return null;}public record Def(Long inventory_hash){}}',
    BASE+'item/GunDataAccess.java': 'package com.atlanticpho.destiny2mod.item;public class GunDataAccess {public static java.util.Optional<com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData> gunData(net.minecraft.world.item.ItemStack s){return java.util.Optional.empty();}}',
    BASE+'client/render/armor/ArmorBuffState.java': 'package com.atlanticpho.destiny2mod.client.render.armor;public class ArmorBuffState {public static double recoil(net.minecraft.world.item.ItemStack s){return 1;}}',
    BASE+'client/render/NativeGunFov.java': 'package com.atlanticpho.destiny2mod.client.render;public class NativeGunFov {public static double magnify(double base,double zoom,float phase){return base/((zoom-1)*phase+1);}}',
    BASE+'api/client/gameplay/IClientPlayerGunOperator.java': 'package com.atlanticpho.destiny2mod.api.client.gameplay;public class IClientPlayerGunOperator {public static float ads;public static IClientPlayerGunOperator fromLocalPlayer(net.minecraft.client.player.LocalPlayer p){return new IClientPlayerGunOperator();}public float getClientAimingProgress(float partial){return ads;}}',
    BASE+'api/TimelessAPI.java': 'package com.atlanticpho.destiny2mod.api;public class TimelessAPI {public static java.util.Optional<Display> getGunDisplay(net.minecraft.world.item.ItemStack s){return java.util.Optional.empty();}public static class Display {public float getIronZoom(net.minecraft.world.item.ItemStack s){return 1;}}}',
    BASE+'api/item/gun/FireMode.java': 'package com.atlanticpho.destiny2mod.api.item.gun;public enum FireMode {SEMI,BURST,AUTO}',
    BASE+'api/item/IGun.java': 'package com.atlanticpho.destiny2mod.api.item;public class IGun {public static IGun getIGunOrNull(net.minecraft.world.item.ItemStack s){return new IGun();}public net.minecraft.resources.ResourceLocation getGunId(net.minecraft.world.item.ItemStack s){return net.minecraft.resources.ResourceLocation.parse(s.id);}public com.atlanticpho.destiny2mod.api.item.gun.FireMode getFireMode(net.minecraft.world.item.ItemStack s){return com.atlanticpho.destiny2mod.api.item.gun.FireMode.SEMI;}}',
    BASE+'combat/ShotContext.java': 'package com.atlanticpho.destiny2mod.combat;public class ShotContext {public static String weaponId(net.minecraft.world.item.ItemStack s){return s.instance;}}',
    BASE+'resource/pojo/data/gun/GunData.java': 'package com.atlanticpho.destiny2mod.resource.pojo.data.gun;public class GunData {public SourceRecoil source;public com.atlanticpho.destiny2mod.perk.NativePerkStats stats;public float rpm;public SourceRecoil getSourceRecoil(){return source;}public com.atlanticpho.destiny2mod.perk.NativePerkStats getNativePerkStats(){return stats;}public float getBurstShootInterval(){return 60000/rpm;}public float getShootInterval(net.minecraft.client.player.LocalPlayer p,com.atlanticpho.destiny2mod.api.item.gun.FireMode mode){return 60000/rpm;}public Recoil getRecoil(){return null;}public static class Recoil {public org.apache.commons.math3.analysis.polynomials.PolynomialSplineFunction genPitchSplineFunction(float f){return null;}public org.apache.commons.math3.analysis.polynomials.PolynomialSplineFunction genYawSplineFunction(float f){return null;}}}',
}

def main():
    OUT.mkdir(parents=True, exist_ok=True)
    files = [_project_path(REPO/'src/main/java'/BASE/rel) for rel in (
        'client/gameplay/LocalPlayerRecoil.java', 'client/gameplay/NativeRecoilMotion.java',
        'resource/pojo/data/gun/SourceRecoil.java', 'resource/pojo/data/gun/NativeRecoilProvider.java',
        'perk/NativePerkStats.java')]
    fingerprints = {str(p.relative_to(REPO)): hashlib.sha256(p.read_bytes()).hexdigest() for p in files}
    sources = list(files)
    for rel, text in STUBS.items():
        path = OUT/'stubs'/rel
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(text, encoding='utf-8')
        sources.append(path)
    sources.append(_project_path(REPO/'tools/weapon_pipeline/tests/LocalPlayerRecoilFrameCheck.java'))
    sources.append(_project_path(REPO/'tools/weapon_pipeline/tests/NativeRecoilMotionCheck.java'))
    sources.append(_project_path(REPO/'tools/weapon_pipeline/tests/NativeRecoilProviderCheck.java'))
    cp = (_project_path(REPO/'build/animation-system-checks/classpath.txt')).read_text().strip()
    classes = OUT/'classes'
    classes.mkdir(exist_ok=True)
    java = _project_path(Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin'))
    subprocess.run([str(java/'javac.exe'), '-proc:none', '-cp', cp, '-d', str(classes), *map(str, sources)], check=True)
    classpath = str(classes)+';'+cp
    if '--aim-only' in _workspace_sys.argv:
        native = provider = subprocess.CompletedProcess([], 0, stdout='not run (aim-only)')
    else:
        native = subprocess.run([str(java/'java.exe'), '-cp', classpath, 'NativeRecoilMotionCheck', str(_project_path(REPO/'build/weapon-recoil-runtime-20261005/native-math.json'))], capture_output=True, text=True, check=True)
        (OUT/'native-math.log').write_text(native.stdout, encoding='utf-8')
        provider = subprocess.run([str(java/'java.exe'), '-cp', classpath, 'NativeRecoilProviderCheck', str(_project_path(REPO/'build/weapon-recoil-all-20261005/native-providers.json'))], capture_output=True, text=True, check=True)
        (OUT/'native-provider.log').write_text(provider.stdout, encoding='utf-8')
    run = subprocess.run([str(java/'java.exe'), '-cp', classpath, 'LocalPlayerRecoilFrameCheck', str(_project_path(REPO/'src/main/resources/data/destiny2_gunpack')), str(OUT/'java-report.json')], capture_output=True, text=True)
    if run.returncode:
        print(run.stdout);print(run.stderr)
        raise SystemExit(run.returncode)
    result = json.loads((OUT/'java-report.json').read_text())
    # This deliberately reintroduces the identified one-line instant-consume
    # bug in a build-only copy of the complete runtime, not production.
    negative = OUT/'negative-control/LocalPlayerRecoil.java'
    negative.parent.mkdir(exist_ok=True)
    text = files[0].read_text(encoding='utf-8')
    old = 'a.aim.fire(shot,period,mode!=com.atlanticpho.destiny2mod.api.item.gun.FireMode.SEMI,request);'
    assert text.count(old) == 1
    negative.write_text(text.replace(old, 'rotateAim(a,shot.delta());'), encoding='utf-8')
    negative_classes = negative.parent/'classes'
    negative_classes.mkdir(exist_ok=True)
    subprocess.run([str(java/'javac.exe'), '-proc:none', '-cp', cp, '-d', str(negative_classes), str(negative), *map(str, sources[1:])], check=True)
    control = subprocess.run([str(java/'java.exe'), '-cp', str(negative_classes)+';'+cp, 'LocalPlayerRecoilFrameCheck', str(_project_path(REPO/'src/main/resources/data/destiny2_gunpack')), str(OUT/'negative-control/report.json')], capture_output=True, text=True)
    assert control.returncode != 0 and 'Shot jumped at dispatch' in control.stderr, control.stderr
    (OUT/'negative-control/rejection.log').write_text(control.stderr, encoding='utf-8')
    input_fingerprints = {}
    root = _project_path(REPO/'src/main/resources/data/destiny2_gunpack')
    for row in result['profiles']:
        name = row['id'].split(':')[1]
        index = _project_path(root/'index/guns'/f'{name}.json')
        reference = json.loads(index.read_text())['data'].split(':')[1]
        for path in (index, _project_path(root/'data/guns'/f'{reference}.json')):
            input_fingerprints[str(path.relative_to(REPO))] = hashlib.sha256(path.read_bytes()).hexdigest()
    durations = [row['source_first_shot_duration_hip_ads_seconds'][0] for row in result['profiles']]
    result.update(production_sha256=fingerprints, profile_input_sha256=input_fingerprints,
        source_solver_oracle=native.stdout.strip(), source_provider_oracle=provider.stdout.strip(),
        instant_consume_negative_control_rejected=True, minecraft_edges_stubbed=True, actual_client_run=False,
        offline_adapters={'fov_zoom': 1, 'stability_and_armor_multiplier': 1, 'perk_socket_selection': 'source initial', 'fire_mode': 'SEMI', 'period': '60000/rpm milliseconds'},
        first_hip_duration_distribution={'zero':sum(d==0 for d in durations),
            'positive_at_most_1_60_seconds':sum(0<d<=1/60 for d in durations),
            'positive_at_most_1_144_seconds':sum(0<d<=1/144 for d in durations),
            'greater_than_1_60_seconds':sum(d>1/60 for d in durations)})
    assert fingerprints == {str(p.relative_to(REPO)): hashlib.sha256(p.read_bytes()).hexdigest() for p in files}, 'Production changed during checks'
    (OUT/'report.json').write_text(json.dumps(result, indent=2)+'\n', encoding='utf-8')
    print(run.stdout.strip())
    print(json.dumps({k: v for k, v in result.items() if k not in ('profiles', 'profile_input_sha256')}))

if __name__ == '__main__':
    main()
