"""Compile the weapon changes and exercise real CPU BufferBuilders without launching Minecraft.

RenderType is replaced ONLY in the test JVM to avoid its static initialization of all
game registries. MultiBufferSource, ByteBufferBuilder, BufferBuilder and the production
GunHandRenderContext are real. RecordingType replaces GPU submission with vertex counts.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import os
import subprocess
from run_animation_system_checks import OUT as CHECK_OUT, current_classpath

ROOT = _project_path(Path(__file__)).resolve().parents[2]
OUT = CHECK_OUT / 'photon-hand'
OUT.mkdir(parents=True, exist_ok=True)
BASE = _project_path(ROOT / 'src/main/java/com/atlanticpho/destiny2mod')
SOURCES = [
    'client/render/GunHandRenderContext.java', 'client/render/IrisGunHandCompat.java',
    'mixin/client/IrisGunHandRendererMixin.java', 'client/event/FirstPersonRenderGunEvent.java',
    'client/bedrock/BedrockModel.java', 'client/bedrock/BedrockAttachmentModel.java',
    'client/bedrock/tacz/BedrockPolyMesh.java', 'client/bedrock/functional/MuzzleFlashRender.java',
    'client/bedrock/functional/AttachmentRender.java', 'client/bedrock/functional/LeftHandRender.java',
    'client/bedrock/functional/RightHandRender.java', 'client/bedrock/functional/TextShowRender.java',
    'util/RenderHelper.java',
]
cp = current_classpath()


def run(command):
    result = subprocess.run(command, cwd=ROOT, text=True, capture_output=True, encoding='utf-8', errors='replace')
    if result.returncode:
        raise RuntimeError(result.stdout + result.stderr)
    if result.stdout.strip():
        print(result.stdout.strip())


# First compile against REAL game dependencies, with no test boundary on classpath.
run(['javac', '-proc:none', '-encoding', 'UTF-8', '-cp', cp, '-d', str(OUT),
     *[str(_project_path(BASE / source)) for source in SOURCES], str(_project_path(ROOT / 'tools/tests/GunHandBufferChecks.java'))])
print('PASS: all 13 production weapon source files compile against existing project dependencies')

fixture = OUT / 'fixture-src/net/minecraft/client/renderer/RenderType.java'
fixture.parent.mkdir(parents=True, exist_ok=True)
fixture.write_text('''package net.minecraft.client.renderer;
import com.mojang.blaze3d.vertex.*;
public abstract class RenderType {
 private final VertexFormat format; private final VertexFormat.Mode mode; private final boolean sort;
 public RenderType(String name,VertexFormat format,VertexFormat.Mode mode,int size,boolean crumbling,
                   boolean sort,Runnable setup,Runnable clear) {this.format=format;this.mode=mode;this.sort=sort;}
 public VertexFormat format(){return format;} public VertexFormat.Mode mode(){return mode;}
 public boolean sortOnUpload(){return sort;} public boolean canConsolidateConsecutiveGeometry(){return true;}
 public abstract void draw(MeshData data);
}''', encoding='utf-8')
fixture_out = OUT / 'fixture-classes'
fixture_out.mkdir(exist_ok=True)
run(['javac', '-proc:none', '-cp', cp, '-d', str(fixture_out), str(fixture)])
runtime = os.pathsep.join([str(fixture_out), str(OUT), cp])
run(['java', '-cp', runtime, 'GunHandBufferChecks'])

# The event must reject the wrong Iris pass before the existing per-frame draw guard.
event = (_project_path(BASE / 'client/event/FirstPersonRenderGunEvent.java')).read_text(encoding='utf-8')
assert event.index('skipCurrentPass(stack)') < event.index('display -> renderFirstPersonGun')
assert 'try (var handContext = ' in event
for source in SOURCES:
    if 'bedrock/' in source or source == 'util/RenderHelper.java':
        assert 'Minecraft.getInstance().renderBuffers().bufferSource()' not in (_project_path(BASE / source)).read_text(encoding='utf-8'), source
print('PASS: hand event pass filtering precedes frame claim; all gun delegates use scoped buffer owner')
