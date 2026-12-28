"""Bind character gear art from the published inventory and display definitions.

Run after changing the item catalogue. Only the referenced gun slot sprites
are included, even if other packs provide a gun/slot directory.
"""
from pathlib import Path
import argparse
import json

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "src/main/resources/assets"
MOD = ASSETS / "destiny2mod"
PACK = "destiny2_gunpack"
SLOT = f"{PACK}:gun/slot/"


def read(path):
    return json.loads(path.read_text(encoding="utf-8-sig"))


def publish(path, data, check):
    if read(path) == data:
        return
    if check:
        raise ValueError(f"Outdated character bindings in {path}")
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def bind(check):
    icons_path = MOD / "inspect_icons.json"
    atlas_path = ASSETS / "minecraft/atlases/gui.json"
    atlas = read(atlas_path)
    icons = {k: v for k, v in read(icons_path).items()
             if not v.startswith(f"{PACK}:textures/gun/slot/")}
    items = read(MOD / "native_skills/character_scene/item_tooltips.json")["items"]
    armor = read(ROOT / "docs/armor-icon-sources.json")
    originals = read(ROOT / "docs/lightgg-icon-sources.json")
    slots = set()
    for key, item in items.items():
        family, name = key.split("/", 1)
        identity = item["inventory_hash"]
        if family == "weapon" and key in icons:
            # Existing inspection sprites include variants without a separate
            # display/guns entry. The tooltip identity must match their source.
            doc, _, ref = item["source_identity"].partition("#")
            record = read(ROOT / doc)
            expected = record[ref]["inventoryHash"] if ref else record["inventory_hash"]
            if int(expected) != identity:
                raise ValueError(f"Wrong inspection icon source for {key}")
        elif family == "weapon":
            index = read(ASSETS / PACK / "index/guns" / f"{name}.json")
            owner, display = index["display"].split(":")
            slot = read(ASSETS / owner / "display/guns" / f"{display}.json")["slot"]
            if not slot.startswith(SLOT) or index["item_type"] != name:
                raise ValueError(f"Unresolved slot for {key}: {slot}")
            slots.add(slot)
            icons[key] = f"{PACK}:textures/{slot.split(':')[1]}.png"
        elif family == "armor":
            origin = item["source_identity"].split("#", 1)[1].split(";", 1)[0]
            if key in originals or origin in originals:
                origin = key if key in originals else origin
                source = originals[origin]
                texture = (ROOT / Path(source["target"].replace("\\", "/"))).relative_to(MOD)
                source_id = source["inventoryHash"]
            else:
                source_id = armor[origin]["hash"]
                texture = Path("textures/gui/inspect/icons/armor") / (origin.replace("/", "_") + ".png")
            if int(source_id) != identity:
                raise ValueError(f"Wrong inventory source for {key}")
            icons[key] = f"destiny2mod:{texture.as_posix()}"
        else:
            continue
        namespace, path = icons[key].split(":")
        if not (ASSETS / namespace / path).is_file():
            raise FileNotFoundError(icons[key])
    sources = atlas["sources"]
    sources[:] = [s for s in sources if not (s["type"] == "minecraft:single"
                  and s["resource"].startswith(SLOT) and "sprite" not in s)]
    sources.extend({"type": "minecraft:single", "resource": slot} for slot in sorted(slots))
    publish(icons_path, icons, check)
    publish(atlas_path, atlas, check)
    print(f"Character gear: {len(slots)} gun slot sprites, "
          f"{sum(key.startswith('armor/') for key in items)} armor identities")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--check", action="store_true")
    bind(parser.parse_args().check)
