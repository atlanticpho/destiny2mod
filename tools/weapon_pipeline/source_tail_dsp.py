"""Current native FutzBox parameter/coefficient conversion and PCM oracle.

Only the actually enabled first two stages and static unity/wet configuration
are admitted. Original x64 DSP instructions run unchanged in the oracle. The
conversion invokes the five verified Windows CRT math imports on this host;
only allocation/memory and the compiler security cookie are host boundaries.
No generic filter or waveshaper is substituted for the source algorithm.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import ctypes
import hashlib
import json
import struct
from pathlib import Path
import xml.etree.ElementTree as ET

from bind_mountaintop_audio import field
from source_motion import read,write

PLUGIN = 0x006E1003
ENABLED = (0x21,0x45,0x59,0x75,0x99,0x8D,0xA9)


def digest(data):return hashlib.sha256(data).hexdigest()


class CurrentFutzBoxOracle:
    """Original instance, resettable per voice; no engine/UI execution."""
    def __init__(self,raw,sample_rate,index=None,channels=1):
        import unicorn as uc
        from unicorn import x86_const as x
        from divinity_current_native_index import CurrentNativeIndex,BASE
        if len(raw)!=159 or sample_rate not in (22050,32000,44100,48000,96000)or channels not in (1,2):
            raise ValueError('Unverified current source parameter size or sample rate')
        self.x=x;self.base=BASE;self.index=index or CurrentNativeIndex()
        self.u=u=uc.Uc(uc.UC_ARCH_X86,uc.UC_MODE_64)
        u.mem_map(BASE,(len(self.index.image)+4095)&~4095);u.mem_write(BASE,self.index.image)
        self.heap=0x10000000;self.stack=0x20000000;self.stop=0x30000000;self.cursor=0x40000000
        for p,n in [(self.heap,0x100000),(self.stack,0x100000),(self.stop,0x1000),(self.cursor,0x1000000)]:u.mem_map(p,n)
        self.boundary_calls={}
        crt=ctypes.CDLL('ucrtbase.dll');self.math={}
        for rva,name,kind,arity in [(0x1aaff22,'pow','d',2),(0x1aaff28,'powf','f',2),
                                    (0x1aaff2e,'tan','d',1),(0x1ab0018,'log10','d',1),(0x1ab0042,'sin','d',1)]:
            self._verify_import(rva,name)
            fn=getattr(crt,name);t=ctypes.c_double if kind=='d' else ctypes.c_float
            fn.argtypes=[t]*arity;fn.restype=t;self.math[rva]=(fn,kind,arity)
        for p in [self.stop+0x100,self.stop+0x110,*[BASE+a for a in
                  [0x1aae150,0x1aafe3e,0x1aafe5c,*self.math]]]:
            u.hook_add(uc.UC_HOOK_CODE,self._boundary,begin=p,end=p)
        h=self.heap
        u.mem_write(h,struct.pack('<Q',h+0x100));u.mem_write(h+0x100,struct.pack('<QQQ',0,self.stop+0x100,self.stop+0x110))
        u.mem_write(h+0x1000,raw);params=h+0x2000
        if self.call(0x1f03640,params,h+0x1000,len(raw))!=1:raise ValueError('Original parameter decoder rejected data')
        decoded=bytes(u.mem_read(params,0xc0))
        if [bool(decoded[off])for off in ENABLED]!=[True,True,False,False,False,False,False]:
            raise ValueError('Source enables an unported DSP stage')
        if struct.unpack_from('<fff',decoded,0xac)!=(1.,1.,100.):
            raise ValueError('Source gain/wet configuration is not verified')
        self.decoded=decoded;self.object=self.call(0x1f01e00,h)
        u.mem_write(h+0x3000,struct.pack('<IB',sample_rate,channels)+bytes(27))
        if self.call(0x1f02650,self.object,h,0,params,[h+0x3000])!=1:raise ValueError('Original effect init failed')
        self.stage1=struct.unpack('<Q',u.mem_read(self.object+0x128,8))[0]
        self.stage2=struct.unpack('<Q',u.mem_read(self.object+0x140,8))[0]
        self.initial1=bytes(u.mem_read(self.stage1,0xc0*channels));self.initial2=bytes(u.mem_read(self.stage2,0x8b8*channels))
        self.tail_frames=struct.unpack('<I',u.mem_read(self.object+0x38,4))[0]
        self.sample_rate=sample_rate;self.channels=channels

    def _verify_import(self,rva,name):
        b=self.index.image;pe=struct.unpack_from('<I',b,0x3c)[0]
        ins=next(self.index.md.disasm(b[rva:rva+6],self.base+rva))
        target=ins.address+ins.size+ins.operands[0].mem.disp-self.base
        off,size=struct.unpack_from('<II',b,pe+24+112+8)
        while True:
            orig,_,_,module,thunk=struct.unpack_from('<5I',b,off)
            if not orig and not module:break
            i=0
            while (value:=struct.unpack_from('<Q',b,orig+i*8)[0]):
                if thunk+i*8==target:
                    actual=b[value+2:b.find(b'\0',value+2)].decode('ascii')
                    if actual!=name:raise ValueError('Current CRT import identity changed')
                    return
                i+=1
            off+=20
        raise ValueError('Current math boundary is not an imported function')

    def _ret(self):
        u=self.u;x=self.x;sp=u.reg_read(x.UC_X86_REG_RSP)
        u.reg_write(x.UC_X86_REG_RIP,struct.unpack('<Q',u.mem_read(sp,8))[0]);u.reg_write(x.UC_X86_REG_RSP,sp+8)

    def _boundary(self,u,addr,size,data):
        x=self.x;rva=addr-self.base;self.boundary_calls[rva]=self.boundary_calls.get(rva,0)+1
        if addr==self.stop+0x100:
            n=u.reg_read(x.UC_X86_REG_RDX);p=self.cursor;self.cursor=(p+n+31)&~31
            if self.cursor>=0x41000000:raise ValueError('Original effect exceeded bounded oracle allocator')
            u.mem_write(p,bytes(n));u.reg_write(x.UC_X86_REG_RAX,p)
        elif addr==self.stop+0x110 or rva==0x1aae150:pass
        elif rva in (0x1aafe3e,0x1aafe5c):
            p=u.reg_read(x.UC_X86_REG_RCX);q=u.reg_read(x.UC_X86_REG_RDX);n=u.reg_read(x.UC_X86_REG_R8)
            u.mem_write(p,bytes(u.mem_read(q,n))if rva==0x1aafe3e else bytes([q&255])*n)
            u.reg_write(x.UC_X86_REG_RAX,p)
        elif rva in self.math:
            fn,kind,arity=self.math[rva];width=8 if kind=='d' else 4
            regs=(x.UC_X86_REG_XMM0,x.UC_X86_REG_XMM1)
            values=[struct.unpack('<'+kind,u.reg_read(regs[i]).to_bytes(16,'little')[:width])[0]for i in range(arity)]
            result=struct.pack('<'+kind,fn(*values))+bytes(16-width)
            u.reg_write(x.UC_X86_REG_XMM0,int.from_bytes(result,'little'))
        else:raise ValueError('Unexpected original effect boundary')
        self._ret()

    def call(self,rva,rcx=0,rdx=0,r8=0,r9=0,extras=()):
        u=self.u;x=self.x;sp=self.stack+0xf0008
        u.mem_write(sp,struct.pack('<Q',self.stop));u.mem_write(sp+0x28,b''.join(struct.pack('<Q',v)for v in extras))
        for reg,v in [(x.UC_X86_REG_RSP,sp),(x.UC_X86_REG_RCX,rcx),(x.UC_X86_REG_RDX,rdx),(x.UC_X86_REG_R8,r8),(x.UC_X86_REG_R9,r9)]:u.reg_write(reg,v)
        u.emu_start(self.base+rva,self.stop,count=100000000)
        if u.reg_read(x.UC_X86_REG_RIP)!=self.stop:raise ValueError('Original FutzBox did not return')
        return u.reg_read(x.UC_X86_REG_RAX)

    def reset(self):
        self.u.mem_write(self.stage1,self.initial1);self.u.mem_write(self.stage2,self.initial2)

    def bypass_reset(self):
        """Actual original IAkPlugin::Reset; this plugin preserves its history."""
        if self.call(0x1f02d10,self.object)!=1:raise ValueError('Original FutzBox Reset failed')

    def process(self,samples,whole_plugin=False):
        """Planar float32 bytes; state is retained between calls."""
        if len(samples)%(4*self.channels)or len(samples)>0x30000:raise ValueError('Invalid bounded source PCM')
        if self.channels!=1 and not whole_plugin:raise ValueError('Multichannel oracle requires original whole plugin')
        n=len(samples)//(4*self.channels);p=self.heap+0x4000;self.u.mem_write(p,samples)
        if whole_plugin:
            if n%4:raise ValueError('Original effect mixer requires aligned frames')
            b=self.heap+0x38000
            self.u.mem_write(b,struct.pack('<QIIHH',p,self.channels,0x2d,n,n));self.call(0x1f01f50,self.object,b)
        else:
            self.call(0x1f03a50,self.stage1,p,p,n);self.call(0x1f040d0,self.stage2,p,p,n)
        return bytes(self.u.mem_read(p,len(samples)))

    def coefficients(self):
        return dict(sample_rate=self.sample_rate,tail_frames=self.tail_frames,
                    filter_state_bits=list(struct.unpack('<48I',self.initial1[:0xc0])),
                    shaper_state_bits=list(struct.unpack('<558I',self.initial2[:0x8b8])))


def source_binding(root,allow_empty=False):
    root=_project_path(Path(root));folder=_project_path(root/'source/audio_sequences')
    xml=(folder/'runtime_banks.xml').read_text(encoding='utf-8-sig')
    banks=ET.fromstring('<banks>'+xml+'</banks>')
    report=read(_project_path(root/'converted/source_weapon_audio_report.json'));bindings=[];effects=[]
    for bank in banks.findall('root'):
        nodes={field(n,'ulID'):n for n in bank.findall('./object[@name="HircChunk"]/list/object')}
        for event in report['events']:
            if 'runtime_sustain_end_'not in event['event'] or event['bank']+'.bnk'!=bank.get('filename'):continue
            path=[];ident=event['root'];seen=set();effect=None
            while ident:
                if ident in seen or ident not in nodes:raise ValueError('Incomplete original tail ancestry')
                seen.add(ident);node=nodes[ident];path.append(ident)
                fx=node.find('.//object[@name="NodeInitialFxParams"]')
                if fx is not None:
                    count=field(fx,'uNumFx');override=field(fx,'bIsOverrideParentFX')
                    if count:
                        slots=fx.findall('.//object[@name="FXChunk"]')
                        if len(slots)!=count or count!=1 or not override:
                            raise ValueError('Unsupported source FX slot layout or inheritance')
                        if field(fx,'bBypassAll'):
                            raise ValueError('Source tail has an unverified global FX bypass override')
                        for slot in slots:
                            if field(slot,'bRendered'):
                                raise ValueError('Source FX is already rendered into the media')
                            if field(slot,'bBypass'):
                                raise ValueError('Source tail has an unverified static FX bypass override')
                            share=field(slot,'fxID');definition=nodes[share]
                            plugin=field(definition,'fxID')
                            if plugin!=PLUGIN:raise ValueError('Tail contains an unported effect')
                            effect=dict(bank=event['bank'],owner=ident,slot=field(slot,'uFXIndex'),share_set=share,plugin=f'{plugin:08X}')
                            effects.append((effect,definition,node,bank))
                        break
                    if override:break
                parent=node.find('.//field[@name="DirectParentID"]')
                ident=int(parent.get('value'))if parent is not None else 0
            if effect:bindings.append(dict(event='destiny2_gunpack:'+event['event'],ancestry=path,**effect))
    if (not effects or not bindings)and not allow_empty:raise ValueError('No actually bound native tail DSP')
    return bindings,effects


def compile_profile(root,sample_rates=(44100,48000),gun_id=None):
    root=_project_path(Path(root));bindings,effects=source_binding(root);parameters=[];source=[];curves=[]
    for effect,definition,node,bank in effects:
        size=field(definition,'uSize')
        block=definition.find('.//field[@name="pParamBlock"]')
        if block is None:raise ValueError('Missing typed original FX parameter block')
        at=int(block.get('offset'));data=(_project_path(root/'source/audio_sequences'/bank.get('filename'))).read_bytes();raw=data[at:at+size]
        if len(raw)!=size:raise ValueError('Original FX parameter block exceeds bank')
        parameters.append(raw);source.append(dict(**effect,bank_sha256=digest(data),parameter_offset=at,parameter_size=size,parameter_sha256=digest(raw)))
        for curve in node.findall('.//object[@name="InitialRTPC"]/list/object[@name="RTPC"]'):
            if field(curve,'ParamID')==(effect['slot']<<8)|0x30:
                from source_audio_rtpc import decode
                decoded=decode(curve,int(bank.get('version')))
                decoded.update(property_name='bypass_fx_slot',slot=effect['slot'],
                               source_consumer_rva='01D85270',source_slot_update_rva='01DEED40',source_active_slot_find_rva='01DEC9F0',
                               source_effect_gate_rva='01E39370',source_bypass_count_offset='DA',source_bypass_edge_flag_offset='DC',
                               source_static_consumer_rva='01DFE1F0',source_slot_bank_loader_rva='01DFD6C0',source_slot_find_rva='01DFD020',
                               source_sparse_slot_dynamic_consumer_verified=True,source_reset_edge_verified=True,
                               source_conversion='RTPC float -> cvttss2si -> sparse slot bypass count -> actual effect process/bypass')
                curves.append(decoded)
    if len(set(parameters))!=1 or len({json.dumps(c,sort_keys=True)for c in curves})!=1:
        raise ValueError('Source tail effects/curves disagree')
    from source_audio_distance_inputs import binding
    distance=binding()
    if curves[0]['parameter']!=distance['parameter']:
        raise ValueError('Tail bypass has no verified current distance producer')
    if gun_id is None:
        profiles=list((_project_path(root/'converted/first_person/native')).glob('*_audio_runtime.json'))
        if len(profiles)!=1:raise ValueError('Expected one current weapon audio profile')
        gun_id=read(profiles[0])['gun_id']
    from divinity_current_native_index import CurrentNativeIndex
    idx=CurrentNativeIndex();formats=[CurrentFutzBoxOracle(parameters[0],rate,idx).coefficients()for rate in sample_rates]
    return dict(schema=1,gun_id=gun_id,plugin=f'{PLUGIN:08X}',source=source,bindings=bindings,bypass=curves[0],distance_input=distance,formats=formats,
                native_image_sha256=idx.sha256,original_parameter_decoder='01F03640',original_initializer='01F02650',
                original_processors=['01F03A50','01F040F0'],original_reset=['01F02D10','01F04510'],dsp_algorithm_recovered=True,
                native_audio_engine_executed=False,host_pcm='signed PCM16 to source float32; clip to PCM16 after original processing')


def build(root,slug,out):
    """Optional current-source sidecar; unsupported actual effects fail clearly."""
    root=_project_path(Path(root));out=_project_path(Path(out));audio_path=out/'native'/f'{slug}_audio_runtime.json'
    if not audio_path.is_file():return None
    audio=read(audio_path)
    if not audio.get('sustained'):return None
    bindings,_=source_binding(root,allow_empty=True)
    if not bindings:return None
    profile=compile_profile(root,gun_id=audio['gun_id'])
    target=out/'native'/f'{slug}_tail_dsp.json';write(target,profile)
    return dict(path=str(target),bindings=len(profile['bindings']),plugin=profile['plugin'],sha256=digest(target.read_bytes()))


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('root',type=Path);parser.add_argument('--out',type=Path,required=True)
    args=parser.parse_args();profile=compile_profile(args.root);write(args.out,profile)
    print('SOURCE_TAIL_DSP_COMPILED',len(profile['bindings']),'actual tail event bindings',len(profile['formats']),'sample rates')
