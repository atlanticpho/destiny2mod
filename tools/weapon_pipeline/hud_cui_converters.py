"""Typed connection converters dispatched at SK2999 01375DB2.

Kinds: boolean negation, signed-int comparison, float comparison, uint32
name comparison. These run on the edge, independently of expression nodes.
"""
import operator
import struct

SCHEMAS={
    'sk2999':{0:0x808046e0,1:0x808046dc,2:0x808046db,3:0x808046da},
    'latest':{0:0x80803b18,1:0x80803b14,2:0x80803b13,3:0x80803b12},
}
OPERATIONS=('eq','ne','lt','le','ge','gt')
COMPARE=(operator.eq,operator.ne,operator.lt,operator.le,operator.ge,operator.gt)


def decode_converter(data, target, profile):
    if target<4 or target+4>len(data):raise ValueError('CUI converter descriptor outside resource')
    schema=struct.unpack_from('<I',data,target-4)[0];kind=data[target]
    row=dict(offset=target,schema=f'{schema:08X}',dispatch_type=kind,profile=profile,
             status='unsupported',latest_native_execution_verified=False)
    if SCHEMAS[profile].get(kind)!=schema:
        return dict(row,reason='unknown_converter_schema')
    size=4 if kind==0 else 8
    if target+size>len(data):raise ValueError('CUI converter descriptor outside resource')
    row['raw_hex']=data[target:target+size].hex()
    if kind==0:return dict(row,status='decoded',operation='not',input_type='bool')
    op=data[target+1]
    if op>=len(OPERATIONS):return dict(row,reason='unknown_converter_comparison',operator=op)
    value=struct.unpack_from({1:'<i',2:'<f',3:'<I'}[kind],data,target+4)[0]
    return dict(row,status='decoded',operation=OPERATIONS[op],operator=op,constant=value,
                input_type={1:'int32',2:'float32',3:'uint32'}[kind])


def apply_converter(row, value):
    if row.get('status')!='decoded':raise ValueError('Unsupported CUI connection converter')
    kind=row['dispatch_type']
    if kind==0:
        if type(value) is not bool:raise ValueError('CUI boolean converter requires bool input')
        return not value
    if kind in (1,3):
        low,high=(-(1<<31),(1<<31)-1) if kind==1 else (0,(1<<32)-1)
        if type(value) is not int or not low<=value<=high:
            raise ValueError(f'CUI converter requires {row["input_type"]} input')
    elif kind==2:
        if type(value) not in (float,int):raise ValueError('CUI float converter requires numeric input')
        value=struct.unpack('<f',struct.pack('<f',value))[0]
    else:raise ValueError('Unsupported CUI connection converter kind')
    return COMPARE[row['operator']](value,row['constant'])
