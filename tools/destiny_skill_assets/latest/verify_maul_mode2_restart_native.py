"""Verify the current Work4 restart publication and its actual CPU consumer.

Only the named current executable instructions/table are read. No native code,
Minecraft or GPU executes. This is separate from the actual Java-chain check.
"""
import argparse, hashlib, json, struct, sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(ROOT/'tools/weapon_pipeline'),'E:/destiny2mod-workspace/toolchains/research-python/weapon']
from divinity_current_native_index import CurrentNativeIndex,BASE
IMAGE=Path('E:/destiny2mod-workspace/research/runs/native-weapon-third-person-20261019/native-image/synthetic-image.bin')
SHA='215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064'
CHECKS={
 0x38C3AA:'mov ebx, 1',0x38C3AF:'mov dword ptr [rsp + 0x48], 3',
 0x38C3B7:'mov dword ptr [rsp + 0x4c], ebx',0x38C407:'call 0x14077bd10',
 0x77BD26:'mov qword ptr [rbx + 0x80], rdx',0x38C438:'call 0x14038e470',
 0x38E875:'movaps xmm0, xmmword ptr [rsi]',0x38E87E:'movdqa xmmword ptr [rbx + rax*8], xmm0',
 0x392814:'mov edx, dword ptr [rcx + 0xc]',0x392821:'call 0x1403906d0',
 0x390896:'test r11d, r11d',0x390899:'jne 0x1403908b1',
 0x39089B:'lea edx, [r11 + 7]',0x39089F:'call 0x140c2b050',
 0x3908B1:'xor edx, edx',0x3908B3:'call 0x140c2b050',
 0x3908B8:'mov eax, dword ptr [rdi + 0x44]',0x3908BB:'shr eax, 2',
 0x3908C0:'je 0x1403908e4',0x3908C7:'movzx ecx, word ptr [rax + 0x20]',
 0x3908D8:'cvttss2si ecx, dword ptr [rax + rcx*4]',0x3908DD:'mov word ptr [rbx + 0x220], cx',
 0x3908F9:'movzx ecx, word ptr [rax + 4]',0x39090A:'mov dword ptr [rax + rcx*4], r14d',
 0x390913:'cmp byte ptr [rax + 0x5c], 4',0x39092A:'mov dword ptr [rax + rcx*4], r14d',
}
def verify(out):
 n=CurrentNativeIndex(IMAGE,SHA);rows=[]
 for rva,want in CHECKS.items():
  instruction=next(n.md.disasm(n.image[rva:rva+15],BASE+rva));actual=instruction.mnemonic+' '+instruction.op_str
  assert actual==want,(hex(rva),actual,want)
  rows.append(dict(rva=f'{rva:08X}',bytes=instruction.bytes.hex(),instruction=actual))
 target=struct.unpack_from('<I',n.image,0x392C24+3*4)[0];assert target==0x392814
 report=dict(schema=1,image=str(IMAGE),image_sha256=SHA,jump_table_392C24_kind3_target=f'{target:08X}',instructions=rows,
  closure='Work4 reuse -> clock80 write -> kind3/subkind1 publication queue -> actual392821 consumer ->3906D0(restart=1)',
  restart_stage=0,initial_only_stage=7,burst_rearm_flag='CPU44 bit2',burst_descriptor=16,burst_destination='runtime220',
  reset_age_descriptor=2,conditional_reset_descriptor46_bank=4,rate_fraction_reset=False,existing_records_cleared=False,
  native_code_executed=False,MC=False,GL=False)
 Path(out).write_text(json.dumps(report,indent=2)+'\n',encoding='utf8');print('VERIFIED original_restart_consumer instructions='+str(len(rows)))
if __name__=='__main__':
 p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',required=True,type=Path);verify(p.parse_args().out)
