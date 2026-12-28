"""Current serialized primary controls and bounded current control-rig math.

This is the supported replacement for compatibility *primary* sampling. It does
not execute gameplay selection, the enclosing blend/auxiliary dispatcher or IK.
Output names deliberately differ from legacy decoded samples so a whole-weapon
exporter cannot mistake this explicit primary contract for a complete clip.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path

import argparse
from collections import Counter
import hashlib
import json
from pathlib import Path
import re
import struct
import sys

PROJECT = _project_path(Path(__file__)).resolve().parents[2]
CURRENT = _project_path(PROJECT / 'tools/destiny_skill_assets/latest')
# These are the current source-only implementation modules, not the retired
# oracle directory. No executable, host DLL or old sample is loaded here.
for directory in (CURRENT, _project_path(PROJECT / 'tools/weapon_pipeline'), _project_path(PROJECT / 'build/weapon-tools/python')):
    value = str(directory)
    if value not in sys.path:
        sys.path.insert(0, value)

import numpy as np
import unicorn
from unicorn import x86_const as ux
import current_control_codec as codec
import current_auxiliary_channels as named_channels
import current_auxiliary_pose as auxiliary_source
import current_pose_selection as pose_selection
import probe_current_default_solver as solver
from solve_current_primary_controls import PrimarySolver, CONTROL, ROOT_START, ROOT_END, ROOT_BYTES, POISON_A, POISON_B, MASK_EXPECTED
from divinity_current_native_index import BASE, CurrentNativeIndex
from trace_action_graph import typed
from trace_player import resource

IMAGE = _project_path(PROJECT / 'build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin')
IMAGE_SHA = '215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064'
BACKEND = 'DESTINY2_245048_current_primary_controls_and_DC9D80_v1'
EXPECTED_EXE_SHA = 'cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3'
BACKEND_SOURCE_VERSION = '245048.26.10.05.2202.v500_live.main'
SCHEMA = 'current_primary_pose_v1'


def sha(data):
    return hashlib.sha256(data).hexdigest()


def dependencies():
    paths = [_project_path(Path(__file__)), _project_path(Path(codec.__file__)), _project_path(Path(named_channels.__file__)), _project_path(Path(auxiliary_source.__file__)), _project_path(Path(pose_selection.__file__)), CURRENT/'current_codec_primitives.py',
        _project_path(Path(solver.__file__)), CURRENT/'solve_current_primary_controls.py',
        CURRENT/'trace_action_graph.py', CURRENT/'trace_player.py',
        _project_path(PROJECT/'tools/weapon_pipeline/divinity_current_native_index.py'),
        _project_path(PROJECT/'tools/weapon_pipeline/source_byte_equivalence.py')]
    return {p.relative_to(PROJECT).as_posix(): sha(p.read_bytes()) for p in paths}


def capability():
    return dict(backend=BACKEND, primary_controls=True, conditional_primary_rig_math=True,
        source_frame_time=True, named_source_channels_available=True, compatibility_backend=False, legacy_cache_reuse=False,
        source_auxiliary_rows_available=True, source_auxiliary_active_selection_available=True, source_auxiliary_rows_applied_to_primary=False,
        whole_clip_blend_aux=False, whole_weapon_export=False, external_ik=False,
        supported_nodes=[1,128], stream_mode_is_not_composition=True)


class CurrentPrimaryVM(PrimarySolver):
    """Generalize the already audited current math's extents, not its code ABI."""
    def __init__(self, native, rig, skeleton, descriptors, defaults, nodes, binds, inverses):
        self.nodes = len(nodes)
        self.extent = self.nodes * 32
        if not 1 <= self.nodes <= 128 or {len(v) for v in (descriptors,defaults,binds,inverses)} != {self.nodes}:
            raise ValueError('Current primary solver requires equal bounded source arrays')
        super().__init__(native,rig,skeleton,descriptors,defaults,nodes,binds,inverses)
        self.data_ranges = [(a,CONTROL+self.extent if a==CONTROL else b) for a,b in self.data_ranges]
        self.u.hook_add(unicorn.UC_HOOK_MEM_INVALID,self.on_invalid)
        admitted = {i.address-BASE:i for a,b,_ in native.groups[0xDC9D80]
                    for i in native.md.disasm(native.image[a:b],BASE+a)}
        for at,expected in MASK_EXPECTED.items():
            ins = admitted[at]
            if ins.mnemonic+' '+ins.op_str != expected:
                raise ValueError('Current output dependency proof changed')
        flow = [i for at,i in admitted.items() if 0xDC9F83<=at<0xDCA003]
        if any(i.mnemonic.startswith('j') or i.mnemonic in ('call','ret') for i in flow):
            raise ValueError('Masked dead-read proof has intervening control flow')
        self.initialize_root_pair()
        self.initialize_masks()

    def on_invalid(self, vm, access, address, size, value, extra):
        self.reject = f'Current primary unmapped/protected memory {address:X}+{size}'
        return False

    def on_memory(self, vm, access, address, size, value, extra):
        # Keep the source VM's exact code/data admission; replace only the
        # parent's fixed 72-record audit with the actual typed source extent.
        solver.VM.on_memory(self,vm,access,address,size,value,extra)
        if not self.solve_active or not solver.OUTPUT<=address<address+size<=solver.OUTPUT+self.extent:
            return
        relative = address-solver.OUTPUT
        extent = set(range(relative,relative+size))
        if access==unicorn.UC_MEM_WRITE:
            self.solver_written.update(extent)
            self.available.update(extent)
            return
        missing = extent-self.available
        if relative<32:
            self.root_reads+=1
        if not missing:
            return
        pc=vm.reg_read(ux.UC_X86_REG_RIP)-BASE
        if pc!=0xDC9F9C or not 16<=relative%32<relative%32+size<=32:
            self.poison_live_reads+=1
            raise ValueError(f'Unproved current output read-before-write {pc:X}')
        self.masked_dead_reads[(pc,relative//32)]+=1

    def solve(self, controls, poison=POISON_A):
        values=np.asarray(controls,dtype='<f4')
        if values.shape!=(self.nodes,8) or not np.isfinite(values).all():
            raise ValueError('Invalid current primary input extent or values')
        self.u.mem_protect(CONTROL,4096,unicorn.UC_PROT_READ|unicorn.UC_PROT_WRITE)
        self.u.mem_write(CONTROL,values.tobytes())
        self.u.mem_protect(CONTROL,4096,unicorn.UC_PROT_READ)
        self.u.mem_write(solver.OUTPUT,struct.pack('<I',poison)*(self.extent//4))
        self.registers()
        self.u.reg_write(ux.UC_X86_REG_RBP,solver.CONTEXT+0x20)
        self.u.reg_write(ux.UC_X86_REG_R12,solver.OUTPUT)
        self.u.reg_write(ux.UC_X86_REG_RAX,self.nodes)
        self.root_active=True
        try:
            self.u.emu_start(BASE+ROOT_START,BASE+ROOT_END,count=100)
        finally:
            self.root_active=False
        if self.u.reg_read(ux.UC_X86_REG_RIP)!=BASE+ROOT_END or bytes(self.u.mem_read(solver.OUTPUT,32))!=ROOT_BYTES:
            raise ValueError('Current caller root initialization failed')
        rsp=self.registers()
        for name,value in (('RCX',solver.CONTEXT),('RDX',0),('R8',self.nodes-1),('R9',0x3FE)):
            self.u.reg_write(getattr(ux,'UC_X86_REG_'+name),value)
        self.u.mem_write(rsp+0x28,struct.pack('<QQQ',CONTROL,self.nodes,solver.OUTPUT))
        self.solver_written=set()
        self.available=set(range(32))
        self.masked_dead_reads=Counter()
        self.root_reads=self.poison_live_reads=0
        self.solve_active=True
        before=self.count
        try:
            self.u.emu_start(BASE+0xDC9D80,solver.STOP,count=3000000)
        finally:
            self.solve_active=False
        if self.u.reg_read(ux.UC_X86_REG_RIP)!=solver.STOP:
            raise ValueError('Current solver exceeded its instruction bound')
        raw=bytes(self.u.mem_read(solver.OUTPUT,self.extent))
        if len(self.solver_written)!=self.extent or not np.isfinite(np.frombuffer(raw,'<f4')).all():
            raise ValueError('Current primary output did not fully overwrite poison')
        return np.frombuffer(raw,'<f4').reshape(self.nodes,8).copy(),dict(
            instructions=self.count-before,output_bytes_written=len(self.solver_written),
            live_nonroot_reads_before_write=self.poison_live_reads,
            dead_masked_reads=sum(self.masked_dead_reads.values()))


class CurrentPoseDecoder:
    def __init__(self, raw, rig_tag, skeleton_tag, extraction_receipt, *, image=IMAGE,
                 frozen_bootstrap=None, source_equivalence=None):
        self.raw=_project_path(Path(raw)).resolve()
        lock_path=_project_path(PROJECT/'art/abilities/d2_skills_245048_20261010/source_lock_extended.json')
        lock=json.loads(lock_path.read_text(encoding='utf8'))
        if lock.get('exe_sha256')!=EXPECTED_EXE_SHA:
            raise ValueError('Current backend/executable lock differs')
        executable=_project_path(Path(lock['game_path']))/'destiny2.exe'
        executable_admission='installed_executable_sha256'
        bootstrap_sha=None
        if frozen_bootstrap is not None:
            # An updated live install cannot identify an older mapped image.
            # Explicit offline conversion is admitted only by its retained
            # original bootstrap identity, image digest and SHA512 proof chain.
            proof_path=_project_path(Path(frozen_bootstrap))
            proof_bytes=proof_path.read_bytes();proof=json.loads(proof_bytes)
            equivalence_path=proof_path.parent.parent/'bootstrap-sha512-equivalence.json'
            equivalence_bytes=equivalence_path.read_bytes();equivalence=json.loads(equivalence_bytes)
            if (proof.get('executable_sha256')!=EXPECTED_EXE_SHA
                    or proof.get('synthetic_image_sha256')!=IMAGE_SHA
                    or proof.get('host_game_execution') is not False
                    or proof.get('synthetic_image_is_not_a_native_executable') is not True
                    or proof.get('sha512_equivalence_receipt_sha256')!=sha(equivalence_bytes)
                    or equivalence.get('executable_sha256')!=EXPECTED_EXE_SHA
                    or equivalence.get('all_context_bytes_match') is not True
                    or equivalence.get('original_current_instructions_emulated') is not True
                    or equivalence.get('old_native_abi_admitted') is not False):
                raise ValueError('Frozen current image has no matching original bootstrap proof chain')
            executable_admission='frozen_original_bootstrap_and_extraction_receipts'
            bootstrap_sha=sha(proof_bytes)
        else:
            with executable.open('rb') as stream:
                if hashlib.file_digest(stream,'sha256').hexdigest()!=EXPECTED_EXE_SHA:
                    raise ValueError('Installed current game changed; refresh/revalidate backend first')
        self.rig_tag,self.skeleton_tag=rig_tag.upper(),skeleton_tag.upper()
        rows=json.loads(_project_path(Path(extraction_receipt)).read_text(encoding='utf-8-sig'))
        if not isinstance(rows,list):
            raise ValueError('Current extraction receipt must be a list')
        self.rows={r['hash'].upper():r for r in rows if r.get('status')=='extracted'}
        if len(self.rows)!=len(rows):
            raise ValueError('Duplicate/failed current extraction rows')
        if any(re.fullmatch('[0-9A-F]{8}',tag) is None for tag in self.rows):
            raise ValueError('Invalid current extraction tag identity')
        self.source_admission = None
        if source_equivalence is not None:
            from source_byte_equivalence import validate
            self.source_admission = validate(rows, source_equivalence, BACKEND_SOURCE_VERSION)
        self.native=CurrentNativeIndex(image,expected_sha=IMAGE_SHA)
        self.rig=self.read_raw(self.rig_tag)
        self.skeleton=self.read_raw(self.skeleton_tag)
        r,s=resource(self.rig,24),resource(self.skeleton,24)
        if r is None or s is None or r[0]!=0x80808B5F or s[0]!=0x808081DE:
            raise ValueError('Not current typed control-rig/skeleton resources')
        specs=[(self.rig,r[1]+0xB8,52,0x80808C56),(self.rig,r[1]+0xC8,32,0x80809F4F),
            (self.skeleton,s[1]+0x90,16,0x80808642),(self.skeleton,s[1]+0xA0,32,0x80809F4F),
            (self.skeleton,s[1]+0xB0,32,0x80809F4F)]
        self.arrays=[typed(data,head,stride,cls) for data,head,stride,cls in specs]
        self.count=len(self.arrays[2])
        if not 1<=self.count<=128 or {len(v) for v in self.arrays}!={self.count}:
            raise ValueError('Current typed rig dimensions disagree or exceed admitted memory')
        desc=self.arrays[0]
        targets=[struct.unpack_from('<h',self.rig,p+0x2C)[0] for p in desc]
        if sorted(targets)!=list(range(self.count)):
            raise ValueError('Descriptor output targets are not a complete permutation')
        self.groups=[self.rig[p:p+8] for p in typed(self.rig,r[1]+0xA8,8,0x80808C5F)]
        if sum(struct.unpack_from('<H',row,4)[0] for row in self.groups)!=self.count:
            raise ValueError('Current ordered group total differs from rig')
        self.vm=CurrentPrimaryVM(self.native,self.rig,self.skeleton,*self.arrays)
        self.selection_vm=pose_selection.SelectionVM(self.native)
        self.provenance=dict(schema=SCHEMA,backend=BACKEND,current_image_sha256=self.native.sha256,
            current_executable_sha256=EXPECTED_EXE_SHA,extraction_receipt_sha256=sha(_project_path(Path(extraction_receipt)).read_bytes()),
            executable_admission=executable_admission,frozen_bootstrap_sha256=bootstrap_sha,
            source_input_admission=self.source_admission,
            rig=self.rig_tag,skeleton=self.skeleton_tag,rig_sha256=sha(self.rig),skeleton_sha256=sha(self.skeleton),
            tool_sha256=dependencies(),capability=capability(),
            actual_runtime_rig_selection_verified=False,whole_clip_decoded=False,external_ik_applied=False,
            whole_weapon_export_allowed=False,source_view_verified=False)

    def read_raw(self, tag):
        tag=tag.upper()
        if re.fullmatch('[0-9A-F]{8}',tag) is None or tag not in self.rows:
            raise ValueError('Raw resource has no current extraction receipt: '+tag)
        row=self.rows[tag]
        if row.get('source_version')!=BACKEND_SOURCE_VERSION and self.source_admission is None:
            raise ValueError('Current extractor/backend version differs')
        data=(self.raw/(tag+'.bin')).read_bytes()
        if sha(data)!=row['sha256'] or len(data)!=row['bytes'] or struct.unpack_from('<Q',data)[0]!=len(data):
            raise ValueError('Current raw source differs from extraction receipt: '+tag)
        return data

    def inspect(self, tag):
        data=self.read_raw(tag)
        if self.rows[tag.upper()].get('class')!='80808BE0':
            raise ValueError('Current clip source class differs')
        clip=codec.parse_clip(data)
        if (clip['model_nodes'],clip['channel_span'])!=(self.count,self.count):
            raise ValueError('Clip/current rig dimensions disagree')
        groups=[data[p:p+8] for p in typed(data,0x170,8,0x80808C5F)]
        if groups!=self.groups:
            raise ValueError('All ordered current clip/rig groups must agree')
        if data[0x181]!=0:
            raise NotImplementedError('Current layered composition needs an explicit source composition contract')
        _,presence=codec.evaluate_clip(clip,0.)
        if not presence.all():
            raise NotImplementedError('Sparse primary lanes require a source-owned base/layer contract; defaults are not guessed')
        return data,clip

    def sample(self, tag, source_frame_times, *, include_named_channels=False, include_auxiliary_source_rows=False):
        data,clip=self.inspect(tag)
        times=np.asarray(source_frame_times,dtype='<f8')
        if times.ndim!=1 or not len(times) or not np.isfinite(times).all() or np.any(times<0) or np.any(times>clip['frames']-1):
            raise ValueError('Current sample times must be within the actual source-frame range')
        if include_named_channels:
            named_channels.parse_named_channels(data)
        if include_auxiliary_source_rows:
            auxiliary_source.parse_source_rows(data)
        controls,poses,audits=[],[],[]
        for time in times:
            values,presence=codec.evaluate_clip(clip,float(time))
            if not presence.all():
                raise ValueError('Current primary presence changed across samples')
            pose,audit=self.vm.solve(values)
            if not poses:
                other,_=self.vm.solve(values,POISON_B)
                if pose.tobytes()!=other.tobytes():
                    raise ValueError('Current primary output depends on detection poison')
            controls.append(values);poses.append(pose);audits.append(audit)
        auxiliary=[]
        for pointer in (0x20,0x28,0x30,0x38,0x60,0x68):
            value=resource(data,pointer)
            if value is not None:
                auxiliary.append(dict(pointer_offset=pointer,source_class=f'{value[0]:08X}',payload_offset=value[1],applied=False))
        arrays=dict(source_frame_times=times,primary_controls_xyzw_xyzs=np.stack(controls),
            conditional_primary_object_poses_xyzw_xyzs=np.stack(poses))
        named_report=None
        if include_named_channels:
            named_arrays,named_report=named_channels.sample_named_channels(data,times,self.native)
            if arrays.keys() & named_arrays.keys():
                raise ValueError('Current named-channel outputs overlap primary outputs')
            arrays.update(named_arrays)
        source_auxiliary_report=None
        selection_report=None
        if include_auxiliary_source_rows:
            source_arrays,source_auxiliary_report=auxiliary_source.sample_source_rows(data,times,self.native)
            if arrays.keys() & source_arrays.keys():
                raise ValueError('Current auxiliary-source outputs overlap primary/named outputs')
            arrays.update(source_arrays)
            selection_report=pose_selection.select(data,self.rig,self.native,self.selection_vm)
            arrays['auxiliary_source_active_mask']=np.array([r['active'] for r in selection_report['source_rows']],dtype=bool)
        report=dict(tag=tag.upper(),source_sha256=sha(data),frames=clip['frames'],samples=len(times),
            source_frame_times=times.tolist(),stream_mode_raw=clip['mode_raw'],composition_mode_raw=data[0x181],
            full_primary_SRT_present=True,ordered_groups_exact=True,conditional_current_solver_executed=True,
            poison_independence=True,auxiliary_streams=auxiliary,audits=audits,whole_clip_decoded=False,
            named_source_channels_requested=include_named_channels,named_source_channels=named_report,
            source_auxiliary_rows_requested=include_auxiliary_source_rows,source_auxiliary_rows=source_auxiliary_report,
            source_auxiliary_selection=selection_report)
        return arrays,report


def run(raw, rig, skeleton, receipt, clips, output, *, samples_per_frame=1, include_named_channels=False, include_auxiliary_source_rows=False):
    output=_project_path(Path(output)).resolve()
    if output.exists():
        raise FileExistsError('Current output already exists; use a fresh directory')
    if not isinstance(samples_per_frame,int) or not 1<=samples_per_frame<=16:
        raise ValueError('Current source sampling density must be an integer from 1 to16')
    decoder=CurrentPoseDecoder(raw,rig,skeleton,receipt)
    # Validate every requested input before creating any output directory.
    headers={tag:decoder.inspect(tag)[1] for tag in dict.fromkeys(clips)}
    if include_named_channels:
        for tag in headers:
            named_channels.parse_named_channels(decoder.read_raw(tag))
    if include_auxiliary_source_rows:
        for tag in headers:
            auxiliary_source.parse_source_rows(decoder.read_raw(tag))
    if not headers:
        raise ValueError('At least one current clip is required')
    output.mkdir(parents=True)
    report=dict(**decoder.provenance,status='RUNNING',clips=[],failures=[])
    report['named_source_channels_requested']=include_named_channels
    report['source_auxiliary_rows_requested']=include_auxiliary_source_rows
    suffix='.current_primary.npz';success='PASS_CURRENT_PRIMARY_ONLY'
    if include_named_channels and include_auxiliary_source_rows:
        report['schema']='current_primary_named_and_auxiliary_sources_v1'
        suffix='.current_primary_named_aux_sources.npz';success='PASS_CURRENT_PRIMARY_NAMED_AND_AUXILIARY_SOURCES'
    elif include_named_channels:
        report['schema']='current_primary_and_named_channels_v1'
        suffix='.current_primary_named.npz';success='PASS_CURRENT_PRIMARY_AND_NAMED_CHANNELS'
    elif include_auxiliary_source_rows:
        report['schema']='current_primary_and_auxiliary_sources_v1'
        suffix='.current_primary_aux_sources.npz';success='PASS_CURRENT_PRIMARY_AND_AUXILIARY_SOURCES'
    try:
        for tag,header in headers.items():
            times=np.linspace(0,header['frames']-1,(header['frames']-1)*samples_per_frame+1)
            arrays,row=decoder.sample(tag,times,include_named_channels=include_named_channels,include_auxiliary_source_rows=include_auxiliary_source_rows)
            path=output/(tag.upper()+suffix)
            with path.open('xb') as stream:
                np.savez_compressed(stream,**arrays)
            row.update(output=path.name,output_sha256=sha(path.read_bytes()))
            report['clips'].append(row)
        if dependencies()!=decoder.provenance['tool_sha256']:
            raise ValueError('Current decoder dependencies changed during sampling')
        report['status']=success
    except Exception as error:
        report['status']='FAIL'
        report['failures'].append(dict(type=type(error).__name__,error=str(error)))
        raise
    finally:
        (output/'current_primary_report.json').write_text(json.dumps(report,indent=2),encoding='utf8')
    return report


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--raw',type=Path,required=True)
    parser.add_argument('--rig',required=True)
    parser.add_argument('--skeleton',required=True)
    parser.add_argument('--extraction-receipt',type=Path,required=True)
    parser.add_argument('--clips',nargs='+',required=True)
    parser.add_argument('--output',type=Path,required=True)
    parser.add_argument('--samples-per-frame',type=int,default=1)
    parser.add_argument('--include-named-channels',action='store_true',help='Decode supported current source-named tracks; no gameplay/bone binding is inferred')
    parser.add_argument('--include-auxiliary-source-rows',action='store_true',help='Decode current auxiliary rows and verify their native active-mask selection; final-pose combination is not applied')
    args=parser.parse_args()
    report=run(args.raw,args.rig,args.skeleton,args.extraction_receipt,args.clips,args.output,samples_per_frame=args.samples_per_frame,
        include_named_channels=args.include_named_channels,include_auxiliary_source_rows=args.include_auxiliary_source_rows)
    print(json.dumps(dict(status=report['status'],clips=len(report['clips']),samples=sum(c['samples'] for c in report['clips']),whole_clip_decoded=False)))


if __name__=='__main__':
    main()
