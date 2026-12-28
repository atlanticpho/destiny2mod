"""Package original D2 particle meshes and unmodified texture inputs.

Emission clocks, attachment calibration and envelopes are explicit MC adapters.
No dependency on an installed Destiny game at runtime.
"""
import hashlib
import json
import shutil
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
DEST = ROOT / 'src/main/resources/assets/destiny2mod'
SOURCES = [Path('E:/A1/ghost/vfx'), Path('E:/A1/mobility/native-presentation-20261001')]
PARTICLES = {'80CF14AD': 'scan', '80CF155D': 'transmat', '80C31410': 'exhaust'}
TEXTURES = {'80D897EF', '80D897F3', '80D897F2', '80A68339', '80D8A1C1', '80D8A448', '80D89E28', '80D8A36A', '80D8A3E8', '80D8A42A', '80D8A369', '80D89AEE', '80A68418'}

def main():
    meshes = {}
    provenance = []
    for source in SOURCES:
        for model in json.loads((source / 'particle_models/models.json').read_text(encoding='utf-8-sig')):
            if model['particle'] not in PARTICLES:
                continue
            parts = []
            for part in model['parts']:
                remap = {v: i for i, v in enumerate(part['vertex_indices'])}
                triangles = [[remap[v] for v in tri] for tri in part['triangles']]
                parts.append(dict(positions=[[v[1], v[2], v[0]] for v in part['positions']],
                                  uv=part['uv'], triangles=triangles))
            meshes[PARTICLES[model['particle']]] = parts
            provenance.append(dict(particle=model['particle'], model=model['model'], source=str(source)))
    assert set(meshes) == {'scan', 'transmat', 'exhaust'}
    texture_dir = DEST / 'textures/mobility/native_vfx'
    texture_dir.mkdir(parents=True, exist_ok=True)
    for tag in sorted(TEXTURES):
        src = next(s / 'textures' / (tag + '.png') for s in SOURCES if (s / 'textures' / (tag + '.png')).exists())
        dst = texture_dir / (tag.lower() + '.png')
        shutil.copyfile(src, dst)
        assert src.read_bytes() == dst.read_bytes()
        provenance.append(dict(texture=tag, sha256=hashlib.sha256(src.read_bytes()).hexdigest(), source=str(src)))
    (DEST / 'mobility/native_vfx.json').write_text(json.dumps(meshes, separators=(',', ':'))+'\n', encoding='utf-8')
    (ROOT / 'docs/mobility/native-vfx-runtime-sources.json').write_text(json.dumps(dict(
        assets=provenance, adapter='MC state-driven emission, scale, color gain, UV clock and scene depth; source geometry and texture bytes unchanged. Source shader mask math adapted to GLSL, not native engine scheduler parity.'), indent=2)+'\n', encoding='utf-8')
    print(f'Packaged 3 original particle meshes and {len(TEXTURES)} byte-identical textures')

if __name__ == '__main__':
    main()
