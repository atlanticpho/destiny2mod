"""Publish an already validated candidate once per hash, with a bounded history."""
import argparse,pathlib
from artifact_store import ArtifactStore,atomic_json,sha

def publish(source,expected_sha,store=None):
    source=pathlib.Path(source);store=store or ArtifactStore()
    if sha(source)!=expected_sha:raise ValueError('Candidate SHA256 differs')
    with store.lock('release-publish'):
        for item in store.policy.get('retained_jars',[]):
            if item['sha256']==expected_sha:
                p=store.root/item['path']
                if sha(p)!=expected_sha:raise ValueError('Retained copy differs')
                return p
        target=store.root/'releases/managed'/expected_sha/'destiny2mod-1.0.0.jar'
        if target.exists():
            if sha(target)!=expected_sha:raise ValueError('Managed copy differs')
            return target
        token=store.reserve('releases',[target.parent])
        store.shared_copy(source,target)
        atomic_json(target.parent/'receipt.json',dict(source=str(source),sha256=expected_sha,token=token,installed=False))
        store.complete(token,disposable=True)
        return target

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('source');p.add_argument('--sha256',required=True);a=p.parse_args();print(publish(a.source,a.sha256.lower()))
