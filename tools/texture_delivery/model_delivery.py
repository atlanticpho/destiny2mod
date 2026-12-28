"""After model_blocks.py run with --classpath <LWJGL core, stb and platform natives>.
--verify requires only the Python standard library. PNGs are authoring inputs only.
"""
import argparse, hashlib, json, subprocess, tempfile, zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
BASE = ROOT / 'src/modelBlocks'
TARGET = BASE / 'resources/assets/destiny2mod/model_blocks'
INDEX = TARGET / 'index.tsv'


def digest(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def deliver(classpath, jar):
    outputs = json.loads((ROOT / 'src/optimized/outputs.json').read_bytes())
    manifest = json.loads((BASE / 'index.json').read_bytes())
    previews, rows, seen = {}, {}, set()
    for key, row in sorted(manifest.items()):
        if not row.get('output'):
            continue
        path = 'assets/destiny2mod/' + key
        png = ROOT / ('src/optimized/resources' if path in outputs else 'src/main/resources') / path
        sha = row['source']
        if digest(png) != sha:
            raise ValueError(f'Outdated source {key}')
        if sha not in seen and digest(TARGET / (sha + '.dds')) != row['output']:
            raise ValueError(f'Outdated DDS {key}')
        seen.add(sha)
        if key.startswith(('textures/entity/fallen/', 'textures/entity/cabal/')) and max(row['width'], row['height']) > 256:
            previews[sha] = png, TARGET / 'preview' / (sha + '.dds')
        rows[key] = (sha, row['output'])
    if classpath:
        (TARGET / 'preview').mkdir(exist_ok=True)
        with tempfile.TemporaryDirectory() as tmp:
            work = Path(tmp) / 'jobs.tsv'
            work.write_text(''.join(f'{p}\t{q}\n' for p, q in previews.values()), encoding='utf8')
            subprocess.run(['java', '-cp', classpath, str(Path(__file__).with_name('ModelPreviews.java')), str(work)], check=True)
    small = {sha: digest(q) for sha, (_, q) in previews.items()}
    data = ''.join(f'{k}\t{s}\t{out}\t{small.get(s, "-")}\n' for k, (s, out) in rows.items())
    if classpath:
        INDEX.write_bytes(data.encode())
    elif INDEX.read_text(encoding='utf8') != data:
        raise ValueError('Stale model delivery index')
    if jar:
        prefix = 'assets/destiny2mod/'
        model = prefix + 'model_blocks/'
        expected = {model + sha + '.dds': out for sha, out in rows.values()}
        expected.update({model + 'preview/' + sha + '.dds': value for sha, value in small.items()})
        with zipfile.ZipFile(jar) as archive:
            names = set(archive.namelist())
            if len(names) != len(archive.infolist()) or names.intersection(prefix + k for k in rows):
                raise ValueError('Duplicate entries or converted PNGs in archive')
            if archive.read(model + 'index.tsv') != INDEX.read_bytes():
                raise ValueError('Incorrect packaged delivery index')
            if {k for k in names if k.startswith(model) and k.endswith('.dds')} != set(expected):
                raise ValueError('Incorrect packaged model set')
            for k, value in expected.items():
                if hashlib.sha256(archive.read(k)).hexdigest() != value:
                    raise ValueError('Incorrect packaged DDS ' + k)
    print(len(rows), 'paths', len(seen), 'model DDS', len(small), 'previews')


if __name__ == '__main__':
    parser = argparse.ArgumentParser()
    group = parser.add_mutually_exclusive_group(required=True)
    group.add_argument('--verify', action='store_true')
    group.add_argument('--classpath')
    parser.add_argument('--jar', type=Path)
    args = parser.parse_args()
    deliver(args.classpath, args.jar)
