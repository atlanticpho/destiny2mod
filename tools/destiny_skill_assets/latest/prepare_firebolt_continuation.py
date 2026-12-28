"""Follow Firebolt's selected cast, projectile and actual 2AA1 collision edge.

The owner's second pattern C372C1 is not its collision successor. Reuse the
checked sequence exporter without replacing any Solar or Thermite source.
"""
import argparse
import sqlite3
import struct
from pathlib import Path

import prepare_solar_grenade_field_owner as base
from prepare_thermite_continuation import write, taglist, timeline, emitters
from divinity_current_native_index import BASE, CurrentNativeIndex
from trace_solar_grenade_geometry_upload import IMAGE, IMAGE_SHA
from source_named_fields import decode_interface_accessor

SOURCE = Path("E:/A2/firebolt_source_20261016_run1")
ITEM = 2202441959
ROOTS = (
    ("CAST", "80C2FCA5", Path("E:/A2/solar_element_owners_20261013_run1/raw")),
    ("PROJECTILE", "80C2FCC0", Path("E:/A2/solar_seven_grenade_components_20261013_run1/raw")),
    ("CONTACT", "80C2FCC2", SOURCE / "impact_components/raw"),
)


def plan(out):
    native = CurrentNativeIndex(IMAGE, IMAGE_SHA)
    readers = []
    for address, expected in ((0xBE6700, "mov eax, dword ptr [rbx + 0x240]"),
                              (0xBE6706, "mov rdx, qword ptr [rbx + 0x248]")):
        instruction = next(native.md.disasm(native.image[address:address+15], BASE+address, count=1))
        actual = instruction.mnemonic + " " + instruction.op_str
        if actual != expected:
            raise ValueError("2AA1 actual reader changed: " + actual)
        readers.append(dict(rva=f"{address:08X}", instruction=actual, bytes=instruction.bytes.hex()))
    collision = ROOTS[1][2] / "80C2FCAB.bin"
    data = collision.read_bytes()
    schema, body = base.resource(data, 24)
    if schema != 0x80802AA1:
        raise ValueError("Not the selected Firebolt projectile definition")
    direct, flags, h64 = struct.unpack_from("<IIQ", data, body+0x240)
    db = sqlite3.connect((base.SK / "package_index.sqlite3").as_uri()+"?mode=ro", uri=True)
    matches = sorted(set(db.execute("select hash32,class from hash64 where hash64=?", (f"{h64:016X}",))))
    if (direct, flags, matches) != (0xFFFFFFFF, 0, [(0x80C2FCC2, 0x80809AD8)]):
        raise ValueError("Actual Firebolt contact successor differs")
    phases, particles, auxiliary = [], set(), []
    for phase, wrapper, folder in ROOTS:
        wrapper_path = (SOURCE / "impact_wrapper/raw" if phase == "CONTACT" else
                        Path("E:/A2/solar_element_owners_20261013_run1/raw") if phase == "CAST" else
                        Path("E:/A2/solar_seven_grenade_owners_20261013_run1/raw")) / (wrapper+".bin")
        sequences = []
        for at in base.array(wrapper_path.read_bytes(), 8, 12):
            tag = f"{base.u32(wrapper_path.read_bytes(), at):08X}"
            path = folder / (tag+".bin")
            raw = path.read_bytes()
            if base.resource(raw, 24)[0] != 0x80808179:
                continue
            nodes = base.sequence_nodes(raw)
            for node in nodes:
                if node["group"] != "work":
                    continue
                offset = node["offset"]
                node.update(kind=raw[offset+28], flags=f"{base.u32(raw,offset+8):08X}",
                            configured_delay_range=list(struct.unpack_from("<2f", raw, offset+12)),
                            configured_duration_range=list(struct.unpack_from("<2f", raw, offset+20)))
                particles.update(node.get("particles", []))
                if node["kind"] in (23, 33, 39):
                    auxiliary.append(dict(sequence=tag, work=node["index"], kind=node["kind"],
                                          offset=offset, tag=f"{base.u32(raw,offset+(0x24 if node['kind']==33 else 0x28)):08X}", source=base.ref(path)))
            sequences.append(dict(sequence=tag, source=base.ref(path), nodes=nodes))
        phases.append(dict(mc_phase=phase, wrapper=wrapper, source=base.ref(wrapper_path), sequences=sequences))
    accessor = SOURCE / "accessors/raw/80C3A88B.bin"
    decoded = decode_interface_accessor(accessor.read_bytes())
    if [(r['owner_schema'],r['selector']) for r in decoded['entries']] != [('80802DCC',14)]:
        raise ValueError('Selected 31786B3A accessor changed')
    provider = ROOTS[1][2] / '80C2FCAB.bin'
    provider_raw = provider.read_bytes()
    if base.u32(provider_raw,0x1050)!=0x80C3A88B or base.u32(provider_raw,0x1068)!=0x31786B3A:
        raise ValueError('Actual graph provider interface1048 changed')
    predicate_readers=[]
    for address, expected in ((0xBD2753,'cmp byte ptr [rcx + 0x220], 0'),
                              (0xBD276C,'lea r8, [rcx + 0x314]'),
                              (0xBD277E,'movss xmm1, dword ptr [r8]'),
                              (0xBD278A,'comiss xmm1, xmm0')):
        instruction=next(native.md.disasm(native.image[address:address+15],BASE+address,count=1))
        actual=instruction.mnemonic+' '+instruction.op_str
        if actual!=expected:raise ValueError('Actual selected target predicate reader changed')
        predicate_readers.append(dict(rva=f'{address:08X}',instruction=actual,bytes=instruction.bytes.hex()))
    write(out / "selected_target_predicate.json",dict(key='31786B3A',wrapper_binding_offset=2640,
            component=base.ref(provider),provider_interface_offset=0x1048,accessor=base.ref(accessor),
            accessor_declaration=decoded,callback_rva='00BD2740',readers=predicate_readers,
            original_target_scalar104_writer='unknown',original_value_name='unknown',
            MC_boundary='Nonempty MC selected-target result is an adapter, not the original scalar104 producer'))
    write(out / "firebolt_source.json", dict(item=ITEM, format=1, phases=phases,
          actual_contact_edge=dict(source=base.ref(collision), field_offset=body+0x240,
          raw_reference=data[body+0x240:body+0x250].hex(), target="80C2FCC2", readers=readers,
          native_image=dict(path=str(IMAGE), sha256=IMAGE_SHA)),
          unselected_second_pattern="80C372C1", runtime_admitted=False, visual_acceptance_passed=False))
    taglist(out / "particle_tags.txt", particles)
    write(out / "auxiliary_edges_v2.json", auxiliary)
    timeline(out, "firebolt_source.json", ITEM)
    emitters(out, "firebolt_source.json", ITEM)
    print(dict(phases=len(phases), particles=len(particles), auxiliary=len(auxiliary)))


def derive(out, raw_folder):
    rows, dependencies, rasters, compute = [], set(), set(), set()
    for tag in (out / "particle_tags.txt").read_text().splitlines():
        path = raw_folder / (tag+".bin")
        raw = path.read_bytes()
        if len(raw) != 72:
            raise ValueError("Original particle body differs: " + tag)
        slots = [dict(offset=o, tag=f"{base.u32(raw,o):08X}") for o in (0, 8, 12, 20, 24)]
        dependencies.update(s["tag"] for s in slots if s["tag"] != "FFFFFFFF")
        rasters.add(slots[-1]["tag"])
        compute.update(s["tag"] for s in slots[1:4] if s["tag"] != "FFFFFFFF")
        rows.append(dict(particle=tag, source=base.ref(path), program=slots[0]["tag"],
                         raster_material=slots[-1]["tag"], direct_slots=slots))
    value=dict(item=ITEM, particles=rows, programs=sorted({r["program"] for r in rows}),
               raster_materials=sorted(rasters), compute_materials=sorted(compute))
    write(out / "direct_particle_inputs.json", value)
    taglist(out / "program_material_tags.txt", dependencies)
    taglist(out / "material_tags.txt", rasters | compute)
    print(dict(particles=len(rows), programs=len(value["programs"]), materials=len(rasters | compute)))


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("action", choices=("plan", "derive", "decode"))
    parser.add_argument("--out", type=Path, default=SOURCE / "stage1")
    parser.add_argument("--raw", type=Path)
    args = parser.parse_args()
    args.out.mkdir(parents=True, exist_ok=True)
    if args.action == "plan":
        plan(args.out)
    elif args.action == "derive":
        derive(args.out, args.raw)
    else:
        base.RAW = args.raw
        base.decode_all(args.out, base.read(args.out / "direct_particle_inputs.json"))
