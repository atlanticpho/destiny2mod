"""Current inventory -> typed translation block -> original sandbox row.

The map's PatternHash is not the inventory item hash. Several ordinary items
share an authored pattern, so looking for their inventory hash in that map
loses the real selection. All extracted bytes remain in the requested external
source directory; no installed resource or original art source is overwritten.
"""
import argparse
import importlib.util
import struct
from pathlib import Path

from inspect_clips import array
from source_gameplay_patterns import decode
from source_motion import read, sha, write


def inventory_pattern(data, inventory, content_group, table):
    if len(data)<0xf8 or struct.unpack_from('<Q',data)[0]!=len(data):
        raise ValueError('Invalid current inventory resource size')
    if struct.unpack_from('<I',data,0x88)[0]!=inventory:
        raise ValueError('Current inventory owner mismatch')
    relative=struct.unpack_from('<q',data,0x70)[0]
    at=0x70+relative
    if not relative or at<4 or at+0x60>len(data):
        raise ValueError('Current inventory translation block outside resource')
    if struct.unpack_from('<I',data,at-4)[0]!=0x80807377:
        raise ValueError('Current inventory translation block schema differs')
    index=struct.unpack_from('<h',data,at+0x58)[0]
    rows=array(table,8,48)
    if not rows or struct.unpack_from('<I',table,rows[0]-8)[0]!=0x808052ae:
        raise ValueError('Current sandbox row schema differs')
    if not 0<index<len(rows):raise ValueError('Current inventory pattern index outside table')
    row=rows[index];global_id=f'{struct.unpack_from("<I",table,row+4)[0]:08X}'
    result=decode(table,global_id,content_group)
    if result['row_offset']!=row:raise ValueError('Sandbox index and global-ID selection disagree')
    return dict(inventory_hash_offset=0x88,translation_pointer_offset=0x70,
        translation_block_offset=at,pattern_index_offset=at+0x58,
        pattern_index=index,**result)


def extract(reader,catalogs,output):
    output=Path(output)
    table_record=reader.read('80AA2144',output)
    if table_record['class']!='808052AA':raise ValueError('Original sandbox table schema differs')
    table=(output/'raw/80AA2144.bin').read_bytes();weapons=[];bindings=[]
    for catalog in catalogs:
        entries=read(catalog)['items']
        if len(entries)!=1:raise ValueError('One owned inventory per catalog required')
        item=entries[0];tag=item['inventory_tag'];inventory=item['inventory_hash']
        record=reader.read(tag,output)
        if record['class']!='8080799D':raise ValueError('Original inventory schema differs')
        data=(output/'raw'/(tag+'.bin')).read_bytes()
        binding=inventory_pattern(data,inventory,item['content_group'],table)
        bindings.append(dict(inventory_hash=inventory,inventory_tag=tag,
            inventory_sha256=sha(data),source_lock_sha256=record['source_lock_sha256'],**binding))
        weapons.append(dict(inventory_hash=inventory,inventory_tag=tag,
            inventory_sha256=sha(data),content_group=item['content_group'],
            pattern_global_id=binding['pattern_global_id']))
    manifest=dict(schema=1,strategy='DESTINY2_LATEST',
        identity_resolver='authenticated current 8080799D+70 -> 80807377+58 signed row index',
        pattern_table=dict(tag='80AA2144',sha256=sha(table),row_schema='808052AE'),weapons=weapons)
    write(output/'manifest.json',manifest)
    write(output/'binding_receipt.json',dict(schema=1,bindings=bindings,table_source=table_record,
        game_started=False,runtime_installed=False))
    return manifest


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--reader',type=Path,required=True)
    parser.add_argument('--catalog',type=Path,nargs='+',required=True)
    parser.add_argument('--output',type=Path,required=True)
    args=parser.parse_args()
    spec=importlib.util.spec_from_file_location('authenticated_package_reader',args.reader)
    module=importlib.util.module_from_spec(spec);spec.loader.exec_module(module)
    result=extract(module.Reader(),args.catalog,args.output)
    print('original inventory pattern selections',len(result['weapons']),'installed',False)
