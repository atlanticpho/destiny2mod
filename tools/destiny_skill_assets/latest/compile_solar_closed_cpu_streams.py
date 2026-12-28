"""Export closed, CPU-only Solar particle streams with explicit MC birth inputs.

No shader compilation, Compute execution, emission rate or production admission.
Unknown bank lanes/channels/host scalars fail; partial stores cannot hide them.
The established CPU stage order is reused from source_muzzle_flash.sample.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path

import argparse
from collections import Counter, defaultdict
from datetime import datetime, timezone
import hashlib
import json
import math
import os
from pathlib import Path
import re
import struct
import sys

ROOT = _project_path(Path(__file__)).resolve().parents[3]
EV = _project_path(ROOT / "art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012")
sys.path.insert(0, str(_project_path(ROOT / "tools/weapon_pipeline")))
import numpy as np
from solar_cpu_opcode_decoder import Machine, FIELDS, decode

SEEDS = (123, 456, 789, 1357, 2468, 31415, 27182, 65535)
BIRTH_STAGES = (7, 0, 1, 6, 2, 3)
SOURCE_VERSION = "245048.26.10.05.2202.v500_live.main"
PROGRAM_ADAPTERS = {}
IGNORED_RENDER_DEAD_STORES = {}


def wp(path):
    value = str(_project_path(Path(path)).resolve())
    return "\\\\?\\" + value if os.name == "nt" and not value.startswith("\\\\?\\") else value


def raw(path):
    with open(wp(path), "rb") as stream:
        return stream.read()


def read(path):
    return json.loads(raw(path).decode("utf-8-sig"))


def ref(path):
    value = raw(path)
    return dict(path=str(_project_path(Path(path)).resolve()), bytes=len(value), sha256=hashlib.sha256(value).hexdigest())


def save(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    with open(wp(path), "w", encoding="utf-8", newline="\n") as stream:
        json.dump(value, stream, ensure_ascii=False, indent=2, allow_nan=False)
        stream.write("\n")


def walk(value):
    if isinstance(value, dict):
        yield value
        for child in value.values():
            yield from walk(child)
    elif isinstance(value, list):
        for child in value:
            yield from walk(child)


class Unbound(ValueError):
    def __init__(self, kind, **fields):
        self.detail = dict(kind=kind, **fields)
        super().__init__(json.dumps(self.detail, sort_keys=True))


class StrictMachine(Machine):
    """Existing arithmetic, but initialized lanes are tracked independently."""

    def __init__(self, program, seed, local_birth_direction=(0, 0, 0)):
        if len(local_birth_direction) != 3 or not all(math.isfinite(float(x)) for x in local_birth_direction):
            raise ValueError("MC local birth direction requires three finite components")
        frame = np.array([[0, 0, 0, 1], [0, 0, 0, 1]], np.float32)
        frame_slots = {0,program["birth_transform"],program["render_transform"]}
        super().__init__(program, {}, seed, host_scalars={0: 0},
                         transforms={index:frame.copy() for index in frame_slots})
        self.valid = {(6, register, lane) for register in range(len(program["defaults"])) for lane in range(4)}
        self.provenance = {key: "source_default_bank6" for key in self.valid}
        self.phase = "birth"
        self.adapter_inputs = []
        # Only these existing CPU birth inputs are admitted. Do not initialize
        # all of banks2/5 as the older narrow muzzle sampler did.
        direction = tuple(float(x) for x in local_birth_direction)
        direction_meaning = ("MC local birth direction zero; geometry-specific direction remains an adapter"
                             if direction == (0, 0, 0) else
                             "Explicit MC local birth direction in source frame; not a recovered native engine input ABI")
        self.supply(2, 2, (0, 1, 2), direction, direction_meaning)
        self.supply(2, 3, (0, 1, 2), (0, 0, 0), "MC local birth center zero")
        self.supply(5, 0, (0,), (0,), "MC birth emitter clock zero")
        # The established source CPU descriptor54 is host roll radians. Zero
        # is the explicit identity birth frame, never a decoded native value.
        bank, scalar = program["descriptors"][27]
        if bank != 255 and (bank, scalar // 4, scalar % 4) not in self.valid:
            self.supply(bank, scalar // 4, (scalar % 4,), (0,), "MC identity birth roll descriptor54 zero radians")
        bank, scalar = program["descriptors"][0]
        if bank != 255:
            self.supply(bank,scalar//4,(scalar%4,),(0,),"MC normalized age zero at particle birth")
        for adapter in PROGRAM_ADAPTERS.get(program["source_sha256"],[]):
            if adapter.get("kind")=="host_scalar":
                self.host_scalars[adapter["index"]]=0
            else:
                self.supply(adapter["bank"],adapter["register"],adapter["lanes"],adapter["values"],adapter["meaning"])

    def supply(self, bank, register, lanes, values, provenance):
        vector = self.banks.setdefault((bank, register), np.zeros(4))
        for lane, value in zip(lanes, values):
            vector[lane] = value
            self.valid.add((bank, register, lane))
            self.provenance[bank, register, lane] = provenance
        self.adapter_inputs.append(dict(bank=bank, register=register, lanes=list(lanes), values=list(values), meaning=provenance))

    def evaluate(self, node):
        op = node["op"]
        if op == "read":
            bank, register, field = node["address"]
            missing = [lane for lane in FIELDS[field] if (bank, register, lane) not in self.valid]
            if missing:
                raise Unbound("bank_lanes", bank=bank, register=register, lanes=missing, phase=self.phase)
        if op == "channel":
            raise Unbound("named_channel", key=node["key"], phase=self.phase)
        if op == "host_scalar" and node["index"] not in self.host_scalars:
            raise Unbound("host_scalar", index=node["index"], phase=self.phase)
        if op == "read_transform":
            index = int(super().evaluate(node["arg"])[0])
            if index not in self.transforms:
                raise Unbound("transform", index=index, phase=self.phase)
        return super().evaluate(node)

    def stage(self, index):
        self.phase = "stage" + str(index)
        for row in self.program["stages"][index]:
            if (index,row["offset"]) in IGNORED_RENDER_DEAD_STORES.get(self.program["source_sha256"],set()):
                continue
            vector = self.evaluate(row["expression"])
            if not np.all(np.isfinite(vector)):
                raise ValueError("Non-finite particle expression")
            if "target_transform" in row:
                if vector.shape != (2, 4):
                    raise ValueError("Invalid source transform output")
                self.transforms[row["target_transform"]] = vector.copy()
                continue
            if vector.shape != (4,):
                raise ValueError("Invalid source vector output")
            bank, register, field = row["target"]
            previous = self.banks.setdefault((bank, register), np.zeros(4))
            lanes = FIELDS[field]
            previous[list(lanes)] = vector[:len(lanes)]
            for lane in lanes:
                self.valid.add((bank, register, lane))
                self.provenance[bank, register, lane] = f"source_stage{index}@{row['offset']}"


def material_interface(ev, material, roots=()):
    candidates = [_project_path(Path(root)/material/"material.json") for root in roots]
    candidates += [ev/"solar_element_materials_repairs_run1/materials"/material/"material.json",
                   ev/"solar_element_materials_run1/materials"/material/"material.json",
                   ev/"solar_batch_materials_run1/materials"/material/"material.json"]
    path = next((path for path in candidates if path.exists()),candidates[0])
    if not path.exists():
        raise Unbound("material_manifest", material=material)
    data = read(path)
    vertex = data["stages"]["Vertex"]
    hlsl_ref = vertex["original_hlsl"]
    if ref(hlsl_ref["path"])["sha256"] != hlsl_ref["sha256"]:
        raise ValueError("Source VS SHA changed")
    source = raw(hlsl_ref["path"]).decode("utf-8-sig")
    body = source[source.index("{", source.index("void main(")) + 1:]
    pixel=data["stages"]["Pixel"]
    ps_source=raw(pixel["original_hlsl"]["path"]).decode("utf-8-sig")
    if ref(pixel["original_hlsl"]["path"])["sha256"]!=pixel["original_hlsl"]["sha256"]:
        raise ValueError("Source PS SHA changed")
    ps_body=ps_source[ps_source.index("{",ps_source.index("void main("))+1:]
    vs_outputs={x["name"]:x["semantic"] for x in vertex["abi"]["signature"] if x["output"]}
    ps_inputs={x["semantic"]:x["name"] for x in pixel["abi"]["signature"] if not x["output"]}
    passthrough=[]
    for match in re.finditer(r"(?m)^\s*(o\d+)\.([xyzw]+)\s*=\s*(v\d+)\.([xyzw]+)\s*;\s*$",body):
        output,dest,var,swizzle=match.groups()
        semantic=vs_outputs.get(output)
        ps_var=ps_inputs.get(semantic)
        ps_lanes=set()
        if ps_var:
            for operand in re.finditer(r"\b"+re.escape(ps_var)+r"\.([xyzw]+)",ps_body):
                ps_lanes.update("xyzw".index(c) for c in operand[1])
            if re.search(r"\b"+re.escape(ps_var)+r"\b(?!\s*\.)",ps_body):
                ps_lanes.update(range(4))
        dead_pairs=[(d,s) for d,s in zip(dest,swizzle) if "xyzw".index(d) not in ps_lanes]
        if len(dest)==len(swizzle) and semantic and semantic.startswith("TEXCOORD") and dead_pairs:
            passthrough.append(dict(variable=var,lanes=sorted({"xyzw".index(s) for d,s in dead_pairs}),
                vertex_assignment=match[0].strip(),semantic=semantic,pixel_variable=ps_var,
                pixel_consumed_lanes=sorted(ps_lanes),unused_output_lanes=sorted({"xyzw".index(d) for d,s in dead_pairs})))
    slots = []
    used = set()
    for row in vertex["abi"]["signature"]:
        if row["output"] or not row["semantic"].startswith("TEXCOORD"):
            continue
        slot = int(row["semantic"][8:])
        if row["type"] != "vec4":
            raise Unbound("non_vec4_CPU_attribute", material=material, attribute=row)
        name = row["name"]
        lanes = set()
        reference_counts=Counter()
        for match in re.finditer(r"\b" + re.escape(name) + r"\.([xyzw]+)", body):
            lanes.update("xyzw".index(c) for c in match[1])
            reference_counts.update({"xyzw".index(c) for c in match[1]})
        # Whole-vector operands are uncommon but must be treated as all lanes.
        if re.search(r"\b" + re.escape(name) + r"\b(?!\s*\.)", body):
            lanes.update(range(4))
            reference_counts.update(range(4))
        dead_counts=Counter(lane for proof in passthrough if proof["variable"]==name for lane in proof["lanes"])
        dead={lane for lane in lanes if reference_counts[lane]==dead_counts[lane]}
        consumed=lanes-dead
        used.update((1, slot, lane) for lane in consumed)
        slots.append(dict(bank=1, register=slot, semantic=row["semantic"], variable=name,
                          source_read_lanes=sorted(lanes),GPU_consumed_lanes=sorted(consumed),
                          unused_passthrough_lanes=sorted(dead)))
    if not slots:
        raise Unbound("no_CPU_TEXCOORD_attributes", material=material)
    return dict(material=material, material_manifest=ref(path), original_hlsl=hlsl_ref,
                original_dxbc=vertex["original_dxbc"], slots=slots,
                original_pixel_hlsl=pixel["original_hlsl"],original_pixel_dxbc=pixel["original_dxbc"],
                VS_to_PS_unused_passthrough_proof=passthrough,
                bank1_binding="existing admitted geometry0 CPU render-bank register order -> source TEXCOORD index; no Compute state reinterpretation",
                source_VS_read_lanes_verified=True, source_engine_input_layout_recovered=False,
                source_VS_geometry_body_preserved_in_material_port=True,
                generic_size_or_color_slot_assumed=False), used


def source_unbound_table(program):
    rows = []
    initial = StrictMachine(program, SEEDS[0])
    defined = set(initial.valid)
    transforms = set(initial.transforms)
    for stage in (*BIRTH_STAGES, 4):
        if stage == 4:
            bank, scalar = program["descriptors"][0]
            if bank != 255:
                defined.add((bank, scalar // 4, scalar % 4))
        writes = program["stages"][stage]
        for write in writes:
            if (stage,write["offset"]) in IGNORED_RENDER_DEAD_STORES.get(program["source_sha256"],set()):
                continue
            for node in walk(write["expression"]):
                if node.get("op") == "channel":
                    rows.append(dict(kind="named_channel", key=node["key"], stage=stage))
                elif node.get("op") == "host_scalar" and node["index"] not in initial.host_scalars:
                    rows.append(dict(kind="host_scalar", index=node["index"], stage=stage))
                elif node.get("op") == "read":
                    bank, register, field = node["address"]
                    missing = [lane for lane in FIELDS[field] if (bank, register, lane) not in defined]
                    if missing:
                        rows.append(dict(kind="bank_lanes", bank=bank, register=register, lanes=missing,
                                         stage=stage, source_instruction_offset=write["offset"]))
                elif node.get("op") == "read_transform":
                    arg = node["arg"]
                    index = int(arg["value"][0]) if arg.get("op") == "constant" else None
                    if index not in transforms:
                        rows.append(dict(kind="transform", index=index, dynamic_expression=None if index is not None else arg, stage=stage))
            if "target_transform" in write:
                transforms.add(write["target_transform"])
            else:
                bank, register, field = write["target"]
                defined.update((bank, register, lane) for lane in FIELDS[field])
    return list({json.dumps(row, sort_keys=True): row for row in rows}.values())


def render_dead_stores(program,interfaces,needed):
    # Only these implemented expression nodes have bank access represented by
    # explicit read/address nodes. A new VM operation must be reviewed before
    # this optional dead-state optimization can touch its program.
    explicit_bank_access_ops = {
        "constant", "read", "read_transform", "offset_transform", "channel", "host_scalar", "random",
        "spline8_chain", "cubic", "lerp", "mad", "merge13", "merge22", "dot", "add", "subtract",
        "multiply", "divide", "min", "max", "swizzle", "saturate", "negate", "fraction", "splat_x",
        "cos_rotations", "sincos_rotations", "wander", "jitter", "indexed_random", "lerp_const",
        "spline4", "spline8", "gradient4", "gradient8", "normalize_xyz", "length4", "merge31",
        "world_offset_transform", "rotate_vector_axis_angle", "rotate_transform_about_reference",
        "rotate_transform_in_reference_axes",
    }
    op_counts = Counter(node["op"] for node in walk(program["stages"]) if "op" in node)
    if set(op_counts) - explicit_bank_access_ops:
        return []
    dead={(1,row["register"],lane) for interface in interfaces for row in interface["slots"] for lane in row["unused_passthrough_lanes"]}-needed
    result=[]
    reads=[node["address"] for node in walk(program["stages"]) if node.get("op")=="read"]
    for stage,writes in enumerate(program["stages"]):
        for row in writes:
            expr=row["expression"];target=row.get("target",[])
            if expr.get("op")!="read" or len(target)!=3 or target[0]!=2:
                continue
            bank,register,field=expr["address"]
            if not all((bank,register,lane) in dead for lane in FIELDS[field]):
                continue
            tb,tr,tf=target
            if any(b==tb and r==tr and set(FIELDS[f])&set(FIELDS[tf]) for b,r,f in reads):
                continue
            # Descriptor table entries are external scalar aliases, even when
            # no AST read happens to mention that lane. Never erase their write.
            aliases=[dict(table_index=index,bank=b,register=scalar//4,lane=scalar%4)
                     for index,(b,scalar) in enumerate(program["descriptors"])
                     if b==tb and scalar//4==tr]
            if any(alias["lane"] in FIELDS[tf] for alias in aliases):
                continue
            result.append(dict(stage=stage,source_instruction_offset=row["offset"],source=expr["address"],target=target,
                reason="Pure copy from source VS passthrough with no PS consumer; copied target has no CPU VM reader",
                source_instruction=row,source_read_lanes=list(FIELDS[field]),target_write_lanes=list(FIELDS[tf]),
                preserved_target_lanes=[lane for lane in range(4) if lane not in FIELDS[tf]],
                descriptor_neighbor_aliases=aliases,target_descriptor_aliases=[],
                CPU_all_eight_stages_examined=True,CPU_expression_op_counts=dict(op_counts),
                CPU_bank_reads_explicit_for_all_expression_ops=True,
                invalid_source_and_target_lanes_remain_invalid=True,
                boundary="External source physics/state field remains unbound; this export covers the consumed render stream only"))
    return result


def sample(program, needed, local_birth_direction=(0, 0, 0)):
    variants = []
    for seed in SEEDS:
        machine = StrictMachine(program, seed, local_birth_direction)
        for stage in BIRTH_STAGES:
            machine.stage(stage)
        machine.phase = "lifetime_descriptor10"
        lifetime = float(machine.scalar(10))
        if not math.isfinite(lifetime) or lifetime <= 0 or lifetime > 1200:
            raise ValueError("Source lifetime is nonpositive/nonfinite/outside finite exporter bound")
        named_slots = ({register for bank, register, lane in needed} |
                       {register for bank, register, lane in machine.valid if bank == 1} |
                       {row["target"][1] for row in program["stages"][4] if "target" in row and row["target"][0] == 1})
        slots = list(range(max(named_slots) + 1))
        birth_adapters = list(machine.adapter_inputs)
        rows = []
        for age in np.linspace(0, .999, 64):
            seconds = float(age) * lifetime
            machine.host_scalars[0] = seconds
            for adapter in PROGRAM_ADAPTERS.get(program["source_sha256"],[]):
                if adapter.get("kind")=="host_scalar":
                    machine.host_scalars[adapter["index"]]=seconds
            bank, scalar = program["descriptors"][0]
            if bank == 255:
                raise Unbound("normalized_age_descriptor0")
            machine.supply(bank, scalar // 4, (scalar % 4,), (float(age),), "MC normalized particle age descriptor0")
            machine.stage(4)
            missing = sorted(needed - machine.valid)
            if missing:
                raise Unbound("VS_reads_unwritten_bank1", fields=[dict(bank=b, register=r, lane=l) for b, r, l in missing])
            vectors = []
            valid = []
            for slot in slots:
                vector = machine.banks.get((1, slot), np.zeros(4))
                mask = [int((1, slot, lane) in machine.valid) for lane in range(4)]
                # Inactive lanes are explicit GPU-unused padding, never inputs
                # to source VM or shader. Their validity mask remains false.
                vectors.append([float(vector[lane]) if mask[lane] else 0 for lane in range(4)])
                valid.append(mask)
            uniforms = [dict(register=register, vector=[float(x) for x in vector],
                             valid_lanes=[int((5, register, lane) in machine.valid) for lane in range(4)])
                        for (bank_id, register), vector in sorted(machine.banks.items()) if bank_id == 5]
            rows.append(dict(normalized_age=float(age), age_seconds=seconds,
                             bank1_registers=slots, render_vectors=vectors,
                             valid_lanes=valid, bank5_vectors=uniforms))
        variants.append(dict(mc_birth_seed=seed, lifetime_seconds=lifetime,
                             birth_adapters=birth_adapters, samples=rows,
                             bank1_lane_writers=[dict(register=slot,lanes=[machine.provenance.get((1,slot,lane),"unwritten_GPU_unused_padding") for lane in range(4)]) for slot in slots]))
    return variants


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--out", type=Path, required=True)
    parser.add_argument("--ev", type=Path, default=EV)
    parser.add_argument("--inputs", type=Path, default=EV / "solar_element_sources_run1/direct_particle_inputs.json")
    parser.add_argument("--program-raw", type=Path, default=_project_path(Path("E:/A2/solar_element_inputs_20261013_run1/raw")))
    parser.add_argument("--decoded", type=Path, default=EV / "solar_element_cpu_programs_run2")
    parser.add_argument("--exclude-program-inventory",type=Path,help="Existing inventory whose programs must not be resampled")
    parser.add_argument("--material-root",type=Path,action="append",default=[])
    parser.add_argument("--input-adapters",type=Path,help="Explicit per-program MC bank inputs with source-use proof; no unnamed zero fallback")
    parser.add_argument("--reuse-stream-receipt",type=Path,help="Reuse prior successful streams without resampling, reconsider only blocked candidates")
    parser.add_argument("--program",action="append",help="Only export this eight-digit source program hash; repeat to select more than one")
    parser.add_argument("--local-birth-direction",type=float,nargs=3,default=[0,0,0],metavar=("X","Y","Z"),
                        help="Explicit MC bank2:2.xyz birth input in source local frame; default zero preserves existing exports. No normalization or epsilon is applied")
    args = parser.parse_args()
    if not all(math.isfinite(x) for x in args.local_birth_direction):
        parser.error("--local-birth-direction must contain only finite components")
    selected_programs = {tag.upper() for tag in args.program or []}
    if any(not re.fullmatch(r"[0-9A-F]{8}",tag) for tag in selected_programs):
        parser.error("--program requires an eight-digit hexadecimal source hash")
    out = args.out.resolve()
    if out.exists():
        raise SystemExit("Fresh output directory required")
    out.mkdir(parents=True)
    source = read(args.inputs)
    version = source.get("source_version") or read(source["owned_inventory"]["path"])["source_version"]
    if version != SOURCE_VERSION:
        raise ValueError("Source version changed")
    excluded_inventory = read(args.exclude_program_inventory) if args.exclude_program_inventory else {}
    skip_programs = set(excluded_inventory.get("programs",[]))
    adapters = read(args.input_adapters) if args.input_adapters else {}
    previous=read(args.reuse_stream_receipt) if args.reuse_stream_receipt else {}
    reusable={row["program"]:row for row in previous.get("rows",[]) if row["status"]=="closed_CPU_stream"}
    groups = defaultdict(list)
    for row in source["particles"]:
        if not selected_programs or row["program"] in selected_programs:
            groups[row["program"]].append(row)
    if selected_programs - groups.keys():
        raise ValueError("Requested program not present in the source input inventory: " + ", ".join(sorted(selected_programs-groups.keys())))
    selected_particles = [particle for particles in groups.values() for particle in particles]
    results = []
    interface_cache = {}
    candidate_programs = candidate_particles = 0
    for tag, particles in sorted(groups.items()):
        if tag in skip_programs:
            results.append(dict(program=tag,particles=[p["particle"] for p in particles],status="reused_existing_inventory_not_resampled",blockers=[]))
            continue
        if tag in reusable:
            old=dict(reusable[tag]);old["reused_without_resampling"]=True
            if ref(old["stream"]["path"])["sha256"]!=old["stream"]["sha256"]:
                raise ValueError("Prior stream bytes changed: "+tag)
            old_direction=read(old["stream"]["path"])["input_adaptation"]["local_birth_direction"]
            if list(old_direction)==list(args.local_birth_direction):
                candidate_programs+=1;candidate_particles+=len(old["eligible_particles"])
                results.append(old)
                continue
        eligible = []
        for particle in particles:
            data = raw(particle["source"]["path"])
            if hashlib.sha256(data).hexdigest() != particle["source"]["sha256"]:
                raise ValueError("Particle raw SHA changed: " + particle["particle"])
            compute = [f"{struct.unpack_from('<I', data, offset)[0]:08X}" for offset in (8, 12, 20)]
            if compute == ["FFFFFFFF"] * 3:
                eligible.append(particle)
        decoded_path = args.decoded / tag / "decoded.json"
        if not decoded_path.exists():
            decoded_path = args.decoded/(tag+".json")
        row = dict(program=tag, particles=[p["particle"] for p in particles], status="excluded", blockers=[])
        if not eligible:
            row["blockers"] = [dict(kind="has_Compute")]
            results.append(row)
            continue
        program_path = args.program_raw / (tag + ".bin")
        try:
            program = decode(raw(program_path))
        except ValueError as error:
            row["blockers"]=[dict(kind="CPU_program_not_decoded",detail=str(error))]
            results.append(row)
            continue
        if decoded_path.exists():
            old_program=read(decoded_path)
            if {k:v for k,v in program.items() if k!="decoder_extension"}!={k:v for k,v in old_program.items() if k!="decoder_extension"}:
                raise ValueError("Decoded program differs from current raw: " + tag)
        else:
            decoded_path=out/"decoded_programs"/(tag+".json")
            save(decoded_path,program)
        tag_adapters=adapters.get(tag,[])
        for adapter in tag_adapters:
            if not adapter.get("meaning") or not adapter.get("source_use"):
                raise ValueError("Adapter must explain an external source bank use, not replace source defaults: "+tag)
            if adapter.get("kind")=="host_scalar":
                if adapter.get("provider")!="MC_particle_age_seconds" or adapter["index"]==0:
                    raise ValueError("Unsupported explicit clock adapter: "+tag)
                continue
            if adapter["bank"]==6:
                raise ValueError("Source defaults cannot be replaced: "+tag)
            if len(adapter["lanes"])!=len(adapter["values"]) or not all(math.isfinite(float(v)) for v in adapter["values"]):
                raise ValueError("Invalid explicit adapter: "+tag)
        PROGRAM_ADAPTERS[program["source_sha256"]]=tag_adapters
        row["geometry_mode"] = program["geometry_mode"]
        if program["geometry_mode"] != 0:
            row["blockers"] = [dict(kind="nonzero_geometry_mode", value=program["geometry_mode"])]
            results.append(row)
            continue
        candidate_programs += 1
        candidate_particles += len(eligible)
        row.update(status="blocked", eligible_particles=[p["particle"] for p in eligible],
                   source_program=ref(program_path), decoded_program=ref(decoded_path))
        blockers = []
        interfaces = []
        needed = set()
        for particle in eligible:
            try:
                material = particle["raster_material"]
                if material not in interface_cache:
                    interface_cache[material] = material_interface(args.ev, material,args.material_root)
                interface, used = interface_cache[material]
                interfaces.append(interface)
                needed.update(used)
            except Unbound as error:
                blockers.append(error.detail)
        dead_stores=render_dead_stores(program,interfaces,needed)
        IGNORED_RENDER_DEAD_STORES[program["source_sha256"]]={(proof["stage"],proof["source_instruction_offset"]) for proof in dead_stores}
        blockers.extend(source_unbound_table(program))
        row["nonrender_unbound_state_copies"]=dead_stores
        if not blockers:
            try:
                variants = sample(program, needed, args.local_birth_direction)
                profile_path = out / "streams" / (tag + "_runtime_stream.json")
                save(profile_path, dict(schema=1, source_version=SOURCE_VERSION, program=tag,
                     source_program=ref(program_path), decoded_program=ref(decoded_path),
                     particles=[dict(particle=p["particle"], raster_material=p["raster_material"], source=p["source"], direct_slots=p["direct_slots"]) for p in eligible],
                     source_geometry_mode=0, interfaces=interfaces,
                     source_stage_order=list(BIRTH_STAGES), sampled_stage=4,
                     nonrender_unbound_state_copies=dead_stores,
                     unexecuted_stage5_writes=len(program["stages"][5]),
                     normalized_age_descriptor=program["descriptors"][0], lifetime_descriptor10=program["descriptors"][5],
                     bank1_contract="source CPU register order; valid_lanes=0 is unread padding, not a recovered source value",
                     input_adaptation=dict(local_birth_center=[0,0,0],local_birth_direction=args.local_birth_direction,birth_roll_radians="MC zero only when descriptor54 has no source default",
                         inherited_velocity="none",force="none",identity_birth_render_frames=dict(slots=sorted({0,program["birth_transform"],program["render_transform"]}),position_scale=[0,0,0,1],quaternion=[0,0,0,1]),
                         additional_MC_inputs=tag_adapters,
                         host_scalar0="MC particle age seconds when stage4 reads it; birth stages execute at zero",unknown_host_and_channels="blocked"),
                     variants=variants, boundaries=dict(production_admitted=False,MC_verified=False,native_emission_count_verified=False,
                         native_emission_rate_verified=False,native_dispatch_verified=False,source_engine_input_layout_recovered=False,
                         generic_size_color_ABI_assumed=False,source_GPU_equivalence_newly_verified=False)))
                row.update(status="closed_CPU_stream", stream=ref(profile_path),
                           source_lifetime_range=[min(v["lifetime_seconds"] for v in variants),max(v["lifetime_seconds"] for v in variants)],
                           variants=len(variants),samples_per_variant=64,interface_materials=sorted({i["material"] for i in interfaces}))
            except Unbound as error:
                blockers.append(error.detail)
            except (ValueError, KeyError, IndexError) as error:
                blockers.append(dict(kind="execution_or_descriptor_error", detail=str(error)))
        row["blockers"] = blockers
        results.append(row)
    counts = Counter(row["status"] for row in results)
    snapshot_paths = {_project_path(Path(__file__)), args.inputs.resolve(),
        _project_path(ROOT/"tools/destiny_skill_assets/latest/solar_cpu_opcode_decoder.py"),
        _project_path(ROOT/"tools/weapon_pipeline/particle_curves.py"),_project_path(ROOT/"tools/weapon_pipeline/source_muzzle_flash.py"),
        _project_path(ROOT/"tools/weapon_pipeline/inspect_clips.py"),_project_path(ROOT/"tools/weapon_pipeline/source_motion.py")}
    if args.exclude_program_inventory:
        snapshot_paths.add(args.exclude_program_inventory)
    if args.input_adapters:
        snapshot_paths.add(args.input_adapters)
    if args.reuse_stream_receipt:
        snapshot_paths.add(args.reuse_stream_receipt)
        snapshot_paths.update(_project_path(Path(row["stream"]["path"])) for row in reusable.values())
    owned_path = source.get("owned_inventory",{}).get("path")
    if owned_path:
        snapshot_paths.add(_project_path(Path(owned_path)))
    for row in results:
        if row["status"] in ("blocked","closed_CPU_stream"):
            snapshot_paths.update((_project_path(Path(row["source_program"]["path"])),_project_path(Path(row["decoded_program"]["path"]))))
    for particle in selected_particles:
        snapshot_paths.add(_project_path(Path(particle["source"]["path"])))
    for interface, used in interface_cache.values():
        snapshot_paths.update(_project_path(Path(interface[key]["path"])) for key in ("original_hlsl","original_dxbc","original_pixel_hlsl","original_pixel_dxbc","material_manifest"))
    snapshots = []
    for index, path in enumerate(sorted(snapshot_paths,key=str)):
        data = raw(path)
        target = out/"source_snapshot"/(f"{index:04d}_"+path.name)
        target.parent.mkdir(parents=True,exist_ok=True)
        with open(wp(target),"wb") as stream:
            stream.write(data)
        snapshots.append(dict(**ref(path),snapshot=str(target.relative_to(out))))
    save(out/"source_snapshot_index.json",snapshots)
    receipt = dict(schema=2, created_utc=datetime.now(timezone.utc).isoformat(), source_version=SOURCE_VERSION,
        source_inputs=ref(args.inputs),tool=ref(__file__),source_vm=ref(_project_path(ROOT/"tools/destiny_skill_assets/latest/solar_cpu_opcode_decoder.py")),source_vm_base=ref(_project_path(ROOT/"tools/weapon_pipeline/particle_curves.py")),
        excluded_inventory=ref(args.exclude_program_inventory) if args.exclude_program_inventory else None,
        explicit_input_adapters=ref(args.input_adapters) if args.input_adapters else None,
        reused_stream_receipt=ref(args.reuse_stream_receipt) if args.reuse_stream_receipt else None,
        stage_order_reference=ref(_project_path(ROOT/"tools/weapon_pipeline/source_muzzle_flash.py")),
        total_programs=len(groups),total_particles=len(selected_particles),
        program_filter=sorted(selected_programs),MC_local_birth_direction=args.local_birth_direction,
        source_snapshot_index=ref(out/"source_snapshot_index.json"),
        candidate_programs=candidate_programs,candidate_particles=candidate_particles,status_counts=counts,
        source_bank1_interface_boundaries="Exact source VS semantics/read lanes preserved; existing CPU register-order path reused, original engine input-layout consumer not recovered. No Compute attributes inferred.",
        Gradle_run=False,MC_run=False,GPU_test_run=False,production_files_changed=False,rows=results)
    save(out/"batch_receipt.json",receipt)
    save(out/"unbound_inputs.json",[row for row in results if row["status"]=="blocked"])
    save(out/"material_interfaces.json",[row[0] for key,row in sorted(interface_cache.items())])
    print(json.dumps(dict(output=str(out),candidate_programs=candidate_programs,candidate_particles=candidate_particles,status_counts=counts)))
    return 0


if __name__ == "__main__":
    sys.exit(main())
