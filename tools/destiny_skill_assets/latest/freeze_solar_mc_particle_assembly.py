"""Freeze the grenade's concrete MC particle wiring; execute no effect/formula."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import collections
import json
import re
import struct
from pathlib import Path
import prepare_solar_grenade_field_owner as base

FULL = base.EV / 'solar_grenade_full_source_closure_run1'
JAVA = base.ROOT / 'src/main/java/com/atlanticpho/destiny2mod/client/render'


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--out', type=Path, required=True)
    a = p.parse_args()
    if a.out.exists():
        raise FileExistsError('Keep earlier static receipts unchanged')
    pins = base.raw(JAVA / 'NativeSolarSourceAssetPins.java').decode('utf8')
    resource = re.search(r'CATALOG\s*=\s*"destiny2mod:([^"]+)"', pins).group(1)
    resource_root = base.ROOT / 'src/main/resources/assets/destiny2mod'
    catalog_path = resource_root / resource
    catalog = base.read(catalog_path)
    stages = {(r['material'], r['stage']): r for r in catalog['stages']}
    rows, virtual = [], []
    for particle in catalog['particles']:
        cpu = catalog['CPU'][particle['slots']['0']]
        raw = base.raw(resource_root / cpu['source']['resource'].split(':', 1)[1])
        flags = struct.unpack_from('<I', raw, 0x44)[0]
        gpu = particle['slots']['8'] != 'FFFFFFFF'
        if gpu != bool(flags & 0x10):
            raise ValueError('Owned GPU resource presence differs from775BA0 bit19')
        rows.append(dict(particle=particle['tag'], cpu=particle['slots']['0'],
                         source_flags44=flags, skip_cpu_bit19=gpu, source_queue14F=raw[0x14F],
                         source_pass14E=raw[0x14E], resolution_group151=raw[0x151],
                         cpu_render_rows14C=raw[0x14C], gpu_prepared_rows14D=raw[0x14D],
                         original72_signed_0E_scalar=struct.unpack_from('<h', base.raw(resource_root / particle['source']['resource'].split(':', 1)[1]), 0x10)[0],
                         source=cpu['source']))
        missing_slot = {'80C31140': 2, '80C31150': 2, '80C33F03': 3,
                        '80D8E042': 3, '80C3574F': 3}.get(particle['slots']['0'])
        if missing_slot is None:
            continue
        shader_rows, read_slots = [], set()
        for (tag, stage), source in stages.items():
            if tag not in particle['slots'].values() or 'C_cb9' not in source['ABI']['cbuffers']:
                continue
            wrapper_path = resource_root / source['wrapper']['resource'].split(':', 1)[1]
            wrapper = base.raw(wrapper_path).decode('utf8')
            code = '\n'.join(line for line in wrapper.splitlines() if not line.lstrip().startswith('uniform '))
            indexes = re.findall(r'C_cb10\[([^\]]+)\]', code)
            if not all(s.isdecimal() for s in indexes):
                raise ValueError('New dynamic location consumer requires its real domain')
            read_slots.update(int(s) for s in indexes)
            shader_rows.append(dict(material=tag, stage=stage, actual_CB10_reads=sorted(set(map(int, indexes))),
                                    source_body_sha256=source['body_sha256'], wrapper=base.ref(wrapper_path),
                                    CB9_addressing='DXBC-derived CB10 physical offsets plus bounded source group ordinal'))
        if missing_slot in read_slots:
            raise ValueError('An alleged padding location is actually consumed')
        virtual.append(dict(particle=particle['tag'], cpu=particle['slots']['0'],
                            unwritten_physical_slot=missing_slot, actual_consumed_slots=sorted(read_slots),
                            stages=shader_rows, policy='unread transport padding only; no identity and no CPU written mask'))
    files = ['NativeSolarMcParticleCollector.java', 'NativeSolarMcParticleScene.java', 'NativeSolarMcParticleRecords.java',
             'NativeSolarParticleCpu.java', 'NativeSolarMcParticleBuffers.java', 'NativeSolarMcParticleRenderer.java',
             'NativeSolarMcParticleGeometry.java', 'NativeSolarMcParticleScopes.java', 'NativeSolarParticleTransformPack.java',
             'NativeSolarParticleGpuOrder.java', 'NativeSolarParticlePrepare.java', 'NativeSolarParticleRecordUpdate.java',
             'NativeSolarParticleBirthHistory.java', 'NativeSolarParticleLocations.java', 'NativeSolarWork4LocationSources.java',
             'NativeSolarMcParticleMrtRenderer.java', 'NativeSolarMcParticleSort.java', 'NativeSolarMcParticleDepth.java',
             'NativeSolarMaterialGl.java']
    a.out.mkdir(parents=True)
    report = dict(item=2216698406, verification='static source/field/wiring freeze; not a runtime result',
        active_catalog=base.ref(catalog_path), tool=base.ref(_project_path(Path(__file__)).resolve()),
        source_files=[base.ref(JAVA / name) for name in files], particles=rows, virtual_locations=virtual,
        counts=dict(particles=len(rows), unique_cpu=len({r['cpu'] for r in rows}),
                    gpu_particles=sum(r['skip_cpu_bit19'] for r in rows),
                    cpu_particles=sum(not r['skip_cpu_bit19'] for r in rows),
                    pass_group=dict(collections.Counter(f"{r['source_pass14E']}/{r['resolution_group151']}" for r in rows))),
        execution_order=['one CPU collect per cast', 'old age compact before births', 'stage1 and actual burst/rate/distance',
                         'CPU6/2/3 birth and source4 update', 'CPU category22 world field publication',
                         'source queue2 then1, each native modes0/1/2', 'source slot20 prepare',
                         'source CPU14C or prepared14D geometry', 'stable source category7 sort and resolution transitions',
                         'actual four MRT group1 mask/upres, category8 distortion', 'history publication and GPU pingpong'],
        explicit_mc_inputs=dict(allocation='cast-owned buffers and identities; capacity growth preserves previous GPU bytes',
            highest_authored_LOD='27:71=0', extra_draw_opacity='27:77=1; original descriptor32/alpha curves retained',
            gravity_source_units_per_second_squared=9.80665, initial_motion='actual Node.pose.velocityPerSecond',
            later_motion='actual consecutive selected birth-pose difference divided by actual frame delta',
            detached_records='last real pose arrays retained until old records drain',
            original_null_SRV='typed zero-read source -1/null API branch, not an absent source texture',
            frame_serial='NativeSolarFrameReceipt.pendingSerial; receipts published only after the whole particle frame'),
        bridges=dict(callback='NativeSolarMcParticleScene + Work4Factory', records='NativeSolarMcParticleRecords',
            GPU='NativeSolarParticleGpuOrder + actual slot8/12/20 shaders', raster='NativeSolarMcParticleGeometry/Renderer',
            compositor='NativeSolarMcParticleMrtRenderer; no pass19 substitute',
            retirement='retireAbsent releases record lists and actual per-cast GL buffers/SRVs'),
        derived_domain=dict(source=base.ref(JAVA / 'NativeSolarRouteSources.java'),
            maximum_count='all owned source route groups have count1 except3109E group1 count6',
            count6_consumers='3109E Work4/5 ->3109A/3109C, both CPU definitions have zero derived locations',
            result='the current owned derived transform domains have at most one pose; no vectorized output is omitted'),
        remaining=['whole-skill C304 conditional lifecycle mapping owned by parent team',
                   'whole-skill integration build/runtime/visual acceptance not run'],
        formulas_evaluated=False, Java_compiled=False, shader_compiled=False, VM_run=False, GL_run=False, MC_run=False,
        runtime_admitted=False, whole_skill_test_allowed=False, complete_skill=False)
    base.save(a.out / 'report.json', report)
    print(json.dumps({'report': str(a.out / 'report.json'), 'counts': report['counts'], 'virtual_slots': len(virtual)}, ensure_ascii=False))


if __name__ == '__main__':
    main()
