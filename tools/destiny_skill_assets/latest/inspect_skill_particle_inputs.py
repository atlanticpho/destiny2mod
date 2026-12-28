"""Decode only source-owned 245048 particle inputs; unresolved hosts stay explicit."""
import argparse,hashlib,json,struct,sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[3]
sys.path[:0]=[str(ROOT/'tools/weapon_pipeline')]
from particle_curves import decode

def ref(path):
    path=Path(path);data=path.read_bytes();return dict(path=str(path.resolve()),bytes=len(data),sha256=hashlib.sha256(data).hexdigest())
def save(path,value):path.write_text(json.dumps(value,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
def terms(value):
    if isinstance(value,dict):
        if 'op'in value:yield value
        for child in value.values():yield from terms(child)
    elif isinstance(value,list):
        for child in value:yield from terms(child)

def texture_input(row):
    value=dict(row)
    value['extracted_input']=ref(row['file'])if row.get('file')and Path(row['file']).exists()else None
    value['extracted_dds']=ref(row['dds'])if row.get('dds')and Path(row['dds']).exists()else None
    value['extracted_faces']=[dict(face=f['face'],source=ref(f['file']))for f in row.get('faces',[])if Path(f['file']).exists()]
    complete=value['extracted_input']is not None
    if row.get('dimension')=='CUBE':
        complete=value['extracted_dds']is not None and {f['face']for f in value['extracted_faces']}=={'px','nx','py','ny','pz','nz'}
    value['extraction_status']='source_input_extracted'if complete else 'not_exported_by_current_texture_backend'
    return value

def main():
    ap=argparse.ArgumentParser(description=__doc__)
    for name in ['owners','particles','programs','materials','out']:ap.add_argument('--'+name,type=Path,required=True)
    a=ap.parse_args();a.out.mkdir(parents=True,exist_ok=True)
    owners=json.loads(a.owners.read_bytes());rows=[];programs=set();materials=set()
    for tag in owners['unique_particles']:
        pp=a.particles/'raw'/(tag+'.bin');data=pp.read_bytes();metadata=json.loads(pp.with_suffix('.json').read_text(encoding='utf-8-sig'))
        if len(data)!=72 or metadata['metadata']['Reference']['Hash32']!=0x80806920:raise ValueError('Particle declaration differs')
        if ref(pp)['sha256']!=metadata['sha256'].lower():raise ValueError('Particle changed')
        program=f'{struct.unpack_from("<I",data,0)[0]:08X}';mat=f'{struct.unpack_from("<I",data,24)[0]:08X}'
        programs.add(program);materials.add(mat)
        row=dict(particle=tag,source=ref(pp),program=program,material=mat,status='owned_decl_extracted',native_effect_runtime_ready=False)
        pr=a.programs/'raw'/(program+'.bin')
        if pr.exists():
            program_meta=json.loads(pr.with_suffix('.json').read_text(encoding='utf-8-sig'))
            if program_meta['metadata']['Reference']['Hash32']!=0x80806927 or ref(pr)['sha256']!=program_meta['sha256'].lower():
                raise ValueError('Current original particle program changed')
            row['program_source']=ref(pr)
            try:
                result=decode(pr.read_bytes());ops=list(terms(result))
                decoded_path=a.out/(program+'_decoded.json');save(decoded_path,result)
                row.update(status='particle_VM_expressions_decoded_host_unverified',decoded=ref(decoded_path),
                    geometry_mode=result.get('geometry_mode'),host_scalar_inputs=sorted({t['index']for t in ops if t['op']=='host_scalar'}),
                    named_channel_inputs=sorted({t['key']for t in ops if t['op']=='channel'}),
                    bank_addresses=sorted({tuple(t['address'])for t in ops if t['op']=='read'}),
                    ops=sorted({t['op']for t in ops}))
            except (ValueError,KeyError,IndexError) as error:row.update(status='program_undecoded',decode_error=str(error))
        rows.append(row)
    mats=a.materials/'materials/materials.json'
    if mats.exists():
        material_rows={r['material']:r for r in json.loads(mats.read_text(encoding='utf-8-sig'))}
        for row in rows:
            mat=material_rows[row['material']];stages={}
            for stage,values in mat['stages'].items():
                binary=a.materials/'materials'/(row['material']+'_'+stage+'.bin')
                shader=a.materials/'materials'/(row['material']+'_'+stage+'.hlsl')
                stages[stage]=dict(shader=ref(binary),hlsl=ref(shader)if shader.exists()else None,
                    textures=[texture_input(t)for t in values['textures']],
                    original_cbuffer=values['cbuffer'],original_tfx_bytecode=values['bytecode'])
            row['material_stages']=stages
    save(a.out/'particle_input_index.json',dict(schema=1,source_version=owners['source_version'],tool=ref(__file__),owned_source=ref(a.owners),
        particles=rows,unique_programs=sorted(programs),unique_materials=sorted(materials),runtime_ready=False,
        limitations=['Decoded particle expression trees do not establish the native host bank meanings, emission clock, attachment, conditions or material runtime.',
        'Original entity sequencer start values are not skill release times.',
        'No particle spawn or damage event is installed from this source inventory.']))
    (a.out/'program_tags.txt').write_text('\n'.join(sorted(programs))+'\n',encoding='ascii')
    (a.out/'material_tags.txt').write_text('\n'.join(sorted(materials))+'\n',encoding='ascii')
    print('particles',len(rows),'programs',len(programs),'materials',len(materials),'decoded',sum('decoded'in r for r in rows))
if __name__=='__main__':main()
