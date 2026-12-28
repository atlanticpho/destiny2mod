"""Validate the three native PlayerGear channels without renaming collections."""
def ordered(rows):
    if len(rows)!=3:raise ValueError('Expected three PlayerGear dye channels')
    if {r['channel'] for r in rows}=={'Weapon1','Weapon2','Weapon3'}:
        return sorted(rows,key=lambda r:r['channel'])
    indices=[]
    for row in rows:
        binding=row.get('source_binding',{})
        if binding.get('channel')!=row['channel'] or binding.get('dye_tag')!=row['hash']:
            raise ValueError('Collection dye lacks its native channel binding')
        index=binding.get('channel_index')
        if not isinstance(index,int) or index<0:raise ValueError('Invalid native dye channel index')
        indices.append(index)
    if indices!=sorted(set(indices)) or len({r['channel'] for r in rows})!=3:
        raise ValueError('Collection dye order differs from the native shader template')
    return rows
