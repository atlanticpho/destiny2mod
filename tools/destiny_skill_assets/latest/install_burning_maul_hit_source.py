"""Install only the selected four Maul hit records and strict source reader."""
from pathlib import Path
import argparse,hashlib,subprocess,sys
ROOT=Path(__file__).resolve().parents[3]
SOURCE=Path('E:/A2/solar_burning_maul_20261018_run1/melee_damage_followup')
PINS={'native_burning_maul_hits.json':'3dc7863d5a4820e827a69a5e7cb2751ba3724bcb153180e2a0864cd9c3c49a93',
      'selected_hit_reader_proof.json':'78db3e023b228f19ff046587933150fdba6d7c42640c4de4205dd494e92506fe',
      'prepare_burning_maul_hit_source.py':'5e589c4a41031dae4775ff451546ebc9bad28909555001f7732a8b8c7efe92c5',
      'NativeBurningMaulHitSource.java':'2224b730d8daacfaa01afdbaefe7a5930eb1f0652ff0dda0d91bf44a5152cfbd'}

def main():
    ap=argparse.ArgumentParser();ap.add_argument('--install',action='store_true');a=ap.parse_args()
    for name,h in PINS.items():
        assert hashlib.sha256((SOURCE/name).read_bytes()).hexdigest()==h
    subprocess.run([sys.executable,str(SOURCE/'prepare_burning_maul_hit_source.py'),'--check'],cwd=ROOT,check=True)
    for name,target in [('native_burning_maul_hits.json','src/main/resources/data/destiny2mod/native_burning_maul_hits.json'),
                        ('NativeBurningMaulHitSource.java','src/main/java/com/atlanticpho/destiny2mod/ability/NativeBurningMaulHitSource.java')]:
        b=(SOURCE/name).read_bytes();p=ROOT/target
        if p.exists():assert p.read_bytes()==b,('Changed production hit source',p)
        else:
            assert a.install,('Not installed',p)
            p.write_bytes(b)
    print('PASS selected Maul hit source installed; not whole-spin range, native health conversion, or visual acceptance')
if __name__=='__main__':main()
