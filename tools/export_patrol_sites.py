"""Bake the approved Fallen and Vex manifests. Run with the art/world directory as argument."""
import json
import sys
from pathlib import Path
from statistics import median_low
from export_cabal_sites import Site, read, write, ROOT

# Save indices begin after the original fourteen. Append only.
FAMILIES = [
    ('fallen_salvage', '1A 1B 1C', 0), ('fallen_relay', '2A 2B 2C', 0),
    ('fallen_supply', '3A 3B 3C', 0), ('fallen_wreck', '4A 4B 4C', 0),
    ('fallen_repair', '5A 5B', 1), ('fallen_dismantling', '6A 6B', 1),
    ('fallen_docks', '7A 7B', 2),
    ('vex_arc_conflux', 'S1', 0), ('vex_hillside_conflux', 'S2', 0),
    ('vex_rift_node', 'S3', 0), ('vex_steps', 'S4', 0),
    ('vex_buried_gate', 'S5', 0), ('vex_archive', 'S6', 0),
    ('vex_broken_ring', 'M1', 1), ('vex_node_gallery', 'M2', 1),
    ('vex_aqueduct', 'M3', 1), ('vex_star_gate', 'M4', 1),
    ('vex_spire', 'M5', 1), ('vex_conflux_court', 'L1', 2),
    ('vex_spiral', 'L2', 2), ('vex_sanctum', 'L3', 2)
]
DATA = ROOT/'src/main/resources/data/destiny2mod'


def bake(path, scale):
    data = read(path)
    s = data['site']
    code = s['id']
    assert code == path.stem
    ground = s['ground']
    w, d = s['w'], s['d']
    assert len(ground) == d and all(len(row) == w for row in ground)
    # Manifests record the last solid Y. Noise and the column builder use the first free Y.
    base = 1 + median_low(h for row in ground for h in row)
    site = Site(code, (w//2, d//2))
    cells = {}
    for x, y, z, label, state in data['parts']:
        assert 0 <= x < w and 0 <= z < d and (x,y,z) not in cells
        assert state.startswith(('minecraft:', 'destiny2mod:'))
        cells[x,y,z] = state
        site.put(x, y-base, z, state)
    # Authoring data already includes the underside of raised decks and the pool lining.
    # Never fill the air between those and the local terrain.
    for (x,y,z), block in cells.items():
        if 'vex_plasma' in block:
            for dx,dy,dz in ((0,-1,0),(1,0,0),(-1,0,0),(0,0,1),(0,0,-1)):
                assert (x+dx,y+dy,z+dz) in cells, (code,x,y,z)
        if block.startswith('minecraft:chest['):
            assert (x,y+1,z) not in cells, (code,x,y,z)
    # Retain the ground profile along designed approaches and inside the actual footprint.
    footprint = set(site.columns)
    for line in (s.get('line', []),s.get('branch', [])):
        for (x,z),(u,v) in zip(line,line[1:]):
            length=max(abs(u-x),abs(v-z),1)
            for i in range(length+1):
                footprint.add((round(x+(u-x)*i/length),round(z+(v-z)*i/length)))
    for x,z in sorted(footprint):
        for i in range(max(0,x-2),min(w,x+3)):
            for j in range(max(0,z-2),min(d,z+3)):
                if (x-i)**2+(z-j)**2 <= 5:
                    site.grade[i,j] = ground[j][i]+1-base,0
    # Chests on natural terrain must have a bearing immediately below.
    for (x,y,z),block in cells.items():
        if block.startswith('minecraft:chest[') and (x,y-1,z) not in cells:
            site.grade[x,z] = y-base,0
    return site.bake(expected_chests=len(s['chests']),rim=(5,7,9)[scale])


def save(path,obj):
    path.write_text(json.dumps(obj,indent=2)+'\n',encoding='utf8')


def main(art):
    sources = [art/'fallen-overworld-color-02']+[art/f'vex-overworld-0{i}' for i in (2,3,4)]
    # V3 updates S4, M1 and L1. V4 adds the last five scenes.
    paths = {f.stem:f for root in sources for f in (root/'blocks').glob('*.json')}
    assert set(paths)=={key for _,keys,_ in FAMILIES for key in keys.split()}
    sites = []
    sets = [[],[],[]]
    for family,(name,keys,size) in enumerate(FAMILIES,6):
        sites.extend(bake(paths[k],size) for k in keys.split())
        sets[size].append(dict(structure='destiny2mod:'+name,weight=len(keys.split())))
        save(DATA/'worldgen/structure'/f'{name}.json', dict(type='destiny2mod:patrol_site',
             family=family,biomes='#minecraft:is_overworld',step='surface_structures',
             spawn_overrides={},terrain_adaptation='none'))
    write(sites, DATA/'quarry/patrol_factions.bin.gz')
    for members,(key,spacing,sep,salt) in zip(sets,[
            ('patrol_small',13,5,316523731), ('patrol_medium',22,9,316523747),
            ('patrol_large',32,13,316523763)]):
        save(DATA/'worldgen/structure_set'/f'{key}.json',dict(structures=members,
             placement=dict(type='minecraft:random_spread',spacing=spacing,separation=sep,salt=salt,
             exclusion_zone=dict(other_set='minecraft:villages',chunk_count=8))))


if __name__ == '__main__':
    main(Path(sys.argv[1]))

