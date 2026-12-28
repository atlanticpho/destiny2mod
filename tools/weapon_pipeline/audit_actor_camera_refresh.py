"""Check artwork, part motion, event timing and frame times against refresh backups."""
import argparse,copy
from pathlib import Path
from source_motion import read,write


def audit(base,index):
    roots={e['weapon']:e['root'] for e in read(index) if e.get('root')}
    counts=dict(geometry=0,animations=0,data=0,other=0);added=[]
    for batch in ('trial','batch','recovered'):
        for row in read(base/batch/'backups.json'):
            p=Path(row['path'])
            if row['sha256'] is None:continue
            before=read(Path(row['backup']));after=read(p)
            if 'minecraft:geometry' in before:
                for value in (before,after):
                    for bone in value['minecraft:geometry'][0]['bones']:
                        if bone['name'] in ('idle_view','camera','iron_view'):
                            bone.pop('pivot',None);bone.pop('rotation',None)
                assert before==after,('geometry',p)
                counts['geometry']+=1
            elif p.name.endswith('.animation.json'):
                slug=p.name.split('.')[0].removesuffix('_native');rig=read(Path(roots[slug])/'converted/first_person/rig.json')
                i=next(b['index'] for b in rig['source'] if b['parent']==-1);allowed={rig['bone_names'][str(i)],*rig['hands']}
                missing=before['animations'].keys()-after['animations'].keys();assert not missing,(p,missing)
                for name in after['animations'].keys()-before['animations'].keys():
                    assert name.startswith('mc_ads.'),(p,name)
                    assert 'first_person' in p.parts,(p,name)
                    added.append(dict(path=str(p),clip=name))
                    # Missing cached ADS clips are restored from the installed runtime.
                    after['animations'].pop(name)
                for name,a in before['animations'].items():
                    b=after['animations'][name]
                    for bone in allowed:
                        assert a['bones'][bone].keys()==b['bones'][bone].keys(),(p,name,bone)
                        for kind in a['bones'][bone]:
                            assert a['bones'][bone][kind].keys()==b['bones'][bone][kind].keys(),(p,name,bone,kind,'times')
                        a['bones'].pop(bone);b['bones'].pop(bone)
                assert before==after,('events/parts',p)
                counts['animations']+=1
            elif p.name.endswith('_data.json'):
                before.pop('projectile_muzzle',None);after.pop('projectile_muzzle',None)
                assert before==after,('data',p);counts['data']+=1
            else:counts['other']+=1
    result=dict(counts=counts,restored_cached_ads_clips=added,mesh_and_part_tracks_preserved=True,
        animation_events_and_times_preserved=True,bb_paths_written=0)
    write(base/'preservation.json',result);return result


if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('base',type=Path);p.add_argument('--index',type=Path,required=True)
    a=p.parse_args();r=audit(a.base,a.index);print(r['counts'],'restored ADS caches',len(r['restored_cached_ads_clips']))
