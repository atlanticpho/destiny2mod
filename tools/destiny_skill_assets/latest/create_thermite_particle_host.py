"""One-time creation of the isolated MC Thermite Work4 adapter from the reviewed allocator.

No Solar algorithm is changed. Its allocator and original Work4 lifecycle are
reused, with a smaller explicit MC phase/terrain context instead of actor pools.
"""
from pathlib import Path
import re

root=Path(__file__).resolve().parents[3]
folder=root/'src/main/java/com/atlanticpho/destiny2mod/client/render'
original=(folder/'NativeSolarMcParticleScene.java').read_text(encoding='utf8')
batch=original[original.index('    static final class Batch'):original.index('    private final NativeSolarChildActors.Node owner;')]
batch=batch.replace('NativeSolarMcParticleScene','NativeThermiteParticleScene')
batch=re.sub(r'\bCollected\b','NativeSolarMcParticleScene.Collected',batch)
batch=batch.replace('owner.inputs','owner.phase.cast.inputs')
batch=batch.replace('entry.owner.sequence.originalObjectChannels19107B0()','entry.owner.phase.channels()')
batch=batch.replace('owner.sequence.originalObjectChannels19107B0()','owner.phase.channels()')
batch=batch.replace('owner.phase.cast.inputs.creationFlags(cpu,owner.owner)','owner.phase.cast.inputs.creationFlags(cpu,null)')
batch=batch.replace('owner.nowTicks.getAsLong()','owner.phase.cast.sourceNow()')
batch=batch.replace('String.format("%08X",owner.owner.actor().wrapperTag())','String.format("%08X",owner.phase.sequence)')
batch=batch.replace('owner.owner.carrier().level().getGameTime()','net.minecraft.client.Minecraft.getInstance().level.getGameTime()')
tail='''
    private final NativeThermiteGrenadePresentation.Phase phase;
    private final Batch batch;
    NativeThermiteParticleScene(NativeThermiteGrenadePresentation.Phase phase,Batch batch) {
        this.phase=Objects.requireNonNull(phase);this.batch=Objects.requireNonNull(batch);
    }
    private NativeSolarParticleLocations.Bound locations(NativeSolarWork4.SpawnRequest request,NativeSolarSourceAssets.Cpu cpu) {
        var row=phase.cast.emitter(request.definition().sequence(),request.workIndex()).getAsJsonArray("particles").get(request.row().ordinal()).getAsJsonObject();
        var selectors=row.getAsJsonArray("selectors");
        if(selectors.size()!=request.row().sourceLocationCount())throw new IllegalArgumentException("Original selector count differs");
        List<List<NativeSolarWork33.Pose>> arrays=new ArrayList<>();
        for(var selector:selectors)arrays.add(phase.poses(selector.getAsInt()));
        return new NativeSolarParticleLocations.Bound(NativeSolarParticleLocations.Source.read(cpu.originalSource(),selectors.size()),arrays);
    }
    private float[] motion(){return phase.motion();}
    @Override public int originalDynamicParticle(int index){throw new IllegalArgumentException("No dynamic particle rows declared in this skill");}
    @Override public int originalSequenceActor24(){return phase.actorId;}
    @Override public long originalClock10D1D20(){return phase.cast.sourceNow();}
    @Override public long originalStopClock141B2A0(){return phase.cast.sourceNow();}
    @Override public NativeSolarWork4.SpawnResult originalSpawn18Fc410(NativeSolarWork4.SpawnRequest request){return batch.allocate(this,request);}
    @Override public long originalParent13F5Af0(NativeSolarWork4.Effect first){batch.require(first);return first.identity.packed();}
    @Override public void originalPublish38E470(NativeSolarWork4.Effect effect){batch.require(effect).published=true;}
    @Override public void originalRecordTermination38B360(NativeSolarWork4.Effect effect){var e=batch.require(effect);e.terminationPoses.addAll(e.poses);}
    @Override public void originalRelease18Fda00(NativeSolarWork4.Effect effect){batch.require(effect);batch.entries.remove(effect.identity.poolHandle());}
    @Override public void originalPlacement77Bc10(NativeSolarWork4.Effect effect){var e=batch.require(effect);e.locations=locations(e.request,e.cpuSource);e.poses=e.locations.birthInputs();}
    @Override public void originalSpatialViewD68020(int handle,int view){batch.entries.get(handle).visible=view!=-1;}
    @Override public int originalOwner340(){return phase.cast.inputs.ownerViewClass();}
    @Override public int originalOwner341(){return phase.cast.inputs.ownerViewMask();}
    @Override public void originalSpatialFlagsD680F0(int handle,int a,int b){var e=Objects.requireNonNull(batch.entries.get(handle));e.viewClass=a;e.viewMask=b;}
    @Override public boolean originalViewPolicyD680C0(int a,int b){return phase.cast.inputs.forceVisible(a,b);}
}
'''
header='''package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.*;
import java.util.function.IntSupplier;

/** Original Work4/particle allocator with an explicit MC terrain/phase adapter.
 * Source u8 route selectors remain selectors; they are never interpreted as bone IDs.
 * Allocation IDs are local to one actual cast, with no native pool emulation. */
final class NativeThermiteParticleScene implements NativeSolarWork4.Scene {
'''
target=folder/'NativeThermiteParticleScene.java'
if target.exists():raise FileExistsError(target)
target.write_text(header+batch+tail,encoding='utf8')
