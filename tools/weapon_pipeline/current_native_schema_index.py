"""Current compiler source-schema index read through its original root layout.

Layout is consumed by current RVA 1404CF0, not inferred from payload sizes.
The native resource cache later supplies dynamic handles; the package/index
identity in this immutable compiler container is the serialized source ID.
"""
import hashlib
import struct

from divinity_current_native_index import BASE, CurrentNativeIndex

ROOT = 0x444D000
ROOT_SIZE = 0x5CCD10
SOURCE_TABLE = 0x444D060
COUNT = 25988
IDENTITY_START = 0x23732D0
IDENTITY_COUNT = 3423


class CurrentSchemaIndex:
    def __init__(self, native=None):
        self.native = native or CurrentNativeIndex()
        image = self.native.image
        if struct.unpack_from('<Q', image, ROOT)[0] != ROOT_SIZE:
            raise ValueError('Current compiler container size differs')
        table = ROOT+0x20+struct.unpack_from('<q', image, ROOT+0x20)[0]
        if table != SOURCE_TABLE or struct.unpack_from('<I', image, table-4)[0] != 0x808000E9:
            raise ValueError('Current compiler source-index pointer/schema differs')
        if struct.unpack_from('<Q', image, table)[0] != COUNT:
            raise ValueError('Current compiler source-index count differs')
        self.rows = {}
        for index in range(COUNT):
            at = table+8+index*16
            relative, package, entry, reserved = struct.unpack_from('<qhHI', image, at)
            if reserved or not 0 <= package < 0x400 or not 0 <= entry < 0x2000:
                raise ValueError('Invalid current compiler package/index row')
            metadata = at+relative
            if not table+8+COUNT*16 <= metadata < ROOT+ROOT_SIZE:
                raise ValueError('Current compiler metadata outside container payload')
            size, name, auxiliary = struct.unpack_from('<QII', image, metadata)
            if size < 0x20 or metadata+size > ROOT+ROOT_SIZE:
                raise ValueError('Current compiler metadata record bounds differ')
            schema = 0x80800000 | (package << 13) | entry
            if schema in self.rows:
                raise ValueError('Duplicate current compiler source identity')
            self.rows[schema] = dict(schema=f'{schema:08X}',index=index,row_rva=hex(at),
                package=package,entry=entry,metadata_rva=hex(metadata),metadata_size=size,
                metadata_header_auxiliary_u32=auxiliary,
                name_hash=f'{name:08X}',metadata_sha256=hashlib.sha256(image[metadata:metadata+size]).hexdigest(),
                header_type=f'{struct.unpack_from("<I",image,metadata+16)[0]:08X}',
                declared_value_size=struct.unpack_from('<I',image,metadata+20)[0])
        self.identities = {}
        for ordinal in range(IDENTITY_COUNT):
            at = IDENTITY_START+ordinal*16
            descriptor, name, reserved = struct.unpack_from('<QII', image, at)
            if reserved or not BASE+0x276A000 <= descriptor < BASE+0x429E000:
                raise ValueError('Current descriptor/name registration row differs')
            self.identities.setdefault(name,[]).append(dict(descriptor=hex(descriptor),
                identity_row_rva=hex(at),identity_ordinal=ordinal,name_hash=f'{name:08X}',
                identity_group='primary_native_3423'))

    def other_identity_rows(self,name):
        """Bounded immutable rows, without inventing their registration group.

        The primary native initializer has 3423 rows, not all compiler types.
        Interface/structure groups live elsewhere in the immutable section.
        Preserve all admitted matches so callers reject ambiguous identities.
        """
        result=[];at=0x215C000;image=self.native.image;key=struct.pack('<II',name,0)
        while True:
            at=image.find(key,at,0x276A000)
            if at<0:break
            row=at-8;at+=1
            if row%8:continue
            descriptor=struct.unpack_from('<Q',image,row)[0]
            if not BASE+0x276A000<=descriptor<BASE+0x429E000:continue
            result.append(dict(descriptor=hex(descriptor),identity_row_rva=hex(row),
                identity_ordinal=None,name_hash=f'{name:08X}',
                identity_group='other_immutable_group_not_initialized_by_primary_3423'))
        return result

    def schema(self, value):
        value = int(value,16) if isinstance(value,str) else value
        if value not in self.rows:
            raise ValueError(f'Current source schema absent: {value:08X}')
        result = dict(self.rows[value])
        name=int(result['name_hash'],16)
        result['native_identities'] = self.identities.get(name) or self.other_identity_rows(name)
        return result
