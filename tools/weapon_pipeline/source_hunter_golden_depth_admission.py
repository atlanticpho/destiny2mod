"""Prove Golden's selected draw parts versus the crashing generic prewarm scope."""
import hashlib
import json
from pathlib import Path
import sys
import zipfile

ROOT=Path(__file__).resolve().parents[2]
WORK=ROOT.parent/'destiny2mod-workspace/research/runs/hunter-skills-20261022'
sys.path.insert(0,str(ROOT/'tools'))
from artifact_store import ArtifactStore


def digest(raw):
    return hashlib.sha256(raw).hexdigest()


def pin(path):
    path=Path(path)
    with path.open('rb')as f:
        sha=hashlib.file_digest(f,'sha256').hexdigest()
    return dict(path=str(path),sha256=sha,bytes=path.stat().st_size)


def main():
    client=ROOT.parent/'destiny2mod-workspace/validation/runs/renegades-client-feedback-batch-20261021-r10'
    jar=client/'mods/destiny2mod-1.0.0.jar'
    crash=client/'crash-reports/crash-2026-10-22_21.59.46-client.txt'
    java=ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarMcMeshRenderer.java'
    target=WORK/'patches/golden-depth-admission1/golden-part-proof.json'
    store=ArtifactStore();store.depend_on([jar,crash,WORK/'patches/presentation-tp1/receipt.json'])
    token=store.reserve('hunter-golden-depth-proof',[target]);target.parent.mkdir(parents=True,exist_ok=True)
    before=jar.stat();jar_pin=pin(jar)
    crash_text=crash.read_text(encoding='utf-8')
    assert 'Unexpected source depth-only model pass' in crash_text
    assert 'loadModel(NativeSolarMcMeshRenderer.java:459)' in crash_text
    source=java.read_bytes().decode('utf-8')
    functions={}
    for name,needle in {
        'heldGoldenSource':'int heldGoldenSource(',
        'selected_material_set':'Set<String> admitted=inputs.keySet().containsAll',
        'sourceModel_load_before_part_filter':'loadModel(modelTag);var model=models.get(modelTag);',
        'sourceModel_admitted_filter':'if(admitted!=null&&!admitted.contains(part.get("material").getAsString()))continue;',
        'sourceModel_actual_pass':'int submittedStage=transparent?7:0;',
        'loadModel':'private void loadModel(String tag)',
        'loadModel_tag_cache':'if(models.containsKey(tag))return;',
        'loadModel_L0_non23':'if(!row.get("lod").getAsString().endsWith("0")||row.get("render_stage").getAsInt()==23)continue;',
        'loadModel_maul_only_scope':'if(tag.equals("80C3B392")',
        'loadModel_auxiliary9_skip':'if(row.get("render_stage").getAsInt()==9&&!assets.hasStage(material,"Pixel"))continue;',
        'loadModel_missing_pixel_guard':'throw new IllegalArgumentException("Unexpected source depth-only model pass");'
    }.items():
        assert needle in source
        functions[name]=dict(line=source[:source.index(needle)].count('\n')+1,anchor=needle)
    prefix='assets/destiny2mod/native_skills/hunter_golden/source_run1/'
    with zipfile.ZipFile(jar)as z:
        catalog_bytes=z.read(prefix+'catalog.json');catalog=json.loads(catalog_bytes)
        model_bytes=z.read(prefix+'model/80c3342c.json');model=json.loads(model_bytes)
        assert digest(model_bytes)==catalog['models']['80C3342C']['sha256']
        assert (ROOT/'src/main/resources'/prefix/'model/80c3342c.json').read_bytes()==model_bytes
        assert (ROOT/'src/main/resources'/prefix/'catalog.json').read_bytes()==catalog_bytes
        model_raw=z.read('assets/destiny2mod/'+model['source']['resource'].split(':',1)[1])
        assert digest(model_raw)==model['source']['sha256']
        catalog_names=[n for n in z.namelist()if n.startswith('assets/destiny2mod/native_skills/')and n.endswith('/catalog.json')]
        stages={}
        catalog_pins=[]
        for name in catalog_names:
            raw=z.read(name);data=json.loads(raw);catalog_pins.append(dict(resource=name,sha256=digest(raw),bytes=len(raw)))
            for row in data.get('stages',[]):
                stages.setdefault((row['material'],row['stage']),[]).append(name)
        rows=[]
        allowed={'80C33417','80C3341F','80C33424','80C33426'}
        base={'80C33417','80C3341F','80C33424'}
        for mi,mesh in enumerate(model['meshes']):
            for pi,p in enumerate(mesh['parts']):
                material=p['material'];stage=p['render_stage'];lod0=p['lod'].endswith('0')
                eligible=lod0 and stage!=23
                ps=stages.get((material,'Pixel'),[]);vs=stages.get((material,'Vertex'),[])
                selected=lod0 and stage in (0,7)and material in allowed
                selected_without26=lod0 and stage in (0,7)and material in base
                if not eligible:
                    prewarm='skip_nonLOD0_or_stage23'
                elif stage==9 and not ps:
                    prewarm='skip_auxiliary9_without_packaged_Pixel'
                elif ps:
                    prewarm='loadMaterial'
                elif stage in (3,12):
                    prewarm='allow_no_Pixel_for_3_or_12_then_bounds_check'
                else:
                    prewarm='THROW_Unexpected_source_depth_only_model_pass'
                if not lod0:
                    reason='Other retained source LOD; neither existing prewarm nor Golden sourceModel draw selects it.'
                elif stage==23:
                    reason='Existing generic loader explicitly excludes stage23, and Golden admits only0/7.'
                elif material not in allowed:
                    reason='Not in the actual Golden consumer admitted-material set; additionalMaterials=Map.of(), so no override requests it.'
                elif stage not in (0,7):
                    reason='No actual Golden opaque0/transparent7 consumer for this authored stage.'
                elif material=='80C33426':
                    reason='Actual selected own transparent pass only when all four required object publishers exist; otherwise explicitly gated.'
                else:
                    reason='Actual Golden opaque0/transparent7 consumer admits this source part independently of33426.'
                rows.append(dict(mesh=mi,json_pointer=f'/meshes/{mi}/parts/{pi}',part=p['part'],lod=p['lod'],render_stage=stage,
                    material=material,index_offset=p['index_offset'],index_count=p['index_count'],primitive=p['primitive_type'],
                    variant_shader_index=p['variant_shader_index'],index_byte_offset=2*p['index_offset'],
                    packaged_Pixel_catalogs=ps,packaged_Vertex_catalogs=vs,
                    existing_loadModel_eligible=eligible,existing_prewarm_decision_if_reached=prewarm,
                    selected_by_actual_Golden_consumer=selected,selected_without_33426_publishers=selected_without26,
                    selection_or_exclusion_proof=reason))
    after=jar.stat();assert (before.st_size,before.st_mtime_ns)==(after.st_size,after.st_mtime_ns)
    visible=[r for r in rows if r['existing_loadModel_eligible']]
    throws=[r for r in visible if r['existing_prewarm_decision_if_reached'].startswith('THROW')]
    assert [r['part']for r in throws]==[16,32]
    selected=[r for r in rows if r['selected_by_actual_Golden_consumer']]
    assert [r['part']for r in selected]==[0,4,17,21,25,28]
    assert all(r['packaged_Pixel_catalogs']and r['packaged_Vertex_catalogs']for r in selected)
    report=dict(schema=1,result='EXACT_UNSELECTED_PREWARM_CAUSE_PROVEN',crash=pin(crash),installed_jar=jar_pin,
        installed_resources_match_current=True,renderer_source=pin(java),function_anchors=functions,
        packaged_catalogs_checked=catalog_pins,
        source_model=dict(resource=prefix+'model/80c3342c.json',sha256=digest(model_bytes),
            raw_resource=model['source'],raw_sha256=digest(model_raw)),
        counts=dict(all_parts=len(rows),LOD0=sum(r['lod'].endswith('0')for r in rows),LOD0_non23=len(visible),
            selected_with_33426=len(selected),selected_without_33426=sum(r['selected_without_33426_publishers']for r in rows)),
        actual_first_culprit=throws[0],next_culprit_if_only_first_is_skipped=throws[1],
        LOD0_non23_parts=visible,all_original_parts=rows,
        declared_Golden_consumer=dict(opaque_stage=0,transparent_stage=7,additional_materials={},
            admitted_materials_all4=sorted(allowed),admitted_without_four_publishers=sorted(base),
            selected_part_indices_all4=[r['part']for r in selected],selected_part_indices_without_33426=[r['part']for r in rows if r['selected_without_33426_publishers']]),
        cause='loadModel is called before sourceModel applies its Golden admitted-material predicate. Generic prewarm includes every lod.endsWith0 nonstage23 part, including unselected Stickers0 part16 and unselected stage8 part32. Both lack packaged Pixel and hit the unchanged generic guard.',
        native_semantic_boundary='The exception text is not source proof that parts16/32 are depth-only. This audit proves only their authored stages/LODs/materials/index ranges and their exclusion from the actual Golden main-view consumer. It does not relabel or silently discard original native passes.',
        minimal_fix_contract='Limit Golden prewarming/admission/cache to the proven selected consumer scope; preserve the original model/all84 parts/buffers, existing other-family guards, and rejection when an actually selected material lacks Pixel. Tag-only cache must not let an unproved generic consumer inherit a previously narrowed admission result.',
        previous_presentation_tp_proof_boundary='The earlier numerical/palette and selected-three-material checks remain scoped to the selected six main-view parts. They did not prove the generic all-LOD0 prewarm admission and must not be cited as covering this crash.',
        source_extracted=False,production_code_modified=False,client_started=False,jar_built=False)
    target.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf-8');store.complete(token)
    print(json.dumps(dict(result=report['result'],receipt=str(target),jar_sha256=jar_pin['sha256'],counts=report['counts'],first_culprit=16,next_culprit=32)))


if __name__=='__main__':
    main()
