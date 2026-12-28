"""Bounded source-DXBC preview of the two target-response GPU particle layers.

This is an inspection artifact, not a Judgment binding or a production renderer.
Birth, update, preparation, vertex and pixel instructions are the extracted DXBC.
Unknown engine inputs are an explicit preview contract, never silently inferred.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import ctypes as c
import hashlib
import json
import struct
import sys
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw

ROOT = _project_path(Path(__file__)).resolve().parents[2]
sys.path[:0] = [str(_project_path(ROOT / 'tools/tests')), str(_project_path(ROOT / 'tools/weapon_pipeline'))]
import native_d3d_oracle as d3d
from native_d3d_oracle import Oracle, P, U, L, Mapped, check, call
from reticle_material import decode, evaluate, prune_vector_lanes
from particle_curves import decode as decode_particle, Machine

BASE = _project_path(ROOT / 'build/divinity-world-cage-20261008')
COMPUTE = _project_path(BASE / 'target-compute/compute')
RASTER = _project_path(BASE / 'target-particles/materials')
OUT = _project_path(BASE / 'native-layer-preview')


def sha(data):
    return hashlib.sha256(data).hexdigest()


class ParticleOracle(Oracle):
    def dispatch(self, dxbc, constants, count, stride, state=None, source_slot=0,
                 noise_slot=None, field_slots=()):
        """Execute original typed-buffer DXBC with declared resource bindings."""
        mark = len(self.objects)
        shader = P(); raw = c.create_string_buffer(dxbc)
        check(call(self.device, 18, L, P, c.c_size_t, P, c.POINTER(P))(
            raw, len(dxbc), None, c.byref(shader)))
        self.objects.append(shader)
        output = self.buffer(size=count * stride * 16, bind=128)
        uav = self.view(output, count * stride, True)
        for slot, values in constants.items():
            buffer = self.buffer(np.asarray(values, dtype='f4'), bind=4)
            call(self.context, 71, None, U, U, c.POINTER(P))(slot, 1, c.byref(buffer))
        if state is not None:
            source = self.buffer(state, bind=8); srv = self.view(source, state.size // 4)
            call(self.context, 67, None, U, U, c.POINTER(P))(source_slot, 1, c.byref(srv))
        for slot in field_slots:
            srv = self.texture([0, 0, 0, 0])
            call(self.context, 67, None, U, U, c.POINTER(P))(slot, 1, c.byref(srv))
        if noise_slot is not None:
            # Source subtracts .5: neutral .5 is zero noise, zero is a force.
            srv = self.volume(np.full((1, 1, 1, 4), .5, dtype='f4'))
            call(self.context, 67, None, U, U, c.POINTER(P))(noise_slot, 1, c.byref(srv))
        sampler = P()
        desc = c.create_string_buffer(struct.pack('<4IfII6f', 21, 1, 1, 1, 0, 1, 1, 0, 0, 0, 0, 0, 16))
        check(call(self.device, 23, L, P, c.POINTER(P))(desc, c.byref(sampler)))
        self.objects.append(sampler)
        call(self.context, 70, None, U, U, c.POINTER(P))(0, 1, c.byref(sampler))
        call(self.context, 68, None, U, U, c.POINTER(P), c.POINTER(U))(0, 1, c.byref(uav), None)
        call(self.context, 69, None, P, P, U)(shader, None, 0)
        call(self.context, 41, None, U, U, U)((count + 63) // 64, 1, 1)
        read = self.buffer(size=count * stride * 16, staging=True)
        call(self.context, 47, None, P, P)(read, output)
        mapped = Mapped()
        check(call(self.context, 14, L, P, U, U, U, c.POINTER(Mapped))(read, 0, 1, 0, c.byref(mapped)))
        result = np.frombuffer(c.string_at(mapped.data, count * stride * 16), 'f4').copy().reshape(count, stride, 4)
        call(self.context, 15, None, P, U)(read, 0)
        call(self.context, 110, None)()
        for obj in reversed(self.objects[mark:]):
            call(obj, 2, U)()
        del self.objects[mark:]
        if not np.isfinite(result).all():
            raise ValueError('Native particle output contains non-finite values')
        return result

    def draw_source_blend(self, *args, **kwargs):
        """Retain original ONE / INV_SRC_ALPHA blend without altering shared oracle."""
        desc = c.create_string_buffer(struct.pack('<2I', 0, 1) +
            8 * struct.pack('<7I4B', 1, 2, 6, 1, 2, 6, 1, 15, 0, 0, 0))
        blend = P(); check(call(self.device, 20, L, P, c.POINTER(P))(desc, c.byref(blend)))
        original_call = d3d.call
        def scoped_call(obj, index, result, *types):
            fn = original_call(obj, index, result, *types)
            if obj is self.context and index == 35:
                return lambda state, factor, mask: fn(blend if state is None else state, factor, mask)
            return fn
        d3d.call = scoped_call
        try:
            return self.draw(*args, **kwargs)
        finally:
            d3d.call = original_call
            call(blend, 2, U)()


def stage_constants(stage):
    vm = decode(dict(stage, tfx_bytecode=stage['bytecode']))
    if vm['status'] != 'decoded':
        raise ValueError(vm)
    inputs = {'global_channel:41': [1]*4, 'global_channel:37': [0]*4,
              '26:1:vec4': [0, 3, 1, 0], '26:4:vec4': [0, 3, 1, 0],
              '27:77:float': 1.0}
    cb = np.asarray(stage['cbuffer'], dtype='f4').copy()
    for slot, output in vm['outputs'].items():
        cb[int(slot)] = evaluate(prune_vector_lanes(output['expression']), inputs)
    return cb, vm


def source_textures(stage):
    result = {}; evidence = []
    for entry in stage['textures']:
        levels = []
        for mip in entry['native_mips']['levels']:
            path = _project_path(Path(mip['file'])); raw = path.read_bytes()
            values = np.asarray(Image.open(path).convert('RGBA'), dtype='f4') / 255
            if entry['srgb']:
                values[..., :3] = np.where(values[..., :3] > .04045,
                    ((values[..., :3] + .055) / 1.055)**2.4, values[..., :3] / 12.92)
            levels.append(values)
            evidence.append(dict(tag=entry['tag'], slot=entry['slot'], mip=mip['mip'], sha256=sha(raw)))
        result[entry['slot']] = {'native_mips': levels}
    return result, evidence


def render(oracle, material, attributes, size=384):
    vs, vvm = stage_constants(material['stages']['Vertex'])
    ps, pvm = stage_constants(material['stages']['Pixel'])
    identity = np.eye(4, dtype='f4')
    projection = np.zeros((8, 4), dtype='f4')
    projection[:4] = np.diag([.65, .65, .1, 1]).astype('f4')
    projection[3, 2] = .5
    projection[4, :3] = [0, 1, 0]; projection[5, :3] = [1, 0, 0]
    projection[6, :3] = [0, 0, 1]; projection[7, :3] = [0, 0, 10]
    pixel_view = np.zeros((13, 4), dtype='f4'); pixel_view[12, 2:] = 1 / size
    depth = np.array([[.01, 0, 0, 0]], dtype='f4')
    textures, proof = source_textures(material['stages']['Pixel'])
    original_sampler = struct.pack('<4IfII6f', 21, 1, 1, 1, -.5, 1, 1, 0, 0, 0, 0, 0, 16)
    name = material['material']
    result = oracle.draw_source_blend((RASTER / f'{name}_Vertex.bin').read_bytes(),
        (RASTER / f'{name}_Pixel.bin').read_bytes(), attributes,
        {0: vs, 1: identity, 12: projection},
        {0: ps, 2: depth, 8: np.ones((8, 4), 'f4'), 12: pixel_view, 13: np.ones((2, 4), 'f4')},
        {}, size=(size, size), scene_textures={**textures, 11: [0]*4, 13: [0]*4,
            20: [0, 0, 0, 1], 21: np.zeros((1, 1, 1, 4), 'f4')},
        scene_samplers={1: original_sampler, 2: original_sampler, 3: original_sampler, 4: original_sampler})
    if not np.isfinite(result).all():
        raise ValueError('Native material output contains non-finite values')
    return result, dict(native_mips=proof, vertex_tfx_inputs=vvm['inputs'], pixel_tfx_inputs=pvm['inputs'],
        vertex_dxbc_sha256=sha((RASTER / f'{name}_Vertex.bin').read_bytes()),
        pixel_dxbc_sha256=sha((RASTER / f'{name}_Pixel.bin').read_bytes()))


def cpu_vm_snapshot(tick, count=64):
    """Evaluate all nonempty source VM stages with fully declared scratch banks.

    The latest CPU engine ABI is unresolved. The position adapter deliberately
    models the audited old sphere helper, and is not labelled current native FX.
    """
    raw = (_project_path(BASE/'target-particles/raw/80A5B97D.bin')).read_bytes()
    program = decode_particle(raw); attributes = []; lifetimes = []; starts = []
    for index in range(count):
        vm = Machine(program, {'414428AF': 1.}, 137+index)
        # Explicit diagnostic bank seed. Bank6 remains only immutable defaults.
        for bank, registers in ((0, 1), (1, 14), (2, 8), (5, 2)):
            for reg in range(registers):
                vm.banks[bank, reg] = np.zeros(4)
        rng = np.random.default_rng(137+index)
        for reg in (9, 10, 11):
            vm.banks[1, reg] = rng.uniform(0, 1, 4)
        vm.stage(0); vm.stage(1); vm.stage(6); vm.stage(2)
        radius = max(.001, vm.banks[2, 3][3]); speed = vm.banks[2, 2][3]
        cube = np.array([vm.evaluate({'op':'random'})[0]*2-1 for _ in range(3)])
        position = cube / np.linalg.norm(cube) * radius * np.array([1, 3, 1])
        velocity = position / np.linalg.norm(position) * speed
        vm.banks[2, 3][:3] = position; vm.banks[2, 2][:3] = velocity
        starts.append(position.tolist()); lifetime = vm.banks[0, 0][2]
        lifetimes.append(float(lifetime)); vm.stage(3)
        # Declared preview-only integration and normalized age; no engine claim.
        vm.banks[1, 4][:3] += vm.banks[1, 3][:3] * tick/60
        vm.banks[1, 3][3] = tick/60/lifetime
        vm.stage(4); vm.stage(5); vm.stage(7)
        attributes.append([vm.banks[1, reg].tolist() for reg in range(14)])
    result = np.asarray(attributes, 'f4')
    if not np.isfinite(result).all():
        raise ValueError('CPU VM diagnostic produced non-finite attributes')
    return result, dict(program='80A5B97D', program_sha256=sha(raw), source_vm_stages=list(range(8)),
        original_current_cpu_abi_verified=False, scratch_input_contract={
            'banks_0_1_2_5': 'Explicit zeros except bank1 regs9,10,11 seeded uniform float4; not original engine initialization',
            'bank6': 'Only original immutable defaults', 'channel_414428AF': 1,
            'shape': 'Explicit old 86657 sphere-selector adapter: normalize(LCG randomCube)*radius*[1,3,1]',
            'velocity': 'Explicit old radial velocity adapter',
            'age_and_motion': 'Explicit linear integration tick/60 and normalized lifetime age'},
        initial_positions=starts, lifetimes=lifetimes)


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    cm = {m['material']: m for m in json.loads((COMPUTE / 'materials.json').read_text())}
    rm = {m['material']: m for m in json.loads((RASTER / 'materials.json').read_text())}
    count = 128; dt = np.float32(1/60); oracle = ParticleOracle(); rows = []; panels = []
    try:
        for particle, mats, state_stride, render_stride, raster in [
            ('80A5B993', ['80A5B98D', '80A5B98E', '80A5B98F'], 3, 7, '80A5B990'),
            ('80A5B9A4', ['80A5B996', '80A5B997', '80A5B99A'], 4, 8, '80A5B99B')]:
            programs = [(COMPUTE / f'{name}_Compute.bin').read_bytes() for name in mats]
            for name, code in zip(mats, programs):
                if sha(code) != cm[name]['dxbc_sha256']:
                    raise ValueError('Compute source identity differs')
            birth, update, prepare = [np.asarray(cm[name]['cbuffer'], 'f4').copy() for name in mats]
            birth[89, 0] = count; birth[21, 0] = 137; birth[19] = birth[23] = birth[24] = birth[91] = 0
            frames = np.zeros((64, 4), 'f4'); frames[32:, 3] = 1
            state = oracle.dispatch(programs[0], {0: birth, 9: frames, 10: np.zeros((2, 4), 'f4')}, count, state_stride)
            radii = np.linalg.norm(state[:, 1, :3], axis=1)
            expected = .25 if state_stride == 3 else 1.
            if np.max(abs(radii-expected)) > .00001:
                raise ValueError('Original DXBC birth shell differs')
            update[89, 0] = count; update[90] = update[91] = update[23] = 0
            update[22] = dt; update[25:29] = np.eye(4, dtype='f4')
            for slot in ([155, 169] if state_stride == 3 else [158, 182]):
                update[slot] = dt
            prepare[88, 0] = count; prepare[89] = prepare[90] = 0
            prepare[3, 0] = 1; prepare[4] = [0, 3, 1, 0]
            for tick in range(1, 40):
                state = oracle.dispatch(programs[1], {0: update, 9: np.zeros((32, 4), 'f4')}, count,
                    state_stride, state=state, source_slot=0 if state_stride == 3 else 2,
                    noise_slot=1 if state_stride == 3 else 3,
                    field_slots=(2, 3) if state_stride == 3 else (0, 1, 4, 5))
                if tick not in (3, 15, 39):
                    continue
                attributes = oracle.dispatch(programs[2], {0: prepare}, count, render_stride, state=state)
                image, proof = render(oracle, rm[raster], attributes)
                path = OUT / f'{particle}-t{tick:02d}.npy'; np.save(path, image)
                rgb = np.maximum(image[..., :3], 0); rgb = rgb / (1 + rgb)
                rgb = np.where(rgb <= .0031308, rgb*12.92, 1.055*rgb**(1/2.4)-.055)
                panel = Image.fromarray(np.uint8(np.clip(rgb, 0, 1)*255), 'RGB')
                label = Image.new('RGB', (384, 24), '#111111')
                ImageDraw.Draw(label).text((8, 5), f'{particle} original DXBC, t={tick/60:.2f}s', fill='white')
                combined = Image.new('RGB', (384, 408)); combined.paste(label); combined.paste(panel, (0, 24)); panels.append(combined)
                panel.save(OUT / f'{particle}-t{tick:02d}.png')
                rows.append(dict(particle=particle, tick=tick, image=str(path), image_sha256=sha(path.read_bytes()),
                    birth_radius_min=float(radii.min()), birth_radius_max=float(radii.max()),
                    pixel_max=float(image.max()), nonzero_pixels=int(np.count_nonzero(np.max(abs(image), axis=2)>1e-7)),
                    state_min=state.min(axis=0).tolist(), state_max=state.max(axis=0).tolist(), raster=proof,
                    compute_sha256=[sha(code) for code in programs]))
        for tick in (3, 15, 39):
            attributes, vmproof = cpu_vm_snapshot(tick)
            image, proof = render(oracle, rm['80A5B758'], attributes)
            path = OUT/f'80A5B984-CPU-adapter-t{tick:02d}.npy'; np.save(path, image)
            rgb = np.maximum(image[..., :3], 0); rgb = rgb/(1+rgb)
            rgb = np.where(rgb<=.0031308, rgb*12.92, 1.055*rgb**(1/2.4)-.055)
            panel = Image.fromarray(np.uint8(np.clip(rgb, 0, 1)*255), 'RGB')
            label = Image.new('RGB', (384, 24), '#321b00')
            ImageDraw.Draw(label).text((8, 5), f'80A5B984 source VM + CPU adapter, t={tick/60:.2f}s', fill='white')
            combined = Image.new('RGB', (384, 408)); combined.paste(label); combined.paste(panel, (0, 24)); panels.append(combined)
            panel.save(OUT/f'80A5B984-CPU-adapter-t{tick:02d}.png')
            rows.append(dict(particle='80A5B984', tick=tick, image=str(path), image_sha256=sha(path.read_bytes()),
                pixel_max=float(image.max()), nonzero_pixels=int(np.count_nonzero(np.max(abs(image),axis=2)>1e-7)),
                raster=proof, cpu_vm=vmproof))
    finally:
        oracle.close()
    sheet = Image.new('RGB', (384*3, 408*3))
    for i, panel in enumerate(panels):
        sheet.paste(panel, (i%3*384, i//3*408))
    sheet.save(OUT / 'original-target-gpu-layers.png')
    receipt = dict(status='executed', rows=rows, production_enabled=False, judgment_dispatch_verified=False,
        original_cpu_emitter_abi_verified=False, coordinate_contract='Explicit preview local origin, identity emitter transforms, camera (0,0,10), view basis right=(1,0,0), up=(0,1,0), forward=(0,0,1); original VS computes billboard geometry; orthographic projection .65/.65/.1 and z offset .5.',
        explicit_adapters=dict(particles=count, birth_seed=137, fixed_dt=float(dt), visibility=1,
            emitter_distance_vector=[0,3,1,0], target_translation=[0,0,0], emitter_motion=[0,0,0],
            source_noise_texture='80D8A478 NOT evaluated: explicit neutral .5 volume',
            scene_force_fields='explicit zero 2D fields', scene_depth='explicit far reciprocal .01',
            fog='explicit zero', exposure='explicit one', global_channel_41=[1]*4, global_channel_37=[0]*4),
        restored_scope='Source DXBC computation and source material/texture/VS/PS/blend evaluation only; no claim of native dispatcher, CPU ABI, source engine scene or target accessor restoration.',
        preview_sha256=sha((OUT/'original-target-gpu-layers.png').read_bytes()))
    (OUT/'receipt.json').write_text(json.dumps(receipt, indent=2), encoding='utf8')
    print(json.dumps({'status':receipt['status'], 'cases':len(rows), 'nonzero_pixels':[r['nonzero_pixels'] for r in rows], 'preview':str(OUT/'original-target-gpu-layers.png')}))


if __name__ == '__main__':
    main()
