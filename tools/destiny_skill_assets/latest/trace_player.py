"""Trace schema-defined player component pointers, NOT ability-to-animation bindings."""
import argparse
import hashlib
import json
from pathlib import Path
import sqlite3
import struct


def u32(b,o):
    return struct.unpack_from('<I',b,o)[0]


def pointer(b,o):
    target=o+struct.unpack_from('<q',b,o)[0]
    if not 0<=target<=len(b):
        raise ValueError(f'Pointer out of bounds @{o:X} -> {target:X}')
    return target


def array(b,o,stride):
    n=u32(b,o)
    if n==0:
        return []
    start=pointer(b,o+8)+16
    if n>100000 or start+n*stride>len(b):
        raise ValueError('Array out of bounds')
    return list(range(start,start+n*stride,stride))


def resource(b,o):
    if struct.unpack_from('<q',b,o)[0]==0:
        return None
    target=pointer(b,o)
    if target<4:
        raise ValueError('Resource class outside file')
    return u32(b,target-4),target


def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--out',type=Path,required=True)
    p.add_argument('--entity',default='80C304B0')
    a=p.parse_args();raw=a.out/'raw';db=sqlite3.connect(a.out/'package_index.sqlite3')
    entity=(raw/(a.entity+'.bin')).read_bytes()
    rows=db.execute('SELECT class FROM entries WHERE hash=?',(int(a.entity,16),)).fetchall()
    if rows!=[(0x80809AD8,)]:
        raise ValueError('Seed is not an unambiguous SPattern entity')
    links=[];missing=set();skeletons=[];components=[]
    for off in array(entity,8,12):
        tag=f'{u32(entity,off):08X}'
        links.append(dict(source=a.entity,offset=off,target=tag,kind='SPattern.components',confirmed_structure=True))
        f=raw/(tag+'.bin')
        if not f.exists():
            missing.add(tag);continue
        b=f.read_bytes()
        info=dict(hash=tag,sha256=hashlib.sha256(b).hexdigest(),bytes=len(b),resources=[])
        for slot in (8,16,24):
            r=resource(b,slot)
            if r:
                cls,target=r
                info['resources'].append(dict(pointer_offset=slot,class_id=f'{cls:08X}',data_offset=target))
        components.append(info)
        marker=resource(b,16);payload=resource(b,24)
        if not marker or marker[0]!=0x808081DD:
            continue
        if not payload or payload[0]!=0x808081DE:
            raise ValueError('Skeleton marker has unexpected payload')
        origin=payload[1]
        nodes=array(b,origin+0x90,16);transforms=array(b,origin+0xA0,32)
        inverses=array(b,origin+0xB0,32)
        if not nodes or len(nodes)!=len(transforms) or len(nodes)!=len(inverses):
            raise ValueError('Skeleton array count mismatch')
        bones=[]
        for i,(node,transform,inverse) in enumerate(zip(nodes,transforms,inverses)):
            h,parent,child,sibling=struct.unpack_from('<Iiii',b,node)
            if not -1<=parent<len(nodes) or parent==i:
                raise ValueError('Skeleton parent invalid')
            q=struct.unpack_from('<4f',b,transform);t=struct.unpack_from('<4f',b,transform+16)
            iq=struct.unpack_from('<4f',b,inverse);it=struct.unpack_from('<4f',b,inverse+16)
            bones.append(dict(index=i,name_hash=f'{h:08X}',parent=parent,child=child,sibling=sibling,
                              object_rotation_xyzw=q,object_translation_scale=t,
                              inverse_object_rotation_xyzw=iq,inverse_object_translation_scale=it))
        skeletons.append(dict(component=tag,source_sha256=info['sha256'],payload_offset=origin,bones=bones,
                              binding='entity_structure_confirmed_skill_binding_unverified'))
    def save(name,x):
        (a.out/name).write_text(json.dumps(x,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    save('player_structure.json',dict(entity=a.entity,links=links,components=components,skeletons=skeletons,
                                    missing=sorted(missing),skill_animation_binding_verified=False))
    (a.out/'plan_player_components.txt').write_text('\n'.join(sorted(missing))+'\n',encoding='utf-8')
    print('components',len(links),'loaded',len(components),'missing',len(missing),'skeletons',len(skeletons))
    for s in skeletons:
        print('skeleton',s['component'],'bones',len(s['bones']))


if __name__=='__main__':
    main()
