"""Prepare a fresh whole-grenade QuickPlay world from declarative NBT only.

No game, Java, shader, expression or test is started. Existing worlds are
never overwritten. The pinned fixture contains no chunks or player data.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import gzip
import hashlib
import json
from pathlib import Path
import struct

ROOT = _project_path(Path('E:/destiny2mod-template-1.21.10'))
FIXTURE = _project_path(ROOT/'src/gameTest/resources/solar_grenade_full_fixture/level.dat')
TEMPLATE = _project_path(ROOT/'build/charge-grenade-gametest/world/level.dat')
DESTINATION = _project_path(ROOT/'build/solar-grenade-full-client/caster/saves/solar-grenade-full/level.dat')


def pin(path):
    data = path.read_bytes()
    return dict(path=str(path), bytes=len(data), sha256=hashlib.sha256(data).hexdigest())


class Nbt:
    def __init__(self, data):
        self.data, self.pos = data, 0

    def scalar(self, fmt):
        value = struct.unpack_from('>'+fmt, self.data, self.pos)[0]
        self.pos += struct.calcsize(fmt)
        return value

    def read(self, kind):
        if kind in range(1, 7):
            return self.scalar({1:'b', 2:'h', 3:'i', 4:'q', 5:'f', 6:'d'}[kind])
        if kind == 7:
            size = self.scalar('i')
            result = self.data[self.pos:self.pos+size]
            self.pos += size
            return result
        if kind == 8:
            size = self.scalar('H')
            result = self.data[self.pos:self.pos+size].decode('utf-8')
            self.pos += size
            return result
        if kind == 9:
            subtype, size = self.scalar('b'), self.scalar('i')
            return subtype, [self.read(subtype) for _ in range(size)]
        if kind == 10:
            result = {}
            while True:
                subtype = self.scalar('b')
                if subtype == 0:
                    return result
                name = self.read(8)
                result[name] = subtype, self.read(subtype)
        if kind in (11, 12):
            size = self.scalar('i')
            return [self.scalar('i' if kind == 11 else 'q') for _ in range(size)]
        raise ValueError(f'Unrecognized NBT tag {kind}')


def encode(kind, value):
    if kind in range(1, 7):
        return struct.pack('>'+{1:'b', 2:'h', 3:'i', 4:'q', 5:'f', 6:'d'}[kind], value)
    if kind == 7:
        return struct.pack('>i', len(value))+value
    if kind == 8:
        raw = value.encode('utf-8')
        return struct.pack('>H', len(raw))+raw
    if kind == 9:
        subtype, rows = value
        return struct.pack('>bi', subtype, len(rows))+b''.join(encode(subtype, row) for row in rows)
    if kind == 10:
        return b''.join(struct.pack('>b', subtype)+encode(8, name)+encode(subtype, row)
                        for name, (subtype, row) in value.items())+b'\0'
    if kind in (11, 12):
        return struct.pack('>i', len(value))+b''.join(struct.pack('>i' if kind == 11 else '>q', row) for row in value)
    raise ValueError(kind)


def create_fixture():
    parser = Nbt(gzip.decompress(TEMPLATE.read_bytes()))
    kind, name = parser.scalar('b'), parser.read(8)
    root = parser.read(kind)
    if kind != 10 or root['Data'][0] != 10:
        raise ValueError('A complete vanilla level.dat compound is required')
    data = root['Data'][1]
    if data['DataVersion'] != (3, 3955):
        raise ValueError('Fixture template must match the actual1.21.1 data version')
    for key in ['Player', 'CustomBossEvents', 'ScheduledEvents']:
        data.pop(key, None)
    changes = {'LevelName':(8,'solar-grenade-full'), 'SpawnX':(3,0), 'SpawnY':(3,80),
        'SpawnZ':(3,0), 'SpawnAngle':(5,0.0), 'Time':(4,0), 'DayTime':(4,6000),
        'GameType':(3,1), 'Difficulty':(1,2), 'DifficultyLocked':(1,0),
        'allowCommands':(1,1), 'hardcore':(1,0), 'initialized':(1,1),
        'raining':(1,0), 'thundering':(1,0), 'rainTime':(3,0), 'thunderTime':(3,0),
        'clearWeatherTime':(3,2147483647), 'LastPlayed':(4,0)}
    data.update(changes)
    rules = data['GameRules'][1]
    for key, value in {'doDaylightCycle':'false', 'doWeatherCycle':'false', 'doMobSpawning':'false',
                       'announceAdvancements':'false', 'keepInventory':'true', 'fallDamage':'false'}.items():
        rules[key] = 8, value
    FIXTURE.parent.mkdir(parents=True, exist_ok=True)
    payload = gzip.compress(struct.pack('>b', kind)+encode(8, name)+encode(kind, root), mtime=0)
    FIXTURE.write_bytes(payload)
    receipt = dict(template=pin(TEMPLATE), fixture=pin(FIXTURE), data_version=3955,
        world_name='solar-grenade-full', copied_chunks=False, copied_players=False,
        game_started=False, tests_run=False, source_only_file_preparation=True)
    FIXTURE.with_suffix('.json').write_text(json.dumps(receipt, indent=2)+'\n')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--create-fixture', action='store_true')
    parser.add_argument('--prepare-world', action='store_true')
    args = parser.parse_args()
    if args.create_fixture:
        create_fixture()
    if args.prepare_world:
        payload = FIXTURE.read_bytes()
        if DESTINATION.exists():
            if DESTINATION.read_bytes() != payload:
                raise FileExistsError('An existing full-grenade world is preserved; choose a fresh run directory')
        else:
            DESTINATION.parent.mkdir(parents=True, exist_ok=True)
            DESTINATION.write_bytes(payload)
        print(json.dumps(dict(world=pin(DESTINATION), game_started=False, tests_run=False)))
    elif args.create_fixture:
        print(json.dumps(dict(fixture=pin(FIXTURE), game_started=False, tests_run=False)))


if __name__ == '__main__':
    main()
