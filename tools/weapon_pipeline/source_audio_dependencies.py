"""Resolve referenced Wwise IDs across banks without importing foreign events.

The original sound descriptor still owns role selection. Only a missing object
on an actually traversed playback path can enter that bank's lookup view.
"""
import struct
import subprocess
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

from bind_mountaintop_audio import field
from source_motion import HERE,read,write,sha


class AbsentReferencedNode(ValueError):
    def __init__(self,ident,evidence):
        super().__init__(f'Referenced Wwise node {ident} has no bank in current packages')
        self.ident=ident;self.evidence=evidence


def hirc_payloads(data):
    if data[:4]!=b'BKHD':raise ValueError('Dependency is not a Wwise bank')
    at=0;result={}
    while at<len(data):
        if at+8>len(data):raise ValueError('Truncated Wwise chunk')
        kind=data[at:at+4];size=struct.unpack_from('<I',data,at+4)[0];end=at+8+size
        if end>len(data):raise ValueError('Truncated Wwise chunk payload')
        if kind==b'HIRC':
            if size<4:raise ValueError('Truncated HIRC header')
            count=struct.unpack_from('<I',data,at+8)[0];cursor=at+12
            for _ in range(count):
                if cursor+9>end:raise ValueError('Truncated HIRC object')
                length,ident=struct.unpack_from('<II',data,cursor+1)
                stop=cursor+5+length
                if length<4 or stop>end or ident in result:raise ValueError('Invalid or duplicate HIRC object')
                result[ident]=data[cursor:stop];cursor=stop
            if cursor!=end:raise ValueError('HIRC object count disagrees with chunk')
        at=end
    return result


def package_snapshot(game):
    rows=[]
    for path in sorted((Path(game)/'packages').glob('*.pkg'),key=lambda p:p.name.casefold()):
        stat=path.stat();ticks=stat.st_mtime_ns//100+621355968000000000
        rows.append(f'{path.name}|{stat.st_size}|{ticks}')
    return sha('\n'.join(rows).encode('utf-8')).upper() if rows else None


class ReferencedBank(dict):
    def __init__(self,owner,values,resolver):
        super().__init__(values);self.owner=owner;self.resolver=resolver

    def __missing__(self,ident):
        value=self.resolver.node(self.owner,ident)
        self[ident]=value
        return value

    def selected_switch_children(self,root,children,switches,path):
        declared_node=self[root].find('.//object[@name="Children"]')
        if declared_node is None:return children
        declared={int(f.get('value')) for f in declared_node.findall('./field[@name="ulChildID"]')}
        retained=[]
        for child in children:
            if child in declared:
                retained.append(child);continue
            try:self[child]
            except AbsentReferencedNode as error:
                if not self.resolver.complete_negative(error.evidence):raise
                self.resolver.orphans.append(dict(consumer_bank=self.owner,switch=root,node=child,
                    selected_path=list(path),switch_inputs=switches,declared_children=sorted(declared),
                    reason='Selected NodeList entry absent from authored Children and all current typed banks',
                    runtime='silent missing native voice; other authored voices retained',lookup=error.evidence))
                continue
            retained.append(child)
        return retained

    def resolve_stop(self,target):
        try:node=self[target]
        except AbsentReferencedNode as error:
            if not self.resolver.complete_negative(error.evidence):raise
            record=dict(target=target,banks=[],runtime_status='no_op_unloaded_source_stop_target',lookup=error.evidence)
            self.resolver.orphan_stops.append(dict(consumer_bank=self.owner,**record));return record
        if node.get('name') not in ('CAkSound','CAkSwitchCntr','CAkRanSeqCntr','CAkLayerCntr'):
            raise ValueError('Unsupported external stop target kind '+str(node.get('name')))
        choices=[e for e in self.resolver.edges if e['consumer_bank']==self.owner and e['node']==target]
        return dict(target=target,banks=[choices[-1]['source_bank']],runtime_status='retained_source_stop; native object mixer not executed')


class Dependencies:
    def __init__(self,source,banks,rawfile,game,charm,powershell,wwiser):
        self.folder=Path(source)/'audio_dependencies';self.folder.mkdir(parents=True,exist_ok=True)
        (self.folder/'raw').mkdir(exist_ok=True)
        self.banks=dict(banks);self.rawfile=rawfile
        self.game=game;self.charm=charm;self.powershell=powershell;self.wwiser=wwiser
        self.objects={};self.views={};self.edges=[];self.media_edges=[];self.lookups=[];self.negative_nodes={}
        self.orphans=[];self.orphan_stops=[]
        self.attempted_nodes=set();self.attempted_media=set()
        history=self.folder/'lookup_history.json'
        if history.exists():
            stamp=package_snapshot(game)
            for result in read(history):
                if not self.complete_negative(result) or result['package_snapshot_sha256']!=stamp:continue
                self.lookups.append(result)
                if result['action']!='audio-nodes':continue
                found={ident for row in result['matches'] for ident in row['ids']}
                for ident in set(result['requested'])-found:
                    number=int(ident,16);self.negative_nodes[number]=result;self.attempted_nodes.add(number)

    def view(self,bank):
        if bank not in self.views:self.views[bank]=ReferencedBank(bank,self.banks[bank],self)
        return self.views[bank]

    def path(self,tag):
        local=self.folder/'raw'/f'{tag}.bin'
        return local if local.exists() else self.rawfile(tag)

    def verified(self,tag,subtype):
        path=self.path(tag);data=path.read_bytes();meta=read(path.with_suffix('.json'))
        if meta['metadata']['Type']!=26 or meta['metadata']['SubType']!=subtype:
            raise ValueError('Wrong Wwise dependency kind '+tag)
        if sha(data).lower()!=meta['sha256'].lower():raise ValueError('Changed Wwise dependency '+tag)
        return data

    def payloads(self,bank):
        if bank not in self.objects:self.objects[bank]=hirc_payloads(self.verified(bank,6))
        return self.objects[bank]

    def cached(self,subtype):
        result=[]
        for path in (self.folder/'raw').glob('*.json'):
            meta=read(path).get('metadata',{})
            if (meta.get('Type'),meta.get('SubType'))==(26,subtype):result.append(path.stem)
        return sorted(result)

    def lookup(self,action,idents):
        request=self.folder/(action+'_requested.txt')
        request.write_text(''.join(f'{i:08X}\n' for i in sorted(idents)),encoding='ascii')
        subprocess.run([str(self.powershell),'-NoProfile','-File',str(HERE/'charm_bridge.ps1'),
            '-Action',action,'-PackagePattern','.*','-TagList',str(request),
            '-OutputDirectory',str(self.folder),'-GameDirectory',str(self.game),
            '-CharmDirectory',str(self.charm)],check=True)
        result=read(self.folder/(action+'.json'))
        if set(result['requested'])!={f'{i:08X}' for i in idents}:raise ValueError('Dependency lookup request changed')
        result['receipt_sha256']=sha((self.folder/(action+'.json')).read_bytes())
        self.lookups.append(result);write(self.folder/'lookup_history.json',self.lookups)
        return result

    @staticmethod
    def complete_negative(result):
        return bool(result.get('lookup_complete') and result.get('strategy')=='DESTINY2_LATEST'
            and result.get('package_pattern')=='.*' and result.get('checked',0)>0
            and result.get('package_snapshot_sha256') and result.get('receipt_sha256'))

    def parse(self,bank):
        if bank in self.banks:return
        self.verified(bank,6)
        target=self.folder/(bank+'.bnk');target.write_bytes(self.path(bank).read_bytes())
        xml=self.folder/(bank+'.xml')
        subprocess.run([sys.executable,str(self.wwiser),'-d','xml','-dn',str(xml.with_suffix('')),str(target)],check=True)
        roots=ET.fromstring('<banks>'+xml.read_text(encoding='utf-8')+'</banks>')
        if len(roots)!=1:raise ValueError('External bank XML owner is ambiguous')
        self.banks[bank]={field(n,'ulID'):n for n in roots[0].findall('./object[@name="HircChunk"]/list/object')}
        for node in self.banks[bank].values(): node.set('_bank_version', roots[0].get('version'))
        if set(self.banks[bank])!=set(self.payloads(bank)):raise ValueError('External HIRC decode did not preserve objects')

    def node(self,owner,ident):
        def candidates():
            return [b for b in sorted(set(self.banks)|set(self.cached(6))) if ident in self.payloads(b)]
        choices=candidates()
        if not choices and ident not in self.attempted_nodes:
            self.attempted_nodes.add(ident);receipt=self.lookup('audio-nodes',{ident});choices=candidates()
            if not choices:self.negative_nodes[ident]=receipt
        if not choices:raise AbsentReferencedNode(ident,self.negative_nodes.get(ident,{}))
        digests={sha(self.payloads(b)[ident]) for b in choices}
        if len(digests)!=1:raise ValueError(f'Ambiguous external Wwise node {ident}: nonidentical HIRC definitions')
        bank=choices[0];self.parse(bank)
        self.edges.append(dict(consumer_bank=owner,node=ident,source_bank=bank,equivalent_banks=choices,
            bank_sha256=sha(self.verified(bank,6)),hirc_sha256=next(iter(digests))))
        return self.banks[bank][ident]

    def resolve_media(self,idents,known):
        missing=set(idents)-known.keys()
        if not missing:return
        def candidates(ident):
            return [tag for tag in self.cached(7)
                if read(self.path(tag).with_suffix('.json'))['metadata']['Reference']['Hash32']==ident]
        unresolved={i for i in missing if not candidates(i)}
        if unresolved-self.attempted_media:
            asked=unresolved-self.attempted_media;self.attempted_media.update(asked)
            self.lookup('audio-media',asked)
        for ident in sorted(missing):
            choices=candidates(ident)
            if not choices:raise ValueError(f'Referenced Wwise media {ident} has no current package resource')
            digests={sha(self.verified(t,7)) for t in choices}
            if len(digests)!=1:raise ValueError(f'Ambiguous Wwise media {ident}: nonidentical source payloads')
            known[ident]=choices[0]
            self.media_edges.append(dict(media=ident,resource=choices[0],equivalent_resources=choices,sha256=next(iter(digests))))

    def report(self):
        return dict(schema=1,selection='actual referenced HIRC object IDs and media source IDs',
            external_objects=self.edges,external_media=self.media_edges,lookups=self.lookups,
            source_orphan_references=self.orphans,unloaded_stop_targets=self.orphan_stops,
            foreign_events_used_for_role_selection=False)
