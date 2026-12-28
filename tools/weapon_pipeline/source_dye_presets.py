"""Compile native Destiny shader items into reusable six-slot dye presets.

API translationBlock identifies a dye by art dye hash. The installed latest
Investment maps it to the scope tag; extract_dyes preserves that join, the full
21 float4s and both detail textures. No display-name or RGB matching is used.
"""
import argparse
import copy
import hashlib
import json
import math
import shutil
import urllib.request
from pathlib import Path

from shared_textures import image_content
from reticle_material import decode

SCHEMA='destiny_native_dye_v1'
CHANNELS={'Weapon1':1667433279,'Weapon2':1667433278,'Weapon3':1667433277}
FIELDS=['DetailDiffuseTransform','DetailNormalTransform','SpecAaTransform']+[
    p+s for p in ('Primary','Secondary') for s in ('AlbedoTint','EmissiveTintColorAndIntensityBias',
    'MaterialParams','MaterialAdvancedParams','RoughnessRemap','WornAlbedoTint','WearRemap',
    'WornRoughnessRemap','WornMaterialParameters')]

def read(p):return json.loads(Path(p).read_text(encoding='utf-8-sig'))
def write(p,value):
    p=Path(p);p.parent.mkdir(parents=True,exist_ok=True)
    p.write_text(json.dumps(value,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')

def catalog(definitions,manifest,output,localized=None):
    items=read(definitions);version=read(manifest);version=version.get('Response',version)
    zh=read(localized) if localized else {};rows=[]
    for key,item in items.items():
        if item.get('plug',{}).get('plugCategoryIdentifier')!='shader':continue
        block=item.get('translationBlock',{})
        custom=block.get('customDyes') or block.get('defaultDyes') or []
        if not all(any(d['channelHash']==channel for d in custom) for channel in CHANNELS.values()):continue
        dp=item['displayProperties'];local=zh.get(key,{}).get('displayProperties',dp)
        inventory=item.get('inventory',{});localized_inventory=zh.get(key,{}).get('inventory',inventory)
        rows.append(dict(hash=item['hash'],name=local.get('name',dp.get('name','')),english_name=dp.get('name',''),
                         icon=dp.get('icon'),description=local.get('description',''),translation_block=block,
                         rarity=inventory.get('tierType',0),rarity_name=localized_inventory.get('tierTypeName',''),
                         manifest_version=version['version']))
    rows.sort(key=lambda x:x['hash'])
    result=dict(schema=SCHEMA,kind='shader_catalog',manifest_version=version['version'],
                definition_sha256=hashlib.sha256(Path(definitions).read_bytes()).hexdigest(),items=rows)
    write(output,result);return result

ARMOR_CHANNELS={'ArmorPlate':662199250,'ArmorSuit':1367384683,'ArmorCloth':218592586}

def validate_rows(rows, *, preset=False):
    channels=sorted(x['channel'] for x in rows)
    allowed=[sorted(CHANNELS),sorted(CHANNELS|ARMOR_CHANNELS) if preset else sorted(ARMOR_CHANNELS)]
    if channels not in allowed:raise ValueError('Expected complete native channel groups')
    for row in rows:
        if set(row['fields'])!=set(FIELDS):raise ValueError('Unrecognized dye field layout')
        if not all(len(v)==4 and all(isinstance(n,(float,int)) and math.isfinite(n) for n in v) for v in row['fields'].values()):
            raise ValueError('Native dye fields must be finite float4 vectors')
        if len(row['textures'])!=2:raise ValueError('Dye requires original detail diffuse and detail normal textures')
        if not isinstance(row.get('locked'),bool):raise ValueError('Dye lock provenance is required; refresh source dyes')

def compile_icon(source,item,output):
    """Keep original Bungie bytes and publish a lossless decoded PNG, untinted."""
    icon=item['icon']
    if not icon.startswith('/common/destiny2_content/icons/'):raise ValueError('Expected API Bungie shader icon path')
    original=Path(source)/'icons'/Path(icon).name;original.parent.mkdir(parents=True,exist_ok=True)
    url='https://www.bungie.net'+icon
    if not original.exists():
        with urllib.request.urlopen(url,timeout=45) as response:body=response.read()
        original.write_bytes(body)
    image,digest=image_content(original)
    if max(image.size)>2048:raise ValueError('Original shader icon exceeds 2K budget')
    relative=f'../textures/by_content/{digest}.png';target=Path(output).parent/relative
    target.parent.mkdir(parents=True,exist_ok=True)
    if not target.exists():image.save(target,format='PNG',compress_level=9)
    if image_content(target)[1]!=digest:raise ValueError('Shared shader icon content conflicts')
    return dict(url=url,source_file=str(original),source_bytes_sha256=hashlib.sha256(original.read_bytes()).hexdigest(),
                content_sha256=digest,relative=relative,width=image.width,height=image.height,
                resource=f'destiny2_shared:textures/by_content/{digest}.png',conversion='Original decoded RGBA, lossless PNG; no tint, crop or scaling')

def compile_preset(source,item,output):
    source,output=Path(source),Path(output);evidence=read(source/'dye_source.json')
    if evidence['strategy']!='DESTINY2_LATEST' or evidence['mode']!='shader-dyes':raise ValueError('A latest shader-dyes extraction is required')
    if evidence['inventory_hash']!=item['hash']:raise ValueError('API and package shader identities differ')
    rows=read(source/'dyes.json');validate_rows(rows,preset=True);bindings=[]
    block=item['translation_block'];by_group={'DefaultDyes':'defaultDyes','CustomDyes':'customDyes','LockedDyes':'lockedDyes'}
    result=[]
    for original in rows:
        row=copy.deepcopy(original);binding=row['source_binding']
        matches=[d for d in block.get(by_group[binding['group']],[]) if d['channelHash']==(CHANNELS|ARMOR_CHANNELS)[row['channel']]]
        if len(matches)!=1 or matches[0]['dyeHash']!=binding['art_dye_hash']:
            raise ValueError('API art dye hash does not match latest native Investment: '+row['channel'])
        refs=[];paths=[]
        for ordinal,texture in enumerate(row['textures']):
            image,digest=image_content(source/'textures'/(texture+'.png'))
            if max(image.size)>2048:raise ValueError('Native dye detail texture exceeds 2K budget; convert explicitly before publishing')
            relative=Path('../textures/by_content')/(digest+'.png');target=output.parent/relative
            target.parent.mkdir(parents=True,exist_ok=True)
            if not target.exists():image.save(target,format='PNG',compress_level=9)
            if image_content(target)[1]!=digest:raise ValueError('Conflicting shared dye texture')
            source_texture=next((r for r in original.get('texture_sources',[]) if r['tag']==texture),{})
            paths.append(relative.as_posix());refs.append(dict(source_tag=texture,content_sha256=digest,
                role='detail_diffuse' if ordinal==0 else 'detail_normal',color_space='sRGB' if ordinal==0 else 'linear',
                source_format=source_texture.get('format'),source_srgb=source_texture.get('srgb'),width=image.width,height=image.height))
        row['source_texture_tags']=row['textures'];row['textures']=paths;row['texture_sources']=refs
        row['tfx']={}
        for name,stage in row.get('stages',{}).items():
            program=decode(dict(stage,tfx_bytecode=stage['bytecode']))
            if program['status']!='decoded':raise ValueError('Unsupported native dye TFX: '+program.get('reason','unknown'))
            # Scope output indices address the original 21 float4 rows. Keep
            # expressions and raw bytes; animation is evaluated at runtime.
            for index,operation in program['outputs'].items():
                if name!='Pixel' or not 0<=int(index)<len(FIELDS):raise ValueError('Unmapped native dye scope output')
                operation['field']=FIELDS[int(index)]
            row['tfx'][name]=program
        result.append(row);bindings.append(binding)
    icon_source=compile_icon(source,item,output)
    value=dict(schema=SCHEMA,kind='shader_preset',inventory_hash=item['hash'],name=item['name'],english_name=item['english_name'],
        icon=item['icon'],icon_resource=icon_source['resource'],description=item.get('description',''),
        rarity=item.get('rarity',0),rarity_name=item.get('rarity_name',''),icon_source=icon_source,
        manifest_version=item['manifest_version'],dyes=result,
        source=dict(strategy=evidence['strategy'],inventory_tag=evidence['inventory_tag'],bindings=bindings,
                    game_directory=evidence.get('game'),
                    dye_source_sha256=hashlib.sha256((source/'dye_source.json').read_bytes()).hexdigest()),
        contract=dict(slot_order=['Weapon1.Primary','Weapon1.Secondary','Weapon2.Primary','Weapon2.Secondary','Weapon3.Primary','Weapon3.Secondary'],
            texture_paths='relative to this JSON; decoded-content-addressed and shared across presets',
            color_space='native linear float4 parameters; detail diffuse sRGB, detail normals linear',
            precedence='weapon LockedDyes remain authoritative; shader replaces only unlocked channels',
            preserve='wear, detail UV transforms, roughness, material parameters, emissive tint, advanced material parameters'))
    if len(rows)==6:
        value['contract']['armor_slot_order']=[ch+'.'+part for ch in ARMOR_CHANNELS for part in ('Primary','Secondary')]
        value['contract']['precedence']='LockedDyes > matching shader override > default, within the item family'
    write(output,value);return value

def install(preset,resource_root):
    """Publish one preset and exactly its immutable texture dependencies."""
    preset=Path(preset);data=read(preset);validate_rows(data['dyes'],preset=True)
    if data['schema']!=SCHEMA or data['kind']!='shader_preset':raise ValueError('Not a native shader preset')
    # Production presets carry the original game directory. Refresh named
    # globals per installed package snapshot, never reuse a remembered LUT tag.
    # Offline test fixtures deliberately omit this external source dependency.
    globals_receipt=None
    if data.get('source',{}).get('game_directory'):
        from source_render_globals import ensure as ensure_render_globals
        globals_receipt=ensure_render_globals(resource_root,data['source']['game_directory'])
    base=Path(resource_root)/'assets/destiny2_shared';target=base/'shaders'/f"{int(data['inventory_hash'])}.json"
    images={}
    dependencies=[(relative,proof) for row in data['dyes'] for relative,proof in zip(row['textures'],row['texture_sources'])]
    if 'icon_source' in data:dependencies.append((data['icon_source']['relative'],data['icon_source']))
    for relative,proof in dependencies:
            digest=proof['content_sha256'];expected=f'../textures/by_content/{digest}.png'
            if relative!=expected or len(digest)!=64 or any(c not in '0123456789abcdef' for c in digest):raise ValueError('Invalid shared texture reference')
            source=preset.parent/relative;image,actual=image_content(source)
            if actual!=digest or max(image.size)>2048:raise ValueError('Invalid native dye texture content or size')
            destination=target.parent/relative
            if destination.exists():
                if image_content(destination)[1]!=digest:raise ValueError('Installed shared content conflicts')
            else:
                destination.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(source,destination)
            images[digest]=dict(path=str(destination.resolve()),width=image.width,height=image.height)
    write(target,data)
    return dict(inventory_hash=data['inventory_hash'],name=data['name'],preset=str(target),
                preset_sha256=hashlib.sha256(target.read_bytes()).hexdigest(),textures=list(images.values()),
                source=data['source'],shared_render_globals=globals_receipt,
                dynamic_channels=[r['channel'] for r in data['dyes'] if any(v['outputs'] for v in r.get('tfx',{}).values())])

def resolve(defaults,preset):
    """Resolve without touching authored weapon files or mutating either input."""
    validate_rows(defaults);validate_rows(preset['dyes'],preset=True)
    if preset['schema']!=SCHEMA:raise ValueError('Unsupported source dye preset')
    replacements={r['channel']:r for r in preset['dyes']}
    return [copy.deepcopy(row if row['locked'] else replacements.get(row['channel'],row)) for row in defaults]

def main():
    p=argparse.ArgumentParser(description=__doc__);sub=p.add_subparsers(dest='command',required=True)
    c=sub.add_parser('catalog');c.add_argument('--definitions',type=Path,required=True);c.add_argument('--manifest',type=Path,required=True);c.add_argument('--localized',type=Path);c.add_argument('--output',type=Path,required=True)
    c=sub.add_parser('compile');c.add_argument('--source',type=Path,required=True);c.add_argument('--catalog',type=Path,required=True);c.add_argument('--hash',type=int,required=True);c.add_argument('--output',type=Path,required=True)
    c=sub.add_parser('resolve');c.add_argument('--defaults',type=Path,required=True);c.add_argument('--preset',type=Path,required=True);c.add_argument('--output',type=Path,required=True)
    c=sub.add_parser('install');c.add_argument('--preset',type=Path,required=True);c.add_argument('--resources',type=Path,required=True);c.add_argument('--receipt',type=Path,required=True)
    a=p.parse_args()
    if a.command=='catalog':print('SHADER_CATALOG',len(catalog(a.definitions,a.manifest,a.output,a.localized)['items']))
    elif a.command=='compile':
        item=next(v for v in read(a.catalog)['items'] if v['hash']==a.hash)
        print('SHADER_PRESET',compile_preset(a.source,item,a.output)['inventory_hash'])
    elif a.command=='install':write(a.receipt,install(a.preset,a.resources))
    else:write(a.output,dict(schema=SCHEMA,dyes=resolve(read(a.defaults),read(a.preset))))

if __name__=='__main__':main()
