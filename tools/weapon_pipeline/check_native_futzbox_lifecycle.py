"""Exercise actual tail sound, stream, lease and engine hooks with delayed decoders.

Minecraft channel and OGG decoder ports model the verified host async handoff;
the production lifecycle code, including stop/stopAll mixin callbacks, runs.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import os
import subprocess
from pathlib import Path
from source_motion import write, sha


STUBS = {
 'net/minecraft/client/sounds/AudioStream.java': 'package net.minecraft.client.sounds;public interface AudioStream extends java.io.Closeable{javax.sound.sampled.AudioFormat getFormat();java.nio.ByteBuffer read(int n)throws java.io.IOException;}',
 'net/minecraft/resources/ResourceLocation.java': 'package net.minecraft.resources;public record ResourceLocation(String text){public static ResourceLocation parse(String s){return new ResourceLocation(s);}public String toString(){return text;}}',
 'net/minecraft/world/phys/Vec3.java': 'package net.minecraft.world.phys;public record Vec3(double x,double y,double z){public double distanceTo(Vec3 v){return Math.sqrt((x-v.x)*(x-v.x)+(y-v.y)*(y-v.y)+(z-v.z)*(z-v.z));}}',
 'net/minecraft/world/entity/Entity.java': 'package net.minecraft.world.entity;public class Entity{public net.minecraft.world.phys.Vec3 position(){return new net.minecraft.world.phys.Vec3(0,0,0);}public java.util.UUID getUUID(){return new java.util.UUID(0,1);}}',
 'net/minecraft/sounds/SoundSource.java': 'package net.minecraft.sounds;public enum SoundSource{PLAYERS}',
 'net/minecraft/sounds/SoundEvent.java': 'package net.minecraft.sounds;public record SoundEvent(net.minecraft.resources.ResourceLocation id){public static SoundEvent createVariableRangeEvent(net.minecraft.resources.ResourceLocation id){return new SoundEvent(id);}}',
 'net/minecraft/client/resources/sounds/SoundInstance.java': 'package net.minecraft.client.resources.sounds;public interface SoundInstance{}',
 'net/minecraft/client/resources/sounds/Sound.java': '''package net.minecraft.client.resources.sounds;
import net.minecraft.resources.ResourceLocation;public record Sound(ResourceLocation location,float volume,float pitch,int weight,Object type,boolean stream,boolean preload,int distance){
public ResourceLocation getLocation(){return location;}public ResourceLocation getPath(){return location;}public float getVolume(){return volume;}
public float getPitch(){return pitch;}public int getWeight(){return weight;}public Object getType(){return type;}
public boolean shouldStream(){return stream;}public boolean shouldPreload(){return preload;}public int getAttenuationDistance(){return distance;}}''',
 'net/minecraft/client/sounds/WeighedSoundEvents.java': 'package net.minecraft.client.sounds;public class WeighedSoundEvents{}',
 'net/minecraft/client/sounds/SoundManager.java': '''package net.minecraft.client.sounds;public class SoundManager{
public static final net.minecraft.client.resources.sounds.Sound EMPTY_SOUND=null,INTENTIONALLY_EMPTY_SOUND=null;
public boolean isActive(com.atlanticpho.destiny2mod.client.sound.GunSoundInstance sound){return !sound.isStopped();}}''',
 'net/minecraft/client/sounds/SoundBufferLibrary.java': '''package net.minecraft.client.sounds;
public class SoundBufferLibrary{public final java.util.concurrent.CompletableFuture<AudioStream> decoded=new java.util.concurrent.CompletableFuture<>();
public java.util.concurrent.CompletableFuture<AudioStream> getStream(net.minecraft.resources.ResourceLocation path,boolean loop){if(loop)throw new AssertionError("Tail loops");return decoded;}}''',
 'net/minecraft/client/Minecraft.java': '''package net.minecraft.client;
public class Minecraft{private static final Minecraft INSTANCE=new Minecraft();public static Minecraft getInstance(){return INSTANCE;}
public final net.minecraft.world.entity.Entity camera=new net.minecraft.world.entity.Entity();public final Renderer gameRenderer=new Renderer();
public net.minecraft.world.entity.Entity getCameraEntity(){return camera;}public net.minecraft.client.sounds.SoundManager getSoundManager(){return new net.minecraft.client.sounds.SoundManager();}
public static class Renderer{public Camera getMainCamera(){return new Camera();}}public static class Camera{public net.minecraft.world.phys.Vec3 getPosition(){return new net.minecraft.world.phys.Vec3(0,0,0);}}}''',
 'com/atlanticpho/destiny2mod/Destiny2Mod.java': '''package com.atlanticpho.destiny2mod;public class Destiny2Mod{
public static final Logger LOGGER=new Logger();public static class Logger{public void error(String message,Object... detail){}}}''',
 'com/atlanticpho/destiny2mod/client/sound/GunSoundInstance.java': '''package com.atlanticpho.destiny2mod.client.sound;
import net.minecraft.client.resources.sounds.*;import net.minecraft.client.sounds.*;import net.minecraft.resources.*;
public class GunSoundInstance implements SoundInstance{protected Sound sound;private boolean stopped;private ResourceLocation registry;
public GunSoundInstance(net.minecraft.sounds.SoundEvent event,net.minecraft.sounds.SoundSource source,float volume,float pitch,net.minecraft.world.entity.Entity entity,int distance,ResourceLocation registry){this.registry=registry;}
public void setLooping(boolean loop){}public void tick(){}public void setStop(){stopped=true;}public boolean isStopped(){return stopped;}
public ResourceLocation getRegistryName(){return registry;}public WeighedSoundEvents resolve(SoundManager manager){return new WeighedSoundEvents();}
public java.util.concurrent.CompletableFuture<AudioStream> getStream(SoundBufferLibrary buffers,Sound sound,boolean loop){return buffers.getStream(sound.getPath(),loop);}}''',
 'com/atlanticpho/destiny2mod/client/sound/NativeSampleAccurateSound.java': 'package com.atlanticpho.destiny2mod.client.sound;public class NativeSampleAccurateSound implements net.minecraft.client.resources.sounds.SoundInstance{public void staticPoolSelected(){}}',
 'com/mojang/blaze3d/audio/Library.java': 'package com.mojang.blaze3d.audio;public class Library{public enum Pool{STATIC,STREAMING}}',
 'net/minecraft/client/sounds/ChannelAccess.java': '''package net.minecraft.client.sounds;public class ChannelAccess{
public com.mojang.blaze3d.audio.Library.Pool pool;public static class ChannelHandle{}
public java.util.concurrent.CompletableFuture<ChannelHandle> createHandle(com.mojang.blaze3d.audio.Library.Pool pool){this.pool=pool;return java.util.concurrent.CompletableFuture.completedFuture(new ChannelHandle());}}''',
 'net/minecraft/client/sounds/SoundEngine.java': 'package net.minecraft.client.sounds;public class SoundEngine{}',
 'org/spongepowered/asm/mixin/Mixin.java': 'package org.spongepowered.asm.mixin;public @interface Mixin{Class<?> value();}',
 'org/spongepowered/asm/mixin/injection/At.java': 'package org.spongepowered.asm.mixin.injection;public @interface At{String value();String target() default "";}',
 'org/spongepowered/asm/mixin/injection/Redirect.java': 'package org.spongepowered.asm.mixin.injection;public @interface Redirect{String method();At at();}',
 'org/spongepowered/asm/mixin/injection/Inject.java': 'package org.spongepowered.asm.mixin.injection;public @interface Inject{String method();At at();}',
 'org/spongepowered/asm/mixin/injection/callback/CallbackInfo.java': 'package org.spongepowered.asm.mixin.injection.callback;public class CallbackInfo{}',
}


def run():
    repo=Path.cwd().resolve();out=_project_path(repo/'build/business-native-audio-20261009/tail-dsp-next/lifecycle')
    ports=out/'ports'
    for name,value in STUBS.items():
        path=ports/name;path.parent.mkdir(parents=True,exist_ok=True);path.write_text(value,encoding='utf-8')
    java=_project_path(Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin'))
    gson=next(_project_path(Path('C:/Users/Administrator/.gradle/caches/modules-2/files-2.1/com.google.code.gson/gson')).rglob('gson-*.jar'))
    actual=_project_path(repo/'src/main/java/com/atlanticpho/destiny2mod')
    sources=[*ports.rglob('*.java'),*[actual/'client/sound'/f'NativeFutzBox{name}.java' for name in ['Kernel','Profile','Stream','Lease','Sound']],
             actual/'mixin/client/NativeSampleAccurateSoundMixin.java',_project_path(repo/'tools/weapon_pipeline/fixtures/NativeFutzBoxLifecycleCheck.java')]
    classes=out/'classes';classes.mkdir(parents=True,exist_ok=True)
    subprocess.run([str(java/'javac.exe'),'-encoding','UTF-8','-cp',str(gson),'-d',str(classes),*map(str,sources)],check=True)
    result=subprocess.run([str(java/'java.exe'),'-cp',str(classes)+os.pathsep+str(gson),'NativeFutzBoxLifecycleCheck',
                           str(_project_path(repo/'build/business-native-audio-20261009/tail-dsp-next/tail-profile.json'))],capture_output=True,text=True,check=True)
    report=dict(passed=True,output=result.stdout.strip(),actual_client=False,
                actual_production_sound_stream_lease_and_mixin=True,
                sources={str(p.relative_to(repo)):sha(p.read_bytes())for p in sources if ports not in p.parents})
    write(out/'result.json',report);print(result.stdout.strip());return report


if __name__=='__main__':run()
