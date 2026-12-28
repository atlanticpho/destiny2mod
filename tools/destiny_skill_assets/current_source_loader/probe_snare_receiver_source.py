"""Inspect the actual Snare364D+270 source/default-materialization boundary.

Only this named main source, its current compiler metadata and its declared
parent registration are read. No whole-image writer scan, actor injection or
native protection execution. Auxiliary pair kind4 remains uninterpreted.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import struct
import sys

sys.dont_write_bytecode=True
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(ROOT/'tools/weapon_pipeline')),
             str(_project_path(ROOT/'tools/destiny_skill_assets/latest'))]
from divinity_current_native_index import CurrentNativeIndex,BASE,registrations
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
import capstone.x86_const as cx

IMAGE='build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin'
PINS={IMAGE:'215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064',
      'build/current-snare-bomb-source-20261011/raw/80C33B64.bin':
          '794ca27fb608b83df621c7983fa94a2dc6b94871203e418522cdcbcb2c090d4c',
      'build/current-snare-action-publisher-20261011/run3/snare_action_publisher_contract.json':
          '0d14070a19962ce98557f24ef920f006d0391481b1936b2543b5cb3d53d4b8dc'}


def sha(b):return hashlib.sha256(b).hexdigest()
def need(v,reason):
    if not v:raise ValueError(reason)


def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True)
    out=ap.parse_args().out.resolve();need(not out.exists(),'Refuse existing output')
    inputs,data={},{}
    for path,expected in PINS.items():
        b=(_project_path(ROOT/path)).read_bytes();need(sha(b)==expected,'Source changed: '+path)
        inputs[path]=dict(bytes=len(b),sha256=expected);data[path]=b
    prior='build/current-snare-receiver-owner-20261011/inspect1/receiver_field_inspection.json'
    b=(_project_path(ROOT/prior)).read_bytes();inputs[prior]=dict(bytes=len(b),sha256=sha(b))
    prior_report=json.loads(b)
    need(prior_report['image_sha256']==PINS[IMAGE],'Prior receiver image differs')
    n=CurrentNativeIndex(_project_path(ROOT/IMAGE),expected_sha=PINS[IMAGE]);s=CurrentSchemaIndex(n)
    schema=s.schema('8080364D');decl=declared_fields(s,schema)
    need(all(x['byte_offset']!=0x270 for x in decl['fields']),
         '270 is now a declared property; inspect new schema')
    meta=int(schema['metadata_rva'],16);field=meta+0x38
    relative=struct.unpack_from('<q',n.image,field)[0];table=field+relative
    need(table==0x49AED18,'Auxiliary compiler stream pointer changed')
    count=struct.unpack_from('<Q',n.image,table)[0]
    need(count==53,'Auxiliary pair stream extent changed')
    rows=[]
    for i in range(count):
        at=table+8+i*8;offset,kind=struct.unpack_from('<II',n.image,at)
        rows.append(dict(ordinal=i,row_rva=f'{at:08X}',offset=offset,kind_raw=kind,
                         raw8_hex=n.image[at:at+8].hex()))
    need((rows[46]['offset'],rows[46]['kind_raw'])==(0x270,4),'Exact270 pair changed')
    raw=data[list(PINS)[1]];begin=0x10+struct.unpack_from('<q',raw,0x10)[0]
    length=struct.unpack_from('<Q',raw,0x88)[0];nested=begin+0xCA0;target=nested+0x270
    need((begin,length,nested,target)==(192,12332,3424,4048),'Source copy/nested layout changed')
    need(struct.unpack_from('<IIQ',raw,nested)==(0x80C33B64,0x8080381D,14816),
         'Actual nested source reciprocal changed')
    need(struct.unpack_from('<I',raw,target)[0]==0xFFFFFFFF,'Serialized sentinel changed')
    fixups=[];fixup_count=struct.unpack_from('<I',raw,0x20)[0]
    need(fixup_count==14,'Source reference fixup extent changed')
    for i in range(fixup_count):
        at=struct.unpack_from('<q',raw,0x28)[0]+(i+7)*8
        dest=at+struct.unpack_from('<q',raw,at)[0]
        need(begin<=dest and dest+16<=begin+length,'Source fixup outside instance copy')
        fixups.append(dict(ordinal=i,relative_field=at,target=dest,
                           source_ref_raw16_hex=raw[dest:dest+16].hex(),
                           overlaps_receiver270=dest<target+4 and target<dest+16))
    need(not any(x['overlaps_receiver270'] for x in fixups),'Receiver is covered by source fixup')
    regs=registrations(n,0x6D30BC,0x6D82B9);owner_scans=[]
    for tag in ('808034B1','808034C5'):
        owner=s.schema(tag);identity=owner['native_identities'][0]['descriptor']
        matches=[r for r in regs if r['descriptor']==identity];need(len(matches)==1,'Owner registry missing')
        parts={};hits=[];unowned=[]
        for m in matches[0]['methods']:
            e=n.entry(int(m['callback'],16)-BASE)
            if e is None:
                unowned.append(dict(selector=m['ordinal'],callback=m['callback']));continue
            for a,z,u in n.groups[n.owners[e[0]]]:
                if (a,z) in parts:continue
                parts[a,z]=dict(start=f'{a:08X}',end=f'{z:08X}',sha256=sha(n.image[a:z]))
                for ins in n.md.disasm(n.image[a:z],BASE+a):
                    if any(op.type==cx.X86_OP_MEM and op.mem.disp==0xF10 for op in ins.operands):
                        hits.append(dict(rva=f'{ins.address-BASE:08X}',raw_hex=ins.bytes.hex(),
                                         instruction=ins.mnemonic+' '+ins.op_str))
        owner_scans.append(dict(source_schema=tag,registry=matches[0]['registry_record'],
                                method_count=len(matches[0]['methods']),owned_parts=list(parts.values()),
                                exact_mem_disp_F10_hits=hits,callbacks_without_unwind=unowned,
                                aliases_or_protected_destinations_not_excluded=True))
    # This already executed initializer is a fully owned leaf and has three
    # writes, all aggregate-relative. Preserve its actual bytes in this report.
    entry=n.entry(0x660130);need(entry==(0x660130,0x6601F7,39754648),'Default-ref leaf changed')
    stores=[]
    for ins in n.md.disasm(n.image[entry[0]:entry[1]],BASE+entry[0]):
        if ins.mnemonic=='mov' and ins.operands[0].type==cx.X86_OP_MEM:
            op=ins.operands[0]
            if op.mem.base==cx.X86_REG_R10:
                stores.append(dict(rva=f'{ins.address-BASE:08X}',destination_aggregate_offset=op.mem.disp,
                                   bytes=op.size,raw_hex=ins.bytes.hex(),instruction=ins.mnemonic+' '+ins.op_str))
    need([x['destination_aggregate_offset'] for x in stores]==[0x184,0x180,0x188],
         'Original660130 write set changed')
    out.mkdir(parents=True,exist_ok=False)
    report=dict(status='source_boundary_verified_receiver270_runtime_writer_unresolved',
                tool=dict(path=str(_project_path(Path(__file__)).resolve()),sha256=sha(_project_path(Path(__file__)).read_bytes())),
                inputs=inputs,named_source=dict(skill='Snare Bomb',inventory_hash=1139822081,
                   source_item='80DE108E',wrapper='80C30FA1',main='80C33B64',nested364D_offset=nested),
                schema=schema,declared_properties=decl,
                auxiliary_pair_stream=dict(metadata_field_rva=f'{field:08X}',relative=relative,
                   target_rva=f'{table:08X}',count=count,bytes=8+count*8,
                   sha256=sha(n.image[table:table+8+count*8]),
                   exact270_record=rows[46],nearby_records=rows[43:49],
                   kind4_meaning_verified=False,original_stream_interpreter_identified=False),
                source_instance_copy=dict(begin=begin,bytes=length,end_exclusive=begin+length,
                   nested270_source_offset=target,source_raw32_hex=raw[target:target+32].hex(),
                   first_u32='FFFFFFFF',reference_fixup_count=fixup_count,reference_fixups=fixups,
                   none_of_the_recorded16B_reference_fixups_overlaps270=True,
                   native_copy_or_runtime_publication_executed=False),
                original660130=dict(start=f'{entry[0]:08X}',end=f'{entry[1]:08X}',
                   sha256=sha(n.image[entry[0]:entry[1]]),writes=stores,
                   destination_is_RDX_aggregate_not_receiver270=True),
                bounded_main_parent_inspection=owner_scans,
                missing_edge=dict(required='Original materialization/owner-context publication which assigns364D+270, or the actual input that reaches that writer.',
                   concrete_current_stop='Original662F20 path first reads receiver270 at01488D48; only serializedFFFFFFFF is available.',
                   generic_source_ref_rebase_is_insufficient=True,
                   no_claim_entire_EXE_has_no_writer=True,
                   auxiliary_pair_kind4_is_not_a_verified_actor_handle_type=True),
                boundaries=dict(new_runtime_input_or_actor_supplied=False,default_zero_actor_injected=False,
                   full_image_writer_scan=False,VM_or_native_protection_run=False,
                   actual_receiver270_writer_verified=False,MOD_or_assets_modified=False))
    dest=out/'snare_receiver_source_boundary.json';b=(json.dumps(report,indent=2)+'\n').encode();dest.write_bytes(b)
    print(json.dumps(dict(status=report['status'],report=str(dest),sha256=sha(b),
                         source270='FFFFFFFF',auxiliary_pair=[0x270,4],runtime_writer_verified=False)))


if __name__=='__main__':main()
