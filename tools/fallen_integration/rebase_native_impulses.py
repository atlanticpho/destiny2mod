"""Incremental equivalent of the exporter's source-pose base policy."""
from export_native_combat import *

def main():
    variants=read(DATA/'variants.json');banks={};bakers={}
    for key,data in variants.items():
        if not data['idle'].startswith('source_pose.'):continue
        unit=data['unit'];base=data['idle'].split('.')[-2]
        if unit not in bakers:
            bakers[unit]=Baker(read(SOURCE/'models'/unit/'rig_binding.json'))
            banks[unit]=json.loads(gzip.decompress((DATA/(unit+'.json.gz')).read_bytes()))
        baker=bakers[unit];bank=banks[unit]
        for role in ['fire_1','flinch']:
            for choice in data['roles'].get(role,[]):
                original=bank['clips'][choice['clip']];meta=original.get('source')
                if not meta or not meta['source_mode']:continue
                tag=meta['source'];name='native.runtime.'+role+'.'+tag+'.base_'+base+'.frame0'
                pose,tr,meta=baker.solve(tag,base,0);item,wp,wm=baker.convert(pose,tr);item['source']=meta
                bank['clips'][name]=item
                grip=data['muzzle_bone'];anchor=np.array(data['muzzle_anchor'])
                socket=wp[:,grip]+np.einsum('fij,j->fi',wm[:,grip],anchor)
                data['sockets'][name]=np.round(socket*[-1,1,-1]/16,7).tolist();choice['clip']=name
                print(key,role,'base',base,'stored frame 0',flush=True)
    for unit,bank in banks.items():(DATA/(unit+'.json.gz')).write_bytes(gzip.compress(json.dumps(bank,separators=(',',':'),allow_nan=False).encode(),mtime=0))
    dump(DATA/'variants.json',variants)
    manifest=read(HERE/'native_combat_manifest.json')
    for entry in manifest['variants']:
        data=variants[entry['variant']]
        entry['roles']={role:[c['clip']for c in data['roles'][role]]for role in entry['roles']}
    manifest['revision']=2
    manifest['finger_layout_adapter']='Original sampling in source layout, followed by validated Minecraft bind-space conversion for all 69 controls'
    manifest['source_pose_impulse_bases']='Pistol/staff impulses use the same stored source frame as their idle hold'
    dump(HERE/'native_combat_manifest.json',manifest)

if __name__=='__main__':main()
