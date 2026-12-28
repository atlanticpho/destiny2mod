"""Freeze the bounded Withering selection/relative-state evidence, without a guessed action import."""
import argparse
import hashlib
import json
import sys
from pathlib import Path

ROOT=Path(__file__).resolve().parents[3]
sys.path.insert(0,str(ROOT/'tools'))
from workspace_paths import resolve_project_path
sys.path[:0]=[str(resolve_project_path(ROOT/'build/weapon-tools/python')),str(ROOT/'tools/weapon_pipeline')]
from divinity_current_native_index import CurrentNativeIndex,BASE


def ref(path):
    path=Path(path).resolve()
    return dict(path=str(path),bytes=path.stat().st_size,sha256=hashlib.sha256(path.read_bytes()).hexdigest())


def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True)
    out=ap.parse_args().out.resolve();out.mkdir(parents=True,exist_ok=True)
    old=Path('E:/destiny2mod-workspace/art/abilities/d2_skills_245048_20261010/skill_effects_20261012/actions/selected_variant_probe_run1/selected_variant_candidates.json')
    previous=json.loads(old.read_bytes())
    image=Path('E:/destiny2mod-workspace/research/runs/native-weapon-third-person-20261019/native-image/synthetic-image.bin')
    native=CurrentNativeIndex(image,'215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064')
    rows=[r for r in previous['nested_candidates'] if r['inventory_hash']==1341767667]
    if len(rows)!=2 or any(r['local_key']!='9A86D6A8' or r['child_keys']!=['1704C36C','1704C36C']
            or [p['clip_hash'] for p in r['physical_candidates']]!=['80A8AB7C'] for r in rows):
        raise ValueError('Own selected Withering candidate changed')
    checks=[]
    for rva,expected in [(0x66654A,'lea r8, [rsi + 0x1020]'),
                         (0x1883842,'mov dword ptr [rbx + 0x184], r9d'),
                         (0x188384D,'mov dword ptr [rbx + 0x180], ecx'),
                         (0x1883869,'mov qword ptr [rbx + 0x188], r9'),
                         (0x66655F,'mov r8d, dword ptr [rsi + 0x11a0]'),
                         (0x66656C,'mov rcx, qword ptr [rsi + 0x11a8]'),
                         (0x6665C9,'call 0x140233e70'),
                         (0x66F254,'call 0x140233e70'),
                         (0x666CF8,'lea rax, [rdi + 0x1020]'),
                         (0x666D02,'mov qword ptr [rdi + 0xe60], rax'),
                         (0x660C7B,'lea rcx, [rbx + 0x1b8]'),
                         (0x660C85,'call 0x140664c20'),
                         (0x660CDD,'cmp byte ptr [rdi + 0x40], bpl'),
                         (0x660D4E,'mov eax, dword ptr [rdi + 0x48]'),
                         (0x666F95,'mov eax, dword ptr [rdi + 0x1024]'),
                         (0x666FAB,'mov eax, dword ptr [rdi + 0x1020]')]:
        i=next(native.md.disasm(native.image[rva:rva+15],BASE+rva))
        actual=i.mnemonic+' '+i.op_str
        if actual!=expected:raise ValueError(f'Current source changed {rva:X}: {actual}')
        checks.append(dict(rva=f'{rva:08X}',instruction=actual,raw_hex=bytes(i.bytes).hex()))
    asm=[]
    for rva in [0x666440,0x18836A0,0x66F1E0,0x666F30,0x666C20,0x660C00]:
        p=out/'asm'/f'{rva:08X}.asm';native.dump(rva,p);asm.append(ref(p))
    leaf=[]
    for i in native.md.disasm(native.image[0x664C20:0x664C20+256],BASE+0x664C20):
        leaf.append(f'{i.address:X}: {i.mnemonic} {i.op_str}')
        if i.mnemonic=='ret':break
    if not leaf or not leaf[-1].endswith('ret '):raise ValueError('Bounded request-state pointer leaf changed')
    p=out/'asm/00664C20.asm';p.write_text('\n'.join(leaf)+'\n',encoding='utf8');asm.append(ref(p))
    value=dict(schema=1,inventory_hash=1341767667,own_selected_local='9A86D6A8',component='80C39400',
        own_configuration_route='367A ->365F ->two3662 ->365C ->1704C36C',
        physical_candidate='80C2FF9C key1704C36C ->80C2FF98 bank1776 ->80A8AB7C',
        inherited_previous_evidence=ref(old),current_native_image=ref(image),current_instructions=checks,asm=asm,
        corrected_relative_layout=dict(request_state='actor+0x1020',selected_variant_owner='state+0x180=actor+0x11A0',
                                       selected_variant_offset='state+0x188=actor+0x11A8'),
        actual_consumer='666440 reads actor+11A0/+11A8, resolves that source variant, and calls233E70;365F callback66F1E0 preloads its nested rows',
        bounded_next_reader=dict(writer='666C20 stores actor+1020 request reference at actor+E58/+E60 (cast-state CA0+1B8/+1C0)',
            reader='660C00 resolves that same reference via664C20, reads request-state+40/+48 event control, then invokes662F20',
            no_promotion='This state/event reader is not evidence that nested1704C36C was published as a character animation key'),
        unresolved='No proved active publication from the nested selected variant keys to the body request keys actor+1020/+1024 returned by666F30',
        excluded='Sibling DBF8E420 belongs to unselected localC6F777FA; not assigned to this skill',
        named_animation_binding_complete=False,converted_or_published=False,game_started=False,
        human_conclusion='枯萎之刃自己的动作候选找到了，也确认选定变体确实被原函数读取；但何时发布成角色实际动作还未闭合，因此没有把候选动作冒接到正式技能。')
    (out/'withering-action-boundary.json').write_text(json.dumps(value,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(instruction_checks=len(checks),selected_rows=len(rows),source_asm_files=len(asm),published=False)))


if __name__=='__main__':main()
