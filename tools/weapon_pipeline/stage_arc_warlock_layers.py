"""Package the selected Warlock particle dependency closure for resource preparation.

The supplied dependency manifest determines membership. Sequence activation and
live channel production are separate from this asset conversion.
"""
import argparse
import hashlib
import json
import copy
import struct
import sys
from pathlib import Path
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'destiny_skill_assets/latest'))
from trace_player import array, resource


def read(path):
    return json.loads(path.read_text(encoding="utf-8-sig"))


def pinned(entry):
    data = Path(entry["path"]).read_bytes()
    if len(data) != entry["bytes"] or hashlib.sha256(data).hexdigest() != entry["sha256"]:
        raise ValueError("Changed source " + entry["path"])
    return data


def routes(data, tag):
    runtime = resource(data, 16)[1]
    definition = resource(data, 24)[1]
    return dict(sequence=tag,
        groups=[dict(offset=p, fields=list(struct.unpack_from('<4BH', data, p)))
                for p in array(data, definition + 0x230, 6)],
        routes=[dict(offset=p, kind=data[p], start=data[p+1], count=data[p+2],
                     flags=struct.unpack_from('<H',data,p+4)[0],
                     name=f'{struct.unpack_from("<I",data,p+8)[0]:08X}', actor=data[p+12])
                for p in array(data, definition + 0x240, 16)],
        poses=[list(struct.unpack_from('<8I',data,p)) for p in array(data,runtime+0x290,32)],
        flags=[struct.unpack_from('<H',data,p)[0] for p in array(data,runtime+0x2a0,2)],
        external=[list(struct.unpack_from('<8I',data,p)) for p in array(data,runtime+0x280,32)])


def phase(source, tag, inventory, role, selected):
    sequence = copy.deepcopy(next(row for row in read(source/'native_timeline_v2.json')['sequences']
                                  if row['sequence'] == tag))
    # Keep original clocks and indices. Project only parallel branches outside
    # this requested particle closure; retain serial predecessors and their time.
    live_groups = set()
    for index in selected:
        parent = sequence['works'][index]['parent_packed'] >> 16
        while parent != 0xffff:
            live_groups.add(parent)
            parent = sequence['groups'][parent]['parent_packed'] >> 16
    for group in sequence['groups']:
        if group['kind'] == 1:
            group['children'] = [child for child in group['children']
                if (child >> 16 in selected if child & 255 else child >> 16 in live_groups)]
    raw = (source/'sequences/raw'/f'{tag}.bin').read_bytes()
    return dict(inventory=inventory, phase=role, guardian_body=True, sequence=sequence,
                routes=routes(raw,tag), timing_only=[w['index'] for w in sequence['works'] if w['index'] not in selected],
                flight_inputs={}, flight_expressions={}, root_sockets={}, tracked_target_distance=False,
                flight_clock=None, guidance_expression=None, creation_works=[])


def stage(source, destination):
    prefix = "native_skills/arc/warlock_sustain_layers/"
    files = []

    def store(name, value):
        data = value if isinstance(value, bytes) else (
            json.dumps(value, ensure_ascii=False, separators=(",", ":"), allow_nan=False) + "\n"
        ).encode("utf8")
        path = destination / prefix / name
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(data)
        result = dict(resource="destiny2mod:" + prefix + name, bytes=len(data),
                      sha256=hashlib.sha256(data).hexdigest())
        files.append(result)
        return result

    dependencies = read(source / "dependencies.json")
    converted = read(source / "glsl/stages.json")
    uploads = read(source / "texture-upload/report.json")
    catalog = dict(format=1, family="arc_warlock_sustain_layers", stages=[], CPU={},
                   particles=[], textures={}, parameters={}, models={}, model_buffers={})
    materials = set()
    for particle in dependencies:
        tag = particle["tag"]
        raw = (source / "particles/raw" / (tag + ".bin")).read_bytes()
        if hashlib.sha256(raw).hexdigest() != particle["sha256"]:
            raise ValueError("Changed particle " + tag)
        catalog["particles"].append(dict(tag=tag, slots=particle["slots"],
            source=store("particle/" + tag.lower() + ".bin", raw)))
        program = particle["slots"]["0"]
        raw = (source / "programs/raw" / (program + ".bin")).read_bytes()
        ast = read(source / "programs" / (program + ".json"))
        if ast["source_sha256"] != hashlib.sha256(raw).hexdigest():
            raise ValueError("Changed particle program " + program)
        catalog["CPU"][program] = dict(source=store("cpu/" + program.lower() + ".bin", raw),
            AST=store("cpu/" + program.lower() + ".json", ast))
        materials.update(value for offset, value in particle["slots"].items()
                         if offset != "0" and value != "FFFFFFFF")
    if converted["errors"] or any(not row["converted"] for row in converted["rows"]):
        raise ValueError("Incomplete material conversion")
    if {row["material"] for row in converted["rows"]} != materials:
        raise ValueError("Material conversion differs from particle dependencies")
    textures = set()
    for row in converted["rows"]:
        textures.update(texture["tag"] for texture in row["material_stage"]["textures"])
        catalog["stages"].append(dict(material=row["material"], stage=row["stage"],
            material_stage=row["material_stage"], TFX=row["TFX"], ABI=row["ABI"],
            original_metadata=row["original_metadata"], source_DXBC=row["source_DXBC"],
            body_sha256=row["translated_body"]["sha256"], exact_material_bits_present=True,
            wrapper=store("shader/" + row["material"].lower() + "_" + row["stage"].lower() + ".glsl",
                          pinned(row["wrapper"]))))
    if textures != {row["tag"] for row in uploads["rows"]}:
        raise ValueError("Texture conversion differs from material dependencies")
    for row in uploads["rows"]:
        texture = dict(row)
        texture["upload_payload"] = store("texture/" + row["tag"].lower() + ".bin", pinned(row["upload_payload"]))
        texture["source_header_payload"] = store("texture/" + row["tag"].lower() + "_header.bin", pinned(row["source_header"]))
        catalog["textures"][row["tag"]] = texture
    selected = {'80D82D47': {6,7,8,9}, '80C3AFF7': {0,1,2,27}}
    emitter_rows = [row for row in read(source/'native_emitters.json')['works']
                    if row['sequence'] in selected and row['work_index'] in selected[row['sequence']]]
    if len(emitter_rows) != 8:
        raise ValueError('Selected seven particles must have eight original Work bindings')
    catalog['parameters']['arc_warlock_layer_emitters'] = store('emitters.json',dict(format=1,works=emitter_rows))
    phase_rows = [phase(source,'80D82D47',1081893460,'storm_palms',selected['80D82D47']),
                  phase(source,'80C3AFF7',1081893461,'chaos_main',selected['80C3AFF7'])]
    beam_graph=read(source/'80C3AFF9-channels.json')['channels']
    player_graph=read(source/'80C30362-channels.json')['channels']
    width_property=(source/'input-source/raw/80C2FF3D.bin').read_bytes()
    # Original external-property default and unbound parent import initial value.
    # MC has no activity/equipment producer for either optional width modifier.
    beam_inputs=dict(width=read(source/'beam-width-expression.json'),
        width_modifier={key:player_graph['48E16077'][key] for key in ('bytecode','constants')},
        external_width_initial=struct.unpack_from('<f',width_property,0x2e0+0x18)[0],
        parent_width_initial=struct.unpack('<f',bytes.fromhex(player_graph['E62A6D07']['descriptor_hex'])[:4])[0],
        modifier_initial=struct.unpack('<f',bytes.fromhex(beam_graph['F09BFB08']['descriptor_hex'])[:4])[0],
        modifier_lifetime=0.20000000298023224,
        interpolation=beam_graph['78401F5E']['interpolation']['spec'],
        interpolation_initial=beam_graph['78401F5E']['interpolation']['initial'],
        source=dict(width='80C3AF8B:4640',external='80C2FF3D:2F8',parent='80C30362:E62A6D07',
                    modifier='80C350D1:8A8',interpolation='80C3AFF9:37C8'),
        mc_adapter='Successful damage events of the same paid cast drive the short modifier; no activity or equipment modifier is invented.')
    store('phase_sequences.json',dict(rows=phase_rows,beam_inputs=beam_inputs))
    catalog_pin = store("catalog.json", catalog)
    return dict(catalog=catalog_pin, files=files, particles=len(dependencies),
                programs=len(catalog["CPU"]), stages=len(catalog["stages"]), textures=len(textures),
                runtime_dispatch_integrated=False, photon_verified=False)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--source", type=Path, required=True)
    parser.add_argument("--destination", type=Path, required=True)
    args = parser.parse_args()
    result = stage(args.source.resolve(), args.destination.resolve())
    (args.source / "staged-resources.json").write_text(json.dumps(result, indent=2) + "\n", encoding="utf8")
    print({key: value for key, value in result.items() if key != "files"})
