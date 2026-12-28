"""Freeze shared renderer device source with the whole321-stage input graph.

No Java, shader compiler, VM, device, GL, formula or game is executed.
"""
import argparse
from pathlib import Path
import prepare_solar_grenade_field_owner as base

FULL=base.EV/'solar_grenade_full_source_closure_run1'


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh whole device source closure required')
    a.out.mkdir(parents=True);wrappers=base.read(FULL/'renderer_device_wrappers_run1/report.json')
    textures=base.read('E:/A2/solar_grenade_native_texture_upload_20261014_run1/report.json')
    source_dir=base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render'
    classes={name:base.ref(source_dir/name)for name in ['NativeSolarMaterialGl.java','NativeSolarGlRenderStates.java','NativeSolarGlScope.java',
        'NativeSolarOwnedMaterialBindings.java','NativeSolarParticleGpuOrder.java','NativeSolarParticlePrepare.java','NativeSolarOwnedParticleRuntime.java']}
    states=base.read(base.EV/'solar_render_states_closure_run1/report.json')
    nonzero=[dict(raster=r['raster_index'],bias=r['depth_bias_index'])for r in states['raster_states']if any(
        r['descriptor'][key]!=0 for key in ['depth_bias','depth_bias_clamp_bits','slope_scaled_depth_bias_bits'])]
    base.save(a.out/'report.json',dict(item=2216698406,tool=base.ref(__file__),source_classes=classes,
        whole_shader_input_graph=base.ref(FULL/'renderer_device_wrappers_run1/report.json'),
        actual_prepare_assembly=base.ref(FULL/'particle_prepare_assembly_source_run2/report.json'),
        native_texture_upload=base.ref('E:/A2/solar_grenade_native_texture_upload_20261014_run1/report.json'),
        original_render_state_tables=base.ref(base.EV/'solar_render_states_closure_run1/report.json'),
        original_MRT_and_resolve=base.ref(FULL/'mrt_compositor_closure_run3/report.json'),
        source_counts=dict(materials=len({r['material']for r in wrappers['stages']}),stages=len(wrappers['stages']),
            textures=len(textures['rows']),dormant_signature_inputs=len(wrappers['dormant_signature_rows_not_bound']),
            actual_missing_samplers=len(wrappers['actual_TFX_sampler_missing']),
            unconsumed_non_sampler_table_rows=len(wrappers['unconsumed_source_sampler_table_rows_preserved'])),
        implemented_device_source=[
            'separable VS/PS program objects retain independent original stage CB registers',
            'explicit paired semantic locations and gl_PerVertex declaration',
            'all original mip bytes and sRGB view selection, BC4volumes decoded original scalars, BC7volume nativecompressed',
            'typed buffer SRV ranges, SSBO UAV ranges and layered uint3D image UAVs',
            'actual TFX-bound sampler descriptors and source static SRV override order',
            'typed Load OOB bit vectors and actual mip counts required from source view provider',
            'original Count/Base/Stride Compute groups, read/write barriers keyed by real allocation identity',
            'all declared MRT attachments with explicit depth/stencil aspect and dimensions',
            'original target format allocation and shared-storage depth/stencil aliases without initialization fallback',
            'explicit source clears preserve D3D whole-view clear semantics across existing GL scissor/write masks',
            'original array/indexed draw topology/count/index type/basevertex/instances',
            'all eight independent blend targets including source extraRT4..7writeMask0',
            'source-selected depth/stencil/raster/scissor/samplemask/clip/frontface states',
            'capture and restore actual used GL texture/buffer/image/program/framebuffer and all changed draw state'],
        remaining=[
            'actual frame-camera-scene constant buffer bridge and source actor/Work pose',
            'original CPU per-record attributes/stream allocation; quaternion source order is independently frozen',
            'source pass graph joining particle/light grid/screen/type24 attachments and draws',
            'nonzero depth-bias precision bridge for actual depth format; required, never set to zero',
            'multisample target bridge: current source rejects samples!=1 before admission',
            'whole Minecraft scene scheduling and real camera/depth/lighting input snapshots',
            'source typed-view OOB/missing components provider and actual resource-view format selection'],
        nonzero_original_depth_bias_states_require_explicit_bridge=nonzero,
        admission=dict(NativeSolarMaterialGl_RUNTIME_ADMITTED=False,NativeSolarMaterialGl_WHOLE_SKILL_TEST_ALLOWED=False,
            every_device_entry_rejects_before_GL_calls=True,no_automatic_registration=True),
        primary_API_references=[
            'https://wikis.khronos.org/opengl/GLAPI/glUseProgramStages',
            'https://registry.khronos.org/OpenGL/specs/gl/GLSLangSpec.4.60.html',
            'https://registry.khronos.org/OpenGL/specs/gl/glspec46.core.pdf',
            'https://registry.khronos.org/OpenGL/extensions/ARB/ARB_texture_compression_bptc.txt'],
        source_only=True,Java_compiled=False,shader_compiled=False,effect_formulas_evaluated=False,native_code_executed=False,
        VM_run=False,GL_run=False,MC_run=False,runtime_admitted=False,whole_skill_test_allowed=False,complete_skill=False))
    print(dict(materials=len({r['material']for r in wrappers['stages']}),stages=len(wrappers['stages']),textures=len(textures['rows']),GL_run=False))


if __name__=='__main__':main()
