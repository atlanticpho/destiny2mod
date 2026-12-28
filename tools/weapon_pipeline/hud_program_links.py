"""Discover typed weapon program overrides; state/HUD semantics remain unresolved.

Latest source evidence: 80802CF4 defaults +270/+288, or the selected
8080B773 content row +200/+218 -> 8080325A +18 -> 80803BC8.
Charm calls this component PatternAudioUnnamed, but it also owns graphics.
The two slots are NOT labelled hip/sprint without consumer evidence.
"""
import argparse
import struct
import subprocess
from pathlib import Path
from source_motion import component_body,read,write,sha
from inspect_clips import array


def reference(data,at,field):
    if at+16>len(data):raise ValueError('Truncated program override')
    direct,flags,key=struct.unpack_from('<IIQ',data,at)
    if flags!=1 or key!=0:raise ValueError('Unsupported program reference encoding')
    return dict(field=field,offset=at,target=None if direct==0xffffffff else f'{direct:08X}',
                status='absent' if direct==0xffffffff else 'reference_present')


def overrides(data):
    body,schema=component_body(data)
    if schema!=0x80802cf4:return []
    result=[]
    for relative in (0x270,0x288):
        at=body+relative
        result.append(reference(data,at,f'field_{relative:03X}'))
    return result


def content_overrides(data,content_group):
    body,schema=component_body(data)
    if schema!=0x80802cf4 or not content_group:return dict(status='not_requested',links=[])
    rows=array(data,body+0x318,0x2a8)
    if rows and struct.unpack_from('<I',data,rows[0]-8)[0]!=0x8080b773:
        raise ValueError('Unknown content-group row schema')
    selected=[at for at in rows if struct.unpack_from('<I',data,at+0x10)[0]==int(content_group,16)]
    if len(selected)>1:raise ValueError('Ambiguous content-group rows')
    if not selected:return dict(status='no_matching_row',links=[])
    at=selected[0]
    return dict(status='matched',row_offset=at,row_schema='8080B773',content_group=content_group,
                links=[reference(data,at+relative,f'field_{relative:03X}') for relative in (0x200,0x218)])


def wrapper(data):
    if len(data)<32 or struct.unpack_from('<Q',data)[0]!=len(data):raise ValueError('Invalid program wrapper')
    target=struct.unpack_from('<I',data,24)[0]
    if target==0xffffffff:raise ValueError('Empty program wrapper')
    return f'{target:08X}'


def checked_raw(source,tag,expected):
    file=Path(source)/'raw'/f'{tag}.bin';meta=file.with_suffix('.json')
    if not file.exists() or not meta.exists():return None
    data=file.read_bytes();info=read(meta)
    if info['metadata']['Reference']['Hash32']!=expected:raise ValueError(f'Unknown schema for {tag}')
    if info['sha256'].lower()!=sha(data):raise ValueError(f'Resource digest changed: {tag}')
    if len(data)<8 or struct.unpack_from('<Q',data)[0]!=len(data):raise ValueError(f'Invalid resource size: {tag}')
    return data


def typed_array(data,offset,width,schema):
    rows=array(data,offset,width)
    if rows and struct.unpack_from('<I',data,rows[0]-8)[0]!=schema:
        raise ValueError(f'Unknown array schema at {offset:#x}')
    return rows


def image_texture_references(data):
    """Decode both observed 80803ECF image variants, preserving source offsets.

    Variant/pixel table pairs are ED0/ED4 and ED2/ED5. The format does not
    establish which gameplay state displays the image.
    """
    if len(data)<0x30 or struct.unpack_from('<Q',data)[0]!=len(data):
        raise ValueError('Invalid image container length')
    header_rows=array(data,0x20,1)
    if not header_rows:return []
    variant_schema=struct.unpack_from('<I',data,header_rows[0]-8)[0]
    layout={0x80803ed0:(32,0x80803ed4),0x80803ed2:(16,0x80803ed5)}.get(variant_schema)
    if layout is None:
        raise ValueError(f'Unsupported image variant schema {variant_schema:08X}')
    variant_stride,pixel_schema=layout
    rows=typed_array(data,0x20,variant_stride,variant_schema)
    return [dict(tag=f'{struct.unpack_from("<I",data,pixel)[0]:08X}',offset=pixel)
            for variant in rows for pixel in typed_array(data,variant,4,pixel_schema)
            if struct.unpack_from('<I',data,pixel)[0]!=0xffffffff]


def graphic_program(source,tag):
    from hud_graphics import expressions
    from hud_primitives import primitives
    data=checked_raw(source,tag,0x80803bc8)
    if data is None:return dict(tag=tag,status='not_extracted',required_tags=[tag])
    layers=[];missing=set()
    for offset,width,schema in ((0x10,72,0x80803bd8),(0x20,56,0x80803bd7)):
        for i,at in enumerate(typed_array(data,offset,width,schema)):
            target=struct.unpack_from('<I',data,at+0x18)[0]
            layer=dict(table_offset=offset,index=i,offset=at,schema=f'{schema:08X}',
                       raw_words=[f'{v:08X}' for (v,) in struct.iter_unpack('<I',data[at:at+width])],
                       image_container=None if target==0xffffffff else f'{target:08X}')
            if target!=0xffffffff:
                image=checked_raw(source,f'{target:08X}',0x80803ecf)
                layer['image_reference_offset']=at+0x18
                if image is None:missing.add(f'{target:08X}')
                else:
                    layer['image_sha256']=sha(image)
                    layer['textures']=image_texture_references(image)
            layers.append(layer)
    # Table headers remain available alongside the decoded scalar expressions.
    tables=[]
    for offset in (0x30,0x40,0x50,0x60):
        rows=array(data,offset,1)
        tables.append(dict(header_offset=offset,count=len(rows),data_offset=rows[0] if rows else None,
                           schema=f'{struct.unpack_from("<I",data,rows[0]-8)[0]:08X}' if rows else None))
    decoded_expressions=expressions(data)
    try:
        bindings=dict(status='decoded',**primitives(data,len(decoded_expressions)))
    except ValueError as error:
        bindings=dict(status='unsupported',reason=str(error),downstream_draw_semantics_verified=False)
    return dict(tag=tag,status='structure_decoded',source_sha256=sha(data),layers=layers,tables=tables,
                reference_extent=struct.unpack_from('<H',data,8)[0],expressions=decoded_expressions,
                primitive_bindings=bindings,
                required_tags=sorted(missing),render_semantics_verified=False)


def attach_shared_textures(report,source,shared_root):
    """Import source pixels once; never bake usage, state or tint into the image."""
    from shared_textures import import_texture
    for program in report['graphics_programs']:
        for layer in program.get('layers',[]):
            for texture in layer.get('textures',[]):
                png=Path(source)/'textures'/f"{texture['tag']}.png"
                if png.exists():texture['shared']=import_texture(png,shared_root)
                else:texture['pixel_status']='not_extracted'


def discover(source,item):
    source=Path(source);found=[];selections=[];programs={};definitions=[];type_requirements=set()
    for tag in item.get('resources',item.get('components',[])):
        file=source/'raw'/f'{tag}.bin'
        if not file.exists():continue
        data=file.read_bytes();body,schema=component_body(data)
        links=[dict(scope='component_default',**x) for x in overrides(data)]
        if links:
            selection=content_overrides(data,item.get('content_group'))
            selections.append(dict(component=tag,**{k:v for k,v in selection.items() if k!='links'}))
            links.extend(dict(scope='content_group',content_group=item['content_group'],
                              row_offset=selection['row_offset'],**x) for x in selection['links'])
        # Latest built-in schemas occupy 8080xxxx. Larger hashes reference
        # package-owned BScript types, whose member offsets can differ by class.
        if 0x80810000<=schema<0x82000000:
            type_tag=f'{schema:08X}';type_data=checked_raw(source,type_tag,0x80800000)
            if type_data is None:type_requirements.add(type_tag)
            else:
                from source_named_fields import decode_class,hud_fields,weapon_curves
                try:definition=decode_class(type_data)
                except ValueError as error:
                    definitions.append(dict(component=tag,type_tag=type_tag,status='unsupported_type',reason=str(error)))
                    continue
                fields=hud_fields(definition)
                if fields:
                    if body+definition['instance_size']>len(data):raise ValueError('Declared weapon instance outside component')
                    definitions.append(dict(component=tag,type_tag=type_tag,type_sha256=sha(type_data),
                        name=definition['name'],body_offset=body,fields=fields,
                        curve_owners=weapon_curves(data,body,definition)))
                    for field in fields:
                        # BScript tag member: reserved qword, then a Tag64.
                        at=body+field['offset']
                        if struct.unpack_from('<Q',data,at)[0]:raise ValueError('Unsupported BScript HUD reference header')
                        links.append(dict(scope='weapon_definition',declared_member=field,
                            semantic_source='original_bscript_field_name',
                            **reference(data,at+8,field['name'])))
        for link in links:
            record=dict(component=tag,component_schema=f'{schema:08X}',source_sha256=sha(data),**link)
            if link['target']:
                record['status']='referenced_wrapper_not_extracted'
                raw=checked_raw(source,link['target'],0x8080325a)
                if raw is not None:
                    from hud_settings import decode_wrapper
                    settings=decode_wrapper(raw);program=settings['program']
                    record.update(status='wrapper_decoded',program=program,program_schema_expected='80803BC8',
                                  wrapper_sha256=sha(raw),program_reference_offset=24,
                                  settings=settings,property_semantics='hud_property_overrides',
                                  native_merge_profile='sk2999',latest_merge_verified=False,
                                  flags=[dict(offset=at,input_id=struct.unpack_from('<H',raw,at)[0],
                                              raw_value=struct.unpack_from('<H',raw,at+2)[0])
                                         for at in typed_array(raw,8,4,0x80805b30)])
                    if program is not None:programs[program]=graphic_program(source,program)
            found.append(record)
    required=type_requirements|{x['target'] for x in found if x['status']=='referenced_wrapper_not_extracted'}
    for program in programs.values():required.update(program['required_tags'])
    return dict(schema=3,inventory_hash=item.get('inventory_hash',item.get('inventory')),pattern=item['pattern'],
        content_group=item.get('content_group'),content_selection=selections,program_overrides=found,
        named_weapon_definitions=definitions,
        graphics_programs=list(programs.values()),required_tags=sorted(required),
        state_binding_verified=False,texture_binding_verified=False,
        note='Named weapon hud_state/hud_state_ironsights members and content-row graphics references are decoded. Full slot-to-state consumers, '
             'null/default inheritance and layer drawing remain unresolved. Supported scalar expressions are decoded '
             'with explicit input hashes; no hip/sprint assignment is inferred.')


def export_reports(source,items,extract=None):
    """Follow type -> member -> wrapper -> graphics -> image dependencies.

    extract(tags) writes validated raw bytes and metadata into source/raw.
    Unavailable tags remain required; they are never treated as absent states.
    """
    attempted=set()
    for _ in range(8):
        reports=[discover(source,item) for item in items]
        from hud_input_contract import extract as input_contract
        contract=input_contract(source)
        for report in reports:
            report['mc_input_contract']=contract
            report['required_tags']=sorted(set(report['required_tags'])|set(contract['required_tags']))
        missing={t for r in reports for t in r['required_tags']}-attempted
        if not missing or extract is None:return reports
        attempted.update(missing);extract(sorted(missing))
    reports=[discover(source,item) for item in items]
    contract=input_contract(source)
    for report in reports:
        report['mc_input_contract']=contract
        report['required_tags']=sorted(set(report['required_tags'])|set(contract['required_tags']))
    return reports


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root',type=Path)
    p.add_argument('--source-only',action='store_true',help='Root is an extracted source catalog; supports multiple inventories')
    p.add_argument('--shared-textures',type=Path,help='Import available source/textures PNGs into the shared content store')
    p.add_argument('--output',type=Path)
    p.add_argument('--extract-missing',action='store_true')
    p.add_argument('--game',default='E:/SteamLibrary/steamapps/common/Destiny 2')
    p.add_argument('--charm',default='D:/download/Charm_Latest')
    p.add_argument('--powershell',default='pwsh');a=p.parse_args()
    source=a.root if a.source_only else a.root/'source'
    def extract(tags):
        listing=source/'hud_required_tags.txt';listing.write_text('\n'.join(tags)+'\n',encoding='utf-8')
        subprocess.run([a.powershell,'-NoProfile','-File',str(Path(__file__).with_name('charm_bridge.ps1')),
            '-Action','tags','-TagList',str(listing),'-OutputDirectory',str(source),
            '-GameDirectory',a.game,'-CharmDirectory',a.charm],check=True)
    items=read(source/'catalog.json')['items'];reports=export_reports(source,items,extract if a.extract_missing else None)
    if a.extract_missing:
        textures=sorted({t['tag'] for r in reports for g in r['graphics_programs'] for layer in g.get('layers',[]) for t in layer.get('textures',[])})
        if textures:
            listing=source/'hud_texture_tags.txt';listing.write_text('\n'.join(textures)+'\n',encoding='utf-8')
            subprocess.run([a.powershell,'-NoProfile','-File',str(Path(__file__).with_name('charm_bridge.ps1')),
                '-Action','hud-textures','-TagList',str(listing),'-OutputDirectory',str(source),
                '-GameDirectory',a.game,'-CharmDirectory',a.charm],check=True)
    if a.shared_textures:
        for report in reports:attach_shared_textures(report,source,a.shared_textures)
    if not a.source_only and len(reports)!=1:raise ValueError('One inventory required')
    report=dict(schema=3,items=reports,required_tags=sorted({t for r in reports for t in r['required_tags']})) if a.source_only else reports[0]
    output=a.output or a.root/('hud_program_links.json' if a.source_only else 'converted/hud_program_links.json')
    write(output,report)
    print(dict(inventories=len(reports),programs=len({g['tag'] for r in reports for g in r['graphics_programs']}),output=str(output),state_binding_verified=False))
