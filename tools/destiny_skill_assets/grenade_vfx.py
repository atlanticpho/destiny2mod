"""Export build-86657 FX sequence records, preserving offsets and unresolved semantics.

This is an extraction tool, not an approximation renderer. No runtime asset is
installed until the grenade binding, particle simulation and screen passes are
resolved. The old build includes a 16-byte object prefix absent from newer schemas.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import collections
import hashlib
import json
import math
from pathlib import Path
import sqlite3
import struct

from catalog import DEFAULT_OUT, ROOT

OUT = _project_path(ROOT / 'art/abilities/d2_grenades_86657')
SELECTED = ('80EF1C70','80EF1D2E','80EF1DA0','80EF1DA3','80EF1DAB')
PULSE_OWNED = ('80BC051F','80BC0557','80BC0691','80BC0805','80BC3E63','80F2F52E','80F2F531','80F2F634')


def u32(b, o):
    return struct.unpack_from('<I', b, o)[0]


def ptr(b, o):
    value = o + struct.unpack_from('<q', b, o)[0]
    if not 0 <= value < len(b):
        raise ValueError(f'Invalid pointer at {o:#x}: {value:#x}')
    return value


def array(b, o, stride, element_class):
    count = struct.unpack_from('<Q', b, o)[0]
    if count == 0:
        return []
    head = ptr(b, o + 8)
    if (count > 100000 or head < 4 or head + 16 + count * stride > len(b)
            or u32(b, head - 4) != 0x80809FBD
            or struct.unpack_from('<Q', b, head)[0] != count
            or u32(b, head + 8) != element_class):
        raise ValueError(f'Invalid array at {o:#x}')
    return range(head + 16, head + 16 + count * stride, stride)


def write(path, data):
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')


def prepare(out=OUT, source=DEFAULT_OUT):
    out.mkdir(parents=True,exist_ok=True)
    db=sqlite3.connect(f'file:{(source/"package_index.sqlite3").as_posix()}?mode=ro',uri=True)
    tags={f'{h:08X}' for h, in db.execute("SELECT hash FROM entries WHERE package LIKE '%fx_%' AND class IN (0x80809C36,0x80809C0F)")}
    for tag in SELECTED+PULSE_OWNED:
        if db.execute('SELECT class FROM entries WHERE hash=?',(int(tag,16),)).fetchone()!=(0x80809C36,):
            raise ValueError(f'Selected resource does not match build 86657: {tag}')
        tags.add(tag)
    (out/'plan_fx_resources.txt').write_text('\n'.join(sorted(tags))+'\n',encoding='ascii')
    print(json.dumps(dict(extract_resources=len(tags))))
    return 0


def select(out=OUT, source=DEFAULT_OUT):
    graphs=json.loads((out/'sequences.json').read_text())
    selected=[g for g in graphs if g['tag'] in SELECTED]
    if len(selected)!=len(SELECTED):raise ValueError('Selected sequences are incomplete')
    tags={p['tag'] for g in selected for n in g['work'] for p in n['particle_systems'] if not p['empty']}
    tags.update(n['screen_effect']['tag'] for g in selected for n in g['work'] if 'screen_effect' in n)
    write(out/'selected_sequences.json',selected)
    (out/'plan_selected_dependencies.txt').write_text('\n'.join(sorted(tags))+'\n',encoding='ascii')
    print(json.dumps(dict(selected_sequences=len(selected),dependency_roots=len(tags))))
    return 0


def sequence(tag, b, metadata):
    """Read the observed 84D7/84E9 component pair, never a generic word scan."""
    if len(b) < 32 or len(b) != u32(b, 0):
        raise ValueError('Resource length mismatch')
    instance, definition = ptr(b, 16), ptr(b, 24)
    if u32(b, instance - 4) != 0x808084D7:
        return None
    if (u32(b, definition + 4) != 0x808084D7 or u32(b, definition - 4) != 0x808084E9
            or u32(b, definition) != int(tag, 16)):
        raise ValueError('Unexpected sequence definition prefix')
    result = dict(tag=tag, sha256=hashlib.sha256(b).hexdigest(), bytes=len(b),
                  source=metadata, definition_offset=definition,
                  grenade_binding_verified=False, runtime_ready=False, flow=[], work=[])
    for group, relative in [('flow', 0x158), ('work', 0x168)]:
        for index, row in enumerate(array(b, definition + relative, 24, 0x808093E6)):
            if u32(b, row) != int(tag, 16) or u32(b, row + 4) != 0x808093E5:
                raise ValueError('Unexpected node record prefix')
            node = ptr(b, row + 16)
            if u32(b, node) != int(tag, 16):
                raise ValueError('Unexpected node owner')
            cls = u32(b, node + 4)
            base = node + 16
            start, unknown, duration = struct.unpack_from('<3f', b, base + 16)
            if not all(math.isfinite(v) for v in (start, unknown, duration)):
                raise ValueError('Non-finite node times')
            entry = dict(index=index, record_offset=row, node_offset=node,
                         node_class=f'{cls:08X}', name_hash=f'{u32(b, base):08X}',
                         start_seconds=start, duration_seconds=duration,
                         unknown_time_field=unknown, particle_systems=[])
            # Typed child arrays are accepted only inside this node's fixed prefix.
            entry['children'] = []
            for field in range(node+0x30, min(node+0x68,len(b)-16),8):
                try:
                    children=array(b,field,4,0x808093FB)
                except (ValueError,struct.error):
                    continue
                if children:
                    entry['children_field_offset']=field
                    entry['children']=[dict(kind=struct.unpack_from('<H',b,c)[0],
                                            index=struct.unpack_from('<H',b,c+2)[0]) for c in children]
                    break
            # The inline particle list has a typed header and actual package-class validation below.
            if cls == 0x80806CC5:
                for particle in array(b, node + 0x40, 24, 0x80806CC8):
                    h=u32(b,particle+16)
                    entry['particle_systems'].append(dict(offset=particle+16,
                                                         tag=f'{h:08X}',empty=h in (0,0xffffffff)))
            if cls == 0x808093C1:
                entry['screen_effect'] = dict(offset=node+0x44,tag=f'{u32(b,node+0x44):08X}')
            result[group].append(entry)
    for node in result['flow']+result['work']:
        for child in node['children']:
            if child['kind'] not in (0,1) or child['index']>=len(result['flow' if child['kind']==0 else 'work']):
                raise ValueError('Child reference outside sequence')
    return result


def export_sequences(out=OUT, source=DEFAULT_OUT):
    out.mkdir(parents=True, exist_ok=True)
    db = sqlite3.connect(f'file:{(source / "package_index.sqlite3").as_posix()}?mode=ro', uri=True)
    graphs, errors, classes, particles, screens = [], [], collections.Counter(), set(), set()
    for path in sorted((out / 'raw').glob('*.bin')):
        row = db.execute('SELECT class,package,size FROM entries WHERE hash=?', (int(path.stem,16),)).fetchone()
        if not row or row[0] != 0x80809C36:
            continue
        try:
            graph = sequence(path.stem, path.read_bytes(), dict(package=row[1], package_entry_class=f'{row[0]:08X}'))
            if graph is None:
                continue
            for node in graph['flow'] + graph['work']:
                classes[node['node_class']] += 1
                for p in node['particle_systems']:
                    if p['empty']:
                        continue
                    entry = db.execute('SELECT class FROM entries WHERE hash=?', (int(p['tag'],16),)).fetchone()
                    if entry != (0x80806E28,):
                        raise ValueError(f'Particle reference has unexpected class: {p}')
                    particles.add(p['tag'])
                if screen:=node.get('screen_effect'):
                    entry=db.execute('SELECT class FROM entries WHERE hash=?',(int(screen['tag'],16),)).fetchone()
                    if entry != (0x8080707E,):
                        raise ValueError(f'Screen reference has unexpected class: {screen}')
                    screens.add(screen['tag'])
            graphs.append(graph)
        except (ValueError, struct.error) as exc:
            errors.append(dict(tag=path.stem, error=str(exc)))
    write(out/'sequences.json', graphs)
    write(out/'sequence_errors.json', errors)
    summary = dict(sequence_count=len(graphs), node_classes=classes, particle_system_count=len(particles), screen_resource_count=len(screens),
                   errors=len(errors), grenade_bindings_verified=0, screen_logic_ported=False,
                   runtime_installed=False)
    write(out/'sequence_summary.json', summary)
    (out/'plan_particle_systems.txt').write_text('\n'.join(sorted(particles))+'\n', encoding='ascii')
    (out/'plan_screen_resources.txt').write_text('\n'.join(sorted(screens))+'\n', encoding='ascii')
    print(json.dumps(summary, indent=2))
    return 1 if errors else 0


def dependencies(out=OUT, source=DEFAULT_OUT):
    """One pass over selected dependencies. Unknown fields stay raw, not guessed."""
    db=sqlite3.connect(f'file:{(source/"package_index.sqlite3").as_posix()}?mode=ro',uri=True)
    targets=set((out/'plan_selected_dependencies.txt').read_text().split())
    screen_plan=out/'plan_screen_pipelines.txt'
    if screen_plan.exists():
        targets.update(screen_plan.read_text().split())
    composite_plan=out/'plan_composite_pipelines.txt'
    if composite_plan.exists():targets.update(composite_plan.read_text().split())
    previous=out/'dependency_edges.json'
    edges=json.loads(previous.read_text()) if previous.exists() else []
    targets.update(e['target'] for e in edges)
    seen={(e['source'],e['offset'],e['target']) for e in edges}
    pending=set()
    for tag in sorted(targets):
        path=out/'raw'/f'{tag}.bin'
        if not path.exists():
            pending.add(tag)
            continue
        cls,kind,subtype,size=db.execute('SELECT class,type,subtype,size FROM entries WHERE hash=?',(int(tag,16),)).fetchone()
        b=path.read_bytes()
        if len(b)!=size:
            raise ValueError(f'Size mismatch: {tag}')
        fields=[]
        if cls==0x80806E28:
            fields=[(o,role) for o,role in [(0,'particle_program'),(4,'compute_04'),(8,'compute_08'),(16,'compute_10'),(20,'raster_material'),(24,'particle_layout')]]
        elif cls==0x8080707E:
            fields=[(o,role) for o,role in [(44,'screen_texture_0'),(48,'screen_texture_1'),(60,'screen_binding_0'),(64,'screen_binding_1')]]
        elif cls==0x808071E8:
            for stage,shader,textures in [('vs',0x48,0x50),('ps',0x2c8,0x2d0),('cs',0x368,0x370)]:
                fields.append((shader,stage+'_shader_header'))
                for row in array(b,textures,8,0x80807211):
                    fields.append((row+4,stage+'_texture_slot_'+str(u32(b,row))))
            fields.extend([(0xcc,'vs_constant_buffer'),(0x34c,'ps_constant_buffer')])
            for stage,offset in [('vs',0x88),('ps',0x308),('cs',0x3a8)]:
                for index,row in enumerate(array(b,offset,16,0x808073F3)):
                    fields.append((row,stage+'_sampler_'+str(index)))
        elif kind==32 and subtype in (1,2,3):
            # Package entry reference supplies the normal texture buffer; +0x24 supplies a large buffer.
            fields.append((0x24,'large_texture_buffer'))
        if kind in (32,33,34):
            if db.execute('SELECT 1 FROM entries WHERE hash=?',(cls,)).fetchone():
                fields.append((-1,'package_reference'))
        for offset,role in fields:
            h=cls if offset==-1 else u32(b,offset)
            if h in (0,0xffffffff):continue
            row=db.execute('SELECT class,type,subtype,size,package FROM entries WHERE hash=?',(h,)).fetchone()
            if not row:raise ValueError(f'Unindexed typed reference {tag}+{offset:#x}: {h:08X}')
            dest=f'{h:08X}';key=(tag,offset,dest)
            if key not in seen:
                seen.add(key);edges.append(dict(source=tag,offset=offset,role=role,target=dest,
                    target_class=f'{row[0]:08X}',type=row[1],subtype=row[2],bytes=row[3],package=row[4]))
            if not (out/'raw'/f'{dest}.bin').exists():pending.add(dest)
    write(previous,edges)
    (out/'plan_dependencies_next.txt').write_text('\n'.join(sorted(pending))+'\n',encoding='ascii')
    print(json.dumps(dict(edges=len(edges),pending=len(pending))))
    return 0


def artifacts(out=OUT, source=DEFAULT_OUT):
    """Preserve native DDS/DXBC; PNGs are decoded inspection images, not new art."""
    from PIL import Image
    import io
    db=sqlite3.connect(f'file:{(source/"package_index.sqlite3").as_posix()}?mode=ro',uri=True)
    edges=json.loads((out/'dependency_edges.json').read_text())
    hashes={e['target'] for e in edges}
    textures,shaders,failures=[],[],[]
    for name in ['textures','shaders']:(out/name).mkdir(exist_ok=True)
    for tag in sorted(hashes):
        cls,kind,subtype,size,package=db.execute('SELECT class,type,subtype,size,package FROM entries WHERE hash=?',(int(tag,16),)).fetchone()
        b=(out/'raw'/f'{tag}.bin').read_bytes()
        if len(b)!=size:raise ValueError(f'Size mismatch: {tag}')
        if kind==33:
            code=(out/'raw'/f'{cls:08X}.bin').read_bytes()
            if code[:4]!=b'DXBC' or struct.unpack_from('<I',code,24)[0]!=len(code):
                raise ValueError(f'Invalid DXBC: {tag}')
            (out/'shaders'/f'{tag}.dxbc').write_bytes(code)
            shaders.append(dict(header=tag,bytecode_tag=f'{cls:08X}',sha256=hashlib.sha256(code).hexdigest(),bytes=len(code),package=package))
        elif kind==32 and subtype in (1,2,3):
            fmt=u32(b,4);cafe,w,h,depth,layers=struct.unpack_from('<5H',b,12)
            if cafe!=0xcafe or min(w,h,depth,layers)==0:raise ValueError(f'Invalid texture header: {tag}')
            large=u32(b,0x24);data_tag=cls if large in (0,0xffffffff) else large
            payload=(out/'raw'/f'{data_tag:08X}.bin').read_bytes()
            # Mirror the installed Charm exporter: top mip, source dimensions and original DXGI format.
            header=[124,0x1007,h,w,0,depth if depth>1 else 0,1]+[0]*11
            header += [32,4,int.from_bytes(b'DX10','little'),0,0,0,0,0]
            header += [0x1000,0x200000 if depth>1 else (0xfe00 if layers==6 else 0),0,0,0]
            dds=b'DDS '+struct.pack('<31I',*header)+struct.pack('<5I',fmt,4 if depth>1 else 3,4 if layers==6 else 0,1 if layers==6 else layers,0)+payload
            dest=out/'textures'/f'{tag}.dds';dest.write_bytes(dds)
            record=dict(tag=tag,buffer_tag=f'{data_tag:08X}',width=w,height=h,depth=depth,layers=layers,dxgi_format=fmt,
                        header_sha256=hashlib.sha256(b).hexdigest(),buffer_sha256=hashlib.sha256(payload).hexdigest(),dds_sha256=hashlib.sha256(dds).hexdigest(),package=package,png_preview=False)
            if depth==1 and layers==1:
                try:
                    # BCn sRGB uses identical blocks. Pillow lacks several sRGB enum aliases;
                    # decode those blocks unchanged and mark the PNG's transfer function explicitly.
                    preview_format={72:71,75:74,78:77,99:98}.get(fmt,fmt)
                    preview=bytearray(dds);struct.pack_into('<I',preview,128,preview_format)
                    im=Image.open(io.BytesIO(preview));im.load()
                    if im.size!=(w,h):raise ValueError('Decoded dimensions differ')
                    from PIL.PngImagePlugin import PngInfo
                    info=PngInfo()
                    if fmt in (29,72,75,78,91,93,99):info.add(b'sRGB',b'\x00')
                    im.save(dest.with_suffix('.png'),pnginfo=info);record['png_preview']=True
                    record['preview_decoder_format']=preview_format
                except (NotImplementedError,OSError,ValueError) as exc:
                    record['preview_error']=str(exc);failures.append(dict(tag=tag,error=str(exc)))
            textures.append(record)
    write(out/'texture_manifest.json',textures);write(out/'shader_manifest.json',shaders)
    write(out/'texture_preview_errors.json',failures)
    print(json.dumps(dict(native_textures=len(textures),png_previews=sum(t['png_preview'] for t in textures),native_shaders=len(shaders),preview_errors=len(failures))))
    return 0


def decompile(out=OUT, source=DEFAULT_OUT):
    import subprocess
    tool=_project_path(Path('D:/download/Charm_Latest/ThirdParty/3dmigoto_shader_decomp.exe'))
    if not tool.is_file():raise FileNotFoundError(tool)
    dest=out/'shaders/decompiled';dest.mkdir(exist_ok=True)
    records=[]
    for shader in json.loads((out/'shader_manifest.json').read_text()):
        tag=shader['header'];binary=dest/f'{tag}.bin';binary.write_bytes((out/'shaders'/f'{tag}.dxbc').read_bytes())
        run=subprocess.run([str(tool),'-D',str(binary.resolve())],capture_output=True,
            text=True,errors='replace',timeout=60,creationflags=getattr(subprocess,'CREATE_NO_WINDOW',0))
        hlsl=dest/f'{tag}.hlsl';ok=run.returncode==0 and hlsl.exists() and hlsl.stat().st_size>0
        records.append(dict(tag=tag,success=ok,returncode=run.returncode,
                            hlsl_sha256=hashlib.sha256(hlsl.read_bytes()).hexdigest() if ok else None,
                            log=(run.stdout+run.stderr)[-2000:]))
    write(out/'shader_decompilation.json',records)
    print(json.dumps(dict(hlsl_exported=sum(r['success'] for r in records),total=len(records),semantics_validated=False)))
    return 0 if all(r['success'] for r in records) else 1


def branch(out=OUT, source=DEFAULT_OUT):
    """Export a named branch and all its typed dependencies, including screen curves."""
    graphs=json.loads((out/'sequences.json').read_text())
    edges=json.loads((out/'dependency_edges.json').read_text())
    graph=next(g for g in graphs if g['tag']=='80EF1C70')
    root=next(n for n in graph['flow'] if n['name_hash']=='6A2C3313')
    seen=set();nodes=[]
    def walk(kind,index):
        key=(kind,index)
        if key in seen:return
        seen.add(key)
        node=graph['flow' if kind==0 else 'work'][index]
        nodes.append(dict(group='flow' if kind==0 else 'work',**node))
        for child in node['children']:walk(child['kind'],child['index'])
    walk(0,root['index'])
    tags={p['tag'] for n in nodes for p in n['particle_systems'] if not p['empty']}
    tags.update(n['screen_effect']['tag'] for n in nodes if 'screen_effect' in n)
    while True:
        more={e['target'] for e in edges if e['source'] in tags}-tags
        if not more:break
        tags.update(more)
    b=(out/'raw'/f'{graph["tag"]}.bin').read_bytes()
    # Preserve each inline bytecode/constant array; field roles beyond their types are unresolved.
    for node in nodes:
        node['expressions']=[]
        if node['group']!='work':continue
        p=node['node_offset']
        for field in range(p+0x30,min(p+0x110,len(b)-16),8):
            for cls,stride in [(0x80800009,1),(0x80800090,16)]:
                try:rows=list(array(b,field,stride,cls))
                except (ValueError,struct.error):continue
                if not rows:continue
                content=b[rows[0]:rows[-1]+stride]
                node['expressions'].append(dict(field_offset=field,element_class=f'{cls:08X}',
                    count=len(rows),raw_hex=content.hex(),sha256=hashlib.sha256(content).hexdigest(),
                    float4_constants=[struct.unpack_from('<4f',content,o) for o in range(0,len(content),16)] if stride==16 else None,
                    semantic_role_verified=False))
    result=dict(game_build='86657.20.08.23.1800.d2_rc',sequence=graph['tag'],sequence_sha256=graph['sha256'],
                branch_name_candidate='arc_grenades',branch_name_hash='6A2C3313',branch_index=root['index'],
                branch_children_structurally_validated=True,grenade_variant_binding_verified=False,
                camera_scope_verified=False,runtime_installed=False,nodes=nodes,
                dependency_tags=sorted(tags),edges=[e for e in edges if e['source'] in tags])
    write(out/'arc_branch.json',result)
    print(json.dumps(dict(branch_nodes=len(nodes),particle_nodes=sum(bool(n['particle_systems']) for n in nodes),
                         screen_nodes=sum('screen_effect' in n for n in nodes),dependencies=len(tags))))
    return 0


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, default=OUT)
    stages=dict(prepare=prepare,sequences=export_sequences,select=select,dependencies=dependencies,artifacts=artifacts,decompile=decompile,branch=branch)
    parser.add_argument('--stage',choices=stages,default='sequences')
    args = parser.parse_args()
    raise SystemExit(stages[args.stage](args.out))
