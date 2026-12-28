"""Execute unmodified local D2 compute DXBC with D3D11 hardware (or optional WARP).

Test-only reference backend. COM calls are scoped to this short-lived process.
"""
import ctypes as c
import numpy as np

P=c.c_void_p;U=c.c_uint;L=c.c_long


def call(obj,index,result,*types):
    table=c.cast(obj,c.POINTER(c.POINTER(P))).contents
    fn=c.WINFUNCTYPE(result,P,*types)(table[index])
    return lambda *args:fn(obj,*args)


def check(hr):
    if hr<0:raise OSError(f'D3D11 HRESULT {hr & 0xffffffff:#x}')


class BufferDesc(c.Structure):
    _fields_=[(n,U) for n in ['bytes','usage','bind','cpu','misc','stride']]


class Initial(c.Structure):
    _fields_=[('data',P),('pitch',U),('slice',U)]


class Mapped(c.Structure):
    _fields_=[('data',P),('row',U),('depth',U)]


class Element(c.Structure):
    _fields_=[('semantic',c.c_char_p)]+[(n,U) for n in ('index','format','slot','offset','classification','step')]


class Oracle:
    def __init__(self,driver=1):
        self.device=P();self.context=P();self.objects=[]
        dll=c.WinDLL('d3d11.dll');fn=dll.D3D11CreateDevice
        fn.argtypes=[P,U,P,U,c.POINTER(U),U,U,c.POINTER(P),c.POINTER(U),c.POINTER(P)]
        fn.restype=L
        feature=U(0xb000);actual=U()
        check(fn(None,driver,None,0,c.byref(feature),1,7,c.byref(self.device),c.byref(actual),c.byref(self.context)))

    def buffer(self,data=None,size=None,bind=0,staging=False):
        data=data.tobytes() if hasattr(data,'tobytes') else data
        size=len(data) if data is not None else size
        desc=BufferDesc(size,3 if staging else 0,bind,0x20000 if staging else 0,0,0)
        raw=c.create_string_buffer(data) if data is not None else None
        initial=Initial(c.cast(raw,P),0,0) if raw is not None else None
        out=P();check(call(self.device,3,L,c.POINTER(BufferDesc),c.POINTER(Initial),c.POINTER(P))(
            c.byref(desc),c.byref(initial) if initial else None,c.byref(out)))
        self.objects.append(out);return out

    def view(self,buffer,count,uav=False):
        desc=(U*(5 if uav else 6))(2,1,0,count,*([0] if uav else [0,0]))
        out=P();check(call(self.device,8 if uav else 7,L,P,P,c.POINTER(P))(buffer,desc,c.byref(out)))
        self.objects.append(out);return out

    def texture(self,values):
        # D3D11_TEXTURE2D_DESC: width,height,mips,layers,format,samples,quality,usage,bind,cpu,misc.
        if isinstance(values,dict) and 'native_mips' in values:
            levels=[np.ascontiguousarray(v,dtype=np.float32) for v in values['native_mips']]
            h,w,channels=levels[0].shape
            if channels!=4 or any(v.shape!=(max(1,h>>i),max(1,w>>i),4) for i,v in enumerate(levels)):raise ValueError('Native mip chain dimensions')
            desc=(U*11)(w,h,len(levels),1,2,1,0,0,8,0,0)
            initial=(Initial*len(levels))(*[Initial(v.ctypes.data,v.shape[1]*16,v.nbytes) for v in levels])
            tex=P();check(call(self.device,5,L,P,c.POINTER(Initial),c.POINTER(P))(desc,initial,c.byref(tex)))
            self.objects.append(tex);view=P();check(call(self.device,7,L,P,P,c.POINTER(P))(tex,None,c.byref(view)))
            self.objects.append(view);return view
        raw=np.asarray(values,dtype=np.float32)
        if raw.ndim==1:raw=raw.reshape(1,1,4)
        raw=np.ascontiguousarray(raw);h,w,channels=raw.shape
        if channels!=4:raise ValueError('Expected RGBA float data')
        desc=(U*11)(w,h,1,1,2,1,0,0,8,0,0)
        initial=Initial(raw.ctypes.data,w*16,h*w*16)
        tex=P();check(call(self.device,5,L,P,c.POINTER(Initial),c.POINTER(P))(desc,c.byref(initial),c.byref(tex)))
        self.objects.append(tex)
        view=P();check(call(self.device,7,L,P,P,c.POINTER(P))(tex,None,c.byref(view)))
        self.objects.append(view);return view

    def execute(self,dxbc,constants,count,input_data=None,empty_scene=False,stride=5,scene=None):
        mark=len(self.objects)
        shader=P();raw=c.create_string_buffer(dxbc)
        check(call(self.device,18,L,P,c.c_size_t,P,c.POINTER(P))(raw,len(dxbc),None,c.byref(shader)))
        self.objects.append(shader)
        output=self.buffer(size=count*stride*16,bind=128);uav=self.view(output,count*stride,True)
        for slot,values in constants.items():
            buffer=self.buffer(np.asarray(values,dtype=np.float32),bind=4)
            call(self.context,71,None,U,U,c.POINTER(P))(slot,1,c.byref(buffer))
        if input_data is not None:
            data=self.buffer(input_data,bind=8);srv=self.view(data,input_data.size//4)
            slot=2 if empty_scene or scene is not None else 0
            call(self.context,67,None,U,U,c.POINTER(P))(slot,1,c.byref(srv))
        if empty_scene or scene is not None:
            normals,depth=scene if scene is not None else ([.5,.5,1,1],[0,0,0,0])
            views=(P*2)(self.texture(normals),self.texture(depth))
            call(self.context,67,None,U,U,c.POINTER(P))(0,2,views)
        call(self.context,68,None,U,U,c.POINTER(P),c.POINTER(U))(0,1,c.byref(uav),None)
        call(self.context,69,None,P,P,U)(shader,None,0)
        call(self.context,41,None,U,U,U)((count+63)//64,1,1)
        read=self.buffer(size=count*stride*16,staging=True)
        call(self.context,47,None,P,P)(read,output)
        mapped=Mapped();check(call(self.context,14,L,P,U,U,U,c.POINTER(Mapped))(read,0,1,0,c.byref(mapped)))
        result=np.frombuffer(c.string_at(mapped.data,count*stride*16),dtype=np.float32).copy().reshape(count,stride,4)
        call(self.context,15,None,P,U)(read,0)
        nulls=(P*3)();call(self.context,67,None,U,U,c.POINTER(P))(0,3,nulls)
        call(self.context,68,None,U,U,c.POINTER(P),c.POINTER(U))(0,1,nulls,None)
        for obj in self.objects[mark:]:call(obj,2,U)()
        del self.objects[mark:]
        return result

    def volume(self,values):
        raw=np.ascontiguousarray(values,dtype=np.float32);depth,h,w,channels=raw.shape
        if channels!=4:raise ValueError('Expected RGBA volume')
        desc=(U*9)(w,h,depth,1,2,0,8,0,0);initial=Initial(raw.ctypes.data,w*16,w*h*16)
        tex=P();check(call(self.device,6,L,P,c.POINTER(Initial),c.POINTER(P))(desc,c.byref(initial),c.byref(tex)))
        self.objects.append(tex);view=P();check(call(self.device,7,L,P,P,c.POINTER(P))(tex,None,c.byref(view)))
        self.objects.append(view);return view

    def draw(self,vertex,pixel,attributes,vs_constants,ps_constants,textures,size=(128,128),depth_values=None,scene_textures=None,render_targets=1,scene_samplers=None):
        """Run original VS+PS into a float target; DDS payload and format are unchanged."""
        import struct
        mark=len(self.objects);w,h=size
        for slot,values in vs_constants.items():
            buffer=self.buffer(np.asarray(values,dtype=np.float32),bind=4)
            call(self.context,7,None,U,U,c.POINTER(P))(slot,1,c.byref(buffer))
        for slot,values in ps_constants.items():
            buffer=self.buffer(np.asarray(values,dtype=np.float32),bind=4)
            call(self.context,16,None,U,U,c.POINTER(P))(slot,1,c.byref(buffer))
        for source,index,binding in [(vertex,12,11),(pixel,15,9)]:
            shader=P();raw=c.create_string_buffer(source)
            check(call(self.device,index,L,P,c.c_size_t,P,c.POINTER(P))(raw,len(source),None,c.byref(shader)))
            self.objects.append(shader);call(self.context,binding,None,P,P,U)(shader,None,0)
        attributes=np.asarray(attributes,dtype=np.float32)
        stride=attributes.shape[-2]*16
        elements=(Element*attributes.shape[-2])(*[Element(b'TEXCOORD',i,2,0,i*16,1,1) for i in range(attributes.shape[-2])])
        layout=P();raw=c.create_string_buffer(vertex)
        check(call(self.device,11,L,P,U,P,c.c_size_t,c.POINTER(P))(elements,len(elements),raw,len(vertex),c.byref(layout)))
        self.objects.append(layout);call(self.context,17,None,P)(layout)
        vertex_buffer=self.buffer(attributes,bind=1);step=U(stride);offset=U(0)
        call(self.context,18,None,U,U,c.POINTER(P),c.POINTER(U),c.POINTER(U))(0,1,c.byref(vertex_buffer),c.byref(step),c.byref(offset))
        call(self.context,24,None,U)(5) # TRIANGLESTRIP
        # Native source sampler: linear + wrap. Only the verified top mip is provided.
        sampler_data=c.create_string_buffer(struct.pack('<4IfII6f',21,1,1,1,-.5,1,1,0,0,0,0,0,0))
        sampler=P();check(call(self.device,23,L,P,c.POINTER(P))(sampler_data,c.byref(sampler)))
        self.objects.append(sampler);call(self.context,10,None,U,U,c.POINTER(P))(1,1,c.byref(sampler))
        if scene_textures:
            for slot in sorted({2,3,4,*((scene_samplers or {}).keys())}):
                # Callers may supply unmodified source D3D11_SAMPLER_DESC bytes.
                raw=(scene_samplers or {}).get(slot,struct.pack('<4IfII6f',21,3,3,3,0,1,1,0,0,0,0,0,0))
                sampler_data=c.create_string_buffer(raw)
                scene_sampler=P();check(call(self.device,23,L,P,c.POINTER(P))(sampler_data,c.byref(scene_sampler)))
                self.objects.append(scene_sampler);call(self.context,10,None,U,U,c.POINTER(P))(slot,1,c.byref(scene_sampler))
        for slot,dds in textures.items():
            th,tw=struct.unpack_from('<2I',dds,12);fmt=struct.unpack_from('<I',dds,128)[0]
            if fmt==29:pitch=tw*4;rows=th
            elif fmt in (72,80,83):pitch=((tw+3)//4)*(8 if fmt in (72,80) else 16);rows=(th+3)//4
            else:raise ValueError('Unsupported test DDS format')
            payload=dds[148:148+pitch*rows]
            desc=(U*11)(tw,th,1,1,fmt,1,0,0,8,0,0);raw=c.create_string_buffer(payload)
            initial=Initial(c.cast(raw,P),pitch,len(payload));tex=P()
            check(call(self.device,5,L,P,c.POINTER(Initial),c.POINTER(P))(desc,c.byref(initial),c.byref(tex)))
            self.objects.append(tex);srv=P()
            check(call(self.device,7,L,P,P,c.POINTER(P))(tex,None,c.byref(srv)))
            self.objects.append(srv);call(self.context,8,None,U,U,c.POINTER(P))(slot,1,c.byref(srv))
        # Far scene depth. Both pipelines receive the same explicit empty-scene input.
        depth=self.texture([0,0,0,0] if depth_values is None else depth_values)
        call(self.context,8,None,U,U,c.POINTER(P))(10,1,c.byref(depth))
        for slot,values in (scene_textures or {}).items():
            view=self.volume(values) if np.asarray(values).ndim==4 else self.texture(values)
            call(self.context,8,None,U,U,c.POINTER(P))(slot,1,c.byref(view))
        if render_targets not in (1,4):raise ValueError('Expected one or four render targets')
        targets=[];views=[]
        for _ in range(render_targets):
            target=P();desc=(U*11)(w,h,1,1,2,1,0,0,32,0,0)
            check(call(self.device,5,L,P,P,c.POINTER(P))(desc,None,c.byref(target)));self.objects.append(target);targets.append(target)
            rtv=P();check(call(self.device,9,L,P,P,c.POINTER(P))(target,None,c.byref(rtv)));self.objects.append(rtv);views.append(rtv)
            call(self.context,50,None,P,P)(rtv,(c.c_float*4)(0,0,0,0))
        call(self.context,33,None,U,c.POINTER(P),P)(render_targets,(P*render_targets)(*views),None)
        # D3D11 default blend disabled, matching the numeric GL oracle.
        call(self.context,35,None,P,P,U)(None,None,0xffffffff)
        raster=P();desc=c.create_string_buffer(struct.pack('<3Iiff4I',3,1,0,0,0,0,1,0,0,0))
        check(call(self.device,22,L,P,c.POINTER(P))(desc,c.byref(raster)));self.objects.append(raster)
        call(self.context,43,None,P)(raster)
        call(self.context,44,None,U,P)(1,(c.c_float*6)(0,0,w,h,0,1))
        call(self.context,21,None,U,U,U,U)(4,len(attributes),0,0)
        results=[]
        for target in targets:
            read=P();desc=(U*11)(w,h,1,1,2,1,0,3,0,0x20000,0)
            check(call(self.device,5,L,P,P,c.POINTER(P))(desc,None,c.byref(read)));self.objects.append(read)
            call(self.context,47,None,P,P)(read,target)
            mapped=Mapped();check(call(self.context,14,L,P,U,U,U,c.POINTER(Mapped))(read,0,1,0,c.byref(mapped)))
            results.append(np.stack([np.frombuffer(c.string_at(mapped.data+y*mapped.row,w*16),np.float32).reshape(w,4) for y in range(h)]))
            call(self.context,15,None,P,U)(read,0)
        call(self.context,110,None)()
        for obj in self.objects[mark:]:call(obj,2,U)()
        del self.objects[mark:]
        return results[0] if render_targets==1 else np.stack(results)

    def close(self):
        call(self.context,110,None)() # ClearState releases context-held resource references.
        for obj in reversed(self.objects):call(obj,2,U)()
        call(self.context,2,U)();call(self.device,2,U)()
