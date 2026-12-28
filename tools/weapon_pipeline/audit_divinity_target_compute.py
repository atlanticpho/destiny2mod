"""Check only the actual target-response GPU dependencies and saved source.

This validates source sphere-generation math; it does not assert that Judgment
dispatches these shared target responses or bind scene inputs to an MC cage.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
from pathlib import Path
import struct


def sha(data):
    return hashlib.sha256(data).hexdigest()


def read(path):
    return json.loads(path.read_text(encoding='utf-8-sig'))


def original(path, kind):
    data = path.read_bytes()
    meta = read(path.with_suffix('.json'))
    if sha(data) != meta['sha256'].lower() or meta['metadata']['Reference']['Hash32'] != kind:
        raise ValueError('Original resource identity/SHA differs: ' + str(path))
    return data


def run(root):
    folder = _project_path(root/'target-compute')
    materials = {r['material']: r for r in read(folder/'compute/materials.json')}
    pairs = (
        ('80A5B993', ('80A5B98D','80A5B98E','80A5B98F'), .25, (2.,3.), 5.),
        ('80A5B9A4', ('80A5B996','80A5B997','80A5B99A'), 1., (1.,2.), 20.),
    )
    layers = []
    for tag, refs, birth_radius, lifetime, correction in pairs:
        declaration = original(_project_path(root/'target-particles/raw'/f'{tag}.bin'),0x80806920)
        if len(declaration) != 72:
            raise ValueError('Particle declaration size differs')
        stages = []
        for offset, resource, role in zip((8,12,20),refs,('birth','update','prepare')):
            if struct.unpack_from('<I',declaration,offset)[0] != int(resource,16):
                raise ValueError('Compute ownership differs')
            material = original(folder/'raw'/f'{resource}.bin',0x80806DAA)
            binary = (folder/'compute'/f'{resource}_Compute.bin').read_bytes()
            source = (folder/'compute'/f'{resource}_Compute.hlsl').read_bytes()
            row = materials[resource]
            if not binary.startswith(b'DXBC') or sha(binary) != row['dxbc_sha256']:
                raise ValueError('Compute shader bytes differ')
            # Decompiler source is an inspection aid. Its unsupported UAV/thread
            # declarations are preserved, not silently made executable HLSL.
            text = source.decode('utf-8')
            if role == 'birth' and ('rsqrt(' not in text or 'cb9[' not in text):
                raise ValueError('Sphere birth/transform source differs')
            shell_source = ('float2(4,0.5) + float2(2,0.25)' if tag=='80A5B9A4'
                            else 'r0.w = r0.w * 0.5 + 0.25;')
            if role == 'update' and shell_source not in text:
                raise ValueError('Random shell correction source differs')
            stages.append(dict(role=role,declaration_offset=offset,material=resource,
                material_sha256=sha(material),shader=row['shader'],dxbc_sha256=sha(binary),
                hlsl_sha256=sha(source),tfx_bytecode=row['bytecode'],
                textures=row['textures'],cbuffer_vector_count=len(row['cbuffer']),
                hlsl_is_decompiler_inspection_not_compilable_source=True))
        layers.append(dict(particle=tag,declaration_sha256=sha(declaration),stages=stages,
            original_source_sphere_generation_verified=True,
            birth_local_position='normalize(randomCube) * radius, followed by source relative-quaternion transform',
            birth_local_radius=birth_radius,birth_local_radial_speed=2.,
            source_particle_lifetime_range=list(lifetime),
            update_shell_target_radius='0.25 + 0.5 * saturate(original birth random)',
            update_radial_velocity_correction=correction,
            update_is_not_a_hard_radius_bound=True,
            update_external_inputs=['emitter transform cb9','native scene transform cb0[25..28]',
                'native frame/elapsed time','3D turbulence texture80D8A478',
                'native scene field textures and external force/velocity'],
            world_target_identity_verified=False,judgment_cage_dispatch_verified=False))
    return dict(schema='destiny2mod.divinity.target-compute-source.v1',layers=layers,
        scope='The six non-null compute dependencies of two actual80C3A420 particles only.',
        sprite_geometry_does_not_exclude_sphere_composition=True,
        latest_cpu_descriptor_bank255_semantics_not_needed_to_identify_these_gpu_paths=True,
        original_world_cage_chain_closed=False,correct_original_cage_renderer_installed=False,
        runtime_modified=False,combat_or_collision_modified=False,
        remaining_boundary='Judgment critical-volume dispatch to the actual FX handle and its source target/frame/scene input bindings.')


if __name__=='__main__':
    root=_project_path(Path('build/divinity-world-cage-20261008'))
    result=run(root)
    output=_project_path(root/'target-compute-source-review.json')
    output.write_text(json.dumps(result,indent=2,ensure_ascii=False,allow_nan=False)+'\n',encoding='utf-8')
    print(dict(output=str(output),particles=len(result['layers']),compute_materials=6,
        source_sphere_generation=True,judgment_dispatch=False,renderer_modified=False))
