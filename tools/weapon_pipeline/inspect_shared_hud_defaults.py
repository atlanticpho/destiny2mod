"""Follow a shared player HUD component to its authored settings/programs.

These fields are source slots, not inferred gameplay states. In particular,
finding a caret does not establish the predicate that selects it during sprint.
Run on extracted source directories; never modifies Minecraft bindings.
"""
import argparse
import math
import struct
from pathlib import Path

from hud_program_links import graphic_program, reference
from hud_primitives import parameters
from hud_settings import decode_wrapper
from source_motion import component_body, sha, write


def inspect(component, source):
    data = component.read_bytes()
    body, schema = component_body(data)
    if schema != 0x808031B6:
        raise ValueError(f'Unsupported player HUD schema {schema:08X}')
    slots = []
    programs = {}
    for field in (0x110, 0x128, 0x140):
        link = reference(data, body + field, f'field_{field:03X}')
        slot = dict(link=link, gameplay_state=None)
        if link['target']:
            raw = source / 'raw' / (link['target'] + '.bin')
            blob = raw.read_bytes()
            slot.update(wrapper=decode_wrapper(blob), wrapper_sha256=sha(blob))
            tag = slot['wrapper']['program']
            if tag and tag not in programs:
                program = graphic_program(source, tag)
                if program['primitive_bindings']['status'] != 'decoded':
                    raise ValueError('Incomplete primitive decode: ' + tag)
                programs[tag] = program
        slots.append(slot)
    return dict(component=component.stem, component_sha256=sha(data),
                body_offset=body, body_schema=f'{schema:08X}', slots=slots,
                programs=list(programs.values()),
                gameplay_state_binding_verified=False,
                minecraft_resources_modified=False,
                discovery='Typed shared HUD component fields; no shape or weapon-name filter')


def comparison(program, references, path):
    """Diagnostic source geometry beside unchanged screenshot center crops.

    PIL is an inspection renderer, not the original GPU coverage shader.
    No image is created from a guessed sprint glyph.
    """
    from PIL import Image, ImageDraw, ImageFont
    width, height = 1000, 370
    image = Image.new('RGB', (width, height), '#151c26')
    draw = ImageDraw.Draw(image)
    font = ImageFont.truetype('C:/Windows/Fonts/msyh.ttc', 17)
    small = ImageFont.truetype('C:/Windows/Fonts/msyh.ttc', 13)
    draw.text((20, 15), program['tag'] + ' 原始参数绘制 / 用户奔跑截图中心裁剪', font=font, fill='#bdcde0')
    labels = ['源几何 · 1080 高度', '山巅 · 用户截图', '守墓人 · 用户截图']
    size, zoom = 64, 4
    ss = 8
    sample = Image.new('RGB', (size*ss, size*ss), '#151c26')
    sd = ImageDraw.Draw(sample)
    for row in parameters(program, {}, viewport_extent=1080):
        if row['kind'] != 'line_segment' or row['image_container'] != 0xFFFFFFFF:
            raise ValueError('This diagnostic renderer supports untextured lines only')
        opacity = max(0, min(1, row['opacity']))
        color = tuple(round(v+(255-v)*opacity) for v in (21, 28, 38))
        ox, oy = row['origin']
        if program['primitive_bindings']['pixel_alignment_raw'] == 0:
            ox, oy = math.floor(ox)+.5, math.floor(oy)+.5
        for n in range(max(1, row['symmetry_raw'])):
            angle = math.radians(row['rotation_degrees']+360*n/max(1, row['symmetry_raw']))
            for mx in range(2 if row['mirror_x'] else 1):
                for my in range(2 if row['mirror_y'] else 1):
                    def point(v):
                        x, y = v[0]*(-1 if mx else 1), v[1]*(-1 if my else 1)
                        return ((size/2+ox+x*math.cos(angle)-y*math.sin(angle))*ss,
                                (size/2+oy+x*math.sin(angle)+y*math.cos(angle))*ss)
                    sd.line([point(row['start']), point(row['end'])], fill=color,
                            width=max(1, round(row['thickness']*ss)))
    tiles = [sample.resize((size, size), Image.Resampling.LANCZOS)]
    for ref in references:
        screenshot = Image.open(ref).convert('RGB')
        if screenshot.height != 1080:
            raise ValueError('Use original 1080-high screenshots for an equal-scale comparison')
        x, y = screenshot.width//2, screenshot.height//2
        tiles.append(screenshot.crop((x-size//2, y-size//2, x+size//2, y+size//2)))
    for i, tile in enumerate(tiles):
        x = 20+i*330
        draw.text((x, 53), labels[i], font=font, fill='#bdcde0')
        image.paste(tile.resize((size*zoom, size*zoom), Image.Resampling.NEAREST), (x, 85))
    draw.text((20, 348), '统一放大 4 倍；左侧是解码几何预览，不是原版 GPU 截图。形状吻合不代替状态绑定证据。', font=small, fill='#bdcde0')
    image.save(path)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('component', type=Path)
    parser.add_argument('source', type=Path)
    parser.add_argument('--output', required=True, type=Path)
    parser.add_argument('--reference', action='append', default=[], type=Path)
    args = parser.parse_args()
    report = inspect(args.component, args.source)
    write(args.output, report)
    if args.reference:
        if len(args.reference) != 2 or len(report['programs']) != 1:
            raise ValueError('Comparison requires two screenshots and one source program')
        comparison(report['programs'][0], args.reference, args.output.with_suffix('.png'))
    print(dict(slots=len(report['slots']), programs=[p['tag'] for p in report['programs']]))
