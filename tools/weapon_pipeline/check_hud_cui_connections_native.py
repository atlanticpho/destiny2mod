"""Compare source connection installation with the original SK2999 loader.

Executes recursive loading, sorting, lookup, replacement and connection record
construction. UI components are fixture identities; property writes, component
setup and runtime notifications are not executed.
"""
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import struct
from collections import Counter
from pathlib import Path
from check_hud_cui_hierarchy_native import NativeHierarchy, IMAGE_SHA
from hud_cui_composition import from_index
from hud_cui_hierarchy import load_plan
from hud_cui_connections import install_connections
from hud_cui_groups import DEFAULT_KEYS
from source_motion import write


class NativeConnections(NativeHierarchy):
    def __init__(self, image, source, root, profile):
        super().__init__(image, source, root, profile)
        self.nodes = 0x1c0000000
        self.uc.mem_map(self.nodes, 0x220000)
        self.uc.mem_write(self.base+0x207ff10, struct.pack('<Q', self.heap+0x300))

    def skip(self, uc, address, size, user):
        if address in (self.base+0x13b2f10, self.base+0x13b5cb0):
            return  # Execute native sorting and connection installation.
        super().skip(uc, address, size, user)

    def enter_groups(self, uc, address, size, user):
        super().enter_groups(uc, address, size, user)
        uc.mem_write(self.heap+0x2040, struct.pack('<QQ', self.nodes, self.nodes+0x10000))

    def run_graph(self, graph, node_range):
        count = max(n['node'] for n in graph['nodes'])
        data = bytearray(0x220000)
        for node in {n['node'] for n in graph['nodes']} | {0}:
            if not 0 <= node < 5120:
                raise ValueError('Native fixture node-vector limit')
            pointer = self.nodes+0x10000+node*0x40
            struct.pack_into('<Q', data, node*8, pointer)
            struct.pack_into('<H', data, 0x10000+node*0x40+0x1c, node)
        struct.pack_into('<H', data, 0xa000, count+1)
        self.uc.mem_write(self.nodes, bytes(data))
        super().run(DEFAULT_KEYS, node_range, count)
        length = struct.unpack('<Q', self.uc.mem_read(self.arena+0x61800, 8))[0]
        result = []
        for i in range(length):
            record = self.uc.mem_read(self.arena+i*0x68, 0x68)
            handle = struct.unpack_from('<I', record)[0]
            offset = struct.unpack_from('<Q', record, 8)[0]
            source, target = [struct.unpack_from('<Q', record, at)[0] for at in (0x10, 0x28)]
            result.append((self.tags[handle], offset,
                           (source-self.nodes-0x10000)//0x40,
                           (target-self.nodes-0x10000)//0x40))
        return result


def check(source, root, profile, image):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    graph = from_index(source, root, profile)
    oracle = NativeConnections(image, source, root, profile)
    ranges = {(0, max(n['node'] for n in graph['nodes'])+1), (0, 0)}
    for instance in graph['instances']:
        if instance['import_range'] is not None:
            for boundary in instance['import_range']:
                for value in (max(0,boundary-1), boundary, boundary+1):
                    if value+1 <= 32767: ranges.add((value, value+1))
    failures = []; counts = []
    for node_range in sorted(ranges):
        portable = install_connections(graph, load_plan(graph, DEFAULT_KEYS, node_range))
        actual = Counter((r['source_layout'], r['offset'], r['source']['node'], r['target']['node'])
                         for r in portable['connections'])
        expected = Counter(oracle.run_graph(graph, node_range))
        counts.append(dict(node_range=node_range, installed=sum(actual.values()),
                           overrides=len(portable['overrides']), excluded=len(portable['excluded'])))
        if actual != expected:
            failures.append(dict(node_range=node_range, actual_only=list((actual-expected).elements()),
                                 native_only=list((expected-actual).elements())))
    return dict(profile=profile, cases=len(ranges), failures=failures, counts=counts,
                source_sha256={r['source_layout']:r['source_sha256'] for r in graph['instances']},
                native_image_sha256=IMAGE_SHA,
                native_entries=['013C1540','013B2F10','013B5CB0','013B2340','013B42B0','0135DB60','0135DAB0'],
                skipped_calls=['014546B0','013B5720','013B5670','013B5540'],
                verification_scope='fixture component identities; edge installation and replacement only',
                latest_native_scheduler_verified=False, gameplay_input_semantics_verified=False)


if __name__ == '__main__':
    import argparse
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('source', type=Path); p.add_argument('root')
    p.add_argument('--profile', choices=['latest','sk2999'], default='latest')
    p.add_argument('--image', type=Path, required=True); p.add_argument('--output', type=Path, required=True)
    a = p.parse_args(); result = check(a.source, a.root, a.profile, a.image); write(a.output, result)
    print(dict(cases=result['cases'], failures=len(result['failures'])))
    if result['failures']: raise SystemExit(1)
