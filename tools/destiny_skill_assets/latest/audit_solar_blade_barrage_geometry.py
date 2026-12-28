"""Finite preflight for only material80C38B18 / CPU80C31589.

Read-only source evaluation of the original billboard and visibility gates.
No shader/stream edit, re-sampling, GPU test, installation, Gradle or Minecraft.
"""
from __future__ import annotations
import argparse
import json
import math
from pathlib import Path
import re

from publish_solar_mrt_layers import ROOT, EV, VERSION, PinnedSources, raw, read, reference, save, write
from publish_solar_song_alpha_layer import line_evidence


def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument("--out",type=Path,default=EV/"solar_blade_barrage_geometry_preflight_run1")
    args=ap.parse_args();out=args.out.resolve();out.relative_to(EV.resolve())
    if out.exists():raise ValueError("Fresh evidence directory required")
    out.mkdir(parents=True);pins=PinnedSources()
    source=Path("E:/A2/solar_element_materials_20261013_run2/materials/80C38B18_Vertex.hlsl")
    decoded=EV/"solar_element_cpu_programs_run3/80C31589/decoded.json"
    stream_path=EV/"solar_closed_cpu_streams_run1/output_run2/streams/80C31589_runtime_stream.json"
    scene_path=EV/"solar_mc_scene_adapters_run4/materials/80C38B18/scene_adapter_profile.json"
    runtime=ROOT/"src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarLayerRuntime.java"
    for p in (source,decoded,stream_path,scene_path,runtime,Path(__file__)):pins.pin(p)
    program,stream,scene=read(decoded),read(stream_path),read(scene_path)
    assert program["source_sha256"]==stream["source_program"]["sha256"]
    assert stream["source_version"]==VERSION and stream["program"]=="80C31589"
    text=raw(source).decode()
    assert re.findall(r"\bv1\.([xyzw]+)",text)==["w"]
    assert not re.search(r"\b(?:rsqrt|rcp|normalize)\s*\(",text)
    assert not re.search(r"[^/]\/[^/]", "\n".join(line for line in text.splitlines() if not line.lstrip().startswith("//")))
    expected=[(20,[2,4,1],[2,2,1]),(28,[2,5,1],[2,3,1]),(36,[1,1,1],[2,4,1]),(44,[1,2,1],[2,5,1])]
    writers=[]
    for offset,target,address in expected:
        row=next(r for r in program["stages"][3] if r["offset"]==offset)
        assert row==dict(offset=offset,target=target,expression=dict(op="read",address=address))
        writers.append(dict(stage=3,source_instruction=row))
    vs=line_evidence(source,[
        ("direction input never read; only its age W", "r1.y = cmp(0.999000013 < v1.w);"),
        ("billboard right from source camera basis", "r2.xyz = cb12[4].xyz * v4.xxx;"),
        ("billboard up from source camera basis", "r1.yzw = cb12[5].xyz * v4.xxx;"),
        ("source center from position input", "r1.xyz = cb1[0].xyz * v2.xxx + r1.xyz;"),
        ("source sum gate", "r1.y = v4.z + v4.y;"),
        ("source far clip sentinel", "o6.xyzw = r1.xxxx ? float4(10000,10000,-10000,1) : r0.xyzw;")])
    rows=[];intervals=[];size=[];finite_quads=0
    for vi,variant in enumerate(stream["variants"]):
        assert len(variant["samples"])==64
        for si,sample in enumerate(variant["samples"]):
            registers=dict(zip(sample["bank1_registers"],sample["render_vectors"]))
            v1,v2,v4=registers[1],registers[2],registers[4]
            assert v1[:3]==v2[:3]==[0,0,0]
            age=v1[3];gate_sum=v4[1]+v4[2];intrinsic=gate_sum>=1e-6 and age<=.999000013
            # Original VS: finite sin/cos(roll), camera-facing XY axes scaled by
            # v4.x, finite position. Canonical finite camera basis, no claim of
            # actual MC projection/depth/PS validation.
            c,s=math.cos(v2[3]),math.sin(v2[3]);corners=[]
            for x,y in ((-1,1),(-1,-1),(1,1),(1,-1)):
                rx=x*c-y*s;ry=y*c+x*s
                corner=[rx*v4[0]+v2[0],ry*v4[0]+v2[1],-8+v2[2]]
                assert all(math.isfinite(n) for n in corner)
                corners.append(corner);finite_quads+=1
            size.append(v4[0])
            rows.append(dict(variant=vi,seed=variant["mc_birth_seed"],sample=si,age=age,seconds=sample["age_seconds"],
                billboard_halfsize=v4[0],source_sum_gate=gate_sum,age_gate=age<=.999000013,
                intrinsic_gate=intrinsic,finite_canonical_corners=True))
        samples=rows[vi*64:(vi+1)*64]
        opened=[r for r in samples if r["intrinsic_gate"]]
        crossings=[]
        for a,b in zip(samples,samples[1:]):
            if a["intrinsic_gate"]==b["intrinsic_gate"]:continue
            t=(1e-6-a["source_sum_gate"])/(b["source_sum_gate"]-a["source_sum_gate"])
            crossings.append(dict(kind="open" if b["intrinsic_gate"] else "close",
                seconds=a["seconds"]+t*(b["seconds"]-a["seconds"]),age=a["age"]+t*(b["age"]-a["age"]),
                basis="Existing runtime linear interpolation between the two original stream samples; not continuous native VM curve proof"))
        intervals.append(dict(variant=vi,lifetime_seconds=variant["lifetime_seconds"],
            first_open_sample=opened[0],last_open_sample=opened[-1],linear_interpolation_crossings=crossings))
    distance_rows=[dict(source_distance=d,source_distance_gate=max(0,min(1,min(d*.25-1,10000-d)))) for d in (0,4,4.001,5,8,16,9999,9999.5,10000,10001)]
    runtime_evidence=line_evidence(runtime,[
        ("existing source sample interpolation", "float v=first.render_vectors[ia][lane]*(1-t)+second.render_vectors[ib][lane]*t;"),
        ("MC explicit source visibility", 'providers.put("26:0:vec4",new float[]{0,1,0,0});providers.put("27:77:float",new float[]{1,1,1,1});'),
        ("MC camera-axis input", "var axes=new Vector3f[]{new Vector3f(1,0,0),new Vector3f(0,1,0),new Vector3f(0,0,-1)};")])
    save(out/"all_stream_sample_gates.json",dict(schema=1,rows=rows,intervals=intervals,distance_gate=distance_rows))
    result=dict(schema=1,source_version=VERSION,particle="80C38B19",program="80C31589",material="80C38B18",
        input_sources=list(pins.files.values()),original_VS=vs,CPU_birth_writers=writers,
        zero_direction_chain="bank2:2.xyz -> stage3@20 bank2:4.xyz -> stage3@36 bank1:1.xyz; source VS only reads v1.w age, never direction XYZ",
        zero_center_chain="bank2:3.xyz -> stage3@28 bank2:5.xyz -> stage3@44 bank1:2.xyz -> source VS v2.xyz center",
        billboard_axis_chain="cb12[4/5].xyz camera right/up * source v4.x; independent of source birth direction",
        normalized_zero_direction_division=False,nonzero_birth_direction_required=False,
        changing_birth_direction_to_source_plus_X_would_not_change_this_VS_geometry=True,
        geometry_finite_for_all_original_stream_samples_under_finite_canonical_camera=True,
        checked_variants=len(stream["variants"]),checked_samples=len(rows),checked_corner_positions=finite_quads,
        billboard_halfsize_min=min(size),billboard_halfsize_max=max(size),source_gate_windows=intervals,
        distance_gate_formula="saturate(min(distance*.25-1,10000-distance))*MC_Generic0.y*MC_Particle77",
        distance_gate_boundary="distance<=4 suppressed; 4<distance<8 ramps; 8<=distance<=9999 equals1; 9999<distance<10000 fades; >=10000 suppressed",
        actual_runtime_evidence=runtime_evidence,existing_stream_retained=True,source_shader_changed=False,
        continuous_native_VM_curve_verified=False,actual_MC_GPU_verified=False,PS_scene_depth_verified=False,
        production_modified=False,installed=False,Gradle_run=False,MC_run=False)
    save(out/"receipt.json",result)
    window=intervals[0]["linear_interpolation_crossings"]
    write(out/"README.md",("# Blade Barrage source VS finite preflight\n\n"
        "Only80C38B18 /80C31589 existing source pair. The VS has no normalization, reciprocal or division. Source birth-direction XYZ is copied to v1.xyz, but the VS reads only v1.w age. Geometry uses v2.xyz center, source v4.x half-size and cb12[4/5] camera axes. Zero birth direction therefore causes no Song-like zero-normalization degeneration; no +X direction re-export is required.\n\n"
        f"All8×64 stream samples yield finite canonical-camera corner coordinates. Halfsize is{min(size):.9g}..{max(size):.9g}; no source size edit. The intrinsic sum/age gate opens only sample33..60 (0.39665058..0.72118287seconds). Runtime interpolation gives approximate opening{window[0]['seconds']:.9g}s / closing{window[1]['seconds']:.9g}s. This is the retained stream interpolation, not a new native continuous-curve proof.\n\n"
        "Original distance gate is zero at source distance<=4, ramps4..8, stays1 from8..9999, fades9999..10000. Keep this gate and the source age/sum gates unchanged. A close camera or early sample can correctly render nothing; choose the existing natural time/distance window for later real-client observation.\n\n"
        "No shader, stream, profile or main source changed. No new GPU proof, installation, Gradle or Minecraft run. Canonical finite arithmetic does not prove actual camera projection, PS/depth composition or native visual matching.\n").encode())
    print(json.dumps(dict(out=str(out),receipt=reference(out/"receipt.json"),nonzero_direction_required=False,gate_crossings=window)))


if __name__=="__main__":main()
