"""Translate work[62]'s five native stages without replacing its dynamics or color math."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import re
from grenade_vfx import ROOT,OUT,write
from dxbc_assembly import disassemble
from export_native_spark import translate
import native_collision_adapter as collision

DEST=_project_path(ROOT/'src/main/resources/assets/destiny2mod/native_vfx/secondary_spark')
STAGES={'birth':'815795E3','update':'80FEA377','prepare':'815282A0',
        'vertex':'80FDB9E2','pixel':'815282A3'}


def export():
    DEST.mkdir(parents=True,exist_ok=True)
    vertex=dict(header=['uniform mat4 HostClip;']+[f'out vec4 NativeV{i};' for i in range(4)],
        inputs=['uvec4 v7=uvec4(gl_VertexID);']+[f'uvec4 v{i}=floatBitsToUint(particleIn[gl_InstanceID*7+{i}]);' for i in range(7)],
        outputs=[f'NativeV{i}=uintBitsToFloat(o{i});' for i in range(4)]+['gl_Position=HostClip*uintBitsToFloat(o4);'])
    pixel=dict(header=['uniform sampler2D t0;']+[f'in vec4 NativeV{i};' for i in range(4)]+['out vec4 NativeTarget;'],
        inputs=[f'uvec4 v{i}=floatBitsToUint(NativeV{i});' for i in range(4)],
        outputs=['NativeTarget=uintBitsToFloat(o0);'])
    records=[]
    for name,tag in STAGES.items():
        binary=(OUT/f'shaders/{tag}.dxbc').read_bytes()
        shader,ops=translate(disassemble(binary),graphics={'vertex':vertex,'pixel':pixel}.get(name))
        if name=='update':shader=collision.install(shader)
        if name in ('vertex','pixel'):
            shader=re.sub(r'\bcb(\d+)\b',lambda m:('vs_' if name=='vertex' else 'ps_')+m.group(),shader)
        filename=name+({'vertex':'.vert','pixel':'.frag'}.get(name,'.comp'))
        (DEST/filename).write_text(shader,encoding='ascii',newline='\n')
        records.append(dict(stage=name,file=filename,shader=tag,dxbc_sha256=hashlib.sha256(binary).hexdigest(),
            glsl_sha256=hashlib.sha256(shader.encode()).hexdigest(),instructions=ops))
    texture=(DEST.parent/'textures/80c70c86.dds').read_bytes()
    report=dict(build='86657.20.08.23.1800.d2_rc',source_sequence='80EF1C70',node=62,
        particle='815282A5',program='80BDE333',material='815282A4',stages=records,
        texture='80C70C86',texture_sha256=hashlib.sha256(texture).hexdigest(),
        simulation_stride=6,render_stride=7,native_lifetime_seconds=[3,8],
        host_inputs=dict(count=25,step_seconds=1/60,transforms='identity',force=[0,0,0],
            step_bindings='particle_compute_bindings.json: all four age/integration/force/damping step slots',
            scene='Minecraft copied depth and reconstructed normals; empty scene for baseline',exposure=[1,1],blend='host additive RGB',
            grenade_trigger='opt-in MOD pulse cadence, not native emitter VM'),
        runtime_installed=True,full_explosion=False,grenade_binding_verified=False,collision_adapter=collision.PROVENANCE,
        unresolved=['native emitter VM and spawn schedule','force extern value and native clock value',
            'in-game scene collision acceptance','native blend state and exposure','grenade skill hash binding'])
    write(DEST/'provenance.json',report);write(OUT/'native_secondary_spark_port.json',report)
    print(dict(stages=len(records),instructions=sum(sum(r['instructions'].values()) for r in records)))


if __name__=='__main__':export()
