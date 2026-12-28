"""Round-trip locally supplied artwork through the skill-icon pack importer."""
import io
import json
import sys
import tempfile
import zipfile
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from import_guardian_skill_icons import ICONS, build_pack


def picture(fmt, mode, color):
    data = io.BytesIO()
    Image.new(mode, (7, 5), color).save(data, format=fmt)
    return data.getvalue()


def check():
    with tempfile.TemporaryDirectory() as tmp:
        root = Path(tmp)
        folder = root / "local" / "nested"
        folder.mkdir(parents=True)
        original = "5ed90305d6131582eb76abd99c487826"
        jpeg = picture("JPEG", "RGB", (173, 62, 205))
        (folder / (original.upper() + ".JPG")).write_bytes(jpeg)
        unrelated = folder / "unrelated.png"
        unrelated.write_bytes(picture("PNG", "RGBA", (10, 28, 60, 111)))
        override = picture("PNG", "RGBA", (144, 120, 109, 73))
        passive = "subclass/arc_titan/fragment_spark_of_shock"
        pack = root / "source.zip"
        with zipfile.ZipFile(pack, "w") as archive:
            archive.writestr("user/supplied/1399216.png", override)
            archive.writestr("same-file/" + original + ".jpg", jpeg)
            archive.writestr(f"wrapped/{ICONS}/{passive}.png", override)
        out = root / "output.zip"
        count, affected, added = build_pack([root / "local", pack], out)
        assert (count, affected, added) == (3, {"1399216", "4051767608", "1727069364"}, {"1399216", "4051767608"})
        with zipfile.ZipFile(out) as archive:
            assert set(archive.namelist()) == {"pack.mcmeta", f"{ICONS}/{original}.png", f"{ICONS}/1399216.png", f"{ICONS}/{passive}.png"}
            assert json.loads(archive.read("pack.mcmeta"))["pack"]["pack_format"] == 34
            with Image.open(io.BytesIO(jpeg)) as source, Image.open(io.BytesIO(archive.read(f"{ICONS}/{original}.png"))) as converted:
                assert converted.format == "PNG" and converted.size == source.size
                assert converted.tobytes() == source.convert("RGBA").tobytes()
            with Image.open(io.BytesIO(archive.read(f"{ICONS}/1399216.png"))) as converted:
                assert converted.getpixel((1, 1)) == (144, 120, 109, 73)
        saved = out.read_bytes()
        (folder / "1399216.png").write_bytes(picture("PNG", "RGBA", (0, 1, 2, 3)))
        for inputs, error_message in [([root / "local", pack], "Conflicting artwork"), ([unrelated], "No input images")]:
            try:
                build_pack(inputs, out)
            except ValueError as error:
                assert error_message in str(error)
            else:
                raise AssertionError(error_message)
            assert out.read_bytes() == saved


if __name__ == "__main__":
    check()
    print("PASS local skill icon import: nested JPG to PNG, alpha, shared identity, per-ID override, "
          "existing atlas slug, ZIP, deduplication, collision and empty-input preservation")
