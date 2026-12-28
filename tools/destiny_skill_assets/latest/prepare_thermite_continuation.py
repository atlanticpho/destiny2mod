"""Prepare only the Thermite cast/projectile/direct impact source path.

The impact edge uses the already checked 80802AA1 reader at definition+0x240.
Declaration membership never grants branch selection or MC visual acceptance.
This tool does not search other packages, run an effect, or alter Solar assets.
"""
from __future__ import annotations

import argparse
import json
from pathlib import Path
import sqlite3
import struct

import prepare_solar_grenade_field_owner as base
from divinity_current_native_index import BASE, CurrentNativeIndex
from trace_solar_grenade_geometry_upload import IMAGE, IMAGE_SHA
from close_solar_grenade_group_dispatch import predicate

SOURCE = Path("E:/A2/thermite_source_20261015_run1")
ROOTS = (
    ("CAST", "80C2EF2E", Path("E:/A2/solar_element_owners_20261013_run1/raw")),
    ("PROJECTILE", "80C2EF46", Path("E:/A2/solar_seven_grenade_components_20261013_run1/raw")),
    ("FIELD", "80C2EF9D", SOURCE / "impact_components/raw"),
    ("WAVE", "80C2EFA8", SOURCE / "child_components/raw"),
)


def write(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    text = json.dumps(value, ensure_ascii=False, indent=2, allow_nan=False) + "\n"
    if path.exists() and path.read_text(encoding="utf8") != text:
        raise FileExistsError("Preserve differing Thermite source: " + str(path))
    path.write_text(text, encoding="utf8")


def taglist(path, values):
    value = "\n".join(sorted(values)) + "\n"
    if path.exists() and path.read_text(encoding="ascii") != value:
        raise FileExistsError("Preserve differing exact extraction scope: " + str(path))
    path.write_text(value, encoding="ascii")


def plan(out):
    native = CurrentNativeIndex(IMAGE, IMAGE_SHA)
    reader = []
    for address, expected in ((0xBE6700, "mov eax, dword ptr [rbx + 0x240]"),
                              (0xBE6706, "mov rdx, qword ptr [rbx + 0x248]")):
        instruction = next(native.md.disasm(native.image[address:address+15], BASE+address, count=1))
        actual = instruction.mnemonic + " " + instruction.op_str
        if actual != expected:
            raise ValueError("Actual 2AA1 field reader changed: " + actual)
        reader.append(dict(rva=f"{address:08X}", instruction=actual, bytes=instruction.bytes.hex()))
    previous = base.EV / "solar_seven_grenade_owner_trace_run1/owned_sequence_inventory.json"
    rows = base.read(previous)["rows"]
    projectile = next(row for row in rows if row["wrapper"] == "80C2EF46")
    producer = next(row for row in projectile["components"] if row["tag"] == "80C2EF34")
    b = base.raw(producer["source"]["path"])
    kind, definition = base.resource(b, 24)
    if kind != 0x80802AA1:
        raise ValueError("Original impact producer schema changed")
    direct, flags, h64 = struct.unpack_from("<IIQ", b, definition + 0x240)
    with sqlite3.connect((base.SK / "package_index.sqlite3").resolve().as_uri() + "?mode=ro", uri=True) as db:
        targets = sorted(set(db.execute("select hash32,class from hash64 where hash64=?", (f"{h64:016X}",))))
        if direct != 0xFFFFFFFF or flags != 0 or targets != [(0x80C2EF9D, 0x80809AD8)]:
            raise ValueError("Thermite actual 2AA1 impact edge changed")
        wrapper = SOURCE / "impact_wrapper/raw/80C2EF9D.bin"
        wb = wrapper.read_bytes()
        component_tags = [f"{base.u32(wb, at):08X}" for at in base.array(wb, 8, 12)]
        sequences = {"80C2EF2E": ["80C39452", "80C39453"],
                     "80C2EF46": ["80C39472"], "80C2EF9D": [], "80C2EFA8": ["80C394DC"]}
        for tag in component_tags:
            data = (SOURCE / "impact_components/raw" / (tag + ".bin")).read_bytes()
            if base.resource(data, 24)[0] == 0x80808179:
                sequences["80C2EF9D"].append(tag)
        phases, particles, children = [], set(), set()
        for phase, root, folder in ROOTS:
            phase_rows = []
            for tag in sequences[root]:
                path = folder / (tag + ".bin")
                raw = path.read_bytes()
                nodes = base.sequence_nodes(raw)
                for node in nodes:
                    if node["group"] != "work":
                        continue
                    at = node["offset"]
                    node["kind"] = raw[at + 28]
                    node["flags"] = f"{base.u32(raw, at + 8):08X}"
                    node["configured_delay_range"] = list(struct.unpack_from("<2f", raw, at + 12))
                    node["configured_duration_range"] = list(struct.unpack_from("<2f", raw, at + 20))
                    particles.update(node.get("particles", []))
                    if node["kind"] == 16:
                        d, f, h = struct.unpack_from("<IIQ", raw, at + 0x70)
                        matches = [(d, 0x80809AD8)] if f & 1 else sorted(set(db.execute(
                            "select hash32,class from hash64 where hash64=?", (f"{h:016X}",))))
                        if len(matches) != 1 or matches[0][1] != 0x80809AD8:
                            raise ValueError("Nonunique original typed Work16 child")
                        child = f"{matches[0][0]:08X}"
                        children.add(child)
                        node["declared_child"] = dict(wrapper=child, field_offset=at + 0x70,
                            raw_reference=raw[at+0x70:at+0x80].hex(), selected_branch_verified=False)
                phase_rows.append(dict(sequence=tag, source=base.ref(path), nodes=nodes))
            phases.append(dict(mc_phase=phase, wrapper=root, sequences=phase_rows,
                               original_phase_name_verified=False, selected_branch_verified=False))
    edge = dict(component="80C2EF34", source=base.ref(producer["source"]["path"]),
                definition=definition, reader_field=definition+0x240,
                raw_reference=b[definition+0x240:definition+0x250].hex(), target="80C2EF9D",
                wrapper_source=base.ref(wrapper), actual_reader_instructions=reader,
                native_image=dict(path=str(IMAGE.resolve()), sha256=IMAGE_SHA),
                prior_reader_tool=base.ref(Path(__file__).with_name("audit_solar_grenade_phase_contract.py")))
    write(out / "thermite_source.json", dict(item=3969294337, format=1, phases=phases,
          actual_impact_reference=edge, declared_particles=sorted(particles),
          declared_children=sorted(children), runtime_admitted=False, visual_acceptance_passed=False))
    taglist(out / "particle_tags.txt", particles)
    taglist(out / "child_wrapper_tags.txt", children)
    print(json.dumps(dict(phases=len(phases), declared_particles=len(particles),
                          declared_child_wrappers=sorted(children))))


def derive(out, raw):
    source = base.read(out / "thermite_source.json")
    rows, dependencies, rasters, compute = [], set(), set(), set()
    for tag in source["declared_particles"]:
        path = raw / (tag + ".bin")
        if not path.exists():
            path = SOURCE / "child_particles/raw" / (tag + ".bin")
        data = path.read_bytes()
        if len(data) != 72:
            raise ValueError("Original particle declaration must be 72 bytes: " + tag)
        slots = [dict(offset=offset, tag=f"{base.u32(data, offset):08X}", interpretation=role)
                 for offset, role in ((0, "particle_CPU_program"), (8, "birth_Compute_material"),
                                      (12, "update_Compute_material"), (20, "prepare_Compute_material"),
                                      (24, "raster_material"))]
        owners = [dict(mc_phase=p["mc_phase"], wrapper=p["wrapper"], sequence=s["sequence"],
                       source_sequence=s["source"], source_work=n)
                  for p in source["phases"] for s in p["sequences"] for n in s["nodes"]
                  if tag in n.get("particles", [])]
        if not owners:
            raise ValueError("Particle lacks a typed Thermite declaration edge: " + tag)
        dependencies.update(s["tag"] for s in slots if s["tag"] != "FFFFFFFF")
        rasters.add(slots[-1]["tag"])
        compute.update(s["tag"] for s in slots[1:4] if s["tag"] != "FFFFFFFF")
        rows.append(dict(particle=tag, source=base.ref(path), program=slots[0]["tag"],
                         raster_material=slots[-1]["tag"], direct_slots=slots, owners=owners,
                         native_selected_branch_verified=False))
    write(out / "direct_particle_inputs.json", dict(schema=1, item=3969294337,
          source_version=base.read(base.SK / "source_lock_extended.json")["exe_version"],
          particles=rows, programs=sorted({r["program"] for r in rows}),
          raster_materials=sorted(rasters), compute_materials=sorted(compute), runtime_ready=False))
    write(out / "item_owned_inventory.json", source)
    taglist(out / "program_material_tags.txt", dependencies)
    taglist(out / "material_tags.txt", rasters | compute)
    print(json.dumps(dict(particles=len(rows), programs=len({r["program"] for r in rows}),
                          raster_materials=len(rasters), compute_materials=len(compute))))


def timeline(out, manifest="thermite_source.json", item=3969294337, *, predicate_adapters=()):
    source = base.read(out / manifest)
    sequences = []
    for phase in source["phases"]:
        for seq in phase["sequences"]:
            raw = base.raw(seq["source"]["path"])
            rt = base.resource(raw, 16)[1]
            definition = base.resource(raw, 24)[1]
            work_rows, group_rows = base.array(raw, rt+0xD0, 48), base.array(raw, rt+0xC0, 48)
            works, groups = [], []
            nodes = {(n["group"], n["index"]): n for n in seq["nodes"]}
            def runtime(rows, index, size):
                pointer = rows[index]+32
                offset = pointer+struct.unpack_from("<q", raw, pointer)[0]
                if offset < 4 or offset+size > len(raw):
                    raise ValueError("Original timeline runtime leaves source")
                return dict(offset=offset, schema=f"{base.u32(raw, offset-4):08X}", raw=raw[offset:offset+size].hex())
            for index in range(len(work_rows)):
                node = nodes[("work", index)]
                works.append(dict(node, parent_packed=base.u32(raw, node["offset"]+4),
                                  runtime=runtime(work_rows, index, 20)))
            for index in range(len(group_rows)):
                node = nodes[("group", index)]
                at = node["offset"]
                kind, repeats, forever, selector = raw[at+28:at+32]
                if kind not in (0, 1, 2, 6):
                    raise ValueError("Additional group semantics require an actual reader")
                count, rel = base.u32(raw, at+32), struct.unpack_from("<q", raw, at+40)[0]
                pointer = at+56+rel
                if count and (not rel or pointer < 0 or pointer+count*4 > len(raw)):
                    raise ValueError("Original timeline children leave source")
                children = list(struct.unpack_from(f"<{count}I", raw, pointer)) if count else []
                gate = None
                if kind == 2:
                    n, delta = struct.unpack_from("<I4xq",raw,at+64)
                    src = at+88+delta
                    if (node["schema"]!="808091E1" or n!=count or n<2 or not delta or src<8 or
                        src+n*4>len(raw) or base.u32(raw,src-8)!=0x8080000F):
                        raise ValueError("Invalid 91E1 weighted group")
                    weights = struct.unpack_from(f"<{n}f",raw,src)
                    if not all(0 <= v <= 1 for v in weights) or abs(sum(weights)-1)>1e-5:
                        raise ValueError("Invalid 91E1 distribution")
                    node = dict(node,choice_weights=weights)
                if kind == 6:
                    low, high, channel, key, restart, transform = struct.unpack_from("<ffII2B", raw, at+64)
                    if selector != 255 or transform:
                        raise ValueError("Unadapted original group transform branch")
                    gate = dict(minimum=low, maximum_exclusive=high, channel=channel, key=f"{key:08X}", restart=bool(restart))
                conditions = [predicate(raw, at, field) for field in (48, 56)]
                if any(c and c["kind"] != 0 and (seq["sequence"], index, c["offset"], c["kind"]) not in predicate_adapters for c in conditions):
                    raise ValueError("This skill needs an actual non-range predicate adapter")
                groups.append(dict(node, kind=kind, flags=base.u32(raw, at+8),
                    parent_packed=base.u32(raw, at+4), delay_range=list(struct.unpack_from("<2f", raw, at+12)),
                    duration_range=list(struct.unpack_from("<2f", raw, at+20)), repeat_count=repeats,
                    repeat_forever=bool(forever), start_predicate=conditions[0], finish_predicate=conditions[1],
                    channel_gate=gate, children=children, runtime=runtime(group_rows, index, 40)))
            bound = []
            for at in base.array(raw, rt+0x100, 48):
                d = struct.unpack_from("<Q", raw, at+8)[0]
                bound.append(f"{base.u32(raw, d+0x20):08X}")
            active = []
            # Match the actual owner reader and the previously validated source
            # factory: groups110/count310, works120/count314; cursors338/33A.
            for at, count in ((rt+0x110, struct.unpack_from("<i", raw, rt+0x310)[0]),
                              (rt+0x120, struct.unpack_from("<i", raw, rt+0x314)[0])):
                allocation = base.array(raw, at, 2)
                if not 0 <= count <= len(allocation):
                    raise ValueError("Actual timeline active count exceeds its allocation")
                active.append([struct.unpack_from("<H", raw, x)[0] for x in allocation[:count]])
            sequences.append(dict(sequence=seq["sequence"], mc_phase=phase["mc_phase"], source=seq["source"],
                works=works, groups=groups, bound_keys=bound, root_packed=base.u32(raw, definition+0x39C),
                work_cursor=struct.unpack_from("<H", raw, rt+0x33A)[0],
                group_cursor=struct.unpack_from("<H", raw, rt+0x338)[0],
                active_works=active[1], active_groups=active[0], disabled_words=list(struct.unpack_from("<8I", raw, rt+0x318))))
    write(out / "native_timeline_v2.json", dict(item=item, format=2, sequences=sequences,
        MC_boundary="Actual MC callbacks must own terrain, combat, audio, creation and cancellation; this table does not claim original host runtime parity"))
    print(json.dumps(dict(timelines=len(sequences), works=sum(len(s["works"]) for s in sequences))))


def emitters(out, manifest="thermite_source.json", item=3969294337):
    source = base.read(out / manifest)
    rows = []
    for phase in source["phases"]:
        for seq in phase["sequences"]:
            raw = base.raw(seq["source"]["path"])
            runtime = base.array(raw, base.resource(raw, 16)[1]+0xD0, 48)
            for work in seq["nodes"]:
                if work.get("kind") != 4:
                    continue
                at = work["offset"]
                count = struct.unpack_from("<i", raw, at+0x28)[0]
                start = at+0x40+struct.unpack_from("<q", raw, at+0x30)[0]
                if count < 0 or start < 0 or start+count*24 > len(raw):
                    raise ValueError("Original particle row array leaves source")
                particles = []
                for ordinal in range(count):
                    p = start+ordinal*24
                    declared = base.u32(raw, p)
                    relative = struct.unpack_from("<q", raw, p+8)[0]
                    if not declared and not relative:
                        header, selectors = None, []
                    else:
                        header = p+16+relative
                        if header < 8 or header+8+declared > len(raw) or base.u32(raw, header) != 0x80800009 or base.u32(raw, header-8) != declared:
                            raise ValueError("Actual Work4 pose selector array differs")
                        selectors = list(raw[header+8:header+8+declared])
                    if len(selectors) != declared:
                        raise ValueError("Truncated actual Work4 pose selectors")
                    particles.append(dict(ordinal=ordinal, source_offset=p, pose_definition_offset=header,
                        original24=raw[p:p+24].hex(), source_location_count=declared, selectors=selectors,
                        particle=f"{base.u32(raw,p+16):08X}", dynamic_index=struct.unpack_from("<i", raw, p+20)[0]))
                pointer = runtime[work["index"]]+32
                r = pointer+struct.unpack_from("<q", raw, pointer)[0]
                rows.append(dict(sequence=seq["sequence"], work_index=work["index"], source_offset=at,
                    source=seq["source"], original56=raw[at:at+56].hex(), runtime40=raw[r:r+40].hex(),
                    runtime_schema=f"{base.u32(raw,r-4):08X}", particles=particles))
    write(out / "native_emitters.json", dict(item=item, format=1, works=rows,
        source_membership_only=True, selected_branch_verified=False))
    print(json.dumps(dict(particle_works=len(rows), dynamic_rows=sum(p["dynamic_index"]!=-1 for r in rows for p in r["particles"]))))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("action", choices=("plan", "derive", "decode", "timeline", "emitters"))
    parser.add_argument("--out", type=Path, required=True)
    parser.add_argument("--raw", type=Path)
    args = parser.parse_args()
    args.out.mkdir(parents=True, exist_ok=True)
    if args.action == "plan":
        plan(args.out)
    elif args.action == "derive":
        derive(args.out, args.raw)
    elif args.action == "timeline":
        timeline(args.out)
    elif args.action == "emitters":
        emitters(args.out)
    else:
        base.RAW = args.raw
        base.decode_all(args.out, base.read(args.out / "direct_particle_inputs.json"))


if __name__ == "__main__":
    main()
