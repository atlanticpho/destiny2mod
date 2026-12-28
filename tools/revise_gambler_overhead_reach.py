"""Apply the side-dodge arm correction to the existing editable project only.

Preserves all other clips, both dodge body/leg tracks, and all arm positions.
The current torso keys supply the common body transform. Back up before writing.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
from datetime import datetime
import copy,json,shutil
import numpy as np
from build_hunter_reference_20260913 import C,SIDE_REACH_TICKS,gambler_side_arms
from revise_arc_reference import rotation,sample,key,euler_near,write
from guardian_blockbench import import_project

ROOT=_project_path(Path(__file__)).resolve().parents[1]
ART=_project_path(ROOT/'art/guardian_animations')
PROJECT=ART/'guardian_hunter_reference_20260913.bbmodel'
RUNTIME=_project_path(ROOT/'src/main/resources/assets/destiny2mod/guardian_animations')
CHANNELS={'rightArm':'ra','leftArm':'la','rightArm__bend':'re','leftArm__bend':'le'}

def main():
    before=json.loads(PROJECT.read_text(encoding='utf-8'))
    data=copy.deepcopy(before)
    names={'gambler_dodge_left','gambler_dodge_right'}
    for anim in data['animations']:
        if anim['name'] not in names:continue
        direction=anim['name'].rsplit('_',1)[1]
        torso=next(b for b in anim['animators'].values() if b['name']=='torso')
        body_keys=[k for k in torso['keyframes'] if k['channel']=='rotation']
        waist=next(b for b in anim['animators'].values() if b['name']=='body__bend')
        waist_keys=[k for k in waist['keyframes'] if k['channel']=='rotation']
        for bone in anim['animators'].values():
            if bone['name'] not in CHANNELS:continue
            old=[k for k in bone['keyframes'] if k['channel']=='rotation']
            times=sorted(set([round(k['time']*20,5) for k in old]+list(SIDE_REACH_TICKS)))
            previous=np.zeros(3);new=[]
            for t in times:
                if t<=11:
                    value=gambler_side_arms(direction,t)[CHANNELS[bone['name']]]
                    local=rotation([value,0,0] if isinstance(value,float) else value)
                    matrix=C@local@C
                    if not bone['name'].endswith('__bend'):
                        matrix=rotation(sample(body_keys,t))@rotation(sample(waist_keys,t))@matrix
                else:matrix=rotation(sample(old,t))
                angles=euler_near(matrix,previous);previous=angles
                new.append(key(t,'rotation',angles))
            bone['keyframes']=[k for k in bone['keyframes'] if k['channel']!='rotation']+new
        anim.setdefault('destiny2_reference',{})['side_arm_revision']={
            'date':'2026-09-13','straight_reach_ticks':[3.5,6.5],
            'leading_arm':'left',
            'note':'User final frame review: BOTH side dodges raise the left hand beyond the head; right arm remains by flank. Opposite body turns distinguish directions.'}
    # A narrow correction must not regenerate unrelated artist work.
    for old,new in zip(before['animations'],data['animations']):
        if old['name'] not in names:assert old==new
        else:
            for uid,bone in old['animators'].items():
                revised=new['animators'][uid]
                if bone['name'] not in CHANNELS:assert bone==revised
                else:assert [k for k in bone['keyframes'] if k['channel']!='rotation']==[k for k in revised['keyframes'] if k['channel']!='rotation']
    backup=ART/'backups'/('gambler-overhead-'+datetime.now().strftime('%Y%m%d-%H%M%S'))
    backup.mkdir(parents=True)
    for path in [PROJECT]+[RUNTIME/(n+'.json') for n in sorted(names)]:shutil.copy2(path,backup/path.name)
    stage=_project_path(ROOT/'build/hunter-reference-checks/side-arm-revision');stage.mkdir(parents=True,exist_ok=True)
    subset=copy.deepcopy(data);subset['animations']=[a for a in data['animations'] if a['name'] in names]
    source=stage/'selected.bbmodel';write(source,subset)
    import_project(source,stage,{a['name']:round(a['length']*20) for a in subset['animations']})
    write(PROJECT,data)
    for name in sorted(names):shutil.copy2(stage/(name+'.json'),RUNTIME/(name+'.json'))
    write(stage/'revision.json',{'backup':str(backup),'clips':sorted(names),'preserved':'16 other clips; torso, head, legs, body helper; every position channel'})
    print('Updated two side-dodge arm tracks; backup:',backup)

if __name__=='__main__':main()
