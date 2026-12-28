from pathlib import Path
import json,hashlib,struct,sys
import argparse
parser=argparse.ArgumentParser(description="Replay the details selector with the local reader and UI records")
parser.add_argument("source",type=Path)
parser.add_argument("output",type=Path)
args=parser.parse_args()
W=args.source
C=Path(__file__).resolve().parents[3]/"src/main/resources/assets/destiny2mod/native_skills/character_scene"
sys.path.insert(0,str(W))
from prism_native_probe import n,BASE
from unicorn import Uc,UC_ARCH_X86,UC_MODE_64
from unicorn.x86_const import *
def read(p):return json.loads(p.read_text('utf-8-sig'))
def q(b,o):return struct.unpack_from('<q',b,o)[0]
def ref(b,o):return o+q(b,o)
def tag(b,o):return f'{struct.unpack_from("<I",b,o)[0]:08X}'
route=read(W/'character-child-screen-routes.json')
b=Path(route['source']).read_bytes()
assert hashlib.sha256(b).hexdigest()==route['source_sha256'].lower()
# Read the root property 513 and the first keyed child 515.0.1 separately.
def prop(i):
 p=624+24*i
 h=ref(b,p)
 fields=struct.unpack_from('<'+'H'*int.from_bytes(b[h:h+4],'little'),b,ref(b,h+8)+16) if q(b,h) else ()
 return (*fields,int.from_bytes(b[p+8:p+12],'little')),tag(b,ref(b,p+16))
assert [prop(i) for i in (1,2,4,5,6)]==[
 ((513,0),'80C0E48A'),((513,2),'80C0E4AE'),((515,0),'66E18DD8'),
 ((515,0,0),'80C0E48A'),((515,0,2),'80C0E4AE')]
cfg=(W/'subclass-scene-80DFC183.bin').read_bytes()
assert tag((W/'character-investment-root-80DFC200.bin').read_bytes(),0x5b8)=='80DFC183'
u=Uc(UC_ARCH_X86,UC_MODE_64)
u.mem_map(BASE+0x967000,0x2000);u.mem_write(BASE+0x967000,n.image[0x967000:0x969000])
D=0x40000000;u.mem_map(D,0x20000)
I=D+0x4000;S=D+0x9000;T=D+0xe000;F=D+0x12000;P=D+0x16000;B=P+0x90
def ptr(addr,x):u.mem_write(addr,struct.pack('<Q',x))
u.mem_write(F,cfg)
ptr(B-0x40,F+8);ptr(B-0x80,S);ptr(P+0x78,I);ptr(T+0x678,16)
for k,x in route['routes'].items():u.mem_write(T+0x178+80*int(k)+8,bytes.fromhex(x['key'])[::-1])
out={}
for name,row in read(C/'item_tooltips.json')['items'].items():
 if not name.startswith('armor/'):continue
 f=W/('subclass-scene-'+row['source_item']+'.bin')
 d=f.read_bytes();s=(W/('character-item-content-'+row['source_strings']+'.bin')).read_bytes()
 assert hashlib.sha256(s).hexdigest()==row['source_strings_sha256'].lower()
 assert struct.unpack_from('<I',d,136)[0]==row['inventory_hash']
 u.mem_write(I,d);u.mem_write(S,s)
 for reg,v in [(UC_X86_REG_RBP,B),(UC_X86_REG_RSP,P),(UC_X86_REG_R15,0),(UC_X86_REG_RBX,0),(UC_X86_REG_RSI,T),(UC_X86_REG_RCX,S),(UC_X86_REG_RDI,0xffffffff)]:
  u.reg_write(reg,v)
 u.emu_start(BASE+0x967B58,BASE+0x967B6E,count=32)
 u.emu_start(BASE+0x967B7F,BASE+0x96802A,count=1500)
 assert u.reg_read(UC_X86_REG_RIP)==BASE+0x96802A
 result=u.reg_read(UC_X86_REG_R14)-T
 out[name]=dict(item=row['source_item'],ui=row['source_strings'],hash=row['inventory_hash'],sha256=hashlib.sha256(d).hexdigest(),selector=tag(s,ref(s,72)) if q(s,72) else None,selected=hex(result),bucket=d[152])
from collections import Counter
print(Counter(x['selected'] for x in out.values()))
assert set(x['selected'] for x in out.values())=={'0x148','0x188'}
args.output.write_text(json.dumps(dict(reader=route['native_reader'],table_sha256=route['source_sha256'],
    route=route['routes']['0'],default_path=[513],named_path=[515,0],branches=out),indent=2))
