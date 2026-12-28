"""Read bounded current source fields around skill entity/model attachments."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json,struct,sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(Path(__file__)).parent)]
from divinity_current_native_index import CurrentNativeIndex
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
from decode_action_selectors import fnv
def main():
    out=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/remaining_actions_mesh_20261012/mesh')
    index=CurrentSchemaIndex(CurrentNativeIndex())
    targets={'808036AC','808034AF','8080346B','8080369A','808034A1','808036C5','808034B9','80803470','808034B1','8080346C','808034BA','80808179','80802E05','80803197','8080356E','80803572','80803573'}
    records={}
    def admit(tag):
        if tag in records:return
        try:r=index.schema(tag);r['declarations']=declared_fields(index,r);records[tag]=r
        except ValueError:pass
    for t in sorted(targets):admit(t)
    for row in list(records.values()):
        for f in row['declarations']['fields']:admit(f['type_handle'])
        raw=row['declarations'].get('base_declaration_raw_hex')
        if raw:admit(f'{struct.unpack_from("<I",bytes.fromhex(raw),4)[0]:08X}')
    for iteration in range(4):
        for row in list(records.values()):
            raw=row['declarations'].get('base_declaration_raw_hex')
            if raw:admit(f'{struct.unpack_from("<I",bytes.fromhex(raw),4)[0]:08X}')
    labels={fnv(s):s for s in ['model','Model','mesh','Mesh','weapon','Weapon','super_weapon','SuperWeapon','first_person_weapon','third_person_weapon','PrimaryWeapon','primary_weapon','secondary_weapon','SecondaryWeapon','entity','Entity','Attachment','attachment','offset','Offset','socket','Socket','locator','Locator','weapon_pattern','WeaponPattern','weapon_entity','WeaponEntity','super_model','SuperModel','HeldWeapon','held_weapon','FirstPersonModel','ThirdPersonModel','first_person_model','third_person_model','FirstPersonEntity','ThirdPersonEntity','WeaponModel','DisplayModel','LeftHand','RightHand','left_hand','right_hand','Hand','hand','Transform','transform','AttachPoint','AttachmentPoint']}
    for r in records.values():
        r['known_name']=labels.get(r['name_hash'])
        for f in r['declarations']['fields']:f['known_name']=labels.get(f['name_hash'])
    (out/'source_field_contracts.json').write_text(json.dumps(dict(image_sha256=index.native.sha256,records=records),indent=2),encoding='utf8')
    for t in sorted(targets):
        if t in records:
            r=records[t];print(t,r['name_hash'],r['declared_value_size'],[(hex(f['byte_offset']),f['name_hash'],f['type_handle'],f['known_name']) for f in r['declarations']['fields']])
if __name__=='__main__':main()
