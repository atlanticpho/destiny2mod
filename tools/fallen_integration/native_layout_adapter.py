"""Minecraft export retarget, not a claim to recover D2's retarget resource.

Source layout/basis correspondences are independently established by
80C1A913 vs 80C0FD9A and original bind translations. Original code still
decodes and applies the clip in its OWN layout. Only layout conversion and
uniform skeleton scale are supplied by the Minecraft asset adapter.
"""
import struct
import numpy as np
from scipy.spatial.transform import Rotation as R
from native_layouts import channel_mapping, source_groups
from native_states import RAW

class MinecraftLayoutAdapter:
    def __init__(self, layer, rig):
        self.layer,self.rig,self.runtime=layer,rig,layer.r
        self.info={}

    def source_info(self, tag):
        if tag not in self.info:
            raw=(RAW/(tag+'.bin')).read_bytes()
            mapping,fk,groups=channel_mapping(raw,self.rig)
            count=struct.unpack_from('<H',raw,0x13c)[0]
            # An additive translation is a delta and cannot establish scale.
            if raw[0x181]==0:
                values,_=self.runtime.decode_controls(tag,0.)
                scale=float(np.linalg.norm(values[9,4:7])/np.linalg.norm(self.rig.lp[13]))
                assert .5<scale<2,(tag,scale)
            else:scale=None
            self.info[tag]=(raw,mapping,fk,groups,count,scale)
        return self.info[tag]

    def to_source(self,target,mapping,fk,scale):
        source=np.asarray(target,dtype='<f4')[mapping].copy()
        for old,bone in fk.items():
            source[old,:4]=R.from_matrix(self.rig.lq[bone]@R.from_quat(source[old,:4]).as_matrix()).as_quat()
            source[old,4:7]+=self.rig.lp[bone]
        source[:,4:7]*=scale
        return source

    def to_target(self,source,mapping,fk,scale):
        target=np.asarray(source,dtype='<f4').copy();target[:,4:7]/=scale
        for old,bone in fk.items():
            target[old,:4]=R.from_matrix(self.rig.lq[bone].T@R.from_quat(target[old,:4]).as_matrix()).as_quat()
            target[old,4:7]-=self.rig.lp[bone]
        result=np.empty_like(target);result[mapping]=target
        return result

    def sample(self,tag,frame,initial=None,scale=None):
        raw,mapping,fk,groups,count,authored_scale=self.source_info(tag)
        if raw[0x181] and initial is None:raise ValueError('Additive source needs original base')
        scale=authored_scale if authored_scale is not None else scale
        if scale is None:raise ValueError('Additive retarget needs the base source scale')
        base=self.runtime.rest if initial is None else initial
        source_base=self.to_source(base,mapping,fk,scale)
        # Declare this sampler's channels in source order. This intentionally
        # does not pretend the unadapted target rig accepts the legacy tail.
        layer=self.layer
        layer.u.mem_write(layer.GROUPS,struct.pack('<QQ',len(groups),layer.GROUP_DATA))
        layer.u.mem_write(layer.GROUP_DATA,b''.join(struct.pack('<II',*g)for g in groups))
        try:source,meta=layer.sample(tag,frame,initial=source_base)
        finally:
            target_groups=self.runtime.schema['groups']
            layer.u.mem_write(layer.GROUPS,struct.pack('<QQ',len(target_groups),layer.GROUP_DATA))
            layer.u.mem_write(layer.GROUP_DATA,b''.join(struct.pack('<II',*g)for g in target_groups))
        result=self.to_target(source,mapping,fk,scale)
        meta.update(layout_adapter='Minecraft source-layout sampling and bind-space retarget',
            source_groups=[list(g)for g in groups],source_to_target_channels=mapping.tolist(),
            legacy_fk_channels=list(fk),retargeted_channel_count=69,scale=scale)
        return result,meta
