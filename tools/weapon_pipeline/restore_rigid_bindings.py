"""Rebind a legacy single mesh only when its original vertex/face order survives."""
from convert import vector, mesh_owners


def restore(geometry, part, rig, scale):
    bones = geometry['minecraft:geometry'][0]['bones']
    names = {int(index): name for index, name in rig['bone_names'].items()}
    source = part['source_part']
    mesh_name = f"mesh_{source['entity'].lower()}_{source['part']}"
    old, = [bone for bone in bones if bone['name'] == mesh_name]
    mesh = old['poly_mesh']
    if set(mesh) != {'positions', 'normals', 'uvs', 'polys', 'normalized_uvs'}:
        raise ValueError('Unsupported legacy vertex layout')
    if old['parent'] != names[0] or old['pivot'] != [0,0,0]:
        raise ValueError('Expected an untransformed root mesh')
    if mesh['positions'] != [vector(pos, scale) for pos in part['positions']]:
        raise ValueError('Source vertex order or scale mismatch')
    count = len(mesh['positions'])
    lookup = {v:i for i,v in enumerate(part['vertex_indices'])}
    if len(lookup)!=count or any(len(mesh[key])!=count for key in ('normals','uvs')):
        raise ValueError('Inconsistent legacy mesh streams')
    owners = mesh_owners(part, set(names))
    if owners is None or len(owners)!=count:
        raise ValueError('Requires weighted skinning')
    groups = {}
    for tri, poly in zip(part['triangles'],mesh['polys'],strict=True):
        indices = [lookup[v] for v in tri]
        if poly != [[v]*3 for v in indices]:
            raise ValueError('Source triangle order mismatch')
        owner, = {owners[v] for v in indices}
        groups.setdefault(owner,[]).append(indices)
    result = []
    for owner, faces in sorted(groups.items()):
        used = sorted({v for face in faces for v in face})
        remap = {v:i for i,v in enumerate(used)}
        streams = {k:[mesh[k][v] for v in used] for k in ('positions','normals','uvs')}
        streams.update(normalized_uvs=mesh['normalized_uvs'],
                       polys=[[[remap[v]]*3 for v in face] for face in faces])
        result.append(dict(old, name=mesh_name+'_'+str(owner), parent=names[owner],poly_mesh=streams))
    if sum(len(b['poly_mesh']['positions']) for b in result)!=count:
        raise ValueError('Unreferenced source vertices')
    if not set(names.values()).issubset({b['name'] for b in bones}):
        raise ValueError('Missing equipped skeleton')
    pos=bones.index(old)
    bones[pos:pos+1]=result
    return {b['name']:dict(parent=b['parent'],vertices=len(b['poly_mesh']['positions']),
                          triangles=len(b['poly_mesh']['polys'])) for b in result}
