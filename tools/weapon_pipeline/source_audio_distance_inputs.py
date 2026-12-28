"""Current audio-object listener distance, outside weapon object channels.

The parameter key is read as an unsigned decimal Wwise identifier; 718051593
is 2ACC9909.  MC block distances are an explicit host spatial adapter, not a
claim that the original actor/audio engine has been transplanted.
"""
from source_audio_listener_inputs import CURRENT_IMAGE_SHA

PARAMETER = '2ACC9909'


def binding():
    return dict(parameter=PARAMETER, parameter_decimal=718051593,
        current_image_sha256=CURRENT_IMAGE_SHA,
        source_kind='audio_object_global_parameter',
        source_listener_resolver_rva='00A89420',
        source_distance_output_caller='00AAC8D0',
        source_audio_object_distance_offset='488',
        source_frame_copy_rva='00A8DD58', source_frame_distance_offset='3D0',
        source_publisher_rva='00A8D520',
        source_publisher_window=['00A8E1FB', '00A8E23D'],
        source_parameter_constant_rva='02971ED4',
        source_value='same root actor as listener: 0; otherwise Euclidean XYZ listener distance',
        original_actor_audio_engine_executed=False,
        host_adapter='MC: current listener owner -> 0; other owner -> source/listener XYZ distance in blocks')
