"""Pin the original type15 prepare identity and real per-record GPU bindings.

Only original bytes/instructions and unregistered source text are read.
No formula, native callback, shader compiler, VM, GL or game is run.
"""
import argparse
from pathlib import Path
import prepare_solar_grenade_field_owner as base
from trace_solar_grenade_geometry_upload import CurrentNativeIndex,IMAGE,IMAGE_SHA,BASE

FULL=base.EV/'solar_grenade_full_source_closure_run1'


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh prepare source receipt required')
    a.out.mkdir(parents=True);n=CurrentNativeIndex(IMAGE,IMAGE_SHA);functions={}
    for address in [0x38A000,0x77BA80,0x50A50,0x212890,0x213A20,0x212A80,0x76ED90,
                    0x390180,0x38D010,0x770E80,0x7714A0,0x775E10]:
        path=a.out/'native'/f'{address:08X}.asm';n.dump(address,path);functions[f'{address:08X}']=base.ref(path)
    declarations=base.read(FULL/'recursive_dependency_queue_run18/report.json')['particles']
    identities=[]
    for row in declarations:
        data=base.raw(row['source']['path'])
        identities.append(dict(particle=row['particle'],source=row['source'],auxiliary4=f'{base.u32(data,4):08X}',
            birth8=f'{base.u32(data,8):08X}',updateC=f'{base.u32(data,12):08X}',
            prepare14=f'{base.u32(data,20):08X}',raster18=f'{base.u32(data,24):08X}'))
    source_dir=base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render'
    classes={name:base.ref(source_dir/name)for name in ['NativeSolarParticlePrepare.java','NativeSolarParticleGpuOrder.java',
        'NativeSolarOwnedParticleRuntime.java','NativeSolarParticleCpu.java','NativeSolarOwnedMaterialBindings.java']}
    base.save(a.out/'report.json',dict(item=2216698406,tool=base.ref(__file__),source_image=base.ref(IMAGE),functions=functions,
        particle_identities=identities,particles=len(identities),
        actual_prepare_identity_chain=[
            dict(entry='0038A000',source='source6920+14',instruction='0038A286',destination='R8 to77BA80'),
            dict(entry='0077BA80',instruction='0077BAF8',destination='type15 localdefinition+0',
                raster18='0077BAFC localdefinition+4',create='0077BB1F F6D340',update='0077BB37 F6C290'),
            dict(registration='00050A50',table='03A8AF10',type='0F',create78='00212890',draw70='00213A20'),
            dict(entry='00212890',copy='0021299C..002129A3',source='type15 definition+0/+4',destination='resource body+0/+4'),
            dict(entry='00213A20',actual_draw_definition='ctx38+u16(ctx48record+20)*16',
                definition_handle_to_resource='00213AF0..00213B25',call='00213B57->212A80'),
            dict(entry='00212A80',definition_handle_to_resource='00212B3F..00212B79',
                actual_resource_pointer='arg5 to76ED90@00212B85'),
            dict(entry='0076ED90',body_prepare_handle='0076EFA3 readsbody+0',
                material_resolve='0076EFB1..0076EFEF',dispatch='0076F0F6->775E10')],
        actual_prepare_loop=dict(descriptor='drawdefinition+8',source_flags='drawaux+18 pointer',
            source_gate='descriptor!=null && flags!=null && flags.bit1 && materialhandle!=-1',
            first='flags.bit0 ? descriptor45>>1 :0',count='descriptor46',records='descriptor18 +32*index',
            batch_count='record+8, zero skipped',input_byte_base='record+C',render_stride_vec4='descriptor44',
            output_bytes='uint32(cursor + ((renderStride * batchCount)<<4))',
            capacity_hex='01800000',overflow_comparison='unsignedJA',failure_cursor=-1,
            groupsX='(uint32 batchCount>>6)+1',groupsY=1,groupsZ=1,
            optional_header='native null branch, fourliteralzero lanes',
            actual_scope26_27_8_producer='390180 after38D010 conditionalgeometry branch'),
        GPU_770E80_scope80=dict(count='record8C',extra_count='mode1:0;mode0/2:record90',header='record40..4C signedint4',
            first_base='mode1:record88;mode0/2:maxSigned(record84,0)',second_base='record88',
            first_stride='program14C',second_stride='program14C',
            mode0=dict(input0='392480',input1='owner2A4.bit11 ?392C50:null',optional_buffer='owner2B0+A0',
                output7='393050',output8='native invalid'),
            mode1=dict(input0='393050',input1='native invalid',optional_buffer='native null',output7='3926A0',output8='owner2A4.bit10 ?392C50:null'),
            mode2=dict(input0='392480',input1='native invalid',optional_buffer='native null',output7='3926A0',output8='owner2A4.bit10 ?392C50:null')),
        classes=classes,current_renderer_source=base.ref(FULL/'renderer_assembly_inputs_run4/report.json'),
        historical_assembly_receipt=base.ref(FULL/'particle_runtime_assembly_source_run1/report.json'),
        remaining=['original per-record CPU birth/update attributes and source stream allocation assembly',
            'actual390180/770D20/775200 source frame scopes and exact quaternion SIMD reassociation',
            'typed SRV/UAV device views and GL upload/barriers, whole-owned renderer/framebuffers'],
        source_only=True,formulas_evaluated=False,native_code_executed=False,shader_compiled=False,Java_compiled=False,
        VM_run=False,GL_run=False,MC_run=False,runtime_admitted=False,whole_skill_test_allowed=False,complete_skill=False))
    print(dict(particles=len(identities),prepare_identity_closed=True,runtime_admitted=False))


if __name__=='__main__':main()
