"""Refresh the passive client observer from the four production Fists banks."""
from pathlib import Path
import hashlib
import json
import re

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / "src/main/resources/assets"
CENSUS = ROOT / "src/gameTest/resources/data/destiny2mod/native_fists_complete_client_census.json"
OBSERVER = ROOT / "src/gameTest/java/com/atlanticpho/destiny2mod/gametest/ArcNativeFistsCompleteObserver.java"
BANKS = ("fists_start_complete", "fists_actions_complete", "fists_surface_impacts", "fists_model_linked")
FIELDS = ("index", "kind", "schema", "offset", "parent", "parent_packed", "flags", "start",
          "configured_delay_range", "configured_duration_range", "particle_references")


def digest(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def main():
    census = json.loads(CENSUS.read_text("utf-8"))
    sources, sequences = [], []
    linked_body = None
    for bank in BANKS:
        catalog = ASSETS / f"destiny2mod/native_skills/arc/{bank}/catalog.json"
        for key, parameter in json.loads(catalog.read_text("utf-8"))["parameters"].items():
            if "timeline" not in key and key != "arc_fists_model_linked_body_materials":
                continue
            path = ASSETS / parameter["resource"].replace(":", "/")
            if digest(path) != parameter["sha256"]:
                raise ValueError(f"Changed pinned source: {path}")
            source = json.loads(path.read_text("utf-8"))
            if key == "arc_fists_model_linked_body_materials":
                linked_body = source
                continue
            sources.append(dict(catalog=str(catalog), catalog_sha256=digest(catalog),
                                timeline_parameter=key, timeline_sha256=digest(path),
                                timeline_resource=parameter["resource"]))
            for sequence in source["sequences"]:
                sequences.append(dict(sequence=sequence["sequence"], source=sequence.get("source"),
                                      Works=[{k: w[k] for k in FIELDS if k in w} for w in sequence["works"]]))
    if len(sequences) != 47 or len({s["sequence"] for s in sequences}) != 47:
        raise ValueError("Different complete Fists sequence scope")
    if sum(len(s["Works"]) for s in sequences) != 442:
        raise ValueError("Different complete Fists Work scope")
    body_path = ROOT / "src/main/resources/data/destiny2mod/native_fists_body_materials.json"
    body_rows = json.loads(body_path.read_text("utf-8"))["rows"] + linked_body["rows"]
    body = {}
    for row in body_rows:
        stages = {}
        for stage in (7, 8):
            flat_index = max(row["additional_material_indices"][stage], row["replacement_material_indices"][stage])
            if flat_index >= 0:
                # The passive observer indexes the actual MC rigid source ABI.
                # Keep the whole native bundle too; geometry variants are not five effects.
                stages[str(stage)] = row["materials"][flat_index]
                stages[f"{stage}_native_bundle5"] = row["materials"][flat_index:flat_index + 5]
        body[f'{row["sequence"]}#{row["work"]}'] = stages
    census.update(source_sequences=47, source_Works=442, sources=sources, sequences=sequences,
                  body_works=body, body_source_catalog_sha256=digest(body_path),
                  original_predicates_review="All 47 source sequences are mapped. Only actually visited MOD allocations and selected draws earn runtime evidence; source variants and surface branches are not forced.")
    CENSUS.write_text(json.dumps(census, ensure_ascii=False, indent=2) + "\n", encoding="utf-8", newline="\n")
    text = OBSERVER.read_text("utf-8")
    text, count = re.subn(r'private static final String CENSUS_SHA256="[^"]+";',
                         f'private static final String CENSUS_SHA256="{digest(CENSUS)}";', text)
    if count != 1:
        raise ValueError("Observer census pin must be unique")
    OBSERVER.write_text(text, encoding="utf-8", newline="\n")
    print(f"Fists client census: 47 sequences, 442 Works, {len(body)} body definitions; {digest(CENSUS)}")


if __name__ == "__main__":
    main()
