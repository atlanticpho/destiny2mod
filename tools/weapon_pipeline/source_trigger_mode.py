"""Apply an explicit selected intrinsic trigger effect from API resource text.

This establishes the input adapter, not a claim to decode the native repeat VM.
Do not use RPM or weapon subtype to infer a full-auto intrinsic.
"""
import re


def apply(item, data):
    evidence = []
    for socket in item.get('sockets', []):
        for plug in socket.get('plugs', []):
            if plug.get('hash') != socket.get('initial'):
                continue
            text = plug.get('description', '')
            if re.search(r'(?:can be fired|fires|fire) (?:in )?full[- ]auto|可进行全自动射击|可全自动射击', text, re.I):
                evidence.append(dict(plug_hash=plug['hash'], socket=socket.get('index'), description=text))
    if evidence and data.get('fire_mode') == ['semi']:
        data['fire_mode'] = ['auto']
        data['source_trigger_binding'] = dict(mode='auto', source='selected API plug explicit effect', evidence=evidence)
    return evidence
