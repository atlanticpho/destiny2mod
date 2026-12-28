"""Bake the reviewed block manifests into the static Cabal worldgen resource.
Usage: python tools/export_cabal_sites.py E:/destiny2mod-workspace/art/world
Only the authored footprints and their local cut/fill constraints survive the bake.
"""
from collections import defaultdict
import csv
import gzip
import json
from math import cos, hypot, sin
from pathlib import Path
import struct
import sys

ROOT = Path(__file__).resolve().parents[1]
ART = Path(sys.argv[1]) if __name__ == '__main__' else Path('.')
OUT = ROOT / 'src/main/resources/data/destiny2mod/quarry/patrol.bin.gz'
SMALL = ART / 'cabal-patrol-small-01'
HANGAR = ART / 'cabal-hangar-04-doorfit'
RIDGE = ART / 'cabal-outpost-kit-04'
BURIED, PIER, ROAD, PIT = 1, 2, 4, 8


def read(file):
    return json.loads(file.read_text(encoding='utf-8-sig'))


class Site:
    def __init__(self, code, center=(0, 0)):
        self.code, self.center = code, center
        self.columns = defaultdict(dict)
        self.grade, self.doors = {}, []

    def put(self, x, y, z, state):
        c = self.columns[x, z]
        assert y not in c, (self.code, x, y, z)
        c[y] = state

    def road(self, x0, x1, z0, z1, h=0):
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                self.grade[x, z] = h, ROAD

    def bake(self, expected_chests=None, rim=None):
        # Discrete distance from the actual hull. No rectangular clearing around a site.
        rim = rim or (6 if len(self.code) == 2 else 10)
        fringe = {}
        for (x, z), (h, flags) in self.grade.items():
            if all((x + a, z + b) in self.grade for a, b in ((1,0),(-1,0),(0,1),(0,-1))):
                continue
            for a in range(-rim, rim + 1):
                for b in range(-rim, rim + 1):
                    q = x+a, z+b
                    if q in self.grade:
                        continue
                    d = a*a + b*b
                    if d <= rim*rim and (q not in fringe or d < fringe[q][0]):
                        fringe[q] = d, h, flags
        for p, (d, h, flags) in fringe.items():
            t = d**.5 / (rim+1)
            if flags & BURIED:
                x,z = p
                t += t*(1-t)*(.51*sin(.27*x+.24*z)+.36*cos(.43*x-.19*z))
            self.grade[p] = h, max(1, min(14, round(15*t))) << 4
        assert self.columns.keys() <= self.grade.keys()
        for kind, x, y, z, yaw in self.doors:
            width, height = {'S':(5,4), 'HA':(21,10), 'W':(9,4)}[kind]
            for i in range(-(width//2), width//2+1):
                pos = (x, z+i) if yaw else (x+i, z)
                assert pos in self.grade
                for j in range(height):
                    assert y+j not in self.columns.get(pos, {}), (self.code, kind, pos, y+j)
        assert sum(s.startswith('minecraft:chest') for c in self.columns.values()
                   for s in c.values()) == (expected_chests or (6 if self.code == 'R' else 1))
        print(self.code, len(self.grade), sum(map(len, self.columns.values())), len(self.doors))
        return self


def small(code):
    site = Site(code)
    data = read(SMALL/'data'/f'{code}.json')
    surface = {(x,z):h for x,z,h in data['surface']}
    for x,y,z,_,s in data['blocks']:
        site.put(x,y,z,s)
    for x,z in sorted(site.columns):
        for a in range(x-1,x+2):
            for b in range(z-1,z+2):
                site.grade[a,b] = surface[a,b], 0
    # Keep the depressions and their lips but not the hills of the Blender backdrop.
    pits = {'A1':[(0,-1,5.6)], 'A2':[(-1,-1,5.3)], 'A3':[(-4,-2,4.1),(4,0,3.8)]}
    for cx,cz,r in pits.get(code, []):
        for x in range(cx-6,cx+7):
            for z in range(cz-6,cz+7):
                if hypot(x-cx,z-cz) <= r:
                    site.grade[x,z] = surface[x,z], PIT
    for lane in read(SMALL/'clearance.json').get(code, []):
        site.road(*lane['x'], *lane['z'], lane['floor'])
    if code == 'D3':
        site.road(-9,9,-4,-1,-5)
        site.road(0,3,6,8,-5)
    return site.bake()


def hangar():
    site = Site('H', (20,15))
    with (HANGAR/'blocks.csv').open(encoding='utf-8-sig') as src:
        for r in csv.DictReader(src):
            k, s = int(r['collection'][:2]), r['blockstate']
            if k == 20 or (k == 15 and s.split(':')[1] in ('stone','andesite','moss_block','tuff')):
                continue
            site.put(int(r['X']),int(r['Y']),int(r['Z']),s)
    for (x,z), col in site.columns.items():
        if x >= 61:
            h = 5 if z <= 8 else max(0, 13-z)
            site.grade[x,z] = min(h,min(col)), 0
        elif x > 44:
            site.grade[x,z] = 0, PIER
        else:
            site.grade[x,z] = min(0, min(col)), 0
    site.road(10,30,36,42)
    site.road(61,69,2,6,5)
    site.road(62,65,14,16)
    site.doors = [('HA',20,0,35,0),('W',41,5,4,90)]
    return site.bake()


def ridge():
    site = Site('R', (4,20))
    info = read(RIDGE/'modules.json')
    owners = defaultdict(set)
    with (RIDGE/'blocks.csv').open(encoding='utf-8-sig') as src:
        for r in csv.DictReader(src):
            k = r['module']
            x,y,z = (int(r[c])+b for c,b in zip('xyz',info['origins'][k]))
            site.put(x,y,z,r['blockstate'])
            owners[x,z].add(int(k))
    for k,t,x,y,z,yaw in info['doors']:
        a,b,c = info['origins'][k]
        site.doors.append((t,x+a,y+b,z+c,yaw))
    for (x,z), c in site.columns.items():
        group = owners[x,z]
        if 7 in group:
            # Preserve the daylight portals, cap the L-shaped stair and gallery locally.
            # Vary the head of the berm along the tunnel instead of extruding its roof plan.
            offset = abs(x-46) if z<38 else abs(z-44) if x<40 else min(abs(x-46),abs(z-44))
            cap = max(1, round(2.65-.19*offset+sin(.23*z+.15*x)+.76*cos(.37*x-.31*z)))
            site.grade[x,z] = (max(c)+1+cap, BURIED) if x>=34 else (0,0)
        elif 6 in group:
            site.grade[x,z] = -4, PIER
        elif group <= {4,5}:
            site.grade[x,z] = 0, PIER
        elif group <= {9} and x < -40:
            site.grade[x,z] = -min(5,1+max(0,z-68)//3), PIER
        else:
            site.grade[x,z] = 0, 0
    site.road(-35,-29,-6,27)
    site.road(-14,23,-27,-21)
    site.road(-35,-29,67,90)
    site.road(43,49,-10,-7)
    return site.bake()


def write(sites, out=OUT):
    palette = sorted({s for site in sites for c in site.columns.values() for s in c.values()})
    ids = {s:i for i,s in enumerate(palette)}
    def put(fmt, *values):
        buf.extend(struct.pack('>'+fmt,*values))
    def string(s):
        b=s.encode('ascii')
        put('H',len(b))
        buf.extend(b)
    buf = bytearray(b'CBL1')
    put('H',len(ids))
    for state in palette:
        string(state)
    put('B',len(sites))
    for site in sites:
        string(site.code)
        a,b = site.center
        put('bbH',a,b,len(site.grade))
        for (x,z),(h,flags) in sorted(site.grade.items()):
            c = site.columns.get((x,z),{})
            put('bbbBB',x-a,z-b,h,flags,len(c))
            for y,state in sorted(c.items()):
                put('bH',y,ids[state])
        put('B',len(site.doors))
        for t,x,y,z,yaw in site.doors:
            string(t)
            put('bbbb',x-a,y,z-b,yaw//90)
    out.write_bytes(gzip.compress(buf,mtime=0))


if __name__ == '__main__':
    write([small(i+j) for i in 'ABCD' for j in '123'] + [hangar(),ridge()])

