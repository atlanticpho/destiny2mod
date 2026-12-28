"""Check each real Fists PCM source against its MC event and OGG resource.

This covers resource resolution before custom PCM streaming, independently of
the decoded-media cache. It does not post a voice or assert audible acceptance.
"""
from pathlib import Path
import argparse
import hashlib
import json
import struct

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / "src/main/resources/assets"
PROFILES = (
    "native_skills/arc/fists_actions_audio/profile.json",
    "native_skills/arc/fists_surface_audio/profile.json",
    "native_skills/arc/fists_model_linked/audio/profile.json",
)


def resource_path(location):
    namespace, relative = location.split(":", 1)
    path = ASSETS / namespace / relative
    if not path.resolve().is_relative_to(ASSETS.resolve()):
        raise ValueError("Resource escaped the production assets: " + location)
    return path


def digest(data):
    return hashlib.sha256(data).hexdigest()


def vorbis_format(data):
    if data[:4] != b"OggS" or data[4] != 0:
        raise ValueError("Original media has no valid OGG identification page")
    segments = data[26]
    packet_size = 0
    for size in data[27:27 + segments]:
        packet_size += size
        if size < 255:
            break
    packet = data[27 + segments:27 + segments + packet_size]
    if len(packet) != 30 or packet[:7] != b"\x01vorbis" or packet[-1] != 1:
        raise ValueError("Original OGG Vorbis identification packet differs")
    if struct.unpack_from("<I", packet, 7)[0] != 0:
        raise ValueError("Unexpected original Vorbis codec version")
    return packet[11], struct.unpack_from("<I", packet, 12)[0]


def check():
    sounds_path = ASSETS / "destiny2mod/sounds.json"
    sounds_bytes = sounds_path.read_bytes()
    sounds = json.loads(sounds_bytes)
    profiles = []
    seen_events = set()
    for relative in PROFILES:
        profile_path = ASSETS / "destiny2mod" / relative
        profile_bytes = profile_path.read_bytes()
        profile = json.loads(profile_bytes)
        rows = []
        for media in profile["media"]:
            event = profile["sound_event_prefix"] + media["id"].lower()
            if event in seen_events:
                raise ValueError("Ambiguous real source event: " + event)
            seen_events.add(event)
            definition = sounds[event]
            if len(definition["sounds"]) != 1:
                raise ValueError("Source event must resolve its one actual media: " + event)
            entry = definition["sounds"][0]
            if entry.get("type", "file") != "file" or entry.get("stream") is not True:
                raise ValueError("Source event has a different MC file/stream contract: " + event)
            namespace, relative_sound = entry["name"].split(":", 1)
            installed = resource_path(namespace + ":sounds/" + relative_sound + ".ogg")
            source = resource_path(media["resource"])
            source_bytes, installed_bytes = source.read_bytes(), installed.read_bytes()
            expected = media["converted_OGG"]
            if (source_bytes != installed_bytes or digest(source_bytes) != expected["sha256"]
                    or len(source_bytes) != expected["bytes"]):
                raise ValueError("MC event does not resolve the exact original media: " + event)
            channels, sample_rate = vorbis_format(installed_bytes)
            if channels != media["channels"] or sample_rate != media["sample_rate"] or sample_rate != 48000:
                raise ValueError("Registered MC media has a different codec layout: " + event)
            rows.append(dict(event=event, original_media=media["resource"],
                             MC_resource=str(installed), sha256=expected["sha256"],
                             bytes=len(installed_bytes), channels=channels, sample_rate=sample_rate))
        profiles.append(dict(profile=str(profile_path), sha256=digest(profile_bytes),
                             registered_media=len(rows), media=rows))
    return dict(passed=True, sounds=dict(path=str(sounds_path), sha256=digest(sounds_bytes)),
                profiles=profiles, total_registered_media=len(seen_events),
                voices_posted=False, client_started=False, audible_acceptance=False)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--receipt", type=Path)
    args = parser.parse_args()
    result = check()
    if args.receipt:
        args.receipt.write_text(json.dumps(result, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print("PASS Fists MC sound registry: 3 profiles, " + str(result["total_registered_media"])
          + " exact original OGG resources, profile hashes and Vorbis layouts; client=false audible_acceptance=false")
