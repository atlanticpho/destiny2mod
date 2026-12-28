"""Read Wayfarer-owned channel expressions, without mistaking a channel for an FX asset.

Latest S80809597 puts its S808095A9 channels at +0x148. The older public
layout's +0x138 is now a provider array (S808095B0), not the channel list.
"""
import json
import struct
import sys
from pathlib import Path

ROOT=Path(__file__).resolve().parents[2]
sys.path.insert(0,str(ROOT/'tools/ghost'))
sys.path.insert(0,str(ROOT/'tools/weapon_pipeline'))
from decode_sequences import Source
from decode_action_selectors import fnv

def main():
    source=Path('E:/A1/mobility/sparrow/presentation/graph')
    s=Source(source,'80C455F6')
    body=s.relative(24)
    s.require(s.reference==0x80809B06 and s.u32(body-4)==0x80809597,'channel component schema')
    rows=s.array(body+0x148,0x808095A9,112)
    providers=s.array(body+0x138,0x808095B0,32)
    named=['fx_engine','anim_jet_steering','boost_hover_composite','vehicle_boost_output_power',
        'vehicle_boost_output_power_interpolated','vehicle_boost_interpolated','linear_speed']
    names={fnv(n):n for n in named}
    def record(index):
        row=rows[index];code=s.array(row+8,0x80800009,1)
        constants=s.array(row+24,0x80800090,16)
        inputs=s.array(row+56,0x80800007,4)
        refs=[s.u32(i) for i in inputs]
        s.require(all(i<len(rows) for i in refs),'channel input index')
        return dict(index=index,offset=row,hash=f'{s.u32(row):08X}',name=names.get(f'{s.u32(row):08X}'),
            bytecode_hex=bytes(s.data[i] for i in code).hex(),
            constants=[list(struct.unpack_from('<4f',s.data,i)) for i in constants],
            input_indices=refs,
            raw_descriptor_hex=s.data[row+40:row+112].hex(),
            provider_binding_interpreted=False)
    channels=[record(i) for i in range(len(rows)) if f'{s.u32(rows[i]):08X}' in names]
    seen={c['index'] for c in channels};pending=list(channels)
    while pending:
        for index in pending.pop()['input_indices']:
            if index not in seen:
                seen.add(index);value=record(index);channels.append(value);pending.append(value)
    engine=next(c for c in channels if c['name']=='fx_engine')
    s.require(engine['bytecode_hex']=='4a002955284a010142004201164c00','engine expression changed')
    result=dict(component=s.tag,source_sha256=s.sha,schema='80809597',definition_offset=body,
        channel_array_offset=body+0x148,channel_count=len(rows),provider_count=len(providers),
        channels=sorted(channels,key=lambda c:c['index']),
        findings=['fx_engine is a scalar expression depending on channels 26 and 21, not a particle resource tag.',
            'Channel 21 is the named vehicle_boost_output_power input; channel 26 remains unnamed.',
            'anim_jet_steering depends on channels 30 and 26; original engine-input providers must be resolved before runtime use.'],
        particle_branch_selected=False,nozzle_transform_verified=False,runtime_installed=False)
    (ROOT/'docs/mobility/engine-channel-audit.json').write_text(json.dumps(result,indent=2)+'\n',encoding='utf8')
    print(dict(channels=len(rows),providers=len(providers),traced=len(channels),fx_engine_offset=engine['offset'],runtime_installed=False))

if __name__=='__main__':main()
