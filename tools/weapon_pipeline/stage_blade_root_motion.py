"""Publish only AD86's independently owned 8B42 actor trajectory.

The codec is original data/math. Applying Source Z to the accepted MC actor is
an explicit MC_adapter; the original creator and movement dispatch are unknown.
"""
import argparse, hashlib, json, sys
from pathlib import Path
ROOT = Path(__file__).resolve().parents[2]
sys.path[:0] = [str(ROOT/'tools/destiny_skill_assets/latest'),
               'E:/destiny2mod-workspace/toolchains/research-python/weapon']
import numpy as np
from decode_current_auxiliary_motion import parse_independent_type2
from trace_player import resource
import current_control_codec as codec

RAW_SHA = 'be07d51f279a4944d058fbdb49e0e4c103adbe040cfebf8c4b1add9f2d6226b9'
def run(raw_path, output):
    raw = raw_path.read_bytes()
    if hashlib.sha256(raw).hexdigest() != RAW_SHA: raise ValueError('Changed AD86 source')
    own = parse_independent_type2(raw, resource(raw, 0x60)[1], 60)
    rotation, position = own['tracks']
    for frame in np.linspace(0, 59, 237):
        if not np.array_equal(codec.evaluate(rotation, frame, 60), [0,0,0,-1]):
            raise ValueError('Original root rotation is no longer identity')
        if np.any(codec.evaluate(position, frame, 60)[:2] != 0):
            raise ValueError('Original trajectory contains horizontal motion')
    obj = dict(schema=1, source='80A8AD86', raw_sha256=RAW_SHA,
        resource_offset=0x60, codec='80808B42', frames=60, source_hz=30,
        source_rotation_xyzw=[0,0,0,-1], source_horizontal_zero=True,
        translation=dict(words=position['words'].tolist(), ranges=position['range'].tolist(),
            offsets=position['offset'].tolist(), word_offset=position['word_offset'],
            words_sha256=hashlib.sha256(position['words'].tobytes()).hexdigest()),
        MC_adapter=dict(action=141, duration_ticks=40,
            source_frame='accepted_elapsed_ticks * 59 / 40', axis='source_Z_to_MC_Y_only',
            scale='NativeSkillMetric.blocks', original_creator_recovered=False,
            original_movement_dispatch_recovered=False))
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(json.dumps(obj, separators=(',', ':'))+'\n', encoding='utf-8')
    print(json.dumps(dict(output=str(output), sha256=hashlib.sha256(output.read_bytes()).hexdigest(), bytes=output.stat().st_size)))

if __name__ == '__main__':
    p=argparse.ArgumentParser();p.add_argument('--raw',required=True,type=Path);p.add_argument('--output',required=True,type=Path)
    a=p.parse_args();run(a.raw,a.output)
