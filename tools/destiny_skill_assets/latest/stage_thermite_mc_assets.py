"""Stage Thermite source additions without replacing the accepted Solar bundle."""
import argparse
import copy
import hashlib
import json
import sqlite3
import struct
from pathlib import Path

import prepare_solar_grenade_field_owner as base


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--source", type=Path, required=True)
    args = parser.parse_args()
    source = args.source
    original_path = base.ROOT / "src/main/resources/assets/destiny2mod/native_skills/solar_full/source_run12/catalog.json"
    original_bytes = original_path.read_bytes()
    original_hash = hashlib.sha256(original_bytes).hexdigest()
    if original_hash != "f79a0005feb60518ad3a3ac56e67589f42b42b47161acf7b14fc6b38baf62318":
        raise ValueError("Accepted Solar baseline differs; never replace it while staging Thermite")
    original = json.loads(original_bytes)
    materials = base.read(source / "converted_materials_run3/stages.json")
    auxiliary_materials=base.read(source / "converted_auxiliary_run1/stages.json")
    if auxiliary_materials['errors']:raise ValueError('Incomplete selected auxiliary material conversion')
    materials['rows']+=auxiliary_materials['rows'];materials['stage_count']+=auxiliary_materials['stage_count'];materials['converted']+=auxiliary_materials['converted']
    if materials["errors"] or materials["converted"] != materials["stage_count"]:
        raise ValueError("Incomplete Thermite source conversion cannot be staged")
    direct = base.read(source / "stage2/direct_particle_inputs.json")
    timeline = base.read(source / "stage2/native_timeline_v2.json")
    if timeline["format"] != 2 or timeline.get("invalid"):
        raise ValueError("The superseded cursor export cannot enter a runtime bundle")
    prefix = "native_skills/thermite_full/source_run5/"
    destination = base.ROOT / "src/main/resources/assets/destiny2mod" / prefix
    if destination.exists():
        raise FileExistsError("Fresh Thermite source bundle required")
    java = base.ROOT / "src/main/java/com/atlanticpho/destiny2mod/client/render/NativeThermiteSourceAssetPins.java"
    if java.exists() and 'e620a1968ab5f1392c43c98886a5afbd93ea8ea74f864afa1c23ef4570b24df0' not in java.read_text():
        raise FileExistsError("Unexpected Thermite pin; preserve current work before staging files")
    files = {}
    def store(name, data):
        name = name.lower()
        if ".." in Path(name).parts:
            raise ValueError("Invalid staged source path")
        if isinstance(data, str):
            data = data.encode("utf8")
        files[name] = data
        return dict(resource="destiny2mod:" + prefix + name, bytes=len(data), sha256=hashlib.sha256(data).hexdigest())
    def pinned(reference):
        raw = base.raw(reference["path"])
        if len(raw) != reference["bytes"] or hashlib.sha256(raw).hexdigest() != reference["sha256"]:
            raise ValueError("Thermite extracted source changed: " + reference["path"])
        return raw
    stages = []
    for row in materials["rows"]:
        stages.append(dict(material=row["material"], stage=row["stage"], material_stage=row["material_stage"],
            TFX=row["TFX"], ABI=row["ABI"], original_metadata=row["original_metadata"],
            source_DXBC=row["source_DXBC"], body_sha256=row["translated_body"]["sha256"],
            wrapper=store("shader/"+row["material"]+"_"+row["stage"]+".glsl", pinned(row["wrapper"])),
            exact_material_bits_present=True))
    cpus, reused_cpu = {}, []
    for tag in direct["programs"]:
        path = source / "complete_inputs_run2/raw" / (tag+".bin")
        raw = path.read_bytes()
        if tag in original["CPU"]:
            if hashlib.sha256(raw).hexdigest() != original["CPU"][tag]["source"]["sha256"]:
                raise ValueError("Shared CPU tag has differing original bytes: " + tag)
            reused_cpu.append(tag)
            continue
        ast = source / "stage2/cpu" / tag / "decoded.json"
        if base.read(ast)['source_sha256']!=hashlib.sha256(raw).hexdigest():
            raise ValueError('Decoded CPU belongs to different original bytes: '+tag)
        cpus[tag] = dict(source=store("cpu/"+tag+".bin", raw), AST=store("cpu/"+tag+".json", ast.read_bytes()))
    previous_particles = {row["tag"]: row for row in original["particles"]}
    particles, reused_particles = [], []
    for row in direct["particles"]:
        tag = row["particle"]
        if tag in previous_particles:
            if previous_particles[tag]["source"]["sha256"] != row["source"]["sha256"]:
                raise ValueError("Shared particle declaration differs: " + tag)
            reused_particles.append(tag)
            continue
        particles.append(dict(tag=tag, source=store("particle/"+tag+".bin", pinned(row["source"])),
            slots={str(slot["offset"]): slot["tag"] for slot in row["direct_slots"]}))
    textures = {}
    for row in base.read(source / "texture_upload_run2/report.json")["rows"]:
        item = copy.deepcopy(row)
        item["upload_payload"] = store("texture/"+row["tag"]+".bin", pinned(row["upload_payload"]))
        textures[row["tag"]] = item
    #Check the actual shader dependencies against the joint library, not just
    #whether the files copied into this addition have matching checksums.
    material_tags = {r["material"] for r in original["stages"]} | {r["material"] for r in stages}
    texture_tags = set(original["textures"]) | set(textures)
    for row in direct["particles"]:
        for slot in row["direct_slots"][1:]:
            if slot["tag"] != "FFFFFFFF" and slot["tag"] not in material_tags:
                raise ValueError("Actual particle material dependency absent: " + slot["tag"])
    for row in stages:
        for texture in row["material_stage"]["textures"]:
            if texture["tag"] not in texture_tags:
                raise ValueError("Actual shader texture dependency absent: " + texture["tag"])
    models, model_buffers = {}, {}
    model_export=base.read(source / "model_buffers/complete_model_buffers.json")
    for row in model_export["models"]:
        item=copy.deepcopy(row)
        raw=Path(item["original_model"]).read_bytes()
        if hashlib.sha256(raw).hexdigest()!=item["model_sha256"]:raise ValueError("Original model changed")
        item.update(source_model_scale=list(struct.unpack_from('<4f',raw,80)),
            source_model_translation=list(struct.unpack_from('<4f',raw,96)),source_UV_transform=list(struct.unpack_from('<4f',raw,112)))
        models[row['model']]=store('model/'+row['model']+'.json',json.dumps(item,separators=(',',':'))+'\n')
    for row in model_export['buffers']:
        header=Path(row['header']).read_bytes();payload=Path(row['payload']).read_bytes()
        if len(header)!=row['header_bytes'] or len(payload)!=row['payload_bytes'] or hashlib.sha256(header).hexdigest()!=row['header_sha256'] or hashlib.sha256(payload).hexdigest()!=row['payload_sha256']:
            raise ValueError('Original model dependency bytes changed: '+row['tag'])
        model_buffers[row['tag']]=dict(stride=row['stride'] or 0,
            header=store('model_buffer/'+row['tag']+'_header.bin',header),
            payload=store('model_buffer/'+row['tag']+'_payload.bin',payload))
    particle_models={}
    container_models={'80D8A118':'80D8A117','80D8A367':'80D8A366','80D8A0B7':'80D8A0B6'}
    for row in base.read(source/'particle_models/particle_models/models.json'):
        container_models[row['container']]=row['model']
    with sqlite3.connect((base.SK/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True) as db:
        for row in direct['particles']:
            raw=(source/'complete_inputs_run2/raw'/(row['program']+'.bin')).read_bytes()
            if raw[0x154]!=1:continue
            h64=f'{struct.unpack_from("<Q",pinned(row["source"]),40)[0]:016X}'
            matches=sorted(set(db.execute('select hash32,class from hash64 where hash64=?',(h64,))))
            if len(matches)!=1 or matches[0][1]!=0x80806929:raise ValueError('Actual particle model edge differs')
            container=f'{matches[0][0]:08X}';model=container_models[container]
            if model not in original['models'] and model not in models:raise ValueError('Selected model not staged')
            particle_models[row['particle']]=model
    parameters = {
        "thermite_auxiliary":store("parameter/auxiliary.json",(source/'auxiliary_parameters_run2/definitions.json').read_bytes()),
        "thermite_geometry":store("parameter/geometry.json",json.dumps(dict(particle_models=particle_models),indent=2)+'\n'),
        "thermite_timeline": store("parameter/timeline.json", (source / "stage2/native_timeline_v2.json").read_bytes()),
        "thermite_emitters": store("parameter/emitters.json", (source / "stage2/native_emitters.json").read_bytes()),
    }
    for path in sorted((source/'auxiliary_parameters_run2').glob('80*.json')):
        parameters[path.stem]=store('parameter/'+path.name,path.read_bytes())
    catalog = dict(item=3969294337, format=1, stages=stages, CPU=cpus, particles=particles,
        parameters=parameters, textures=textures, models=models, model_buffers=model_buffers, skeletons={}, scene={},
        base_catalog="destiny2mod:native_skills/solar_full/source_run12/catalog.json", base_catalog_sha256=original_hash,
        reused_CPU=reused_cpu, reused_particles=reused_particles,
        scope="Direct cast/projectile/impact and the source-selected C2EFA8 forward wave particle declarations. MC supplies terrain/combat and presentation adapters.",
        source_only=True, runtime_admitted=False, whole_skill_test_allowed=False)
    encoded = json.dumps(catalog, indent=2, ensure_ascii=False, allow_nan=False)+"\n"
    digest = hashlib.sha256(encoded.encode()).hexdigest()
    store("catalog.json", encoded)
    for name, raw in files.items():
        path = destination / name
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(raw)
    java.write_text('package com.atlanticpho.destiny2mod.client.render;\n\n'
        '/** Isolated Thermite source additions. No runtime or visual admission. */\n'
        'final class NativeThermiteSourceAssetPins {\n'
        '    static final String CATALOG="destiny2mod:'+prefix+'catalog.json";\n'
        '    static final String SHA256="'+digest+'";\n'
        '    static final boolean RUNTIME_ADMITTED=false;\n'
        '    static boolean developmentEnabled(){return Boolean.getBoolean("destiny2mod.thermiteGrenadeDevelopmentDiagnostic");}\n'
        '    private NativeThermiteSourceAssetPins(){}\n}\n', encoding="utf8")
    print(dict(stages=len(stages), new_CPU=len(cpus), reused_CPU=len(reused_cpu), new_particles=len(particles),
        new_textures=len(textures), source_files=len(files), catalog_sha256=digest,
        runtime_admitted=False, visual_acceptance_passed=False))


if __name__ == "__main__":
    main()
