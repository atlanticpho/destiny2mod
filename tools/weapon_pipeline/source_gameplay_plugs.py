"""Inventory plug -> typed native perk row -> sandbox perk identity.

The remaining row payload is retained as unknown. The second map integer is
the damage-type index consumed by Charm's InventoryItem.GetItemDamageTypeIndex,
not an executable perk assignment. This
is a reference decoder, not a reconstruction of gameplay effects or eligibility.
"""
import struct
import subprocess
from pathlib import Path
from source_motion import read,write,sha
from inspect_clips import array


def selected(item):
    return sorted({int(s['initial']) for s in item.get('sockets',[]) if s.get('initial')})


def checked_array(data,at,width,schema):
    rows=array(data,at,width)
    if rows and struct.unpack_from('<I',data,rows[0]-8)[0]!=schema:
        raise ValueError('Unexpected native gameplay plug array schema')
    return rows


def decode(data,at,table):
    if len(data)<8 or struct.unpack_from('<Q',data)[0]!=len(data):raise ValueError('Invalid native inventory size')
    if at<4 or at+32>len(data) or struct.unpack_from('<I',data,at-4)[0]!=0x80807381:
        raise ValueError('Invalid native stats/perks pointer')
    if struct.unpack_from('<Q',table)[0]!=len(table):raise ValueError('Invalid native sandbox map size')
    entries=checked_array(table,8,12,0x808076AE)
    result=[]
    for p in checked_array(data,at+16,32,0x80807387):
        index=struct.unpack_from('<i',data,p)[0]
        if not 0<=index<len(entries):raise ValueError('Native sandbox perk index out of bounds')
        target=entries[index];key,damage_type_index,flags=struct.unpack_from('<IiI',table,target)
        result.append(dict(perk_index=index,inventory_row_offset=p,sandbox_hash=key,
            sandbox_row_offset=target,damage_type_index=damage_type_index,map_flags=flags,
            unresolved_inventory_payload=data[p+4:p+32].hex(),runtime_effect_verified=False))
    return result


def inspect(root,item):
    folder=Path(root)/'source/gameplay_plugs';manifest_path=folder/'manifest.json'
    if not manifest_path.exists():return dict(status='missing',runtime_effects_installed=False,plugs=[])
    manifest=read(manifest_path);raw=folder/'raw'
    def payload(row):
        data=(raw/(row['tag']+'.bin')).read_bytes()
        if sha(data)!=row['sha256'].lower():raise ValueError('Native gameplay plug SHA mismatch')
        return data
    if manifest['schema']!=1 or manifest['strategy']!='DESTINY2_LATEST':raise ValueError('Unsupported gameplay plug manifest')
    expected=selected(item)
    actual=[p['inventory_hash'] for p in manifest['plugs']]
    if len(set(actual))!=len(actual) or sorted(actual)!=expected:raise ValueError('Native gameplay plug selection is stale')
    table=payload(manifest['sandbox_perk_map']);rows=[]
    for p in manifest['plugs']:
        if (p['stats_perks_offset'] is None)!=(p['stats_perks_schema'] is None):raise ValueError('Inconsistent missing plug pointer')
        if p['stats_perks_schema'] not in ('80807381',None):raise ValueError('Unsupported native plug metadata')
        data=payload(p)
        rows.append(dict(**p,sockets=[s['index'] for s in item['sockets'] if s.get('initial')==p['inventory_hash']],
            perks=decode(data,p['stats_perks_offset'],table) if p['stats_perks_offset'] is not None else []))
    return dict(status='references_decoded',sandbox_perk_map=manifest['sandbox_perk_map'],plugs=rows,
        reference_kind='inventory metadata; not an executable effect binding',
        runtime_effects_installed=False,remaining='Native eligibility and effect consumers are not decoded')


def ensure_source(root,item,game,charm,powershell):
    folder=Path(root)/'source/gameplay_plugs';folder.mkdir(parents=True,exist_ok=True)
    existing=folder/'manifest.json'
    if existing.exists():
        manifest=read(existing)
        if sorted(p['inventory_hash'] for p in manifest['plugs'])==selected(item):
            inspect(root,item);return
    request=folder/'requested.txt';request.write_text('\n'.join(map(str,selected(item)))+'\n',encoding='ascii')
    if not selected(item):return
    subprocess.run([powershell,'-NoProfile','-File',str(Path(__file__).with_name('charm_bridge.ps1')),
        '-Action','gameplay-plugs','-TagList',str(request),'-OutputDirectory',str(folder),
        '-GameDirectory',game,'-CharmDirectory',charm],check=True)
    inspect(root,item)
