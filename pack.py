import struct
import sys
import zipfile
from pathlib import Path

resources_apk, dex_file, unsigned_apk = sys.argv[1:]
with zipfile.ZipFile(resources_apk) as source, zipfile.ZipFile(unsigned_apk, 'w') as output:
    entries = [(entry.filename, entry.compress_type, source.read(entry)) for entry in source.infolist()]
    if any(name == 'classes.dex' for name, _, _ in entries):
        raise ValueError('APK already contains classes.dex')
    entries.append(('classes.dex', zipfile.ZIP_DEFLATED, Path(dex_file).read_bytes()))
    for name, compression, data in entries:
        entry = zipfile.ZipInfo(name)
        entry.compress_type = compression
        if compression == zipfile.ZIP_STORED:
            # APK resources stored without compression must be 4-byte aligned.
            position = output.fp.tell() + 30 + len(name.encode('utf-8'))
            if position % 4:
                padding = (-position - 6) % 4
                entry.extra = struct.pack('<HHH', 0xd935, 2 + padding, 4) + bytes(padding)
        output.writestr(entry, data)
