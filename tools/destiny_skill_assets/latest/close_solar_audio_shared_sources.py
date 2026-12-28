"""Preserve original audio initialization, owned bus ancestry and DSP records.

This only parses frozen bank/XML bytes. No playlist is selected, formula
evaluated, decoder/mixer started or effect executed.
"""
import argparse
import json
import struct
import xml.etree.ElementTree as ET
from collections import Counter, deque
from pathlib import Path
from close_solar_grenade_work_clocks import pin

REFERENCE_NAMES = {'OverrideBusId','DirectParentID','auxID','reflectionsAuxBus','fxID',
                   'audioDeviceId','idAudioDevice'}


def tree(element, bank):
    result = dict(element=element.tag, attributes=dict(element.attrib))
    at = element.get('offset'); kind = element.get('type')
    sizes = {'f32':4,'uni':4,'u32':4,'s32':4,'sid':4,'tid':4,'u16':2,'s16':2,'u8':1,'s8':1}
    if at is not None and kind in sizes:
        offset = int(at); size = sizes[kind]
        result['original_bytes'] = bank[offset:offset+size].hex()
        if len(bank[offset:offset+size]) != size: raise ValueError('Parsed field is outside bank')
    if len(element): result['children'] = [tree(x,bank) for x in element]
    return result


def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--bank',type=Path,required=True);p.add_argument('--duplicate-bank',type=Path,required=True)
    p.add_argument('--xml',type=Path,required=True);p.add_argument('--roots',type=Path,required=True)
    p.add_argument('--out',type=Path,required=True);a=p.parse_args();a.out.mkdir(parents=True,exist_ok=False)
    data=a.bank.read_bytes()
    if data!=a.duplicate_bank.read_bytes():raise ValueError('Source initialization bank variants differ')
    xml=ET.fromstring('<banks>'+a.xml.read_text(encoding='utf8')+'</banks>')
    nodes={int(n.find('field[@name="ulID"]').get('value')):n for n in xml.findall('.//object[@name="HircChunk"]/list/object')}
    roots=[int(x,16)for x in a.roots.read_text().split()];queue=deque(roots);seen=set();edges=[];missing=[];output=[]
    asset=a.out/'source';asset.mkdir()
    while queue:
        ident=queue.popleft()
        if ident in seen:continue
        seen.add(ident)
        if ident not in nodes:missing.append(f'{ident:08X}');continue
        node=nodes[ident]
        path=asset/f'{ident:08X}.json';path.write_text(json.dumps(tree(node,data),ensure_ascii=False,indent=2)+'\n',encoding='utf8')
        exact=asset/f'{ident:08X}.xml';exact.write_bytes(ET.tostring(node,encoding='utf8'))
        output.append(dict(id=f'{ident:08X}',kind=node.get('name'),typed_tree=pin(path),exact_XML=pin(exact)))
        for f in node.findall('.//field'):
            if f.get('name') not in REFERENCE_NAMES or f.get('type')!='tid':continue
            target=int(f.get('value'))
            if target==0:continue
            edges.append(dict(source=f'{ident:08X}',field=f.get('name'),offset=int(f.get('offset')),target=f'{target:08X}'))
            queue.append(target)
    globals_out=[]
    for name in ['BankHeader','PluginChunk','GlobalSettingsChunk','EnvSettingsChunk','CustomPlatformChunk']:
        node=xml.find(f'.//object[@name="{name}"]')
        if node is None:raise ValueError('Original initialization chunk missing:'+name)
        path=asset/(name+'.json');path.write_text(json.dumps(tree(node,data),ensure_ascii=False,indent=2)+'\n',encoding='utf8')
        exact=asset/(name+'.xml');exact.write_bytes(ET.tostring(node,encoding='utf8'))
        globals_out.append(dict(name=name,typed_tree=pin(path),exact_XML=pin(exact)))
    plugins=[]
    for ident in seen:
        if ident not in nodes:continue
        n=nodes[ident]
        if n.get('name') not in ('CAkFxCustom','CAkFxShareSet'):continue
        field=n.find('.//field[@name="fxID"]')
        plugins.append(dict(node=f'{ident:08X}',plugin_id=f'{int(field.get("value")):08X}',parser_label=field.get('valuefmt')))
    settings=xml.find('.//object[@name="GlobalSettingsChunk"]')
    defaults=[]
    for n in settings.findall('list[@name="pRTPCMgr"]/object'):
        key=int(n.find('field[@name="RTPC_ID"]').get('value'))
        val=n.find('field[@name="fValue"]');at=int(val.get('offset'))
        defaults.append(dict(id=f'{key:08X}',original_default_u32=f'{struct.unpack_from("<I",data,at)[0]:08X}',
            source_offset=at,typed_tree=tree(n,data)))
    default_path=asset/'original_RTPC_defaults.json';default_path.write_text(json.dumps(defaults,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    result=dict(item=2216698406,tool=pin(__file__),source_bank=pin(a.bank),identical_bootstrap_copy=pin(a.duplicate_bank),
        parsed_source=pin(a.xml),root_reference_list=pin(a.roots),roots=[f'{i:08X}'for i in roots],nodes=output,edges=edges,
        globals=globals_out,RTPC_defaults=pin(default_path),RTPC_default_count=len(defaults),DSP_plugins=plugins,
        missing_source_HIRC=missing,owned_bus_source_closure=not missing,
        current_scene_bus_overrides_and_game_parameter_writers_closed=False,original_DSP_runtime_translated=False,
        source_only=True,playlist_selected=False,formulas_evaluated=False,playback_executed=False,whole_skill_test_allowed=False,
        complete_skill=False,compiled=False,VM_run=False,GL_run=False,MC_run=False,registered=False)
    (a.out/'report.json').write_text(json.dumps(result,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    print(dict(roots=len(roots),nodes=len(output),kinds=dict(Counter(x['kind']for x in output)),RTPC_defaults=len(defaults),missing=missing,source_only=True))


if __name__=='__main__':main()
