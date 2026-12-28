"""Small MCP diagnostics; never re-serialize embedded textures/model payloads."""
import hashlib,json,os,pathlib

def brief(value):
    raw=json.dumps(value,ensure_ascii=False,separators=(',',':')).encode('utf8')
    return dict(bytes=len(raw),sha256=hashlib.sha256(raw).hexdigest())

def append(root,name,args,result,max_bytes=8*1024*1024,keep=3):
    if keep<1 or max_bytes<1024:raise ValueError('Invalid log bounds')
    root=pathlib.Path(root).resolve();root.mkdir(parents=True,exist_ok=True)
    target=root/'mcp_calls.managed.jsonl';lock=root/'mcp_calls.managed.lock'
    if root.is_symlink() or root.is_junction():raise ValueError('Linked log root refused')
    row=dict(name=name,args=brief(args),result=brief(result),error=bool(result.get('error')),isError=bool(result.get('result',{}).get('isError')))
    data=(json.dumps(row,ensure_ascii=False)+'\n').encode('utf8')
    fd=os.open(lock,os.O_CREAT|os.O_EXCL|os.O_WRONLY)
    try:
        paths=[target]+[root/f'mcp_calls.managed.{i}.jsonl' for i in range(1,keep)]
        if any(p.is_symlink() or p.is_junction() for p in paths):raise ValueError('Linked log refused')
        if target.exists() and target.stat().st_size+len(data)>max_bytes:
            if paths[-1].exists():paths[-1].unlink()
            for i in range(keep-2,-1,-1):
                if paths[i].exists():os.replace(paths[i],paths[i+1])
        with target.open('ab') as stream:stream.write(data)
    finally:os.close(fd);lock.unlink()
