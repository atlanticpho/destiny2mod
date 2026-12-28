"""Convert Charm bridge exports to the mod's rigid Bedrock poly_mesh format.

No animation is synthesized. Source bind rotations stay in rig.json for animation
retargeting; the geometry uses object-space pivots, as required by BedrockPolyMesh.
"""
from __future__ import annotations

import argparse
import hashlib
import json
import math
from pathlib import Path
import re
import subprocess
import sys
import tempfile

from PIL import Image


def read(path):
    return json.loads(Path(path).read_text(encoding="utf-8-sig"))


def write(path, value):
    path = Path(path)
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, ensure_ascii=False, separators=(",", ":"),
                               allow_nan=False) + "\n", encoding="utf-8")


def digest(path):
    return hashlib.sha256(Path(path).read_bytes()).hexdigest()


def vector(v, scale=1.0):
    # Destiny +X forward/+Z up -> Bedrock -Z forward/+Y up.
    # This reflection plus BedrockPolyMesh's Y reflection preserves winding.
    return [v[1] * scale, v[2] * scale, -v[0] * scale]


def atlas(source, output, entities, weapon):
    """Shelf-pack source plates, preserving pixel resolution and a 4px gutter."""
    from source_plates import plate
    plates = {e: plate(source,e,'albedo',entities[e]) for e in entities}
    width = 2 ** math.ceil(math.log2(max(i.width + 8 for i in plates.values())))
    placements = {}; x = y = row_height = 0
    for entity in sorted(entities, key=lambda e: (-plates[e].height, e)):
        im = plates[entity]
        if x + im.width + 8 > width:
            x = 0; y += row_height; row_height = 0
        placements[entity] = (x + 4, y + 4, im.width, im.height)
        x += im.width + 8
        row_height = max(row_height, im.height + 8)
    height = 2 ** math.ceil(math.log2(y + row_height))
    result = {}
    for channel in ("albedo", "normal", "gstack"):
        image = Image.new("RGBA", (width, height), (0, 0, 0, 0))
        for entity in entities:
            sx, sy, w, h = placements[entity]
            tile = plate(source,entity,channel,entities[entity]).convert("RGBA")
            if tile.size != (w, h):
                raise ValueError(f"Texture plate size mismatch: {entity}/{channel}")
            image.paste(tile, (sx, sy))
            # Extend edges into the gutter; prevents neighbor/transparent bleed.
            image.paste(tile.crop((0, 0, w, 1)).resize((w, 4)), (sx, sy-4))
            image.paste(tile.crop((0, h-1, w, h)).resize((w, 4)), (sx, sy+h))
            image.paste(image.crop((sx, sy-4, sx+1, sy+h+4)).resize((4, h+8)), (sx-4, sy-4))
            image.paste(image.crop((sx+w-1, sy-4, sx+w, sy+h+4)).resize((4, h+8)), (sx+w, sy-4))
        filename = output / "textures" / f"{weapon}_{channel}.png"
        filename.parent.mkdir(parents=True, exist_ok=True)
        image.save(filename)
        result[channel] = {"file": str(filename), "sha256": digest(filename)}
    for im in plates.values():
        im.close()
    return placements, width, height, result


def rigid_bones(part, bone_ids):
    if len(part["positions"]) != len(part["weights"]):
        raise ValueError("Missing skin weights; refusing to attach geometry to root")
    result = []
    for weight in part["weights"]:
        pairs = [(int(i), float(w)) for i, w in zip(weight["indices"], weight["values"]) if w > 0]
        ids = {i for i, _ in pairs}
        if len(ids) != 1 or not ids <= bone_ids:
            raise ValueError(f"Weighted skinning unsupported by rigid mesh runtime: {pairs}")
        if not math.isclose(sum(w for _, w in pairs), 255.0, abs_tol=.01) and not math.isclose(sum(w for _, w in pairs), 1., abs_tol=1e-5):
            raise ValueError(f"Invalid rigid weight normalization: {pairs}")
        result.append(next(iter(ids)))
    return result


def normalized_weights(part, bone_ids):
    """Preserve every authored influence; source values are 0..255 or 0..1."""
    if len(part['positions']) != len(part['weights']):
        raise ValueError('Missing skin weights')
    result=[]
    for row in part['weights']:
        pairs={}
        for index,value in zip(row['indices'],row['values']):
            if not math.isfinite(value) or value<0:raise ValueError('Invalid skin weight')
            if value:
                index=int(index)
                if index not in bone_ids:raise ValueError('Skin weight references absent bone')
                pairs[index]=pairs.get(index,0.)+float(value)
        total=sum(pairs.values())
        if not (math.isclose(total,255.,abs_tol=.02) or math.isclose(total,1.,abs_tol=1e-5)):
            raise ValueError('Invalid skin weight normalization')
        result.append([(index,value/total) for index,value in sorted(pairs.items())])
    return result


def mesh_owners(part, bone_ids):
    weights=normalized_weights(part,bone_ids)
    if any(len(row)!=1 for row in weights):return None
    owners=[row[0][0] for row in weights]
    lookup={int(v):i for i,v in enumerate(part['vertex_indices'])}
    if any(len({owners[lookup[int(v)]] for v in tri})!=1 for tri in part['triangles']):return None
    return owners


def split_tiled_uv(part, owners):
    """Clip wrapping triangles at tile borders before putting them in an atlas.

    Positions/normals are interpolated on the source triangle. Merely applying
    modulo to UV vertices would stretch faces crossing an integer boundary.
    """
    if all(0 <= u <= 1 and 0 <= v <= 1 for u, v in part['uv']):
        return part
    lookup = {int(v): i for i, v in enumerate(part['vertex_indices'])}
    extras = [(k,len(part[k][0])) for k in ('uv1','colours','colour_slots') if part.get(k)]
    skin_ids=sorted({int(index) for row in part['weights'] for index,value in zip(row['indices'],row['values']) if value}) if owners is None else []
    skin_weights=normalized_weights(part,set(skin_ids)) if skin_ids else None
    result = {**part, **{k: [] for k in ('positions','normals','uv','vertex_indices','weights','triangles',*[k for k,_ in extras])}}
    def clip(poly, axis, bound, above):
        out = []
        for i, current in enumerate(poly):
            prior = poly[i-1]
            a = prior[axis] >= bound if above else prior[axis] <= bound
            b = current[axis] >= bound if above else current[axis] <= bound
            if a != b:
                t = (bound-prior[axis])/(current[axis]-prior[axis])
                vertex = [x+t*(y-x) for x,y in zip(prior,current)]
                vertex[axis] = bound
                out.append(vertex)
            if b:out.append(current)
        return out
    for triangle in part['triangles']:
        ids = [lookup[int(v)] for v in triangle]
        bindings = {owners[i] for i in ids} if owners is not None else set()
        if owners is not None and len(bindings) != 1:
            raise ValueError('Triangle crosses rigid bones; requires a skinned mesh renderer')
        binding = next(iter(bindings)) if bindings else None
        poly = [list(part['uv'][i])+list(part['positions'][i])+list(part['normals'][i])+
                [v for key,_ in extras for v in part[key][i]]+
                ([dict(skin_weights[i]).get(j,0.) for j in skin_ids] if skin_ids else []) for i in ids]
        if not all(math.isfinite(v) for vertex in poly for v in vertex):
            raise ValueError('Non-finite mesh attribute')
        ranges = []
        for axis in (0,1):
            lo = math.floor(min(v[axis] for v in poly))
            hi = max(lo, math.ceil(max(v[axis] for v in poly))-1)
            ranges.append(range(lo,hi+1))
        if len(ranges[0])*len(ranges[1]) > 64:
            raise ValueError('UV triangle spans more than 64 tiles; material-specific mapping required')
        for x in ranges[0]:
            for y in ranges[1]:
                cut = poly
                for axis,edge,above in ((0,x,True),(0,x+1,False),(1,y,True),(1,y+1,False)):
                    cut = clip(cut,axis,edge,above)
                    if not cut:break
                for j in range(1,len(cut)-1):
                    vertices = [cut[0],cut[j],cut[j+1]]
                    a,b,c = [v[2:5] for v in vertices]
                    ab=[b[k]-a[k] for k in range(3)];ac=[c[k]-a[k] for k in range(3)]
                    cross=[ab[1]*ac[2]-ab[2]*ac[1],ab[2]*ac[0]-ab[0]*ac[2],ab[0]*ac[1]-ab[1]*ac[0]]
                    if sum(v*v for v in cross) < 1e-24:continue
                    indices=[]
                    for v in vertices:
                        index=len(result['positions']);indices.append(index)
                        result['vertex_indices'].append(index)
                        result['positions'].append(v[2:5])
                        length=math.sqrt(sum(n*n for n in v[5:8]))
                        result['normals'].append([n/length for n in v[5:8]] if length else v[5:8])
                        result['uv'].append([min(1,max(0,v[0]-x)),min(1,max(0,v[1]-y))])
                        start=8
                        for key,size in extras:
                            result[key].append(v[start:start+size]);start+=size
                        if skin_ids:
                            weights=[max(0.,weight) for weight in v[start:]]
                            total=sum(weights)
                            if total<=0:raise ValueError('UV split produced empty skin weights')
                            result['weights'].append(dict(indices=skin_ids,values=[weight*255./total for weight in weights]))
                        else:result['weights'].append(dict(indices=[binding],values=[255]))
                    result['triangles'].append(indices)
    return result


def convert_geometry(source, output, weapon, model_scale=16.0):
    if not math.isfinite(model_scale) or model_scale<=0:raise ValueError('Model scale must be positive')
    catalog = read(source / "catalog.json")
    if len(catalog["items"]) != 1:
        raise ValueError("Select exactly one inventory item before conversion")
    item = catalog["items"][0]
    skeleton = read(source / "skeleton.json")
    ids = {b["index"] for b in skeleton}
    if len(ids) != len(skeleton):
        raise ValueError("Duplicate skeleton indices")
    for bone in skeleton:
        visited = set(); current = bone
        lookup = {b["index"]: b for b in skeleton}
        while current["parent"] != -1:
            if current["index"] in visited or current["parent"] not in ids:
                raise ValueError("Invalid skeleton hierarchy")
            visited.add(current["index"]); current = lookup[current["parent"]]
    # Pattern entries can include a non-rendering attachment with zero LOD parts.
    # Such entries legitimately have no texture plate; only rendered parts need UVs.
    entity_parts = {}
    model_manifest = read(source / 'models.json') if (source / 'models.json').exists() else []
    if isinstance(model_manifest, dict):model_manifest = [model_manifest]
    declared_empty = {m['entity'] for m in model_manifest if m.get('parts') == 0}
    for entity in item["entities"]:
        if entity in declared_empty:
            continue
        parts = read(source / "models" / f"{entity}.json")
        if isinstance(parts, dict):
            parts = [parts]
        from source_parts import renderable
        parts=renderable(source,entity,parts)
        if parts:
            entity_parts[entity] = parts
    if not entity_parts:
        raise ValueError("Selected item has no renderable model parts")
    placements, width, height, textures = atlas(source, output, entity_parts, weapon)
    write(output / "atlas_layout.json", {"width": width, "height": height, "entities": placements})
    bones = [{"name": "root", "pivot": [0, 0, 0]}]
    names = {b["index"]: "native_" + b["name"].lower() for b in skeleton}
    for b in skeleton:
        bones.append({"name": names[b["index"]], "parent": names.get(b["parent"], "root"),
                      "pivot": vector(b["position"], model_scale)})
    report = []; total_vertices = total_triangles = 0
    for entity, parts in entity_parts.items():
        ax, ay, aw, ah = placements[entity]
        for part in parts:
            part = split_tiled_uv(part, mesh_owners(part, ids))
            count = len(part["positions"])
            if not all(len(part[k]) == count for k in ("normals", "uv", "vertex_indices")):
                raise ValueError(f"Vertex attribute count mismatch {entity}/{part['index']}")
            owner = mesh_owners(part, ids)
            skin_weights=normalized_weights(part,ids) if owner is None else None
            indices = {int(v): i for i, v in enumerate(part["vertex_indices"])}
            if len(indices) != count:
                raise ValueError("Duplicate original vertex index")
            groups = {}
            for tri in part["triangles"]:
                local = [indices[int(v)] for v in tri]
                bindings = {owner[v] for v in local} if owner is not None else {'skin'}
                if len(bindings) != 1:
                    raise ValueError("Triangle crosses rigid bones; requires a skinned mesh renderer")
                groups.setdefault(next(iter(bindings)), []).append(local)
            for binding, triangles in groups.items():
                used = sorted({v for tri in triangles for v in tri})
                remap = {v: i for i, v in enumerate(used)}
                # Charm returns bottom-origin V. Pack in image coordinates, then
                # convert back to bottom-origin V for BedrockPolyMesh's vflip.
                uv = [[(ax + part["uv"][v][0]*aw)/width,
                       1-(ay + (1-part["uv"][v][1])*ah)/height] for v in used]
                if any(u < 0 or u > 1 or v < 0 or v > 1 for u, v in (part["uv"][i] for i in used)):
                    raise ValueError(f"Tiled UV needs triangle clipping before atlasing: {entity}/{part['index']}")
                name = f"mesh_{entity.lower()}_{part['index']}_{binding}"
                bones.append({"name": name, "parent": names[binding] if skin_weights is None else 'root', "pivot": [0, 0, 0],
                    "poly_mesh": {"normalized_uvs": True,
                                  "positions": [vector(part["positions"][v],model_scale) for v in used],
                                  "normals": [vector(part["normals"][v]) for v in used],
                                  "uvs": uv,
                                  "polys": [[[remap[v]]*3 for v in tri] for tri in triangles]}})
                if skin_weights is not None:
                    skin_bones=sorted({index for v in used for index,weight in skin_weights[v] if weight})
                    skin_remap={index:i for i,index in enumerate(skin_bones)}
                    inverse=[]
                    for index in skin_bones:
                        pivot=vector(lookup[index]['position'],model_scale)
                        inverse.append([1,0,0,0,0,1,0,0,0,0,1,0,*[-p for p in pivot],1])
                    bones[-1]['poly_mesh']['skinning']=dict(schema=1,
                        space='json_model_pixels',bind_axes='flat_object_bind_axes',
                        bones=[names[index] for index in skin_bones],inverse_bind=inverse,
                        weights=[[[skin_remap[index],weight] for index,weight in skin_weights[v]] for v in used])
                if 'source_part' in part:
                    from source_part_visibility import validate_part
                    identity = validate_part(part['source_part'])
                    bones[-1]['source_part'] = identity
                    bones[-1]['source_part_flags'] = identity['flags']
            total_vertices += count; total_triangles += len(part["triangles"])
            report.append({"entity": entity, "part": part["index"], "material": part["material"],
                           "vertices": count, "triangles": len(part["triangles"]), "bones": sorted(groups)})
    geo = {"format_version": "1.12.0", "minecraft:geometry": [{
        "description": {"identifier": f"geometry.{weapon}", "texture_width": width, "texture_height": height,
                        "visible_bounds_width": 3, "visible_bounds_height": 3, "visible_bounds_offset": [0, 0, 0]},
        "bones": bones}]}
    target = output / "geo_models" / "gun" / f"{weapon}_geo.json"
    write(target, geo)
    write(output / "rig.json", {"source": skeleton, "bone_names": names,
          "position_basis": [[0,1,0],[0,0,1],[-1,0,0]], "units_per_metre": model_scale,
          "note": "Geometry is in object bind space. Animation requires source control-to-skeleton evaluation; raw control rotations are not bone rotations."})
    result = {"inventory_hash": item["inventory_hash"], "pattern": item["pattern"],
              "geometry": str(target), "sha256": digest(target), "vertices": total_vertices,
              "triangles": total_triangles, "parts": report, "textures": textures,
              "empty_entities": [e for e in item["entities"] if e not in entity_parts],
              "material_status": "source_plates_only_dye_shader_not_baked", "animations": "not_converted"}
    write(output / "geometry_report.json", result)
    return result


def convert_audio(source, output, vgmstream, dependency_path=None):
    if dependency_path:
        sys.path.insert(0, str(dependency_path))
    import soundfile as sf
    rows = read(source / "sounds.json")
    hashes = sorted({h for row in rows for h in row["wems"]})
    audio_dir = output / "sounds" / "native"
    audio_dir.mkdir(parents=True, exist_ok=True)
    files = {}
    with tempfile.TemporaryDirectory(prefix="weapon-audio-") as scratch:
        for tag in hashes:
            source_file = source / "audio" / f"{tag}.wem"
            wav = Path(scratch) / f"{tag}.wav"
            proc = subprocess.run([str(vgmstream), "-i", "-D", "2", "-o", str(wav), str(source_file)], capture_output=True, text=True)
            if proc.returncode or not wav.exists():
                raise RuntimeError(f"WEM decode failed {tag}: {proc.stdout}\n{proc.stderr}")
            samples, rate = sf.read(wav, always_2d=True)
            dest = audio_dir / f"{tag.lower()}.ogg"
            from audio_encoding import write_vorbis
            write_vorbis(dest, samples, rate)
            check = sf.info(dest)
            if check.frames != len(samples) or check.samplerate != rate:
                raise ValueError(f"Audio duration/sample rate changed: {tag}")
            files[tag] = {"source_sha256": digest(source_file), "file": str(dest),
                          "sha256": digest(dest), "frames": check.frames, "sample_rate": rate,
                          "channels": check.channels, "duration": check.duration,
                          "channel_adapter": "vgmstream native-layout downmix to at most stereo for MC OpenAL; source frames/rate retained"}
    events = {}; groups = []
    for row in rows:
        named = bool(row.get("name"))
        event = "native." + row["sound"].lower()
        # Preserve source selection groups; do not label unidentified banks fire.
        events[event] = {"sounds": [{"name": "destiny2_gunpack:native/" + h.lower(), "stream": False} for h in row["wems"]]}
        groups.append({**row, "minecraft_event": "destiny2_gunpack:" + event,
                       "binding": "named_source_event" if named else "unresolved_sequence_event"})
    write(output / "sounds.json", events)
    write(output / "audio_report.json", {"files": files, "groups": groups})
    return {"files": len(files), "groups": len(groups)}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("source", type=Path); parser.add_argument("output", type=Path)
    parser.add_argument("--weapon", required=True)
    parser.add_argument("--model-scale",type=float,default=16.0)
    parser.add_argument("--audio", action="store_true")
    parser.add_argument("--audio-only", action="store_true")
    parser.add_argument("--vgmstream", type=Path)
    parser.add_argument("--dependency-path", type=Path)
    args = parser.parse_args()
    if not re.fullmatch(r"[a-z0-9_]+", args.weapon):
        parser.error("weapon must be a Minecraft-safe identifier")
    if args.source.resolve() == args.output.resolve():
        parser.error("output must be separate from source")
    if (args.audio or args.audio_only) and not args.vgmstream:
        parser.error("--vgmstream is required for audio")
    if not args.audio_only:
        result = convert_geometry(args.source, args.output, args.weapon,args.model_scale)
        print(json.dumps({k:v for k,v in result.items() if k not in ("parts","textures")}))
    if args.audio or args.audio_only:
        print(json.dumps(convert_audio(args.source, args.output, args.vgmstream, args.dependency_path)))


if __name__ == "__main__":
    main()
