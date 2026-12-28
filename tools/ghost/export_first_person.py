"""Export the original Ghost/Guardian joint rig, with explicit MC arm retargeting.

Run after decode_latest.py on the actor-owned rig. No authored animation curves.
The duplicated root hash is disambiguated by the left-hand subtree, not by name.
"""
import json, sys, hashlib
from pathlib import Path
import numpy as np
from scipy.spatial.transform import Rotation

REPO = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(REPO / 'tools/weapon_pipeline'))
from decode_action_selectors import fnv, select, decode_registry
from export_eye_channels import decode as eye_channels

ROOT = Path('E:/A1/ghost/first_person')
read = lambda p: json.loads(p.read_text(encoding='utf-8-sig'))
sha = lambda p: hashlib.sha256(p.read_bytes()).hexdigest()

def matrix(a):
    m = np.eye(4); m[:3,:3] = Rotation.from_quat(a[:4]).as_matrix() * a[7]; m[:3,3] = a[4:7]
    return m

def packed(m):
    scales = np.linalg.norm(m[:3,:3], axis=0)
    if not np.allclose(scales, scales[0], atol=1e-5): raise ValueError('Nonuniform transform')
    return np.r_[Rotation.from_matrix(m[:3,:3] / scales).as_quat(), m[:3,3], scales[0]]

def export():
    actor = read(ROOT / 'actor/entities.json')[0]
    bones = read(ROOT / 'first_person_skeleton.json')
    shell = read(ROOT.parent / 'source/80BFC873/skeleton.json')
    selectors = read(ROOT / 'selectors.json')
    report = read(ROOT / 'decoded/decode_report.json')
    if report['failures'] or len(bones) != 85: raise ValueError('Incomplete joint decode')
    components = {c['hash'] for c in actor['components']}
    if not {'80C3B5AB', '80C3B5AC', '80C43E81'} <= components: raise ValueError('Actor ownership changed')
    player = {b['hash']: b for b in bones[:72]}
    camera = player[fnv('b_utility')]['index']
    left = player['CAA7BCC3']['index']
    if bones[72]['parent'] != left or bones[left]['parent'] != player[fnv('b_l_hand')]['index']:
        raise ValueError('Ghost is not attached to original left hand')
    for i, b in enumerate(shell):
        if int(b['hash'],16) != int(bones[72+i]['hash'],16): raise ValueError('Ghost bone identity mismatch')
        if i and bones[72+i]['parent'] != 72+b['parent']: raise ValueError('Ghost hierarchy mismatch')
        if i:
            bind = lambda v: matrix(v['rotation']+v['position']+[v['scale']])
            local_shell = np.linalg.inv(bind(shell[b['parent']])) @ bind(b)
            local_joint = np.linalg.inv(bind(bones[bones[72+i]['parent']])) @ bind(bones[72+i])
            if not np.allclose(local_shell, local_joint, atol=1e-5): raise ValueError('Joint shell bind differs')
    registry = decode_registry((ROOT/'raw/80C3C18B.bin').read_bytes(), {})
    chosen = {}
    for name in ['ready', 'idle', 'put_away', 'ghost_cast', 'cast_exit']:
        action = next(a for a in selectors['actions'] if a['action_hash'] == fnv(name))
        result = select(action, {3: fnv('ghost')}, registry)
        if not result.get('choices'): raise ValueError('Missing explicit Ghost action ' + name)
        chosen[name] = result['choices']
    tags = {c['clip'] for choices in chosen.values() for c in choices}
    decoded = {c['tag']: c for c in report['clips']}
    c = np.array([[0,-1,0],[0,0,1],[-1,0,0]], dtype=float) # D2 camera -> MC camera
    arms = [(player[fnv('b_l_hand')]['index'], player[fnv('b_l_forearm')]['index']),
            (player[fnv('b_r_hand')]['index'], player[fnv('b_r_forearm')]['index'])]
    reference = np.load(ROOT/'decoded/80A8A039.npz')['object_poses'][0]
    corrections = []
    for wrist, elbow in arms:
        hand = matrix(reference[wrist]); y = reference[wrist,4:7] - reference[elbow,4:7]; y /= np.linalg.norm(y)
        z = hand[:3,2].copy(); z -= y * np.dot(z,y); z /= np.linalg.norm(z)
        corrections.append(hand[:3,:3].T @ np.column_stack([np.cross(y,z), y, z]))
    clips, checks = {}, {}
    for tag in sorted(tags):
        row = decoded[tag]; poses = np.load(ROOT/'decoded'/f'{tag}.npz')['object_poses']
        ghosts, hands = [], []; error = 0.
        for pose in poses:
            view = np.linalg.inv(matrix(pose[camera]))
            gp = [packed(view @ matrix(a)) for a in pose[72:]]
            ghosts.append(gp); hp = []
            for side, ((wrist, elbow), correction) in enumerate(zip(arms, corrections)):
                native = view @ matrix(pose[wrist])
                rotation = c @ native[:3,:3] @ correction
                # Vanilla rigid arm represents the original forearm; endpoint follows
                # the wrist. Length comes from the source rig, not frame-authored keys.
                scale = np.linalg.norm(reference[wrist,4:7]-reference[elbow,4:7]) / .75
                endpoint = np.array([.375 if side == 0 else -.375, .75, 0])
                m = np.eye(4); m[:3,:3] = rotation * scale
                m[:3,3] = c @ native[:3,3] - m[:3,:3] @ endpoint
                hp.append(packed(m))
                error = max(error, float(np.max(np.abs((m@np.r_[endpoint,1])[:3]-c@native[:3,3]))))
            hands.append(hp)
            for i in range(13): error = max(error, float(np.max(np.abs(matrix(gp[i])-view@matrix(pose[72+i])))))
        def frames(values):
            a = np.array(values)
            for i in range(1,len(a)):
                flip = np.sum(a[i,:,:4]*a[i-1,:,:4],axis=1)<0; a[i,flip,:4] *= -1
            return np.round(a,8).tolist()
        duration = (row['frames']-1)/30
        eyelid = eye_channels((ROOT/'raw'/f'{tag}.bin').read_bytes())['C9759679']
        clips[tag] = dict(tag=tag, duration=duration, frames=frames(ghosts), arms=frames(hands), eyelid=eyelid)
        if error > 1e-5: raise ValueError('Retarget roundtrip failed')
        checks[tag] = dict(source_sha256=row['sha256'], samples=row['samples'], matrix_error=error)
    actions = {name:[dict(clip=x['clip'], cumulative=x['weight']) for x in choices] for name,choices in chosen.items()}
    output = REPO/'src/main/resources/assets/destiny2mod/animations/ghost/first_person.json'
    output.write_text(json.dumps(dict(clips=clips, actions=actions), separators=(',',':'), allow_nan=False)+'\n')
    evidence = dict(actor=actor['entity'], skeleton='80C3B5AB', control='80C3B5AC', component='80C43E81',
        bank='80C43E7C', selector='80C43E7F', registry='80C3C18B', type_input=fnv('ghost'),
        player_bones=72, ghost_bones=13, ghost_root=72, left_attachment=left, camera=camera,
        actions=actions, checks=checks, decoder=report, runtime_sha256=sha(output),
        source_sha256={t:sha(ROOT/'raw'/f'{t}.bin') for t in ['80C3B5AB','80C3B5AC','80C43E81','80C43E7C','80C43E7F','80C3C18B']},
        adaptations=['30 FPS, quaternion interpolation of 4 samples per source frame.',
            'Original joint Ghost bones and eyelid track; no independent hand/ghost placement.',
            'MC skin/gauntlet rigid forearms follow source wrists, native length and fixed bind-axis corrections; MC has no articulated fingers.',
            'Source camera rebasing and axis conversion only; source camera effects are not added to world view.',
            'Ready/idle/put_away drive Tab. Scan uses ghost_cast arms, existing world Ghost owns scanning position.',
            'Latest EXE parity, IK, source VFX scheduling and first-person audio event dispatch remain unverified.'])
    (REPO/'docs/ghost/first_person_manifest.json').write_text(json.dumps(evidence,indent=2)+'\n')
    print(json.dumps(dict(clips=len(clips), bytes=output.stat().st_size, max_error=max(x['matrix_error'] for x in checks.values()))))

if __name__ == '__main__': export()
