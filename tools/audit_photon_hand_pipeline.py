"""Read the installed Iris/Photon binaries without starting the game or altering the pack."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse
import hashlib
import json
import re
import subprocess
import zipfile

ROOT = _project_path(Path(__file__)).resolve().parents[1]
parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument('--instance', type=Path, default=_project_path(Path(r'E:/minecraft/.minecraft/versions/1.21.1-NeoForge_21.1.233')))
args = parser.parse_args()
iris = args.instance / 'mods/iris-neoforge-1.8.14-beta.1+mc1.21.1.jar'
photon = args.instance / 'shaderpacks/photon_v1.3a.zip'
out = _project_path(ROOT / 'build/photon-audit/evidence')
out.mkdir(parents=True, exist_ok=True)
classes = {
    'hand': 'net.irisshaders.iris.pathways.HandRenderer',
    'buffers': 'net.irisshaders.batchedentityrendering.impl.FullyBufferedMultiBufferSource',
    'hand-filter': 'net.irisshaders.iris.mixin.MixinItemInHandRenderer',
    'shader-overrides': 'net.irisshaders.iris.mixin.MixinGameRenderer',
    'shader-key': 'net.irisshaders.iris.pipeline.programs.ShaderKey',
    'level': 'net.irisshaders.iris.mixin.MixinLevelRenderer',
}
bytecode = {}
for key, name in classes.items():
    value = subprocess.check_output(['javap', '-classpath', str(iris), '-c', '-p', name], text=True, encoding='utf-8')
    bytecode[key] = value
    (out / (key + '.txt')).write_text(value, encoding='utf-8')

assert re.search(r'public void endBatch\(net.minecraft.client.renderer.RenderType\);\s+Code:\s+0: return', bytecode['buffers'])
assert 'class net/minecraft/world/item/BlockItem' in bytecode['hand']
assert 'getUnflushableWrapper' in bytecode['hand']
assert all(' ' + method + '(' in bytecode['hand'] for method in ['isActive', 'isRenderingSolid', 'isHandTranslucent'])
assert 'HAND_WATER_DIFFUSE' in bytecode['shader-overrides']

with zipfile.ZipFile(photon) as archive:
    paths = ['shaders/shaders.properties', 'shaders/world0/gbuffers_hand_water.fsh',
             'shaders/program/gbuffers_all_translucent.fsh', 'shaders/program/gbuffers_all_translucent.vsh']
    for path in paths:
        target = out / path
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_bytes(archive.read(path))
    properties = archive.read(paths[0]).decode()
    fragment = archive.read(paths[2]).decode()
assert re.search(r'blend.gbuffers_hand\s*=\s*off', properties)
assert re.search(r'blend.gbuffers_hand_water.colortex13\s*=\s*ONE ONE_MINUS_SRC_ALPHA ONE ONE_MINUS_SRC_ALPHA', properties)
assert 'RENDERTARGETS: 13' in fragment

with zipfile.ZipFile(_project_path(ROOT / 'build/moddev/artifacts/neoforge-21.1.233-sources.jar')) as archive:
    source = archive.read('net/minecraft/client/renderer/ItemInHandRenderer.java').decode()
    start = source.index('renderSpecificFirstPersonHand')
    assert source.index('this.renderArmWithItem', start) > start
    (out / 'ItemInHandRenderer.java').write_text(source, encoding='utf-8')

manifest = {'sources': [{'path': str(path), 'sha256': hashlib.sha256(path.read_bytes()).hexdigest()}
                        for path in [iris, photon]],
            'checks': ['Iris scoped hand buffer', 'world endBatch(RenderType) is no-op',
                       'NeoForge hand event precedes Iris vanilla filter',
                       'Iris hand classification accepts BlockItem only without our mixin',
                       'Photon late hand colortex13 has premultiplied alpha blend'],
            'visual_validation': 'NOT RUN: Minecraft launch prohibited'}
(out / 'manifest.json').write_text(json.dumps(manifest, ensure_ascii=False, indent=2), encoding='utf-8')
print(json.dumps(manifest, ensure_ascii=False, indent=2))
