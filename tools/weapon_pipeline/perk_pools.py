"""Map source plug categories to MC columns without positional socket templates.

Only registered inventory hashes enable gameplay. Unknown plugs retain their
source identity; a name match is never evidence of an implemented effect.
"""
COLUMNS=('archetypes','barrels','magazines','trait1','trait2','origin')
CATEGORIES={'intrinsics':'archetypes','barrels':'barrels','tubes':'barrels','rails':'barrels',
            'magazines':'magazines','magazines_gl':'magazines','batteries':'magazines',
            'blades':'barrels','guards':'magazines',
            'frames':'trait','origins':'origin'}


def report_scope(missing):
    """Registration remains required; implementing gameplay effects is deferred.

    Missing definitions are NOT implemented effects awaiting code: compile_pool
    cannot yet insert these plugs into the selectable MC perk pools.
    """
    return dict(perk_scope='metadata_and_socket_binding',perk_effects_required=False,
                missing_perk_registrations=missing,
                deferred_features=['perk gameplay effects'])


def compile_pool(item,definitions):
    known={int(p['inventory_hash']):p['id'] for p in definitions if p.get('inventory_hash')}
    pool={k:[] for k in COLUMNS};missing=[];bindings=[];initial={};trait=0;used=set()
    # Older guns offer scopes/sights in place of barrels. Use the existing MC
    # front attachment slot only when no independent barrel socket exists.
    categories_map=dict(CATEGORIES)
    if not any(p.get('category') in ('barrels','tubes','rails') for s in item['sockets'] for p in s['plugs']):
        categories_map.update(scopes='barrels',sights='barrels')
    for socket in sorted(item['sockets'],key=lambda s:s['index']):
        categories=sorted({p.get('category','') for p in socket['plugs']})
        columns={categories_map[c] for c in categories if c in categories_map}
        if len(columns)>1:raise ValueError('Ambiguous source socket categories: '+str(socket['index']))
        column=next(iter(columns),None)
        if column=='trait':
            trait+=1;column='trait'+str(trait) if trait<=2 else None
        binding=dict(socket=socket['index'],type_hash=socket.get('type_hash'),categories=categories,
            column=column,initial_hash=socket.get('initial'),source_plugs=[p['hash'] for p in socket['plugs']])
        bindings.append(binding)
        if column is None:continue
        if column in used:raise ValueError('Multiple sockets mapped to '+column+'; refusing to merge independent choices')
        used.add(column)
        for plug in socket['plugs']:
            # Crafting's empty-placeholder plug can share a real origin/trait
            # socket. It remains in source_sockets, but is not an equipable perk.
            if plug.get('category') not in categories_map: continue
            ident=known.get(plug['hash'])
            if ident:
                location='destiny2mod:'+ident
                if location not in pool[column]:pool[column].append(location)
                if plug['hash']==socket.get('initial') and column in ('barrels','magazines'):
                    initial[{'barrels':'barrel','magazines':'magazine'}[column]]=location
            else:missing.append(dict(socket=socket['index'],hash=plug['hash'],name=plug['name']))
    pool.update(source_inventory_hash=item['hash'],initial_plugs=initial)
    return pool,missing,bindings
