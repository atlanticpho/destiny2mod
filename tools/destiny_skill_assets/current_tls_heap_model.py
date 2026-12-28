"""Bounded, single-thread offline Win32 heap subset for original TLS instructions.

No host heap API is called. Uninitialized bytes are poison and reads stop until
original instructions write them. Only documented, observed API shapes are used.
"""
import hashlib
from pathlib import Path

from unicorn import UC_HOOK_MEM_READ, UC_HOOK_MEM_WRITE, UC_PROT_READ, UC_PROT_WRITE
import unicorn.x86_const as xr


class BoundedHeap:
    BEGIN = 0x500000000
    END = BEGIN + 0x10000000
    MAX_BYTES = 64 * 1024 * 1024

    def __init__(self, machine, report, seed=None, checkpoint=None):
        self.u, self.report = machine, report
        saved = (checkpoint or {}).get('bounded_heap') or {}
        self.heaps = saved.get('heaps', {})
        self.allocations = {}
        self.next_address = saved.get('next_address', self.BEGIN)
        self.serial = saved.get('serial', 0)
        self.events = []
        for key, item in saved.get('allocations', {}).items():
            data = (seed / item['data_file']).read_bytes()
            initialized = (seed / item['initialized_file']).read_bytes()
            if (len(data) != item['mapped_size'] or len(initialized) != item['size'] or
                    hashlib.sha256(data).hexdigest() != item['data_sha256'] or
                    hashlib.sha256(initialized).hexdigest() != item['initialized_sha256']):
                raise ValueError('Heap checkpoint bytes differ')
            self.u.mem_map(item['address'], item['mapped_size'], UC_PROT_READ | UC_PROT_WRITE)
            self.u.mem_write(item['address'], data)
            self.allocations[key] = dict(item, initialized=bytearray(initialized))
        machine.hook_add(UC_HOOK_MEM_READ, self.read, begin=self.BEGIN, end=self.END - 1)
        machine.hook_add(UC_HOOK_MEM_WRITE, self.write, begin=self.BEGIN, end=self.END - 1)
        report['bounded_heap_model'] = dict(
            threads=1, host_heap_api_called=False, game_state_observed=False,
            allocation_alignment=16, maximum_live_requested_bytes=self.MAX_BYTES,
            uninitialized_bytes='0xA5 poison; consumption before original write stops',
            opaque_heap_handle_access='unmapped; only API identity accepted',
            allocations_executable=False, unknown_flags='stop', events=self.events,
            documentation=[
                'https://learn.microsoft.com/en-us/windows/win32/api/heapapi/nf-heapapi-heapcreate',
                'https://learn.microsoft.com/en-us/windows/win32/api/heapapi/nf-heapapi-heapalloc',
                'https://learn.microsoft.com/en-us/windows/win32/api/heapapi/nf-heapapi-heapfree'])

    def stop(self, reason, **evidence):
        self.report['stop'] = reason
        self.report['heap_unknown_input'] = dict(
            instruction=hex(self.u.reg_read(xr.UC_X86_REG_RIP)), **evidence)
        self.u.emu_stop()

    def containing(self, address, length):
        return next((v for v in self.allocations.values()
                     if v['address'] <= address and address + length <= v['address'] + v['size']), None)

    def read(self, machine, access, address, length, value, _):
        item = self.containing(address, length)
        if item is None:
            self.stop('heap read outside exact requested allocation', address=hex(address), size=length)
            return
        offset = address - item['address']
        if not all(item['initialized'][offset:offset + length]):
            self.stop('heap read of unspecified uninitialized bytes', address=hex(address), size=length)

    def write(self, machine, access, address, length, value, _):
        item = self.containing(address, length)
        if item is None:
            self.stop('heap write outside exact requested allocation', address=hex(address), size=length)
            return
        offset = address - item['address']
        item['initialized'][offset:offset + length] = b'\1' * length

    def api(self, label, values):
        if label not in ('HeapCreate', 'HeapAlloc', 'HeapFree'):
            return False
        if label == 'HeapCreate':
            flags, initial, maximum = values[:3]
            if flags != 0 or maximum != 0 or initial > self.MAX_BYTES or len(self.heaps) >= 16:
                self.stop('unsupported private heap creation shape', args=[hex(x) for x in values])
                return True
            handle = 0x4ff000000 + 0x100 * len(self.heaps)
            self.heaps[str(handle)] = dict(options=flags, initial_size=initial, maximum_size=maximum)
            self.u.reg_write(xr.UC_X86_REG_RAX, handle)
            self.events.append(dict(api=label, handle=hex(handle), initial=initial, growable=True))
            return True
        handle, flags, value = values[:3]
        if str(handle) not in self.heaps:
            self.stop('unknown offline heap handle', handle=hex(handle), api=label)
            return True
        if label == 'HeapAlloc':
            size = value
            live = sum(v['size'] for v in self.allocations.values())
            if flags not in (0, 8) or not 0 < size <= 16 * 1024 * 1024 or live + size > self.MAX_BYTES or len(self.allocations) >= 512:
                self.stop('unsupported or over-budget heap allocation', args=[hex(x) for x in values])
                return True
            address = self.next_address
            mapped = (size + 4095) & ~4095
            if address + mapped + 4096 > self.END:
                self.stop('offline heap virtual extent exhausted')
                return True
            self.u.mem_map(address, mapped, UC_PROT_READ | UC_PROT_WRITE)
            self.u.mem_write(address, (b'\0' if flags & 8 else b'\xa5') * mapped)
            self.serial += 1
            self.allocations[str(address)] = dict(address=address, heap=handle, size=size,
                mapped_size=mapped, serial=self.serial, initialized=bytearray([1 if flags & 8 else 0]) * size)
            self.next_address = address + mapped + 4096
            self.u.reg_write(xr.UC_X86_REG_RAX, address)
            self.events.append(dict(api=label, handle=hex(handle), address=hex(address), size=size,
                                    zero_memory_requested=bool(flags & 8)))
        else:
            if flags != 0:
                self.stop('unsupported HeapFree flags', flags=hex(flags))
                return True
            if value:
                item = self.allocations.get(str(value))
                if item is None or item['heap'] != handle:
                    self.stop('HeapFree pointer ownership mismatch', pointer=hex(value))
                    return True
                self.u.mem_unmap(value, item['mapped_size'])
                del self.allocations[str(value)]
            self.u.reg_write(xr.UC_X86_REG_RAX, 1)
            self.events.append(dict(api=label, handle=hex(handle), pointer=hex(value)))
        return True

    def save(self, output):
        records = {}
        for key, item in self.allocations.items():
            data = bytes(self.u.mem_read(item['address'], item['mapped_size']))
            initialized = bytes(item['initialized'])
            name = f"heap-{item['serial']:04d}"
            (output / f'{name}.bin').write_bytes(data)
            (output / f'{name}.initialized.bin').write_bytes(initialized)
            records[key] = {k: v for k, v in item.items() if k != 'initialized'}
            records[key].update(data_file=f'{name}.bin', data_sha256=hashlib.sha256(data).hexdigest(),
                initialized_file=f'{name}.initialized.bin', initialized_sha256=hashlib.sha256(initialized).hexdigest())
        self.report['bounded_heap_model']['live_allocations_final'] = len(records)
        self.report['bounded_heap_model']['live_requested_bytes_final'] = sum(x['size'] for x in records.values())
        return dict(heaps=self.heaps, allocations=records, next_address=self.next_address, serial=self.serial)
