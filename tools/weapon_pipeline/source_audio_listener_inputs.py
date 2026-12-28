"""Current native audio owner/relation inputs and explicit MC host adapters.

39 is published by the audio object, outside the weapon object-channel graph.
The relation input must instead have its actual parent import in the selected
weapon graph; sharing a hash alone is not accepted as a binding.
"""
CURRENT_IMAGE_SHA = '351483e739e9261ce95a2526c7ceac0a841884fe5efaf94eccaadb735dc96031'
HOST_INPUTS = {
    '39FD3B24': 'Current native audio root-actor/listener-owner match (1 local, 0 other); MC listener identity adapter',
    'D6FA8024': 'Owned parent.E729F6E8 relation import; current native actor/listener team relation (0 other, 1 allied, 2 unavailable); MC isAlliedTo adapter',
}


def global_channel(key, index):
    if key != '39FD3B24':
        return None
    return dict(index=index, hash=key, status='engine_leaf', inputs=[],
        component='current_native_audio_owner', component_sha256=CURRENT_IMAGE_SHA,
        source_kind='audio_object_global_parameter',
        source_owner_resolver_rva='00643340', source_listener_resolver_rva='00A89420',
        source_publisher_rva='00A8D520', source_publisher_window=['00A8E23D','00A8E27F'],
        source_float_table_rva='022744B8', source_float_table=[1., 0.],
        original_game_engine_executed=False, host_adapter=HOST_INPUTS[key])


def relation_binding(graph):
    row = graph['channels']['D6FA8024']
    imports = [entry for entry in graph['namespace_tables']['parent']
               if entry['namespace'] == '5F6317D5' and entry['hash'] == 'E729F6E8'
               and entry['target_hash'] == row['hash'] and entry['channel_index'] == row['index']]
    alias = graph['channels'].get('E729F6E8', {})
    if (len(imports) != 1 or row['status'] != 'engine_leaf'
            or alias.get('status') != 'decoded' or alias.get('inputs') != ['D6FA8024']
            or alias.get('bytecode') != '4a004c00'):
        raise ValueError('Audio relation input lacks its original parent.E729F6E8 import/alias')
    return dict(current_image_sha256=CURRENT_IMAGE_SHA, component=graph['component'],
        component_sha256=graph['sha256'], parent_import=imports[0],
        source_producer_callers=['00BD3120', '00BDA4A0', '00BE3F30'],
        source_actor_relation_getter_rva='01814C70', source_relation_matrix_rva='01650210',
        original_game_engine_executed=False, host_adapter=HOST_INPUTS['D6FA8024'])
