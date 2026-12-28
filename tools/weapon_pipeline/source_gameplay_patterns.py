"""Select the authored stat group through inventory -> sandbox pattern.

The latest pattern row has distinct content-group (+0x10) and stat translation
group (+0x14) identities. The content-group component's +0x30 animation/category
token is not a substitute, even when its hash happens to match a stat group.
"""
import struct
import subprocess
from pathlib import Path
from inspect_clips import array
from source_motion import read, sha


def decode(data, global_id, content_group):
    if len(data)<48 or struct.unpack_from('<Q',data)[0]!=len(data):
        raise ValueError('Invalid sandbox pattern table length')
    rows=array(data,8,48)
    if not rows or struct.unpack_from('<I',data,rows[0]-8)[0]!=0x808052AE:
        raise ValueError('Unsupported sandbox pattern row schema')
    matches=[p for p in rows if struct.unpack_from('<I',data,p+4)[0]==int(global_id,16)]
    if len(matches)!=1:raise ValueError('Missing or ambiguous inventory sandbox pattern')
    at=matches[0];pattern,key=struct.unpack_from('<2I',data,at)
    content,group=struct.unpack_from('<2I',data,at+0x10)
    if content!=int(content_group,16):raise ValueError('Sandbox pattern content identity mismatch')
    if group in (0,0xffffffff,0x811c9dc5):raise ValueError('Sandbox pattern has no translation group')
    return dict(row_offset=at,row_schema='808052AE',pattern_hash=f'{pattern:08X}',
        pattern_global_id=f'{key:08X}',content_group=f'{content:08X}',
        translation_group=f'{group:08X}',translation_group_offset=at+0x14)


def inspect(root,item,catalog,*,source_directory=None):
    folder=Path(source_directory) if source_directory is not None else Path(root)/'source/gameplay_patterns'
    path=folder/'manifest.json'
    if not path.exists():return dict(status='missing',reason='Native inventory sandbox pattern not extracted')
    manifest=read(path)
    if manifest.get('schema')!=1 or manifest.get('strategy')!='DESTINY2_LATEST':
        raise ValueError('Unsupported gameplay pattern manifest')
    if catalog['inventory_hash']!=item['hash']:raise ValueError('Pattern catalog inventory mismatch')
    matches=[w for w in manifest['weapons'] if w['inventory_hash']==item['hash']]
    if len(matches)!=1:raise ValueError('Native gameplay pattern inventory selection is stale')
    weapon=matches[0]
    if weapon['inventory_tag']!=catalog['inventory_tag'] or weapon['content_group']!=catalog['content_group']:
        raise ValueError('Native gameplay pattern does not match weapon catalog')
    inv=(folder/'raw'/(weapon['inventory_tag']+'.bin')).read_bytes()
    if sha(inv)!=weapon['inventory_sha256'].lower():raise ValueError('Pattern inventory SHA mismatch')
    table=manifest['pattern_table'];data=(folder/'raw'/(table['tag']+'.bin')).read_bytes()
    if table['row_schema']!='808052AE' or sha(data)!=table['sha256'].lower():
        raise ValueError('Pattern table schema or SHA mismatch')
    row=decode(data,weapon['pattern_global_id'],weapon['content_group'])
    return dict(status='decoded',inventory_hash=item['hash'],inventory_tag=weapon['inventory_tag'],
        inventory_sha256=sha(inv),identity_resolver=manifest['identity_resolver'],
        table_tag=table['tag'],source_sha256=sha(data),**row)


def ensure_source(root,item,game,charm,powershell):
    folder=Path(root)/'source/gameplay_patterns';folder.mkdir(parents=True,exist_ok=True)
    catalog=read(Path(root)/'source/catalog.json')['items'][0]
    if (folder/'manifest.json').exists():
        inspect(root,item,catalog);return
    request=folder/'requested.txt';request.write_text(str(item['hash'])+'\n',encoding='ascii')
    subprocess.run([powershell,'-NoProfile','-File',str(Path(__file__).with_name('charm_bridge.ps1')),
        '-Action','gameplay-patterns','-TagList',str(request),'-OutputDirectory',str(folder),
        '-GameDirectory',game,'-CharmDirectory',charm],check=True)
    inspect(root,item,catalog)
