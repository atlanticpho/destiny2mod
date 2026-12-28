"""Follow seven exact Solar grenade owners through direct typed pattern fields.

The source 80803647 -> declared 8080381D field -> two hash64 wrappers is
preserved with byte offsets. Pattern ownership is not native event/phase proof.
Only the selected wrappers' direct component arrays and typed sequence particle
references are traversed. No package-wide reference scan or runtime install.
"""
from __future__ import annotations

import argparse
from pathlib import Path
import sqlite3
import struct

import prepare_solar_grenade_field_owner as base

HASHES = {2946990961, 3969294337, 2581086849, 3199702642,
          1013086087, 2202441959, 1841016428}
DEFAULT = base.EV / "solar_seven_grenade_owner_trace_run1"


def exclusive(path, value):
    if Path(base.wp(path)).exists():
        raise FileExistsError("Evidence already exists: " + str(path))
    base.save(path, value)


def taglist(path, tags):
    with open(base.wp(path), "x", encoding="ascii", newline="\n") as stream:
        stream.write("\n".join(sorted(set(tags))) + "\n")


def plan(out):
    inventory = base.read(base.EV / "solar_element_sources_run1/item_owned_inventory.json")
    schema = base.read(base.OUT / "schema_declarations.json")
    field = next(f for f in schema["80803647"]["declarations"]["fields"]
                 if f["name_hash"] == "03127261")
    assert (field["byte_offset"], field["type_handle"]) == (1616, "8080381D")
    db = sqlite3.connect((base.SK / "package_index.sqlite3").as_uri() + "?mode=ro", uri=True)
    tags, rows = set(), []
    for item in inventory["items"]:
        if item["inventory_hash"] not in HASHES:
            continue
        prop = item["properties"][0]
        component = next(c for c in prop["components"] if c["body_schema"] == "80803647")
        data = base.raw(component["source"]["path"])
        assert base.ref(component["source"]["path"]) == component["source"]
        kind, body = base.resource(data, 24)
        assert kind == 0x80803647
        refs = []
        for relative in (112, 136):
            offset = body + field["byte_offset"] + relative
            h64 = f"{struct.unpack_from('<Q', data, offset)[0]:016X}"
            physical = db.execute("select hash32,class from hash64 where hash64=?", (h64,)).fetchall()
            pairs = sorted(set(physical))
            assert len(pairs) == 1 and pairs[0][1] == 0x80809AD8
            tag = f"{pairs[0][0]:08X}"
            tags.add(tag)
            refs.append(dict(source=component["source"], body=body, field_offset=1616,
                             nested_offset=relative, offset=offset, hash64=h64, wrapper=tag))
        rows.append(dict(inventory_hash=item["inventory_hash"], item=item, refs=refs))
    assert len(rows) == 7 and len(tags) == 13
    exclusive(out / "owner_reference_plan.json", dict(source_version=inventory["source_version"], rows=rows,
        declared_field=field, declared_field_schema=base.ref(base.OUT / "schema_declarations.json"),
        native_phase_verified=False, native_selected_branch_verified=False))
    taglist(out / "wrapper_tags.txt", tags)


def components(out, raw):
    plan = base.read(out / "owner_reference_plan.json")
    db = sqlite3.connect((base.SK / "package_index.sqlite3").as_uri() + "?mode=ro", uri=True)
    tags, rows = set(), []
    for tag in sorted({r["wrapper"] for row in plan["rows"] for r in row["refs"]}):
        path = raw / (tag + ".bin")
        data, children = base.raw(path), []
        for offset in base.array(data, 8, 12):
            child = f"{base.u32(data, offset):08X}"
            kind, size = db.execute("select class,size from entries where hash=?", (int(child, 16),)).fetchone()
            tags.add(child)
            children.append(dict(tag=child, wrapper_offset=offset, body_unknown=True,
                                 metadata_schema=f"{kind:08X}", bytes=size))
        rows.append(dict(wrapper=tag, source=base.ref(path), components=children))
    exclusive(out / "wrapper_components.json", dict(rows=rows))
    taglist(out / "component_tags.txt", tags)


def sequences(out, raw):
    wrappers = base.read(out / "wrapper_components.json")["rows"]
    rows, tags = [], set()
    for wrapper in wrappers:
        children = []
        for component in wrapper["components"]:
            path = raw / (component["tag"] + ".bin")
            data = base.raw(path)
            kind, at = base.resource(data, 24)
            child = dict(component, body_schema=f"{kind:08X}", body_offset=at, source=base.ref(path))
            if kind == 0x80808179:
                child["nodes"] = base.sequence_nodes(data)
                for node in child["nodes"]:
                    node["configured_duration"] = struct.unpack_from("<f", data, node["offset"] + 20)[0]
                    tags.update(node.get("particles", []))
            children.append(child)
        rows.append(dict(wrapper, components=children))
    exclusive(out / "owned_sequence_inventory.json", dict(rows=rows))
    taglist(out / "particle_tags.txt", tags)


def derive(out, raw):
    plan = base.read(out / "owner_reference_plan.json")
    wrappers = base.read(out / "owned_sequence_inventory.json")["rows"]
    particles, dependencies, materials = [], set(), set()
    for tag in (out / "particle_tags.txt").read_text(encoding="ascii").splitlines():
        path = raw / (tag + ".bin")
        data = base.raw(path)
        slots = [dict(offset=o, tag=f"{base.u32(data, o):08X}", interpretation=role) for o, role in
                 ((0, "particle_CPU_program"), (8, "birth_Compute_material"),
                  (12, "update_Compute_material"), (20, "prepare_Compute_material"), (24, "raster_material"))]
        assert len(data) == 72
        dependencies.update(s["tag"] for s in slots if s["tag"] != "FFFFFFFF")
        materials.add(slots[-1]["tag"])
        owners = [dict(wrapper=w["wrapper"], sequence=c["tag"], source_sequence=c["source"], source_work=n,
                       inventory_hashes=[r["inventory_hash"] for r in plan["rows"]
                                         if w["wrapper"] in {f["wrapper"] for f in r["refs"]}])
                  for w in wrappers for c in w["components"] for n in c.get("nodes", [])
                  if tag in n.get("particles", [])]
        assert owners
        particles.append(dict(particle=tag, source=base.ref(path), program=slots[0]["tag"],
                              raster_material=slots[-1]["tag"], direct_slots=slots, owners=owners,
                              native_live_dispatch_verified=False, native_phase_verified=False))
    direct = dict(schema=1, source_version=plan["source_version"], particles=particles,
        programs=sorted({p["program"] for p in particles}), raster_materials=sorted(materials),
        compute_materials=sorted({s["tag"] for p in particles for s in p["direct_slots"]
                                 if s["offset"] in (8, 12, 20) and s["tag"] != "FFFFFFFF"}),
        runtime_ready=False, production_modified=False)
    exclusive(out / "direct_particle_inputs.json", direct)
    exclusive(out / "item_owned_inventory.json", dict(source_version=plan["source_version"],
        exact_item_owners=plan, typed_direct_sequence_wrappers=wrappers,
        native_phase_verified=False, source_selected_branch_verified=False))
    taglist(out / "program_material_tags.txt", dependencies)
    taglist(out / "material_tags.txt", materials)
    print(dict(particles=len(particles), programs=len(direct["programs"]), materials=len(materials),
               compute_materials=len(direct["compute_materials"])))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("action", choices=("plan", "components", "sequences", "derive", "decode"))
    parser.add_argument("--out", type=Path, default=DEFAULT)
    parser.add_argument("--raw", type=Path)
    args = parser.parse_args()
    if args.action == "plan":
        plan(args.out)
    elif args.action == "decode":
        base.RAW = args.raw
        base.decode_all(args.out, base.read(args.out / "direct_particle_inputs.json"))
    else:
        globals()[args.action](args.out, args.raw)


if __name__ == "__main__":
    main()
