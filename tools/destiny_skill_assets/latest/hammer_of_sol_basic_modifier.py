"""Re-read only the selected Hammer of Sol basic modifier and owned getters.

Repository-owned fresh reader; its original A2 BIN paths are explicit read-only inputs.
This is static source evidence. It does not run an original callback, invent a
live parameter value, select a contact child, or install production assets.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse, hashlib, json, sqlite3, struct, sys

sys.dont_write_bytecode = True
ROOT = _project_path(Path('E:/destiny2mod-template-1.21.10'))
sys.path[:0] = [str(_project_path(ROOT/'tools/weapon_pipeline')), str(_project_path(ROOT/'tools/destiny_skill_assets/latest')), str(_project_path(ROOT/'build/weapon-tools/python'))]
from divinity_current_native_index import CurrentNativeIndex, BASE
from source_object_channels import component
from source_named_fields import decode_interface_accessor
from trace_player import array, resource
import prepare_solar_grenade_field_owner as source_base

S = _project_path(Path('E:/A2/solar_hammer_full_20261018_run1'))
ART = _project_path(ROOT/'art/abilities/d2_skills_245048_20261010')
P = _project_path(Path('E:/A2/solar_element_owners_20261013_run1/raw'))
H = ART/'remaining_actions_mesh_20261012/mesh/props_run3/raw'
EV = ART/'skill_effects_20261012/native_vfx_port_20261012'

def pin(path):
    path=_project_path(Path(path)); b=path.read_bytes()
    return dict(path=str(path), bytes=len(b), sha256=hashlib.sha256(b).hexdigest())

def need(ok, text):
    if not ok: raise ValueError(text)

def fixed(b, at, expected):
    raw=bytes.fromhex(expected); need(b[at:at+len(raw)]==raw, f'Changed source row at {at:X}')
    return dict(offset=at, raw=raw.hex())

def build_basic_modifier():
    paths={
      'item':ART/'raw/80DE110A.bin',
      'selector':EV/'solar_grenade_action_taglist_closure_run1/source/80AA2145.bin',
      'lookup':ART/'raw/80C0C0E3.bin',
      'root':P/'80C2FA8C.bin', 'modifier':P/'80C2FA89.bin',
      'root_parameters':P/'80C2FA8A.bin', 'root_graph':P/'80C3D63A.bin',
      'modifier_accessor':EV/'solar_grenade_b0_source_event_run2/raw/80C36A9F.bin',
      'vector_accessor':ART/'raw/80C3A6A3.bin',
      'attack_wrapper':H/'80C2FAAB.bin', 'attack_graph':H/'80C3D646.bin', 'attack_parameters':H/'80C2FAA9.bin',
      'flight_wrapper':S/'default_projectile/raw/80C2FADB.bin', 'flight_graph':S/'default_components/raw/80C3D65C.bin', 'flight_parameters':S/'default_components/raw/80C2FAD9.bin',
      'contact_wrapper':S/'contact_wrapper/raw/80C2FAEF.bin', 'contact_graph':S/'contact_components/raw/80C3D665.bin', 'contact_parameters':S/'contact_components/raw/80C2F3BC.bin',
    }
    data={k:p.read_bytes()for k,p in paths.items()}
    item_kind,item_body=resource(data['item'],104)
    need(item_kind==0x80807381 and array(data['item'],item_body+32,40)==[0x470], 'Basic item typed property set changed')
    fixed(data['item'],0x470,'0d000000e38ce2350100000000000000000000000000000000000000000000000000000000000000')
    fixed(data['selector'],412,'16da60fc9c84a3bdffff0000c59d1c81ffff0000c59d1c81ffffffff')
    fixed(data['lookup'],617224,'9c84a3bd00000000ffffffff000000000000b1f75e1bc6bb')
    with sqlite3.connect((source_base.SK/'package_index.sqlite3').resolve().as_uri()+'?mode=ro',uri=True)as db:
        factory=sorted(set(db.execute('select hash32,class from hash64 where hash64=?',('BBC61B5EF7B10000',))))
    need(factory==[(0x80C2FA8C,0x80809AD8)],'Current exact selector factory hash64 resolution changed')
    b=data['modifier']; de=resource(b,24)[1]; rt=resource(b,16)[1]
    need((de,rt)==(0x888,0xC0),'Actual modifier pair moved')
    nodes=array(b,de+0xA8,56); props=array(b,de+0xB8,16)
    need(nodes==[0x990+i*56 for i in range(12)] and props==[0xE60+i*16 for i in range(9)],'Modifier tables changed')
    property_rows=[]
    for i,a in enumerate(props):
        key,base,event,mode=struct.unpack_from('<IffI',b,a)
        property_rows.append(dict(index=i,offset=a,key=f'{key:08X}',baseline=base,event_value=event,mode=mode,raw=b[a:a+16].hex()))
    need(property_rows[3]['key']=='D18A18C0' and property_rows[3]['baseline']==0 and property_rows[3]['event_value']==1 and property_rows[3]['mode']==0,'D18 row changed')
    need(property_rows[6]['key']=='99C04C89' and property_rows[6]['baseline']==0 and property_rows[6]['event_value']==1 and property_rows[6]['mode']==0,'99 row changed')
    selected=[]
    for i,value,local,first in [(3,0xCC8,0xD18A18C0,3),(6,0xD58,0x35E28CE3,6)]:
        a=nodes[i]
        need(struct.unpack_from('<I',b,a+0x10)[0]==local and b[a+0x18]==255,'Actual modifier node filter changed')
        need(a+0x30+struct.unpack_from('<q',b,a+0x30)[0]==value,'Actual node does not reference this modifier value')
        need(struct.unpack_from('<I',b,value-4)[0]==0x80803849 and struct.unpack_from('<II',b,value+0x20)==(first,1),'Actual 3849 range changed')
        selected.append(dict(node=i,node_offset=a,requested_local=f'{local:08X}',state_filter_byte=b[a+0x18],node_raw=b[a:a+56].hex(),value_offset=value,value_schema='80803849',property_first=first,property_count=1,value_raw=b[value:value+48].hex()))
    fixed(data['root'],0xE08,'26d6c3809f9a8080084c000000000000c59d1c810000000089fac28083388080d008000000000000c59d1c81070000000000000000000000')
    ac=decode_interface_accessor(data['modifier_accessor'])
    need(ac['definition_interface']=='80803883' and [(x['owner_schema'],x['selector'])for x in ac['entries']]==[('80803832',x)for x in [1,2,3,4,5,10,11,6,7,8,9,12]],'Modifier actual method accessor changed')
    vc=decode_interface_accessor(data['vector_accessor'])
    need([(x['owner_schema'],x['selector'])for x in vc['entries']]==[('8080875C',1)],'875C getter changed')
    providers=[]
    for label,wrapper,graph,owner,interface in [
      ('root','80C2FA8C','80C3D63A','80C2FA8A',0x4F0),
      ('attack','80C2FAAB','80C3D646','80C2FAA9',0x3F0),
      ('flight','80C2FADB','80C3D65C','80C2FAD9',0x4C0),
      ('contact','80C2FAEF','80C3D665','80C2F3BC',0x440)]:
        wb=data['root'if label=='root'else label+'_wrapper']; gb=data[label+'_graph']; pb=data['root_parameters'if label=='root'else label+'_parameters']
        g=component(gb,graph); key='DCF6345E'; channel=g['channels'][key]['index']
        pr=array(gb,resource(gb,16)[1]+0x30,80); bindings=[]
        for at in array(wb,24,56):
            a,c=[struct.unpack_from('<IIQII',wb,at+x)for x in (0,24)]
            if c[:3]!=(int(owner,16),0x808098D2,interface):continue
            need(a[0]==int(graph,16) and a[1]==0x808095B0,'Owned getter bound to different graph')
            row=struct.unpack_from('<Q',gb,a[2]+8)[0]; need(pr.index(row)==channel,'Owned getter channel index mismatch')
            bindings.append(dict(offset=at,endpoints=[list(a),list(c)],raw=wb[at:at+56].hex(),graph_property_row=row))
        need(len(bindings)==1,'Expected one actual owned DCF getter')
        d=interface+struct.unpack_from('<q',pb,interface)[0]; o,rs,inst=struct.unpack_from('<IIQ',pb,d)
        need((o,rs)==(int(owner,16),0x8080875C) and struct.unpack_from('<IIQ',pb,inst)==(o,0x8080875D,d),'875C reciprocal reference changed')
        need(struct.unpack_from('<II',pb,interface+32)==(0xDCF6345E,1),'Actual parameter key/flags changed')
        bits=list(struct.unpack_from('<4I',pb,d+64));need(bits==[0]*4,'Authored DCF initialization changed')
        parent=[r['hash']for r in g['namespace_tables']['parent']]
        providers.append(dict(phase=label,wrapper=wrapper,graph=graph,graph_index=channel,owner=owner,provider_interface=interface,definition=d,instance=inst,baseline_bits=bits,definition_raw=pb[d:d+80].hex(),bindings=bindings,parent_keys=parent,DCF_in_parent_imports=key in parent,optional_import_range=list(struct.unpack_from('<hh',gb,resource(gb,24)[1]+0x198)),local_and_external=[r for name in ['local','external']for r in g['namespace_tables'][name]if r['hash']==key],baseline_is_permanent_live_value=False))
    n=CurrentNativeIndex(_project_path(ROOT/'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin'))
    expected={
      0x2C6DE3:'call 0x1402c6b30',0x2C6F8E:'movss xmm0, dword ptr [rcx]',0x2C6F97:'shufps xmm0, xmm0, 0',0x2C6FA3:'call 0x14008d920',
      0x2C5666:'mov eax, dword ptr [r8]',0x2C5669:'cmp dword ptr [rcx], eax',0x2C5C48:'mov eax, dword ptr [r9]',0x2C5C4B:'cmp dword ptr [rdi + 0x10], eax',
      0x2C6752:'movss xmm0, dword ptr [rax]',0x2C6767:'call 0x14008d920',
      0x1649C7B:'movups xmm0, xmmword ptr [rcx + rax + 0x40]',0x1649C82:'movups xmmword ptr [r9 + 0x20], xmm0',0x16CADA0:'movups xmm0, xmmword ptr [rcx + 0x20]',
      0xE26CC:'call 0x1400e0800',0xE26D4:'je 0x1400e26e4',0xE26DF:'call 0x1400e0710',0xE085D:'movsx ecx, word ptr [rbx + 0x198]',0xE0872:'lea r8, [rbx + 0x178]',0xE0895:'call 0x1400e3450',
      0xBE4BF3:'lea rcx, [r15 + 0x90]',0xBE4BFE:'call 0x1400db8c0',0xBE4E6F:'call 0x140641d60'}
    checks=[]
    for at,want in expected.items():
        i=next(n.md.disasm(n.image[at:at+15],BASE+at)); actual=i.mnemonic+' '+i.op_str;need(actual==want,f'Changed instruction {at:X}: {actual}')
        checks.append(dict(rva=f'{at:08X}',instruction=actual,bytes=bytes(i.bytes).hex()))
    return dict(schema=1,item=2747500761,sources={k:pin(p)for k,p in paths.items()},native=pin(n.path),
      item_selection=dict(property_offset=0x470,selector=13,local='35E28CE3',conditional_slot=1,selector_row=412,lookup_row=617224,root='80C2FA8C',factory_hash64='BBC61B5EF7B10000'),
      modifier=dict(component='80C2FA89',definition_schema='808036C6',inherited_definition='80803833',instance_schema='808036C5',inherited_instance='80803832',definition=de,instance=rt,properties=property_rows,selected_nodes=selected,accessor=ac),
      basic_MC_configuration=dict(actual_selected_locals=['35E28CE3'],aspects_fragments_not_dispatched=True,D18A18C0=dict(reset_baseline=0,selected_D18_node=False,policy='retain source reset only for this explicit basic local set; later native dispatch is not recovered'),_99C04C89=dict(reset_baseline=0,basic_node=6,operation='assign',event_value=1),not_a_claim_about_every_native_player_configuration=True),
      actual_DCF_getters=providers,instruction_assertions=checks,
      boundaries=dict(DCF_runtime_message_writer_recovered=False,DCF_constant_live_value_proven=False,contact_G10_or_G11_not_yet_enabled=True,attack_E14_peer_69DBD8FB_not_recovered=True,no_zero_times_unknown_reduction=True,source_callbacks_executed=False,production_installed=False,MC_run=False,visual_acceptance=False))
