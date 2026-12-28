"""Review the pinned skill identity used by the MC world-projectile renderer."""
import argparse,hashlib,json
from pathlib import Path
ROOT=Path(__file__).resolve().parents[3]
ASSETS=ROOT/'src/main/resources/assets/destiny2mod'
WORLD_TRANSPORT_SKILLS={4016776972,4016776975,4220332374,852252789,3769507632,4260353955}
def ref(path):
    path=Path(path);data=path.read_bytes();return dict(path=str(path.resolve()),bytes=len(data),sha256=hashlib.sha256(data).hexdigest())
def resource(name):
    if not name.startswith('destiny2mod:')or'..'in name:raise ValueError('Unowned resource')
    return ASSETS/name.split(':',1)[1]
def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args();a.out.parent.mkdir(parents=True,exist_ok=True)
    path=ASSETS/'guardian_skill_meshes.json';root=json.loads(path.read_bytes());rows=[];skills={}
    for row in root['bindings']:
        body=ASSETS/'guardian_animations'/(row['body_clip']+'.json');source=json.loads(body.read_bytes())
        if ref(body)['sha256']!=row['body_sha256']:raise ValueError('Body changed')
        inventory=source.get('inventory_hash',0)
        if row['view']=='tp'and not isinstance(inventory,int)or row['view']=='tp'and not 0<inventory<=0xffffffff:raise ValueError('Invalid TP source inventory hash')
        for kind in ['mesh','texture','socket_curve']:
            pin='socket_sha256'if kind=='socket_curve'else kind+'_sha256'
            if ref(resource(row[kind]))['sha256']!=row[pin]:raise ValueError('Changed resource '+kind)
        if row['view']=='tp':skills.setdefault(inventory,set()).add(row['mesh'])
        rows.append(dict(body_clip=row['body_clip'],view=row['view'],source_inventory_hash=inventory,mesh=row['mesh'],pinned_body=ref(body)))
    components=[];component_contract=ASSETS/'guardian_skill_world_meshes.json'
    if component_contract.exists():
        component_root=json.loads(component_contract.read_bytes())
        if component_root['policy']!='original_component_MC_world_transport':raise ValueError('Unknown world component policy')
        for row in component_root['bindings']:
            if row['native_projectile_binding_confirmed'] or row['inventory_hash']!=375052471:raise ValueError('Unreviewed native projectile claim')
            if row['source_fan_mesh'] not in skills.get(row['inventory_hash'],set()):raise ValueError('Unbound component donor')
            for key,pin in [('source_fan_mesh','source_fan_sha256'),('mesh','mesh_sha256'),('texture','texture_sha256'),('derivation_receipt','derivation_sha256')]:
                if ref(resource(row[key]))['sha256']!=row[pin]:raise ValueError('Changed original component '+key)
            components.append(row)
    result=dict(schema=1,tool=ref(__file__),registry=ref(path),source_version=root['source_version'],bindings=rows,
        world_components=components,world_component_contract=ref(component_contract) if component_contract.exists() else None,
        unique_tp_skills=len(skills),world_mesh_admitted=[dict(inventory_hash=h,mesh=next(iter(m)))for h,m in skills.items()if len(m)==1 and h in WORLD_TRANSPORT_SKILLS],
        unique_held_mesh_not_approved_as_world_transport=[dict(inventory_hash=h,mesh=next(iter(m)))for h,m in skills.items()if len(m)==1 and h not in WORLD_TRANSPORT_SKILLS],
        transport_policy='Explicit MC throwable roles only. Blade Barrage mesh is a whole knife fan, not an independently confirmed single knife; roaming held props are not projectile geometry.',
        world_mesh_blocked_ambiguous=[dict(inventory_hash=h,meshes=sorted(m))for h,m in skills.items()if len(m)!=1],
        current_ranged_melee_mesh_hashes=[h for h in [4016776972,4016776975,4220332374,852252789]if h in skills and len(skills[h])==1],
        current_ranged_melee_without_bound_mesh=[h for h in [4016776972,4016776975,4220332374,852252789]if h not in skills],
        runtime_game_verified=False,native_projectile_dispatch_verified=False,
        MC_world_model_axes={'4016776972':[0,-1,0],'4016776975':[0,-1,0],'3769507632':[0,-1,0],
            'default_for_same_skill_unique_mesh':[0,0,-1]},
        model_frame='Source geometry retains [y,-z,-x]. Explicit MC model-forward axis is aligned to actual server projectile velocity. No hand/grip/socket transform is inherited.',
        files=[ref(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render'/n)for n in ['GuardianSkillProjectileRenderer.java','NativeSkillMeshAssets.java','NativeSkillMeshRenderer.java']])
    a.out.write_text(json.dumps(result,ensure_ascii=False,indent=2)+'\n',encoding='utf8');print('TPskills',len(skills),'unique world models',len(result['world_mesh_admitted']),'current ranged melee',result['current_ranged_melee_mesh_hashes'])
if __name__=='__main__':main()
