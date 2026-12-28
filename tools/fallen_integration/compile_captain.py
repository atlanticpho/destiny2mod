"""Build Fallen infantry from the reviewed preflight only. No clip or combat edits."""
import argparse, gzip, hashlib, io, json, struct
from pathlib import Path
import numpy as np

ROOT = Path(__file__).resolve().parents[2]
DATA = ROOT/'src/main/resources/data/destiny2mod/fallen'
ACTOR = 'captain-captain'


def write_part(path,pairs,vertices,bones,weights):
    vertices[:,:,4]=1-vertices[:,:,4]
    assert np.isfinite(vertices).all() and np.all(weights>=0)
    np.testing.assert_allclose(weights.sum(2),1,atol=1e-6)
    q=vertices[:,:,:3]
    normals=np.cross(q[:,2]-q[:,0],q[:,3]-q[:,1])
    assert np.min(np.linalg.norm(normals,axis=1))>1e-10
    normals/=np.linalg.norm(normals,axis=1)[:,None]
    records=np.empty(vertices.shape[:2],dtype=[('xyzuv','>f4',5),('normal','>f4',3),('bones','u1',4),('weights','>f4',4)])
    records['xyzuv']=vertices
    records['normal']=normals[:,None,:]
    records['bones']=bones
    records['weights']=weights
    header=b'CAP1'+struct.pack('>ii',len(pairs),records.size)
    header+=b''.join(struct.pack('>ii',*pair) for pair in pairs)
    path.write_bytes(gzip.compress(header+records.tobytes(),mtime=0))


def build(ep, out, actor=ACTOR, variants=None):
    species = actor.split('-')[-1]
    mesh_dir = Path('enemy')/species
    tex_dir = Path('textures/entity/fallen')
    checks = json.loads((ep/'checksums.json').read_bytes())

    def blob(name):
        data = (ep/name).read_bytes()
        expected = Path(name).stem if name.startswith('objects/') else checks[name]
        if hashlib.sha256(data).hexdigest() != expected:
            raise ValueError(name)
        return data

    def load(name):
        return json.loads(blob(name))

    def arrays(name):
        with np.load(io.BytesIO(blob(name)), allow_pickle=False) as archive:
            return dict(archive)

    index = load('motion.json')[actor]
    body = load('assets/'+index['body']+'.json')
    mounts = load('mounts.json')['actors'][actor]
    bank = json.loads(gzip.decompress((DATA/(species+'.json.gz')).read_bytes()))
    if variants is None:
        variants = json.loads((DATA/'variants.json').read_bytes())
    hashes = [bytes.fromhex(n.removeprefix('native_'))[::-1].hex().upper() for n in bank['names']]
    mapping = [hashes.index(b['hash']) for b in index['bones']]
    assert sorted(mapping) == list(range(len(hashes)))
    for i, bone in enumerate(index['bones']):
        assert bank['parents'][mapping[i]] == (-1 if bone['parent'] < 0 else mapping[bone['parent']])
    assert body['native']['entity'] == index['source'] == mounts['source']
    side = {Path(key).name: value for key,value in body['sidecars'].items()}
    finger = load(side['finger_binding.json'])
    assert finger['sha'] == body['sha256']
    groups = body['groupSources']['groups']
    bindings = {g['uuid']: g['match']['index'] for g in groups if g['match']}
    for g in groups:
        if g['match'] and 'bone_hash' in g['match']:
            assert g['match']['bone_hash'] == index['bones'][bindings[g['uuid']]]['hash']
    for g in finger['nodes']:
        assert hashes[mapping[g['bone']]] == g['hash']
        np.testing.assert_allclose(bank['pivots'][mapping[g['bone']]], g['origin'], atol=2e-5)
    # Slots refer to an unmodified skin matrix or to a draw-only segment orientation.
    slots = []
    def slot(a, b=-1):
        key = (mapping[a], mapping[b] if b >= 0 else -1)
        if key not in slots:
            slots.append(key)
        return slots.index(key)

    draw = {u: slot(i) for u,i in bindings.items() if any(g['used'] and g['uuid']==u for g in groups)}
    for rule in load(side['mesh_binding.json'])['segments']:
        a,b = [bindings[rule[key]] for key in ('start','end')]
        for n,key in ((a,'pivot'),(b,'target')):
            np.testing.assert_allclose(bank['pivots'][mapping[n]], rule[key], atol=2e-5)
        for u in rule['draw_groups']:
            draw[u] = slot(a,b)

    def rigid(geom, ids):
        vertices = geom[:,[2,3,1,0],:].copy()
        vertices[:,:,:3] /= 16
        bones = np.zeros((*vertices.shape[:2],4),np.uint8)
        bones[:,:,0] = np.asarray(ids).reshape(-1,1)
        weights = np.zeros_like(bones, dtype=np.float32)
        weights[:,:,0] = 1
        return vertices,bones,weights

    src = arrays(body['mesh'])
    order = arrays(body['batch'])['order']
    assert set(order) == set(np.flatnonzero(~np.isin(src['element'],body['patch']['elements'])))
    rigid_body = rigid(src['vertices'][order], [draw[groups[i]['uuid']] for i in src['owner'][src['element'][order]]])
    patch = arrays(side['finger_skin.npz'])
    assert set(patch['element']) == set(body['patch']['elements'])
    def quads(data):
        # Preserve the source diagonal, orientation and UV seams in MC quad order.
        np.testing.assert_array_equal(data[::2,1],data[1::2,0])
        np.testing.assert_array_equal(data[::2,2],data[1::2,2])
        return np.concatenate([data[1::2],data[::2,:1]],axis=1)
    bones = quads(patch['indices'])
    weights = quads(patch['weights'])
    ids = np.zeros_like(bones,dtype=np.uint8)
    for i in np.unique(bones[weights>0]):
        ids[(bones==i)&(weights>0)] = slot(i)
    fingers = quads(patch['triangles']),ids,weights
    body_data = tuple(np.concatenate([x,y]) for x,y in zip(rigid_body,fingers))
    assert len(fingers[0])==276
    if actor==ACTOR:
        assert len(order)==1065
    parts = {'body':(body,body_data)}
    shared = {v['tag'].lower() for v in variants.values() if v['unit']=='captain'}
    def texture(key):
        owner = species if key=='body' else ('captain' if key in shared else 'weapons')
        return tex_dir/owner/(key+'.png')

    for option in mounts['options']:
        # A pair of identical weapons shares one draw. Distinct left/right materials
        # stay separate. Legacy egg IDs for either hand use the full assembly.
        pieces = {}
        for hand,entry in option['slots'].items():
            key = entry['weapon'].lower()
            socket = entry['socket']
            assert hashes[mapping[socket['bone']]] == socket['hash']
            if hand=='R':
                assert variants[species+'_'+key]['muzzle_bone']==mapping[socket['bone']]
            item = load('assets/fallen/weapon/'+key+'.json')
            model = arrays(item['mesh'])
            assert np.all(model['initial']) and np.all(model['valid'])
            vertices,bones,weights = rigid(model['vertices'],slot(socket['bone']))
            mat = np.asarray(socket['bind']) @ np.asarray(entry['inverseWeaponBind'])
            vertices[:,:,:3] = vertices[:,:,:3] @ mat[:3,:3].T + mat[:3,3]
            pieces.setdefault(key,[]).append((vertices,bones,weights))
        for key,geometry in pieces.items():
            assert key not in parts
            item = load('assets/fallen/weapon/'+key+'.json')
            parts[key] = item,tuple(np.concatenate(v) for v in zip(*geometry))
            variants[species+'_'+key]['textures']=[texture(k).as_posix() for k in ('body',*pieces)]
    assert set(parts)-{'body'}=={v['tag'].lower() for v in variants.values() if v['unit']==species}

    # Remove unused raw slots after applying segment rules.
    used = sorted(set(int(b) for _,(_,ids,_) in parts.values() for b in np.unique(ids)))
    assert len(used)<=76
    lookup = np.zeros(len(slots),dtype=np.uint8)
    lookup[used]=np.arange(len(used))
    print('palette',len(used),'segments',sum(slots[i][1]>=0 for i in used))
    (out/mesh_dir).mkdir(parents=True,exist_ok=True)
    for key,(item,(vertices,bones,weights)) in parts.items():
        write_part(out/mesh_dir/(key+'.mesh.gz'),[slots[i] for i in used],vertices,lookup[bones],weights)
        target=out/texture(key)
        target.parent.mkdir(parents=True,exist_ok=True)
        png=blob(item['maps']['base']['blob'])
        if key in shared and species!='captain':
            assert target.read_bytes()==png
        else:
            target.write_bytes(png)
        print(key,vertices.shape[0]*4,item['sha256'])
    return parts, [slots[i] for i in used]


if __name__=='__main__':
    parser=argparse.ArgumentParser()
    parser.add_argument('preflight',type=Path)
    parser.add_argument('--out',type=Path,default=ROOT/'src/main/resources/assets/destiny2mod')
    parser.add_argument('--infantry',action='store_true',help='Include registered V4 infantry and write the mount texture index')
    args=parser.parse_args()
    if args.infantry and args.out.parts[-2:]!=('assets','destiny2mod'):
        parser.error('--infantry needs an assets/destiny2mod output directory')
    variants=json.loads((DATA/'variants.json').read_bytes())
    build(args.preflight,args.out,ACTOR,variants)
    if args.infantry:
        for species in sorted({v['unit'] for v in variants.values()}-{'captain'}):
            build(args.preflight,args.out,'fallen-V4-'+species,variants)
        dest=args.out.parent.parent/'data/destiny2mod/fallen/variants.json'
        dest.parent.mkdir(exist_ok=True,parents=True)
        dest.write_text(json.dumps(variants,separators=(',',':')),encoding='utf8')
