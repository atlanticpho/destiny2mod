"""Read-only current audit-OS PE header/export inputs for original TLS parsing.

Only exactly captured headers and export-directory bytes are admitted. Module
instructions cannot execute and other fields stop. No game module is loaded.
"""
import ctypes
import hashlib
from pathlib import Path
import struct

from unicorn import UC_HOOK_CODE, UC_HOOK_MEM_READ, UC_PROT_READ, UC_PROT_EXEC
import unicorn.x86_const as xr


class ReadOnlyOSExports:
    def __init__(self, machine, report, pe_class, modules, output):
        self.u, self.report, self.records = machine, report, []
        self.shims = {}
        kernel = ctypes.WinDLL('kernel32', use_last_error=True)
        kernel.GetModuleHandleW.argtypes = [ctypes.c_wchar_p]
        kernel.GetModuleHandleW.restype = ctypes.c_void_p
        read = kernel.ReadProcessMemory
        read.argtypes = [ctypes.c_void_p, ctypes.c_void_p, ctypes.c_void_p,
                         ctypes.c_size_t, ctypes.POINTER(ctypes.c_size_t)]
        read.restype = ctypes.c_int
        kernel.GetCurrentProcess.restype = ctypes.c_void_p
        for module in modules:
            path = Path(module['path'])
            raw = path.read_bytes()
            if hashlib.sha256(raw).hexdigest() != module['sha256']:
                raise ValueError('Audit OS module file changed')
            pe = pe_class(raw)
            address = int(module['synthetic_handle'], 16)
            headers = pe.u32(pe.optional + 60)
            export_rva, export_size = pe.directory(0)
            if not 0 < headers <= 65536 or not 40 <= export_size <= 1024 * 1024:
                raise ValueError('OS PE input span outside bounded size')
            if export_rva + export_size > pe.size:
                raise ValueError('OS export directory outside source image')
            loaded = kernel.GetModuleHandleW(path.name)
            if not loaded:
                raise ValueError('Audit OS module is not actually loaded')
            ranges = []
            admitted = []
            for label, offset, size in [('headers', 0, headers), ('exports', export_rva, export_size)]:
                data = ctypes.create_string_buffer(size)
                count = ctypes.c_size_t()
                if not read(kernel.GetCurrentProcess(), loaded + offset, data, size, ctypes.byref(count)) or count.value != size:
                    raise ctypes.WinError(ctypes.get_last_error())
                source = bytes(pe.image[offset:offset + size])
                excluded = []
                if data.raw != source:
                    field = pe.optional + 24
                    if (label != 'headers' or
                            source[:field] != data.raw[:field] or
                            source[field + 8:] != data.raw[field + 8:] or
                            struct.unpack_from('<Q', data.raw, field)[0] != loaded):
                        raise ValueError('Audit loaded OS span differs beyond exact observed ImageBase field')
                    # Windows has replaced this one header pointer with its real ASLR base.
                    # Never transplant that value or infer a synthetic replacement: reads stop.
                    excluded.append(dict(rva=field, size=8, field='PE OptionalHeader.ImageBase',
                        actual_loader_value_equals_audit_module_base=True,
                        host_pointer_copied=False, synthetic_replacement_inferred=False))
                    admitted.extend([(offset, field), (field + 8, offset + size)])
                else:
                    admitted.append((offset, offset + size))
                filename = f'os-{path.stem.lower()}-{label}.bin'
                (output / filename).write_bytes(source)
                ranges.append(dict(kind=label, rva=offset, size=size, file=filename,
                                   sha256=hashlib.sha256(source).hexdigest(), actual_audit_loaded_bytes_match=(source == data.raw),
                                   actual_audit_span_sha256=hashlib.sha256(data.raw).hexdigest(), excluded_fields=excluded))
            machine.mem_map(address, pe.size, UC_PROT_READ)
            for span in ranges:
                machine.mem_write(address + span['rva'], bytes(pe.image[span['rva']:span['rva'] + span['size']]))
            _, _, _, _, _, ordinal_base, functions, names, function_table, name_table, ordinal_table = struct.unpack_from('<IIHHIIIIIII', pe.image, export_rva)
            if functions > 65536 or names > 65536:
                raise ValueError('OS export table exceeds bounded count')
            exports = {}
            for index in range(names):
                name_rva = struct.unpack_from('<I', pe.image, name_table + index * 4)[0]
                ordinal = struct.unpack_from('<H', pe.image, ordinal_table + index * 2)[0]
                if ordinal >= functions:
                    raise ValueError('OS export ordinal out of bounds')
                function_rva = struct.unpack_from('<I', pe.image, function_table + ordinal * 4)[0]
                name = pe.string(name_rva)
                exports.setdefault(function_rva, []).append(name)
            self.records.append(dict(module=path.name, path=str(path), file_sha256=module['sha256'],
                synthetic_base=address, image_size=pe.size, preferred_image_base=pe.base,
                source_spans=ranges, only_admitted_read_spans=[dict(begin=a,end=b) for a,b in admitted if a<b], exported_function_names_by_rva=exports,
                code_executable=False, actual_audit_process_snapshot=True, original_game_snapshot=False,
                audit_os_virtual_addresses_transplanted=False, unknown_data_reads='stop'))
            machine.hook_add(UC_HOOK_MEM_READ, self.read, begin=address, end=address + pe.size - 1)
            machine.hook_add(UC_HOOK_CODE, self.code, begin=address, end=address + pe.size - 1)
        report['audit_os_export_images'] = self.records

    def install_shim(self, module, name, handler):
        record = next(x for x in self.records if x['module'].lower() == module.lower())
        found = [rva for rva, names in record['exported_function_names_by_rva'].items() if name in names]
        if len(found) != 1:
            raise ValueError('Modeled documented OS export is not unique')
        address = record['synthetic_base'] + found[0]
        self.u.mem_protect(address & ~4095, 4096, UC_PROT_READ | UC_PROT_EXEC)
        # This is generated API-model code. No native OS instruction bytes execute.
        self.u.mem_write(address, b'\xc3')
        self.shims[address] = (name, handler)
        record.setdefault('generated_api_model_shims', []).append(dict(name=name, address=hex(address),
            generated_code='C3 (RET after documented model callback)', native_os_instructions_executed=False,
            all_other_addresses_on_executable_page='code-hook stop before execution'))

    def code(self, machine, address, size, _):
        if address not in self.shims:
            self.report['stop'] = 'unmodeled OS module instruction execution'
            self.report['unmodeled_os_code'] = self.fault(address)
            machine.emu_stop()
            return
        name, handler = self.shims[address]
        handler(name)

    def read(self, machine, access, address, size, value, _):
        record = next(x for x in self.records if x['synthetic_base'] <= address < x['synthetic_base'] + x['image_size'])
        offset = address - record['synthetic_base']
        if not any(span['begin'] <= offset and offset + size <= span['end']
                   for span in record['only_admitted_read_spans']):
            self.report['stop'] = 'unsupported OS module data field outside exact header/export snapshots'
            self.report['unknown_os_module_access'] = dict(module=record['module'], rva=hex(offset), bytes=size,
                instruction=hex(machine.reg_read(xr.UC_X86_REG_RIP)))
            machine.emu_stop()

    def fault(self, address):
        for record in self.records:
            offset = address - record['synthetic_base']
            if 0 <= offset < record['image_size']:
                return dict(module=record['module'], rva=hex(offset),
                    exported_names=record['exported_function_names_by_rva'].get(offset, []),
                    original_game_snapshot=False, instructions_executable=False)
        return None
