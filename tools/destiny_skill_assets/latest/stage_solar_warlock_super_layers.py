"""Publish the omitted, already closed Warlock super colour layers.

This keeps the original CPU samples, shader programs and texture mips.  The
existing paid MC super_start remains the host event; native branch/view and
emitter selection are not inferred from an item merely owning a resource.
"""
from __future__ import annotations

import argparse
import json
from pathlib import Path
import struct
import subprocess
import sys

from publish_solar_mrt_layers import (ROOT, EV, VERSION, PinnedSources, read,
    reference, save, same_node, sequence_nodes)


# inventory, sequence, Work index, particle, CPU program, raster material
# Song's two Works share parent3 with the already installed 3470F Work1.
# Daybreak G7 is published by the full cast-owned Work timeline.

LAYERS = (
    (2274196884, "80C3473A", 7, "80C34729", "80C34727", "80C34728"),
    (2274196884, "80C3473A", 8, "80C34732", "80C3472C", "80C3472F"),
)
PROFILE = ROOT / "src/main/resources/assets/destiny2mod/native_skills/vfx/solar_cpu_layers.json"


def bindings():
    pins = PinnedSources()
    inventory_path = EV / "solar_element_sources_run1/item_owned_inventory.json"
    direct_path = EV / "solar_element_sources_run1/direct_particle_inputs.json"
    pins.pin(inventory_path)
    pins.pin(direct_path)
    inventory, direct = read(inventory_path), read(direct_path)
    if inventory["source_version"] != VERSION or direct["source_version"] != VERSION:
        raise ValueError("Warlock source versions differ")
    particles = {row["particle"]: row for row in direct["particles"]}
    result = []
    for item_hash, sequence, work, particle, program, material in LAYERS:
        item = next(row for row in inventory["items"] if row["inventory_hash"] == item_hash)
        _, item_bytes = pins.check(item["source_item"])
        matches = []
        for prop in item["properties"]:
            selector = prop["selector_property"]
            offset = selector["source_offset"]
            if item_bytes[offset:offset + 40].hex() != selector["raw40_hex"]:
                raise ValueError("Warlock source item selector bytes differ")
            for component in prop["components"]:
                if component["tag"] != sequence:
                    continue
                _, wrapper_bytes = pins.check(prop["wrapper_source"])
                offset = component["offset"]
                if wrapper_bytes[offset:offset + 12].hex() != component["raw12"]:
                    raise ValueError("Warlock wrapper ownership bytes differ")
                _, sequence_bytes = pins.check(component["source"])
                parsed = {(row["group"], row["index"]): row for row in sequence_nodes(sequence_bytes)}
                nodes = {(row["group"], row["index"]): row for row in component["nodes"]}
                node = nodes[("work", work)]
                same_node(node, parsed[("work", work)])
                if node.get("particles") != [particle]:
                    raise ValueError("Warlock Work no longer owns this particle")
                groups = {row["index"]: row for row in component["nodes"] if row["group"] == "group"}
                parent, delay, seen = node["parent"], node["start"], set()
                while parent >= 0:
                    if parent in seen:
                        raise ValueError("Cyclic Warlock source group")
                    seen.add(parent)
                    group = groups[parent]
                    same_node(group, parsed[("group", parent)])
                    delay += group["start"]
                    parent = group["parent"]
                matches.append(dict(wrapper=prop["wrapper"], sequence=sequence,
                    sequence_source=component["source"], work=work, offset=node["offset"],
                    parent=node["parent"], configured_duration=node["configured_duration"],
                    relative_start_seconds=delay))
        if not matches or len({row["relative_start_seconds"] for row in matches}) != 1:
            raise ValueError("Ambiguous Warlock source relative start")
        declaration = particles[particle]
        _, particle_bytes = pins.check(declaration["source"])
        if (declaration["program"], declaration["raster_material"]) != (program, material) \
                or len(particle_bytes) != 72 \
                or struct.unpack_from("<I", particle_bytes, 0)[0] != int(program, 16) \
                or struct.unpack_from("<I", particle_bytes, 24)[0] != int(material, 16):
            raise ValueError("Warlock source particle CPU/material binding differs")
        result.append(dict(inventory_hash=item_hash, particle=particle, program=program,
            material=material, event="super_start", mc_birth_count=1,
            mc_delay_seconds=matches[0]["relative_start_seconds"],
            MC_mapping="Existing paid MC super_start; one original source layer, authored relative Work/group delay",
            source_phase_verified=False, native_view_selection_verified=False,
            native_emitter_schedule_verified=False, native_attachment_verified=False,
            source_ownership=matches))
    return result, pins


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--out", type=Path, required=True)
    parser.add_argument("--install", action="store_true")
    args = parser.parse_args()
    out = args.out.resolve()
    if out.exists():
        raise ValueError("Choose a fresh Warlock publication directory")
    rows, pins = bindings()
    save(out / "MC_bindings.json", dict(schema=1, source_version=VERSION, element="solar",
        bindings=rows, MC_adaptations=dict(event="Existing paid super_start",
        births="One per exact binding; no looping or source-lifetime repetition",
        relative_delays="Original Work plus ancestor-group starts",
        native_phase_verified=False, native_view_selection_verified=False,
        native_emitter_schedule_verified=False, visual_acceptance=False)))
    command = [sys.executable, "-B", str(ROOT / "tools/destiny_skill_assets/latest/publish_solar_cpu_layers.py"),
        "--bindings", str(out / "MC_bindings.json"), "--merge-existing", str(PROFILE),
        "--out", str(out / "publication")]
    if args.install:
        command.append("--install")
    subprocess.run(command, cwd=ROOT, check=True)
    save(out / "source_contract.json", dict(schema=1, source_version=VERSION,
        tool=reference(__file__), sources=list(pins.files.values()), bindings=rows,
        original_shader_or_texture_arithmetic_changed=False,
        continuous_aura_or_attack_or_hit_or_stop_restored=False,
        native_phase_verified=False, visual_acceptance=False))


if __name__ == "__main__":
    main()
