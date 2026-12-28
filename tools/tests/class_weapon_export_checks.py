"""Catch stale external textures even when an embedded GLB preview looks correct."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import io, json, struct
from pathlib import Path
from PIL import Image, ImageChops

root = _project_path(Path(__file__)).resolve().parents[2]
target = _project_path(root / 'src/main/resources/assets/destiny2mod/class_weapons')
for name in ('sunshot', 'riskrunner'):
    folder = _project_path(root / 'art/class_weapons' / name)
    raw = (folder / (name + '.glb')).read_bytes()
    length = struct.unpack_from('<I', raw, 12)[0]
    doc = json.loads(raw[20:20+length])
    binary = raw[28+length:]
    material = doc['materials'][0]
    index = material['pbrMetallicRoughness']['baseColorTexture']['index']
    source = doc['textures'][index]['source']
    view = doc['bufferViews'][doc['images'][source]['bufferView']]
    start = view.get('byteOffset', 0)
    embedded = Image.open(io.BytesIO(binary[start:start+view['byteLength']])).convert('RGBA')
    external = Image.open(folder / (name+'_color.png')).convert('RGBA')
    assert embedded.size == external.size
    assert ImageChops.difference(embedded.convert('RGB'), external.convert('RGB')).getbbox() is None, name+' GLB/external color mismatch'
    # GLB reads the independent opacity map. The menu additionally multiplies
    # raster coverage into alpha at atlas island edges.
    opacity = Image.open(folder/(name+'_alpha.png')).convert('RGB').getchannel('R')
    assert ImageChops.difference(embedded.getchannel('A'), opacity).getbbox() is None, name+' GLB opacity mismatch'
    for suffix in ('color', 'alpha', 'emissive'):
        assert (folder/(name+'_'+suffix+'.png')).read_bytes() == (target/(name+'_'+suffix+'.png')).read_bytes()
    vertices = json.loads((target/(name+'.json')).read_text())['vertices']
    assert len(vertices)%24 == 0
    assert external.getchannel('A').getextrema()[0] == 0, 'missing transparent surfaces'
    print('PASS:', name, 'embedded/external/packaged texture parity and transparent atlas')
