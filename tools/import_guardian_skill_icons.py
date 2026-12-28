"""Build a Minecraft GUI resource pack from locally supplied skill icons.

Pass one or more directories, individual PNG/JPEG files, or ZIP resource packs.
Use the Manifest image basename for all skills sharing that picture, or use the
decimal inventory hash to supply artwork for only one skill. Nested input
directories are accepted. A packaged icon can also keep its existing atlas path.
"""
import argparse
import io
import json
import os
import tempfile
import zipfile
from pathlib import Path, PurePosixPath

from PIL import Image


RESOURCES = Path(__file__).resolve().parents[1] / "src/main/resources"
ASSETS = "assets/destiny2mod"
ICONS = f"{ASSETS}/textures/gui/inspect/icons/ability"
FORMATS = {".png", ".jpg", ".jpeg"}


def catalog():
    entries = {}
    for path in sorted((RESOURCES / ASSETS / "native_skills").glob("*_skill_icons.json")):
        index = json.loads(path.read_bytes())
        for row in index["icons"] + index.get("passive_icons", []):
            item = str(row["inventory_hash"])
            original = row.get("source_file") or row["url"]
            entries[item] = (PurePosixPath(original).stem, row.get("slug", ""))
    return entries


def matched_key(name, keys, slugs):
    path = PurePosixPath(name.replace("\\", "/").lower())
    if path.suffix not in FORMATS:
        return None
    if path.stem in keys:
        return path.stem
    # Packaged slugs are meaningful only underneath the actual ability directory.
    parts = path.with_suffix("").as_posix().split(ICONS + "/")
    if len(parts) > 1 and parts[-1] in slugs:
        return parts[-1]
    return None


def read_inputs(inputs, keys, slugs):
    for path in inputs:
        if path.is_dir():
            for root, _, names in os.walk(path):
                for name in names:
                    file = Path(root, name)
                    key = matched_key(str(file), keys, slugs)
                    if key:
                        yield key, str(file), file.read_bytes()
        elif path.is_file() and path.suffix.lower() == ".zip":
            with zipfile.ZipFile(path) as pack:
                for item in pack.infolist():
                    key = matched_key(item.filename, keys, slugs)
                    if key and not item.is_dir():
                        yield key, f"{path}!/{item.filename}", pack.read(item)
        elif path.is_file():
            key = matched_key(str(path), keys, slugs)
            if key:
                yield key, str(path), path.read_bytes()
        else:
            raise ValueError(f"Input does not exist: {path}")


def build_pack(inputs, output):
    entries = catalog()
    keys = set(entries) | {source for source, _ in entries.values()}
    slugs = {slug for _, slug in entries.values() if slug}
    icons = {}
    sources = {}
    for key, source, data in read_inputs(inputs, keys, slugs):
        with Image.open(io.BytesIO(data)) as image:
            if image.format not in {"PNG", "JPEG"}:
                raise ValueError(f"Expected PNG or JPEG: {source}")
            encoded = io.BytesIO()
            image.convert("RGBA").save(encoded, format="PNG")
        png = encoded.getvalue()
        if key in icons and icons[key] != png:
            raise ValueError(f"Conflicting artwork for {key}: {sources[key]} and {source}")
        icons[key] = png
        sources[key] = source
    if not icons:
        raise ValueError("No input images matched a skill source filename, inventory hash or atlas path.")

    output = output.resolve()
    if output in (path.resolve() for path in inputs):
        raise ValueError("Choose a separate output ZIP for the generated resource pack.")
    output.parent.mkdir(parents=True, exist_ok=True)
    pack_format = json.loads((RESOURCES / "pack.mcmeta").read_bytes())["pack"]["pack_format"]
    metadata = {"pack": {"pack_format": pack_format, "description": "Local Guardian skill icons"}}
    with tempfile.NamedTemporaryFile(dir=output.parent, delete=False) as pending:
        temporary = Path(pending.name)
    try:
        with zipfile.ZipFile(temporary, "w") as pack:
            pack.writestr("pack.mcmeta", json.dumps(metadata))
            for key, png in sorted(icons.items()):
                pack.writestr(f"{ICONS}/{key}.png", png)
        os.replace(temporary, output)
    finally:
        temporary.unlink(missing_ok=True)
    covered = {item for item, (source, slug) in entries.items() if item in icons or source in icons or slug in icons}
    packaged = {item for item, (_, slug) in entries.items() if slug and (RESOURCES / ICONS / (slug + ".png")).is_file()}
    return len(icons), covered, covered - packaged


def main():
    parser = argparse.ArgumentParser(description=__doc__,
        epilog="Example: python tools/import_guardian_skill_icons.py my-icons --output Guardian-icons.zip")
    parser.add_argument("inputs", nargs="+", type=Path, metavar="LOCAL_INPUT")
    parser.add_argument("--output", type=Path, required=True, help="resource-pack ZIP to write or replace")
    args = parser.parse_args()
    try:
        images, covered, added = build_pack(args.inputs, args.output)
    except (ValueError, OSError, zipfile.BadZipFile) as error:
        parser.exit(1, f"{error}\n")
    print(f"{args.output}: {images} image(s), {len(covered)} inventory item(s), "
          f"{len(added)} item(s) with no bundled image now supplied")


if __name__ == "__main__":
    main()
