"""A corner-preserving bake mesh, separate from the delivered source topology."""
import numpy as np


def corners(part):
    lookup={int(v):i for i,v in enumerate(part['vertex_indices'])}
    positions=np.asarray(part['positions'],dtype=np.float64)
    retained=[];zero_area=[]
    for ordinal,triangle in enumerate(part['triangles']):
        local=[lookup[int(v)] for v in triangle]
        points=positions[local]
        if not np.any(np.cross(points[1]-points[0],points[2]-points[0])):
            zero_area.append(ordinal);continue
        retained.extend(local)
    if not retained:raise ValueError('No rasterizable source triangles in the bake chart')
    return retained,zero_area
