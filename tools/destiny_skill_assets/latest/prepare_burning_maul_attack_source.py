"""Freeze/install only the four source Maul request routes and their server-safe reader."""
from pathlib import Path
import argparse, hashlib, json, re, subprocess, sys
ROOT=Path('E:/destiny2mod-template-1.21.10')
S=Path('E:/A2/solar_burning_maul_20261018_run1/attack_entry')
DATA=Path('src/main/resources/data/destiny2mod/native_burning_maul_attacks.json')
JAVA=Path('src/main/java/com/atlanticpho/destiny2mod/ability/NativeBurningMaulAttackSource.java')
TOOL=Path('tools/destiny_skill_assets/latest/prepare_burning_maul_attack_source.py')
def sha(b):return hashlib.sha256(b).hexdigest()
def ref(p):
    p=Path(p);b=p.read_bytes();return dict(path=str(p),bytes=len(b),sha256=sha(b))
def verify_inputs():
    for script in ['verify_mode_contact_source.py','verify_requested_pose_semantics.py','prepare_requested_melee_clips.py','stage_requested_runtime_names.py']:
        r=subprocess.run([sys.executable,str(S/script),'--check'],cwd=ROOT,capture_output=True,text=True)
        if r.returncode:raise RuntimeError(r.stdout+r.stderr)
def render_contract():
    native=json.loads((S/'actual_requested_melee_contract.json').read_bytes())
    runtime=json.loads((S/'requested_runtime_actions_manifest.json').read_bytes())
    poses=json.loads((S/'requested_pose_semantics.json').read_bytes())
    contact=json.loads((S/'mode_contact_source.json').read_bytes())
    completed_receipt=ROOT.parent/'destiny2mod-workspace/research/runs/user-feedback-20261021/third_person/super_motion/maul-grip-reopen/six-action-postaux-staging/receipt.json'
    completed={c['tag']:c for c in json.loads(completed_receipt.read_bytes())['clips']}
    rows=[]
    for i,(n,r,p) in enumerate(zip(native['requests'],runtime['actions'],poses['clips'])):
        assert n['entry_action']==r['request'] and p['name'].endswith(n['clip'][-4:].lower())
        asset=Path(r['asset']['path']);assert sha(asset.read_bytes())==r['asset']['sha256']
        rows.append(dict(action=182+i,request=n['entry_action'],clip=n['clip'],duration_ticks=r['duration_ticks'],source_frames=r['source_frames'],
            source_array=n['array_field'],source_row_offset=n['row_offset'],metadata_offset=n['metadata38D8_offset'],native_kind=n['native_kind'],native_mask=n['input_mask'],
            source_context={'3':'A0697274'},source_bones=72,
            runtime_asset='guardian_animations/'+asset.name,runtime_asset_sha256=r['asset']['sha256'],
            upward_contact=i>=2,secondary=bool(i&1),source_motion='overhead_downstroke' if i&1 else 'horizontal_spin',
            kinematics={key:p[key] for key in ('horizontal_net_degrees','horizontal_range_degrees','right_hand_height_span_source_units','right_hand_peak','right_hand_minimum_after_peak')},
            original_raw=n['source'],original_primary=p['source']))
        final=completed[n['clip']]
        assert final['previous_body']['sha256']==r['asset']['sha256'] and final['body_clip']==asset.stem
        current=ROOT/'src/main/resources/assets/destiny2mod/guardian_animations'/asset.name
        assert sha(current.read_bytes())==final['staged_body']['sha256']
        rows[-1]['runtime_asset_sha256']=final['staged_body']['sha256']
        rows[-1]['completed_pose_receipt']=str(completed_receipt)
    result=dict(schema=1,inventory_hash=2747500760,source_wrapper='80C2F2E9',source_component='80C2F285',source_runtime='808036F2',
        source_definition='808036B6',source_definition_offset=3472,routes=rows,
        native_mode_binding=dict(reader='00CDC840',runtime_offset=0x1E9,selector='002A1720',cache_offset=0x87C,cache_writer='002A2A80',
            actual_query_context='component owner2C -> E0160 -> actor+60 ->644D30 ->actor+3C',
            query_name='46198775',guardian_provider='80C2FFF7',provider_runtime='80806629',
            actual_guardian_provider=contact['selected_provider'],support_contact_writer='00CE3560',substate_offset=0x180,substate_mode_offset=0x69,
            physics_reader='owner2C ->278370 ->1446E10 -> runtime2C4',actual_callers=['017DFD70->00CD9DC0->00CE0A10','006F3CB0->00CE12D0->00CE0A10'],
            support_update='state4: CE0A10->CE3560; positive source-Z contact normals ->1/2; none ->0',
            default_state1_update='CE0A10->CE59B0 includes floor classification, persistence and velocity rules; special3 also exists',
            native_zero_array=0x688,native_nonzero_array=0x698,
            proof=ref(S/'mode_contact_source.json'),actual_instructions=contact['instructions']),
        pose_evidence=dict(proof=ref(S/'requested_pose_semantics.json'),role_name_boundary=poses['node_name_boundary'],
            coordinates=poses['coordinate_policy'],original_hammer_head_marker_recovered=False,damage_time_from_motion_extrema=False),
        mc_policy=dict(input_policy='MC_PRIMARY_SPIN_SECONDARY_OVERHEAD_SLAM',contact_policy='MC_SERVER_ACCEPTED_ONGROUND',
            actor='actual paid Burning Maul caster',zero_nonzero_bridge=True,source_zero_nonzero_reader_recovered=True,
            native_mode_enum_recovered=False,native_keycode_semantics_recovered=False,native_damage_timing_recovered=False,
            native_slope_class_1_2_recovered=False,native_contact_hysteresis_recovered=False,native_special_mode3_recovered=False,
            root_875c_to_held_parent_identity_recovered=False,unknown_input_policy='NO_INVENTED_MODE_OR_PARENT_NAMED_VALUES',
            damage_boundary='This contract chooses original body requests only; independent native attack damage/FX event selection is not implied.'),
        source_manifest=ref(S/'actual_requested_melee_manifest.json'),runtime_names_manifest=ref(S/'requested_runtime_actions_manifest.json'),
        limitations=['The selected A069 context is proved for the actual held/current-actor path; no FP/TP runtime mode is invented.',
            'MC primary/secondary are an explicit host control assignment to motion-proved spin/downstroke outputs.',
            'All four original clips preserve72 solved source bone controls and original frame count. No source clip, held geometry or source scale is changed.',
            'Conditional root C3B375/W20/21 fire-pillar gates are independent; this contract does not open them.'])
    data=(json.dumps(result,ensure_ascii=False,indent=2,allow_nan=False)+'\n').encode()
    # The reader uses the live GuardianSkillDefinitions registry. Refresh its generated pin only.
    java,replacements=re.subn(rb'(CONTRACT_SHA256=")[a-f0-9]{64}(")',lambda m:m[1]+sha(data).encode()+m[2],
        (ROOT/JAVA).read_bytes())
    assert replacements==1, 'Missing or duplicate Maul contract digest'
    return {DATA:data,JAVA:java,TOOL:Path(__file__).read_bytes()}

def main():
    a=argparse.ArgumentParser();a.add_argument('--check',action='store_true');a.add_argument('--install',action='store_true');q=a.parse_args()
    assert not(q.check and q.install)
    verify_inputs()
    outputs=render_contract();stage=S/'attack_source_stage';receipt=S/'attack_source_installed.json'
    if q.check:
        for rel,b in outputs.items():assert(ROOT/rel).read_bytes()==b,('Changed installed owned output',str(rel))
    else:
        for rel,b in outputs.items():
            p=stage/rel;p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(b)
        if q.install:
            prior=json.loads(receipt.read_bytes())['files'] if receipt.exists() else {}
            for rel,b in outputs.items():
                p=ROOT/rel
                if p.exists() and p.read_bytes()!=b:assert prior.get(str(rel))==sha(p.read_bytes()),('Refuse unowned changed production',str(rel))
            for rel,b in outputs.items():
                p=ROOT/rel;p.parent.mkdir(parents=True,exist_ok=True);tmp=p.with_name(p.name+'.maul-own-tmp');tmp.write_bytes(b);tmp.replace(p)
            receipt.write_text(json.dumps(dict(files={str(k):sha(v)for k,v in outputs.items()}),indent=2)+'\n','utf8')
    print(json.dumps(dict(status='PASS',check=q.check,installed=q.install,contract_sha256=sha(outputs[DATA]),files={str(k):sha(v)for k,v in outputs.items()})))
if __name__=='__main__':main()
