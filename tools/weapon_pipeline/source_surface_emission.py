"""Bind a baked source emission atlas to the existing fullbright mesh pass.

LabPBR _s alpha is consumed by shader packs, not by the ordinary MC renderer.
This stage adds the corresponding vanilla binding without changing texels or
inventing emission on materials whose extracted atlas is black. Dynamic surface
profiles remain authoritative and are never replaced by this static binding.
"""
import argparse
import hashlib
import json
from pathlib import Path

import numpy as np
from PIL import Image

PRODUCER = 'weapon_pipeline.source_surface_emission'


def bind(directory, slug):
    directory = Path(directory)
    emission = directory / f'{slug}_emission.png'
    profile = directory / f'{slug}.surface.json'
    existing = json.loads(profile.read_text(encoding='utf-8-sig')) if profile.exists() else None
    if existing is not None and existing.get('producer') != PRODUCER:
        return dict(schema=1, status='existing_profile_preserved', profile=str(profile),
                    static_binding_generated=False)
    if not emission.exists():
        if existing is not None:
            raise ValueError(f'Generated surface profile has no emission atlas: {emission}')
        return dict(schema=1, status='no_emission_atlas', static_binding_generated=False)
    with Image.open(emission) as image:
        rgba = np.asarray(image.convert('RGBA'))
    lit = np.any(rgba[..., :3] > 0, axis=2)
    visible = rgba[..., 3] > 0
    count = int(np.count_nonzero(lit & visible))
    evidence = dict(texture=emission.name, sha256=hashlib.sha256(emission.read_bytes()).hexdigest(),
                    width=int(rgba.shape[1]), height=int(rgba.shape[0]), visible_emission_pixels=count,
                    max_rgb=int(rgba[..., :3].max()))
    # A zero atlas must not opt every triangle into the slower overlay path.
    # Disable our old binding explicitly so installing a rebake overwrites the
    # old resource too; merely deleting the staged file would leave it installed.
    if not count:
        if existing is not None:
            profile.write_text(json.dumps(dict(schema=1, producer=PRODUCER, disabled=True,
                                               source_emission=evidence), indent=2)+'\n', encoding='utf-8')
        return dict(schema=1, status='no_visible_source_emission', static_binding_generated=False,
                    emission=evidence)
    if np.any(~lit & visible):
        raise ValueError('Emission atlas has opaque black pixels; repack materials before binding: '+str(emission))
    base = directory / f'{slug}.png'
    if not base.exists():
        raise ValueError('Emission atlas has no matching base color: '+str(base))
    with Image.open(base) as image:
        color = np.asarray(image.convert('RGBA'))
    if color.shape != rgba.shape:
        raise ValueError('Emission and base color atlas dimensions differ')
    if np.any(visible & (color[..., 3] == 0)):
        raise ValueError('Emission is visible over a transparent base texel; repack materials')
    native_manifest=directory/f'{slug}.dye.json'
    encoded=(json.loads(native_manifest.read_text(encoding='utf-8-sig')).get('output_encoding')
             if native_manifest.exists() else None)=='native_gbuffer_o0_o2_v1'
    rendering=('Source o0/o2 material: native Gear reconstructs emission from _i.B; this PNG is the LDR compatibility/legacy pass, LabPBR uses _s alpha'
               if encoded else 'Source color without self-emission plus independent additive fullbright emission; LabPBR remains in _s alpha')
    value = dict(schema=1, producer=PRODUCER, translucent=False,
                 idle=dict(emission=f'destiny2_gunpack:textures/gun/uv/{emission.name}'),
                 source_emission=evidence,
                 rendering=rendering)
    profile.write_text(json.dumps(value, ensure_ascii=False, indent=2)+'\n', encoding='utf-8')
    return dict(schema=1, status='bound', static_binding_generated=True, profile=str(profile),
                emission=evidence, fullbright_without_shader_pack=True)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('directory', type=Path)
    parser.add_argument('--weapon', required=True)
    args = parser.parse_args()
    print(json.dumps(bind(args.directory, args.weapon), ensure_ascii=False))
