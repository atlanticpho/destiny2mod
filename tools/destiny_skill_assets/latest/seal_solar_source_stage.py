"""Offline-only Solar source postflight: long-path inputs, candidate, manifest.

Never invokes Tiger or changes source/production. Existing batch evidence is
immutable. The early inspection's null texture refs are checked through the
Windows long-path prefix rather than re-extracting successful source files.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import os
from pathlib import Path
import struct

REPO = _project_path(Path(__file__)).resolve().parents[3]
TOOLS = _project_path(REPO / 'tools/destiny_skill_assets/latest')


def native(p):
    p = str(_project_path(Path(p)).resolve())
    return '\\\\?\\' + p if os.name == 'nt' and not p.startswith('\\\\?\\') else p


def ref(p):
    p = _project_path(Path(p)).resolve()
    with open(native(p), 'rb') as f:
        b = f.read()
    return dict(path=str(p), bytes=len(b), sha256=hashlib.sha256(b).hexdigest())


def read(p):
    with open(native(p), encoding='utf-8-sig') as f:
        return json.load(f)


def save(p, v):
    if os.path.exists(native(p)):
        raise FileExistsError('Do not overwrite frozen evidence: ' + str(p))
    _project_path(Path(p)).parent.mkdir(parents=True, exist_ok=True)
    with open(native(p), 'w', encoding='utf8', newline='\n') as f:
        f.write(json.dumps(v, ensure_ascii=False, indent=2, allow_nan=False) + '\n')


def main(out):
    owners = read(out/'owned_inventory.json')
    inputs = read(out/'input_inspection.json')
    batch = out/'extraction_batch_run1'
    receipt = read(batch/'batch_receipt.json')
    if receipt['success'] is not True or receipt['bounded_batch_count'] != 1:
        raise ValueError('The original bounded extraction has not completed')
    freezes = [batch/'particles/source_freeze_tags.json', batch/'direct_inputs/source_freeze_tags.json',
               batch/'raster_materials/source_freeze_materials.json']
    if any(read(f)['before_after_frozen'] is not True or read(f)['source_version'] != owners['source_version'] for f in freezes):
        raise ValueError('Extraction freeze receipts differ')
    materials_file = batch/'raster_materials/materials/materials.json'
    materials = {m['material']:m for m in read(materials_file)}
    texture_rows = []
    for mat in materials.values():
        for stage, data in mat['stages'].items():
            for t in data.get('textures', []):
                p = t.get('file')
                identity = ref(p) if p and os.path.isfile(native(p)) else None
                if identity:
                    with open(native(p), 'rb') as f:
                        header = f.read(24)
                    if header[:8] != b'\x89PNG\r\n\x1a\n' or struct.unpack_from('>II', header, 16) != (t['width'],t['height']):
                        raise ValueError('Original texture PNG identity/dimensions differ')
                texture_rows.append(dict(material=mat['material'], stage=stage, texture=t['tag'], slot=t['slot'],
                    original_texture_content_sha256=t['source_sha256'], mip0_png=identity,
                    srgb=t['srgb'], dimensions=[t['width'],t['height']],
                    native_mips=t.get('native_mips'), native_mips_error=t.get('native_mips_error'),
                    prior_null_input_reason='Python ordinary Win32 path exceeds MAX_PATH' if identity and len(str(p))>=260 else None))
    save(out/'texture_longpath_postflight.json', dict(schema=1, original_material_export=ref(materials_file),
         textures=texture_rows, unique_mip0_pngs=len({t['texture'] for t in texture_rows if t['mip0_png']}),
         missing_mip0_refs=sum(t['mip0_png'] is None for t in texture_rows),
         native_mip_export_complete=False,
         correction='input_inspection.json null PNG refs were ordinary-path false negatives; original bytes are retained unchanged.',
         texture_reextraction=False))

    particle = next(p for p in inputs['particles'] if p['particle']=='80C34244')
    skill = next(s for s in owners['skills'] if s['inventory_hash']==2747500761)
    seq = next(c for c in skill['components'] if c['tag']=='80C33606')
    node = next(n for n in seq['nodes'] if n['group']=='work' and n['index']==4)
    tex = [t for t in texture_rows if t['material']==particle['raster_material'] and t['stage']=='Pixel']
    if node['particles'] != ['80C34244'] or not particle['program_decode']['decoded'] or len(tex)!=2 or any(t['mip0_png'] is None for t in tex):
        raise ValueError('Fixed direct-owned conversion candidate differs')
    unknown = [dict(program=p['tag'],source=p['source'],error=p['decode_error']) for p in inputs['programs'] if not p['decoded']]
    counts = []
    for s in owners['skills']:
        sequences = [c for c in s['components'] if 'nodes' in c]
        counts.append(dict(inventory_hash=s['inventory_hash'],entity=s['entity'],direct_components=s['direct_component_count'],
             sequences=len(sequences),sequence_tags=[c['tag'] for c in sequences],
             particle_work_rows=sum(bool(n.get('particles')) for c in sequences for n in c['nodes']),
             unique_particles=len({t for c in sequences for n in c['nodes'] for t in n.get('particles',[])})))
    summary = dict(schema=1, source_version=owners['source_version'], source_lock=owners['source_lock'],
         source_batch=ref(batch/'batch_receipt.json'),source_freeze_receipts=[ref(f) for f in freezes],
         inventory=ref(out/'owned_inventory.json'),input_inspection=ref(out/'input_inspection.json'),skills=counts,
         totals=dict(particles=26,programs=24,programs_decoded=22,raster_materials=19,
                     matched_decoded_program_material_particles=24,unique_mip0_pngs=len({t['texture'] for t in texture_rows if t['mip0_png']})),
         primary_conversion_candidate=dict(inventory_hash=2747500761,entity='80C2FAAB',
             configured_contract=skill['source_contract'],entity_owner_row=seq['entity_owner_row'],
             sequence='80C33606',sequence_source=seq['source'],work=node,
             particle_array_row=7776,particle_hash_field_offset=7792,particle=particle,
             original_pixel_textures=tex,
             readiness='exact owned material pixel core and program expression translation candidate; not converted or installed',
             direct_evidence=['typed entity owner row356 -> component80C33606/80808179',
                'work4@7480/808067B9 -> particle slot@7792=80C34244/80806920',
                'particle program@0=80C34240/80806927; raster material@24=80C3420B/80806DAA',
                'VS80C38B4D and PS80C3C0F8 original DXBC/HLSL exported',
                'PS uses original t0=80D8A448 and t1=80A683A8; both original mip0 PNGs checked',
                'PS preserves two-texture UV distortion, gamma2.2, threshold/cutout, additive color; it has no t10/t20/t21 scene depth/fog reads'],
             unresolved=['program host_scalar0, bank5:1.w and bank5:2.x providers',
                'birth_transform2/render_transform1 provider and source-local sequence branch gate',
                'additional declaration slots@8=80C34242,@12=80C34219,@20=80C34209 are recorded but not extracted/interpreted',
                'native vertex attributes/velocity-oriented quad inputs, emission count/spawn distribution/clock',
                'native texture mip chain: exporter reported MAX_PATH-related SaveToWICFile error',
                'scene exposure inputs cb13/cb8 remain source scene bindings, not restored MC values'],
             native_live_dispatch_verified=False,native_emitter_complete=False,material_converted=False,
             production_installed=False,in_game_verified=False),
         undecoded_programs=unknown,
         important_non_equivalence='BurningMaul particle80A5B6AA/material80A5B6A5 emits signed distortion MRT output; it is not an ordinary flame-color sprite and needs compositor binding.',
         statuses=dict(extracted=True,converted=False,integrated=False,in_game_verified=False,complete_native_effect=False),
         production_modified=False,build_or_client_run=False)
    save(out/'conversion_candidates.json',summary)

    # Preserve the exact earlier inventory-tool version as well as current tools.
    initial=(TOOLS/'audit_solar_source_layers.py').read_text(encoding='utf8')
    newer="""            matches = db.execute('SELECT class,size,package FROM entries WHERE hash=?', (int(target, 16),)).fetchall()
            tm = meta(db, target) if len(matches) == 1 else None
            slots.append(dict(offset=offset, raw_u32_hex=target, target_metadata=tm,
                              selected_for_direct_input_extract=offset in (0, 24),
                              interpretation='known_typed_slot' if offset in (0,24) else 'uninterpreted_direct_u32_not_semantic_proof'))"""
    earlier="""            tm = meta(db, target)
            slots.append(dict(offset=offset, raw_hash=target, target_metadata=tm,
                              selected_for_direct_input_extract=offset in (0, 24)))"""
    initial=initial.replace(newer,earlier)
    initial_bytes=initial.encode('utf8')
    if hashlib.sha256(initial_bytes).hexdigest()!=owners['tool']['sha256']:
        raise ValueError('Unable to archive exact initial inventory tool')
    snapshots=out/'tool_snapshots'
    snapshots.mkdir()
    (snapshots/'audit_solar_inventory_initial.py').write_bytes(initial_bytes)
    dependencies=[TOOLS/'audit_solar_source_layers.py',TOOLS/'extract_solar_source_batch.ps1',TOOLS/'extract_locked_skill_effects.ps1',_project_path(Path(__file__)),
        _project_path(REPO/'tools/weapon_pipeline/charm_bridge.ps1'),_project_path(REPO/'tools/weapon_pipeline/read_extra_tags.ps1'),
        _project_path(REPO/'tools/weapon_pipeline/extract_materials.ps1'),_project_path(REPO/'tools/weapon_pipeline/export_texture_paths.ps1'),
        _project_path(REPO/'tools/weapon_pipeline/export_texture_mips.ps1'),_project_path(REPO/'tools/weapon_pipeline/particle_curves.py'),
        _project_path(REPO/'tools/weapon_pipeline/source_fire_effects.py'),TOOLS/'trace_player.py',_project_path(Path(owners['source_lock']['path']))]
    for p in dependencies:
        (snapshots/p.name).write_bytes(_project_path(Path(p)).read_bytes())

    readme='''# 烈日两个已确认实体：一次有界源提取

源版本 `{version}`。唯一 source-locked batch 已正常结束，三段提取前后 EXE、Tiger 与包指纹均一致；没有重复成功提取，没有生产修改、MC 或 Gradle 执行。

| confirmed contract | 实体直接组件 | owned sequence | typed 粒子 work / 不重复粒子 |
|---|---:|---|---:|
| 2747500761 Hammer of Sol | 21 | 80C3D644、80C33606 | 6 / 6 |
| 2747500760 Burning Maul | 22 | 80C37D2A、80C3B3A0、80C3B3E2 | 41 / 20 |

总计 **26 粒子声明、24 program、19 raster material** 已提取；**22 program** 可由当前解码器解出（覆盖24粒子）。`80C3D63E` 与 `80C3B3A7` 均停在 bytecode offset0x44 的 opcode5D；没有强套其他骨架/技能或扩大控制流搜索。

## 明确可继续转换的层

`2747500761 → item80DE110A → wrapper80C2FA8C → component80C3D626@19912 → entity80C2FAAB → owner row356 → sequencer80C33606 → work4@7480(schema808067B9) → particle slot@7792=80C34244 → program80C34240 / material80C3420B → VS80C38B4D / PS80C3C0F8`。

这条链确认配置所有权；没有用资源名称或外观归属。原VS/PS的DXBC、HLSL、cbuffer、TFX、sampler均在 `extraction_batch_run1/raster_materials`。该PS直接使用原贴图 `80D8A448` 与 `80A683A8`，两张mip0原PNG均可读取且尺寸吻合。它的双贴图UV扰动、gamma2.2、阈值/裁剪与加色核心有明确原指令，可作为下一项独立材质转换对象。它没有t10/t20/t21场景深度/雾采样，仍有原曝光输入需要明确场景适配。

**尚未转换/接入/实机验证。** program虽已解码，host_scalar0、bank5:1.w/5:2.x、transform2/1、原出生数量/分布/时钟、速度定向quad输入和父group分支仍未确认。额外声明槽8/12/20的material引用已如实记录；本批仅提取已知program@0和raster@24，没有进一步扩图。不能据local start0声称原版释放时点或必定实战选中。

## 文件与读取边界

- `owned_inventory.json`：合同原路径/SHA、实体owner row、所有直接组件/sequence/group/work/typed粒子；原item/wrapper/component/entity bytes复制在 `original_owned_raw`。
- `direct_particle_inputs.json`：72B粒子声明的直接字段、包/schema、提取边界。
- `input_inspection.json` / `decoded_programs`：原程序表达式与shader元数据。
- `texture_longpath_postflight.json`：纠正早期普通Win32路径超过260字符导致的PNG `input:null`；使用 `\\\\?\\` 读取证明原文件已成功导出，没有重提取。
- `conversion_candidates.json`：固定候选的精确边、原文件/SHA和未解输入。
- `stage_manifest.json`：全部本轮文件字节与SHA256；`tool_snapshots`保留确切工具版本和源lock。

原mip链导出确实有SaveToWICFile路径错误，mip0成功不代表原mip链齐全。BurningMaul的 `80A5B6AA/material80A5B6A5` 是signed distortion的双MRT输出，不能当普通火焰贴片；其compositor绑定另缺。其他typed粒子也只是配置归属，未确认技能live dispatch、命中分支或emitter宿主。

## 复跑方法

从仓库根目录用Python运行 `tools/destiny_skill_assets/latest/audit_solar_source_layers.py inventory --out <全新目录>`，再运行 `tools/destiny_skill_assets/latest/extract_solar_source_batch.ps1 -OutputDirectory <同目录>`。wrapper对每段强制current source lock检查。只读收尾用 `seal_solar_source_stage.py --out <同目录>`。工具拒绝覆盖既有证据，不应重跑本次成功目录。
'''.format(version=owners['source_version'])
    rp=out/'README.md'
    if rp.exists():
        raise FileExistsError('README already exists')
    rp.write_text(readme,encoding='utf8')
    files=[]
    for base, dirs, names in os.walk(native(out)):
        for name in names:
            path=str(_project_path(Path(base))/name)
            canonical=_project_path(Path(path[4:] if path.startswith('\\\\?\\') else path))
            if canonical.name=='stage_manifest.json':
                continue
            identity=ref(canonical)
            identity['relative_path']=canonical.relative_to(out).as_posix()
            files.append(identity)
    files.sort(key=lambda f:f['relative_path'])
    save(out/'stage_manifest.json',dict(schema=1,source_version=owners['source_version'],files=files,
         file_count=len(files),total_bytes=sum(f['bytes'] for f in files),
         source_lock_frozen=True,source_batch_count=1,production_modified=False,
         extracted=True,converted=False,integrated=False,in_game_verified=False))
    print(json.dumps(dict(files=len(files),bytes=sum(f['bytes'] for f in files),
         unique_mip0_pngs=summary['totals']['unique_mip0_pngs'],candidate='80C34244 / 80C3420B',
         manifest=ref(out/'stage_manifest.json')),ensure_ascii=False))


if __name__=='__main__':
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out',type=Path,required=True)
    main(ap.parse_args().out.resolve())
