"""Bounded negative audit of three owned action-component interface properties.

Stop at missing current registry evidence; do not infer a selector's meaning or
substitute a fuller airborne branch. No graph fan-out or native callbacks run.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
from pathlib import Path
import struct
import sys

ROOT=_project_path(Path(__file__)).resolve().parents[3]
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010')
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/p)) for p in ('tools/weapon_pipeline','tools/destiny_skill_assets/latest','build/weapon-tools/python')]
from collect_named_melee_actions import ref,save
from trace_player import resource
from source_named_fields import decode_interface_accessor
from divinity_current_native_index import CurrentNativeIndex,registrations
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
from probe_current_ability_links import BLOCKS


def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args()
    a.out.parent.mkdir(parents=True,exist_ok=True)
    n=CurrentNativeIndex();schemas=CurrentSchemaIndex(n);row=schemas.schema('80802613')
    descriptors={r['descriptor'] for r in row['native_identities']}
    candidates=[r for start,end in BLOCKS for r in registrations(n,start,end) if r['descriptor'] in descriptors]
    path=EV/'raw/80C2FFB0.bin';data=path.read_bytes();body=resource(data,24)[1];paths=[]
    for offset,tag in ((0x940,'80C3A7D5'),(0x960,'80C3A7D6'),(0x980,'80C3A7D7')):
        relative,target,reserved=struct.unpack_from('<qII',data,offset)
        if offset+relative!=body or target!=int(tag,16) or reserved:raise ValueError('Owned property changed')
        source=EV/'raw'/(tag+'.bin');decoded=decode_interface_accessor(source.read_bytes())
        if any(r['owner_schema']!='80802613' for r in decoded['entries']):raise ValueError('Interface owner changed')
        paths.append(dict(field_offset=offset,raw_field32=data[offset:offset+32].hex(),source=ref(source),decoded=decoded))
    refs=n.rip_references(int(next(iter(descriptors)),16)-0x140000000)
    save(a.out,dict(status='bounded_property_semantics_unresolved',tool=ref(__file__),component=ref(path),properties=paths,
        current_image_sha256=n.sha256,owner_schema=row,declared_fields=declared_fields(schemas,row),
        bounded_registry_blocks=[dict(start=hex(x),end=hex(y)) for x,y in BLOCKS],owner_registries=candidates,descriptor_rip_references=refs,
        runtime_context_zero_recovered=False,airborne_branch_changed=False,
        limitation='No matching owner registry in the six admitted blocks or RIP references in the indexed text. This is not global absence of native semantics.'))
    print(json.dumps(dict(properties=len(paths),registry_matches=len(candidates),rip_references=len(refs),context_recovered=False)))


if __name__=='__main__':main()
