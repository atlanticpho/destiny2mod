"""Explicit incomplete-preview exclusions, pinned to the unchanged source mesh."""
import hashlib
import json
import math,re,copy
from pathlib import Path


def renderable(source,entity,parts):
    source=Path(source)
    normalized=[]
    for part in parts:
        bad=any(not isinstance(v,(int,float)) or not math.isfinite(v) for row in part.get('uv1',[]) for v in row)
        if bad:
            folder=source/'materials';tag=part['material']
            ps=(folder/(tag+'_Pixel.hlsl')).read_text(encoding='utf-8-sig')
            vs=(folder/(tag+'_Vertex.hlsl')).read_text(encoding='utf-8-sig')
            body=ps[ps.index('{',ps.index('void main'))+1:]
            if 'o3.xyzw = v3.xyxy * cb1[6].xyxy + cb1[6].zwzw;' in vs and not re.search(r'\bv3\b(?!\.[xy]{1,4}\b)',body):
                part=copy.deepcopy(part);part.pop('uv1')
                part['unused_reader_uv1']=dict(reason='VS repeats UV0; PS consumes only xy. Reader auxiliary UV1 is not a native shader input.',
                    pixel_sha256=hashlib.sha256((folder/(tag+'_Pixel.bin')).read_bytes()).hexdigest(),
                    vertex_sha256=hashlib.sha256((folder/(tag+'_Vertex.bin')).read_bytes()).hexdigest())
        normalized.append(part)
    parts=normalized;path=source/'unresolved_surface_policy.json'
    if not path.exists():return parts
    policy=json.loads(path.read_text(encoding='utf-8-sig'))
    if policy.get('schema')!=1 or policy.get('policy')!='omit_unresolved_surface_for_usable_preview':
        raise ValueError('Unknown unresolved surface policy')
    rows=[r for r in policy['surfaces'] if r['entity']==entity]
    if not rows:return parts
    digest=hashlib.sha256((source/'models'/f'{entity}.json').read_bytes()).hexdigest()
    for row in rows:
        if row['source_model_sha256']!=digest or not row.get('reason'):
            raise ValueError('Unresolved surface evidence is stale or unexplained')
        matches=[p for p in parts if p['index']==row['part'] and p['material']==row['material']]
        if len(matches)!=1:raise ValueError('Unresolved surface does not identify one original part')
    excluded={row['part'] for row in rows}
    return [p for p in parts if p['index'] not in excluded]
