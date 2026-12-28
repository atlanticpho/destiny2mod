"""Check the native flight resource without exporting obsolete authored clips."""
import hashlib
import json
from pathlib import Path
ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / 'src/main/resources/assets/destiny2mod'
profile = json.loads((ASSETS / 'arc/thundercrash_controls.json').read_bytes())
assert profile['inventory_hash'] == 119041298
assert profile['action'] == '1C22E18E' and profile['bank_row'] == 1667
assert len(profile['curves']) == 6
for row in profile['source_byte_equivalence']:
    assert hashlib.sha256(Path(row['current_path']).read_bytes()).hexdigest() == row['sha256']
    assert hashlib.sha256(Path(row['old_path']).read_bytes()).hexdigest() == row['sha256']
assert not (ASSETS / 'guardian_animations/thundercrash_flight.json').exists()
assert not (ASSETS / 'guardian_animations/thundercrash_cast.json').exists()
assert not (ASSETS / 'guardian_animations/thundercrash_impact.json').exists()
assert not (ROOT / 'tools/build_thundercrash_assets.py').exists()
for key,suffix in [('78fe3586','aad4'),('39961203','aae7'),('1c11f22c','aafc'),('08974143','aaed')]:
    clip=json.loads((ASSETS/'guardian_animations'/f'native_245048_priority_action_{key}_{suffix}.json').read_bytes())
    assert clip['complete_clip_decoded'] and clip['native_auxiliary_math'] and clip['current_bytes_equal_decoder'],key
print('PASS: six original flight curves, verified complete entry/contact clips, no legacy cast/flight/impact export')
