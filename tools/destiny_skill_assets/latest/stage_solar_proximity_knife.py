"""Stage one exact-owned Proximity Knife source layer, never production install.

Only program80C33B82 is sampled. Raw instructions and shader functions stay
unchanged; one W-only copy to CPU-unread, descriptor-unaliased state is skipped.
"""
from __future__ import annotations
import argparse
import copy
import json
from pathlib import Path
import struct
import subprocess
import sys
from types import SimpleNamespace

import compile_solar_closed_cpu_streams as cpu
import export_solar_tfx_bindings as tf
from source_fire_effects import sequence_nodes
from trace_action_graph import typed

ROOT, EV = cpu.ROOT, cpu.EV
TOOLS = Path(__file__).resolve().parent
PARTICLE, PROGRAM, MATERIAL, INVENTORY = "80C33B88", "80C33B82", "80C33B85", 4016776973


def checked(reference):
    path = Path(reference["path"])
    if cpu.ref(path)["sha256"] != reference["sha256"]:
        raise ValueError("Frozen source changed: " + str(path))
    return path


def run(tool, *args):
    subprocess.run([sys.executable, "-X", "utf8", "-B", str(TOOLS / tool), *map(str, args)],
                   cwd=ROOT, check=True)


def fixtures(program, interface, needed):
    proofs = cpu.render_dead_stores(program, [interface], needed)
    assert len(proofs) == 1 and proofs[0]["source_instruction_offset"] == 228
    instruction = next(row for row in program["stages"][4] if row["offset"] == 228)
    assert instruction == {"offset":228,"target":[2,2,7],"expression":{"op":"read","address":[1,2,7]}}
    assert cpu.FIELDS[7] == (3,), "Field7 must remain a W scalar"
    assert program["descriptors"][9] == [2,8]
    p = copy.deepcopy(program)
    p["stages"] = [[] for _ in range(8)]
    p["stages"][4] = [copy.deepcopy(instruction)]
    source = cpu.np.array([1.25, -2.75, 0.12345679, 9.125], cpu.np.float32)
    target = cpu.np.array([-7.75, 0.03125, 100.125], cpu.np.float32)
    cpu.IGNORED_RENDER_DEAD_STORES[p["source_sha256"]] = set()
    baseline = cpu.StrictMachine(p, 123)
    baseline.supply(1,2,(0,1,2,3),source,"fixture sentinel, never a production provider")
    baseline.supply(2,2,(0,1,2),target,"fixture sentinel, never a production provider")
    baseline.stage(4)
    optimized = cpu.StrictMachine(p, 123)
    optimized.supply(1,2,(0,1,2),source[:3],"fixture sentinel XYZ")
    optimized.supply(2,2,(0,1,2),target,"fixture sentinel XYZ")
    cpu.IGNORED_RENDER_DEAD_STORES[p["source_sha256"]] = {(4,228)}
    optimized.stage(4)
    def bits(value):
        return cpu.np.asarray(value,dtype=cpu.np.float32).view(cpu.np.uint32).tolist()
    for bank, expected in ((1,source[:3]),(2,target)):
        assert bits(baseline.banks[bank,2][:3]) == bits(expected)
        assert bits(optimized.banks[bank,2][:3]) == bits(expected)
        assert (bank,2,3) not in optimized.valid
    assert float(baseline.banks[2,2][3]) == float(source[3])
    assert (2,2,3) in baseline.valid
    # Test W becoming live in the original GPU or through any CPU stage.
    assert not cpu.render_dead_stores(program,[interface],needed | {(1,2,3)})
    alias = copy.deepcopy(program);alias["descriptors"][9] = [2,11]
    assert not cpu.render_dead_stores(alias,[interface],needed)
    reader = copy.deepcopy(program)
    reader["stages"][5].append({"offset":999999,"target":[5,99,7],"expression":{"op":"read","address":[2,2,7]}})
    assert not cpu.render_dead_stores(reader,[interface],needed)
    unknown = copy.deepcopy(program)
    unknown["stages"][5].append({"offset":999998,"target":[5,99,7],"expression":{"op":"unreviewed_implicit_bank_reader"}})
    assert not cpu.render_dead_stores(unknown,[interface],needed)
    cpu.IGNORED_RENDER_DEAD_STORES.pop(p["source_sha256"],None)
    return dict(passed=True,source_program_sha256=program["source_sha256"],original_instruction=instruction,
        field7_lanes=[3],whole_vec4_copy=False,original_copy_executed_with_fixture_W=True,
        optimized_source_W_valid=False,optimized_target_W_valid=False,
        XYZ_bitwise_float32_preserved=dict(source=bits(source[:3]),target=bits(target)),
        rejection_cases=["GPU_consumes_source_W","descriptor_aliases_target_W","stage5_reads_target_W","unknown_implicit_bank_op"],
        descriptor9_counterevidence=dict(table_index=9,raw_descriptor=[2,8],resolved_bank=2,register=2,lane=0,
            conclusion="X is externally aliased; only W copy can be skipped, never entire register"),
        optimization_proofs=proofs,GPU_executed=False,MC_run=False)


def owner_evidence(out):
    path = EV / "solar_element_sources_run1/item_owned_inventory.json"
    inventory = cpu.read(path)
    item_index,item = next((i,x) for i,x in enumerate(inventory["items"]) if x["inventory_hash"]==INVENTORY)
    assert item["item_tag"] == "80DE1112"
    item_bytes = cpu.raw(checked(item["source_item"]))
    evidence=[]
    for pi,prop in enumerate(item["properties"]):
        if prop.get("wrapper") != "80C31036":continue
        selector=prop["selector_property"]
        at=selector["source_offset"]
        assert item_bytes[at:at+40].hex()==selector["raw40_hex"]
        wb=cpu.raw(checked(prop["wrapper_source"]))
        actual=[(at,f"{struct.unpack_from('<I',wb,at)[0]:08X}") for at in typed(wb,8,12,0x80809ACD)]
        for ci,component in enumerate(prop["components"]):
            if component["tag"] != "80C33BCE":continue
            assert (component["offset"],component["tag"]) in actual
            binary=cpu.raw(checked(component["source"]))
            nodes=sequence_nodes(binary)
            hits=[n for n in nodes if n["group"]=="work" and n["index"]==4 and PARTICLE in n.get("particles",[])]
            assert len(hits)==1
            work=hits[0];work["configured_duration"]=struct.unpack_from('<f',binary,work["offset"]+24)[0]
            assert work["offset"]==11176 and work["parent"]==4
            groups={n["index"]:n for n in nodes if n["group"]=="group"}
            ancestors=[];parent=work["parent"]
            while parent>=0:
                assert parent not in {n["index"] for n in ancestors}
                ancestors.append(groups[parent]);parent=groups[parent]["parent"]
            pointer=f"/items/{item_index}/properties/{pi}/components/{ci}/nodes/"
            ni=next(i for i,n in enumerate(component["nodes"]) if n["group"]=="work" and n["index"]==4)
            evidence.append(dict(inventory_json_pointer=pointer+str(ni),item=item["item_tag"],inventory_hash=INVENTORY,
                skill_contexts=item["catalog_contexts"],source_item=item["source_item"],selector_property=selector,
                wrapper=prop["wrapper"],source_wrapper=prop["wrapper_source"],wrapper_typed_component_offset=component["offset"],
                source_sequence=component["source"],sequence=component["tag"],work=work,decoded_ancestors=ancestors,
                redecoded_from_frozen_raw=True,native_phase_verified=False,native_selected_branch_verified=False))
    assert len(evidence)==2
    cpu.save(out/"source_ownership.json",dict(input=cpu.ref(path),rows=evidence,
        boundary="Proximity's own two selector properties own this shared knife sequence; live native branch/phase/view unconfirmed"))
    return evidence


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--out",type=Path,default=EV/"solar_proximity_knife_source_run1")
    parser.add_argument("--gpu-link",action="store_true",help="Link only this new wrapper and its scene-adapted pair")
    parser.add_argument("--finish-existing",action="store_true",help="Resume only publication after checked CPU/TFX/scene outputs; no resampling or relinking")
    args=parser.parse_args();out=args.out.resolve();out.relative_to(EV.resolve())
    if args.finish_existing:
        finish(out)
        return
    if out.exists():raise ValueError("Fresh staging directory required")
    out.mkdir(parents=True)
    owners=owner_evidence(out)
    full=EV/"solar_element_sources_run1/direct_particle_inputs.json"
    selection=cpu.read(full)
    selection["particles"]=[p for p in selection["particles"] if p["particle"]==PARTICLE]
    assert len(selection["particles"])==1 and selection["particles"][0]["program"]==PROGRAM
    selection.update(programs=[PROGRAM],raster_materials=[MATERIAL],compute_materials=[],selection_source=cpu.ref(full))
    cpu.save(out/"direct_particle_inputs.json",selection)
    program=cpu.read(EV/"solar_element_cpu_programs_run3"/PROGRAM/"decoded.json")
    interface,needed=cpu.material_interface(EV,MATERIAL)
    cpu.save(out/"dead_W_fixture.json",fixtures(program,interface,needed))
    run("compile_solar_closed_cpu_streams.py","--out",out/"cpu","--inputs",out/"direct_particle_inputs.json",
        "--decoded",EV/"solar_element_cpu_programs_run3")
    cr=cpu.read(out/"cpu/batch_receipt.json")
    assert cr["total_programs"]==1 and cr["status_counts"]=={"closed_CPU_stream":1},cr
    stream=cpu.read(Path(cr["rows"][0]["stream"]["path"]))
    assert all(not row["valid_lanes"][2][3] for v in stream["variants"] for row in v["samples"])
    assert 2 not in [s["register"] for s in interface["slots"] if s["GPU_consumed_lanes"]]
    # Select byte-identical source material records; do not repeat the full251 batch.
    original_source=Path("E:/A2/solar_element_materials_20261013_run2")
    records=cpu.read(original_source/"materials/materials.json")
    selected=[r for r in records if r["material"]==MATERIAL];assert len(selected)==1
    dataset=out/"selected_material_source"
    cpu.save(dataset/"materials/materials.json",selected)
    cpu.save(dataset/"source_freeze_materials.json",dict(selection_only=True,material=MATERIAL,
        original_material_index=cpu.ref(original_source/"materials/materials.json"),
        original_freeze=cpu.ref(original_source/"source_freeze_materials.json"),source_records_modified=False))
    empty=out/"empty_prop_complement"
    cpu.save(empty/"materials/materials.json",[]);cpu.save(empty/"source_freeze_materials.json",dict(no_prop_materials_selected=True))
    cpu.save(empty/"index.json",dict(materials=[]))
    index=EV/"solar_element_materials_report_run1/effective_material_index.json"
    cpu.save(out/"effective_material_index.json",[r for r in cpu.read(index) if r["material"]==MATERIAL])
    tf.export(SimpleNamespace(out=out/"tfx",material_source=dataset,prop_material_source=empty,
        material_index=out/"effective_material_index.json",prop_staged_materials=empty,cpu_stage=out/"cpu",
        extra_cpu_stage=[],gpu_link=args.gpu_link,prior_wrapper_stage=None))
    run("export_solar_mc_adapters.py","--source",out/"tfx","--out",out/"adapters")
    run("export_solar_mc_scene_adapters.py","--source",out/"adapters","--out",out/"scene",*( ["--gpu-link"] if args.gpu_link else []))
    scene=cpu.read(out/"scene/materials"/MATERIAL/"scene_adapter_profile.json")
    assert any(r["inventory_hash"]==INVENTORY and PARTICLE in r["particle_reference_paths"] for r in scene["source_owners"])
    work=owners[0]["work"]
    binding=dict(inventory_hash=INVENTORY,particle=PARTICLE,program=PROGRAM,material=MATERIAL,event="field_start",
        mc_birth_count=1,mc_delay_seconds=0,source_sequence=owners[0]["sequence"],source_work_index=work["index"],
        source_work_offset=work["offset"],source_parent=work["parent"],source_configured_start_seconds=work["start"],
        source_configured_duration_seconds=work["configured_duration"],source_owner_pointers=[r["inventory_json_pointer"] for r in owners],
        native_phase_verified=False,native_selected_branch_verified=False,native_view_verified=False,native_emission_count_verified=False,
        MC_schedule_adaptation="One exact-owned original knife layer at real MC Proximity trap creation; native branch/phase/view unconfirmed, sourcework.14 is not MC delay")
    cpu.save(out/"bindings.json",dict(schema=1,source_version=cpu.SOURCE_VERSION,element="solar",bindings=[binding],
        MC_adaptations=dict(event="Only real server Proximity Knife trap field_start, exact inventory4016776973",
            birth="one original source-life birth, MC count1/delay0; original sourceworkstart.14 retained separately",
            frame="Existing source +X horizontal MC facing/+Z up adapter; source unit one MC block",
            view="Original source VS retained; world attachment is explicit MC adaptation, native view unknown",
            Generic0_y="MC visibility1",Particle77="MC visibility1",ambient="MC neutral multiplier1, original color unchanged",
            exposure="MC unit exposure1",optional_visibility="Explicitly disabled external t20/t21 factor, no fake texture",
            depth="Actual MC scene depth, current projection reconstruction",
            CPU_birth="Explicit zero local center/direction/roll; source input ABI unrecovered; unused W remains invalid",
            scope="One original color layer of Proximity Knife; not full native knife or full Solar"),
        native_dispatch_verified=False,full_native_element=False))
    finish(out)


def finish(out):
    owners=cpu.read(out/"source_ownership.json")["rows"]
    for owner in owners:
        for key in ("source_item","source_wrapper","source_sequence"):
            checked(owner[key])
    cr=cpu.read(out/"cpu/batch_receipt.json")
    assert cr["total_programs"]==1 and cr["status_counts"]=={"closed_CPU_stream":1}
    stream=cpu.read(checked(cr["rows"][0]["stream"]))
    assert cpu.read(out/"dead_W_fixture.json")["passed"]
    assert cpu.read(out/"scene/batch_receipt.json")["materials"]==1
    program=cpu.read(checked(cr["rows"][0]["decoded_program"]))
    all_reads=[dict(stage=stage,address=node["address"])
               for stage,writes in enumerate(program["stages"]) for node in cpu.walk(writes)
               if node.get("op")=="read"]
    target_register_reads=[dict(r,lanes=list(cpu.FIELDS[r["address"][2]]))
                           for r in all_reads if r["address"][:2]==[2,2]]
    target_W_reads=[r for r in target_register_reads if 3 in r["lanes"]]
    assert not target_W_reads
    cpu.save(out/"CPU_bank_read_audit.json",dict(source_decoded_program=cr["rows"][0]["decoded_program"],
        examined_stages=list(range(8)),all_explicit_bank_reads=all_reads,
        target_bank2_register2_CPU_reads=target_register_reads,
        target_bank2_register2_W_CPU_reads=target_W_reads,
        whole_register_dead_claim_rejected="stage3@89 reads XYZ, descriptor9 aliasesX; only W-only copy is dead",
        descriptor_neighbor_X_alias=dict(index=9,raw=program["descriptors"][9]),
        target_W_descriptor_aliases=[i for i,(b,s) in enumerate(program["descriptors"]) if (b,s)==(2,11)],
        unknown_implicit_bank_ops="refused by optimizer; exact implemented AST operations frozen in compiler snapshot"))
    full=EV/"solar_element_sources_run1/direct_particle_inputs.json"
    index=EV/"solar_element_materials_report_run1/effective_material_index.json"
    run("publish_solar_cpu_layers.py","--bindings",out/"bindings.json","--scene-adapters",out/"scene","--out",out/"publication")
    bundle=cpu.read(out/"publication/resources/assets/destiny2mod/native_skills/vfx/solar_cpu_layers.json")
    assert "2" not in bundle["materials"][0]["bank1_read_lanes"]
    assert bundle["materials"][0]["register_arrays"]["V_inputs"]>=3
    published=cpu.read(out/"publication/receipt.json")
    reported={r["path"] for r in published["resources"]}
    mip_paths=set()
    for material in bundle["materials"]:
        for texture in material["textures"]:
            for mip in texture["source"]["mips"]:
                namespace,name=mip["texture"].split(":",1)
                relative=f"assets/{namespace}/textures/{name}.png"
                assert cpu.ref(out/"publication/resources"/relative)["sha256"]==mip["source_png_sha256"]
                mip_paths.add(relative)
    assert mip_paths <= reported, "Publication receipt omitted original mip files (Windows MAX_PATH enumeration)"
    paths=[Path(__file__),TOOLS/"compile_solar_closed_cpu_streams.py",TOOLS/"publish_solar_cpu_layers.py",
        EV/"solar_element_cpu_programs_run3"/PROGRAM/"decoded.json",Path("E:/A2/solar_element_inputs_20261013_run1/raw")/(PROGRAM+".bin"),
        full,index,Path(owners[0]["source_item"]["path"]),Path(owners[0]["source_wrapper"]["path"]),Path(owners[0]["source_sequence"]["path"])]
    snapshots=[]
    for i,path in enumerate(paths):
        dest=out/"source_snapshot"/(str(i).zfill(2)+"_"+path.name);dest.parent.mkdir(parents=True,exist_ok=True)
        dest.write_bytes(cpu.raw(path));snapshots.append(dict(source=cpu.ref(path),snapshot=str(dest.relative_to(out)),snapshot_sha256=cpu.ref(dest)["sha256"]))
    cpu.save(out/"source_snapshot_index.json",snapshots)
    lifetimes=sorted({v["lifetime_seconds"] for v in stream["variants"]})
    receipt=dict(schema=1,source_version=cpu.SOURCE_VERSION,inventory_hash=INVENTORY,particle=PARTICLE,program=PROGRAM,material=MATERIAL,
        sampled_programs=1,sampled_variants=len(stream["variants"]),samples_per_variant=64,source_lifetimes_seconds=lifetimes,
        selected_materials=1,TFX_stages_decoded=2,publication=cpu.ref(out/"publication/receipt.json"),bindings=cpu.ref(out/"bindings.json"),
        liveness_fixture=cpu.ref(out/"dead_W_fixture.json"),source_ownership=cpu.ref(out/"source_ownership.json"),
        bank1_runtime_contract=dict(dead_slot2_omitted=True,declared_V_inputs_rows_retained=bundle["materials"][0]["register_arrays"]["V_inputs"],
            live_lanes=bundle["materials"][0]["bank1_read_lanes"],unused_W_valid=False),
        original_native_instructions_modified=False,original_source_shader_functions_modified=False,
        original_mips_preserved=True,original_mip_files=len(mip_paths),publication_resource_files=len(reported),
        generated_particle_textures=0,installed=False,MC_run=False,Gradle_run=False,
        full_native_skill=False,native_dispatch_verified=False,ready_for_next_merge_staging=True)
    cpu.save(out/"receipt.json",receipt)
    (out/"README.md").write_text("感应爆炸飞刀最小原层：4016776973 / item80DE1112 → wrapper80C31036@188 → sequence80C33BCE → work4@11176(parent4,start0.14) → particle80C33B88 → CPU80C33B82 / material80C33B85。\n\n只重采一个CPU程序8×64；field7是W，不是vec4。原stage4@228的W复制保存在证据中，仅因CPU八阶段无目标W读取、描述符无W别名、VS输出TEXCOORD6.z在PS全死而跳过。描述符9仍别名目标X，XYZ位级不变；W保持invalid。\n\n原贴图、mips、材质数学与原blend保留；Generic/Particle可见性、场景深度、禁用可选遮挡、world挂接和单birth/delay0均为明确MC适配。sourcework0.14并非MC事件延迟。native选择分支、原触发阶段、视角和发射数尚未确认。\n\n已提取/转换/暂存，可合并；未安装、未运行MC/Gradle，不能据此声称完整技能特效通过。\n",encoding="utf8")
    print(json.dumps(receipt,ensure_ascii=False))


if __name__=="__main__":main()
