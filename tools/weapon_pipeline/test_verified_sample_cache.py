import json
from pathlib import Path
import tempfile
import unittest
from source_motion import sha
from verified_sample_cache import seed


class VerifiedCacheTests(unittest.TestCase):
    def test_even_matching_compatibility_samples_are_rejected_without_writes(self):
        with tempfile.TemporaryDirectory() as tmp:
            base=Path(tmp);root=base/'new/runs/current';source=root/'source/player_motion'
            raw=source/'raw';raw.mkdir(parents=True)
            for tag in ('rig','skeleton','good','changed','transfer'):(raw/(tag+'.bin')).write_bytes(tag.encode())
            old=base/'old/runs/previous/animation_research/player_decoded';old.mkdir(parents=True)
            rows=[]
            for tag in ('good','changed','transfer'):
                data=(tag+' samples').encode();(old/(tag+'.npz')).write_bytes(data)
                rows.append(dict(tag=tag,sha256=sha(tag.encode()),sample_sha256=sha(data),shared_control_transfer=tag=='transfer'))
            (raw/'changed.bin').write_bytes(b'new source')
            report=dict(rig='rig',skeleton='skeleton',rig_sha256=sha(b'rig'),skeleton_sha256=sha(b'skeleton'),
                decoder_sha256=sha(Path(__file__).with_name('decode_latest.py').read_bytes()),clips=rows)
            (old/'decode_report.json').write_text(json.dumps(report))
            before={p.relative_to(base):p.read_bytes() for p in base.rglob('*') if p.is_file()}
            out=root/'animation_research/player_decoded'
            with self.assertRaisesRegex(NotImplementedError,'PIPE-02'):seed(root,source,'rig','skeleton',out)
            self.assertFalse(out.exists())
            self.assertEqual(before,{p.relative_to(base):p.read_bytes() for p in base.rglob('*') if p.is_file()})
            out.mkdir(parents=True);(out/'decode_report.json').write_text(json.dumps(report));(out/'user-edited.npz').write_bytes(b'preserve')
            before={p.relative_to(base):p.read_bytes() for p in base.rglob('*') if p.is_file()}
            with self.assertRaisesRegex(NotImplementedError,'PIPE-02'):seed(root,source,'rig','skeleton',out)
            self.assertEqual(before,{p.relative_to(base):p.read_bytes() for p in base.rglob('*') if p.is_file()})


if __name__=='__main__':unittest.main()
