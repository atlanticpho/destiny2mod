"""Keep existing research NPZ bytes; exact array parity is required for reuse.

Container timestamps are not research data. A reproducible rerun must not replace
an existing archive merely to store the same arrays in a newly timestamped ZIP.
Different outputs require a separately named investigation, never silent repair.
"""
from pathlib import Path

import numpy as np


def save_or_verify(path, **arrays):
    path = Path(path)
    if path.exists():
        with np.load(path, allow_pickle=False) as previous:
            if set(previous.files) != set(arrays):
                raise ValueError('Existing NPZ keys differ; preserved, use a separate output: ' + str(path))
            for key, expected in arrays.items():
                actual = previous[key]
                expected = np.asarray(expected)
                if (actual.dtype != expected.dtype or actual.shape != expected.shape
                        or not np.array_equal(actual, expected)):
                    raise ValueError('Existing NPZ array differs (' + key + '); preserved, use a separate output: ' + str(path))
        return 'verified_existing_arrays_original_file_preserved'
    # Exclusive creation also refuses a destination created by another process
    # since the check. It never truncates an existing file.
    with path.open('xb') as output:
        np.savez_compressed(output, **arrays)
    return 'created_new_file'
