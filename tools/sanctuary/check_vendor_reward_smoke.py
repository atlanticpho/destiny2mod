"""Compare the actual 1440x810 vendor smoke captures with the bound GUI sprites."""
import argparse
import json
from pathlib import Path
from PIL import Image

ASSETS = Path(__file__).resolve().parents[2] / "src/main/resources/assets/destiny2mod"
SPRITES = ASSETS / "textures/gui/sprites/sanctuary"


def check(report):
    data = json.loads(report.read_bytes())
    frames = {c["label"]: Path(c["file"]) for c in data["captures"]}
    profiles = json.loads((ASSETS / "sanctuary/vendor_ui.json").read_bytes())["vendors"]
    # Measured first-card origins in the smoke fixture's 640x360 logical viewport.
    # Ignore the border, lower progress bar and top-right status overlay.
    def matches(label, sprite, row):
        with Image.open(SPRITES / (sprite + ".png")) as src, Image.open(frames[label]) as capture:
            assert capture.size == (1440, 810)
            art = src.convert("RGBA")
            image = capture.convert("RGB")
        x, y = 373 * 2.25, row * 2.25
        width = 32 * 2.25
        checked = 0
        for i in range(int(x)+8, int(x)+55):
            for j in range(int(y)+8, int(y)+55):
                if i >= x+width/2 and j < y+width/2:
                    continue
                sample = art.getpixel((int((i+.5-x)*art.width/width), int((j+.5-y)*art.height/width)))
                if sample[3] < 255:
                    continue
                checked += 1
                if image.getpixel((i, j)) != sample[:3]:
                    return False
        return checked > 0

    rows = {}
    bounties = {p["id"]: p["bounty"].split(":sanctuary/")[1] for p in profiles if "bounty" in p}
    for vendor, sprite in bounties.items():
        label = next(c["label"] for c in data["captures"] if c["vendor"] == vendor and c["label"].endswith("-home"))
        weekly, daily = (142, 203) if vendor == "hawthorne" else (203, 264)
        # Zavala's focus container pushes bounties to page two.
        if vendor == "zavala":
            rows[vendor] = dict(weekly=matches(label, sprite, 269), daily=matches("28-zavala-direct-claim", sprite, 142))
        else:
            rows[vendor] = dict(weekly=matches(label, sprite, weekly), daily=matches(label, sprite, daily))
    # Rank drops must never replace the catalogue with a bundle or an item detail.
    captures = {row["label"]: row for row in data["captures"]}
    props = json.loads((ASSETS / "sanctuary/native_widgets.json").read_bytes())["properties"]

    def face(label):
        # Compare a patch of the active engram against the vendor's empty header.
        with Image.open(frames[label]) as src:
            def px(node, field):
                return round(props[str(node)][field] * 1080) * src.height / 1080
            left = src.width - px(5711, "520")
            x = round(left + px(5733, "529/2/0") + px(5747, "529/2/0") + px(5747, "1536")
                      - px(5795, "529/2/2") - px(5795, "520") * .75)
            y = round((px(5733, "1537") - px(5747, "1537") + px(5795, "521")) / 2 + px(5795, "529/2/1"))
            return src.crop((x-2, y-2, x+3, y+3)).convert("RGB").tobytes()

    direct = {}
    for vendor, before, after in (
        ("hawthorne", "24-hawthorne-two-pending", "25-hawthorne-direct-claim"),
        ("zavala", "13-reward-claimed", "28-zavala-direct-claim"),
    ):
        home = next(row for row in data["captures"] if row["vendor"] == vendor and row["label"].endswith("-home"))
        pending, claimed = captures[before], captures[after]
        direct[vendor] = (
            data["actions"].count("direct-engram:" + vendor) == 1
            and pending["vendor"] == claimed["vendor"] == vendor
            and pending["entry_count"] == claimed["entry_count"]
            and pending["glimmer"] == claimed["glimmer"]
            and (pending["engrams"], claimed["engrams"]) == (2, 1)
            and face(home["label"]) != face(before) == face(after)
            and all(matches(label, bounties[vendor], 142) for label in (before, after))
        )
    remaining = captures["28-zavala-direct-claim"]
    focused = captures["29-zavala-focused"]
    focus = (focused["vendor"] == remaining["vendor"] == "zavala"
             and focused["engrams"] == 0
             and remaining["glimmer"] - focused["glimmer"] == 1000
             and face("01-zavala-home") == face("29-zavala-focused")
             and "focus-via-packet:zavala:replay" in data["actions"])
    sealed = data["sealed_reward_checks"]
    return dict(run=data["run_id"], samples=rows, direct=direct, focus=focus, sealed=sealed,
                passed=data["passed"] and len(rows)==5 and all(all(r.values()) for r in rows.values())
                and focus and all(direct.values()) and set(sealed)=={"TITAN","HUNTER","WARLOCK","banshee44"})


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("report", type=Path)
    result = check(parser.parse_args().report)
    print(json.dumps(result, indent=2))
    raise SystemExit(0 if result["passed"] else 1)
