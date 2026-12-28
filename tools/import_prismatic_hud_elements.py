"""Assign HUD elements to display choices from the locally cached inventory manifest."""
import argparse
from collections import Counter, defaultdict
from hashlib import sha256
import json
from pathlib import Path


ELEMENTS = {"arc", "solar", "void", "stasis", "strand"}
SLOTS = {"super": "supers", "melee": "melee", "grenade": "grenades",
         "class": "class_abilities", "movement": "movement"}
DEFAULT_PREVIEWS = Path(__file__).resolve().parents[1] / "src/main/resources/data/destiny2mod/guardian_branch_previews.json"


def derive(manifest, previews):
    # Infer the HUD enum from independently labelled single-element super plugs.
    damage_elements = defaultdict(set)
    single = defaultdict(list)
    for key, item in manifest.items():
        category = item.get("plug", {}).get("plugCategoryIdentifier", "").split(".")
        if len(category) != 3 or category[1] not in ELEMENTS or category[2] not in SLOTS.values():
            continue
        owner, element, slot = category
        display = item["displayProperties"]
        single[owner, slot, display["name"]].append((element, display.get("icon"), int(key)))
        if slot == "supers" and "hudDamageType" in item.get("talentGrid", {}):
            damage_elements[item["talentGrid"]["hudDamageType"]].add(element)
    if any(len(values) != 1 for values in damage_elements.values()):
        raise ValueError("Single-element super plugs disagree on the HUD damage enum")
    damage = {code: next(iter(values)) for code, values in damage_elements.items()}
    evidence = []
    for branch in previews["branches"]:
        if branch["element"] != "prismatic":
            continue
        owner = branch["character_class"]
        for slot, entries in branch["slots"].items():
            for entry in entries:
                key = entry["inventory_hash"]
                item = manifest[str(key)]
                if item["plug"]["plugCategoryIdentifier"] != f"{owner}.prism.{SLOTS[slot]}":
                    raise ValueError(f"Incorrect source plug for {owner}/{slot}/{key}")
                record = {"class": owner, "slot": slot, "inventory_hash": key}
                code = item.get("talentGrid", {}).get("hudDamageType")
                if code is not None:
                    element = damage.get(code)
                    record.update(method="talentGrid.hudDamageType", code=code)
                else:
                    # Some branches tint the same action's icon differently. Seeing an identical
                    # image from just one candidate is insufficient when its action spans branches.
                    display = item["displayProperties"]
                    candidates = single[owner, SLOTS[slot], display["name"]] + single["shared", SLOTS[slot], display["name"]]
                    related_elements = {e for e, _, _ in candidates}
                    matching = sorted(h for _, icon, h in candidates if icon and icon == display.get("icon"))
                    element = next(iter(related_elements)) if len(related_elements) == 1 and matching else None
                    record.update(method="unique_category_same_icon" if element else "unassigned",
                                  candidate_elements=sorted(related_elements), matching_inventory_hashes=matching)
                if element:
                    entry["hud_element"] = element
                else:
                    entry.pop("hud_element", None)
                record["hud_element"] = element
                evidence.append(record)
    return evidence


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("manifest_directory", type=Path)
    parser.add_argument("--previews", type=Path, default=DEFAULT_PREVIEWS)
    parser.add_argument("--write", action="store_true", help="Update the production JSON. By default check it.")
    parser.add_argument("--evidence", type=Path, help="Write the per-item evidence as JSON")
    args = parser.parse_args()
    before = args.previews.read_text(encoding="utf-8")
    previews = json.loads(before)
    filename = "en_DestinyInventoryItemDefinition.json"
    provenance = json.loads((args.manifest_directory / "provenance.json").read_bytes())
    source = (args.manifest_directory / filename).read_bytes()
    digest = sha256(source).hexdigest()
    if provenance["manifest_version"] != previews["manifest_version"] or not any(
            row["file"].replace("\\", "/").split("/")[-1] == filename and row["sha256"] == digest
            for row in provenance["tables"]):
        raise ValueError("Inventory file does not match the recorded manifest version or checksum")
    evidence = derive(json.loads(source), previews)
    result = json.dumps(previews, ensure_ascii=False, indent=2) + "\n"
    if args.write:
        args.previews.write_text(result, encoding="utf-8", newline="\n")
    elif json.loads(before) != previews:
        raise SystemExit("HUD elements differ from the inventory manifest")
    if args.evidence:
        receipt = {"manifest_version": previews["manifest_version"], "inventory_sha256": digest, "choices": evidence}
        args.evidence.write_text(json.dumps(receipt, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(dict(Counter(row["method"] for row in evidence)))


if __name__ == "__main__":
    main()
