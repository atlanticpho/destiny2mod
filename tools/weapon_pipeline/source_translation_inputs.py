"""Original translation input slots to owned raw investment-stat hashes.

Member names describe output curves, not their input domain: rocket
``accuracy_table`` is driven by blast radius. SK2999 F29780's switch reads
the global stat-index table; 12EAE40 then fills 32-byte provider slots from
the investment array. The latest table is independently tied to this ABI by
ten declaration-backed inputs and the raw StatDefinitionMap. The current
989380 factory separately verifies all 25 current slots, including heat.
"""
from functools import lru_cache
import hashlib
import json
from pathlib import Path
import struct


@lru_cache(maxsize=1)
def _registry():
    folder=Path(__file__).parent
    registry=json.loads((folder/'native_translation_inputs.json').read_text(encoding='utf-8'))
    proof=registry['native_factory']
    raw=folder/'evidence/native_translation_inputs'
    def verified_file(key):
        record=proof[key];data=(raw/(record['tag']+'.bin')).read_bytes()
        if hashlib.sha256(data).hexdigest()!=record['sha256']:
            raise ValueError('Translation input source SHA mismatch: '+record['tag'])
        return data
    global_data=verified_file('global_table');stats_data=verified_file('stat_definitions')
    stat=proof['stat_definitions'];count=struct.unpack_from('<Q',stats_data,8)[0]
    if count!=stat['count'] or stat['first_record']+count*stat['record_stride']!=len(stats_data):
        raise ValueError('Changed source stat definition layout')
    hashes=[struct.unpack_from('<I',stats_data,stat['first_record']+i*stat['record_stride'])[0] for i in range(count)]
    offsets=proof['input_relative_offsets'];base=proof['global_table']['table_offset']
    if proof['factory_rva']!='00F29780' or offsets!=[i+8+(i>=6) for i in range(20)]:
        raise ValueError('Changed original factory dispatch')
    # This cross-version correspondence is explicit. Do not reuse the old
    # global's absolute offsets or pretend every engine input has been proved.
    for key in proof['independent_declaration_inputs']:
        binding=registry['inputs'][str(key)]
        if len({e['definition'] for e in binding.get('evidence',[])})<2:
            raise ValueError('Missing independent source declaration')
        index=global_data[base+offsets[key]]
        if hashes[index]!=binding['stat_hash']:
            raise ValueError('Latest global table contradicts declared input')
    for key,binding in registry['inputs'].items():
        if not binding.get('native_factory'):continue
        index=int(key);source_index=global_data[base+offsets[index]]
        if source_index!=binding['native_factory']['investment_index'] or hashes[source_index]!=binding['stat_hash']:
            raise ValueError('Factory/stat definition input mismatch')
    return registry


def input_bindings(schema='80802BDF'):
    registry=_registry()
    if schema!=registry['schema']:return {}
    result={int(key):value for key,value in registry['inputs'].items()
            if value.get('native_factory') or len({e['definition'] for e in value.get('evidence',[])})>=2}
    from current_translation_inputs import bindings
    for key,value in bindings().items():
        if key in result and result[key]['stat_hash']!=value['stat_hash']:
            raise ValueError('Current and declared translation input domains disagree')
        result[key]={**value,**result.get(key,{}),'current_native_factory':value['current_native_factory']}
    return result


def input_binding(index,schema='80802BDF'):
    return input_bindings(schema).get(index)
