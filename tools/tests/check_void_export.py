"""Offline audit of a supplied Void export against the installed MC assets."""
from argparse import ArgumentParser
from collections import Counter
from hashlib import sha256
import json
import math
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets/destiny2mod"
DATA = RES / "data/destiny2mod"


def read(path):
    return json.loads(path.read_text(encoding="utf-8-sig"))


def require(ok, detail):
    if not ok:
        raise ValueError(detail)


def pixels(path):
    with Image.open(path) as image:
        return image.size, image.convert("RGBA").tobytes()


def unique(rows):
    index = {row["inventory_hash"]: row for row in rows}
    require(len(index) == len(rows), "duplicate inventory hash")
    return index


def choices(path):
    rows = [row for row in read(path)["entries"] if row["element"] == "void"]
    result = {(r["character_class"], r["category"], r["inventory_hash"]): r for r in rows}
    require(len(rows) == len(result), "duplicate class choice")
    return result


def verify_mounts(rows):
    adapters = read(ASSETS / "guardian_skill_grip_adapters.json")["bindings"] + read(
        ASSETS / "guardian_skill_shield_mounts.json")["bindings"]
    for row in rows:
        clip = row["body_clip"]
        body = ASSETS / "guardian_animations" / (clip + ".json")
        for field, path in (("body", body), ("socket", ASSETS / row["socket_curve"].split(":")[1]),
                            ("texture", ASSETS / row["texture"].split(":")[1]),
                            ("mesh", ASSETS / row["mesh"].split(":")[1])):
            require(sha256(path.read_bytes()).hexdigest() == row[field + "_sha256"], path)
        socket = read(ASSETS / row["socket_curve"].split(":")[1])
        require(socket["body_resource"]["sha256"] == row["body_sha256"] and
                socket["target_view"] == row["view"] and
                all(socket[k] == row[k] for k in ("body_clip", "hand", "locator")), clip)
        matches = [r for r in adapters if all(r["key"][k] == row[k] for k in ("body_clip", "hand", "view"))]
        require(len(matches) == 1, clip)
        adapter = matches[0]
        if row["view"] == "tp":
            require(read(body)["inventory_hash"] == adapter["key"]["inventory_hash"], clip)
        for field in ("mesh", "mesh_sha256", "body_sha256", "socket_sha256"):
            require(adapter[field] == row[field], (clip, field))
        if "mesh_grip_point_blocks" in adapter:
            matrix = row["mesh_to_locator"]
            point = adapter["mesh_grip_point_blocks"] + [1]
            result = [sum(matrix[i + 4*j]*point[j] for j in range(4)) for i in range(3)]
            require(math.dist(result, adapter["mesh_grip_after_mesh_to_locator_blocks"]) < 1e-6, clip)


def audit(export, report_character_changes=False):
    coverage = unique(read(export / "coverage/void-skills.json"))
    index = read(ASSETS / "native_skills/void_skill_icons.json")
    icons = unique(index["icons"] + index["passive_icons"])
    routes = unique(read(export / "void-native-routes.json"))
    definitions = choices(DATA / "guardian_skill_definitions.json")
    catalog = choices(ASSETS / "skill_catalog.json")
    require(definitions.keys() == catalog.keys(), "class catalogue mismatch")
    require(coverage.keys() == icons.keys() == routes.keys() == {key[2] for key in definitions},
            "export, icon and choice identity sets differ")
    for key, row in definitions.items():
        require(row["runtime_available"] == (catalog[key]["mod_status"] != "missing"), key)
        if key[1] in ("aspect", "fragment") or "runtime_scope" in catalog[key]:
            require(row.get("runtime_scope") == catalog[key].get("runtime_scope"), key)
    for number, row in coverage.items():
        local = icons[number]
        require(row["item"] == local["native_item_tag"] == routes[number]["item"], number)
        foreground = ROOT / local["file"]
        require(sha256(foreground.read_bytes()).hexdigest() == local["resourceSha256"], foreground)
        for field, key in (("primary", "native_primary"), ("background", "native_background")):
            require(Path(local[key]).stem.upper() == row[field], (number, field))
            supplied = export / "textures" / (row[field] + ".png")
            installed = foreground if field == "primary" else foreground.parent / local[key]
            require(pixels(supplied) == pixels(installed), (number, installed))
    counts = {}
    for label, installed, key in (
        ("void_sequence_actions", DATA / "guardian_native_sequence_actions.json", "actions"),
        ("void_sequence_actions", DATA / "guardian_native_sequence_actions.json", "bindings"),
        ("void_mesh_bindings", ASSETS / "guardian_skill_meshes.json", "bindings"),
        ("void_fp_profiles", ASSETS / "guardian_fp_profiles.json", "profiles"),
    ):
        rows = read(export / "installed-bindings" / (label + ".json"))[key]
        current = read(installed)[key]
        require(rows and all(row in current for row in rows), (label, key))
        if label == "void_mesh_bindings":
            verify_mounts(rows)
        counts[label + "." + key] = len(rows)
    original = export / "current-mc-resources/assets/destiny2mod"
    files = [p for p in original.rglob("*") if p.is_file()]
    require(files, "no MC resources")
    character_changes = []
    missing_character_files = []
    for path in files:
        relative = path.relative_to(original)
        current = ASSETS / relative
        if current.is_file() and path.read_bytes() == current.read_bytes():
            continue
        if report_character_changes and relative.parent in (Path("native_skills/character_scene"), Path("guardian_animations/emotes")):
            differences = character_changes if current.is_file() else missing_character_files
            differences.append(relative.as_posix())
        else:
            raise ValueError(f"Converted file differs: {relative}")
    audio = read(export / "audio-routes.json")
    enabled = {(key[1], key[2]) for key, row in definitions.items() if row["runtime_available"]}
    print(json.dumps(dict(choices=len(definitions), items=len(coverage), layers=2*len(coverage),
                          converted_files=len(files), identical_files=len(files)-len(character_changes)-len(missing_character_files),
                          missing_character_files=sorted(missing_character_files),
                          changed_character_files=sorted(character_changes), bindings=counts,
                          enabled=Counter(category for category, _ in enabled),
                          unverified_effects=sum(not r["runtime_effect_route_verified"] for r in routes.values()),
                          unassigned_audio=sum(not r["skill_phase_assignment_verified"] for r in audio)),
                     indent=2))


if __name__ == "__main__":
    parser = ArgumentParser(description=__doc__)
    parser.add_argument("export", type=Path)
    parser.add_argument("--report-character-changes", action="store_true",
                        help="Report differences in the separate character page and emotes without failing the Void audit")
    args = parser.parse_args()
    audit(args.export, args.report_character_changes)
