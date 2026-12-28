"""Validate the supplied page archive and publish only the consumed resource links."""
import argparse
import hashlib
import json
import struct
from pathlib import Path


def bind(folder, assets):
    def read(path):
        return json.loads(path.read_text(encoding='utf-8-sig'))

    manifest=read(folder/'manifest.json')
    raw={r['tag']:r for r in manifest['raw_resources']}
    png={r['tag']:r for r in manifest['textures']}
    def checked(path,digest):
        data=path.read_bytes()
        if hashlib.sha256(data).hexdigest()!=digest:
            raise ValueError(f'Asset digest mismatch: {path}')
        return data
    def record(tag):
        return checked(folder/'raw'/f'{tag}.bin',raw[tag]['sha256'])
    def ref(tag,offset):
        return f'{struct.unpack_from("<I",record(tag),offset)[0]:08X}'

    layout=read(folder/'widgets/layouts/80C0E3C1.json')
    assert layout['source_sha256']==raw['80C0E3C1']['sha256']
    record('80C0E3C1')
    def bitmap(node,port):
        return next(a['value']['tag'] for a in layout['assignments']
                    if a['node']==node and a['port']==port and not a['path'])
    def linked(n,port):
        return next(c['source']['node'] for c in layout['connections']
                    if c['target']['node']==n and c['target']['port']==port)

    widgets=read(assets/'sanctuary/native_widgets.json')
    bg=widgets['rank_background']
    assert linked(5795,2)==5799 and linked(5731,518)==5728
    assert bitmap(5729,1536)==bitmap(5731,1536)==bg['dots']
    assert bitmap(5730,520)==bg['mask']
    sources={}
    def add(bitmap_id,key=None):
        tag=ref(bitmap_id,144)
        row=png[tag]
        assert row['file']==f'textures/{tag}.png'
        image=checked(folder/row['file'],row['png_sha256'])
        assert struct.unpack_from('>II',image,16)==(row['width'],row['height'])
        key=key or 'native/'+tag.lower()
        sources[key]=dict(bitmap=bitmap_id,texture=tag,sha256=row['png_sha256'],bytes=len(image))
        return tag

    dots=add(bg['dots'])
    assert dots==bg['texture']
    mask=add(bg['mask'])
    empty=add(bitmap(5795,1536))
    assert mask=='80A9F634' and empty=='80C0E3BB'
    for vendor,header in widgets['headers'].items():
        reward=header.get('reward_source')
        if not reward or reward['header_category_kind']!=7:continue
        key=header['reward_sprite']
        if (assets/'textures/gui/sprites/sanctuary'/(key+'.png')).exists():continue
        assert ref(reward['image'],20)==reward['bitmap']
        actual=add(reward['bitmap'],key)
        assert actual==reward['texture']
    out=assets/'sanctuary/page_sources.json'
    out.write_text(json.dumps(dict(version=manifest['game_version'],sprites=sources),indent=2)+'\n',encoding='utf-8')
    print(out,len(sources))


if __name__=='__main__':
    parser=argparse.ArgumentParser()
    parser.add_argument('folder',type=Path)
    bind(parser.parse_args().folder,Path(__file__).resolve().parents[2]/'src/main/resources/assets/destiny2mod')
