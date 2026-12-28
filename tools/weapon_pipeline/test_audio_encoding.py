import unittest
import tempfile
from pathlib import Path
import numpy as np
import soundfile as sf
from audio_encoding import write_vorbis

class MinecraftAudioEncodingTests(unittest.TestCase):
    def test_native_voice_timeline_survives_chunk_boundaries(self):
        with tempfile.TemporaryDirectory() as tmp:
            for channels in (1,2):
                samples=np.sin(np.arange(134546)[:,None]*.03)*np.ones((1,channels))*.2
                path=Path(tmp)/f'{channels}.ogg';write_vorbis(path,samples,48000);info=sf.info(path)
                self.assertEqual(info.channels,channels);self.assertEqual(info.frames,len(samples));self.assertEqual(info.samplerate,48000)
    def test_multichannel_cannot_reach_minecraft_without_source_layout_decode(self):
        with tempfile.TemporaryDirectory() as tmp:
            path=Path(tmp)/'invalid.ogg'
            with self.assertRaisesRegex(ValueError,'native|decode source'):
                write_vorbis(path,np.zeros((16,3)),48000)
            self.assertFalse(path.exists())

if __name__=='__main__':unittest.main()
