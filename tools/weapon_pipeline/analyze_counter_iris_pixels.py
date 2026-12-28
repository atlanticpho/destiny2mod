"""Measure actual per-material source numeral changes, excluding the HUD.

The masks come from before/after readback of the same production native pass,
with only the selected original numerical material enabled diagnostically.
Those masks define the ROI inspected in the separate complete-stack captures.
"""
import argparse,json
from pathlib import Path
import numpy as np
from PIL import Image


def read_pixels(path):return np.asarray(Image.open(path).convert('RGB'),dtype=np.int16)


def analyze(folder):
    evidence=json.loads((folder/'actual-counter-iris-cases.json').read_text(encoding='utf-8'))
    cases=evidence['actual_cases'];rows=[]
    groups=sorted({(r['weapon'],r['glyph_material'],r['actual_iris']['actual_api_pack_in_use'])
                   for r in cases if r['selection']=='glyph'})
    for weapon,material,shaders in groups:
        selected=[r for r in cases if r['selection']=='glyph' and r['weapon']==weapon
                  and r['glyph_material']==material and r['actual_iris']['actual_api_pack_in_use']==shaders]
        counts={r['actual_rounds']:r for r in selected}
        if not {24,9}<=counts.keys():continue
        values=[];masks=[]
        for count in (24,9):
            label=counts[count]['label']
            contribution=read_pixels(folder/(label+'-after.png'))-read_pixels(folder/(label+'-before.png'))
            values.append(contribution);masks.append(np.max(np.abs(contribution),axis=2)>1)
        union=masks[0]|masks[1];y,x=np.where(union)
        roi=[int(x.min()),int(y.min()),int(x.max()+1),int(y.max()+1)] if x.size else None
        row=dict(weapon=weapon,material=material,actual_shader_pack=shaders,glyph_roi=roi,
                 actual_rounds=[24,9],glyph_contribution_pixels=[int(m.sum()) for m in masks],
                 changed_digit_mask_pixels=int(np.count_nonzero(masks[0]!=masks[1])),
                 changed_source_contribution_pixels=int(np.count_nonzero(np.any(values[0]!=values[1],axis=2)&union)),
                 full_source_stack_roi=[])
        for count in (24,9):
            full=next(r for r in cases if r['selection']=='all' and r['weapon']==weapon
                      and r['actual_rounds']==count and r['actual_aim']>.999
                      and r['actual_iris']['actual_api_pack_in_use']==shaders)
            before=read_pixels(folder/(full['label']+'-before.png'))
            after=read_pixels(folder/(full['label']+'-after.png'))
            change=np.max(np.abs(after-before),axis=2)>1
            row['full_source_stack_roi'].append(dict(rounds=count,
                source_contribution_pixels_in_glyph_mask=int(np.count_nonzero(change&union))))
        row['live_numeral_verified']=all(row['glyph_contribution_pixels']) and row['changed_digit_mask_pixels']>0
        rows.append(row)
    report=dict(scope='Original per-material numerical passes, same-frame before/after readback; model ROI only, no HUD and no global temporal image difference.',
                actual_case_count=len(cases),planned_case_count=evidence.get('planned_cases',len(cases)),
                all_cases_completed=len(cases)==evidence.get('planned_cases',len(cases)),
                numerical_layer_count=len({(r['weapon'],r['material']) for r in rows}),
                rows=rows,all_visible_live_numerals=bool(rows) and all(r['live_numeral_verified'] for r in rows))
    (folder/'counter-numeral-change-analysis.json').write_text(json.dumps(report,indent=2),encoding='utf-8')
    print(json.dumps(report,indent=2))


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('folder',type=Path);a=p.parse_args();analyze(a.folder)
