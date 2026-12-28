"""Adapt the existing verified package guard for the two new source layers.

Preparation only. Does not freeze production, back up a JAR, build, or install.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import hashlib
import json

ROOT=_project_path(Path(__file__)).resolve().parents[3]
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')


def replace_once(text,old,new):
    if text.count(old)!=1:raise ValueError('Package guard context changed: '+old[:90])
    return text.replace(old,new,1)


def main():
    previous=EV/'ribbon_package_run1';out=EV/'silence_package_run1';out.mkdir(exist_ok=False)
    source=previous/'package_guard.py';text=source.read_text(encoding='utf8')
    text=replace_once(text,'RIBBON_PUBLICATION = OUT.parent / "ribbon_publish_run2/publication_receipt.json"',
        'RIBBON_PUBLICATION = OUT.parent / "ribbon_publish_run2/publication_receipt.json"\nSILENCE_PUBLICATION = OUT.parent / "silence_publish_run1/publication_receipt.json"')
    text=replace_once(text,'QA_STAGE_ROOTS.append(RIBBON_QA_STAGE_ROOT)',
        'QA_STAGE_ROOTS.append(RIBBON_QA_STAGE_ROOT)\nSILENCE_QA_STAGE_ROOT = OUT.parent / "silence_client_stage_run1/java"\nQA_STAGE_ROOTS.append(SILENCE_QA_STAGE_ROOT)')
    text=replace_once(text,'    "client/render/NativeShieldThrowTrailEffect.java",',
        '    "client/render/NativeShieldThrowTrailEffect.java",\n    "client/render/NativeSilenceSquallEffect.java", "client/render/NativeSkillSceneDepth.java",')
    text=replace_once(text,'    files.update(ribbon_files)\n', '''    files.update(ribbon_files)
    silence_publication = load(SILENCE_PUBLICATION)
    if silence_publication.get("installed") is not True or len(silence_publication["files"]) != 41:
        raise ValueError("Expected installed two-source-layer publication")
    for row in silence_publication["files"]:
        target = RES / row["resource"]
        actual = file_ref(target)
        if actual["sha256"] != row["sha256"] or actual["bytes"] != row["bytes"]:
            raise ValueError("Original Silence resource changed: " + row["resource"])
        files.add(target)
    for name, particle, program, material in [("smoke", "80C31E9E", "80C31E99", "80C31E9B"), ("radial", "80C31EB2", "80C31EAC", "80C31EB1")]:
        profile = load(ASSETS / ("native_skills/vfx/silence_source_" + name + ".json"))
        if (profile["inventory_hash"], profile["source_version"], profile["particle"], profile["program"], profile["material"]) != (2625980631, "245048.26.10.05.2202.v500_live.main", particle, program, material):
            raise ValueError("Original Silence identity changed")
    if not list(SILENCE_QA_STAGE_ROOT.rglob("*.java")):
        raise ValueError("Silence isolated client stage must exist before production freeze")
''')
    text=text.replace('PROTOCOL_VERSION\\s*=\\s*"27"','PROTOCOL_VERSION\\s*=\\s*"28"').replace('Network protocol27 must be preserved','Network protocol28 must be preserved')
    text=replace_once(text,'"network_protocol": "27",','"network_protocol": "28",\n                   "silence_source_publication": file_ref(SILENCE_PUBLICATION),\n                   "silence_source_resource_count": 41, "silence_full_native_vfx": False,')
    text=replace_once(text,'"resource_scope": "Unchanged previous524 resource pins plus5 exact source-owned ribbon resources across2 namespaces"',
        '"resource_scope": "Previous shield/skill resources plus two Silence source layers; original shared mip bytes preserved"')
    text=replace_once(text,'PREVIOUS_SKILL_PACKAGE, RIBBON_PUBLICATION]',
        'PREVIOUS_SKILL_PACKAGE, RIBBON_PUBLICATION, SILENCE_PUBLICATION]')
    text=text.replace('destiny2mod-1.0.0-shield-ribbon-review.jar','destiny2mod-1.0.0-silence-source-review.jar')
    (out/'package_guard.py').write_text(text,encoding='utf8')
    (out/'run_production_build.ps1').write_bytes((previous/'run_production_build.ps1').read_bytes())
    report=dict(schema=1,previous_guard=str(source),previous_guard_sha256=hashlib.sha256(source.read_bytes()).hexdigest(),
        current_guard_sha256=hashlib.sha256((out/'package_guard.py').read_bytes()).hexdigest(),
        protocol=28,source_frozen=False,jar_backed_up=False,gradle_started=False,installed=False,
        changes=['41-resource Silence publication closure','two new production classes','exact isolated Silence QA outers','protocol28','new review archive name'])
    (out/'preparation.json').write_text(json.dumps(report,indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(prepared=str(out),build_started=False)))


if __name__=='__main__':main()
