"""Bounded writes for libsndfile's Vorbis encoder on Windows.

Passing an entire sustained voice to sf_writef_double can overflow the native
stack in the bundled Windows libsndfile. Chunking leaves rate and frame count unchanged. MC OpenAL accepts only mono
or stereo; callers must use the original decoder layout-aware downmix for
multichannel source media rather than silently dropping channels here.
"""


def write_vorbis(path, samples, rate):
    import soundfile as sf
    channels = samples.shape[1] if samples.ndim == 2 else 1
    if channels not in (1, 2):
        raise ValueError('MC OpenAL requires mono/stereo; decode source channel layout with vgmstream -D 2')
    with sf.SoundFile(path, 'w', samplerate=rate, channels=channels,
                      format='OGG', subtype='VORBIS') as stream:
        for start in range(0, len(samples), 4096):
            stream.write(samples[start:start + 4096])

