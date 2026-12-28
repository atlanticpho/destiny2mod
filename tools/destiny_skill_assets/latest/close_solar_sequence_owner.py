"""Archive original sequence owner control flow. No node, callback or effect runs."""
import argparse
import json
import struct
from pathlib import Path
from close_solar_grenade_work_clocks import CurrentNativeIndex, ROOT, BASE, pin
from solar_native_rip_candidates import candidates
from close_solar_grenade_scene_inputs import static_field_uses


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out', type=Path, required=True)
    args = ap.parse_args()
    args.out.mkdir(parents=True, exist_ok=False)
    n = CurrentNativeIndex()
    functions = []
    for rva in (0x10e7d40, 0x10e8a30, 0x10e8d50, 0x10ea040, 0x10ea430,
                0x10ead60, 0x10ebb90, 0x10ec1c0, 0x10ec2e0, 0x10ecdd0,
                0x10ed290, 0x10ee070, 0x10eeac0, 0x10e9a30, 0x10ed1d0):
        dest = args.out/f'{rva:08X}.asm'
        n.dump(rva, dest)
        functions.append(pin(dest))
    zero = list(n.md.disasm(n.image[0x340e10:0x340e1b], BASE+0x340e10))
    if [(i.mnemonic, i.op_str) for i in zero] != [
            ('mov', 'qword ptr [rcx], 0'), ('mov', 'rax, rcx'), ('ret', '')]:
        raise ValueError('Original zero-clock leaf differs')
    dest = args.out/'00340E10_zero_clock_leaf.asm'
    dest.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}' for i in zero)+'\n')
    functions.append(pin(dest))
    exact = []
    for rva, expected in {
        0x10e8b75:'mov word ptr [rdi + 0x18], dx',
        0x10e8b88:'mov word ptr [rdi + 0x1a], dx',
        0x10e8c40:'cmp ebp, dword ptr [rip + 0x177521a]',
        0x10e8cba:'or dword ptr [rsi + r14*4 + 0x318], r12d',
        0x10ea171:'call 0x1416480d0',
        0x10ea1a7:'call 0x1410ec1c0',
        0x10ea214:'call 0x1410e8a30',
        0x10ea25b:'call 0x1410ecdd0',
        0x10eeac0:'mov qword ptr [rsp + 0x10], rbx',
        0x10eebd8:'lea r8, [rip + 0x21bb9d9]',
        0x10eec0c:'call r8',
        0x10eec14:'call 0x1410e9a30',
        0x10ecdf7:'inc byte ptr [rax + 0x19]',
        0x10ecef3:'call 0x1410ec2e0',
        0x10e7f4d:'movss dword ptr [rsp + 0x70], xmm6',
        0x10e7f84:'sete dl',
    }.items():
        ins = next(n.md.disasm(n.image[rva:rva+15], BASE+rva, count=1))
        actual = ins.mnemonic+' '+ins.op_str
        if actual != expected:
            raise ValueError((hex(rva), actual, expected))
        exact.append(dict(rva=f'{rva:08X}', instruction=actual, bytes=ins.bytes.hex()))
    settings = []
    for rva, width in ((0x285de60,4),(0x285de74,1)):
        settings.append(dict(rva=f'{rva:08X}', partial_bootstrap_bytes=n.image[rva:rva+width].hex(),
            rip_references=candidates(n,rva), module_base_displacement_uses=static_field_uses(n,rva),
            initializer_proven=False, default_substituted=False))
    java = ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render'
    report = dict(schema=1, skill=2216698406, source_only=True,
        tool=pin(__file__), image=pin(n.path), native=functions, exact_instructions=exact,
        group_stop_table=[f'{x:08X}' for x in struct.unpack_from('<7I',n.image,0x10ea280)],
        original_runtime_settings=settings,
        control_flow=dict(start='Work delay then duration; group delay/repeat/catch-up. Fresh zero-elapsed inactive group sets disabled bit.',
            callbacks='Source kind registry00 duration,08 start,10 natural finish,18 forced stop,30 tick,48 hidden-state. Null only when source registry proves null.',
            stop='Remove group active index and zero clock first; stop active children in source order; reset completed/children/finish flags; repeat or notify parent.',
            parent='Byte completion count wraps. Work natural finish increments parent without immediate recursion; forced work stop does not notify. Group terminal may immediately update parent with zero delta.',
            root='Original16CB190 publication plus343/3A8 termination policy remain actual actor bridge callbacks.',
            predicates='Read only at actual source branch. Missing scope remains original boolean result, never a guessed scalar0.',
            frame='Ascending mutable active works then ascending mutable active groups; no same-frame finish after positive clock decrement reaches0.'),
        authored_sources=[pin(java/name) for name in ('NativeSolarSequenceOwner.java',
            'NativeSolarSourceGroup.java','NativeSolarWorkClock.java','NativeSolarActiveNodes.java')],
        remaining=['Settings285DE60/74 require initializer provenance, not partial bootstrap defaults',
            'Bind complete typed work callbacks and actual actor predicates/root completion',
            'Decode all recursively owned group kinds before runtime admission'],
        formulas_executed=False, compiled=False, VM_run=False, GL_run=False, MC_run=False,
        registered=False, whole_skill_complete=False, whole_skill_test_allowed=False)
    dest=args.out/'report.json'
    dest.write_text(json.dumps(report,indent=2)+'\n',encoding='utf8')
    print(json.dumps(pin(dest)))


if __name__ == '__main__':
    main()
