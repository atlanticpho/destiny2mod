"""Index original build-86657 composite/depth programs without guessing their runtime order."""
import hashlib
import json
import re
import sqlite3
from grenade_vfx import OUT,DEFAULT_OUT,array,ptr,u32,write
from dxbc_assembly import disassemble

NAMES={'low_res_blur','bilateral_upsample','final_combine','final_combine_no_film_curve',
       'uber_depth_default','uber_depth_half_2x2','downsample_low_res_to_mask_initial','downsample_low_res_to_mask'}


def main():
    digest=lambda b:hashlib.sha256(b).hexdigest()
    source=(OUT/'raw/80B9E57C.bin').read_bytes();pipelines=[]
    for row in array(source,0x20,16,0x80806CB5):
        start=ptr(source,row);name=source[start:source.index(b'\0',start)].decode('ascii')
        if name in NAMES:pipelines.append(dict(name=name,tag=f'{u32(source,row+12):08X}',offset=row))
    assert len(pipelines)==len(NAMES)
    write(OUT/'composite_global_pipelines.json',pipelines)
    (OUT/'plan_composite_pipelines.txt').write_text('\n'.join(p['tag'] for p in pipelines)+'\n')
    db=sqlite3.connect(DEFAULT_OUT/'package_index.sqlite3')
    manifest={s['header']:s for s in json.loads((OUT/'shader_manifest.json').read_text())};records=[]
    for pipeline in pipelines:
        material=(OUT/f"raw/{pipeline['tag']}.bin").read_bytes();stages=[]
        for stage,offset in [('pixel',0x2c8),('compute',0x368)]:
            shader=u32(material,offset)
            if shader in (0,0xffffffff):continue
            tag=f'{shader:08X}';reference,kind,package=db.execute('select class,type,package from entries where hash=?',(shader,)).fetchone()
            assert kind==33
            code=(OUT/f'raw/{reference:08X}.bin').read_bytes();assembly=disassemble(code)
            (OUT/f'shaders/{tag}.dxbc').write_bytes(code);(OUT/f'shaders/{tag}.asm').write_text(assembly,encoding='ascii')
            manifest[tag]=dict(header=tag,bytecode_tag=f'{reference:08X}',sha256=digest(code),bytes=len(code),package=package)
            stages.append(dict(stage=stage,shader=tag,dxbc_sha256=digest(code),
                resources=[line.strip() for line in assembly.splitlines() if line.strip().startswith(('dcl_resource','dcl_uav','dcl_constantbuffer'))],
                instructions=sorted(set(re.findall(r'^\s*([a-z][a-z0-9_]*)\b',assembly,re.M)))))
        records.append(dict(**pipeline,material_sha256=digest(material),stages=stages))
    write(OUT/'shader_manifest.json',sorted(manifest.values(),key=lambda s:s['header']))
    report=dict(render_globals='80B9E57C',render_globals_sha256=digest(source),pipelines=records,
        core_particle='80FDA3BE',core_material='80FEA761',core_pixel='80C23FDC',
        runtime_order_verified=False,core_mrt_runtime_installed=False,
        findings=[
            'core PS t10.xy are consumed as linear distances; t10.w weights the two depth layers',
            'uber_depth_default CS produces min/max/mean/coverage depth outputs; exact core t10 binding remains unresolved',
            'core outputs four MRTs: two premultiplied colors and two replicated coverage outputs',
            'bilateral_upsample selects samples by linear depth difference, with a 0.3 source threshold',
            'final_combine reads one color texture and applies film curves; it does not by itself combine the four core MRTs',
            'light texture t11, atmosphere t16/t17, blend state and scope binding remain unresolved'])
    write(OUT/'native_composite_audit.json',report)
    print(json.dumps(dict(pipelines=len(records),shaders=sum(len(r['stages']) for r in records),manifest_shaders=len(manifest),core_mrt_runtime_installed=False)))


if __name__=='__main__':main()
