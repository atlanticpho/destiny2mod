"""Stage an exact-owned original Blade Barrage layer; never install.

The proposed MC impact binding is intentionally disconnected: production has a
real, owner-valid, deduplicated collision method but no corresponding FX packet.
Native phase, branch, view, attachment and emission count remain unresolved.
"""
from __future__ import annotations
import argparse
import json
from pathlib import Path
import struct
import subprocess
import sys

from publish_solar_mrt_layers import (ROOT, EV, VERSION, PinnedSources, raw,
    read, reference, save, sha, write, same_node, sequence_nodes)
from publish_solar_song_alpha_layer import line_evidence
from stage_solar_missing_skill_color_bindings import check_stream

HASH, PARTICLE, PROGRAM, MATERIAL = 375052471, "80C38B19", "80C31589", "80C38B18"
PROFILE = ROOT / "src/main/resources/assets/destiny2mod/native_skills/vfx/solar_cpu_layers.json"


def ownership(inventory, direct, pins):
    item_index, item = next((i,r) for i,r in enumerate(inventory["items"]) if r["inventory_hash"]==HASH)
    assert item["item_tag"] == "80DE1109"
    _, ib = pins.check(item["source_item"])
    rows=[]
    for pi, prop in enumerate(item["properties"]):
        assert prop["wrapper"] == "80A5BEDB"
        selector=prop["selector_property"]; at=selector["source_offset"]
        assert ib[at:at+40].hex() == selector["raw40_hex"]
        _, wb = pins.check(prop["wrapper_source"])
        for ci, comp in enumerate(prop["components"]):
            hits=[(ni,n) for ni,n in enumerate(comp.get("nodes",[])) if PARTICLE in n.get("particles",[])]
            if not hits: continue
            assert comp["body_schema"] == "80808179"
            at=comp["offset"]; assert wb[at:at+12].hex() == comp["raw12"]
            assert struct.unpack_from("<I",wb,at)[0] == int(comp["tag"],16)
            _, sb = pins.check(comp["source"])
            parsed={(n["group"],n["index"]):n for n in sequence_nodes(sb)}
            for node in comp["nodes"]: same_node(node,parsed[node["group"],node["index"]])
            groups={n["index"]:n for n in comp["nodes"] if n["group"]=="group"}
            for ni,n in hits:
                parents=[];parent=n["parent"]
                while parent>=0:
                    assert parent not in [p["index"] for p in parents]
                    parents.append(groups[parent]);parent=groups[parent]["parent"]
                assert struct.unpack_from("<f",sb,n["offset"]+24)[0] == n["configured_duration"]
                rows.append(dict(inventory_hash=HASH,item_tag=item["item_tag"],source_item=item["source_item"],
                    selector_property=selector,wrapper=prop["wrapper"],wrapper_source=prop["wrapper_source"],
                    wrapper_owner_offset=at,wrapper_owner_raw12=comp["raw12"],sequence=comp["tag"],
                    sequence_source=comp["source"],work=dict(n,raw36_hex=sb[n["offset"]:n["offset"]+36].hex()),
                    parents_nearest_first=parents,
                    inventory_json_pointer=f"/items/{item_index}/properties/{pi}/components/{ci}/nodes/{ni}",
                    configured_reference_confirmed=True,source_live_dispatch_verified=False,
                    native_selected_branch_verified=False,native_phase_verified=False))
    assert len(rows)==5
    d=next(p for p in direct["particles"] if p["particle"]==PARTICLE)
    _,db=pins.check(d["source"])
    assert len(db)==72 and d["program"]==PROGRAM and d["raster_material"]==MATERIAL
    assert struct.unpack_from("<I",db,0)[0]==int(PROGRAM,16)
    assert struct.unpack_from("<I",db,24)[0]==int(MATERIAL,16)
    assert [struct.unpack_from("<I",db,o)[0] for o in (8,12,20)] == [0xffffffff]*3
    return dict(schema=1,source_version=VERSION,configured_paths=rows,direct_particle=d,
        source_native_phase_verified=False,source_native_branch_verified=False)


def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument("--out",type=Path,default=EV/"solar_blade_barrage_color_stage_run1")
    args=ap.parse_args();out=args.out.resolve();out.relative_to(EV.resolve())
    if out.exists(): raise ValueError("Fresh output required")
    out.mkdir(parents=True);pins=PinnedSources()
    owner_path=EV/"solar_element_sources_run1/item_owned_inventory.json"
    direct_path=EV/"solar_element_sources_run1/direct_particle_inputs.json"
    scene_path=EV/"solar_mc_scene_adapters_run4/materials"/MATERIAL/"scene_adapter_profile.json"
    for p in (PROFILE,owner_path,direct_path,scene_path,Path(__file__)): pins.pin(p)
    before=raw(PROFILE);baseline=json.loads(before)
    assert baseline["source_version"]==VERSION
    assert not any(b["inventory_hash"]==HASH for b in baseline["bindings"])
    own=ownership(read(owner_path),read(direct_path),pins)
    save(out/"source_ownership.json",own)
    scene=read(scene_path);pins.nested(scene)
    adapter=read(scene["source_adapter"]["path"])
    assert set(adapter["MC_adapter_inputs"])=={"26:0:vec4","27:77:float"}
    assert scene["syntax_linked"] and not scene["source_native_arithmetic_changed"]
    assert scene["output_domain"]=="native RGB with zero alpha; ONE/INV_SRC_ALPHA produces source additive RGB"
    ps=raw(scene["files"]["Pixel"]["path"]).decode()
    assert "o0.w = 0;" in ps and "layout(location=1)" not in ps
    blend=scene["native_render_states"];desc=blend["blend"]["BlendDesc"][0]
    assert blend["blend_enabled"]
    assert [desc[k] for k in ("SourceBlend","DestinationBlend","BlendOperation","SourceAlphaBlend","DestinationAlphaBlend","AlphaBlendOperation","RenderTargetWriteMask")] == [2,6,1,2,6,1,15]
    publication=read(scene["source_publication_profile"]["path"])
    lanes={str(s["register"]):s.get("GPU_consumed_lanes",s["source_read_lanes"])
        for s in publication["bank1_interface"]["slots"] if s.get("GPU_consumed_lanes",s["source_read_lanes"])}
    closed=next(c for c in scene["closed_cpu_programs"] if c["program"]==PROGRAM and PARTICLE in c["particles"])
    _,data=pins.check(closed["stream"])
    stream=check_stream(data,dict(program=PROGRAM,particle=PARTICLE),lanes);pins.nested(stream)
    mips=[]
    for pair in scene["native_source_texture_pairs"]:
        t=pair["texture"];assert len(t["mips"])==t["native_mip_count"]
        for mip in t["mips"]:
            _,b=pins.check(mip["source"])
            assert b[:8]==b"\x89PNG\r\n\x1a\n" and struct.unpack_from(">II",b,16)==(mip["width"],mip["height"])
            assert sha(b)==mip["sha256"]
        mips.append(dict(texture=t["tag"],native_mip_count=t["native_mip_count"],srgb=t["srgb"],original_full_sha256=t["native_full_byte_sha256"]))
    server=ROOT/"src/main/java/com/atlanticpho/destiny2mod/ability/NativeSuperGameplay.java"
    method=line_evidence(server,[
        ("actual once-only owner-valid impact", "if(cast==null||!ownerValid(owner,cast.level,cast.profile)||!cast.level.hasChunkAt(BlockPos.containing(point))||!cast.impacts.add(projectile))return;"),
        ("actual impact field", "var field=new Field(cast,projectile,direct,point);FIELDS.add(field);"),
        ("source FX currently absent", "// Original effect dispatch remains undecoded. No synthetic particles.")])
    pins.check(method["source"])
    assert "GuardianElementFx.send" not in raw(server).decode()
    gameplay=ROOT/"src/main/resources/data/destiny2mod/guardian_native_super_gameplay.json";pins.pin(gameplay)
    def profiles(v):
        if isinstance(v,dict):
            if "inventory_hash" in v:yield v
            for x in v.values():yield from profiles(x)
        elif isinstance(v,list):
            for x in v:yield from profiles(x)
    p=next(r for r in profiles(read(gameplay)) if r["inventory_hash"]==HASH)
    assert p["behaviour"]=="blade_barrage"
    proposed=dict(schema=1,source_version=VERSION,element="solar",bindings=[dict(inventory_hash=HASH,particle=PARTICLE,program=PROGRAM,material=MATERIAL,
        event="impact",mc_birth_count=1,mc_delay_seconds=0,source_phase_verified=False,original_phase_verified=False,
        native_selected_branch_verified=False,native_emitter_schedule_verified=False,source_view_verified=False,
        native_attachment_verified=False,visual_acceptance=False,event_connected=False,
        source_owner_pointers=[r["inventory_json_pointer"] for r in own["configured_paths"]],
        MC_schedule_adaptation="Candidate only: one original source-life birth at each validated MC Blade Barrage projectile collision; requires exact server event hook; not native impact classification")],
        MC_adaptations=dict(event="Candidate actual collision from NativeSuperGameplay.impact; packet currently absent",
            birth="one explicit MC birth per valid main projectile collision, never source emission count",
            source_frame="Existing local birth frame, +X horizontal MC heading/+Z world up; original source size unchanged",
            scene="Existing actual sceneDepth, projection reconstruction, explicit unit exposure/visibility",
            native_phase_verified=False,visual_acceptance=False),
        production_event_connected=False,installation_authorized_by_this_tool=False)
    save(out/"MC_bindings_candidate.json",proposed)
    save(out/"selected_source_contract.json",dict(schema=1,source_version=VERSION,
        material=MATERIAL,particle=PARTICLE,program=PROGRAM,source_scene_profile=reference(scene_path),
        source_stream=closed["stream"],source_lifetimes=[v["lifetime_seconds"] for v in stream["variants"]],
        source_bank1_read_lanes=lanes,original_source_blend=blend,textures=mips,
        original_shader_arithmetic_changed=False,original_mips_preserved=True,
        provider_inputs=adapter["MC_adapter_inputs"],real_scene_providers=scene["MC_adapters"],
        optional_visibility=scene["disabled_optional_visibility"],production_event_evidence=method,
        event_connected=False,native_phase_verified=False,visual_acceptance=False))
    publisher=ROOT/"tools/destiny_skill_assets/latest/publish_solar_cpu_layers.py";pins.pin(publisher)
    cp=subprocess.run([sys.executable,"-X","utf8","-B",str(publisher),"--bindings",str(out/"MC_bindings_candidate.json"),
        "--scene-adapters",str(EV/"solar_mc_scene_adapters_run4"),"--merge-existing",str(PROFILE),"--out",str(out/"publication_run1")],
        cwd=ROOT,capture_output=True,text=True,encoding="utf-8")
    write(out/"publication.log",(cp.stdout+cp.stderr).encode())
    if cp.returncode:raise ValueError("Staging publisher failed; see publication.log")
    assert raw(PROFILE)==before
    staged=read(out/"publication_run1/resources/assets/destiny2mod/native_skills/vfx/solar_cpu_layers.json")
    for k in ("materials","programs","bindings"):assert staged[k][:len(baseline[k])]==baseline[k]
    receipt=dict(schema=1,source_version=VERSION,inventory_hash=HASH,particle=PARTICLE,program=PROGRAM,material=MATERIAL,
        source_inputs=list(pins.files.values()),configured_paths=len(own["configured_paths"]),
        publication_receipt=reference(out/"publication_run1/receipt.json"),
        current_profile_baseline=reference(PROFILE),baseline_counts={k:len(baseline[k]) for k in ("materials","programs","bindings")},
        staged_counts={k:len(staged[k]) for k in ("materials","programs","bindings")},
        source_mip_count=sum(m["native_mip_count"] for m in mips),source_shader_math_changed=False,
        original_CPU_resampled=False,new_GPU_proof=False,event_connected=False,
        server_hook_required="Only hash375052471, after actual cast lookup/ownerValid/chunk/impacts.add gate, send GuardianElementFx impact at collision point/launchDirection with fresh ID. Root owns implementation; no hook added here.",
        installed=False,main_modified=False,Gradle_run=False,MC_run=False,native_phase_verified=False,visual_acceptance=False)
    save(out/"receipt.json",receipt)
    write(out/"README.md",("# Blade Barrage: exact-owned source color layer, candidate only\n\n"
        "375052471 / item80DE1109 → wrapper80A5BEDB → five directly owned sequences80C38B1A/B21/B23/B25/B27 → work31(parent11,start0) → particle80C38B19 → CPU80C31589 / material80C38B18. Exact source bytes, typed owner rows and parent paths are pinned in source_ownership.json.\n\n"
        "Original single-target alpha0 color, native ONE/INV_SRC_ALPHA/ADD, original CPU lifetime, original shader geometry/math and all22 native mip PNGs are reused. No new shader compile or CPU resampling. Scene depth is actual MC scene depth through the existing provider; visibility/exposure/frame are explicit MC adapters.\n\n"
        "Current production NativeSuperGameplay.impact already validates cast/owner/chunk and deduplicates projectile impacts, but does not send GuardianElementFx. The proposed impact binding therefore has event_connected=false and remains staged/uninstalled. A minimal exact-hash packet hook after that validation is required; no server source changed here. This is an MC collision event choice, not evidence that source work31 is the native impact branch.\n\n"
        "Native selected branch, original phase/view/attachment/count/scheduling and visual acceptance remain false. This candidate is separate from the frozen six-case QA. No main files, Gradle, Minecraft or installed pack changed.\n").encode())
    print(json.dumps(dict(out=str(out),staged_counts=receipt["staged_counts"],event_connected=False,receipt=reference(out/"receipt.json"))))


if __name__=="__main__":main()
