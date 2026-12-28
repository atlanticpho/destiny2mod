"""Offline resource-contract checks. Run from the repository root after build_cabal.py."""
import gzip
import json
import re
import struct
from hashlib import sha256
from pathlib import Path

import numpy as np
from PIL import Image

assets = Path(__file__).resolve().parents[2] / "src/main/resources/assets/destiny2mod"
folder = assets / "enemy/cabal"
textures = assets / "textures/entity/cabal"
catalog = json.loads((folder / "catalog.json").read_bytes())
languages = [json.loads((assets / f"lang/{key}.json").read_bytes()) for key in ("zh_cn", "en_us")]
tracks, meshes, materials = {}, {}, set()
record = np.dtype([("v", ">f4", 8), ("j", "u1", 4), ("w", ">f4", 4)])


def palette(key):
    if key not in tracks:
        raw = gzip.decompress((folder / (key + ".pose.gz")).read_bytes())
        assert key == "pose_" + sha256(raw).hexdigest()[:20], key
        frames, count = struct.unpack_from(">ii", raw)
        assert 0 < frames <= 2000 and 0 < count <= 512 and frames * count <= 262144
        matrix = np.frombuffer(raw, ">f4", offset=8).reshape(frames, count, 3, 4)
        assert np.isfinite(matrix).all()
        tracks[key] = matrix
    return tracks[key]


def check_part(name, material, count):
    assert re.fullmatch("[a-z0-9_]+", name), name
    if name not in meshes:
        raw = gzip.decompress((folder / (name + ".mesh.gz")).read_bytes())
        magic, slots, vertices = struct.unpack_from(">4sii", raw)
        assert magic == b"CAP1" and 0 < slots <= 76 and 4 <= vertices <= 65536 and vertices % 4 == 0
        pairs = np.frombuffer(raw, ">i4", slots * 2, 12).reshape(-1, 2)
        assert (pairs[:, 1] == -1).all() and pairs[:, 0].min() >= 0
        values = np.frombuffer(raw, record, offset=12 + slots * 8)
        assert len(values) == vertices and values["j"].max() < slots
        assert np.isfinite(values["v"]).all()
        assert np.allclose(values["w"].sum(1), 1, atol=1e-6) and values["w"].min() >= 0
        meshes[name] = (pairs[:, 0].max(), vertices, slots)
    assert meshes[name][0] < count
    if material not in materials:
        path = textures / (material + ".png")
        assert sha256(path.read_bytes()).hexdigest()[:20] == material
        with Image.open(path) as image:
            image.verify()
        materials.add(material)


assert len(catalog) == 48
for key, profile in catalog.items():
    assert key.startswith("cabal_") and "idle" in profile["tracks"] and "body" in profile["parts"]
    assert profile["tracks"].keys() == profile["source"].keys()
    counts = {palette(name).shape[1] for name in profile["tracks"].values()}
    assert len(counts) == 1
    for part, texture in profile["parts"].values():
        check_part(part, texture, next(iter(counts)))
    egg = key + "_spawn_egg"
    assert json.loads((assets / f"models/item/{egg}.json").read_bytes())["parent"] == "minecraft:item/template_spawn_egg"
    for lang in languages:
        assert lang["entity.destiny2mod." + key] and lang["item.destiny2mod." + egg]

assert {p.name for p in folder.glob("*.gz")} == (
    {key + ".pose.gz" for key in tracks} | {key + ".mesh.gz" for key in meshes}
)
assert {p.stem for p in textures.glob("*.png")} == materials
print(f"{len(catalog)} profiles, {len(tracks)} palettes, {len(materials)} textures, {len(meshes)} meshes")
print(f"{sum(t.nbytes for t in tracks.values())} palette bytes, {sum(m[1] for m in meshes.values())} unique mesh vertices")
print(f"maximum {max(m[2] for m in meshes.values())} joints per section")

# Pair every declared barrel with a single packet identity and actual effect
# coverage. Check all activated roles and weapon sections before launching.
java=assets.parents[2]/'java/com/atlanticpho/destiny2mod'
rounds=(java/'enemy/fallen/CaptainRound.java').read_text(encoding='utf8')
rows=json.loads((assets/'cabal/shots.json').read_bytes())
ids=set()
atlas=np.asarray(Image.open(assets/'textures/cabal/shots.png').convert('RGB'))
assert atlas.shape==(1024,1024,3)
assert {'type':'minecraft:single','resource':'destiny2mod:cabal/shots'} in json.loads((assets/'atlases/captain_shots.json').read_bytes())['sources']
for row in rows:
    weapon,projectile=row['weapon'],row['projectile']
    assert weapon not in ids
    ids.add(weapon)
    assert rounds.count('("'+weapon+'","'+projectile+'",')==1,weapon
    assert len(row['contacts'])==8 and row['impact']
    assert row['muzzle'] or projectile=='80E1C09F'
    assert row['model'] or row['head'] and row['trail']
    for layer in row['muzzle']+row['contacts']+row['impact']+[row['head'],row['trail']]:
        if not layer:continue
        for key,upper in (('gain',1),('widths',2)):
            if key in layer:
                seq=np.array(layer[key])
                assert seq.shape==(6,) and np.isfinite(seq).all() and seq.min()>=0 and 0<seq.max()<=upper
                if key=='widths':assert seq.min()>0
        index=layer['first']-512
        assert 0<=index<128 and len(layer['radii'])==1 and 0<layer['life']<=2000
        x=index%16*64;y=index//16*64
        assert atlas[y:y+64,x:x+64].max()>0
    if (model:=row['model']):
        xyz=np.array(model['xyz']).reshape(-1,3)
        assert np.isfinite(xyz).all() and np.max(np.abs(xyz[:,1:]))<20
        assert xyz[:,0].min()>=(-22.03 if model['source']=='80A6DE6E' else -20) and xyz[:,0].max()<20
        assert 0<=min(model['indices'])<=max(model['indices'])<len(xyz)
assert len(ids)==16
for i in range(8):
    y=512+i//4*256;x=i%4*256
    assert atlas[y:y+256,x:x+256].max()>0
for key,profile in catalog.items():
    if key=='cabal_drop_pod':
        assert profile['source']=={'idle':'80FD364A','delivery':'80C6A80F'}
        visible=palette(profile['tracks']['delivery'])[:,:,0,0]>.5
        assert visible.shape[0]==106 and visible[:46].all() and not visible[-1].any()
        assert not np.any(~visible[:-1]&visible[1:])
    if key in ('cabal_incendior_base','cabal_psion_base'):
        tags=('80A78392','80A78394',10,42) if 'incendior' in key else ('80E1CAA7','80E1CAAA',6,23)
        for i,stage in enumerate(('drop_pod','pod_land')):
            assert profile['source'][stage]==tags[i]
            assert len(palette(profile['tracks'][stage]))==tags[i+2]
    for name,expected in (('centurion',['80A780AC','80A780E1']),
                          ('colossus',['80E1C50C','80E1C582']),
                          ('bracus_zahn',['80A78151','80A7831D','80A780F9'])):
        if name in key:
            for slot,clip in enumerate(expected):
                role='fire'+(str(slot) if slot else '')
                assert profile['source'][role]==clip
                assert len(tracks[profile['tracks'][role]])>1
    if any(t in key for t in ('goliath','harvester','drop_pod','gladiator','war_beast')):continue
    track=tracks[profile['tracks']['fire']]
    assert len(track)>1 and np.ptp(track,axis=0).max()>.001
    if 'phalanx' in key:assert {'deploy','field','recover','stun_exit','down'}<=set(profile['tracks'])
    if 'colossus'in key or 'centurion'in key:assert 'alt1'in profile['parts']
    if 'zahn'in key:
        assert {'alt1','alt2'}<=set(profile['parts'])
        assert {'throw_grenade','melee','ultra_aoe','flinch'}<=set(profile['tracks'])
print('Validated',len(rows),'rounds and 8 energy field frames')

# Sprite, mark and shield regions share a single non-mipped sheet.
sheet = Image.open(assets/'textures/cabal/shots.png')
assert sheet.size == (1024,1024) and sheet.mode=='RGBA'
pod = json.loads((assets/'cabal/drop_effects.json').read_bytes())
marks = json.loads((assets/'cabal/drop_marks.json').read_bytes())
occupied=set()
for emitter in pod:
    layer=emitter['layer']
    cells=range(layer['first']-512,layer['first']-512+len(layer['radii']))
    assert all(75<=i<128 for i in cells)
    assert len(layer['gain'])==6 and all(0<=v<=1 for v in layer['gain'])
    occupied.update(cells)
assert len(pod)==98 and len(occupied)==39
for mark in marks:
    i=mark['cell']
    block={i,i+1,i+16,i+17}
    assert i%16<=14 and max(block)<128 and not occupied.intersection(block)
    occupied.update(block)
    x,y=64*(i%16),64*(i//16)
    lo,hi=sheet.crop((x,y,x+128,y+128)).getchannel('A').getextrema()
    assert lo==0 and hi>0 and 0<mark['fade']<=mark['life']
assert len(marks)==2
print('Verified',len(pod),'emitters,',len(marks),'ground layers,',len(occupied),'atlas cells')
