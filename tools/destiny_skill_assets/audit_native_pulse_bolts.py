"""Revalidate the focused pulse-to-lightning candidate route with actual offsets."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import sqlite3
from grenade_vfx import ROOT, DEFAULT_OUT, OUT, sequence, array, u32, write
import trace

DEST=_project_path(ROOT/'art/abilities/d2_pulse_86657')


def raw(tag):
    for folder in (DEFAULT_OUT,DEST,OUT):
        path=folder/'raw'/f'{tag}.bin'
        if path.exists():return path.read_bytes()
    raise FileNotFoundError(tag)


def main():
    db=sqlite3.connect(f'file:{(DEFAULT_OUT/"package_index.sqlite3").as_posix()}?mode=ro',uri=True)
    # A word reference is evidence of a stored tag, NOT a verified dispatch field.
    path=[('80B80DB4','80BC3136',None),('80BC3136','80B80DC5',0x19d8),
          ('80B80DC5','80BC3146',None),('80BC3146','80BFB0ED',0xc70),
          ('80BFB0ED','80BFB150',0x960),('80BFB150','80F2F014',None)]
    edges=[]
    for source,target,offset in path:
        b=raw(source);h=int(target,16)
        if offset is None:
            assert db.execute('SELECT class FROM entries WHERE hash=?',(int(source,16),)).fetchone()==(0x80809c0f,)
            offsets=[o for o in trace.array(b,16,12) if u32(b,o)==h]
            assert len(offsets)==1,(source,target,offsets)
            offset=offsets[0];kind='typed_entity_resource'
        else:kind='untyped_word_candidate'
        assert u32(b,offset)==h
        edges.append(dict(source=source,target=target,offset=offset,kind=kind,source_sha256=hashlib.sha256(b).hexdigest()))
    b=raw('80F2F014');g=sequence('80F2F014',b,{})
    node=g['work'][2];assert node['particle_systems'][0]['tag']=='80F2F00E'
    part=raw('80F2F00E');assert u32(part,0)==0x80BFB10F and u32(part,20)==0x80FC6A18
    material=raw('80FC6A18')
    textures={u32(material,o):f'{u32(material,o+4):08X}' for o in array(material,0x2d0,8,0x80807211)}
    assert textures=={0:'80C70B91',1:'80C23FC1',2:'80C23C13',3:'80C70BA6'}
    assert abs(node['duration_seconds']-.4)<1e-6
    write(DEST/'center_bolts_route_audit.json',dict(edges=edges,sequence_sha256=g['sha256'],work=node,
        textures=textures,all_reference_bytes_validated=True,skill_dispatch_verified=False,
        source_name_basis='80B80DB4 + 8 matches FNV1 pulse_grenade; collision/variant not excluded',
        visual_role='separate center-anchored lightning atlas candidate; not expanding arc sheet work58',
        limitations=['effect-table dispatch fields not decoded','emitter orientation/count/schedule not decoded','bank-to-renderer scalar binding not independently verified']))
    print('Validated six stored-reference links and independent native lightning material; runtime dispatch remains unverified.')


if __name__=='__main__':main()
