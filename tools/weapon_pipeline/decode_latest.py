"""Retired compatibility API; use current_pose_decoder for explicit primary data.

The old executable implementation has been removed rather than left behind an
unlockable gate. A complete pose API still needs current blend/auxiliary and
source composition contracts, so old callers fail before touching any input.
"""
import struct
from source_export_guards import require_current_pose_decoder


def array(data, offset):
    """Retain the pure serialized relative-pointer helper for metadata readers."""
    if not 0<=offset<=len(data)-16:
        raise ValueError('Serialized array header outside resource')
    start=offset+24+struct.unpack_from('<q',data,offset+8)[0]
    if not 16<=start<=len(data):
        raise ValueError('Serialized array pointer outside resource')
    return start


class LatestRuntime:
    def __init__(self, source, rig_tag, skeleton_tag, oracle_directory):
        require_current_pose_decoder()


def main():
    require_current_pose_decoder()


if __name__=='__main__':
    main()
