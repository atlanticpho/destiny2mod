"""Current owned scope namespace-import audit and original lookup oracle.

This never substitutes a same-hash producer from another weapon. It executes
the current unmodified E4330/E2D30 lookup over the actual source tables, using
only an explicit resource-pool fixture. Missing namespace publishers are evidence
about this selected source closure, not proof that the original live actor has
no additional gameplay/trait components.

The +178 source table's 'parent' label is not proof of a parent actor. The
811C9DC5 namespace is empty/default; only 5F6317D5 names 'parent'.
"""
import argparse
import struct
from pathlib import Path

from unicorn import x86_const as x

from check_bow_current_object_vm import ObjectOracle
from divinity_current_native_index import BASE, CurrentNativeIndex
from source_material_object_scope import source_objects
from source_motion import write, sha


LOOKUP = 0xE4330
PARENT_RANGE = 0xE2D30


class LookupOracle(ObjectOracle):
    def __init__(self, index):
        super().__init__(index)
        self.source = 0x40000000
        self.u.mem_map(self.source, 0x100000)
        # Both helpers resolve their resource through this same original slot.
        slots = []
        for at in (0xE4365, 0xE2D73):
            if index.image[at:at+3] != b'\x48\x8b\x05':
                raise ValueError('Current lookup resource-pool instruction changed')
            slots.append(BASE+at+7+struct.unpack_from('<i', index.image, at+3)[0])
        if len(set(slots)) != 1:
            raise ValueError('Current lookup helpers use different resource pools')
        self.pool_slot = slots[0]

    def prepare(self, blob):
        if len(blob) > 0x100000:
            raise ValueError('Owned graph exceeds bounded fixture')
        body = 24+struct.unpack_from('<q', blob, 24)[0]
        if struct.unpack_from('<I', blob, body-4)[0] != 0x80809597:
            raise ValueError('Owned channel graph schema differs')
        self.u.mem_write(self.source, blob)
        h = self.heap
        self.u.mem_write(h, bytes(0x4000))
        # A single original resource-cache entry. Handle zero, stride zero,
        # relocation mask zero: resolution lands on the immutable source bytes.
        self.u.mem_write(self.pool_slot, struct.pack('<Q', h+0x1000))
        self.u.mem_write(h+0x1000, struct.pack('<Q', h+0x2000))
        self.u.mem_write(h+0x2008, struct.pack('<Q', self.source))
        self.u.mem_write(h, struct.pack('<IQ', 0, 0)+struct.pack('<I', 0))
        self.u.mem_write(h+8, struct.pack('<Q', body))

    def invoke(self, rva, key, parent=False):
        h = self.heap
        self.u.mem_write(h+0x100, struct.pack('<I', int(key, 16)))
        self.u.mem_write(h+0x110, struct.pack('<ii', -1234, -5678))
        rsp = self.stack+0xF008
        self.u.mem_write(rsp, struct.pack('<Q', self.stop))
        for reg, value in ((x.UC_X86_REG_RSP, rsp), (x.UC_X86_REG_RCX, h),
                           (x.UC_X86_REG_RDX, h+0x100),
                           (x.UC_X86_REG_R8, h+0x110),
                           (x.UC_X86_REG_R9, h+0x114)):
            self.u.reg_write(reg, value)
        self.u.emu_start(BASE+rva, self.stop, count=30000)
        if self.u.reg_read(x.UC_X86_REG_RIP) != self.stop:
            raise ValueError('Current original lookup did not return')
        result = self.u.reg_read(x.UC_X86_REG_RAX) & 0xFFFFFFFF
        if parent:
            return dict(found=bool(result & 0xFF),
                        first=struct.unpack('<i', self.u.mem_read(h+0x110, 4))[0],
                        last=struct.unpack('<i', self.u.mem_read(h+0x114, 4))[0])
        return result if result != 0xFFFFFFFF else -1


def run(roots, out):
    out = Path(out)
    out.mkdir(parents=True, exist_ok=True)
    index = CurrentNativeIndex()
    oracle = LookupOracle(index)
    cases, weapons = [], []
    wanted = {'DC11C6CF', '3592477A'}
    for root in map(Path, roots):
        objects, selection = source_objects(root)
        graph_proofs = []
        for obj in objects:
            raw = root/'source/raw'/(obj['component']+'.bin')
            blob = raw.read_bytes()
            if sha(blob) != obj['sha256']:
                raise ValueError('Scoped source graph SHA changed')
            oracle.prepare(blob)
            # Check every actual original local export, not merely negatives.
            for entry in obj['namespace_tables']['local']:
                result = oracle.invoke(LOOKUP, entry['hash'])
                if result != entry['channel_index']:
                    raise AssertionError((obj['id'], entry, result))
                cases.append(dict(object=obj['id'], kind='local_positive',
                                  key=entry['hash'], native_result=result))
            for key in wanted:
                result = oracle.invoke(LOOKUP, key)
                matches = [e for e in obj['namespace_tables']['local'] if e['hash'] == key]
                expected = matches[0]['channel_index'] if matches else -1
                if result != expected:
                    raise AssertionError((obj['id'], key, expected, result))
                cases.append(dict(object=obj['id'], kind='owned_parent_candidate',
                                  key=key, native_result=result))
            for namespace in {e['namespace'] for e in obj['namespace_tables']['parent']}:
                result = oracle.invoke(PARENT_RANGE, namespace, True)
                expected = [i for i, e in enumerate(obj['namespace_tables']['parent'])
                            if e['namespace'] == namespace]
                if not result['found'] or (result['first'], result['last']) != (min(expected), max(expected)):
                    raise AssertionError((obj['id'], namespace, expected, result))
                cases.append(dict(object=obj['id'], kind='parent_namespace_positive',
                                  namespace=namespace, native_result=result))
            relevant = wanted & obj['channels'].keys()
            graph_proofs.append(dict(id=obj['id'], kind=obj['kind'], owner=obj['owner'],
                component=obj['component'], sha256=obj['sha256'],
                exports=obj['namespace_tables']['local'],
                relevant_channels={key:obj['channels'][key] for key in sorted(relevant)},
                relevant_imports=[e for e in obj['namespace_tables']['parent']
                                  if e['target_hash'] in wanted]))
        imports = []
        for obj in objects:
            for e in obj['namespace_tables']['parent']:
                if e['target_hash'] not in wanted:
                    continue
                candidates = [dict(object=other['id'], entry=export)
                    for other in objects if other['id'] != obj['id']
                    for export in other['namespace_tables']['local']
                    if (export['namespace'], export['hash']) == (e['namespace'], e['hash'])]
                imports.append(dict(consumer=obj['id'], entry=e,
                                    owned_producer_candidates=candidates,
                                    provider_recovered=len(candidates) == 1))
        weapons.append(dict(root=str(root), selected_art=selection, graphs=graph_proofs,
                            parent_imports=imports,
                            original_live_actor_component_set_recovered=False))
    for rva in (LOOKUP, PARENT_RANGE, 0xE3450):
        index.dump(rva, out/f'current-{rva:08X}.asm')
    report = dict(schema=1, status='passed', current_image_sha256=index.sha256,
        lookup_rva=f'{LOOKUP:08X}', parent_range_rva=f'{PARENT_RANGE:08X}',
        native_instructions_unmodified=True, runtime_function_stubs=[],
        fixture='Explicit single-entry resource pool over actual immutable owned source graph bytes',
        cases=cases, case_count=len(cases), weapons=weapons,
        original_gameplay_producers_verified=False,
        missing_export_is_not_proof_of_original_live_zero=True,
        cross_weapon_same_hash_substitution_allowed=False)
    write(out/'report.json', report)
    print('BOW_OWNED_PARENT_PROVIDERS_CURRENT passed', len(cases), 'original lookup cases')
    return report


if __name__ == '__main__':
    parser = argparse.ArgumentParser()
    parser.add_argument('roots', nargs='+')
    parser.add_argument('--out', required=True)
    args = parser.parse_args()
    run(args.roots, args.out)
