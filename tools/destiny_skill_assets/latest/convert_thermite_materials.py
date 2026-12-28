"""Convert the exact new Thermite material stages with the accepted lowerer.

Stage presence comes from actual material Shader members. Known Solar source
data is reused separately; this emits no replacement texture or runtime effect.
"""
import argparse
import copy
from pathlib import Path

import prepare_solar_grenade_field_owner as base
import solar_particle_dxbc_source as dxbc
from stage_solar_grenade_light_compute import source_tfx
from stage_solar_grenade_full_raster import state_selection
from stage_solar_mc_source_assets import normalize_register_abi


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--materials", type=Path, required=True)
    parser.add_argument("--bits", type=Path, required=True)
    parser.add_argument("--out", type=Path, required=True)
    parser.add_argument("--item", type=int, default=3969294337)
    args = parser.parse_args()
    if args.out.exists():
        raise FileExistsError("Fresh Thermite conversion output required")
    args.out.mkdir(parents=True)
    materials = base.read(args.materials / "materials/materials.json")
    bits = {(r["material"], r["stage"]): r for r in base.read(args.bits / "original_material_static_bits.json")}
    rows, errors = [], []
    for material in materials:
        tag = material["material"]
        for stage, declaration in material["stages"].items():
            binary = args.materials / "materials" / (tag + "_" + stage + ".bin")
            hlsl = binary.with_suffix(".hlsl")
            row = dict(material=tag, stage=stage, source_DXBC=base.ref(binary),
                       source_HLSL=base.ref(hlsl), converted=False)
            try:
                original_bits = bits[(tag, stage)]
                if original_bits["shader"] != declaration["shader"]:
                    raise ValueError("Actual shader identity differs from raw float-bit export")
                assembly = dxbc.compute.disassemble(binary.read_bytes())
                asm = args.out / (tag + "_" + stage + ".asm")
                asm.write_text(assembly, encoding="utf8")
                body, abi = dxbc.lower(assembly, stage, hlsl.read_text(encoding="utf-8-sig"))
                abi = normalize_register_abi(abi)
                wrapper = dxbc.source_canvas_wrapper(body, abi, stage)
                body_path = args.out / (tag + "_" + stage + "_body.glsl")
                wrapper_path = args.out / (tag + "_" + stage + ".glsl")
                body_path.write_text(body, encoding="utf8")
                wrapper_path.write_text(wrapper, encoding="utf8")
                original = copy.deepcopy(declaration)
                original["cbuffer_u32"] = original_bits["cbuffer_u32"]
                original["tfx_constants_u32"] = original_bits["tfx_constants_u32"]
                row.update(converted=True, original_disassembly=base.ref(asm), translated_body=base.ref(body_path),
                    wrapper=base.ref(wrapper_path), ABI=abi, TFX=source_tfx(declaration), material_stage=original,
                    original_metadata=dict(render_states=material["render_states"],
                        original_state_selectors=state_selection(material["render_states"]["raw"])),
                    original_static_bits=original_bits)
            except Exception as error:
                row["error"] = f"{type(error).__name__}: {error}"
                errors.append(dict(material=tag, stage=stage, error=row["error"]))
            rows.append(row)
    base.save(args.out / "stages.json", dict(item=args.item, format=1, rows=rows,
        tool=base.ref(__file__), shared_lowerer=base.ref(dxbc.__file__), material_export=base.ref(args.materials / "materials/materials.json"),
        stage_count=len(rows), converted=sum(r["converted"] for r in rows), errors=errors,
        arithmetic_from_original_DXBC=True, runtime_admitted=False, visual_acceptance_passed=False))
    print(dict(stages=len(rows), converted=sum(r["converted"] for r in rows), errors=errors))
    if errors:
        raise SystemExit(1)


if __name__ == "__main__":
    main()
