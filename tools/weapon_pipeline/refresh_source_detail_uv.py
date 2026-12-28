"""Migrate extracted models and packed charts from an independently read native UV buffer."""
import argparse
import shutil
from pathlib import Path
import numpy as np
from source_motion import read, write, sha


def refresh(root, evidence, backup, *, dry_run=False):
    root, backup = Path(root), Path(backup)
    rows = read(evidence)
    keys = lambda entity, p: (entity, p.get('index', p.get('part')), p.get('render_stage', p.get('stage')), p['material'])
    native = {keys(r['entity'], r): r for r in rows}
    if len(native) != len(rows):
        raise ValueError('Duplicate native detail UV part identity')
    for row in rows:
        ids=row['vertex_indices'];uv=np.asarray(row['uv1'])
        if len(set(ids))!=len(ids) or uv.shape!=(len(ids),2) or not np.isfinite(uv).all():
            raise ValueError('Invalid native detail UV vertex mapping')
    changed = []
    def update(entity, p):
        r = native[keys(entity, p)]
        if r['provenance']['convention'] != 'native_d3d':
            raise ValueError('Native D3D detail UV evidence required')
        lookup = dict(zip(r['vertex_indices'], r['uv1']))
        uv = np.array([lookup[i] for i in p['vertex_indices']])
        old = np.asarray(p['uv1'])
        if uv.shape != old.shape or not np.isfinite(uv).all():
            raise ValueError('Changed source vertex identity')
        changed.append(dict(entity=entity, part=keys(entity,p)[1], vertices=len(uv),
                            old_sha256=sha(old.tobytes()), native_sha256=sha(uv.tobytes()),
                            maximum_absolute_difference=float(np.max(np.abs(old-uv))) if uv.size else 0.,
                            previous_convention=p.get('uv1_provenance',{}).get('convention','legacy_preview')))
        p['uv1'] = uv.tolist()
        p['uv1_provenance'] = r['provenance']
    paths = list((root/'source/models').glob('*.json')) + [root/'converted/material_plan.json']
    prepared = []
    source_parts = {}
    from convert import split_tiled_uv, rigid_bones
    bones={b['index'] for b in read(root/'source/skeleton.json')}
    for path in paths:
        value = read(path)
        if path.name == 'material_plan.json':
            for c in value['charts']:
                p=c['part'];fresh=split_tiled_uv(source_parts[keys(c['entity'],p)],rigid_bones(source_parts[keys(c['entity'],p)],bones))
                if p['vertex_indices']!=fresh['vertex_indices'] or not np.allclose(p['positions'],fresh['positions'],atol=1e-10) or not np.allclose(p['uv'],fresh['uv'],atol=1e-10):
                    raise ValueError('Source UV refresh would change the packed geometry')
                p['uv1']=fresh['uv1'];p['uv1_provenance']=fresh['uv1_provenance']
        else:
            for part in value:
                update(path.stem, part);source_parts[keys(path.stem,part)]=part
        prepared.append((path,value))
    # Validate every part and packed geometry before modifying source files.
    result=dict(schema=1, evidence_sha256=sha(Path(evidence).read_bytes()), source_uv0_unchanged=True,
                convention='native_d3d', parts=changed, dry_run=dry_run)
    if dry_run:return result
    for path,value in prepared:
        target=backup/path.relative_to(root);target.parent.mkdir(parents=True,exist_ok=True)
        if not target.exists():shutil.copy2(path,target)
        write(path,value)
    write(root/'converted/source_detail_uv_report.json',result)
    return result


if __name__ == '__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root',type=Path)
    p.add_argument('--evidence',type=Path,required=True);p.add_argument('--backup',type=Path,required=True)
    p.add_argument('--check-only',action='store_true')
    a=p.parse_args();result=refresh(a.root,a.evidence,a.backup,dry_run=a.check_only)
    print(len(result['parts']),'native UV parts checked' if a.check_only else 'native UV parts refreshed')
