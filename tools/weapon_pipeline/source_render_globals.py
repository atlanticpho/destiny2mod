"""Refresh named native rendering globals per installed package snapshot.

The resource identifier is discovered through Globals.RenderGlobals.Textures;
neither a particular package tag nor the lookup pixel hash is an input. Consumer
program hashes describe supported mathematics, not hard-coded texture identity.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import shutil
import subprocess

import numpy as np

from shared_textures import image_content

HERE = _project_path(Path(__file__)).resolve().parent
CONSUMERS = {
    'deferred_shading': '945cbe2532d2d088e013be7e64798369f8fcdc5f7b0a81b1fe9f8d1289d347e4',
    'debug_specular_color': '8a564637b243780618572a93042289caa8c9fb1a4aca7ccd1cf12821e54a7d06',
}


def read(path):
    return json.loads(_project_path(Path(path)).read_text(encoding='utf-8-sig'))


def write(path, value):
    path = _project_path(Path(path))
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')


def sha(data):
    return hashlib.sha256(data).hexdigest()


def package_identity(game):
    game = _project_path(Path(game)).resolve()
    packages = sorted((game / 'packages').glob('*.pkg'))
    if not packages:
        raise ValueError('Current Destiny packages are required to refresh native globals')
    signature = '\n'.join(f'{p.name}:{p.stat().st_size}:{p.stat().st_mtime_ns}' for p in packages)
    manifest = game.parent.parent / 'appmanifest_1085660.acf'
    steam = None
    if manifest.exists():
        match = re.search(r'"buildid"\s*"(\d+)"', manifest.read_text(encoding='utf-8-sig'))
        steam = dict(manifest=str(manifest), bytes_sha256=sha(manifest.read_bytes()), build_id=match[1] if match else None)
    return dict(strategy='DESTINY2_LATEST', game_directory=str(game), package_count=len(packages),
        packages_fingerprint=sha(signature.encode()), signature_basis='Sorted package name, byte size and mtime_ns; change invalidates source cache', steam=steam)


def install(source, resources):
    """Install a verified named lookup from an extraction, preserving raw halfs."""
    source, resources = _project_path(Path(source)), _project_path(Path(resources))
    document = read(source / 'render_globals.json')
    if document['strategy'] != 'DESTINY2_LATEST':
        raise ValueError('Latest render_globals extraction required')
    matches = [r for r in document['global_textures'] if r['name'] == 'IridescenceLookup']
    if len(matches) != 1:
        raise ValueError('Expected one named IridescenceLookup in current render globals')
    texture = matches[0]
    if texture['format'] != 'R16G16B16A16_FLOAT' or texture['srgb'] or texture['dimension'] != 'D2':
        raise ValueError('Unsupported native iridescence lookup format')
    width, height = int(texture['width']), int(texture['height'])
    if not 0 < width <= 2048 or not 0 < height <= 2048:
        raise ValueError('Lookup exceeds 2K limit')
    raw = (source / 'global_textures' / f"{texture['tag']}.pixels.bin").read_bytes()
    if len(raw) != width * height * 8 or not np.isfinite(np.frombuffer(raw, '<f2')).all():
        raise ValueError('Invalid native half-float payload')
    digest = sha(raw)
    if texture['pixels_sha256'].lower() != digest:
        raise ValueError('Native lookup payload hash mismatch')
    consumers = {}
    for name, verified_sha in CONSUMERS.items():
        named = [r for r in document['pipelines'] if r['name'] == name]
        if len(named) != 1:
            raise ValueError('Missing unique native rendering consumer: ' + name)
        tag = named[0]['material']
        bytecode = (source / 'materials' / f'{tag}_Pixel.bin').read_bytes()
        actual = sha(bytecode)
        if actual != verified_sha:
            raise ValueError(f'Native consumer changed: {name} {actual}; verify new material equation before publishing')
        consumers[name] = dict(material=tag, pixel_sha256=actual)
    source_version = read(source / 'source_version.json')
    if source_version['strategy'] != 'DESTINY2_LATEST':
        raise ValueError('Missing latest source version identity')
    image, preview_digest = image_content(source / 'global_textures' / f"{texture['tag']}.png")
    base = resources / 'assets/destiny2_shared'
    target = base / 'textures/by_content' / f'{digest}.rgba16f'
    preview = base / 'textures/by_content' / f'{preview_digest}.png'
    if target.exists() and sha(target.read_bytes()) != digest:
        raise ValueError('Installed immutable native lookup content conflicts')
    if preview.exists() and image_content(preview)[1] != preview_digest:
        raise ValueError('Installed immutable lookup preview conflicts')
    target.parent.mkdir(parents=True, exist_ok=True)
    if not target.exists():
        target.write_bytes(raw)
    if not preview.exists():
        image.save(preview, format='PNG', compress_level=9)
    manifest = dict(schema='destiny_iridescence_lut_v1', producer='weapon_pipeline.source_render_globals',
        strategy='DESTINY2_LATEST', source_version=source_version,
        render_globals=document['render_globals'], global_texture_tag=document['global_texture_tag'],
        source_texture=texture, source_consumers=consumers,
        resource=f'destiny2_shared:textures/by_content/{digest}.rgba16f',
        preview=f'destiny2_shared:textures/by_content/{preview_digest}.png', width=width, height=height,
        format='RGBA16F', byte_order='little-endian', row_order='source row-major; no vertical flip',
        color_space='linear; do not apply sRGB conversion', pixel_bytes_sha256=digest,
        sampling=dict(u='min(1, dot(normalize(N), normalize(V))^2)',
            v='saturate((stored_gbuffer_A * 255 - 127.5) / 128)', level=0, filter='min/mag linear',
            address='clamp', after_sample='sampleRGBA *= sampleRGBA'),
        native_alpha=dict(dye_active='gstack.a >= 0.156862751',
            dye_value='(selected.MaterialAdvancedParams.x + 128.5) / 256 if saturate(selected.MaterialParams.w) <= 0.0500000007, else -1',
            native_value='(cb0[2].x + 128.5) / 256 if saturate(gstack.a * 7.96875) <= 0.0500000007, else -1',
            final='dye_active ? dye_value : native_value', consumer_enabled='stored_gbuffer_A > 0.5'),
        composition=dict(tint='enabled ? baseRGB * lookupA_squared : baseRGB',
            F0='enabled ? lookupRGB_squared : vec3(0.04 * (1-metalness))',
            specular_color='tint * metalness + F0', diffuse_color='(1-metalness) * tint'),
        limitations=['Material response only; original scene lighting, exposure and bloom are separate.',
            'PNG is a preview, never runtime LUT input.',
            'The original GBuffer 8-bit UNORM storage is a numeric inference; raw and quantized alpha paths were independently tested.'])
    location = base / 'native/iridescence_lookup.json'
    write(location, manifest)
    return dict(manifest=str(location), manifest_sha256=sha(location.read_bytes()), source_version=source_version,
        source_texture=texture['tag'], resource=manifest['resource'], bytes_sha256=digest, consumers=consumers)


def ensure(resources, game, charm='D:/download/Charm_Latest', powershell=None, cache_root=None):
    """Refresh once per current package set, then install for every package build."""
    identity = package_identity(game)
    root = _project_path(Path(cache_root)) if cache_root else _project_path(Path(os.environ.get('LOCALAPPDATA', str(Path.home())))) / 'DestinyWeaponPipeline/render_globals'
    source = _project_path(root / identity['packages_fingerprint'])
    complete = source / 'source_version.json'
    shell = powershell or shutil.which('pwsh')
    if not complete.exists() or read(complete) != identity:
        if not shell:
            raise ValueError('PowerShell 7 is required to extract latest native rendering globals')
        source.mkdir(parents=True, exist_ok=True)
        def bridge(action, tags=None):
            command = [shell, '-NoProfile', '-File', str(HERE / 'charm_bridge.ps1'), '-Action', action,
                '-GameDirectory', str(game), '-CharmDirectory', str(charm), '-OutputDirectory', str(source)]
            if tags:
                tag_file = source / 'consumer_tags.txt'
                tag_file.write_text('\n'.join(tags) + '\n', encoding='ascii')
                command += ['-TagList', str(tag_file)]
            subprocess.run(command, check=True)
        bridge('render-globals')
        document = read(source / 'render_globals.json')
        tags = []
        for name in CONSUMERS:
            found = [r['material'] for r in document['pipelines'] if r['name'] == name]
            if len(found) != 1:
                raise ValueError('Unknown native named consumer: ' + name)
            tags.extend(found)
        bridge('materials', tags)
        if package_identity(game) != identity:
            raise ValueError('Game packages changed during native globals extraction')
        write(complete, identity)
    return install(source, resources)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--resources', type=Path, required=True)
    parser.add_argument('--game', type=Path, required=True)
    parser.add_argument('--charm', default='D:/download/Charm_Latest')
    parser.add_argument('--powershell')
    parser.add_argument('--cache-root', type=Path)
    parser.add_argument('--receipt', type=Path, required=True)
    args = parser.parse_args()
    write(args.receipt, ensure(args.resources, args.game, args.charm, args.powershell, args.cache_root))


if __name__ == '__main__':
    main()
