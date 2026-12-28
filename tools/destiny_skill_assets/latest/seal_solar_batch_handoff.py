"""Freeze current Solar converter handoff, without running more validation."""
from pathlib import Path
import json
from export_solar_batch_materials import EV,read,save,text,ref,copy


def main():
    out=EV/'solar_batch_handoff_run1'
    if out.exists():raise ValueError('Never overwrite handoff')
    out.mkdir(parents=True)
    folders={
      'raster_base':EV/'solar_element_materials_run1',
      'raster_corrections':EV/'solar_element_materials_repairs_run1',
      'raster_report':EV/'solar_element_materials_report_run1',
      'prop_raster':EV/'solar_batch_materials_run1',
      'cpu_all':EV/'solar_element_cpu_programs_run3',
      'cpu_closed':EV/'solar_closed_cpu_streams_run1/output_run2',
      'cpu_prop_closed':EV/'solar_prop_closed_cpu_streams_run1/output_run3',
      'tfx_and_wrappers':EV/'solar_tfx_bindings_prop_run2',
      'mc_parameters':EV/'solar_mc_adapters_prop_run3',
      'mc_scene_adapters':EV/'solar_mc_scene_adapters_run4',
      'java_parameter_fixtures':EV/'solar_tfx_handoff_run1',
    }
    receipts={}
    for name,folder in folders.items():
        files=[ref(p)for p in [folder/'batch_receipt.json',folder/'receipt.json',folder/'summary.json',folder/'index.json',folder/'overlay_index.json',folder/'mc_publication_index.json',folder/'tfx_index.json']if p.exists()]
        receipts[name]=dict(path=str(folder),evidence=files)
    summary=dict(source_version='245048.26.10.05.2202.v500_live.main',datasets=receipts,
        unique_raster_materials_in_union=251,raster_materials_item_owned=238,prop_raster_materials=19,shared_between_item_and_prop=6,
        original_item_mips=612,original_item_texture_tags=75,original_prop_mips=171,original_prop_texture_tags=19,generated_mips=0,
        item_raster_stages_syntax_compiled=476,prop_raster_stages_syntax_compiled=38,
        item_cpu_programs_decoded_and_GLSL_compiled=265,cpu_new_opcode_count=7,
        cpu_run3_validation='Actual fresh syntax compile265 / reused0: corrected unused global indexedRandom helper constant changed bytes for old224. Preserved detailed helper_drift_note; no extra replay.',
        TFX_total_stages=502,TFX_AST_structurally_decoded=497,TFX_opaque_resource_binding_stages=18,TFX_unknown_math_stages=5,
        MC_original_wrapper_materials=66,MC_scene_adapter_color_materials=31,MC_scene_adapters_requiring_real_depth=29,MC_scene_adapters_without_depth=['80C32454','80C3249B'],
        MC_parameter_materials_computable=46,MC_parameter_program_material_pairs_computable=61,MC_parameter_pairs_requiring_Fog_or_RigidModel=23,
        java_parameter_fixture_cases=4,
        MC_source_adapters={'Generic26/0.Y':'MC layer visibility1, shader-active lane only; actual source semantic not recovered',
             'Particle27/77':'MC layer visibility1, explicit',
             'Particle27/71':'MC single-birth fade control0, preserves source threshold and gate formula',
             'OtherGeneric':'source CPU bank5 same-index valid live lane mapping where needed; source engine ABI not claimed',
             't20_t21':'MC optional visibility disabled mathematically as external-provider adaptation; no generated white texture and no native texture substitution',
             't10':'real current MC depth required; original source linearization and soft-particle arithmetic retained'},
        no_new_MC_runs_by_this_worker=True,no_production_files_changed_by_this_worker=True,complete_solar_element=False,
        remaining=['Native TFX0x1F5 stages','Native TFX0x5718 opaque resource bindings','Compute113 shader execution/ABI','Original emitter birth/rate/native phase not restored by CPU curve samples',
             'Native actual branch selection not proved by configured item wrapper ownership','MC runtime/gameplay/event integration and in-game acceptance owned by root','Source model/view/exposure/ambient/fog adapter providers must remain explicit',
             'Signed/MRT output roles and compositor admission separate from source color layers'])
    save(out/'handoff.json',summary)
    text(out/'README.md','''# Solar native converter handoff

Source game: **245048.26.10.05.2202.v500_live.main**. Frozen package/source receipts are linked in `handoff.json`. Catalog naming version244213 is separate evidence and never relabels game245048.

Final interfaces:

- `solar_tfx_bindings_prop_run2/mc_wrappers/<MAT>/publication_profile.json`: `registerArrays`, full native VS/PS inline shader wrappers, original sampler-to-shader slot mapping and original mip references. `Position.x` carries native corner IDs0,1,2,3. `V_inputs[n]` carries source CPU bank1 register n. Missing shader-read lanes fail; explicitly dead padding is not a valid source value.
- `solar_mc_adapters_prop_run3/materials/<MAT>/adapter_profile.json`: static native CB rows, shader-active output expressions, actual read masks, explicit MC provider table. Python `bind_live(profile,sample,explicitInputs,visibility)` returns complete upload-ready float arrays. Unread dynamic lanes retain original static rows.
- `solar_mc_scene_adapters_run4/materials/<MAT>/scene_adapter_profile.json`: native RGB zero-alpha single-target alpha/ONE blend subset. MC optional visibility is explicitly disabled via scalar/provider functions, preserving the remaining original shader arithmetic. No generated white texture is exported. 29/31 require a real MC depth provider; only80C32454 and80C3249B do not. These two are native Titan barricade owner candidates, not generic Solar fire.
- `solar_tfx_handoff_run1/tfx_uniform_fixtures.json`: four small Java parity fixtures covering Generic, Particle visibility, merge/global fog, rigid matrix, and extra valid CPU Generic1. Single CPU fixture batch; no extra GPU/MC run.
- `solar_tfx_handoff_run1/native_output_encoding_groups.json`: exact native output assignments, source shader identities, native blend/targets, actual scene consumption fragments. Positive/negative RGBA or signed RG outputs must be composited as encoded data; zero source alpha does not imply a dead layer under ONE blending.

The initial `solar_tfx_bindings_run1`/`run2` and `solar_mc_scene_adapters_run1` are incomplete preserved attempts. They are superseded by final directories above. They are not runtime delivery. Later wrapper batches reused byte-identical successful links. No original raw resource, old VFX research, user BB, skeleton, animation, production Java, or Minecraft instance was changed by this worker. All acceptance and unresolved boundaries remain separate.
''')
    tools=['export_solar_batch_materials.py','repair_solar_material_stage.py','compile_solar_cpu_programs.py','solar_cpu_opcode_decoder.py','solar_tfx_bindings.py','export_solar_tfx_bindings.py','export_solar_mc_adapters.py','export_solar_tfx_fixtures.py','export_solar_mc_scene_adapters.py','seal_solar_batch_handoff.py']
    paths=[]
    for name in tools:
        source=Path(__file__).parent/name;copy(source,out/'tools'/name);paths.append(ref(out/'tools'/name))
    save(out/'tool_index.json',paths)
    manifest=[dict(file=str(p.relative_to(out)).replace('\\','/'),**{k:v for k,v in ref(p).items()if k!='path'})for p in out.rglob('*')if p.is_file()]
    save(out/'manifest.json',manifest)
    print(json.dumps(dict(handoff=ref(out/'handoff.json'),manifest=ref(out/'manifest.json'))))


if __name__=='__main__':main()
