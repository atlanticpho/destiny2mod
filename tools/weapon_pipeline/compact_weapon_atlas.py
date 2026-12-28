"""Compact material-owned weapon charts without resampling any source pixels.

Forward passes retain their model UV domain in one empty chart. Static duplicate
charts share pixels only when every output and dynamic input agrees. Special
opaque snapshots are overlaid into the primary atlas, never a second atlas.
"""
from __future__ import annotations

import copy
import hashlib
import json
import os
from pathlib import Path
import struct
import shutil
import tempfile

import numpy as np
from PIL import Image

from atlas_budget import native_layout
from atlas_reference_sync import AtlasRemap, sync_atlas_references
from related_atlas_models import canonical, stage_related

SUFFIXES = ('', '_n', '_s', '_r', '_m', '_i', '_emission', '_dye_base',
            '_dye_weights', '_gstack', '_regions')
FORWARD = frozenset(('Transparents', 'Distortion'))


def read(path, default=None):
    return json.loads(Path(path).read_text(encoding='utf-8-sig')) if Path(path).exists() else default


def write(path, value):
    path = Path(path); path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2) + '\n', encoding='utf8')


def digest(data):
    return hashlib.sha256(data).hexdigest()


def neutral(suffix):
    return {'_n': (128, 128, 255, 255), '_s': (0, 10, 0, 255),
            '_r': (255, 255, 255, 255)}.get(suffix, (0, 0, 0, 0))


def box(rect):
    x, y, w, h = rect
    return x, y, x + w, y + h


def source_box(chart):
    x, y, w, h = chart['crop']
    return [x, chart['plate_size'][1] - y - h, w, h]


def owned_dynamic(assets, slug, plan):
    """Keep independently evaluated runtime fields apart unless identically empty."""
    remap = AtlasRemap(plan, plan)
    keys = set()
    dye = read(assets / 'textures/gun/uv' / (slug + '.dye.json'), {})
    for field in ('charts', 'factory_surfaces', 'source_shell_material', 'source_common_emission'):
        block = dye.get(field, [])
        rows = block if isinstance(block, list) else block.get('charts', [])
        for row in rows:
            if 'rect' in row:
                a, _ = remap.resolve(row)
                keys.add(a['key'].lower())
    profile = read(assets / 'native' / (slug + '_lens.json'), {})
    for layer in profile.get('layers', []):
        if layer.get('source_opaque') or layer.get('gear_variant') == 87:
            keys.update(remap.bone_key(b) for b in layer.get('bones', []) if b.startswith('mesh_'))
    # Masks can cause per-pixel, time-dependent writes; do not merge an owned
    # rectangle merely because its default frame happens to match another one.
    if (assets / 'textures/gun/uv' / (slug + '.view.json')).exists():
        keys.update(c['key'].lower() for c in plan['charts'] if c['part']['render_stage'] not in FORWARD)
    return keys


def compact(assets, output, slug, old, *, resources=None, source=None, decal_tiles=None):
    assets, output = Path(assets), Path(output)
    resources = Path(resources) if resources else assets.parent.parent
    uv = assets / 'textures/gun/uv'; out_uv = output / 'textures/gun/uv'
    charts = AtlasRemap._unique(old)
    new = copy.deepcopy(old); new['charts'] = [copy.deepcopy(c) for c in charts.values()]
    after = {c['key'].lower(): c for c in new['charts']}
    empty = {k for k, c in charts.items() if c['part']['render_stage'] in FORWARD}
    dynamic = owned_dynamic(assets, slug, old)
    opaque = read(uv / (slug + '.opaque_fallback.json'), {})
    opaque_ref = opaque.get('texture', '')
    old_static = bool(opaque_ref and opaque_ref != f'destiny2_gunpack:textures/gun/uv/{slug}.png')
    opaque_rows = opaque.get('layers', []) if old_static else []
    corrections = decal_tiles or {}
    cleared_black_emission = 0

    def resource_file(ref):
        namespace, path = ref.split(':', 1)
        return assets / path if namespace == 'destiny2_gunpack' else resources / 'assets' / namespace / path
    for k in empty:
        after[k].update(surface_kind='separate_forward', size=[8, 8])
    for k, c in after.items():
        if k not in empty:
            c['size'] = list(corrections[k][''].size) if k in corrections else c['rect'][2:]

    def load_channel(suffix):
        nonlocal cleared_black_emission
        path = uv / (slug + suffix + '.png')
        if not path.exists():
            return None
        with Image.open(path) as src:
            if src.size != (old['width'], old['height']):
                raise ValueError('Primary texture has another UV layout: ' + str(path))
            image = src.convert('RGBA')
        if opaque_rows and suffix in ('', '_n', '_s', '_r', '_m', '_i', '_emission'):
            static = resource_file(opaque_ref)
            static = static.with_name(static.stem + suffix + '.png')
            with Image.open(static) as src:
                for row in opaque_rows:
                    image.paste(src.crop(box(row['rect'])).convert('RGBA'), row['rect'][:2])
        if suffix == '_emission':
            data = np.asarray(image).copy()
            black = np.all(data[..., :3] == 0, axis=-1)
            cleared_black_emission = int(np.count_nonzero(black & (data[..., 3] > 0)))
            data[..., 3][black] = 0
            image.close(); image = Image.fromarray(data)
        return image

    def chart_tile(image, suffix, key):
        tile = corrections.get(key, {}).get(suffix)
        if key in corrections and tile is None:
            return Image.new('RGBA', tuple(after[key]['size']), neutral(suffix))
        return tile.copy() if tile is not None else image.crop(box(charts[key]['rect']))

    # Every primary channel participates. Equal normal maps alone never merge
    # material regions whose color, roughness or other channels differ.
    hashes = {k: hashlib.sha256() for k in charts if k not in empty}
    present = []
    for suffix in SUFFIXES:
        image = load_channel(suffix)
        if image is None:
            continue
        present.append(suffix)
        for k, h in hashes.items():
            tile = chart_tile(image, suffix, k)
            h.update(suffix.encode() + struct.pack('<II', *tile.size) + tile.tobytes())
            tile.close()
        image.close()
    # Runtime inputs are also ownership, even when the final factory colors
    # currently agree. Independent small plates do not use this UV layout.
    dye = read(uv / (slug + '.dye.json'), {})
    input_refs = sorted(set(dye.get('inputs', {}).values()))
    for ref in input_refs:
        with Image.open(resource_file(ref)) as src:
            if src.size != (old['width'], old['height']):
                continue
            image = src.convert('RGBA')
        for k, h in hashes.items():
            tile = image.crop(box(charts[k]['rect']))
            h.update(ref.encode() + tile.tobytes()); tile.close()
        image.close()

    groups = []; seen = {}; aliases = {}
    for k, c in after.items():
        signature = ('empty',) if k in empty else (tuple(c['size']), hashes[k].hexdigest(),
                                                   k if k in dynamic else 'static')
        target = seen.get(signature)
        if target is None:
            seen[signature] = k; groups.append(c)
        else:
            aliases[k] = target
            c['atlas_alias'] = after[target]['key']
    new['width'], new['height'] = native_layout(groups, gutter=old.get('gutter', 4))
    for k, target in aliases.items():
        after[k]['rect'] = list(after[target]['rect'])
    all_native = all(c['part']['render_stage'] == 'Decals' or c.get('surface_kind') in ('separate_forward','texture_free_cold')
                     or c['rect'][2:] == c['crop'][2:] for c in new['charts'])
    new.update(uv_layout='material_owned_deduplicated_native_density',
               texel_density='source_crop_1_to_1' if all_native else 'selected_source_crop_1_to_1',
               internal_atlas_repair=dict(empty_forward_charts=len(empty),
                                         shared_charts=len(aliases), merged_opaque=old_static))

    def move_image(image, suffix='', *, inputs=False):
        if image.size != (old['width'], old['height']):
            raise ValueError('Cannot move an independent plate as an atlas')
        result = Image.new('RGBA', (new['width'], new['height']), neutral(suffix))
        for c in groups:
            k = c['key'].lower(); rect = c['rect']; g = new.get('gutter', 4)
            if k in empty or (inputs and k in corrections):
                tile = Image.new('RGBA', tuple(rect[2:]), neutral(suffix))
            else:
                tile = chart_tile(image, suffix, k)
                if tile.size != tuple(rect[2:]):
                    raise ValueError('Material pixels would be resampled: ' + k)
            padded = Image.fromarray(np.pad(np.asarray(tile), ((g, g), (g, g), (0, 0)), mode='edge'))
            result.paste(padded, (rect[0] - g, rect[1] - g)); padded.close(); tile.close()
        return result

    files = []; migrated = {}; old_inputs = []
    out_uv.mkdir(parents=True, exist_ok=True)
    for suffix in present:
        image = load_channel(suffix)
        moved = move_image(image, suffix); image.close()
        path = out_uv / (slug + suffix + '.png')
        # Keep scalar channels compact instead of writing four identical lanes.
        if suffix in ('_r', '_m'):
            moved = moved.getchannel('R')
        moved.save(path, compress_level=4); moved.close(); files.append(path)
        migrated[f'destiny2_gunpack:textures/gun/uv/{path.name}'] = f'destiny2_gunpack:textures/gun/uv/{path.name}'

    def migrate_texture(ref):
        if ref in migrated:
            return migrated[ref]
        namespace, path = ref.split(':', 1)
        original = resource_file(ref)
        with Image.open(original) as src:
            if src.size != (old['width'], old['height']):
                return ref
            image = src.convert('RGBA')
        moved = move_image(image, inputs=True); image.close()
        if namespace == 'destiny2_shared':
            content = digest(b'D2_SHARED_RGBA8_V1\0' + struct.pack('<II', *moved.size) + moved.tobytes())
            relative = Path('textures/by_content') / (content + '.png')
            target = output.parent / namespace / relative
            result = namespace + ':' + relative.as_posix()
            old_inputs.append(ref)
        else:
            target = output / path; result = ref
        target.parent.mkdir(parents=True, exist_ok=True)
        if not target.exists():
            moved.save(target, compress_level=4)
        moved.close(); files.append(target); migrated[ref] = result
        return result

    synced = sync_atlas_references(assets, output, slug, old, new,
                                   migrate_texture=migrate_texture, merged_opaque=bool(opaque))
    files.extend(synced['files'])
    from source_surface_emission import bind
    binding = bind(out_uv, slug)
    surface = out_uv / (slug + '.surface.json')
    if surface.exists():
        files.append(surface)
    metadata = out_uv / (slug + '.opaque_fallback.json')
    if metadata.exists():
        data = read(metadata); data['emission_binding'] = binding; write(metadata, data)
    geo_path = assets / 'geo_models/gun' / (slug + '_geo.json')
    before = read(geo_path); geometry = copy.deepcopy(before); remap = AtlasRemap(old, new)
    for geo in geometry['minecraft:geometry']:
        geo['description'].update(texture_width=new['width'], texture_height=new['height'])
        for bone in geo['bones']:
            mesh = bone.get('poly_mesh')
            if not mesh:
                continue
            a, b = remap.pair(remap.bone_key(bone['name']))
            mesh['uvs'] = [[(b['rect'][0] + (u * old['width'] - a['rect'][0]) * b['rect'][2] / a['rect'][2]) / new['width'],
                           1 - (b['rect'][1] + ((1 - v) * old['height'] - a['rect'][1]) * b['rect'][3] / a['rect'][3]) / new['height']]
                          for u, v in mesh['uvs']]
            domain = b.get('_decal_surface', {}).get('per_bone_uv_domains', {}).get(bone['name'])
            if domain is not None:
                if len(domain) != len(mesh['uvs']):
                    raise ValueError('Decal constant-domain UV topology differs: '+bone['name'])
                if any(not (0 <= x <= b['rect'][2] and 0 <= y <= b['rect'][3]) for x,y in domain):
                    raise ValueError('Decal constant-domain UV is outside its chart')
                mesh['uvs'] = [[(b['rect'][0]+x)/new['width'],1-(b['rect'][1]+y)/new['height']] for x,y in domain]
    if canonical(before) != canonical(geometry):
        raise ValueError('Model structure changed')
    path = output / geo_path.relative_to(assets); write(path, geometry); files.append(path)
    for original, document in stage_related(assets, slug, before, geometry):
        target = output / original.relative_to(assets); write(target, document); files.append(target)
    # Check native source UV preservation at every actual vertex, not only the
    # descriptor numbers. This is a file-level invariant, not a client test.
    before_lens = read(assets / 'native' / (slug + '_lens.json'), {})
    after_lens = read(output / 'native' / (slug + '_lens.json'), {})
    old_meshes = {b['name']: b['poly_mesh'] for g in before['minecraft:geometry'] for b in g['bones'] if b.get('poly_mesh')}
    new_meshes = {b['name']: b['poly_mesh'] for g in geometry['minecraft:geometry'] for b in g['bones'] if b.get('poly_mesh')}
    error = 0.
    for a, b in zip(before_lens.get('layers', []), after_lens.get('layers', [])):
        if 'uv_transform' not in a:
            continue
        ta, tb = np.asarray(a['uv_transform']), np.asarray(b['uv_transform'])
        for name in a.get('bones', []):
            if name not in old_meshes:
                continue
            av = np.asarray(old_meshes[name]['uvs']) * ta[:2] + ta[2:]
            bv = np.asarray(new_meshes[name]['uvs']) * tb[:2] + tb[2:]
            error = max(error, float(np.max(abs(av - bv))))
    if error > 1e-8:
        raise ValueError('Native source UV changed: ' + str(error))
    retired = sorted((uv.glob(slug + '_opaque_static*'))) if opaque else []
    report = dict(slug=slug, before_atlas=[old['width'], old['height']],
                  atlas=[new['width'], new['height']], charts=len(charts), packed_charts=len(groups),
                  empty_forward_charts=len(empty), shared_charts=len(aliases),
                  aliases=aliases, corrected_decals=sorted(corrections),
                  merged_opaque=old_static, source_uv_error=error,
                  cleared_black_compatibility_emission_pixels=cleared_black_emission,
                  retired=[str(p) for p in retired], old_shared_inputs=old_inputs,
                  files=[str(p) for p in dict.fromkeys(files)],
                  models_and_animations_preserved=True, source_pixels_resampled=False,
                  client_test_run=False)
    return new, report


def finalize_export(root, output, slug):
    """Finish a newly converted package through the same atlas ownership pass.

    This is a normal transient conversion stage. Only its compact resources and
    authoritative material plan survive; no second texture family is retained.
    """
    root, output = Path(root), Path(output)
    plan_path = root / 'converted/material_plan.json'
    old = read(plan_path)
    shared = root.parent / '_shared'
    with tempfile.TemporaryDirectory(prefix='atlas-compact-', dir=output.parent) as temporary:
        staged = Path(temporary) / 'resources/assets/destiny2_gunpack'
        new, report = compact(output, staged, slug, old, resources=shared, source=root/'source')
        for value in report['files']:
            path = Path(value)
            relative = path.relative_to(staged.parent)
            namespace, *parts = relative.parts
            target = output.joinpath(*parts) if namespace == 'destiny2_gunpack' else shared/'assets'/relative
            target.parent.mkdir(parents=True, exist_ok=True); shutil.copy2(path, target)
        for value in report['retired']:
            path = Path(value).resolve()
            if not path.is_relative_to((output/'textures/gun/uv').resolve()):
                raise ValueError('Retired conversion texture outside UV output')
            path.unlink()
        write(plan_path, new)
        report.pop('files', None); report.pop('retired', None)
        report['status'] = 'material_owned_single_atlas'
        write(output/'atlas_compaction.json', report)
    return report
