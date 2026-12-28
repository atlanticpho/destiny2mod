"""Bake a curved cloth cage and split only the worn cloth surfaces at its grid lines."""
import math
import numpy as np


def clip(poly, axis, plane, sign):
    """Clip position, UV, normal and panel coordinates together."""
    out = []
    a = poly[-1]
    for b in poly:
        da, db = sign*(a[axis]-plane), sign*(b[axis]-plane)
        if da*db < 0:
            out.append(a+(b-a)*(da/(da-db)))
        if db >= 0:
            out.append(b)
        a = b
    return out


def split_surface(quads, cols, rows):
    cells, weights, vertices = [], [], []
    for face in quads:
        for tri in (face[[0,1,2]], face[[0,2,3]]):
            low = np.maximum(0, np.floor(tri[:,8:].min(axis=0)).astype(int))
            high = np.minimum([cols-2,rows-2], np.floor(tri[:,8:].max(axis=0)).astype(int))
            low = np.minimum(low,[cols-2,rows-2])
            for j in range(low[1], high[1]+1):
                for i in range(low[0], high[0]+1):
                    poly = tri
                    for axis,plane,sign in ((8,i,1),(8,i+1,-1),(9,j,1),(9,j+1,-1)):
                        if len(poly)<3:break
                        poly=clip(poly,axis,plane,sign)
                    if len(poly)<3:continue
                    cell=j*cols+i
                    # Clipping a triangle yields convex polygons. Store pairs of fan
                    # triangles as real quads; the odd final triangle repeats its last corner.
                    for k in range(1,len(poly)-1,2):
                        a,b,c=poly[0],poly[k],poly[k+1]
                        d=poly[min(k+2,len(poly)-1)]
                        area=np.cross(b[:3]-a[:3],c[:3]-a[:3])+np.cross(c[:3]-a[:3],d[:3]-a[:3])
                        if np.linalg.norm(area)<1e-12:continue
                        for point in (a,b,c,d):
                            u,v=np.clip(point[8:]-[i,j],0,1)
                            vertices.append(point[:8])
                            weights.append([(1-u)*(1-v),u*(1-v),u*v,(1-u)*v])
                            cells.append([cell,cell+1,cell+cols+1,cell+cols])
    return dict(vertices=np.asarray(vertices).round(7).ravel().tolist(),
                cell=np.asarray(cells).ravel().tolist(), weights=np.asarray(weights).round(8).ravel().tolist())


def cloth_panel(name, vertices):
    xyz=vertices[:,:3]
    y=xyz[:,1]
    # Unwrap around the torso in its bind frame. The largest angular gap is outside
    # the garment, so a side wrap keeps distinct front, flank and back nodes.
    angle=np.mod(np.arctan2(xyz[:,2],xyz[:,0]),2*np.pi)
    angles=np.unique(angle)
    gap=np.argmax(np.diff(np.r_[angles,angles[0]+2*np.pi]))
    u=np.mod(angle-angles[(gap+1)%len(angles)],2*np.pi)
    span=u.max()
    u/=span
    radius=np.linalg.norm(xyz[:,[0,2]],axis=1)
    height=np.ptp(y)
    rows=int(np.clip(1+math.ceil(height*16/3),3,10))
    cols=int(np.clip(1+math.ceil(span*np.median(radius)*16/3),3,9))
    stations=np.linspace(0,1,cols)
    # Closely spaced samples along original edges describe the rest cross-section.
    quads=np.column_stack((u,y,radius)).reshape(-1,4,3)
    a,b=quads,np.roll(quads,-1,axis=1)
    samples=np.concatenate([(a+(b-a)*t).reshape(-1,3) for t in np.linspace(0,1,17)])
    tops=[]
    bottoms=[]
    for station in stations:
        near=samples[np.abs(samples[:,0]-station)<=.5/(cols-1)]
        if not len(near):near=samples[[np.argmin(abs(samples[:,0]-station))]]
        # A tapered side edge must remain free below the attachment band.
        tops.append(max(y.min()+min(1/16,.12*height), min(near[:,1].min(),y.min()+.12*height)))
        bottoms.append(max(near[:,1].max(),y.max()-.12*height))
    nodes=[]
    for t in np.linspace(0,1,rows):
        for col,station in enumerate(stations):
            level=tops[col]+t*(bottoms[col]-tops[col])
            distances=((samples[:,0]-station)*(cols-1))**2+((samples[:,1]-level)*(rows-1)/height)**2
            ids=np.argpartition(distances,7)[:8]
            r=np.average(samples[ids,2],weights=1/(.001+distances[ids]))
            theta=angles[(gap+1)%len(angles)]+station*span
            nodes.append([r*np.cos(theta),level,r*np.sin(theta)])
    top=np.interp(u,stations,tops)
    bottom=np.interp(u,stations,bottoms)
    v=np.clip((y-top)/(bottom-top),0,1)
    surface=np.column_stack((vertices,u*(cols-1),v*(rows-1))).reshape(-1,4,10)
    cage=dict(id=name,rows=rows,cols=cols,closed=False,nodes=np.asarray(nodes).round(7).tolist())
    skin=split_surface(surface,cols,rows)
    skin["cloth"]=name
    return cage,skin
