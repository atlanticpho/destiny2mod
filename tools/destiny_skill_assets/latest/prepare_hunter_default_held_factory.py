"""Fresh source-selected default held factory verifier/stager.

Authoring inputs are the preserved, individually pinned research scripts/raw
resources listed below. They execute fresh native reader/source checks. This
entry never launches the game or Gradle and never writes production resources.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse,hashlib,importlib.util,json,sys
sys.dont_write_bytecode=True
ROOT=_project_path(Path(__file__)).resolve().parents[3]
RESEARCH=_project_path(Path("E:/A2/solar_hunter_knife_20261018_fp_run1/factory_followup_20261018_run2"))
FROZEN_SCRIPTS={'prepare_selected_default_held.py': 'bab37c975d89f683960aee6ad5e54314f42e5a663b8d25205cc48575368e3fa4', 'prepare_fp_held_candidate.py': '2fcfb737c2d0291b272e6b44f30d689094f510cf873d9b4a9a370b31ec7e6d11', 'verify_typed_knife_factory.py': 'ca3fcfb127fad758c992e92df3182494ada718299c641942571b1659663526dc', 'verify_knife_live_creation_inputs.py': 'b120086e8c53744e0de8b7d1c2ddc0d86d865011e920fcfe29ad86604ece562b', 'verify_guardian_2c3e_direct.py': 'f3efef59a04aff3d57f265da96d3c3fd2b518e28e3e7cfbf01249a1078a91183', 'verify_embedded_factory_layout.py': 'b5c8277282c8d80fdb16716a34fe542ae88838ddc4a0f1275c5c1f7e5f80f997', 'prepare_fp_skeleton_factory.py': '09c9b61acc601b50e36811a83bbc60de42f6d1c4f54a1d00db99511eae58a58d'}
def produce_source1():
    sys.dont_write_bytecode=True
    for name,digest in FROZEN_SCRIPTS.items():
        if hashlib.sha256((RESEARCH/name).read_bytes()).hexdigest()!=digest:raise ValueError("Changed actual factory authoring source: "+name)
    sys.path.insert(0,str(RESEARCH))
    spec=importlib.util.spec_from_file_location("selected_hunter_held_factory_authoring",RESEARCH/"prepare_selected_default_held.py")
    module=importlib.util.module_from_spec(spec);spec.loader.exec_module(module)
    return module.build()
def produce():
    from prepare_hunter_default_fp_locator import build
    files,manifest,pin=build(produce_source1())
    # source2 was actually run and falsified as a final placement: its raw
    # primary23 data and real factory argument remain historical evidence.
    # Only metadata changes; retain every source2 and source1 byte.
    old_name='native_skills/hunter_default_held_factory/source_run2/catalog.json'
    old=files[old_name]
    if hashlib.sha256(old).hexdigest()!='deeeb64111c1ea8add9b0e6e21cee4af72e3815e6644bde8f69c45be29285487':
        raise ValueError('Changed historical raw FP23 placement candidate')
    catalog=json.loads(old)
    locator=json.loads(files['native_skills/hunter_default_held_factory/source_run2/parameters/fp_locator_bridge.json'])
    locator.update(final_live_FP_pose_composition_recovered=False,primary_curve_runtime_placement_admitted=False,
        required_live_input='FINAL_FP23_AFTER_NATIVE_COMPOSITION',
        current_placement='EXISTING_EXPLICIT_MC_PALM_WITH_OWN_GRIP',
        development_falsification='source-fp23-light-run1 actual age3.32 showed an own-grip/MC-palm gap; source primary23 itself is displaced. Raw primary is not admitted as final live FP pose. No visual offset is guessed.')
    enc=lambda d:(json.dumps(d,indent=2,ensure_ascii=False)+'\n').encode('utf8')
    desc=lambda name,b:dict(resource='destiny2mod:'+name,bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
    scope='native_skills/hunter_default_held_factory/source_run3'
    name=scope+'/parameters/fp_locator_bridge.json';payload=enc(locator);files[name]=payload
    catalog['parameters']['hunter_default_fp_locator']=desc(name,payload)
    catalog['source_run3']=dict(frozen_source2_catalog=desc(old_name,old),
        final_live_FP_pose_composition_recovered=False,primary_curve_runtime_placement_admitted=False,
        source_visual_payloads_unchanged=True,existing_MC_palm_placement_retained=True)
    catalog['scope']='Original basic held actor/material stay admitted. Original factory index23 and primary pose are extracted; final live FP23 composition is unknown. Raw primary placement is withheld and the existing explicit MC palm host is retained.'
    name=scope+'/catalog.json';payload=enc(catalog);files[name]=payload
    manifest['current_catalog']=desc(name,payload)
    return files,manifest,pin

def main():
    ap=argparse.ArgumentParser();ap.add_argument("--verify",action="store_true");ap.add_argument("--stage",type=Path);a=ap.parse_args()
    if bool(a.verify)==bool(a.stage):ap.error("Choose exactly --verify (production read-only) or --stage PRIVATE_DIRECTORY")
    files,manifest,_=produce()
    target=_project_path(ROOT/"src/main/resources/assets/destiny2mod")if a.verify else a.stage
    for name,data in files.items():
        p=target/name
        if a.verify:
            if p.read_bytes()!=data:raise ValueError("Current source byte mismatch: "+name)
        else:p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(data)
    if a.verify:
        family=target/"native_skills/hunter_default_held_factory"
        actual={p.relative_to(target).as_posix()for p in family.rglob("*")if p.is_file()}
        if actual!=set(files):raise ValueError("Actual physical family names differ, including casing: "+str(actual^set(files)))
        p=_project_path(ROOT/"src/main/java/com/atlanticpho/destiny2mod/client/render/NativeHunterDefaultHeldFactorySourceAssetPins.java")
        if manifest["current_catalog"]["sha256"]not in p.read_text():raise ValueError("Current held factory pin differs")
        display=json.loads((_project_path(ROOT/'src/main/resources/data/destiny2mod/native_hunter_solar_knife_held_display.json')).read_bytes())
        if display['selected_basic_held_actor_factory']['source_catalog']!=manifest['current_catalog']:
            raise ValueError('Actual held-display selected catalog link is stale')
    print(json.dumps({"status":"PASS","actual_original_source_readers_checked":True,"catalog_sha256":manifest["current_catalog"]["sha256"],"physical_files":len(files),"native_FP_locator_argument_recovered":True,"native_engine_property_record_registration_recovered":False,"client_run":False}))
if __name__=="__main__":main()
