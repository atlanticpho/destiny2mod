"""Build-86657 effect queue distance admission and bounded consumption audit.

Runs preserved original code with explicit resource/pool/iterator substitutes.
Writes analysis/queue_admission only; no original game or MOD mutation.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json
import math
import struct
from pathlib import Path

import audit_effect_context_producers as original
from audit_effect_context_producers import Source, Fixture, sha
from unicorn.x86_const import *

ROOT = _project_path(Path(__file__)).resolve().parents[2]
DEST = _project_path(ROOT / 'art/abilities/d2_pulse_86657/analysis/queue_admission')
BUILD = '86657.20.08.23.1800.d2_rc'


class QueueFixture(Fixture):
    def __init__(self, source, blob):
        super().__init__(source)
        self.uc.mem_write(self.object(1), blob)
        self.near_pool = self.base + 0x600000
        self.helper = self.base + 0x610000
        self.bitmap = self.base + 0x620000
        self.q(0x1F90E10, self.helper)
        self.q(self.helper + 8, self.helper + 0x100)
        self.q(self.helper + 0x110, self.bitmap)
        self.q(0x1F90E18, self.near_pool)
        self.i(0x1F90E20, 0x200)
        self.i(0x1F90E2C, 0)
        self.i(0x1F90E30, 0)
        self.i(0x1F90E34, 0)
        self.i(0x1F90E44, 0)
        self.i(0x26B3D28, 0xffffffff)
        self.entries = []
        self.validated = {}
        self.next_handle = 1
        self.distance_calls = 0
        self.sort_calls = 0
        self.allocations = []
        self.free_ids = []
        self.visited = set()

    def f32(self, a, v): self.uc.mem_write(a, struct.pack('<f', v))
    def rf(self, a): return struct.unpack('<f', self.uc.mem_read(a, 4))[0]

    def positions(self, entries):
        self.entries = entries
        self.validated = {}
        self.i(self.bitmap, (1 << len(entries)) - 1)
        for index, entry in enumerate(entries):
            p = self.near_pool + index * 0x200
            self.uc.mem_write(p, bytes(0x200))
            route = entry.get('route', '90')
            self.i(p + 0x54, 0 if route == '90' else 0xffffffff)
            self.uc.mem_write(p + 0x1D1, bytes([1 if route == '1c0' else 0]))
            self.uc.mem_write(p + 0x40, bytes([entry.get('filter_flag', 1)]))
            self.validated[p + 0x170] = 1 if route == '180' else 0xffffffff
            for offset in (0x90, 0x180, 0x1C0):
                self.uc.mem_write(p + offset, struct.pack('<4f', 1000, 1000, 1000, 0))
            self.uc.mem_write(p + int(route, 16), struct.pack('<4f', *entry['position'], 0))

    def hook(self, uc, address, size, user):
        self.visited.add(address)
        if address == 0x4E1E50:
            return  # Execute original wrapper instead of the older audit's boundary stub.
        if address == 0x4B1C70:
            self.distance_calls += 1
        elif address == 0x2FDEA0:
            self.sort_calls += 1
        elif address == 0x1AB6610:
            self.ret(len(self.entries))
            return
        elif address == 0x35E460:
            out = uc.reg_read(UC_X86_REG_RCX)
            self.i(out, 0)
            self.q(out + 8, self.bitmap)
            self.i(out + 0x10, len(self.entries))
            self.i(out + 0x14, (1 << len(self.entries)) - 1)
            self.ret(out)
            return
        elif address == 0x34E830:
            self.ret(1)  # Synthetic iterator entries are valid; no real registry validation.
            return
        elif address == 0x352310:
            source = uc.reg_read(UC_X86_REG_RCX)
            out = uc.reg_read(UC_X86_REG_RDX)
            self.i(out, self.validated[source])
            self.ret(out)
            return
        elif address == 0x34B490:
            out = uc.reg_read(UC_X86_REG_RDX)
            self.i(out, self.next_handle)
            self.allocations.append(self.next_handle)
            self.next_handle += 1
            self.ret(out)
            return
        elif address == 0x34F790:
            self.free_ids.append(uc.reg_read(UC_X86_REG_EDX))
        super().hook(uc, address, size, user)

    def admission(self, category, entries, threshold=None, override=None):
        self.positions(entries)
        self.uc.mem_write(self.context + 0x10, bytes([category]))
        self.uc.mem_write(self.input_data, struct.pack('<4f', 0, 0, 0, 0))
        if threshold is not None:
            self.f32(self.object(1) + 8 + category * 4, threshold)
        if override is not None:
            self.uc.mem_write(self.object(2), bytes(0x100))
            self.f32(self.object(2) + (category + 5) * 4, override)
            self.i(0x26B3D28, 2)
        self.prepare(category, 1)
        self.run(0x4E2040)
        threshold_result = struct.unpack('<f', struct.pack('<I', self.uc.reg_read(UC_X86_REG_XMM0) & 0xffffffff))[0]
        self.prepare(self.context, 1, self.input_data)
        self.run(0x4E1E50)
        admitted = self.ri(self.queue) == 1
        return dict(category=category, supplied_entries=entries, supplied_table_threshold=threshold,
                    supplied_override=override, resolved_threshold=threshold_result,
                    original_nearest_distance_executed=self.distance_calls > 0,
                    queued=admitted, queued_scalar=self.rf(self.queue_pool + 0x300) if admitted else None)


def controlled(source, blob):
    cases = []
    specs = [
        ('source_cat1_near', 1, [dict(position=[0,0,0])], None, None, 300, True, 1-0.01/300),
        ('source_cat1_half', 1, [dict(position=[150,0,0])], None, None, 300, True, .5),
        ('source_cat1_boundary', 1, [dict(position=[300,0,0])], None, None, 300, False, None),
        ('source_cat1_far', 1, [dict(position=[301,0,0])], None, None, 300, False, None),
        ('source_cat2_default', 2, [dict(position=[25,0,0])], None, None, 50, True, .5),
        ('source_multiple_minimum', 1, [dict(position=[400,0,0]), dict(position=[0,30,0])], None, None, 300, True, .9),
        ('source_filter_excludes', 1, [dict(position=[1,0,0], filter_flag=0)], None, None, 300, False, None),
        ('source_empty_registry', 1, [], None, None, 300, False, None),
        ('source_position180', 1, [dict(position=[0,90,120], route='180')], None, None, 300, True, .5),
        ('source_position1c0', 1, [dict(position=[90,120,0], route='1c0')], None, None, 300, True, .5),
        ('source_positive_override', 1, [dict(position=[60,0,0])], None, 120, 120, True, .5),
        ('source_zero_override_ignored', 1, [dict(position=[150,0,0])], None, 0, 300, True, .5),
        ('synthetic_zero_bypass', 1, [], 0, None, 0, True, 1),
        ('synthetic_table_precedes_override', 1, [dict(position=[40,0,0])], 80, 120, 80, True, .5),
        ('synthetic_maximum_clamp', 1, [dict(position=[5000,0,0])], 20000, None, 10000, True, .5),
    ]
    all_visited = set()
    for name, category, entries, threshold, override, expected_t, expected_q, expected_scalar in specs:
        fixture = QueueFixture(source, blob)
        result = fixture.admission(category, entries, threshold, override)
        assert result['resolved_threshold'] == expected_t, result
        assert result['queued'] is expected_q, result
        if expected_q: assert math.isclose(result['queued_scalar'], expected_scalar, abs_tol=1e-7), result
        assert result['original_nearest_distance_executed'] is (expected_t > 0), result
        cases.append(dict(name=name, original_table_bytes_unchanged=threshold is None, **result))
        all_visited.update(fixture.visited)

    budget_cases = []
    for name, cap in [('two_per_call', 2), ('zero_pauses', 0), ('all_available', 10)]:
        f = QueueFixture(source, blob)
        weights = [.2, .8, .5, .1]
        for index, weight in enumerate(weights):
            f.i(f.context + 0x14, 10 + index)
            f.prepare(0, 1, f.context)
            f.uc.reg_write(UC_X86_REG_XMM0, struct.unpack('<I', struct.pack('<f',weight))[0])
            f.run(0x4E1D10)
        f.i(0x1F91E60, cap)
        f.prepare()
        f.run(0x4E1BF0)
        seen = [int(c['material_handle'],16)-10 for c in f.selection_calls]
        # With a smaller budget, the original sort/comparator and tail pop
        # together select the largest scalars. Without sorting, tail order
        # remains the reverse of insertion order.
        expected = [1,2] if cap==2 else ([] if cap==0 else [3,2,1,0])
        assert seen == expected, (name,seen)
        assert f.ri(f.queue) == 4-len(expected)
        subsequent = None
        if cap == 2:
            f.prepare()
            f.run(0x4E1BF0)
            subsequent = [int(c['material_handle'],16)-10 for c in f.selection_calls[len(expected):]]
            assert subsequent == [0,3] and f.ri(f.queue) == 0
            assert set(f.free_ids) == {1,2,3,4}
        budget_cases.append(dict(name=name,supplied_budget=cap,supplied_scalars=weights,
            selected_input_indices=seen,remaining_after_first_call=4-len(expected),
            subsequent_consumption=subsequent,final_remaining_count=f.ri(f.queue),sort_calls=f.sort_calls,
            consumed_handles=f.free_ids,actual_selection_executed=False))
        all_visited.update(f.visited)
    return dict(passed=True,admission_cases=cases,budget_cases=budget_cases,
        total_cases=len(cases)+len(budget_cases),visited=all_visited)


def main():
    DEST.mkdir(parents=True,exist_ok=True)
    original.DEST = DEST
    source = Source()
    raw_path = _project_path(ROOT / 'art/abilities/d2_pulse_86657/raw/80BFB0ED.bin')
    blob = raw_path.read_bytes()
    assert all(struct.unpack_from('<f',blob,8+i*4)[0]==-1 for i in range(30))
    for addr in (0x4E2040,0x4E1E50,0x4B1C70,0x4E1D10,0x4E1BF0,0x3D2060,0x2FDEA0,0x2FD950):
        source.capture(addr)
    for start,end in ((0x3D1B00,0x3D1B4F),(0x3D1C70,0x3D1CD3),(0x4E1E20,0x4E1E49)):
        source.capture_leaf(start,end)
    checks = controlled(source, blob)
    visited = checks.pop('visited')
    substituted = {0x187C480,0x4E0310,0x34B490,0x34F790,0x1AB6610,
                   0x35E460,0x34E830,0x352310,0x3CE230}
    for address in sorted(visited-substituted):
        owner = source.owner(address)
        if owner and owner['begin'] == address:
            source.capture(address)
    checks['unique_executed_original_instruction_addresses'] = len(visited-substituted)
    checks['intercepted_entry_rvas'] = [f'{address:08X}' for address in sorted(visited & substituted)]
    data_fragments = []
    for name,addr,size in [('threshold_defaults_and_budget',0x1F91E60,16),
                           ('captured_override_handle',0x26B3D28,4),
                           ('distance_initial_max',0x267AC70,16),
                           ('distance_minimum_clamp',0x1BB3E70,16),
                           ('queue_scalar_one',0x1BA2B80,4)]:
        raw=source.read_rva(addr,size)
        (DEST/(name+'.bin')).write_bytes(raw)
        section = next(n for n,(r,d) in source.sections.items() if r<=addr<r+len(d))
        data_fragments.append(dict(name=name,section=section,rva=f'{addr:08X}',bytes=size,sha256=sha(raw)))
    result=dict(build=BUILD,analysis_script_sha256=sha(_project_path(Path(__file__)).read_bytes()),
        dependency_tools_sha256={'audit_effect_context_producers.py':sha(_project_path(Path(original.__file__)).read_bytes())},
        source_sections=[dict(file=n,rva=f'{r:08X}',bytes=len(d),sha256=sha(d)) for n,(r,d) in source.sections.items()],
        source_resource=dict(tag='80BFB0ED',file=str(raw_path.relative_to(ROOT)),bytes=len(blob),sha256=sha(blob),
            category_thresholds_offset=8,category_thresholds=[-1]*30),
        engine=dict(fragments=source.fragments,data_fragments=data_fragments),
        native_execution=checks,
        original_code_modified=False,actual_skill_event_verified=False,
        live_registry_identity_verified=False,live_threshold_values_verified=False,
        actual_entity_creation_executed=False,ready_to_port=False,
        supplied_environment=['Independent scratch resource pools and context; source table copied with handle1',
            'Iterator setup/validation and position-handle validation use substitutes; original filtering/distance arithmetic executes',
            'Alternative thresholds/override handles/registry positions and queue budgets are supplied, explicitly listed per case',
            'Allocation/free/security-cookie/queue-list discovery and final selector are substitutes; no real gameplay dispatch'],
        confirmed=['Threshold source: table+8+category*4; nonnegative is authoritative',
            'Negative table threshold: positive global override+(category+5)*4, otherwise captured category1=300/other=50 defaults',
            'Resolved threshold capped by captured10000 value; these globals are not verified live gameplay values',
            '4B1C70 selects eligible pool entries, filters flag40 bit0 when DL=1, returns max(0.01,sqrt(min xyz distance squared))',
            '4E1E50 queues unconditionally with scalar1 for nonpositive threshold; positive threshold queues only D<T with scalar1-D/T',
            'Consumption count bounded by queue count and global budget; nonpositive budget pauses without deleting queued records',
            'When positive budget is smaller than queued count, original sort/comparator selects largest finite scalars first; otherwise consumes reverse insertion order'],
        unresolved=['Identity/producer of eligible position registry and actual game positions',
            'Live defaults, override resource and per-consumption budget setters',
            'Alternate4E1ED0 object-dependent admission route',
            'Actual skill event timing and final entity/sequence execution'])
    (DEST/'audit.json').write_text(json.dumps(result,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print(json.dumps(dict(admission_cases=len(checks['admission_cases']),budget_cases=len(checks['budget_cases']),passed=True,ready_to_port=False)))


if __name__=='__main__': main()
