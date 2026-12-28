"""Shared CUI layout geometry. Extraction is independent of MC state selection."""
from source_motion import sha

LAYOUT = '80A9F033'
CENTER_DOT = '80A9F02F'


def shared_dot_resource(source):
    """Compile the referenced node once. Never substitute the sprint caret."""
    import json
    from hud_program_links import checked_raw
    from hud_cui_links import decode_layout
    from hud_input_contract import ROOT_LAYOUT
    from hud_mc_reticles import compile_program
    result = extract(source)
    if result['status'] != 'source_geometry_available':
        raise ValueError('Shared HUD layout node unavailable')
    root=checked_raw(source,ROOT_LAYOUT,0x80803c6f)
    if root is None:raise ValueError('Missing root for shared HUD widget')
    result['source_link']['inputs']=shared_dot_inputs(
        decode_layout(checked_raw(source,LAYOUT,0x80803c6f)),decode_layout(root),result['source_link']['node'])
    result['source_link']['root_sha256']=sha(root)
    program, textures, omitted = compile_program(result['program'])
    if not program or textures or omitted:
        raise ValueError('Incomplete shared HUD geometry')
    content = json.dumps(program,sort_keys=True,separators=(',',':')).encode('utf-8')
    return dict(resource='destiny2_shared:by_content/hud_'+sha(content),
                program=program, source_link=result['source_link'])


def extract(source):
    from hud_program_links import checked_raw, graphic_program
    from hud_cui_links import decode_layout
    from hud_cui_groups import DEFAULT_KEYS, GROUP_DOMAIN
    raw = checked_raw(source, LAYOUT, 0x80803c6f)
    if raw is None:
        return dict(status='source_missing', required_tags=[LAYOUT])
    layout = decode_layout(raw)
    links = [a for a in layout['assignments'] if a['port'] == 0x400
             and not a['path'] and a['value'].get('tag') == CENTER_DOT]
    defaults = [f'{key:016X}' for key in (*DEFAULT_KEYS, GROUP_DOMAIN)]
    groups = {g['offset'] for g in layout['property_groups'] if g['keys'] == defaults}
    if len(links) != 1 or links[0]['group_offset'] not in groups:
        return dict(status='shared_dot_reference_unresolved', required_tags=[])
    link = links[0]
    if any(c['target']['node'] == link['node'] and c['target']['port'] == 0x400
           for c in layout['connections']):
        return dict(status='dynamic_shared_dot_program', required_tags=[])
    program = graphic_program(source, CENTER_DOT)
    return dict(status='source_geometry_available' if program['status'] == 'structure_decoded' else 'source_missing',
                required_tags=program['required_tags'], program=program,
                source_role='shared_center_dot', rejected_mc_states=['sprint'],
                native_sprint_binding_verified=False,
                source_link=dict(layout=LAYOUT, sha256=sha(raw), node=link['node'],
                                 assignment_offset=link['offset'], reference_offset=link['value']['offset']),
                selection=None)


def shared_dot_inputs(layout, root, node):
    """Separate the widget enable bit, scalar and colour from the program.
    An explicit null weapon program cannot produce a global visibility bit."""
    parent,=[r for r in root['imports'] if r['layout']==LAYOUT]
    absolute=parent['node_base']+node
    ports={0x201,0x205,0x20c,0x400}
    if any(a['node']==absolute and a['port'] in ports for a in root['assignments']) or any(
            c['target']['node']==absolute and c['target']['port'] in ports for c in root['connections']):
        raise ValueError('Parent overrides shared dot')
    links={}
    for c in layout['connections']:
        t=c['target']
        if t['node']!=node or t['port'] not in ports:continue
        if t['port'] in links or t['path'] or c.get('converter') is not None:
            raise ValueError('Ambiguous dot input')
        links[t['port']]=c['source']
    expected={0x201:(110,[0x805],0x292),0x205:(110,[0x805],0x287),0x20c:(138,[],4)}
    if {k:(v['node'],v['path'],v['port'])for k,v in links.items()}!=expected:
        raise ValueError('Changed shared dot provider paths')
    provider,=[a for a in layout['assignments']if a['node']==110 and a['port']==0x801]
    if provider['value'].get('hash64')!='1FE69DE10F5124D1':
        raise ValueError('Unexpected HUD provider')
    return dict(parent_node=absolute,provider=provider['value']['hash64'],
                enabled=links[0x201],scalar=links[0x205],colour=links[0x20c],
                native_gameplay_writer_verified=False)
