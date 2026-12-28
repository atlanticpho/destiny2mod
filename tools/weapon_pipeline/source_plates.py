"""Opaque texture plates and explicit empty coverage for separate forward passes."""
from pathlib import Path
from PIL import Image


FORWARD_STAGES=frozenset(('Transparents','Distortion'))


def separate_pass(part):
    return part.get('render_stage') in FORWARD_STAGES


def plate(source,entity,channel,parts):
    source=Path(source);path=source/'textures'/f'{entity}_{channel}.png'
    if not parts or not all(separate_pass(p) or p.get('render_stage')=='Decals' for p in parts):
        if path.exists():return Image.open(path)
        # A verified texture-free UV program has no native image dimensions.
        # This chart is only a coordinate domain for its own procedural bake;
        # it never substitutes another entity's surface image.
        from source_partial_gear_color import texture_free_recipe
        if parts and all(texture_free_recipe(source,dict(part=p,entity=entity)) is not None for p in parts):
            return Image.new('RGBA',(1024,1024),(0,0,0,0))
        raise ValueError(f'Missing opaque source texture plate: {entity}/{channel}')
    # A forward/refraction/decal part never owns this copied opaque plate,
    # including when it shares that entity with an opaque body. Preserve source
    # dimensions for the initial UV transform, but give this pass no coverage.
    for name in ('albedo','normal','gstack'):
        existing=source/'textures'/f'{entity}_{name}.png'
        if existing.exists():
            with Image.open(existing) as im:size=im.size
            return Image.new('RGBA',size,dict(albedo=(0,0,0,0),normal=(128,128,255,0),gstack=(0,0,0,0))[channel])
    sizes=[]
    for p in parts:
        for t in p.get('textures',[]):
            file=source/'textures'/(t['hash']+'.png')
            if file.exists():
                with Image.open(file) as im:sizes.append(im.size)
    if not sizes:raise ValueError(f'Missing forward material textures: {entity}')
    size=(max(w for w,h in sizes),max(h for w,h in sizes))
    return Image.new('RGBA',size,dict(albedo=(0,0,0,0),normal=(128,128,255,0),gstack=(0,0,0,0))[channel])
