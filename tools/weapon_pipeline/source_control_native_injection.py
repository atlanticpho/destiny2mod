"""Feed explicit transformed controls into the ORIGINAL layer compositor.

Only primitive codec entry points are intercepted. Their declared sparse lanes
are filled from caller-owned decoded/transformed fixtures, then 1044FE0 resumes
its original sorting/mixing/additive instructions. This is not evidence that a
modified source clip contains these values, nor a replacement implementation of
the compositor. One tag must have one pose in this call.
"""
import struct
import numpy as np


def evaluate_injected(stack, controls_by_tag, initial=None):
    """Return (original_composed_controls, injection_evidence).

    Build/finalize the normal stack first. controls_by_tag maps every referenced
    tag to [source_control_count,8] arrays in original q/xyz/scale convention.
    Absent lanes may be NaN; only the actual original codec masks are consumed.
    """
    from native_original_oracle import BASE
    from unicorn import UC_HOOK_CODE
    from unicorn.x86_const import UC_X86_REG_RCX,UC_X86_REG_R8,UC_X86_REG_R9,UC_X86_REG_RSP,UC_X86_REG_RIP
    codec_rvas={0xB21650,0xA5ED30,0xA5EE10,0x1B656D0}
    by_index={handle-0x6000:tag for tag,handle in stack.handles.items()}
    source={tag:np.asarray(value,dtype='<f4') for tag,value in controls_by_tag.items()}
    for tag,value in source.items():
        if value.ndim!=2 or value.shape[1]!=8:raise ValueError('Expected source control [N,8]: '+tag)
    u=stack.u;hooks=[];calls=[];errors=[]
    def intercept(uc,address,size,user_data):
        try:
            pointer=uc.reg_read(UC_X86_REG_RCX)
            index=(pointer-stack.CLIPS)//stack.STRIDE
            if index not in by_index:raise ValueError('Codec pointer is outside registered original clips')
            tag=by_index[index]
            if tag not in source:raise ValueError('No explicit transformed control input: '+tag)
            values=source[tag];ranges=uc.reg_read(UC_X86_REG_R8);destination=uc.reg_read(UC_X86_REG_R9)
            written=[[],[],[]]
            for kind,(column,width) in enumerate(((7,1),(0,4),(4,3))):
                begin,end,count,ids=struct.unpack('<iiQQ',uc.mem_read(ranges+kind*24,24))
                if begin>end:continue
                if begin<0 or end>=count or count>1024:raise ValueError('Invalid original codec component range')
                indices=struct.unpack('<'+'H'*(end-begin+1),uc.mem_read(ids+begin*2,(end-begin+1)*2))
                for i in indices:
                    if i>=len(values):raise ValueError('Original codec mask exceeds supplied source pose')
                    v=values[i,column:column+width]
                    if not np.isfinite(v).all():raise ValueError('Missing transformed original sparse lane')
                    uc.mem_write(destination+i*32+column*4,v.tobytes());written[kind].append(i)
            calls.append(dict(codec_rva=f'{address-BASE:08X}',tag=tag,written_masks=written))
            rsp=uc.reg_read(UC_X86_REG_RSP)
            return_address=struct.unpack('<Q',uc.mem_read(rsp,8))[0]
            uc.reg_write(UC_X86_REG_RSP,rsp+8);uc.reg_write(UC_X86_REG_RIP,return_address)
        except Exception as error:
            errors.append(str(error));uc.emu_stop()
    try:
        for rva in codec_rvas:hooks.append(u.hook_add(UC_HOOK_CODE,intercept,begin=BASE+rva,end=BASE+rva))
        try: result=stack.evaluate(initial=initial)
        except Exception:
            if errors:raise ValueError(errors[0])
            raise
    finally:
        for hook in hooks:u.hook_del(hook)
    if not calls:raise ValueError('No original codec consumed the explicit fixture')
    return result,dict(original_compositor_executed=True,source_codec_outputs_replaced_by_explicit_fixture=True,
        original_composition_function='01044FE0',component_order=['scale','rotation_xyzw','translation'],calls=calls)
