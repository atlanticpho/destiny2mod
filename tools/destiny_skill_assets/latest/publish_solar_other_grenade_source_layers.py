"""Stage/install two exact-owned Solar grenade CPU layers, one birth each.

Reuses the source-preserving publisher/lowering with guarded path substitutions.
Original phase, branch and emission count remain unresolved. Thermite maps to
historical MC field_start; the old Firebolt impact-only mapping is withdrawn.
This tool is retained for historical source diagnostics; full Firebolt admission
blocks its installation into the current production source tree.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import inspect
import json
import os
import uuid
from pathlib import Path

import publish_solar_grenade_field_layers as base
import prepare_solar_grenade_field_owner as source

SOURCE = source.EV / "solar_seven_grenade_owner_trace_run1"
MATERIALS = source.EV / "solar_seven_grenade_material_stage_run1/materials"
PAIRS = {
    "80C39471": dict(program="80C39467", material="80C3946C", work=5,
                     inventory_hash=3969294337, name="Thermite Grenade", behaviour="thermite", wrapper="80C2EF46", sequence="80C39472", event="field_start"),
    "80C3589B": dict(program="80C35891", material="80C35899", work=5,
                     inventory_hash=2202441959, name="Firebolt Grenade", behaviour="firebolt", wrapper="80C2FCC0", sequence="80C358AA", event="impact")}


def replace_once(text, old, new):
    if text.count(old) != 1:
        raise ValueError("Shared source publisher changed: " + old[:100])
    return text.replace(old, new, 1)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--out", type=Path, required=True)
    parser.add_argument("--install", action="store_true")
    args = parser.parse_args()
    pins=source.ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeFireboltSourceAssetPins.java'
    if args.install and pins.exists() and 'RUNTIME_ADMITTED=true' in pins.read_text(encoding='utf8'):
        raise ValueError('Retired Firebolt single-layer installation: use the pinned full-skill staging path')
    if args.out.exists():
        raise FileExistsError("Fresh evidence directory required")
    direct = source.read(SOURCE / "direct_particle_inputs.json")
    catalog = source.read(source.SK / "official_catalog.json")
    gameplay = source.read(source.ROOT / "src/main/resources/data/destiny2mod/guardian_native_grenade_gameplay.json")
    by_particle = {p["particle"]: p for p in direct["particles"]}
    nodes = []
    for particle, contract in PAIRS.items():
        names = {r["name"] for r in catalog if r["inventory_hash"] == contract["inventory_hash"]}
        assert names == {contract["name"]}, "Exact inventory catalog name changed"
        entry = next(r for r in gameplay["entries"] if r["inventory_hash"] == contract["inventory_hash"])
        assert entry["behaviour"] == contract["behaviour"], "Exact MC gameplay behaviour changed"
        p = by_particle[particle]
        assert (p["program"], p["raster_material"]) == (contract["program"], contract["material"])
        assert all(s["tag"] == "FFFFFFFF" for s in p["direct_slots"] if s["offset"] in (8, 12, 20))
        own = next(o for o in p["owners"] if o["wrapper"] == contract["wrapper"])
        assert own["sequence"] == contract["sequence"] and own["inventory_hashes"] == [contract["inventory_hash"]]
        nodes.append(own["source_work"])
    namespace = dict(vars(base))
    namespace.update(PAIRS=PAIRS, SOURCE=SOURCE, MATERIALS=MATERIALS, SOURCE_NODES=nodes)
    # Neither own PS reads additive environment t11/t13. Retain every source
    # statement; only the established optional visibility provider is adapted.
    def environment(code):
        assert "P_t11_" not in code and "P_t13_" not in code
        return code, dict(mode="source_has_no_additive_scene_environment", source_body_changed=False)
    namespace["disable_additive_environment"] = environment
    lowering = inspect.getsource(base.lower_cpu)
    lowering = replace_once(lowering, "local_birth_direction=(1,0,0)", "local_birth_direction=(0,0,0)")
    lowering = replace_once(lowering,
        "        machine.supply(5,1,(2,),(1,),'Explicit MC initial Generic1.Z; original producer unknown')\n", "")
    lowering = replace_once(lowering, "initial_Generic1_Z=1,", "initial_Generic1_Z='not required by these source programs',")
    exec(compile(lowering, __file__ + "::shared_lowering", "exec"), namespace)
    publication = inspect.getsource(base.publish)
    publication = replace_once(publication,
        "own=read(EV/'solar_grenade_sustain_candidate_run1/source_candidate_run2/owned_particle_dependencies.json')",
        "own=read(SOURCE/'item_owned_inventory.json')")
    publication = replace_once(publication, "source_nodes=own['source_sequence']['nodes']", "source_nodes=SOURCE_NODES")
    publication = replace_once(publication, "and n['index']==config['work']", "and n['index']==config['work']and n.get('particles')==[particle]")
    publication = replace_once(publication, "folder=EV/f'solar_element_materials_run1/materials/{tag}'", "folder=MATERIALS/tag")
    assert publication.count("EV/f'solar_element_cpu_programs_run3/{program_tag}/decoded.json'") == 3
    publication = publication.replace("EV/f'solar_element_cpu_programs_run3/{program_tag}/decoded.json'", "SOURCE/f'cpu/{program_tag}/decoded.json'")
    publication = replace_once(publication, "cpu.material_interface(EV,tag)", "cpu.material_interface(EV,tag,[MATERIALS])")
    publication = replace_once(publication, "mc_generic_lane_overrides={'1':{'3':1.0}}", "mc_generic_lane_overrides={}")
    publication = replace_once(publication, "sequence='80C3474F',wrapper='80A5A74D',inventory_hash=2216698406",
        "sequence=config['sequence'],wrapper=config['wrapper'],inventory_hash=config['inventory_hash']")
    publication = replace_once(publication, "dict(inventory_hash=2216698406,particle=particle", "dict(inventory_hash=config['inventory_hash'],particle=particle")
    publication = replace_once(publication, "event='field_start'", "event=config['event']")
    publication = replace_once(publication, "mc_repeat_source_lifetime=True", "mc_repeat_source_lifetime=False,mc_birth_window_seconds=0.,MC_mapping='actual MC event -> one exact-owned original-life source particle; native phase unverified'")
    publication = replace_once(publication, "MC_policy='explicit same-field composition/repeat; do not claim both native source branches are selected simultaneously'",
        "MC_policy='one birth, original five-second life; field_start is cleared by real field_stop; impact persists for source life; death/world exit cleanup'")
    publication = replace_once(publication, "f'E:/A2/solar_element_inputs_20261013_run1/raw/{program_tag}.bin'", "f'E:/A2/solar_seven_grenade_inputs_20261013_run1/raw/{program_tag}.bin'")
    publication = replace_once(publication, "profile_path='native_skills/vfx/solar_grenade_core_profiles.json'", "profile_path='native_skills/vfx/solar_other_grenade_source_profiles.json'")
    publication = replace_once(publication, "source_reference=ref(EV/'solar_grenade_sustain_candidate_run1/source_candidate_run2/owned_particle_dependencies.json')", "source_reference=ref(SOURCE/'item_owned_inventory.json')")
    publication = replace_once(publication, "scope='SolarGrenade2216698406 owned CPU glow/flame candidates'", "scope='Thermite3969294337 and Firebolt2202441959 exact-owned CPU source layers'")
    publication = replace_once(publication, "simultaneous_MC_layers='58 and60 are an explicit MC composition, not recovered native branch selection'", "simultaneous_MC_layers='one selected original layer per exact inventory; native selected branch remains unknown'")
    publication = replace_once(publication, "repeat_policy='one original-life particle per binding repeats while the same real field_start persists; field_stop/death/world exit cleanup'", "repeat_policy='one birth only; no repeat; impact natural lifetime or active field_start/field_stop; death/world exit cleanup'")
    exec(compile(publication, __file__ + "::shared_publication", "exec"), namespace)
    namespace["publish"](argparse.Namespace(out=args.out, particle=None, install=False))
    if args.install:
        receipt = source.read(args.out / "receipt.json")
        checked = []
        for row in receipt["files"]:
            relative = _project_path(Path(row["path"])).relative_to("src/main/resources/assets/destiny2mod")
            prepared = args.out / "resources/assets/destiny2mod" / relative
            target = (source.ROOT / row["path"]).resolve()
            target.relative_to((source.ROOT / "src/main/resources/assets/destiny2mod").resolve())
            assert source.ref(prepared)["sha256"] == row["sha256"]
            before = source.ref(target)["sha256"] if target.exists() else None
            assert before == row.get("before_sha256"), "Production baseline changed"
            checked.append((row, relative, prepared, target, before))
        for row, relative, prepared, target, before in checked:
            if before is not None:
                base.checked_copy(target, args.out / "before/assets/destiny2mod" / relative, before)
            content = source.raw(prepared)
            target.parent.mkdir(parents=True, exist_ok=True)
            if before != row["sha256"]:
                assert (source.ref(target)["sha256"] if target.exists() else None) == before
                temporary = target.with_name(target.name + ".solar-install-" + uuid.uuid4().hex + ".tmp")
                with open(base.native(temporary), "xb") as stream:
                    stream.write(content)
                os.replace(base.native(temporary), base.native(target))
            assert source.ref(target)["sha256"] == row["sha256"]
        receipt.update(installed=True, installation_tool=source.ref(__file__),
                       installation_policy="all destinations SHA-preflighted; every existing destination backed up; changed bytes atomically replaced")
        source.save(args.out / "receipt.json", receipt)
    source.save(args.out / "exact_skill_event_contract.json", dict(schema=1, tool=source.ref(__file__),
        catalog=source.ref(source.SK / "official_catalog.json"),
        gameplay=source.ref(source.ROOT / "src/main/resources/data/destiny2mod/guardian_native_grenade_gameplay.json"),
        rows=list(PAIRS.values()), native_phase_verified=False, original_shader_body_retained=True))


if __name__ == "__main__":
    main()
