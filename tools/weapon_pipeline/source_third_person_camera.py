"""Compile current authored camera tracks with the retained native sampler.

The selected Work21 track is an explicit Minecraft binding. Its original
creator is not recovered. Current package bytes and the 245048 execution
backend are recorded separately; no Minecraft process is started.
"""
import argparse
import hashlib
import json
import math
from pathlib import Path
import struct

from divinity_current_native_index import BASE, CurrentNativeIndex


def sha(data):
    return hashlib.sha256(data).hexdigest()


class Sampler:
    def __init__(self, native):
        import unicorn as uc
        import unicorn.x86_const as xr
        self.xr = xr
        self.vm = uc.Uc(uc.UC_ARCH_X86, uc.UC_MODE_64)
        self.vm.mem_map(BASE, (len(native.image)+4095) & ~4095)
        self.vm.mem_write(BASE, native.image)
        # The offline bootstrap has a cold SIMD data bank. The cubic helper's
        # two-vector is loaded from this image's read-only SIMD constant, not
        # from the cold zeros. This does not recover the live initializer.
        two = native.image[0x218D640:0x218D650]
        if struct.unpack('<4f', two) != (2., 2., 2., 2.):
            raise ValueError('Original read-only cubic two-vector differs')
        self.vm.mem_write(BASE+0x302F9D0, two)
        self.heap = 0x70000000
        self.vm.mem_map(self.heap, 0x20000)
        self.stop, self.stack = self.heap+0x1F000, self.heap+0x18000-8

        def cookie(vm, address, size, _):
            if address == BASE+0x1AAE150:
                sp = vm.reg_read(xr.UC_X86_REG_RSP)
                vm.reg_write(xr.UC_X86_REG_RIP,
                             struct.unpack('<Q', vm.mem_read(sp, 8))[0])
                vm.reg_write(xr.UC_X86_REG_RSP, sp+8)
        self.vm.hook_add(uc.UC_HOOK_CODE, cookie)

    def track(self, raw):
        if struct.unpack_from('<Q', raw)[0] != len(raw):
            raise ValueError('Track length differs')
        count = struct.unpack_from('<I', raw, 8)[0]
        start = 32+struct.unpack_from('<q', raw, 16)[0]
        if count < 4 or start < 32 or start+count*32 > len(raw):
            raise ValueError('Camera track extent differs')
        if struct.unpack_from('<I', raw, start-8)[0] != 0x80806076:
            raise ValueError('Camera track row schema differs')
        self.vm.mem_write(self.heap+0x1000, raw[start:start+count*32])
        self.vm.mem_write(self.heap, struct.pack('<QQ', count, self.heap+0x1000))
        return count

    def call(self, rva, scalar):
        v, x = self.vm, self.xr
        v.mem_write(self.stack, struct.pack('<Q', self.stop))
        v.reg_write(x.UC_X86_REG_RSP, self.stack)
        v.reg_write(x.UC_X86_REG_RCX, self.heap)
        v.reg_write(x.UC_X86_REG_XMM1,
                    struct.unpack('<I', struct.pack('<f', scalar))[0])
        v.reg_write(x.UC_X86_REG_R8, self.heap+0x2000)
        v.reg_write(x.UC_X86_REG_R9, self.heap+0x2040)
        v.emu_start(BASE+rva, self.stop, count=100000)
        if v.reg_read(x.UC_X86_REG_RIP) != self.stop:
            raise ValueError('Original camera sampler did not return')
        return struct.unpack('<f', v.reg_read(x.UC_X86_REG_XMM0)
                             .to_bytes(16, 'little')[:4])[0]

    def sample(self, pitch):
        # D1939430 passes the view quaternion's signed pitch component, not
        # sin(full Euler pitch). Using the latter incorrectly clamps at 45deg.
        parameter = self.call(0xD13E70, math.sin(math.radians(pitch)/2))
        self.call(0xD07FF0, parameter)
        q = struct.unpack('<4f', self.vm.mem_read(self.heap+0x2000, 16))
        p = struct.unpack('<4f', self.vm.mem_read(self.heap+0x2040, 16))
        if not all(math.isfinite(v) for v in (*p, *q)):
            raise ValueError('Cold/unsupported native camera output rejected')
        if abs(sum(v*v for v in q)-1) > 1.e-4:
            raise ValueError('Original camera view quaternion is not unit')
        return [*p[:3], *q]


def build(tracks, image, image_sha, output, report):
    manifest = json.loads((tracks/'tracks.json').read_text(encoding='utf-8-sig'))
    if manifest['source_version'] != '245114.26.10.13.2000.v500_live.main':
        raise ValueError('Current camera source version differs')
    native = CurrentNativeIndex(image, image_sha)
    sampler = Sampler(native)
    sources = {row['tag']: row for row in manifest['tracks']}
    profiles = {}
    for tag in ('80CEBA7F', '80C0C040'):
        raw = (tracks/(tag+'.bin')).read_bytes()
        if sha(raw) != sources[tag]['sha256'].lower():
            raise ValueError('Current camera source bytes differ')
        count = sampler.track(raw)
        rows = [sampler.sample(-90+i*.25) for i in range(721)]
        # Midpoints quantify only the table interpolation adapter, separately
        # from source sampling and visual acceptance.
        error = 0.
        for i in range(720):
            actual = sampler.sample(-90+(i+.5)*.25)
            error = max(error, *(abs(actual[k]-(rows[i][k]+rows[i+1][k])*.5)
                                for k in range(3)))
        profiles[tag] = dict(source_sha256=sha(raw), source_rows=count,
                             pitch_min=-90, pitch_step=.25, samples=rows,
                             midpoint_position_error_metres=error)
    result = dict(schema=1, source_version=manifest['source_version'],
        selected_track='80CEBA7F', selection='MC_adapter_original_Work21_track',
        original_creator_recovered=False, source_axes='+Xforward,+Yleft,+Zup',
        units='source_metres_to_MC_blocks_1_to_1',
        view_quaternion='wxyz; inverse rotates source +X to camera world forward',
        backend_version='245048.26.10.05.2202.v500_live.main',
        backend_sha256=native.sha256, backend_live_initializer_recovered=False,
        cubic_two_vector=dict(cold_rva='0302F9D0', readonly_rva='0218D640',
                              bits='40000000', external_camera_value=False),
        original_samplers=['00D13E70', '00D07FF0', '0022D950'],
        profiles=profiles, fov_override_recovered=False)
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(json.dumps(result, separators=(',', ':'), allow_nan=False)+'\n', encoding='utf-8')
    report.write_text(json.dumps(dict(source=manifest, output=str(output),
        output_sha256=sha(output.read_bytes()), selected_track=result['selected_track'],
        selection=result['selection'], original_creator_recovered=False,
        backend_live_initializer_recovered=False, native_security_cookie_only_stub=True,
        interpolation_errors={k:v['midpoint_position_error_metres'] for k,v in profiles.items()},
        native_camera_world_anchor_recovered=False, MC_run=False, visual_acceptance=False),
        indent=2)+'\n', encoding='utf-8')
    print(json.dumps(dict(output=str(output), bytes=output.stat().st_size,
                         interpolation_errors={k:v['midpoint_position_error_metres'] for k,v in profiles.items()})))


if __name__ == '__main__':
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--tracks', type=Path, required=True)
    p.add_argument('--image', type=Path, required=True)
    p.add_argument('--image-sha', required=True)
    p.add_argument('--output', type=Path, required=True)
    p.add_argument('--report', type=Path, required=True)
    a = p.parse_args()
    build(a.tracks, a.image, a.image_sha, a.output, a.report)
