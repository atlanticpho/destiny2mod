"""Import official icons for the frozen Solar or Arc base-skill catalog.

The saved manifest supplies every URL and inventory identity. Downloaded bytes
are archived separately from the lossless RGBA PNG packaging conversion. No
passive ability is activated and no combat artwork is generated.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
import argparse, hashlib, io, json, urllib.request
from PIL import Image

ROOT=_project_path(Path(__file__)).resolve().parents[3]
SK=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010')
ICONS=_project_path(ROOT/'src/main/resources/assets/destiny2mod/textures/gui/inspect/icons/ability')
INDEX=_project_path(ROOT/'src/main/resources/assets/destiny2mod/native_skills/solar_skill_icons.json')
JAVA=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/NativeSolarSkillIcons.java')

def digest(data):return hashlib.sha256(data).hexdigest()
def write_new(path,data):
    path.parent.mkdir(parents=True,exist_ok=True)
    if path.exists():
        if path.read_bytes()!=data:raise ValueError('Existing asset differs: '+str(path))
    else:path.write_bytes(data)
def encoded(value):return (json.dumps(value,ensure_ascii=False,indent=2)+'\n').encode('utf8')

def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True)
    ap.add_argument('--element',choices=('solar','arc'),default='solar');a=ap.parse_args()
    if a.out.exists():raise FileExistsError('Use a fresh source evidence directory')
    element=a.element
    index_path=INDEX if element=='solar' else INDEX.with_name('arc_skill_icons.json')
    java_path=JAVA if element=='solar' else JAVA.with_name('NativeArcSkillIcons.java')
    catalog_path=SK/'official_catalog.json';manifest_path=SK/'manifest/en_DestinyInventoryItemDefinition.json'
    catalog=json.loads(catalog_path.read_bytes());manifest=json.loads(manifest_path.read_bytes())
    rows=[r for r in catalog if r['element']==element and r['category'] in ('class','grenade','melee','movement','super')]
    unique={r['inventory_hash']:r for r in rows}
    expected=(57,41) if element=='solar' else (52,38)
    if (len(rows),len(unique))!=expected:raise ValueError('Frozen '+element+' base-skill coverage changed: '+str((len(rows),len(unique))))
    a.out.mkdir(parents=True)
    def fetch(pair):
        skill_hash,row=pair;item=manifest[str(skill_hash)];display=item['displayProperties'];relative=display['icon']
        if not relative.startswith('/common/destiny2_content/icons/') or not display['hasIcon']:raise ValueError('Unadmitted official icon path')
        url='https://www.bungie.net'+relative
        cached=next((p/'original'/_project_path(Path(relative)).name for p in a.out.parent.glob('solar_official_icon_import_run*')
                     if p!=a.out and (p/'original'/_project_path(Path(relative)).name).is_file()),None)
        if cached:data=cached.read_bytes()
        else:
            failure=None
            for attempt in range(3):
                try:
                    with urllib.request.urlopen(url,timeout=30) as response:data=response.read()
                    break
                except OSError as error:failure=error
            else:raise failure
        original=Image.open(io.BytesIO(data));image=original.convert('RGBA')
        if image.size not in ((96,96),(340,340)):raise ValueError('Unexpected official base icon size: '+str(image.size))
        if image.size!=(96,96):image=image.resize((96,96),Image.Resampling.LANCZOS)
        buffer=io.BytesIO();image.save(buffer,format='PNG');png=buffer.getvalue();slug=element+'_'+str(skill_hash)
        original_path=a.out/'original'/_project_path(Path(relative)).name;write_new(original_path,data)
        packaged=ICONS/(slug+'.png');write_new(packaged,png)
        return dict(inventory_hash=skill_hash,name=row['name'],name_zh=row['name_zh'],slug=slug,
                    manifest_version=row['manifest_version'],url=url,sourceSha256=digest(data),resourceSha256=digest(png),
                    originalSize=list(original.size),resource='destiny2mod:textures/gui/inspect/icons/ability/'+slug+'.png',
                    original_path=str(original_path.resolve()),file=packaged.relative_to(ROOT).as_posix(),
                    conversion='RGBA PNG at UI96x96;340x340 sources downsampled with Lanczos, original archived; no recolor or generated artwork')
    with ThreadPoolExecutor(max_workers=6) as executor:records=list(executor.map(fetch,sorted(unique.items())))
    versions={r['manifest_version']for r in rows}
    if len(versions)!=1:raise ValueError('Catalog manifest versions differ')
    index=dict(schema=1,manifest_version=next(iter(versions)),element=element,base_skill_rows=len(rows),unique_icons=len(unique),icons=records)
    evidence_path=_project_path(ROOT/('docs/'+element+'-native-class-icon-sources.json')) if element=='arc' else _project_path(ROOT/'docs/solar-class-icon-sources.json')
    write_new(index_path,encoded(index));write_new(evidence_path,encoded(records))
    hash_entries=',\n'.join('        Map.entry('+str(r['inventory_hash'])+'L,"'+r['slug']+'")' for r in records)
    title_entries={r['character_class'].upper()+'/'+r['name_zh']:element+'_'+str(r['inventory_hash'])for r in rows}
    title_source=',\n'.join('        Map.entry('+json.dumps(k,ensure_ascii=False)+','+json.dumps(v)+')'for k,v in sorted(title_entries.items()))
    source='''package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.ability.GuardianElement;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import java.util.Map;

/** Official frozen-catalog base-skill icons. Generated by import_solar_skill_icons.py. */
public final class NativeSolarSkillIcons {
    private static final Map<Long,String> HASHES=Map.ofEntries(
'''+hash_entries+''');
    private static final Map<String,String> TITLES=Map.ofEntries(
'''+title_source+''');
    public static String icon(GuardianElement element,long hash,String fallback){
        return element==GuardianElement.SOLAR?HASHES.getOrDefault(hash,fallback):fallback;
    }
    public static String title(GuardianElement element,GuardianClass kind,String title,String fallback){
        return element==GuardianElement.SOLAR?TITLES.getOrDefault(kind.name()+"/"+title,fallback):fallback;
    }
    private NativeSolarSkillIcons(){}
}
'''
    if element=='arc':source=source.replace('NativeSolarSkillIcons','NativeArcSkillIcons').replace('GuardianElement.SOLAR','GuardianElement.ARC')
    else:
        source=source.replace('    public static String icon(GuardianElement element,long hash,String fallback){\n',
            '    public static String icon(GuardianElement element,long hash,String fallback){\n        if(element==GuardianElement.ARC)return NativeArcSkillIcons.icon(element,hash,fallback);\n')
        source=source.replace('    public static String title(GuardianElement element,GuardianClass kind,String title,String fallback){\n',
            '    public static String title(GuardianElement element,GuardianClass kind,String title,String fallback){\n        if(element==GuardianElement.ARC)return NativeArcSkillIcons.title(element,kind,title,fallback);\n')
    write_new(java_path,source.encode('utf8'))
    files=[index_path,java_path,evidence_path]+[_project_path(ROOT/r['file'])for r in records]
    receipt=dict(schema=1,passed=True,catalog_sha256=digest(catalog_path.read_bytes()),manifest_sha256=digest(manifest_path.read_bytes()),
                 manifest_version=next(iter(versions)),base_rows=len(rows),unique_icons=len(unique),original_artwork=True,MC_verified=False,
                 files=[dict(path=p.relative_to(ROOT).as_posix(),sha256=digest(p.read_bytes()),bytes=p.stat().st_size)for p in files])
    write_new(a.out/'receipt.json',encoded(receipt));print(json.dumps(dict(passed=True,base_rows=len(rows),unique_icons=len(unique),out=str(a.out))))

if __name__=='__main__':main()
