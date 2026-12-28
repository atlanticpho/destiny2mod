"""Recovered barrel firing gates, without replacing native scheduling inputs.

The firing channel is a boolean lifecycle value, not shot-age / cooldown.
These primitives correspond to bounded SK2999 instruction windows. A caller
must supply confirmed shot events, native phase state and evaluated source
providers; the module does not infer them from a weapon class or an RPM.
"""
import math
from hud_graphics import f32


def _finite(value):
    value = f32(value)
    if not math.isfinite(value):
        raise ValueError('Nonfinite source firing input')
    return value


def burst_gate(minimum, maximum, shot_count, forced_stop=False):
    """CBC8F0: slots 22/23 and 24/25; zero means no bound.

    Providers are converted with CVTTSS2SI, not rounded. The first result
    permits ending the phase when the trigger is released. The second forces
    ending it, including the separate source stop bit.
    """
    minimum, maximum = (int(_finite(v)) for v in (minimum, maximum))
    if not -(2**31) <= shot_count < 2**31:
        raise ValueError('Shot counter outside signed source width')
    if minimum and shot_count < minimum:
        allow_release, reached_maximum = False, False
    elif maximum and shot_count >= maximum:
        allow_release, reached_maximum = False, True
    else:
        allow_release, reached_maximum = True, False
    return allow_release, bool(reached_maximum or forced_stop)


def firing_output(events, phase, remaining, shot_count):
    """CBF328: phase 1 or successful-shot event bits 0/1 drive the channel."""
    remaining = _finite(remaining)
    return bool(events & 3 or (phase == 1 and (remaining != 0 or shot_count != 0)))


def rate_interval(source_rate):
    """CB43E0: reciprocal source rate, with its exact near-zero sentinel."""
    source_rate = _finite(source_rate)
    return 10000000.0 if abs(source_rate) < f32(.0001) else f32(1.0/source_rate)


def exit_phase(total_recovery, active_recovery, interrupted):
    """CB5E4D: select phase 2/3/4 from evaluated source recovery providers."""
    total_recovery, active_recovery = map(_finite, (total_recovery, active_recovery))
    return ((3 if interrupted else 2), active_recovery) if active_recovery > 0 else (4, total_recovery)


def after_successful_shot(*, minimum, maximum, shot_count, trigger, forced_stop,
                          firing_mode, source_rate, total_recovery, active_recovery):
    """CD064B..CD06D0 after the original successful-shot counter increment.

    Mode 1 consumes the trigger bit. Other modes retain the supplied bit.
    No new duration is invented: continuing phase 1 uses CB43E0; exiting uses
    the caller's evaluated source recovery providers (CB3BB0).
    """
    trigger = bool(trigger and firing_mode != 1)
    allow_release, stop = burst_gate(minimum, maximum, shot_count, forced_stop)
    if stop or (allow_release and not trigger):
        phase, remaining = exit_phase(total_recovery, active_recovery, forced_stop)
    else:
        phase, remaining = 1, rate_interval(source_rate)
    return dict(trigger=trigger, phase=phase, remaining=remaining)


def source_provider_program(root):
    """Export the owned translation expressions and typed barrel defaults.

    Zero count values are retained. In particular an automatic rifle's zero
    maximum must not be rejected as an invalid projectile / burst count.
    Missing expressions remain explicit; they are not replaced with API RPM.
    """
    from pathlib import Path
    from source_motion import read
    from source_gameplay import inspect
    from source_translation_expressions import lower
    from source_barrel_recoil import discover
    root = Path(root)
    gameplay = inspect(root, read(root/'api_inventory.json'), recoil_only=True)
    group_hash = gameplay.get('selected_group')
    owners = [(o, g) for o in gameplay['owners'] for g in o['groups'] if g['hash'] == group_hash]
    if len(owners) != 1:
        raise ValueError('Missing or ambiguous selected source translation group')
    owner, group = owners[0]
    expressions, writers = lower(owner, group)
    barrel = discover(root/'source')
    defaults = {r['index']: r for r in barrel['property_defaults']}
    slots = []
    for index in (0, 1, 2, 3, 4, 5, 22, 23, 24, 25, 28, 29):
        key = (2, index, -1, '811C9DC5', 0)
        row = dict(index=index, default=defaults[index], expression=expressions.get(key))
        if key in writers:
            row['writer_offset'] = writers[key]['offset']
        slots.append(row)
    return dict(schema=1, source_component=owner['tag'], source_sha256=owner['sha256'],
                group=group_hash, barrel_component=barrel['component'],
                barrel_source_sha256=barrel['source_sha256'], providers=slots,
                consumers=dict(rate='00CB3FC0', bounds='00CBC8F0', recovery='00CB3BB0'),
                trigger=source_trigger(root/'source'),
                bounds_zero_means_unlimited=True, full_scheduler_executed=False,
                latest_executable_parity_verified=False, runtime_installed=False)


def decode_trigger(data, body, declaration, tag, profile='latest'):
    """Owned trigger; three interface records precede hip / ADS mode bytes.

    CF1945/CF194F copy old definition +58/+59 to runtime +108/+109.
    CBDD70 selects the latter pair. New interface records grow by eight bytes
    apiece: the modes are +70/+71, rather than a guessed whole-object delta.
    """
    import struct
    from source_barrel_recoil import owned_pair
    from source_motion import sha
    profiles = {'latest': (0x80802a9c,0x80802a9d,32,31),
                'sk2999': (0x8080388a,0x8080388b,24,29)}
    if profile not in profiles:
        raise ValueError('Unsupported trigger profile')
    instance,definition,width,flags = profiles[profile]
    field=declaration['fields']['trigger']
    if field['schema']!=f'{definition:08X}' or field['flags']!=flags:
        raise ValueError('Unexpected declared trigger type')
    base=body+field['offset'];mode_offset=base+16+3*width
    if mode_offset+8>len(data):
        raise ValueError('Trigger modes outside component')
    pair=owned_pair(data,base,tag,instance,definition)
    interfaces=[]
    for index in range(3):
        at=base+16+index*width
        relative,accessor=struct.unpack_from('<qI',data,at)
        if at+relative!=base or accessor==0xffffffff or any(data[at+12:at+width]):
            raise ValueError('Trigger interface owner / reserved fields mismatch')
        interfaces.append(dict(offset=at,accessor=f'{accessor:08X}',owner_offset=base))
    hip,ads,input_kind=data[mode_offset:mode_offset+3]
    if hip not in (0,1,2) or ads not in (0,1,2) or input_kind not in (0,1,2):
        raise ValueError('Unsupported source trigger enum')
    return dict(component=tag,source_sha256=sha(data),declared_member=field,owner=pair,
        interfaces=interfaces,mode_offset=mode_offset,hip_mode=hip,ads_mode=ads,
        input_kind=input_kind,mode_block_raw=data[mode_offset:mode_offset+8].hex(),
        mode_one_consumes_trigger_after_success=True,
        definition_to_runtime_consumer='00CF1780',barrel_binding_consumer='00CD11C0',
        runtime_selector_consumer='00CBDD70',
        mode_runtime_offsets=['0x108','0x109'],old_definition_offsets=['0x58','0x59'],
        latest_definition_offsets=['0x70','0x71'],native_input_scheduler_complete=False)


def source_trigger(source):
    from pathlib import Path
    from source_motion import read, component_body
    from source_named_fields import decode_class
    from hud_program_links import checked_raw
    source=Path(source);results=[]
    for entry in read(source/'components.json'):
        data=checked_raw(source,entry['hash'],0x80809b06)
        if data is None:continue
        body,schema=component_body(data)
        if not 0x80810000<=schema<0x82000000:continue
        definition=checked_raw(source,f'{schema:08X}',0x80800000)
        if definition is None:continue
        declaration=decode_class(definition)
        if 'trigger' not in declaration['fields']:continue
        results.append(decode_trigger(data,body,declaration,entry['hash']))
    if len(results)!=1:raise ValueError('Missing or ambiguous owned trigger')
    return results[0]
