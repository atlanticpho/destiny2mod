"""Bounded audit of five retained Solar melees; optional two CPU-only exports.

No extraction, package scan, native consumer traversal, source installation,
shader compilation, Gradle or Minecraft. Shared knife ownership is deliberately
not promoted to a selected branch or to a skill binding.
"""
from __future__ import annotations
import argparse
import copy
import json
from pathlib import Path
import struct
import subprocess
import sys

import compile_solar_closed_cpu_streams as cpu
from publish_solar_mrt_layers import PinnedSources

ROOT, EV = cpu.ROOT, cpu.EV
TARGETS = {
    4016776972: "Knife Trick", 4016776974: "Lightweight Knife",
    4016776975: "Weighted Throwing Knife", 852252788: "Hammer Strike",
    852252789: "Throwing Hammer"}
# These are resource-only render-stream candidates, not assignments to knives.
EXPORTS = {"80C33B99": "80C33B9E", "80C33BC3": "80C33BC4"}
PROFILE = ROOT / "src/main/resources/assets/destiny2mod/native_skills/vfx/solar_cpu_layers.json"


def copy_fixture(program, interface, needed):
    proofs = cpu.render_dead_stores(program, [interface], needed)
    assert len(proofs) == 1
    proof = proofs[0]
    assert proof["source_read_lanes"] == proof["target_write_lanes"] == [3]
    assert proof["source"][:2] == proof["target"][:2] == [1, 2] or (
        proof["source"][:2] == [1, 2] and proof["target"][:2] == [2, 2])
    stage, offset = proof["stage"], proof["source_instruction_offset"]
    assert stage == 4 and proof["target"] == [2, 2, 7]
    assert program["descriptors"][9] == [2, 8]
    p = copy.deepcopy(program)
    p["stages"] = [[] for _ in range(8)]
    p["stages"][stage] = [copy.deepcopy(proof["source_instruction"])]
    source = cpu.np.array([1.25, -2.75, .12345679, 9.125], cpu.np.float32)
    target = cpu.np.array([-7.75, .03125, 100.125], cpu.np.float32)
    key = p["source_sha256"]
    cpu.IGNORED_RENDER_DEAD_STORES[key] = set()
    baseline = cpu.StrictMachine(p, 123)
    baseline.supply(1, 2, (0, 1, 2, 3), source, "fixture only")
    baseline.supply(2, 2, (0, 1, 2), target, "fixture only")
    baseline.stage(stage)
    cpu.IGNORED_RENDER_DEAD_STORES[key] = {(stage, offset)}
    optimized = cpu.StrictMachine(p, 123)
    optimized.supply(1, 2, (0, 1, 2), source[:3], "fixture only")
    optimized.supply(2, 2, (0, 1, 2), target, "fixture only")
    optimized.stage(stage)
    bits = lambda x: cpu.np.asarray(x, dtype=cpu.np.float32).view(cpu.np.uint32).tolist()
    for bank, expected in ((1, source[:3]), (2, target)):
        assert bits(baseline.banks[bank, 2][:3]) == bits(expected)
        assert bits(optimized.banks[bank, 2][:3]) == bits(expected)
        assert (bank, 2, 3) not in optimized.valid
    assert baseline.banks[2, 2][3] == source[3]
    assert not cpu.render_dead_stores(program, [interface], needed | {(1, 2, 3)})
    alias = copy.deepcopy(program); alias["descriptors"][9] = [2, 11]
    assert not cpu.render_dead_stores(alias, [interface], needed)
    reader = copy.deepcopy(program)
    reader["stages"][5].append(dict(offset=999999, target=[5, 99, 7], expression=dict(op="read", address=[2, 2, 7])))
    assert not cpu.render_dead_stores(reader, [interface], needed)
    unknown = copy.deepcopy(program)
    unknown["stages"][5].append(dict(offset=999998, target=[5, 99, 7], expression=dict(op="unreviewed_implicit_bank_reader")))
    assert not cpu.render_dead_stores(unknown, [interface], needed)
    cpu.IGNORED_RENDER_DEAD_STORES.pop(key, None)
    return dict(passed=True, source_program_sha256=key, optimization_proofs=proofs,
        original_copy_executed_with_fixture_W=True, XYZ_preserved_bitwise=True,
        source_W_valid=False, target_W_valid=False, field7_lanes=[3], whole_vec4_copy=False,
        rejection_cases=["GPU_consumes_source_W", "target_W_descriptor_alias", "stage5_target_W_read", "unknown_implicit_bank_op"])


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("--out", type=Path, default=EV / "solar_remaining_melee_audit_run1")
    ap.add_argument("--stage-two-cpu", action="store_true")
    args = ap.parse_args(); out = args.out.resolve(); out.relative_to(EV.resolve())
    if out.exists(): raise ValueError("Fresh evidence directory required")
    out.mkdir(parents=True)
    pins = PinnedSources()
    paths = dict(owners=EV / "solar_element_sources_run1/item_owned_inventory.json",
        direct=EV / "solar_element_sources_run1/direct_particle_inputs.json",
        materials=EV / "solar_element_materials_report_run1/effective_material_index.json",
        adapters=EV / "solar_mc_adapters_prop_run3/index.json",
        cpu=EV / "solar_closed_cpu_streams_run1/output_run2/batch_receipt.json")
    for p in list(paths.values()) + [PROFILE, Path(__file__), Path(cpu.__file__)]: pins.pin(p)
    inventory, direct, materials, adapters, prior = [cpu.read(paths[k]) for k in ("owners", "direct", "materials", "adapters", "cpu")]
    assert inventory["source_version"] == cpu.SOURCE_VERSION
    assert len(inventory["items"]) == 41 and len(materials) == 238
    profile_bytes = cpu.raw(PROFILE); profile = json.loads(profile_bytes)
    direct_by = {p["particle"]: p for p in direct["particles"]}
    material_by = {m["material"]: m for m in materials}
    prior_by = {p["program"]: p for p in prior["rows"]}
    rows = []; particle_tags = set()
    for ii, item in enumerate(inventory["items"]):
        if item["inventory_hash"] not in TARGETS: continue
        _, item_raw = pins.check(item["source_item"])
        props = []; owned = set()
        for pi, prop in enumerate(item["properties"]):
            selector = prop["selector_property"]; at = selector["source_offset"]
            assert item_raw[at:at+40].hex() == selector["raw40_hex"]
            _, wb = pins.check(prop["wrapper_source"])
            comps = []
            for ci, component in enumerate(prop["components"]):
                assert wb[component["offset"]:component["offset"]+12].hex() == component["raw12"]
                refs = [(ni, n) for ni, n in enumerate(component.get("nodes", [])) if n.get("particles")]
                if not refs: continue
                _, seq = pins.check(component["source"])
                for ni, n in refs:
                    owned.update(n["particles"])
                    comps.append(dict(sequence=component["tag"], source=component["source"],
                        body_schema=component["body_schema"], wrapper_owner_offset=component["offset"],
                        work=n, work_raw36=seq[n["offset"]:n["offset"]+36].hex(),
                        json_pointer=f"/items/{ii}/properties/{pi}/components/{ci}/nodes/{ni}"))
            props.append(dict(wrapper=prop["wrapper"], source=prop["wrapper_source"], selector_property=selector,
                particle_reference_paths=comps,
                existing_closure_component=prop.get("existing_closure_component"),
                exact_modifier_key_rows_in_existing_closure=prop.get("exact_modifier_key_rows_in_existing_closure", [])))
        particle_tags.update(owned)
        rows.append(dict(inventory_hash=item["inventory_hash"], name=TARGETS[item["inventory_hash"]],
            item_tag=item["item_tag"], source_item=item["source_item"], properties=props,
            configured_particle_candidates=sorted(owned), current_bindings=[b for b in profile["bindings"] if b["inventory_hash"]==item["inventory_hash"]],
            selected_particle_branch_verified=False,
            blocker="Shared knife wrapper80C31036/sequence80C33BCE has no retained selected child branch" if owned else "No typed particle in this exact item's retained direct owned sequences; no HammerOfSol borrowing"))
    assert len(rows) == 5 and len(particle_tags) == 10
    particle_rows = []; interfaces = {}; proofs = []
    for tag in sorted(particle_tags):
        p = direct_by[tag]; _, data = pins.check(p["source"])
        assert struct.unpack_from("<I", data, 0)[0] == int(p["program"], 16)
        assert struct.unpack_from("<I", data, 24)[0] == int(p["raster_material"], 16)
        m = material_by[p["raster_material"]]; mp, _ = pins.check(m["profile"])
        pixel = mp.parent / "source/Pixel.hlsl"; pins.pin(pixel)
        ps = cpu.raw(pixel).decode(); outputs = [line.strip() for line in ps.splitlines() if "o0." in line or "o1." in line]
        compute = [f"{struct.unpack_from('<I',data,o)[0]:08X}" for o in (8,12,20)]
        pr = prior_by[p["program"]]
        record = dict(particle=tag, program=p["program"], material=m["material"], particle_source=p["source"],
            material_source=m["profile"], original_PS=cpu.ref(pixel), native_outputs=m["native_outputs"],
            source_output_assignments=outputs, native_blend=cpu.read(mp)["original_render_states"],
            original_mip_input_count=m["full_original_mip_input_count"], direct_compute=compute,
            previous_CPU_status=pr["status"], previous_CPU_blockers=pr["blockers"], selected_skill_binding=None)
        if pr["status"] == "blocked":
            decoded = EV / "solar_element_cpu_programs_run3" / p["program"] / "decoded.json"; pins.pin(decoded)
            program = cpu.read(decoded)
            source = Path("E:/A2/solar_element_inputs_20261013_run1/raw") / (p["program"]+".bin"); pins.pin(source)
            assert cpu.ref(source)["sha256"] == program["source_sha256"]
            it, needed = cpu.material_interface(EV, m["material"])
            interfaces[m["material"]] = it
            dp = cpu.render_dead_stores(program, [it], needed)
            record["dead_W_proofs"] = dp
            if dp: proofs.append(dict(program=p["program"], material=m["material"], proofs=dp))
            if p["program"] in EXPORTS:
                assert EXPORTS[p["program"]] == tag
                cpu.save(out / "fixtures" / (p["program"]+".json"), copy_fixture(program, it, needed))
        record["single_target_nonzero_alpha_without_compute"] = m["native_outputs"]["targets"] == [0] and "o0" not in m["native_outputs"]["zero_alpha_registers"] and compute == ["FFFFFFFF"]*3
        particle_rows.append(record)
    assert not any(r["single_target_nonzero_alpha_without_compute"] for r in particle_rows)
    cpu.save(out / "five_skill_scope.json", dict(schema=1, source_version=cpu.SOURCE_VERSION, rows=rows,
        configured_ownership_only=True, selected_child_branch_verified=False, production_modified=False))
    cpu.save(out / "ten_particle_material_CPU_table.json", dict(schema=1, rows=particle_rows,
        nonzero_alpha_single_target_without_compute=0, particle_candidates=10, distinct_materials=7))
    cpu.save(out / "CPU_dead_W_proofs.json", dict(rows=proofs, source_interfaces=list(interfaces.values()),
        only_component_dead_store_proofs=True, whole_register_copy_optimization=False, source_shader_modified=False))
    selected = copy.deepcopy(direct)
    selected["particles"] = [p for p in direct["particles"] if p["program"] in EXPORTS]
    selected.update(programs=sorted(EXPORTS), raster_materials=["80C33B85"], compute_materials=[],
        selection_source=cpu.ref(paths["direct"]), selected_skill_binding=None)
    cpu.save(out / "two_resource_candidates.json", dict(schema=1, candidates=[dict(program=p, particle=t, material="80C33B85",
        reason="Same already-published original shader/mips; W-only render-dead copy can be skipped",
        selected_skill_binding=None, blocker="Exact knife selector child branch is not established") for p,t in EXPORTS.items()]))
    if args.stage_two_cpu:
        cpu.save(out / "selected_direct_particle_inputs.json", selected)
        subprocess.run([sys.executable, "-X", "utf8", "-B", str(Path(cpu.__file__)), "--inputs", str(out / "selected_direct_particle_inputs.json"),
            "--decoded", str(EV / "solar_element_cpu_programs_run3"), "--out", str(out / "cpu_resource_stage")], cwd=ROOT, check=True)
        result = cpu.read(out / "cpu_resource_stage/batch_receipt.json")
        assert result["total_programs"] == 2 and result["status_counts"] == {"closed_CPU_stream": 2}
    else: result = None
    assert cpu.raw(PROFILE) == profile_bytes
    cpu.save(out / "receipt.json", dict(schema=1, source_version=cpu.SOURCE_VERSION, scope_items=5, scope_particles=10, scope_materials=7,
        examined_inventory_items=41, retained_material_inventory=238, retained_CPU_inventory=265,
        existing_profile_counts={k:len(profile[k]) for k in ("materials","programs","bindings")},
        source_inputs=list(pins.files.values()), resource_candidates=2,
        selected_skill_bindings=0, CPU_resource_stage=cpu.ref(out / "cpu_resource_stage/batch_receipt.json") if result else None,
        source_native_branch_verified=False, source_phase_verified=False, installed=False, production_modified=False,
        new_extraction=False, shader_compile=False, Gradle_run=False, MC_run=False))
    (out / "README.md").write_text("# Five Solar melee gaps: bounded retained-resource audit\n\n"
        "Three Hunter knives own the same wrapper80C31036/sequence80C33BCE. Their item-local keys differ, but this retained index has no confirmed selected child branch. None of the shared ten particles is assigned to Trick, Lightweight or Weighted by this audit. Titan Hammer Strike and Throwing Hammer have retained exact owned sequences but zero typed particle references; HammerOfSol is not borrowed.\n\n"
        "The two single-target nonzero-alpha knife materials80C33B71/80C33BB0 require native Compute. Other alpha outputs are MRT, geometry1, or alpha0. No nonzero-alpha CPU-only shortcut exists in these ten declarations.\n\n"
        "The component-level dead-W proof closes two additional resource-only streams80C33B99/80C33BC3 against already-published original material80C33B85. Full source instructions remain archived; only W-only render-dead copies are skipped. XYZ is bitwise preserved, W invalid, eight CPU stages/descriptors/PS consumers checked. This is not a binding or full skill restoration.\n\n"
        "Next independent exact-owned candidate: Blade Barrage375052471, particle80C38B19 → CPU80C31589 → color material80C38B18, already closed CPU + original mips + real-scene adapter. It can be staged separately at the existing MC projectile impact event, with native phase/count/attachment explicitly unresolved.\n\n"
        "No source package scan, extraction, consumer traversal, shader compilation, installation, Gradle or Minecraft occurred. Main/QA are unchanged.\n", encoding="utf-8")
    print(json.dumps(dict(out=str(out), selected_skill_bindings=0, CPU_status=result["status_counts"] if result else None, receipt=cpu.ref(out / "receipt.json"))))


if __name__ == "__main__": main()
