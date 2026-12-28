"""Freeze owned colour/feedback source and the MC adapter. No expression runs."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import hashlib,json,struct

ROOT=_project_path(Path(__file__)).resolve().parents[3]
JAVA=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render')
OUT=_project_path(Path('E:/A2/solar_mc_colour_feedback_20261014_run1'))
MATERIALS=_project_path(Path('E:/A2/solar_grenade_feedback_colour_materials_20261014_run1'))
BITS=_project_path(Path('E:/A2/solar_grenade_feedback_colour_material_bits_20261014_run1/original_material_static_bits.json'))
FEEDBACK=_project_path(Path('E:/A2/solar_grenade_ba3_feedback_20261014_run1'))
IMAGE=_project_path(ROOT/'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin')

def pin(path):
    path=_project_path(Path(path));data=path.read_bytes()
    return dict(path=str(path),bytes=len(data),sha256=hashlib.sha256(data).hexdigest())

def main():
    OUT.mkdir(parents=True,exist_ok=True)
    source=(FEEDBACK/'raw/80C3A4E8.bin').read_bytes()
    rows=[]
    for offset in (0xa0,0xc4):
        values=struct.unpack_from('<9I',source,offset)
        rows.append(dict(offset=offset,literal_u32=[f'{x:08X}'for x in values],
                         exclusive_presentation_mode=values[0]&255,flags=values[0]>>8,
                         bank31D8=None,vector31C2=f'{values[2]:08X}',channels31D3=None,
                         direction31C7=None,sound=None))
    with IMAGE.open('rb')as stream:stream.seek(0x297c97c);contrast=stream.read(4)
    materials=json.loads((MATERIALS/'materials/materials.json').read_text('utf8'))
    report=dict(item=2216698406,tool=pin(__file__),image=pin(IMAGE),
        source_materials=pin(MATERIALS/'materials/materials.json'),source_material_freeze=pin(MATERIALS/'source_freeze_materials.json'),
        exact_material_bits=pin(BITS),
        shaders=[dict(material=m['material'],stage=stage,shader=data['shader'],
            dxbc=pin(MATERIALS/'materials'/f'{m["material"]}_{stage}.bin'),
            hlsl=pin(MATERIALS/'materials'/f'{m["material"]}_{stage}.hlsl'))
            for m in materials for stage,data in m['stages'].items()],
        new_component_feedback=dict(source=pin(FEEDBACK/'raw/80C3A4E8.bin'),
            source_freeze=pin(FEEDBACK/'source_freeze_tags.json'),actual_owner='BA3D/BA3E3F70+E0',rows=rows,
            dependencies='A81A/A81B already preserved by ChildFeedback source; no new bank/channel/direction/sound'),
        functions=[pin(p)for p in sorted(OUT.glob('*.asm'))],
        java=[pin(JAVA/f'{name}.java')for name in ['NativeSolarMcColourFeedback','NativeSolarMcFeedback','NativeSolarMcCameraFeedback',
            'NativeSolarMcScreenFrame','NativeSolarMcLightFrame','NativeSolarMcLightRenderer']],
        colour=dict(source='76B2A0 ->779FB0 ->77B540 pipelineD5 ->D2F5',
            matrix='diag=sqrt(row0RGB)*(1+contrastResponse*row1.w^2); translation=row1RGB-row1.w^2; weighted sum over identity',
            actual_hue_saturation='all owned row2 components are0; hue0, saturation1',
            pixel='D2F5 first three saturate(dot(inputColour, matrixRow)) instructions; unrelated global CB7 grading absent in MC',
            contrast_response=dict(rva='0297C97C',captured_hex=contrast.hex(),captured_float=struct.unpack('<f',contrast)[0],
                semantics='explicit MC profile setting copied from pinned runtime snapshot; not claimed source-initialized default'),
            vignette='18F74F0 row3/4 sentinel-aware shape; row6 threshold interpolation only when raw row7.z nonzero; max row7.z*weight;769DC0 coefficients'),
        feedback=dict(source='31C2 A01A60 ->113F8D0 ->76C6C0 scene40430 ->2D43C0 ->2D4CA0 ->D518 pipeline18C',
            first='world-origin projection; exact10D39F0 linear interpolation; actualD518 full VS/PS produce multiplier/additive MRT',
            second='B14900 separate direction HUD vector; original sampled RGB/alpha/time with explicit MC arc geometry',
            capacity='four global local-view vector slots; oldest replacement is permanent across cast lifetimes',
            coordinate='cast source origin converted to double MC world in CameraFeedback; commonSpace conversion only at final frame'),
        mc_facilities=dict(viewport='actual MC camera and dimensions; centred full-view ellipse where source uses-1 sentinel',
            neutral_vignette_thresholds=[.8,1.3],
            overlay_mask='MC untextured white mask; no unrelated player health HUD/wash/grade',
            offscreen='projected origin pinned to MC viewport boundary',
            second_curve_geometry='explicit small MC direction arc, not claimed original HUD art',
            targets='two full-size RGBA16F original overlay MRTs plus concrete colour composition'),
        source_only=True,compiled=False,shader_compiled=False,expressions_executed=False,native_executed=False,
        VM_run=False,GL_run=False,MC_run=False,complete_skill=False,
        remaining=['Whole renderer connects this concrete frame pass and staged4shaders',
                   'Whole-skill verification gate remains closed; no runtime or visual claim'])
    path=OUT/'report.json';path.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(report=pin(path),feedback_rows=len(rows),material_stages=4),ensure_ascii=False))

if __name__=='__main__':main()
