"""Export only the authenticated source weapon HUD image collection.

This does not infer which weapon selects a key, install an icon, or use a
colored inventory tile. The caller supplies an authenticated Reader with
read(tag, output) so package identity and pixel provenance remain intact.
"""
import argparse
import importlib.util
import struct
from pathlib import Path

from hud_program_links import image_texture_references
from inspect_clips import array
from source_motion import read, sha, write


def checked(reader, tag, output, schema=None):
    record = reader.read(tag, output)
    data = (Path(output)/'raw'/f'{tag}.bin').read_bytes()
    if record['sha256'] != sha(data):
        raise ValueError('Authenticated bytes differ for '+tag)
    if schema is not None and record['class'] != schema:
        raise ValueError('Unexpected source schema for '+tag)
    return data, record


def rgba_texture(reader, tag, output):
    from PIL import Image
    header, meta = checked(reader, tag, output)
    # Current PC texture declaration: 64 bytes; native CAFE precedes size.
    if len(header) != 64 or struct.unpack_from('<H', header, 32)[0] != 0xcafe:
        raise ValueError('Unrecognized current texture header '+tag)
    fmt = struct.unpack_from('<I', header, 4)[0]
    width, height, depth, layers = struct.unpack_from('<4H', header, 34)
    if fmt not in (28, 29, 87, 91) or depth != 1 or layers != 1:
        raise ValueError(f'Unsupported native HUD pixel format {tag}: {fmt}/{depth}/{layers}')
    payload_tag = meta['class']
    pixels, payload = checked(reader, payload_tag, output)
    expected = width*height*4
    if not width or not height or len(pixels) != expected:
        raise ValueError('Native HUD texture has unsupported mip/buffer layout '+tag)
    # No recoloring, tracing, resizing, or alpha reconstruction.
    mode = 'BGRA' if fmt in (87, 91) else 'RGBA'
    image = Image.frombytes('RGBA', (width, height), pixels, 'raw', mode)
    path = Path(output)/'textures'/f'{tag}.png'
    path.parent.mkdir(parents=True, exist_ok=True)
    image.save(path)
    return dict(texture=tag, payload=payload_tag, width=width, height=height,
                dxgi_format=fmt, header_sha256=meta['sha256'],
                payload_sha256=payload['sha256'], png_sha256=sha(path.read_bytes()),
                path=str(path), native_pixel_conversion_only=True)


def export(reader, output, collection='80A9E796'):
    output = Path(output)
    data, meta = checked(reader, collection, output, '80803EBA')
    positions = array(data, 8, 112)
    if not positions or struct.unpack_from('<I', data, positions[0]-8)[0] != 0x80803ebe:
        raise ValueError('Unexpected native HUD image collection rows')
    entries = []
    textures = {}
    keys = set()
    for position in positions:
        key, image_tag = struct.unpack_from('<II', data, position)
        if key in keys:
            raise ValueError('Duplicate native image key')
        keys.add(key)
        image_tag = f'{image_tag:08X}'
        image_data, image_record = checked(reader, image_tag, output, '80803ECF')
        references = image_texture_references(image_data)
        converted = []
        for reference in references:
            tag = reference['tag']
            if tag not in textures:
                textures[tag] = rgba_texture(reader, tag, output)
            converted.append(dict(source_offset=reference['offset'], **textures[tag]))
        entries.append(dict(key=f'{key:08X}', collection_row_offset=position,
                            image=image_tag, image_sha256=image_record['sha256'],
                            textures=converted))
    report = dict(collection=collection, collection_sha256=meta['sha256'],
                  entries=entries, native_texture_count=len(textures),
                  weapon_key_selection_verified=False, runtime_installed=False,
                  game_started=False, native_execution_performed=False)
    write(output/'atlas.json', report)
    return report


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--reader', required=True, type=Path,
                        help='Authenticated original Reader implementation')
    parser.add_argument('--output', required=True, type=Path)
    args = parser.parse_args()
    spec = importlib.util.spec_from_file_location('authenticated_hud_reader', args.reader)
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    result = export(module.Reader(), args.output)
    print('Original HUD image entries', len(result['entries']),
          'textures', result['native_texture_count'], 'runtime installed', False)
