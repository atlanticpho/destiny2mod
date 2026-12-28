"""Inventory original particle-program routing bytes, without asserting draws."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import collections
import json
import struct
from pathlib import Path

import audit_pulse_layer_inventory as inventory

ROOT, SOURCE = inventory.ROOT, inventory.SOURCE
DEST = SOURCE / 'analysis/render_routing'


def main():
    DEST.mkdir(exist_ok=True)
    inventory.INPUTS.clear()
    path = SOURCE / 'analysis/layer_inventory/inventory.json'
    data = json.loads(path.read_text(encoding='utf-8'))
    rows = []
    for tag, group in data['primary_sequences'].items():
        seq = inventory.raw(tag)
        assert inventory.sha(seq) == group['sha256']
        for work in group['work']:
            for ref in work.get('particle_systems', []):
                if ref['empty']:
                    continue
                assert struct.unpack_from('<I',seq,ref['offset'])[0] == int(ref['tag'],16)
                particle = inventory.raw(ref['tag'])
                program_tag, material_tag = [f'{struct.unpack_from("<I",particle,o)[0]:08X}' for o in [0,20]]
                program, material = inventory.raw(program_tag), inventory.raw(material_tag)
                assert len(program) > 0x147 and len(material) > 0x20
                rows.append(dict(sequence=tag,workIndex=work['index'],particleFieldOffset=ref['offset'],particle=ref['tag'],program=program_tag,material=material_tag,
                    programCategoryByte=program[0x144],program144to147Hex=program[0x144:0x148].hex(),emitterStateCopyBytes=program[0x147],
                    materialRaw0C=material[0xC:0x10].hex(),materialRaw20=material[0x20:0x24].hex(),programSha256=inventory.sha(program)))
    groups = collections.defaultdict(list)
    for row in rows:
        groups[row['programCategoryByte']].append(f"{row['sequence']}/work{row['workIndex']}")
    result=dict(sourceOnly=True,sourceBuild=data['build'],rows=rows,programCategoryGroups=dict(sorted(groups.items())),
        interpretation='Original 011ECB30 reads program+144 into registration descriptor+24. End-to-end native routing proof is maintained separately in distortion_category.',
        originalSkillDispatchVerified=False,originalLivePassInputsVerified=False,simultaneousLayerCountVerified=False,
        excluded='Non-particle screen/light work nodes are not counted here. Category count is not visible effect layer count.')
    (DEST/'program_categories.json').write_text(json.dumps(result,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    lines=['# 原粒子程序分类字段盘点','',
           '逐项重新读取两条候选序列的非空粒子引用、程序与材质。下表是原程序 `+144` 字节；原登记producer `011ECB30` 读取该字段。原执行链另见 `../distortion_category/`。这里不把字段盘点当作现场draw或真实技能调度。','',
           '| 序列/work | 粒子程序 | +144分类字节 | +147状态复制字节 | 材质 |','|---|---|---:|---:|---|']
    lines += [f"| {r['sequence']}/{r['workIndex']} | {r['program']} | {r['programCategoryByte']} | {r['emitterStateCopyBytes']} | {r['material']} |" for r in rows]
    lines += ['', '程序分类与材质raw+0C是两个不同来源，不能混用。work8程序分类为8，work9为7，work20为17；+147是emitter-state复制长度，不能把16当绘制分类。',
              '', '非粒子屏幕/光源节点未包含；同分类不代表同时启停，也不代表贴图或合成相同。所有原始文件路径/SHA及引用偏移保存在JSON和清单。未修改Minecraft或HTML。','']
    (DEST/'README.md').write_text('\n'.join(lines),encoding='utf-8')
    files=list(inventory.INPUTS.values())+[dict(path=path.relative_to(ROOT).as_posix(),bytes=path.stat().st_size,sha256=inventory.sha(path.read_bytes()))]
    tool=_project_path(Path(__file__))
    files.append(dict(path=tool.relative_to(ROOT).as_posix(),bytes=tool.stat().st_size,sha256=inventory.sha(tool.read_bytes())))
    outputs=[dict(path=p.relative_to(ROOT).as_posix(),bytes=p.stat().st_size,sha256=inventory.sha(p.read_bytes())) for p in sorted(DEST.iterdir()) if p.is_file() and p.name!='source_manifest.json']
    for r in files+outputs:
        p=_project_path(ROOT/r['path']);assert p.stat().st_size==r['bytes'] and inventory.sha(p.read_bytes())==r['sha256']
    (DEST/'source_manifest.json').write_text(json.dumps(dict(sourceFiles=files,outputs=outputs),ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print(json.dumps(dict(rows=len(rows),categories=dict(sorted(collections.Counter(r['programCategoryByte'] for r in rows).items())),sourceFiles=len(files)),ensure_ascii=False))


if __name__=='__main__':
    main()
