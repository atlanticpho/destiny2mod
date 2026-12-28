"""Particle Wander derived from the original 86657 SIMD routine, not material-VM guesses."""
import json
import struct
from grenade_vfx import OUT
from export_native_shockwave import vector


def wander_glsl():
    evidence=json.loads((OUT/'engine_86657/provenance.json').read_text())
    def constant(rva):return vector(struct.unpack('<4I',bytes.fromhex(evidence['constants'][rva])))
    a,b,pa,pb,weight,half=[constant(rva) for rva in ['01BD1D20','01BD1CD0','01BD1D00','01BD1CE0','01BD1CC0','01BA1790']]
    return f'''vec4 nativeWander(vec4 t) {{
    precise vec4 a=t.xxxx*{a}+{pa};
    precise vec4 b=t.xxxx*{b}+{pb};
    a-=roundEven(a);b-=roundEven(b);
    precise vec4 sa=(abs(a)*(-16.0)+8.0)*a;
    precise vec4 sb=(abs(b)*(-16.0)+8.0)*b;
    precise vec4 product=(sa*{weight})*sb;
    precise vec4 pairs=product.zwxy+product;
    return pairs.wxyz+pairs+{half};
}}
'''
