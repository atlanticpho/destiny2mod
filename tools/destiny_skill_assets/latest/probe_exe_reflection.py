"""Record a bounded, read-only on-disk reflection probe of the locked EXE.

This neither executes the game nor unpacks it. Missing signatures under this
probe do not prove that reflection data is absent from runtime memory.
"""
import argparse
import hashlib
import json
from pathlib import Path
import struct


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    lock=json.loads((a.out/'source_lock.json').read_text('utf-8'));path=Path(lock['game_path'])/'destiny2.exe';b=path.read_bytes();digest=hashlib.sha256(b).hexdigest()
    if digest!=lock['exe_sha256']:raise ValueError('EXE differs from frozen source')
    if b[:2]!=b'MZ':raise ValueError('Not a PE executable')
    pe=struct.unpack_from('<I',b,60)[0]
    if pe+24>len(b) or b[pe:pe+4]!=b'PE\0\0':raise ValueError('Invalid PE header')
    count=struct.unpack_from('<H',b,pe+6)[0];optional_size=struct.unpack_from('<H',b,pe+20)[0];head=pe+24+optional_size
    if count>128 or head+40*count>len(b):raise ValueError('PE section table out of bounds')
    sections=[]
    for i in range(count):
        o=head+40*i;name=b[o:o+8].rstrip(b'\0').decode('ascii',errors='replace');vs,va,rs,ra=struct.unpack_from('<4I',b,o+8)
        if ra+rs>len(b):raise ValueError('PE section data out of bounds')
        sections.append(dict(name=name,virtual_address=va,virtual_bytes=vs,file_offset=ra,file_bytes=rs))
    probes=[]
    for name,pattern in [('reflection_codec_chain',struct.pack('<II',0x80800050,0x8080010A)),
        ('reflection_property_chain',struct.pack('<II',0x80800050,0x8080012F)),('property_block',struct.pack('<I',0x8080012F)),
        ('requested_static_type_80802F9A',struct.pack('<I',0x80802F9A)),('sandbox_ability_enums',b'sandbox_ability_enums'),('ability_manager',b'ability_manager')]:
        first=b.find(pattern);probes.append(dict(name=name,pattern_hex=pattern.hex(),matches=b.count(pattern),first_file_offset=None if first<0 else first))
    result=dict(path=str(path),exe_version=lock['exe_version'],exe_sha256=digest,bytes=len(b),sections=sections,probes=probes,
        game_executed=False,live_memory_read=False,EXE_unpacked=False,static_schema_recovered=False,
        note='These fixed schema signatures and names were not recovered by this on-disk probe. No runtime absence, executable behavior, static field layout or event timing is inferred.')
    (a.out/'exe_reflection_probe.json').write_text(json.dumps(result,indent=2)+'\n',encoding='utf-8')
    print('locked EXE PE sections',len(sections),'on-disk probe matches',sum(r['matches'] for r in probes),'static schemas recovered false')


if __name__=='__main__':main()
