"""Read-only current-image call/property index for native spin rate modifiers."""
import argparse,json,struct
from pathlib import Path
import numpy as np
from capstone import x86 as cx
from divinity_current_native_index import CurrentNativeIndex,BASE

def calls(index,target):
    image=index.image;out=[];positions=np.frombuffer(image[0x1000:0x215c000],dtype=np.uint8)
    for p in np.flatnonzero(positions==0xe8):
        p=int(p)+0x1000
        if p+5>len(image) or p+5+struct.unpack_from('<i',image,p+1)[0]!=target:continue
        entry=index.entry(p)
        if entry is None:continue
        for ins in index.md.disasm(image[entry[0]:entry[1]],BASE+entry[0]):
            if ins.address>BASE+p:break
            if ins.address==BASE+p and ins.mnemonic=='call':
                out.append(dict(rva=f'{p:08X}',owner=f'{index.owners[entry[0]]:08X}',instruction=ins.mnemonic+' '+ins.op_str))
    return out

def run(out):
    out=Path(out);out.mkdir(parents=True,exist_ok=True);index=CurrentNativeIndex();result=dict(image_sha256=index.sha256,calls={})
    for target in (0x2e68d0,0x2e6700,0x1847ba0,0x6eff30,0x2e5eb0):
        result['calls'][f'{target:08X}']=calls(index,target)
        if index.entry(target):index.dump(target,out/f'current-{target:08X}.asm')
        else:(out/f'current-{target:08X}.asm').write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}' for i in index.md.disasm(index.image[target:target+128],BASE+target)))
    (out/'call-index.json').write_text(json.dumps(result,indent=2))
    return {key:len(value) for key,value in result['calls'].items()}

if __name__=='__main__':
    parser=argparse.ArgumentParser();parser.add_argument('--out',required=True);args=parser.parse_args();print(run(args.out))
