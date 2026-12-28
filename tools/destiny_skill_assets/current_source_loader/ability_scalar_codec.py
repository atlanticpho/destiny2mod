"""Bit codec consumed by current245048 FA3340, independent of gameplay names.

The key is an explicit argument. The offline-bootstrap key is not a live-game
key. Stored manager+2C0 bytes must not be interpreted directly as float32.
"""


def decode_bits(stored_u32, key_u32):
    value=(stored_u32 ^ key_u32) & 0xFFFFFFFF
    high,low=value>>16,value&0xFFFF
    return ((high ^ 0xD72D)<<16) | (high ^ low ^ 0x4AC5)


def encode_bits(decoded_u32, key_u32):
    high=(decoded_u32>>16)&0xFFFF
    low=decoded_u32&0xFFFF
    return ((((high ^ 0xD72D)<<16) | (low ^ high ^ 0x9DE8)) ^ key_u32) & 0xFFFFFFFF
