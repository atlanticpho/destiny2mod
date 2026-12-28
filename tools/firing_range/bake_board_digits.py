"""Repack the source holographic digit atlas; retain original pixels/alpha."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json,numpy as np
from PIL import Image
from source_colors import ROWS,ROOT

def main():
    stage=ROWS['812AE203']['stages']['Pixel'];row=next(t for t in stage['textures'] if t['slot']==0)
    src=np.array(Image.open(row['file']).convert('RGBA'));atlas=np.zeros((192,1280,4),dtype=np.uint8)
    for digit in range(10):
        x=(digit%4)*128;y=digit*48
        atlas[:,digit*128:(digit+1)*128]=src[(np.arange(192)+y)%576,x:x+128]
    out=_project_path(ROOT/'src/main/resources/assets/destiny2mod/textures/block/range_v2/source_digits.png');Image.fromarray(atlas).save(out)
    evidence={'mesh':'80CC7993','lower':{'part':4,'material':'812AE203','tfx_constants':stage['tfx_constants'],'digits':7},'upper':{'part':5,'material':'812AE20A','tfx_constants':ROWS['812AE20A']['stages']['Pixel']['tfx_constants'],'digits':6},'atlas':row['file'],'operation':'repack original 128x192 digit cells; diagonal source rows wrap at 576px','source_digits_repainted':False,'display_labels':'DPS / DMG confirmed by public gameplay guides; no TEAM, names or GUARDIAN headings','gameplay_statistics':'Minecraft damage accumulation; original Destiny runtime statistic scaling not reproduced'}
    (_project_path(ROOT/'art/firing_range/runtime_v3/board_evidence.json')).write_text(json.dumps(evidence,indent=2))
    print('Source digit atlas: 10 glyphs; upper six digits, lower seven digits')
if __name__=='__main__':main()
