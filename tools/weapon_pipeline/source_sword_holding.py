"""Resolve latest standing, turn candidates and nested locomotion samples.

The 48-byte rows at group+32 are not directional walking inputs. Actual cyclic
locomotion references are 56-byte rows nested under group+48's 72-byte sets.
Direction and speed require the clip trajectory; zero-filled loader fields
are never interpreted as a direction or a weight.
"""
import struct
from pathlib import Path
from inspect_clips import array, inspect
from decode_action_selectors import select
from source_motion import read, sha


def raw_path(player, tag):
    for folder in ('raw', 'locomotion/raw', 'additional/raw', 'more/raw'):
        path=Path(player)/folder/(tag+'.bin')
        if path.exists(): return path
    raise FileNotFoundError(tag)


def resolve(player, subtype, guardian='D9E0E1E1', sex='B976E27E'):
    player=Path(player)
    component=raw_path(player,'80C2FFB0').read_bytes()
    selector=raw_path(player,'80C2FF9E').read_bytes()
    bank=raw_path(player,'80C2FF9D').read_bytes()
    for tag in ('80C2FF9E','80C2FF9D'):
        if struct.pack('<I',int(tag,16)) not in component:
            raise ValueError('Movement component does not own '+tag)
    nodes=[]
    for q in array(selector,24,36):
        v=struct.unpack_from('<7I3hH',selector,q)
        nodes.append(dict(offset=q,packed_fields=list(v[:6]),name_hash=f'{v[6]:08X}',
                          names=[],greater=v[7],less=v[8],result=v[9],flags=v[10]))
    groups=array(bank,24,96)
    tree=dict(type=2,conditions=nodes,
        links=[list(struct.unpack_from('<hh',selector,q)) for q in array(selector,40,4)],
        choices=[[i] for i in range(len(groups))])
    context={0:'811C9DC5',1:'4866DB53',3:subtype,10:'A4C2F6BD',11:'96B84350',20:guardian,21:sex}
    registry={int(k):v for k,v in read(player/'registry.json').items()}
    selection=select(tree,context,registry)
    if selection.get('choices') is None or len(selection['choices'])!=1:
        raise ValueError('Unresolved original standing choice: '+str(selection))
    index=selection['choices'][0];group=groups[index]
    if struct.unpack_from('<I',bank,group+80)[0]!=index:
        raise ValueError('Movement bank group identity differs from selected leaf')
    links={}
    for filename in ('resolved64.json','hash64_links.json'):
        for path in player.rglob(filename):
            for r in read(path):
                if r['hash64'] in links and links[r['hash64']]!=r['target']:
                    raise ValueError('Conflicting original hash64 resolution')
                links[r['hash64']]=r['target']
    def entry(offset, hash_offset=16):
        key=f'{struct.unpack_from("<Q",bank,offset+hash_offset)[0]:016X}'
        tag=links[key];raw=raw_path(player,tag).read_bytes();header=inspect(raw,tag)
        return dict(offset=offset,bank_id=struct.unpack_from('<I',bank,offset)[0],hash64=key,
            clip=tag,sha256=sha(raw),
            frames=header['frames'],composition_mode_raw=header['composition_mode_raw'],loop_raw=header['loop_raw'])
    bases=[entry(q) for q in array(bank,group,32)]
    for base in bases: base['weight']=struct.unpack_from('<f',bank,base['offset']+24)[0]
    if len(bases)!=1 or bases[0]['weight']!=1 or bases[0]['composition_mode_raw']!=0 or bases[0]['loop_raw']!=1:
        raise ValueError('Standing base requires an unresolved native blend')
    motion_sets=[]
    for q in array(bank,group+48,72):
        samples=[]
        for row in array(bank,q+40,56):
            sample=entry(row,24)
            sample.update(source_index=struct.unpack_from('<I',bank,row+4)[0],
                          timing_fields_raw=list(struct.unpack_from('<2f',bank,row+8)))
            samples.append(sample)
        motion_sets.append(dict(offset=q,flags_raw=list(struct.unpack_from('<2I',bank,q+32)),
            loader_direction_fields_raw=list(struct.unpack_from('<3f',bank,q+56)),samples=samples))
    return dict(component='80C2FFB0',component_sha256=sha(component),
        selector='80C2FF9E',selector_sha256=sha(selector),bank='80C2FF9D',bank_sha256=sha(bank),
        context=context,selection=selection,bank_group=index,standing=bases[0],
        turns=[entry(q) for q in array(bank,group+32,48)],motion_sets=motion_sets,
        scope='Original absolute standing and nested motion sets; trajectory-derived MC scheduling and external IK are separate')
