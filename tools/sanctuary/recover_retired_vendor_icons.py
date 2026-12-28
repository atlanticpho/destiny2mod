"""Recover retired Bungie CDN bytes using their indexed archive captures.

No drawing, recolouring, cropping, or substitute icons. Archive SHA1 is checked
before lossless PNG conversion; the original bytes and receipts stay in research.
"""
import argparse, base64, hashlib, io, json, urllib.parse, urllib.request
from pathlib import Path
from PIL import Image

SOURCES = [
    ('bounty_banshee44', 'd7515897c31ba1bfc5fa699054bafaf4.jpg',
     'https://www.ishtar-collective.net/items/auto-rifle-calibration-2'),
    ('bounty_saladin', 'fe73f71e252d131982a5466e85e08797.jpg',
     'https://www.ishtar-collective.net/items/oath-of-the-pack-2'),
]

def get(url):
    with urllib.request.urlopen(url, timeout=45) as response:
        return response.read()

def main():
    p=argparse.ArgumentParser();p.add_argument('--out',type=Path,required=True)
    p.add_argument('--runtime',type=Path,required=True);a=p.parse_args()
    a.out.mkdir(parents=True,exist_ok=True);receipts=[]
    for sprite,name,index in SOURCES:
        original='https://www.bungie.net/common/destiny2_content/icons/'+name
        cdx=a.out/(name+'.cdx.json')
        if not cdx.exists():
            query=urllib.parse.urlencode(dict(url=original,output='json',filter='statuscode:200',collapse='digest'))
            cdx.write_bytes(get('https://web.archive.org/cdx/search/cdx?'+query))
        table=json.loads(cdx.read_bytes())
        candidates=[dict(zip(table[0],r)) for r in table[1:]]
        candidates=[r for r in candidates if r['mimetype'].startswith('image/')]
        if not candidates:raise RuntimeError('No archived original: '+original)
        # The earliest image capture is explicit, reproducible, and predates removal.
        capture=min(candidates,key=lambda r:r['timestamp'])
        archive='https://web.archive.org/web/'+capture['timestamp']+'id_/'+capture['original']
        rawpath=a.out/name
        if not rawpath.exists():rawpath.write_bytes(get(archive))
        raw=rawpath.read_bytes()
        assert base64.b32encode(hashlib.sha1(raw).digest()).decode()==capture['digest'],original
        image=Image.open(io.BytesIO(raw));image.load()
        target=a.runtime/(sprite+'.png');image.convert('RGBA').save(target)
        receipts.append(dict(sprite=sprite,definition_index=index,source_url=original,
            archive_url=archive,archive_digest=capture['digest'],size=list(image.size),
            source_sha256=hashlib.sha256(raw).hexdigest(),png_sha256=hashlib.sha256(target.read_bytes()).hexdigest(),
            conversion='decode source image to RGBA PNG; pixels unmodified'))
        print(sprite,image.size,flush=True)
    (a.out/'retired-icon-receipts.json').write_text(json.dumps(receipts,indent=2),encoding='utf-8')

if __name__=='__main__':main()
