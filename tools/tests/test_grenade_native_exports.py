"""Validate native extraction integrity; does not assert in-game visual equivalence."""
import hashlib
import json
from pathlib import Path
import struct
import sys
import unittest

ROOT=Path(__file__).resolve().parents[2]
sys.path.insert(0,str(ROOT/'tools/destiny_skill_assets'))
import grenade_vfx as fx


class NativeGrenadeChecks(unittest.TestCase):
    def test_center_bolts_are_a_separate_original_layer(self):
        from export_native_center_bolts import SOURCE, DEST
        report=json.loads((SOURCE/'native_center_bolts_port.json').read_text())
        self.assertEqual((report['sequence'],report['work'],report['particle']),('80F2F014',2,'80F2F00E'))
        self.assertFalse(report['old_core_sheet'])
        self.assertFalse(report['full_native_emitter_verified'])
        self.assertFalse(report['grenade_binding_verified'])
        self.assertFalse(report['emitter_to_material_pointer_verified'])
        self.assertEqual(hashlib.sha256((SOURCE/'raw/80BFB10F.bin').read_bytes()).hexdigest(),report['program_sha256'])
        self.assertEqual(hashlib.sha256((DEST/'curves.comp').read_bytes()).hexdigest(),report['curves_sha256'])
        for entry in report['textures']:
            source=(SOURCE/'textures'/f"{entry['tag']}.dds").read_bytes()
            self.assertEqual(source,(DEST/f"{entry['tag'].lower()}.dds").read_bytes())
            self.assertEqual(hashlib.sha256(source).hexdigest(),entry['sha256'])
        for entry in report['shaders']:
            self.assertEqual(hashlib.sha256((SOURCE/'shaders'/f"{entry['shader']}.dxbc").read_bytes()).hexdigest(),entry['dxbc_sha256'])
            self.assertEqual(hashlib.sha256((DEST/entry['file']).read_bytes()).hexdigest(),entry['glsl_sha256'])

    def test_center_bolts_route_preserves_candidate_boundaries(self):
        from audit_native_pulse_bolts import DEST, raw
        import trace
        report=json.loads((DEST/'center_bolts_route_audit.json').read_text())
        self.assertFalse(report['skill_dispatch_verified'])
        self.assertEqual(len(report['edges']),6)
        for edge in report['edges']:
            b=raw(edge['source'])
            self.assertEqual(hashlib.sha256(b).hexdigest(),edge['source_sha256'])
            self.assertEqual(fx.u32(b,edge['offset']),int(edge['target'],16))
            if edge['kind']=='typed_entity_resource':self.assertIn(edge['offset'],trace.array(b,16,12))
        self.assertEqual(report['textures']['2'],'80C23C13')

    def test_volume_core_sources_and_unresolved_fields(self):
        from export_native_volume_core import OPAQUE
        from export_native_smoke import depends_on_unknown,lanes
        from export_native_shockwave import curves
        root=fx.OUT;dest=ROOT/'src/main/resources/assets/destiny2mod/native_vfx/volume_core'
        report=json.loads((dest/'provenance.json').read_text())
        self.assertEqual(report,json.loads((root/'native_volume_core_port.json').read_text()))
        source=(root/'raw/80FC6A11.bin').read_bytes()
        with self.assertRaises(ValueError):curves(source)
        _,writes,code=curves(source,OPAQUE)
        self.assertEqual(report['program_sha256'],hashlib.sha256(source).hexdigest())
        self.assertEqual(report['program_hex'],code.hex())
        known=[];skipped=[];unknown=set()
        for write in writes:
            target=lanes(write['target'])
            if depends_on_unknown(write['expression'],unknown):unknown|=target;skipped.append(write)
            else:unknown-=target;known.append(write)
        self.assertEqual(report['executed_writes'],known);self.assertEqual(report['unresolved_writes'],skipped)
        self.assertEqual((len(known),len(skipped)),(27,9))
        self.assertIn([1,0,0],[w['target'] for w in known])
        self.assertTrue(report['runtime_installed'])
        for flag in ['emitter_vm_complete','blend_state_verified','full_explosion']:self.assertFalse(report[flag])
        self.assertEqual(report['curves_glsl_sha256'],hashlib.sha256((dest/'curves.comp').read_bytes()).hexdigest())
        particle=(root/'raw/80F82770.bin').read_bytes();material=(root/'raw/80FEB755.bin').read_bytes()
        self.assertEqual(fx.u32(particle,0),int(report['program'],16));self.assertEqual(fx.u32(particle,20),int(report['material'],16))
        self.assertEqual(report['material_expression'],bytes(material[p] for p in fx.array(material,0x2e8,1,0x80800009)).hex())
        for shader in report['shaders']:
            self.assertEqual(fx.u32(material,0x48 if shader['file'].endswith('vert') else 0x2c8),int(shader['shader'],16))
            self.assertEqual(shader['dxbc_sha256'],hashlib.sha256((root/f"shaders/{shader['shader']}.dxbc").read_bytes()).hexdigest())
            self.assertEqual(shader['glsl_sha256'],hashlib.sha256((dest/shader['file']).read_bytes()).hexdigest())
        slots={fx.u32(material,row):f'{fx.u32(material,row+4):08X}' for row in fx.array(material,0x2d0,8,0x80807211)}
        self.assertEqual(slots,{i:tex['tag'] for i,tex in enumerate(report['textures'])})
        for tex in report['textures']:
            data=(dest/f"{tex['tag'].lower()}.dds").read_bytes()
            self.assertEqual(data,(root/f"textures/{tex['tag']}.dds").read_bytes())
            self.assertEqual(tex['sha256'],hashlib.sha256(data).hexdigest())
        for sampler in report['samplers']:
            self.assertEqual(sampler['sha256'],hashlib.sha256((root/f"raw/{sampler['buffer']}.bin").read_bytes()).hexdigest())

    def test_explicit_lod_rejects_unmapped_sampler(self):
        from export_native_spark import translate
        config=dict(header=[],inputs=[],outputs=[],samplers={'t12':('texture2d','s3')})
        instruction='sample_l_indexable(texture2d)(float,float,float,float) r0.xyzw, r1.xyxx, t12.xyzw, s3, l(0x00000000)'
        text,_=translate(instruction,graphics=config)
        self.assertIn('textureLod(t12,',text)
        with self.assertRaises(ValueError):translate(instruction.replace('s3','s4'),graphics=config)
        with self.assertRaises(ValueError):translate(instruction.rsplit(',',1)[0],graphics=config)

    def test_smoke_sources_and_opaque_dependencies(self):
        from export_native_smoke import OPAQUE,depends_on_unknown,lanes
        from export_native_shockwave import curves
        root=fx.OUT;dest=ROOT/'src/main/resources/assets/destiny2mod/native_vfx/smoke'
        report=json.loads((dest/'provenance.json').read_text())
        self.assertEqual(report,json.loads((root/'native_smoke_port.json').read_text()))
        program=(root/'raw/80BDE33B.bin').read_bytes();_,writes,code=curves(program,OPAQUE)
        self.assertEqual(report['program_sha256'],hashlib.sha256(program).hexdigest());self.assertEqual(report['program_hex'],code.hex())
        self.assertEqual(report['curves_glsl_sha256'],hashlib.sha256((dest/'curves.comp').read_bytes()).hexdigest())
        known=[];skipped=[];unknown=set()
        for write in writes:
            target=lanes(write['target'])
            if depends_on_unknown(write['expression'],unknown):unknown|=target;skipped.append(write)
            else:unknown-=target;known.append(write)
        self.assertEqual(report['executed_writes'],known);self.assertEqual(report['unresolved_writes'],skipped)
        self.assertEqual((len(known),len(skipped)),(19,4))
        self.assertIn([1,0,0],[row['target'] for row in known])
        self.assertFalse(report['emitter_vm_complete']);self.assertFalse(report['blend_state_verified'])
        material=(root/'raw/80FEB75A.bin').read_bytes();particle=(root/'raw/815282A6.bin').read_bytes()
        self.assertEqual(report['material_sampler_expression'],bytes(material[p] for p in fx.array(material,0x2e8,1,0x80800009)).hex())
        self.assertEqual(fx.u32(particle,0),int(report['program'],16));self.assertEqual(fx.u32(particle,20),int(report['material'],16))
        for shader in report['shaders']:
            self.assertEqual(fx.u32(material,0x48 if shader['file'].endswith('vert') else 0x2c8),int(shader['shader'],16))
            self.assertEqual(shader['dxbc_sha256'],hashlib.sha256((root/f"shaders/{shader['shader']}.dxbc").read_bytes()).hexdigest())
            self.assertEqual(shader['glsl_sha256'],hashlib.sha256((dest/shader['file']).read_bytes()).hexdigest())
        for tex in report['textures']:
            data=(dest/f"{tex['tag'].lower()}.dds").read_bytes()
            self.assertEqual(data,(root/f"textures/{tex['tag']}.dds").read_bytes());self.assertEqual(tex['sha256'],hashlib.sha256(data).hexdigest())
        for sampler in report['samplers']:
            self.assertEqual(sampler['sha256'],hashlib.sha256((root/f"raw/{sampler['buffer']}.bin").read_bytes()).hexdigest())

    def test_opaque_particle_statements_fail_closed(self):
        from export_native_volume_core import OPAQUE
        from export_native_shockwave import curves
        data=(fx.OUT/'raw/80FC6A11.bin').read_bytes()
        with self.assertRaises(ValueError):curves(data)
        changed=dict(OPAQUE);changed[19]='00'+changed[19][2:]
        with self.assertRaises(ValueError):curves(data,changed)
        # Other particle programs retain their original strict opcode behavior.
        from export_native_core import expression
        with self.assertRaises(ValueError):expression(dict(kind='read',bank=5,register=0,field=5),[])

    def test_collision_adapter_preserves_native_instructions(self):
        from dxbc_assembly import disassemble
        from export_native_spark import translate
        from native_collision_adapter import install,PROVENANCE
        for folder,tag in [('spark','80FEA909'),('secondary_spark','80FEA377')]:
            path=ROOT/'src/main/resources/assets/destiny2mod/native_vfx'/folder
            source,_=translate(disassemble((fx.OUT/f'shaders/{tag}.dxbc').read_bytes()))
            self.assertEqual((path/'update.comp').read_text(),install(source))
            self.assertEqual(json.loads((path/'provenance.json').read_text())['collision_adapter'],PROVENANCE)
            self.assertEqual(source[source.index('void main()'):],install(source)[install(source).index('void main()'):])
        with self.assertRaises(ValueError):install('unrecognized shader header')

    def test_particle_compute_binding_sources(self):
        from audit_native_particle_bindings import bindings,step_registers,java_source,JAVA,DEST
        report=json.loads(DEST.read_text())
        self.assertEqual(report,json.loads((fx.OUT/'native_particle_compute_bindings.json').read_text()))
        self.assertFalse(report['force_value_verified']);self.assertFalse(report['emitter_vm_complete'])
        for node in report['nodes']:
            for stage in node['stages']:
                data=(fx.OUT/f"raw/{stage['material']}.bin").read_bytes()
                self.assertEqual(stage['material_sha256'],hashlib.sha256(data).hexdigest())
                code=bytes(data[p] for p in fx.array(data,0x388,1,0x80800009))
                self.assertEqual(stage['code_hex'],code.hex());self.assertEqual(stage['assignments'],bindings(code))
                self.assertEqual(stage['shader'],f'{fx.u32(data,0x368):08X}')
                if stage['stage']=='update':
                    self.assertEqual(node['step_registers'],step_registers(bindings(code)))
                    self.assertEqual(len(node['step_registers']),4)
                    self.assertTrue(any(r['source']==dict(kind='vec4',extern=26,index=15) for r in stage['assignments']))
        self.assertEqual(JAVA.read_text(),java_source(report['nodes']))
        self.assertEqual(report['generated_java_sha256'],hashlib.sha256(JAVA.read_bytes()).hexdigest())

    def test_particle_compute_bindings_reject_ambiguity(self):
        from audit_native_particle_bindings import bindings,step_registers
        for code in [b'\x3c',b'\x3c\x1a',b'\x3c\x1a\x4e',b'\x43\x0f',b'\x29',
                     bytes.fromhex('3c1a4e47a0'),bytes.fromhex('3f030a4720'),bytes.fromhex('3d4f0422014300')]:
            with self.assertRaises(ValueError):bindings(code)
        with self.assertRaises(ValueError):step_registers(bindings(bytes.fromhex('3c1a4d430f')))

    def test_secondary_spark_sources(self):
        root=fx.OUT;dest=ROOT/'src/main/resources/assets/destiny2mod/native_vfx/secondary_spark'
        port=json.loads((root/'native_secondary_spark_port.json').read_text())
        self.assertEqual(port,json.loads((dest/'provenance.json').read_text()))
        particle=(root/'raw/815282A5.bin').read_bytes()
        self.assertEqual(fx.u32(particle,0),int(port['program'],16))
        self.assertEqual(fx.u32(particle,20),int(port['material'],16))
        self.assertEqual((port['simulation_stride'],port['render_stride']),(6,7))
        self.assertFalse(port['full_explosion']);self.assertFalse(port['grenade_binding_verified'])
        for stage in port['stages']:
            name=stage['stage']
            offset={'birth':4,'update':8,'prepare':16,'vertex':20,'pixel':20}[name]
            material=(root/f'raw/{fx.u32(particle,offset):08X}.bin').read_bytes()
            self.assertEqual(fx.u32(material,{'vertex':0x48,'pixel':0x2c8}.get(name,0x368)),int(stage['shader'],16))
            self.assertEqual(stage['dxbc_sha256'],hashlib.sha256((root/f"shaders/{stage['shader']}.dxbc").read_bytes()).hexdigest())
            self.assertEqual(stage['glsl_sha256'],hashlib.sha256((dest/stage['file']).read_bytes()).hexdigest())
        dds=(dest.parent/'textures/80c70c86.dds').read_bytes()
        self.assertEqual(dds,(root/'textures/80C70C86.dds').read_bytes())
        self.assertEqual(port['texture_sha256'],hashlib.sha256(dds).hexdigest())

    def test_native_lit_core_sources(self):
        root=fx.OUT;dest=ROOT/'src/main/resources/assets/destiny2mod/native_vfx/lit_core'
        from export_native_shockwave import curves
        port=json.loads((root/'native_lit_core_port.json').read_text())
        self.assertEqual(port,json.loads((dest/'provenance.json').read_text()))
        self.assertEqual(port['targets'],4);self.assertTrue(port['runtime_installed']);self.assertFalse(port['blend_state_verified'])
        program=(root/'raw/80C23FD6.bin').read_bytes();_,writes,code=curves(program)
        self.assertEqual(port['program_sha256'],hashlib.sha256(program).hexdigest());self.assertEqual(port['program_hex'],code.hex())
        self.assertEqual(port['executed_writes'],[w for w in writes if w['expression']['kind']!='unresolved'])
        self.assertEqual(port['unresolved_writes'],[w for w in writes if w['expression']['kind']=='unresolved'])
        self.assertEqual(port['curves_glsl_sha256'],hashlib.sha256((dest/'curves.comp').read_bytes()).hexdigest())
        particle=(root/'raw/80FDA3BE.bin').read_bytes();material=(root/'raw/80FEA761.bin').read_bytes()
        self.assertEqual(fx.u32(particle,0),int(port['program'],16));self.assertEqual(fx.u32(particle,20),int(port['material'],16))
        for shader in port['shaders']:
            self.assertEqual(int(shader['shader'],16),fx.u32(material,0x48 if shader['file'].endswith('vert') else 0x2c8))
            self.assertEqual(shader['dxbc_sha256'],hashlib.sha256((root/f"shaders/{shader['shader']}.dxbc").read_bytes()).hexdigest())
            self.assertEqual(shader['glsl_sha256'],hashlib.sha256((dest/shader['file']).read_bytes()).hexdigest())
        for sampler in port['samplers']:
            self.assertEqual(sampler['sha256'],hashlib.sha256((root/f"raw/{sampler['buffer']}.bin").read_bytes()).hexdigest())
        dds=(dest/'80c23fd9.dds').read_bytes()
        self.assertEqual(dds,(root/'textures/80C23FD9.dds').read_bytes())
        self.assertEqual(port['textures'][0]['sha256'],hashlib.sha256(dds).hexdigest())
        self.assertEqual(struct.unpack_from('<I',dds,128)[0],72)

    def test_native_transparent_scope_sources(self):
        from audit_native_scopes import bindings
        root=fx.OUT;report=json.loads((root/'native_transparent_scopes.json').read_text())
        globals_data=(root/'raw/80B9E57C.bin').read_bytes()
        self.assertFalse(report['runtime_cb8_values_verified'])
        for scope in report['scopes']:
            self.assertEqual(f'{fx.u32(globals_data,scope["global_offset"]+12):08X}',scope['tag'])
            raw=(root/f"raw/{scope['tag']}.bin").read_bytes()
            self.assertEqual(scope['sha256'],hashlib.sha256(raw).hexdigest())
            self.assertEqual(scope['assignments'],bindings(bytes.fromhex(scope['pixel_code_hex'])))
            self.assertEqual(fx.u32(raw,0xb8),scope['pixel_cb_slot'])
            data=(root/f"raw/{scope['buffer']}.bin").read_bytes()
            self.assertEqual(scope['buffer_sha256'],hashlib.sha256(data).hexdigest())
            self.assertEqual(scope['defaults'],[list(v) for v in struct.iter_unpack('<4f',data)])

    def test_native_composite_sources(self):
        root=fx.OUT;report=json.loads((root/'native_composite_audit.json').read_text())
        source=(root/'raw/80B9E57C.bin').read_bytes()
        self.assertEqual(report['render_globals_sha256'],hashlib.sha256(source).hexdigest())
        self.assertFalse(report['runtime_order_verified']);self.assertFalse(report['core_mrt_runtime_installed'])
        self.assertEqual(len(report['pipelines']),8)
        for pipeline in report['pipelines']:
            row=pipeline['offset'];start=fx.ptr(source,row)
            self.assertEqual(source[start:source.index(b'\0',start)].decode('ascii'),pipeline['name'])
            self.assertEqual(f'{fx.u32(source,row+12):08X}',pipeline['tag'])
            material=(root/f"raw/{pipeline['tag']}.bin").read_bytes()
            self.assertEqual(pipeline['material_sha256'],hashlib.sha256(material).hexdigest())
            for stage in pipeline['stages']:
                offset=0x2c8 if stage['stage']=='pixel' else 0x368
                self.assertEqual(f'{fx.u32(material,offset):08X}',stage['shader'])
                self.assertEqual(stage['dxbc_sha256'],hashlib.sha256((root/f"shaders/{stage['shader']}.dxbc").read_bytes()).hexdigest())

    def test_native_core_provenance(self):
        from export_native_shockwave import curves
        root=fx.OUT;dest=ROOT/'src/main/resources/assets/destiny2mod/native_vfx/core'
        port=json.loads((root/'native_core_port.json').read_text())
        self.assertEqual(json.loads((dest/'provenance.json').read_text()),port)
        source=(root/'raw/80C23FD5.bin').read_bytes();_,writes,code=curves(source)
        self.assertEqual(port['program_sha256'],hashlib.sha256(source).hexdigest())
        self.assertEqual(port['program_hex'],code.hex())
        self.assertEqual(port['executed_writes'],[w for w in writes if w['expression']['kind']!='unresolved'])
        self.assertEqual(port['unresolved_writes'],[w for w in writes if w['expression']['kind']=='unresolved'])
        self.assertEqual(len(port['executed_writes']),19);self.assertEqual(len(port['unresolved_writes']),3)
        for flag in ['emitter_vm_complete','full_explosion','grenade_binding_verified']:self.assertFalse(port[flag])
        self.assertFalse(port['host_inputs']['lifetime_verified'])
        self.assertEqual(port['curves_glsl_sha256'],hashlib.sha256((dest/'curves.comp').read_bytes()).hexdigest())
        particle=(root/'raw/80FC6A40.bin').read_bytes();material=(root/'raw/80FDA820.bin').read_bytes()
        self.assertEqual(fx.u32(particle,0),int(port['program'],16));self.assertEqual(fx.u32(particle,20),int(port['material'],16))
        for shader in port['shaders']:
            self.assertEqual(int(shader['shader'],16),fx.u32(material,0x48 if shader['file'].endswith('vert') else 0x2c8))
            self.assertEqual(shader['dxbc_sha256'],hashlib.sha256((root/f"shaders/{shader['shader']}.dxbc").read_bytes()).hexdigest())
            self.assertEqual(shader['glsl_sha256'],hashlib.sha256((dest/shader['file']).read_bytes()).hexdigest())
        self.assertEqual([r['dxgi'] for r in port['textures']],[80,83,29])
        for record in port['textures']:
            dds=(dest/f"{record['tag'].lower()}.dds").read_bytes()
            self.assertEqual(dds,(root/f"textures/{record['tag']}.dds").read_bytes())
            self.assertEqual(record['sha256'],hashlib.sha256(dds).hexdigest())

    def test_native_shockwave_provenance(self):
        from export_native_shockwave import curves
        root=fx.OUT;dest=ROOT/'src/main/resources/assets/destiny2mod/native_vfx/shockwave'
        port=json.loads((root/'native_shockwave_port.json').read_text())
        self.assertEqual(json.loads((dest/'provenance.json').read_text()),port)
        source=(root/'raw/80BDE32B.bin').read_bytes()
        self.assertEqual(port['program_sha256'],hashlib.sha256(source).hexdigest())
        _,writes,code=curves(source)
        self.assertEqual(port['program_hex'],code.hex());self.assertEqual(port['all_writes'],writes)
        for channel in port['selected_curves'].values():self.assertIn(channel,writes)
        self.assertFalse(port['emitter_vm_complete']);self.assertFalse(port['grenade_binding_verified'])
        self.assertFalse(port['host_inputs']['lifetime_verified'])
        self.assertEqual(port['curves_glsl_sha256'],hashlib.sha256((dest/'curves.comp').read_bytes()).hexdigest())
        particle=(root/'raw/8152829E.bin').read_bytes();material=(root/'raw/8152C841.bin').read_bytes()
        self.assertEqual(fx.u32(particle,0),int(port['program'],16));self.assertEqual(fx.u32(particle,20),int(port['material'],16))
        for shader in port['shaders']:
            self.assertEqual(int(shader['shader'],16),fx.u32(material,0x48 if shader['file'].endswith('vert') else 0x2c8))
            self.assertEqual(shader['dxbc_sha256'],hashlib.sha256((root/f"shaders/{shader['shader']}.dxbc").read_bytes()).hexdigest())
            self.assertEqual(shader['glsl_sha256'],hashlib.sha256((dest/shader['file']).read_bytes()).hexdigest())
        for record in port['textures']:
            dds=(dest/f"{record['tag'].lower()}.dds").read_bytes()
            self.assertEqual(dds,(root/f"textures/{record['tag']}.dds").read_bytes())
            self.assertEqual(record['sha256'],hashlib.sha256(dds).hexdigest())
            self.assertEqual(record['dxgi'],struct.unpack_from('<I',dds,128)[0])

    def test_native_spark_stage_provenance(self):
        root=fx.OUT;dest=ROOT/'src/main/resources/assets/destiny2mod/native_vfx/spark'
        port=json.loads((root/'native_spark_port.json').read_text())
        self.assertEqual(json.loads((dest/'provenance.json').read_text()),port)
        self.assertFalse(port['grenade_binding_verified']);self.assertFalse(port['full_explosion'])
        self.assertEqual(len(port['stages']),4)
        edges=json.loads((root/'dependency_edges.json').read_text())
        def edge(tag,role):return next(e['target'] for e in edges if e['source']==tag and e['role']==role)
        particle=(root/'raw/80FC672B.bin').read_bytes()
        for stage in port['stages']:
            shader=stage['shader'];name=stage['stage']
            if name=='vertex':self.assertEqual(shader,edge('80FEA502','vs_shader_header'))
            else:
                offset={'birth':4,'update':8,'prepare':16}[name]
                self.assertEqual(shader,edge(f'{fx.u32(particle,offset):08X}','cs_shader_header'))
            self.assertEqual(stage['dxbc_sha256'],hashlib.sha256((root/f'shaders/{shader}.dxbc').read_bytes()).hexdigest())
            filename=name+('.vert' if name=='vertex' else '.comp')
            self.assertEqual(stage['glsl_sha256'],hashlib.sha256((dest/filename).read_bytes()).hexdigest())
        self.assertEqual(port['fragment_sha256'],hashlib.sha256((dest/'spark.frag').read_bytes()).hexdigest())
        self.assertEqual(port['pixel_sha256'],hashlib.sha256((root/'shaders/80BFDAB4.dxbc').read_bytes()).hexdigest())
        self.assertEqual(port['texture_sha256'],hashlib.sha256((dest.parent/'textures/80c70c86.dds').read_bytes()).hexdigest())

    def test_native_particle_port_provenance(self):
        root=fx.OUT
        port=json.loads((root/'native_particle_port.json').read_text())
        self.assertFalse(port['grenade_binding_verified'])
        self.assertFalse(port['native_animation_installed'])
        shipped=ROOT/'src/main/resources/assets/destiny2mod/native_vfx'
        self.assertEqual(json.loads((shipped/'particle_materials_86657.json').read_text()),port)
        self.assertEqual([p['node'] for p in port['materials']],[61,62])
        branch=json.loads((root/'arc_branch.json').read_text())
        for p in port['materials']:
            node=next(n for n in branch['nodes'] if n['group']=='work' and n['index']==p['node'])
            self.assertEqual(node['particle_systems'][0]['tag'],p['particle'])
            self.assertFalse(p['simulation_ported'])
            shader=(root/'shaders'/f"{p['pixel_shader']}.dxbc").read_bytes()
            self.assertEqual(p['pixel_sha256'],hashlib.sha256(shader).hexdigest())
            dds=(shipped/'textures'/f"{p['texture'].lower()}.dds").read_bytes()
            self.assertEqual(dds,(root/'textures'/f"{p['texture']}.dds").read_bytes())
            self.assertEqual(p['texture_dds_sha256'],hashlib.sha256(dds).hexdigest())
            self.assertEqual(struct.unpack_from('<I',dds,128)[0],80)
            sampler=(root/'raw'/f"{p['sampler']['buffer']}.bin").read_bytes()
            self.assertEqual(struct.unpack_from('<4I',sampler),(21,1,1,1))
            self.assertEqual(p['sampler']['sha256'],hashlib.sha256(sampler).hexdigest())

    def test_native_screen_port_provenance(self):
        root=fx.OUT
        port=json.loads((root/'native_screen_port.json').read_text())
        self.assertFalse(port['grenade_binding_verified'])
        self.assertFalse(port['engine_inputs_verified'])
        self.assertEqual(port['render_globals_sha256'],hashlib.sha256((root/'raw/80B9E57C.bin').read_bytes()).hexdigest())
        shipped=ROOT/'src/main/resources/assets/destiny2mod/native_vfx/radial_blur_86657.json'
        self.assertEqual(json.loads(shipped.read_text()),port)
        self.assertEqual([p['taps'] for p in port['pipelines']],[8,12,16])
        for p in port['pipelines']:
            material=(root/'raw'/f"{p['material']}.bin").read_bytes()
            self.assertEqual(p['material_sha256'],hashlib.sha256(material).hexdigest())
            self.assertEqual(f"{fx.u32(material,0x2c8):08X}",p['pixel_shader'])
            self.assertEqual(p['dxbc_sha256'],hashlib.sha256((root/'shaders'/f"{p['pixel_shader']}.dxbc").read_bytes()).hexdigest())
            glsl=ROOT/'src/main/resources/assets/minecraft/shaders/core'/f"{p['runtime_shader']}.fsh"
            self.assertEqual(p['glsl_sha256'],hashlib.sha256(glsl.read_bytes()).hexdigest())
            sampler=p['sampler'];data=(root/'raw'/f"{sampler['buffer']}.bin").read_bytes()
            self.assertEqual(sampler['sha256'],hashlib.sha256(data).hexdigest())
            self.assertEqual(struct.unpack_from('<4I',data),(0x14,3,3,3))
            self.assertFalse(p['expression_executed'])

    def setUp(self):
        self.root=fx.OUT
        self.branch=json.loads((self.root/'arc_branch.json').read_text())
        self.data=(self.root/'raw/80EF1C70.bin').read_bytes()

    def test_source_and_branch(self):
        self.assertEqual(hashlib.sha256(self.data).hexdigest(),self.branch['sequence_sha256'])
        graph=fx.sequence('80EF1C70',self.data,{})
        self.assertEqual(len(graph['work']),77)
        self.assertEqual(sum(bool(n['particle_systems']) for n in self.branch['nodes']),7)
        screens=[n for n in self.branch['nodes'] if 'screen_effect' in n]
        self.assertEqual(len(screens),3)
        blur=next(n for n in screens if n['name_hash']=='F301BBDC')
        self.assertAlmostEqual(blur['start_seconds'],.1,places=6)
        self.assertAlmostEqual(blur['duration_seconds'],.1,places=6)
        self.assertFalse(self.branch['runtime_installed'])
        self.assertFalse(self.branch['camera_scope_verified'])

    def test_reject_corrupt_pointer_and_count(self):
        damaged=bytearray(self.data);struct.pack_into('<q',damaged,24,len(damaged)*2)
        with self.assertRaises(ValueError):fx.sequence('80EF1C70',damaged,{})
        damaged=bytearray(self.data);p=fx.ptr(damaged,24)
        struct.pack_into('<Q',damaged,p+0x158,100001)
        with self.assertRaises(ValueError):fx.sequence('80EF1C70',damaged,{})

    def test_native_textures_are_unmodified(self):
        manifest=json.loads((self.root/'texture_manifest.json').read_text())
        self.assertGreaterEqual(len(manifest),14)
        for tex in manifest:
            raw=(self.root/'raw'/f'{tex["buffer_tag"]}.bin').read_bytes()
            dds=(self.root/'textures'/f'{tex["tag"]}.dds').read_bytes()
            self.assertEqual(dds[148:],raw)
            self.assertEqual(hashlib.sha256(raw).hexdigest(),tex['buffer_sha256'])
            self.assertEqual(hashlib.sha256(dds).hexdigest(),tex['dds_sha256'])
            self.assertEqual(struct.unpack_from('<I',dds,128)[0],tex['dxgi_format'])
            if tex['png_preview']:
                from PIL import Image
                with Image.open(self.root/'textures'/f'{tex["tag"]}.png') as image:
                    self.assertEqual(image.size,(tex['width'],tex['height']))
                    if tex['dxgi_format']==72:self.assertEqual(image.info['srgb'],0)

    def test_shader_container_integrity(self):
        manifest=json.loads((self.root/'shader_manifest.json').read_text())
        for shader in manifest:
            code=(self.root/'shaders'/f'{shader["header"]}.dxbc').read_bytes()
            self.assertEqual(hashlib.sha256(code).hexdigest(),shader['sha256'])
            self.assertEqual(code,(self.root/'raw'/f'{shader["bytecode_tag"]}.bin').read_bytes())
            count=struct.unpack_from('<I',code,28)[0]
            self.assertLessEqual(32+count*4,len(code))
            for i in range(count):
                offset=struct.unpack_from('<I',code,32+i*4)[0]
                self.assertGreaterEqual(offset,32+count*4)
                self.assertLessEqual(offset+8,len(code))
                size=struct.unpack_from('<I',code,offset+4)[0]
                self.assertLessEqual(offset+8+size,len(code))

    def test_references_and_inline_expressions(self):
        for tag in self.branch['dependency_tags']:
            self.assertTrue((self.root/'raw'/f'{tag}.bin').is_file(),tag)
        for edge in self.branch['edges']:
            source=(self.root/'raw'/f'{edge["source"]}.bin').read_bytes()
            if edge['offset']>=0:
                self.assertEqual(f'{fx.u32(source,edge["offset"]):08X}',edge['target'])
        for node in self.branch['nodes']:
            for expression in node['expressions']:
                rows=list(fx.array(self.data,expression['field_offset'],16 if expression['float4_constants'] is not None else 1,int(expression['element_class'],16)))
                self.assertEqual(len(rows),expression['count'])
                raw=bytes.fromhex(expression['raw_hex'])
                self.assertEqual(raw,self.data[rows[0]:rows[0]+len(raw)])
                self.assertEqual(hashlib.sha256(raw).hexdigest(),expression['sha256'])


if __name__=='__main__':unittest.main()
