"""Preserve the latest named camera-global owner without guessing its fields.

The serialized native object currently has no decoded member descriptors.
Discovering the object is not sufficient to apply its floats to a projection.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import os
from pathlib import Path
import shutil
import struct
import math
import subprocess

from decode_action_selectors import fnv
from inspect_clips import array
from source_motion import read, write, sha
from source_render_globals import package_identity

HERE = _project_path(Path(__file__)).resolve().parent


def inspect(source):
    source = _project_path(Path(source))
    binding = read(source / 'camera_globals_binding.json')
    version = read(source / 'source_version.json')
    if (binding.get('schema') != 1 or binding.get('strategy') != 'DESTINY2_LATEST'
            or binding.get('named_root') != 'client_startup_globals'
            or binding.get('key_name') != 'camera_globals'
            or binding.get('key') != fnv('camera_globals')
            or version.get('strategy') != 'DESTINY2_LATEST'
            or not version.get('packages_fingerprint')):
        raise ValueError('Unverified named camera-global extraction')
    resources = {r['tag']: r for r in binding['resources']}
    if len(resources) != 2 or set(resources) != {binding['root'], binding['target']}:
        raise ValueError('Unexpected camera-global resource closure')
    payloads = {}
    for tag, record in resources.items():
        raw = (source / 'raw' / (tag + '.bin')).read_bytes()
        metadata = read(source / 'raw' / (tag + '.json'))
        if (sha(raw) != record['sha256'].lower() or sha(raw) != metadata['sha256'].lower()
                or len(raw) != record['bytes'] or struct.unpack_from('<Q', raw)[0] != len(raw)
                or metadata['metadata']['Reference']['Hash32'] != int(record['schema'], 16)):
            raise ValueError('Camera-global payload identity differs')
        payloads[tag] = raw
    if resources[binding['root']]['schema'] != '8080978C':
        raise ValueError('Unsupported startup assignment schema')
    startup = payloads[binding['root']]
    matches = []
    for at in array(startup, 8, 24):
        if struct.unpack_from('<I', startup, at)[0] == int(binding['key'], 16):
            matches.append(at)
    entries = array(startup, 8, 24)
    if (not entries or struct.unpack_from('<I', startup, entries[0] - 8)[0] != 0x8080870F
            or len(matches) != 1):
        raise ValueError('Named camera key missing from typed startup payload')
    at = matches[0]
    # Direct Tag64 storage includes tag32 + selector=1; don't guess hash64 forms.
    tag32, selector = struct.unpack_from('<II', startup, at + 8)
    if selector != 1 or tag32 != int(binding['target'], 16):
        raise ValueError('Unsupported camera-global Tag64 binding')
    report = dict(schema=1, strategy='DESTINY2_LATEST', status='resource_resolved_members_unresolved',
        resource_binding_verified=True, native_member_semantics_verified=False,
        native_global_values_recovered=False, projection_values_applied=False,
        binding={**binding, 'entry_offset': at, 'target_offset': at + 8},
        source_version=version,
        remaining=['Latest native camera_globals member layout and hip/ADS consumer have not been decoded.',
            'Do not assign angle semantics by scanning familiar float values or reusing old-version offsets.'])
    # This layout is admitted by a current compiler type join and execution of
    # 6F7640 -> 59D8C0 -> D70FD0, not by a familiar float in the payload.
    proof=read(HERE/'native_camera_defaults.json')
    target=resources[binding['target']]
    if (proof.get('latest_executable_verified')
            and version.get('steam',{}).get('build_id')==proof.get('steam_build_id')
            and target['schema']==proof.get('global_schema')
            and target['sha256'].lower()==proof.get('global_sha256')):
        values={}
        for name in ('hip','ads'):
            value=struct.unpack_from('<f',payloads[binding['target']],proof['global_'+name+'_offset'])[0]
            if not 0<value<math.pi:raise ValueError('Invalid current inherited camera angle')
            values[name+'_horizontal_degrees']=math.degrees(value)
        report.update(status='current_native_members_decoded',native_member_semantics_verified=True,
            native_global_values_recovered=True,decoded_fov=values,
            native_consumer={k:proof[k] for k in ('source_build','image_sha256','weapon_lookup_rva',
                'fov_reader_rva','global_getter_rva','global_hip_offset','global_ads_offset')},
            remaining=['Dynamic fp_camera provider selection remains separate from FOV inheritance.'])
    return report


def ensure(root, game, charm='D:/download/Charm_Latest', powershell=None, cache_root=None):
    identity = package_identity(game)
    cache = _project_path(Path(cache_root)) if cache_root else _project_path(Path(os.environ.get('LOCALAPPDATA', str(Path.home())))) / 'DestinyWeaponPipeline/camera_globals'
    source = cache / identity['packages_fingerprint']
    receipt = source / 'source_version.json'
    if not receipt.exists() or read(receipt) != identity:
        shell = powershell or shutil.which('pwsh')
        if not shell:
            raise ValueError('PowerShell 7 is required for latest camera globals')
        source.mkdir(parents=True, exist_ok=True)
        subprocess.run([shell, '-NoProfile', '-File', str(HERE / 'charm_bridge.ps1'), '-Action', 'camera-globals',
            '-GameDirectory', str(game), '-CharmDirectory', str(charm), '-OutputDirectory', str(source)], check=True)
        if package_identity(game) != identity:
            raise ValueError('Game packages changed during camera-global extraction')
        write(receipt, identity)
    report = inspect(source)
    destination = _project_path(Path(root) / 'source/camera_globals')
    destination.mkdir(parents=True, exist_ok=True)
    # Save the two owned resources and their metadata alongside every export.
    for name in ('camera_globals_binding.json', 'source_version.json'):
        shutil.copy2(source / name, destination / name)
    (destination / 'raw').mkdir(exist_ok=True)
    for resource in report['binding']['resources']:
        for extension in ('.bin', '.json'):
            name = resource['tag'] + extension
            shutil.copy2(source / 'raw' / name, destination / 'raw' / name)
    write(destination / 'report.json', report)
    return report


if __name__ == '__main__':
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('root', type=Path)
    p.add_argument('--game', required=True)
    p.add_argument('--charm', default='D:/download/Charm_Latest')
    p.add_argument('--powershell')
    p.add_argument('--cache', type=Path)
    a = p.parse_args()
    r = ensure(a.root, a.game, a.charm, a.powershell, a.cache)
    print({'target': r['binding']['target'], 'status': r['status'], 'projection_values_applied': False})
