"""Canonical element view of this kit's NeoForge composite/root transforms."""
import copy

def elements(model):
    if 'children' not in model:
        return copy.deepcopy(model['elements'])
    result=[]
    for child in model['children'].values():
        transform=child.get('transform',{})
        offset=[v*16 for v in transform.get('translation',[0,0,0])]
        rotation=transform.get('rotation',{})
        for original in child['elements']:
            e=copy.deepcopy(original)
            for key in ['from','to']:e[key]=[v+d for v,d in zip(e[key],offset)]
            if rotation:
                axis,angle=next(iter(rotation.items()))
                e['rotation']={'origin':offset,'axis':axis,'angle':angle,'rescale':False}
            result.append(e)
    return result
