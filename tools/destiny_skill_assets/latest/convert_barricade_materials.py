"""Exact barricade DXBC/TFX additions to the existing source converter.

Only the source's actual unary44/45 and texture2D resinfo are added. Shared
converters and accepted grenade snapshots are not rewritten. Arithmetic and
operand counts are retained; the original opcodes remain in the AST receipt.
"""
import inspect

import convert_thermite_materials as convert
import stage_solar_grenade_light_compute as light


def install():
    text=inspect.getsource(light.source_tfx)
    marker='    namespace=dict(vars(original.tfx.base));exec(source,namespace)'
    extra='''    source=source.replace('            elif op == 32:',"""            elif op in (44,45):
                stack.append(dict(op='log2_native' if op==44 else 'length4_native',arg=pop(),
                    opcode_decimal=op,opcode_hex=f'{op:02X}',
                    native_handler='5259A3' if op==44 else '525A17',
                    original_math_backend_required=op==45,source_values_evaluated=False))
            elif op == 32:""")
'''
    assert text.count(marker)==1
    namespace=dict(vars(light));exec(text.replace(marker,extra+marker),namespace)
    convert.source_tfx=namespace['source_tfx']

    original=convert.dxbc.lower
    text=inspect.getsource(original)
    marker="        elif op.startswith('ld_indexable(texture2d)')"
    extra='''        elif op.startswith('resinfo_indexable(texture2d)(float,'):
            tag,swizzle=args[2].split('.')
            if swizzle!='xyzw' or dimensions[tag]!='2D':raise ValueError('Unexpected original barricade resinfo '+line)
            loads[tag]=dict(type=resources[tag],dimension='2D')
            level='int(('+integer_bits(args[1])+').x)'
            value='vec4(vec2(textureSize(C_'+tag+'_load,'+level+')),0.0,float(C_'+tag+'_mipCount))'
'''
    assert text.count(marker)==1
    namespace=dict(vars(convert.dxbc));exec(text.replace(marker,extra+marker),namespace)
    convert.dxbc.lower=namespace['lower']


if __name__=='__main__':
    install();convert.main()
