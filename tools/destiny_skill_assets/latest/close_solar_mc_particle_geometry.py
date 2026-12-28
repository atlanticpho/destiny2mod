"""Pin owned geometry consumers and MC transport source without executing it."""
import argparse
import hashlib
import json
import struct
from pathlib import Path

ROOT = Path('E:/destiny2mod-template-1.21.10')
ASSETS = ROOT/'src/main/resources/assets'
NATIVE = Path('E:/A2/solar_particle_geometry_stage5_20261014_run1')


def pin(path):
    path = Path(path)
    data = path.read_bytes()
    return dict(path=str(path), bytes=len(data), sha256=hashlib.sha256(data).hexdigest())


def resource(row):
    return ASSETS/row['resource'].replace(':', '/', 1)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    args.out.mkdir(parents=True, exist_ok=False)
    catalog_path = ASSETS/'destiny2mod/native_skills/solar_full/source_run6/catalog.json'
    catalog = json.loads(catalog_path.read_text())
    programs = []
    for tag, refs in catalog['CPU'].items():
        ast_path = resource(refs['AST'])
        ast = json.loads(ast_path.read_text())
        if ast['stages'][5] or ast['geometry_mode'] not in (0, 1, 2, 4):
            raise ValueError('A new actual geometry/stage5 needs its native consumer')
        programs.append(dict(tag=tag, source=pin(resource(refs['source'])),
                             AST=pin(ast_path), geometry=ast['geometry_mode'], stage5_write_count=0))
    particles = []
    for row in catalog['particles']:
        slots = row['slots']
        if slots['20'] != 'FFFFFFFF' and slots['8'] == 'FFFFFFFF':
            raise ValueError('New CPU-only prepare requires its input layout')
        raw=resource(row['source']).read_bytes()
        short72,short73=struct.unpack_from('<hh',raw,0x10)
        particles.append(dict(tag=row['tag'], slots=slots, source=pin(resource(row['source'])),
            draw_short72=short72,draw_short73=short73,Particle72=short72/16,Particle73=short73/16))
    implementation = ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarMcParticleGeometry.java'
    source = implementation.read_text()
    if 'NativeSolarParticleCpu.stage(' in source:
        raise ValueError('Owned geometry must not execute unowned stage5')
    functions = [pin(NATIVE/'functions'/f'{rva}.asm') for rva in
                 ['0076F220', '018F81B0', '0038E8C0', '01912470', '001E31B0',
                  '01912FF0', '0038D010', '018F8AC0', '002D4C00', '002D5440',
                  '0038C1F0', '018FC410', '018FCF50','0077BA80','00212890']]
    native_text = (NATIVE/'functions/0076F220.asm').read_text().lower()
    for instruction in ['140770937: cmp cx, ax', '14077093a: je 0x14077094f',
                        '140770964: movss dword ptr [rcx + rdx*4], xmm6',
                        '140770969: movss dword ptr [rcx + rdx*4 + 4], xmm0']:
        if instruction not in native_text:
            raise ValueError('Actual absent probe branch changed')
    report = dict(schema=1, item=2216698406, tool=pin(__file__), catalog=pin(catalog_path),
        implementation=pin(implementation), native_reference_scan=pin(NATIVE/'report.json'),
        native_functions=functions, CPU_programs=programs, particles=particles,
        source_geometry=pin(resource(catalog['scene']['particleGeometry'])),
        owned_stage5='All105 CPU stage5 ASTs empty;18F81B0 geometry0/1/2/4 only advances14B/14C pointers',
        CPU_postpasses=['elapsed30=lifetime5*age0',
            'MC absent original probe queue returnsFFFF;source descriptor39.xy=(1,1)',
            'owner bit18 adjacency;active tail distance and16KiB overlap retain source operation order'],
        transport=dict(CPU_stride='program14C*16', GPU_prepared_stride='program14D*16',
            geometry0='Original four vertex IDs/two indexed triangles, instance per record',
            geometry1='Original layout12 float3/float2/float3 and ushort index data;first original mesh/part',
            geometry2='Original2*N strip vertices,1draw',
            geometry4='Original program150 slice count and Particle69/70,2*N strip vertices per slice',
            padding='Only unconsumed lanes may receive transport zero; actual VS/t2 consumed masks validated'),
        source72_73=dict(creator='77BA80 packedinput+10=actual particlehandle from18FC410/18FDA90/38A000',
            actual_draw_writer='212890 resolvesinput+10;2129F6resource+10→draw+0E;2129FEresource+12→draw+14',
            consumer='38E8C0 signedword descriptor+0E/+14 times immutable2201884(3D800000)',
            owned_TFX_consumers={'80C3571A_Vertex':{'particle':'80C3571B','shorts':[5,16],'values':[0.3125,1]},
                                 '80C357D1_Vertex':{'particle':'80C357D2','shorts':[0,1],'values':[0,0.0625]}},
            global_registry_reconstructed=False),
        work4_location_mapping='38C1F0 passes actual ParticleRow to18FC410/18FCF50;first dword selector count,+8relativeu8map,not route group',
        source_only=True, expressions_executed=False, JVM_run=False, compiled=False,
        VM_run=False, GL_run=False, MC_run=False, runtime_admitted=False, complete_skill=False)
    target = args.out/'report.json'
    target.write_text(json.dumps(report, indent=2)+'\n')
    print(json.dumps(dict(report=pin(target), CPU_programs=len(programs), particles=len(particles))))


if __name__ == '__main__':
    main()
