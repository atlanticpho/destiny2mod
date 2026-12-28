"""Export an owned native action scalar, preserving its action-time domain.

The runtime consumer is 104F1F0 -> 1050BD0 -> 1046C30. Its phase is
multiplied by the source frame COUNT, unlike skeletal (frames - 1) sampling.
This helper admits only scalar channels verified through that actual lookup.
"""
from bisect import bisect_right
import copy
import hashlib
import json
import math
from source_action_channels import ActionChannelDecoder, describe
from source_motion import sha, read


def _content_sha256(row):
    fields={k:row[k] for k in ('input_hash','source_clip_sha256','source_frames','sample_frames','values')}
    return hashlib.sha256(json.dumps(fields,sort_keys=True,separators=(',',':'),allow_nan=False).encode()).hexdigest()


def export(assets, clip, parameter, input_hash, oracle=None, cache=None):
    from native_original_oracle import OriginalOracle, IMAGE_SHA256
    input_hash=input_hash.upper()
    data = assets.load(clip)
    identity = (sha(data), input_hash.upper())
    if cache is not None and identity in cache:
        row = copy.deepcopy(cache[identity])
        row.update(clip=clip, parameter=parameter)
        return row
    desc = describe(data, clip)
    if input_hash not in desc['names']:
        raise ValueError('Selected action clip does not own requested input ' + input_hash)
    index = desc['names'].index(input_hash)
    if not any(block['kind'] == 'scalar' and index in block['channels'] for block in desc['blocks']):
        raise ValueError('Requested action input is not a scalar')
    frames = desc['frames']
    if frames < 1:
        raise ValueError('Empty source action')
    decoder = oracle if isinstance(oracle, ActionChannelDecoder) else ActionChannelDecoder(oracle or OriginalOracle())
    points = {}
    def at(frame):
        if frame not in points:
            values = decoder.sample(data, desc, frame)[input_hash]
            if any(x != values[0] for x in values):
                raise ValueError('Scalar source did not replicate all four lanes')
            points[frame] = values[0]
        return points[frame]
    # Quarter-source-frame starting grid, refined only when source arithmetic
    # needs it. Never rescale the action curve to the skeletal sample domain.
    times = [i / 4 for i in range((frames - 1) * 4 + 1)]
    times.append(float(frames))
    accepted = []; maximum_error = 0.; checked = 0
    def segment(a, b, depth=0):
        nonlocal maximum_error, checked
        va, vb = at(a), at(b)
        errors = [abs(at(a + (b-a)*f) - (va + (vb-va)*f)) for f in (.25, .5, .75)]
        checked += 3
        if max(errors) > 1e-7:
            if depth >= 12:
                raise ValueError('Native action scalar cannot meet runtime sampling precision')
            segment(a, (a+b)/2, depth+1); segment((a+b)/2, b, depth+1)
        else:
            maximum_error = max(maximum_error, *errors)
            accepted.append(a)
    for a,b in zip(times,times[1:]): segment(a,b)
    accepted.append(times[-1])
    lookup_count = 0
    for t in accepted:
        result = decoder.lookup(data,desc,input_hash,t/frames)
        if result is None or max(abs(x-at(t)) for x in result) > 1e-6:
            raise ValueError('Native action lookup disagrees with named scalar sampling')
        lookup_count += 1
    row = dict(clip=clip,parameter=parameter,input_hash=input_hash,
        source_clip_sha256=sha(data),source_frames=frames,
        sample_frames=accepted,values=[at(t) for t in accepted],
        proof=dict(native_image_sha256=IMAGE_SHA256,
            functions=['0104F1F0','01050BD0','01046C30'],
            native_lookup_executed=True,native_lookup_checks=lookup_count,
            interpolation_probe_count=checked,maximum_interpolation_error=maximum_error,
            lookup_time='clamp(action_normalized_phase,0,1) * source_frame_count',
            latest_executable_parity_verified=False))
    row['proof']['curve_content_sha256']=_content_sha256(row)
    if cache is not None: cache[identity]=copy.deepcopy(row)
    return row


def validate(assets, row):
    """Validate export ownership and its immutable sampled-curve receipt."""
    from native_original_oracle import IMAGE_SHA256
    data=assets.load(row['clip']);desc=describe(data,row['clip'])
    parameter=read(assets.root/'converted/source_animation_parameters.json')['parameters'][row['parameter']]
    if parameter['status']!='action_input' or parameter['input_hash']!=row['input_hash']:
        raise ValueError('Action scalar parameter is not the source-owned named input')
    if sha(data)!=row['source_clip_sha256'] or desc['frames']!=row['source_frames']:
        raise ValueError('Action scalar belongs to different source bytes')
    index=desc['names'].index(row['input_hash'])
    if not any(b['kind']=='scalar' and index in b['channels'] for b in desc['blocks']):
        raise ValueError('Action scalar mask changed')
    proof=row['proof'];times=row['sample_frames'];values=row['values']
    if (len(times)!=len(values) or len(times)<2 or times[0]!=0 or times[-1]!=desc['frames']
            or any(a>=b for a,b in zip(times,times[1:])) or not all(math.isfinite(x) for x in times+values)):
        raise ValueError('Invalid source scalar sampling domain')
    if (proof['native_image_sha256']!=IMAGE_SHA256 or not proof['native_lookup_executed']
            or proof['maximum_interpolation_error']>1e-7
            or proof['curve_content_sha256']!=_content_sha256(row)):
        raise ValueError('Action scalar native proof no longer matches exported values')


def sample(row, phase):
    """Reference runtime sampling; no shared/global action-parameter state."""
    if not math.isfinite(phase): raise ValueError('Nonfinite action phase')
    frame=max(0.,min(1.,phase))*row['source_frames']
    times=row['sample_frames'];values=row['values']
    hi=bisect_right(times,frame)
    if hi==0:return values[0]
    if hi==len(times):return values[-1]
    lo=hi-1;alpha=(frame-times[lo])/(times[hi]-times[lo])
    return values[lo]+(values[hi]-values[lo])*alpha
