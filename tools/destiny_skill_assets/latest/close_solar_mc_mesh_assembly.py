"""Pin source-only MC owned mesh/Work5/hand assembly and literal base cutouts.

Reads retained data/source text only. No Java, shader, source expression, VM,
native library, graphics API or game is compiled/executed.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse, hashlib, json, re, shutil, struct
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')

def pin(path):
    path=_project_path(Path(path));b=path.read_bytes()
    return dict(path=str(path.resolve()),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())

def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args()
    if a.out.exists():raise FileExistsError('Fresh source receipt required')
    a.out.mkdir(parents=True);(a.out/'source').mkdir()
    java=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod');render=java/'client/render'
    pins=(render/'NativeSolarSourceAssetPins.java').read_text()
    location=re.search(r'CATALOG="destiny2mod:([^"]+)"',pins).group(1)
    catalog_path=_project_path(ROOT/'src/main/resources/assets/destiny2mod'/location)
    catalog=json.loads(catalog_path.read_text());stages={(x['material'],x['stage']):x for x in catalog['stages']}
    claims=[]
    for tag,rows in [('80C32A9B',[1,3]),('80C33394',[4]),('80C3339A',[4])]:
        stage=stages[tag,'Pixel'];outputs=stage['TFX']['outputs']
        if sorted(map(int,outputs))!=rows:raise ValueError('Base material output set changed')
        cbuffer=stage['material_stage']['cbuffer']
        source=_project_path(ROOT/'src/main/resources/assets'/stage['wrapper']['resource'].replace(':','/',1))
        text=source.read_text()
        if tag=='80C32A9B':
            if cbuffer[4]!=[0.,0.,0.,0.] or 'C_cb0[4]' not in text or 'discard' not in text:raise ValueError('Original alpha cutout changed')
            reason='PS first alpha-epsilon branch uses authored row4.w=0; TFX writes only1/3; source fragment discards.'
        else:
            if cbuffer[2][0]!=0 or cbuffer[3][0]!=0.5 or 'discard' not in text:raise ValueError('Original cutoff changed')
            reason='PS final cutoff compares authored row2.x=0 against row3.x=.5 after only row4 TFX; source fragment discards.'
        claims.append(dict(material=tag,source_wrapper=pin(source),original_CBuffer=cbuffer,TFX_outputs=outputs,
                           TFX_inputs=stage['TFX']['inputs'],actual_literal_cutout=reason,
                           per_instance_material44_or_object_input=False))
    entities_path=_project_path(ROOT/'src/main/resources/assets'/catalog['scene']['modelEntities']['resource'].replace(':','/',1))
    entities=json.loads(entities_path.read_text())['entities'];model_rows=[]
    for e in entities:
        path=_project_path(ROOT/'src/main/resources/assets'/catalog['models'][e['model']]['resource'].replace(':','/',1))
        model=json.loads(path.read_text())
        if e['source_rotation_offset']!=[0.,0.,0.,1.] or e['source_translation_offset']!=[0.,0.,0.,0.]:raise ValueError('Owned mesh offset adapter needs actual transform')
        parts=[x for mesh in model['meshes'] for x in mesh['parts']]
        model_rows.append(dict(entity=e,model=pin(path),original_parts=parts,
                               MC_LOD_policy='Authored highest detail names ending0; other source parts retained, not simultaneous duplicate draws',
                               original_stage23='Original single bone index stream uploaded as typed R32UI; no new simulated skin resource'))
    data=_project_path(ROOT/'src/main/resources/assets/destiny2mod'/location.rsplit('/',1)[0]/'model/buffer')
    vb=(data/'80C37285.bin').read_bytes();w=sorted({struct.unpack_from('<h',vb,p+6)[0] for p in range(0,len(vb),24)})
    if w!=[0] or (data/'80C3A649.bin').read_bytes()!=bytes.fromhex('ffffffff'):raise ValueError('Actual one-bone source layout changed')
    names=['NativeSolarMcMeshRenderer.java','NativeSolarMcMeshCapture.java','NativeSolarMcModelOverrides.java',
           'NativeSolarMcFrame.java','NativeSolarMcScreenCameraSettings.java','NativeSolarOwnedWorkFactory.java',
           'NativeSolarGrenadeFactory.java','NativeSolarMcSequenceScene.java','NativeSolarMcComponentEffects.java',
           'NativeSolarMcSockets.java','NativeSolarMcCameraFeedback.java','NativeSolarObjectChannels.java','GuardianPoseSockets.java','NativeSolarGrenadeOwner.java']
    sources=[render/x for x in names]+[render/'armor/GuardianSocketLayer.java',render/'armor/NativeGuardianFirstPersonRenderer.java',
       java/'mixin/client/NativeSolarPlayerHandCaptureMixin.java',java/'mixin/client/NativeSolarFinishFrameMixin.java',
       java/'mixin/client/NativeSolarCameraAccess.java',java/'network/SolarGrenadeLifecyclePacket.java',
       java/'ability/NativeSolarGrenadeEvents.java',_project_path(ROOT/'src/main/resources/destiny2mod.mixins.json'),
       _project_path(ROOT/'src/gameTest/java/com/atlanticpho/destiny2mod/client/render/NativeSolarGrenadeFullClientHarness.java'),
       _project_path(ROOT/'src/gameTest/java/com/atlanticpho/destiny2mod/gametest/SolarGrenadeFullFixture.java')]
    snapshots=[]
    for i,p in enumerate(sources):
        q=a.out/'source'/f'{i:02d}_{p.name}';shutil.copyfile(p,q);snapshots.append(dict(current=pin(p),snapshot=pin(q)))
    binding=EV/'solar_grenade_full_source_closure_run1/material_binding_order_closure_run1/report.json'
    report=dict(item=2216698406,tool=pin(__file__),catalog=pin(catalog_path),model_entities=pin(entities_path),
       models=model_rows,base_material_literal_cutouts=claims,native_material_binding=pin(binding),
       bounded_material_rule='D76BE0→D76590 copies this material default rows then its TFX writes; base shaders have no44/object input.3434E0 Work5 selects separate additionalA6F1, never mutates baseCB0. Preserve authored cutout; do not force alpha/cutoff1.',
       single_bone=dict(vertex_position_w_values=w,skin_source=pin(data/'80C3A649.bin'),palette='Only bone0 can be selected by actual vertexW0;3affine rows from actual MC owner pose; unused declared rows not consumed'),
       source_work5=dict(resource='80C3A6F6',mask8='00000080',maskC='00000000',additional10_stage7=0,
         selected_material='80C3A6F1',other_four_materials='Retained declared candidates, not active passes for these three profiles',
         provider44='Actual3434E0 block+0 age/+4 strength, not A7A6 default vec4.x; all owned90/D8 envelope times0,source50 constant1 retained',
         object_channels='Same actual sequence19107B0, naked hash provider names,last duplicate wins,52742D caller miss zero'),
       MC_adaptations=['Same cast Registry/pose/clock/source-space; MC external player posed surface explicitly supplies model provider',
         'Highest-detail authored LOD; retained original primitive type/count/index offset and ushort restart',
         'Original3339A VS t2.Load(0) is host subviewport transform; actual full viewport=(0,0,1,1)',
         'Opaque source33394 three outputs +3339A coverage update MC scene/normal/surface; retained source light raster follows',
         'World7/9/TP Work5 first; real hand vertices captured without altering accepted arms; renderLevel tail uses actual hand projection/depth then source screen pass',
         'D497 motion policy10outputpixels/10source taps,half-frame shutter,actual viewport center/range; originalhistory/dt/radialstrength kept',
         'D448 falloff starts0/full viewport-boundary ray; these host settings enable blur, preserve source9taps/step lengths/LUTstrength'],
       lifecycle_static_review=['Only accepted server cast after payment emits CAST; release hook after actual projectile publication; FIELD hook before impact projectile removal',
         'Stop-before-start terminal ledger; latest phase deadline determines snapshot liveness; expired FIELD is never revived by laterCAST_END',
         'Factory copies primary95B99 as soon as RELEASE metadata exists, before Entity tracking; CAST_END scope release waits for that copy in same tick',
         'FIELD pending95B99 copy precedes projectile graph/scope release in same tick; all scope releases precede sequence frame/draw',
         'B11F nested2EA3 advances per actual component eachMCtick; its boolean never causes unconditional retire, source removeOriginalActor owns termination',
         'AD9E independent lifetime retains its exact source inputs; normal action completion preserves already released field/projectile',
         'External pose revision advances only on actual position/direction changes; allsame source IDs and cast-private allocations retained'],
       static_API_inputs=[pin(_project_path(ROOT/'build/moddev/artifacts/neoforge-21.1.233-sources.jar'))],
       prepared_complete_skill_harness=dict(caster_run='nativeSolarGrenadeFullClient',observer_run='nativeSolarGrenadeFullObserver',
          sourceSet='gameTest',normal_request='NetworkHandler.sendToServer(new AbilityRequestPacket(1))',
          LAN='VanillaIntegratedServer.publishServer(SURVIVAL,false,25596); wait for real observer ready',
          minimum_scenarios=['FP cast/throw/floor collision/100tickfield/retirement','TP cast/throw/wall collision/100tickfield/retirement','Observer two actual remote full flows'],
          evidence='RenderFrameEvent.Post actual PNG +clientJSONL+actual server projectile/payment log',
          not_run=True,admission_override=False,old_NativeGrenadeSmoke_used=False,
          world_prepared=False,expanded_scenarios='Cancellation/late-join/death/reload/daynight cases remain explicit prepared checklist, not claimed covered by minimum harness'),
       implementation_snapshots=snapshots,source_only=True,Java_compiled=False,source_expression_executed=False,
       native_or_VM_executed=False,GL_MC_run=False,runtime_admitted=False,whole_skill_test_allowed=False,
       whole_skill_runtime_complete=False)
    path=a.out/'report.json';path.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n')
    print(json.dumps(pin(path)))
if __name__=='__main__':main()
