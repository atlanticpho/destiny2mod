"""Validate ornament selections and index external, read-only mesh and texture dependencies."""
import sys,json,hashlib
from pathlib import Path
from weapon_pipeline.source_dye_recipes import PROGRAMS
from weapon_pipeline.reticle_material import decode
import ctypes as ct,re
dis=ct.WinDLL('d3dcompiler_47').D3DDisassemble
dis.argtypes=[ct.c_void_p,ct.c_size_t,ct.c_uint,ct.c_char_p,ct.POINTER(ct.c_void_p)]
def instructions(path):
 b=path.read_bytes();out=ct.c_void_p();assert dis(b,len(b),0,None,ct.byref(out))==0
 tab=ct.cast(out,ct.POINTER(ct.POINTER(ct.c_void_p))).contents
 try:return ct.string_at(ct.WINFUNCTYPE(ct.c_void_p,ct.c_void_p)(tab[3])(out)).decode(errors='replace')
 finally:ct.WINFUNCTYPE(ct.c_ulong,ct.c_void_p)(tab[2])(out)

def read(p):return json.loads(p.read_text(encoding='utf-8-sig'))
def build(root,refs,out):
    models={x['tag']:x for x in read(root/'model-locations.json')}
    plates={x['entity']:x['rows'] for x in read(root/'plate-assets/texture-plate-bindings.json')}
    stages={x['material']:x for x in read(root/'render-assets/material-stages.json') if x['stage']=='Pixel'}
    textures={x['tag']:x for x in read(root/'texture-locations.json')}
    inventory={str(x['inventory_hash']):x for x in read(root/'inventory-bindings.json')}
    def relative(path):
        p=Path(path)
        if not p.is_file():raise FileNotFoundError(p)
        return p.relative_to(root).as_posix()
    def texture(t):
        return relative(textures[t]['levels'][0]['file'])
    def material(key):
        row=stages[key]
        path=root/'render-assets'/row['program']
        program=instructions(path).lower()
        samplers=set(map(int,re.findall(r'\bt(\d+)\b',program)))
        normal=next((vec[:2] for vec in row['constants'] if 1.9<vec[0]<2.1 and vec[1]==-1),None)
        if 'cb7[63]' not in program or not {0,1,2}<=samplers or not normal:return None
        digest=hashlib.sha256(path.read_bytes()).hexdigest()
        recipe=PROGRAMS.get(digest,{})
        em=recipe.get('emission',{})
        gain=row['constants'][em['cb_index']][0] if em.get('kind')=='dye' else 0
        if 'multiplier_cb_index' in em:gain*=row['constants'][em['multiplier_cb_index']][0]
        return dict(map=3 in samplers,decode=normal,gain=gain,power=em.get('mask_power',1),recipe=digest in PROGRAMS)
    materials={}
    index={}
    skipped={}
    for key,item in read(refs).items():
        if item['unresolved']:
            skipped[key]=dict(selector=item['unresolved'])
            continue
        pieces=[]
        for region in item['regions']:
            if not region['alternatives']:continue
            selected,=[x for x in region['alternatives'] if x['position']==region['selected_index']]
            tag=selected['entity']
            if not tag or tag in item['empty']:continue
            model=models[tag]['file']
            rows={p['kind']:dict(width=p['width'],height=p['height'],images=[
                dict(path=texture(x['texture']),origin=x['translation'],size=x['scale']) for x in p['transforms']]) for p in plates[tag]}
            parts={}
            for i,p in enumerate(read(Path(model))['parts']):
                # Grip/stock, stickers and internal meshes have their own LOD chains.
                # Evaluate the finest source level in each chain.
                if not p['LodCategory'].endswith('0'):
                    skipped.setdefault(key,{}).setdefault('other_lod',[]).append(p['LodCategory'])
                    continue
                m=p['material']
                if m not in materials: materials[m]=material(m) if m in stages else None
                spec=materials[m]
                if p['RenderStage']!='GenerateGbuffer' or not spec:
                    skipped.setdefault(key,{}).setdefault(p['RenderStage'],[]).append(m)
                    continue
                assert all(len(p[k])==len(p['positions']) for k in ('normals','tangents','uv','uv1','colour_slots'))
                if spec['map'] and not rows['DyemapPlate']['images']:
                    skipped.setdefault(key,{}).setdefault('t3',[]).append(m)
                    continue
                parts[str(i)]=m
            if not any(materials[m]['map'] for m in parts.values()):rows.pop('DyemapPlate',None)
            if parts:pieces.append(dict(mesh=relative(model),plates=rows,parts=parts))
        dyes=[]
        for channel in inventory[key]['dyes']:
            slots=channel['stages']['Pixel']['textures']
            assert [x['slot'] for x in slots]==[4+2*len(dyes),5+2*len(dyes)]
            stage=channel['stages']['Pixel']
            program=decode(dict(stage,tfx_bytecode=stage['tfx'],inspection_frame=True))
            if program['status']!='decoded':raise ValueError(program['reason'])
            assert all(x['extern']==1 and x['kind']=='float' and x['index']==0 for x in program['inputs'])
            dyes.append(dict(locked=channel['group']=='LockedDyes',diffuse=texture(slots[0]['tag']),normal=texture(slots[1]['tag']),fields=channel['fields'],
                             animation={k:x['expression'] for k,x in program['outputs'].items()}))
        assert len(dyes)==3
        if pieces and "t3" not in skipped.get(key,{}):index[key]=dict(pieces=pieces,dyes=dyes)
    materials={m:materials[m] for item in index.values() for piece in item['pieces'] for m in piece['parts'].values()}
    print('models',len(index),'main parts',sum(len(p['parts']) for v in index.values() for p in v['pieces']),'no skipped stage in metadata',len(set(index)-set(skipped)))
    out.write_text(json.dumps(dict(items=index,materials=materials),separators=(',',':')),encoding='utf8')
    (refs.parent/'ornament-unmapped.json').write_text(json.dumps(skipped,indent=1),encoding='utf8')
if __name__=='__main__':build(*map(Path,sys.argv[1:]))
