"""Synchronize installed atlas descriptors after a chart-only UV rearrangement.

Source shader constants, detail UVs, independent forward plates, geometry and
animation data are not edited here. ``migrate_texture(ref)`` moves an atlas-sized
PNG with the caller's same old/new chart layout and returns its new resource ID;
this also lets shared dye inputs retain content-addressed filenames.
"""
from __future__ import annotations

import hashlib
import copy
import json
from pathlib import Path


ATLAS_SUFFIXES = ("", "_n", "_s", "_r", "_m", "_i", "_emission",
                  "_dye_base", "_dye_weights")


class AtlasRemap:
    def __init__(self, old, new, chart_aliases=None):
        self.old, self.new = old, new
        self.before = self._unique(old)
        self.after = self._unique(new)
        self.aliases = {k.lower(): v.lower() for k, v in (chart_aliases or {}).items()}

    @staticmethod
    def _unique(plan):
        result = {}
        for chart in plan["charts"]:
            key = chart["key"].lower()
            if key in result and result[key]["rect"] != chart["rect"]:
                raise ValueError("Conflicting atlas rectangles for " + key)
            result.setdefault(key, chart)
        return result

    def pair(self, key):
        key = key.lower()
        target = self.aliases.get(key, key)
        return self.before[key], self.after[target]

    def bone_key(self, bone):
        explicit = {c["key"].lower() for c in self.old["charts"]
                    if bone in c.get("bone_names", [])}
        if explicit:
            if len(explicit) != 1:
                raise ValueError("Ambiguous chart for bone " + bone)
            return next(iter(explicit))
        key = bone[5:].rsplit("_", 1)[0].lower()
        if not bone.startswith("mesh_") or key not in self.before:
            raise ValueError("No atlas chart for bone " + bone)
        return key

    def resolve(self, row, bones=None):
        keys = set()
        if bones:
            keys = {self.bone_key(b) for b in bones if b.startswith("mesh_")}
        elif row.get("key", "").lower() in self.before:
            keys = {row["key"].lower()}
        else:
            candidates = list(self.before.values())
            if "rect" in row:
                candidates = [c for c in candidates if c["rect"] == row["rect"]]
            if "entity" in row:
                candidates = [c for c in candidates if c["entity"] == row["entity"]]
            if "part" in row:
                part = row["part"]
                index = part.get("index") if isinstance(part, dict) else part
                candidates = [c for c in candidates if c["part"]["index"] == index]
            if "material" in row:
                candidates = [c for c in candidates if c["part"]["material"] == row["material"]]
            keys = {c["key"].lower() for c in candidates}
        if not keys:
            raise ValueError("Descriptor has no matching chart: " + str(row.get("material", row.get("key"))))
        pairs = [self.pair(k) for k in sorted(keys)]
        mappings = {(tuple(a["rect"]), tuple(b["rect"])) for a, b in pairs}
        if len(mappings) != 1:
            raise ValueError("Descriptor spans different atlas mappings: " + ", ".join(sorted(keys)))
        return pairs[0]

    @staticmethod
    def pixel_xy(x, y, before, after):
        a, b = before["rect"], after["rect"]
        return (b[0] + (x - a[0]) * b[2] / a[2],
                b[1] + (y - a[1]) * b[3] / a[3])

    def layer(self, layer):
        if "uv_transform" not in layer and "atlas_rect" not in layer:
            return
        a, b = self.resolve(layer, layer.get("bones"))
        ar, br = a["rect"], b["rect"]
        if "uv_transform" in layer:
            # Native UV = previous transform(old normalized, bottom-up UV).
            # Recover that old UV from the new normalized, bottom-up mesh UV.
            su = self.new["width"] * ar[2] / br[2] / self.old["width"]
            sv = self.new["height"] * ar[3] / br[3] / self.old["height"]
            bu = (ar[0] - br[0] * ar[2] / br[2]) / self.old["width"]
            bv = 1 - (ar[1] + (self.new["height"] - br[1]) * ar[3] / br[3]) / self.old["height"]
            u, v, x, y = layer["uv_transform"]
            layer["uv_transform"] = [u * su, v * sv, u * bu + x, v * bv + y]
        if "atlas_rect" in layer:
            layer["atlas_rect"] = list(br)

    def rect_row(self, row, triangles=False):
        a, b = self.resolve(row)
        if triangles:
            for triangle in row.get("triangles", []):
                for i in range(0, 6, 2):
                    triangle[i], triangle[i + 1] = self.pixel_xy(
                        triangle[i], triangle[i + 1], a, b)
        row["rect"] = list(b["rect"])


def sync_atlas_references(assets, output, slug, old_plan, new_plan, *,
                          texture_replacements=None, migrate_texture=None,
                          chart_aliases=None, merged_opaque=False):
    """Stage atlas descriptors; return files and the exact texture dependencies.

    ``assets`` and ``output`` are pack roots containing ``native`` and
    ``textures``. No production file is written unless the caller deliberately
    passes the same output root. Independent ``*_forward_*`` dye manifests are
    excluded: their rectangles and source plates belong to separate UV families.

    With ``merged_opaque=True`` the caller has already overlaid the proven native
    opaque chart pixels into the primary atlas. Only primary descriptors remain;
    the fallback routing metadata names that same primary atlas.
    """
    assets, output = Path(assets), Path(output)
    remap = AtlasRemap(old_plan, new_plan, chart_aliases)
    replacements = dict(texture_replacements or {})
    migrated = {}
    atlas_textures, independent_textures, files = set(), set(), []
    uv = Path("textures/gun/uv")
    primary = f"destiny2_gunpack:{uv.as_posix()}/{slug}"
    fallback = primary + "_opaque_static"
    if merged_opaque:
        for suffix in ATLAS_SUFFIXES:
            replacements.setdefault(fallback + suffix + ".png", primary + suffix + ".png")

    def texture(ref, atlas=False):
        if isinstance(ref, dict):
            if isinstance(ref.get("texture"), str):
                namespace, name = ref["texture"].split(":", 1)
                canonical = namespace + ":textures/" + name + ".png"
                replacement = texture(canonical, atlas)
                if replacement != canonical:
                    ns, value = replacement.split(":", 1)
                    if not value.startswith("textures/") or not value.endswith(".png"):
                        raise ValueError("Native texture reference requires a PNG resource: " + replacement)
                    ref["texture"] = ns + ":" + value[len("textures/"):-len(".png")]
            if isinstance(ref.get("mips"), list):
                ref["mips"] = [texture(v, atlas) for v in ref["mips"]]
            return ref
        if not isinstance(ref, str):
            return ref
        if ref in replacements:
            value = replacements[ref]
        elif atlas:
            if ref not in migrated:
                migrated[ref] = migrate_texture(ref) if migrate_texture else ref
            value = migrated[ref]
        else:
            value = ref
        if atlas:
            atlas_textures.add(value)
        elif value == ref:
            independent_textures.add(ref)
        return value

    def read(relative):
        path = assets / relative
        return json.loads(path.read_text(encoding="utf-8-sig")) if path.is_file() else None

    def put(relative, document):
        path = output / relative
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(json.dumps(document, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
        files.append(path)

    profile_path = Path("native") / (slug + "_lens.json")
    profile = read(profile_path)
    if profile is not None:
        for layer in profile.get("layers", []) + profile.get("distortions", []):
            remap.layer(layer)
            for field in ("mask", "normal", "gstack", "pattern_aux", "dye_base", "detail_normal"):
                if field in layer:
                    layer[field] = texture(layer[field])
            for field in ("faces", "flow_textures", "pattern_textures"):
                if isinstance(layer.get(field), list):
                    layer[field] = [texture(v) for v in layer[field]]
        put(profile_path, profile)

    route_path = Path("native") / (slug + "_surface_routes.json")
    routes = read(route_path)
    if routes is not None:
        for row in routes.get("routes", []):
            remap.rect_row(row)
        put(route_path, routes)

    opaque_path = uv / (slug + ".opaque_fallback.json")
    opaque = read(opaque_path)
    if opaque is not None:
        opaque.update(width=new_plan["width"], height=new_plan["height"])
        for row in opaque.get("layers", []):
            remap.rect_row(row)
            # These two values describe the installed atlas, not native inputs.
            if "runtime_crop" in row:
                row["runtime_crop"] = list(row["rect"][2:])
        if merged_opaque:
            opaque.update(texture=primary + ".png", merged_into_main=True)
            atlas_textures.add(primary + ".png")
        elif "texture" in opaque:
            opaque["texture"] = texture(opaque["texture"], atlas=True)
        put(opaque_path, opaque)

    families = {slug}
    if not merged_opaque:
        for suffix in (".dye.json", ".view.json", ".surface.json"):
            families.update(p.name[:-len(suffix)] for p in (assets / uv).glob(slug + "_opaque_static*" + suffix))
    for family in sorted(families):
        stem = f"destiny2_gunpack:{uv.as_posix()}/{family}"
        atlas_refs = {stem + suffix + ".png" for suffix in ATLAS_SUFFIXES}
        path = uv / (family + ".dye.json")
        dye = read(path)
        if dye is not None:
            if merged_opaque and family == slug:
                legacy = read(uv / (slug + "_opaque_static.dye.json"))
                if legacy:
                    # The primary document owns all completed ordinary charts.
                    # Bring over only proof/snapshots attached to the merged B
                    # pixels, never a legacy copy of factory/input/view channels.
                    if "source_opaque_density" not in dye and "source_opaque_density" in legacy:
                        dye["source_opaque_density"] = copy.deepcopy(legacy["source_opaque_density"])
                    for tag, value in legacy.get("factory_material_snapshots", {}).items():
                        dye.setdefault("factory_material_snapshots", {}).setdefault(tag, copy.deepcopy(value))
            if [dye["width"], dye["height"]] != [old_plan["width"], old_plan["height"]]:
                raise ValueError("Dye descriptor is from another atlas layout: " + str(path))
            dye.update(width=new_plan["width"], height=new_plan["height"])
            for chart in dye.get("charts", []):
                remap.rect_row(chart, triangles=True)
            for field in ("factory_surfaces", "source_shell_material", "source_common_emission", "source_decal_material"):
                block = dye.get(field)
                rows = block if isinstance(block, list) else block.get("charts", []) if block else []
                for row in rows:
                    if "rect" in row:
                        remap.rect_row(row)
            for row in dye.get("source_opaque_density", {}).get("layers", []):
                remap.rect_row(row)
                if "runtime_crop" in row:
                    row["runtime_crop"] = list(row["rect"][2:])
            for field in ("inputs", "factory"):
                for key, ref in dye.get(field, {}).items():
                    dye[field][key] = texture(ref, atlas=True)
            payload = {k: v for k, v in dye.items() if k != "source_hash"}
            dye["source_hash"] = hashlib.sha256(json.dumps(payload, sort_keys=True).encode()).hexdigest()
            put(path, dye)

        path = uv / (family + ".view.json")
        view = read(path)
        if view is not None:
            if view.get("schema") not in ("destiny_native_gear_view_v1", "destiny_native_gear_view_v2"):
                raise ValueError("Unknown native view schema: " + str(path))
            for field in ("mask", "raw_color"):
                if field in view:
                    view[field] = texture(view[field], atlas=True)
            put(path, view)

        path = uv / (family + ".surface.json")
        surface = read(path)
        if surface is not None:
            def states(document):
                for channel in ("color", "emission"):
                    if channel not in document:
                        continue
                    value = document[channel]
                    if isinstance(value, list):
                        document[channel] = [texture(ref, ref in atlas_refs) for ref in value]
                    else:
                        document[channel] = texture(value, value in atlas_refs)
                for state in ("idle", "firing", "cooling", "powered", "sight"):
                    if isinstance(document.get(state), dict):
                        states(document[state])
            states(surface)
            put(path, surface)
    return {"files": files, "atlas_textures": sorted(atlas_textures),
            "independent_textures": sorted(independent_textures),
            "texture_replacements": {**migrated, **replacements}}
