"""Check packaged runtime assets against the checked-in texture recipe and hashes."""
from pathlib import Path
from collections import Counter
from hashlib import sha256
import json,struct,zipfile,sys

ROOT=Path(__file__).resolve().parents[2]
P=ROOT/'src/optimized'
def read(p):return json.loads(p.read_text(encoding='utf-8'))
def verify(jar):
    outputs=read(P/'outputs.json')
    assets=read(P/'assets.json')
    recipe=read(Path(__file__).with_name('recipe.json'))
    assert set(assets)==set(recipe)
    exclusions=set((P/'replaced.txt').read_text().splitlines())
    counts=Counter()
    with zipfile.ZipFile(jar) as package:
        names=set(package.namelist())
        assert len(names)==len(package.infolist())
        assert not (exclusions-outputs.keys())&names
        assert not outputs.keys()-names
        for path,digest in outputs.items():
            data=package.read(path)
            assert sha256(data).hexdigest()==digest,path
            if path.endswith('.dye.json'):
                mat=json.loads(data)
                for kind in ('inputs','factory'):
                    for ref in mat[kind].values():
                        if isinstance(ref,str) and ref.endswith(('.png','.dds')):
                            assert 'assets/'+ref.replace(':','/') in names,(path,ref)
                for tile in mat.get('decal_inputs',[]):
                    assert 'assets/'+tile['resource'].replace(':','/') in names
            if path.endswith('inspection_ornaments.json'):
                idx=json.loads(data)
        # Chart scissors and native Cb12 are pixel-space inputs. Inspect
        # the actual runtime lens even if the compiler omitted its override.
        for path in outputs:
            if not path.endswith('.dye.json'):continue
            base=Path(path).name.removesuffix('.dye.json')
            lens=f'assets/destiny2_gunpack/native/{base}_lens.json'
            if lens not in names:continue
            data=package.read(lens)
            if b'"atlas_rect"' not in data:continue
            d=json.loads(package.read(path))
            charts={(c['material'],tuple(c['rect'])) for group in ('charts','factory_surfaces','thermal_surfaces') for c in d.get(group,[])}
            for layer in json.loads(data)['layers']:
                if 'atlas_rect' not in layer:continue
                x,y,w,h=layer['atlas_rect']
                assert 0<=x<x+w<=d['width'] and 0<=y<y+h<=d['height'],(lens,x,y,w,h)
                assert not charts or (layer['material'],(x,y,w,h)) in charts,(lens,layer['material'])
        for original,v in assets.items():
            assert recipe[original]==v['policy'] and outputs[v['path']]==v['sha']
            assert sha256((ROOT/'src/main/resources'/original).read_bytes()).hexdigest()==v['source'],original
            assert package.getinfo(v['path']).file_size==v['bytes']
            counts[v['policy']['key']]+=1
            if 'dxgi' not in v:continue
            with package.open(v['path']) as stream:hdr=stream.read(148)
            h,w=struct.unpack_from('<II',hdr,12)
            levels=struct.unpack_from('<I',hdr,28)[0]
            assert levels==v.get('levels',1) and v['dxgi']==struct.unpack_from('<I',hdr,128)[0]
            assert v['bytes']==148+sum(((max(1,w>>l)+3)//4)*((max(1,h>>l)+3)//4)*(8 if v['dxgi'] in (72,80) else 16) for l in range(levels))
            if 'tail' in v:
                assert struct.unpack_from('>2I',package.read(v['tail']))==(w,h)
        packed={v['path']:v for v in assets.values()}
        for item in idx['items'].values():
            for piece in item['pieces']:
                for plate in piece['plates'].values():
                    levels=set()
                    for img in plate['images']:
                        v=packed.get('assets/destiny2mod/inspection_ornaments/'+img['path'].lower())
                        if not v:continue
                        levels.add(v['levels'])
                        if len(plate['images'])>1 or img['size']!=[plate['width'],plate['height']]:
                            assert all(x%(4<<(v['levels']-1))==0 for x in img['origin']+img['size']),img
                    assert len(levels)<=1
    print('PASS',len(outputs),'hashes',dict(counts))
if __name__=='__main__':verify(Path(sys.argv[1]))
