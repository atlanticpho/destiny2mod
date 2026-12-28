"""Publish the two current BF20 flight input writers without rebuilding FX."""
import argparse,base64,hashlib,json,re,struct
from pathlib import Path
ROOT=Path(__file__).resolve().parents[3]
PREFIX='native_skills/hunter_blade_fx/source_run1/'

def payload(root):
    folder=Path(root)/'blade-flight-components/raw'
    graph=(folder/'80C38B75.bin').read_bytes();timer=(folder/'80A5BEF9.bin').read_bytes()
    assert struct.unpack_from('<IIQ',graph,2792)==(0x80C38B75,0x808095B1,1376)
    assert struct.unpack_from('<3i',graph,2792+0x128)==(-1,7,-1)
    assert struct.unpack_from('<IIQ',timer,2848)==(0x80A5BEF9,0x80802DCC,368)
    assert struct.unpack_from('<2I',timer,2848+0x64)==(0,0)
    def component(tag,data,runtime,definition):return dict(tag=tag,source_sha256=hashlib.sha256(data).hexdigest(),runtime=runtime,definition=definition,original_base64=base64.b64encode(data).decode())
    return dict(format=1,actor='80A5BF20',graph=component('80C38B75',graph,1376,2792),timer=component('80A5BEF9',timer,368,2848),
        random_key='D3583E54',random_slot=7,random_initializer='95B1 E2A60: (uint32(entity2C)*0x19660D+0x3C6EF35F)>>16 times bits37800080',
        ratio_key='C4173DA8',timer_initializer='BDFF90 BE0E85..BE0F4D: max(def64,0) when def64==def68; current108=0',
        ratio_reader='BDE240 BE28A..BE2AD: zero denominator returns positive0 before loading104',
        timer_dynamic_boundary='MC adapter executes the verified BDFF90 initialized108 snapshot only; native creation-context overrides, restart and later message writes to108 are unresolved, not assumed absent or restored',
        MC_identity_adapter='actual accepted projectileId replaces this flight actor entity2C; native pool identity is not reconstructed',
        missing_parent_port='790D7C72 remains absent until its actual namespace provider is recovered',
        later_message_writer='BEF9 has a separate D358 message action; its scheduling is unresolved, never replaced by a guessed trigger')

def publish(root):
    assets=ROOT/'src/main/resources/assets/destiny2mod';folder=assets/PREFIX
    body=(json.dumps(payload(root),ensure_ascii=False,indent=2)+'\n').encode()
    path=folder/'parameter/flight_channel_inputs.json';path.write_bytes(body)
    catalog=folder/'catalog.json';doc=json.loads(catalog.read_text(encoding='utf-8-sig'))
    doc['parameters']['hunter_blade_flight_channel_inputs']=dict(resource='destiny2mod:'+PREFIX+'parameter/flight_channel_inputs.json',bytes=len(body),sha256=hashlib.sha256(body).hexdigest())
    encoded=(json.dumps(doc,ensure_ascii=False,indent=2,allow_nan=False)+'\n').encode();catalog.write_bytes(encoded);sha=hashlib.sha256(encoded).hexdigest()
    pin=ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeBladeBarrageFxSourceAssetPins.java'
    text=pin.read_text(encoding='utf-8');text,n=re.subn(r'(static final String SHA256=")[0-9a-f]{64}(";)',lambda m:m[1]+sha+m[2],text);assert n==1;pin.write_text(text,encoding='utf-8')
    print('Blade flight input parameter published; catalog SHA256='+sha)

if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--root',type=Path,required=True);args=parser.parse_args();publish(args.root)
